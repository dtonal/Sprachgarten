---
id: SG-65
title: Satzauswahl und Satzpuzzle für Satzbau-Einheiten in der Oberfläche
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-18T07:04:43Z'
updated_date: '2026-12-22T05:38:57Z'
labels:
  - lernlogik
  - ui
milestone: m-2
dependencies:
  - SG-64
documentation:
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
priority: medium
type: feature
ordinal: 46400
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Oberfläche nach doc-11 G9.1 für die Leiter Satzbau: richtigen Satz aus drei Varianten wählen, Satzpuzzle mit Wortkacheln, Satzpuzzle mit falschen Kacheln. Zerlegung in Kacheln über das Sprachmodul, Bewertung nach doc-11 G14.3 (erlaubte weitere Reihenfolgen, WORD_ORDER, DISTRACTOR_TILE).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Satzauswahl und beide Puzzle-Stufen funktionieren nach doc-11 G9.1 und G14.3; die Zerlegung in Kacheln ist im Sprachmodul umgesetzt und getestet
- [ ] #2 Im Emulator mit dem echten Lexikon geprüft, Screenshots als Nachweis; CHANGELOG ergänzt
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
1. Sprachmodul um Kachelzerlegung ergänzen und mit JVM-Tests absichern. 2. Satzwahl und beide Puzzle-Stufen in Aufgabenaufbau, TrainingViewModel, Bewertung und Compose einbinden. 3. Grenzfälle testen, echtes Lexikon im Emulator prüfen, Screenshots sichern, CHANGELOG ergänzen und Projektprüfungen durchführen.
<!-- SECTION:PLAN:END -->
