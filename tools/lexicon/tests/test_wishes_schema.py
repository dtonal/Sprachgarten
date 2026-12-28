"""The schema of the lexicon wishes export (doc-13 P5.3, SG-94) accepts what the app writes.

The fixture is the exact output of LexiconWishExport; the app's unit test LexiconWishesTest
compares its output with the same file, so app and schema cannot drift apart unnoticed.
"""

from __future__ import annotations

import copy
import json
import unittest
from pathlib import Path

from lexicon_tools.validate import WISHES_SCHEMA, schema_errors

FIXTURE = Path(__file__).resolve().parent / "fixtures" / "lexicon-wishes-v1.json"


class WishesSchemaTest(unittest.TestCase):
    def setUp(self) -> None:
        self.document = json.loads(FIXTURE.read_text(encoding="utf-8"))

    def test_app_output_is_valid(self) -> None:
        self.assertEqual([], schema_errors(self.document, WISHES_SCHEMA))

    def test_both_origins_are_valid_in_version_1(self) -> None:
        # Reading texts (doc-15 T10) added "text"; older files with only "photo" stay valid.
        self.assertEqual({"photo", "text"}, {w["origin"] for w in self.document["wishes"]})
        for origin in ("photo", "text"):
            with self.subTest(origin):
                document = copy.deepcopy(self.document)
                for wish in document["wishes"]:
                    wish["origin"] = origin
                self.assertEqual([], schema_errors(document, WISHES_SCHEMA))

    def test_violations_are_reported(self) -> None:
        cases = {
            "unknown part of speech": (lambda d: d["wishes"][0].update(pos="phrase"), "wishes/0/pos"),
            "no finds": (lambda d: d["wishes"][0].update(finds=0), "wishes/0/finds"),
            "unknown origin": (lambda d: d["wishes"][0].update(origin="story"), "wishes/0/origin"),
            "device id": (lambda d: d["wishes"][0].update(id="1234"), "wishes/0"),
            "own word id": (lambda d: d["wishes"][1].update(personalWordId="personal:es:x"), "wishes/1"),
            "example without translation": (lambda d: d["wishes"][1]["example"].pop("translation"), "wishes/1/example"),
            "other format": (lambda d: d.update(formatVersion=2), "formatVersion"),
            "local time": (lambda d: d.update(exportedAt="2026-12-23T13:00:00+01:00"), "exportedAt"),
        }
        for name, (change, path) in cases.items():
            with self.subTest(name):
                document = copy.deepcopy(self.document)
                change(document)
                errors = schema_errors(document, WISHES_SCHEMA)
                self.assertTrue(any(e.startswith(f"schema: {path}") for e in errors), errors)


if __name__ == "__main__":
    unittest.main()
