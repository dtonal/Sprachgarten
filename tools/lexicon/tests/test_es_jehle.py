"""Tests for the comparison with the verb database, rule P13 (SG-58, doc-11 G15.2).

The CSV below has the column layout of the database but is written by hand for these tests;
no rows of the database are in the repository (doc-6 Q6).
"""

from __future__ import annotations

import tempfile
import unittest
from pathlib import Path

from lexicon_tools import es_forms
from lexicon_tools.es_jehle import compare, read_reference
from lexicon_tools.model import BuildError

HEADER = (
    '"infinitive","infinitive_english","mood","mood_english","tense","tense_english","verb_english",'
    '"form_1s","form_2s","form_3s","form_1p","form_2p","form_3p","gerund","gerund_english",'
    '"pastparticiple","pastparticiple_english"'
)


def row(infinitive: str, mood: str, tense: str, forms: tuple[str, ...], gerund: str, participle: str) -> str:
    values = [infinitive, "", mood, "", tense, "", "", *forms, gerund, "", participle, ""]
    return ",".join(f'"{v}"' for v in values)


ROWS = [
    row("hablar", "Indicativo", "Presente", ("hablo", "hablas", "habla", "hablamos", "habláis", "hablan"), "hablando", "hablado"),
    row("hablar", "Indicativo", "Pretérito", ("hablé", "hablaste", "habló", "hablamos", "hablasteis", "hablaron"), "hablando", "hablado"),
    row("hablar", "Indicativo", "Futuro", ("hablaré", "hablarás", "hablará", "hablaremos", "hablaréis", "hablarán"), "hablando", "hablado"),
    row("hablar", "Imperativo Afirmativo", "Presente", ("", "habla", "hable", "hablemos", "hablad", "hablen"), "hablando", "hablado"),
    row("lavarse", "Indicativo", "Presente", ("me lavo", "te lavas", "se lava", "nos lavamos", "os laváis", "se lavan"), "lavándose", "lavado"),
    row("lavarse", "Imperativo Afirmativo", "Presente", ("", "lávate", "lávese", "lavémonos", "lavaos", "lávense"), "lavándose", "lavado"),
    row("imprimir", "Indicativo", "Presente", ("imprimo", "imprimes", "imprime", "imprimimos", "imprimís", "imprimen"), "imprimiendo", "imprimido, impreso"),
    row("pensar", "Indicativo", "Presente", ("pienso", "piensas", "piensa", "pensamos", "pensáis", "piensan"), "pensando", "pensado"),
]


def cells(lemma: str, **inflection) -> dict[str, str]:
    table = es_forms.generate({"lemma": lemma, "pos": "verb", "inflection": inflection})
    return {cell: c.form for cell, c in table.cells.items()}


class JehleTest(unittest.TestCase):
    def setUp(self):
        self._dir = tempfile.TemporaryDirectory()
        self.path = Path(self._dir.name) / "verbs.csv"
        self.path.write_text("\n".join([HEADER, *ROWS]) + "\n", encoding="utf-8")
        self.reference = read_reference(self.path)

    def tearDown(self):
        self._dir.cleanup()

    def test_reads_the_cells_of_the_tables(self):
        hablar = self.reference["hablar"]
        self.assertEqual(hablar["pres.2pl"], "habláis")
        self.assertEqual(hablar["indef.3sg"], "habló")
        self.assertEqual(hablar["imp.2pl"], "hablad")
        self.assertEqual(hablar["imp.3pl"], "hablen")
        self.assertEqual(hablar["ger"], "hablando")
        self.assertNotIn("imp.1pl", hablar)
        self.assertFalse(any(cell.startswith("fut") for cell in hablar), "tenses without a unit are left out")

    def test_matching_tables_give_no_warning(self):
        result = compare(
            [
                ("es-000001", "hablar", cells("hablar", paradigm="ar")),
                ("es-000002", "lavarse", cells("lavarse", paradigm="ar")),
                ("es-000003", "imprimir", cells("imprimir", paradigm="ir")),
            ],
            self.reference,
        )
        self.assertEqual(result.warnings, [])
        self.assertEqual(result.compared, 3)

    def test_differences_are_warnings(self):
        result = compare([("es-000004", "pensar", cells("pensar", paradigm="ar"))], self.reference)
        self.assertEqual(
            result.warnings,
            [
                "P13: es-000004 pensar pres.1sg: table 'penso', verb database 'pienso'",
                "P13: es-000004 pensar pres.2sg: table 'pensas', verb database 'piensas'",
                "P13: es-000004 pensar pres.3sg: table 'pensa', verb database 'piensa'",
                "P13: es-000004 pensar pres.3pl: table 'pensan', verb database 'piensan'",
            ],
        )
        fixed = compare([("es-000004", "pensar", cells("pensar", paradigm="ar", patterns=["stamm-ie"]))], self.reference)
        self.assertEqual(fixed.warnings, [])

    def test_reflexive_verbs_fall_back_to_the_base_verb_and_missing_verbs_are_listed(self):
        result = compare(
            [
                ("es-000005", "hablarse", cells("hablarse", paradigm="ar")),
                ("es-000006", "vivir", cells("vivir", paradigm="ir")),
            ],
            self.reference,
        )
        self.assertEqual(result.warnings, [])
        self.assertEqual(result.compared, 1)
        self.assertEqual(result.missing, ["es-000006 vivir"])

    def test_a_file_without_the_columns_is_refused(self):
        self.path.write_text('"verb","form"\n"hablar","hablo"\n', encoding="utf-8")
        with self.assertRaises(BuildError):
            read_reference(self.path)


if __name__ == "__main__":
    unittest.main()
