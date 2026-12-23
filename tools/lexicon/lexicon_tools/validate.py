"""Checks files against their JSON schema and the rules P1, P5 and P9 of doc-7 F8.

Lexicon files are checked against the schema of their `formatVersion` (doc-7 F7); the catalog,
grammar and form-table files of the grammar units (doc-7 F10) against their own schemas. The
remaining rules (P2-P4, P6-P8, P10, P14, P15) concern earlier versions, references and the app
file; the build tool and the enrichment check them.
"""

from __future__ import annotations

import json
import unicodedata
from functools import cache
from pathlib import Path

SCHEMA_DIR = Path(__file__).resolve().parent.parent / "schema"

# Schema of each lexicon format version. The newest is the current one (doc-7 F7).
LEXICON_SCHEMAS = {1: "lexicon-format-v1.schema.json", 2: "lexicon-format-v2.schema.json"}
CURRENT_FORMAT_VERSION = max(LEXICON_SCHEMAS)

CATALOG_SCHEMA = "grammar-catalog-v1.schema.json"
GRAMMAR_SCHEMA = "grammar-v1.schema.json"
FORM_TABLES_SCHEMA = "form-tables-v1.schema.json"
# Export of the lexicon wishes from the app (doc-13 P5.3, SG-94).
WISHES_SCHEMA = "lexicon-wishes-v1.schema.json"


def _texts(value):
    if isinstance(value, str):
        yield value
    elif isinstance(value, list):
        for item in value:
            yield from _texts(item)
    elif isinstance(value, dict):
        for key, item in value.items():
            yield key
            yield from _texts(item)


@cache
def _schema(name: str) -> dict:
    return json.loads((SCHEMA_DIR / name).read_text(encoding="utf-8"))


def schema_errors(document: object, schema_name: str) -> list[str]:
    """Violations of the schema `schema_name` and texts not in NFC (P5)."""
    from jsonschema import Draft202012Validator  # third-party, see requirements.txt

    errors = [
        f"schema: {'/'.join(str(p) for p in error.absolute_path)}: {error.message}"
        for error in Draft202012Validator(_schema(schema_name)).iter_errors(document)
    ]
    errors += [f"P5: text not in NFC: {t!r}" for t in _texts(document) if unicodedata.normalize("NFC", t) != t]
    return errors


def check(document: dict) -> tuple[list[str], list[str]]:
    """Return (errors, warnings) for a lexicon document of any known format version."""
    version = document.get("formatVersion") if isinstance(document, dict) else None
    schema_name = LEXICON_SCHEMAS.get(version) if isinstance(version, int) else None
    if schema_name is None:
        return [f"unknown formatVersion {version!r}, known: {sorted(LEXICON_SCHEMAS)} (doc-7 F7)"], []
    errors = schema_errors(document, schema_name)
    warnings: list[str] = []
    ids = [entry.get("id") for entry in document.get("entries", []) if isinstance(entry, dict)]
    duplicates = sorted({i for i in ids if ids.count(i) > 1}) if len(set(ids)) != len(ids) else []
    errors += [f"P1: duplicate ID {i}" for i in duplicates]
    if document.get("entries") and not document.get("sources"):
        warnings.append("P9: entries from a source but no 'sources'")
    return errors, warnings
