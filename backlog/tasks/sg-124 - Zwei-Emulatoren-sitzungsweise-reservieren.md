---
id: SG-124
title: Zwei Emulatoren sitzungsweise reservieren
status: Done
assignee:
  - '@codex'
created_date: '2026-12-29T07:22:43Z'
updated_date: '2026-12-29T07:55:14Z'
labels: []
dependencies: []
ordinal: 126000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Parallele Sitzungen beliebiger Agenten brauchen getrennte Geräte für ihre UI-Prüfung.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Zwei unabhängige API-35-Instanzen exklusiv vergeben
- [x] #2 Dritte Sitzung wartet bis zur Freigabe und Abbruch hinterlässt keine dauerhafte Sperre
- [x] #3 Geräteauswahl und Ablauf für beide Agenten dokumentiert und Reservierung getestet
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Zwei separate API-35-Profile mit demselben Systemabbild starten und über lokale Ports pro Prozess reservieren. Agentenanweisungen und Tests ergänzen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Gemeinsames AVD scheiterte mit laufender schreibbarer Instanz. Zwei eigene Read-only-Profile lassen das Entwicklergerät unberührt. Drei parallele Prozesse real getestet, 5560 und 5562 gleichzeitig, dritter wartet und erhält danach 5560, alle per adb get-serialno bestätigt. Kaltstart unter Last über drei Minuten, Bootlimit auf zehn Minuten erhöht. Freier Platz wird ohne Zeitlimit abgewartet. Gradle assembleDebug testDebugUnitTest spotlessCheck lint grün, 3 Pooltests, 5 Codex- und 7 Claude-Hooktests sowie 220 Lexikon-Tests mit lokalem jsonschema grün. DoD 4 entfällt, keine App-UI geändert. Manuelles Merge wegen Agentenanweisungen.

### Review SG-124 (Projektmanager, 2026-12-29)
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Jede Sitzung reserviert einen von zwei Emulatoren für einen Prozess. Bei Vollbelegung wartet sie, beim Ende wird der Platz frei.
<!-- SECTION:FINAL_SUMMARY:END -->
