---
id: SG-85
title: Vorgemerkte und eigene Wörter ins Training einplanen
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-22T07:34:22Z'
updated_date: '2026-12-22T11:55:50Z'
labels: []
dependencies:
  - SG-83
  - SG-84
priority: medium
type: feature
ordinal: 74000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Wortauswahl und Übungen nach doc-8 S4 und doc-4 R2 für persönliche Einträge erweitern. Grundlage ist SG-76, doc-3 E20. Nur Spanisch.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Reihenfolge, Ersatz, Tageslimit, Abbruch und Überlast sind getestet
- [ ] #2 Bewertung, Endstufe und Satzfreigabe sind für beide Quellen getestet
- [ ] #3 Offline-Sitzung mit eigenem Wort und Wiederholung ist im Emulator geprüft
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
1. SessionStarter und SessionPlanner um priorisierte Vormerkungen, eigene Einträge und Dublettenschutz erweitern. 2. Vormerkung mit erster Antwort atomar entfernen, Übungen und Satzfreigabe nach R2 prüfen. 3. Auswahl, Abbruch, Überlast, Bewertung und Wiederholung testen, Changelog ergänzen. 4. Gradle-Prüfungen, Offline-Test im Emulator, Review und PR.
<!-- SECTION:PLAN:END -->
