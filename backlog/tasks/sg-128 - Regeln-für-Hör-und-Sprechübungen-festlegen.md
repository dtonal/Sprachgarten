---
id: SG-128
title: Regeln für Hör- und Sprechübungen festlegen
status: To Do
assignee: []
created_date: '2026-12-29T10:21:32Z'
updated_date: '2026-12-29T12:35:45Z'
labels:
  - konzept
  - lernlogik
  - audio
milestone: m-4
dependencies: []
documentation:
  - backlog/docs/konzept/doc-17 - Sprachgarten-–-Didaktischer-Ausbau.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: high
type: docs
ordinal: 131000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-17 D5.5. Geplant sind drei neue Hörübungen: Satz hören und die Übersetzung wählen (D5.2), Diktat (D5.3) sowie Minimalpaare und Betonung (D5.4). Dazu kommt das Nachsprechen (D6). Bevor sie umgesetzt werden, braucht es Regeln für Einbau, Bewertung und Lernstand, so wie doc-4 und doc-8 sie für die heutigen Übungen festlegen. Sonst entscheidet jeder Umsetzungs-Task das für sich, und die Übungen passen nicht zusammen.

Zu entscheiden sind die sieben Fragen aus doc-17 D5.5:
1. Ort der Übungen
2. Lerngegenstand und Lernstand
3. Getrennter Hörstand
4. Bewertung des Diktats
5. Dosierung und „Ohne Ton“
6. Satzauswahl
7. Mikrofon und Aufnahmen

doc-17 nennt dazu Empfehlungen. Die Entscheidungen trifft der Entwickler.

Ein eigener Hörstand berührt doc-3 E11, also einen FSRS-Stand je Eintrag. Er würde später das Schema der Lerner-DB ändern.

Das Ergebnis ist ein Konzept ohne Code. Es liefert die Regeln für SG-129, SG-130, SG-136 und SG-137.

**Abschnitte:** doc-17 D5.2–D5.5, D6; doc-4 R1–R3, R6, R11, R12; doc-8 S1, S2, S4, S5, S9; doc-3 E11
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Zu jeder der sieben Fragen aus doc-17 D5.5 ist eine Entscheidung des Entwicklers mit Begründung festgehalten
- [ ] #2 Die Regeln für Bewertung und Leiter stehen in doc-4, die für Zeitbudget, Mischung und Dosierung in doc-8, jeweils mit Startwerten als benannter Konfiguration
- [ ] #3 Ist ein eigener Hörstand entschieden, steht er als Ergänzung zu E11 in doc-3
- [ ] #4 Die Regeln für Mikrofon, Aufnahmen und Datenschutz des Nachsprechens sind festgehalten (doc-17 D6)
- [ ] #5 doc-17 D5.5 verweist auf die Entscheidungen, und die Akzeptanzkriterien der abhängigen Tasks sind daran angepasst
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
