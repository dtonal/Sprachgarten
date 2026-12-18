"""Grammar units in the build: catalog, grammar file and form tables (doc-7 F10, doc-11 G15).

- The catalog (`tools/lexicon/grammar/<language>.catalog.json`, in the repository) lists the units
  of a language. A language with a catalog needs `units` on every example sentence and
  `inflection` on every verb, noun and adjective of its enriched entries; a language without one
  must not use units (decision of the developer, SG-57).
- The grammar file (`grammar/<language>.json`, private storage) holds intro card and sentences per
  unit. Only units with a reviewed card go into the app file (P15).
- Form tables (entry id -> cell -> form and units) are taken as they are. The tool will generate
  them from `inflection` (SG-58); until then `build_db.py` reads `<language>.forms.json`.

Rules checked here: P10, P14 and P15 of doc-7 F10. Everything returns (errors, warnings) or
messages; nothing here writes files.
"""

from __future__ import annotations

import json
from dataclasses import dataclass, field
from pathlib import Path

from lexicon_tools import validate
from lexicon_tools.model import BuildError

# Parts of speech that may carry `inflection`, and those that must when enriched (doc-7 F10).
INFLECTING_POS = frozenset({"verb", "noun", "adjective", "determiner", "pronoun"})
INFLECTION_REQUIRED_POS = frozenset({"verb", "noun", "adjective"})

SYNTAX_LADDER = "syntax"
CONTRAST_LADDER = "contrast"


@dataclass
class GrammarInput:
    """Grammar data of a build, by language. Languages without a catalog have no units."""

    catalogs: dict[str, dict] = field(default_factory=dict)
    grammars: dict[str, dict] = field(default_factory=dict)
    # Form-table documents after form-tables-v1.schema.json: their "entries" map
    # entry id -> cell -> {"form": ..., "units": [...]}. SG-58 can generate them in memory.
    form_tables: dict[str, dict] = field(default_factory=dict)


@dataclass
class PreviousUnits:
    """Unit ids of the file a build replaces, for rule P14."""

    version: int
    in_app: set[str]
    deprecated: set[str]


def read_json(path: Path) -> dict:
    """Read a JSON file; unreadable JSON is a BuildError naming the file."""
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except (OSError, UnicodeDecodeError, json.JSONDecodeError) as error:
        raise BuildError(f"{path}: cannot read JSON: {error}") from error


def read_input(
    languages: list[str],
    catalog_dir: Path,
    grammar_dir: Path,
    forms_dir: Path,
) -> GrammarInput:
    """Read the optional catalog, grammar and form-table files of `languages`.

    The language in each file must match its name; the files are checked later by `check`.
    """
    result = GrammarInput()
    sources: tuple[tuple[dict, Path, str], ...] = (
        (result.catalogs, catalog_dir, "{}.catalog.json"),
        (result.grammars, grammar_dir, "{}.json"),
        (result.form_tables, forms_dir, "{}.forms.json"),
    )
    for language in languages:
        for target, directory, pattern in sources:
            path = directory / pattern.format(language)
            if not path.is_file():
                continue
            document = read_json(path)
            if not isinstance(document, dict) or document.get("language") != language:
                raise BuildError(f"{path}: language must be {language!r}")
            target[language] = document
    return result


def _language_units(catalog: dict) -> tuple[set[str], set[str]]:
    active = {u["id"] for u in catalog["units"] if u["status"] == "active"}
    deprecated = {u["id"] for u in catalog["units"] if u["status"] == "deprecated"}
    return active, deprecated


def check_catalog(catalog: dict, previous: PreviousUnits | None) -> list[str]:
    """Schema and rule P14 for one catalog."""
    errors = validate.schema_errors(catalog, validate.CATALOG_SCHEMA)
    if errors:
        return errors
    units = catalog["units"]
    ids = [u["id"] for u in units]
    errors += [f"P14: duplicate unit ID {i}" for i in sorted({i for i in ids if ids.count(i) > 1})]
    by_id = {u["id"]: u for u in units}
    active = [u for u in units if u["status"] == "active"]
    positions = [u["position"] for u in active]
    errors += [f"P14: position {p} used twice" for p in sorted({p for p in positions if positions.count(p) > 1})]
    for unit in active:
        for prerequisite in unit["prerequisites"]:
            target = by_id.get(prerequisite)
            if target is None or target["status"] != "active":
                errors.append(f"P14: prerequisite {prerequisite} of {unit['id']} is missing or deprecated")
            elif target["position"] >= unit["position"]:
                errors.append(f"P14: prerequisite {prerequisite} of {unit['id']} does not come earlier")
    base = by_id.get(catalog["baseUnit"])
    if base is None or base["status"] != "active":
        errors.append(f"P14: base unit {catalog['baseUnit']} is missing or deprecated")
    if previous:
        missing = sorted((previous.in_app | previous.deprecated) - by_id.keys())
        if missing:
            errors.append(f"P14: unit(s) of lexicon version {previous.version} missing in the catalog: {missing}")
        revived = sorted(i for i in previous.deprecated if i in by_id and by_id[i]["status"] != "deprecated")
        if revived:
            errors.append(f"P14: deprecated unit(s) are active again: {revived}")
    return errors


def _check_units(units: list[str], where: str, active: set[str], base: str | None, need_base: bool) -> list[str]:
    """Rule P10 for one list of unit ids; `base` is required when `need_base` (doc-11 G11.1)."""
    errors = [f"P10: {where}: unit {u} is not an active unit of the catalog" for u in units if u not in active]
    if need_base and base not in units:
        errors.append(f"P10: {where}: units lack the base unit {base}")
    return errors


def check_lexicon(document: dict, catalog: dict | None) -> list[str]:
    """Units and inflection of one valid lexicon file (doc-7 F10, P10)."""
    errors: list[str] = []
    language = document["language"]
    active, _ = _language_units(catalog) if catalog else (set(), set())
    base = catalog["baseUnit"] if catalog else None
    for entry in document["entries"]:
        entry_id = entry["id"]
        enriched = entry["status"] == "enriched"
        if catalog is None:
            if any("units" in example for example in entry.get("examples", [])):
                errors.append(f"P10: {entry_id}: units given, but there is no grammar catalog for {language}")
            continue
        if enriched and entry.get("pos") in INFLECTION_REQUIRED_POS and "inflection" not in entry:
            errors.append(f"{entry_id}: enriched {entry['pos']} without inflection (doc-7 F10)")
        for position, example in enumerate(entry.get("examples", [])):
            where = f"{entry_id} example {position}"
            if "units" not in example:
                if enriched:
                    errors.append(f"{where}: enriched entry without units (doc-7 F10)")
                continue
            errors += _check_units(example["units"], where, active, base, need_base=True)
    return errors


def _marked(text: str) -> bool:
    return "[[" in text


def check_grammar(grammar: dict, catalog: dict | None) -> tuple[list[str], list[str]]:
    """Schema, rule P15 and the fields that depend on the ladder for one grammar file."""
    errors = validate.schema_errors(grammar, validate.GRAMMAR_SCHEMA)
    if errors:
        return errors, []
    language = grammar["language"]
    if catalog is None:
        return [f"P15: grammar file for {language}, but there is no grammar catalog"], []
    messages: list[str] = []
    by_id = {u["id"]: u for u in catalog["units"]}
    active, _ = _language_units(catalog)
    base = catalog["baseUnit"]
    seen: set[str] = set()
    for item in grammar["units"]:
        unit_id = item["unit"]
        unit = by_id.get(unit_id)
        if unit_id in seen:
            errors.append(f"P15: unit {unit_id} appears twice in the grammar file")
            continue
        seen.add(unit_id)
        if unit is None:
            errors.append(f"P15: unit {unit_id} of the grammar file is not in the catalog")
            continue
        if unit["status"] != "active":
            messages.append(f"P15: unit {unit_id} is deprecated, left out of the app file")
            continue
        if item["card"]["status"] != "reviewed":
            messages.append(f"P15: card of {unit_id} is not reviewed, unit left out of the app file")
        for position, example in enumerate(item["card"]["examples"]):
            errors += _check_units(example["units"], f"{unit_id} card example {position}", active, base, True)
        for position, sentence in enumerate(item["sentences"]):
            errors += _check_sentence(sentence, f"{unit_id} sentence {position}", unit, active, base)
    return errors, messages


def _check_sentence(sentence: dict, where: str, unit: dict, active: set[str], base: str) -> list[str]:
    errors = _check_units(sentence["units"], where, active, base, need_base=True)
    ladder = unit["ladder"]
    if unit["id"] not in sentence["units"]:
        errors.append(f"{where}: units lack the unit itself")
    if ladder != SYNTAX_LADDER and not _marked(sentence["text"]):
        errors.append(f"{where}: needs a marked place [[…]] ({ladder} ladder)")
    if "otherForms" in sentence and not _marked(sentence["text"]):
        errors.append(f"{where}: otherForms without a marked place")
    if ladder == CONTRAST_LADDER and "contrastForm" not in sentence:
        errors.append(f"{where}: contrast ladder needs contrastForm")
    if ladder != CONTRAST_LADDER and "contrastForm" in sentence:
        errors.append(f"{where}: contrastForm only for the contrast ladder")
    for name in ("wrongVariants", "altOrders"):
        if ladder != SYNTAX_LADDER and name in sentence:
            errors.append(f"{where}: {name} only for the syntax ladder")
    return errors


def check_form_tables(tables: dict, document: dict | None, catalog: dict | None) -> tuple[list[str], list[str]]:
    """Schema, entry ids and rule P10 for the form tables of one language."""
    errors = validate.schema_errors(tables, validate.FORM_TABLES_SCHEMA)
    if errors:
        return errors, []
    language = tables["language"]
    if catalog is None:
        return [f"form tables for {language}, but there is no grammar catalog"], []
    if document is None:
        return [f"form tables for {language}, but there is no lexicon file"], []
    warnings: list[str] = []
    status = {e["id"]: e["status"] for e in document["entries"]}
    active, _ = _language_units(catalog)
    for entry_id, table in sorted(tables["entries"].items()):
        if entry_id not in status:
            errors.append(f"form table for {entry_id}, which is not in the lexicon file")
            continue
        if status[entry_id] != "enriched":
            warnings.append(f"form table for {entry_id} ({status[entry_id]}) left out of the app file")
        for cell, value in sorted(table.items()):
            errors += _check_units(value["units"], f"{entry_id} form {cell}", active, None, need_base=False)
    return errors, warnings


def check(
    documents: list[dict],
    grammar: GrammarInput,
    previous: dict[str, PreviousUnits] | None = None,
) -> tuple[list[str], list[str]]:
    """All grammar rules for valid lexicon `documents`. Returns (errors, warnings)."""
    errors: list[str] = []
    warnings: list[str] = []
    lexicons = {d["language"]: d for d in documents}
    valid_catalogs: dict[str, dict] = {}
    for language, catalog in sorted(grammar.catalogs.items()):
        catalog_errors = check_catalog(catalog, (previous or {}).get(language))
        errors += [f"[{language} catalog] {e}" for e in catalog_errors]
        if not catalog_errors:
            valid_catalogs[language] = catalog
    unchecked = {language for language in grammar.catalogs if language not in valid_catalogs}
    for language, document in sorted(lexicons.items()):
        if language not in unchecked:
            errors += [f"[{language}] {e}" for e in check_lexicon(document, valid_catalogs.get(language))]
    for language, grammar_file in sorted(grammar.grammars.items()):
        if language in unchecked:
            continue
        file_errors, file_messages = check_grammar(grammar_file, valid_catalogs.get(language))
        errors += [f"[{language} grammar] {e}" for e in file_errors]
        warnings += [f"[{language} grammar] {m}" for m in file_messages]
    for language, tables in sorted(grammar.form_tables.items()):
        if language in unchecked:
            continue
        file_errors, file_warnings = check_form_tables(tables, lexicons.get(language), valid_catalogs.get(language))
        errors += [f"[{language} forms] {e}" for e in file_errors]
        warnings += [f"[{language} forms] {w}" for w in file_warnings]
    return errors, warnings


def units_in_app(grammar: GrammarInput, language: str) -> list[dict]:
    """Catalog units of `language` that go into the app file: active with a reviewed card (P15)."""
    catalog = grammar.catalogs.get(language)
    grammar_file = grammar.grammars.get(language)
    if not catalog or not grammar_file:
        return []
    reviewed = {u["unit"] for u in grammar_file["units"] if u["card"]["status"] == "reviewed"}
    return [u for u in catalog["units"] if u["status"] == "active" and u["id"] in reviewed]


def check_previous_in_app(grammar: GrammarInput, previous: dict[str, PreviousUnits]) -> list[str]:
    """A unit of the previous app file stays in it (P14, like P2 for entries, SG-52).

    Learning progress refers to the unit ids of the file it was made with; a unit whose card went
    back to draft would leave the app and orphan it.
    """
    errors = []
    for language, units in sorted(previous.items()):
        kept = {u["id"] for u in units_in_app(grammar, language)}
        deprecated = {u["id"] for u in grammar.catalogs.get(language, {}).get("units", []) if u["status"] == "deprecated"}
        left = sorted(units.in_app - kept - deprecated)
        if left:
            errors.append(
                f"[{language}] P14: unit(s) of lexicon version {units.version} would leave the app file "
                f"(no reviewed card): {left}"
            )
    return errors
