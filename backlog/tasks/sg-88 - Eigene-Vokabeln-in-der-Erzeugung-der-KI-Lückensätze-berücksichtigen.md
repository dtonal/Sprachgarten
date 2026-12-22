---
id: SG-88
title: Eigene Vokabeln in der Erzeugung der KI-Lückensätze berücksichtigen
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-22T11:18:16Z'
updated_date: '2026-12-22T12:34:28Z'
labels:
  - ki
dependencies:
  - SG-78
ordinal: 77000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die Hintergrund-Erzeugung aus SG-78 nimmt nur Einträge des Lexikons als Kandidaten (doc-12 I4.2). Eigene Wörter aus personal.db zählen weder als Kandidaten noch zum bekannten Wortschatz der Anfrage (I5), und der Formabgleich (I7.3) kennt sie nicht. Sobald eigene Vokabeln trainiert werden, sollen sie wie Lexikon-Einträge behandelt werden.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Trainierte eigene Wörter sind Kandidaten nach doc-12 I4.2 und stehen im bekannten Wortschatz der Anfrage
- [ ] #2 Der Formabgleich erkennt eigene Wörter samt Formen als bekannt
- [ ] #3 Tests mit dem Fake decken eigene Wörter in Kandidaten, Anfrage und Prüfung ab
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
1. Entscheidung des Entwicklers zur automatischen Übermittlung für KI-Lückensätze in E16, E20 und I5 festhalten. 2. Trainierte eigene Einträge und Formen im GapSentenceGenerator für Auswahl, Anfrage und FormIndex ergänzen. SG-80 bearbeitet separat die freigeschalteten Einheiten. 3. Fake-Tests für Ziel, Wortschatz und Prüfung sowie Projektprüfungen und Review.
<!-- SECTION:PLAN:END -->
