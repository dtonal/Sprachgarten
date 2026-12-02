"""Tests for projektmanager_bash_guard. Run: python -m unittest discover -s .claude/hooks"""

import unittest

from projektmanager_bash_guard import is_allowed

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
    "echo hi > file",
    "",
    "git status 'unterminated",
]


class GuardTest(unittest.TestCase):
    def test_allowed_commands(self):
        for command in ALLOWED:
            with self.subTest(command=command):
                self.assertTrue(is_allowed(command))

    def test_blocked_commands(self):
        for command in BLOCKED:
            with self.subTest(command=command):
                self.assertFalse(is_allowed(command))


if __name__ == "__main__":
    unittest.main()
