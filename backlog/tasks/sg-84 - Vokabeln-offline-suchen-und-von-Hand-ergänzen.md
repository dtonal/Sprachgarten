---
id: SG-84
title: Vokabeln offline suchen und von Hand ergänzen
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-22T07:34:15Z'
updated_date: '2026-12-22T08:45:29Z'
labels: []
dependencies:
  - SG-83
priority: medium
type: feature
ordinal: 73000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Beide Quellen durchsuchen und Treffer oder neue Wörter für das Training vormerken. Grundlage ist SG-76, doc-3 E20. Nur Spanisch.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Suche nach Formen, Akzenten und deutschen Bedeutungen ist getestet
- [ ] #2 Pflichtfelder, Mehrdeutigkeit und Dubletten werden offline geprüft
- [ ] #3 Vormerken und Zurücknehmen ohne Lernstandsverlust sind im Emulator geprüft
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
1. Offline-Suche für beide spanischen Quellen nach E20 implementieren und Rangfolge, Formen und Akzente testen. 2. Treffer mit Lernstatus und Vormerkung sowie Formular mit Validierung, Dublettenprüfung und Sicherungshinweis integrieren. 3. Vormerken und Zurücknehmen im Emulator prüfen, Projektprüfungen und Review durchführen.
<!-- SECTION:PLAN:END -->
