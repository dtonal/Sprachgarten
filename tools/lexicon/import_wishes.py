"""Import one or more app exports into a private raw list (SG-96)."""

import argparse
import json
import sys
from pathlib import Path
from tempfile import NamedTemporaryFile

from lexicon_tools import validate, wishes


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--data-dir", type=Path, required=True)
    parser.add_argument("exports", type=Path, nargs="+")
    args = parser.parse_args(argv)
    try:
        language, merged = wishes.read_exports(args.exports)
        target = args.data_dir / "lexicon" / f"{language}.json"
        document = json.loads(target.read_text(encoding="utf-8"))
        errors, _ = validate.check(document)
        if errors or document["language"] != language:
            raise ValueError(errors[0] if errors else "wrong raw list language")
        skipped = wishes.append_wishes(document, merged)
        errors, warnings = validate.check(document)
        if errors:
            raise ValueError(errors[0])
        for warning in warnings:
            print(warning, file=sys.stderr)
        added = len(merged) - len(skipped)
        if added:
            with NamedTemporaryFile("w", dir=target.parent, encoding="utf-8", delete=False) as out:
                json.dump(document, out, ensure_ascii=False, indent=2)
                out.write("\n")
            Path(out.name).replace(target)
        for lemma, pos in skipped:
            print(f"Skipped existing entry: {lemma} ({pos})")
        print(f"Added {added}, skipped {len(skipped)}")
        return 0
    except (OSError, ValueError) as exc:
        print(f"Import failed: {exc}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    sys.exit(main())
