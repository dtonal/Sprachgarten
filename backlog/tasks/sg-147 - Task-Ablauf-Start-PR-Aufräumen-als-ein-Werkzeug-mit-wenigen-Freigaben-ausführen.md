---
id: SG-147
title: >-
  Task-Ablauf (Start, PR, Aufräumen) als ein Werkzeug mit wenigen Freigaben
  ausführen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-29T10:43:40Z'
updated_date: '2026-12-29T11:19:53Z'
labels: []
milestone: m-5
dependencies: []
priority: high
type: enhancement
ordinal: 150000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Start, Worktree-Anlage, PR mit Label und Auto-Merge sowie das Aufräumen nach dem Merge bestehen heute aus 10 bis 15 Einzelbefehlen. CLAUDE.md beschreibt sie als Text, und jede Sitzung baut sie neu zusammen. Das kostet viele Tool-Aufrufe und Tokens, löst Rückfragen bei Berechtigungen aus und ist fehleranfällig. Belege dafür sind die Warnung vor ungepushten Commits auf `main` und eine Freigabe in `settings.local.json`, die nur für einen einzigen Branch gilt (`branch -D`). Die Entscheidung über `low-risk` nach der Sperrliste in doc-5 K12 wird außerdem jedes Mal von Hand getroffen. Ein gemeinsames Werkzeug für Claude Code und Codex macht diese Schritte reproduzierbar und braucht nur eine Freigabe.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Ein Befehl startet einen Task: prüft, dass `main` synchron mit origin ist (bricht bei ahead und behind zugleich ab), setzt Status, Assignee und Plan, committet nur die eigene Task-Datei, pusht, legt Branch und Worktree nach Namenskonvention an und kopiert `local.properties` und `CLAUDE.local.md`
- [x] #2 Ein Befehl erstellt den PR: pusht den Branch, erstellt den PR mit Beschreibung nach `.github/pull_request_template.md` aus einer Datei außerhalb des Repos, setzt `low-risk` nur, wenn der Diff keine Datei der Sperrliste aus doc-5 K12 berührt, und schaltet nur dann `--auto --squash` ein
- [x] #3 Ein Befehl räumt nach dem Merge auf: prüft den PR-Status MERGED, verweigert bei nicht committeten Änderungen im Worktree, löst den Branch per `switch --detach`, löscht ihn und aktualisiert `main`; Worktree-Ordner werden nie gelöscht
- [x] #4 Ein Befehl listet Worktrees, deren Branch gemergt oder gelöscht ist, und gibt dem Entwickler die Befehle zum Entfernen aus, ohne selbst zu löschen
- [x] #5 Das Werkzeug ruft nie `gh pr merge --admin` auf und pusht nie Umsetzungscommits direkt auf `main`
- [x] #6 Die Sperrlisten-Prüfung und die Abbruchfälle sind mit Unit-Tests abgedeckt, die in der CI laufen
- [x] #7 Die nötigen Freigaben sind in `.claude/settings.json` und für Codex unter `.codex/` eingetragen; die Freigabe für einzelne Branches aus `settings.local.json` wird nicht mehr gebraucht
- [x] #8 CLAUDE.md und AGENTS.md verweisen im Ablauf auf das Werkzeug statt auf die Einzelbefehle
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [x] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. tools/task/task.py mit Unterbefehlen start, pr, cleanup, stale (Python, nur stdlib).
2. Sperrliste aus doc-5 K12 als Funktion über geänderte Pfade und Diff-Inhalt (Entities, Version/Signierung in app/build.gradle.kts).
3. Abbruchfälle (main abgewichen, ungepushte Commits, nicht committete Änderungen, PR nicht MERGED) mit Unit-Tests, Git/gh über injizierbaren Runner.
4. CI-Schritt für die Tests, Freigaben in .claude/settings.json und .codex/rules, settings.local.json bereinigen.
5. CLAUDE.md und AGENTS.md auf das Werkzeug umstellen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- Werkzeug tools/task/task.py (nur Standardbibliothek) mit start, pr, cleanup, stale. Externe Befehle laufen über einen austauschbaren Runner; die Tests (tools/task/test_task.py, 35 Fälle) ersetzen git, gh und backlog durch Regeln über die Befehlszeile.
- Sperrliste K12 als blocked_reasons(): feste Pfade und Präfixe aus doc-5, Entities der Lerner-DB und von personal.db am Inhalt erkannt (@Entity, @Database, @DatabaseView, @TypeConverter, @Fts4, Migration in alter oder neuer Fassung), app/build.gradle.kts nur bei geänderten Zeilen zu signingConfig, versionCode, versionName, SPRACHGARTEN_. Gegenprobe an echten PRs: #139 (CLAUDE.md) ohne Label, #138 und #137 low-risk, wie tatsächlich vergeben.
- Die Backlog-CLI wird unter Windows über node und cli.js aufgerufen, nicht über backlog.cmd, damit cmd.exe Plantexte mit Anführungszeichen und Umbrüchen nicht zerlegt.
- Beim Ahead-Fall pusht start nur, wenn alle ungepushten Commits auf main ausschließlich backlog/ ändern; sonst Abbruch.
- pr schreibt die Entscheidung in die Zeile low-risk: der Beschreibung (Kopie im Temp-Verzeichnis), die Vorlage bleibt unverändert. Die übrigen low-risk-Bedingungen (Tests, lokales Review) prüft das Werkzeug nicht, sie bleiben beim Review.
- Freigaben: .claude/settings.json (Bash und PowerShell), .codex/rules/task.rules (prefix_rule nur für die vier Unterbefehle, geprüft mit codex execpolicy check). Die lokale Freigabe für branch -D sg-114-lesetext-anfrage ist aus der settings.local.json des Hauptordners entfernt (nicht versioniert).
- CI-Schritt Task tool tests; Guard-Test von Codex um Aufrufe des Werkzeugs ergänzt.
- stale gegen das echte Repo ausgeführt: 42 Worktrees gelistet, einer mit nicht committeten Änderungen markiert (sg-81.1).
- DoD #4 entfällt: keine UI-Änderung.
- low-risk: nein, der PR berührt CLAUDE.md, AGENTS.md, .claude/, .codex/ und .github/ (Sperrliste K12); der Entwickler merged.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Neues Werkzeug tools/task/task.py führt Task-Start (Sync-Prüfung, Status, Commit nur der Task-Datei, Push, Branch und Worktree), PR (Push, Titel aus Task, low-risk und Auto-Merge nur ohne Treffer der K12-Sperrliste), Aufräumen nach dem Merge (MERGED-Prüfung, detach, branch -D, main aktualisieren) und eine Liste veralteter Worktrees mit Entfernungsbefehlen als je einen Befehl aus. Nie --admin, keine Umsetzungscommits auf main, keine Löschung von Worktree-Ordnern. 35 Unit-Tests in der CI, Freigaben für Claude Code und Codex, CLAUDE.md und AGENTS.md verweisen auf das Werkzeug.
<!-- SECTION:FINAL_SUMMARY:END -->
