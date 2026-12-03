"""Shared data types for the raw list build."""

from __future__ import annotations

import unicodedata
from dataclasses import dataclass, field

POS_VALUES = frozenset(
    {
        "noun",
        "verb",
        "adjective",
        "adverb",
        "pronoun",
        "determiner",
        "preposition",
        "conjunction",
        "interjection",
        "numeral",
        "particle",
    },
)

LEVELS = ("A1", "A2", "B1", "B2", "C1", "C2")


class BuildError(Exception):
    """Raised when source data or curation cannot be turned into a valid raw list."""


def nfc(text: str) -> str:
    """Return the text in Unicode normal form NFC without surrounding whitespace."""
    return unicodedata.normalize("NFC", text).strip()


@dataclass
class Candidate:
    """One lemma reading taken from a source or added by curation.

    `freq` is the frequency used for ranking (higher is more frequent). It is None for
    curated additions, which carry a fixed `rank` instead.
    """

    lemma: str
    kind: str
    pos: str | None
    freq: float | None = None
    rank: int | None = None
    gender: set[str] = field(default_factory=set)
    level: str | None = None
    alternatives: list[str] = field(default_factory=list)
    usage_note: str | None = None
    origin: str = "source"
    gender_weight: dict[str, float] = field(default_factory=dict)

    def __post_init__(self) -> None:
        if self.gender and not self.gender_weight:
            self.gender_weight = dict.fromkeys(self.gender, self.freq or 1.0)

    def main_genders(self, share: float) -> set[str]:
        """Genders that carry at least `share` of the weight of the most frequent one."""
        if not self.gender_weight:
            return set(self.gender)
        top = max(self.gender_weight.values())
        return {g for g, weight in self.gender_weight.items() if weight >= top * share}

    @property
    def key(self) -> tuple[str, str, str]:
        """Identity of an entry across rebuilds: kind, lemma and part of speech."""
        return (self.kind, self.lemma, self.pos or "")
