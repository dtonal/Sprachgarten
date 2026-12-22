---
id: SG-83
title: Eigene Vokabeln dauerhaft speichern und sichern
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-22T07:34:08Z'
updated_date: '2026-12-22T07:55:42Z'
labels: []
dependencies: []
priority: medium
type: feature
ordinal: 72000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Privates Room-Repository neben dem ausgelieferten Lexikon einführen. E7 und E9 für eigene Inhalte ergänzen. Grundlage ist SG-76, doc-3 E20. Nur Spanisch.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Stabile UUIDs, beide Quellen und fehlende Verweise sind bei Update und Wiederherstellung getestet
- [ ] #2 Backup enthält private DB samt WAL und Lernerdaten, keine Caches oder Keys
- [ ] #3 Migrationen, Dubletten und Validierung nach E20 sind getestet, Architekturregeln sind nachgezogen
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
1. Eigenes spanisches Eingabemodell ohne Rang, Normalisierung und Validierung nach E20 testen. 2. personal.db mit UUIDv4 und Repository für beide Quellen, Korrekturen und fehlende IDs ergänzen. 3. Vormerkungen per Migration in learner.db speichern. Backup-Regeln, E7, E9 und Architektur aktualisieren. 4. Wiederherstellung, Dubletten und Migrationen mit Room testen, Projektprüfungen und Review durchführen.
<!-- SECTION:PLAN:END -->
