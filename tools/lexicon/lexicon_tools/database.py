"""Builds the lexicon database of the app from exchange-format files (SG-10.5, doc-3 E8).

The tables come from the Room schema the app exports to app/schemas/: the tool runs the same
CREATE statements and setup queries as Room, so the file matches the app by construction. What the
schema cannot give is the content of each column; ROW_COLUMNS lists the columns the tool fills, and
`load_room_schema` refuses a schema whose columns differ from it.

Only `enriched` entries go into the file, `deprecated` ones only as id (doc-7 F3, F4), `raw`
ones are skipped. Grammar units (doc-7 F10, doc-11 G15) come from the catalog, the grammar file and
the form tables in a `GrammarInput`; only active units with a reviewed card go into the file (P15).
Before anything is written, the input is checked against the exchange format, the rules P1 to P6
and P9 of doc-7 F8 and P10, P14 and P15 of doc-7 F10; errors stop the build.
"""

from __future__ import annotations

import json
import os
import sqlite3
from contextlib import closing
from dataclasses import dataclass, field
from pathlib import Path

from lexicon_tools import grammar as grammar_units
from lexicon_tools import validate
from lexicon_tools.grammar import GrammarInput, PreviousUnits
from lexicon_tools.model import BuildError

REPO_ROOT = Path(__file__).resolve().parents[3]
ROOM_SCHEMA_DIR = REPO_ROOT / "app" / "schemas" / "de.dtonal.sprachgarten.core.data.lexicon.LexiconDatabase"

FORMAT_VERSIONS = (2,)

UPGRADE_HINT = "lift it once with tools/lexicon/upgrade_format.py (doc-7 F10 point 5)"

# Columns of each table and where their values come from (see `_rows`). Must match the Room
# schema exactly; a schema change in the app needs a change here in the same PR (doc-3 E8).
ROW_COLUMNS = {
    "entry": (
        "id",
        "language",
        "kind",
        "lemma",
        "pos",
        "rank",
        "genders",
        "articles",
        "meanings",
        "hint",
        "alternatives",
        "synonyms",
        "level",
        "tags",
        "usage_note",
    ),
    "example": ("entry_id", "position", "text", "translation", "other_forms", "units"),
    "deprecated_entry": ("id", "language", "replaced_by"),
    "lexicon_source": ("language", "position", "name", "license", "url", "citation"),
    "lexicon_info": ("id", "version"),
    "grammar_unit": ("id", "language", "name", "type", "ladder", "level", "position", "prerequisites", "core"),
    "deprecated_unit": ("id", "language"),
    "unit_card": ("unit_id", "rule", "table_header", "table_rows"),
    "unit_card_example": ("unit_id", "position", "text", "translation", "units"),
    "unit_sentence": (
        "unit_id",
        "position",
        "text",
        "translation",
        "units",
        "other_forms",
        "contrast_form",
        "wrong_variants",
        "alt_orders",
    ),
    "form_cell": ("entry_id", "cell", "form", "units"),
}

LEXICON_INFO_ID = 1


@dataclass
class RoomSchema:
    """The parts of an exported Room schema the tool needs."""

    version: int
    statements: list[str]
    columns: dict[str, list[str]]


@dataclass
class Result:
    """What a build wrote, for the report."""

    version: int
    schema_version: int
    entries: dict[str, int] = field(default_factory=dict)
    deprecated: dict[str, int] = field(default_factory=dict)
    skipped_raw: dict[str, int] = field(default_factory=dict)
    units: dict[str, int] = field(default_factory=dict)
    unit_sentences: dict[str, int] = field(default_factory=dict)
    form_tables: dict[str, int] = field(default_factory=dict)
    warnings: list[str] = field(default_factory=list)

    def lines(self) -> list[str]:
        lines = [f"Lexicon version {self.version}, Room schema version {self.schema_version}"]
        for language in sorted(self.entries):
            lines.append(
                f"[{language}] entries: {self.entries[language]}, deprecated: {self.deprecated[language]}, "
                f"raw (skipped): {self.skipped_raw[language]}"
            )
        for language in sorted(self.units):
            lines.append(
                f"[{language}] grammar units: {self.units[language]}, unit sentences: "
                f"{self.unit_sentences[language]}, form tables: {self.form_tables[language]}"
            )
        return lines + [f"warning: {w}" for w in self.warnings]


def load_room_schema(schema_dir: Path = ROOM_SCHEMA_DIR) -> RoomSchema:
    """Read the exported schema with the highest version and check it against ROW_COLUMNS."""
    files = sorted((int(p.stem), p) for p in schema_dir.glob("*.json") if p.stem.isdigit())
    if not files:
        raise BuildError(f"no exported Room schema in {schema_dir}")
    version, path = files[-1]
    database = json.loads(path.read_text(encoding="utf-8"))["database"]
    if database["version"] != version:
        raise BuildError(f"{path.name} contains schema version {database['version']}")
    statements: list[str] = []
    columns: dict[str, list[str]] = {}
    for entity in database["entities"]:
        table = entity["tableName"]
        statements.append(entity["createSql"].replace("${TABLE_NAME}", table))
        statements += [index["createSql"].replace("${TABLE_NAME}", table) for index in entity.get("indices", [])]
        columns[table] = [f["columnName"] for f in entity["fields"]]
    statements += database.get("setupQueries", [])
    expected = {table: sorted(cols) for table, cols in ROW_COLUMNS.items()}
    actual = {table: sorted(cols) for table, cols in columns.items()}
    if expected != actual:
        raise BuildError(
            f"Room schema {version} ({path}) does not match the columns this tool writes.\n"
            f"  schema: {actual}\n  tool:   {expected}\n"
            "Adapt ROW_COLUMNS and the row mapping in lexicon_tools/database.py (doc-3 E8)."
        )
    return RoomSchema(version=version, statements=statements, columns=columns)


def read_documents(paths: list[Path]) -> list[dict]:
    """Read exchange-format files; unreadable JSON is a BuildError naming the file."""
    documents = []
    for path in paths:
        try:
            documents.append(json.loads(path.read_text(encoding="utf-8")))
        except (OSError, UnicodeDecodeError, json.JSONDecodeError) as error:
            raise BuildError(f"{path}: cannot read JSON: {error}") from error
    return documents


@dataclass
class Previous:
    """Ids and version of the file a build replaces, for rules P2 and P14."""

    version: int
    ids: set[str]
    deprecated: set[str]
    units: dict[str, PreviousUnits] = field(default_factory=dict)


def read_previous(path: Path) -> Previous | None:
    """Read version and ids of an existing lexicon database, None if there is none."""
    if not path.exists():
        return None
    try:
        with closing(_open_read_only(path)) as connection:
            version = connection.execute("SELECT version FROM lexicon_info WHERE id = ?", (LEXICON_INFO_ID,)).fetchone()
            active = {row[0] for row in connection.execute("SELECT id FROM entry")}
            deprecated = {row[0] for row in connection.execute("SELECT id FROM deprecated_entry")}
            tables = {row[0] for row in connection.execute("SELECT name FROM sqlite_master WHERE type = 'table'")}
            # Files of Room schema 2 and older have no grammar units.
            unit_rows = {
                table: connection.execute(f"SELECT id, language FROM `{table}`").fetchall()
                for table in ("grammar_unit", "deprecated_unit")
                if table in tables
            }
    except sqlite3.Error as error:
        raise BuildError(f"{path} exists but is no lexicon database ({error}); remove it by hand") from error
    if version is None:
        raise BuildError(f"{path} has no lexicon version; remove it by hand")
    units: dict[str, PreviousUnits] = {}
    for table, rows in unit_rows.items():
        for unit_id, language in rows:
            previous = units.setdefault(language, PreviousUnits(version=version[0], in_app=set(), deprecated=set()))
            (previous.in_app if table == "grammar_unit" else previous.deprecated).add(unit_id)
    return Previous(version=version[0], ids=active | deprecated, deprecated=deprecated, units=units)


def check(
    documents: list[dict],
    previous: Previous | None = None,
    grammar: GrammarInput | None = None,
) -> tuple[list[str], list[str]]:
    """Check the input. Returns (errors, warnings); any error stops the build."""
    errors: list[str] = []
    warnings: list[str] = []
    if not documents:
        return ["no input file"], []
    languages: list[str] = []
    for document in documents:
        language = document.get("language", "?") if isinstance(document, dict) else "?"
        if not isinstance(document, dict) or document.get("formatVersion") not in FORMAT_VERSIONS:
            version = document.get("formatVersion") if isinstance(document, dict) else None
            if version in validate.LEXICON_SCHEMAS:
                errors.append(f"[{language}] formatVersion {version} is no longer built: {UPGRADE_HINT}")
            else:
                errors.append(
                    f"[{language}] unknown formatVersion {version!r}, this tool reads {list(FORMAT_VERSIONS)} (doc-7 F7)"
                )
            continue
        languages.append(language)
        schema_errors, schema_warnings = validate.check(document)
        errors += [f"[{language}] {e}" for e in schema_errors]
        warnings += [f"[{language}] {w}" for w in schema_warnings]
        if schema_errors:
            continue  # the reference rules assume a valid structure
        file_errors, file_warnings = _check_references(document)
        errors += [f"[{language}] {e}" for e in file_errors]
        warnings += [f"[{language}] {w}" for w in file_warnings]
    duplicates = sorted({lang for lang in languages if languages.count(lang) > 1})
    errors += [f"two input files for language {lang}" for lang in duplicates]
    if errors:
        return errors, warnings
    grammar = grammar or GrammarInput()
    grammar_errors, grammar_warnings = grammar_units.check(documents, grammar, previous.units if previous else None)
    errors += grammar_errors
    warnings += grammar_warnings
    if previous and not errors:
        errors += _check_previous(documents, previous)
        errors += grammar_units.check_previous_in_app(grammar, previous.units)
    return errors, warnings


def _check_references(document: dict) -> tuple[list[str], list[str]]:
    """Rules P3, P4 and P6 of doc-7 F8 within one file."""
    errors: list[str] = []
    warnings: list[str] = []
    entries = {e["id"]: e for e in document["entries"]}
    active = {i for i, e in entries.items() if e["status"] != "deprecated"}
    for entry_id, entry in entries.items():
        for synonym in entry.get("synonyms", []):
            if synonym == entry_id:
                errors.append(f"P3: {entry_id} lists itself as synonym")
            elif synonym not in active:
                errors.append(f"P3: synonym {synonym} of {entry_id} is missing or deprecated")
            elif entry_id not in entries[synonym].get("synonyms", []):
                warnings.append(f"P6: {entry_id} lists {synonym} as synonym, but not the other way round")
        target = entry.get("replacedBy")
        if target is not None and target not in active:
            errors.append(f"P4: replacedBy {target} of {entry_id} is missing or deprecated")
    return errors, warnings


def _check_previous(documents: list[dict], previous: Previous) -> list[str]:
    """Rule P2 of doc-7 F8 against the file the build replaces.

    Learning progress on a device refers to the ids of the file it was shipped with (doc-3 E7).
    Each of them has to stay in the app file, as active entry or as deprecated one: a missing id,
    or an active one that is only `raw` now and so left out of the app file, would orphan it.
    """
    status = {e["id"]: e["status"] for d in documents for e in d["entries"]}
    missing = sorted(previous.ids - status.keys())
    left_out = sorted(i for i in previous.ids - previous.deprecated if status.get(i) == "raw")
    revived = sorted(i for i in previous.deprecated if status.get(i, "deprecated") != "deprecated")
    errors = []
    if missing:
        errors.append(f"P2: {len(missing)} id(s) of lexicon version {previous.version} are missing: {_some(missing)}")
    if left_out:
        errors.append(
            f"P2: {len(left_out)} active id(s) of lexicon version {previous.version} are raw now "
            f"and would leave the app: {_some(left_out)}"
        )
    if revived:
        errors.append(f"P2: deprecated id(s) are active again: {_some(revived)}")
    return errors


def _some(ids: list[str]) -> str:
    return ", ".join(ids[:10]) + (f" … ({len(ids)} in total)" if len(ids) > 10 else "")


def _json_list(values: list[str] | None) -> str:
    return json.dumps(values or [], ensure_ascii=False, separators=(",", ":"))


def _json_value(value) -> str:
    return json.dumps(value, ensure_ascii=False, separators=(",", ":"))


def _rows(documents: list[dict], version: int, result: Result, grammar: GrammarInput) -> dict[str, list[tuple]]:
    """Table rows in the column order of ROW_COLUMNS."""
    rows: dict[str, list[tuple]] = {table: [] for table in ROW_COLUMNS}
    rows["lexicon_info"].append((LEXICON_INFO_ID, version))
    for document in sorted(documents, key=lambda d: d["language"]):
        language = document["language"]
        entries = sorted(document["entries"], key=lambda e: e["id"])
        in_app = {e["id"] for e in entries if e["status"] == "enriched"}
        result.entries[language] = len(in_app)
        result.skipped_raw[language] = sum(e["status"] == "raw" for e in entries)
        result.deprecated[language] = 0
        for position, source in enumerate(document.get("sources", [])):
            rows["lexicon_source"].append(
                (language, position, source["name"], source["license"], source.get("url"), source.get("citation"))
            )
        for entry in entries:
            if entry["status"] == "deprecated":
                result.deprecated[language] += 1
                target = entry.get("replacedBy")
                if target is not None and target not in in_app:
                    result.warnings.append(f"[{language}] {entry['id']} is replaced by {target}, which is not enriched")
                rows["deprecated_entry"].append((entry["id"], language, target))
                continue
            if entry["status"] != "enriched":
                continue
            # Synonyms of raw entries would point to ids the app does not have (doc-7 F3).
            synonyms = [s for s in entry.get("synonyms", []) if s in in_app]
            left_out = [s for s in entry.get("synonyms", []) if s not in in_app]
            if left_out:
                result.warnings.append(f"[{language}] {entry['id']}: synonyms not enriched yet, left out: {left_out}")
            rows["entry"].append(
                (
                    entry["id"],
                    language,
                    entry["kind"],
                    entry["lemma"],
                    entry.get("pos"),
                    entry["rank"],
                    _json_list(entry.get("gender")),
                    _json_list(entry.get("articles")),
                    _json_list(entry["meanings"]),
                    entry.get("hint"),
                    _json_list(entry.get("alternatives")),
                    _json_list(synonyms),
                    entry.get("level"),
                    _json_list(entry.get("tags")),
                    entry.get("usageNote"),
                )
            )
            for position, example in enumerate(entry["examples"]):
                rows["example"].append(
                    (
                        entry["id"],
                        position,
                        example["text"],
                        example["translation"],
                        _json_list(example.get("otherForms")),
                        _json_list(example.get("units")),
                    )
                )
        _grammar_rows(rows, language, in_app, grammar, result)
    return rows


def _grammar_rows(
    rows: dict[str, list[tuple]],
    language: str,
    in_app: set[str],
    grammar: GrammarInput,
    result: Result,
) -> None:
    """Rows of the grammar tables of one language (doc-11 G15.1)."""
    catalog = grammar.catalogs.get(language)
    if catalog is None:
        return
    units = grammar_units.units_in_app(grammar, language)
    unit_ids = {u["id"] for u in units}
    core_units = set(catalog.get("coreUnits", []))
    items = {item["unit"]: item for item in grammar.grammars.get(language, {}).get("units", [])}
    result.units[language] = len(units)
    result.unit_sentences[language] = 0
    for unit in units:
        left_out = [p for p in unit["prerequisites"] if p not in unit_ids]
        if left_out:
            result.warnings.append(f"[{language}] unit {unit['id']} needs {left_out}, which are not in the app file")
        rows["grammar_unit"].append(
            (
                unit["id"],
                language,
                unit["name"],
                unit["type"],
                unit["ladder"],
                unit["level"],
                unit["position"],
                _json_list(unit["prerequisites"]),
                1 if unit["id"] in core_units else 0,
            )
        )
        card = items[unit["id"]]["card"]
        table = card.get("table", {})
        rows["unit_card"].append(
            (unit["id"], card["rule"], _json_list(table.get("header")), _json_value(table.get("rows", [])))
        )
        for position, example in enumerate(card["examples"]):
            rows["unit_card_example"].append(
                (unit["id"], position, example["text"], example["translation"], _json_list(example["units"]))
            )
        for position, sentence in enumerate(items[unit["id"]]["sentences"]):
            result.unit_sentences[language] += 1
            rows["unit_sentence"].append(
                (
                    unit["id"],
                    position,
                    sentence["text"],
                    sentence["translation"],
                    _json_list(sentence["units"]),
                    _json_list(sentence.get("otherForms")),
                    sentence.get("contrastForm"),
                    _json_list(sentence.get("wrongVariants")),
                    _json_list(sentence.get("altOrders")),
                )
            )
    for unit in catalog["units"]:
        if unit["status"] == "deprecated":
            rows["deprecated_unit"].append((unit["id"], language))
    tables = grammar.form_tables.get(language, {}).get("entries", {})
    result.form_tables[language] = 0
    for entry_id, table in sorted(tables.items()):
        if entry_id not in in_app:
            continue
        result.form_tables[language] += 1
        for cell, value in sorted(table.items()):
            rows["form_cell"].append((entry_id, cell, value["form"], _json_list(value["units"])))


def build(
    documents: list[dict],
    output: Path,
    version: int,
    schema: RoomSchema | None = None,
    grammar: GrammarInput | None = None,
) -> Result:
    """Check the documents and write the lexicon database to `output`.

    `grammar` holds catalogs, grammar files and form tables; without it no language has units.

    Raises BuildError without touching `output` if the input is invalid, the version is not
    higher than that of an existing `output`, or the Room schema does not match the tool.
    """
    schema = schema or load_room_schema()
    if version < 1:
        raise BuildError(f"lexicon version must be at least 1, got {version}")
    previous = read_previous(output)
    if previous and version <= previous.version:
        raise BuildError(
            f"lexicon version {version} is not higher than version {previous.version} of {output} (doc-3 E7)"
        )
    grammar = grammar or GrammarInput()
    errors, warnings = check(documents, previous, grammar)
    if errors:
        raise BuildError("invalid input, nothing written:\n  " + "\n  ".join(errors[:50]) + _more(errors, 50))
    result = Result(version=version, schema_version=schema.version, warnings=list(warnings))
    rows = _rows(documents, version, result, grammar)
    output.parent.mkdir(parents=True, exist_ok=True)
    temporary = output.with_name(output.name + ".tmp")
    if temporary.exists():
        temporary.unlink()
    try:
        _write(temporary, schema, rows)
        os.replace(temporary, output)
    finally:
        if temporary.exists():
            temporary.unlink()
    return result


def _more(items: list[str], shown: int) -> str:
    return f"\n  … {len(items) - shown} more" if len(items) > shown else ""


def _write(path: Path, schema: RoomSchema, rows: dict[str, list[tuple]]) -> None:
    connection = sqlite3.connect(path)
    try:
        # A single file without -wal or -journal, as Room expects for a prepackaged database.
        connection.execute("PRAGMA journal_mode = DELETE")
        with connection:
            for statement in schema.statements:
                connection.execute(statement)
            for table, columns in ROW_COLUMNS.items():
                placeholders = ", ".join("?" for _ in columns)
                connection.executemany(
                    f"INSERT INTO `{table}` ({', '.join(f'`{c}`' for c in columns)}) VALUES ({placeholders})",
                    rows[table],
                )
            connection.execute(f"PRAGMA user_version = {schema.version}")
        connection.execute("VACUUM")
    finally:
        connection.close()


def table_contents(path: Path) -> dict[str, list[tuple]]:
    """All rows of all tables, sorted, plus user_version; for comparing two builds."""
    with closing(_open_read_only(path)) as connection:
        tables = [r[0] for r in connection.execute("SELECT name FROM sqlite_master WHERE type = 'table' ORDER BY name")]
        contents = {table: sorted(connection.execute(f"SELECT * FROM `{table}`").fetchall()) for table in tables}
        contents["PRAGMA user_version"] = [connection.execute("PRAGMA user_version").fetchone()]
    return contents


def _open_read_only(path: Path) -> sqlite3.Connection:
    return sqlite3.connect(f"{path.resolve().as_uri()}?mode=ro", uri=True)
