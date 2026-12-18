"""Tests for the follow-up enrichment with units and inflection (SG-59), run with:

    python -m unittest discover -s tools/lexicon

All data is hand-written. No request leaves the machine: a fake client stands in for the SDK.
"""

from __future__ import annotations

import copy
import io
import json
import tempfile
import unittest
import unittest.mock
from contextlib import redirect_stdout
from pathlib import Path

import enrich_batch
from lexicon_tools import batch, es_forms, label
from tests.test_batch import answer, fake_client, message

CATALOG = json.loads((batch.CATALOG_DIR / "es.catalog.json").read_text(encoding="utf-8"))


def lexicon() -> dict:
    """A lifted lexicon (format version 2) whose enriched entries have no units yet."""
    return {
        "formatVersion": 2,
        "language": "es",
        "variant": "es-ES",
        "entries": [
            {
                "id": "es-000001",
                "status": "enriched",
                "kind": "word",
                "lemma": "hablar",
                "pos": "verb",
                "rank": 20,
                "meanings": ["sprechen"],
                "examples": [{"text": "Mañana [[hablo]] con el jefe.", "translation": "Morgen spreche ich mit dem Chef."}],
            },
            {
                "id": "es-000002",
                "status": "enriched",
                "kind": "word",
                "lemma": "casa",
                "pos": "noun",
                "rank": 10,
                "gender": ["feminine"],
                "meanings": ["das Haus"],
                "examples": [{"text": "Mi [[casa]] es pequeña.", "translation": "Mein Haus ist klein."}],
            },
            {"id": "es-000003", "status": "enriched", "kind": "phrase", "lemma": "¿qué tal?", "rank": 15,
             "meanings": ["wie geht's?"], "examples": []},
            {
                "id": "es-000004",
                "status": "enriched",
                "kind": "word",
                "lemma": "pequeño",
                "pos": "adjective",
                "rank": 30,
                "meanings": ["klein"],
                "examples": [{"text": "El perro es [[pequeño]].", "translation": "Der Hund ist klein."}],
            },
            {"id": "es-000005", "status": "raw", "kind": "word", "lemma": "perro", "pos": "noun", "rank": 40},
        ],
    }


def good_answer() -> dict:
    return {
        "entries": [
            {
                "id": "es-000002",
                "inflection": {"paradigm": "noun"},
                "units": [["es.satz.aussage", "es.det.possessiv", "es.verb.ser", "es.adj.kongruenz"]],
            },
            {
                "id": "es-000001",
                "inflection": {"paradigm": "ar"},
                "units": [["es.satz.aussage", "es.praes.ar", "es.nomen.genus-artikel"]],
            },
            {
                "id": "es-000004",
                "inflection": {"paradigm": "adjective"},
                "units": [["es.satz.aussage", "es.nomen.genus-artikel", "es.verb.ser", "es.adj.kongruenz"]],
            },
        ]
    }


def package() -> dict:
    return label.next_packages(lexicon(), set())[0]


def item(data: dict, entry_id: str) -> dict:
    return next(i for i in data["entries"] if i["id"] == entry_id)


class PackageTest(unittest.TestCase):
    def test_next_packages_takes_enriched_entries_without_labels_by_rank(self):
        packages = label.next_packages(lexicon(), set(), size=2)
        self.assertEqual([[e["id"] for e in p["entries"]] for p in packages],
                         [["es-000002", "es-000001"], ["es-000004"]])
        self.assertEqual(packages[0]["formatVersion"], 2)

    def test_next_packages_skips_busy_and_complete_entries(self):
        document = lexicon()
        done, _ = label.apply_answer(package(), good_answer())
        document["entries"][1] = item(done, "es-000002")
        ids = [e["id"] for e in label.next_packages(document, {"es-000004"})[0]["entries"]]
        self.assertEqual(ids, ["es-000001"])

    def test_needs_labels(self):
        entries = {e["id"]: e for e in lexicon()["entries"]}
        self.assertTrue(label.needs_labels(entries["es-000001"]))
        self.assertFalse(label.needs_labels(entries["es-000003"]), "phrase without sentences")
        self.assertFalse(label.needs_labels(entries["es-000005"]), "raw")
        verb = copy.deepcopy(entries["es-000001"])
        verb["examples"][0]["units"] = ["es.satz.aussage"]
        self.assertTrue(label.needs_labels(verb), "inflection still missing")

    def test_phrases(self):
        document = lexicon()
        document["entries"] += [
            {"id": "es-000007", "status": "raw", "kind": "phrase", "lemma": "no sé", "rank": 50,
             "alternatives": ["yo no sé"]},
            {"id": "es-000008", "status": "deprecated", "kind": "phrase", "lemma": "qué va", "rank": 60},
        ]
        self.assertEqual(label.phrases(document), ["no sé", "yo no sé", "¿qué tal?"], "raw too, like the cross-check")


class ApplyAnswerTest(unittest.TestCase):
    def test_good_answer(self):
        result, errors = label.apply_answer(package(), good_answer())
        self.assertEqual(errors, [])
        verb = item(result, "es-000001")
        self.assertEqual(verb["inflection"], {"paradigm": "ar"})
        self.assertEqual(verb["examples"][0]["units"], ["es.satz.aussage", "es.praes.ar", "es.nomen.genus-artikel"])
        self.assertEqual(label.without_labels(verb), item(package(), "es-000001"))
        self.assertNotIn("units", item(package(), "es-000001")["examples"][0], "input stays unchanged")

    def test_answer_must_fit_the_package(self):
        bad = good_answer()
        bad["entries"][0]["units"] = []
        bad["entries"][1]["meanings"] = ["reden"]
        bad["entries"][2]["inflection"] = "adjective"
        bad["entries"].append({"id": "es-000099", "units": []})
        bad["entries"].append(copy.deepcopy(bad["entries"][1]))
        _, errors = label.apply_answer(package(), bad)
        self.assertEqual(
            errors,
            [
                "es-000002: 0 unit lists for 1 example sentence(s)",
                "es-000001: unknown fields ['meanings']",
                "es-000004: inflection is no object",
                "es-000099: not part of the package",
                "es-000001: appears twice",
            ],
        )
        missing = {"entries": good_answer()["entries"][:2]}
        self.assertEqual(label.apply_answer(package(), missing)[1], ["es-000004: missing in the answer"])
        self.assertEqual(label.apply_answer(package(), {"entries": {}})[1], ["'entries' is not a list"])
        nested = good_answer()
        nested["entries"][0]["units"] = ["es.satz.aussage"]
        self.assertEqual(label.apply_answer(package(), nested)[1], ["es-000002: units must be lists of unit ids"])


class CheckResultTest(unittest.TestCase):
    def result(self, change=None) -> dict:
        data = good_answer()
        if change:
            change(data)
        result, errors = label.apply_answer(package(), data)
        self.assertEqual(errors, [])
        return result

    def test_good_result(self):
        errors, warnings = label.check_result(lexicon(), self.result(), CATALOG)
        self.assertEqual(errors, [])
        self.assertTrue(all(w.startswith("es-000001") for w in warnings), warnings)

    def test_only_units_and_inflection_may_change(self):
        result = self.result()
        result["entries"][0]["meanings"] = ["das Heim"]
        errors, _ = label.check_result(lexicon(), result, CATALOG)
        self.assertEqual(errors, ["es-000002: changed beyond units and inflection"])

    def test_missing_unit_is_p11(self):
        def drop(data):
            item(data, "es-000001")["units"] = [["es.satz.aussage", "es.nomen.genus-artikel"]]

        errors, _ = label.check_result(lexicon(), self.result(drop), CATALOG)
        self.assertEqual(len(errors), 1)
        self.assertIn("es-000001 example 0: P11: es.praes.ar recognised at 'hablo', but not labelled", errors[0])

    def test_unknown_unit_is_p10_and_missing_inflection_an_error(self):
        def spoil(data):
            item(data, "es-000004")["units"] = [["es.satz.aussage", "es.erfunden"]]
            del item(data, "es-000001")["inflection"]

        errors, _ = label.check_result(lexicon(), self.result(spoil), CATALOG)
        self.assertIn("P10: es-000004 example 0: unit es.erfunden is not an active unit of the catalog", errors)
        self.assertIn("es-000001: enriched verb without inflection (doc-7 F10)", errors)

    def test_unexplained_form_is_p12(self):
        def spoil(data):
            item(data, "es-000001")["inflection"] = {"paradigm": "ar", "forms": {"pres.1sg": "hablito"}}

        errors, _ = label.check_result(lexicon(), self.result(spoil), CATALOG)
        self.assertTrue(any(e.startswith("es-000001 hablar: P12") for e in errors), errors)

    def test_others_give_form_tables(self):
        document = lexicon()
        document["entries"].append(
            {"id": "es-000006", "status": "enriched", "kind": "word", "lemma": "ir", "pos": "verb", "rank": 5,
             "meanings": ["gehen"],
             "examples": [{"text": "Mañana [[voy]] a casa.", "translation": "Morgen gehe ich nach Hause."}]}
        )
        ir = {"formatVersion": 2, "language": "es", "variant": "es-ES", "entries": [copy.deepcopy(document["entries"][-1])]}
        ir["entries"][0]["inflection"] = copy.deepcopy(es_forms.BUILTIN_VERBS["ir"])
        ir["entries"][0]["examples"][0]["units"] = ["es.satz.aussage", "es.verb.ir"]
        errors, _ = label.check_result(document, ir, CATALOG, [self.result()])
        self.assertEqual(errors, [])


class PromptTest(unittest.TestCase):
    def test_label_request(self):
        request = batch.build_request("es", "label", 3, package(), ["¿qué tal?"])
        self.assertEqual(request["custom_id"], "es-label-003")
        self.assertEqual(batch.parse_custom_id("es-label-003"), ("es", "label", 3))
        text = request["params"]["messages"][0]["content"]
        self.assertIn("- ¿qué tal?", text)
        self.assertIn('"id": "es-000002"', text)
        system = request["params"]["system"]
        self.assertIn("Kennzeichnung und Formangaben", system[0]["text"])
        self.assertIn('"baseUnit": "es.satz.aussage"', system[3]["text"])
        self.assertIn("## G11 ", system[4]["text"])
        self.assertNotIn("## G13 ", system[4]["text"])
        self.assertIn("Nachanreicherung", system[-1]["text"])
        self.assertEqual(system[-1]["cache_control"], {"type": "ephemeral"})

    def test_swedish_prompt_has_no_catalog(self):
        system = batch.system_blocks("sv", "enrich")
        self.assertEqual(len(system), 4)
        self.assertNotIn("Katalog", "".join(block["text"][:40] for block in system))

    def test_grammar_sections(self):
        text = "# Titel\n\n## G1 – Eins\na\n\n---\n\n## G2 – Zwei\nb\n\n## G11 – Elf\nc\n"
        self.assertEqual(batch.grammar_sections(text, ("G1", "G11")), "## G1 – Eins\na\n\n## G11 – Elf\nc")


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

    def run_tool(self, *args, client=None) -> tuple[int, str]:
        out = io.StringIO()
        with redirect_stdout(out):
            code = enrich_batch.main([args[0], "--data-dir", str(self.data), "--language", "es", *args[1:]], client)
        return code, out.getvalue()

    def test_full_cycle(self):
        code, out = self.run_tool("prepare", "--kind", "label", "--size", "2")
        self.assertEqual(code, 0)
        self.assertIn("label package 2: 1 entries, 1 sentences", out)
        self.run_tool("submit", "--kind", "label", "--dry-run")
        dry = json.loads((self.work / "dry-run-label.json").read_text(encoding="utf-8"))
        self.assertEqual([r["custom_id"] for r in dry], ["es-label-001", "es-label-002"])

        def respond(custom_id, params):
            if custom_id == "es-label-002":
                return message(answer({"entries": [{"id": "es-000004"}]}))
            sent = json.loads(params["messages"][0]["content"].split("```json\n", 1)[1].rsplit("\n```", 1)[0])
            ids = {e["id"] for e in sent["entries"]}
            return message(answer({"entries": [i for i in good_answer()["entries"] if i["id"] in ids]}, "Bericht"))

        client = fake_client(respond)
        self.run_tool("submit", "--kind", "label", client=client)
        code, out = self.run_tool("collect", client=client)
        self.assertEqual(code, 1, "package 2 failed")
        self.assertIn("label package 1: 0 errors", out)
        self.assertIn("es-000004: no unit lists for 1 example sentence(s)", out)
        self.assertTrue((self.work / "label-001.output.json").is_file())
        self.assertIn("Bericht", (self.work / "label-001.notes.md").read_text(encoding="utf-8"))
        self.assertFalse((self.work / "label-002.output.json").is_file())

        code, out = self.run_tool("status")
        self.assertIn("label labelled: [1]", out)
        self.assertIn("label open: [2]", out)

        self.run_tool("submit", "--kind", "label", client=client)
        self.assertEqual([r["custom_id"] for r in client.messages.batches.created[-1]], ["es-label-002"])

        code, out = self.run_tool("merge", "--kind", "label")
        self.assertEqual(code, 0)
        merged = json.loads(self.lexicon_file.read_text(encoding="utf-8"))
        self.assertEqual(merged["entries"][0]["inflection"], {"paradigm": "ar"})
        self.assertNotIn("inflection", merged["entries"][3])
        self.assertIn("1\t", (self.work / "label-log.tsv").read_text(encoding="utf-8"))
        self.assertIn("label merged: [1]", self.run_tool("status")[1])

    def test_merge_refuses_errors_until_fixed_by_hand(self):
        self.run_tool("prepare", "--kind", "label")
        wrong = good_answer()
        item(wrong, "es-000001")["units"] = [["es.satz.aussage"]]
        client = fake_client(lambda custom_id, params: message(answer(wrong)))
        self.run_tool("submit", "--kind", "label", client=client)
        code, out = self.run_tool("collect", client=client)
        self.assertEqual(code, 0)
        self.assertIn("label package 1: 2 errors", out)
        code, out = self.run_tool("merge", "--kind", "label")
        self.assertEqual(code, 1)
        self.assertIn("not merged", out)
        self.assertEqual(json.loads(self.lexicon_file.read_text(encoding="utf-8")), lexicon())

        output_file = self.work / "label-001.output.json"
        fixed = json.loads(output_file.read_text(encoding="utf-8"))
        item(fixed, "es-000001")["examples"][0]["units"] = ["es.satz.aussage", "es.praes.ar", "es.nomen.genus-artikel"]
        output_file.write_text(json.dumps(fixed, ensure_ascii=False), encoding="utf-8")
        self.assertEqual(self.run_tool("check", "--kind", "label")[0], 0)
        self.assertEqual(self.run_tool("merge", "--kind", "label")[0], 0)

    def test_prepare_needs_format_version_2(self):
        old = lexicon()
        old["formatVersion"] = 1
        self.lexicon_file.write_text(json.dumps(old), encoding="utf-8")
        with redirect_stdout(io.StringIO()), unittest.mock.patch("sys.stderr", io.StringIO()):
            code = enrich_batch.main(["prepare", "--data-dir", str(self.data), "--language", "es", "--kind", "label"])
        self.assertEqual(code, 1)

    def test_check_only_for_labels(self):
        with unittest.mock.patch("sys.stderr", io.StringIO()):
            self.assertEqual(self.run_tool("check", "--kind", "enrich")[0], 1)


if __name__ == "__main__":
    unittest.main()
