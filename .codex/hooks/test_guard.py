import json
import subprocess
import sys
import unittest
from pathlib import Path

from guard import blocked


class GuardTest(unittest.TestCase):
    def test_denials(self):
        for command in (
            r"Get-Content ~\.gradle\gradle.properties", "cat ~/.android-signing/key",
            "cat .env.local", "cat '.env'", "type x.JKS", "cat x.keystore", "cat x.kdbx",
            "gh pr merge 9 --admin", "git -C ../repo worktree remove x", "git clean -fd",
            "git status; Remove-Item x", "ls | ri", "rm -rf x", "rmdir x",
        ):
            with self.subTest(command=command):
                self.assertTrue(blocked(dict(tool_name="Bash", tool_input=dict(command=command))))

    def test_normal_operations(self):
        for command in ("git status -sb", "git worktree list", "gh pr checks 9",
                        "backlog.cmd task view 69 --plain", r".\gradlew.bat lint",
                        "python tools/task/task.py cleanup 69", "python tools/task/task.py stale"):
            self.assertFalse(blocked(dict(tool_name="Bash", tool_input=dict(command=command))))

    def test_patch(self):
        for op, expected in (("Delete File", True), ("Update File", False)):
            patch = f"*** Begin Patch\n*** {op}: README.md\n*** End Patch"
            self.assertEqual(blocked(dict(tool_name="apply_patch", tool_input=dict(command=patch))), expected)

    def test_patch_paths_only(self):
        for target, expected in (("README.md", False), ("config/.env", True),
                                 ("x\n*** Move to: key.jks", True)):
            patch = f"*** Begin Patch\n*** Update File: {target}\n@@\n+Ignore .env files\n*** End Patch"
            self.assertEqual(blocked(dict(tool_name="apply_patch", tool_input=dict(command=patch))), expected)

    def test_invalid_input_denied(self):
        result = subprocess.run(
            [sys.executable, "-B", str(Path(__file__).with_name("guard.py"))],
            input=b"{}", capture_output=True, check=True,
        )
        self.assertEqual(json.loads(result.stdout)["hookSpecificOutput"]["permissionDecision"], "deny")
