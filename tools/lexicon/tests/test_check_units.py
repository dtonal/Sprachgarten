"""Tests for the report script check_units.py (SG-58)."""

from __future__ import annotations

import contextlib
import io
import json
import tempfile
import unittest
from pathlib import Path

import check_units
from tests.test_es_jehle import HEADER, ROWS


def run(*args: str) -> tuple[int, str, str]:
    out, err = io.StringIO(), io.StringIO()
    with contextlib.redirect_stdout(out), contextlib.redirect_stderr(err):
        code = check_units.main(list(args))
    return code, out.getvalue(), err.getvalue()


def lexicon(*examples: dict) -> dict:
    verb = {
        "id": "es-000001",
        "status": "enriched",
        "kind": "word",
        "lemma": "hablar",
        "pos": "verb",
        "rank": 1,
        "meanings": ["sprechen"],
        "inflection": {"paradigm": "ar"},
        "examples": list(examples),
    }
    return {
        "formatVersion": 2,
        "language": "es",
        "variant": "es-ES",
        "sources": [{"name": "Test", "license": "Apache-2.0"}],
        "entries": [verb],
    }


class CheckUnitsTest(unittest.TestCase):
    def setUp(self):
        self._dir = tempfile.TemporaryDirectory()
        self.dir = Path(self._dir.name)

    def tearDown(self):
        self._dir.cleanup()

    def write(self, document: dict) -> None:
        (self.dir / "lexicon").mkdir()
        (self.dir / "lexicon" / "es.json").write_text(json.dumps(document), encoding="utf-8")

    def test_the_test_lexicon_has_no_errors(self):
        jehle = self.dir / "verbs.csv"
        jehle.write_text("\n".join([HEADER, *ROWS]) + "\n", encoding="utf-8")

        code, out, _ = run("--test-lexicon", "--jehle", str(jehle))

        self.assertEqual(code, 0)
        self.assertIn("P12 errors (0):", out)
        self.assertIn("P11 errors (0):", out)
        self.assertRegex(out, r"P13 warnings \(\d+, \d+ verbs compared\):")

    def test_data_dir_writes_the_report_into_the_private_storage(self):
        example = {"text": "Yo [[hablo]].", "translation": "Ich spreche.", "units": ["es.satz.aussage"]}
        self.write(lexicon(example))
        forms = self.dir / "forms.json"

        code, out, err = run("--data-dir", str(self.dir), "--forms-out", str(forms))

        self.assertEqual(code, 1)
        self.assertIn("P13 skipped", err)
        report = (self.dir / "lexicon" / "es.units-report.txt").read_text(encoding="utf-8")
        self.assertIn(f"report in {self.dir / 'lexicon' / 'es.units-report.txt'}", out)
        self.assertIn("P11 errors (1):", report)
        self.assertIn("es.praes.ar recognised at 'hablo', but not labelled | Yo [[hablo]].", report)
        tables = json.loads(forms.read_text(encoding="utf-8"))
        self.assertEqual(tables["entries"]["es-000001"]["pres.1sg"], {"form": "hablo", "units": ["es.praes.ar"]})


if __name__ == "__main__":
    unittest.main()
