"""How the labelled example sentences spread over the grammar units (doc-11 G5, SG-59).

A sentence is usable once every unit of its label is unlocked (doc-11 G11.2). With the catalog in
the order of the progression this gives the share of usable sentences after the first n units and
the number of sentences that need each unit. Only sentences of enriched entries with `units` count.
"""

from __future__ import annotations

from dataclasses import dataclass

# Points of the progression reported in doc-11 G5: every five units, the end of A1 and the end.
STEPS = (5, 10, 15, 20, 25, 31, 33, 40, 50)


@dataclass
class Coverage:
    sentences: int
    per_unit: dict[str, int]
    usable: dict[int, int]
    mean_units: float
    fewest_units: int
    most_units: int

    def lines(self) -> list[str]:
        if not self.sentences:
            return ["Coverage: no labelled sentences"]
        share = {n: round(100 * count / self.sentences) for n, count in self.usable.items()}
        result = [
            f"Coverage of {self.sentences} labelled sentences (doc-11 G5):",
            f"  units per sentence: mean {self.mean_units:.1f}, {self.fewest_units} to {self.most_units}",
            f"  units used: {sum(1 for c in self.per_unit.values() if c)} of {len(self.per_unit)}",
            "  usable after the first n units of the progression: "
            + ", ".join(f"{n}: {self.usable[n]} ({share[n]} %)" for n in self.usable),
            "  sentences per unit, by count:",
        ]
        ranked = sorted(self.per_unit.items(), key=lambda item: (-item[1], item[0]))
        result += [f"    {unit}: {count} ({round(100 * count / self.sentences)} %)" for unit, count in ranked]
        return result


def coverage(document: dict, catalog: dict, steps: tuple[int, ...] = STEPS) -> Coverage:
    positions = {u["id"]: u["position"] for u in catalog["units"] if u["status"] == "active"}
    labels = [
        example["units"]
        for entry in document["entries"]
        if entry["status"] == "enriched"
        for example in entry.get("examples", [])
        if "units" in example
    ]
    per_unit = dict.fromkeys(sorted(positions, key=positions.get), 0)
    for units in labels:
        for unit in set(units):
            if unit in per_unit:
                per_unit[unit] += 1
    needed = [max((positions.get(u, len(positions) + 1) for u in units), default=0) for units in labels]
    usable = {n: sum(1 for position in needed if position <= n) for n in steps if n <= len(positions)}
    sizes = [len(set(units)) for units in labels]
    return Coverage(
        sentences=len(labels),
        per_unit=per_unit,
        usable=usable,
        mean_units=sum(sizes) / len(sizes) if sizes else 0.0,
        fewest_units=min(sizes, default=0),
        most_units=max(sizes, default=0),
    )
