"""Requests and responses for the enrichment over the Message Batches API (SG-10.4, doc-3 E15).

This module builds the requests and reads the answers. It makes no network calls; the
command line tool enrich_batch.py sends the requests with the Anthropic SDK.
"""

from __future__ import annotations

import copy
import json
import re
from dataclasses import dataclass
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

# Thinking counts as output. Claude Haiku 5.5 at effort medium used all of 32000 tokens for thinking
# on a package of 50 entries, Claude Opus 5.6 up to 25000 (SG-73); the models allow 128000.
MAX_TOKENS = 64000

# Standard prices in US dollars per million tokens (platform.claude.com/docs/en/about-claude/pricing,
# checked 27.12.2026); cache_write is the 5-minute cache. Only used for the cost estimate in the
# log, the bill in the Claude Console counts.
PRICES = {
    "claude-opus-5-6": {"input": 4.00, "output": 20.00, "cache_read": 0.20, "cache_write": 5.00},
    "claude-opus-5-5": {"input": 4.00, "output": 20.00, "cache_read": 0.20, "cache_write": 5.00},
    "claude-sonnet-5-6": {"input": 2.00, "output": 10.00, "cache_read": 0.10, "cache_write": 2.50},
    "claude-sonnet-5-5": {"input": 2.00, "output": 10.00, "cache_read": 0.10, "cache_write": 2.50},
    "claude-haiku-5-5": {"input": 0.10, "output": 0.50, "cache_read": 0.01, "cache_write": 0.125},
}
# Claude Haiku 5.5 costs five times as much for a prompt over 100,000 tokens, cache included.
LONG_PROMPT_TOKENS = 100_000
LONG_PROMPT_FACTOR = {"claude-haiku-5-5": 5.0}
BATCH_DISCOUNT = 0.5
MODELS = tuple(PRICES)
EFFORTS = ("low", "medium", "high", "xhigh", "max")

# Model of the batches logged before SG-73, which did not record it.
LEGACY_MODEL = "claude-opus-5-5"


@dataclass(frozen=True)
class Setting:
    model: str
    effort: str

    def __post_init__(self):
        if self.model not in PRICES:
            raise ValueError(f"unknown model {self.model!r}, known: {', '.join(MODELS)}")
        if self.effort not in EFFORTS:
            raise ValueError(f"unknown effort {self.effort!r}, known: {', '.join(EFFORTS)}")


# Model and effort per tool and step, decided by the developer in SG-73 (doc-3 E15): Sonnet makes
# the enrichment, Opus reviews it; the units stay with Opus. The options --model and --effort of
# submit override them for one batch.
SETTINGS = {
    ("enrich", "enrich"): Setting("claude-sonnet-5-6", "medium"),
    ("enrich", "review"): Setting("claude-opus-5-6", "medium"),
    ("enrich", "label"): Setting("claude-sonnet-5-6", "medium"),
    ("units", "make"): Setting("claude-opus-5-6", "medium"),
    ("units", "review"): Setting("claude-opus-5-6", "medium"),
}

USAGE_FIELDS = ("input_tokens", "output_tokens", "cache_read_input_tokens", "cache_creation_input_tokens")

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


def setting(tool: str, step: str, model: str | None = None, effort: str | None = None) -> Setting:
    """The setting of a step of a tool ("enrich" or "units"), with model or effort replaced if given."""
    default = SETTINGS[(tool, step)]
    return Setting(model or default.model, effort or default.effort)


def build_request(
    language: str, kind: str, number: int, document: dict, phrases: list[str] = (), use: Setting | None = None
) -> dict:
    """One batch request. `document` is the input package (enrich, label) or the enriched package
    (review). `phrases` are the fixed phrases of the lexicon, for the labels (doc-11 G11.3).
    `use` is the model and effort, by default the one in SETTINGS."""
    use = use or setting("enrich", kind)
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
            "model": use.model,
            "max_tokens": MAX_TOKENS,
            "output_config": {"effort": use.effort},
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


def estimate_cost(usage: dict, model: str = LEGACY_MODEL) -> float:
    """Estimated cost in US dollars for the token counts of one answer in the Batches API."""
    prices = PRICES[model]
    prompt = sum(usage.get(name, 0) for name in ("input_tokens", "cache_read_input_tokens", "cache_creation_input_tokens"))
    factor = BATCH_DISCOUNT * (LONG_PROMPT_FACTOR.get(model, 1.0) if prompt > LONG_PROMPT_TOKENS else 1.0)
    return factor * (
        usage.get("input_tokens", 0) * prices["input"]
        + usage.get("output_tokens", 0) * prices["output"]
        + usage.get("cache_read_input_tokens", 0) * prices["cache_read"]
        + usage.get("cache_creation_input_tokens", 0) * prices["cache_write"]
    ) / 1_000_000


def usage_of(message) -> dict:
    """The token counts of an answer of the SDK, missing counts as 0."""
    return {name: getattr(message.usage, name, 0) or 0 for name in USAGE_FIELDS}


def log_usage(entry: dict, key: str, usage: dict) -> float:
    """Record the tokens and estimated cost of one answer in the batch log entry; returns the cost."""
    cost = estimate_cost(usage, entry.get("model", LEGACY_MODEL))
    entry.setdefault("usage", {})[key] = {**usage, "cost": round(cost, 4)}
    return cost


def summary(entry: dict) -> str:
    """One line on a logged batch: step, model, effort, tokens and cost, also per request."""
    model = entry.get("model", LEGACY_MODEL)
    head = f"{entry['kind']} {model} {entry.get('effort', '?')}"
    usage = entry.get("usage")
    if not usage:
        return f"{head}: {entry.get('estimatedCost', 0):.2f} USD (no tokens logged)"
    totals = {name: sum(u.get(name, 0) for u in usage.values()) for name in USAGE_FIELDS}
    cost = sum(u["cost"] for u in usage.values())
    return (
        f"{head}: {len(usage)} requests, input {totals['input_tokens']}"
        f" + cache read {totals['cache_read_input_tokens']} + cache write {totals['cache_creation_input_tokens']},"
        f" output {totals['output_tokens']} tokens, {cost:.2f} USD ({cost / len(usage):.3f} USD per request)"
    )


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
