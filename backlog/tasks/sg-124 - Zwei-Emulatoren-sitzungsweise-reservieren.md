---
id: SG-124
title: Zwei Emulatoren sitzungsweise reservieren
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-29T07:22:43Z'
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
- [ ] #1 Zwei unabhängige API-35-Instanzen exklusiv vergeben
- [ ] #2 Dritte Sitzung wartet bis zur Freigabe und Abbruch hinterlässt keine dauerhafte Sperre
- [ ] #3 Geräteauswahl und Ablauf für beide Agenten dokumentiert und Reservierung getestet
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
Zwei isolierte Read-only-Instanzen des vorhandenen AVD per Python verwalten. Prozesssperren, gezielte ADB-Aufrufe und parallele Tests ergänzen. Agentenanweisungen aktualisieren.
<!-- SECTION:PLAN:END -->
