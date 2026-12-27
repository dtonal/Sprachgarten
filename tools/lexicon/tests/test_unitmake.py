"""Tests for making intro cards and sentences per unit (SG-60, doc-11 G10.3), run with:

    python -m unittest discover -s tools/lexicon

No request leaves the machine: a fake client stands in for the Anthropic SDK.
"""

from __future__ import annotations

import copy
import io
import json
import tempfile
import unittest
from contextlib import redirect_stdout
from pathlib import Path

import units_batch
from lexicon_tools import batch, unitmake
from tests.test_batch import answer, fake_client, message

CATALOG_FILE = Path(__file__).resolve().parents[1] / "grammar" / "es.catalog.json"
BASE = "es.satz.aussage"
AR = "es.praes.ar"


def word(number: int, lemma: str, pos: str, meaning: str, **inflection) -> dict:
    entry = {
        "id": f"es-{number:06d}",
        "status": "enriched",
        "kind": "word",
        "lemma": lemma,
        "pos": pos,
        "rank": number,
        "meanings": [meaning],
    }
    if inflection:
        entry["inflection"] = inflection
    return entry


def lexicon() -> dict:
    return {
        "formatVersion": 2,
        "language": "es",
        "variant": "es-ES",
        "entries": [
            word(1, "hablar", "verb", "sprechen", paradigm="ar"),
            word(2, "trabajar", "verb", "arbeiten", paradigm="ar"),
            word(3, "cantar", "verb", "singen", paradigm="ar"),
            word(4, "casa", "noun", "das Haus", paradigm="noun"),
            word(5, "comer", "verb", "essen", paradigm="er"),
            {"id": "es-000007", "status": "enriched", "kind": "phrase", "lemma": "por favor", "rank": 7,
             "meanings": ["bitte"]},
            {"id": "es-000008", "status": "raw", "kind": "word", "lemma": "bailar", "pos": "verb", "rank": 8},
        ],
    }


SUBJECTS = [("Yo", "o"), ("Tú", "as"), ("Ana", "a"), ("Nosotros", "amos"), ("Vosotros", "áis"), ("Ellos", "an")]


def ar_sentence(subject: str, stem: str, ending: str, place: str) -> dict:
    form = f"{stem}{ending}"
    return {
        "text": f"{subject} [[{form}]] {place}.",
        "translation": "-",
        "units": [BASE, AR],
    }


def good_item() -> dict:
    """A made unit for es.praes.ar that passes the automatic check without errors."""
    sentences = [
        ar_sentence(subject, stem, ending, place)
        for stem in ("habl", "trabaj", "cant")
        for (subject, ending), place in zip(SUBJECTS, ["en Madrid", "en casa", "con Pedro", "hoy", "mucho", "bien"])
    ][:17]
    return {
        "unit": AR,
        "card": {
            "status": "draft",
            "rule": "Verben auf -ar ersetzen -ar durch die Endung der Person.",
            "table": {
                "header": ["Person", "Endung", "hablar"],
                "rows": [["yo", "-o", "hablo"], ["tú", "-as", "hablas"], ["él, ella, usted", "-a", "habla"]],
            },
            "examples": [ar_sentence("Yo", "habl", "o", "en Madrid"), ar_sentence("Ellos", "trabaj", "an", "en casa")],
        },
        "sentences": sentences,
    }


class ContextTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.catalog = json.loads(CATALOG_FILE.read_text(encoding="utf-8"))
        cls.context = unitmake.Context.load("es", cls.catalog, lexicon())

    def test_catalog_examples_come_from_doc11(self):
        self.assertEqual(len(self.context.examples), len(self.catalog["units"]))
        self.assertEqual(self.context.examples["es.neg.no"], "Mi vecino no fuma.")

    def test_allowed_units_for_card_and_sentences(self):
        self.assertEqual(self.context.card_units("es.neg.no"), [BASE, "es.verb.ser", AR, "es.neg.no"])
        self.assertEqual(
            self.context.sentence_units("es.neg.no"), [BASE, "es.nomen.genus-artikel", "es.verb.ser", AR, "es.neg.no"]
        )

    def test_input_names_prerequisites_and_forms(self):
        unit_input = self.context.build_input("es.praes.er-ir")
        self.assertEqual(unit_input["unit"]["ladder"], "form")
        self.assertEqual([p["id"] for p in unit_input["prerequisites"]], [BASE, AR])
        self.assertEqual(unit_input["forms"][0]["lemma"], "comer")
        self.assertEqual(unit_input["forms"][0]["cells"]["pres.1pl"], "comemos")
        self.assertEqual(unit_input["phrases"], ["por favor"])
        self.assertEqual(self.context.build_input("es.neg.no")["forms"], [], "syntax units have no cells")

    def test_requests_share_the_system_prompt(self):
        unit_input = self.context.build_input(AR)
        make = unitmake.build_request(self.context, "make", unit_input)
        review = unitmake.build_request(self.context, "review", unit_input, good_item())
        self.assertEqual(make["custom_id"], "es-unitmake-004")
        self.assertEqual(review["custom_id"], "es-unitreview-004")
        self.assertEqual(make["params"]["max_tokens"], unitmake.UNIT_MAX_TOKENS)
        default = batch.SETTINGS[("units", "review")]
        self.assertEqual((review["params"]["model"], review["params"]["output_config"]["effort"]),
                         (default.model, default.effort))
        cheap = unitmake.build_request(self.context, "make", unit_input, use=batch.Setting("claude-sonnet-5-6", "low"))
        self.assertEqual((cheap["params"]["model"], cheap["params"]["output_config"]), ("claude-sonnet-5-6", {"effort": "low"}))
        system = "\n".join(block["text"] for block in make["params"]["system"])
        self.assertIn("Arbeitsanweisung: Einführungskarte und Sätze je Einheit", system)
        self.assertIn("## Kennzeichnung und Formangaben", system)
        self.assertIn("hablar (verb): sprechen", system)
        self.assertIn("por favor (Wendung): bitte", system)
        self.assertNotIn("bailar", system, "raw entries are not in the word list")
        self.assertIn("cache_control", make["params"]["system"][-1])
        self.assertIn("Aufgabe: Prüfung", review["params"]["system"][-1]["text"])
        self.assertIn('"rule"', review["params"]["messages"][0]["content"])
        self.assertEqual(unitmake.parse_custom_id("es-unitreview-004"), ("es", "review", 4))
        with self.assertRaises(ValueError):
            unitmake.parse_custom_id("es-enrich-004")


class AnswerTest(unittest.TestCase):
    def test_read_item_sets_draft_and_checks_the_unit(self):
        made = good_item()
        made["card"]["status"] = "reviewed"
        self.assertEqual(unitmake.read_item(made, AR)["card"]["status"], "draft")
        with self.assertRaises(unitmake.ResponseError):
            unitmake.read_item(made, "es.neg.no")

    def test_apply_corrections(self):
        item = good_item()
        card = copy.deepcopy(item["card"])
        card["status"] = "reviewed"
        card["rule"] = "Neue Regel."
        sentence = {**item["sentences"][2], "translation": "Ana singt."}
        corrected, applied, problems = unitmake.apply_corrections(
            item,
            [
                {"where": "card", "reason": "Regel unklar", "value": card},
                {"where": "sentence 2", "reason": "Übersetzung", "value": sentence},
                {"where": "sentence 99", "reason": "x", "value": sentence},
                {"where": "card", "reason": "ohne Wert"},
            ],
        )
        self.assertEqual(corrected["card"]["rule"], "Neue Regel.")
        self.assertEqual(corrected["card"]["status"], "draft", "the review cannot release a card")
        self.assertEqual(corrected["sentences"][2]["translation"], "Ana singt.")
        self.assertEqual([a["where"] for a in applied], ["card", "sentence 2"])
        self.assertEqual(len(problems), 2)
        self.assertEqual(item["card"]["rule"], good_item()["card"]["rule"], "the input stays unchanged")
        self.assertEqual(unitmake.apply_corrections(item, None)[2], ["'corrections' is not a list"])


class CheckTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.catalog = json.loads(CATALOG_FILE.read_text(encoding="utf-8"))
        cls.context = unitmake.Context.load("es", cls.catalog, lexicon())

    def check(self, item: dict, unit_id: str = AR) -> tuple[list[str], list[str]]:
        return unitmake.check_item(item, self.context, unit_id)

    def test_a_good_unit_has_no_errors(self):
        errors, warnings = self.check(good_item())
        self.assertEqual(errors, [])
        self.assertFalse([w for w in warnings if "outside the start package" in w], warnings)

    def test_schema_errors_stop_the_check(self):
        item = good_item()
        del item["card"]["rule"]
        errors, warnings = self.check(item)
        self.assertTrue(errors)
        self.assertEqual(warnings, [])
        self.assertEqual(self.check(good_item(), "es.neg.no")[0], [f"entry is for unit {AR!r}, not es.neg.no"])

    def test_card_rules(self):
        item = good_item()
        item["card"]["status"] = "reviewed"
        item["card"]["rule"] = "Eins. Zwei, z. B. hablo. Drei! Vier?"
        item["card"]["table"]["rows"][0].append("extra")
        item["card"]["table"]["header"][0] = "*Person*"
        errors, warnings = self.check(item)
        self.assertIn(f"{AR} card: status must be draft, only the developer sets reviewed", errors)
        self.assertIn(f"{AR} card: rule has 4 sentences, at most 3", errors)
        self.assertIn(f"{AR} card: table rows and header differ in length [3, 4]", errors)
        self.assertTrue(any("markup characters" in w for w in warnings))

    def test_number_of_sentences_and_duplicates(self):
        item = good_item()
        item["sentences"] = item["sentences"][:13] + [item["sentences"][0]]
        errors, warnings = self.check(item)
        self.assertIn(f"{AR}: 14 sentences, at least 15", errors)
        self.assertTrue(any("sentence 13: same sentence twice" in e for e in errors))
        item = good_item()
        item["sentences"] = item["sentences"] * 2
        self.assertTrue(any("34 sentences, at most 20" in w for w in self.check(item)[1]))

    def test_vocabulary_length_and_marking(self):
        item = good_item()
        item["sentences"][0] = {
            "text": "Yo [[bailo]] en Madrid con Pedro y con Ana hoy por la tarde.",
            "translation": "-",
            "units": [BASE, AR],
        }
        _, warnings = self.check(item)
        self.assertTrue(any("sentence 0: 13 words, at most 10" in w for w in warnings))
        self.assertTrue(any("sentence 0: words outside the start package" in w and "'bailo'" in w for w in warnings))
        self.assertTrue(any("sentence 0: marked 'bailo' is not a form of the unit" in w for w in warnings))

    def test_unit_violations_are_errors_although_the_card_is_a_draft(self):
        item = good_item()
        item["sentences"][0] = {"text": "Ellos [[comen]] en casa.", "translation": "-", "units": [BASE, AR, "es.praes.er-ir"]}
        errors, _ = self.check(item)
        self.assertTrue(any("needs ['es.praes.er-ir'], beyond earlier" in e for e in errors), errors)

    def test_syntax_sentences(self):
        text = "Ana no habla."
        errors, warnings = unitmake._check_syntax("s", {"text": text})
        self.assertEqual(errors, ["s: syntax sentence without wrongVariants | Ana no habla."])
        errors, warnings = unitmake._check_syntax(
            "s", {"text": text, "wrongVariants": ["Ana habla no.", "Ana no habla."], "altOrders": ["No habla Ana mucho."]}
        )
        self.assertIn("s: wrong variant 'Ana no habla.' is a right sentence | Ana no habla.", errors)
        self.assertIn("s: altOrder 'No habla Ana mucho.' has other words than the sentence | Ana no habla.", errors)
        self.assertTrue(any("no wrong variant has an extra word" in w for w in warnings))
        errors, warnings = unitmake._check_syntax("s", {"text": text, "wrongVariants": ["No Ana habla no."]})
        self.assertEqual(errors, [])
        self.assertEqual(warnings, ["s: 1 wrongVariants, the instruction asks for 2 | Ana no habla."])

    def test_contrast_marking(self):
        sentence = {"text": "Hoy [[hablo]] con Ana.", "contrastForm": "hablas"}
        self.assertEqual(unitmake._check_marking("s", sentence, "contrast", "x", self.context), [])
        sentence["contrastForm"] = "como"
        self.assertTrue(unitmake._check_marking("s", sentence, "contrast", "x", self.context))
        self.assertEqual(unitmake._check_marking("s", sentence, "contrast", "es.verb.ser-estar-adj", self.context), [])
        sentence["contrastForm"] = "Hablo"
        self.assertIn("contrastForm equals", unitmake._check_marking("s", sentence, "contrast", "x", self.context)[0])

    def test_noise_of_the_cross_check_is_left_out(self):
        gap = "x sentence 0: P11: words without form table or entry, maybe verbs: {} | Ana y Pedro hablan."
        self.assertTrue(unitmake._label_noise(gap.format("Ana, Pedro"), AR, "form", self.context))
        self.assertFalse(unitmake._label_noise(gap.format("Ana, cené"), AR, "form", self.context))
        contrast = "x sentence 0: P11: es.impf.kontrast is labelled, but not recognised | Ayer comí."
        self.assertTrue(unitmake._label_noise(contrast, "es.impf.kontrast", "contrast", self.context))
        self.assertFalse(unitmake._label_noise(contrast, "es.impf.kontrast", "form", self.context))

    def test_a_before_a_place_is_no_personal_a(self):
        warning = "x sentence 0: P11: es.praep.a-personal recognised at 'a {}', but not labelled | -"
        self.assertTrue(unitmake._label_noise(warning.format("Sevilla"), AR, "form", self.context))
        self.assertFalse(unitmake._label_noise(warning.format("Pedro"), AR, "form", self.context))
        self.assertIn("málaga", self.context.places)
        self.assertNotIn("ana", self.context.places)

    def test_the_article_unit_marks_the_article(self):
        sentence = {"text": "[[La]] casa es grande."}
        self.assertEqual(unitmake._check_marking("s", sentence, "agreement", "es.nomen.genus-artikel", self.context), [])


class MergeTest(unittest.TestCase):
    def test_merge_adds_replaces_and_keeps_reviewed_cards(self):
        draft = good_item()
        merged, skipped = unitmake.merge(None, [draft], "es", replace_reviewed=False)
        self.assertEqual(merged["formatVersion"], 1)
        self.assertEqual([i["unit"] for i in merged["units"]], [AR])
        self.assertEqual(skipped, [])
        merged["units"][0]["card"]["status"] = "reviewed"
        again, skipped = unitmake.merge(merged, [draft], "es", replace_reviewed=False)
        self.assertEqual(skipped, [AR])
        self.assertEqual(again["units"][0]["card"]["status"], "reviewed")
        replaced, skipped = unitmake.merge(merged, [draft], "es", replace_reviewed=True)
        self.assertEqual(replaced["units"][0]["card"]["status"], "draft")
        self.assertTrue(unitmake.same_content(merged["units"][0], draft), "only the status differs")


class CommandLineTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.data = Path(self.tmp.name)
        (self.data / "lexicon").mkdir()
        (self.data / "lexicon" / "es.json").write_text(json.dumps(lexicon(), ensure_ascii=False), encoding="utf-8")
        self.work = self.data / "units" / "es"

    def tearDown(self):
        self.tmp.cleanup()

    def run_cli(self, *args: str, client=None) -> tuple[int, str]:
        out = io.StringIO()
        with redirect_stdout(out):
            code = units_batch.main([args[0], "--data-dir", str(self.data), "--language", "es", *args[1:]], client)
        return code, out.getvalue()

    def state(self) -> str:
        return self.run_cli("status", "--units", AR, "es.neg.no")[1]

    def made(self, custom_id, params):
        return message(answer(good_item(), "Alles klar."))

    def test_full_round(self):
        self.assertEqual(self.run_cli("prepare", "--units", AR, "es.neg.no")[0], 0)
        self.assertTrue((self.work / f"{AR}.input.json").is_file())
        self.assertIn("open (2)", self.state())

        self.assertEqual(self.run_cli("submit", "--kind", "make", "--units", AR, "--dry-run")[0], 0)
        dry = json.loads((self.work / "dry-run-make.json").read_text(encoding="utf-8"))
        self.assertEqual([r["custom_id"] for r in dry], ["es-unitmake-004"])

        client = fake_client(self.made)
        self.assertEqual(self.run_cli("submit", "--kind", "make", "--units", AR, client=client)[0], 0)
        self.assertIn(f"making (1): {AR}", self.state())
        code, out = self.run_cli("collect", client=client)
        self.assertEqual(code, 0, out)
        self.assertIn(f"{AR}: made, 0 errors", out)
        self.assertIn(f"made (1): {AR}", self.state())
        self.assertIn("Alles klar.", (self.work / f"{AR}.notes.md").read_text(encoding="utf-8"))
        self.assertEqual(self.run_cli("merge")[1].strip(), "no units to merge", "merge waits for the review")

        def review(custom_id, params):
            sentence = {**good_item()["sentences"][0], "translation": "Ich spreche in Madrid."}
            return message(answer({"corrections": [{"where": "sentence 0", "reason": "Übersetzung", "value": sentence}]}))

        client = fake_client(review)
        self.run_cli("submit", "--kind", "review", client=client)
        self.assertEqual(self.run_cli("collect", client=client)[0], 0)
        self.assertIn(f"reviewed (1): {AR}", self.state())
        self.assertIn("korrigiert sentence 0: Übersetzung", (self.work / f"{AR}.notes.md").read_text(encoding="utf-8"))

        code, out = self.run_cli("merge")
        self.assertEqual(code, 0, out)
        grammar_file = json.loads((self.data / "grammar" / "es.json").read_text(encoding="utf-8"))
        self.assertEqual(grammar_file["units"][0]["sentences"][0]["translation"], "Ich spreche in Madrid.")
        self.assertEqual(grammar_file["units"][0]["card"]["status"], "draft")
        self.assertIn(f"merged (1): {AR}", self.state())
        self.assertIn("grammar file: 1 units, 0 cards reviewed", self.state())

        grammar_file["units"][0]["card"]["status"] = "reviewed"
        (self.data / "grammar" / "es.json").write_text(json.dumps(grammar_file, ensure_ascii=False), encoding="utf-8")
        self.assertIn(f"merged (1): {AR}", self.state(), "setting reviewed keeps the unit merged")
        self.assertIn("1 cards reviewed", self.state())
        self.assertEqual(self.run_cli("submit", "--kind", "make", "--units", AR, client=client)[1].strip(), "no units to make")

    def test_model_effort_and_usage_per_unit(self):
        self.run_cli("prepare", "--units", AR, "es.neg.no")
        seen = []

        def made(custom_id, params):
            seen.append((params["model"], params["output_config"]["effort"]))
            return self.made(custom_id, params)

        client = fake_client(made)
        code, out = self.run_cli("submit", "--kind", "make", "--units", AR, "--model", "claude-haiku-5-5",
                                 "--effort", "medium", client=client)
        self.assertIn("make with claude-haiku-5-5 medium for 1 units", out)
        self.assertEqual(self.run_cli("collect", client=client)[0], 0)
        self.assertEqual(seen, [("claude-haiku-5-5", "medium")])
        batches = json.loads((self.work / "batches.json").read_text(encoding="utf-8"))
        self.assertEqual(list(batches[0]["usage"]), [AR], "tokens per unit")
        self.assertEqual(batches[0]["usage"][AR]["input_tokens"], 1000)
        self.assertIn(f"# {AR} (claude-haiku-5-5, Batch-API)", (self.work / f"{AR}.notes.md").read_text(encoding="utf-8"))
        self.assertIn("make claude-haiku-5-5 medium: 1 requests", self.state())

    def test_review_that_adds_errors_is_rejected(self):
        self.run_cli("prepare", "--units", AR)
        client = fake_client(self.made)
        self.run_cli("submit", "--kind", "make", client=client)
        self.run_cli("collect", client=client)
        before = (self.work / f"{AR}.output.json").read_text(encoding="utf-8")

        def bad_review(custom_id, params):
            sentence = {**good_item()["sentences"][0], "units": [BASE, AR, "es.pron.usted"]}
            return message(answer({"corrections": [{"where": "sentence 0", "reason": "x", "value": sentence}]}))

        client = fake_client(bad_review)
        self.run_cli("submit", "--kind", "review", client=client)
        self.run_cli("collect", client=client)
        self.assertEqual((self.work / f"{AR}.output.json").read_text(encoding="utf-8"), before)
        review = json.loads((self.work / f"{AR}.review.json").read_text(encoding="utf-8"))
        self.assertEqual(review["applied"], [])
        self.assertTrue(review["rejected"])

    def test_review_cannot_trade_existing_errors_for_new_ones(self):
        self.run_cli("prepare", "--units", AR)
        item = good_item()
        sentence = item["sentences"][0]
        sentence["units"] = [BASE, AR, "es.pron.usted", "es.neg.no"]
        path = self.work / f"{AR}.output.json"
        path.write_text(json.dumps(item), encoding="utf-8")
        for change in ({"units": [BASE, AR, "es.verb.hay"]}, {"text": 42}):
            def review(custom_id, params):
                correction = {"where": "sentence 0", "reason": "x", "value": {**sentence, **change}}
                return message(answer({"corrections": [correction]}))

            client = fake_client(review)
            self.run_cli("submit", "--kind", "review", "--redo", "--units", AR, client=client)
            self.run_cli("collect", client=client)
            result = json.loads((self.work / f"{AR}.review.json").read_text(encoding="utf-8"))
            self.assertTrue(result["rejected"], change)
            self.assertEqual(json.loads(path.read_text(encoding="utf-8")), item)

    def test_answers_that_cannot_be_used_leave_the_unit_open(self):
        self.run_cli("prepare", "--units", AR, "es.neg.no")
        broken = good_item()
        del broken["card"]["rule"]

        def respond(custom_id, params):
            if custom_id == "es-unitmake-004":
                return message(answer(broken))
            return message(answer(good_item()))  # the answer for es.neg.no is about es.praes.ar

        client = fake_client(respond)
        self.run_cli("submit", "--kind", "make", client=client)
        code, out = self.run_cli("collect", client=client)
        self.assertEqual(code, 1)
        self.assertIn("es.neg.no: answer is for unit 'es.praes.ar'", out)
        self.assertIn("open (2)", self.state())

    def test_errors_block_the_merge(self):
        self.run_cli("prepare", "--units", AR)
        item = good_item()
        item["sentences"] = item["sentences"][:10]
        client = fake_client(lambda c, p: message(answer(item)))
        self.run_cli("submit", "--kind", "make", client=client)
        self.run_cli("collect", client=client)
        code, out = self.run_cli("merge", "--without-review")
        self.assertEqual(code, 1)
        self.assertIn(f"not merged, {AR}:", out)
        self.assertFalse((self.data / "grammar" / "es.json").exists())
        self.assertEqual(self.run_cli("check")[0], 1)


if __name__ == "__main__":
    unittest.main()
