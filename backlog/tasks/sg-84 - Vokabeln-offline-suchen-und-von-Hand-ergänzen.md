---
id: SG-84
title: Vokabeln offline suchen und von Hand ergänzen
status: Done
assignee:
  - '@codex'
created_date: '2026-12-22T07:34:15Z'
updated_date: '2026-12-22T09:01:01Z'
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
- [x] #1 Suche nach Formen, Akzenten und deutschen Bedeutungen ist getestet
- [x] #2 Pflichtfelder, Mehrdeutigkeit und Dubletten werden offline geprüft
- [x] #3 Vormerken und Zurücknehmen ohne Lernstandsverlust sind im Emulator geprüft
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
1. Offline-Suche für beide spanischen Quellen nach E20 implementieren und Rangfolge, Formen und Akzente testen. 2. Treffer mit Lernstatus und Vormerkung sowie Formular mit Validierung, Dublettenprüfung und Sicherungshinweis integrieren. 3. Vormerken und Zurücknehmen im Emulator prüfen, Projektprüfungen und Review durchführen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
E20 über aktives spanisches Lexikon und private Einträge. Separate Suche ohne Änderung an der Antwortbewertung. Lernstatus wird nur gelesen. Formular nutzt die Validierung und Dublettenprüfung aus SG-83. Bei gleicher deutscher Aufgabe neuen Hinweis verlangen. Offline im Emulator mit Testlexikon geprüft, da das lokal konfigurierte Asset noch Schema 3 statt 4 hat und beim Start scheitert. Nur im Worktree auf Testlexikon umgestellt. Screenshots unter captures/sg-84, 01b bis 03 casa vormerken und zurücknehmen, 04 bis 06 remar speichern und Vormerkung zurücknehmen, 07 bis 09 ser nach einer Übung weiterhin im Training während estar vorgemerkt und wieder zurückgenommen wird. Gradle assembleDebug, testDebugUnitTest (559), spotlessCheck und lint grün. 201 Lexikon-Tests mit isoliertem jsonschema sowie 7 Claude- und 5 Codex-Hook-Tests grün. Diff geprüft. SG-85 übernimmt die Einplanung, SG-86 die optionale KI.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Spanische Vokabeln offline über beide Quellen finden, eigene Einträge mit Sicherungshinweis ergänzen und Vormerkungen unabhängig vom Lernstand verwalten. Suchreihenfolge und Formen getestet, Bedienung im Emulator geprüft.
<!-- SECTION:FINAL_SUMMARY:END -->
