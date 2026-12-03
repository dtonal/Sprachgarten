"""Checks a lexicon file against the JSON schema and the rules P1, P5 and P9 of doc-7 F8.

The remaining rules (P2-P4, P6-P8) concern earlier versions, references and enriched
entries; the build tool of SG-10.5 and the enrichment of SG-10.4 check them.
"""

from __future__ import annotations

import json
import unicodedata
from pathlib import Path

SCHEMA_PATH = Path(__file__).resolve().parent.parent / "schema" / "lexicon-format-v1.schema.json"


def _texts(value):
    if isinstance(value, str):
        yield value
    elif isinstance(value, list):
        for item in value:
            yield from _texts(item)
    elif isinstance(value, dict):
        for item in value.values():
            yield from _texts(item)


def check(document: dict) -> tuple[list[str], list[str]]:
    """Return (errors, warnings) for a lexicon document."""
    from jsonschema import Draft202012Validator  # third-party, see requirements.txt

    schema = json.loads(SCHEMA_PATH.read_text(encoding="utf-8"))
    errors = [
        f"schema: {'/'.join(str(p) for p in error.absolute_path)}: {error.message}"
        for error in Draft202012Validator(schema).iter_errors(document)
    ]
    warnings: list[str] = []
    ids = [entry.get("id") for entry in document.get("entries", [])]
    duplicates = sorted({i for i in ids if ids.count(i) > 1}) if len(set(ids)) != len(ids) else []
    errors += [f"P1: duplicate ID {i}" for i in duplicates]
    errors += [f"P5: text not in NFC: {t!r}" for t in _texts(document) if unicodedata.normalize("NFC", t) != t]
    if document.get("entries") and not document.get("sources"):
        warnings.append("P9: entries from a source but no 'sources'")
    return errors, warnings
