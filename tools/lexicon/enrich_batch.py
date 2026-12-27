"""Enrich the lexicon over the Message Batches API of the Claude API (SG-10.4, doc-3 E15).

Usage:
    python tools/lexicon/enrich_batch.py prepare --data-dir <folder> --language es --count 10
    python tools/lexicon/enrich_batch.py submit  --data-dir <folder> --language es --kind enrich [--dry-run]
    python tools/lexicon/enrich_batch.py collect --data-dir <folder> --language es
    python tools/lexicon/enrich_batch.py submit  --data-dir <folder> --language es --kind review [--dry-run]
    python tools/lexicon/enrich_batch.py collect --data-dir <folder> --language es
    python tools/lexicon/enrich_batch.py merge   --data-dir <folder> --language es
    python tools/lexicon/enrich_batch.py status  --data-dir <folder> --language es

Follow-up enrichment of enriched entries with units and inflection (format version 2, SG-59):
    python tools/lexicon/enrich_batch.py prepare --data-dir <folder> --language es --kind label
    python tools/lexicon/enrich_batch.py submit  --data-dir <folder> --language es --kind label [--dry-run]
    python tools/lexicon/enrich_batch.py collect --data-dir <folder> --language es
    python tools/lexicon/enrich_batch.py check   --data-dir <folder> --language es --kind label
    python tools/lexicon/enrich_batch.py merge   --data-dir <folder> --language es --kind label

The folder may also be given in the environment variable SPRACHGARTEN_LEXICON_DIR.
`submit` and `collect` call the API with ANTHROPIC_API_KEY. Only the developer runs them, in
a terminal outside Claude Code with the key set for that terminal session only (CLAUDE.md,
section "Secrets"). All other commands, and `submit --dry-run`, work offline without a key.
See tools/lexicon/README.md, section "Anreicherung über die Batch-API".
"""

from __future__ import annotations

import argparse
import datetime
import json
import os
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

import enrich as enrich_cli  # noqa: E402
from lexicon_tools import batch, enrich, label, validate  # noqa: E402


class Work(enrich_cli.Paths):
    """Files of the enrichment of one language in the private lexicon folder."""

    def __init__(self, data_dir: Path, language: str):
        super().__init__(data_dir, language)
        self.language = language

    @property
    def batches_file(self) -> Path:
        return self.work / "batches.json"

    def batches(self) -> list[dict]:
        if not self.batches_file.is_file():
            return []
        return json.loads(self.batches_file.read_text(encoding="utf-8"))

    def save_batches(self, batches: list[dict]) -> None:
        enrich_cli._write(self.batches_file, batches)

    def pending(self, kind: str) -> set[int]:
        return {n for b in self.batches() if not b["collected"] and b["kind"] == kind for n in b["packages"]}

    def file(self, number: int, part: str) -> Path:
        return self.work / f"package-{number:03d}.{part}"

    def state(self, number: int) -> str:
        if number in self.pending("enrich"):
            return "enriching"
        if not self.package(number, "output").is_file():
            return "open"
        if number in self.pending("review"):
            return "reviewing"
        if not self.file(number, "review.json").is_file():
            return "enriched"
        review = json.loads(self.file(number, "review.json").read_text(encoding="utf-8"))
        merged_after_review = review.get("merged", False)
        if number in self.merged_numbers() and (merged_after_review or not review["applied"]):
            return "merged"
        return "reviewed"

    # Follow-up enrichment (SG-59): own packages label-NNN next to the packages package-NNN.

    @property
    def label_log(self) -> Path:
        return self.work / "label-log.tsv"

    def label_file(self, number: int, part: str) -> Path:
        return self.work / f"label-{number:03d}.{part}"

    def label_numbers(self) -> list[int]:
        return sorted(int(p.name[6:9]) for p in self.work.glob("label-[0-9][0-9][0-9].input.json"))

    def label_merged(self) -> set[int]:
        if not self.label_log.is_file():
            return set()
        lines = self.label_log.read_text(encoding="utf-8").splitlines()[1:]
        return {int(line.split("\t")[0]) for line in lines if line.strip()}

    def label_state(self, number: int) -> str:
        if number in self.pending("label"):
            return "labelling"
        if not self.label_file(number, "output.json").is_file():
            return "open"
        return "merged" if number in self.label_merged() else "labelled"

    def catalog(self) -> dict:
        path = batch.CATALOG_DIR / f"{self.language}.catalog.json"
        if not path.is_file():
            raise SystemExit(f"error: no grammar catalog for {self.language}, nothing to label")
        return _load(path)


def _load(path: Path) -> dict:
    return json.loads(path.read_text(encoding="utf-8"))


def cmd_prepare(work: Work, args) -> int:
    if args.kind == "label":
        return cmd_prepare_label(work, args)
    document = _load(work.lexicon)
    busy = {
        e["id"]
        for n in work.input_numbers()
        if n not in work.merged_numbers()
        for e in _load(work.package(n, "input"))["entries"]
    }
    packages = batch.next_packages(document, args.count, busy, args.size)
    number = max(work.input_numbers(), default=0)
    for package in packages:
        number += 1
        enrich_cli._write(work.package(number, "input"), package)
        ranks = [e["rank"] for e in package["entries"]]
        print(f"package {number}: {len(ranks)} entries, ranks {min(ranks)}-{max(ranks)}")
    if not packages:
        print("no raw entries left")
    return 0


def cmd_prepare_label(work: Work, args) -> int:
    """Cut the enriched entries without units or inflection into label packages (SG-59)."""
    work.catalog()
    document = _load(work.lexicon)
    if document["formatVersion"] < 2:
        print("error: lexicon has format version 1, run upgrade_format.py first", file=sys.stderr)
        return 1
    busy = {
        e["id"]
        for n in work.label_numbers()
        if n not in work.label_merged()
        for e in _load(work.label_file(n, "input.json"))["entries"]
    }
    packages = label.next_packages(document, busy, args.size)
    number = max(work.label_numbers(), default=0)
    for package in packages:
        number += 1
        enrich_cli._write(work.label_file(number, "input.json"), package)
        sentences = sum(len(e.get("examples", [])) for e in package["entries"])
        print(f"label package {number}: {len(package['entries'])} entries, {sentences} sentences")
    if not packages:
        print("no enriched entries without units or inflection left")
    return 0


def _selected(work: Work, kind: str, limit: int | None) -> list[int]:
    if kind == "label":
        numbers = [n for n in work.label_numbers() if work.label_state(n) == "open"]
    else:
        wanted = "open" if kind == "enrich" else "enriched"
        numbers = [n for n in work.input_numbers() if work.state(n) == wanted]
    return numbers[:limit] if limit else numbers


def _requests(work: Work, kind: str, numbers: list[int], use: batch.Setting) -> list[dict]:
    if kind == "label":
        phrases = label.phrases(_load(work.lexicon))
        return [
            batch.build_request(work.language, kind, n, _load(work.label_file(n, "input.json")), phrases, use)
            for n in numbers
        ]
    part = "input" if kind == "enrich" else "output"
    return [batch.build_request(work.language, kind, n, _load(work.package(n, part)), use=use) for n in numbers]


def cmd_submit(work: Work, args, client=None) -> int:
    numbers = _selected(work, args.kind, args.limit)
    if not numbers:
        print(f"no packages to {args.kind}")
        return 0
    use = batch.setting("enrich", args.kind, args.model, args.effort)
    requests = _requests(work, args.kind, numbers, use)
    if args.dry_run:
        target = work.work / f"dry-run-{args.kind}.json"
        enrich_cli._write(target, requests)
        print(f"dry run: {len(requests)} requests for packages {numbers} written to {target}, nothing sent")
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
            "packages": numbers,
            "created": datetime.datetime.now(datetime.timezone.utc).isoformat(timespec="seconds"),
            "collected": False,
        }
    )
    work.save_batches(batches)
    print(f"submitted batch {created.id}: {args.kind} with {use.model} {use.effort} for packages {numbers}")
    return 0


def _client():
    import anthropic  # third-party, see requirements.txt

    return anthropic.Anthropic()


def _text(message) -> str:
    return "".join(block.text for block in message.content if getattr(block, "type", None) == "text")


def _handle_enrich(work: Work, number: int, text: str, model: str) -> list[str]:
    work.file(number, "enrich.response.md").write_text(text, encoding="utf-8")
    result, notes = batch.extract_answer(text)
    errors, warnings = enrich.check_package(_load(work.package(number, "input")), result, _load(work.lexicon))
    if errors:
        return errors
    enrich_cli._write(work.package(number, "output"), result)
    header = f"# Paket {number} ({model}, Batch-API)\n\n"
    work.file(number, "notes.md").write_text(header + (notes or "Keine Besonderheiten.") + "\n", encoding="utf-8")
    print(f"  package {number}: enriched, {len(warnings)} warnings (see enrich.py check)")
    return []


def _handle_review(work: Work, number: int, text: str, model: str) -> list[str]:
    work.file(number, "review.response.md").write_text(text, encoding="utf-8")
    answer, summary = batch.extract_answer(text)
    result = _load(work.package(number, "output"))
    corrected, applied, problems = batch.apply_corrections(result, answer.get("corrections"))
    errors, _ = enrich.check_package(_load(work.package(number, "input")), corrected, _load(work.lexicon))
    review = {"applied": applied, "problems": problems, "rejected": errors}
    if errors:
        review["applied"] = []
    else:
        enrich_cli._write(work.package(number, "output"), corrected)
    enrich_cli._write(work.file(number, "review.json"), review)
    lines = ["", f"## Zweite Prüfrunde ({model})", "", summary or "Keine Zusammenfassung."]
    lines += [f"- korrigiert {c['id']}: {c['reason']}" for c in review["applied"]]
    lines += [f"- nicht übernommen: {p}" for p in problems + errors]
    with work.file(number, "notes.md").open("a", encoding="utf-8") as notes:
        notes.write("\n".join(lines) + "\n")
    state = "corrections rejected" if errors else f"{len(review['applied'])} corrections"
    print(f"  package {number}: reviewed, {state}")
    return problems


def _labelled_others(work: Work, number: int | None) -> list[dict]:
    """Labelled packages not merged yet, except `number`: context for the cross-check."""
    return [
        _load(work.label_file(n, "output.json"))
        for n in work.label_numbers()
        if n != number and work.label_state(n) == "labelled"
    ]


def _check_label(work: Work, number: int, catalog: dict) -> tuple[list[str], list[str]]:
    """Check label package `number` and write the result to label-NNN.check.txt."""
    result = _load(work.label_file(number, "output.json"))
    errors, warnings = label.check_result(_load(work.lexicon), result, catalog, _labelled_others(work, number))
    lines = [f"errors ({len(errors)}):", *[f"  {e}" for e in errors], f"warnings ({len(warnings)}):"]
    lines += [f"  {w}" for w in warnings]
    work.label_file(number, "check.txt").write_text("\n".join(lines) + "\n", encoding="utf-8")
    return errors, warnings


def _handle_label(work: Work, number: int, text: str, model: str) -> list[str]:
    work.label_file(number, "response.md").write_text(text, encoding="utf-8")
    answer, notes = batch.extract_answer(text)
    result, errors = label.apply_answer(_load(work.label_file(number, "input.json")), answer)
    if errors:
        return errors
    enrich_cli._write(work.label_file(number, "output.json"), result)
    header = f"# Nachanreicherung Paket {number} ({model}, Batch-API)\n\n"
    work.label_file(number, "notes.md").write_text(header + (notes or "Keine Besonderheiten.") + "\n", encoding="utf-8")
    check_errors, warnings = _check_label(work, number, work.catalog())
    print(f"  label package {number}: {len(check_errors)} errors, {len(warnings)} warnings (label-{number:03d}.check.txt)")
    return []


HANDLERS = {"enrich": _handle_enrich, "review": _handle_review, "label": _handle_label}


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
            _, kind, number = batch.parse_custom_id(item.custom_id)
            if item.result.type != "succeeded":
                outcomes[str(number)] = f"request {item.result.type}"
                continue
            message = item.result.message
            cost += batch.log_usage(entry, str(number), batch.usage_of(message))
            if message.stop_reason != "end_turn":
                outcomes[str(number)] = f"stop_reason {message.stop_reason}"
                target = work.label_file(number, "response.md") if kind == "label" else work.file(number, f"{kind}.response.md")
                target.write_text(_text(message), encoding="utf-8")
                continue
            try:
                problems = HANDLERS[kind](work, number, _text(message), entry.get("model", batch.LEGACY_MODEL))
            except batch.ResponseError as error:
                problems = [str(error)]
            outcomes[str(number)] = "; ".join(problems[:5]) if problems else "ok"
        for number, outcome in sorted(outcomes.items()):
            if outcome != "ok":
                failed = True
                print(f"  package {number}: {outcome}")
        entry.update(collected=True, outcomes=outcomes, estimatedCost=round(cost, 2))
        print(f"  estimated cost: {cost:.2f} USD")
    work.save_batches(batches)
    return 1 if failed else 0


def cmd_check(work: Work, args) -> int:
    """Check the labelled packages again, e.g. after a correction by hand (only --kind label)."""
    if args.kind != "label":
        print("error: check works only with --kind label; packages are checked with enrich.py check", file=sys.stderr)
        return 1
    catalog = work.catalog()
    failed = False
    for number in work.label_numbers():
        if work.label_state(number) != "labelled":
            continue
        errors, warnings = _check_label(work, number, catalog)
        failed |= bool(errors)
        print(f"label package {number}: {len(errors)} errors, {len(warnings)} warnings (label-{number:03d}.check.txt)")
    return 1 if failed else 0


def cmd_merge_label(work: Work) -> int:
    """Merge every labelled package without errors into the lexicon file and log it."""
    catalog = work.catalog()
    failed = False
    for number in work.label_numbers():
        if work.label_state(number) != "labelled":
            continue
        errors, warnings = _check_label(work, number, catalog)
        if errors:
            failed = True
            print(f"label package {number}: {len(errors)} errors, not merged (label-{number:03d}.check.txt)")
            continue
        result = _load(work.label_file(number, "output.json"))
        merged = enrich.merge(_load(work.lexicon), result)
        file_errors, _ = validate.check(merged)
        if file_errors:
            failed = True
            print(f"label package {number}: merged file invalid, not merged: {file_errors[:5]}")
            continue
        enrich_cli._write(work.lexicon, merged)
        if not work.label_log.is_file():
            work.label_log.write_text("package\tdate\tentries\twarnings\n", encoding="utf-8")
        with work.label_log.open("a", encoding="utf-8") as log:
            log.write(f"{number}\t{datetime.date.today().isoformat()}\t{len(result['entries'])}\t{len(warnings)}\n")
        print(f"label package {number}: merged into {work.lexicon}, {len(warnings)} warnings")
    return 1 if failed else 0


def cmd_merge(work: Work, args) -> int:
    if args.kind == "label":
        return cmd_merge_label(work)
    failed = False
    for number in work.input_numbers():
        if work.state(number) != "reviewed":
            continue
        again = number in work.merged_numbers()
        if enrich_cli.merge_package(work, number, again=again):
            review_file = work.file(number, "review.json")
            review = _load(review_file)
            review["merged"] = True
            enrich_cli._write(review_file, review)
        else:
            failed = True
    return 1 if failed else 0


def cmd_status(work: Work, args) -> int:
    states: dict[str, list[int]] = {}
    for number in work.input_numbers():
        states.setdefault(work.state(number), []).append(number)
    for state, numbers in states.items():
        print(f"{state}: {numbers}")
    label_states: dict[str, list[int]] = {}
    for number in work.label_numbers():
        label_states.setdefault(work.label_state(number), []).append(number)
    for state, numbers in label_states.items():
        print(f"label {state}: {numbers}")
    document = _load(work.lexicon)
    todo = sum(1 for e in document["entries"] if label.needs_labels(e))
    if document["formatVersion"] >= 2 and (batch.CATALOG_DIR / f"{work.language}.catalog.json").is_file():
        print(f"enriched entries without units or inflection: {todo}")
    for entry in work.batches():
        if entry["collected"]:
            print(f"batch {entry['id']}: {batch.summary(entry)}")
    cost = sum(b.get("estimatedCost", 0) for b in work.batches())
    print(f"estimated cost so far: {cost:.2f} USD")
    print(", ".join(f"{name}: {count}" for name, count in enrich.progress(document).items()))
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
    parser.add_argument("--language", choices=["es", "sv"], required=True)
    parser.add_argument("--kind", choices=batch.KINDS)
    parser.add_argument("--count", type=int, default=1, help="packages to prepare")
    parser.add_argument("--size", type=int, default=enrich.DEFAULT_SIZE, help="entries per package")
    parser.add_argument("--limit", type=int, help="submit at most this many packages")
    parser.add_argument("--dry-run", action="store_true", help="write the requests to a file instead of sending")
    parser.add_argument("--model", choices=batch.MODELS, help="model for this batch instead of batch.SETTINGS")
    parser.add_argument("--effort", choices=batch.EFFORTS, help="effort for this batch instead of batch.SETTINGS")
    args = parser.parse_args(argv)
    if args.size <= 0:
        parser.error("--size must be positive")
    if not args.data_dir:
        parser.error("--data-dir or SPRACHGARTEN_LEXICON_DIR is required")
    if args.command == "submit" and not args.kind:
        parser.error("submit needs --kind enrich, review or label")
    work = Work(Path(args.data_dir), args.language)
    if not work.lexicon.is_file():
        print(f"error: {work.lexicon} missing, run build_raw.py first", file=sys.stderr)
        return 1
    command = COMMANDS[args.command]
    if args.command in ("submit", "collect"):
        return command(work, args, client)
    return command(work, args)


if __name__ == "__main__":
    sys.exit(main())
