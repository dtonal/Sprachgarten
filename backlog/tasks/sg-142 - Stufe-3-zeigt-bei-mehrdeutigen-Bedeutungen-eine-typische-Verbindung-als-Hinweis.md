---
id: SG-142
title: >-
  Stufe 3 zeigt bei mehrdeutigen Bedeutungen eine typische Verbindung als
  Hinweis
status: To Do
assignee: []
created_date: '2026-12-29T10:25:53Z'
updated_date: '2026-12-29T12:36:00Z'
labels:
  - lernlogik
  - ui
milestone: m-4
dependencies:
  - SG-134
documentation:
  - backlog/docs/konzept/doc-17 - Sprachgarten-–-Didaktischer-Ausbau.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
priority: low
type: enhancement
ordinal: 145000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-17 D7.4. Auf Stufe 3 sieht der Lernende die deutsche Hauptbedeutung und tippt das spanische Wort (doc-4 R7). Bei mehrdeutigen deutschen Wörtern hilft heute nur der Hinweis zur Abgrenzung (z. B. „schnell (Adverb)“). Wer „treffen“ liest, weiß nicht, ob jemanden treffen (*encontrar*), ein Ziel treffen (*acertar*) oder eine Entscheidung treffen (*tomar*) gemeint ist.

Eine typische Verbindung auf Deutsch als Hinweis macht die Aufgabe eindeutig, etwa „treffen – eine Entscheidung ~“. Nebenbei lernt der Lernende das Wort in seinem Gebrauch. Das senkt auch die Zahl der „anderes passendes Wort“-Antworten (doc-4 R7.3).

Braucht SG-134. Dieser Task liefert die Kollokationen mit deutscher Entsprechung.

**Abschnitte:** doc-17 D7.4; doc-4 R6, R7.1, R7.3
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Hat ein Eintrag eine Kollokation mit deutscher Entsprechung, zeigt Stufe 3 sie als Hinweis unter der Hauptbedeutung; der Hinweis enthält das gesuchte spanische Wort nicht
- [ ] #2 Ob der Hinweis immer oder nur bei mehrdeutiger Hauptbedeutung erscheint, ist mit dem Entwickler entschieden und in doc-4 R7.1 festgehalten
- [ ] #3 Bewertung nach doc-4 R6 und R7 bleibt unverändert; per Unit-Test geprüft
- [ ] #4 Im Emulator geprüft und per Screenshot belegt
- [ ] #5 CHANGELOG.md unter „Noch nicht ausgeliefert“ ergänzt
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
