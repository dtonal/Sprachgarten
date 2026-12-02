"""PreToolUse hook for the `projektmanager` subagent.

Lets the reviewer run only read-only shell commands plus the single write it
needs: appending its review to a task's implementation notes. Everything else
is blocked (exit code 2, reason on stderr). Fails closed on unparsable input.

Review criteria: backlog/docs/workflow/doc-5.
"""

import json
import re
import shlex
import sys

# Outside single quotes these start substitutions or new commands.
FORBIDDEN_UNQUOTED = ("`", "$", "\n", "\r")
OPERATOR_TOKEN = re.compile(r"^[;&|<>()]+$")

GIT_READ_SUBCOMMANDS = {"status", "diff", "log", "show", "rev-parse", "merge-base", "ls-files"}
# Options that make read-only git subcommands write files or run external programs.
GIT_FORBIDDEN_OPTION_PREFIXES = ("--output", "--ext-diff", "-o")

GH_PR_READ_SUBCOMMANDS = {"view", "diff", "checks", "list"}

GRADLE_TASKS = {"assembleDebug", "testDebugUnitTest", "spotlessCheck", "lint", "lintDebug"}
GRADLE_OPTIONS = {"-q", "--quiet", "--console=plain", "--offline", "--continue", "--stacktrace"}

# The guard's own tests (see CLAUDE.md); no other Python is allowed.
HOOK_TESTS = ["-m", "unittest", "discover", "-s", ".claude/hooks"]

BACKLOG_READ = {("task", "view"), ("task", "list"), ("doc", "view"), ("doc", "list"), ("search",)}


def has_unsafe_chars(command: str) -> bool:
    """True if `$`, backticks or line breaks occur outside single quotes.

    Inside single quotes bash takes them literally, so a multi-line review text
    may contain them there. In double quotes `$` and backticks still expand.
    """
    in_single = in_double = False
    escaped = False
    for ch in command:
        if in_single:
            in_single = ch != "'"
            continue
        if escaped:
            if ch in "\n\r":
                return True
            escaped = False
            continue
        if ch == "\\":
            escaped = True
        elif ch == "'" and not in_double:
            in_single = True
        elif ch == '"':
            in_double = not in_double
        elif ch in FORBIDDEN_UNQUOTED:
            return True
    return False


def tokenize(command: str) -> list[str] | None:
    """Split like a POSIX shell; return None if the command chains or redirects."""
    if has_unsafe_chars(command):
        return None
    lexer = shlex.shlex(command, posix=True, punctuation_chars=True)
    lexer.whitespace_split = True
    try:
        tokens = list(lexer)
    except ValueError:
        return None
    if not tokens or any(OPERATOR_TOKEN.match(token) for token in tokens):
        return None
    return tokens


def is_allowed_git(args: list[str]) -> bool:
    if not args:
        return False
    if args == ["branch", "--show-current"]:
        return True
    if args[0] not in GIT_READ_SUBCOMMANDS:
        return False
    return not any(arg.startswith(GIT_FORBIDDEN_OPTION_PREFIXES) for arg in args[1:])


def is_allowed_gh(args: list[str]) -> bool:
    return len(args) >= 2 and args[0] == "pr" and args[1] in GH_PR_READ_SUBCOMMANDS


def is_allowed_gradle(args: list[str]) -> bool:
    tasks = [arg for arg in args if arg not in GRADLE_OPTIONS]
    return bool(tasks) and all(task in GRADLE_TASKS for task in tasks)


def is_allowed_backlog(args: list[str]) -> bool:
    plain_args = [arg for arg in args if arg != "--plain"]
    if any(tuple(plain_args[: len(prefix)]) == prefix for prefix in BACKLOG_READ):
        return True
    # The only write: `backlog task edit <nr> --append-notes <text>`.
    return (
        len(plain_args) == 5
        and plain_args[:2] == ["task", "edit"]
        and re.fullmatch(r"(?i)(sg-)?\d+(\.\d+)*", plain_args[2]) is not None
        and plain_args[3] == "--append-notes"
    )


def is_allowed(command: str) -> bool:
    tokens = tokenize(command)
    if tokens is None:
        return False
    program, args = tokens[0], tokens[1:]
    if program == "pwd":
        return not args
    if program == "python":
        return args == HOOK_TESTS
    if program == "git":
        return is_allowed_git(args)
    if program == "gh":
        return is_allowed_gh(args)
    if program in ("./gradlew", "gradlew", "gradlew.bat"):
        return is_allowed_gradle(args)
    if program == "backlog":
        return is_allowed_backlog(args)
    return False


def main() -> int:
    try:
        payload = json.load(sys.stdin)
        command = payload["tool_input"]["command"]
    except (ValueError, KeyError, TypeError):
        print("Blocked: hook input not readable.", file=sys.stderr)
        return 2
    if is_allowed(command):
        return 0
    print(
        "Blocked: the projektmanager reviewer may only run single read-only commands "
        "(git status/diff/log/show/rev-parse/merge-base/ls-files, gh pr view/diff/checks/list, "
        "backlog task view/list, backlog doc view/list, backlog search, ./gradlew check tasks, "
        "python -m unittest discover -s .claude/hooks) "
        "and `backlog task edit <nr> --append-notes '<review>'`. "
        "No chaining, redirection, `$` or backticks.",
        file=sys.stderr,
    )
    return 2


if __name__ == "__main__":
    sys.exit(main())
