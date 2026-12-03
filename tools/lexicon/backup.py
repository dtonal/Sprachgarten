"""Back up and restore the private lexicon folder (SG-10.6).

Usage:
    python tools/lexicon/backup.py create --data-dir <folder> [--output-dir <folder>]
    python tools/lexicon/backup.py restore --archive <zip> --target <folder> [--compare-with <folder>]

create copies LIZENZEN.md into the data folder and writes a zip archive with all files of the
folder and a manifest of their SHA-256 checksums. The default output folder is
<data folder>/backups, which is itself left out of the archive. Upload the archive to the
private backup location (doc-6 Q5).

restore unpacks an archive into an empty folder and checks every file against the manifest.
With --compare-with it also checks that the lexicon files in the archive have the same entry
IDs as the given folder, so a restore never changes the IDs the learner database refers to.
"""

from __future__ import annotations

import argparse
import datetime
import json
import os
import shutil
import sys
import zipfile
from pathlib import Path, PurePosixPath

sys.path.insert(0, str(Path(__file__).resolve().parent))

from lexicon_tools.sources import sha256_of  # noqa: E402

MANIFEST = "MANIFEST.sha256"
LICENSE_FILE = "LIZENZEN.md"
BACKUP_DIR = "backups"
LICENSE_TEMPLATE = Path(__file__).resolve().parent / LICENSE_FILE


class BackupError(Exception):
    pass


def data_files(data_dir: Path) -> list[Path]:
    """All files to back up, relative to data_dir, sorted, without the backups folder."""
    files = []
    for path in sorted(data_dir.rglob("*")):
        relative = path.relative_to(data_dir)
        if not path.is_file() or relative.parts[0] == BACKUP_DIR or relative.as_posix() == MANIFEST:
            continue
        files.append(relative)
    return files


def manifest_text(data_dir: Path, files: list[Path]) -> str:
    return "".join(f"{sha256_of(data_dir / f)}  {f.as_posix()}\n" for f in files)


def parse_manifest(text: str) -> dict[str, str]:
    result = {}
    for line in text.splitlines():
        if not line.strip():
            continue
        digest, _, name = line.partition("  ")
        if len(digest) != 64 or not name:
            raise BackupError(f"invalid manifest line: {line!r}")
        result[name] = digest
    return result


def create(data_dir: Path, output_dir: Path, today: datetime.date | None = None) -> Path:
    if not (data_dir / "lexicon").is_dir() and not (data_dir / "sources").is_dir():
        raise BackupError(f"{data_dir} contains neither lexicon/ nor sources/")
    shutil.copyfile(LICENSE_TEMPLATE, data_dir / LICENSE_FILE)
    files = data_files(data_dir)
    stamp = (today or datetime.date.today()).isoformat()
    output_dir.mkdir(parents=True, exist_ok=True)
    archive = output_dir / f"sprachgarten-lexikon-{stamp}.zip"
    counter = 2
    while archive.exists():
        archive = output_dir / f"sprachgarten-lexikon-{stamp}-{counter}.zip"
        counter += 1
    with zipfile.ZipFile(archive, "w", compression=zipfile.ZIP_DEFLATED) as handle:
        for relative in files:
            handle.write(data_dir / relative, relative.as_posix())
        handle.writestr(MANIFEST, manifest_text(data_dir, files))
    return archive


def safe_name(name: str) -> bool:
    path = PurePosixPath(name)
    return not path.is_absolute() and ".." not in path.parts and ":" not in name


def restore(archive: Path, target: Path) -> list[str]:
    """Unpack archive into target and verify it. Returns the restored file names."""
    if target.exists() and any(target.iterdir()):
        raise BackupError(f"target {target} is not empty")
    with zipfile.ZipFile(archive) as handle:
        names = handle.namelist()
        if MANIFEST not in names:
            raise BackupError(f"{archive} has no {MANIFEST}")
        for name in names:
            if not safe_name(name):
                raise BackupError(f"unsafe path in archive: {name}")
        manifest = parse_manifest(handle.read(MANIFEST).decode("utf-8"))
        target.mkdir(parents=True, exist_ok=True)
        handle.extractall(target)
    files = {name for name in names if name != MANIFEST and not name.endswith("/")}
    if files != set(manifest):
        missing = sorted(set(manifest) - files)
        extra = sorted(files - set(manifest))
        raise BackupError(f"archive does not match manifest, missing {missing}, not listed {extra}")
    for name, digest in manifest.items():
        if sha256_of(target / name) != digest:
            raise BackupError(f"checksum mismatch: {name}")
    if LICENSE_FILE not in manifest:
        raise BackupError(f"{LICENSE_FILE} is missing in the archive")
    return sorted(files)


def entry_ids(path: Path) -> dict[str, tuple]:
    """Map entry ID to (kind, lemma, pos, status) for a lexicon file."""
    data = json.loads(path.read_text(encoding="utf-8"))
    return {e["id"]: (e.get("kind"), e.get("lemma"), e.get("pos"), e.get("status")) for e in data["entries"]}


def compare_ids(restored: Path, reference: Path) -> list[str]:
    """Return a report line per lexicon file. Raises if IDs differ."""
    lexicon_files = sorted(p.name for p in (reference / "lexicon").glob("*.json"))
    if not lexicon_files:
        raise BackupError(f"no lexicon files in {reference / 'lexicon'}")
    report = []
    for name in lexicon_files:
        restored_file = restored / "lexicon" / name
        if not restored_file.is_file():
            raise BackupError(f"lexicon/{name} is missing in the restored data")
        expected = entry_ids(reference / "lexicon" / name)
        actual = entry_ids(restored_file)
        if expected != actual:
            changed = sorted(i for i in expected.keys() | actual.keys() if expected.get(i) != actual.get(i))
            raise BackupError(f"lexicon/{name}: {len(changed)} entries differ, e.g. {changed[:5]}")
        report.append(f"lexicon/{name}: {len(actual)} entries, IDs unchanged")
    return report


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    commands = parser.add_subparsers(dest="command", required=True)
    create_cmd = commands.add_parser("create", help="write a backup archive")
    create_cmd.add_argument("--data-dir", default=os.environ.get("SPRACHGARTEN_LEXICON_DIR"))
    create_cmd.add_argument("--output-dir", help="default: <data-dir>/backups")
    restore_cmd = commands.add_parser("restore", help="unpack and verify a backup archive")
    restore_cmd.add_argument("--archive", required=True)
    restore_cmd.add_argument("--target", required=True)
    restore_cmd.add_argument("--compare-with", help="data folder whose entry IDs must match")
    args = parser.parse_args(argv)

    try:
        if args.command == "create":
            if not args.data_dir:
                parser.error("--data-dir or SPRACHGARTEN_LEXICON_DIR is required")
            data_dir = Path(args.data_dir)
            output_dir = Path(args.output_dir) if args.output_dir else data_dir / BACKUP_DIR
            archive = create(data_dir, output_dir)
            print(f"{archive}")
            print(f"SHA-256 {sha256_of(archive)}")
        else:
            target = Path(args.target)
            files = restore(Path(args.archive), target)
            print(f"{len(files)} files restored to {target}, checksums match the manifest")
            if args.compare_with:
                for line in compare_ids(target, Path(args.compare_with)):
                    print(line)
    except BackupError as error:
        print(f"error: {error}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
