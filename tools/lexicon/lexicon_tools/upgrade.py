"""Lifts a lexicon file of format version 1 to version 2 once (doc-7 F10 point 5).

Version 2 only adds fields: `units` on example sentences and `inflection` on entries. Their
contents come from a later enrichment (SG-59, doc-11 G16.1), so lifting changes nothing but
`formatVersion`. IDs and all other fields stay as they are. The report says what the build tool
still misses for languages with a grammar catalog.
"""

from __future__ import annotations

from dataclasses import dataclass, field

from lexicon_tools import grammar, validate
from lexicon_tools.model import BuildError


@dataclass
class Report:
    """What a lifted file still lacks before the build tool takes it."""

    examples_without_units: int = 0
    entries_without_inflection: int = 0
    warnings: list[str] = field(default_factory=list)

    def lines(self, has_catalog: bool) -> list[str]:
        if not has_catalog:
            return ["no grammar catalog for this language: units and inflection are not needed", *self.warnings]
        return [
            f"enriched example sentences without units: {self.examples_without_units}",
            f"enriched verbs, nouns and adjectives without inflection: {self.entries_without_inflection}",
            "the build tool refuses these until the follow-up enrichment adds them (SG-59)",
            *self.warnings,
        ]


def upgrade(document: dict) -> tuple[dict, Report]:
    """Return the document in format version 2 and a report. Raises BuildError if it is not a
    valid file of version 1."""
    version = document.get("formatVersion") if isinstance(document, dict) else None
    if version == 2:
        raise BuildError("the file has format version 2 already")
    if version != 1:
        raise BuildError(f"expected format version 1, found {version!r}")
    errors, warnings = validate.check(document)
    if errors:
        raise BuildError("not a valid file of version 1:\n  " + "\n  ".join(errors[:20]))
    lifted = {"formatVersion": 2, **{key: value for key, value in document.items() if key != "formatVersion"}}
    errors, _ = validate.check(lifted)
    if errors:  # cannot happen while version 2 only adds optional fields
        raise BuildError("lifted file is not valid in version 2:\n  " + "\n  ".join(errors[:20]))
    report = Report(warnings=warnings)
    for entry in lifted["entries"]:
        if entry["status"] != "enriched":
            continue
        report.examples_without_units += sum("units" not in example for example in entry["examples"])
        if entry.get("pos") in grammar.INFLECTION_REQUIRED_POS and "inflection" not in entry:
            report.entries_without_inflection += 1
    return lifted, report
