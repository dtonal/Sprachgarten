---
id: SG-29
title: Worktree-Ablauf gegen ungepushte Commits und gesperrte Ordner absichern
status: To Do
assignee: []
created_date: '2026-12-02T19:12:17Z'
labels:
  - setup
  - workflow
milestone: m-0
dependencies: []
priority: medium
type: docs
ordinal: 30000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Beim Aufräumen nach SG-11 sind zwei Schwachstellen im Ablauf aus SG-12 aufgefallen:

1. Ein Backlog-Commit lag nur lokal auf main. Der SG-11-Worktree wurde von diesem Stand abgezweigt, der Squash-Merge von PR #3 hat den Commit mitgenommen, und lokales main lief danach von origin/main auseinander.
2. Der Worktree-Ordner ließ sich nach git worktree remove nicht löschen, weil Prozesse ihn als Arbeitsverzeichnis offen hielten: der Gradle-Daemon (./gradlew), der adb-Server (adb install) und die eigene Claude-Code-Sitzung. Der adb-Server läuft auch nach dem Ende der Sitzung weiter.

Der Ablauf in CLAUDE.md soll beides verhindern.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Schritt 1 prüft vor dem Anlegen des Worktrees, dass main weder vor noch hinter origin/main liegt, und pusht Backlog-Commits vorher
- [ ] #2 Schritt 7 beendet vor git worktree remove Gradle-Daemons und adb-Server und wird aus einer Sitzung ausgeführt, die nicht im Worktree steht
- [ ] #3 Stolperfallen nennen die Ursache, wenn Windows den Worktree-Ordner als belegt meldet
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
