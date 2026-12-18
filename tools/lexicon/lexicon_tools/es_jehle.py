"""Comparison of Spanish verb form tables with Fred Jehle's verb database (rule P13, doc-11 G15.2).

The database (`sources/jehle_verb_database.csv` in the private storage, doc-6 Q6) is used only for
this check; nothing from it goes into the app or the repository. Differences are warnings; the
developer decides. Verbs the database does not have are listed for the manual sample.
"""

from __future__ import annotations

import csv
from dataclasses import dataclass, field
from pathlib import Path

from lexicon_tools.es_forms import PERSONS, nfc, strip_accents
from lexicon_tools.model import BuildError

_TENSES = {
    ("Indicativo", "Presente"): "pres",
    ("Indicativo", "Pretérito"): "indef",
    ("Indicativo", "Imperfecto"): "impf",
    ("Indicativo", "Pretérito perfecto"): "perf",
}
_IMPERATIVE = ("Imperativo Afirmativo", "Presente")
_IMPERATIVE_COLUMNS = {"form_2s": "imp.2sg", "form_2p": "imp.2pl", "form_3s": "imp.3sg", "form_3p": "imp.3pl"}
_PERSON_COLUMNS = dict(zip(("form_1s", "form_2s", "form_3s", "form_1p", "form_2p", "form_3p"), PERSONS, strict=True))
_ENCLITIC = "se"


@dataclass
class Comparison:
    warnings: list[str] = field(default_factory=list)
    missing: list[str] = field(default_factory=list)
    compared: int = 0


def read_reference(path: Path) -> dict[str, dict[str, str]]:
    """Infinitive -> cell -> form, in the cells of the form tables."""
    try:
        with path.open(encoding="utf-8", newline="") as handle:
            rows = list(csv.DictReader(handle))
    except (OSError, UnicodeDecodeError, csv.Error) as error:
        raise BuildError(f"{path}: cannot read the verb database: {error}") from error
    reference: dict[str, dict[str, str]] = {}
    for row in rows:
        try:
            verb = reference.setdefault(nfc(row["infinitive"]), {})
            key = (row["mood"], row["tense"])
            if key in _TENSES:
                area = _TENSES[key]
                for column, person in _PERSON_COLUMNS.items():
                    if row[column]:
                        verb[f"{area}.{person}"] = nfc(row[column])
            elif key == _IMPERATIVE:
                for column, cell in _IMPERATIVE_COLUMNS.items():
                    if row[column]:
                        verb[cell] = nfc(row[column])
            if row["gerund"]:
                verb["ger"] = nfc(row["gerund"])
            if row["pastparticiple"]:
                verb["part"] = nfc(row["pastparticiple"])
        except KeyError as error:
            raise BuildError(f"{path}: column {error} missing, not the expected verb database") from error
    return reference


def _comparable(cell: str, form: str, reflexive: bool) -> str:
    form = form.strip().lower()
    if reflexive and cell == "ger" and form.endswith(_ENCLITIC):
        # duchándose in the database, duchando in the table: compare without the pronoun.
        form = strip_accents(form[: -len(_ENCLITIC)])
    return form


def compare(verbs: list[tuple[str, str, dict[str, str]]], reference: dict[str, dict[str, str]]) -> Comparison:
    """Compare (entry id, lemma, cell -> form) of verbs with the database.

    A reflexive verb the database lacks is compared with its base verb, without the pronouns.
    Imperative cells of reflexive verbs are not compared (the tables have none).
    """
    result = Comparison()
    for entry_id, lemma, cells in verbs:
        reflexive = lemma.endswith("se")
        forms = reference.get(lemma)
        strip_pronoun = False
        if forms is None and reflexive:
            forms, strip_pronoun = reference.get(lemma[:-2]), True
        if forms is None:
            result.missing.append(f"{entry_id} {lemma}")
            continue
        result.compared += 1
        for cell, form in cells.items():
            expected = forms.get(cell)
            if expected is None or (reflexive and cell.startswith("imp.")):
                continue
            ours = form.split(" ", 1)[1] if strip_pronoun and " " in form and not cell.startswith(("part", "ger")) else form
            alternatives = [_comparable(cell, e, reflexive) for e in expected.split(", ")]  # imprimido, impreso
            if _comparable(cell, ours, reflexive and not strip_pronoun) not in alternatives:
                result.warnings.append(f"P13: {entry_id} {lemma} {cell}: table {ours!r}, verb database {expected!r}")
    return result
