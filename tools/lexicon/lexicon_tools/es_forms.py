"""Form tables of Spanish entries from their `inflection` (doc-11 G15.2, doc-7 F10, rule P12).

Regular forms follow the rules of Spanish (verbs `ar`, `er`, `ir`; plural; adjective endings),
including spelling rules (busqué, cojo, leyó, luces) that do not count as irregular. The Perfecto
is *haber* + participle. Irregularities come from `patterns` with fixed names (PATTERNS) and from
`forms`, the forms that differ from the rule. Every cell carries the units needed for its form,
assigned here and not by the LLM (doc-11 G15.1).

Rule P12: every form in `forms` must lie in a cell that one of the entry's patterns covers, and
every pattern must show in at least one form. A form that equals the rule is only a warning.

Cells (doc-11 G15.1): verbs `pres.<p>`, `indef.<p>`, `impf.<p>`, `perf.<p>` for the six persons
(`1sg` … `3pl`), `part`, `ger` and `imp.2sg`, `imp.2pl`, `imp.3sg`, `imp.3pl` (tú, vosotros, usted,
ustedes); nouns `sg`, `pl`; adjectives and determiners `m.sg`, `f.sg`, `m.pl`, `f.pl`. Reflexive
verbs (lemma on -se) carry the pronoun in their finite forms (*me ducho*, *me he duchado*) and have
no imperative cells, because the imperative with an attached pronoun is a unit of its own.
"""

from __future__ import annotations

import unicodedata
from dataclasses import dataclass, field

PERSONS = ("1sg", "2sg", "3sg", "1pl", "2pl", "3pl")
IMPERATIVE_PERSONS = ("2sg", "2pl", "3sg", "3pl")
# Persons whose stem is stressed in the present and therefore change it (pienso, but pensamos).
STRESSED_PERSONS = ("1sg", "2sg", "3sg", "3pl")
REFLEXIVE_PRONOUNS = ("me", "te", "se", "nos", "os", "se")
HABER_PRESENT = ("he", "has", "ha", "hemos", "habéis", "han")

# Units of the catalog (tools/lexicon/grammar/es.catalog.json) that cells point to.
U_PRES = {"ar": "es.praes.ar", "er": "es.praes.er-ir", "ir": "es.praes.er-ir"}
U_STEM = {"stamm-ie": "es.praes.stamm-ie", "stamm-ue": "es.praes.stamm-ue", "stamm-i": "es.praes.stamm-i"}
U_YO = "es.praes.yo-unreg"
U_INDEF = "es.indef.regular"
U_INDEF_IRREGULAR = "es.indef.unreg"
U_IMPF = "es.impf"
U_PERF = "es.perf.regular"
U_PARTICIPLE_IRREGULAR = "es.perf.partizip-unreg"
U_GERUND = "es.verb.estar-gerundio"
U_IMP_TU = "es.imperativ.tu"
U_IMP_USTED = "es.imperativ.usted"
U_REFLEXIVE = "es.verb.reflexiv"
U_SINGULAR = "es.nomen.genus-artikel"
U_PLURAL = "es.nomen.plural"
U_ADJECTIVE = "es.adj.kongruenz"
# The present of these verbs is a unit of its own (doc-11 G3, positions 3, 12, 19). haber is the
# auxiliary of the Perfecto; its present only occurs there.
LEMMA_PRESENT_UNIT = {"ser": "es.verb.ser", "estar": "es.verb.estar", "ir": "es.verb.ir", "haber": U_PERF}
# Determiners whose forms a unit practises (doc-7 F10: inflection only where a unit needs it).
DETERMINER_UNITS = {
    **dict.fromkeys(("mi", "tu", "su", "nuestro", "vuestro"), "es.det.possessiv"),
    **dict.fromkeys(("este", "ese", "aquel"), "es.det.demonstrativ"),
    **dict.fromkeys(("mucho", "poco", "otro", "todo", "alguno", "ninguno"), "es.det.mengen"),
}

VERB_PARADIGMS = ("ar", "er", "ir")
PARADIGM_OF_POS = {"verb": VERB_PARADIGMS, "noun": ("noun",), "adjective": ("adjective",), "determiner": ("determiner",)}

_ALL_PERSONS = {area: tuple(f"{area}.{p}" for p in PERSONS) for area in ("pres", "indef", "impf", "perf")}
_IMPERATIVE = tuple(f"imp.{p}" for p in IMPERATIVE_PERSONS)
_GENDER_CELLS = ("m.sg", "f.sg", "m.pl", "f.pl")


@dataclass(frozen=True)
class Pattern:
    """An irregularity: the cells whose forms it may change and the cells `forms` must give."""

    name: str
    paradigms: tuple[str, ...]
    covers: tuple[str, ...]
    description: str
    needs_one_of: tuple[str, ...] = ()


_STEM_COVERS = (*(f"pres.{p}" for p in STRESSED_PERSONS), *_IMPERATIVE, "indef.3sg", "indef.3pl", "ger")
_ACCENT_COVERS = (*(f"pres.{p}" for p in STRESSED_PERSONS), *_IMPERATIVE)
PATTERNS = {
    p.name: p
    for p in (
        Pattern("stamm-ie", VERB_PARADIGMS, _STEM_COVERS, "e -> ie in the stressed stem (pienso)"),
        Pattern("stamm-ue", VERB_PARADIGMS, _STEM_COVERS, "o -> ue, u -> ue in the stressed stem (duermo, juego)"),
        Pattern("stamm-i", ("ir",), _STEM_COVERS, "e -> i in the stressed stem (pido)"),
        Pattern("akzent-iu", VERB_PARADIGMS, _ACCENT_COVERS, "stressed i or u of the stem gets an accent (envío, actúo)"),
        Pattern("yo-unreg", VERB_PARADIGMS, ("pres.1sg", "imp.3sg", "imp.3pl"), "irregular yo form", ("pres.1sg",)),
        Pattern("praes-unreg", VERB_PARADIGMS, _ALL_PERSONS["pres"], "other irregular present forms", _ALL_PERSONS["pres"]),
        Pattern("indef-unreg", VERB_PARADIGMS, _ALL_PERSONS["indef"], "irregular Indefinido", _ALL_PERSONS["indef"]),
        Pattern("impf-unreg", VERB_PARADIGMS, _ALL_PERSONS["impf"], "irregular Imperfecto", _ALL_PERSONS["impf"]),
        Pattern("part-unreg", VERB_PARADIGMS, ("part",), "irregular participle", ("part",)),
        Pattern("ger-unreg", VERB_PARADIGMS, ("ger",), "irregular gerund", ("ger",)),
        Pattern("imp-unreg", VERB_PARADIGMS, _IMPERATIVE, "irregular imperative", _IMPERATIVE),
        Pattern("plural-unreg", ("noun",), ("pl",), "irregular plural", ("pl",)),
        Pattern("nur-plural", ("noun",), (), "only a plural (gafas); the lemma is the plural"),
        Pattern("ohne-plural", ("noun",), (), "no plural (salud)"),
        Pattern("fem-a", ("adjective", "determiner"), (), "feminine on -a after a consonant (español, española)"),
        Pattern("unveraenderlich", ("adjective", "determiner"), (), "one form for all cells (gratis)"),
        Pattern("adj-unreg", ("adjective", "determiner"), _GENDER_CELLS, "irregular forms (esta, aquella)", _GENDER_CELLS),
    )
}
STEM_PATTERNS = ("stamm-ie", "stamm-ue", "stamm-i", "akzent-iu")
# Which pattern explains a form in a cell, if several could (yo form before stem change).
_FORM_PRIORITY = ("yo-unreg", *STEM_PATTERNS)


@dataclass
class Cell:
    form: str
    units: list[str]


@dataclass
class Table:
    """The form table of one entry, with errors (P12) and warnings of the generation."""

    cells: dict[str, Cell] = field(default_factory=dict)
    errors: list[str] = field(default_factory=list)
    warnings: list[str] = field(default_factory=list)

    def as_json(self) -> dict:
        return {cell: {"form": c.form, "units": list(c.units)} for cell, c in self.cells.items()}


# --- Spelling: vowels, syllables, stress ------------------------------------------------------

_ACUTE = {"a": "á", "e": "é", "i": "í", "o": "ó", "u": "ú"}
_PLAIN = {v: k for k, v in _ACUTE.items()}
_VOWELS = frozenset("aeiouáéíóúü")
_STRONG = frozenset("aeoáéó")
_ACCENTED = frozenset("áéíóú")


def nfc(text: str) -> str:
    return unicodedata.normalize("NFC", text)


def strip_accents(word: str) -> str:
    return "".join(_PLAIN.get(c, c) for c in word)


def _is_vowel(word: str, i: int) -> bool:
    char = word[i]
    if char not in _VOWELS:
        return False
    # The u of que, qui, gue, gui is silent.
    return not (char == "u" and 0 < i < len(word) - 1 and word[i - 1] in "qg" and word[i + 1] in "eiéí")


def _hiatus(left: str, right: str) -> bool:
    return (left in _STRONG and right in _STRONG) or left in "íú" or right in "íú"


def nuclei(word: str) -> list[tuple[int, int]]:
    """Index ranges of the syllable nuclei (vowel groups) of `word`."""
    spans: list[tuple[int, int]] = []
    i = 0
    while i < len(word):
        if not _is_vowel(word, i):
            i += 1
            continue
        end = i + 1
        while end < len(word) and _is_vowel(word, end) and not _hiatus(word[end - 1], word[end]):
            end += 1
        spans.append((i, end))
        i = end
    return spans


def stressed_nucleus(word: str) -> int:
    """Index of the stressed nucleus: the written accent, else the rules of Spanish stress."""
    spans = nuclei(word)
    for index, (start, end) in enumerate(spans):
        if any(word[i] in _ACCENTED for i in range(start, end)):
            return index
    if len(spans) >= 2 and word[-1] in "aeiouns":
        return len(spans) - 2
    return max(len(spans) - 1, 0)


def _accent_nucleus(word: str, span: tuple[int, int]) -> str:
    start, end = span
    positions = [i for i in range(start, end) if word[i] in "aeo"] or [end - 1]
    i = positions[0]
    return word[:i] + _ACUTE.get(word[i], word[i]) + word[i + 1 :]


def _drop_monosyllable_accent(word: str) -> str:
    """vió -> vio, dió -> dio: monosyllables carry no written accent (rule forms only)."""
    if " " not in word and any(c in _ACCENTED for c in word) and len(nuclei(word)) == 1:
        return strip_accents(word)
    return word


def _strip_final_accent(word: str) -> str:
    """canción -> cancion- before an added syllable; keeps an accent that marks a hiatus (país)."""
    spans = nuclei(word)
    if not spans:
        return word
    start, end = spans[-1]
    for i in range(start, end):
        if word[i] in _ACCENTED:
            hiatus = word[i] in "íú" and (
                (i > 0 and word[i - 1] in _VOWELS) or (i + 1 < len(word) and word[i + 1] in _VOWELS)
            )
            if not hiatus:
                return word[:i] + _PLAIN[word[i]] + word[i + 1 :]
    return word


# --- Nouns and adjectives ---------------------------------------------------------------------


def plural(word: str) -> str:
    """Plural after the rules of Spanish; in a multi-word noun only the first word changes."""
    if " " in word:
        first, rest = word.split(" ", 1)
        return f"{plural(first)} {rest}"
    last = word[-1]
    if last in _VOWELS:
        return word + "s"
    spans = nuclei(word)
    if last in "sx" and len(spans) > 1 and stressed_nucleus(word) != len(spans) - 1:
        return word  # lunes, crisis, tórax
    if last == "z":
        return _add_es(word, word[:-1] + "c")
    if last in "lrndjsxy" or word.endswith("ch"):
        return _add_es(word, word)
    return word + "s"  # loanwords: robots, clubs


def _add_es(word: str, base: str) -> str:
    spans = nuclei(word)
    stressed = stressed_nucleus(word)
    if any(c in _ACCENTED for c in word) and stressed == len(spans) - 1:
        return _strip_final_accent(base) + "es"  # canciones, autobuses, but países
    result = base + "es"
    if not any(c in _ACCENTED for c in word) and len(spans) >= 2 and stressed == len(spans) - 2:
        result = _accent_nucleus(result, nuclei(result)[stressed])  # jóvenes, exámenes
    return result


def _gender_forms(lemma: str, patterns: set[str]) -> dict[str, str]:
    if "unveraenderlich" in patterns:
        return dict.fromkeys(_GENDER_CELLS, lemma)
    if lemma.endswith("o"):
        stem = lemma[:-1]
        return {"m.sg": lemma, "f.sg": stem + "a", "m.pl": lemma + "s", "f.pl": stem + "as"}
    if "fem-a" in patterns:
        feminine = _strip_final_accent(lemma) + "a"
        return {"m.sg": lemma, "f.sg": feminine, "m.pl": plural(lemma), "f.pl": feminine + "s"}
    return {"m.sg": lemma, "f.sg": lemma, "m.pl": plural(lemma), "f.pl": plural(lemma)}


# --- Verbs ------------------------------------------------------------------------------------

_PRESENT = {
    "ar": ("o", "as", "a", "amos", "áis", "an"),
    "er": ("o", "es", "e", "emos", "éis", "en"),
    "ir": ("o", "es", "e", "imos", "ís", "en"),
}
_INDEFINIDO = {"ar": ("é", "aste", "ó", "amos", "asteis", "aron"), "er": ("í", "iste", "ió", "imos", "isteis", "ieron")}
_INDEFINIDO["ir"] = _INDEFINIDO["er"]
_IMPERFECTO = {"ar": ("aba", "abas", "aba", "ábamos", "abais", "aban"), "er": ("ía", "ías", "ía", "íamos", "íais", "ían")}
_IMPERFECTO["ir"] = _IMPERFECTO["er"]
_STRONG_INDEFINIDO = ("e", "iste", "o", "imos", "isteis", "ieron")


def _join(stem: str, ending: str, paradigm: str) -> str:
    """Stem + ending with the spelling rules that keep the sound of the stem."""
    first = strip_accents(ending[:1])
    if paradigm == "ar" and first == "e":
        if stem.endswith("c"):
            stem = stem[:-1] + "qu"
        elif stem.endswith("gu"):
            stem = stem[:-2] + "gü"
        elif stem.endswith("g"):
            stem += "u"
        elif stem.endswith("z"):
            stem = stem[:-1] + "c"
    elif paradigm != "ar" and first in ("o", "a"):
        if stem.endswith("gu"):
            stem = stem[:-1]
        elif stem.endswith("qu"):
            stem = stem[:-2] + "c"
        elif stem.endswith("g"):
            stem = stem[:-1] + "j"
        elif stem.endswith("c") and len(stem) > 1 and stem[-2] not in _VOWELS:
            stem = stem[:-1] + "z"
    return stem + ending


def _vowel_stem(stem: str) -> str | None:
    """'strong' (leer, caer, oír), 'u' (construir) or None, for the y and í rules of -er/-ir."""
    if not stem or stem[-1] not in "aeou":
        return None
    if stem[-1] == "u":
        return None if len(stem) > 1 and stem[-2] in "gq" else "u"
    return "strong"


def _er_ir_ending(stem: str, ending: str, paradigm: str) -> str:
    """Endings of -er/-ir verbs after a vowel or ñ/ll: leyó, leíste, construyó, gruñó."""
    kind = _vowel_stem(stem)
    if kind:
        if ending.startswith("ie") or ending == "ió":
            ending = "y" + ending[1:]
        elif kind == "strong" and ending in ("iste", "imos", "isteis", "ido"):
            ending = "í" + ending[1:]
    elif stem.endswith(("ñ", "ll")) and (ending.startswith("ie") or ending == "ió"):
        ending = ending[1:]
    return ending


def _change_stem(stem: str, pattern: str, weak: bool = False) -> str:
    """Apply a stem change: strong (pienso, duermo) or, for -ir verbs, weak (pidió, durmió)."""
    if pattern == "akzent-iu":
        index = max((i for i in range(len(stem)) if stem[i] in "iu" and _is_vowel(stem, i)), default=None)
        return stem if index is None or weak else stem[:index] + _ACUTE[stem[index]] + stem[index + 1 :]
    target = "e" if pattern in ("stamm-ie", "stamm-i") else "o"
    index = _last_vowel(stem, target)
    if index is None and pattern == "stamm-ue":
        target, index = "u", _last_vowel(stem, "u")
    if index is None:
        return stem
    if weak:
        replacement = {"e": "i", "o": "u", "u": "u"}[target]
    elif pattern == "stamm-i":
        replacement = "i"
    elif target == "e":
        replacement = "ye" if index == 0 else "ie"
    elif index == 0:
        replacement = "hue"
    else:
        replacement = "üe" if stem[index - 1] == "g" else "ue"
    return stem[:index] + replacement + stem[index + 1 :]


def _last_vowel(stem: str, vowel: str) -> int | None:
    for index in range(len(stem) - 1, -1, -1):
        if stem[index] == vowel and _is_vowel(stem, index):
            return index
    return None


@dataclass
class _Verb:
    lemma: str
    base: str
    paradigm: str
    stem: str
    reflexive: bool


def _parse_verb(lemma: str, paradigm: str) -> tuple[_Verb | None, str | None]:
    base, reflexive = lemma, False
    if lemma.endswith("se") and strip_accents(lemma[:-2])[-2:] in ("ar", "er", "ir"):
        base, reflexive = lemma[:-2], True
    ending = strip_accents(base[-2:])
    if ending not in VERB_PARADIGMS or " " in base:
        return None, f"verb {lemma!r} does not end in -ar, -er or -ir"
    if ending != paradigm:
        return None, f"paradigm {paradigm} does not match the verb {lemma!r}"
    return _Verb(lemma, base, paradigm, base[:-2], reflexive), None


def _conjugate(verb: _Verb, patterns: set[str], forms: dict[str, str]) -> tuple[dict[str, str], dict[str, str]]:
    """All verb cells without pronouns, and the pattern that changed each cell (cause)."""
    paradigm, stem = verb.paradigm, verb.stem
    cells: dict[str, str] = {}
    cause: dict[str, str] = {}
    stem_pattern = next((p for p in STEM_PATTERNS if p in patterns), None)
    strong_stem = _change_stem(stem, stem_pattern) if stem_pattern else stem
    weak_stem = _change_stem(stem, stem_pattern, weak=True) if stem_pattern and paradigm == "ir" else stem

    def put(cell: str, form: str, reason: str | None = None) -> None:
        cells[cell] = form
        if reason:
            cause[cell] = reason

    for person, ending in zip(PERSONS, _PRESENT[paradigm], strict=True):
        changed = person in STRESSED_PERSONS and strong_stem != stem
        current = strong_stem if changed else stem
        if paradigm == "ir" and ending == "imos" and _vowel_stem(current) == "strong":
            ending = "ímos"  # oímos
        if paradigm == "ir" and _vowel_stem(current) == "u" and ending[0] in "oae":
            current += "y"  # construyo
        put(f"pres.{person}", _rule(_join(current, ending, paradigm)), stem_pattern if changed else None)
    _apply_forms(cells, cause, forms, patterns, _ALL_PERSONS["pres"])

    for person, ending in zip(PERSONS, _INDEFINIDO[paradigm], strict=True):
        changed = person in ("3sg", "3pl") and weak_stem != stem
        current = weak_stem if changed else stem
        if paradigm != "ar":
            ending = _er_ir_ending(current, ending, paradigm)
        put(f"indef.{person}", _rule(_join(current, ending, paradigm)), stem_pattern if changed else None)
    strong = forms.get("indef.1sg", "")
    if "indef-unreg" in patterns and strong.endswith("e") and not strong.endswith("é"):
        root = strong[:-1]
        for person, ending in zip(PERSONS, _STRONG_INDEFINIDO, strict=True):
            if ending == "ieron" and root.endswith("j"):
                ending = "eron"  # dijeron, trajeron
            form = root[:-1] + "z" + ending if ending == "o" and root.endswith("c") else root + ending  # hizo
            put(f"indef.{person}", form, "indef-unreg")
    _apply_forms(cells, cause, forms, patterns, _ALL_PERSONS["indef"])

    for person, ending in zip(PERSONS, _IMPERFECTO[paradigm], strict=True):
        put(f"impf.{person}", stem + ending)
    _apply_forms(cells, cause, forms, patterns, _ALL_PERSONS["impf"])

    participle_ending = "ado" if paradigm == "ar" else _er_ir_ending(stem, "ido", paradigm)
    put("part", stem + participle_ending)
    gerund_ending = "ando" if paradigm == "ar" else _er_ir_ending(weak_stem, "iendo", paradigm)
    put("ger", weak_stem + gerund_ending, stem_pattern if weak_stem != stem else None)
    _apply_forms(cells, cause, forms, patterns, ("part", "ger"))

    if not verb.reflexive:
        put("imp.2sg", cells["pres.3sg"], cause.get("pres.3sg"))
        put("imp.2pl", verb.base[:-1] + "d")
        yo = cells["pres.1sg"]
        if yo.endswith("o"):
            subjunctive = ("e", "en") if paradigm == "ar" else ("a", "an")
            root = yo[:-1]
            for person, ending in zip(("3sg", "3pl"), subjunctive, strict=True):
                form = _join(root, ending, "ar") if paradigm == "ar" else root + ending
                put(f"imp.{person}", form, cause.get("pres.1sg"))
        _apply_forms(cells, cause, forms, patterns, _IMPERATIVE)
    return cells, cause


def _rule(form: str) -> str:
    return _drop_monosyllable_accent(form)


def _apply_forms(
    cells: dict[str, str], cause: dict[str, str], forms: dict[str, str], patterns: set[str], area: tuple[str, ...]
) -> None:
    for cell in area:
        if cell in forms:
            cells[cell] = forms[cell]
            explaining = [p for p in patterns if p in PATTERNS and cell in PATTERNS[p].covers]
            if cell.startswith("imp.") and "imp-unreg" in explaining:
                cause[cell] = "imp-unreg"  # ten, haz: a short form, not the stem change of the present
            elif explaining:
                cause[cell] = next((p for p in _FORM_PRIORITY if p in explaining), explaining[0])


def _verb_units(verb: _Verb, cell: str, form: str, regular: dict[str, str], cause: dict[str, str]) -> list[str]:
    area = cell.split(".")[0]
    reason = cause.get(cell)
    if area == "pres":
        if verb.base in LEMMA_PRESENT_UNIT:
            units = [LEMMA_PRESENT_UNIT[verb.base]]
        elif reason in U_STEM:
            units = [U_STEM[reason]]
        elif reason == "yo-unreg" and cell == "pres.1sg":
            units = [U_YO]
        else:
            units = [U_PRES[verb.paradigm]]
    elif area == "indef":
        units = [U_INDEF if form == regular[cell] else U_INDEF_IRREGULAR]
    elif area == "impf":
        units = [U_IMPF]
    elif area in ("part", "perf"):
        units = [U_PERF if regular["part"] == _participle_of(form, area) else U_PARTICIPLE_IRREGULAR]
    elif area == "ger":
        units = [U_GERUND]
    else:
        units = [U_IMP_TU if cell in ("imp.2sg", "imp.2pl") else U_IMP_USTED]
        if reason in U_STEM:
            units.append(U_STEM[reason])
    if verb.reflexive and area in ("pres", "indef", "impf", "perf"):
        units.append(U_REFLEXIVE)
    return units


def _participle_of(form: str, area: str) -> str:
    return form.split(" ")[-1] if area == "perf" else form


def _verb_table(verb: _Verb, patterns: set[str], forms: dict[str, str], table: Table) -> None:
    regular, _ = _conjugate(verb, set(), {})
    cells, cause = _conjugate(verb, patterns, forms)
    for person, aux in zip(PERSONS, HABER_PRESENT, strict=True):
        cells[f"perf.{person}"] = f"{aux} {cells['part']}"
        regular[f"perf.{person}"] = f"{aux} {regular['part']}"
    order = [
        *_ALL_PERSONS["pres"],
        *_ALL_PERSONS["indef"],
        *_ALL_PERSONS["impf"],
        *_ALL_PERSONS["perf"],
        "part",
        "ger",
        *_IMPERATIVE,
    ]
    without_forms, _ = _conjugate(verb, patterns, {})
    for cell in order:
        if cell not in cells:
            continue
        form = cells[cell]
        units = _verb_units(verb, cell, form, regular, cause)
        area = cell.split(".")[0]
        if verb.reflexive and area in ("pres", "indef", "impf", "perf"):
            form = f"{REFLEXIVE_PRONOUNS[PERSONS.index(cell.split('.')[1])]} {form}"
        table.cells[cell] = Cell(form, units)
    for cell, form in forms.items():
        if " " in form:
            table.errors.append(f"P12: form {cell} {form!r} must be one word, without pronoun or auxiliary")
        elif cell in without_forms and without_forms[cell] == form:
            table.warnings.append(f"form {cell} {form!r} equals the rule, not needed in forms")
    if not verb.reflexive and not cells["pres.1sg"].endswith("o") and not all(c in forms for c in ("imp.3sg", "imp.3pl")):
        table.errors.append(
            f"P12: imp.3sg and imp.3pl cannot be derived from {cells['pres.1sg']!r}: give them in forms (imp-unreg)"
        )


# --- Entry point ------------------------------------------------------------------------------


def generate(entry: dict) -> Table:
    """The form table of an entry with `inflection`, with P12 errors and warnings."""
    table = Table()
    inflection = entry["inflection"]
    lemma = nfc(entry["lemma"])
    pos = entry.get("pos")
    paradigm = inflection["paradigm"]
    patterns = list(inflection.get("patterns", []))
    forms = {cell: nfc(form) for cell, form in inflection.get("forms", {}).items()}
    if pos not in PARADIGM_OF_POS:
        table.errors.append(f"no form rules for part of speech {pos}")
        return table
    if paradigm not in PARADIGM_OF_POS[pos]:
        table.errors.append(f"paradigm {paradigm!r} does not fit {pos}, expected one of {list(PARADIGM_OF_POS[pos])}")
        return table
    for name in patterns:
        if name not in PATTERNS or paradigm not in PATTERNS[name].paradigms:
            table.errors.append(f"P12: unknown pattern {name!r} for paradigm {paradigm}")
    known = {p for p in patterns if p in PATTERNS and paradigm in PATTERNS[p].paradigms}
    if pos == "verb":
        verb, error = _parse_verb(lemma, paradigm)
        if verb is None:
            table.errors.append(error)
            return table
        _verb_table(verb, known, forms, table)
        _check_patterns_show(verb, known, forms, table)
    elif pos == "noun":
        _noun_table(lemma, known, forms, table)
    else:
        unit = U_ADJECTIVE if pos == "adjective" else DETERMINER_UNITS.get(lemma)
        if unit is None:
            table.errors.append(f"no unit practises the forms of the determiner {lemma!r}, leave out inflection")
            return table
        _gender_table(lemma, unit, known, forms, table)
    _check_forms_explained(paradigm, known, forms, table)
    return table


def _noun_table(lemma: str, patterns: set[str], forms: dict[str, str], table: Table) -> None:
    if "nur-plural" in patterns and "ohne-plural" in patterns:
        table.errors.append("P12: nur-plural and ohne-plural exclude each other")
    if "nur-plural" in patterns:
        if not lemma.endswith("s"):
            table.errors.append(f"P12: nur-plural, but the lemma {lemma!r} is not a plural")
        table.cells["pl"] = Cell(forms.get("pl", lemma), [U_PLURAL])
        return
    table.cells["sg"] = Cell(lemma, [U_SINGULAR])
    if "ohne-plural" not in patterns:
        regular = plural(lemma)
        table.cells["pl"] = Cell(forms.get("pl", regular), [U_PLURAL])
        if forms.get("pl") == regular:
            table.warnings.append(f"form pl {regular!r} equals the rule, not needed in forms")
    if "plural-unreg" in patterns and "ohne-plural" in patterns:
        table.errors.append("P12: plural-unreg and ohne-plural exclude each other")


def _gender_table(lemma: str, unit: str, patterns: set[str], forms: dict[str, str], table: Table) -> None:
    regular = _gender_forms(lemma, set())
    shaped = _gender_forms(lemma, patterns)
    if "fem-a" in patterns and (lemma.endswith(("o", "a", "e")) or shaped == regular):
        table.errors.append(f"P12: fem-a does not apply to {lemma!r}")
    if "unveraenderlich" in patterns and shaped == regular:
        table.errors.append(f"P12: unveraenderlich does not change any form of {lemma!r}")
    missing = [cell for cell in _GENDER_CELLS[1:] if cell not in forms]
    if "adj-unreg" in patterns and missing:
        # No outside source checks these forms (P13 covers verbs only): the rule must not fill gaps.
        table.errors.append(f"P12: adj-unreg needs every form besides m.sg, missing {missing}")
    for cell in _GENDER_CELLS:
        table.cells[cell] = Cell(forms.get(cell, shaped[cell]), [unit])
        if forms.get(cell) == shaped[cell]:
            table.warnings.append(f"form {cell} {shaped[cell]!r} equals the rule, not needed in forms")


def _check_forms_explained(paradigm: str, patterns: set[str], forms: dict[str, str], table: Table) -> None:
    """P12, first half: every form lies in a cell of the table that a pattern covers."""
    for cell in forms:
        if cell not in table.cells or cell.startswith("perf."):
            table.errors.append(f"P12: forms gives {cell}, which is not a cell of paradigm {paradigm} here")
        elif not any(cell in PATTERNS[p].covers for p in patterns):
            table.errors.append(f"P12: the form {cell} {forms[cell]!r} is not explained by a pattern")
    for name in patterns:
        needs = PATTERNS[name].needs_one_of
        if needs and not any(cell in forms for cell in needs):
            table.errors.append(f"P12: pattern {name} does not show in any form, forms needs one of {list(needs)}")


def _check_patterns_show(verb: _Verb, patterns: set[str], forms: dict[str, str], table: Table) -> None:
    """P12, second half, for the stem changes: the rule must change the stem."""
    for name in patterns & set(STEM_PATTERNS):
        if _change_stem(verb.stem, name) == verb.stem:
            table.errors.append(f"P12: pattern {name} does not show, the stem {verb.stem!r} has no vowel to change")
    if len(patterns & set(STEM_PATTERNS)) > 1:
        table.errors.append(f"P12: only one stem change per verb, got {sorted(patterns & set(STEM_PATTERNS))}")


def derived_inflection(entry: dict) -> dict | None:
    """Inflection without patterns for an entry that has none (raw entries), for the cross-check only.

    Verbs get their paradigm from the lemma, nouns and adjectives the regular rules. Returns None
    for other parts of speech and for lemmas that do not look like a verb.
    """
    pos = entry.get("pos")
    lemma = nfc(entry.get("lemma", ""))
    if pos == "verb":
        verb, _ = _parse_verb(lemma, strip_accents((lemma[:-2] if lemma.endswith("se") else lemma)[-2:]))
        return {"paradigm": verb.paradigm} if verb else None
    if pos in ("noun", "adjective"):
        return {"paradigm": pos}
    return None


# Verbs the cross-check always knows, also when the lexicon has no table for them: auxiliaries and
# the verbs of the constructions in doc-11 G12.1 (ir a, tener que, estar + gerund, modal verbs,
# verbs like gustar). Only for recognising forms; nothing here goes into the app file.
BUILTIN_VERBS: dict[str, dict] = {
    "ser": {
        "paradigm": "er",
        "patterns": ["praes-unreg", "indef-unreg", "impf-unreg", "imp-unreg"],
        "forms": {
            **dict(zip(_ALL_PERSONS["pres"], ("soy", "eres", "es", "somos", "sois", "son"), strict=True)),
            **dict(zip(_ALL_PERSONS["indef"], ("fui", "fuiste", "fue", "fuimos", "fuisteis", "fueron"), strict=True)),
            **dict(zip(_ALL_PERSONS["impf"], ("era", "eras", "era", "éramos", "erais", "eran"), strict=True)),
            "imp.2sg": "sé",
            "imp.3sg": "sea",
            "imp.3pl": "sean",
        },
    },
    "estar": {
        "paradigm": "ar",
        "patterns": ["yo-unreg", "praes-unreg", "indef-unreg", "imp-unreg"],
        "forms": {
            "pres.1sg": "estoy",
            "pres.2sg": "estás",
            "pres.3sg": "está",
            "pres.3pl": "están",
            "indef.1sg": "estuve",
            "imp.3sg": "esté",
            "imp.3pl": "estén",
        },
    },
    "ir": {
        "paradigm": "ir",
        "patterns": ["praes-unreg", "indef-unreg", "impf-unreg", "ger-unreg", "imp-unreg"],
        "forms": {
            **dict(zip(_ALL_PERSONS["pres"], ("voy", "vas", "va", "vamos", "vais", "van"), strict=True)),
            **dict(zip(_ALL_PERSONS["indef"], ("fui", "fuiste", "fue", "fuimos", "fuisteis", "fueron"), strict=True)),
            **dict(zip(_ALL_PERSONS["impf"], ("iba", "ibas", "iba", "íbamos", "ibais", "iban"), strict=True)),
            "ger": "yendo",
            "imp.2sg": "ve",
            "imp.3sg": "vaya",
            "imp.3pl": "vayan",
        },
    },
    "haber": {
        "paradigm": "er",
        "patterns": ["praes-unreg", "indef-unreg", "imp-unreg"],
        "forms": {
            **{c: f for c, f in zip(_ALL_PERSONS["pres"], HABER_PRESENT, strict=True) if c != "pres.2pl"},
            "indef.1sg": "hube",
            "imp.3sg": "haya",
            "imp.3pl": "hayan",
        },
    },
    "tener": {
        "paradigm": "er",
        "patterns": ["stamm-ie", "yo-unreg", "indef-unreg", "imp-unreg"],
        "forms": {"pres.1sg": "tengo", "indef.1sg": "tuve", "imp.2sg": "ten"},
    },
    "poder": {
        "paradigm": "er",
        "patterns": ["stamm-ue", "indef-unreg", "ger-unreg"],
        "forms": {"indef.1sg": "pude", "ger": "pudiendo"},
    },
    "querer": {"paradigm": "er", "patterns": ["stamm-ie", "indef-unreg"], "forms": {"indef.1sg": "quise"}},
    "saber": {
        "paradigm": "er",
        "patterns": ["yo-unreg", "indef-unreg", "imp-unreg"],
        "forms": {"pres.1sg": "sé", "indef.1sg": "supe", "imp.3sg": "sepa", "imp.3pl": "sepan"},
    },
    "necesitar": {"paradigm": "ar"},
    "gustar": {"paradigm": "ar"},
    "encantar": {"paradigm": "ar"},
    "interesar": {"paradigm": "ar"},
    "importar": {"paradigm": "ar"},
    "molestar": {"paradigm": "ar"},
    "doler": {"paradigm": "er", "patterns": ["stamm-ue"]},
}
