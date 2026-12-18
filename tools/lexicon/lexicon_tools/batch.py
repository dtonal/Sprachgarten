"""Requests and responses for the enrichment over the Message Batches API (SG-10.4, doc-3 E15).

This module builds the requests and reads the answers. It makes no network calls; the
command line tool enrich_batch.py sends the requests with the Anthropic SDK.
"""

from __future__ import annotations

import copy
import json
import re
from pathlib import Path

from lexicon_tools.enrich import DEFAULT_SIZE

TOOL_DIR = Path(__file__).resolve().parent.parent
REPO_DIR = TOOL_DIR.parent.parent
PROMPT_DIR = TOOL_DIR / "enrichment"
EXAMPLE_DIR = TOOL_DIR / "examples"
CONCEPT_DIR = REPO_DIR / "backlog" / "docs" / "konzept"
FORMAT_DOC = CONCEPT_DIR / "doc-7 - Sprachgarten-–-Austauschformat-für-Lexikon-Daten.md"
GRAMMAR_DOC = CONCEPT_DIR / "doc-11 - Sprachgarten-–-Grammatik-Katalog-und-Progression.md"
CATALOG_DIR = TOOL_DIR / "grammar"

# Sections of doc-11 the model needs for labels and inflection: unit definition, catalog,
# labelling rules and the cross-check that verifies them.
GRAMMAR_SECTIONS = ("G1", "G3", "G11", "G12")

MODEL = "claude-opus-5-5"
EFFORT = "high"
MAX_TOKENS = 32000

# US dollars per million tokens for MODEL in the Batches API (half the standard price).
# Only used for the cost estimate in the log; the bill in the Anthropic Console counts.
BATCH_PRICES = {"input": 2.00, "output": 10.00, "cache_read": 0.10, "cache_write": 2.50}

KINDS = ("enrich", "review", "label")

_CUSTOM_ID = re.compile(r"^(es|sv)-(enrich|review|label)-(\d{3})$")
_SECTION = re.compile(r"## (G\d+) ")
_JSON_BLOCK = re.compile(r"```json[ \t]*\r?\n(.*?)\r?\n```", re.DOTALL)
_MARKDOWN_BLOCK = re.compile(r"```markdown[ \t]*\r?\n(.*?)\r?\n```", re.DOTALL)


class ResponseError(Exception):
    """Raised when a model answer cannot be used."""


def custom_id(language: str, kind: str, number: int) -> str:
    return f"{language}-{kind}-{number:03d}"


def parse_custom_id(value: str) -> tuple[str, str, int]:
    match = _CUSTOM_ID.match(value)
    if not match:
        raise ValueError(f"unknown custom_id {value!r}")
    return match.group(1), match.group(2), int(match.group(3))


def grammar_sections(text: str, wanted: tuple[str, ...] = GRAMMAR_SECTIONS) -> str:
    """The level-2 sections of doc-11 whose heading names one of `wanted`, e.g. "G11"."""
    picked = []
    for chunk in re.split(r"(?m)^(?=## )", text):
        match = _SECTION.match(chunk)
        if match and match.group(1) in wanted:
            picked.append(chunk.strip().removesuffix("---").strip())
    return "\n\n".join(picked)


def system_blocks(language: str, kind: str) -> list[dict]:
    """System prompt: instructions, exchange format and example, the same for every package.

    For a language with a grammar catalog the catalog and the labelling rules of doc-11 come
    along, because every sentence needs its units (doc-7 F10). The last block carries
    cache_control, so packages of one batch can share the prefix.
    """
    if kind not in KINDS:
        raise ValueError(kind)
    parts = [
        ("Arbeitsanweisung für die Anreicherung", (PROMPT_DIR / "anweisung.md").read_text(encoding="utf-8")),
        ("Austauschformat (doc-7)", FORMAT_DOC.read_text(encoding="utf-8")),
        (
            f"Beispieldatei {language}.example.json",
            (EXAMPLE_DIR / f"{language}.example.json").read_text(encoding="utf-8"),
        ),
    ]
    catalog = CATALOG_DIR / f"{language}.catalog.json"
    if catalog.is_file():
        parts.append((f"Katalog {catalog.name}", catalog.read_text(encoding="utf-8")))
        parts.append(("Grammatik-Einheiten (doc-11, Auszug)", grammar_sections(GRAMMAR_DOC.read_text(encoding="utf-8"))))
    if kind == "enrich":
        parts.append(("Ausgabe", (PROMPT_DIR / "api-ausgabe.md").read_text(encoding="utf-8")))
    elif kind == "review":
        parts.append(("Aufgabe: Prüfung", (PROMPT_DIR / "pruefung.md").read_text(encoding="utf-8")))
    else:
        parts.append(("Aufgabe: Nachanreicherung", (PROMPT_DIR / "nachanreicherung.md").read_text(encoding="utf-8")))
    blocks = [{"type": "text", "text": f"<{title}>\n{text.strip()}\n</{title}>"} for title, text in parts]
    blocks[-1]["cache_control"] = {"type": "ephemeral"}
    return blocks


def _as_json(document: dict) -> str:
    return json.dumps(document, ensure_ascii=False, indent=2)


def build_request(language: str, kind: str, number: int, document: dict, phrases: list[str] = ()) -> dict:
    """One batch request. `document` is the input package (enrich, label) or the enriched package
    (review). `phrases` are the fixed phrases of the lexicon, for the labels (doc-11 G11.3)."""
    if kind == "enrich":
        text = f"Reichere Paket {number} an.\n\n```json\n{_as_json(document)}\n```"
    elif kind == "review":
        text = f"Prüfe das angereicherte Paket {number}.\n\n```json\n{_as_json(document)}\n```"
    else:
        listed = "\n".join(f"- {p}" for p in phrases) or "- (keine)"
        text = (
            f"Ergänze Kennzeichnung und Formangaben für Paket {number} der Nachanreicherung.\n\n"
            f"Feste Wendungen im Lexikon (doc-11 G11.3):\n{listed}\n\n```json\n{_as_json(document)}\n```"
        )
    return {
        "custom_id": custom_id(language, kind, number),
        "params": {
            "model": MODEL,
            "max_tokens": MAX_TOKENS,
            "output_config": {"effort": EFFORT},
            "system": system_blocks(language, kind),
            "messages": [{"role": "user", "content": text}],
        },
    }


def extract_answer(text: str) -> tuple[dict, str]:
    """Return the JSON object and the Markdown report of a model answer."""
    match = _JSON_BLOCK.search(text)
    if not match:
        raise ResponseError("answer has no ```json block")
    try:
        data = json.loads(match.group(1))
    except json.JSONDecodeError as error:
        raise ResponseError(f"invalid JSON in the answer: {error}") from error
    if not isinstance(data, dict):
        raise ResponseError("the JSON block is not an object")
    notes = _MARKDOWN_BLOCK.search(text[match.end() :]) or _MARKDOWN_BLOCK.search(text)
    return data, notes.group(1).strip() if notes else ""


def apply_corrections(result: dict, corrections: object) -> tuple[dict, list[dict], list[str]]:
    """Apply review corrections to an enriched package.

    Returns (corrected package, applied corrections, problems). A correction with an unknown
    or mismatching ID is not applied and reported as a problem.
    """
    if not isinstance(corrections, list):
        return copy.deepcopy(result), [], ["'corrections' is not a list"]
    corrected = copy.deepcopy(result)
    positions = {entry.get("id"): index for index, entry in enumerate(corrected["entries"])}
    applied: list[dict] = []
    problems: list[str] = []
    for correction in corrections:
        if not isinstance(correction, dict) or not isinstance(correction.get("entry"), dict):
            problems.append(f"correction without entry: {correction!r:.80}")
            continue
        entry_id = correction.get("id")
        if entry_id not in positions:
            problems.append(f"{entry_id}: not part of the package")
            continue
        if correction["entry"].get("id") != entry_id:
            problems.append(f"{entry_id}: corrected entry has id {correction['entry'].get('id')!r}")
            continue
        corrected["entries"][positions[entry_id]] = copy.deepcopy(correction["entry"])
        applied.append({"id": entry_id, "reason": str(correction.get("reason", "")).strip()})
    return corrected, applied, problems


def estimate_cost(usage: dict) -> float:
    """Estimated cost in US dollars for the token counts of one answer."""
    million = 1_000_000
    return (
        usage.get("input_tokens", 0) * BATCH_PRICES["input"]
        + usage.get("output_tokens", 0) * BATCH_PRICES["output"]
        + usage.get("cache_read_input_tokens", 0) * BATCH_PRICES["cache_read"]
        + usage.get("cache_creation_input_tokens", 0) * BATCH_PRICES["cache_write"]
    ) / million


def next_packages(document: dict, count: int, busy: set[str], size: int = DEFAULT_SIZE) -> list[dict]:
    """The next `count` packages of raw entries by rank, skipping entries already in a package."""
    raw = sorted(
        (e for e in document["entries"] if e["status"] == "raw" and e["id"] not in busy),
        key=lambda e: (e["rank"], e["id"]),
    )
    packages = []
    for start in range(0, min(len(raw), count * size), size):
        packages.append(
            {
                "formatVersion": document["formatVersion"],
                "language": document["language"],
                "variant": document["variant"],
                "note": "Enrichment package (SG-10.4), see tools/lexicon/enrichment/anweisung.md.",
                "entries": copy.deepcopy(raw[start : start + size]),
            }
        )
    return packages
