---
id: SG-61
title: Lernstand je Grammatik-Einheit und Bewertung umsetzen
status: To Do
assignee: []
created_date: '2026-12-18T07:04:28Z'
labels:
  - lernlogik
milestone: m-2
dependencies:
  - SG-57
documentation:
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
priority: high
type: feature
ordinal: 46000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Fachlogik und Lerner-DB nach doc-11 G8, G9, G14 und G16.2/G16.3: Lernstand je Einheit (Stufe, FSRS, Status, freigeschaltet, angekommen), Leiter je Typ mit Endstufe, Bewertung getippter Formen und der übrigen Übungsarten, Grundsatz ein Lernstand je Antwort, neue Kategorien und Felder im Antwortprotokoll, wirksame Stufe für Verben auf Stufe 4, rulesVersion 3. Nur hinzufügende Migration, keine Oberfläche.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die Lerner-DB hat eine neue Version mit Tabelle für den Lernstand je Einheit und neuen Spalten im Antwortprotokoll; der Migrationstest ist grün, nichts wird geändert oder gelöscht
- [ ] #2 Leiter, Bewertung (doc-11 G14.2 bis G14.4) und Check (G10.2) sind in core.learner umgesetzt und mit JVM-Unit-Tests abgedeckt
- [ ] #3 Die wirksame Stufe (doc-11 G16.3) und die Endstufe der Verben (G11.4) sind umgesetzt und getestet
- [ ] #4 Die Konfigurationswerte aus doc-11 G17 für core.learner stehen in LadderRules oder einer eigenen Konfiguration, rulesVersion ist 3; doc-4 R11 ist nachgezogen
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
