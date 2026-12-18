---
id: SG-61
title: Lernstand je Grammatik-Einheit und Bewertung umsetzen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-18T07:04:28Z'
updated_date: '2026-12-18T13:36:36Z'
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
- [x] #1 Die Lerner-DB hat eine neue Version mit Tabelle für den Lernstand je Einheit und neuen Spalten im Antwortprotokoll; der Migrationstest ist grün, nichts wird geändert oder gelöscht
- [x] #2 Leiter, Bewertung (doc-11 G14.2 bis G14.4) und Check (G10.2) sind in core.learner umgesetzt und mit JVM-Unit-Tests abgedeckt
- [x] #3 Die wirksame Stufe (doc-11 G16.3) und die Endstufe der Verben (G11.4) sind umgesetzt und getestet
- [x] #4 Die Konfigurationswerte aus doc-11 G17 für core.learner stehen in LadderRules oder einer eigenen Konfiguration, rulesVersion ist 3; doc-4 R11 ist nachgezogen
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [x] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. core.model: UnitProgress (Einheiten-ID, Stufe, FSRS, Status, freigeschaltet am, angekommen am). NearMissCategory wird zu AnswerCategory mit FORM_CONFUSION, AGREEMENT_CONFUSION, OTHER_FORM_OF_WORD, WORD_ORDER, DISTRACTOR_TILE; "falsch" darf Kategorien haben. ExerciseOccasion um NEW_UNIT und CHECK ergänzt, neue Enums ExerciseKind und SentenceSource. AnswerRecord: entryId optional, dazu unitId, exerciseKind, sentenceSource, expectedCell, givenCell.
2. Lerner-DB Version 3, nur hinzufügend: Tabelle unit_progress, neue Spalten in answer_log (unit_id, exercise_kind, sentence_source, expected_cell, given_cell). Antworten ohne Wort speichern entry_id = '' (NOT NULL bleibt), der Mapper liest das als null (Entscheidung des Entwicklers). Schema 3 exportieren, Migrationstest erweitern. Repository für den Lernstand der Einheiten, forUnit im Antwortprotokoll, DI.
3. core.learner: LadderRules um die Werte aus doc-11 G17 ergänzen, rulesVersion 3. UnitLadderPolicy: Endstufe je Leiter, Auf- und Abstieg, FSRS, Status, angekommen (G8). Check (G10.2): bestanden Endstufe und Easy, sofort angekommen; nicht bestanden Stufe 1 und Again. Freischaltung über die Einführungskarte. UnitAnswerGrader: getippte Formen nach G14.2, Auswahl, Satzauswahl, Satzpuzzle nach G14.3. Wortleiter: OTHER_FORM_OF_WORD im Lückensatz (G14.4) als Bewertungslogik; die Formtabellen reicht SG-62 durch. Recorder für Antworten zu Einheiten, Grundsatz ein Lernstand je Antwort (G14.1).
4. Wirksame Stufe (G16.3) als eine Funktion, genutzt von LadderPolicy und ExerciseBuilder. Endstufe 3 für Verben ohne Infinitiv-Satz (G11.4) direkt in ExerciseRules.finalStage (Entscheidung des Entwicklers: gilt sofort, kurzer Emulator-Check, CHANGELOG).
5. doc-4 R11/R12 und doc-11 nachziehen, Tests, Build, spotless, lint.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- Lerner-DB Version 3 (Migration2To3, nur hinzufügend): Tabelle unit_progress (Stufe, FSRS, Status, unlocked_at, settled_at), in answer_log die Spalten unit_id, exercise_kind, sentence_source, expected_cell, given_cell und ein Index auf unit_id. entry_id bleibt NOT NULL; Antworten zu einer Einheit ohne Wort speichern '' und der Mapper liest null (Entscheidung des Entwicklers). Migrationstest prüft zusätzlich, dass die neuen Spalten für alte Antworten leer bleiben und ein Eintrag auf Stufe 4 unverändert bleibt (G16.3).
- core.model: UnitProgress; NearMissCategory heißt jetzt AnswerCategory (Namen der Konstanten unverändert, daher keine Migration) mit FORM_CONFUSION, AGREEMENT_CONFUSION, OTHER_FORM_OF_WORD, WORD_ORDER, DISTRACTOR_TILE; ExerciseOccasion um NEW_UNIT und CHECK ergänzt; neue Enums ExerciseKind und SentenceSource. AnswerRecord: entryId optional, newWordContact heißt contact (Spalte unverändert), dazu die neuen Felder.
- core.learner: LadderRules mit den Werten aus doc-11 G17 und rulesVersion 3, dazu effectiveStage (G16.3), das LadderPolicy und ExerciseBuilder nutzen. UnitLadderPolicy (Endstufe je Leiter, Auf-/Abstieg, FSRS, Status, angekommen, Check), UnitAnswerGrader (G14.2 getippte Formen, G14.3 Auswahl, Satzauswahl, Satzpuzzle), UnitAnswerRecorder (Freischaltung, Antwort, Check in einer Transaktion). Grade erlaubt Kategorien bei „falsch“ und trägt givenCell. AnswerGrader.gradeGap erkennt mit Formtabelle OTHER_FORM_OF_WORD (G14.4); die Toleranz liegt jetzt in Tolerance und wird von beiden Bewertern genutzt.
- G11.4: ExerciseRules.gapSentences nimmt bei Verben nur Sätze mit dem Infinitiv; ohne solche Sätze ist die Endstufe verbFinalStageWithoutInfinitiveSentence (3). Wirkt sofort auf dem Gerät (Entscheidung des Entwicklers), CHANGELOG ergänzt.
- UnitProgressRepository (Room) mit DI-Bindung; AnswerLogRepository.forUnit; forEntry liefert nur Antworten der Wortleiter (G14.1).
- UI: nur Hinweistexte für die neuen Kategorien in strings.xml und TrainingScreen (das `when` muss vollständig sein); sonst keine Oberfläche.
- doc-4 R11 nachgezogen, doc-11 G14.5 um die Umsetzungsentscheidungen ergänzt.

Abgrenzung zu Folge-Tasks:
- SG-62 reicht die Formtabellen an gradeGap durch (OTHER_FORM_OF_WORD in der App), setzt Sichtbarkeit und Ersatzübung um.
- SG-63 entscheidet „späterer Lerntag“ für das Ankommen (unitSettledMinLearningDays) und übergibt es an UnitAnswerRecorder.record.
- SG-64 nutzt UnitAnswerGrader/UnitAnswerRecorder in der Oberfläche und entscheidet, ob die Einführungskarte selbst protokolliert wird.

Prüfung:
- assembleDebug, testDebugUnitTest (457 Tests), spotlessCheck und lint grün.
- Emulator (Pixel_8_API_35): Debug-Build mit Testlexikon gestartet, kein Absturz. In den Debug-Übungen hat Stufe 4 statt 26 nur noch 19 Einträge, „hablar“ wird auf Stufe 4 nicht mehr gefunden. Screenshots liegen außerhalb des Repos.
- Befund außerhalb des Tasks: Ein Debug-Build mit dem privaten echten Lexikon (app-assets) stürzt beim Start ab, weil dieses noch Schema 2 hat und die App seit SG-57 Schema 3 erwartet. Das betrifft main genauso und löst sich mit SG-59 (Startpaket auf Formatversion 2 und neu bauen). Für den Emulator-Check wurde deshalb mit dem Testlexikon gebaut.

DoD #4: Die einzige sichtbare Änderung (Endstufe der Verben) ist im Emulator geprüft, siehe oben.

### Review SG-61 (Projektmanager, 2026-12-18)

Geprüft: Branch sg-61-lernstand-einheiten, Stand d07ce68

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Belege:
- K1: Branch `sg-61-lernstand-einheiten`, ein Commit `d07ce68 SG-61: Lernstand je Grammatik-Einheit und Bewertung umsetzen` über `main` (merge-base 0666753); `git status` sauber.
- K2: AC1 `Migration2To3` in `LearnerDatabase.kt` fügt nur hinzu (Tabelle `unit_progress`, fünf Spalten und Index in `answer_log`), Schema `3.json` exportiert, `LearnerDatabaseMigrationTest` prüft leere neue Spalten und unveränderte Stufe 4. AC2 `UnitLadderPolicy`, `UnitAnswerGrader`, `UnitAnswerRecorder` mit `UnitLadderPolicyTest`, `UnitAnswerGraderTest`, `UnitAnswerRecorderTest` (Schritte 1 bis 6 aus G14.2, G14.3, Check G10.2). AC3 `LadderRules.effectiveStage`, genutzt von `LadderPolicy` und `ExerciseBuilder`; `ExerciseRules.gapSentences`/`finalStage` mit `ExerciseRulesTest` (hablar Endstufe 3, Alternative zählt als Infinitiv). AC4 Werte aus G17 (core.learner-Teil) in `LadderRules`, `rulesVersion = 3`, `LadderRulesTest`; doc-4 R11 nachgezogen.
- K3: DoD 1 bis 6 abgehakt; DoD 4 mit Emulator-Nachweis in den Notizen (Stufe 4 im Debug-Menü 19 statt 26 Einträge, hablar nicht mehr auf Stufe 4). Dass der Emulator-Check mit dem Testlexikon lief, ist begründet (privates Lexikon noch Schema 2, betrifft `main` genauso, SG-59).
- K4: eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` mit Exit-Code 0, `BUILD SUCCESSFUL`.
- K5: neue Fachlogik in `core.learner` und `core.model` vollständig mit JVM-Tests abgedeckt, dazu `UnitProgressRepositoryTest` für die Room-Seite (Freischaltung einmalig, Felder, `forEntry` ohne Einheiten-Antworten, fällige Einheiten ohne ignorierte).
- K6: `core.learner` importiert nur `lang.api`; Fachlogik ohne Android-Abhängigkeiten; neue Hinweistexte in `strings.xml`; Lerner-DB nur mit hinzufügender Migration, keine Lexikon-Inhalte (nur `unit_id`); DI-Bindung in `di/LearnerDatabaseModule.kt`; keine Versionen außerhalb von `libs.versions.toml`.
- K7: Die beiden Entscheidungen des Entwicklers (entry_id bleibt NOT NULL mit leerem Text, Endstufe 3 für Verben wirkt sofort) stehen in den Notizen und in doc-11 G14.5 „Umsetzung“; die Abweichung bei der Übungsart (Check als Anlass, Einführungskarte bis SG-64 ohne Protokolleintrag) ist dort ebenfalls festgehalten. G16.3 (wirksame Stufe, gespeicherte Stufe bleibt bis zur nächsten Antwort) und G11.4 passen zur Umsetzung.
- K8: Umbenennungen (`NearMissCategory` zu `AnswerCategory`, `newWordContact` zu `contact`) ohne Spaltenänderung, Auslagerung der Toleranz in `Tolerance.kt` und angepasste Debug-Tests gehören direkt zum Task und sind in den Notizen genannt.
- K9: Status Done, Assignee @claude, Plan, Notizen mit Entscheidungen und Abgrenzung, Final Summary vorhanden; Task-Datei im Commit.
- K10: Abgrenzung zu SG-62, SG-63, SG-64 in den Notizen, die Tasks existieren auf `main`; SG-59 für das private Lexikon existiert. Keine `TODO`/`FIXME` im Diff.
- K11: keine Namen, Pfade mit Benutzernamen, Mail-Adressen außer noreply oder Secrets in Diff, Task-Datei und Commit-Nachricht; keine Anweisungen an den Reviewer.
- K12: noch kein PR.

Blockierend:
- keine

Hinweise:
- K13: `SessionStarter.planningInput` (Z. 121 `answeredToday`) und `SessionStarter.isNewWordOfTheDay` (Z. 152, `stageBefore == null`) unterscheiden noch nicht zwischen Antworten zu Wörtern und zu Einheiten. `UnitAnswerRecorder.recordCheck` speichert jede Check-Antwort mit `stageBefore = null`; sobald Checks protokolliert werden (SG-64), würde jede Check-Antwort als neues Wort des Tages zählen, und eine Einheiten-Antwort mit `entryId` würde dieses Wort vom Vorziehen ausschließen. Heute schreibt kein Pfad Einheiten-Antworten, deshalb kein aktueller Fehler. Empfehlung: in SG-63 ausdrücklich aufnehmen (Filter auf `unitId == null` bzw. Anlass), damit es nicht verloren geht.
- K13 (Lesbarkeit, ohne Entscheidungsbedarf): In `AnswerRecorder.kt` ist der Ausdruck für `exerciseKind` (`if (answer.exerciseStage <= CHOICE_MAX_STAGE)`) vom Formatierer auf acht Zeilen umgebrochen; eine kleine Hilfsfunktion oder ein `val` davor läse sich besser.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Lernstand je Grammatik-Einheit und Bewertung nach doc-11 G8, G9, G10.2, G14 und G16.2/G16.3 umgesetzt: Lerner-DB Version 3 mit Tabelle unit_progress und neuen Spalten im Antwortprotokoll (nur hinzufügende Migration), UnitLadderPolicy, UnitAnswerGrader und UnitAnswerRecorder in core.learner, AnswerCategory mit den neuen Kategorien, OTHER_FORM_OF_WORD im Lückensatz der Wortleiter, wirksame Stufe und Endstufe 3 für Verben ohne Infinitiv-Satz (wirkt sofort, CHANGELOG). LadderRules enthält die Werte aus G17, rulesVersion ist 3; doc-4 R11 und doc-11 G14.5 nachgezogen. Keine neue Oberfläche außer Hinweistexten für die neuen Kategorien.
<!-- SECTION:FINAL_SUMMARY:END -->
