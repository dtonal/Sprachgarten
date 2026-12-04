"""Tests for the enrichment packages (SG-10.4), run with:

    python -m unittest discover -s tools/lexicon

All data is hand-written.
"""

from __future__ import annotations

import copy
import json
import tempfile
import unittest
from pathlib import Path

import enrich as enrich_cli
from lexicon_tools import enrich


def raw(number: int, lemma: str, pos: str | None, rank: int, **extra) -> dict:
    entry = {"id": f"es-{number:06d}", "status": "raw", "kind": "phrase" if pos is None else "word", "lemma": lemma}
    if pos is not None:
        entry["pos"] = pos
    entry["rank"] = rank
    entry.update(extra)
    return entry


def document(entries: list[dict]) -> dict:
    return {
        "formatVersion": 1,
        "language": "es",
        "variant": "es-ES",
        "sources": [{"name": "Test", "license": "CC0"}],
        "entries": entries,
    }


def lexicon() -> dict:
    return document(
        [
            raw(1, "hablar", "verb", 20, level="A1"),
            raw(2, "casa", "noun", 10, gender=["feminine"], level="A1"),
            raw(3, "rápido", "adjective", 30),
            raw(4, "¿qué tal?", None, 15),
            raw(5, "tener ganas de", None, 40),
        ]
    )


def enriched(entry: dict, **fields) -> dict:
    result = copy.deepcopy(entry)
    result["status"] = "enriched"
    result.update(fields)
    return result


def good_result(package: dict) -> dict:
    by_lemma = {e["lemma"]: e for e in package["entries"]}
    result = copy.deepcopy(package)
    result["entries"] = [
        enriched(
            by_lemma["casa"],
            meanings=["das Haus"],
            examples=[{"text": "Mi [[casa]] es pequeña.", "translation": "Mein Haus ist klein."}],
        ),
        enriched(by_lemma["¿qué tal?"], meanings=["wie geht's?"], examples=[]),
        enriched(
            by_lemma["hablar"],
            meanings=["sprechen", "reden"],
            examples=[
                {
                    "text": "Mañana [[hablo]] con el jefe.",
                    "translation": "Morgen spreche ich mit dem Chef.",
                    "otherForms": ["hablaré"],
                }
            ],
        ),
    ]
    return result


class NextPackageTest(unittest.TestCase):
    def test_takes_most_frequent_raw_entries(self):
        package = enrich.next_package(lexicon(), size=3)
        self.assertEqual([e["lemma"] for e in package["entries"]], ["casa", "¿qué tal?", "hablar"])
        self.assertEqual(package["language"], "es")

    def test_skips_enriched_and_ends_when_done(self):
        doc = lexicon()
        for entry in doc["entries"]:
            entry["status"] = "deprecated"
        self.assertIsNone(enrich.next_package(doc))


class CheckPackageTest(unittest.TestCase):
    def setUp(self):
        self.doc = lexicon()
        self.package = enrich.next_package(self.doc, size=3)
        self.result = good_result(self.package)

    def check(self):
        return enrich.check_package(self.package, self.result, self.doc)

    def entry(self, lemma: str) -> dict:
        return next(e for e in self.result["entries"] if e["lemma"] == lemma)

    def test_good_result(self):
        errors, warnings = self.check()
        self.assertEqual(errors, [])
        self.assertEqual(warnings, [])

    def test_missing_and_extra_entries(self):
        self.result["entries"].pop()
        self.result["entries"].append(enriched(self.doc["entries"][2], meanings=["schnell"], examples=[]))
        errors, _ = self.check()
        self.assertTrue(any("es-000003: not part of the package" in e for e in errors))
        self.assertTrue(any("es-000001: missing" in e for e in errors))

    def test_frozen_fields(self):
        self.entry("casa")["lemma"] = "caza"
        self.entry("hablar")["rank"] = 1
        errors, _ = self.check()
        self.assertTrue(any("field 'lemma' changed" in e for e in errors))
        self.assertTrue(any("field 'rank' changed" in e for e in errors))

    def test_synonyms_are_not_set_in_packages(self):
        self.entry("casa")["synonyms"] = ["es-000003"]
        errors, _ = self.check()
        self.assertTrue(any("'synonyms'" in e for e in errors))

    def test_still_raw(self):
        entry = self.entry("casa")
        entry["status"] = "raw"
        errors, _ = self.check()
        self.assertTrue(any("status must be" in e for e in errors))

    def test_schema_requires_gender_and_examples(self):
        del self.entry("casa")["gender"]
        del self.entry("hablar")["examples"]
        errors, _ = self.check()
        self.assertTrue(any(e.startswith("schema:") and "gender" in e for e in errors))
        self.assertTrue(any(e.startswith("schema:") and "examples" in e for e in errors))

    def test_schema_rejects_bad_marker(self):
        self.entry("hablar")["examples"][0]["text"] = "Mañana [[hablo]] con el [[jefe]]."
        errors, _ = self.check()
        self.assertTrue(any(e.startswith("schema:") for e in errors))

    def test_deprecated_with_replacement(self):
        entry = self.entry("casa")
        entry.clear()
        entry.update(copy.deepcopy(self.package["entries"][0]), status="deprecated", replacedBy="es-000003")
        self.assertEqual(self.check()[0], [])
        entry["replacedBy"] = "es-000099"
        self.assertTrue(any("P4" in e for e in self.check()[0]))

    def test_plausibility_warnings(self):
        casa = self.entry("casa")
        casa["meanings"] = ["Haus"]
        casa["gender"] = ["masculine"]
        casa["examples"][0]["text"] = "Ayer por la tarde vi una [[casa]] muy bonita y muy grande allí."
        hablar = self.entry("hablar")
        hablar["pos"] = "noun"
        hablar["gender"] = ["masculine"]
        hablar["meanings"] = ["das Sprechen"]
        hablar["examples"] = [
            {"text": "[[Fui]] a casa.", "translation": "Ich ging nach Hause."},
            {"text": "Ella [[habla bien]].", "translation": "Sie spricht gut.", "otherForms": ["Habla bien"]},
            {"text": "[[Hablamos]].", "translation": "Wir [reden]."},
        ]
        errors, warnings = self.check()
        self.assertEqual(errors, [])
        expected = [
            "es-000002: main meaning of a noun without German article",
            "es-000002: gender changed",
            "es-000002 example 1: more than 10 words",
            "es-000001: part of speech changed",
            "es-000001 example 1: marked form 'Fui' does not look like 'hablar'",
            "es-000001 example 2: marked span 'habla bien' has several words",
            "es-000001 example 2: otherForms repeats the marked form",
            "es-000001 example 3: brackets in the translation",
            "es-000001 example 3: the marked span is the whole sentence",
        ]
        for text in expected:
            self.assertTrue(any(w.startswith(text) for w in warnings), f"{text} not in {warnings}")

    def test_phrase_span_shorter_than_phrase(self):
        doc = lexicon()
        package = document([doc["entries"][4]])
        result = document(
            [
                enriched(
                    doc["entries"][4],
                    meanings=["Lust haben zu"],
                    examples=[{"text": "Hoy [[tengo]] ganas de salir.", "translation": "Heute habe ich Lust auszugehen."}],
                )
            ]
        )
        _, warnings = enrich.check_package(package, result, doc)
        self.assertTrue(any("shorter than the phrase" in w for w in warnings))


class MergeAndCrossCheckTest(unittest.TestCase):
    def test_merge_replaces_only_package_entries(self):
        doc = lexicon()
        result = good_result(enrich.next_package(doc, size=3))
        merged = enrich.merge(doc, result)
        self.assertEqual([e["id"] for e in merged["entries"]], [e["id"] for e in doc["entries"]])
        self.assertEqual(enrich.progress(merged), {"raw": 2, "enriched": 3, "deprecated": 0})
        self.assertEqual(doc["entries"][0]["status"], "raw")

    def test_meaning_key(self):
        self.assertEqual(enrich.meaning_key("das Auto"), "auto")
        self.assertEqual(enrich.meaning_key("sich freuen (über)"), "freuen")
        self.assertEqual(enrich.meaning_key("Wie geht's?"), "wie geht's")

    def test_cross_check_p7_and_p8(self):
        doc = document(
            [
                enriched(raw(1, "coche", "noun", 1), gender=["masculine"], meanings=["das Auto", "der Wagen"], examples=[]),
                enriched(raw(2, "auto", "noun", 2), gender=["masculine"], meanings=["das Auto"], examples=[]),
                enriched(raw(3, "rápido", "adjective", 3), meanings=["schnell"], hint="Adjektiv", examples=[]),
                enriched(raw(4, "rápidamente", "adverb", 4), meanings=["schnell"], hint="Adverb", examples=[]),
                raw(5, "carro", "noun", 5),
            ]
        )
        found = enrich.cross_check(doc)
        self.assertIn("P7: same main meaning and hint 'auto': es-000001, es-000002", found)
        self.assertIn("P8: es-000001 and es-000002 share 'auto' but are no synonyms", found)
        self.assertFalse(any(f.startswith("P7") and "schnell" in f for f in found))
        self.assertFalse(any("es-000003" in f for f in found), "different parts of speech are no synonyms")

    def test_p8_only_main_meaning_without_distinguishing_hints(self):
        doc = document(
            [
                enriched(raw(1, "ser", "verb", 1), meanings=["sein"], hint="Eigenschaft", examples=[]),
                enriched(raw(2, "estar", "verb", 2), meanings=["sein"], hint="Zustand", examples=[]),
                enriched(raw(3, "por", "preposition", 3), meanings=["durch", "für"], examples=[]),
                enriched(raw(4, "para", "preposition", 4), meanings=["für"], hint="Zweck", examples=[]),
                enriched(raw(5, "su", "determiner", 5), meanings=["sein"], hint="Possessiv", examples=[]),
            ]
        )
        self.assertEqual([f for f in enrich.cross_check(doc) if f.startswith("P8")], [])
        doc["entries"][0]["synonyms"] = ["es-000002"]
        doc["entries"][1]["hint"] = "umgangssprachlich"
        self.assertFalse(any("es-000002" in f for f in enrich.cross_check(doc)))


class CommandLineTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.data = Path(self.tmp.name)
        (self.data / "lexicon").mkdir()
        self.lexicon_file = self.data / "lexicon" / "es.json"
        self.lexicon_file.write_text(json.dumps(lexicon(), ensure_ascii=False), encoding="utf-8")
        self.work = self.data / "enrichment" / "es"

    def tearDown(self):
        self.tmp.cleanup()

    def run_cli(self, *args: str) -> int:
        return enrich_cli.main([args[0], "--data-dir", str(self.data), "--language", "es", *args[1:]])

    def test_package_round_trip(self):
        self.assertEqual(self.run_cli("next", "--size", "3"), 0)
        package = json.loads((self.work / "package-001.input.json").read_text(encoding="utf-8"))
        self.assertEqual(self.run_cli("next"), 1, "an unmerged package blocks the next one")
        self.assertEqual(self.run_cli("check", "--package", "1"), 1, "output missing")
        output = self.work / "package-001.output.json"
        bad = good_result(package)
        bad["entries"][0]["lemma"] = "caza"
        output.write_text(json.dumps(bad, ensure_ascii=False), encoding="utf-8")
        self.assertEqual(self.run_cli("merge", "--package", "1"), 1)
        self.assertEqual(json.loads(self.lexicon_file.read_text(encoding="utf-8")), lexicon())
        output.write_text(json.dumps(good_result(package), ensure_ascii=False), encoding="utf-8")
        self.assertEqual(self.run_cli("check", "--package", "1"), 0)
        self.assertEqual(self.run_cli("merge", "--package", "1"), 0)
        self.assertEqual(self.run_cli("merge", "--package", "1"), 1, "merged twice")
        merged = json.loads(self.lexicon_file.read_text(encoding="utf-8"))
        self.assertEqual(enrich.progress(merged)["enriched"], 3)
        self.assertIn("1\t", (self.work / "log.tsv").read_text(encoding="utf-8"))
        self.assertEqual(self.run_cli("next"), 0)
        second = json.loads((self.work / "package-002.input.json").read_text(encoding="utf-8"))
        self.assertEqual([e["lemma"] for e in second["entries"]], ["rápido", "tener ganas de"])
        self.assertEqual(self.run_cli("status"), 0)


if __name__ == "__main__":
    unittest.main()
