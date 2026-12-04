---
id: SG-36
title: Löschbefehle nur nach Rückfrage ausführen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-04T18:38:43Z'
updated_date: '2026-12-04T18:38:51Z'
labels:
  - workflow
dependencies: []
priority: medium
ordinal: 42000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Im Auto-Modus fragt Claude Code nicht bei jedem Befehl nach, eine Sicherheitsprüfung entscheidet. Ein Löschbefehl wie `rm -rf` lief beim Aufräumen von SG-10.4 ohne Rückfrage durch. Bash ist nicht auf die Arbeitsordner beschränkt; ein Pfadfehler (z. B. eine leere Variable im Pfad) kann Daten außerhalb des gedachten Ziels löschen. Am meisten gefährdet ist nicht committete Arbeit in Worktrees, auch von parallelen Sitzungen, und die private Lexikon-Ablage.
Ziel: Löschbefehle fragen immer den Entwickler, über `ask`-Regeln in `.claude/settings.json`. Das ist keine lückenlose Grenze (Löschen geht auch über Skripte), verhindert aber versehentliche Fälle. Eine echte Schreibgrenze (Sandbox) ist nicht Teil dieses Tasks.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 In .claude/settings.json fragen rm, rmdir, Remove-Item, del und git clean immer nach, auch in verketteten Befehlen
- [ ] #2 Geprüft ist, dass die Regeln greifen (Probelauf), und wie sie sich im Auto-Modus verhalten
- [ ] #3 CLAUDE.md nennt die Regel und ihre Grenzen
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
1. ask-Regeln für rm, rmdir, Remove-Item, del und git clean in .claude/settings.json (Bash und, falls vorhanden, PowerShell-Werkzeug).
2. Verhalten prüfen: Probelauf headless im Worktree (Befehl wird ohne Freigabe abgelehnt), Verhalten im Auto-Modus laut Doku klären.
3. CLAUDE.md: Regel und Grenzen nennen (an einer Stelle, die nicht mit SG-35 kollidiert).
4. Review durch den Projektmanager, PR (nicht low-risk).
<!-- SECTION:PLAN:END -->
