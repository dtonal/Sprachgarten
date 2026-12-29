---
id: SG-147
title: >-
  Task-Ablauf (Start, PR, Aufräumen) als ein Werkzeug mit wenigen Freigaben
  ausführen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-29T10:43:40Z'
updated_date: '2026-12-29T11:02:01Z'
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
- [ ] #1 Ein Befehl startet einen Task: prüft, dass `main` synchron mit origin ist (bricht bei ahead und behind zugleich ab), setzt Status, Assignee und Plan, committet nur die eigene Task-Datei, pusht, legt Branch und Worktree nach Namenskonvention an und kopiert `local.properties` und `CLAUDE.local.md`
- [ ] #2 Ein Befehl erstellt den PR: pusht den Branch, erstellt den PR mit Beschreibung nach `.github/pull_request_template.md` aus einer Datei außerhalb des Repos, setzt `low-risk` nur, wenn der Diff keine Datei der Sperrliste aus doc-5 K12 berührt, und schaltet nur dann `--auto --squash` ein
- [ ] #3 Ein Befehl räumt nach dem Merge auf: prüft den PR-Status MERGED, verweigert bei nicht committeten Änderungen im Worktree, löst den Branch per `switch --detach`, löscht ihn und aktualisiert `main`; Worktree-Ordner werden nie gelöscht
- [ ] #4 Ein Befehl listet Worktrees, deren Branch gemergt oder gelöscht ist, und gibt dem Entwickler die Befehle zum Entfernen aus, ohne selbst zu löschen
- [ ] #5 Das Werkzeug ruft nie `gh pr merge --admin` auf und pusht nie Umsetzungscommits direkt auf `main`
- [ ] #6 Die Sperrlisten-Prüfung und die Abbruchfälle sind mit Unit-Tests abgedeckt, die in der CI laufen
- [ ] #7 Die nötigen Freigaben sind in `.claude/settings.json` und für Codex unter `.codex/` eingetragen; die Freigabe für einzelne Branches aus `settings.local.json` wird nicht mehr gebraucht
- [ ] #8 CLAUDE.md und AGENTS.md verweisen im Ablauf auf das Werkzeug statt auf die Einzelbefehle
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [ ] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [ ] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. tools/task/task.py mit Unterbefehlen start, pr, cleanup, stale (Python, nur stdlib).
2. Sperrliste aus doc-5 K12 als Funktion über geänderte Pfade und Diff-Inhalt (Entities, Version/Signierung in app/build.gradle.kts).
3. Abbruchfälle (main abgewichen, ungepushte Commits, nicht committete Änderungen, PR nicht MERGED) mit Unit-Tests, Git/gh über injizierbaren Runner.
4. CI-Schritt für die Tests, Freigaben in .claude/settings.json und .codex/rules, settings.local.json bereinigen.
5. CLAUDE.md und AGENTS.md auf das Werkzeug umstellen.
<!-- SECTION:PLAN:END -->
