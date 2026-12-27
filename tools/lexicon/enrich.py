"""Work with enrichment packages of the lexicon (SG-10.4).

Usage:
    python tools/lexicon/enrich.py next   --data-dir <folder> --language es [--size 50]
    python tools/lexicon/enrich.py check  --data-dir <folder> --language es --package 1
    python tools/lexicon/enrich.py merge  --data-dir <folder> --language es --package 1
    python tools/lexicon/enrich.py status --data-dir <folder> --language es

The folder may also be given in the environment variable SPRACHGARTEN_LEXICON_DIR.
Packages live in <folder>/enrichment/<language>/: package-NNN.input.json is written by
`next`, package-NNN.output.json by Claude following enrichment/anweisung.md. `merge`
checks the output, writes it into <folder>/lexicon/<language>.json and notes the package
in log.tsv. See tools/lexicon/README.md, section "Anreicherung".
"""

from __future__ import annotations

import argparse
import datetime
import json
import os
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

from lexicon_tools import enrich, validate  # noqa: E402


def _load(path: Path) -> dict:
    return json.loads(path.read_text(encoding="utf-8"))


def _write(path: Path, document: dict) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(document, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


class Paths:
    def __init__(self, data_dir: Path, language: str):
        self.lexicon = data_dir / "lexicon" / f"{language}.json"
        self.work = data_dir / "enrichment" / language
        self.log = self.work / "log.tsv"

    def package(self, number: int, part: str) -> Path:
        return self.work / f"package-{number:03d}.{part}.json"

    def merged_numbers(self) -> set[int]:
        if not self.log.is_file():
            return set()
        lines = self.log.read_text(encoding="utf-8").splitlines()[1:]
        return {int(line.split("\t")[0]) for line in lines if line.strip()}

    def input_numbers(self) -> list[int]:
        return sorted(int(p.name[8:11]) for p in self.work.glob("package-[0-9][0-9][0-9].input.json"))


def _print(title: str, lines: list[str]) -> None:
    if lines:
        print(f"{title} ({len(lines)}):")
        print("\n".join(f"  {line}" for line in lines))


def cmd_next(paths: Paths, args) -> int:
    open_packages = [n for n in paths.input_numbers() if n not in paths.merged_numbers()]
    if open_packages:
        print(f"error: package {open_packages[0]} is not merged yet", file=sys.stderr)
        return 1
    package = enrich.next_package(_load(paths.lexicon), args.size)
    if package is None:
        print("no raw entries left")
        return 0
    number = max(paths.input_numbers(), default=0) + 1
    target = paths.package(number, "input")
    _write(target, package)
    ranks = [e["rank"] for e in package["entries"]]
    print(f"wrote {target}: {len(ranks)} entries, ranks {min(ranks)}-{max(ranks)}")
    return 0


def _check(paths: Paths, number: int) -> tuple[dict, dict, list[str], list[str]] | None:
    input_file, output_file = paths.package(number, "input"), paths.package(number, "output")
    for path in (input_file, output_file):
        if not path.is_file():
            print(f"error: {path} missing", file=sys.stderr)
            return None
    document = _load(paths.lexicon)
    result = _load(output_file)
    errors, warnings = enrich.check_package(_load(input_file), result, document)
    return document, result, errors, warnings


def cmd_check(paths: Paths, args) -> int:
    checked = _check(paths, args.package)
    if checked is None:
        return 1
    _, _, errors, warnings = checked
    _print("errors", errors)
    _print("warnings", warnings)
    print("ok" if not errors else "not ok")
    return 1 if errors else 0


def merge_package(paths: Paths, number: int, again: bool = False) -> bool:
    """Check package `number` and write it into the lexicon file; True on success.

    `again` allows merging a package a second time, after the review corrected it.
    """
    if number in paths.merged_numbers() and not again:
        print(f"error: package {number} is already merged", file=sys.stderr)
        return False
    checked = _check(paths, number)
    if checked is None:
        return False
    document, result, errors, warnings = checked
    if errors:
        _print("errors", errors)
        print(f"package {number} not merged", file=sys.stderr)
        return False
    merged = enrich.merge(document, result)
    file_errors, _ = validate.check(merged)
    if file_errors:
        _print("errors in the merged file", file_errors)
        return False
    _write(paths.lexicon, merged)
    if not paths.log.is_file():
        paths.log.write_text("package\tdate\tentries\twarnings\n", encoding="utf-8")
    with paths.log.open("a", encoding="utf-8") as log:
        log.write(f"{number}\t{datetime.date.today().isoformat()}\t{len(result['entries'])}\t{len(warnings)}\n")
    _print("warnings", warnings)
    print(f"merged package {number} into {paths.lexicon}")
    return True


def cmd_merge(paths: Paths, args) -> int:
    return 0 if merge_package(paths, args.package) else 1


def cmd_status(paths: Paths, args) -> int:
    document = _load(paths.lexicon)
    counts = enrich.progress(document)
    print(", ".join(f"{name}: {count}" for name, count in counts.items()))
    print(f"merged packages: {len(paths.merged_numbers())}")
    _print("cross check", enrich.cross_check(document))
    return 0


COMMANDS = {"next": cmd_next, "check": cmd_check, "merge": cmd_merge, "status": cmd_status}


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("command", choices=sorted(COMMANDS))
    parser.add_argument("--data-dir", default=os.environ.get("SPRACHGARTEN_LEXICON_DIR"))
    parser.add_argument("--language", choices=["es", "sv"], required=True)
    parser.add_argument("--package", type=int)
    parser.add_argument("--size", type=int, default=enrich.DEFAULT_SIZE)
    args = parser.parse_args(argv)
    if args.size <= 0:
        parser.error("--size must be positive")
    if not args.data_dir:
        parser.error("--data-dir or SPRACHGARTEN_LEXICON_DIR is required")
    if args.command in ("check", "merge") and args.package is None:
        parser.error(f"{args.command} needs --package")
    paths = Paths(Path(args.data_dir), args.language)
    if not paths.lexicon.is_file():
        print(f"error: {paths.lexicon} missing, run build_raw.py first", file=sys.stderr)
        return 1
    return COMMANDS[args.command](paths, args)


if __name__ == "__main__":
    sys.exit(main())
