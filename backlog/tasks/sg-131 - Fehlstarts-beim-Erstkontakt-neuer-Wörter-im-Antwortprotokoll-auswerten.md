---
id: SG-131
title: Fehlstarts beim Erstkontakt neuer Wörter im Antwortprotokoll auswerten
status: To Do
assignee: []
created_date: '2026-12-29T10:22:28Z'
updated_date: '2026-12-29T12:35:48Z'
labels:
  - lernlogik
  - daten
milestone: m-4
dependencies: []
documentation:
  - backlog/docs/konzept/doc-17 - Sprachgarten-–-Didaktischer-Ausbau.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
priority: medium
type: spike
ordinal: 134000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-17 D4. Ein neues Wort beginnt heute direkt mit der Auswahl aus vier Optionen, ohne Einführung (doc-4 R3). Wer die Bedeutung nicht kennt, rät. Bei einem falschen Tipp hat er sich zuerst eine falsche Bedeutung vorgestellt, und das hält sich bei Anfängern. doc-4 R3 und R14 legen fest: Ob eine Einführung nötig ist, entscheidet das Antwortprotokoll.

Dieser Task erhebt die Zahlen und bereitet die Entscheidung des Entwicklers vor. Von ihm hängt SG-139 ab, die Einführung beim Erstkontakt.

Das Repo ist öffentlich. Ins Backlog kommen nur zusammengefasste Zahlen, keine Wortlisten und keine Daten, die auf Person A schließen lassen. Wie die Daten vom Gerät kommen, klärt der Task mit dem Entwickler.

**Abschnitte:** doc-17 D4; doc-4 R3 (Hinweis zum ersten Kontakt), R12
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Erhoben ist der Anteil falscher Antworten beim ersten Kontakt neuer Wörter, getrennt nach Wortart
- [ ] #2 Erhoben ist, wie oft ein beim Erstkontakt richtig beantwortetes Wort beim nächsten Kontakt falsch beantwortet wird
- [ ] #3 Erhoben ist, wie oft nach einer falschen ersten Wahl dieselbe Verwechslung bei einem späteren Kontakt wiederkehrt
- [ ] #4 Die Ergebnisse stehen nur als zusammengefasste Zahlen in den Task-Notizen, ohne Wörter oder andere persönliche Daten
- [ ] #5 Der Entwickler hat entschieden, ob neue Wörter eine Einführung bekommen; die Entscheidung steht in doc-4 R3 und R14 und in doc-17 D4
- [ ] #6 SG-139 ist an die Entscheidung angepasst oder bei Ablehnung archiviert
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
