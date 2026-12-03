---
id: SG-23
title: Lernregeln der Übungsleiter im Kern umsetzen
status: To Do
assignee: []
created_date: '2026-12-02T18:37:30Z'
updated_date: '2026-12-03T15:05:28Z'
labels:
  - app
  - lernlogik
milestone: m-1
dependencies:
  - SG-11
  - SG-19
  - SG-21
  - SG-22
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
priority: high
type: feature
ordinal: 24000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
SG-11 legt fest, was nach einer Antwort mit einem Eintrag passiert: Auf- und Abstieg auf der Übungsleiter, Abbildung auf die FSRS-Bewertung, Wirkung von „kenne ich schon“, Statuswechsel und die Bewertung getippter Antworten. Bewertet wird automatisch, ohne Selbsteinschätzung (doc-3 E12). Diese Regeln sind das Herz des adaptiven Trainings und sollen nach den ersten Wochen nachjustiert werden. Deshalb müssen sie gut getestet sein und ihre Schwellwerte als Konfiguration vorliegen.

Die Logik gehört nach `core.learner` und bleibt frei von Android-Abhängigkeiten. Sprachspezifische Teile der Antwortbewertung (z. B. Akzente) kommen über `lang.api` (SG-19). FSRS liefert SG-22, die Speicherung von Lernstand und Antwortprotokoll SG-21.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Alle Regeln aus dem Regel-Dokument von SG-11 sind in core.learner umgesetzt
- [ ] #2 Jede Regel ist mit JVM-Unit-Tests abgedeckt, inkl. Randfällen (Stufe 1 falsch, Stufe 4 richtig, „kenne ich schon“, fast richtige Antwort)
- [ ] #3 Die Schwellwerte liegen als Konfiguration vor und lassen sich ohne Änderung der Logik anpassen
- [ ] #4 Jede Antwort aktualisiert Lernstand und Antwortprotokoll über die Repositories aus SG-21
- [ ] #5 Der Kern enthält keine sprachspezifischen Regeln; der Architektur-Test aus SG-7 ist grün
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
