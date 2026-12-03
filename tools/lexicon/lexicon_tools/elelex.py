"""Reader for ELELex (Spanish, CEFRLex project), a TSV file with one row per lemma and tag.

The tag follows the FreeLing (EAGLES) tagset. Only the first letters matter here:
category, type and, for common nouns, gender.
"""

from __future__ import annotations

import csv
import re
from pathlib import Path

from .model import Candidate, nfc

_LEVEL_COLUMNS = (("A1", "a1"), ("A2", "a2"), ("B1", "b1"), ("B2", "b2"), ("C1", "c1"))
_TAG_RE = re.compile(r"^[A-Za-z][A-Za-z0-9]*$")

ARTICLE = "article"

# Tag prefix -> part of speech of the exchange format. Longer prefixes are tried first.
_TAG_POS = {
    "AQ": "adjective",
    "AO": "adjective",
    "AP": "pronoun",
    "VM": "verb",
    "VA": "verb",
    "VS": "verb",
    "VP": "verb",
    "RG": "adverb",
    "RN": "adverb",
    "SP": "preposition",
    "CC": "conjunction",
    "CS": "conjunction",
    "DA": ARTICLE,
    "DI": "determiner",
    "DD": "determiner",
    "DP": "determiner",
    "DE": "determiner",
    "DT": "determiner",
    "DN": "determiner",
    "PP": "pronoun",
    "PI": "pronoun",
    "PD": "pronoun",
    "PR": "pronoun",
    "PT": "pronoun",
    "PX": "pronoun",
    "PE": "pronoun",
    "P0": "pronoun",
    "Z": "numeral",
}

_NOUN_GENDER = {"M": {"masculine"}, "F": {"feminine"}, "C": {"masculine", "feminine"}}


def map_tag(tag: str) -> tuple[str | None, set[str], str | None]:
    """Map an ELELex tag to (pos, gender, rejection reason).

    Exactly one of pos and reason is set. pos may be ARTICLE, which the build drops.
    """
    tag = tag.strip()
    if not _TAG_RE.match(tag):
        return None, set(), "malformed tag"
    tag = tag.upper()
    if tag.startswith("NP"):
        return None, set(), "proper name"
    if tag.startswith("NC"):
        return "noun", set(_NOUN_GENDER.get(tag[2:3], set())), None
    if tag == "I":
        return "interjection", set(), None
    for prefix in sorted(_TAG_POS, key=len, reverse=True):
        if tag.startswith(prefix):
            return _TAG_POS[prefix], set(), None
    return None, set(), "unknown tag"


def first_level(row: dict[str, str]) -> str | None:
    """The first CEFR level on which the lemma occurs in the source texts."""
    for level, column in _LEVEL_COLUMNS:
        if float(row[f"level_freq@{column}"]) > 0:
            return level
    return None


def read(path: Path) -> tuple[list[Candidate], list[tuple[str, str]]]:
    """Read ELELex. Returns candidates and rejected rows as (lemma, reason)."""
    candidates: list[Candidate] = []
    rejected: list[tuple[str, str]] = []
    with path.open(encoding="utf-8", newline="") as handle:
        for row in csv.DictReader(handle, delimiter="\t"):
            lemma = nfc(row["word"].replace("_", " "))
            pos, gender, reason = map_tag(row["tag"])
            if reason is None and " " in lemma:
                # Multiword units in ELELex are mostly names of places and institutions;
                # fixed expressions come from the curated list instead.
                reason = "multiword unit"
            if reason is not None:
                rejected.append((lemma, reason))
                continue
            candidates.append(
                Candidate(
                    lemma=lemma,
                    kind="word",
                    pos=pos,
                    freq=float(row["total_freq@total"]),
                    gender=gender,
                    level=first_level(row),
                ),
            )
    return candidates, rejected
