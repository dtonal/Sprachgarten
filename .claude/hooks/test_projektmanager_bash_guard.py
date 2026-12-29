"""Tests for projektmanager_bash_guard. Run: python -m unittest discover -s .claude/hooks"""

import os
import tempfile
import unittest

from projektmanager_bash_guard import BLOCKED_MESSAGE, PYTHON_TEST_COMMANDS, is_allowed, native_path

ALLOWED = [
    "git status",
    "git diff main...HEAD --stat",
    "git log --oneline -5",
    "git show HEAD:CLAUDE.md",
    "git merge-base main HEAD",
    "git branch --show-current",
    "gh pr view 5",
    "gh pr checks",
    "./gradlew testDebugUnitTest spotlessCheck --console=plain",
    "backlog task view 29 --plain",
    "backlog task list --plain",
    "backlog doc view doc-5",
    "backlog search review",
    "backlog task edit 29 --append-notes '### Review SG-29 (Projektmanager)\n\n| K4 `./gradlew lint` | entfällt |\nKosten $0\n\nREVIEW-ERGEBNIS: BESTANDEN'",
    "backlog task edit SG-10.1 --append-notes 'Text mit | Pipe; und > im Zitat'",
    "pwd",
    "python -m unittest discover -s .claude/hooks",
    "python -m unittest discover -s tools/lexicon",
    "python -B -m unittest discover -s .codex/hooks",
    "python -B -m unittest discover -s tools/task",
    "python -B -m unittest discover -s tools/docs",
]

BLOCKED = [
    "rm -rf app",
    "git checkout main",
    "git commit -m x",
    "git push",
    "git branch -D sg-1",
    "git diff --output=CLAUDE.md",
    "git -C .. status",
    "git status; rm -rf app",
    "git status && git push",
    "git log | tee out.txt",
    "git show HEAD > CLAUDE.md",
    "git diff $(rm -rf app)",
    "git diff `rm -rf app`",
    "git status\nrm -rf app",
    "git status\\\nrm -rf app",
    'backlog task edit 29 --append-notes "$(rm -rf app)"',
    'backlog task edit 29 --append-notes "zeile\nrm -rf app"',
    "backlog task edit 29 --append-notes 'a'\nrm -rf app",
    "gh pr merge 5",
    "gh pr review 5 --approve",
    "gh api repos",
    "./gradlew spotlessApply",
    "./gradlew -I evil.gradle lint",
    "backlog task edit 29 -s Done",
    "backlog task edit 29 --append-notes 'a' --check-ac 1",
    "backlog task edit 29 --notes 'replaced'",
    "backlog task create 'neu'",
    "python -c 'print(1)'",
    "python -m unittest discover -s app",
    "python -m unittest discover -s tools",
    "python -B -m unittest discover -s .codex",
    "python -B -c 'print(1)'",
    "python -B -m unittest discover -s .codex/hooks -p '*.py'",
    "python -m unittest discover -s tools/docs",
    "python -B -m unittest discover -s tools/docs -p '*.py'",
    "python -B tools/docs/check_index.py",
    "echo hi > file",
    "",
    "git status 'unterminated",
]


REVIEW = "backlog task edit 35 --append-notes 'REVIEW-ERGEBNIS: BESTANDEN'"

# Read-only commands that may follow the `cd <worktree> &&` prefix ({wt} is replaced).
ALLOWED_IN_WORKTREE = [
    "cd {wt} && git status",
    "cd {wt} && git diff main...HEAD --stat",
    "cd {wt} && ./gradlew assembleDebug testDebugUnitTest --console=plain",
    "cd {wt} && python -m unittest discover -s tools/lexicon",
    "cd {wt} && python -m unittest discover -s .claude/hooks",
    "cd {wt} && python -B -m unittest discover -s .codex/hooks",
    "cd {wt} && python -B -m unittest discover -s tools/docs",
    "cd {wt} && backlog task view 35 --plain",
    "cd {wt} && " + REVIEW,
    "cd '{wt}' && git log --oneline -3",
]

BLOCKED_IN_WORKTREE = [
    "cd {wt}",
    "cd {wt} && git status && git push",
    "cd {wt} && git status; rm -rf app",
    "cd {wt}; git status",
    "cd {wt} || git status",
    "cd {wt} && git commit -m x",
    "cd {wt} && cd {main} && git status",
    "cd {wt} && git show HEAD > CLAUDE.md",
    "cd {wt} && rm -rf app",
    "cd {main} && git status",
    "cd {main} && " + REVIEW,
    "cd {other} && git status",
    "cd {plain} && git status",
    "cd {wt}/app && git status",
    "cd {wt}/.. && git status",
    "cd && git status",
    "git status && cd {wt}",
]


class GuardTest(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        root = os.path.realpath(tmp.name)
        self.main = os.path.join(root, "Sprachgarten")
        self.wt = os.path.join(root, "Sprachgarten-worktrees", "sg-35-test")
        # A linked worktree outside the worktrees folder, and a folder without `.git`.
        self.other = os.path.join(root, "elsewhere", "sg-35-test")
        self.plain = os.path.join(root, "Sprachgarten-worktrees", "not-a-worktree")
        os.makedirs(os.path.join(self.main, ".git"))
        os.makedirs(os.path.join(self.wt, "app"))
        os.makedirs(self.other)
        os.makedirs(self.plain)
        for linked in (self.wt, self.other):
            with open(os.path.join(linked, ".git"), "w", encoding="utf-8") as git_file:
                git_file.write("gitdir: somewhere\n")

    def fill(self, command):
        paths = {"wt": self.wt, "main": self.main, "other": self.other, "plain": self.plain}
        return command.format(**{key: value.replace("\\", "/") for key, value in paths.items()})

    def test_allowed_commands(self):
        for command in ALLOWED:
            with self.subTest(command=command):
                self.assertTrue(is_allowed(command, cwd=self.wt))

    def test_blocked_commands(self):
        for command in BLOCKED:
            with self.subTest(command=command):
                self.assertFalse(is_allowed(command, cwd=self.wt))

    def test_allowed_with_worktree_prefix_from_main_folder(self):
        for command in ALLOWED_IN_WORKTREE:
            with self.subTest(command=command):
                self.assertTrue(is_allowed(self.fill(command), cwd=self.main))

    def test_blocked_with_worktree_prefix(self):
        for command in BLOCKED_IN_WORKTREE:
            with self.subTest(command=command):
                self.assertFalse(is_allowed(self.fill(command), cwd=self.main))

    def test_relative_worktree_path_from_main_folder(self):
        command = "cd ../Sprachgarten-worktrees/sg-35-test && " + REVIEW
        self.assertTrue(is_allowed(command, cwd=self.main))

    def test_review_not_written_in_main_folder(self):
        self.assertFalse(is_allowed(REVIEW, cwd=self.main))
        self.assertTrue(is_allowed("git status", cwd=self.main))
        self.assertTrue(is_allowed("backlog task view 35 --plain", cwd=self.main))

    def test_blocked_message_names_every_test_directory(self):
        for command in PYTHON_TEST_COMMANDS:
            with self.subTest(directory=command[-1]):
                self.assertIn("-s " + command[-1], BLOCKED_MESSAGE)
        self.assertIn("python -B -m unittest discover -s .codex/hooks, -s tools/task or -s tools/docs", BLOCKED_MESSAGE)

    @unittest.skipUnless(os.name == "nt", "Git Bash drive paths exist only on Windows")
    def test_git_bash_drive_path(self):
        self.assertEqual(native_path("/d/work/x"), "d:/work/x")
        self.assertEqual(native_path("/d"), "d:")
        drive, rest = os.path.splitdrive(self.wt)
        git_bash = "/" + drive[0].lower() + rest.replace("\\", "/")
        self.assertTrue(is_allowed("cd " + git_bash + " && git status", cwd=self.main))


if __name__ == "__main__":
    unittest.main()
