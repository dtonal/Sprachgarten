"""Tests for the Spanish form tables and rule P12 (SG-58, doc-11 G15.2).

Expected forms are standard Spanish conjugation and spelling (RAE), written down for these tests.
"""

from __future__ import annotations

import unittest

from lexicon_tools import es_forms
from lexicon_tools.es_forms import BUILTIN_VERBS, generate, plural


def table(lemma: str, pos: str = "verb", **inflection) -> es_forms.Table:
    return generate({"lemma": lemma, "pos": pos, "inflection": inflection})


def forms(lemma: str, pos: str = "verb", **inflection) -> dict[str, str]:
    result = table(lemma, pos, **inflection)
    assert not result.errors, result.errors
    return {cell: c.form for cell, c in result.cells.items()}


def units(lemma: str, pos: str = "verb", **inflection) -> dict[str, list[str]]:
    return {cell: c.units for cell, c in table(lemma, pos, **inflection).cells.items()}


def persons(area: str, *values: str) -> dict[str, str]:
    return {f"{area}.{p}": v for p, v in zip(es_forms.PERSONS, values, strict=True)}


class RegularVerbTest(unittest.TestCase):
    def test_ar_verb_has_every_cell_a_unit_needs(self):
        result = forms("hablar", paradigm="ar")
        expected = {
            **persons("pres", "hablo", "hablas", "habla", "hablamos", "habláis", "hablan"),
            **persons("indef", "hablé", "hablaste", "habló", "hablamos", "hablasteis", "hablaron"),
            **persons("impf", "hablaba", "hablabas", "hablaba", "hablábamos", "hablabais", "hablaban"),
            **persons("perf", "he hablado", "has hablado", "ha hablado", "hemos hablado", "habéis hablado", "han hablado"),
            "part": "hablado",
            "ger": "hablando",
            "imp.2sg": "habla",
            "imp.2pl": "hablad",
            "imp.3sg": "hable",
            "imp.3pl": "hablen",
        }
        self.assertEqual(result, expected)

    def test_er_and_ir_verbs(self):
        comer = forms("comer", paradigm="er")
        self.assertEqual(comer["pres.2pl"], "coméis")
        self.assertEqual(comer["indef.3sg"], "comió")
        self.assertEqual(comer["impf.1pl"], "comíamos")
        self.assertEqual(comer["imp.3sg"], "coma")
        vivir = forms("vivir", paradigm="ir")
        self.assertEqual(vivir["pres.1pl"], "vivimos")
        self.assertEqual(vivir["pres.2pl"], "vivís")
        self.assertEqual(vivir["imp.2pl"], "vivid")

    def test_spelling_rules_are_regular(self):
        self.assertEqual(forms("buscar", paradigm="ar")["indef.1sg"], "busqué")
        self.assertEqual(forms("buscar", paradigm="ar")["imp.3sg"], "busque")
        self.assertEqual(forms("llegar", paradigm="ar")["indef.1sg"], "llegué")
        self.assertEqual(forms("averiguar", paradigm="ar")["indef.1sg"], "averigüé")
        self.assertEqual(forms("cruzar", paradigm="ar")["indef.1sg"], "crucé")
        self.assertEqual(forms("coger", paradigm="er")["pres.1sg"], "cojo")
        self.assertEqual(forms("coger", paradigm="er")["imp.3sg"], "coja")
        self.assertEqual(forms("vencer", paradigm="er")["pres.1sg"], "venzo")
        leer = forms("leer", paradigm="er")
        self.assertEqual(
            [leer[c] for c in ("indef.2sg", "indef.3sg", "indef.3pl", "part", "ger")],
            ["leíste", "leyó", "leyeron", "leído", "leyendo"],
        )
        construir = forms("construir", paradigm="ir")
        self.assertEqual(
            [construir[c] for c in ("pres.1sg", "pres.1pl", "indef.2sg", "indef.3sg", "part", "imp.3sg")],
            ["construyo", "construimos", "construiste", "construyó", "construido", "construya"],
        )
        self.assertEqual(forms("actuar", paradigm="ar")["pres.1pl"], "actuamos")
        self.assertEqual(forms("gruñir", paradigm="ir")["indef.3sg"], "gruñó")

    def test_monosyllables_lose_the_accent(self):
        ver = forms("ver", paradigm="er", patterns=["yo-unreg", "impf-unreg", "part-unreg"],
                    forms={"pres.1sg": "veo", "part": "visto", **persons("impf", "veía", "veías", "veía", "veíamos", "veíais", "veían")})
        self.assertEqual([ver["indef.1sg"], ver["indef.3sg"], ver["pres.2pl"]], ["vi", "vio", "veis"])

    def test_regular_cells_have_the_units_of_the_catalog(self):
        result = units("hablar", paradigm="ar")
        self.assertEqual(result["pres.1sg"], ["es.praes.ar"])
        self.assertEqual(result["indef.1sg"], ["es.indef.regular"])
        self.assertEqual(result["impf.1sg"], ["es.impf"])
        self.assertEqual(result["perf.1sg"], ["es.perf.regular"])
        self.assertEqual(result["part"], ["es.perf.regular"])
        self.assertEqual(result["ger"], ["es.verb.estar-gerundio"])
        self.assertEqual(result["imp.2pl"], ["es.imperativ.tu"])
        self.assertEqual(result["imp.3pl"], ["es.imperativ.usted"])
        self.assertEqual(units("vivir", paradigm="ir")["pres.1sg"], ["es.praes.er-ir"])


class IrregularVerbTest(unittest.TestCase):
    def test_tener_as_in_doc_11_g15(self):
        result = table("tener", **BUILTIN_VERBS["tener"])
        self.assertEqual(result.errors, [])
        cells = {cell: (c.form, c.units) for cell, c in result.cells.items()}
        self.assertEqual(cells["pres.1sg"], ("tengo", ["es.praes.yo-unreg"]))
        self.assertEqual(cells["pres.2sg"], ("tienes", ["es.praes.stamm-ie"]))
        self.assertEqual(cells["pres.1pl"], ("tenemos", ["es.praes.er-ir"]))
        self.assertEqual(cells["indef.3sg"], ("tuvo", ["es.indef.unreg"]))
        self.assertEqual(cells["imp.2sg"], ("ten", ["es.imperativ.tu"]))
        self.assertEqual(cells["imp.3sg"], ("tenga", ["es.imperativ.usted"]))

    def test_stem_changes(self):
        pensar = forms("pensar", paradigm="ar", patterns=["stamm-ie"])
        self.assertEqual([pensar["pres.1sg"], pensar["pres.1pl"], pensar["imp.2sg"], pensar["imp.3sg"]],
                         ["pienso", "pensamos", "piensa", "piense"])
        self.assertEqual(units("pensar", paradigm="ar", patterns=["stamm-ie"])["imp.2sg"],
                         ["es.imperativ.tu", "es.praes.stamm-ie"])
        dormir = forms("dormir", paradigm="ir", patterns=["stamm-ue"])
        self.assertEqual([dormir["pres.3sg"], dormir["indef.3sg"], dormir["indef.3pl"], dormir["ger"]],
                         ["duerme", "durmió", "durmieron", "durmiendo"])
        self.assertEqual(units("dormir", paradigm="ir", patterns=["stamm-ue"])["indef.3sg"], ["es.indef.unreg"])
        pedir = forms("pedir", paradigm="ir", patterns=["stamm-i"])
        self.assertEqual([pedir["pres.1sg"], pedir["indef.3sg"], pedir["imp.3pl"]], ["pido", "pidió", "pidan"])
        self.assertEqual(forms("jugar", paradigm="ar", patterns=["stamm-ue"])["pres.1sg"], "juego")
        self.assertEqual(forms("jugar", paradigm="ar", patterns=["stamm-ue"])["imp.3sg"], "juegue")
        self.assertEqual(forms("empezar", paradigm="ar", patterns=["stamm-ie"])["imp.3sg"], "empiece")
        seguir = forms("seguir", paradigm="ir", patterns=["stamm-i"])
        self.assertEqual([seguir["pres.1sg"], seguir["pres.2sg"], seguir["imp.3sg"]], ["sigo", "sigues", "siga"])
        self.assertEqual(forms("elegir", paradigm="ir", patterns=["stamm-i"])["pres.1sg"], "elijo")
        self.assertEqual(forms("enviar", paradigm="ar", patterns=["akzent-iu"])["pres.1sg"], "envío")
        self.assertEqual(units("enviar", paradigm="ar", patterns=["akzent-iu"])["pres.1sg"], ["es.praes.ar"])

    def test_strong_indefinido_from_the_yo_form(self):
        hacer = forms("hacer", paradigm="er", patterns=["yo-unreg", "indef-unreg", "part-unreg", "imp-unreg"],
                      forms={"pres.1sg": "hago", "indef.1sg": "hice", "part": "hecho", "imp.2sg": "haz"})
        self.assertEqual(
            [hacer[c] for c in ("indef.2sg", "indef.3sg", "indef.3pl", "perf.1sg", "imp.3sg")],
            ["hiciste", "hizo", "hicieron", "he hecho", "haga"],
        )
        decir = forms("decir", paradigm="ir", patterns=["stamm-i", "yo-unreg", "indef-unreg"],
                      forms={"pres.1sg": "digo", "indef.1sg": "dije"})
        self.assertEqual([decir["pres.2sg"], decir["indef.3pl"]], ["dices", "dijeron"])
        self.assertEqual(units("hacer", paradigm="er", patterns=["part-unreg"], forms={"part": "hecho"})["perf.2sg"],
                         ["es.perf.partizip-unreg"])

    def test_built_in_verbs(self):
        expected = {
            "ser": ("soy", "fue", "era", "sido", "sé"),
            "estar": ("estoy", "estuvo", "estaba", "estado", "está"),
            "ir": ("voy", "fue", "iba", "ido", "ve"),
            "poder": ("puedo", "pudo", "podía", "podido", "puede"),
            "querer": ("quiero", "quiso", "quería", "querido", "quiere"),
            "saber": ("sé", "supo", "sabía", "sabido", "sabe"),
        }
        for lemma, values in expected.items():
            with self.subTest(lemma=lemma):
                result = forms(lemma, **BUILTIN_VERBS[lemma])
                self.assertEqual(tuple(result[c] for c in ("pres.1sg", "indef.3sg", "impf.1sg", "part", "imp.2sg")), values)
        self.assertEqual(units("ser", **BUILTIN_VERBS["ser"])["pres.3sg"], ["es.verb.ser"])
        self.assertEqual(units("ir", **BUILTIN_VERBS["ir"])["pres.1pl"], ["es.verb.ir"])
        self.assertEqual(units("estar", **BUILTIN_VERBS["estar"])["pres.1sg"], ["es.verb.estar"])

    def test_reflexive_verbs_carry_the_pronoun_and_have_no_imperative(self):
        result = table("despertarse", paradigm="ar", patterns=["stamm-ie"])
        cells = {cell: (c.form, c.units) for cell, c in result.cells.items()}
        self.assertEqual(cells["pres.1sg"], ("me despierto", ["es.praes.stamm-ie", "es.verb.reflexiv"]))
        self.assertEqual(cells["perf.3pl"], ("se han despertado", ["es.perf.regular", "es.verb.reflexiv"]))
        self.assertEqual(cells["ger"], ("despertando", ["es.verb.estar-gerundio"]))
        self.assertFalse(any(cell.startswith("imp.") for cell in cells))


class NounAndAdjectiveTest(unittest.TestCase):
    def test_plural_rules(self):
        cases = {
            "casa": "casas", "café": "cafés", "ciudad": "ciudades", "canción": "canciones", "joven": "jóvenes",
            "examen": "exámenes", "luz": "luces", "lápiz": "lápices", "lunes": "lunes", "crisis": "crisis",
            "autobús": "autobuses", "mes": "meses", "país": "países", "jardín": "jardines", "rey": "reyes",
            "árbol": "árboles", "tren": "trenes", "fin de semana": "fines de semana",
        }
        for singular, expected in cases.items():
            with self.subTest(singular=singular):
                self.assertEqual(plural(singular), expected)

    def test_noun_cells_and_units(self):
        self.assertEqual(
            {cell: (c.form, c.units) for cell, c in table("casa", "noun", paradigm="noun").cells.items()},
            {"sg": ("casa", ["es.nomen.genus-artikel"]), "pl": ("casas", ["es.nomen.plural"])},
        )
        self.assertEqual(forms("gafas", "noun", paradigm="noun", patterns=["nur-plural"]), {"pl": "gafas"})
        self.assertEqual(forms("salud", "noun", paradigm="noun", patterns=["ohne-plural"]), {"sg": "salud"})
        self.assertEqual(
            forms("régimen", "noun", paradigm="noun", patterns=["plural-unreg"], forms={"pl": "regímenes"})["pl"],
            "regímenes",
        )

    def test_adjectives(self):
        self.assertEqual(forms("rojo", "adjective", paradigm="adjective"),
                         {"m.sg": "rojo", "f.sg": "roja", "m.pl": "rojos", "f.pl": "rojas"})
        self.assertEqual(forms("fácil", "adjective", paradigm="adjective"),
                         {"m.sg": "fácil", "f.sg": "fácil", "m.pl": "fáciles", "f.pl": "fáciles"})
        self.assertEqual(forms("alemán", "adjective", paradigm="adjective", patterns=["fem-a"]),
                         {"m.sg": "alemán", "f.sg": "alemana", "m.pl": "alemanes", "f.pl": "alemanas"})
        self.assertEqual(forms("gratis", "adjective", paradigm="adjective")["m.pl"], "gratis")
        self.assertEqual(table("rojo", "adjective", paradigm="adjective").cells["f.pl"].units, ["es.adj.kongruenz"])

    def test_determiners_practised_by_a_unit(self):
        este = table("este", "determiner", paradigm="determiner", patterns=["adj-unreg"],
                     forms={"f.sg": "esta", "m.pl": "estos", "f.pl": "estas"})
        self.assertEqual(este.errors, [])
        self.assertEqual({c: x.form for c, x in este.cells.items()},
                         {"m.sg": "este", "f.sg": "esta", "m.pl": "estos", "f.pl": "estas"})
        self.assertEqual(este.cells["m.sg"].units, ["es.det.demonstrativ"])
        self.assertEqual(forms("mi", "determiner", paradigm="determiner")["m.pl"], "mis")
        self.assertEqual(
            table("este", "determiner", paradigm="determiner", patterns=["adj-unreg"], forms={"f.sg": "esta"}).errors,
            ["P12: adj-unreg needs every form besides m.sg, missing ['m.pl', 'f.pl']"],
        )
        self.assertIn("no unit practises", table("cada", "determiner", paradigm="determiner").errors[0])


class P12Test(unittest.TestCase):
    def errors(self, lemma: str, pos: str = "verb", **inflection) -> list[str]:
        return table(lemma, pos, **inflection).errors

    def test_a_form_must_be_explained_by_a_pattern(self):
        self.assertEqual(
            self.errors("tener", paradigm="er", forms={"pres.1sg": "tengo"}),
            ["P12: the form pres.1sg 'tengo' is not explained by a pattern"],
        )
        self.assertIn(
            "P12: the form part 'hecho' is not explained by a pattern",
            self.errors("hacer", paradigm="er", patterns=["yo-unreg"], forms={"pres.1sg": "hago", "part": "hecho"}),
        )

    def test_every_pattern_must_show_in_a_form(self):
        self.assertEqual(
            self.errors("hablar", paradigm="ar", patterns=["yo-unreg"]),
            ["P12: pattern yo-unreg does not show in any form, forms needs one of ['pres.1sg']"],
        )
        self.assertEqual(
            self.errors("hablar", paradigm="ar", patterns=["stamm-ie"]),
            ["P12: pattern stamm-ie does not show, the stem 'habl' has no vowel to change"],
        )
        self.assertIn("P12: fem-a does not apply to 'rojo'", self.errors("rojo", "adjective", paradigm="adjective", patterns=["fem-a"]))
        self.assertIn(
            "P12: unveraenderlich does not change any form of 'gratis'",
            self.errors("gratis", "adjective", paradigm="adjective", patterns=["unveraenderlich"]),
        )

    def test_unknown_patterns_cells_and_paradigms(self):
        self.assertEqual(self.errors("hablar", paradigm="ar", patterns=["ser-unreg"]),
                         ["P12: unknown pattern 'ser-unreg' for paradigm ar"])
        self.assertEqual(self.errors("hablar", paradigm="ar", patterns=["stamm-i"]),
                         ["P12: unknown pattern 'stamm-i' for paradigm ar"])
        self.assertIn("P12: forms gives perf.1sg, which is not a cell of paradigm ar here",
                      self.errors("hablar", paradigm="ar", patterns=["praes-unreg"], forms={"perf.1sg": "he hablado"}))
        self.assertIn("P12: forms gives imp.2sg, which is not a cell of paradigm ar here",
                      self.errors("ducharse", paradigm="ar", patterns=["imp-unreg"], forms={"imp.2sg": "dúchate"}))
        self.assertEqual(self.errors("hablar", paradigm="er"), ["paradigm er does not match the verb 'hablar'"])
        self.assertEqual(self.errors("casa", "noun", paradigm="ar"),
                         ["paradigm 'ar' does not fit noun, expected one of ['noun']"])
        self.assertEqual(self.errors("yo", "pronoun", paradigm="pronoun"), ["no form rules for part of speech pronoun"])

    def test_forms_are_single_words(self):
        self.assertIn("P12: form pres.1sg 'me ducho' must be one word, without pronoun or auxiliary",
                      self.errors("ducharse", paradigm="ar", patterns=["yo-unreg"], forms={"pres.1sg": "me ducho"}))

    def test_imperative_of_usted_needs_a_yo_form_on_o(self):
        self.assertIn(
            "P12: imp.3sg and imp.3pl cannot be derived from 'doy': give them in forms (imp-unreg)",
            self.errors("dar", paradigm="ar", patterns=["yo-unreg"], forms={"pres.1sg": "doy"}),
        )

    def test_a_form_equal_to_the_rule_is_only_a_warning(self):
        result = table("tener", paradigm="er", patterns=["stamm-ie"], forms={"pres.2sg": "tienes"})
        self.assertEqual(result.errors, [])
        self.assertEqual(result.warnings, ["form pres.2sg 'tienes' equals the rule, not needed in forms"])


class DerivedInflectionTest(unittest.TestCase):
    def test_raw_entries_get_a_paradigm_from_the_lemma(self):
        self.assertEqual(es_forms.derived_inflection({"lemma": "vivir", "pos": "verb"}), {"paradigm": "ir"})
        self.assertEqual(es_forms.derived_inflection({"lemma": "levantarse", "pos": "verb"}), {"paradigm": "ar"})
        self.assertEqual(es_forms.derived_inflection({"lemma": "mesa", "pos": "noun"}), {"paradigm": "noun"})
        self.assertIsNone(es_forms.derived_inflection({"lemma": "en", "pos": "preposition"}))
        self.assertIsNone(es_forms.derived_inflection({"lemma": "xyz", "pos": "verb"}))


if __name__ == "__main__":
    unittest.main()
