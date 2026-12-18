---
id: SG-59
title: Spanisches Startpaket auf Formatversion 2 heben
status: To Do
assignee: []
created_date: '2026-12-18T07:03:52Z'
labels:
  - lexikon
  - daten
  - ki
milestone: m-2
dependencies:
  - SG-58
documentation:
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
  - >-
    backlog/docs/konzept/doc-7 -
    Sprachgarten-–-Austauschformat-für-Lexikon-Daten.md
priority: high
type: task
ordinal: 45800
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die angereicherten Einträge des Startpakets bekommen Kennzeichnung (units je Beispielsatz) und Formangaben (inflection) nach doc-7 F10 und doc-11 G16.1. Arbeitsanweisung der Anreicherung erweitern, Nachanreicherung per Batch (submit und collect führt nur der Entwickler aus), Gegenprüfung und Abgleich aus dem Werkzeug, Übernahme, Sicherung. IDs, Bedeutungen und Sätze bleiben unverändert. Die Einschränkung aus SG-47 entfällt für künftige Sätze. Die erweiterte Arbeitsanweisung gilt danach auch für SG-34.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die Arbeitsanweisung verlangt Kennzeichnung und Formangaben nach doc-7 F10 und behandelt feste Wendungen als Chunk (doc-11 G11.3)
- [ ] #2 Alle angereicherten Einträge des Startpakets haben Formatversion 2, die Gegenprüfung meldet keine Fehler, Warnungen sind gesichtet
- [ ] #3 Die Abdeckung entlang der Progression ist mit der neuen Kennzeichnung neu berechnet und in doc-11 G5 nachgetragen (nur Zahlen)
- [ ] #4 Die private Sicherung ist aktualisiert (tools/lexicon/README.md, Abschnitt Sicherung)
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
