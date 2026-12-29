# Task-Werkzeug (SG-147)

`tools/task/task.py` führt Start, PR und Aufräumen eines Tasks als je einen Befehl aus, dazu das Kürzen früherer Reviews und das Auslagern erledigter Tasks (Arbeitsablauf in `CLAUDE.md`). Es nutzt nur die Python-Standardbibliothek und bricht bei jeder verletzten Vorbedingung ab, bevor es etwas ändert. Freigegeben in `.claude/settings.json` und `.codex/rules/task.rules`. Es ruft nie `gh pr merge --admin` auf, pusht auf `main` nur Backlog-Commits (Start eines Tasks, Auslagern erledigter Tasks) und löscht keine Worktree-Ordner.

Tests: `python -B -m unittest discover -s tools/task`.

## `start <nr> <kurztitel> [--agent claude|codex] [--plan-file <datei>]`

Im Hauptordner auf `main`. Der Befehl

- holt origin und bricht ab, wenn `main` zugleich ahead und behind ist (dann den Entwickler fragen) oder ungepushte Commits außerhalb von `backlog/` hat; vorhandene Backlog-Commits pusht er, fehlende zieht er nach,
- verweigert einen Task, der Done ist oder In Progress bei einem anderen Agenten,
- setzt Status, Assignee und Plan (Plan als UTF-8-Datei im Scratchpad; ohne `--plan-file` bleibt der Plan unverändert),
- committet nur die eigene Task-Datei als `Backlog: SG-<nr> starten` und pusht,
- legt Branch `sg-<nr>-<kurztitel>` und Worktree `../Sprachgarten-worktrees/<branch>` an und kopiert `local.properties` und `CLAUDE.local.md`.

Der Start wird auf `main` committet, damit Backlog-Board und GitHub sofort zeigen, dass der Task in Arbeit ist. Der Task-Branch zweigt erst danach ab, deshalb gibt es beim Squash-Merge keinen Konflikt in der Task-Datei. Wird ein Task abgebrochen, ihn auf `main` wieder auf To Do setzen.

Die Sitzung, die den Worktree angelegt hat, arbeitet direkt darin weiter. Eine neue Sitzung im Worktree-Ordner ist nur nötig, wenn der Agent Dateien des Branches beim Start laden muss (z. B. einen im Branch neu angelegten Subagenten unter `.claude/agents/`).

## `pr [--body-file <datei>]`

Im Worktree, alles committet. Die Beschreibung folgt `.github/pull_request_template.md` und liegt als Datei im Scratchpad, nicht im Repo (sonst bricht der Befehl ab). Der Befehl

- pusht den Branch,
- prüft den Diff gegen die Sperrliste aus doc-5 K12 (Entities der Lerner-DB und von `personal.db` erkennt er an Room-Annotationen, `app/build.gradle.kts` nur bei Zeilen zu Signierung und Version),
- schreibt die Entscheidung in die Zeile `low-risk:` der Beschreibung und erstellt den PR mit dem Titel aus der Task-Datei,
- setzt nur ohne Treffer `low-risk` und schaltet `--auto --squash` ein.

Gibt es den PR schon, pusht er nur und meldet, wenn das Label nicht mehr zur Sperrliste passt (Label dann von Hand anpassen, Skill `review-workflow`). Die übrigen `low-risk`-Bedingungen (Tests, lokales Review) prüft das Werkzeug nicht.

## `compact-reviews`

Im Worktree eines Task-Branches, nach einer Folgerunde des `projektmanager` (doc-5, Ablage). Kürzt in den Implementation Notes der Task-Datei des Branches jedes vollständige Review außer dem letzten auf eine Zeile:

```
- Frühere Runde: Review <Datum> (<Reviewer>), Stand <hash>: BLOCKIERT – Blocker K13: <erster Satz> – 3 Hinweise – korrigiert bis <hash der nächsten Runde>
```

Ein Review reicht von der Überschrift `### Review SG-<nr> (…)` bis zur Zeile `REVIEW-ERGEBNIS: …`; ein Review ohne diese Zeile bleibt unverändert, ebenso alle übrigen Notizen. Danach die Task-Datei committen. Das Werkzeug kürzt nur, es committet nicht.

## `cleanup <nr>` und `stale`

Siehe Skill `aufraeumen` (`.claude/skills/aufraeumen/SKILL.md`). `cleanup` ruft zum Schluss `archive` auf; scheitert das, bleibt der Branch trotzdem gelöscht, und das Werkzeug nennt den Grund.

## `archive [--dry-run]`

Lagert erledigte Tasks aus `backlog/tasks/` nach `backlog/archive/tasks/` aus (SG-152), damit `task list`, `task search` und Grep-Suchen nur offene Arbeit zeigen. `backlog task view <nr>` liest ausgelagerte Tasks weiter, `backlog task restore <nr>` holt einen zurück.

- **Wer und wann:** automatisch durch `cleanup` nach jedem Merge, also der Agent, der aufräumt. Von Hand, wenn `cleanup` das Auslagern meldet oder übersprungen hat; `--dry-run` zeigt nur die Auswahl.
- **Auswahl:** Status Done auf `main` (das setzt erst der Merge, also ist der PR gemergt). Es bleiben Tasks mit lokalem Branch `sg-<nr>-*` (PR offen oder noch nicht aufgeräumt), Eltern eines nicht erledigten Tasks, Tasks, von denen ein nicht erledigter Task abhängt, und Task-Dateien mit lokalen Änderungen. So zeigen Verweise aus offenen Tasks nie ins Archiv, und die Task-Datei eines Branches liegt während Review und PR immer unter `backlog/tasks/`.
- **Ablauf:** Aus dem Worktree oder dem Hauptordner; wirkt immer auf den Hauptordner, der auf `main` stehen muss, mit demselben Abgleich wie `start` (bricht ab, wenn `main` zugleich ahead und behind ist). Lagert jeden Task mit `backlog task archive SG-<nr>` aus, committet nur diese Pfade als `Backlog: <n> erledigte Tasks auslagern` (IDs im Body) und pusht. Dateien paralleler Sitzungen bleiben unberührt. Lehnt origin den Push ab, bleibt der Commit lokal; der nächste `start` pusht ihn, ist `main` abgewichen, den Entwickler fragen.

Branches alter, schon gemergter Tasks, die nie aufgeräumt wurden, halten ihren Task in `backlog/tasks/`, bis `cleanup <nr>` läuft.
