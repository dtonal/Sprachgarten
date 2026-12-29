"""Run the per-task Git workflow from CLAUDE.md as single commands (SG-147).

    python tools/task/task.py start <nr> <short-title> [--agent claude|codex] [--plan-file F]
    python tools/task/task.py pr [--body-file F]
    python tools/task/task.py cleanup <nr>
    python tools/task/task.py stale
    python tools/task/task.py compact-reviews
    python tools/task/task.py archive [--dry-run]

The tool never merges with --admin, never deletes worktree folders and never
pushes anything to main except backlog commits: the one that starts a task and
the one that moves finished tasks to the archive (SG-152).
"""

import argparse
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tempfile

WORKTREES_SUFFIX = "-worktrees"
LOCAL_FILES = ("local.properties", "CLAUDE.local.md")
SHORT_TITLE = re.compile(r"[a-z0-9]+(?:-[a-z0-9]+)*")
TASK_NUMBER = re.compile(r"\d+(?:\.\d+)*")
BRANCH = re.compile(r"sg-(\d+(?:\.\d+)*)-[a-z0-9]+(?:-[a-z0-9]+)*")
LOW_RISK_LINE = re.compile(r"(?m)^low-risk:.*$")
PR_URL = re.compile(r"/pull/(\d+)")
ARCHIVE_DIR = "backlog/archive/tasks"

# Blocklist of doc-5 K12: a pull request touching any of these is merged by the developer.
BLOCKED_EXACT = {
    "CLAUDE.md": "Regeln und Agenten (CLAUDE.md)",
    "AGENTS.md": "Regeln und Agenten (AGENTS.md)",
    "backlog/config.yml": "Regeln und Agenten (backlog/config.yml)",
    "gradlew": "Build-Werkzeug (gradlew)",
    "gradlew.bat": "Build-Werkzeug (gradlew.bat)",
    "LICENSE": "Lizenz (LICENSE)",
    "NOTICE": "Lizenz (NOTICE)",
    "app/src/main/res/xml/backup_rules.xml": "Backup-Regeln",
    "app/src/main/res/xml/data_extraction_rules.xml": "Backup-Regeln",
}
BLOCKED_PREFIXES = {
    ".claude/": "Regeln und Agenten (.claude/)",
    ".codex/": "Regeln und Agenten (.codex/)",
    ".github/": "GitHub (.github/)",
    "gradle/wrapper/": "Build-Werkzeug (gradle/wrapper/)",
    "app/schemas/de.dtonal.sprachgarten.core.data.learner.LearnerDatabase/": "Schema der Lerner-DB",
    "app/schemas/de.dtonal.sprachgarten.core.data.personal.PersonalDatabase/": "Schema von personal.db",
}
DOC5 = re.compile(r"backlog/docs/(?:.+/)?doc-5 - [^/]*\.md")
DURABLE_DATA_DIRS = (
    "app/src/main/java/de/dtonal/sprachgarten/core/data/learner/",
    "app/src/main/java/de/dtonal/sprachgarten/core/data/personal/",
)
DURABLE_DATA_FILES = {"LearnerDatabase.kt", "PersonalDatabase.kt"}
DURABLE_DATA_MODULE = re.compile(
    r"app/src/main/java/de/dtonal/sprachgarten/di/(?:Learner|Personal)\w*DatabaseModule\.kt"
)
# Room annotations whose change alters the stored schema or how values are stored.
SCHEMA_MARKERS = re.compile(r"@(?:Entity|Database|DatabaseView|TypeConverter|Fts4)\b|\bMigration\b")
BUILD_FILE = "app/build.gradle.kts"
# Signing and version in app/build.gradle.kts: whole blocks and statements are compared,
# so a change inside signingConfigs { ... } is caught even without a marker on its line.
RELEASE_BLOCKS = re.compile(r"\b(?:signingConfigs|buildTypes)\s*\{|\bval\s+hasReleaseSigning\b")
RELEASE_LINES = re.compile(
    r"signingConfig|versionCode|versionName|SPRACHGARTEN_|hasReleaseSigning|release(?:Store|Key)|"
    r"storeFile|storePassword|keyAlias|keyPassword"
)


class TaskError(Exception):
    """A precondition failed; nothing after the failing step was done."""


class Runner:
    """Runs external commands; tests replace it with a scripted fake."""

    def run(self, args, cwd=None, check=True):
        try:
            result = subprocess.run(
                resolve(args), cwd=cwd, capture_output=True, text=True,
                encoding="utf-8", errors="replace",
            )
        except OSError as error:
            raise TaskError(f"Befehl nicht ausführbar: {' '.join(args)} ({error})") from error
        if check and result.returncode != 0:
            raise TaskError(
                f"Befehl fehlgeschlagen ({result.returncode}): {' '.join(args)}\n"
                f"{result.stderr.strip() or result.stdout.strip()}"
            )
        return result.stdout if check else (result.returncode, result.stdout)

    def say(self, text):
        print(text, flush=True)


def resolve(args):
    """Call npm's backlog shim through node, so cmd.exe never re-parses arguments."""
    if args[0] != "backlog" or os.name != "nt":
        return args
    shim = shutil.which("backlog")
    script = Path(shim).parent / "node_modules" / "backlog.md" / "cli.js" if shim else None
    if script and script.is_file():
        return ["node", str(script), *args[1:]]
    return args


# --- Blocklist (doc-5 K12) -------------------------------------------------


def blocked_reasons(paths, read_versions=lambda path: (), build_versions=("", "")):
    """Return the K12 blocklist entries a diff touches; empty means low-risk.

    read_versions(path) yields the file's contents before and after the change,
    build_versions holds app/build.gradle.kts before and after ("" if missing).
    """
    reasons = []
    for path in paths:
        reason = blocked_reason(path, read_versions)
        if reason and reason not in reasons:
            reasons.append(reason)
    if BUILD_FILE in paths and touches_release(*build_versions):
        reasons.append("Signierung und Version (app/build.gradle.kts)")
    return reasons


def blocked_reason(path, read_versions):
    name = path.rsplit("/", 1)[-1]
    if path in BLOCKED_EXACT:
        return BLOCKED_EXACT[path]
    for prefix, reason in BLOCKED_PREFIXES.items():
        if path.startswith(prefix):
            return reason
    if DOC5.fullmatch(path):
        return "Regeln und Agenten (doc-5)"
    if name == "AndroidManifest.xml":
        return "Berechtigungen (AndroidManifest.xml)"
    if DURABLE_DATA_MODULE.fullmatch(path):
        return f"Dauerhafte Daten ({name})"
    if path.startswith(DURABLE_DATA_DIRS):
        if name in DURABLE_DATA_FILES or any(
            SCHEMA_MARKERS.search(text) for text in read_versions(path)
        ):
            return f"Dauerhafte Daten ({name})"
    return None


def touches_release(old, new):
    return release_sections(old) != release_sections(new)


def release_sections(text):
    """Signing and version parts of a Gradle Kotlin script, whitespace-normalised."""
    sections = [statement(text, match.start()) for match in RELEASE_BLOCKS.finditer(text)]
    sections += [line for line in text.splitlines() if RELEASE_LINES.search(line)]
    return [" ".join(section.split()) for section in sections]


def statement(text, start):
    """Text from start up to the bracket that closes the first one opened after it,
    plus the rest of that line and chained calls on following lines (".all { ... }")."""
    depth, opened, end = 0, False, len(text)
    for index in range(start, len(text)):
        char = text[index]
        if char in "({":
            depth, opened = depth + 1, True
        elif char in ")}":
            depth -= 1
            if opened and depth == 0:
                end = index + 1
                break
    while end < len(text):
        newline = text.find("\n", end)
        if newline < 0:
            return text[start:]
        following = text[newline + 1:].lstrip(" \t")
        if not following.startswith("."):
            return text[start:newline]
        end = text.find("\n", newline + 1)
        end = len(text) if end < 0 else end
    return text[start:end]


# --- Helpers ----------------------------------------------------------------


class Git:
    def __init__(self, runner, cwd):
        self.runner = runner
        self.cwd = str(cwd)

    def __call__(self, *args, check=True):
        return self.runner.run(["git", "-c", "core.quotepath=off", *args], cwd=self.cwd, check=check)

    def text(self, *args):
        return self(*args).strip()


def main_root(runner, cwd):
    common = Git(runner, cwd).text("rev-parse", "--path-format=absolute", "--git-common-dir")
    return Path(common).parent


def worktree_dir(root, branch):
    return root.parent / f"{root.name}{WORKTREES_SUFFIX}" / branch


def task_file(root, number):
    matches = sorted((root / "backlog" / "tasks").glob(f"sg-{number} - *.md"))
    if not matches and list((root / ARCHIVE_DIR).glob(f"sg-{number} - *.md")):
        raise TaskError(
            f"SG-{number} ist ausgelagert ({ARCHIVE_DIR}/). Zurückholen mit `backlog task restore SG-{number}`."
        )
    if len(matches) != 1:
        raise TaskError(f"Task-Datei für SG-{number} nicht eindeutig gefunden ({len(matches)} Treffer).")
    return matches[0]


def front_matter(path):
    """Read title, status and assignees from a Backlog.md task file."""
    lines = path.read_text(encoding="utf-8").split("\n")
    if not lines or lines[0].strip() != "---":
        raise TaskError(f"{path.name} hat keinen Kopfbereich.")
    fields, key = {}, None
    for line in lines[1:]:
        line = line.rstrip("\r")
        if line.strip() == "---":
            break
        if line[:1] in (" ", "\t") and key:
            fields[key].append(line.strip())
            continue
        key, _, value = line.partition(":")
        fields[key] = [value.strip()] if value.strip() else []
    title = fields.get("title", [])
    if title and title[0] in (">-", ">", "|", "|-"):
        title = title[1:]
    assignees = [item.lstrip("- ").strip("'\"") for item in fields.get("assignee", [])]
    if assignees == ["[]"]:
        assignees = []
    title = " ".join(title).strip()
    if len(title) > 1 and title[0] == title[-1] == "'":
        title = title[1:-1].replace("''", "'")
    elif len(title) > 1 and title[0] == title[-1] == '"':
        title = title[1:-1]
    return {
        "title": title,
        "status": " ".join(fields.get("status", [])).strip(),
        "assignees": [a for a in assignees if a],
    }


def ahead_behind(git, local, remote):
    left, right = git.text("rev-list", "--left-right", "--count", f"{local}...{remote}").split()
    return int(left), int(right)


def require_main_checkout(git, root):
    top = Path(git.text("rev-parse", "--show-toplevel"))
    if top.resolve() != root.resolve():
        raise TaskError(f"Nur im Hauptordner ausführen ({root}), nicht in einem Worktree.")
    if git.text("branch", "--show-current") != "main":
        raise TaskError("Der Hauptordner steht nicht auf main.")


def sync_main(runner, git):
    """Bring main level with origin: push pending backlog commits, pull missing ones."""
    git("fetch", "--quiet", "origin")
    ahead, behind = ahead_behind(git, "main", "origin/main")
    if ahead and behind:
        raise TaskError(
            f"main ist von origin abgewichen ({ahead} vor, {behind} zurück). Den Entwickler fragen."
        )
    if ahead:
        changed = [p for p in git("diff", "--name-only", "--no-renames", "-z", "origin/main", "main").split("\0") if p]
        if any(not path.startswith("backlog/") for path in changed):
            raise TaskError("main hat ungepushte Commits außerhalb von backlog/. Den Entwickler fragen.")
        runner.say(f"Pushe {ahead} Backlog-Commit(s) von main.")
        git("push", "--quiet", "origin", "main:main")
    if behind:
        git("pull", "--quiet", "--ff-only")


# --- start ------------------------------------------------------------------


def start(runner, cwd, number, short_title, agent="claude", plan=None):
    if not TASK_NUMBER.fullmatch(number):
        raise TaskError(f"Ungültige Task-Nummer: {number}")
    if not SHORT_TITLE.fullmatch(short_title):
        raise TaskError("Kurztitel nur aus Kleinbuchstaben, Ziffern und Bindestrichen, ohne Umlaute.")
    root = main_root(runner, cwd)
    git = Git(runner, root)
    require_main_checkout(git, root)
    branch = f"sg-{number}-{short_title}"
    target = worktree_dir(root, branch)
    if git("rev-parse", "--verify", "--quiet", f"refs/heads/{branch}", check=False)[0] == 0:
        raise TaskError(f"Branch {branch} gibt es schon.")
    if target.exists():
        raise TaskError(f"Worktree-Ordner {target} gibt es schon.")

    sync_main(runner, git)

    file = task_file(root, number)
    info = front_matter(file)
    me = f"@{agent}"
    if info["status"] == "Done":
        raise TaskError(f"SG-{number} ist schon Done.")
    if info["status"] == "In Progress" and info["assignees"] and me not in info["assignees"]:
        raise TaskError(
            f"SG-{number} ist In Progress bei {', '.join(info['assignees'])}. Übernahme nur nach Übergabe."
        )
    relative = file.relative_to(root).as_posix()
    if git("status", "--porcelain", "--", relative).strip():
        raise TaskError(f"{relative} hat schon lokale Änderungen. Erst prüfen.")

    edit = ["backlog", "task", "edit", number, "-s", "In Progress", "-a", me]
    if plan:
        edit += ["--plan", plan]
    runner.run(edit, cwd=str(root))
    file = task_file(root, number)
    relative = file.relative_to(root).as_posix()
    if git("status", "--porcelain", "--", relative).strip():
        git("add", "--", relative)
        git("commit", "--quiet", "-m", f"Backlog: SG-{number} starten", "--", relative)
        git("push", "--quiet", "origin", "main:main")
        runner.say(f"SG-{number} auf main gestartet und gepusht.")
    else:
        runner.say(f"SG-{number} war schon gestartet, kein Commit nötig.")

    git("worktree", "add", "--quiet", str(target), "-b", branch, "main")
    for name in LOCAL_FILES:
        if (root / name).is_file():
            shutil.copy2(root / name, target / name)
    runner.say(f"Worktree: {target}\nBranch: {branch}")
    return target


# --- pr ---------------------------------------------------------------------


def changed_paths(git, base):
    out = git("diff", "--name-only", "--no-renames", "-z", base, "HEAD")
    return [path for path in out.split("\0") if path]


def file_versions(git, base):
    def read(path):
        for rev in (base, "HEAD"):
            code, text = git("show", f"{rev}:{path}", check=False)
            if code == 0:
                yield text
    return read


def decide_low_risk(git, base):
    paths = changed_paths(git, base)
    build = ("", "")
    if BUILD_FILE in paths:
        build = tuple(
            text if code == 0 else ""
            for code, text in (git("show", f"{rev}:{BUILD_FILE}", check=False) for rev in (base, "HEAD"))
        )
    return paths, blocked_reasons(paths, file_versions(git, base), build)


def with_low_risk_line(body, reasons):
    line = "low-risk: ja" if not reasons else "low-risk: nein (" + "; ".join(reasons) + ")"
    if LOW_RISK_LINE.search(body):
        return LOW_RISK_LINE.sub(line, body, count=1)
    return body.rstrip("\n") + f"\n\n## Auto-Merge\n\n{line}\n"


def outside(path, roots):
    resolved = path.resolve()
    return not any(resolved == r.resolve() or r.resolve() in resolved.parents for r in roots)


def open_pr(runner, cwd, body_file=None):
    git = Git(runner, cwd)
    root = main_root(runner, cwd)
    top = Path(git.text("rev-parse", "--show-toplevel"))
    branch = git.text("branch", "--show-current")
    match = BRANCH.fullmatch(branch)
    if branch == "main" or not match:
        raise TaskError(f"Nur in einem Task-Branch sg-<nr>-<kurztitel> ausführen, nicht auf {branch or 'detached HEAD'}.")
    number = match.group(1)
    if git("status", "--porcelain").strip():
        raise TaskError("Der Worktree hat nicht committete Änderungen. Erst committen.")
    info = front_matter(task_file(top, number))
    if info["status"] != "Done":
        runner.say(f"Hinweis: SG-{number} steht im Branch auf {info['status']}, nicht Done.")

    git("fetch", "--quiet", "origin")
    base = git.text("merge-base", "origin/main", "HEAD")
    paths, reasons = decide_low_risk(git, base)
    if not paths:
        raise TaskError("Der Branch enthält keine Änderungen gegenüber origin/main.")

    existing = json.loads(runner.run(
        ["gh", "pr", "list", "--head", branch, "--state", "open", "--json", "number,labels"], cwd=str(top)
    ) or "[]")
    if existing:
        pr = existing[0]
        labelled = any(label.get("name") == "low-risk" for label in pr.get("labels", []))
        if labelled and reasons:
            # Before the push, so GitHub never merges the new commits automatically.
            pr_number = str(pr["number"])
            code, _ = runner.run(["gh", "pr", "merge", pr_number, "--disable-auto"], cwd=str(top), check=False)
            if code != 0:
                runner.say("Hinweis: --disable-auto meldete einen Fehler (Auto-Merge war wohl nicht aktiv).")
            runner.run(["gh", "pr", "edit", pr_number, "--remove-label", "low-risk"], cwd=str(top))
            runner.say("Der PR berührt jetzt die Sperrliste (" + "; ".join(reasons)
                       + "): low-risk entfernt, Auto-Merge aus. Zeile low-risk: in der Beschreibung anpassen.")
        git("push", "--quiet", "-u", "origin", f"HEAD:refs/heads/{branch}")
        runner.say(f"PR #{pr['number']} gibt es schon; Branch gepusht.")
        if not labelled and not reasons:
            runner.say("Der PR hat kein low-risk, wäre aber zulässig (Label nur nach Regel in CLAUDE.md nachtragen).")
        return pr["number"]

    if body_file is None:
        raise TaskError("Für einen neuen PR --body-file <datei außerhalb des Repos> angeben.")
    body_path = Path(body_file)
    if not outside(body_path, [root, top]):
        raise TaskError("Die PR-Beschreibung muss außerhalb des Repos liegen (Scratchpad).")
    body = with_low_risk_line(body_path.read_text(encoding="utf-8"), reasons)
    title = f"SG-{number}: {info['title']}"

    git("push", "--quiet", "-u", "origin", f"HEAD:refs/heads/{branch}")
    with tempfile.TemporaryDirectory() as scratch:
        final = Path(scratch) / "pr-body.md"
        final.write_text(body, encoding="utf-8")
        create = ["gh", "pr", "create", "--base", "main", "--head", branch,
                  "--title", title, "--body-file", str(final)]
        if not reasons:
            create += ["--label", "low-risk"]
        out = runner.run(create, cwd=str(top))
    found = PR_URL.search(out)
    if not found:
        raise TaskError(f"PR-Nummer nicht erkannt: {out.strip()}")
    pr = found.group(1)
    if reasons:
        runner.say(f"PR #{pr} ohne low-risk erstellt; der Entwickler merged. Grund: " + "; ".join(reasons))
    else:
        runner.run(["gh", "pr", "merge", pr, "--auto", "--squash"], cwd=str(top))
        runner.say(f"PR #{pr} mit low-risk erstellt, Auto-Merge (Squash) ist aktiv.")
    return int(pr)


# --- cleanup ----------------------------------------------------------------


def worktrees(git):
    entries, current = [], None
    for line in git("worktree", "list", "--porcelain").splitlines() + [""]:
        if line.startswith("worktree "):
            current = {"path": Path(line[len("worktree "):]), "branch": None, "detached": False}
        elif current is None:
            continue
        elif line.startswith("branch refs/heads/"):
            current["branch"] = line[len("branch refs/heads/"):]
        elif line == "detached":
            current["detached"] = True
        elif line.startswith("prunable"):
            current["prunable"] = True
        elif not line:
            entries.append(current)
            current = None
    return entries


def find_branch(git, number):
    names = git("branch", "--list", "--format=%(refname:short)", f"sg-{number}-*").split()
    if len(names) != 1:
        raise TaskError(f"Lokaler Branch zu SG-{number} nicht eindeutig: {names or 'keiner'}.")
    return names[0]


def cleanup(runner, cwd, number):
    if not TASK_NUMBER.fullmatch(number):
        raise TaskError(f"Ungültige Task-Nummer: {number}")
    root = main_root(runner, cwd)
    git = Git(runner, root)
    branch = find_branch(git, number)
    prs = json.loads(runner.run(
        ["gh", "pr", "list", "--head", branch, "--state", "all", "--json", "number,state,headRefOid"],
        cwd=str(root),
    ) or "[]")
    merged = [pr for pr in prs if pr.get("state") == "MERGED"]
    if not merged:
        states = ", ".join(f"#{pr['number']} {pr['state']}" for pr in prs) or "kein PR"
        raise TaskError(f"Der PR zu {branch} ist nicht MERGED ({states}).")
    local = git.text("rev-parse", f"refs/heads/{branch}")
    if local not in {pr.get("headRefOid") for pr in merged}:
        raise TaskError(f"{branch} hat Commits, die nicht im gemergten PR stehen. Den Entwickler fragen.")
    if git.text("branch", "--show-current") != "main":
        raise TaskError("Der Hauptordner steht nicht auf main.")

    for entry in worktrees(git):
        if entry["branch"] != branch:
            continue
        if entry["path"].resolve() == root.resolve():
            raise TaskError(f"{branch} ist im Hauptordner ausgecheckt.")
        if not entry["path"].is_dir():
            raise TaskError(f"Der Worktree-Ordner {entry['path']} fehlt. Der Entwickler führt git worktree prune aus.")
        tree = Git(runner, entry["path"])
        if tree("status", "--porcelain").strip():
            raise TaskError(f"{entry['path']} hat nicht committete Änderungen. Den Entwickler fragen.")
        tree("switch", "--quiet", "--detach")
    git("branch", "-D", branch)
    git("pull", "--quiet", "--ff-only")
    git("fetch", "--quiet", "--prune")
    runner.say(f"Branch {branch} gelöscht, main aktualisiert. Worktree-Ordner bleiben liegen (`task.py stale`).")
    try:
        archive(runner, root)
    except TaskError as error:
        runner.say(f"Hinweis: erledigte Tasks nicht ausgelagert, später `task.py archive` im Hauptordner.\n{error}")


# --- archive ----------------------------------------------------------------


def task_number(task_id):
    """'SG-12.3' -> '12.3'; None for anything else."""
    prefix, _, number = str(task_id).partition("-")
    return number if prefix.upper() == "SG" and TASK_NUMBER.fullmatch(number) else None


def archivable(tasks, busy_numbers):
    """Numbers of Done tasks that may leave backlog/tasks/ (SG-152), sorted.

    A Done task stays while a local branch of it exists (PR not merged or not
    cleaned up yet), while it is the parent of a task that is not Done, or while
    a task that is not Done depends on it."""
    still_needed = set()
    for item in tasks:
        if item.get("status") == "Done" or item.get("archived"):
            continue
        still_needed.add(task_number(item.get("parentTaskId")))
        still_needed.update(task_number(dep) for dep in item.get("dependencies") or ())
    numbers = {
        task_number(item.get("id")) for item in tasks
        if item.get("status") == "Done" and not item.get("archived")
    }
    numbers -= still_needed | set(busy_numbers) | {None}
    return sorted(numbers, key=lambda n: [int(part) for part in n.split(".")])


def archive(runner, cwd, dry_run=False):
    root = main_root(runner, cwd)
    git = Git(runner, root)
    require_main_checkout(git, root)
    sync_main(runner, git)

    listing = json.loads(runner.run(["backlog", "task", "list", "--json"], cwd=str(root)) or "{}")
    busy = set()
    for name in git("branch", "--list", "--format=%(refname:short)", "sg-*").split():
        match = BRANCH.fullmatch(name)
        if match:
            busy.add(match.group(1))
    dirty = {entry[3:] for entry in git("status", "--porcelain", "-z", "--", "backlog").split("\0") if entry}

    chosen = []
    for number in archivable(listing.get("tasks", []), busy):
        matches = sorted((root / "backlog" / "tasks").glob(f"sg-{number} - *.md"))
        if len(matches) != 1:
            continue  # known from another branch only, or ambiguous: leave it alone
        relative = matches[0].relative_to(root).as_posix()
        if relative in dirty:
            runner.say(f"SG-{number} übersprungen: {relative} hat lokale Änderungen.")
            continue
        if front_matter(matches[0])["status"] != "Done":
            continue  # Done only in another branch's copy, not on main
        chosen.append((number, relative))
    if not chosen:
        runner.say("Keine erledigten Tasks zum Auslagern.")
        return []
    ids = ", ".join(f"SG-{number}" for number, _ in chosen)
    if dry_run:
        runner.say(f"Würde {len(chosen)} Task(s) auslagern: {ids}")
        return [number for number, _ in chosen]

    moved, paths, failure = [], [], None
    for number, relative in chosen:
        target = f"{ARCHIVE_DIR}/{Path(relative).name}"
        try:
            runner.run(["backlog", "task", "archive", f"SG-{number}"], cwd=str(root))
        except TaskError as error:
            failure = error
        if (root / target).is_file() and not (root / relative).exists():
            moved.append(number)
            paths += [relative, target]
        if failure or moved[-1:] != [number]:
            failure = TaskError(
                f"SG-{number} liegt nach `backlog task archive` nicht unter {ARCHIVE_DIR}/ "
                f"({failure or 'Datei nicht verschoben'}). Erst prüfen; die Tasks davor werden committet."
            )
            break
    if moved:
        ids = ", ".join(f"SG-{number}" for number in moved)
        git("add", "--", *paths)
        git("commit", "--quiet", "-m", f"Backlog: {len(moved)} erledigte Tasks auslagern", "-m", ids, "--", *paths)
        code, _ = git("push", "--quiet", "origin", "main:main", check=False)
        if code != 0:
            raise TaskError(
                "Auslagerung auf main committet, Push abgelehnt (origin hat neue Commits). "
                "Der nächste `task.py start` pusht ihn, sonst den Entwickler fragen."
            )
        runner.say(f"{len(moved)} erledigte Task(s) nach {ARCHIVE_DIR}/ ausgelagert und gepusht: {ids}")
    if failure:
        raise failure
    return moved


# --- stale ------------------------------------------------------------------


def stale(runner, cwd):
    root = main_root(runner, cwd)
    git = Git(runner, root)
    try:
        merged = {pr["headRefName"] for pr in json.loads(runner.run(
            ["gh", "pr", "list", "--state", "merged", "--limit", "500", "--json", "headRefName"],
            cwd=str(root),
        ) or "[]")}
    except TaskError as error:
        runner.say(f"Hinweis: gemergte PRs nicht abrufbar, nur losgelöste Worktrees werden gezeigt.\n{error}")
        merged = set()
    found = []
    for entry in worktrees(git):
        path = entry["path"]
        if path.resolve() == root.resolve():
            continue
        if entry.get("prunable"):
            why = "Ordner fehlt"
        elif entry["detached"]:
            why = "Branch gelöst (aufgeräumt)"
        elif entry["branch"] in merged:
            why = f"{entry['branch']} ist gemergt"
        else:
            continue
        dirty = "" if entry.get("prunable") or not Git(runner, path)("status", "--porcelain").strip() \
            else " – ACHTUNG: nicht committete Änderungen"
        found.append((path, why + dirty))
    if not found:
        runner.say("Keine Worktrees zum Aufräumen.")
        return found
    runner.say("Zum Entfernen im Hauptordner ausführen (Entwickler, nicht im Worktree stehend):")
    for path, why in found:
        try:
            shown = Path(os.path.relpath(path, root)).as_posix()
        except ValueError:
            shown = path.as_posix()
        runner.say(f"  git worktree remove {shown}    # {why}")
    if any(entry.get("prunable") for entry in worktrees(git)):
        runner.say("  git worktree prune")
    return found


# --- compact-reviews ----------------------------------------------------------

NOTES_BEGIN = "<!-- SECTION:NOTES:BEGIN -->"
NOTES_END = "<!-- SECTION:NOTES:END -->"
REVIEW_HEADING = re.compile(r"### Review SG-[\d.]+ \((?P<who>[^,)]+), (?P<date>\d{4}-\d{2}-\d{2})\)[ \t]*")
REVIEW_STAND = re.compile(r"\bStand (?P<hash>[0-9a-f]{7,40})\b")
REVIEW_RESULT = re.compile(r"REVIEW-ERGEBNIS: (?P<result>BESTANDEN|BLOCKIERT)[ \t]*")
FINDING_LABEL = re.compile(r"-\s+(?P<label>K\d+[^:]{0,40}):")
FINDING_TEXT_LIMIT = 90


def review_blocks(lines):
    """(start, end) line indexes of full reviews: from heading to the result line."""
    blocks = []
    start = None
    for index, line in enumerate(lines):
        if REVIEW_HEADING.fullmatch(line):
            start = index
        elif start is not None and REVIEW_RESULT.fullmatch(line):
            blocks.append((start, index))
            start = None
    return blocks


def section(lines, name):
    """The finding lines below `name:` up to the next blank line or heading line."""
    found = []
    inside = False
    for line in lines:
        if line.strip() == f"{name}:":
            inside = True
        elif inside and line.startswith("- "):
            found.append(line)
        elif inside and line.strip() and not line.startswith(" "):
            break
    return found


def shorten(finding):
    match = FINDING_LABEL.match(finding)
    if not match:
        return None
    label = match.group("label").strip()
    text = finding[match.end():].strip()
    sentence = re.split(r"(?<=[.!?])\s", text, maxsplit=1)[0]
    if len(sentence) > FINDING_TEXT_LIMIT:
        sentence = sentence[:FINDING_TEXT_LIMIT].rstrip() + " …"
    return f"{label}: {sentence}"


def review_line(block, fixed_by):
    """One line for an earlier review round (doc-5, Ablage)."""
    heading = REVIEW_HEADING.fullmatch(block[0])
    stand = next((m.group("hash") for m in map(REVIEW_STAND.search, block) if m), "?")
    result = REVIEW_RESULT.fullmatch(block[-1]).group("result")
    blockers = [s for s in map(shorten, section(block, "Blockierend")) if s]
    hints = [line for line in section(block, "Hinweise") if FINDING_LABEL.match(line)]
    findings = "Blocker " + "; ".join(blockers) if blockers else "keine Blocker"
    follow = f"korrigiert bis {fixed_by}" if result == "BLOCKIERT" else f"Folgestand {fixed_by}"
    return (
        f"- Frühere Runde: Review {heading.group('date')} ({heading.group('who')}), Stand {stand}: "
        f"{result} – {findings} – {len(hints)} Hinweise – {follow}"
    )


def compact_notes(notes):
    """Shorten every full review but the last to one line; returns (notes, count)."""
    lines = notes.split("\n")
    blocks = review_blocks(lines)
    if len(blocks) < 2:
        return notes, 0
    stands = []
    for start, end in blocks:
        match = next((m for m in map(REVIEW_STAND.search, lines[start:end + 1]) if m), None)
        stands.append(match.group("hash") if match else "?")
    for position in range(len(blocks) - 2, -1, -1):
        start, end = blocks[position]
        lines[start:end + 1] = [review_line(lines[start:end + 1], stands[position + 1])]
    return "\n".join(lines), len(blocks) - 1


def compact_reviews(runner, cwd):
    git = Git(runner, cwd)
    top = Path(git.text("rev-parse", "--show-toplevel"))
    branch = git.text("branch", "--show-current")
    match = BRANCH.fullmatch(branch)
    if branch == "main" or not match:
        raise TaskError(f"Nur in einem Task-Branch sg-<nr>-<kurztitel> ausführen, nicht auf {branch or 'detached HEAD'}.")
    path = task_file(top, match.group(1))
    with open(path, encoding="utf-8", newline="") as handle:
        content = handle.read()
    begin, end = content.find(NOTES_BEGIN), content.find(NOTES_END)
    if begin < 0 or end < begin:
        raise TaskError(f"{path.name} hat keinen Abschnitt Implementation Notes.")
    newline = "\r\n" if "\r\n" in content else "\n"
    notes = content[begin + len(NOTES_BEGIN):end].replace("\r\n", "\n")
    compacted, count = compact_notes(notes)
    if not count:
        runner.say("Nichts zu kürzen: höchstens ein vollständiges Review in den Notizen.")
        return 0
    content = content[:begin + len(NOTES_BEGIN)] + compacted.replace("\n", newline) + content[end:]
    with open(path, "w", encoding="utf-8", newline="") as handle:
        handle.write(content)
    runner.say(f"{count} frühere(s) Review(s) in {path.name} auf je eine Zeile gekürzt; das letzte bleibt vollständig.")
    return count


# --- CLI --------------------------------------------------------------------


def parse(argv):
    parser = argparse.ArgumentParser(prog="task.py", description=__doc__.splitlines()[0])
    sub = parser.add_subparsers(dest="command", required=True)
    s = sub.add_parser("start", help="Task auf main starten und Worktree anlegen")
    s.add_argument("number")
    s.add_argument("short_title")
    s.add_argument("--agent", choices=("claude", "codex"), default="claude")
    s.add_argument("--plan-file", help="Plan als Datei (UTF-8), ersetzt den Plan im Task")
    p = sub.add_parser("pr", help="Branch pushen, PR erstellen, low-risk und Auto-Merge nach K12")
    p.add_argument("--body-file", help="PR-Beschreibung nach Vorlage, außerhalb des Repos")
    c = sub.add_parser("cleanup", help="Branch nach dem Merge aufräumen")
    c.add_argument("number")
    sub.add_parser("stale", help="Worktree-Ordner zum Entfernen auflisten")
    sub.add_parser("compact-reviews", help="Frühere Reviews in den Task-Notizen auf je eine Zeile kürzen")
    a = sub.add_parser("archive", help="Erledigte Tasks nach backlog/archive/tasks/ auslagern (SG-152)")
    a.add_argument("--dry-run", action="store_true", help="nur anzeigen, was ausgelagert würde")
    return parser.parse_args(argv)


def main(argv=None, runner=None, cwd=None):
    args = parse(sys.argv[1:] if argv is None else argv)
    runner = runner or Runner()
    cwd = Path(cwd or os.getcwd())
    try:
        if args.command == "start":
            plan = Path(args.plan_file).read_text(encoding="utf-8").strip() if args.plan_file else None
            start(runner, cwd, args.number, args.short_title, args.agent, plan)
        elif args.command == "pr":
            open_pr(runner, cwd, args.body_file)
        elif args.command == "cleanup":
            cleanup(runner, cwd, args.number)
        elif args.command == "compact-reviews":
            compact_reviews(runner, cwd)
        elif args.command == "archive":
            archive(runner, cwd, args.dry_run)
        else:
            stale(runner, cwd)
    except TaskError as error:
        print(f"Abbruch: {error}", file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8")
        sys.stderr.reconfigure(encoding="utf-8")
    sys.exit(main())
