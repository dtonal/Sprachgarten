---
id: SG-68
title: Emulator-Screenshots im Worktree unter captures/ ablegen
status: To Do
assignee: []
created_date: '2026-12-18T13:39:40Z'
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
- [ ] #1 Der Emulator-Abschnitt in CLAUDE.md schreibt Screenshots nach captures/sg-<nr>/ im Worktree (mit mkdir -p), mit dem Hinweis, dass /captures ignoriert ist und nicht ins Repo gehört
- [ ] #2 Ein Test mit git check-ignore zeigt, dass Dateien unter captures/ ignoriert werden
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
