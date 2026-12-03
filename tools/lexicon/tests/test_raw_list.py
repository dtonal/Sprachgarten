"""Tests for the raw list build (SG-10.3), run with:

    python -m unittest discover -s tools/lexicon

The fixtures are hand-written and only imitate the structure of ELELex and the Kelly list.
"""

from __future__ import annotations

import copy
import tempfile
import unittest
from pathlib import Path

import build_raw
from lexicon_tools import curation, elelex, kelly, validate
from lexicon_tools.build import assign_ids, rank_candidates
from lexicon_tools.model import BuildError, Candidate

HERE = Path(__file__).resolve().parent
FIXTURES = HERE / "fixtures"
CURATION_DIR = HERE.parent / "curation"


def word(lemma: str, pos: str, freq: float, **kwargs) -> Candidate:
    return Candidate(lemma=lemma, kind="word", pos=pos, freq=freq, **kwargs)


def by_lemma(entries: list[dict]) -> dict[str, dict]:
    return {e["lemma"]: e for e in entries}


class ElelexTest(unittest.TestCase):
    def test_map_tag(self):
        self.assertEqual(elelex.map_tag("NCF"), ("noun", {"feminine"}, None))
        self.assertEqual(elelex.map_tag("NCC"), ("noun", {"masculine", "feminine"}, None))
        self.assertEqual(elelex.map_tag("NCf")[0], "noun")
        self.assertEqual(elelex.map_tag("VS")[0], "verb")
        self.assertEqual(elelex.map_tag("PD0")[0], "pronoun")
        self.assertEqual(elelex.map_tag("DA")[0], elelex.ARTICLE)
        self.assertEqual(elelex.map_tag("I")[0], "interjection")
        self.assertEqual(elelex.map_tag("NP0")[2], "proper name")
        self.assertEqual(elelex.map_tag("NCM, NP0")[2], "malformed tag")
        self.assertEqual(elelex.map_tag("billete")[2], "unknown tag")

    def test_read(self):
        candidates, rejected = elelex.read(FIXTURES / "ELELex-sample.tsv")
        reasons = dict(rejected)
        self.assertEqual(reasons["españa"], "proper name")
        self.assertEqual(reasons["de acuerdo"], "multiword unit")
        self.assertEqual(reasons["billete"], "unknown tag")
        hablar = next(c for c in candidates if c.lemma == "hablar")
        self.assertEqual((hablar.pos, hablar.freq, hablar.level), ("verb", 250.0, "A1"))
        zumo = next(c for c in candidates if c.lemma == "zumo")
        self.assertEqual(zumo.level, "B1")


class KellyTest(unittest.TestCase):
    def test_split_remark(self):
        self.assertEqual(kelly.split_remark("idag (el. i dag)"), ("idag", ["i dag"]))
        self.assertEqual(kelly.split_remark("och (vardagl. å; förk. o.)"), ("och", []))
        self.assertEqual(kelly.split_remark("far (el. fader, vardagl. farsa)"), ("far", ["fader"]))
        self.assertEqual(
            kelly.split_remark("i alla fall (el. iallafall; förk. iaf)"),
            ("i alla fall", ["iallafall"]),
        )
        self.assertEqual(kelly.split_remark("så länge (som)"), ("så länge", []))
        self.assertEqual(kelly.split_remark("hus"), ("hus", []))

    def test_read(self):
        candidates, rejected = kelly.read(FIXTURES / "kelly-sample.xml")
        reasons = dict(rejected)
        self.assertEqual(reasons["fem"], "added by hand without frequency")
        self.assertEqual(reasons["Stockholm"], "proper name")
        found = {(c.lemma, c.pos): c for c in candidates}
        self.assertEqual(found[("hus", "noun")].gender, {"neuter"})
        self.assertEqual(found[("lag", "noun")].gender, {"common", "neuter"})
        self.assertEqual(found[("en", elelex.ARTICLE)].kind, "word")
        self.assertEqual(found[("bry sig", "verb")].kind, "word")
        self.assertEqual(found[("i alla fall", None)].kind, "phrase")
        self.assertEqual(found[("i alla fall", None)].level, "A2")
        self.assertEqual(found[("och", "conjunction")].freq, 900.5)


class RankTest(unittest.TestCase):
    def test_filters_artefacts(self):
        candidates = [
            word("casa", "noun", 10),
            word("año2000", "noun", 9),
            word("sr.", "noun", 8),
            word("Europa", "noun", 7),
            word("b", "noun", 6),
            word("y", "conjunction", 5),
            word("el", elelex.ARTICLE, 50),
        ]
        ranked, report = rank_candidates(candidates, curation.Curation())
        self.assertEqual([c.lemma for c in ranked], ["casa", "y"])
        self.assertEqual(sum(report.rejected.values()), 5)

    def test_merges_readings_and_drops_minor_ones(self):
        candidates = [
            word("casa", "noun", 300, gender={"feminine"}),
            word("casa", "noun", 5, gender={"masculine"}),
            word("este", "determiner", 200),
            word("este", "pronoun", 60),
            word("de", "preposition", 800),
            word("de", "noun", 1),
        ]
        ranked, report = rank_candidates(candidates, curation.Curation())
        result = {c.lemma: c for c in ranked}
        self.assertEqual(set(result), {"casa", "este", "de"})
        self.assertEqual(result["casa"].freq, 305)
        self.assertEqual(result["casa"].main_genders(0.2), {"feminine"})
        self.assertEqual(result["este"].pos, "determiner")
        self.assertEqual(result["este"].freq, 260)
        self.assertEqual(report.minor_readings, ["de/noun"])

    def test_maximum_instead_of_sum(self):
        candidates = [word("sedan", "adverb", 120), word("sedan", "adverb", 110)]
        ranked, _ = rank_candidates(candidates, curation.Curation(), sum_frequencies=False)
        self.assertEqual(ranked[0].freq, 120)

    def test_cut_and_ranks(self):
        candidates = [word(f"w{chr(97 + i)}", "noun", 100 - i) for i in range(5)]
        ranked, report = rank_candidates(candidates, curation.Curation(), limit=3)
        self.assertEqual([(c.lemma, c.rank) for c in ranked], [("wa", 1), ("wb", 2), ("wc", 3)])
        self.assertEqual(report.candidates_after_filter, 5)

    def test_curation_rules(self):
        rules = curation.parse(
            "# comment\n"
            "drop\tcarro\tnoun\tLatin American\n"
            "note\tacá\tadverb\tIn Spanien meist: aquí\n"
            "add\t¿qué tal?\tphrase\t60\n"
            "add\tfin de semana\tnoun:masculine\t400\n",
            "es",
        )
        candidates = [word("carro", "noun", 20), word("acá", "adverb", 10), word("coche", "noun", 30)]
        ranked, _ = rank_candidates(candidates, rules)
        result = {c.lemma: c for c in ranked}
        self.assertNotIn("carro", result)
        self.assertEqual(result["acá"].usage_note, "In Spanien meist: aquí")
        self.assertEqual(result["¿qué tal?"].kind, "phrase")
        self.assertEqual(result["¿qué tal?"].rank, 60)
        self.assertEqual(result["fin de semana"].gender, {"masculine"})
        self.assertEqual([c.lemma for c in ranked][:2], ["coche", "acá"])

    def test_drop_without_match_fails(self):
        rules = curation.parse("drop\tcarro\tnoun\tLatin American\n", "es")
        with self.assertRaises(BuildError):
            rank_candidates([word("coche", "noun", 1)], rules)

    def test_addition_already_in_list_fails(self):
        rules = curation.parse("add\tcoche\tnoun\t10\n", "es")
        with self.assertRaises(BuildError):
            rank_candidates([word("coche", "noun", 1)], rules)


class CurationTest(unittest.TestCase):
    def test_invalid_rules(self):
        for text in (
            "drop\tcasa\n",
            "add\tcasa\tnoun\tzero\n",
            "add\tcasa\tnoun:neuter\t5\n",
            "add\tcasa\tverb:masculine\t5\n",
            "note\tcasa\t*\tnote\n",
            "keep\tcasa\tnoun\tx\n",
            "drop\tcasa\tnoun\tx\ndrop\tcasa\tnoun\ty\n",
        ):
            with self.subTest(text=text), self.assertRaises(BuildError):
                curation.parse(text, "es")

    def test_repository_curation_files_parse(self):
        for language in ("es", "sv"):
            rules = curation.load(CURATION_DIR / f"{language}.tsv", language)
            self.assertTrue(rules.additions)
            phrases = [a for a in rules.additions if a.kind == "phrase"]
            self.assertGreaterEqual(len(phrases), 80)


class AssignIdsTest(unittest.TestCase):
    def setUp(self):
        self.built = [
            word("casa", "noun", 10, rank=1, gender={"feminine"}),
            word("hablar", "verb", 5, rank=2),
        ]

    def test_new_ids_follow_rank(self):
        entries, _ = assign_ids("es", self.built, [])
        self.assertEqual([(e["id"], e["lemma"]) for e in entries], [("es-000001", "casa"), ("es-000002", "hablar")])
        self.assertEqual(entries[0]["gender"], ["feminine"])

    def test_ids_are_stable_and_nothing_is_deleted(self):
        first, _ = assign_ids("es", self.built, [])
        enriched = copy.deepcopy(first)
        enriched[1].update(status="enriched", meanings=["sprechen"], examples=[])
        rebuilt = [word("hablar", "verb", 5, rank=7), word("coche", "noun", 3, rank=8)]
        entries, messages = assign_ids("es", rebuilt, enriched)
        result = by_lemma(entries)
        self.assertEqual(result["hablar"]["id"], "es-000002")
        self.assertEqual(result["hablar"]["meanings"], ["sprechen"])
        self.assertEqual(result["hablar"]["rank"], 7)
        self.assertEqual(result["casa"]["status"], "deprecated")
        self.assertEqual(result["coche"]["id"], "es-000003")
        self.assertTrue(any("deprecated" in m for m in messages))

    def test_changed_part_of_speech_keeps_id(self):
        first, _ = assign_ids("es", self.built, [])
        first[1]["pos"] = "noun"
        entries, _ = assign_ids("es", self.built, first)
        self.assertEqual(by_lemma(entries)["hablar"]["id"], "es-000002")
        self.assertEqual(by_lemma(entries)["hablar"]["pos"], "verb")

    def test_deprecated_entry_is_not_reactivated(self):
        first, _ = assign_ids("es", self.built, [])
        first[0]["status"] = "deprecated"
        entries, _ = assign_ids("es", self.built, first)
        casas = [e for e in entries if e["lemma"] == "casa"]
        self.assertEqual([(e["id"], e["status"]) for e in casas], [("es-000001", "deprecated"), ("es-000003", "raw")])


class BuildDocumentTest(unittest.TestCase):
    def build(self, language: str, source: str, rules: str, existing=None) -> tuple[dict, list[str]]:
        with tempfile.TemporaryDirectory() as tmp:
            curation_file = Path(tmp) / f"{language}.tsv"
            curation_file.write_text(rules, encoding="utf-8")
            return build_raw.build_document(language, FIXTURES / source, curation_file, existing, limit=5)

    def test_spanish(self):
        document, report = self.build("es", "ELELex-sample.tsv", "drop\tcarro\tnoun\tLatin American\n")
        self.assertEqual(validate.check(document), ([], []))
        active = by_lemma(document["entries"])
        self.assertEqual(list(active), ["de", "y", "casa", "este", "hablar"])
        self.assertEqual(active["casa"]["gender"], ["feminine"])
        self.assertEqual(document["sources"][0]["name"], "ELELex")
        self.assertTrue(any("proper name" in line for line in report))

    def test_swedish_and_rebuild(self):
        rules = "add\thur mår du?\tphrase\t80\n"
        document, _ = self.build("sv", "kelly-sample.xml", rules)
        self.assertEqual(validate.check(document), ([], []))
        entries = by_lemma(document["entries"])
        self.assertEqual(entries["idag"]["alternatives"], ["i dag"])
        self.assertEqual(entries["i alla fall"]["kind"], "phrase")
        self.assertNotIn("pos", entries["i alla fall"])
        self.assertEqual(entries["hur mår du?"]["rank"], 80)
        rebuilt, _ = self.build("sv", "kelly-sample.xml", rules, existing=document)
        self.assertEqual(rebuilt["entries"], document["entries"])


class ValidateTest(unittest.TestCase):
    def test_detects_duplicate_ids_and_nfc(self):
        entry = {"id": "es-000001", "status": "raw", "kind": "word", "lemma": "café", "pos": "noun", "rank": 1}
        document = {"formatVersion": 1, "language": "es", "variant": "es-ES", "entries": [entry, dict(entry)]}
        errors, warnings = validate.check(document)
        self.assertTrue(any(e.startswith("P1") for e in errors))
        self.assertTrue(any(e.startswith("P5") for e in errors))
        self.assertEqual(warnings, ["P9: entries from a source but no 'sources'"])

    def test_examples_are_valid(self):
        import json

        for language in ("es", "sv"):
            path = HERE.parent / "examples" / f"{language}.example.json"
            errors, _ = validate.check(json.loads(path.read_text(encoding="utf-8")))
            self.assertEqual(errors, [])


if __name__ == "__main__":
    unittest.main()
