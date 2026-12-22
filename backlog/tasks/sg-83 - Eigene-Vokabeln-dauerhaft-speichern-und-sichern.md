---
id: SG-83
title: Eigene Vokabeln dauerhaft speichern und sichern
status: To Do
assignee: []
created_date: '2026-12-22T07:34:08Z'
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
