"""Download the source files of the raw lists and checks into the private lexicon folder.

Usage:
    python tools/lexicon/fetch_sources.py --data-dir <folder>

Writes <folder>/sources/<file> and <folder>/sources/QUELLEN.md with licence and citation.
Files that are already present with the pinned checksum are not downloaded again. Check
the licence on the provider's page before the first download (doc-6).
"""

from __future__ import annotations

import argparse
import os
import sys
import urllib.request
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

from lexicon_tools.sources import CHECK_SOURCES, SOURCES, sha256_of  # noqa: E402

ALL_SOURCES = (*SOURCES.values(), *CHECK_SOURCES.values())


def sources_notice() -> str:
    lines = [
        "# Quellen der Lexikon-Daten",
        "",
        "Diese Dateien sind privat abgelegt (doc-6 Q5) und kommen nicht ins öffentliche Repository.",
        "Bei Weitergabe der Daten oder abgeleiteter Daten gelten die Lizenzen unten.",
        "",
    ]
    for source in ALL_SOURCES:
        lines += [
            f"## {source.name} ({source.language})",
            "",
            f"- Datei: `{source.file_name}`, SHA-256 `{source.sha256}`",
            f"- Download: <{source.url}>",
            f"- Seite: <{source.page}>",
            f"- Lizenz: {source.license}",
            f"- Zitat: {source.citation}",
            "",
        ]
    return "\n".join(lines)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--data-dir", default=os.environ.get("SPRACHGARTEN_LEXICON_DIR"))
    args = parser.parse_args(argv)
    if not args.data_dir:
        parser.error("--data-dir or SPRACHGARTEN_LEXICON_DIR is required")
    target = Path(args.data_dir) / "sources"
    target.mkdir(parents=True, exist_ok=True)
    failed = False
    for source in ALL_SOURCES:
        path = target / source.file_name
        if path.is_file() and sha256_of(path) == source.sha256:
            print(f"{source.file_name}: present")
            continue
        request = urllib.request.Request(source.url, headers={"User-Agent": "lexicon-tools"})
        with urllib.request.urlopen(request, timeout=60) as response:
            path.write_bytes(response.read())
        if sha256_of(path) != source.sha256:
            print(f"{source.file_name}: downloaded, but the checksum differs from sources.py", file=sys.stderr)
            failed = True
        else:
            print(f"{source.file_name}: downloaded")
    (target / "QUELLEN.md").write_text(sources_notice(), encoding="utf-8")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
