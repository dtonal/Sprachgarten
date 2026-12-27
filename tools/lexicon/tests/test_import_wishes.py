"""Round trips with the shared, synthetic SG-94 fixture."""

import contextlib
import io
import json
import tempfile
import unittest
from pathlib import Path

import enrich as single_cli
import enrich_batch
import import_wishes
from lexicon_tools import batch, build, enrich, validate, wishes


class WishImportTest(unittest.TestCase):
    def setUp(self):
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        self.root = Path(temp.name)
        self.target = self.root / "lexicon/es.json"
        self.target.parent.mkdir()
        self.original = {
            "formatVersion": 2, "language": "es", "variant": "es-ES",
            "entries": [
                {"id": "es-000001", "status": "raw", "kind": "word", "lemma": "PORRA", "pos": "noun", "rank": 1},
                {"id": "es-000099", "status": "deprecated"},
            ],
        }
        self.target.write_text(json.dumps(self.original), encoding="utf-8")
        self.fixture = Path(__file__).parent / "fixtures/lexicon-wishes-v1.json"
        self.export = json.loads(self.fixture.read_text(encoding="utf-8"))
        self.extra = self.root / "extra.json"

    def run_import(self, expected=0):
        self.extra.write_text(json.dumps(self.export), encoding="utf-8")
        output = io.StringIO()
        with contextlib.redirect_stdout(output), contextlib.redirect_stderr(output):
            code = import_wishes.main(["--data-dir", str(self.root), str(self.extra), str(self.fixture)])
        self.assertEqual(expected, code, output.getvalue())
        return json.loads(self.target.read_text(encoding="utf-8")), output.getvalue()

    def test_merge_and_reimport(self):
        self.export["wishes"][1].update(lemma="¿CHURRO!", finds=4, example=None)
        self.export["wishes"][0].update(pos="verb", gender=None)
        doc, log = self.run_import()
        self.assertIn("porra (noun)", log)
        self.assertEqual([], validate.check(doc)[0])
        self.assertEqual(self.original["entries"], doc["entries"][:2])
        self.assertEqual(4, len(doc["entries"]))
        hint = wishes.hints(doc)["es-000100"]
        self.assertEqual(5, hint["finds"])
        self.assertEqual("Churros con chocolate", hint["example"]["text"])
        self.assertEqual(doc, self.run_import()[0])
        rebuilt, _ = build.assign_ids("es", [], doc["entries"], wishes.hints(doc))
        self.assertEqual(doc["entries"][2:], rebuilt[2:])

    def test_priority_and_photo_guard(self):
        self.export["wishes"][1]["example"]["text"] = "[[Churros]] con chocolate"
        doc, _ = self.run_import()
        package = enrich.next_package(doc, 1)
        self.assertEqual([package], batch.next_packages(doc, 1, set(), 1))
        entry = package["entries"][0]
        self.assertEqual("churro", entry["lemma"])
        self.assertNotIn("examples", entry)
        self.assertNotIn("meanings", entry)
        ordinary = batch.next_packages(doc, 1, {entry["id"]}, 1)[0]
        self.assertEqual({}, wishes.hints(ordinary))
        self.assertIn(entry["id"], wishes.hints(package))
        self.assertEqual([], validate.check(package)[0])
        result = dict(entry, status="enriched", meanings=["der Churro"],
                      examples=[{"text": "[[Churros]] con chocolate.", "translation": "Mit Schokolade."}])
        errors, _ = enrich.check_package(package, {"formatVersion": 2, "language": "es",
                                                   "variant": "es-ES", "entries": [result]}, doc)
        self.assertTrue(any("copied photo" in e for e in errors), errors)

    def test_invalid_export_never_changes_list(self):
        self.export["wishes"][0]["finds"] = 0
        doc, log = self.run_import(1)
        self.assertEqual(self.original, doc)
        self.assertIn("extra.json", log)
        self.assertIn("wishes/0/finds", log)

    def test_normalization(self):
        self.assertEqual("café con leche", wishes.normalize("¡CAFE\u0301,  con—Leche!"))

    def test_invalid_size(self):
        for cli, command in [(single_cli, "next"), (enrich_batch, "prepare")]:
            for size in ["0", "-1"]:
                with self.subTest(command=command, size=size):
                    errors = io.StringIO()
                    with contextlib.redirect_stderr(errors), self.assertRaises(SystemExit) as failure:
                        cli.main([command, "--language", "es", "--size", size])
                    self.assertEqual(2, failure.exception.code)
                    self.assertIn("--size must be positive", errors.getvalue())
