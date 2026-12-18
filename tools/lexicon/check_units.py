"""Report on form tables and unit labels before a build (SG-58, doc-11 G12, G15.2).

Usage:
    python tools/lexicon/check_units.py --data-dir <folder> [--forms-out <file>]
    python tools/lexicon/check_units.py --test-lexicon [--jehle <csv>]

For every language with a grammar catalog and form rules (currently es) the script

- generates the form tables from `inflection` and checks the patterns (P12),
- cross-checks the labels of all sentences: lexicon examples, card examples and sentences per
  unit (P11, errors for strict units, warnings for the manual sample),
- compares the verb tables with Fred Jehle's verb database (P13, warnings) and lists the verbs it
  lacks. The database is <folder>/sources/jehle_verb_database.csv (fetch_sources.py); with
  --test-lexicon only if --jehle names it,
- counts the sentences per unit and the share usable along the progression (doc-11 G5).

With --data-dir the report goes to <folder>/lexicon/<language>.units-report.txt; it quotes the
sentences and therefore stays in the private storage (doc-6 Q5). --forms-out writes the generated
tables as a form-table file for inspection. Exit code 1 if there are errors, else 0.
"""

from __future__ import annotations

import argparse
import json
import os
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

import build_db  # noqa: E402
from lexicon_tools import coverage, es_jehle, grammar, validate  # noqa: E402
from lexicon_tools.model import BuildError  # noqa: E402
from lexicon_tools.sources import CHECK_SOURCES  # noqa: E402

VERB_DATABASE = CHECK_SOURCES["es-verbs"].file_name


def report(document: dict, grammar_input: grammar.GrammarInput, verb_database: Path | None) -> tuple[list[str], int]:
    """Report lines and the number of errors for one language."""
    language = document["language"]
    catalog = grammar_input.catalogs[language]
    catalog_errors = grammar.check_catalog(catalog, None)
    if catalog_errors:
        return ["Catalog errors, nothing else checked:", *catalog_errors], len(catalog_errors)
    grammar_file = grammar_input.grammars.get(language)
    grammar_errors = grammar.check_grammar(grammar_file, catalog)[0] if grammar_file else []
    if grammar_errors:
        return ["Grammar file errors, nothing else checked:", *grammar_errors], len(grammar_errors)
    tables, form_errors, form_warnings = grammar.generate_form_tables(document)
    grammar_input.form_tables[language] = tables
    label_errors, label_warnings = grammar.check_labels(document, grammar_input, catalog)
    lines = [
        f"[{language}] form tables: {len(tables['entries'])}, sentences checked against the labels",
        "",
        f"P12 errors ({len(form_errors)}):",
        *[f"  {e}" for e in form_errors],
        f"Form warnings ({len(form_warnings)}):",
        *[f"  {w}" for w in form_warnings],
        f"P11 errors ({len(label_errors)}):",
        *[f"  {e}" for e in label_errors],
        f"P11 warnings ({len(label_warnings)}):",
        *[f"  {w}" for w in label_warnings],
    ]
    if verb_database is None:
        lines.append("P13: no verb database given, comparison skipped")
    else:
        by_id = {e["id"]: e for e in document["entries"]}
        verbs = [
            (entry_id, by_id[entry_id]["lemma"], {cell: value["form"] for cell, value in cells.items()})
            for entry_id, cells in sorted(tables["entries"].items())
            if by_id[entry_id].get("pos") == "verb"
        ]
        comparison = es_jehle.compare(verbs, es_jehle.read_reference(verb_database))
        lines += [
            f"P13 warnings ({len(comparison.warnings)}, {comparison.compared} verbs compared):",
            *[f"  {w}" for w in comparison.warnings],
            f"Verbs missing in the verb database, for the manual sample ({len(comparison.missing)}):",
            *[f"  {m}" for m in comparison.missing],
        ]
    lines += ["", *coverage.coverage(document, catalog).lines()]
    return lines, len(form_errors) + len(label_errors)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    source = parser.add_mutually_exclusive_group()
    source.add_argument("--data-dir", default=os.environ.get("SPRACHGARTEN_LEXICON_DIR"))
    source.add_argument("--test-lexicon", action="store_true", help="check the test lexicon of the repository")
    parser.add_argument("--jehle", type=Path, help=f"verb database, default <data-dir>/sources/{VERB_DATABASE}")
    parser.add_argument("--forms-out", type=Path, help="write the generated form tables of es to this file")
    args = parser.parse_args(argv)
    if args.test_lexicon:
        lexicon_dir, grammar_dir, report_dir = build_db.TEST_LEXICON_DIR, build_db.TEST_LEXICON_DIR / "grammar", None
        verb_database = args.jehle
    elif args.data_dir:
        data_dir = Path(args.data_dir)
        lexicon_dir, grammar_dir, report_dir = data_dir / "lexicon", data_dir / "grammar", data_dir / "lexicon"
        verb_database = args.jehle or data_dir / "sources" / VERB_DATABASE
        if not verb_database.is_file():
            print(f"note: {verb_database} not found, run fetch_sources.py; P13 skipped", file=sys.stderr)
            verb_database = None
    else:
        parser.error("--data-dir, SPRACHGARTEN_LEXICON_DIR or --test-lexicon is required")
    try:
        _, documents, grammar_input = build_db.read_input(lexicon_dir, grammar_dir)
        errors = 0
        for document in documents:
            language = document["language"]
            if language not in grammar_input.catalogs or language not in grammar.FORM_RULES:
                continue
            schema_errors, _ = validate.check(document)
            if schema_errors:
                print(f"[{language}] invalid lexicon file:", *schema_errors[:20], sep="\n  ", file=sys.stderr)
                errors += len(schema_errors)
                continue
            lines, count = report(document, grammar_input, verb_database)
            errors += count
            text = "\n".join(lines) + "\n"
            if report_dir is None:
                print(text, end="")
            else:
                path = report_dir / f"{language}.units-report.txt"
                path.write_text(text, encoding="utf-8")
                print(f"[{language}] {count} errors, report in {path}")
            if args.forms_out and language == "es":
                args.forms_out.write_text(
                    json.dumps(grammar_input.form_tables[language], ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
                )
    except BuildError as error:
        print(f"error: {error}", file=sys.stderr)
        return 1
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())
