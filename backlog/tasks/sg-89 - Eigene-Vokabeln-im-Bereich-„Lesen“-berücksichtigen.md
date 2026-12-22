---
id: SG-89
title: Eigene Vokabeln im Bereich „Lesen“ berücksichtigen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-22T13:37:39Z'
updated_date: '2026-12-22T14:39:26Z'
labels:
  - ki
dependencies:
  - SG-80
priority: medium
ordinal: 78000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Nach SG-80 zählen für „Lesen“ nur Einträge des Lexikons. Trainierte eigene spanische Wörter (personal.db, SG-83/SG-85) sollen wie bei den Lückensätzen (SG-88) mitzählen. Lokal betrifft das die Freischaltung (doc-12 I3.6, bekannte Wörter) und das Antippen in der Geschichte (I3.3, StoryWords mit den Formen aus personal.db). Die Übermittlung an den Anbieter als bekanntes Wort oder Zielwort ist nach doc-3 E20 und doc-12 I5 für Geschichten bisher ausdrücklich ausgeschlossen (SG-88). Sie kommt nur nach Entscheidung des Entwicklers dazu, dann mit Anpassung von E20 und I5.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Trainierte eigene Wörter zählen für die Freischaltung von „Lesen“ (I3.6)
- [ ] #2 Eigene Wörter und ihre Formen sind in Geschichten antippbar und zeigen ihre eigenen Angaben; Lexikon vor eigenen Wörtern vor Glossar ist festgelegt und getestet
- [ ] #3 Ob eigene Wörter als bekannte Wörter oder Zielwörter in die Anfrage gehen, ist vom Entwickler entschieden; falls ja, sind doc-3 E20 und doc-12 I5 angepasst und die Prüfung (I7) kennt diese Wörter
- [ ] #4 UI im Emulator mit dem Fake geprüft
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
1. Entscheidung des Entwicklers (22.12.2026): Eigene trainierte Wörter gehen als bekannte Wörter (nicht als Zielwörter) in die Geschichten-Anfrage; doc-3 E20, doc-12 I3.6 und I5 anpassen. 2. Freischaltung von Lesen (I3.6) zählt trainierte eigene Wörter mit. 3. StoryWords: eigene Wörter samt Formen antippbar mit eigenen Angaben, Vorrang Lexikon vor eigenen Wörtern vor Glossar, mit Unit-Tests. 4. StoryService: eigene Wörter im bekannten Wortschatz der Anfrage, Formabgleich (I7) kennt sie; Fake-Tests. 5. CHANGELOG, Projektprüfungen, Emulator mit Fake, Review.
<!-- SECTION:PLAN:END -->
