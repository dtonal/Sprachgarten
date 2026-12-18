"""Tests for lifting a lexicon file from format version 1 to 2 (SG-57, doc-7 F10 point 5)."""

from __future__ import annotations

import contextlib
import copy
import io
import json
import tempfile
import unittest
from pathlib import Path

import upgrade_format
from lexicon_tools import upgrade
from lexicon_tools.model import BuildError


def version_1(language: str = "es") -> dict:
    prefix = language
    return {
        "formatVersion": 1,
        "language": language,
        "variant": {"es": "es-ES", "sv": "sv-SE"}[language],
        "sources": [{"name": "Test", "license": "Apache-2.0"}],
        "entries": [
            {
                "id": f"{prefix}-000001",
                "status": "enriched",
                "kind": "word",
                "lemma": "hablar",
                "pos": "verb",
                "rank": 1,
                "meanings": ["sprechen"],
                "examples": [{"text": "Yo [[hablo]].", "translation": "Ich spreche."}],
            },
            {
                "id": f"{prefix}-000002",
                "status": "enriched",
                "kind": "word",
                "lemma": "bien",
                "pos": "adverb",
                "rank": 2,
                "meanings": ["gut"],
                "examples": [{"text": "Muy [[bien]].", "translation": "Sehr gut."}],
            },
            {"id": f"{prefix}-000003", "status": "raw", "kind": "word", "lemma": "casa", "pos": "noun", "rank": 3},
            {"id": f"{prefix}-000004", "status": "deprecated"},
        ],
    }


class UpgradeTest(unittest.TestCase):
    def test_only_the_format_version_changes(self):
        document = version_1()
        lifted, report = upgrade.upgrade(copy.deepcopy(document))

        self.assertEqual(lifted, {**document, "formatVersion": 2})
        self.assertEqual(next(iter(lifted)), "formatVersion")
        self.assertEqual((report.examples_without_units, report.entries_without_inflection), (2, 1))

    def test_a_file_of_version_2_or_an_invalid_file_is_refused(self):
        with self.assertRaisesRegex(BuildError, "format version 2 already"):
            upgrade.upgrade({**version_1(), "formatVersion": 2})
        with self.assertRaisesRegex(BuildError, "expected format version 1, found 3"):
            upgrade.upgrade({**version_1(), "formatVersion": 3})
        broken = version_1()
        broken["entries"][0]["meanings"] = []
        with self.assertRaisesRegex(BuildError, "not a valid file of version 1"):
            upgrade.upgrade(broken)


class CommandLineTest(unittest.TestCase):
    def setUp(self):
        self._dir = tempfile.TemporaryDirectory()
        self.lexicon = Path(self._dir.name) / "lexicon"
        self.lexicon.mkdir()

    def tearDown(self):
        self._dir.cleanup()

    def write(self, document: dict) -> Path:
        path = self.lexicon / f"{document['language']}.json"
        path.write_text(json.dumps(document, ensure_ascii=False), encoding="utf-8")
        return path

    def run_main(self, *args: str) -> tuple[int, str, str]:
        out, err = io.StringIO(), io.StringIO()
        with contextlib.redirect_stdout(out), contextlib.redirect_stderr(err):
            code = upgrade_format.main(list(args))
        return code, out.getvalue(), err.getvalue()

    def test_data_dir_lifts_both_files_and_keeps_version_1(self):
        spanish, swedish = self.write(version_1("es")), self.write(version_1("sv"))

        code, out, _ = self.run_main("--data-dir", str(self.lexicon.parent))

        self.assertEqual(code, 0)
        for path in (spanish, swedish):
            self.assertEqual(json.loads(path.read_text(encoding="utf-8"))["formatVersion"], 2)
            kept = path.with_name(f"{path.stem}.v1.json")
            self.assertEqual(json.loads(kept.read_text(encoding="utf-8"))["formatVersion"], 1)
        self.assertIn("enriched example sentences without units: 2", out)
        self.assertIn("no grammar catalog for this language", out)

    def test_a_file_of_version_2_stays_unchanged(self):
        path = self.write({**version_1(), "formatVersion": 2})
        before = path.read_bytes()

        code, out, _ = self.run_main("--file", str(path))

        self.assertEqual(code, 0)
        self.assertIn("format version 2 already, left unchanged", out)
        self.assertEqual(path.read_bytes(), before)
        self.assertFalse(path.with_name("es.v1.json").exists())

    def test_an_existing_copy_of_version_1_stops_the_tool(self):
        path = self.write(version_1())
        path.with_name("es.v1.json").write_text("{}", encoding="utf-8")
        before = path.read_bytes()

        code, _, err = self.run_main("--file", str(path))

        self.assertEqual(code, 1)
        self.assertIn("es.v1.json exists", err)
        self.assertEqual(path.read_bytes(), before)


if __name__ == "__main__":
    unittest.main()
