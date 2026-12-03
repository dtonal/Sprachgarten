"""Enrich the lexicon over the Message Batches API of the Claude API (SG-10.4, doc-3 E15).

Usage:
    python tools/lexicon/enrich_batch.py prepare --data-dir <folder> --language es --count 10
    python tools/lexicon/enrich_batch.py submit  --data-dir <folder> --language es --kind enrich [--dry-run]
    python tools/lexicon/enrich_batch.py collect --data-dir <folder> --language es
    python tools/lexicon/enrich_batch.py submit  --data-dir <folder> --language es --kind review [--dry-run]
    python tools/lexicon/enrich_batch.py collect --data-dir <folder> --language es
    python tools/lexicon/enrich_batch.py merge   --data-dir <folder> --language es
    python tools/lexicon/enrich_batch.py status  --data-dir <folder> --language es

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
from lexicon_tools import batch, enrich  # noqa: E402


class Work(enrich_cli.Paths):
    """Files of the enrichment of one language in the private lexicon folder."""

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


def _load(path: Path) -> dict:
    return json.loads(path.read_text(encoding="utf-8"))


def cmd_prepare(work: Work, args) -> int:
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


def _selected(work: Work, kind: str, limit: int | None) -> list[int]:
    wanted = "open" if kind == "enrich" else "enriched"
    numbers = [n for n in work.input_numbers() if work.state(n) == wanted]
    return numbers[:limit] if limit else numbers


def cmd_submit(work: Work, args, client=None) -> int:
    numbers = _selected(work, args.kind, args.limit)
    if not numbers:
        print(f"no packages to {args.kind}")
        return 0
    part = "input" if args.kind == "enrich" else "output"
    requests = [batch.build_request(args.language, args.kind, n, _load(work.package(n, part))) for n in numbers]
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
            "packages": numbers,
            "created": datetime.datetime.now(datetime.timezone.utc).isoformat(timespec="seconds"),
            "collected": False,
        }
    )
    work.save_batches(batches)
    print(f"submitted batch {created.id}: {args.kind} for packages {numbers}")
    return 0


def _client():
    import anthropic  # third-party, see requirements.txt

    return anthropic.Anthropic()


def _text(message) -> str:
    return "".join(block.text for block in message.content if getattr(block, "type", None) == "text")


def _usage(message) -> dict:
    usage = message.usage
    names = ("input_tokens", "output_tokens", "cache_read_input_tokens", "cache_creation_input_tokens")
    return {name: getattr(usage, name, 0) or 0 for name in names}


def _handle_enrich(work: Work, number: int, text: str) -> list[str]:
    work.file(number, "enrich.response.md").write_text(text, encoding="utf-8")
    result, notes = batch.extract_answer(text)
    errors, warnings = enrich.check_package(_load(work.package(number, "input")), result, _load(work.lexicon))
    if errors:
        return errors
    enrich_cli._write(work.package(number, "output"), result)
    header = f"# Paket {number} ({batch.MODEL}, Batch-API)\n\n"
    work.file(number, "notes.md").write_text(header + (notes or "Keine Besonderheiten.") + "\n", encoding="utf-8")
    print(f"  package {number}: enriched, {len(warnings)} warnings (see enrich.py check)")
    return []


def _handle_review(work: Work, number: int, text: str) -> list[str]:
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
    lines = ["", "## Zweite Prüfrunde", "", summary or "Keine Zusammenfassung."]
    lines += [f"- korrigiert {c['id']}: {c['reason']}" for c in review["applied"]]
    lines += [f"- nicht übernommen: {p}" for p in problems + errors]
    with work.file(number, "notes.md").open("a", encoding="utf-8") as notes:
        notes.write("\n".join(lines) + "\n")
    state = "corrections rejected" if errors else f"{len(review['applied'])} corrections"
    print(f"  package {number}: reviewed, {state}")
    return problems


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
            cost += batch.estimate_cost(_usage(message))
            if message.stop_reason != "end_turn":
                outcomes[str(number)] = f"stop_reason {message.stop_reason}"
                work.file(number, f"{kind}.response.md").write_text(_text(message), encoding="utf-8")
                continue
            try:
                handler = _handle_enrich if kind == "enrich" else _handle_review
                problems = handler(work, number, _text(message))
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


def cmd_merge(work: Work, args) -> int:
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
    cost = sum(b.get("estimatedCost", 0) for b in work.batches())
    print(f"estimated cost so far: {cost:.2f} USD")
    print(", ".join(f"{name}: {count}" for name, count in enrich.progress(_load(work.lexicon)).items()))
    return 0


COMMANDS = {
    "prepare": cmd_prepare,
    "submit": cmd_submit,
    "collect": cmd_collect,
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
    args = parser.parse_args(argv)
    if not args.data_dir:
        parser.error("--data-dir or SPRACHGARTEN_LEXICON_DIR is required")
    if args.command == "submit" and not args.kind:
        parser.error("submit needs --kind enrich or --kind review")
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
