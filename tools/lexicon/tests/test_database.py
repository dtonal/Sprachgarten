"""Tests for the lexicon database build (SG-10.5), run with:

    python -m unittest discover -s tools/lexicon
"""

from __future__ import annotations

import contextlib
import copy
import io
import json
import sqlite3
import tempfile
import unittest
from contextlib import closing
from pathlib import Path

import build_db
from lexicon_tools import database, grammar
from lexicon_tools.grammar import GrammarInput
from lexicon_tools.model import BuildError

TEST_LEXICON = build_db.TEST_LEXICON_DIR
COMMITTED_ASSET = build_db.TEST_LEXICON_ASSETS / build_db.ASSET


def test_input() -> tuple[list[dict], GrammarInput]:
    _, documents, grammar_input = build_db.read_input(TEST_LEXICON, TEST_LEXICON / "grammar")
    return documents, grammar_input


def test_documents() -> list[dict]:
    return test_input()[0]


def latest_room_schema() -> dict:
    files = sorted(database.ROOM_SCHEMA_DIR.glob("*.json"), key=lambda p: int(p.stem))
    return json.loads(files[-1].read_text(encoding="utf-8"))["database"]


def entry(entry_id: str, status: str = "enriched", **fields) -> dict:
    result = {"id": entry_id, "status": status}
    if status != "deprecated":
        result.update(kind="word", lemma=f"lemma{entry_id[-2:]}", pos="verb", rank=1)
    if status == "enriched":
        result.update(meanings=["Bedeutung"], examples=[{"text": "Yo [[hablo]].", "translation": "Ich spreche."}])
    result.update(fields)
    return {key: value for key, value in result.items() if value is not None}


def labelled_entry(entry_id: str) -> dict:
    """An enriched Spanish verb with units and inflection, as the repository catalog requires."""
    example = {"text": "Yo [[hablo]].", "translation": "Ich spreche.", "units": ["es.satz.aussage", "es.praes.ar"]}
    return entry(entry_id, lemma="hablar", inflection={"paradigm": "ar"}, examples=[example])


def document(*entries: dict, language: str = "es") -> dict:
    return {
        "formatVersion": 2,
        "language": language,
        "variant": {"es": "es-ES", "sv": "sv-SE"}[language],
        "sources": [{"name": "Test", "license": "Apache-2.0"}],
        "entries": list(entries),
    }


class TempDirTest(unittest.TestCase):
    def setUp(self):
        self._dir = tempfile.TemporaryDirectory()
        self.dir = Path(self._dir.name)
        self.output = self.dir / "lexicon" / "lexicon.db"

    def tearDown(self):
        self._dir.cleanup()

    def query(self, sql: str, path: Path | None = None) -> list[tuple]:
        with closing(sqlite3.connect(path or self.output)) as connection:
            return connection.execute(sql).fetchall()


class RoomSchemaContractTest(TempDirTest):
    """The built file matches the Room schema the app exports (doc-3 E8)."""

    def setUp(self):
        super().setUp()
        documents, grammar_input = test_input()
        database.build(documents, self.output, version=1, grammar=grammar_input)
        self.schema = latest_room_schema()

    def test_tables_and_columns_match_the_room_schema(self):
        tables = {r[0] for r in self.query("SELECT name FROM sqlite_master WHERE type = 'table'")}
        self.assertEqual(tables, {e["tableName"] for e in self.schema["entities"]} | {"room_master_table"})
        for entity in self.schema["entities"]:
            table = entity["tableName"]
            with self.subTest(table=table):
                info = self.query(f"PRAGMA table_info(`{table}`)")
                actual = {name: (kind, bool(notnull), pk) for _, name, kind, notnull, _, pk in info}
                keys = entity["primaryKey"]["columnNames"]
                expected = {
                    f["columnName"]: (
                        f["affinity"],
                        f.get("notNull", False),
                        keys.index(f["columnName"]) + 1 if f["columnName"] in keys else 0,
                    )
                    for f in entity["fields"]
                }
                self.assertEqual(actual, expected)

    def test_indices_match_the_room_schema(self):
        for entity in self.schema["entities"]:
            table = entity["tableName"]
            actual = {
                name: (bool(unique), [r[2] for r in self.query(f"PRAGMA index_info(`{name}`)")])
                for _, name, unique, origin, _ in self.query(f"PRAGMA index_list(`{table}`)")
                if origin == "c"
            }
            expected = {i["name"]: (i["unique"], i["columnNames"]) for i in entity.get("indices", [])}
            self.assertEqual(actual, expected, table)

    def test_schema_version_and_identity_match_the_room_schema(self):
        self.assertEqual(self.query("PRAGMA user_version"), [(self.schema["version"],)])
        self.assertEqual(self.query("SELECT identity_hash FROM room_master_table"), [(self.schema["identityHash"],)])

    def test_a_single_file_without_journal(self):
        self.assertEqual(self.query("PRAGMA journal_mode"), [("delete",)])
        self.assertEqual(sorted(p.name for p in self.output.parent.iterdir()), ["lexicon.db"])

    def test_the_tool_refuses_a_schema_with_other_columns(self):
        schema_dir = self.dir / "schemas"
        schema_dir.mkdir()
        changed = copy.deepcopy({"formatVersion": 1, "database": self.schema})
        entity = next(e for e in changed["database"]["entities"] if e["tableName"] == "entry")
        entity["fields"].append({"fieldPath": "audio", "columnName": "audio", "affinity": "TEXT"})
        version = self.schema["version"] + 1
        changed["database"]["version"] = version
        (schema_dir / f"{version}.json").write_text(json.dumps(changed), encoding="utf-8")

        with self.assertRaisesRegex(BuildError, f"Room schema {version} .*does not match"):
            database.load_room_schema(schema_dir)


class TestLexiconTest(TempDirTest):
    def test_the_committed_asset_is_built_from_the_test_lexicon(self):
        self.assertTrue(COMMITTED_ASSET.is_file(), "run: python tools/lexicon/build_db.py --test-lexicon --version <n>")
        version = self.query("SELECT version FROM lexicon_info", COMMITTED_ASSET)[0][0]

        documents, grammar_input = test_input()
        database.build(documents, self.output, version=version, grammar=grammar_input)

        self.assertEqual(
            database.table_contents(COMMITTED_ASSET),
            database.table_contents(self.output),
            "app/testlexicon-assets is outdated: rebuild it with build_db.py --test-lexicon and a higher --version",
        )

    def test_the_test_lexicon_covers_both_languages_phrases_and_all_states(self):
        documents = {d["language"]: d for d in test_documents()}
        self.assertEqual(set(documents), {"es", "sv"})
        for language, doc in documents.items():
            with self.subTest(language=language):
                statuses = {e["status"] for e in doc["entries"]}
                self.assertEqual(statuses, {"raw", "enriched", "deprecated"})
                phrases = [e for e in doc["entries"] if e.get("kind") == "phrase" and e["status"] == "enriched"]
                self.assertTrue(any(p["examples"] for p in phrases), "phrase with gap sentence")
                self.assertTrue(any(not p["examples"] for p in phrases), "phrase without gap sentence")

    def test_the_test_lexicon_is_valid(self):
        documents, grammar_input = test_input()
        errors, warnings = database.check(documents, grammar=grammar_input)
        self.assertEqual(errors, [])
        # The Swedish file has no sources on purpose (SG-32 shows that case), one card is a draft,
        # and the cross-check of the labels leaves warnings for the manual sample (SG-58).
        self.assertEqual(
            warnings[:2],
            [
                "[sv] P9: entries from a source but no 'sources'",
                "[es grammar] P15: card of es.verb.ser is not reviewed, unit left out of the app file",
            ],
        )
        self.assertEqual(len(warnings), 3)
        self.assertRegex(warnings[2], r"^\[es labels\] P11: \d+ warnings for the manual sample")

    def test_the_test_lexicon_covers_every_ladder_and_form_tables(self):
        documents, grammar_input = test_input()
        catalog = {u["id"]: u for u in grammar_input.catalogs["es"]["units"]}
        units = grammar_input.grammars["es"]["units"]
        self.assertEqual({catalog[u["unit"]]["ladder"] for u in units}, {"form", "contrast", "syntax", "agreement"})
        self.assertEqual({u["card"]["status"] for u in units}, {"draft", "reviewed"})
        spanish = next(d for d in documents if d["language"] == "es")
        tables, errors, _ = grammar.generate_form_tables(spanish)
        self.assertEqual(errors, [])
        tables = tables["entries"]
        poses = {e["id"]: e.get("pos") for e in spanish["entries"]}
        self.assertEqual({poses[i] for i in tables}, {"verb", "noun", "adjective"})
        self.assertNotIn("sv", grammar_input.catalogs, "Swedish has no units (SG-57)")


class BuildTest(TempDirTest):
    def build(self, *documents: dict, version: int = 1) -> database.Result:
        return database.build(list(documents), self.output, version)

    def test_only_enriched_entries_and_deprecated_ids_are_written(self):
        result = self.build(
            document(
                entry("es-000001", hint="Hinweis", alternatives=["alt"], level="A1", tags=["zeit"]),
                entry("es-000002", "raw"),
                entry("es-000003", "deprecated", replacedBy="es-000001"),
                entry("es-000004", kind="phrase", pos=None, examples=[]),
            ),
            document(entry("sv-000001", gender=["neuter"], pos="noun"), language="sv"),
            version=3,
        )

        rows = self.query("SELECT id, language, kind, pos, genders, hint, alternatives, level, tags FROM entry ORDER BY id")
        self.assertEqual(
            rows,
            [
                ("es-000001", "es", "word", "verb", "[]", "Hinweis", '["alt"]', "A1", '["zeit"]'),
                ("es-000004", "es", "phrase", None, "[]", None, "[]", None, "[]"),
                ("sv-000001", "sv", "word", "noun", '["neuter"]', None, "[]", None, "[]"),
            ],
        )
        self.assertEqual(self.query("SELECT * FROM deprecated_entry"), [("es-000003", "es", "es-000001")])
        self.assertEqual(self.query("SELECT * FROM lexicon_info"), [(1, 3)])
        self.assertEqual(result.entries, {"es": 2, "sv": 1})
        self.assertEqual(result.skipped_raw, {"es": 1, "sv": 0})

    def test_examples_keep_their_order_and_other_forms(self):
        examples = [
            {"text": "Ayer [[hablé]].", "translation": "Gestern sprach ich.", "otherForms": ["hablaba"]},
            {"text": "Yo [[hablo]].", "translation": "Ich spreche."},
        ]
        self.build(document(entry("es-000001", examples=examples)))

        self.assertEqual(
            self.query("SELECT * FROM example ORDER BY position"),
            [
                ("es-000001", 0, "Ayer [[hablé]].", "Gestern sprach ich.", '["hablaba"]', "[]"),
                ("es-000001", 1, "Yo [[hablo]].", "Ich spreche.", "[]", "[]"),
            ],
        )

    def test_sources_are_written_per_language_in_order(self):
        doc = document(entry("es-000001"))
        doc["sources"] = [
            {"name": "A", "license": "CC BY 4.0", "url": "https://example.org", "citation": "Zitat"},
            {"name": "B", "license": "CC0"},
        ]
        self.build(doc)

        self.assertEqual(
            self.query("SELECT * FROM lexicon_source ORDER BY position"),
            [("es", 0, "A", "CC BY 4.0", "https://example.org", "Zitat"), ("es", 1, "B", "CC0", None, None)],
        )

    def test_texts_keep_non_ascii_characters(self):
        self.build(document(entry("es-000001", meanings=["groß", "über"])))

        self.assertEqual(self.query("SELECT meanings FROM entry"), [('["groß","über"]',)])

    def test_synonyms_of_raw_entries_are_left_out_with_a_warning(self):
        result = self.build(
            document(
                entry("es-000001", synonyms=["es-000002", "es-000003"]),
                entry("es-000002", synonyms=["es-000001"]),
                entry("es-000003", "raw", synonyms=["es-000001"]),
            )
        )

        self.assertEqual(self.query("SELECT synonyms FROM entry WHERE id = 'es-000001'"), [('["es-000002"]',)])
        self.assertTrue(any("left out: ['es-000003']" in w for w in result.warnings), result.warnings)

    def test_a_new_build_needs_a_higher_version_and_keeps_the_ids(self):
        self.build(document(entry("es-000001"), entry("es-000002", "deprecated")), version=2)

        with self.assertRaisesRegex(BuildError, "version 2 is not higher than version 2"):
            self.build(document(entry("es-000001"), entry("es-000002", "deprecated")), version=2)
        with self.assertRaisesRegex(BuildError, r"P2: 1 id\(s\) of lexicon version 2 are missing: es-000002"):
            self.build(document(entry("es-000001")), version=3)
        with self.assertRaisesRegex(BuildError, "P2: deprecated id.* active again: es-000002"):
            self.build(document(entry("es-000001"), entry("es-000002")), version=3)
        with self.assertRaisesRegex(BuildError, r"P2: 1 active id\(s\) of lexicon version 2 are raw now.*: es-000001"):
            self.build(document(entry("es-000001", "raw"), entry("es-000002", "deprecated")), version=3)
        self.assertEqual(self.query("SELECT version FROM lexicon_info"), [(2,)])

        self.build(document(entry("es-000001"), entry("es-000002", "deprecated"), entry("es-000003")), version=3)
        self.assertEqual(self.query("SELECT version FROM lexicon_info"), [(3,)])


class InvalidInputTest(TempDirTest):
    """Invalid input stops the build with a message and leaves no or the old file (AC #3)."""

    CASES = {
        "schema": (document(entry("es-000001", meanings=[])), "schema: entries/0/meanings"),
        "unknown format version": ({**document(entry("es-000001")), "formatVersion": 3}, "unknown formatVersion 3"),
        "format version 1": (
            {**document(entry("es-000001")), "formatVersion": 1},
            "formatVersion 1 is no longer built: lift it once with tools/lexicon/upgrade_format.py",
        ),
        "P1 duplicate id": (document(entry("es-000001"), entry("es-000001")), "P1: duplicate ID es-000001"),
        "P3 self": (document(entry("es-000001", synonyms=["es-000001"])), "P3: es-000001 lists itself"),
        "P3 missing": (document(entry("es-000001", synonyms=["es-000009"])), "P3: synonym es-000009 of es-000001"),
        "P3 deprecated": (
            document(entry("es-000001", synonyms=["es-000002"]), entry("es-000002", "deprecated")),
            "P3: synonym es-000002",
        ),
        "P4": (document(entry("es-000001", "deprecated", replacedBy="es-000009")), "P4: replacedBy es-000009"),
        "P5": (document(entry("es-000001", meanings=["über"])), "P5: text not in NFC"),
    }

    def test_each_error_is_reported_and_nothing_is_written(self):
        for name, (doc, message) in self.CASES.items():
            with self.subTest(name):
                with self.assertRaises(BuildError) as raised:
                    database.build([doc], self.output, version=1)
                self.assertIn(message, str(raised.exception))
                self.assertIn("nothing written", str(raised.exception))
                self.assertFalse(self.output.parent.exists() and any(self.output.parent.iterdir()))

    def test_two_files_of_one_language_are_refused(self):
        with self.assertRaisesRegex(BuildError, "two input files for language es"):
            database.build([document(entry("es-000001")), document(entry("es-000002"))], self.output, 1)

    def test_an_existing_file_stays_unchanged(self):
        database.build([document(entry("es-000001"))], self.output, version=1)
        before = self.output.read_bytes()

        with self.assertRaises(BuildError):
            database.build([document(entry("es-000001", meanings=[]))], self.output, version=2)

        self.assertEqual(self.output.read_bytes(), before)

    def test_a_p6_one_sided_synonym_is_only_a_warning(self):
        result = database.build(
            [document(entry("es-000001", synonyms=["es-000002"]), entry("es-000002"))], self.output, 1
        )

        self.assertIn("[es] P6: es-000001 lists es-000002 as synonym, but not the other way round", result.warnings)


class CommandLineTest(TempDirTest):
    def run_main(self, *args: str) -> tuple[int, str, str]:
        out, err = io.StringIO(), io.StringIO()
        with contextlib.redirect_stdout(out), contextlib.redirect_stderr(err):
            code = build_db.main(list(args))
        return code, out.getvalue(), err.getvalue()

    def write_input(self, *documents: dict) -> None:
        (self.dir / "lexicon").mkdir(exist_ok=True)
        for doc in documents:
            (self.dir / "lexicon" / f"{doc['language']}.json").write_text(json.dumps(doc), encoding="utf-8")

    def test_data_dir_writes_the_asset_folder(self):
        self.write_input(document(labelled_entry("es-000001")), document(entry("sv-000001"), language="sv"))

        code, out, _ = self.run_main("--data-dir", str(self.dir), "--version", "4")

        self.assertEqual(code, 0)
        self.assertIn("from es.json, sv.json", out)
        asset = self.dir / "app-assets" / "lexicon" / "lexicon.db"
        self.assertEqual(self.query("SELECT version FROM lexicon_info", asset), [(4,)])
        self.assertEqual(
            self.query("SELECT entry_id, units FROM example ORDER BY entry_id", asset),
            [("es-000001", '["es.satz.aussage","es.praes.ar"]'), ("sv-000001", "[]")],
        )

    def test_data_dir_reads_the_grammar_file_and_the_repository_catalog(self):
        self.write_input(document(labelled_entry("es-000001")))
        (self.dir / "grammar").mkdir()
        examples = [
            {"text": "[[Hablo]] español.", "translation": "Ich spreche Spanisch.", "units": ["es.satz.aussage", "es.praes.ar"]}
        ] * 2
        grammar_file = {
            "formatVersion": 1,
            "language": "es",
            "units": [
                {"unit": "es.praes.ar", "card": {"status": "reviewed", "rule": "Regel.", "examples": examples}, "sentences": examples * 3}
            ],
        }
        (self.dir / "grammar" / "es.json").write_text(json.dumps(grammar_file), encoding="utf-8")

        code, out, _ = self.run_main("--data-dir", str(self.dir), "--version", "1")

        self.assertEqual(code, 0)
        self.assertIn("[es] grammar units: 1, unit sentences: 6, form tables: 1", out)
        asset = self.dir / "app-assets" / "lexicon" / "lexicon.db"
        self.assertEqual(self.query("SELECT id, position FROM grammar_unit", asset), [("es.praes.ar", 4)])

    def test_units_are_required_for_a_language_with_a_catalog(self):
        self.write_input(document(entry("es-000001")))

        code, _, err = self.run_main("--data-dir", str(self.dir), "--version", "1")

        self.assertEqual(code, 1)
        self.assertIn("es-000001: enriched verb without inflection", err)
        self.assertIn("es-000001 example 0: enriched entry without units", err)

    def test_errors_go_to_stderr_with_exit_code_1(self):
        self.write_input(document(entry("es-000001", synonyms=["es-000009"])))

        code, _, err = self.run_main("--data-dir", str(self.dir), "--version", "1")

        self.assertEqual(code, 1)
        self.assertIn("error: invalid input, nothing written", err)
        self.assertIn("P3: synonym es-000009", err)
        self.assertFalse((self.dir / "app-assets").exists())

    def test_missing_input_is_reported(self):
        code, _, err = self.run_main("--data-dir", str(self.dir), "--version", "1")

        self.assertEqual(code, 1)
        self.assertIn("no es.json or sv.json in", err)


if __name__ == "__main__":
    unittest.main()
