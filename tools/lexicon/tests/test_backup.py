"""Tests for the lexicon backup (SG-10.6), run with:

    python -m unittest discover -s tools/lexicon
"""

from __future__ import annotations

import datetime
import json
import tempfile
import unittest
import zipfile
from pathlib import Path

import backup

DAY = datetime.date(2026, 12, 3)


def write_lexicon(path: Path, entries: list[tuple[str, str, str]]) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    data = {
        "formatVersion": 1,
        "language": "es",
        "entries": [
            {"id": i, "status": "raw", "kind": "word", "lemma": lemma, "pos": pos} for i, lemma, pos in entries
        ],
    }
    path.write_text(json.dumps(data), encoding="utf-8")


class BackupTest(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.root = Path(self._tmp.name)
        self.data = self.root / "data"
        write_lexicon(self.data / "lexicon" / "es.json", [("es-000001", "de", "preposition"), ("es-000002", "casa", "noun")])
        (self.data / "lexicon" / "es.report.txt").write_text("report", encoding="utf-8")
        (self.data / "sources").mkdir()
        (self.data / "sources" / "ELELex.tsv").write_bytes(b"word\tfreq\nde\t1\n")

    def tearDown(self):
        self._tmp.cleanup()

    def test_round_trip_keeps_files_and_ids(self):
        archive = backup.create(self.data, self.data / backup.BACKUP_DIR, DAY)
        self.assertEqual(archive.name, "sprachgarten-lexikon-2026-12-03.zip")
        target = self.root / "restored"
        files = backup.restore(archive, target)
        self.assertEqual(
            files,
            ["LIZENZEN.md", "lexicon/es.json", "lexicon/es.report.txt", "sources/ELELex.tsv"],
        )
        self.assertEqual(
            backup.compare_ids(target, self.data),
            ["lexicon/es.json: 2 entries, IDs unchanged"],
        )
        self.assertTrue((self.data / backup.LICENSE_FILE).is_file())

    def test_backups_folder_is_not_archived_and_names_do_not_clash(self):
        first = backup.create(self.data, self.data / backup.BACKUP_DIR, DAY)
        second = backup.create(self.data, self.data / backup.BACKUP_DIR, DAY)
        self.assertEqual(second.name, "sprachgarten-lexikon-2026-12-03-2.zip")
        with zipfile.ZipFile(second) as handle:
            self.assertFalse(any(n.startswith("backups/") for n in handle.namelist()))
        self.assertTrue(first.is_file())

    def test_changed_id_is_reported(self):
        archive = backup.create(self.data, self.root / "out", DAY)
        target = self.root / "restored"
        backup.restore(archive, target)
        write_lexicon(self.data / "lexicon" / "es.json", [("es-000001", "de", "preposition"), ("es-000003", "casa", "noun")])
        with self.assertRaisesRegex(backup.BackupError, "2 entries differ"):
            backup.compare_ids(target, self.data)

    def test_corrupted_file_is_rejected(self):
        archive = backup.create(self.data, self.root / "out", DAY)
        broken = self.root / "broken.zip"
        with zipfile.ZipFile(archive) as source, zipfile.ZipFile(broken, "w") as copy:
            for name in source.namelist():
                content = source.read(name)
                copy.writestr(name, b"changed" if name == "sources/ELELex.tsv" else content)
        with self.assertRaisesRegex(backup.BackupError, "checksum mismatch: sources/ELELex.tsv"):
            backup.restore(broken, self.root / "restored")

    def test_file_missing_from_manifest_is_rejected(self):
        archive = backup.create(self.data, self.root / "out", DAY)
        with zipfile.ZipFile(archive, "a") as handle:
            handle.writestr("extra.txt", "x")
        with self.assertRaisesRegex(backup.BackupError, "not listed \\['extra.txt'\\]"):
            backup.restore(archive, self.root / "restored")

    def test_unsafe_path_is_rejected(self):
        archive = self.root / "evil.zip"
        with zipfile.ZipFile(archive, "w") as handle:
            handle.writestr(backup.MANIFEST, "")
            handle.writestr("../outside.txt", "x")
        with self.assertRaisesRegex(backup.BackupError, "unsafe path"):
            backup.restore(archive, self.root / "restored")
        self.assertFalse((self.root / "outside.txt").exists())

    def test_target_must_be_empty(self):
        archive = backup.create(self.data, self.root / "out", DAY)
        with self.assertRaisesRegex(backup.BackupError, "not empty"):
            backup.restore(archive, self.data)

    def test_empty_data_dir_is_rejected(self):
        empty = self.root / "empty"
        empty.mkdir()
        with self.assertRaisesRegex(backup.BackupError, "neither lexicon"):
            backup.create(empty, self.root / "out", DAY)


if __name__ == "__main__":
    unittest.main()
