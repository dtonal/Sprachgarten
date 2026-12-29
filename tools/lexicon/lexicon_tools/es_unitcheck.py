"""Cross-check of the unit labels of Spanish sentences (rule P11, doc-11 G12).

The labels (`units`) come from the LLM. This check recognises a part of the units in the sentence
itself and compares:

1. Forms from the form tables (doc-11 G12.1 point 1), also forms of two or three words
   (*he hablado*, *me he duchado*). Besides the tables of the enriched entries it knows, only for
   recognising, regular forms of the other entries (raw) and a few verbs it always needs
   (`es_forms.BUILTIN_VERBS`).
2. Signal words and punctuation (point 2): questions, *no* before a verb, *nada/nadie/nunca/ni*,
   *hay*, *usted*, *ir a*, *tener que*/*hay que* + infinitive, *estar* + gerund, comparisons,
   pronouns and subordinate clauses.
3. Articles and determiners from fixed lists (point 3).

Fixed phrases are left out where they stand in a form the lexicon knows for them (doc-11 G11.3).

Strict units (doc-11 G12.2) give errors in both directions: recognised but not labelled, labelled
but not recognised. Hint units give warnings. Two refinements (decision of the developer,
18.12.2026, and doc-11 G11.1):

- A unit counts as labelled if it or a unit that has it as a (transitive) prerequisite is in the
  labels: *Vamos a cenar* with `es.futur.ir-a` needs no `es.verb.ir`.
- Evidence is certain or possible. Possible evidence (a homograph like *como*, *la* before a verb
  form, *mucho* as adverb) never gives an error. Forms derived for raw entries and single words that
  are also an entry without form table are possible only (SG-59). If a sentence has words without a form table or
  entry, a strict unit that depends on forms and is labelled but not recognised is only a warning.

Card examples and sentences per unit may need only allowed units, and every unit needs enough
sentences of the unit, its prerequisites and the core units (doc-11 G10.3, SG-66). Both are errors for
a unit whose card is reviewed and warnings while it is a draft, because draft units do not go into the
app file (P15) and must not stop the build while they are being made (SG-60).
"""

from __future__ import annotations

import re
from dataclasses import dataclass, field, replace

from lexicon_tools import es_forms
from lexicon_tools.es_forms import nfc, strip_accents

CERTAIN = 2
POSSIBLE = 1

# Sentences per unit that need only the unit, its prerequisites and the core units (doc-11 G10.3),
# so that the unit can be practised even if the order deviates from the progression.
UNIT_MIN_BASIC_SENTENCES = 5

STRICT_UNITS = frozenset(
    {
        "es.satz.aussage",
        "es.verb.ser",
        "es.verb.estar",
        "es.verb.ir",
        "es.verb.hay",
        "es.neg.no",
        "es.neg.doppelt",
        "es.nomen.genus-artikel",
        "es.nomen.plural",
        "es.futur.ir-a",
        "es.verb.tener-que",
        "es.pron.usted",
        "es.impf",
        "es.imperativ.tu",
        "es.imperativ.usted",
        "es.verb.estar-gerundio",
    }
)
STRICT_PREFIXES = ("es.praes.", "es.perf.", "es.indef.", "es.frage.", "es.det.")
# Strict units recognised from forms: missing recognition may come from a missing table.
FORM_UNIT_PREFIXES = ("es.praes.", "es.perf.", "es.indef.", "es.impf", "es.imperativ.", "es.nomen.")
FORM_UNITS = frozenset({"es.verb.estar-gerundio", "es.verb.ser", "es.verb.estar", "es.verb.ir"})

FREQ_DETERMINERS = ("mucho", "poco", "todo")
ARTICLES_SINGULAR = frozenset({"el", "un", "una", "al", "del"})
ARTICLES_PLURAL = frozenset({"unos", "unas"})
AMBIGUOUS_ARTICLES = {"la": "es.nomen.genus-artikel", "los": "es.nomen.plural", "las": "es.nomen.plural"}
POSSESSIVES = {
    **dict.fromkeys(("mi", "tu", "su", "nuestro", "nuestra", "vuestro", "vuestra"), "sg"),
    **dict.fromkeys(("mis", "tus", "sus", "nuestros", "nuestras", "vuestros", "vuestras"), "pl"),
}
DEMONSTRATIVES = {
    **dict.fromkeys(("este", "esta", "ese", "esa", "aquel", "aquella"), "sg"),
    **dict.fromkeys(("estos", "estas", "esos", "esas", "aquellos", "aquellas"), "pl"),
    **dict.fromkeys(("esto", "eso", "aquello"), "neuter"),
}
QUANTIFIERS = {
    **dict.fromkeys(("mucho", "mucha", "poco", "poca", "otro", "otra", "todo", "toda"), "sg"),
    **dict.fromkeys(("algún", "alguno", "alguna", "ningún", "ninguno", "ninguna"), "sg"),
    **dict.fromkeys(("muchos", "muchas", "pocos", "pocas", "otros", "otras", "todos", "todas"), "pl"),
    **dict.fromkeys(("algunos", "algunas", "ningunos", "ningunas"), "pl"),
}
NEGATIONS = frozenset({"nada", "nadie", "nunca", "ni"})
QUESTION_WORDS = frozenset(
    {"qué", "quién", "quiénes", "cuál", "cuáles", "cómo", "dónde", "adónde", "cuándo", "cuánto", "cuánta", "cuántos", "cuántas"}
)
CLITICS = frozenset({"me", "te", "se", "lo", "la", "le", "nos", "os", "los", "las", "les"})
PREPOSITIONS = frozenset(
    {"a", "ante", "bajo", "con", "contra", "de", "desde", "durante", "en", "entre", "hacia", "hasta", "para", "por",
     "según", "sin", "sobre", "tras"}
)
PRONOUNS = frozenset(
    {"yo", "tú", "él", "ella", "ello", "usted", "nosotros", "nosotras", "vosotros", "vosotras", "ellos", "ellas",
     "ustedes", "mí", "ti", "sí", "conmigo", "contigo"}
)
FUNCTION_WORDS = (
    ARTICLES_SINGULAR
    | ARTICLES_PLURAL
    | set(AMBIGUOUS_ARTICLES)
    | set(POSSESSIVES)
    | set(DEMONSTRATIVES)
    | set(QUANTIFIERS)
    | NEGATIONS
    | QUESTION_WORDS
    | CLITICS
    | PREPOSITIONS
    | PRONOUNS
    | {
        "y", "e", "o", "u", "pero", "sino", "que", "porque", "aunque", "cuando", "si", "como", "pues", "donde",
        "no", "sí", "muy", "más", "menos", "tan", "también", "tampoco", "ya", "aquí", "ahí", "allí", "hoy", "ayer",
        "siempre", "bien", "mal", "bastante", "demasiado", "todavía", "aún", "algo", "alguien", "hay", "lo",
        "uno", "dos", "tres", "cuatro", "cinco", "seis", "siete", "ocho", "nueve", "diez", "cien", "mil",
    }
)
MODAL_VERBS = frozenset({"querer", "poder", "saber", "necesitar"})
GUSTAR_VERBS = frozenset({"gustar", "encantar", "interesar", "importar", "molestar", "doler"})
COMPARATIVES = frozenset({"mejor", "peor", "mayor", "menor"})
CLAUSE_BREAK = re.compile(r"[,;:.!?¿¡()«»\"—–]")
_WORD = re.compile(r"[^\W\d_]+")
_FINITE_AREAS = ("pres", "indef", "impf", "perf", "imp")


def is_strict(unit_id: str, catalog_unit: dict | None) -> bool:
    if catalog_unit and catalog_unit.get("ladder") == "contrast":
        return False
    return unit_id in STRICT_UNITS or unit_id.startswith(STRICT_PREFIXES)


def is_form_unit(unit_id: str) -> bool:
    return unit_id in FORM_UNITS or unit_id.startswith(FORM_UNIT_PREFIXES)


@dataclass(frozen=True)
class Reading:
    entry: str
    lemma: str
    pos: str
    cell: str
    units: tuple[str, ...]
    derived: bool = False  # from regular rules for a raw entry, not from an enriched table

    @property
    def finite(self) -> bool:
        return self.pos == "verb" and self.cell.split(".")[0] in _FINITE_AREAS


@dataclass
class Token:
    text: str
    original: str
    start: int
    end: int
    first: bool
    gap: str = ""
    excluded: bool = False
    readings: list[Reading] = field(default_factory=list)
    level: int = CERTAIN
    span_end: int = -1  # index after the last token of a form starting here
    covered: bool = False  # inside a form of several words, after its first token

    @property
    def capital(self) -> bool:
        return self.original[:1].isupper()

    @property
    def name(self) -> bool:
        return self.capital and not self.first


@dataclass
class Evidence:
    units: frozenset[str]
    level: int
    what: str
    group: bool = False


@dataclass
class Lexicon:
    """What the check knows about the lexicon of one language."""

    forms: dict[tuple[str, ...], list[Reading]] = field(default_factory=dict)
    imperatives: dict[str, list[Reading]] = field(default_factory=dict)
    known_words: set[str] = field(default_factory=set)
    verb_lemmas: set[str] = field(default_factory=set)
    # Single words that are also an entry without form table (adverb mucho, interjection gracias):
    # a form reading of such a word is only possible evidence.
    plain_words: set[str] = field(default_factory=set)
    phrases: list[tuple[str, ...]] = field(default_factory=list)
    longest: int = 1

    def add_table(self, entry: str, lemma: str, pos: str, cells: dict[str, dict], derived: bool = False) -> None:
        if pos == "verb":
            self.verb_lemmas.add(lemma[:-2] if lemma.endswith("se") else lemma)
        for cell, value in cells.items():
            key = tuple(words(value["form"]))
            if not key:
                continue
            reading = Reading(entry, lemma, pos, cell, tuple(value["units"]), derived)
            readings = self.forms.setdefault(key, [])
            if reading not in readings:
                readings.append(reading)
            self.longest = max(self.longest, len(key))
            if cell.startswith("imp.") and len(key) == 1:
                self.imperatives.setdefault(strip_accents(key[0]), []).append(reading)


def words(text: str) -> list[str]:
    return [w.lower() for w in _WORD.findall(nfc(text).replace("[[", "").replace("]]", ""))]


def build_lexicon(document: dict, tables: dict[str, dict[str, dict]]) -> Lexicon:
    """Form index from the tables of the enriched entries, regular forms of the other entries and
    the built-in verbs, plus known words and fixed phrases (doc-11 G11.3)."""
    lexicon = Lexicon(known_words=set(FUNCTION_WORDS))
    entries = [e for e in document["entries"] if e["status"] != "deprecated"]
    with_table: set[tuple[str, str]] = set()
    for entry in entries:
        lemma = nfc(entry["lemma"])
        for text in (lemma, *entry.get("alternatives", [])):
            tokens = words(text)
            if len(tokens) == 1:
                lexicon.known_words.add(tokens[0])
        if entry.get("kind") == "phrase":
            variants = [lemma, *entry.get("alternatives", [])]
            variants += [_marked(example["text"]) for example in entry.get("examples", []) if "[[" in example["text"]]
            for variant in variants:
                tokens = tuple(words(variant))
                if tokens and tokens not in lexicon.phrases:
                    lexicon.phrases.append(tokens)
            continue
        table = tables.get(entry["id"])
        derived = False
        if table is None and entry["status"] != "enriched":
            inflection = es_forms.derived_inflection(entry)
            if inflection:
                generated = es_forms.generate({**entry, "inflection": inflection})
                table = generated.as_json() if not generated.errors else None
                derived = True
        if table:
            lexicon.add_table(entry["id"], lemma, entry["pos"], table, derived)
            with_table.add((lemma, entry["pos"]))
        else:
            for text in (lemma, *entry.get("alternatives", [])):
                tokens = words(text)
                if len(tokens) == 1:
                    lexicon.plain_words.add(tokens[0])
    for lemma, inflection in es_forms.BUILTIN_VERBS.items():
        if (lemma, "verb") not in with_table:
            generated = es_forms.generate({"lemma": lemma, "pos": "verb", "inflection": inflection})
            lexicon.add_table(f"builtin:{lemma}", lemma, "verb", generated.as_json())
    return lexicon


def _marked(text: str) -> str:
    start = text.find("[[")
    end = text.find("]]", start)
    return text[start + 2 : end] if start >= 0 and end > start else ""


def tokenize(text: str) -> list[Token]:
    text = nfc(text).replace("[[", "").replace("]]", "")
    tokens: list[Token] = []
    previous_end = 0
    for match in _WORD.finditer(text):
        before = text[previous_end : match.start()]
        first = not tokens or any(c in ".!?¿¡" for c in before)
        tokens.append(Token(match.group().lower(), match.group(), match.start(), match.end(), first))
        previous_end = match.end()
    for index, token in enumerate(tokens):
        token.gap = text[token.end : tokens[index + 1].start] if index + 1 < len(tokens) else text[token.end :]
    return tokens


def _question_segments(text: str, tokens: list[Token]) -> list[list[int]]:
    """Token indexes of every question (¿…?, or up to ? from the last sentence end)."""
    text = nfc(text).replace("[[", "").replace("]]", "")
    segments = []
    opened: int | None = None
    sentence_start = 0
    for position, char in enumerate(text):
        if char == "¿":
            opened = position
        elif char == "?":
            start = opened if opened is not None else sentence_start
            segments.append([i for i, t in enumerate(tokens) if start <= t.start < position])
            opened = None
            sentence_start = position + 1
        elif char in ".!":
            sentence_start = position + 1
    return segments


def strip_enclitics(word: str) -> str:
    """comprármelo -> comprar: up to two attached pronouns after an infinitive or gerund, accents removed."""
    plain = strip_accents(word)
    candidates = [plain]
    for _ in range(2):
        candidates += [c[: -len(clitic)] for c in candidates for clitic in CLITICS if c.endswith(clitic)]
    stems = [c for c in candidates[1:] if len(c) >= 3 and c.endswith(("ar", "er", "ir", "ndo"))]
    return max(stems, key=len) if stems else plain


def _has_enclitic(word: str) -> bool:
    return strip_enclitics(word) != strip_accents(word)


def infinitive_like(word: str) -> bool:
    stem = strip_enclitics(word)
    return len(stem) >= 4 and stem.endswith(("ar", "er", "ir"))


def gerund_like(word: str) -> bool:
    stem = strip_enclitics(word)
    return len(stem) >= 5 and stem.endswith(("ando", "iendo", "yendo"))


class SentenceCheck:
    """Evidence for one sentence."""

    def __init__(self, text: str, lexicon: Lexicon):
        self.text = text
        self.lexicon = lexicon
        self.tokens = tokenize(text)
        self.evidence: list[Evidence] = []
        self.unresolved: list[str] = []
        self._exclude_phrases()
        self._match_forms()
        self._filter_by_context()

    # --- preparation ------------------------------------------------------------------------

    def _exclude_phrases(self) -> None:
        texts = [t.text for t in self.tokens]
        for phrase in self.lexicon.phrases:
            length = len(phrase)
            for start in range(len(texts) - length + 1):
                if tuple(texts[start : start + length]) == phrase:
                    for token in self.tokens[start : start + length]:
                        token.excluded = True

    def _match_forms(self) -> None:
        tokens = self.tokens
        index = 0
        while index < len(tokens):
            token = tokens[index]
            if token.excluded or token.name:
                index += 1
                continue
            for length in range(min(self.lexicon.longest, len(tokens) - index), 0, -1):
                span = tokens[index : index + length]
                if any(t.excluded or t.name for t in span):
                    continue
                if length > 1 and any(t.gap.strip() for t in span[:-1]):
                    continue
                readings = self.lexicon.forms.get(tuple(t.text for t in span))
                if readings:
                    token.readings = list(readings)
                    token.span_end = index + length
                    for inner in span[1:]:
                        inner.covered = True
                    index += length
                    break
            else:
                index += 1

    def _previous(self, index: int) -> Token | None:
        if index == 0 or CLAUSE_BREAK.search(self.tokens[index - 1].gap):
            return None
        return self.tokens[index - 1]

    def _next(self, index: int) -> Token | None:
        token = self.tokens[index]
        if index + 1 >= len(self.tokens) or CLAUSE_BREAK.search(token.gap):
            return None
        return self.tokens[index + 1]

    def _filter_by_context(self) -> None:
        for index, token in enumerate(self.tokens):
            if not token.readings or token.span_end != index + 1:
                continue
            previous = self._previous(index)
            others = [r for r in token.readings if not r.finite]
            if previous and previous.text in AMBIGUOUS_ARTICLES:
                if others:
                    token.readings = others  # la cena: the noun after an article
                else:
                    token.level = POSSIBLE  # la compro: pronoun or article
            elif previous and (
                previous.text in ARTICLES_SINGULAR | ARTICLES_PLURAL
                or previous.text in POSSESSIVES
                or previous.text in DEMONSTRATIVES
                or previous.text in QUANTIFIERS
                or previous.text in PREPOSITIONS
                or previous.text == "hay"
            ):
                token.readings = others  # en casa, el trabajo, hay duda: no finite verb after these
            if token.text in FUNCTION_WORDS and any(r.finite for r in token.readings):
                token.level = POSSIBLE  # como, para, entre: also function words

    def _finite(self, token: Token | None, lemmas: frozenset[str] | set[str] | None = None) -> list[Reading]:
        if token is None:
            return []
        return [r for r in token.readings if r.finite and (lemmas is None or r.lemma in lemmas)]

    def _resolved(self, token: Token) -> bool:
        text = token.text
        return bool(
            token.readings
            or token.excluded
            or token.name
            or text in self.lexicon.known_words
            or strip_enclitics(text) in self.lexicon.verb_lemmas
            or bool(self._imperative_with_pronoun(text))
        )

    # --- evidence ---------------------------------------------------------------------------

    def add(self, units, level: int, what: str, group: bool = False) -> None:
        """Evidence for `units`: with group, at least one of them is meant; else each of them is."""
        if group:
            self.evidence.append(Evidence(frozenset(units), level, what, True))
        else:
            self.evidence.extend(Evidence(frozenset([unit]), level, what) for unit in units)

    def collect(self) -> None:
        self._form_evidence()
        self._questions()
        for index, token in enumerate(self.tokens):
            if token.excluded or token.name:
                continue
            self._word_signals(index, token)
            self._determiners(index, token)
            self._pronouns(index, token)
            self._clauses(index, token)
        self._contrasts()

    def _form_evidence(self) -> None:
        for index, token in enumerate(self.tokens):
            if token.covered:
                continue
            if not token.readings:
                if not self._resolved(token):
                    self.unresolved.append(token.original)
                continue
            what = " ".join(t.original for t in self.tokens[index : token.span_end])
            sets = {r.units for r in token.readings}
            # A singular noun shows gender and article only together with one (casa in en casa).
            # Forms derived for raw entries and words that are also an entry without form table
            # are homographs as well (cansado, tarde, mucho as adverb, gracias): doc-11 G12.
            # A participle without haber (the perfect is a form of two words) is mostly used as an
            # adjective (estoy cansado, está cerrado), also once its verb has a table. The base form of
            # an adjective shows no agreement, so a noun of the same form stays possible (hablo
            # español): SG-34.
            level = token.level
            if all(
                (r.pos == "noun" and r.cell == "sg") or r.cell == "part" or (r.pos == "adjective" and r.cell == "m.sg")
                for r in token.readings
            ) and not all(r.pos == "adjective" for r in token.readings):
                level = POSSIBLE
            elif all(r.derived for r in token.readings) or (index + 1 == token.span_end and token.text in self.lexicon.plain_words):
                level = POSSIBLE
            if len(sets) == 1:
                self.add(next(iter(sets)), level, what)
            else:
                self.add({u for s in sets for u in s}, level, what, group=True)

    def _questions(self) -> None:
        for segment in _question_segments(self.text, self.tokens):
            if not segment or self.tokens[segment[0]].excluded:
                continue
            first = self.tokens[segment[0]]
            following = self.tokens[segment[1]] if len(segment) > 1 else None
            asks = first.text in QUESTION_WORDS or (
                first.text in PREPOSITIONS and following is not None and following.text in QUESTION_WORDS
            )
            self.add(["es.frage.wort" if asks else "es.frage.janein"], CERTAIN, f"¿{first.original} …?")

    def _word_signals(self, index: int, token: Token) -> None:
        text = token.text
        if text == "no":
            following = index + 1
            while following < len(self.tokens) and self.tokens[following].text in CLITICS:
                following += 1
            target = self.tokens[following] if following < len(self.tokens) else None
            if target is not None and not CLAUSE_BREAK.search(self.tokens[following - 1].gap):
                if self._finite(target):
                    self.add(["es.neg.no"], target.level, f"no {target.original}")
                elif target.text == "hay":  # no form table has hay (SG-60)
                    self.add(["es.neg.no"], CERTAIN, f"no {target.original}")
                elif target.excluded:  # no before a fixed phrase: No me llamo Ana (doc-11 G11.3, SG-60)
                    self.add(["es.neg.no"], POSSIBLE, f"no {target.original}")
                elif not self._resolved(target):
                    self.add(["es.neg.no"], POSSIBLE, f"no {target.original}")
        elif text in NEGATIONS:
            self.add(["es.neg.doppelt"], CERTAIN, token.original)
        elif text == "hay":
            self.add(["es.verb.hay"], CERTAIN, token.original)
            self._infinitive_after(index, "que", "es.verb.tener-que", CERTAIN, "hay que")
        elif text in ("usted", "ustedes"):
            self.add(["es.pron.usted"], CERTAIN, token.original)
        for reading in self._finite(token):
            if reading.lemma == "ir" and reading.cell.split(".")[0] in ("pres", "impf"):
                level = CERTAIN if reading.cell.startswith("pres") else POSSIBLE
                self._infinitive_after(index, "a", "es.futur.ir-a", level, f"{token.original} a")
            elif reading.lemma == "tener":
                self._infinitive_after(index, "que", "es.verb.tener-que", CERTAIN, f"{token.original} que")
            elif reading.lemma == "estar":
                target = self._skip_clitics(index + 1)
                if target is not None and gerund_like(target.text):
                    self.add(["es.verb.estar-gerundio"], CERTAIN, f"{token.original} {target.original}")
            elif reading.lemma in MODAL_VERBS:
                target = self._skip_clitics(index + 1)
                if target is not None and self._infinitive(target.text) and not target.readings:
                    self.add(["es.verb.modal-inf"], CERTAIN, f"{token.original} {target.original}")

    def _skip_clitics(self, index: int) -> Token | None:
        while index < len(self.tokens) and self.tokens[index].text in CLITICS:
            if CLAUSE_BREAK.search(self.tokens[index].gap):
                return None
            index += 1
        if index >= len(self.tokens) or CLAUSE_BREAK.search(self.tokens[index - 1].gap):
            return None
        return self.tokens[index]

    def _infinitive_after(self, index: int, word: str, unit: str, level: int, what: str) -> None:
        link = self._next(index)
        if link is None or link.text != word:
            return
        target = self._skip_clitics(index + 2)
        if target is not None and self._infinitive(target.text):
            self.add([unit], level, f"{what} {target.original}")

    def _infinitive(self, word: str) -> bool:
        """Infinitive by its ending or a verb lemma of the lexicon, for short ones like ver, ser, ir (SG-60)."""
        return infinitive_like(word) or strip_enclitics(word) in self.lexicon.verb_lemmas

    def _determiners(self, index: int, token: Token) -> None:
        text = token.text
        following = self._next(index)
        if text in ARTICLES_SINGULAR:
            self.add(["es.nomen.genus-artikel"], CERTAIN, token.original)
        elif text in ARTICLES_PLURAL:
            self.add(["es.nomen.plural"], CERTAIN, token.original)
        elif text in AMBIGUOUS_ARTICLES:
            unit = AMBIGUOUS_ARTICLES[text]
            if following is None or (self._finite(following) and following.level == POSSIBLE):
                self.add([unit], POSSIBLE, token.original)
                self.add(["es.pron.direkt"], POSSIBLE, f"{token.original} {following.original if following else ''}")
            else:
                self.add([unit], CERTAIN, token.original)
        elif text == "lo" and self._finite(following):
            self.add(["es.pron.direkt"], POSSIBLE, f"lo {following.original}")
        for words_, unit in ((POSSESSIVES, "es.det.possessiv"), (DEMONSTRATIVES, "es.det.demonstrativ")):
            if text in words_:
                self.add([unit], CERTAIN, token.original)
                self._number_of(words_[text], token)
        if text in QUANTIFIERS:
            level = CERTAIN
            if text in FREQ_DETERMINERS:
                nominal = following is not None and any(r.pos in ("noun", "adjective") for r in following.readings)
                article = following is not None and text == "todo" and following.text in ARTICLES_SINGULAR | {"la", "los", "las"}
                level = CERTAIN if nominal or article else POSSIBLE
            self.add(["es.det.mengen"], level, token.original)
            self._number_of(QUANTIFIERS[text], token)

    def _number_of(self, number: str, token: Token) -> None:
        if number == "pl":
            self.add(["es.nomen.plural"], POSSIBLE, token.original)
        elif number == "sg":
            self.add(["es.nomen.genus-artikel"], POSSIBLE, token.original)

    def _pronouns(self, index: int, token: Token) -> None:
        text = token.text
        following = self._next(index)
        verbs = self._finite(following)
        if text in ("me", "te", "nos", "os", "le", "les") and verbs and token.span_end < 0:
            if any(r.lemma in GUSTAR_VERBS for r in verbs):
                self.add(["es.verb.gustar"], CERTAIN, f"{token.original} {following.original}")
            elif text in ("le", "les"):
                self.add(["es.pron.indirekt"], POSSIBLE, f"{token.original} {following.original}")
            else:
                units = {"es.pron.direkt", "es.pron.indirekt", "es.verb.reflexiv"}
                self.add(units, POSSIBLE, f"{token.original} {following.original}", group=True)
        elif text == "se" and token.span_end < 0 and following is not None:
            if following.text in ("lo", "la", "los", "las"):
                self.add(["es.pron.se-lo"], POSSIBLE, f"se {following.original}")
            elif verbs:
                self.add(["es.verb.reflexiv"], POSSIBLE, f"se {following.original}")
        elif text in ("mí", "ti", "conmigo", "contigo"):
            self.add(["es.pron.praep"], CERTAIN, token.original)
        if not token.readings and _has_enclitic(text):
            stem = strip_enclitics(text)
            if stem.endswith(("ar", "er", "ir", "ndo")):
                self.add(["es.pron.stellung"], POSSIBLE, token.original)
        imperatives = self._imperative_with_pronoun(text)
        if imperatives:
            self.add(["es.imperativ.pron"], POSSIBLE, token.original)
            sets = {r.units for r in imperatives}
            if len(sets) == 1:
                self.add(next(iter(sets)), POSSIBLE, token.original)  # piénsalo: imperativ.tu and stamm-ie
            else:
                self.add({u for s in sets for u in s}, POSSIBLE, token.original, group=True)
        if text in ("a", "al") and following is not None and following.name:
            self.add(["es.praep.a-personal"], POSSIBLE, f"{token.original} {following.original}")

    def _imperative_with_pronoun(self, text: str) -> list[Reading]:
        if self.lexicon.forms.get((text,)):
            return []
        for clitic in sorted(CLITICS, key=len, reverse=True):
            if text.endswith(clitic) and len(text) > len(clitic) + 1:
                rest = strip_accents(text[: -len(clitic)])
                for inner in [rest, *(rest[: -len(c)] for c in CLITICS if rest.endswith(c))]:
                    readings = self.lexicon.imperatives.get(inner)
                    if readings and any(c in "áéíóú" for c in text):
                        return readings
        return []

    def _clauses(self, index: int, token: Token) -> None:
        text = token.text
        previous = self._previous(index)
        if text in ("porque", "aunque"):
            self.add(["es.satz.kausal-temporal"], CERTAIN, token.original)
        elif text == "cuando":
            self.add(["es.satz.kausal-temporal"], POSSIBLE, token.original)
        elif text == "si":
            unit = "es.satz.si-praes" if previous is None else "es.satz.inhalt"
            self.add([unit], POSSIBLE, token.original)
        elif text == "que" and previous is not None:
            if previous.text in ("más", "menos") or self._finite(previous, {"tener"}) or previous.text == "hay":
                pass
            elif self._finite(previous):
                self.add(["es.satz.inhalt"], POSSIBLE, f"{previous.original} que")
            else:
                self.add(["es.satz.relativ"], POSSIBLE, f"{previous.original} que")
        elif text == "donde" and previous is not None:
            self.add(["es.satz.relativ"], POSSIBLE, token.original)
        elif text in QUESTION_WORDS and previous is not None and not self._in_question(index):
            self.add(["es.satz.inhalt"], POSSIBLE, token.original)
        if text in ("más", "menos") and any(t.text == "que" for t in self.tokens[index + 1 :]):
            self.add(["es.satz.vergleich"], POSSIBLE, f"{token.original} … que")
        elif text == "tan" and any(t.text == "como" for t in self.tokens[index + 1 :]):
            self.add(["es.satz.vergleich"], POSSIBLE, "tan … como")
        elif text in COMPARATIVES:
            self.add(["es.satz.vergleich"], POSSIBLE, token.original)

    def _in_question(self, index: int) -> bool:
        return any(index in segment for segment in _question_segments(self.text, self.tokens))

    def _contrasts(self) -> None:
        areas = {r.cell.split(".")[0] for t in self.tokens for r in t.readings if r.pos == "verb"}
        if {"perf", "indef"} <= areas:
            self.add(["es.indef.perf-kontrast"], POSSIBLE, "Perfecto and Indefinido")
        if {"impf", "indef"} <= areas:
            self.add(["es.impf.kontrast"], POSSIBLE, "Imperfecto and Indefinido")


@dataclass
class Catalog:
    units: dict[str, dict]
    base: str
    closure: dict[str, set[str]]
    core: frozenset[str] = frozenset()

    @classmethod
    def of(cls, catalog: dict) -> Catalog:
        units = {u["id"]: u for u in catalog["units"] if u["status"] == "active"}
        closure: dict[str, set[str]] = {}

        def prerequisites(unit_id: str) -> set[str]:
            if unit_id not in closure:
                closure[unit_id] = set()
                for prerequisite in units.get(unit_id, {}).get("prerequisites", []):
                    closure[unit_id] |= {prerequisite} | prerequisites(prerequisite)
            return closure[unit_id]

        for unit_id in units:
            prerequisites(unit_id)
        return cls(units, catalog["baseUnit"], closure, frozenset(catalog.get("coreUnits", [])))

    def strict(self, unit_id: str) -> bool:
        return is_strict(unit_id, self.units.get(unit_id))


def in_fixed_phrase(text: str, lexicon: Lexicon, unit_id: str) -> bool:
    """Recheck a missing unit without masking phrases, keeping the surrounding context."""
    unmasked = SentenceCheck(text, replace(lexicon, phrases=[]))
    unmasked.collect()
    return any(unit_id in evidence.units for evidence in unmasked.evidence)


def check_sentence(text: str, labels: list[str], lexicon: Lexicon, catalog: Catalog) -> tuple[list[str], list[str]]:
    """Errors and warnings (P11) for one labelled sentence."""
    sentence = SentenceCheck(text, lexicon)
    sentence.collect()
    labelled = set(labels)
    covered = labelled | {p for unit in labelled for p in catalog.closure.get(unit, set())}
    errors: list[str] = []
    warnings: list[str] = []
    recognised: set[str] = set()
    singles: dict[str, Evidence] = {}
    for evidence in sentence.evidence:
        recognised |= evidence.units
        if evidence.group:
            if covered & evidence.units:
                continue
            names = " or ".join(sorted(evidence.units))
            if evidence.level == CERTAIN and any(catalog.strict(u) for u in evidence.units):
                errors.append(f"P11: {names} recognised at {evidence.what!r}, but none is labelled")
            elif not all(catalog.strict(u) for u in evidence.units):
                warnings.append(f"P11: maybe {names} at {evidence.what!r}, not labelled")
            continue
        (unit,) = evidence.units
        best = singles.get(unit)
        if best is None or evidence.level > best.level:
            singles[unit] = evidence
    for unit, evidence in singles.items():
        if unit in covered or unit not in catalog.units:
            continue
        if catalog.strict(unit):
            if evidence.level == CERTAIN:
                errors.append(f"P11: {unit} recognised at {evidence.what!r}, but not labelled")
        else:
            warnings.append(f"P11: {unit} recognised at {evidence.what!r}, but not labelled")
    gaps = sorted(set(sentence.unresolved))
    for unit in sorted(labelled - recognised - {catalog.base}):
        if unit not in catalog.units:
            continue  # unknown ids are P10
        if catalog.strict(unit) and not (gaps and is_form_unit(unit)):
            errors.append(f"P11: {unit} is labelled, but not recognised")
        else:
            reason = f" (words without form table: {', '.join(gaps)})" if gaps and catalog.strict(unit) else ""
            warnings.append(f"P11: {unit} is labelled, but not recognised{reason}")
    if gaps:
        warnings.append(f"P11: words without form table or entry, maybe verbs: {', '.join(gaps)}")
    return errors, warnings


def basic_units(unit_id: str, catalog: Catalog) -> set[str]:
    """Units every sentence of `unit_id` may need: itself, its prerequisites, the base unit and the
    core units with their prerequisites (doc-11 G10.3)."""
    allowed = {unit_id, catalog.base} | catalog.closure.get(unit_id, set())
    for core in catalog.core:
        allowed |= {core} | catalog.closure.get(core, set())
    return allowed


def allowed_units(unit_id: str, catalog: Catalog, earlier: bool) -> set[str]:
    """Units a sentence of `unit_id` may need: the basic units and, for sentences per unit, all units
    earlier in the progression (doc-11 G10.1, G10.3)."""
    allowed = basic_units(unit_id, catalog)
    if earlier:
        position = catalog.units[unit_id]["position"]
        allowed |= {u for u, unit in catalog.units.items() if unit["position"] < position}
    return allowed


def check_unit_item(
    item: dict, lexicon: Lexicon, catalog: Catalog, strict: bool | None = None
) -> tuple[list[str], list[str]]:
    """P11 for the card examples and sentences of one unit of the grammar file. Violations of
    doc-11 G10.3 are errors for a reviewed card and warnings for a draft (SG-60); `strict` overrides
    that, e.g. for the check of a freshly made unit."""
    errors: list[str] = []
    warnings: list[str] = []
    unit_id = item["unit"]
    if strict is None:
        strict = item["card"]["status"] == "reviewed"
    # Violations of doc-11 G10.3 block the build only for units that go into the app (SG-60).
    rule_messages = errors if strict else warnings
    for kind, sentences, earlier in (
        ("card example", item["card"]["examples"], False),
        ("sentence", item["sentences"], True),
    ):
        allowed = allowed_units(unit_id, catalog, earlier)
        for position, sentence in enumerate(sentences):
            where = f"{unit_id} {kind} {position}"
            sentence_errors, sentence_warnings = check_sentence(sentence["text"], sentence["units"], lexicon, catalog)
            # The pattern of the unit itself may stand in a fixed phrase of the lexicon (tener que,
            # hay que): in its own sentences that is no error (decision of the developer, SG-60).
            own = f"P11: {unit_id} is labelled, but not recognised"
            if own in sentence_errors and in_fixed_phrase(sentence["text"], lexicon, unit_id):
                sentence_errors = [e for e in sentence_errors if e != own]
                sentence_warnings = [*sentence_warnings, f"{own} (inside a fixed phrase, doc-11 G11.3)"]
            errors.extend(f"{where}: {e} | {sentence['text']}" for e in sentence_errors)
            warnings.extend(f"{where}: {w} | {sentence['text']}" for w in sentence_warnings)
            extra = sorted(set(sentence["units"]) - allowed)
            if extra:
                rule = "earlier, core and prerequisite units" if earlier else "the unit, core and prerequisite units"
                rule_messages.append(f"{where}: needs {extra}, beyond {rule} (doc-11 G10.3) | {sentence['text']}")
    basic = basic_units(unit_id, catalog)
    count = sum(1 for sentence in item["sentences"] if set(sentence["units"]) <= basic)
    if count < UNIT_MIN_BASIC_SENTENCES:
        rule_messages.append(
            f"{unit_id}: {count} sentence(s) need only the unit, its prerequisites and the core units,"
            f" at least {UNIT_MIN_BASIC_SENTENCES} must (doc-11 G10.3)"
        )
    return errors, warnings


def check_document(
    document: dict, grammar_file: dict | None, catalog_document: dict, tables: dict[str, dict[str, dict]]
) -> tuple[list[str], list[str]]:
    """P11 for all labelled sentences of a language: examples of the lexicon entries, card examples
    and sentences per unit. `tables` are the form tables of the enriched entries (entry id -> cells).
    Messages name where the sentence stands."""
    catalog = Catalog.of(catalog_document)
    lexicon = build_lexicon(document, tables)
    errors: list[str] = []
    warnings: list[str] = []
    for entry in document["entries"]:
        if entry["status"] != "enriched":
            continue
        for position, example in enumerate(entry.get("examples", [])):
            if "units" not in example:
                continue
            where = f"{entry['id']} example {position}"
            example_errors, example_warnings = check_sentence(example["text"], example["units"], lexicon, catalog)
            errors.extend(f"{where}: {e} | {example['text']}" for e in example_errors)
            warnings.extend(f"{where}: {w} | {example['text']}" for w in example_warnings)
    for item in (grammar_file or {}).get("units", []):
        if item["unit"] not in catalog.units:
            continue
        item_errors, item_warnings = check_unit_item(item, lexicon, catalog)
        errors.extend(item_errors)
        warnings.extend(item_warnings)
    return errors, warnings
