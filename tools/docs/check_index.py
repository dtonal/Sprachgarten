"""Checks the section index at the top of large concept documents (SG-151).

Every concept document under backlog/docs/konzept/ larger than SIZE_LIMIT bytes
must carry an index between INDEX_BEGIN and INDEX_END. The index lists every
level-2 and level-3 heading of the document, in order, one line each:

    - **R5** Status — short content
      - **R5.1** Pausieren und Sperren (SG-75) — short content

Level-3 headings are indented by two spaces. Headings without an ID are listed
without the bold part. The text between the ID and " — " must equal the heading
title exactly, so the index cannot drift from the document.

Usage: python tools/docs/check_index.py [directory]
"""

import os
import re
import sys
from dataclasses import dataclass

SIZE_LIMIT = 20 * 1024
INDEX_BEGIN = "<!-- INDEX:BEGIN -->"
INDEX_END = "<!-- INDEX:END -->"
SEPARATOR = " — "
DEFAULT_DIR = os.path.join(
    os.path.dirname(os.path.abspath(__file__)), "..", "..", "backlog", "docs", "konzept"
)

# "R5.1", "E20", "G9.1", "Q1" or arc42 numbers such as "1", "1.1", "10.2".
_ID = r"(?:[A-Z]\d+(?:\.\d+)*|\d+(?:\.\d+)*)"
_HEADING = re.compile(r"^(#{2,3}) (.+?)\s*$")
_HEADING_ID = re.compile(rf"^({_ID})(?:\.| –)? (.+)$")
_ENTRY = re.compile(r"^( *)- (?:\*\*(" + _ID + r")\.?\*\* )?(.+)$")


@dataclass(frozen=True)
class Section:
    level: int
    section_id: str | None
    title: str

    def describe(self) -> str:
        prefix = f"{self.section_id} " if self.section_id else ""
        return f"{'#' * self.level} {prefix}{self.title}"


def parse_heading(level: int, text: str) -> Section:
    match = _HEADING_ID.match(text)
    if match:
        return Section(level, match.group(1), match.group(2))
    return Section(level, None, text)


def headings(lines: list[str]) -> list[Section]:
    """Level-2 and level-3 headings outside code fences and outside the index."""
    result = []
    in_fence = False
    in_index = False
    for line in lines:
        stripped = line.strip()
        if stripped.startswith("```"):
            in_fence = not in_fence
            continue
        if in_fence:
            continue
        if stripped == INDEX_BEGIN:
            in_index = True
            continue
        if stripped == INDEX_END:
            in_index = False
            continue
        if in_index:
            continue
        match = _HEADING.match(line)
        if match:
            result.append(parse_heading(len(match.group(1)), match.group(2)))
    return result


def first_heading_line(lines: list[str]) -> int:
    """Line number (from 0) of the first level-2 or level-3 heading outside code fences."""
    in_fence = False
    for number, line in enumerate(lines):
        if line.strip().startswith("```"):
            in_fence = not in_fence
        elif not in_fence and _HEADING.match(line):
            return number
    return len(lines)


def index_entries(lines: list[str]) -> tuple[list[Section], list[str]]:
    """Parses the index block. Returns the entries and any format errors."""
    stripped = [line.strip() for line in lines]
    if stripped.count(INDEX_BEGIN) != 1 or stripped.count(INDEX_END) != 1:
        return [], [f"index markers {INDEX_BEGIN} and {INDEX_END} must appear exactly once"]
    begin = stripped.index(INDEX_BEGIN)
    end = stripped.index(INDEX_END)
    if end < begin:
        return [], ["index end marker comes before the begin marker"]
    first_heading = first_heading_line(lines)
    errors = []
    if begin > first_heading:
        errors.append("the index must come before the first level-2 heading")
    entries = []
    for number, line in enumerate(lines[begin + 1 : end], start=begin + 2):
        if not line.strip().startswith("- "):
            continue
        match = _ENTRY.match(line)
        if match is None:
            errors.append(f"line {number}: indent with spaces, not tabs")
            continue
        indent, section_id, rest = match.group(1), match.group(2), match.group(3)
        if SEPARATOR not in rest:
            errors.append(f"line {number}: entry needs '{SEPARATOR.strip()}' and a short content")
            continue
        title, summary = rest.split(SEPARATOR, 1)
        if not summary.strip():
            errors.append(f"line {number}: short content is empty")
        if indent not in ("", "  "):
            errors.append(f"line {number}: indent with zero or two spaces")
            continue
        entries.append(Section(2 if indent == "" else 3, section_id, title))
    return entries, errors


def check_document(path: str) -> list[str]:
    with open(path, encoding="utf-8") as handle:
        lines = handle.read().splitlines()
    entries, errors = index_entries(lines)
    if errors and not entries:
        return errors
    expected = headings(lines)
    for position in range(max(len(expected), len(entries))):
        want = expected[position] if position < len(expected) else None
        got = entries[position] if position < len(entries) else None
        if want != got:
            errors.append(
                f"index entry {position + 1}: expected "
                f"{want.describe() if want else 'no further entry'}, found "
                f"{got.describe() if got else 'nothing'}"
            )
            break
    return errors


def size_with_lf(path: str) -> int:
    """Size in bytes with LF line endings, so Windows and CI agree near the limit."""
    with open(path, "rb") as handle:
        return len(handle.read().replace(b"\r\n", b"\n"))


def documents_to_check(directory: str) -> list[str]:
    names = sorted(name for name in os.listdir(directory) if name.endswith(".md"))
    paths = [os.path.join(directory, name) for name in names]
    return [path for path in paths if size_with_lf(path) > SIZE_LIMIT]


def main(argv: list[str]) -> int:
    directory = argv[1] if len(argv) > 1 else DEFAULT_DIR
    failures = 0
    for path in documents_to_check(directory):
        for error in check_document(path):
            print(f"{os.path.basename(path)}: {error}")
            failures += 1
    return 1 if failures else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
