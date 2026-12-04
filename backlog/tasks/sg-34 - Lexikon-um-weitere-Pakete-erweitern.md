---
id: SG-34
title: Lexikon um weitere Pakete erweitern
status: To Do
assignee: []
created_date: '2026-12-04T06:31:05Z'
labels:
  - lexikon
  - daten
  - ki
dependencies:
  - SG-10.7
references:
  - backlog/docs/konzept/doc-6 - Sprachgarten-–-Datenquellen-für-das-Lexikon.md
  - tools/lexicon/README.md
priority: low
ordinal: 40000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Seit dem 04.12.2026 wird das Lexikon in Stufen angereichert (doc-6 Q4): Pilotpaket (50 Einträge, SG-10.4), Startpaket für das MVP (ca. 300 Wörter je Sprache, SG-10.7 bzw. SG-33), weitere Pakete erst danach. Diese Task ist die nächste Stufe für Spanisch.

Sie startet erst, wenn zwei Bedingungen erfüllt sind: Das MVP hat sich bewährt, Übungsleiter und Datenformat passen also, und die vorhandenen Wörter werden knapp (an der Fortschrittsanzeige bzw. am Lernstand von Person A ablesbar). Ändert sich bis dahin das Format (doc-7), wird es zuerst an den angereicherten Einträgen nachgezogen.

Größe des nächsten Pakets ist beim Start festzulegen; die Paketgrößen sind Richtwerte. Ablauf wie SG-10.7 (Batch-API, Key nur beim Entwickler, zweite Prüfrunde, Stichprobe, Sicherung).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Vor dem Start ist mit dem Entwickler festgehalten, dass das MVP sich bewährt hat und die Wörter knapp werden, und wie viele Einträge die nächste Stufe umfasst
- [ ] #2 Die nächste Stufe des spanischen Lexikons ist mit dem Werkzeug aus SG-10.4 angereichert, durch die zweite Prüfrunde gelaufen und übernommen; enrich.py check meldet keine Fehler
- [ ] #3 Eine Stichprobe gegen ein Wörterbuch ist geprüft und die Fehlerquote dokumentiert
- [ ] #4 Die App-Datei des Lexikons ist neu gebaut, der Lernstand bleibt über die stabilen IDs erhalten
- [ ] #5 Die tatsächlichen API-Kosten sind in den Notizen festgehalten, der Key ist danach widerrufen, die Sicherung in Google Drive ist aktuell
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
