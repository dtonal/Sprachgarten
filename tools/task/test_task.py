import json
from pathlib import Path
import re
import sys
import tempfile
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parent))
import task  # noqa: E402

LEARNER = "app/src/main/java/de/dtonal/sprachgarten/core/data/learner/"
PERSONAL = "app/src/main/java/de/dtonal/sprachgarten/core/data/personal/"


class FakeRunner:
    """Answers commands from regex rules over the joined command line and records them."""

    def __init__(self, rules=()):
        self.rules = list(rules)
        self.calls = []
        self.messages = []
        self.hooks = {}

    def run(self, args, cwd=None, check=True):
        line = " ".join(args).replace("git -c core.quotepath=off ", "git ")
        self.calls.append(line)
        for pattern, hook in self.hooks.items():
            if re.search(pattern, line):
                hook()
        for pattern, answer in self.rules:
            if re.search(pattern, line):
                break
        else:
            answer = ""
        code, out = answer if isinstance(answer, tuple) else (0, answer)
        if check:
            if code != 0:
                raise task.TaskError(f"failed: {line}")
            return out
        return code, out

    def say(self, text):
        self.messages.append(text)

    def ran(self, pattern):
        return [call for call in self.calls if re.search(pattern, call)]


TASK_FILE = """---
id: SG-{nr}
title: >-
  Ein langer Titel
  über zwei Zeilen
status: {status}
assignee: {assignee}
labels: []
---

## Description
"""


class Repo:
    """A temporary main folder with one task file; git itself is faked."""

    def __init__(self, status="To Do", assignee="[]", nr="7"):
        self.tmp = tempfile.TemporaryDirectory()
        self.base = Path(self.tmp.name)
        self.root = self.base / "Sprachgarten"
        tasks = self.root / "backlog" / "tasks"
        tasks.mkdir(parents=True)
        self.task = tasks / f"sg-{nr} - Ein-langer-Titel.md"
        self.task.write_text(TASK_FILE.format(nr=nr, status=status, assignee=assignee), encoding="utf-8")
        (self.root / "local.properties").write_text("sdk.dir=x\n", encoding="utf-8")

    def rules(self, top=None, branch="main"):
        return [
            (r"rev-parse --path-format=absolute --git-common-dir", str(self.root / ".git")),
            (r"rev-parse --show-toplevel", str(top or self.root)),
            (r"branch --show-current", branch),
        ]

    def close(self):
        self.tmp.cleanup()


BUILD = """val hasReleaseSigning =
    listOf(
        {cond}
    ).{check} {{ it != null }}

android {{
    defaultConfig {{
        versionCode = {code}
    }}
    signingConfigs {{
        create("release") {{
            keyAlias = {alias}
        }}
    }}
    buildTypes {{
        release {{
            isMinifyEnabled = {minify}
        }}
    }}
}}

dependencies {{
    implementation({dep})
}}
"""


class BlocklistTest(unittest.TestCase):
    def reasons(self, *paths, versions=None, build=("", "")):
        return task.blocked_reasons(
            list(paths), lambda path: (versions or {}).get(path, ()), build
        )

    def test_ordinary_changes_are_low_risk(self):
        self.assertEqual(self.reasons(
            "app/src/main/java/de/dtonal/sprachgarten/core/srs/Scheduler.kt",
            "app/src/main/res/values/strings.xml",
            "gradle/libs.versions.toml",
            "tools/lexicon/build_db.py",
            "README.md",
            "backlog/tasks/sg-7 - X.md",
            "backlog/docs/workflow/doc-50 - Anderes.md",
            ".gitignore",
        ), [])

    def test_rules_and_agents(self):
        for path in ("CLAUDE.md", "AGENTS.md", ".claude/settings.json", ".codex/rules/task.rules",
                     "backlog/config.yml",
                     "backlog/docs/workflow/doc-5 - Sprachgarten-–-Review-Kriterien-für-Tasks.md"):
            with self.subTest(path=path):
                self.assertTrue(self.reasons(path))

    def test_github_build_tool_license_manifest(self):
        for path in (".github/workflows/ci.yml", "gradle/wrapper/gradle-wrapper.properties",
                     "gradlew", "gradlew.bat", "LICENSE", "NOTICE",
                     "app/src/main/AndroidManifest.xml", "app/src/debug/AndroidManifest.xml"):
            with self.subTest(path=path):
                self.assertTrue(self.reasons(path))

    def test_durable_data(self):
        for path in (LEARNER + "LearnerDatabase.kt", PERSONAL + "PersonalDatabase.kt",
                     "app/src/main/java/de/dtonal/sprachgarten/di/LearnerDatabaseModule.kt",
                     "app/schemas/de.dtonal.sprachgarten.core.data.learner.LearnerDatabase/12.json",
                     "app/schemas/de.dtonal.sprachgarten.core.data.personal.PersonalDatabase/3.json",
                     "app/src/main/res/xml/backup_rules.xml",
                     "app/src/main/res/xml/data_extraction_rules.xml"):
            with self.subTest(path=path):
                self.assertTrue(self.reasons(path))

    def test_entities_are_detected_by_content(self):
        entity = LEARNER + "Reservation.kt"
        self.assertTrue(self.reasons(entity, versions={entity: ["@Entity(tableName = \"x\")\n"]}))
        converter = LEARNER + "LearnerConverters.kt"
        self.assertTrue(self.reasons(converter, versions={converter: ["", "@TypeConverter fun a()"]}))
        removed = PERSONAL + "LexiconWishes.kt"
        self.assertTrue(self.reasons(removed, versions={removed: ["@Entity data class W"]}))

    def test_repositories_without_schema_are_low_risk(self):
        repo = LEARNER + "RoomLearnerRepositories.kt"
        self.assertEqual(self.reasons(repo, versions={repo: ["class Repo", "class Repo2"]}), [])
        content = "app/src/main/java/de/dtonal/sprachgarten/core/data/content/ContentDatabase.kt"
        self.assertEqual(self.reasons(content, versions={content: ["@Database"]}), [])
        self.assertEqual(self.reasons(
            "app/src/main/java/de/dtonal/sprachgarten/di/ContentDatabaseModule.kt"), [])

    def test_build_file_only_blocked_for_release_parts(self):
        def blocked(old, new):
            return bool(self.reasons("app/build.gradle.kts", build=(BUILD.format(**old), BUILD.format(**new))))
        same = dict(dep="libs.a", code="6", alias="releaseKeyAlias", cond="releaseKeyAlias,", minify="false",
                    check="all")
        self.assertFalse(blocked(same, {**same, "dep": "libs.b"}))
        for key, value in (("code", "7"), ("alias", '"x"'), ("cond", "null,"), ("minify", "true"),
                           ("check", "any")):
            with self.subTest(key=key):
                self.assertTrue(blocked(same, {**same, key: value}))
        self.assertTrue(self.reasons("app/build.gradle.kts", build=("", BUILD.format(**same))))
        reformatted = BUILD.format(**same).replace("    versionCode", "        versionCode")
        self.assertEqual(self.reasons("app/build.gradle.kts", build=(BUILD.format(**same), reformatted)), [])

    def test_low_risk_line_in_body(self):
        body = "## Auto-Merge\n\nlow-risk: ja\n"
        self.assertIn("low-risk: nein (GitHub (.github/))", task.with_low_risk_line(body, ["GitHub (.github/)"]))
        self.assertEqual(task.with_low_risk_line("low-risk: nein (x)\n", []), "low-risk: ja\n")
        self.assertIn("low-risk: ja", task.with_low_risk_line("## Task\n", []))


class FrontMatterTest(unittest.TestCase):
    def test_folded_title_status_and_assignee(self):
        repo = Repo(status="In Progress", assignee="\n  - '@codex'")
        try:
            info = task.front_matter(repo.task)
        finally:
            repo.close()
        self.assertEqual(info, {"title": "Ein langer Titel über zwei Zeilen",
                                "status": "In Progress", "assignees": ["@codex"]})

    def test_quoted_title(self):
        repo = Repo()
        try:
            repo.task.write_text("---\ntitle: 'Kurz: Paul''s Test'\nstatus: To Do\nassignee: []\n---\n",
                                 encoding="utf-8")
            self.assertEqual(task.front_matter(repo.task)["title"], "Kurz: Paul's Test")
        finally:
            repo.close()


class StartTest(unittest.TestCase):
    def setUp(self):
        self.repo = Repo()
        self.addCleanup(self.repo.close)

    def runner(self, ahead_behind="0\t0", extra=()):
        runner = FakeRunner([
            *extra,
            *self.repo.rules(),
            (r"rev-parse --verify", (1, "")),
            (r"rev-list --left-right --count", ahead_behind),
            (r"git status --porcelain", ""),
        ])
        # The backlog edit changes the task file; afterwards git reports it as modified.
        runner.hooks[r"^backlog task edit"] = lambda: runner.rules.insert(
            0, (r"git status --porcelain", " M backlog/tasks/x.md"))
        target = self.repo.base / "Sprachgarten-worktrees" / "sg-7-kurz"
        runner.hooks[r"worktree add"] = lambda: target.mkdir(parents=True)
        return runner

    def test_happy_path(self):
        runner = self.runner()
        target = task.start(runner, self.repo.root, "7", "kurz", plan="Plan „mit“ Zitat")
        self.assertEqual(target, self.repo.base / "Sprachgarten-worktrees" / "sg-7-kurz")
        self.assertTrue(runner.ran(r"^backlog task edit 7 -s In Progress -a @claude --plan Plan „mit“ Zitat$"))
        self.assertTrue(runner.ran(r"commit --quiet -m Backlog: SG-7 starten -- backlog/tasks/sg-7 - "))
        self.assertTrue(runner.ran(r"push --quiet origin main:main"))
        self.assertTrue(runner.ran(r"worktree add --quiet .*sg-7-kurz -b sg-7-kurz main$"))
        self.assertFalse(runner.ran(r"pull"))
        self.assertTrue((target / "local.properties").is_file())
        self.assertFalse((target / "CLAUDE.local.md").exists())

    def test_diverged_main_aborts_before_any_change(self):
        runner = self.runner("2\t1")
        with self.assertRaisesRegex(task.TaskError, "abgewichen"):
            task.start(runner, self.repo.root, "7", "kurz")
        self.assertFalse(runner.ran(r"backlog|push|commit|worktree add"))

    def test_ahead_with_backlog_commits_pushes_first(self):
        runner = self.runner("1\t0", [(r"diff --name-only --no-renames -z origin/main main", "backlog/tasks/sg-8 - Y.md\0")])
        task.start(runner, self.repo.root, "7", "kurz")
        pushes = runner.ran(r"push")
        self.assertEqual(len(pushes), 2)
        self.assertLess(runner.calls.index(pushes[0]), runner.calls.index(runner.ran(r"^backlog")[0]))

    def test_ahead_with_code_commits_aborts(self):
        runner = self.runner("1\t0", [(r"diff --name-only --no-renames -z origin/main main", "backlog/x.md\0app/A.kt\0")])
        with self.assertRaisesRegex(task.TaskError, "außerhalb von backlog"):
            task.start(runner, self.repo.root, "7", "kurz")
        self.assertFalse(runner.ran(r"push|backlog task"))

    def test_behind_pulls(self):
        runner = self.runner("0\t3")
        task.start(runner, self.repo.root, "7", "kurz")
        self.assertTrue(runner.ran(r"pull --quiet --ff-only"))

    def test_only_from_main_checkout(self):
        runner = FakeRunner(self.repo.rules(top=self.repo.base / "other"))
        with self.assertRaisesRegex(task.TaskError, "Hauptordner"):
            task.start(runner, self.repo.root, "7", "kurz")
        runner = FakeRunner(self.repo.rules(branch="sg-3-x"))
        with self.assertRaisesRegex(task.TaskError, "nicht auf main"):
            task.start(runner, self.repo.root, "7", "kurz")

    def test_invalid_names(self):
        for nr, short in (("7", "Kurz"), ("7", "grün"), ("7", "a_b"), ("x", "kurz")):
            with self.subTest(nr=nr, short=short), self.assertRaises(task.TaskError):
                task.start(FakeRunner(), self.repo.root, nr, short)

    def test_task_of_other_agent_aborts(self):
        self.repo.task.write_text(TASK_FILE.format(nr="7", status="In Progress", assignee="\n  - '@codex'"),
                                  encoding="utf-8")
        runner = self.runner()
        with self.assertRaisesRegex(task.TaskError, "Übergabe"):
            task.start(runner, self.repo.root, "7", "kurz")
        self.assertFalse(runner.ran(r"^backlog|push"))

    def test_done_task_aborts(self):
        self.repo.task.write_text(TASK_FILE.format(nr="7", status="Done", assignee="[]"), encoding="utf-8")
        with self.assertRaisesRegex(task.TaskError, "Done"):
            task.start(self.runner(), self.repo.root, "7", "kurz")

    def test_existing_branch_aborts(self):
        runner = FakeRunner([(r"rev-parse --verify", (0, "abc")), *self.repo.rules()])
        with self.assertRaisesRegex(task.TaskError, "schon"):
            task.start(runner, self.repo.root, "7", "kurz")


class PrTest(unittest.TestCase):
    def setUp(self):
        self.repo = Repo(status="Done")
        self.addCleanup(self.repo.close)
        self.body = self.repo.base / "body.md"
        self.body.write_text("## Task\n\n## Auto-Merge\n\nlow-risk: ja\n", encoding="utf-8")

    def runner(self, paths, existing="[]", dirty="", branch="sg-7-kurz", build=("x", "x")):
        return FakeRunner([
            (r"git show base123:app/build.gradle.kts", build[0]),
            (r"git show HEAD:app/build.gradle.kts", build[1]),
            *self.repo.rules(branch=branch),
            (r"git status --porcelain", dirty),
            (r"merge-base origin/main HEAD", "base123"),
            (r"diff --name-only --no-renames -z", "\0".join(paths) + "\0"),
            (r"git show", (128, "")),
            (r"gh pr list", existing),
            (r"gh pr create", "https://github.com/o/r/pull/42\n"),
        ])

    def test_low_risk_pr_gets_label_and_auto_merge(self):
        runner = self.runner(["tools/x.py"])
        self.assertEqual(task.open_pr(runner, self.repo.root, str(self.body)), 42)
        create = runner.ran(r"gh pr create")[0]
        self.assertIn("--title SG-7: Ein langer Titel über zwei Zeilen", create)
        self.assertIn("--label low-risk", create)
        self.assertTrue(runner.ran(r"^gh pr merge 42 --auto --squash$"))
        self.assertTrue(runner.ran(r"push --quiet -u origin HEAD:refs/heads/sg-7-kurz"))

    def test_blocked_pr_has_no_label_and_no_auto_merge(self):
        runner = self.runner(["tools/x.py", ".github/workflows/ci.yml"])
        task.open_pr(runner, self.repo.root, str(self.body))
        self.assertNotIn("low-risk", runner.ran(r"gh pr create")[0])
        self.assertFalse(runner.ran(r"gh pr merge"))

    def test_release_change_in_build_file_blocks(self):
        runner = self.runner(["app/build.gradle.kts"], build=("versionCode = 8\n", "versionCode = 9\n"))
        task.open_pr(runner, self.repo.root, str(self.body))
        self.assertFalse(runner.ran(r"gh pr merge"))
        runner = self.runner(["app/build.gradle.kts"], build=("x = 1\n", "x = 2\n"))
        task.open_pr(runner, self.repo.root, str(self.body))
        self.assertTrue(runner.ran(r"gh pr merge 42 --auto --squash"))

    def test_never_admin_and_never_main(self):
        runner = self.runner(["tools/x.py"])
        task.open_pr(runner, self.repo.root, str(self.body))
        self.assertFalse(runner.ran(r"--admin"))
        self.assertFalse(runner.ran(r"push.*(?<![-\w])main(?![-\w])"))
        with self.assertRaisesRegex(task.TaskError, "Task-Branch"):
            task.open_pr(self.runner(["tools/x.py"], branch="main"), self.repo.root, str(self.body))

    def test_dirty_worktree_aborts(self):
        runner = self.runner(["tools/x.py"], dirty=" M tools/x.py")
        with self.assertRaisesRegex(task.TaskError, "nicht committete"):
            task.open_pr(runner, self.repo.root, str(self.body))
        self.assertFalse(runner.ran(r"push|gh pr create"))

    def test_body_inside_repo_aborts(self):
        inside = self.repo.root / "body.md"
        inside.write_text("x", encoding="utf-8")
        runner = self.runner(["tools/x.py"])
        with self.assertRaisesRegex(task.TaskError, "außerhalb"):
            task.open_pr(runner, self.repo.root, str(inside))
        self.assertFalse(runner.ran(r"push|gh pr create"))

    def test_empty_branch_aborts(self):
        with self.assertRaisesRegex(task.TaskError, "keine Änderungen"):
            task.open_pr(self.runner([]), self.repo.root, str(self.body))

    def test_existing_pr_only_pushes(self):
        existing = json.dumps([{"number": 5, "labels": [{"name": "low-risk"}]}])
        runner = self.runner([".claude/settings.json"], existing=existing)
        self.assertEqual(task.open_pr(runner, self.repo.root, None), 5)
        self.assertFalse(runner.ran(r"gh pr create|--auto"))
        disable = runner.calls.index(runner.ran(r"^gh pr merge 5 --disable-auto$")[0])
        label = runner.calls.index(runner.ran(r"^gh pr edit 5 --remove-label low-risk$")[0])
        push = runner.calls.index(runner.ran(r"push")[0])
        self.assertLess(max(disable, label), push)

    def test_failing_disable_auto_still_removes_label(self):
        existing = json.dumps([{"number": 5, "labels": [{"name": "low-risk"}]}])
        runner = self.runner([".claude/settings.json"], existing=existing)
        runner.rules.insert(0, (r"--disable-auto", (1, "")))
        task.open_pr(runner, self.repo.root, None)
        self.assertTrue(runner.ran(r"--remove-label low-risk"))
        self.assertTrue(runner.ran(r"push"))

    def test_existing_low_risk_pr_stays_untouched(self):
        existing = json.dumps([{"number": 5, "labels": [{"name": "low-risk"}]}])
        runner = self.runner(["tools/x.py"], existing=existing)
        task.open_pr(runner, self.repo.root, None)
        self.assertFalse(runner.ran(r"gh pr (merge|edit|create)"))
        self.assertTrue(runner.ran(r"push"))

    def test_body_gets_decision(self):
        captured = {}
        runner = self.runner([".codex/x"])
        runner.hooks[r"gh pr create"] = lambda: captured.setdefault(
            "body", Path(runner.calls[-1].split("--body-file ")[1].split(" --")[0]).read_text(encoding="utf-8"))
        task.open_pr(runner, self.repo.root, str(self.body))
        self.assertIn("low-risk: nein (Regeln und Agenten (.codex/))", captured["body"])


class CleanupTest(unittest.TestCase):
    def setUp(self):
        self.repo = Repo()
        self.addCleanup(self.repo.close)
        self.tree = self.repo.base / "Sprachgarten-worktrees" / "sg-7-kurz"

    def runner(self, prs, dirty="", branches="sg-7-kurz\n"):
        listing = (f"worktree {self.repo.root.as_posix()}\nHEAD a\nbranch refs/heads/main\n\n"
                   f"worktree {self.tree.as_posix()}\nHEAD b\nbranch refs/heads/sg-7-kurz\n\n")
        return FakeRunner([
            *self.repo.rules(),
            (r"branch --list", branches),
            (r"rev-parse refs/heads/sg-7-kurz", "abc"),
            (r"gh pr list", json.dumps(prs)),
            (r"worktree list --porcelain", listing),
            (r"git status --porcelain", dirty),
            (r"rev-list --left-right --count", "0\t0"),
            (r"backlog task list --json", json.dumps({"tasks": []})),
        ])

    def test_merged_pr_detaches_deletes_and_updates(self):
        self.tree.mkdir(parents=True)
        runner = self.runner([{"number": 2, "state": "CLOSED", "headRefOid": "old"},
                              {"number": 3, "state": "MERGED", "headRefOid": "abc"}])
        task.cleanup(runner, self.repo.root, "7")
        order = [runner.calls.index(runner.ran(p)[0]) for p in
                 (r"switch --quiet --detach", r"branch -D sg-7-kurz", r"pull --quiet --ff-only", r"fetch --quiet --prune")]
        self.assertEqual(order, sorted(order))
        self.assertFalse(runner.ran(r"worktree remove|rm "))
        self.assertTrue(runner.ran(r"backlog task list --json"))
        self.assertGreater(runner.calls.index(runner.ran(r"backlog task list --json")[0]),
                           runner.calls.index(runner.ran(r"branch -D sg-7-kurz")[0]))

    def test_failing_archive_does_not_fail_cleanup(self):
        self.tree.mkdir(parents=True)
        runner = self.runner([{"number": 3, "state": "MERGED", "headRefOid": "abc"}])
        runner.rules.insert(0, (r"rev-list --left-right --count", "1\t1"))
        task.cleanup(runner, self.repo.root, "7")
        self.assertTrue(runner.ran(r"branch -D sg-7-kurz"))
        self.assertIn("nicht ausgelagert", runner.messages[-1])

    def test_open_pr_aborts(self):
        runner = self.runner([{"number": 3, "state": "OPEN"}])
        with self.assertRaisesRegex(task.TaskError, "nicht MERGED"):
            task.cleanup(runner, self.repo.root, "7")
        self.assertFalse(runner.ran(r"branch -D|switch"))

    def test_no_pr_aborts(self):
        with self.assertRaisesRegex(task.TaskError, "kein PR"):
            task.cleanup(self.runner([]), self.repo.root, "7")

    def test_dirty_worktree_aborts(self):
        self.tree.mkdir(parents=True)
        runner = self.runner([{"number": 3, "state": "MERGED", "headRefOid": "abc"}], dirty="?? neu.txt")
        with self.assertRaisesRegex(task.TaskError, "nicht committete"):
            task.cleanup(runner, self.repo.root, "7")
        self.assertFalse(runner.ran(r"branch -D|switch"))

    def test_commits_after_merge_abort(self):
        self.tree.mkdir(parents=True)
        runner = self.runner([{"number": 3, "state": "MERGED", "headRefOid": "older"}])
        with self.assertRaisesRegex(task.TaskError, "nicht im gemergten PR"):
            task.cleanup(runner, self.repo.root, "7")
        self.assertFalse(runner.ran(r"branch -D|switch"))

    def test_missing_worktree_folder_aborts(self):
        runner = self.runner([{"number": 3, "state": "MERGED", "headRefOid": "abc"}])
        with self.assertRaisesRegex(task.TaskError, "fehlt"):
            task.cleanup(runner, self.repo.root, "7")
        self.assertFalse(runner.ran(r"branch -D|switch|git status"))

    def test_ambiguous_branch_aborts(self):
        with self.assertRaisesRegex(task.TaskError, "nicht eindeutig"):
            task.cleanup(self.runner([], branches="sg-7-a\nsg-7-b\n"), self.repo.root, "7")
        with self.assertRaisesRegex(task.TaskError, "nicht eindeutig"):
            task.cleanup(self.runner([], branches=""), self.repo.root, "7")


def item(nr, status="Done", parent=None, deps=(), archived=False):
    return {"id": f"SG-{nr}", "status": status, "parentTaskId": parent and f"SG-{parent}",
            "dependencies": [f"SG-{dep}" for dep in deps], "archived": archived}


class ArchivableTest(unittest.TestCase):
    def test_done_tasks_without_open_links(self):
        tasks = [item("1"), item("2", "To Do"), item("10"), item("3", "In Progress")]
        self.assertEqual(task.archivable(tasks, set()), ["1", "10"])

    def test_parent_of_open_subtask_stays(self):
        tasks = [item("4"), item("4.1", "To Do", parent="4"), item("5"), item("5.1", parent="5")]
        self.assertEqual(task.archivable(tasks, set()), ["5", "5.1"])

    def test_dependency_of_open_task_stays(self):
        tasks = [item("6"), item("7"), item("8", "To Do", deps=("6",)), item("9", deps=("7",))]
        self.assertEqual(task.archivable(tasks, set()), ["7", "9"])

    def test_task_with_local_branch_stays(self):
        self.assertEqual(task.archivable([item("11"), item("12")], {"11"}), ["12"])

    def test_numeric_order_and_lower_case_ids(self):
        tasks = [item("10.2"), item("2"), item("10.10"), {"id": "sg-3", "status": "Done"}]
        self.assertEqual(task.archivable(tasks, set()), ["2", "3", "10.2", "10.10"])

    def test_already_archived_is_ignored(self):
        self.assertEqual(task.archivable([item("1", archived=True)], set()), [])


class ArchiveTest(unittest.TestCase):
    def setUp(self):
        self.repo = Repo(status="Done", nr="7")
        self.addCleanup(self.repo.close)
        tasks = self.repo.root / "backlog" / "tasks"
        (tasks / "sg-8 - Offen.md").write_text("---\nid: SG-8\ntitle: Offen\nstatus: To Do\n---\n", encoding="utf-8")
        (tasks / "sg-9 - Auch-erledigt.md").write_text("---\nid: SG-9\ntitle: Auch erledigt\nstatus: Done\n---\n", encoding="utf-8")
        self.listing = {"tasks": [item("7"), item("8", "To Do"), item("9"), item("20")]}

    def runner(self, branches="", dirty="", push=(0, ""), ahead="0\t0"):
        runner = FakeRunner([
            *self.repo.rules(),
            (r"rev-list --left-right --count", ahead),
            (r"backlog task list --json", json.dumps(self.listing)),
            (r"branch --list", branches),
            (r"git status --porcelain", dirty),
            (r"git push", push),
        ])
        archive_dir = self.repo.root / "backlog" / "archive" / "tasks"

        def move(nr):
            def hook():
                archive_dir.mkdir(parents=True, exist_ok=True)
                source = next((self.repo.root / "backlog" / "tasks").glob(f"sg-{nr} - *.md"))
                source.rename(archive_dir / source.name)
            return hook
        runner.hooks = {r"backlog task archive SG-7$": move("7"), r"backlog task archive SG-9$": move("9")}
        return runner

    def test_moves_commits_only_archived_paths_and_pushes(self):
        runner = self.runner()
        self.assertEqual(task.archive(runner, self.repo.root), ["7", "9"])
        self.assertFalse(runner.ran(r"archive SG-8|archive SG-20"))
        commit = runner.ran(r"git commit")[0]
        self.assertIn("Backlog: 2 erledigte Tasks auslagern", commit)
        for path in ("backlog/tasks/sg-7 - Ein-langer-Titel.md", "backlog/archive/tasks/sg-7 - Ein-langer-Titel.md",
                     "backlog/tasks/sg-9 - Auch-erledigt.md", "backlog/archive/tasks/sg-9 - Auch-erledigt.md"):
            self.assertIn(path, commit.split(" -- ", 1)[1])
        self.assertNotIn("sg-8", commit)
        self.assertTrue(runner.ran(r"git push --quiet origin main:main"))

    def test_dry_run_changes_nothing(self):
        runner = self.runner()
        self.assertEqual(task.archive(runner, self.repo.root, dry_run=True), ["7", "9"])
        self.assertFalse(runner.ran(r"backlog task archive|git add|git commit|git push"))
        self.assertIn("SG-7, SG-9", runner.messages[-1])

    def test_branch_and_local_changes_keep_task(self):
        runner = self.runner(branches="sg-9-noch-offen\nfeature\n",
                             dirty=" M backlog/tasks/sg-7 - Ein-langer-Titel.md\0")
        self.assertEqual(task.archive(runner, self.repo.root), [])
        self.assertFalse(runner.ran(r"backlog task archive|git commit"))
        self.assertTrue(any("SG-7 übersprungen" in message for message in runner.messages))

    def test_main_folder_must_be_on_main(self):
        with self.assertRaisesRegex(task.TaskError, "Hauptordner"):
            task.archive(FakeRunner(self.repo.rules(top=self.repo.base / "wt")), self.repo.root)
        with self.assertRaisesRegex(task.TaskError, "nicht auf main"):
            task.archive(FakeRunner(self.repo.rules(branch="sg-7-x")), self.repo.root)

    def test_diverged_main_aborts_before_archiving(self):
        runner = self.runner(ahead="1\t2")
        with self.assertRaisesRegex(task.TaskError, "abgewichen"):
            task.archive(runner, self.repo.root)
        self.assertFalse(runner.ran(r"backlog task"))

    def test_rejected_push_reports_local_commit(self):
        runner = self.runner(push=(1, ""))
        with self.assertRaisesRegex(task.TaskError, "Push abgelehnt"):
            task.archive(runner, self.repo.root)
        self.assertTrue(runner.ran(r"git commit"))

    def test_missing_target_aborts_before_commit(self):
        runner = self.runner()
        runner.hooks = {}
        with self.assertRaisesRegex(task.TaskError, "nicht unter backlog/archive/tasks"):
            task.archive(runner, self.repo.root)
        self.assertFalse(runner.ran(r"git commit"))

    def test_failure_midway_commits_tasks_moved_before(self):
        runner = self.runner()
        del runner.hooks[r"backlog task archive SG-9$"]
        runner.rules.insert(0, (r"backlog task archive SG-9$", (1, "")))
        with self.assertRaisesRegex(task.TaskError, "SG-9 liegt nach"):
            task.archive(runner, self.repo.root)
        commit = runner.ran(r"git commit")[0]
        self.assertIn("Backlog: 1 erledigte Tasks auslagern", commit)
        self.assertIn("sg-7", commit)
        self.assertNotIn("sg-9", commit)
        self.assertTrue(runner.ran(r"git push"))

    def test_status_on_main_must_be_done(self):
        self.listing["tasks"].append(item("8"))  # Done only in another branch's copy
        runner = self.runner()
        self.assertEqual(task.archive(runner, self.repo.root), ["7", "9"])
        self.assertFalse(runner.ran(r"archive SG-8"))


class TaskFileTest(unittest.TestCase):
    def test_archived_task_names_restore(self):
        repo = Repo(nr="7")
        self.addCleanup(repo.close)
        archived = repo.root / "backlog" / "archive" / "tasks"
        archived.mkdir(parents=True)
        repo.task.rename(archived / repo.task.name)
        with self.assertRaisesRegex(task.TaskError, "ausgelagert.*backlog task restore SG-7"):
            task.task_file(repo.root, "7")


class StaleTest(unittest.TestCase):
    def test_lists_detached_merged_and_missing_without_deleting(self):
        repo = Repo()
        self.addCleanup(repo.close)
        trees = repo.base / "Sprachgarten-worktrees"
        listing = (f"worktree {repo.root.as_posix()}\nHEAD a\nbranch refs/heads/main\n\n"
                   f"worktree {(trees / 'sg-1-a').as_posix()}\nHEAD b\ndetached\n\n"
                   f"worktree {(trees / 'sg-2-b').as_posix()}\nHEAD c\nbranch refs/heads/sg-2-b\n\n"
                   f"worktree {(trees / 'sg-3-c').as_posix()}\nHEAD d\nbranch refs/heads/sg-3-c\n\n"
                   f"worktree {(trees / 'sg-4-d').as_posix()}\nHEAD e\nbranch refs/heads/sg-4-d\nprunable gitdir file points to non-existent location\n\n")
        runner = FakeRunner([
            *repo.rules(),
            (r"gh pr list --state merged", json.dumps([{"headRefName": "sg-2-b"}])),
            (r"worktree list --porcelain", listing),
            (r"git status --porcelain", ""),
        ])
        found = task.stale(runner, repo.root)
        self.assertEqual([p.name for p, _ in found], ["sg-1-a", "sg-2-b", "sg-4-d"])
        text = "\n".join(runner.messages)
        self.assertIn("git worktree remove ../Sprachgarten-worktrees/sg-1-a", text)
        self.assertIn("git worktree prune", text)
        self.assertFalse(runner.ran(r"worktree remove|worktree prune|branch -D"))


def review(stand, result, blockers=(), hints=()):
    lines = [
        "### Review SG-7 (Projektmanager, 2026-12-29)",
        "",
        f"Geprüft: Branch sg-7-kurz, Stand {stand}",
        "",
        "ok: K1, K2, K3",
        "",
        "Blockierend:",
        *(blockers or ["keine"]),
        "",
        "Hinweise:",
        *(hints or ["keine"]),
        "",
        f"REVIEW-ERGEBNIS: {result}",
    ]
    return "\n".join(lines)


class CompactReviewsTest(unittest.TestCase):
    LONG = "- K13: " + "Ein sehr langer Befund " * 10 + "mit Ende. Zweiter Satz."

    def notes(self, *reviews):
        return "\n\nNotiz der Sitzung.\n\n" + "\n\nKorrektur nach Review.\n\n".join(reviews) + "\n"

    def test_all_but_the_last_review_become_one_line(self):
        first = review("aaaaaaa", "BLOCKIERT", [self.LONG, "- K4 Build: rot."], ["- K9: dünn.", "- K6: Name."])
        second = review("bbbbbbb", "BLOCKIERT", ["- K2: fehlt."])
        last = review("ccccccc", "BESTANDEN")
        compacted, count = task.compact_notes(self.notes(first, second, last))
        self.assertEqual(count, 2)
        self.assertIn(last, compacted)
        self.assertEqual(compacted.count("### Review"), 1)
        lines = [line for line in compacted.split("\n") if line.startswith("- Frühere Runde")]
        self.assertEqual(len(lines), 2)
        self.assertTrue(lines[0].startswith("- Frühere Runde: Review 2026-12-29 (Projektmanager), Stand aaaaaaa: BLOCKIERT – Blocker K13: Ein sehr"))
        self.assertIn(" …; K4 Build: rot. – 2 Hinweise – korrigiert bis bbbbbbb", lines[0])
        self.assertNotIn("Zweiter Satz", lines[0])
        self.assertTrue(lines[1].endswith("BLOCKIERT – Blocker K2: fehlt. – 0 Hinweise – korrigiert bis ccccccc"))
        self.assertIn("Notiz der Sitzung.", compacted)
        self.assertEqual(compacted.count("Korrektur nach Review."), 2)

    def test_passed_earlier_round_names_the_next_stand(self):
        compacted, _ = task.compact_notes(self.notes(review("aaaaaaa", "BESTANDEN"), review("bbbbbbb", "BESTANDEN")))
        self.assertIn("Stand aaaaaaa: BESTANDEN – keine Blocker – 0 Hinweise – Folgestand bbbbbbb", compacted)

    def test_single_or_unfinished_review_stays(self):
        one = self.notes(review("aaaaaaa", "BLOCKIERT", ["- K2: fehlt."]))
        self.assertEqual(task.compact_notes(one), (one, 0))
        unfinished = one + "### Review SG-7 (Projektmanager, 2026-12-30)\n\nGeprüft: Stand bbbbbbb\n"
        self.assertEqual(task.compact_notes(unfinished), (unfinished, 0))

    def setup_repo(self, notes, newline="\n"):
        repo = Repo()
        self.addCleanup(repo.close)
        content = (TASK_FILE.format(nr="7", status="Done", assignee="[]")
                   + f"\n## Implementation Notes\n\n{task.NOTES_BEGIN}{notes}{task.NOTES_END}\n\n## Final Summary\n")
        repo.task.write_bytes(content.replace("\n", newline).encode("utf-8"))
        return repo

    def test_rewrites_only_the_notes_of_the_branch_task(self):
        repo = self.setup_repo(self.notes(review("aaaaaaa", "BLOCKIERT", ["- K2: fehlt."]), review("bbbbbbb", "BESTANDEN")), "\r\n")
        runner = FakeRunner(repo.rules(branch="sg-7-kurz"))
        self.assertEqual(task.compact_reviews(runner, repo.root), 1)
        content = repo.task.read_bytes().decode("utf-8")
        self.assertNotIn("\n", content.replace("\r\n", ""))
        self.assertIn("Stand aaaaaaa: BLOCKIERT – Blocker K2: fehlt.", content)
        self.assertTrue(content.startswith("---\r\nid: SG-7\r\n"))
        self.assertTrue(content.endswith(task.NOTES_END + "\r\n\r\n## Final Summary\r\n"))
        self.assertEqual(task.compact_reviews(runner, repo.root), 0)
        self.assertIn("Nichts zu kürzen", runner.messages[-1])

    def test_only_in_a_task_branch(self):
        repo = self.setup_repo(self.notes(review("aaaaaaa", "BESTANDEN"), review("bbbbbbb", "BESTANDEN")))
        before = repo.task.read_bytes()
        with self.assertRaisesRegex(task.TaskError, "Task-Branch"):
            task.compact_reviews(FakeRunner(repo.rules(branch="main")), repo.root)
        self.assertEqual(repo.task.read_bytes(), before)

    def test_missing_notes_section_aborts(self):
        repo = Repo()
        self.addCleanup(repo.close)
        with self.assertRaisesRegex(task.TaskError, "Implementation Notes"):
            task.compact_reviews(FakeRunner(repo.rules(branch="sg-7-kurz")), repo.root)


class RunnerTest(unittest.TestCase):
    def test_missing_program_is_a_task_error(self):
        with self.assertRaisesRegex(task.TaskError, "nicht ausführbar"):
            task.Runner().run(["sprachgarten-no-such-program-147"])


class CliTest(unittest.TestCase):
    def test_error_is_reported_with_exit_code(self):
        runner = FakeRunner([(r"git-common-dir", (1, ""))])
        self.assertEqual(task.main(["stale"], runner=runner, cwd="."), 1)


if __name__ == "__main__":
    unittest.main()
