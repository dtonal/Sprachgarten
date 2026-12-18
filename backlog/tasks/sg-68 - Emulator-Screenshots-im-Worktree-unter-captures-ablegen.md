---
id: SG-68
title: Emulator-Screenshots im Worktree unter captures/ ablegen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-18T13:39:40Z'
updated_date: '2026-12-18T13:45:01Z'
labels:
  - workflow
dependencies: []
priority: low
ordinal: 57000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
In CLAUDE.md steht für den Emulator-Nachweis noch `adb exec-out screencap -p > screen.png`. Bisher landeten Screenshots dadurch im Temp-Verzeichnis, und jedes Lesen dort löste eine Rückfrage beim Entwickler aus, weil es außerhalb der Arbeitsordner liegt. Der Ordner /captures ist schon in .gitignore. Screenshots sollen deshalb direkt nach captures/sg-<nr>/ im Worktree des Tasks geschrieben werden, nummeriert und mit sprechendem Namen. So entfällt die Rückfrage, und der Entwickler findet die Nachweise im Worktree wieder.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Der Emulator-Abschnitt in CLAUDE.md schreibt Screenshots nach captures/sg-<nr>/ im Worktree (mit mkdir -p), mit dem Hinweis, dass /captures ignoriert ist und nicht ins Repo gehört
- [x] #2 Ein Test mit git check-ignore zeigt, dass Dateien unter captures/ ignoriert werden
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
1. Emulator-Abschnitt in CLAUDE.md: Screenshot-Befehl auf captures/sg-<nr>/ im Worktree umstellen (mkdir -p, nummerierte sprechende Namen), Hinweis: /captures ist ignoriert, nicht ins Repo.
2. Mit git check-ignore prüfen, dass captures/ ignoriert wird.
3. Abschluss, Review durch den projektmanager, PR ohne low-risk (CLAUDE.md).
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung: Emulator-Abschnitt in CLAUDE.md schreibt Screenshots mit mkdir -p nach captures/sg-<nr>/ im Worktree, nummeriert und mit sprechendem Namen; ein Absatz erklärt, warum nicht ins Temp-Verzeichnis (Rückfrage bei jedem Lesen außerhalb der Arbeitsordner) und dass /captures in .gitignore steht.
Prüfung: git check-ignore -v captures/sg-68/01-start.png meldet .gitignore:8:/captures (Exit 0).
DoD #1 bis #4 entfallen: Der Task ändert nur CLAUDE.md, keinen Code, keine Oberfläche.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
CLAUDE.md: Emulator-Screenshots kommen nach captures/sg-<nr>/ im Worktree statt ins Temp-Verzeichnis; /captures ist per .gitignore ausgeschlossen (mit git check-ignore geprüft). Nur Dokumentation.
<!-- SECTION:FINAL_SUMMARY:END -->
