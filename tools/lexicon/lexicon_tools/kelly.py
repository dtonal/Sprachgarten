"""Reader for the Swedish Kelly list (Språkbanken Text), file kelly.xml.

Each <LexicalEntry> has the lemma in <gf>, the part of speech in <pos>, the frequency in
<wpm> (words per million, decimal comma) and the CEFR level 1-6 in <cefr>. Lemmas may
carry remarks in brackets, e.g. "idag (el. i dag)" or "de (vardagl. dom)".
"""

from __future__ import annotations

import re
import xml.etree.ElementTree as ET
from pathlib import Path

from .elelex import ARTICLE
from .model import LEVELS, Candidate, nfc

_POS = {
    "noun-en": ("noun", {"common"}),
    "noun-ett": ("noun", {"neuter"}),
    "noun-en/-ett": ("noun", {"common", "neuter"}),
    "noun": ("noun", set()),
    "verb": ("verb", set()),
    "aux verb": ("verb", set()),
    "adjective": ("adjective", set()),
    "particip": ("adjective", set()),
    "adverb": ("adverb", set()),
    "prep": ("preposition", set()),
    "pronoun": ("pronoun", set()),
    "numeral": ("numeral", set()),
    "subj": ("conjunction", set()),
    "conj": ("conjunction", set()),
    "particle": ("particle", set()),
    "interj": ("interjection", set()),
    "det": ("determiner", set()),
}

_INDEFINITE_ARTICLES = frozenset({"en", "ett"})
_REMARK_RE = re.compile(r"^(?P<base>[^()]+?)\s*\((?P<remark>[^()]*)\)$")
# Labels used in the remarks. Only "el." (alternative spelling) is kept.
_LABELS = ("el.", "vardagl.", "vardgl.", "förk.", "formellt:", "formellt")

# Entries added by hand to the Kelly list carry this placeholder instead of a frequency.
_MANUAL_WPM = 1_000_000.0


def split_remark(gf: str) -> tuple[str, list[str]]:
    """Split a Kelly lemma into the lemma and its alternative spellings ("el.")."""
    gf = nfc(gf)
    match = _REMARK_RE.match(gf)
    if match is None:
        return gf, []
    base = nfc(match.group("base"))
    alternatives: list[str] = []
    label = None
    for part in re.split(r"[;,]", match.group("remark")):
        part = part.strip()
        for candidate in _LABELS:
            if part.startswith(candidate):
                label = candidate
                part = part[len(candidate) :].strip()
                break
        if label == "el." and part and part != base and part not in alternatives:
            alternatives.append(part)
    return base, alternatives


def _text(entry: ET.Element, tag: str) -> str:
    element = entry.find(tag)
    return (element.text or "") if element is not None else ""


def read(path: Path) -> tuple[list[Candidate], list[tuple[str, str]]]:
    """Read kelly.xml. Returns candidates and rejected entries as (lemma, reason)."""
    candidates: list[Candidate] = []
    rejected: list[tuple[str, str]] = []
    for entry in ET.parse(path).getroot().iter("LexicalEntry"):
        lemma, alternatives = split_remark(_text(entry, "gf"))
        raw_pos = _text(entry, "pos").strip()
        if raw_pos == "proper name":
            rejected.append((lemma, "proper name"))
            continue
        if raw_pos not in _POS:
            rejected.append((lemma, "unknown part of speech"))
            continue
        wpm = float(_text(entry, "wpm").replace(",", ".") or 0)
        if _text(entry, "source") == "manual" or wpm >= _MANUAL_WPM:
            rejected.append((lemma, "added by hand without frequency"))
            continue
        pos, gender = _POS[raw_pos]
        if pos == "determiner" and lemma in _INDEFINITE_ARTICLES:
            pos = ARTICLE
        kind = "word"
        if " " in lemma and pos != "verb":
            # Particle and reflexive verbs ("tycka om", "bry sig") stay words (doc-7 F5),
            # every other multiword unit is a fixed expression.
            kind, pos, gender = "phrase", None, set()
        cefr = _text(entry, "cefr").strip()
        candidates.append(
            Candidate(
                lemma=lemma,
                kind=kind,
                pos=pos,
                freq=wpm,
                gender=set(gender),
                level=LEVELS[int(cefr) - 1] if cefr.isdigit() and 1 <= int(cefr) <= 6 else None,
                alternatives=alternatives,
            ),
        )
    return candidates, rejected
