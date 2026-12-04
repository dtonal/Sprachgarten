---
id: SG-23
title: Lernregeln der Übungsleiter im Kern umsetzen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T18:37:30Z'
updated_date: '2026-12-04T05:59:16Z'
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
- Tippfehler und Akzentfehler im selben Wort: Der Abstand wird nach Akzentfaltung gemessen, protokolliert werden beide Kategorien (R6.3, nach dem Review angepasst, siehe unten).
- Ein Wort, das zugleich akzeptierte Antwort des gesuchten Eintrags ist (Homonym), führt in Schritt 3 nie zu „falsch“.
- In Stufe 4 zählt ein Synonym als anderer Eintrag und damit als falsch (R8.2: Schritt 2 entfällt).
- Stufe 2 ohne Sprachausgabe (R2): Die Oberfläche (SG-26) zeigt die Übung aus Stufe 1 und meldet exerciseStage = 2; die Logik hier braucht dafür nichts Eigenes.

DoD #4 entfällt: keine UI-Änderung.

### Review SG-23 (Projektmanager, 2026-12-03)

Geprüft: Branch sg-23-lernregeln, Stand 8d7822e

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | Hinweis |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |

Blockierend:
- keine

Hinweise:
- K7 (Entscheidungsbedarf): Trifft ein Akzentfehler mit einem Tippfehler zusammen, wird nur `TYPO` protokolliert, `DIACRITIC` entfällt (`AnswerGrader.kt` Z. 166-173, festgeschrieben im Test `typo after folding counts once`, `AnswerGraderTest.kt` Z. 114-117). doc-4 R6.3 sagt „Alle Kategorien werden protokolliert“ und „Kategorien dürfen zusammentreffen“; der Satz „ein fehlender Akzent zählt also nicht zusätzlich als Tippfehler“ regelt nur den Abstand. Die Lesart ist in den Notizen begründet, doc-4 wurde aber nicht angepasst. Folge zusätzlich: Mit `diacriticIsNearMiss = false` ist ein reiner Akzentfehler falsch, Akzent plus Tippfehler aber fast richtig. Der Entwickler entscheidet: doc-4 R6.3 präzisieren oder beide Kategorien protokollieren und `diacriticIsNearMiss = false` dort ebenfalls greifen lassen.
- K5: `ExampleSentence` prüft nur, dass eine Markierung `[[…]]` existiert, nicht „genau eine“ (doc-7 F6); ein Satz mit zwei Markierungen wird stillschweigend nach der ersten ausgewertet, ohne Test (`LexiconEntry.kt` Z. 56-61, `ExampleSentenceTest.kt`). Reiner Randfall, die Aufbereitung prüft das Format (doc-7 F8); kein Entscheidungsbedarf.
- K10: Das neue Lexikon-Domänenmodell (`LexiconEntry`, `ExampleSentence`, `EntryKind` in `core.model`) legt fest, worauf SG-20 seine Tabellen abbildet (Notizen, Abschnitt Entscheidungen). Die Ablage in `core.model` passt zu doc-3 (Package-Struktur: „model/ Domänenmodelle (Lemma, …)“) und die Felder zu doc-7 F2/F6; Lexikon-Inhalte landen nicht in der Lerner-DB. SG-20 selbst erwähnt diese Vorgabe aber nicht (`backlog task view 20`). Empfehlung: auf `main` eine Notiz in SG-20 ergänzen. Informativ, kein Entscheidungsbedarf vor dem Merge.

Belege zu den übrigen Kriterien:
- K1: Branch `sg-23-lernregeln`, ein Commit `8d7822e SG-23: Lernregeln der Übungsleiter im Kern umsetzen` mit Aufzählung im Body.
- K2: AC #1 alle Regeln R1-R12 in `core.learner` (LadderRules R11, LadderPolicy R2-R5, AnswerGrader R6-R8/R10, ExerciseRules R2/R8.1, DistractorPicker R9, AnswerRecorder R12). AC #2 Randfälle getestet: Stufe 1 falsch (`LadderPolicyTest` Z. 58), Stufe 4 richtig (Z. 78, `AnswerGraderTest` Z. 161), kenne ich schon (Z. 93, 103), fast richtig (`AnswerGraderTest` Z. 39-117, 173-185). AC #3 `LadderRules` mit allen 23 Namen und Startwerten aus doc-4 R11, Test `thresholds come from the configuration`. AC #4 `AnswerRecorder` über `LearningProgressRepository.recordAnswer` mit `AnswerRecorderTest`. AC #5 Sprachspezifisches nur über `LanguageModule`, Architektur-Test grün.
- K3: DoD #1-3, #5, #6 abgehakt; #4 in den Notizen als „entfällt: keine UI-Änderung“ begründet.
- K4: eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` mit BUILD SUCCESSFUL (Tasks aus dem vorigen Lauf desselben Stands up-to-date). Keine Änderung an `.claude/hooks/`.
- K5: 78 neue JVM-Tests für alle neuen Klassen in `core.learner` und `ExampleSentence` in `core.model`.
- K6: Grep auf `^import (android|androidx|…lang.es|…lang.sv)` unter `core`: Treffer nur im bestehenden `core.data.learner`, keiner im Diff. Hilt-Bindung in `di/LearnerRulesModule.kt`. Keine UI-Texte, keine Versionsangaben, keine Manifest- oder Build-Änderung. Bezeichner und Kommentare englisch.
- K8: Diff nur `app/src/main` (core.learner, core.model, di), `app/src/test` und die Task-Datei; Lexikon-Modell steht im Plan (Schritt 1).
- K9: Status Done, Assignee @claude, Plan, Notizen mit Entscheidungen, Final Summary; Task-Datei im Diff. `git status` sauber.
- K11: keine Namen, Pfade, Secrets oder Fremddaten im Diff; Testdaten sind handgeschriebene Beispielwörter.
- K12: noch kein PR (`gh pr list --head sg-23-lernregeln` leer). Bewertung für `low-risk`: Pfade erlaubt (nur `app/src/main` ohne Manifest, `app/src/test`, `backlog/tasks`), Tests vorhanden, keine Tests gelöscht oder gelockert. Wegen des K7-Hinweises mit Entscheidungsbedarf darf der PR in diesem Stand nicht `low-risk` sein. Wird K7 im Branch aufgelöst (doc-4 R6.3 präzisiert oder Umsetzung angepasst), steht dem Label nach erneutem Review nichts entgegen.

REVIEW-ERGEBNIS: BESTANDEN

Nach dem Review: R6.3 wörtlich umgesetzt. Akzent- und Tippfehler im selben Wort werden jetzt beide protokolliert (TYPO und DIACRITIC); mit diacriticIsNearMiss = false ist auch diese Kombination falsch. ExampleSentence lehnt Sätze mit mehr als einer Markierung ab (doc-7 F6). Hinweis zu SG-20 auf main als Notiz ergänzt.

### Review SG-23 (Projektmanager, 2026-12-04)

Geprüft: Branch sg-23-lernregeln, Stand 17ed04d (Nachprüfung nach dem Review zu 8d7822e)

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | Hinweis |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |

Blockierend:
- keine

Hinweise:
- K5 (informativ, kein Entscheidungsbedarf): Die neue Prüfung in `ExampleSentence` sucht eine zweite Markierung erst ab dem ersten `]]` (`LexiconEntry.kt` Z. 61). Eine verschachtelte Markierung wie `[[a [[b]] c]]` oder ein loses `]]` nach der Markierung wird dadurch nicht abgelehnt. Reiner Formatfehler-Randfall; die Aufbereitung prüft das Format (doc-7 F8), der in doc-7 F6 verlangte Fall „zwei Markierungen“ ist abgedeckt und getestet (`ExampleSentenceTest.kt`, `sentence with two markings is rejected`).

Belege zu den übrigen Kriterien:
- Erledigte Hinweise aus dem Review zu 8d7822e: K7 aufgelöst, `AnswerGrader.tolerance` misst den Abstand weiter nach Akzentfaltung und protokolliert bei zusätzlichem Akzentunterschied `TYPO` und `DIACRITIC`; mit `diacriticIsNearMiss = false` ist die Kombination falsch (`AnswerGrader.kt` Z. 171-180). Das entspricht doc-4 R6.3 („Alle Kategorien werden protokolliert“, „Kategorien dürfen zusammentreffen“, Abstand nach Akzentfaltung) und R11 (`diacriticIsNearMiss` false = Akzentfehler zählen als falsch). Die Erkennung `damerauLevenshtein(given, expected) > distance` ist stichhaltig, weil die Faltung zeichenweise wirkt und den Abstand nie vergrößert; ein ganz fehlender Akzentbuchstabe (`habl` für *hablé*) bleibt nur `TYPO`. Tests: `typo and accent error together log both categories` (Abruf und Lückensatz) und `typo with an accent error is wrong when accent errors are` (`AnswerGraderTest.kt` Z. 113-126). Der K5-Hinweis zu zwei Markierungen ist umgesetzt. Der K10-Hinweis ist erledigt: Notiz in SG-20 auf `main` (Commit b7ffa41). Die Entscheidungsnotiz in der Task-Datei ist an die Umsetzung angeglichen (17ed04d).
- K1: Branch `sg-23-lernregeln`, drei Commits im Format `SG-23: <Titel>` mit Aufzählung im Body.
- K2: AC #1-#5 abgehakt und erfüllt, Belege wie im Review zu 8d7822e; die Änderung an R6.3 macht AC #1 jetzt wörtlich erfüllt.
- K3: DoD #1-3, #5, #6 abgehakt; #4 in den Notizen als „entfällt: keine UI-Änderung“ begründet.
- K4: eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain`: BUILD SUCCESSFUL (66 von 67 Tasks up-to-date aus einem Lauf desselben Quellstands; seit a9a3c79 ändert sich nur die Task-Datei). Keine Änderung an `.claude/hooks/`.
- K6: Diff nur in `core.learner`, `core.model`, `di` und Tests; keine Imports aus `lang.es`/`lang.sv` oder Android im neuen Code, keine UI-Texte, Versionen, Manifest- oder Build-Änderungen.
- K8: Nachbesserungen betreffen nur die Review-Hinweise.
- K9: Status Done, Assignee @claude, Plan, Notizen mit Entscheidungen und Nachtrag „Nach dem Review“, Final Summary; Task-Datei im Diff; `git status` sauber.
- K10: keine `TODO`/`FIXME` unter `app/src`.
- K11: keine Namen, Pfade, Secrets oder Fremddaten im Diff und in den Commit-Nachrichten (nur GitHub-noreply-Adresse als Autor).
- K12: noch kein PR (`gh pr list --head sg-23-lernregeln` leer). Bewertung für `low-risk`: alle geänderten Dateien liegen in erlaubten Pfaden (`app/src/main` ohne Manifest, `app/src/test`, `backlog/tasks`); neue Logik ist getestet, CI-Lauf lokal grün; kein Test gelöscht oder gelockert (der Test `typo after folding counts once` wurde durch strengere Erwartungen ersetzt und um einen Test ergänzt). Es bleibt kein Hinweis unter K2, K7 oder K8 und kein Hinweis mit Entscheidungsbedarf; der K5-Hinweis ist rein informativ. Der PR darf nach doc-5 K12 das Label `low-risk` bekommen.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Lernregeln aus doc-4 in core.learner umgesetzt: Konfiguration LadderRules (R11), Leiter, FSRS-Abbildung, kenne ich schon und Status (LadderPolicy), Bewertung getippter und gewählter Antworten mit Toleranz (AnswerGrader), Endstufe und Satzwahl (ExerciseRules), Ablenker (DistractorPicker) und AnswerRecorder, der jede Antwort über das Repository aus SG-21 speichert. Lexikon-Domänenmodell in core.model. 78 neue JVM-Tests, Architektur-Test grün.
<!-- SECTION:FINAL_SUMMARY:END -->
