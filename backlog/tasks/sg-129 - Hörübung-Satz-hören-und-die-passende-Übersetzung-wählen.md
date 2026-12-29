---
id: SG-129
title: 'Hörübung: Satz hören und die passende Übersetzung wählen'
status: To Do
assignee: []
created_date: '2026-12-29T10:22:08Z'
updated_date: '2026-12-29T12:35:46Z'
labels:
  - lernlogik
  - audio
  - ui
milestone: m-4
dependencies:
  - SG-128
documentation:
  - backlog/docs/konzept/doc-17 - Sprachgarten-–-Didaktischer-Ausbau.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
priority: high
type: feature
ordinal: 132000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-17 D5.2. Wörter, die schon auf Stufe 3 oder höher stehen, hört der Lernende nie wieder. Satz-Hörverstehen fehlt ganz (doc-17 D1.2 Punkt 1). Die Übung spielt nur das Audio eines Satzes und bietet drei deutsche Übersetzungen zur Wahl, genau eine ist richtig. Sie nutzt die Beispielsätze aus dem Lexikon und den Satzvorrat (doc-12 I2.4). Die Sprachausgabe ist vorhanden.

Braucht SG-128. Dieser Task liefert die Regeln für Ort, Lerngegenstand, Lernstand, Dosierung, „Ohne Ton“ und Satzauswahl. Vorher ist nicht entschieden, ob und wofür die Übung einen Lernstand ändert.

**Abschnitte:** doc-17 D1.2, D5.2; doc-4 R2 (Stufe 2 ohne Sprachausgabe), R9, R12; doc-8 S2, S5; doc-12 I2.4
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die Übung spielt einen Satz nur als Audio und zeigt drei deutsche Übersetzungen, genau eine davon richtig
- [ ] #2 Ablenker sind Übersetzungen anderer Sätze, bevorzugt mit ähnlich aussehenden oder klingenden Wörtern, und nie gleichbedeutend mit der richtigen
- [ ] #3 Der Satz lässt sich wiederholen und langsamer abspielen; nach der Antwort erscheint er mit Übersetzung
- [ ] #4 Einbau, Bewertung, Lernstand, Satzauswahl und Verhalten bei „Ohne Ton“ folgen den Regeln aus SG-128; per Unit-Test geprüft
- [ ] #5 Antworten stehen mit eigener Übungsart im Antwortprotokoll (doc-4 R12)
- [ ] #6 doc-4 und doc-8 beschreiben die Übung
- [ ] #7 Im Emulator geprüft und per Screenshot belegt
- [ ] #8 CHANGELOG.md unter „Noch nicht ausgeliefert“ ergänzt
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
