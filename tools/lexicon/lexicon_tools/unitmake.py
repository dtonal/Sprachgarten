"""Intro cards and sentences per unit over the Message Batches API (SG-60, doc-11 G10.3).

One request per grammar unit. This module builds the input of a unit, the requests and the
automatic check of an answer (doc-11 G10.3 point 4). It makes no network calls; the command line
tool units_batch.py sends the requests with the Anthropic SDK, like enrich_batch.py.
"""

from __future__ import annotations

import copy
import json
import re
from collections import Counter
from dataclasses import dataclass, field
from functools import cached_property

from lexicon_tools import batch, grammar, label, validate
from lexicon_tools.batch import GRAMMAR_DOC, ResponseError, grammar_sections
from lexicon_tools.es_forms import strip_accents
from lexicon_tools.es_unitcheck import strip_enclitics

UNITS_DIR = batch.TOOL_DIR / "units"
ENRICH_INSTRUCTION = batch.PROMPT_DIR / "anweisung.md"

KINDS = ("make", "review")

# Units with tight rules (pronoun order, subordinate clauses) used all of 32000 tokens for thinking in
# the first run (SG-60); the model allows 128000.
UNIT_MAX_TOKENS = 64000

# Sentences per unit (doc-11 G10.3: `unitSentencesTarget`) and basic sentences the instruction
# asks for; the cross-check itself demands es_unitcheck.UNIT_MIN_BASIC_SENTENCES.
UNIT_SENTENCES_TARGET = (15, 20)
UNIT_SENTENCES_MIN, UNIT_SENTENCES_MAX = UNIT_SENTENCES_TARGET
UNIT_BASIC_SENTENCES_TARGET = 7

RULE_MAX_SENTENCES = 3
RULE_MAX_WORDS = 60
TABLE_MAX_COLUMNS = 4
SENTENCE_MAX_WORDS = 10
SUBCLAUSE_MAX_WORDS = 12
SUBCLAUSE_UNITS = frozenset(
    {"es.satz.inhalt", "es.satz.kausal-temporal", "es.satz.si-praes", "es.satz.relativ", "es.satz.vergleich"}
)
WRONG_VARIANTS = 2
FORM_LADDER = "form"
AGREEMENT_LADDER = "agreement"

# Words of the unit's forms given to the model; enough to choose from, small enough for the prompt.
FORMS_PER_UNIT = 30

# Contrast units whose two forms belong to two words (ser and estar), not to one (anweisung.md).
TWO_WORD_CONTRASTS = frozenset({"es.verb.ser-estar-adj"})

# The article carries the pattern of this unit, its form-table cell is the noun (anweisung.md).
ARTICLE_UNITS = {"es.nomen.genus-artikel": frozenset({"el", "la", "un", "una"})}

# Sections of doc-11 for cards and sentences: unit, catalog, ladders, card, labels, cross-check.
UNIT_SECTIONS = ("G1", "G3", "G9", "G10", "G11", "G12")

_CUSTOM_ID = re.compile(r"^(es|sv)-unit(make|review)-(\d{3})$")
_CATALOG_ROW = re.compile(r"^\|\s*\d+\s*\|\s*`([^`]+)`\s*\|(?:[^|]*\|){4}\s*(.*?)\s*\|\s*$")
_MARK = re.compile(r"\[\[(.+?)\]\]")
_WORD = re.compile(r"[^\W\d_]+(?:-[^\W\d_]+)*", re.UNICODE)
_ABBREVIATIONS = ("z. B.", "d. h.", "u. a.", "usw.", "bzw.", "etc.")
_SENTENCE_END = re.compile(r"[.!?](?=\s+[A-ZÄÖÜ¿¡]|\s*$)")
_MARKUP = re.compile(r"[*_`#]")


def custom_id(language: str, kind: str, number: int) -> str:
    return f"{language}-unit{kind}-{number:03d}"


def parse_custom_id(value: str) -> tuple[str, str, int]:
    match = _CUSTOM_ID.match(value)
    if not match:
        raise ValueError(f"unknown custom_id {value!r}")
    return match.group(1), match.group(2), int(match.group(3))


def catalog_examples(doc11: str) -> dict[str, str]:
    """Example of every unit from the catalog table in doc-11 G3 (the catalog file has none)."""
    examples = {}
    for line in grammar_sections(doc11, ("G3",)).splitlines():
        match = _CATALOG_ROW.match(line)
        if match:
            examples[match.group(1)] = match.group(2).replace("*", "").strip()
    return examples


def instruction_section(text: str, heading: str) -> str:
    """The level-2 section `heading` of a Markdown instruction, with its heading."""
    for chunk in re.split(r"(?m)^(?=## )", text):
        if chunk.startswith(f"## {heading}"):
            return chunk.strip()
    raise ValueError(f"section {heading!r} not found")


def places(language: str) -> set[str]:
    """Places of the function word list (section "# Orte"), lower case."""
    result: set[str] = set()
    section = ""
    for line in (UNITS_DIR / f"funktionswoerter.{language}.txt").read_text(encoding="utf-8").splitlines():
        if line.lstrip().startswith("#"):
            section = line.strip("# ").split(" ")[0]
        elif section == "Orte":
            result |= {w.lower() for w in line.split()}
    return result


def function_words(language: str) -> list[str]:
    path = UNITS_DIR / f"funktionswoerter.{language}.txt"
    result: list[str] = []
    for line in path.read_text(encoding="utf-8").splitlines():
        if line.strip() and not line.lstrip().startswith("#"):
            result += line.split()
    return result


def words(text: str) -> list[str]:
    """Words of a sentence, lower case, without marking and punctuation."""
    return [w.lower() for w in _WORD.findall(text.replace("[[", "").replace("]]", ""))]


def marked(text: str) -> str | None:
    match = _MARK.search(text)
    return match.group(1) if match else None


@dataclass
class Context:
    """Everything one language needs to build inputs and check answers."""

    language: str
    catalog: dict
    document: dict
    tables: dict[str, dict]
    examples: dict[str, str] = field(default_factory=dict)
    units: dict[str, dict] = field(init=False)
    closure: dict[str, set[str]] = field(init=False)
    enriched: list[dict] = field(init=False)
    known_words: set[str] = field(init=False)
    known_plain: set[str] = field(init=False)
    places: set[str] = field(init=False)
    unit_forms: dict[str, set[str]] = field(init=False)

    @cached_property
    def label_lexicon(self):
        return grammar.LABEL_CHECKS[self.language].build_lexicon(self.document, self.tables)

    def __post_init__(self) -> None:
        self.units = {u["id"]: u for u in self.catalog["units"] if u["status"] == "active"}
        self.closure = {}
        for unit_id in self.units:
            todo, seen = list(self.units[unit_id]["prerequisites"]), set()
            while todo:
                current = todo.pop()
                if current not in seen and current in self.units:
                    seen.add(current)
                    todo += self.units[current]["prerequisites"]
            self.closure[unit_id] = seen
        self.enriched = sorted(
            (e for e in self.document["entries"] if e["status"] == "enriched"), key=lambda e: (e["rank"], e["id"])
        )
        known = {w.lower() for w in function_words(self.language)}
        for entry in self.enriched:
            for text in [entry["lemma"], *entry.get("alternatives", [])]:
                known.update(words(text))
            for cell in self.tables.get(entry["id"], {}).values():
                known.update(words(cell["form"]))
        self.known_words = known
        self.known_plain = {strip_accents(w) for w in known}
        self.places = places(self.language)
        self.unit_forms = {}
        for cells in self.tables.values():
            for cell in cells.values():
                for unit_id in cell["units"]:
                    self.unit_forms.setdefault(unit_id, set()).add(cell["form"].lower())

    @classmethod
    def load(cls, language: str, catalog: dict, document: dict) -> Context:
        tables, _, _ = grammar.generate_form_tables(document)
        doc11 = GRAMMAR_DOC.read_text(encoding="utf-8")
        return cls(language, catalog, document, tables["entries"], catalog_examples(doc11))

    @property
    def base(self) -> str:
        return self.catalog["baseUnit"]

    @property
    def core(self) -> list[str]:
        return list(self.catalog.get("coreUnits", []))

    def card_units(self, unit_id: str) -> list[str]:
        """Units card examples and basic sentences may need (doc-11 G10.3)."""
        allowed = {unit_id, self.base} | self.closure[unit_id]
        for core in self.core:
            allowed |= {core} | self.closure.get(core, set())
        return self._ordered(allowed)

    def sentence_units(self, unit_id: str) -> list[str]:
        """Units sentences per unit may need: the card units and all earlier units."""
        position = self.units[unit_id]["position"]
        earlier = {u for u, unit in self.units.items() if unit["position"] < position}
        return self._ordered(set(self.card_units(unit_id)) | earlier)

    def _ordered(self, ids: set[str]) -> list[str]:
        return sorted(ids, key=lambda u: self.units[u]["position"])

    def forms_of(self, unit_id: str, limit: int = FORMS_PER_UNIT) -> list[dict]:
        """Words of the start package with their cells of the unit, most frequent first."""
        result = []
        for entry in self.enriched:
            cells = {
                cell: value["form"]
                for cell, value in self.tables.get(entry["id"], {}).items()
                if unit_id in value["units"]
            }
            if cells:
                result.append({"lemma": entry["lemma"], "cells": cells})
            if len(result) >= limit:
                break
        return result

    def describe(self, unit_id: str) -> dict:
        unit = self.units[unit_id]
        return {
            "id": unit_id,
            "name": unit["name"],
            "type": unit["type"],
            "ladder": unit["ladder"],
            "level": unit["level"],
            "position": unit["position"],
            "example": self.examples.get(unit_id, ""),
        }

    def build_input(self, unit_id: str) -> dict:
        """Input of one unit (anweisung.md, section "Eingabe")."""
        return {
            "unit": self.describe(unit_id),
            "prerequisites": [self.describe(u) for u in self._ordered(self.closure[unit_id])],
            "allowedForCard": self.card_units(unit_id),
            "allowedForSentences": self.sentence_units(unit_id),
            "forms": self.forms_of(unit_id),
            "phrases": label.phrases(self.document),
        }

    def word_list(self) -> str:
        lines = []
        for entry in self.enriched:
            meaning = entry.get("meanings", ["?"])[0]
            lines.append(f"{entry['lemma']} ({entry.get('pos', 'Wendung')}): {meaning}")
        return "\n".join(lines)


def system_blocks(context: Context, kind: str) -> list[dict]:
    """System prompt, the same for every unit of a batch, so the units share the cached prefix."""
    if kind not in KINDS:
        raise ValueError(kind)
    language = context.language
    enrich_text = ENRICH_INSTRUCTION.read_text(encoding="utf-8")
    parts = [
        ("Arbeitsanweisung für Karten und Sätze je Einheit", (UNITS_DIR / "anweisung.md").read_text(encoding="utf-8")),
        (
            "Kennzeichnung (aus der Arbeitsanweisung der Lexikon-Anreicherung)",
            instruction_section(enrich_text, "Kennzeichnung und Formangaben"),
        ),
        ("Schema der Grammatik-Datei", (batch.TOOL_DIR / "schema" / "grammar-v1.schema.json").read_text(encoding="utf-8")),
        (f"Katalog {language}.catalog.json", json.dumps(context.catalog, ensure_ascii=False, indent=2)),
        (
            "Grammatik-Einheiten (doc-11, Auszug)",
            grammar_sections(GRAMMAR_DOC.read_text(encoding="utf-8"), UNIT_SECTIONS),
        ),
        ("Wortliste des Startpakets (Lemma, Wortart, Hauptbedeutung)", context.word_list()),
        ("Funktionswörter, Namen und Orte", " ".join(function_words(language))),
    ]
    if kind == "review":
        parts.append(("Aufgabe: Prüfung", (UNITS_DIR / "pruefung.md").read_text(encoding="utf-8")))
    blocks = [{"type": "text", "text": f"<{title}>\n{text.strip()}\n</{title}>"} for title, text in parts]
    blocks[-1]["cache_control"] = {"type": "ephemeral"}
    return blocks


def _as_json(value: object) -> str:
    return json.dumps(value, ensure_ascii=False, indent=2)


def build_request(
    context: Context, kind: str, unit_input: dict, output: dict | None = None, use: batch.Setting | None = None
) -> dict:
    """One batch request: make the unit of `unit_input`, or review its `output`. `use` is the model
    and effort, by default the one in batch.SETTINGS."""
    use = use or batch.setting("units", kind)
    unit = unit_input["unit"]
    if kind == "make":
        text = f"Stelle Karte und Sätze für die Einheit {unit['id']} her.\n\n```json\n{_as_json(unit_input)}\n```"
    else:
        text = (
            f"Prüfe Karte und Sätze der Einheit {unit['id']}.\n\nEingabe der Herstellung:\n\n"
            f"```json\n{_as_json(unit_input)}\n```\n\nErgebnis:\n\n```json\n{_as_json(output)}\n```"
        )
    return {
        "custom_id": custom_id(context.language, kind, unit["position"]),
        "params": {
            "model": use.model,
            "max_tokens": UNIT_MAX_TOKENS,
            "output_config": {"effort": use.effort},
            "system": system_blocks(context, kind),
            "messages": [{"role": "user", "content": text}],
        },
    }


def read_item(answer: dict, unit_id: str) -> dict:
    """The unit entry of a make answer, as draft. Raises ResponseError if it is not that unit."""
    if answer.get("unit") != unit_id:
        raise ResponseError(f"answer is for unit {answer.get('unit')!r}, not {unit_id}")
    item = copy.deepcopy(answer)
    if isinstance(item.get("card"), dict):
        item["card"]["status"] = "draft"
    return item


def apply_corrections(item: dict, corrections: object) -> tuple[dict, list[dict], list[str]]:
    """Apply review corrections (pruefung.md) to a unit entry.

    Returns (corrected entry, applied corrections, problems). A correction with an unknown place
    or without a value is not applied and reported as a problem.
    """
    if not isinstance(corrections, list):
        return copy.deepcopy(item), [], ["'corrections' is not a list"]
    corrected = copy.deepcopy(item)
    applied: list[dict] = []
    problems: list[str] = []
    for correction in corrections:
        if not isinstance(correction, dict) or not isinstance(correction.get("value"), dict):
            problems.append(f"correction without value: {correction!r:.80}")
            continue
        where = str(correction.get("where", "")).strip()
        reason = str(correction.get("reason", "")).strip()
        if where == "card":
            value = copy.deepcopy(correction["value"])
            value["status"] = corrected["card"]["status"]
            corrected["card"] = value
        elif re.fullmatch(r"sentence \d+", where) and int(where.split()[1]) < len(corrected["sentences"]):
            corrected["sentences"][int(where.split()[1])] = copy.deepcopy(correction["value"])
        else:
            problems.append(f"{where or '?'}: unknown place")
            continue
        applied.append({"where": where, "reason": reason})
    return corrected, applied, problems


def _rule_sentences(rule: str) -> int:
    text = rule
    for abbreviation in _ABBREVIATIONS:
        text = text.replace(abbreviation, abbreviation.replace(".", ""))
    return max(1, len(_SENTENCE_END.findall(text)))


def _unknown_words(text: str, context: Context) -> list[str]:
    """Words neither in the start package (any form) nor in the function words. An infinitive or
    gerund with attached pronouns counts as known if the bare form is (comprarlo, duchándose)."""
    return [
        word
        for word in words(text)
        if word not in context.known_words and strip_enclitics(word) not in context.known_plain
    ]


def check_item(item: dict, context: Context, unit_id: str) -> tuple[list[str], list[str]]:
    """Automatic check of one made unit (doc-11 G10.3 point 4). Returns (errors, warnings).

    Schema and ladder rules come from the grammar check (P15), the labels and allowed units from the
    cross-check (P11, strict: violations of G10.3 are errors here even though the card is a draft).
    """
    if item.get("unit") != unit_id:
        return [f"entry is for unit {item.get('unit')!r}, not {unit_id}"], []
    wrapped = {"formatVersion": 1, "language": context.language, "units": [item]}
    errors = validate.schema_errors(wrapped, validate.GRAMMAR_SCHEMA)
    if errors:
        return errors, []
    errors, _ = grammar.check_grammar(wrapped, context.catalog)
    warnings: list[str] = []
    unit = context.units[unit_id]
    ladder = unit["ladder"]
    card = item["card"]
    if card["status"] != "draft":
        errors.append(f"{unit_id} card: status must be draft, only the developer sets reviewed")

    # Card: length of the parts and plain text (doc-11 G10.1, G10.3 point 4).
    sentences_in_rule = _rule_sentences(card["rule"])
    if sentences_in_rule > RULE_MAX_SENTENCES:
        errors.append(f"{unit_id} card: rule has {sentences_in_rule} sentences, at most {RULE_MAX_SENTENCES}")
    if len(card["rule"].split()) > RULE_MAX_WORDS:
        warnings.append(f"{unit_id} card: rule has {len(card['rule'].split())} words, about {RULE_MAX_WORDS} at most")
    table = card.get("table")
    texts = [card["rule"], *(cell for row in (table or {}).get("rows", []) for cell in row)]
    texts += (table or {}).get("header", [])
    if any(_MARKUP.search(text) for text in texts):
        warnings.append(f"{unit_id} card: markup characters (* _ ` #) in rule or table, the card shows plain text")
    if table:
        widths = {len(row) for row in table["rows"]} | ({len(table["header"])} if "header" in table else set())
        if len(widths) > 1:
            errors.append(f"{unit_id} card: table rows and header differ in length {sorted(widths)}")
        if max(widths) > TABLE_MAX_COLUMNS:
            warnings.append(f"{unit_id} card: table has {max(widths)} columns, at most {TABLE_MAX_COLUMNS}")

    # Number of sentences.
    count = len(item["sentences"])
    if count < UNIT_SENTENCES_MIN:
        errors.append(f"{unit_id}: {count} sentences, at least {UNIT_SENTENCES_MIN}")
    elif count > UNIT_SENTENCES_MAX:
        warnings.append(f"{unit_id}: {count} sentences, at most {UNIT_SENTENCES_MAX}")
    basic = set(context.card_units(unit_id))
    basic_count = sum(1 for s in item["sentences"] if set(s["units"]) <= basic)
    if basic_count < UNIT_BASIC_SENTENCES_TARGET:
        warnings.append(f"{unit_id}: {basic_count} basic sentences, the instruction asks for {UNIT_BASIC_SENTENCES_TARGET}")

    # Every sentence and card example: length, duplicates, vocabulary, marking.
    max_words = SUBCLAUSE_MAX_WORDS if unit_id in SUBCLAUSE_UNITS else SENTENCE_MAX_WORDS
    seen: Counter[str] = Counter()
    places = [(f"{unit_id} card example {i}", s) for i, s in enumerate(card["examples"])]
    places += [(f"{unit_id} sentence {i}", s) for i, s in enumerate(item["sentences"])]
    for where, sentence in places:
        text = sentence["text"]
        plain = " ".join(words(text))
        if "sentence" in where:
            seen[plain] += 1
            if seen[plain] == 2:
                errors.append(f"{where}: same sentence twice | {text}")
        if len(words(text)) > max_words:
            warnings.append(f"{where}: {len(words(text))} words, at most {max_words} | {text}")
        unknown = _unknown_words(text, context)
        if unknown:
            warnings.append(f"{where}: words outside the start package and function words: {unknown} | {text}")
        warnings += _check_marking(where, sentence, ladder, unit_id, context)
        if ladder == grammar.SYNTAX_LADDER and "sentence" in where:
            errors_and_warnings = _check_syntax(where, sentence)
            errors += errors_and_warnings[0]
            warnings += errors_and_warnings[1]

    # Labels and allowed units (P11, doc-11 G10.3, G12).
    checker = grammar.LABEL_CHECKS.get(context.language)
    if checker is not None:
        label_errors, label_warnings = checker.check_unit_item(
            item, context.label_lexicon, checker.Catalog.of(context.catalog), strict=True
        )
        errors += label_errors
        warnings += [w for w in label_warnings if not _label_noise(w, unit_id, ladder, context)]
    return errors, warnings


_GAPS = re.compile(r"P11: words without form table or entry, maybe verbs: (.*?) \| ")
_A_PLACE = re.compile(r"P11: es\.praep\.a-personal recognised at 'a (\w+)', but not labelled")


def _label_noise(warning: str, unit_id: str, ladder: str, context: Context) -> bool:
    """Cross-check warnings that say nothing here: gaps that are only names and places of the function
    word list, a before a place of the list, and the contrast unit itself, which the cross-check never
    recognises (doc-11 G12)."""
    gaps = _GAPS.search(warning)
    if gaps and all(word.lower() in context.known_words for word in gaps.group(1).split(", ")):
        return True
    place = _A_PLACE.search(warning)
    if place and place.group(1).lower() in context.places:
        return True  # a before a place: llegar a Sevilla
    return ladder == grammar.CONTRAST_LADDER and f"P11: {unit_id} is labelled, but not recognised" in warning


def _check_marking(where: str, sentence: dict, ladder: str, unit_id: str, context: Context) -> list[str]:
    form = marked(sentence["text"])
    if form is None:
        return []
    warnings = []
    if ladder in (FORM_LADDER, AGREEMENT_LADDER):
        expected = ARTICLE_UNITS.get(unit_id) or context.unit_forms.get(unit_id)
        if expected and form.lower() not in expected:
            warnings.append(f"{where}: marked {form!r} is not a form of the unit in the form tables | {sentence['text']}")
    if ladder == grammar.CONTRAST_LADDER and "contrastForm" in sentence:
        contrast = sentence["contrastForm"]
        if contrast.lower() == form.lower():
            warnings.append(f"{where}: contrastForm equals the marked form | {sentence['text']}")
        elif unit_id not in TWO_WORD_CONTRASTS and not any(
            {form.lower(), contrast.lower()} <= {c["form"].lower() for c in cells.values()}
            for cells in context.tables.values()
        ):
            warnings.append(
                f"{where}: marked {form!r} and contrastForm {contrast!r} are not forms of one word | {sentence['text']}"
            )
    return warnings


def _check_syntax(where: str, sentence: dict) -> tuple[list[str], list[str]]:
    errors: list[str] = []
    warnings: list[str] = []
    text = sentence["text"].replace("[[", "").replace("]]", "")
    variants = sentence.get("wrongVariants", [])
    orders = sentence.get("altOrders", [])
    if not variants:
        errors.append(f"{where}: syntax sentence without wrongVariants | {text}")
    elif len(variants) != WRONG_VARIANTS:
        warnings.append(f"{where}: {len(variants)} wrongVariants, the instruction asks for {WRONG_VARIANTS} | {text}")
    right = {text, *orders}
    for variant in variants:
        if variant in right:
            errors.append(f"{where}: wrong variant {variant!r} is a right sentence | {text}")
    tiles = Counter(words(text))
    if variants and not any(Counter(words(v)) - tiles for v in variants):
        warnings.append(f"{where}: no wrong variant has an extra word for the puzzle tiles (stage 3) | {text}")
    for order in orders:
        if Counter(words(order)) != tiles:
            errors.append(f"{where}: altOrder {order!r} has other words than the sentence | {text}")
    return errors, warnings


def merge(grammar_file: dict | None, items: list[dict], language: str, replace_reviewed: bool) -> tuple[dict, list[str]]:
    """Put made units into the grammar file as drafts, in catalog order of the file. Returns the new
    file and the units left out because their card in the file is already reviewed."""
    result = copy.deepcopy(grammar_file) if grammar_file else {
        "formatVersion": 1,
        "language": language,
        "note": "Intro cards and sentences per unit, made with tools/lexicon/units_batch.py (SG-60).",
        "units": [],
    }
    positions = {item["unit"]: index for index, item in enumerate(result["units"])}
    skipped = []
    for item in items:
        index = positions.get(item["unit"])
        if index is None:
            positions[item["unit"]] = len(result["units"])
            result["units"].append(copy.deepcopy(item))
        elif result["units"][index]["card"]["status"] == "reviewed" and not replace_reviewed:
            skipped.append(item["unit"])
        else:
            result["units"][index] = copy.deepcopy(item)
    return result, skipped


def same_content(a: dict, b: dict) -> bool:
    """Equal apart from the card status, which the developer changes in the grammar file."""
    def strip(item: dict) -> dict:
        copied = copy.deepcopy(item)
        copied["card"].pop("status", None)
        return copied

    return strip(a) == strip(b)
