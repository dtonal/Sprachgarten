---
id: SG-118
title: Trainingseinheiten mit 30 Minuten starten
status: Done
assignee:
  - '@codex'
created_date: '2026-12-28T16:17:53Z'
updated_date: '2026-12-28T16:48:19Z'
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
- [x] #1 Auf dem Startbildschirm sind 30 Minuten als Sitzungsdauer auswählbar.
- [x] #2 Nach der Auswahl startet das Training mit einem Zeitbudget von 30 Minuten. Für das Sitzungsende gelten die bisherigen Regeln.
- [x] #3 Sitzungen mit 5, 10 und 20 Minuten lassen sich weiterhin wie bisher starten.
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
Zeitbudgets in SessionRules und Vorschau um 30 Minuten ergänzen. Vorauswahl und Sitzungsende prüfen, Tests und doc-8 aktualisieren. Projektprüfungen und Emulator mit allen vier Dauern.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Gemeinsame Budgetliste um 30 Minuten erweitert, sessionRulesVersion gemäß doc-8 S9 auf 5 erhöht. 10 Minuten bleiben vorausgewählt. SessionStarterTest prüft gespeichertes Budget, letzte Antwort und Zeitgrenze bei 1.800.000 ms. Nach Korrektur der Zeilenenden mit spotlessApply sind assembleDebug, testDebugUnitTest (1101 Tests), spotlessCheck und lint grün (21 Lint-Warnungen). Separater API-35-Emulator wegen paralleler Nutzung des Pixel 8. Alle vier Dauern gewählt, erste Übung erreicht und beendet. Screenshots unter captures/sg-118/01-start.png bis 09-training-20.png, 02-auswahl-30.png und 03-training-30.png für die neue Option.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
30 Minuten ergänzen die bisherigen Sitzungsdauern. Zeitmessung und Endregeln bleiben gleich. Vorschau, doc-8 und Änderungsverlauf sind aktualisiert.
<!-- SECTION:FINAL_SUMMARY:END -->
