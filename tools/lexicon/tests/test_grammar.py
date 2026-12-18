"""Tests for grammar units in the build: catalog, grammar file, form tables (SG-57, doc-7 F10)."""

from __future__ import annotations

import copy
import json
import sqlite3
import tempfile
import unittest
from contextlib import closing
from pathlib import Path

import build_db
from lexicon_tools import database
from lexicon_tools.grammar import GrammarInput
from lexicon_tools.model import BuildError

BASE = "es.satz.aussage"
REPO_CATALOG = build_db.CATALOG_DIR / "es.catalog.json"
EXAMPLES_DIR = Path(build_db.__file__).resolve().parent / "examples"


def unit(unit_id: str, position: int, ladder: str = "form", prerequisites: list[str] | None = None, **fields) -> dict:
    unit_type = {"contrast": "form"}.get(ladder, ladder)
    result = {
        "id": unit_id,
        "status": "active",
        "name": f"Einheit {unit_id}",
        "type": unit_type,
        "ladder": ladder,
        "level": "A1",
        "position": position,
        "prerequisites": prerequisites or [],
    }
    result.update(fields)
    return result


def catalog(*units: dict) -> dict:
    return {
        "formatVersion": 1,
        "language": "es",
        "baseUnit": BASE,
        "coreUnits": ["es.praes.ar"],
        "units": [
            unit(BASE, 1, "syntax"),
            unit("es.praes.ar", 2, prerequisites=[BASE]),
            unit("es.neg.no", 3, "syntax", [BASE]),
            unit("es.kontrast", 4, "contrast", ["es.praes.ar"]),
            unit("es.alt", 5, "agreement", status="deprecated"),
            *units,
        ],
    }


def sentence(text: str = "Yo [[hablo]].", units: list[str] | None = None, **fields) -> dict:
    return {"text": text, "translation": "Übersetzung.", "units": units or [BASE, "es.praes.ar"], **fields}


def card(status: str = "reviewed", **fields) -> dict:
    return {"status": status, "rule": "Eine Regel.", "examples": [sentence(), sentence("No [[hablo]].")], **fields}


def grammar_file(*items: dict) -> dict:
    return {"formatVersion": 1, "language": "es", "units": list(items)}


def basic_sentences(unit_id: str) -> list[dict]:
    """Five sentences that need only the unit, its prerequisites and the core unit es.praes.ar of the
    test catalog, as doc-11 G10.3 requires for every unit."""
    if unit_id in (BASE, "es.praes.ar"):
        one = sentence()
    elif unit_id == "es.neg.no":
        one = sentence("Yo no hablo.", [BASE, "es.neg.no", "es.praes.ar"])
    elif unit_id == "es.kontrast":
        one = sentence(units=[BASE, "es.kontrast", "es.praes.ar"], contrastForm="hablé")
    else:
        one = sentence(units=[BASE, "es.praes.ar", unit_id])
    return [copy.deepcopy(one) for _ in range(5)]


def item(unit_id: str, sentences: list[dict] | None = None, **card_fields) -> dict:
    """A grammar file item; `sentences` come first, followed by the five basic sentences."""
    return {"unit": unit_id, "card": card(**card_fields), "sentences": (sentences or []) + basic_sentences(unit_id)}


def lexicon(*entries: dict) -> dict:
    return {
        "formatVersion": 2,
        "language": "es",
        "variant": "es-ES",
        "sources": [{"name": "Test", "license": "Apache-2.0"}],
        "entries": list(entries) or [verb("es-000001")],
    }


def verb(entry_id: str, status: str = "enriched", **fields) -> dict:
    result = {"id": entry_id, "status": status, "kind": "word", "lemma": "hablar", "pos": "verb", "rank": 1}
    if status == "enriched":
        example = {"text": "Yo [[hablo]].", "translation": "Ich spreche.", "units": [BASE, "es.praes.ar"]}
        result.update(meanings=["sprechen"], inflection={"paradigm": "ar"}, examples=[example])
    result.update(fields)
    return {key: value for key, value in result.items() if value is not None}


def form_tables(entries: dict) -> dict:
    return {"formatVersion": 1, "language": "es", "entries": entries}


def cell(form: str, *units: str) -> dict:
    return {"form": form, "units": list(units)}


class GrammarTest(unittest.TestCase):
    def setUp(self):
        self._dir = tempfile.TemporaryDirectory()
        self.output = Path(self._dir.name) / "lexicon.db"

    def tearDown(self):
        self._dir.cleanup()

    def build(self, documents=None, version: int = 1, **grammar) -> database.Result:
        grammar.setdefault("catalogs", {"es": catalog()})
        # The small test catalog lacks most units the generated tables point to (FormsInBuildTest).
        if grammar["catalogs"]:
            grammar.setdefault("form_tables", form_tables({}))
        grammar_input = GrammarInput(**{key: {"es": value} if key != "catalogs" else value for key, value in grammar.items()})
        return database.build(documents or [lexicon()], self.output, version, grammar=grammar_input)

    def errors(self, documents=None, **grammar) -> str:
        with self.assertRaises(BuildError) as raised:
            self.build(documents, **grammar)
        return str(raised.exception)

    def query(self, sql: str) -> list[tuple]:
        with closing(sqlite3.connect(self.output)) as connection:
            return connection.execute(sql).fetchall()


class TablesTest(GrammarTest):
    def test_units_with_a_reviewed_card_go_into_the_file_with_card_and_sentences(self):
        contrast = sentence("Ayer [[hablé]].", [BASE, "es.kontrast"], contrastForm="he hablado")
        syntax = sentence("Yo no hablo.", [BASE, "es.neg.no"], wrongVariants=["No yo hablo."], altOrders=["No hablo yo."])
        result = self.build(
            grammars=grammar_file(
                item(BASE),
                item("es.praes.ar", [sentence(otherForms=["canto"])], table={"header": ["yo"], "rows": [["-o"]]}),
                item("es.neg.no", [syntax], status="draft"),
                item("es.kontrast", [contrast]),
            )
        )

        self.assertEqual(
            self.query("SELECT id, language, type, ladder, level, position, prerequisites FROM grammar_unit ORDER BY position"),
            [
                (BASE, "es", "syntax", "syntax", "A1", 1, "[]"),
                ("es.praes.ar", "es", "form", "form", "A1", 2, f'["{BASE}"]'),
                ("es.kontrast", "es", "form", "contrast", "A1", 4, '["es.praes.ar"]'),
            ],
        )
        # Core units (catalog field coreUnits, doc-11 G10.3) are flagged for the app (G11.2).
        self.assertEqual(self.query("SELECT id FROM grammar_unit WHERE core = 1"), [("es.praes.ar",)])
        self.assertEqual(self.query("SELECT * FROM deprecated_unit"), [("es.alt", "es")])
        self.assertEqual(
            self.query("SELECT * FROM unit_card WHERE unit_id = 'es.praes.ar'"),
            [("es.praes.ar", "Eine Regel.", '["yo"]', '[["-o"]]')],
        )
        self.assertEqual(self.query("SELECT table_header, table_rows FROM unit_card WHERE unit_id = 'es.kontrast'"), [("[]", "[]")])
        self.assertEqual(
            self.query("SELECT * FROM unit_card_example WHERE unit_id = 'es.kontrast' ORDER BY position"),
            [
                ("es.kontrast", 0, "Yo [[hablo]].", "Übersetzung.", f'["{BASE}","es.praes.ar"]'),
                ("es.kontrast", 1, "No [[hablo]].", "Übersetzung.", f'["{BASE}","es.praes.ar"]'),
            ],
        )
        self.assertEqual(
            self.query(f"SELECT * FROM unit_sentence WHERE position = 0 AND unit_id != '{BASE}' ORDER BY unit_id"),
            [
                ("es.kontrast", 0, "Ayer [[hablé]].", "Übersetzung.", f'["{BASE}","es.kontrast"]', "[]", "he hablado", "[]", "[]"),
                ("es.praes.ar", 0, "Yo [[hablo]].", "Übersetzung.", f'["{BASE}","es.praes.ar"]', '["canto"]', None, "[]", "[]"),
            ],
        )
        self.assertEqual(result.units, {"es": 3})
        self.assertEqual(result.unit_sentences, {"es": 17}, "5 basic sentences per unit, one more for two units")
        self.assertIn("[es grammar] P15: card of es.neg.no is not reviewed, unit left out of the app file", result.warnings)

    def test_a_unit_whose_prerequisite_is_not_in_the_file_gives_a_warning(self):
        result = self.build(grammars=grammar_file(item("es.praes.ar")))

        self.assertIn(f"[es] unit es.praes.ar needs ['{BASE}'], which are not in the app file", result.warnings)

    def test_example_units_and_form_tables_of_enriched_entries_are_written(self):
        tables = form_tables(
            {
                "es-000001": {"pres.1sg": cell("hablo", "es.praes.ar"), "pres.1pl": cell("hablamos", "es.praes.ar")},
                "es-000002": {"pres.1sg": cell("canto", "es.praes.ar")},
            }
        )
        result = self.build([lexicon(verb("es-000001"), verb("es-000002", "raw"))], form_tables=tables)

        self.assertEqual(self.query("SELECT units FROM example"), [(f'["{BASE}","es.praes.ar"]',)])
        self.assertEqual(
            self.query("SELECT * FROM form_cell ORDER BY cell"),
            [
                ("es-000001", "pres.1pl", "hablamos", '["es.praes.ar"]'),
                ("es-000001", "pres.1sg", "hablo", '["es.praes.ar"]'),
            ],
        )
        self.assertEqual(result.form_tables, {"es": 1})
        self.assertIn("[es forms] form table for es-000002 (raw) left out of the app file", result.warnings)

    def test_without_a_catalog_a_language_has_no_units(self):
        plain = verb("es-000001", inflection=None, examples=[{"text": "Yo [[hablo]].", "translation": "Ich spreche."}])

        result = self.build([lexicon(plain)], catalogs={})

        self.assertEqual(self.query("SELECT units FROM example"), [("[]",)])
        self.assertEqual(self.query("SELECT COUNT(*) FROM grammar_unit"), [(0,)])
        self.assertEqual(result.units, {})


class RuleTest(GrammarTest):
    """Each broken rule stops the build with its message."""

    def assert_error(self, message: str, documents=None, **grammar) -> None:
        errors = self.errors(documents, **grammar)
        self.assertIn(message, errors)
        self.assertFalse(self.output.exists())

    def test_p10_units_of_lexicon_sentences(self):
        cases = {
            "unknown unit": ([BASE, "es.nada"], "P10: es-000001 example 0: unit es.nada is not an active unit"),
            "deprecated unit": ([BASE, "es.alt"], "P10: es-000001 example 0: unit es.alt is not an active unit"),
            "base unit missing": (["es.praes.ar"], f"P10: es-000001 example 0: units lack the base unit {BASE}"),
        }
        for name, (units, message) in cases.items():
            with self.subTest(name):
                entry = verb("es-000001", examples=[{"text": "Yo [[hablo]].", "translation": "Ich.", "units": units}])
                self.assert_error(message, [lexicon(entry)])

    def test_units_and_inflection_are_required_with_a_catalog_and_forbidden_without(self):
        no_units = verb("es-000001", examples=[{"text": "Yo [[hablo]].", "translation": "Ich spreche."}])
        self.assert_error("es-000001 example 0: enriched entry without units", [lexicon(no_units)])
        self.assert_error("es-000001: enriched verb without inflection", [lexicon(verb("es-000001", inflection=None))])
        self.assert_error("P10: es-000001: units given, but there is no grammar catalog for es", catalogs={})

    def test_p10_form_tables(self):
        self.assert_error(
            "[es forms] P10: es-000001 form pres.1sg: unit es.nada is not an active unit",
            form_tables=form_tables({"es-000001": {"pres.1sg": cell("hablo", "es.nada")}}),
        )
        self.assert_error(
            "[es forms] form table for es-000009, which is not in the lexicon file",
            form_tables=form_tables({"es-000009": {"pres.1sg": cell("hablo", "es.praes.ar")}}),
        )

    def test_p14_catalog(self):
        def changed(change) -> dict:
            result = catalog()
            change(result)
            return result

        cases = {
            "duplicate id": (lambda c: c["units"].append(unit("es.neg.no", 9)), "P14: duplicate unit ID es.neg.no"),
            "duplicate position": (lambda c: c["units"].append(unit("es.neu", 3)), "P14: position 3 used twice"),
            "prerequisite later": (
                lambda c: c["units"][1].update(prerequisites=["es.neg.no"]),
                "P14: prerequisite es.neg.no of es.praes.ar does not come earlier",
            ),
            "prerequisite missing": (
                lambda c: c["units"][1].update(prerequisites=["es.nada"]),
                "P14: prerequisite es.nada of es.praes.ar is missing or deprecated",
            ),
            "prerequisite deprecated": (
                lambda c: c["units"][1].update(prerequisites=["es.alt"]),
                "P14: prerequisite es.alt of es.praes.ar is missing or deprecated",
            ),
            "base unit": (lambda c: c.update(baseUnit="es.nada"), "P14: base unit es.nada is missing or deprecated"),
            "core unit missing": (lambda c: c.update(coreUnits=["es.alt"]), "P14: core unit es.alt is missing or deprecated"),
            "core unit is the base unit": (lambda c: c.update(coreUnits=[BASE]), f"P14: core unit {BASE} is the base unit"),
            "core unit needs another unit": (
                lambda c: c.update(coreUnits=["es.kontrast"]),
                "P14: core unit es.kontrast needs ['es.praes.ar'], which are neither base nor core units",
            ),
            "core unit of another language": (lambda c: c.update(coreUnits=["sv.verb"]), "[es catalog] schema: coreUnits/0"),
            "schema": (lambda c: c["units"][1].update(ladder="syntax"), "[es catalog] schema: units/1/ladder"),
        }
        for name, (change, message) in cases.items():
            with self.subTest(name):
                self.assert_error(message, catalogs={"es": changed(change)})

    def test_p14_against_the_previous_file(self):
        self.build(grammars=grammar_file(item(BASE), item("es.praes.ar")), version=1)

        without = catalog()
        without["units"] = [u for u in without["units"] if u["id"] != "es.praes.ar"]
        without["coreUnits"] = []
        self.assert_error_kept(
            "P14: unit(s) of lexicon version 1 missing in the catalog: ['es.praes.ar']",
            catalogs={"es": without},
            grammars=grammar_file(item(BASE)),
        )
        self.assert_error_kept(
            "P14: unit(s) of lexicon version 1 would leave the app file (no reviewed card): ['es.praes.ar']",
            grammars=grammar_file(item(BASE), item("es.praes.ar", status="draft")),
        )
        revived = catalog()
        revived["units"][4].update(unit("es.alt", 5, "agreement"))
        self.assert_error_kept(
            "P14: deprecated unit(s) are active again: ['es.alt']",
            catalogs={"es": revived},
            grammars=grammar_file(item(BASE), item("es.praes.ar")),
        )
        # Deprecating a unit of the previous file is allowed (doc-7 F4 rule 5).
        deprecated = catalog()
        deprecated["units"][1] = {"id": "es.praes.ar", "status": "deprecated"}
        deprecated["units"][3]["prerequisites"] = [BASE]
        deprecated["coreUnits"] = []
        base_only = {"unit": BASE, "card": card(examples=[sentence(units=[BASE])] * 2), "sentences": [sentence(units=[BASE])] * 5}
        self.build(catalogs={"es": deprecated}, grammars=grammar_file(base_only), version=2, documents=[self.plain()])
        self.assertEqual(self.query("SELECT id FROM deprecated_unit ORDER BY id"), [("es.alt",), ("es.praes.ar",)])

    def plain(self) -> dict:
        return lexicon(verb("es-000001", examples=[{"text": "Yo [[hablo]].", "translation": "Ich.", "units": [BASE]}]))

    def assert_error_kept(self, message: str, **grammar) -> None:
        before = self.output.read_bytes()
        with self.assertRaises(BuildError) as raised:
            self.build(version=2, **grammar)
        self.assertIn(message, str(raised.exception))
        self.assertEqual(self.output.read_bytes(), before)

    def test_p15_and_fields_of_the_ladder(self):
        cases = {
            "unit not in catalog": (grammar_file(item("es.nada")), "P15: unit es.nada of the grammar file is not in the catalog"),
            "unit twice": (grammar_file(item(BASE), item(BASE)), f"P15: unit {BASE} appears twice"),
            "own unit missing": (
                grammar_file(item("es.neg.no", [sentence("Yo no hablo.", [BASE])])),
                "es.neg.no sentence 0: units lack the unit itself",
            ),
            "form without marking": (
                grammar_file(item("es.praes.ar", [sentence("Yo hablo.")])),
                "es.praes.ar sentence 0: needs a marked place [[…]] (form ladder)",
            ),
            "contrast without counterpart": (
                grammar_file(item("es.kontrast", [sentence(units=[BASE, "es.kontrast"])])),
                "es.kontrast sentence 0: contrast ladder needs contrastForm",
            ),
            "counterpart on the form ladder": (
                grammar_file(item("es.praes.ar", [sentence(contrastForm="hablé")])),
                "es.praes.ar sentence 0: contrastForm only for the contrast ladder",
            ),
            "variants on the form ladder": (
                grammar_file(item("es.praes.ar", [sentence(wrongVariants=["Hablo yo no."])])),
                "es.praes.ar sentence 0: wrongVariants only for the syntax ladder",
            ),
            "other forms without marking": (
                grammar_file(item("es.neg.no", [sentence("Yo no hablo.", [BASE, "es.neg.no"], otherForms=["x"])])),
                "es.neg.no sentence 0: otherForms without a marked place",
            ),
            "card example with unknown unit": (
                grammar_file({"unit": BASE, "card": card(examples=[sentence(units=[BASE, "es.nada"])] * 2), "sentences": []}),
                f"P10: {BASE} card example 0: unit es.nada is not an active unit",
            ),
            "schema": (grammar_file(item(BASE, table={"rows": [["x"]] * 7})), "[es grammar] schema: units/0/card/table/rows"),
        }
        for name, (grammar, message) in cases.items():
            with self.subTest(name):
                self.assert_error(message, grammars=grammar)

    def test_a_grammar_file_needs_a_catalog(self):
        plain = verb("es-000001", inflection=None, examples=[{"text": "Yo [[hablo]].", "translation": "Ich spreche."}])
        self.assert_error(
            "P15: grammar file for es, but there is no grammar catalog",
            [lexicon(plain)],
            catalogs={},
            grammars=grammar_file(item(BASE)),
        )

    def test_a_deprecated_unit_in_the_grammar_file_is_left_out(self):
        result = self.build(grammars=grammar_file(item("es.alt")))

        self.assertIn("[es grammar] P15: unit es.alt is deprecated, left out of the app file", result.warnings)
        self.assertEqual(self.query("SELECT COUNT(*) FROM grammar_unit"), [(0,)])


class FormsInBuildTest(GrammarTest):
    """The build generates the form tables from `inflection` and runs P12 and P11 (SG-58)."""

    def build(self, documents=None, version: int = 1, **grammar) -> database.Result:
        repository = json.loads(REPO_CATALOG.read_text(encoding="utf-8"))
        return database.build(documents, self.output, version, grammar=GrammarInput(catalogs={"es": repository}))

    def test_tables_are_generated_and_written(self):
        result = self.build([lexicon(verb("es-000001"))])

        self.assertEqual(result.form_tables, {"es": 1})
        self.assertEqual(
            self.query("SELECT form, units FROM form_cell WHERE cell IN ('pres.1sg', 'perf.3sg') ORDER BY cell"),
            [("ha hablado", '["es.perf.regular"]'), ("hablo", '["es.praes.ar"]')],
        )

    def test_a_p12_error_stops_the_build(self):
        message = self.errors([lexicon(verb("es-000001", inflection={"paradigm": "ar", "patterns": ["yo-unreg"]}))])

        self.assertIn(
            "[es forms] es-000001 hablar: P12: pattern yo-unreg does not show in any form, forms needs one of ['pres.1sg']",
            message,
        )

    def test_a_p11_error_stops_the_build(self):
        example = {"text": "Yo [[hablo]].", "translation": "Ich spreche.", "units": [BASE]}

        message = self.errors([lexicon(verb("es-000001", examples=[example]))])

        self.assertIn(
            "[es labels] es-000001 example 0: P11: es.praes.ar recognised at 'hablo', but not labelled | Yo [[hablo]].",
            message,
        )

    def test_an_invalid_grammar_file_gives_its_errors_without_p11(self):
        repository = json.loads(REPO_CATALOG.read_text(encoding="utf-8"))
        broken = grammar_file(item("es.praes.ar", sentences=[{"text": "Yo [[hablo]].", "translation": "Ich spreche."}]))

        with self.assertRaises(BuildError) as raised:
            database.build([lexicon()], self.output, 1, grammar=GrammarInput(catalogs={"es": repository}, grammars={"es": broken}))

        self.assertIn("[es grammar]", str(raised.exception))
        self.assertNotIn("[es labels]", str(raised.exception))

    def test_p11_warnings_do_not_stop_the_build_and_are_counted_in_one_line(self):
        example = {"text": "Yo [[hablo]] despacio.", "translation": "Ich spreche langsam.", "units": [BASE, "es.praes.ar"]}

        result = self.build([lexicon(verb("es-000001", examples=[example]))])

        self.assertIn(
            "[es labels] P11: 1 warnings for the manual sample, listed by tools/lexicon/check_units.py", result.warnings
        )


class RepositoryCatalogTest(unittest.TestCase):
    """The Spanish catalog in the repository follows doc-11 G3 and G9.1 (AC #2)."""

    def setUp(self):
        self.catalog = json.loads(REPO_CATALOG.read_text(encoding="utf-8"))
        self.units = self.catalog["units"]

    def test_the_catalog_is_valid(self):
        result = database.check([lexicon()], grammar=GrammarInput(catalogs={"es": self.catalog}))
        self.assertEqual(result, ([], []))

    def test_fifty_units_33_on_a1_17_on_a2_in_the_order_of_the_progression(self):
        self.assertEqual(len(self.units), 50)
        self.assertEqual([u["position"] for u in self.units], list(range(1, 51)))
        levels = [u["level"] for u in self.units]
        self.assertEqual((levels.count("A1"), levels.count("A2")), (33, 17))
        self.assertEqual(self.catalog["baseUnit"], self.units[0]["id"])
        self.assertTrue(all(u["status"] == "active" for u in self.units))

    def test_the_contrast_units_have_the_contrast_ladder(self):
        contrast = {u["id"] for u in self.units if u["ladder"] == "contrast"}
        self.assertEqual(contrast, {"es.indef.perf-kontrast", "es.impf.kontrast", "es.verb.ser-estar-adj"})
        self.assertTrue(all(u["type"] == "form" for u in self.units if u["id"] in contrast))
        others = [u for u in self.units if u["id"] not in contrast]
        self.assertTrue(all(u["ladder"] == u["type"] for u in others))

    def test_the_examples_of_doc_7_are_valid_with_the_catalog(self):
        catalog_input = GrammarInput(catalogs={"es": self.catalog})
        for name in ("es.example.json", "sv.example.json"):
            with self.subTest(name):
                documents = database.read_documents([EXAMPLES_DIR / name])
                errors, _ = database.check(documents, grammar=copy.deepcopy(catalog_input))
                self.assertEqual(errors, [])


if __name__ == "__main__":
    unittest.main()
