"""Tests for the enrichment over the Batches API (SG-10.4), run with:

    python -m unittest discover -s tools/lexicon

No request leaves the machine: a fake client stands in for the Anthropic SDK.
"""

from __future__ import annotations

import copy
import io
import json
import tempfile
import unittest
from contextlib import redirect_stderr, redirect_stdout
from pathlib import Path
from types import SimpleNamespace

import enrich_batch
from lexicon_tools import batch, enrich
from tests.test_enrich import good_result, lexicon


def answer(document: dict, notes: str = "Keine Besonderheiten.") -> str:
    return f"```json\n{json.dumps(document, ensure_ascii=False)}\n```\n\n```markdown\n{notes}\n```"


def message(text: str, stop_reason: str = "end_turn") -> SimpleNamespace:
    usage = SimpleNamespace(
        input_tokens=1000, output_tokens=2000, cache_read_input_tokens=9000, cache_creation_input_tokens=0
    )
    return SimpleNamespace(
        content=[SimpleNamespace(type="thinking", thinking=""), SimpleNamespace(type="text", text=text)],
        stop_reason=stop_reason,
        usage=usage,
    )


class FakeBatches:
    """Records submitted requests and answers each one with `respond(custom_id, params)`."""

    def __init__(self, respond):
        self.respond = respond
        self.created: list[list[dict]] = []
        self.ended = True

    def create(self, requests):
        self.created.append(list(requests))
        return SimpleNamespace(id=f"msgbatch_{len(self.created)}")

    def retrieve(self, batch_id):
        return SimpleNamespace(processing_status="ended" if self.ended else "in_progress")

    def results(self, batch_id):
        requests = self.created[int(batch_id.split("_")[1]) - 1]
        for request in requests:
            outcome = self.respond(request["custom_id"], request["params"])
            if outcome is None:
                yield SimpleNamespace(custom_id=request["custom_id"], result=SimpleNamespace(type="errored"))
            else:
                yield SimpleNamespace(
                    custom_id=request["custom_id"], result=SimpleNamespace(type="succeeded", message=outcome)
                )


def fake_client(respond) -> SimpleNamespace:
    return SimpleNamespace(messages=SimpleNamespace(batches=FakeBatches(respond)))


def package_in(params: dict) -> dict:
    text = params["messages"][0]["content"]
    return json.loads(text.split("```json\n", 1)[1].rsplit("\n```", 1)[0])


class RequestTest(unittest.TestCase):
    def test_build_request(self):
        package = enrich.next_package(lexicon(), size=3)
        request = batch.build_request("es", "enrich", 7, package)
        self.assertEqual(request["custom_id"], "es-enrich-007")
        params = request["params"]
        default = batch.SETTINGS[("enrich", "enrich")]
        self.assertEqual(params["model"], default.model)
        self.assertEqual(params["output_config"], {"effort": default.effort})
        self.assertEqual(params["max_tokens"], batch.MAX_TOKENS)
        self.assertEqual(package_in(params), package)
        system = params["system"]
        self.assertIn("Arbeitsanweisung", system[0]["text"])
        self.assertIn("Austauschformat", system[1]["text"])
        self.assertIn('"language": "es"', system[2]["text"])
        self.assertIn("Ausgabe bei der Anreicherung", system[-1]["text"])
        self.assertEqual(system[-1]["cache_control"], {"type": "ephemeral"})
        self.assertNotIn("cache_control", system[0])
        review = batch.build_request("es", "review", 7, package)["params"]["system"][-1]["text"]
        self.assertIn("angereicherte Einträge prüfen", review)

    def test_custom_id(self):
        self.assertEqual(batch.parse_custom_id("sv-review-012"), ("sv", "review", 12))
        with self.assertRaises(ValueError):
            batch.parse_custom_id("es-enrich-1")

    def test_extract_answer(self):
        data, notes = batch.extract_answer("Vorab.\n" + answer({"a": "ñ"}, "Bericht"))
        self.assertEqual((data, notes), ({"a": "ñ"}, "Bericht"))
        with self.assertRaises(batch.ResponseError):
            batch.extract_answer("kein Block")
        with self.assertRaises(batch.ResponseError):
            batch.extract_answer("```json\n{\"a\": 1,}\n```")
        with self.assertRaises(batch.ResponseError):
            batch.extract_answer("```json\n[1]\n```")

    def test_apply_corrections(self):
        result = good_result(enrich.next_package(lexicon(), size=3))
        fixed = copy.deepcopy(result["entries"][0])
        fixed["meanings"] = ["das Haus", "das Heim"]
        corrections = [
            {"id": fixed["id"], "reason": "Bedeutung ergänzt", "entry": fixed},
            {"id": "es-000099", "reason": "x", "entry": {"id": "es-000099"}},
            {"id": "es-000001", "reason": "x", "entry": {"id": "es-000002"}},
            "kaputt",
        ]
        corrected, applied, problems = batch.apply_corrections(result, corrections)
        self.assertEqual(corrected["entries"][0]["meanings"], ["das Haus", "das Heim"])
        self.assertEqual(result["entries"][0]["meanings"], ["das Haus"], "input stays unchanged")
        self.assertEqual(applied, [{"id": fixed["id"], "reason": "Bedeutung ergänzt"}])
        self.assertEqual(len(problems), 3)
        self.assertEqual(batch.apply_corrections(result, None)[2], ["'corrections' is not a list"])

    def test_build_request_with_setting(self):
        package = enrich.next_package(lexicon(), size=3)
        use = batch.Setting("claude-haiku-5-5", "medium")
        params = batch.build_request("es", "review", 7, package, use=use)["params"]
        self.assertEqual(params["model"], "claude-haiku-5-5")
        self.assertEqual(params["output_config"], {"effort": "medium"})

    def test_setting(self):
        for tool, step in batch.SETTINGS:
            self.assertIn(tool, ("enrich", "units"))
        default = batch.SETTINGS[("units", "make")]
        self.assertEqual(batch.setting("units", "make"), default)
        self.assertEqual(batch.setting("units", "make", effort="low"), batch.Setting(default.model, "low"))
        self.assertEqual(batch.setting("enrich", "review", "claude-sonnet-5-6").model, "claude-sonnet-5-6")
        with self.assertRaises(ValueError):
            batch.Setting("claude-sonnet-4-6", "high")
        with self.assertRaises(ValueError):
            batch.Setting("claude-opus-5-6", "very high")
        with self.assertRaises(KeyError):
            batch.setting("enrich", "make")

    def test_estimate_cost(self):
        usage = {"input_tokens": 1_000_000, "output_tokens": 1_000_000, "cache_read_input_tokens": 1_000_000}
        # Batch prices: half of 4 + 20 + 0.20 for Opus 5.5, the model of the batches before SG-73.
        self.assertAlmostEqual(batch.estimate_cost(usage), 12.10)
        self.assertAlmostEqual(batch.estimate_cost(usage, "claude-opus-5-6"), 12.10)
        self.assertAlmostEqual(batch.estimate_cost(usage, "claude-sonnet-5-6"), 6.05)
        write = {"cache_creation_input_tokens": 1_000_000}
        self.assertAlmostEqual(batch.estimate_cost(write, "claude-sonnet-5-5"), 1.25)
        with self.assertRaises(KeyError):
            batch.estimate_cost(usage, "claude-unknown")

    def test_estimate_cost_haiku_long_prompt(self):
        short = {"input_tokens": 10_000, "cache_read_input_tokens": 90_000, "output_tokens": 20_000}
        self.assertAlmostEqual(batch.estimate_cost(short, "claude-haiku-5-5"), 0.5 * (0.001 + 0.0009 + 0.01))
        long = {**short, "cache_creation_input_tokens": 1}
        self.assertAlmostEqual(
            batch.estimate_cost(long, "claude-haiku-5-5"), 5 * batch.estimate_cost(short, "claude-haiku-5-5"), places=6
        )
        long_opus = {**short, "input_tokens": 200_000}
        self.assertAlmostEqual(batch.estimate_cost(long_opus, "claude-opus-5-6"), 0.5 * (0.8 + 0.018 + 0.4))

    def test_usage_log_and_summary(self):
        entry = {"kind": "enrich", "model": "claude-sonnet-5-6", "effort": "medium"}
        first = {"input_tokens": 1000, "output_tokens": 4000, "cache_read_input_tokens": 30000,
                 "cache_creation_input_tokens": 0}
        cost = batch.log_usage(entry, "7", first)
        self.assertAlmostEqual(cost, batch.estimate_cost(first, "claude-sonnet-5-6"))
        batch.log_usage(entry, "8", {**first, "cache_read_input_tokens": 0, "cache_creation_input_tokens": 30000})
        self.assertEqual(entry["usage"]["7"]["output_tokens"], 4000)
        self.assertEqual(set(entry["usage"]), {"7", "8"})
        line = batch.summary(entry)
        self.assertIn("enrich claude-sonnet-5-6 medium: 2 requests", line)
        self.assertIn("input 2000 + cache read 30000 + cache write 30000, output 8000 tokens", line)
        self.assertIn("USD per request", line)
        old = {"kind": "review", "estimatedCost": 0.27}
        self.assertEqual(batch.summary(old), "review claude-opus-5-5 ?: 0.27 USD (no tokens logged)")

    def test_usage_of_message(self):
        usage = batch.usage_of(SimpleNamespace(usage=SimpleNamespace(input_tokens=5, output_tokens=None)))
        self.assertEqual(usage, {"input_tokens": 5, "output_tokens": 0, "cache_read_input_tokens": 0,
                                 "cache_creation_input_tokens": 0})

    def test_next_packages_skips_busy_entries(self):
        packages = batch.next_packages(lexicon(), count=3, busy={"es-000002"}, size=2)
        self.assertEqual([[e["lemma"] for e in p["entries"]] for p in packages],
                         [["¿qué tal?", "hablar"], ["rápido", "tener ganas de"]])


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

    def run_cli(self, *args: str, client=None) -> tuple[int, str]:
        out = io.StringIO()
        with redirect_stdout(out):
            code = enrich_batch.main([args[0], "--data-dir", str(self.data), "--language", "es", *args[1:]], client)
        return code, out.getvalue()

    def state(self) -> str:
        return self.run_cli("status")[1]

    def test_full_round(self):
        self.assertEqual(self.run_cli("prepare", "--count", "2", "--size", "3")[0], 0)
        self.assertTrue((self.work / "package-002.input.json").is_file())
        self.assertIn("open: [1, 2]", self.state())

        code, out = self.run_cli("submit", "--kind", "enrich", "--dry-run")
        self.assertEqual(code, 0)
        dry = json.loads((self.work / "dry-run-enrich.json").read_text(encoding="utf-8"))
        self.assertEqual([r["custom_id"] for r in dry], ["es-enrich-001", "es-enrich-002"])

        def enrich_answer(custom_id, params):
            package = package_in(params)
            if custom_id == "es-enrich-002":
                return message(answer(package))  # still raw: fails the check
            return message(answer(good_result(package), "Alles klar."))

        client = fake_client(enrich_answer)
        self.assertEqual(self.run_cli("submit", "--kind", "enrich", client=client)[0], 0)
        self.assertIn("enriching: [1, 2]", self.state())
        self.assertEqual(self.run_cli("submit", "--kind", "enrich", client=client)[1].strip(), "no packages to enrich")
        code, out = self.run_cli("collect", client=client)
        self.assertEqual(code, 1, "package 2 failed")
        self.assertIn("package 2: es-000003: status must be", out)
        self.assertIn("enriched: [1]", self.state())
        self.assertIn("open: [2]", self.state())
        self.assertIn("Alles klar.", (self.work / "package-001.notes.md").read_text(encoding="utf-8"))

        def review_answer(custom_id, params):
            result = package_in(params)
            fixed = copy.deepcopy(next(e for e in result["entries"] if e["lemma"] == "casa"))
            fixed["meanings"] = ["das Haus", "das Zuhause"]
            return message(answer({"corrections": [{"id": fixed["id"], "reason": "Zuhause fehlt", "entry": fixed}]}))

        client = fake_client(review_answer)
        self.assertEqual(self.run_cli("submit", "--kind", "review", client=client)[0], 0)
        self.assertEqual(self.run_cli("collect", client=client)[0], 0)
        self.assertIn("reviewed: [1]", self.state())
        output = json.loads((self.work / "package-001.output.json").read_text(encoding="utf-8"))
        self.assertEqual(output["entries"][0]["meanings"], ["das Haus", "das Zuhause"])
        self.assertIn("korrigiert es-000002: Zuhause fehlt", (self.work / "package-001.notes.md").read_text(encoding="utf-8"))

        self.assertEqual(self.run_cli("merge")[0], 0)
        self.assertIn("merged: [1]", self.state())
        merged = json.loads(self.lexicon_file.read_text(encoding="utf-8"))
        self.assertEqual(enrich.progress(merged)["enriched"], 3)
        batches = json.loads((self.work / "batches.json").read_text(encoding="utf-8"))
        self.assertTrue(all(b["collected"] for b in batches))
        self.assertGreater(batches[0]["estimatedCost"], 0)
        self.assertEqual(set(batches[0]["usage"]), {"1", "2"}, "tokens per package, failed ones too")
        self.assertEqual(batches[0]["usage"]["1"]["output_tokens"], 2000)
        self.assertEqual(batches[0]["model"], batch.SETTINGS[("enrich", "enrich")].model)
        default = batch.SETTINGS[("enrich", "enrich")]
        self.assertIn(f"enrich {default.model} {default.effort}: 2 requests", self.state())

    def test_model_and_effort_per_batch(self):
        self.run_cli("prepare", "--size", "3")
        seen = []

        def enrich_answer(custom_id, params):
            seen.append((params["model"], params["output_config"]["effort"]))
            return message(answer(good_result(package_in(params))))

        client = fake_client(enrich_answer)
        code, out = self.run_cli("submit", "--kind", "enrich", "--model", "claude-haiku-5-5", "--effort", "low",
                                 client=client)
        self.assertEqual(code, 0)
        self.assertIn("enrich with claude-haiku-5-5 low", out)
        self.assertEqual(self.run_cli("collect", client=client)[0], 0)
        self.assertEqual(seen, [("claude-haiku-5-5", "low")])
        batches = json.loads((self.work / "batches.json").read_text(encoding="utf-8"))
        self.assertEqual((batches[0]["model"], batches[0]["effort"]), ("claude-haiku-5-5", "low"))
        expected = batch.estimate_cost(batches[0]["usage"]["1"], "claude-haiku-5-5")
        self.assertAlmostEqual(batches[0]["usage"]["1"]["cost"], expected, places=4)
        self.assertIn("# Paket 1 (claude-haiku-5-5, Batch-API)", (self.work / "package-001.notes.md").read_text(encoding="utf-8"))

        client = fake_client(lambda c, p: message(answer({"corrections": []})))
        self.run_cli("submit", "--kind", "review", "--model", "claude-opus-5-6", "--effort", "medium", client=client)
        self.run_cli("collect", client=client)
        self.assertIn("## Zweite Prüfrunde (claude-opus-5-6)", (self.work / "package-001.notes.md").read_text(encoding="utf-8"))
        state = self.state()
        self.assertIn("enrich claude-haiku-5-5 low: 1 requests", state)
        self.assertIn("review claude-opus-5-6 medium: 1 requests", state)

    def test_unknown_model_is_refused(self):
        with self.assertRaises(SystemExit), redirect_stderr(io.StringIO()):
            self.run_cli("submit", "--kind", "enrich", "--model", "gpt-6", "--dry-run")

    def test_review_correction_breaking_rules_is_rejected(self):
        self.run_cli("prepare", "--size", "3")
        client = fake_client(lambda c, p: message(answer(good_result(package_in(p)))))
        self.run_cli("submit", "--kind", "enrich", client=client)
        self.run_cli("collect", client=client)
        before = (self.work / "package-001.output.json").read_text(encoding="utf-8")

        def bad_review(custom_id, params):
            entry = copy.deepcopy(package_in(params)["entries"][0])
            entry["lemma"] = "caza"
            return message(answer({"corrections": [{"id": entry["id"], "reason": "x", "entry": entry}]}))

        client = fake_client(bad_review)
        self.run_cli("submit", "--kind", "review", client=client)
        self.run_cli("collect", client=client)
        self.assertEqual((self.work / "package-001.output.json").read_text(encoding="utf-8"), before)
        review = json.loads((self.work / "package-001.review.json").read_text(encoding="utf-8"))
        self.assertEqual(review["applied"], [])
        self.assertTrue(any("field 'lemma' changed" in e for e in review["rejected"]))
        self.assertIn("reviewed: [1]", self.state())

    def test_unfinished_batch_and_refusal(self):
        self.run_cli("prepare", "--size", "3")
        client = fake_client(lambda c, p: message("Nein.", stop_reason="refusal"))
        self.run_cli("submit", "--kind", "enrich", client=client)
        client.messages.batches.ended = False
        code, out = self.run_cli("collect", client=client)
        self.assertIn("in_progress, try again later", out)
        self.assertIn("enriching: [1]", self.state())
        client.messages.batches.ended = True
        code, out = self.run_cli("collect", client=client)
        self.assertEqual(code, 1)
        self.assertIn("package 1: stop_reason refusal", out)
        self.assertIn("open: [1]", self.state())

    def test_failed_request_stays_open(self):
        self.run_cli("prepare", "--size", "3")
        client = fake_client(lambda c, p: None)
        self.run_cli("submit", "--kind", "enrich", client=client)
        code, out = self.run_cli("collect", client=client)
        self.assertEqual(code, 1)
        self.assertIn("package 1: request errored", out)
        self.assertIn("open: [1]", self.state())


if __name__ == "__main__":
    unittest.main()
