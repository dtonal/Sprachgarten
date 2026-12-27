"""Build the raw lists (SG-10.3) from the source files in the private lexicon folder.

Usage:
    python tools/lexicon/build_raw.py --data-dir <folder> [--language es|sv] [--limit 2000]

The folder may also be given in the environment variable SPRACHGARTEN_LEXICON_DIR.
Reads <folder>/sources/<source file>, writes <folder>/lexicon/<language>.json and a
report <folder>/lexicon/<language>.report.txt. An existing JSON file is read first so that
entry IDs stay stable (doc-7 F4). See tools/lexicon/README.md.
"""

from __future__ import annotations

import argparse
import json
import os
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

from lexicon_tools import curation, elelex, kelly, validate, wishes  # noqa: E402
from lexicon_tools.build import DEFAULT_LIMIT, assign_ids, rank_candidates  # noqa: E402
from lexicon_tools.model import BuildError  # noqa: E402
from lexicon_tools.sources import SOURCES, sha256_of, source_entry  # noqa: E402

CURATION_DIR = Path(__file__).resolve().parent / "curation"
VARIANTS = {"es": "es-ES", "sv": "sv-SE"}
READERS = {"es": (elelex.read, True), "sv": (kelly.read, False)}


def build_document(language: str, source_file: Path, curation_file: Path, existing: dict | None, limit: int):
    """Build the document for one language. Returns (document, report lines)."""
    read, sum_frequencies = READERS[language]
    candidates, rejected = read(source_file)
    ranked, report = rank_candidates(
        candidates,
        curation.load(curation_file, language),
        limit=limit,
        sum_frequencies=sum_frequencies,
    )
    for _, reason in rejected:
        report.rejected[reason] += 1
    metadata = wishes.hints(existing or {})
    entries, messages = assign_ids(language, ranked, existing["entries"] if existing else [], metadata)
    document = {
        # A new file gets the current format; an existing one keeps its version (doc-7 F10 point 5).
        "formatVersion": existing["formatVersion"] if existing else validate.CURRENT_FORMAT_VERSION,
        "language": language,
        "variant": VARIANTS[language],
        "note": "Raw list built by tools/lexicon/build_raw.py (SG-10.3). Not for publication, see doc-6 Q5.",
        "sources": [source_entry(SOURCES[language])],
        "entries": entries,
    }
    if metadata:
        wishes.set_hints(document, metadata)
    return document, report.lines() + messages


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--data-dir", default=os.environ.get("SPRACHGARTEN_LEXICON_DIR"))
    parser.add_argument("--language", choices=sorted(SOURCES), action="append")
    parser.add_argument("--limit", type=int, default=DEFAULT_LIMIT, help="entries taken from the source")
    args = parser.parse_args(argv)
    if not args.data_dir:
        parser.error("--data-dir or SPRACHGARTEN_LEXICON_DIR is required")
    data_dir = Path(args.data_dir)
    failed = False
    for language in args.language or sorted(SOURCES):
        source = SOURCES[language]
        source_file = data_dir / "sources" / source.file_name
        out_file = data_dir / "lexicon" / f"{language}.json"
        try:
            if not source_file.is_file():
                raise BuildError(f"{source_file} missing, run fetch_sources.py first")
            if sha256_of(source_file) != source.sha256:
                raise BuildError(f"{source_file.name} differs from the pinned version, see sources.py")
            existing = json.loads(out_file.read_text(encoding="utf-8")) if out_file.is_file() else None
            document, report = build_document(
                language, source_file, CURATION_DIR / f"{language}.tsv", existing, args.limit
            )
            errors, warnings = validate.check(document)
            if errors:
                raise BuildError("invalid result:\n  " + "\n  ".join(errors[:20]))
        except BuildError as error:
            print(f"[{language}] error: {error}", file=sys.stderr)
            failed = True
            continue
        out_file.parent.mkdir(parents=True, exist_ok=True)
        out_file.write_text(json.dumps(document, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
        active = [e for e in document["entries"] if e["status"] != "deprecated"]
        summary = [
            f"Entries: {len(document['entries'])} ({len(active)} active), "
            f"phrases: {sum(e['kind'] == 'phrase' for e in active)}",
            *report,
            *warnings,
        ]
        (out_file.parent / f"{language}.report.txt").write_text("\n".join(summary) + "\n", encoding="utf-8")
        print(f"[{language}] wrote {out_file}")
        print("\n".join(f"  {line}" for line in summary))
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
