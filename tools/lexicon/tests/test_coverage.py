"""Tests for the coverage of the labelled sentences along the progression (SG-59), run with:

    python -m unittest discover -s tools/lexicon
"""

from __future__ import annotations

import unittest

from lexicon_tools import coverage

CATALOG = {
    "units": [
        {"id": "es.satz.aussage", "status": "active", "position": 1},
        {"id": "es.nomen.genus-artikel", "status": "active", "position": 2},
        {"id": "es.verb.ser", "status": "active", "position": 3},
        {"id": "es.alt", "status": "deprecated"},
        {"id": "es.praes.ar", "status": "active", "position": 4},
    ]
}


def entry(status: str, *labels: list[str]) -> dict:
    examples = [{"text": "x", "translation": "y", "units": units} for units in labels]
    return {"status": status, "examples": examples}


class CoverageTest(unittest.TestCase):
    def test_counts_and_usable_sentences(self):
        document = {
            "entries": [
                entry("enriched", ["es.satz.aussage"], ["es.satz.aussage", "es.praes.ar", "es.nomen.genus-artikel"]),
                entry("enriched", ["es.satz.aussage", "es.verb.ser", "es.verb.ser"]),
                entry("raw", ["es.satz.aussage"]),
                {"status": "enriched", "examples": [{"text": "ohne", "translation": "units"}]},
            ]
        }
        result = coverage.coverage(document, CATALOG, steps=(1, 3, 4, 10))
        self.assertEqual(result.sentences, 3)
        self.assertEqual(
            result.per_unit, {"es.satz.aussage": 3, "es.nomen.genus-artikel": 1, "es.verb.ser": 1, "es.praes.ar": 1}
        )
        self.assertEqual(result.usable, {1: 1, 3: 2, 4: 3}, "steps beyond the catalog are left out")
        self.assertEqual((result.fewest_units, result.most_units), (1, 3))
        self.assertAlmostEqual(result.mean_units, 2.0)
        lines = result.lines()
        self.assertIn("  usable after the first n units of the progression: 1: 1 (33 %), 3: 2 (67 %), 4: 3 (100 %)", lines)
        self.assertEqual(lines[-4], "    es.satz.aussage: 3 (100 %)")

    def test_unknown_unit_never_usable(self):
        document = {"entries": [entry("enriched", ["es.satz.aussage", "es.unbekannt"])]}
        self.assertEqual(coverage.coverage(document, CATALOG, steps=(4,)).usable, {4: 0})

    def test_no_sentences(self):
        self.assertEqual(coverage.coverage({"entries": []}, CATALOG).lines(), ["Coverage: no labelled sentences"])


if __name__ == "__main__":
    unittest.main()
