"""Follow-up enrichment of entries that are already enriched: unit labels and inflection (SG-59).

Format version 2 (doc-7 F10) adds `units` to every example sentence and `inflection` to verbs,
nouns and adjectives. Entries enriched under version 1 lack both. The follow-up enrichment sends
them to the model in packages; the model answers only with the new fields, and this module puts
them into the entries. IDs, meanings and sentences therefore stay unchanged by construction
(doc-11 G16.1), and `check_result` confirms it again before a merge, also after a correction by
hand.

The answer of the model is an object
    {"entries": [{"id": "es-000050", "inflection": {...}, "units": [[...], [...]]}, ...]}
with one item per entry of the package; `units` has one list per example sentence, in order, and
`inflection` is left out where the part of speech has none.

Checks: the answer must fit the package (errors in `apply_answer`; the package stays open and is
sent again), the result must pass the schema and rules P10, P11 and P12 within the whole lexicon
(errors in `check_result`; a merge is refused until they are fixed). Warnings are for the
developer's review, like the report of check_units.py.
"""

from __future__ import annotations

import copy
import re

from lexicon_tools import enrich, grammar, validate

LABEL_FIELDS_NOTE = "Follow-up enrichment (SG-59): units and inflection, see tools/lexicon/enrichment/nachanreicherung.md."

_ENTRY_ID = re.compile(r"\b[a-z]{2}-\d{6}\b")


def needs_labels(entry: dict) -> bool:
    """True for an enriched entry that lacks units on a sentence or a required inflection."""
    if entry["status"] != "enriched":
        return False
    if any("units" not in example for example in entry.get("examples", [])):
        return True
    return entry.get("pos") in grammar.INFLECTION_REQUIRED_POS and "inflection" not in entry


def next_packages(document: dict, busy: set[str], size: int = enrich.DEFAULT_SIZE) -> list[dict]:
    """Packages of the enriched entries that need labels, by rank, skipping entries in `busy`."""
    todo = sorted(
        (e for e in document["entries"] if needs_labels(e) and e["id"] not in busy),
        key=lambda e: (e["rank"], e["id"]),
    )
    return [
        {
            "formatVersion": document["formatVersion"],
            "language": document["language"],
            "variant": document["variant"],
            "note": LABEL_FIELDS_NOTE,
            "entries": copy.deepcopy(todo[start : start + size]),
        }
        for start in range(0, len(todo), size)
    ]


def phrases(document: dict) -> list[str]:
    """Lemmas and alternatives of the fixed phrases; patterns inside them do not count (doc-11 G11.3).

    Like the cross-check (es_unitcheck.build_lexicon), raw phrases count as well: the lexicon knows
    them, even if they are not in the app yet.
    """
    found = {
        text
        for e in document["entries"]
        if e["status"] != "deprecated" and e["kind"] == "phrase"
        for text in (e["lemma"], *e.get("alternatives", []))
    }
    return sorted(found)


def apply_answer(package: dict, answer: dict) -> tuple[dict, list[str]]:
    """Put the units and inflection of `answer` into a copy of `package`.

    Returns (result, errors). With errors the result must not be used.
    """
    result = copy.deepcopy(package)
    errors: list[str] = []
    items = answer.get("entries")
    if not isinstance(items, list):
        return result, ["'entries' is not a list"]
    positions = {entry["id"]: index for index, entry in enumerate(result["entries"])}
    seen: set[str] = set()
    for item in items:
        if not isinstance(item, dict):
            errors.append(f"item is no object: {item!r:.80}")
            continue
        entry_id = item.get("id")
        if entry_id not in positions:
            errors.append(f"{entry_id}: not part of the package")
            continue
        if entry_id in seen:
            errors.append(f"{entry_id}: appears twice")
            continue
        seen.add(entry_id)
        unknown = sorted(set(item) - {"id", "units", "inflection"})
        if unknown:
            errors.append(f"{entry_id}: unknown fields {unknown}")
        entry = result["entries"][positions[entry_id]]
        examples = entry.get("examples", [])
        units = item.get("units")
        if not isinstance(units, list) or len(units) != len(examples):
            count = len(units) if isinstance(units, list) else "no"
            errors.append(f"{entry_id}: {count} unit lists for {len(examples)} example sentence(s)")
        elif not all(isinstance(u, list) and all(isinstance(i, str) for i in u) for u in units):
            errors.append(f"{entry_id}: units must be lists of unit ids")
        else:
            for example, labels in zip(examples, units, strict=True):
                example["units"] = list(labels)
        if "inflection" in item:
            if isinstance(item["inflection"], dict):
                entry["inflection"] = copy.deepcopy(item["inflection"])
            else:
                errors.append(f"{entry_id}: inflection is no object")
    errors += [f"{i}: missing in the answer" for i in sorted(set(positions) - seen)]
    return result, errors


def without_labels(entry: dict) -> dict:
    """The entry without the fields of the follow-up enrichment, for comparisons."""
    stripped = copy.deepcopy(entry)
    stripped.pop("inflection", None)
    for example in stripped.get("examples", []):
        example.pop("units", None)
    return stripped


def _mentions(message: str, ids: set[str]) -> bool:
    match = _ENTRY_ID.search(message)
    return bool(match) and match.group(0) in ids


def check_result(document: dict, result: dict, catalog: dict, others: list[dict] = ()) -> tuple[list[str], list[str]]:
    """Errors and warnings for a labelled package within the lexicon `document`.

    `others` are further labelled packages not merged yet; their entries count for the form tables
    and phrases, so that a sentence of this package finds the verbs of the others. Only messages
    about entries of `result` are returned.
    """
    errors: list[str] = []
    before = {e["id"]: e for e in document["entries"]}
    ids = {e["id"] for e in result["entries"]}
    for entry in result["entries"]:
        original = before.get(entry["id"])
        if original is None:
            errors.append(f"{entry['id']}: not in the lexicon")
        elif without_labels(entry) != without_labels(original):
            errors.append(f"{entry['id']}: changed beyond units and inflection")
    if errors:
        return errors, []
    merged = document
    for other in [*others, result]:
        merged = enrich.merge(merged, other)
    schema_errors, _ = validate.check(merged)
    errors += [e for e in schema_errors if _mentions(e, ids) or not _ENTRY_ID.search(e)]
    errors += [e for e in grammar.check_lexicon(merged, catalog) if _mentions(e, ids)]
    if errors:
        return errors, []
    language = merged["language"]
    tables, form_errors, form_warnings = grammar.generate_form_tables(merged)
    grammar_input = grammar.GrammarInput(catalogs={language: catalog}, form_tables={language: tables})
    label_errors, label_warnings = grammar.check_labels(merged, grammar_input, catalog)
    errors += [e for e in form_errors + label_errors if _mentions(e, ids)]
    warnings = [w for w in form_warnings + label_warnings if _mentions(w, ids)]
    return errors, warnings
