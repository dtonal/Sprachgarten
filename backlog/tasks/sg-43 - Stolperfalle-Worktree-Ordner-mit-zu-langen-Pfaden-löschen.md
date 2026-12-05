---
id: SG-43
title: 'Stolperfalle: Worktree-Ordner mit zu langen Pfaden löschen'
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-05T20:13:00Z'
labels:
  - workflow
dependencies: []
priority: low
ordinal: 48000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Beim Aufräumen von SG-27 brach git worktree remove mit „Filename too long“ ab: Pfade im build-Ordner des Worktrees überschritten die Windows-Grenze. Git hatte den Worktree schon abgemeldet, der Ordner blieb liegen. Der Ablauf in CLAUDE.md (Schritt 7, Stolperfallen) nennt diesen Fall noch nicht.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 CLAUDE.md beschreibt in Schritt 7 und unter Stolperfallen, wie ein Worktree-Ordner mit zu langen Pfaden gelöscht wird
- [ ] #2 Der beschriebene Befehl nutzt einen ausgeschriebenen Pfad ohne Variablen und läuft über die Rückfrage aus SG-36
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
CLAUDE.md: Schritt 7 um einen Unterpunkt für „Filename too long“ ergänzen, Stolperfallen um einen Eintrag. Branch, PR.
<!-- SECTION:PLAN:END -->
