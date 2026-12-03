---
id: SG-23
title: Lernregeln der Übungsleiter im Kern umsetzen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-02T18:37:30Z'
updated_date: '2026-12-03T18:48:38Z'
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

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Lexikon-Domänenmodell in core.model (LexiconEntry, EntryKind, ExampleSentence mit Markierung [[…]]) nach doc-7, damit core.learner ohne Lexikon-DB (SG-20) arbeiten kann; SG-20 bildet seine Tabellen darauf ab.
2. LadderRules in core.learner: alle Schwellwerte aus doc-4 R11 als eine data class mit rulesVersion.
3. LadderPolicy: Endstufe (R2, R8.1), Auf- und Abstieg (R2), FSRS-Bewertung (R3), kenne ich schon (R4), Status (R5), als reine Funktion über FsrsScheduler.
4. Antwortbewertung: Normalisierung (R6.1), Damerau-Levenshtein, Prüfreihenfolge und Toleranz (R6.2, R6.3), Artikel (R7.2), Synonyme (R7.3), Lückensatz (R8.2), Wendungen (R10); sprachspezifisches nur über LanguageModule. Auswahlübungen Stufe 1/2.
5. Ablenker (R9) und Satzwahl (R8.1) mit injizierbarem Zufall.
6. AnswerRecorder: lädt Lernstand, wendet LadderPolicy an und schreibt Lernstand und Antwortprotokoll über LearningProgressRepository.recordAnswer (SG-21); Hilt-Bindung in di.
7. JVM-Unit-Tests je Regel inkl. Randfällen (Stufe 1 falsch, Stufe 4 richtig, kenne ich schon, fast richtig), mit es- und sv-Modul; Architektur-Test grün.
<!-- SECTION:PLAN:END -->
