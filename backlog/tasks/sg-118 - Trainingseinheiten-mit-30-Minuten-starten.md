---
id: SG-118
title: Trainingseinheiten mit 30 Minuten starten
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-28T16:17:53Z'
updated_date: '2026-12-28T16:26:36Z'
labels: []
dependencies: []
ordinal: 117000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Als Nutzer möchte ich eine halbe Stunde am Stück trainieren können, ohne dafür mehrere kürzere Sitzungen starten zu müssen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Auf dem Startbildschirm sind 30 Minuten als Sitzungsdauer auswählbar.
- [ ] #2 Nach der Auswahl startet das Training mit einem Zeitbudget von 30 Minuten. Für das Sitzungsende gelten die bisherigen Regeln.
- [ ] #3 Sitzungen mit 5, 10 und 20 Minuten lassen sich weiterhin wie bisher starten.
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
Zeitbudgets in SessionRules und Vorschau um 30 Minuten ergänzen. Vorauswahl und Sitzungsende prüfen, Tests und doc-8 aktualisieren. Projektprüfungen und Emulator mit allen vier Dauern.
<!-- SECTION:PLAN:END -->
