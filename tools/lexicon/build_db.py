"""Build the lexicon database of the app from exchange-format files (SG-10.5, doc-3 E8).

Usage:
    python tools/lexicon/build_db.py --data-dir <folder> --version <n>
    python tools/lexicon/build_db.py --test-lexicon --version <n>

--data-dir reads <folder>/lexicon/es.json and sv.json (whichever exist) and writes
<folder>/app-assets/lexicon/lexicon.db; the folder may also be given in the environment
variable SPRACHGARTEN_LEXICON_DIR. --test-lexicon reads tools/lexicon/testlexicon/ and writes
the asset in the repository, app/testlexicon-assets/lexicon/lexicon.db.

--version is the lexicon version (doc-3 E7) and must be higher than that of an existing output
file. The input is checked first; on any error nothing is written. See tools/lexicon/README.md.
"""

from __future__ import annotations

import argparse
import os
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))

from lexicon_tools import database  # noqa: E402
from lexicon_tools.model import BuildError  # noqa: E402

LANGUAGES = ("es", "sv")
ASSET = Path("lexicon") / "lexicon.db"
TEST_LEXICON_DIR = Path(__file__).resolve().parent / "testlexicon"
TEST_LEXICON_ASSETS = database.REPO_ROOT / "app" / "testlexicon-assets"


def input_files(directory: Path) -> list[Path]:
    """The exchange-format files of all languages in `directory`."""
    files = [directory / f"{language}.json" for language in LANGUAGES if (directory / f"{language}.json").is_file()]
    if not files:
        raise BuildError(f"no {' or '.join(f'{lang}.json' for lang in LANGUAGES)} in {directory}")
    return files


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    source = parser.add_mutually_exclusive_group()
    source.add_argument("--data-dir", default=os.environ.get("SPRACHGARTEN_LEXICON_DIR"))
    source.add_argument("--test-lexicon", action="store_true", help="build the test lexicon of the repository")
    parser.add_argument("--version", type=int, required=True, help="lexicon version, higher than the last build")
    args = parser.parse_args(argv)
    if args.test_lexicon:
        input_dir, output = TEST_LEXICON_DIR, TEST_LEXICON_ASSETS / ASSET
    elif args.data_dir:
        input_dir, output = Path(args.data_dir) / "lexicon", Path(args.data_dir) / "app-assets" / ASSET
    else:
        parser.error("--data-dir, SPRACHGARTEN_LEXICON_DIR or --test-lexicon is required")
    try:
        files = input_files(input_dir)
        result = database.build(database.read_documents(files), output, args.version)
    except BuildError as error:
        print(f"error: {error}", file=sys.stderr)
        return 1
    print(f"wrote {output} from {', '.join(f.name for f in files)}")
    print("\n".join(f"  {line}" for line in result.lines()))
    return 0


if __name__ == "__main__":
    sys.exit(main())
