"""Additional PreToolUse checks for common literal shell and patch operations."""

import json
import re
import sys

SECRET = re.compile(
    r"(?:^|[\s/=:])(?:\.android-signing(?:/|$)|\.gradle/gradle\.properties\b|"
    r"\.env(?:\.|$|[\s/]))|\.(?:jks|keystore|kdbx)\b"
)
DELETE = re.compile(
    r"(?:^|[;&|(\n{}]|\|\s*)\s*(?:call\s+)?"
    r"(?:rm|rmdir|del|erase|rd|ri|remove-item)(?:\.exe)?(?:\s|$)"
)


def blocked(event):
    tool = event["tool_name"]
    command = event["tool_input"]["command"]
    if not isinstance(command, str) or not command.strip():
        return True
    value = command.lower().replace("\\", "/").translate(str.maketrans("", "", "'\x22\x60"))
    if tool == "apply_patch":
        paths = re.findall(r"(?m)^\*\*\* (add file|update file|delete file|move to): (.+)$", value)
        return not paths or any(
            action == "delete file" or SECRET.search(path.strip()) for action, path in paths
        )
    if SECRET.search(value):
        return True
    if tool != "Bash":
        return True
    return bool(
        DELETE.search(value)
        or re.search(r"\bgit(?:\.exe)?\b[^\n;&|]*\s(?:clean|worktree\s+remove)\b", value)
        or re.search(r"\bgh(?:\.exe)?\b[^\n;&|]*\bpr\s+merge\b[^\n;&|]*--admin\b", value)
    )


if __name__ == "__main__":
    try:
        deny = blocked(json.load(sys.stdin.buffer))
    except (ValueError, KeyError, TypeError):
        deny = True
    if deny:
        print(json.dumps({"hookSpecificOutput": {
            "hookEventName": "PreToolUse",
            "permissionDecision": "deny",
            "permissionDecisionReason": "Check project safety rules or invalid hook input.",
        }}))
