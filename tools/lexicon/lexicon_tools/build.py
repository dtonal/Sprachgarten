"""Turns source candidates and curation into a ranked raw list and a file in the exchange format.

Steps, in this order (documented in tools/lexicon/README.md):

1. Filter artefacts: digits, characters outside words, capitals (names, abbreviations),
   single letters that are not prepositions or conjunctions, articles.
2. Apply the curated `drop` rules.
3. Merge readings with the same kind, lemma and part of speech (word forms are already
   lemmatised in both sources). Determiner and pronoun readings of one lemma become one
   entry, because learners do not tell them apart.
4. Drop minor readings of a lemma that has a far more frequent reading (tagging noise
   such as "a" as a noun next to the preposition "a").
5. Sort by frequency and keep the `limit` most frequent entries; rank = position.
6. Apply `note` rules and add the curated `add` entries with their own rank.
"""

from __future__ import annotations

import re
from collections import Counter, defaultdict
from dataclasses import dataclass, field

from .curation import Curation
from .elelex import ARTICLE
from .model import BuildError, Candidate

DEFAULT_LIMIT = 2000

# A reading below this share of the most frequent reading of the same lemma is dropped.
MINOR_READING_SHARE = 0.01

# A gender below this share of the most frequent gender of a noun counts as tagging noise.
MINOR_GENDER_SHARE = 0.2

_WORD_RE = re.compile(r"^[^\W\d_]+(?:[ -][^\W\d_]+)*$")
_SINGLE_LETTER_POS = frozenset({"preposition", "conjunction"})
_GENDER_ORDER = ("masculine", "feminine", "common", "neuter")


@dataclass
class Report:
    rejected: Counter = field(default_factory=Counter)
    curated_drops: list[str] = field(default_factory=list)
    minor_readings: list[str] = field(default_factory=list)
    merged: int = 0
    candidates_after_filter: int = 0
    cut_at: int = 0
    unmatched_notes: list[str] = field(default_factory=list)
    additions: int = 0

    def lines(self) -> list[str]:
        out = ["Rejected by rule:"]
        out += [f"  {reason}: {count}" for reason, count in sorted(self.rejected.items())]
        out.append(f"Dropped by curation: {len(self.curated_drops)}")
        out.append(f"Readings merged: {self.merged}")
        out.append(f"Minor readings dropped: {len(self.minor_readings)} ({', '.join(self.minor_readings[:40])})")
        out.append(f"Candidates before the cut: {self.candidates_after_filter}")
        out.append(f"Kept from the source: {self.cut_at}")
        out.append(f"Curated additions: {self.additions}")
        if self.unmatched_notes:
            out.append(f"Notes for entries outside the list: {', '.join(self.unmatched_notes)}")
        return out


def artefact_reason(candidate: Candidate) -> str | None:
    """Why a source reading is not a basic vocabulary entry, or None if it may stay."""
    lemma = candidate.lemma
    if candidate.pos == ARTICLE:
        return "article"
    if any(char.isdigit() for char in lemma):
        return "digits"
    if not _WORD_RE.match(lemma):
        return "characters outside words"
    if lemma != lemma.lower():
        return "capital letters (name or abbreviation)"
    if len(lemma) == 1 and candidate.pos not in _SINGLE_LETTER_POS:
        return "single letter"
    return None


def _merge(into: Candidate, other: Candidate, sum_frequencies: bool) -> None:
    if sum_frequencies:
        into.freq = (into.freq or 0) + (other.freq or 0)
    else:
        into.freq = max(into.freq or 0, other.freq or 0)
    into.gender |= other.gender
    for gender, weight in other.gender_weight.items():
        into.gender_weight[gender] = into.gender_weight.get(gender, 0.0) + weight
    levels = [level for level in (into.level, other.level) if level]
    into.level = min(levels) if levels else None
    for alternative in other.alternatives:
        if alternative not in into.alternatives:
            into.alternatives.append(alternative)


def rank_candidates(
    candidates: list[Candidate],
    curation: Curation,
    limit: int = DEFAULT_LIMIT,
    sum_frequencies: bool = True,
) -> tuple[list[Candidate], Report]:
    """Run steps 1-6 and return the entries of the raw list, sorted by rank.

    `sum_frequencies` merges the frequencies of readings by adding them (ELELex counts
    each tag separately) or by taking the maximum (Kelly lists some lemmas twice with
    the same counts).
    """
    report = Report()
    kept: list[Candidate] = []
    for candidate in candidates:
        reason = artefact_reason(candidate)
        if reason:
            report.rejected[reason] += 1
        else:
            kept.append(candidate)

    for lemma, reading, reason in curation.drops:
        matches = [c for c in kept if c.lemma == lemma and reading.matches(c)]
        if not matches:
            raise BuildError(f"drop rule matches nothing: {lemma} ({reading.value})")
        kept = [c for c in kept if c not in matches]
        report.curated_drops.append(f"{lemma} ({reading.value}): {reason}")

    by_key: dict[tuple[str, str, str], Candidate] = {}
    for candidate in kept:
        if candidate.key in by_key:
            _merge(by_key[candidate.key], candidate, sum_frequencies)
            report.merged += 1
        else:
            by_key[candidate.key] = candidate

    by_lemma: dict[str, list[Candidate]] = defaultdict(list)
    for candidate in by_key.values():
        if candidate.kind == "word":
            by_lemma[candidate.lemma].append(candidate)
    for readings in by_lemma.values():
        determiners = [c for c in readings if c.pos in ("determiner", "pronoun")]
        if len(determiners) == 2:
            main, other = sorted(determiners, key=lambda c: -(c.freq or 0))
            _merge(main, other, sum_frequencies=True)
            del by_key[other.key]
            readings.remove(other)
            report.merged += 1
        top = max((c.freq or 0) for c in readings)
        for reading in readings:
            if (reading.freq or 0) < top * MINOR_READING_SHARE:
                del by_key[reading.key]
                report.minor_readings.append(f"{reading.lemma}/{reading.pos}")

    ordered = sorted(by_key.values(), key=lambda c: (-(c.freq or 0), c.lemma, c.pos or ""))
    report.candidates_after_filter = len(ordered)
    selected = ordered[:limit]
    report.cut_at = len(selected)
    for position, candidate in enumerate(selected, start=1):
        candidate.rank = position

    selected_by_key = {c.key: c for c in selected}
    for lemma, reading, note in curation.notes:
        matches = [c for c in selected if c.lemma == lemma and reading.matches(c)]
        if not matches:
            report.unmatched_notes.append(lemma)
        for candidate in matches:
            candidate.usage_note = note

    for addition in curation.additions:
        if addition.key in selected_by_key:
            raise BuildError(f"curated addition is already in the list: {addition.lemma} ({addition.pos or 'phrase'})")
        selected_by_key[addition.key] = addition
        selected.append(addition)
        report.additions += 1

    selected.sort(key=lambda c: (c.rank or 0, c.lemma, c.pos or ""))
    return selected, report


def entry_fields(candidate: Candidate) -> dict:
    """Fields of a raw entry (doc-7 F3) without id and status."""
    fields: dict = {"kind": candidate.kind, "lemma": candidate.lemma}
    if candidate.kind == "word":
        fields["pos"] = candidate.pos
    fields["rank"] = candidate.rank
    genders = candidate.main_genders(MINOR_GENDER_SHARE)
    if candidate.pos == "noun" and genders:
        fields["gender"] = [g for g in _GENDER_ORDER if g in genders]
    if candidate.alternatives:
        fields["alternatives"] = list(candidate.alternatives)
    if candidate.level:
        fields["level"] = candidate.level
    if candidate.usage_note:
        fields["usageNote"] = candidate.usage_note
    return fields


def _entry_key(entry: dict) -> tuple[str, str, str]:
    return (entry.get("kind", ""), entry.get("lemma", ""), entry.get("pos", ""))


def _id_number(entry_id: str) -> int:
    return int(entry_id.split("-")[1])


def assign_ids(language: str, built: list[Candidate], existing: list[dict], wish_ids=()) -> tuple[list[dict], list[str]]:
    """Merge the built list into the entries of an earlier file, keeping IDs stable (doc-7 F4).

    - An entry with the same kind, lemma and part of speech keeps its ID. Raw entries are
      rebuilt; enriched entries keep their content and only get the new rank and level.
    - Entries no longer in the list become `deprecated`, nothing is deleted.
    - New entries get the next free number, deprecated entries included.
    Returns the entries sorted by ID and messages for the report.
    """
    messages: list[str] = []
    entries = [dict(entry) for entry in existing]
    active = {_entry_key(e): e for e in entries if e.get("status") != "deprecated"}
    deprecated_keys = {_entry_key(e) for e in entries if e.get("status") == "deprecated"}
    next_number = max((_id_number(e["id"]) for e in entries), default=0) + 1
    seen: set[tuple[str, str, str]] = set()

    built_keys = {_entry_key(entry_fields(c)) for c in built}
    for candidate in built:
        fields = entry_fields(candidate)
        key = _entry_key(fields)
        entry = active.get(key)
        if entry is None:
            # A later correction of the part of speech keeps the ID (doc-7 F4 rule 2):
            # take the only active entry with this kind and lemma that the list no
            # longer matches by its full key.
            orphans = [
                (k, e)
                for k, e in active.items()
                if e["id"] not in wish_ids and k[:2] == key[:2] and k not in built_keys and k not in seen
            ]
            if len(orphans) == 1:
                key, entry = orphans[0]
                if entry["status"] == "raw":
                    messages.append(f"{candidate.lemma} ({entry['id']}): part of speech changed")
        seen.add(key)
        if entry is None:
            if key in deprecated_keys:
                messages.append(f"{candidate.lemma}: was deprecated before, gets a new ID")
            entry = {"id": f"{language}-{next_number:06d}", "status": "raw"}
            next_number += 1
            entries.append(entry)
            active[key] = entry
            entry.update(fields)
        elif entry["status"] == "raw":
            entry_id = entry["id"]
            entry.clear()
            entry.update({"id": entry_id, "status": "raw", **fields})
        else:
            entry["rank"] = fields["rank"]
            if "level" in fields:
                entry["level"] = fields["level"]

    for key, entry in active.items():
        if key not in seen and entry["id"] not in wish_ids:
            entry["status"] = "deprecated"
            messages.append(f"{entry['lemma']} ({entry['id']}): no longer in the list, deprecated")

    entries.sort(key=lambda e: _id_number(e["id"]))
    return entries, messages
