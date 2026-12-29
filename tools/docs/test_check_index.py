import os
import sys
import tempfile
import unittest

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

import check_index  # noqa: E402

GOOD = """---
id: doc-99
---
# Title

*Status line*

<!-- INDEX:BEGIN -->
**Index**

- **R1** – first — what R1 says
- **R2** Status — what R2 says
  - **R2.1** Pausieren und Sperren (SG-75) — pause and block
- Bewusst vertagt — postponed topics
- **1.** Einführung — arc42 style
<!-- INDEX:END -->

Intro.

## R1 – – first

Text.

```python
## not a heading
```

## R2 – Status

### R2.1 Pausieren und Sperren (SG-75)

#### Deep heading is ignored

## Bewusst vertagt

## 1. Einführung
"""


def write(directory: str, name: str, content: str) -> str:
    path = os.path.join(directory, name)
    with open(path, "w", encoding="utf-8") as handle:
        handle.write(content)
    return path


class HeadingTest(unittest.TestCase):
    def test_parses_ids_of_all_styles(self):
        self.assertEqual(
            check_index.parse_heading(2, "R5 – Status"), check_index.Section(2, "R5", "Status")
        )
        self.assertEqual(
            check_index.parse_heading(3, "G9.1 Stufen"), check_index.Section(3, "G9.1", "Stufen")
        )
        self.assertEqual(
            check_index.parse_heading(3, "5.3 Ebene 3: `core.data`"),
            check_index.Section(3, "5.3", "Ebene 3: `core.data`"),
        )
        self.assertEqual(
            check_index.parse_heading(2, "1. Vision"), check_index.Section(2, "1", "Vision")
        )
        self.assertEqual(
            check_index.parse_heading(2, "Bewusst vertagt"),
            check_index.Section(2, None, "Bewusst vertagt"),
        )


class CheckDocumentTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)

    def check(self, content: str) -> list[str]:
        return check_index.check_document(write(self.tmp.name, "doc.md", content))

    def test_matching_index_passes(self):
        self.assertEqual(self.check(GOOD), [])

    def test_missing_index_fails(self):
        content = GOOD.split("<!-- INDEX:BEGIN -->")[0] + "## R1 – first\n"
        self.assertTrue(self.check(content))

    def test_changed_title_fails(self):
        errors = self.check(GOOD.replace("## R2 – Status", "## R2 – Zustand"))
        self.assertEqual(len(errors), 1)
        self.assertIn("R2 Status", errors[0])

    def test_missing_entry_fails(self):
        content = GOOD.replace("- Bewusst vertagt — postponed topics\n", "")
        self.assertTrue(self.check(content))

    def test_extra_entry_fails(self):
        content = GOOD.replace(
            "<!-- INDEX:END -->", "- **R9** Ghost — not in the document\n<!-- INDEX:END -->"
        )
        self.assertTrue(self.check(content))

    def test_wrong_level_fails(self):
        content = GOOD.replace("  - **R2.1**", "- **R2.1**")
        self.assertTrue(self.check(content))

    def test_empty_summary_fails(self):
        content = GOOD.replace(" — what R2 says", " — ")
        self.assertTrue(self.check(content))

    def test_missing_separator_fails(self):
        content = GOOD.replace(" — what R2 says", "")
        self.assertTrue(self.check(content))

    def test_tab_indent_fails_without_crash(self):
        content = GOOD.replace("  - **R2.1**", "\t- **R2.1**")
        self.assertTrue(self.check(content))

    def test_heading_in_code_fence_before_index_is_ignored(self):
        content = GOOD.replace("*Status line*", "*Status line*\n\n```\n## not a heading\n```")
        self.assertEqual(self.check(content), [])

    def test_index_after_first_heading_fails(self):
        start = GOOD.index("<!-- INDEX:BEGIN -->")
        end = GOOD.index("<!-- INDEX:END -->") + len("<!-- INDEX:END -->")
        block = GOOD[start:end]
        content = GOOD[:start] + GOOD[end:].replace("## R2 – Status", block + "\n\n## R2 – Status")
        self.assertTrue(self.check(content))


class DocumentsToCheckTest(unittest.TestCase):
    def test_only_large_markdown_files(self):
        with tempfile.TemporaryDirectory() as directory:
            write(directory, "small.md", "# x\n")
            large = write(directory, "large.md", "x" * (check_index.SIZE_LIMIT + 1))
            write(directory, "large.txt", "x" * (check_index.SIZE_LIMIT + 1))
            self.assertEqual(check_index.documents_to_check(directory), [large])

    def test_size_ignores_carriage_returns(self):
        with tempfile.TemporaryDirectory() as directory:
            path = os.path.join(directory, "crlf.md")
            with open(path, "wb") as handle:
                handle.write(b"x\r\n" * (check_index.SIZE_LIMIT // 2))
            self.assertEqual(check_index.size_with_lf(path), check_index.SIZE_LIMIT)
            self.assertEqual(check_index.documents_to_check(directory), [])


class RepositoryTest(unittest.TestCase):
    """Runs the check against the real concept documents, so CI fails on drift."""

    def test_concept_documents_have_matching_index(self):
        directory = check_index.DEFAULT_DIR
        self.assertTrue(check_index.documents_to_check(directory))
        errors = []
        for path in check_index.documents_to_check(directory):
            errors += [f"{os.path.basename(path)}: {e}" for e in check_index.check_document(path)]
        self.assertEqual(errors, [], "\n".join(errors))


if __name__ == "__main__":
    unittest.main()
