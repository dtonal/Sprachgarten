"""Make intro cards and sentences per unit over the Message Batches API (SG-60, doc-11 G10.3).

Usage:
    python tools/lexicon/units_batch.py prepare --data-dir <folder> --language es [--units <id> ...]
    python tools/lexicon/units_batch.py submit  --data-dir <folder> --language es --kind make [--dry-run]
    python tools/lexicon/units_batch.py collect --data-dir <folder> --language es
    python tools/lexicon/units_batch.py submit  --data-dir <folder> --language es --kind review [--dry-run]
    python tools/lexicon/units_batch.py collect --data-dir <folder> --language es
    python tools/lexicon/units_batch.py check   --data-dir <folder> --language es
    python tools/lexicon/units_batch.py merge   --data-dir <folder> --language es
    python tools/lexicon/units_batch.py status  --data-dir <folder> --language es

One request per unit. The work files lie in <folder>/units/<language>/, the result goes into the
grammar file <folder>/grammar/<language>.json with every card as draft; only the developer sets
reviewed there (doc-11 G10.3 point 6). `--units` limits a command to some units, `--redo` makes
units again that were made before.

The folder may also be given in the environment variable SPRACHGARTEN_LEXICON_DIR.
`submit` and `collect` call the API with ANTHROPIC_API_KEY. Only the developer runs them, in
a terminal outside Claude Code with the key set for that terminal session only (CLAUDE.md,
section "Secrets"). All other commands, and `submit --dry-run`, work offline without a key.
See tools/lexicon/README.md, section "Karten und Sätze je Einheit".
"""

from __future__ import annotations

import argparse
import datetime
import json
import os
import sys
from collections import Counter
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

from lexicon_tools import batch, grammar, unitmake, validate  # noqa: E402

CATALOG_DIR = batch.CATALOG_DIR


def _load(path: Path) -> dict:
    return json.loads(path.read_text(encoding="utf-8"))


def _write(path: Path, value: object) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


class Work:
    """Files of the unit making of one language in the private lexicon folder."""

    def __init__(self, data_dir: Path, language: str):
        self.language = language
        self.lexicon = data_dir / "lexicon" / f"{language}.json"
        self.grammar_file = data_dir / "grammar" / f"{language}.json"
        self.work = data_dir / "units" / language
        self.batches_file = self.work / "batches.json"
        self._context: unitmake.Context | None = None

    def context(self) -> unitmake.Context:
        if self._context is None:
            catalog = _load(CATALOG_DIR / f"{self.language}.catalog.json")
            self._context = unitmake.Context.load(self.language, catalog, _load(self.lexicon))
        return self._context

    def file(self, unit_id: str, part: str) -> Path:
        return self.work / f"{unit_id}.{part}"

    def batches(self) -> list[dict]:
        return _load_list(self.batches_file)

    def save_batches(self, batches: list[dict]) -> None:
        _write(self.batches_file, batches)

    def pending(self, kind: str) -> set[str]:
        return {u for b in self.batches() if not b["collected"] and b["kind"] == kind for u in b["units"].values()}

    def grammar(self) -> dict | None:
        return _load(self.grammar_file) if self.grammar_file.is_file() else None

    def state(self, unit_id: str, grammar_file: dict | None) -> str:
        if not self.file(unit_id, "input.json").is_file():
            return "new"
        if unit_id in self.pending("make"):
            return "making"
        if not self.file(unit_id, "output.json").is_file():
            return "open"
        if unit_id in self.pending("review"):
            return "reviewing"
        reviewed = self.file(unit_id, "review.json").is_file()
        output = _load(self.file(unit_id, "output.json"))
        in_file = {item["unit"]: item for item in (grammar_file or {}).get("units", [])}.get(unit_id)
        if in_file is not None and unitmake.same_content(in_file, output):
            return "merged"
        return "reviewed" if reviewed else "made"


def _load_list(path: Path) -> list[dict]:
    return json.loads(path.read_text(encoding="utf-8")) if path.is_file() else []


def _units(work: Work, args) -> list[str]:
    context = work.context()
    ordered = sorted(context.units, key=lambda u: context.units[u]["position"])
    if not args.units:
        return ordered
    unknown = [u for u in args.units if u not in context.units]
    if unknown:
        raise SystemExit(f"error: not an active unit of the catalog: {unknown}")
    return [u for u in ordered if u in args.units]


def cmd_prepare(work: Work, args) -> int:
    context = work.context()
    written = []
    for unit_id in _units(work, args):
        target = work.file(unit_id, "input.json")
        if target.is_file() and not args.redo:
            continue
        _write(target, context.build_input(unit_id))
        written.append(unit_id)
    print(f"prepared {len(written)} units" + (f": {written}" if len(written) <= 10 else ""))
    return 0


def _selected(work: Work, args) -> list[str]:
    grammar_file = work.grammar()
    wanted = {"make": {"open"} | ({"made", "reviewed", "merged"} if args.redo else set()), "review": {"made"}}
    if args.redo and args.kind == "review":
        wanted["review"] |= {"reviewed", "merged"}
    numbers = [u for u in _units(work, args) if work.state(u, grammar_file) in wanted[args.kind]]
    return numbers[: args.limit] if args.limit else numbers


def cmd_submit(work: Work, args, client=None) -> int:
    units = _selected(work, args)
    if not units:
        print(f"no units to {args.kind}")
        return 0
    context = work.context()
    use = batch.setting("units", args.kind, args.model, args.effort)
    requests = []
    for unit_id in units:
        unit_input = _load(work.file(unit_id, "input.json"))
        output = _load(work.file(unit_id, "output.json")) if args.kind == "review" else None
        requests.append(unitmake.build_request(context, args.kind, unit_input, output, use))
    if args.dry_run:
        target = work.work / f"dry-run-{args.kind}.json"
        _write(target, requests)
        print(f"dry run: {len(requests)} requests for {len(units)} units written to {target}, nothing sent")
        return 0
    client = client or _client()
    created = client.messages.batches.create(requests=requests)
    batches = work.batches()
    batches.append(
        {
            "id": created.id,
            "kind": args.kind,
            "model": use.model,
            "effort": use.effort,
            "units": {request["custom_id"]: unit_id for request, unit_id in zip(requests, units)},
            "created": datetime.datetime.now(datetime.timezone.utc).isoformat(timespec="seconds"),
            "collected": False,
        }
    )
    work.save_batches(batches)
    print(f"submitted batch {created.id}: {args.kind} with {use.model} {use.effort} for {len(units)} units")
    return 0


def _client():
    import anthropic  # third-party, see requirements.txt

    return anthropic.Anthropic()


def _text(message) -> str:
    return "".join(block.text for block in message.content if getattr(block, "type", None) == "text")


def _write_check(work: Work, unit_id: str, item: dict) -> tuple[list[str], list[str]]:
    return _write_report(work, unit_id, *unitmake.check_item(item, work.context(), unit_id))


def _write_report(work: Work, unit_id: str, errors: list[str], warnings: list[str]) -> tuple[list[str], list[str]]:
    lines = [f"errors ({len(errors)}):", *[f"  {e}" for e in errors], f"warnings ({len(warnings)}):"]
    lines += [f"  {w}" for w in warnings]
    work.file(unit_id, "check.txt").write_text("\n".join(lines) + "\n", encoding="utf-8")
    return errors, warnings


def _handle_make(work: Work, unit_id: str, text: str, model: str) -> list[str]:
    work.file(unit_id, "make.response.md").write_text(text, encoding="utf-8")
    answer, notes = batch.extract_answer(text)
    item = unitmake.read_item(answer, unit_id)
    schema = validate.schema_errors(
        {"formatVersion": 1, "language": work.language, "units": [item]}, validate.GRAMMAR_SCHEMA
    )
    if schema:
        return schema[:5]
    _write(work.file(unit_id, "output.json"), item)
    work.file(unit_id, "review.json").unlink(missing_ok=True)
    header = f"# {unit_id} ({model}, Batch-API)\n\n"
    work.file(unit_id, "notes.md").write_text(header + (notes or "Keine Besonderheiten.") + "\n", encoding="utf-8")
    errors, warnings = _write_check(work, unit_id, item)
    print(f"  {unit_id}: made, {len(errors)} errors, {len(warnings)} warnings ({unit_id}.check.txt)")
    return []


def _handle_review(work: Work, unit_id: str, text: str, model: str) -> list[str]:
    work.file(unit_id, "review.response.md").write_text(text, encoding="utf-8")
    answer, summary = batch.extract_answer(text)
    item = _load(work.file(unit_id, "output.json"))
    corrected, applied, problems = unitmake.apply_corrections(item, answer.get("corrections"))
    context = work.context()
    before = unitmake.check_item(item, context, unit_id)
    after = unitmake.check_item(corrected, context, unit_id)
    # Schema errors can hide later checks. Compare individual diagnostics including duplicates.
    rejected = list((Counter(after[0]) - Counter(before[0])).elements())
    review = {"applied": [] if rejected else applied, "problems": problems, "rejected": rejected}
    if not rejected:
        _write(work.file(unit_id, "output.json"), corrected)
    _write(work.file(unit_id, "review.json"), review)
    lines = ["", f"## Zweite Prüfrunde ({model})", "", summary or "Keine Zusammenfassung."]
    lines += [f"- korrigiert {c['where']}: {c['reason']}" for c in review["applied"]]
    lines += [f"- nicht übernommen: {p}" for p in problems + rejected]
    with work.file(unit_id, "notes.md").open("a", encoding="utf-8") as notes:
        notes.write("\n".join(lines) + "\n")
    errors, warnings = _write_report(work, unit_id, *(before if rejected else after))
    state = "corrections rejected" if rejected else f"{len(review['applied'])} corrections"
    print(f"  {unit_id}: reviewed, {state}, {len(errors)} errors, {len(warnings)} warnings")
    return problems


HANDLERS = {"make": _handle_make, "review": _handle_review}


def cmd_collect(work: Work, args, client=None) -> int:
    batches = work.batches()
    open_batches = [b for b in batches if not b["collected"]]
    if not open_batches:
        print("no batches to collect")
        return 0
    client = client or _client()
    failed = False
    for entry in open_batches:
        status = client.messages.batches.retrieve(entry["id"])
        if status.processing_status != "ended":
            print(f"batch {entry['id']} ({entry['kind']}): {status.processing_status}, try again later")
            continue
        print(f"batch {entry['id']} ({entry['kind']}): ended")
        cost = 0.0
        outcomes: dict[str, str] = {}
        for item in client.messages.batches.results(entry["id"]):
            _, kind, _ = unitmake.parse_custom_id(item.custom_id)
            unit_id = entry["units"][item.custom_id]
            if item.result.type != "succeeded":
                outcomes[unit_id] = f"request {item.result.type}"
                continue
            message = item.result.message
            cost += batch.log_usage(entry, unit_id, batch.usage_of(message))
            if message.stop_reason != "end_turn":
                outcomes[unit_id] = f"stop_reason {message.stop_reason}"
                work.file(unit_id, f"{kind}.response.md").write_text(_text(message), encoding="utf-8")
                continue
            try:
                problems = HANDLERS[kind](work, unit_id, _text(message), entry.get("model", batch.LEGACY_MODEL))
            except batch.ResponseError as error:
                problems = [str(error)]
            outcomes[unit_id] = "; ".join(problems[:5]) if problems else "ok"
        for unit_id, outcome in sorted(outcomes.items()):
            if outcome != "ok":
                failed = True
                print(f"  {unit_id}: {outcome}")
        entry.update(collected=True, outcomes=outcomes, estimatedCost=round(cost, 2))
        print(f"  estimated cost: {cost:.2f} USD")
    work.save_batches(batches)
    return 1 if failed else 0


def cmd_check(work: Work, args) -> int:
    """Check the made units again, e.g. after a correction by hand in <unit>.output.json."""
    total = 0
    for unit_id in _units(work, args):
        if not work.file(unit_id, "output.json").is_file():
            continue
        errors, warnings = _write_check(work, unit_id, _load(work.file(unit_id, "output.json")))
        total += len(errors)
        print(f"{unit_id}: {len(errors)} errors, {len(warnings)} warnings")
    return 1 if total else 0


def cmd_merge(work: Work, args) -> int:
    """Put reviewed units without check errors into the grammar file as drafts."""
    grammar_file = work.grammar()
    wanted = {"reviewed"} | ({"made"} if args.without_review else set())
    items, blocked = [], []
    for unit_id in _units(work, args):
        if work.state(unit_id, grammar_file) not in wanted:
            continue
        item = _load(work.file(unit_id, "output.json"))
        errors, _ = _write_check(work, unit_id, item)
        if errors:
            blocked.append(f"{unit_id}: {len(errors)} errors ({unit_id}.check.txt)")
            continue
        items.append(item)
    for line in blocked:
        print(f"not merged, {line}")
    if not items:
        print("no units to merge")
        return 1 if blocked else 0
    result, skipped = unitmake.merge(grammar_file, items, work.language, args.replace_reviewed)
    errors, _ = grammar.check_grammar(result, work.context().catalog)
    if errors:
        print("error: the grammar file would be invalid, nothing merged:", *errors[:20], sep="\n  ", file=sys.stderr)
        return 1
    _write(work.grammar_file, result)
    merged = [i["unit"] for i in items if i["unit"] not in skipped]
    print(f"merged {len(merged)} units into {work.grammar_file}")
    if skipped:
        print(f"left out, card already reviewed (--replace-reviewed to replace): {skipped}")
    print("next: check_units.py for the full report, then update the private backup (README, section Sicherung)")
    return 1 if blocked else 0


def cmd_status(work: Work, args) -> int:
    grammar_file = work.grammar()
    states: dict[str, list[str]] = {}
    for unit_id in _units(work, args):
        states.setdefault(work.state(unit_id, grammar_file), []).append(unit_id)
    for state in ("new", "open", "making", "made", "reviewing", "reviewed", "merged"):
        if state in states:
            shown = states[state] if len(states[state]) <= 8 else [*states[state][:8], "…"]
            print(f"{state} ({len(states[state])}): {', '.join(shown)}")
    cards = {i["unit"]: i["card"]["status"] for i in (grammar_file or {}).get("units", [])}
    print(f"grammar file: {len(cards)} units, {sum(1 for s in cards.values() if s == 'reviewed')} cards reviewed")
    for entry in work.batches():
        if entry["collected"]:
            print(f"batch {entry['id']}: {batch.summary(entry)}")
    cost = sum(b.get("estimatedCost", 0) for b in work.batches())
    print(f"estimated cost so far: {cost:.2f} USD")
    return 0


COMMANDS = {
    "prepare": cmd_prepare,
    "submit": cmd_submit,
    "collect": cmd_collect,
    "check": cmd_check,
    "merge": cmd_merge,
    "status": cmd_status,
}


def main(argv: list[str] | None = None, client=None) -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("command", choices=sorted(COMMANDS))
    parser.add_argument("--data-dir", default=os.environ.get("SPRACHGARTEN_LEXICON_DIR"))
    parser.add_argument("--language", choices=["es"], required=True)
    parser.add_argument("--kind", choices=unitmake.KINDS)
    parser.add_argument("--units", nargs="+", help="only these unit IDs")
    parser.add_argument("--limit", type=int, help="submit at most this many units")
    parser.add_argument("--redo", action="store_true", help="prepare or make units again that were done before")
    parser.add_argument("--dry-run", action="store_true", help="write the requests to a file instead of sending")
    parser.add_argument("--model", choices=batch.MODELS, help="model for this batch instead of batch.SETTINGS")
    parser.add_argument("--effort", choices=batch.EFFORTS, help="effort for this batch instead of batch.SETTINGS")
    parser.add_argument("--without-review", action="store_true", help="merge also units without second review")
    parser.add_argument("--replace-reviewed", action="store_true", help="merge also over cards already reviewed")
    args = parser.parse_args(argv)
    if not args.data_dir:
        parser.error("--data-dir or SPRACHGARTEN_LEXICON_DIR is required")
    if args.command == "submit" and not args.kind:
        parser.error("submit needs --kind make or review")
    work = Work(Path(args.data_dir), args.language)
    if not work.lexicon.is_file():
        print(f"error: {work.lexicon} missing", file=sys.stderr)
        return 1
    command = COMMANDS[args.command]
    if args.command in ("submit", "collect"):
        return command(work, args, client)
    return command(work, args)


if __name__ == "__main__":
    sys.exit(main())
