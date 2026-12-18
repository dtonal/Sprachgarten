"""Lift lexicon files from exchange format version 1 to version 2 once (doc-7 F10 point 5).

Usage:
    python tools/lexicon/upgrade_format.py --data-dir <folder>
    python tools/lexicon/upgrade_format.py --file <lexicon file>

--data-dir lifts <folder>/lexicon/es.json and sv.json (whichever exist); the folder may also be
given in the environment variable SPRACHGARTEN_LEXICON_DIR. Before a file is replaced, its
version 1 is kept next to it as <name>.v1.json; the tool refuses to run if that copy exists.
Files of version 2 are left alone. See tools/lexicon/README.md.
"""

from __future__ import annotations

import argparse
import json
import os
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

from lexicon_tools import grammar, upgrade  # noqa: E402
from lexicon_tools.model import BuildError  # noqa: E402

LANGUAGES = ("es", "sv")
CATALOG_DIR = Path(__file__).resolve().parent / "grammar"


def upgrade_file(path: Path) -> list[str]:
    """Lift one file in place and return the report lines."""
    document = grammar.read_json(path)
    if isinstance(document, dict) and document.get("formatVersion") == 2:
        return ["format version 2 already, left unchanged"]
    lifted, report = upgrade.upgrade(document)
    copy = path.with_name(f"{path.stem}.v1.json")
    if copy.exists():
        raise BuildError(f"{copy} exists; move it away first")
    temporary = path.with_name(path.name + ".tmp")
    temporary.write_text(json.dumps(lifted, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    os.replace(path, copy)
    os.replace(temporary, path)
    has_catalog = (CATALOG_DIR / f"{lifted['language']}.catalog.json").is_file()
    return [f"lifted to format version 2, version 1 kept as {copy.name}", *report.lines(has_catalog)]


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    source = parser.add_mutually_exclusive_group()
    source.add_argument("--data-dir", default=os.environ.get("SPRACHGARTEN_LEXICON_DIR"))
    source.add_argument("--file", type=Path)
    args = parser.parse_args(argv)
    if args.file:
        files = [args.file]
    elif args.data_dir:
        lexicon_dir = Path(args.data_dir) / "lexicon"
        files = [lexicon_dir / f"{lang}.json" for lang in LANGUAGES if (lexicon_dir / f"{lang}.json").is_file()]
        if not files:
            parser.error(f"no es.json or sv.json in {lexicon_dir}")
    else:
        parser.error("--data-dir, SPRACHGARTEN_LEXICON_DIR or --file is required")
    failed = False
    for path in files:
        try:
            lines = upgrade_file(path)
        except BuildError as error:
            print(f"[{path.name}] error: {error}", file=sys.stderr)
            failed = True
            continue
        print(f"[{path.name}]")
        print("\n".join(f"  {line}" for line in lines))
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
