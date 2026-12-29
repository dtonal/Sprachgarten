"""Tests for the cross-check of the unit labels, rule P11 (SG-58, doc-11 G12)."""

from __future__ import annotations

import json
import unittest
from pathlib import Path

from lexicon_tools import es_forms, es_unitcheck
from lexicon_tools.es_unitcheck import Catalog, allowed_units, basic_units, build_lexicon, check_document, check_sentence

CATALOG_FILE = Path(__file__).resolve().parents[1] / "grammar" / "es.catalog.json"
BASE = "es.satz.aussage"


def word(entry_id: str, lemma: str, pos: str, status: str = "enriched", **inflection) -> dict:
    result = {"id": entry_id, "status": status, "kind": "word", "lemma": lemma, "pos": pos}
    if inflection:
        result["inflection"] = inflection
    return result


ENTRIES = [
    word("es-000001", "hablar", "verb", paradigm="ar"),
    word("es-000002", "casa", "noun", paradigm="noun"),
    word("es-000003", "comer", "verb", paradigm="er"),
    word("es-000004", "rojo", "adjective", paradigm="adjective"),
    word("es-000005", "vivir", "verb", "raw"),
    word("es-000007", "pensar", "verb", paradigm="ar", patterns=["stamm-ie"]),
    {"id": "es-000006", "status": "enriched", "kind": "phrase", "lemma": "por favor", "pos": "phrase"},
]


def tables_of(entries: list[dict]) -> dict[str, dict]:
    return {e["id"]: es_forms.generate(e).as_json() for e in entries if e.get("inflection")}


class SentenceTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.catalog = Catalog.of(json.loads(CATALOG_FILE.read_text(encoding="utf-8")))
        cls.lexicon = build_lexicon({"entries": ENTRIES}, tables_of(ENTRIES))

    def check(self, text: str, *labels: str) -> tuple[list[str], list[str]]:
        return check_sentence(text, list(labels), self.lexicon, self.catalog)

    def test_a_correct_label_passes(self):
        self.assertEqual(self.check("Yo [[hablo]].", BASE, "es.praes.ar"), ([], []))
        self.assertEqual(self.check("¿[[Hablas]]?", "es.frage.janein", "es.praes.ar"), ([], []))
        self.assertEqual(self.check("Las casas.", "es.nomen.plural"), ([], []))

    def test_a_strict_unit_recognised_but_not_labelled_is_an_error(self):
        self.assertEqual(
            self.check("Yo [[hablo]].", BASE),
            (["P11: es.praes.ar recognised at 'hablo', but not labelled"], []),
        )
        errors, _ = self.check("No [[hablo]].", BASE, "es.praes.ar")
        self.assertEqual(errors, ["P11: es.neg.no recognised at 'no hablo', but not labelled"])
        errors, _ = self.check("Hablo con usted.", "es.praes.ar")
        self.assertEqual(errors, ["P11: es.pron.usted recognised at 'usted', but not labelled"])

    def test_a_strict_unit_labelled_but_not_recognised_is_an_error(self):
        self.assertEqual(
            self.check("Yo [[como]].", BASE, "es.praes.ar"),
            (["P11: es.praes.ar is labelled, but not recognised"], []),
        )

    def test_hint_units_give_warnings_only(self):
        self.assertEqual(
            self.check("La casa es roja.", "es.nomen.genus-artikel", "es.verb.ser"),
            ([], ["P11: es.adj.kongruenz recognised at 'roja', but not labelled"]),
        )

    def test_a_unit_counts_as_labelled_through_a_labelled_unit_that_needs_it(self):
        # es.futur.ir-a needs es.verb.ir (doc-11 G11.1), so 'voy' needs no label of its own.
        self.assertEqual(self.check("Voy a hablar.", "es.futur.ir-a"), ([], []))
        errors, _ = self.check("Voy a hablar.", "es.praes.ar")
        self.assertIn("P11: es.futur.ir-a recognised at 'Voy a hablar', but not labelled", errors)
        self.assertIn("P11: es.praes.ar is labelled, but not recognised", errors)

    def test_fixed_phrases_are_left_out(self):
        self.assertEqual(self.check("Por favor.", BASE), ([], []))

    def test_raw_entries_and_built_in_verbs_are_recognised(self):
        self.assertEqual(self.check("Yo vivo.", "es.praes.er-ir"), ([], []))
        self.assertEqual(self.check("La casa es roja.", "es.nomen.genus-artikel", "es.verb.ser", "es.adj.kongruenz"), ([], []))

    def test_words_without_table_turn_missing_recognition_into_a_warning(self):
        self.assertEqual(
            self.check("Yo trabajo.", "es.praes.ar"),
            (
                [],
                [
                    "P11: es.praes.ar is labelled, but not recognised (words without form table: trabajo)",
                    "P11: words without form table or entry, maybe verbs: trabajo",
                ],
            ),
        )

    def test_la_before_a_verb_is_only_possible_evidence(self):
        # 'la' may be the article or the object pronoun: no error for the strict article unit.
        self.assertEqual(
            self.check("La como.", "es.praes.er-ir"),
            ([], ["P11: es.pron.direkt recognised at 'La como', but not labelled"]),
        )

    def test_derived_forms_and_words_without_table_are_only_possible_evidence(self):
        # SG-59: cansado is a participle only of the raw verb cansar; mucho is also an adverb entry
        # without a table. Neither may give an error for a strict unit.
        entries = [
            *ENTRIES,
            word("es-000010", "cansar", "verb", "raw"),
            word("es-000011", "mucho", "determiner", paradigm="determiner"),
            word("es-000012", "mucho", "adverb"),
        ]
        lexicon = build_lexicon({"entries": entries}, tables_of(entries))
        errors, _ = check_sentence("Hoy [[hablo]] muy cansado.", [BASE, "es.praes.ar"], lexicon, self.catalog)
        self.assertEqual(errors, [])
        errors, _ = check_sentence("[[Como]] mucho.", [BASE, "es.praes.er-ir"], lexicon, self.catalog)
        self.assertEqual(errors, [])
        self.assertEqual(
            check_sentence("[[Como]] mucho.", [BASE, "es.praes.er-ir", "es.det.mengen"], lexicon, self.catalog)[0],
            [],
            "labelling a possible unit is no error either",
        )
        # SG-34: a participle without haber stays possible evidence when the verb has a table; with
        # haber it is the perfect and certain.
        enriched = [*ENTRIES, word("es-000013", "cansar", "verb", paradigm="ar")]
        with_table = build_lexicon({"entries": enriched}, tables_of(enriched))
        errors, _ = check_sentence("Hoy [[hablo]] muy cansado.", [BASE, "es.praes.ar"], with_table, self.catalog)
        self.assertEqual(errors, [])
        errors, _ = check_sentence("[[Hablo]] y he cansado.", [BASE, "es.praes.ar"], with_table, self.catalog)
        self.assertEqual(errors, ["P11: es.perf.regular recognised at 'he cansado', but not labelled"])
        # A language name is a noun and the base form of the adjective: no certain article.
        languages = [*ENTRIES, word("es-000014", "español", "adjective", paradigm="adjective", patterns=["fem-a"])]
        languages.append(word("es-000015", "español", "noun", paradigm="noun"))
        with_language = build_lexicon({"entries": languages}, tables_of(languages))
        errors, _ = check_sentence("[[Hablo]] español.", [BASE, "es.praes.ar"], with_language, self.catalog)
        self.assertEqual(errors, [])
        # After hay comes no finite verb: duda is the noun, not a form of dudar.
        doubts = [*ENTRIES, word("es-000016", "duda", "noun", paradigm="noun"), word("es-000017", "dudar", "verb", paradigm="ar")]
        with_doubt = build_lexicon({"entries": doubts}, tables_of(doubts))
        errors, _ = check_sentence("No hay [[duda]].", [BASE, "es.neg.no", "es.verb.hay"], with_doubt, self.catalog)
        self.assertEqual(errors, [])
        # Without the raw verb and the adverb the same forms stay certain evidence.
        strict = build_lexicon({"entries": entries[:-1]}, tables_of(entries))
        errors, _ = check_sentence("[[Como]] mucho.", [BASE, "es.praes.er-ir"], strict, self.catalog)
        self.assertEqual(errors, ["P11: es.det.mengen recognised at 'mucho', but not labelled"])

    def test_imperative_with_pronoun_and_stem_change(self):
        # piensa carries es.imperativ.tu and es.praes.stamm-ie in one cell (review SG-58).
        errors, warnings = self.check("¡[[Piénsalo]] bien!", BASE, "es.imperativ.tu", "es.praes.stamm-ie", "es.imperativ.pron")
        self.assertEqual(errors, [])
        self.assertNotIn("es.imperativ.pron", " ".join(warnings))
        # Imperative and stem change are only possible here (piénsalo is no table form): no error.
        self.assertEqual(
            self.check("¡[[Piénsalo]] bien!", BASE),
            ([], ["P11: es.imperativ.pron recognised at 'Piénsalo', but not labelled"]),
        )

    def test_strictness(self):
        self.assertTrue(self.catalog.strict("es.praes.stamm-ie"))
        self.assertTrue(self.catalog.strict("es.nomen.plural"))
        self.assertFalse(self.catalog.strict("es.adj.kongruenz"))
        self.assertFalse(self.catalog.strict("es.indef.perf-kontrast"), "contrast units are hints")


class HelperTest(unittest.TestCase):
    def test_enclitics_infinitives_and_gerunds(self):
        self.assertEqual(es_unitcheck.strip_enclitics("comprármelo"), "comprar")
        self.assertEqual(es_unitcheck.strip_enclitics("diciéndolo"), "diciendo")
        self.assertEqual(es_unitcheck.strip_enclitics("dámelo"), "damelo", "imperatives are matched by the table")
        self.assertTrue(es_unitcheck.infinitive_like("levantarse"))
        self.assertFalse(es_unitcheck.infinitive_like("por"))
        self.assertTrue(es_unitcheck.gerund_like("comiendo"))

    def test_allowed_units(self):
        catalog = Catalog.of(json.loads(CATALOG_FILE.read_text(encoding="utf-8")))
        self.assertEqual(catalog.core, {"es.verb.ser", "es.praes.ar"})
        self.assertEqual(allowed_units("es.praes.ar", catalog, earlier=False), {"es.praes.ar", BASE, "es.verb.ser"})
        self.assertEqual(
            allowed_units(BASE, catalog, earlier=True),
            {BASE, "es.verb.ser", "es.praes.ar"},
            "the first unit of the progression can use the core units",
        )
        self.assertEqual(
            allowed_units("es.neg.no", catalog, earlier=True),
            {"es.neg.no", BASE, "es.nomen.genus-artikel", "es.verb.ser", "es.praes.ar"},
        )

    def test_basic_units_are_the_unit_its_prerequisites_and_the_core_units(self):
        catalog = Catalog.of(json.loads(CATALOG_FILE.read_text(encoding="utf-8")))
        self.assertEqual(
            basic_units("es.frage.wort", catalog),
            {"es.frage.wort", "es.frage.janein", BASE, "es.verb.ser", "es.praes.ar"},
        )
        without_core = Catalog.of({**json.loads(CATALOG_FILE.read_text(encoding="utf-8")), "coreUnits": []})
        self.assertEqual(basic_units("es.neg.no", without_core), {"es.neg.no", BASE})


class Sg60GapsTest(unittest.TestCase):
    """Gaps of the cross-check found while making the sentences per unit (SG-60)."""

    @classmethod
    def setUpClass(cls):
        cls.catalog = Catalog.of(json.loads(CATALOG_FILE.read_text(encoding="utf-8")))
        entries = [
            *ENTRIES,
            {"id": "es-000009", "status": "enriched", "kind": "phrase", "lemma": "hay que", "pos": "phrase"},
            {"id": "es-000010", "status": "enriched", "kind": "phrase", "lemma": "tener que", "pos": "phrase"},
        ]
        cls.lexicon = build_lexicon({"entries": entries}, tables_of(entries))

    def check(self, text: str, *labels: str) -> tuple[list[str], list[str]]:
        return check_sentence(text, [BASE, *labels], self.lexicon, self.catalog)

    def test_a_short_infinitive_after_ir_a_is_recognised(self):
        self.assertEqual(self.check("Va a [[ser]] difícil.", "es.futur.ir-a")[0], [])
        errors, _ = self.check("Va a ser difícil.")
        self.assertIn("P11: es.futur.ir-a recognised at 'Va a ser', but not labelled", errors)

    def test_no_before_hay_is_a_negation(self):
        self.assertEqual(self.check("No hay casa.", "es.neg.no", "es.verb.hay")[0], [])
        self.assertIn("P11: es.neg.no recognised at 'no hay', but not labelled", self.check("No hay casa.", "es.verb.hay")[0])

    def test_no_before_a_fixed_phrase_may_be_labelled(self):
        self.assertEqual(self.check("No hay que [[hablar]].", "es.neg.no")[0], [])
        self.assertIn("P11: es.neg.no recognised at 'no hay', but not labelled", self.check("No hay que hablar.")[0])
        self.assertEqual(self.check("No tener que [[hablar]].", "es.neg.no")[0], [])
        self.assertEqual(self.check("No tener que [[hablar]].")[0], [], "possible evidence only, never an error")

    def test_an_unrelated_phrase_does_not_excuse_a_missing_pattern(self):
        unit = "es.verb.tener-que"
        for text in ("Por favor, [[hablar]].", "Hay que."):
            item = {"unit": unit, "card": {"status": "reviewed", "examples": []}, "sentences": [labelled(text, unit)]}
            errors, _ = es_unitcheck.check_unit_item(item, self.lexicon, self.catalog)
            self.assertTrue(any("tener-que is labelled" in e for e in errors), text)

    def test_present_of_saber_and_hacer_outside_phrases(self):
        entries = [
            word("es-000011", "hacer", "verb", paradigm="er", patterns=["yo-unreg"], forms={"pres.1sg": "hago"}),
        ]
        lexicon = build_lexicon({"entries": entries}, tables_of(entries))
        for forms in ("sé sabes sabe sabemos sabéis saben", "hago haces hace hacemos hacéis hacen"):
            for index, form in enumerate(forms.split()):
                unit = "es.praes.er-ir" if index else "es.praes.yo-unreg"
                check = es_unitcheck.SentenceCheck(form, lexicon)
                check.collect()
                self.assertTrue(any(unit in evidence.units for evidence in check.evidence), form)

    def test_the_own_unit_inside_a_fixed_phrase_is_only_a_warning(self):
        sentence = labelled("Hay que [[hablar]].", "es.verb.tener-que")
        self.assertIn("P11: es.verb.tener-que is labelled, but not recognised", self.check(sentence["text"], "es.verb.tener-que")[0])
        item = {"unit": "es.verb.tener-que", "card": {"status": "reviewed", "examples": []}, "sentences": [sentence]}
        errors, warnings = es_unitcheck.check_unit_item(item, self.lexicon, self.catalog)
        self.assertFalse([e for e in errors if "tener-que is labelled" in e], errors)
        self.assertIn(
            "es.verb.tener-que sentence 0: P11: es.verb.tener-que is labelled, but not recognised"
            " (inside a fixed phrase, doc-11 G11.3) | Hay que [[hablar]].",
            warnings,
        )
        other = {"unit": "es.neg.no", "card": {"status": "reviewed", "examples": []}, "sentences": [sentence]}
        errors, _ = es_unitcheck.check_unit_item(other, self.lexicon, self.catalog)
        self.assertTrue([e for e in errors if "tener-que is labelled" in e], "only the own unit is spared")


def labelled(text: str, *units: str) -> dict:
    return {"text": text, "translation": "-", "units": [BASE, *units]}


class DocumentTest(unittest.TestCase):
    def setUp(self):
        self.catalog = json.loads(CATALOG_FILE.read_text(encoding="utf-8"))

    def check(self, grammar_file: dict, entries: list[dict] = ENTRIES) -> tuple[list[str], list[str]]:
        return check_document({"entries": entries}, grammar_file, self.catalog, tables_of(entries))

    ENTRIES_WITH_UNLABELLED_FORM = [
        {**ENTRIES[0], "examples": [{"text": "Yo [[hablo]].", "translation": "-", "units": [BASE]}]},
        *ENTRIES[1:],
    ]
    LABEL_ERROR = "es-000001 example 0: P11: es.praes.ar recognised at 'hablo', but not labelled | Yo [[hablo]]."
    RULE_VIOLATIONS = [
        "es.neg.no card example 1: needs ['es.nomen.genus-artikel'], beyond the unit, core and prerequisite"
        " units (doc-11 G10.3) | No [[es]] la casa.",
        "es.neg.no sentence 0: needs ['es.pron.usted'], beyond earlier, core and prerequisite units"
        " (doc-11 G10.3) | No [[hablo]] con usted.",
        "es.neg.no: 4 sentence(s) need only the unit, its prerequisites and the core units, at least 5 must"
        " (doc-11 G10.3)",
    ]

    @staticmethod
    def violating_grammar_file(card_status: str) -> dict:
        basic = labelled("No [[hablo]].", "es.neg.no", "es.praes.ar")
        earlier = labelled("No [[es]] la casa.", "es.neg.no", "es.verb.ser", "es.nomen.genus-artikel")
        beyond = labelled("No [[hablo]] con usted.", "es.neg.no", "es.praes.ar", "es.pron.usted")
        return {
            "units": [
                {
                    "unit": "es.neg.no",
                    "card": {"status": card_status, "examples": [basic, earlier]},
                    "sentences": [beyond, earlier, *[basic] * 4],
                }
            ]
        }

    def test_messages_name_the_place_and_units_beyond_the_rule_are_errors_for_a_reviewed_card(self):
        errors, warnings = self.check(self.violating_grammar_file("reviewed"), self.ENTRIES_WITH_UNLABELLED_FORM)

        self.assertEqual(errors, [self.LABEL_ERROR, *self.RULE_VIOLATIONS])
        self.assertEqual(warnings, [])

    def test_units_beyond_the_rule_are_only_warnings_for_a_draft_card(self):
        errors, warnings = self.check(self.violating_grammar_file("draft"), self.ENTRIES_WITH_UNLABELLED_FORM)

        self.assertEqual(errors, [self.LABEL_ERROR], "label errors (G12) stay errors, also next to draft units")
        self.assertEqual(warnings, self.RULE_VIOLATIONS)

    def test_label_errors_of_draft_sentences_stay_errors(self):
        unlabelled = {"text": "Yo [[hablo]].", "translation": "-", "units": [BASE, "es.neg.no"]}
        card = {"status": "draft", "examples": []}
        grammar_file = {"units": [{"unit": "es.neg.no", "card": card, "sentences": [unlabelled]}]}

        errors, _ = self.check(grammar_file)

        self.assertIn(
            "es.neg.no sentence 0: P11: es.praes.ar recognised at 'hablo', but not labelled | Yo [[hablo]].", errors
        )

    def test_the_first_unit_is_satisfiable_with_the_core_units(self):
        sentences = [
            labelled("Hablo con Ana.", "es.praes.ar"),
            labelled("Ana habla bien.", "es.praes.ar"),
            labelled("Soy Ana.", "es.verb.ser"),
            labelled("Ana es de Madrid.", "es.verb.ser"),
            labelled("Por favor, hablo con Ana.", "es.praes.ar"),
        ]
        card = {"status": "reviewed", "examples": sentences[:2]}
        grammar_file = {"units": [{"unit": BASE, "card": card, "sentences": sentences}]}

        errors, _ = self.check(grammar_file)

        self.assertEqual(errors, [])


if __name__ == "__main__":
    unittest.main()
