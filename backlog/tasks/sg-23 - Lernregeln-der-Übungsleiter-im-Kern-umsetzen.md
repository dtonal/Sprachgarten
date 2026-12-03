---
id: SG-23
title: Lernregeln der Übungsleiter im Kern umsetzen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T18:37:30Z'
updated_date: '2026-12-03T18:57:46Z'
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
- [x] #1 Alle Regeln aus dem Regel-Dokument von SG-11 sind in core.learner umgesetzt
- [x] #2 Jede Regel ist mit JVM-Unit-Tests abgedeckt, inkl. Randfällen (Stufe 1 falsch, Stufe 4 richtig, „kenne ich schon“, fast richtige Antwort)
- [x] #3 Die Schwellwerte liegen als Konfiguration vor und lassen sich ohne Änderung der Logik anpassen
- [x] #4 Jede Antwort aktualisiert Lernstand und Antwortprotokoll über die Repositories aus SG-21
- [x] #5 Der Kern enthält keine sprachspezifischen Regeln; der Architektur-Test aus SG-7 ist grün
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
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

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung (core.learner, alles JVM-testbar, ohne Android):
- LadderRules: alle Schwellwerte aus doc-4 R11 mit rulesVersion als eine data class; Hilt liefert LadderRules.DEFAULT und den FsrsScheduler (di/LearnerRulesModule).
- LadderPolicy: Auf- und Abstieg (R2), FSRS-Bewertung (R3), kenne ich schon nur beim Erstkontakt (R4), Status inkl. sitzt/zurück ins Training, ignoriert bleibt ignoriert (R5). Liegt die Stufe über der Endstufe (z. B. nach einem Lexikon-Update ohne brauchbaren Satz), wird von der Endstufe aus weitergerechnet.
- ExerciseRules: brauchbare Sätze und Endstufe 3/4 (R2, R8.1, R10), Satzwahl ohne Wiederholung des zuletzt gezeigten Satzes.
- AnswerGrader mit TextNormalizer und Damerau-Levenshtein: Normalisierung (R6.1), Prüfreihenfolge (R6.2), Toleranz mit Kategorien (R6.3), Artikelpflicht (R7.2), Synonyme (R7.3), Lückensatz mit LEMMA_INSTEAD_OF_FORM (R8.2), Wendungen (R10); Auswahlübungen Stufe 1/2. Sprachspezifisches (Locale, Akzentfaltung, Artikel, att) nur über LanguageModule. AnswerLexicon indexiert Lemmata und Alternativen einer Sprache für die Schritte 2 und 3.
- DistractorPicker (R9): Ausschlussregeln, höchstens ein ähnlich aussehender Ablenker, Rangfenster verdoppeln, dann Wortart und Art lockern.
- AnswerRecorder: lädt den Lernstand, wendet LadderPolicy an und schreibt Lernstand und Antwortprotokoll über LearningProgressRepository.recordAnswer aus SG-21 in einer Transaktion (AC #4).

Entscheidungen im Rahmen von doc-4:
- Lexikon-Domänenmodell LexiconEntry/ExampleSentence/EntryKind in core.model nach doc-7 F2/F6 angelegt, weil die Regeln Lexikon-Daten brauchen und SG-20 noch offen ist. SG-20 bildet seine Tabellen auf diesen Typ ab.
- Ähnlich aussehende Kandidaten werden nie zum Auffüllen genutzt, damit R9 „bis zu einen“ auch beim Auffüllen gilt.
- Tippfehler und Akzentfehler im selben Wort werden nur als TYPO protokolliert (Abstand nach Akzentfaltung, R6.3).
- Ein Wort, das zugleich akzeptierte Antwort des gesuchten Eintrags ist (Homonym), führt in Schritt 3 nie zu „falsch“.
- In Stufe 4 zählt ein Synonym als anderer Eintrag und damit als falsch (R8.2: Schritt 2 entfällt).
- Stufe 2 ohne Sprachausgabe (R2): Die Oberfläche (SG-26) zeigt die Übung aus Stufe 1 und meldet exerciseStage = 2; die Logik hier braucht dafür nichts Eigenes.

DoD #4 entfällt: keine UI-Änderung.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Lernregeln aus doc-4 in core.learner umgesetzt: Konfiguration LadderRules (R11), Leiter, FSRS-Abbildung, kenne ich schon und Status (LadderPolicy), Bewertung getippter und gewählter Antworten mit Toleranz (AnswerGrader), Endstufe und Satzwahl (ExerciseRules), Ablenker (DistractorPicker) und AnswerRecorder, der jede Antwort über das Repository aus SG-21 speichert. Lexikon-Domänenmodell in core.model. 78 neue JVM-Tests, Architektur-Test grün.
<!-- SECTION:FINAL_SUMMARY:END -->
