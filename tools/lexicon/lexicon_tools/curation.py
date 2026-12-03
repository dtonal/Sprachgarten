"""Curated corrections per language, kept in tools/lexicon/curation/<language>.tsv.

One rule per line, tab-separated, lines starting with # are comments:

    drop  <lemma>  <reading>  <reason>
    note  <lemma>  <reading>  <usage note shown in the app>
    add   <lemma>  <reading>  <rank>  [<comment>]

<reading> selects or describes the entry:
    a part of speech (doc-7 F2), "phrase" for a fixed expression, "*" (drop only) for
    every reading of the lemma; nouns may name their gender: "noun:masculine,feminine".

`drop` removes a source reading before the cut, `note` sets `usageNote` on an entry of
the list, `add` adds an entry that the source lacks (fixed expressions, numerals,
words of the Spanish variety) with an estimated rank.
"""

from __future__ import annotations

from dataclasses import dataclass, field
from pathlib import Path

from .model import POS_VALUES, BuildError, Candidate, nfc

_GENDERS = {"es": {"masculine", "feminine"}, "sv": {"common", "neuter"}}


@dataclass(frozen=True)
class Reading:
    """A part of speech, "phrase" or "*" (any)."""

    value: str

    def matches(self, candidate: Candidate) -> bool:
        if self.value == "*":
            return True
        if self.value == "phrase":
            return candidate.kind == "phrase"
        return candidate.kind == "word" and candidate.pos == self.value


@dataclass
class Curation:
    drops: list[tuple[str, Reading, str]] = field(default_factory=list)
    notes: list[tuple[str, Reading, str]] = field(default_factory=list)
    additions: list[Candidate] = field(default_factory=list)


def _reading(value: str, line_no: int, allow_any: bool) -> tuple[Reading, set[str]]:
    pos, _, genders = value.partition(":")
    if pos == "*" and allow_any:
        return Reading("*"), set()
    if pos != "phrase" and pos not in POS_VALUES:
        raise BuildError(f"line {line_no}: unknown reading '{value}'")
    gender = {g for g in genders.split(",") if g}
    if gender and pos != "noun":
        raise BuildError(f"line {line_no}: only nouns have a gender")
    return Reading(pos), gender


def parse(text: str, language: str) -> Curation:
    curation = Curation()
    seen: set[tuple[str, str, str]] = set()
    for line_no, line in enumerate(text.splitlines(), start=1):
        if not line.strip() or line.lstrip().startswith("#"):
            continue
        columns = [nfc(column) for column in line.split("\t")]
        if len(columns) < 4 or not all(columns[:4]):
            raise BuildError(f"line {line_no}: expected action, lemma, reading and value")
        action, lemma, reading_text, value = columns[:4]
        if (action, lemma, reading_text.partition(":")[0]) in seen:
            raise BuildError(f"line {line_no}: duplicate rule for '{lemma}'")
        seen.add((action, lemma, reading_text.partition(":")[0]))
        if action == "drop":
            reading, _ = _reading(reading_text, line_no, allow_any=True)
            curation.drops.append((lemma, reading, value))
        elif action == "note":
            reading, _ = _reading(reading_text, line_no, allow_any=False)
            curation.notes.append((lemma, reading, value))
        elif action == "add":
            reading, gender = _reading(reading_text, line_no, allow_any=False)
            if not gender <= _GENDERS[language]:
                raise BuildError(f"line {line_no}: gender {sorted(gender)} not valid for '{language}'")
            if not value.isdigit() or int(value) < 1:
                raise BuildError(f"line {line_no}: rank must be a positive integer")
            is_phrase = reading.value == "phrase"
            curation.additions.append(
                Candidate(
                    lemma=lemma,
                    kind="phrase" if is_phrase else "word",
                    pos=None if is_phrase else reading.value,
                    rank=int(value),
                    gender=gender,
                    origin="curation",
                ),
            )
        else:
            raise BuildError(f"line {line_no}: unknown action '{action}'")
    return curation


def load(path: Path, language: str) -> Curation:
    try:
        return parse(path.read_text(encoding="utf-8"), language)
    except BuildError as error:
        raise BuildError(f"{path.name}: {error}") from error
