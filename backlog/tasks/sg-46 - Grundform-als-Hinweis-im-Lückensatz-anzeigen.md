---
id: SG-46
title: Grundform als Hinweis im Lückensatz anzeigen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-17T06:27:04Z'
updated_date: '2026-12-17T07:58:24Z'
labels:
  - lernlogik
  - ui
milestone: m-1
dependencies: []
documentation:
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
  - >-
    backlog/docs/konzept/doc-7 -
    Sprachgarten-–-Austauschformat-für-Lexikon-Daten.md
priority: high
type: enhancement
ordinal: 29500
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Rückmeldung aus der ersten Nutzung (SG-28): Verben werden auf den Stufen 1–3 nur in der Grundform gelernt. Stufe 4 (Lückensatz, doc-4 R8) zeigt aber nur den Satz mit Lücke und die deutsche Übersetzung und verlangt die konjugierte Form (*Ayer ___ con mi madre.* → *hablé*). Der Lernende muss das Wort abrufen und zugleich eine Konjugation bilden, die die App nie eingeführt hat. Das wirkt wie Raten und frustriert.

Entscheidung des Entwicklers (17.12.2026): Als schnelle Abhilfe zeigt der Lückensatz die Grundform als Hinweis, z. B. *Ayer ___ (hablar) con mi madre.* Aus „abrufen und raten“ wird so „Form im Kontext bilden“ (doc-1 8.6). Das Abrufen des Worts prüft weiterhin Stufe 3. Der Hinweis erscheint immer dann, wenn die markierte Form im Satz von der Grundform abweicht, also auch bei Nomen im Plural, Adjektivendungen und Wendungen (*tengo que* zu *tener que*). Ist die Form gleich der Grundform, entfällt der Hinweis, weil er sonst die Lösung verrät.

Die Bewertung bleibt unverändert: Eine andere falsche Form desselben Verbs zählt weiter als „falsch“. Um sie als Grammatikfehler statt als Wortfehler zu werten, braucht die App die Formen jedes Verbs; das klärt der Spike zur Konjugation als eigene Lerneinheiten (m-2). Dort wird auch entschieden, dass die Leiter für Verben künftig bei Stufe 3 endet; dieser Task ist die Übergangslösung bis dahin.

Parallel bereinigt ein eigener Task die Verb-Lückensätze des Startpakets auf Präsens und Infinitiv; beide Tasks sind unabhängig voneinander.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Der Lückensatz in Stufe 4 zeigt die Grundform des Eintrags als Hinweis, wenn die markierte Form nach Normalisierung (doc-4 R6.1) von der Grundform abweicht
- [x] #2 Stimmt die markierte Form mit der Grundform überein, zeigt der Lückensatz keinen Hinweis
- [x] #3 Der Hinweis wird nicht vorgelesen, und die Lösung nach der Antwort bleibt wie bisher
- [x] #4 Die Regel steht in doc-4 R8.1 mit Begründung, rulesVersion ist erhöht (R11) und wird im Antwortprotokoll mitgeschrieben
- [x] #5 Unit-Tests decken Hinweis mit abweichender Form, ohne Hinweis bei gleicher Form und eine Wendung ab
- [x] #6 UI-Texte des Hinweises stehen in strings.xml
- [x] #7 Im Emulator ist ein Lückensatz mit Verb und ein Lückensatz ohne Hinweis geprüft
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
1. core.learner: ExerciseRules.gapHint(entry, sentence, language) liefert das Lemma als Hinweis, wenn keine akzeptierte Lückenform (markierte Form, weitere Formen) nach R6.1 einer Grundform (Lemma, Alternativen) gleicht; sonst null.
2. ExerciseTask.Gap bekommt das Feld hint, ExerciseBuilder füllt es.
3. TrainingScreen zeigt den Hinweis in Klammern hinter der Lücke (Format aus strings.xml), nach der Antwort wie bisher die gefüllte Lücke ohne Hinweis; Vorlesen nutzt weiter den Satz ohne Hinweis.
4. rulesVersion 1 -> 2 in LadderRules, doc-4 R8.1 und R11 mit Begründung anpassen.
5. Unit-Tests: abweichende Form, gleiche Form, Wendung, weitere Form gleich Lemma; ExerciseBuilder setzt den Hinweis.
6. Build, Tests, spotless, lint; Emulator: Lückensatz mit Verb und ohne Hinweis.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- ExerciseRules.gapHint (core.learner) liefert das Lemma als Hinweis, außer eine akzeptierte Antwort der Lücke (markierte Form oder weitere passende Form) gleicht nach R6.1 inkl. Sprachmodul-Regeln dem Lemma oder einer Alternative. Die weiteren Formen und Alternativen sind mitgeprüft, weil der Hinweis sonst eine akzeptierte Antwort verraten würde.
- ExerciseTask.Gap hat das neue Feld hint, ExerciseBuilder füllt es. TrainingScreen zeigt es in Klammern hinter der Lücke (training_gap_hint in strings.xml), nur vor der Antwort; danach wie bisher der Satz mit eingesetzter Form. Vorlesen nutzt weiter sentence.plainText, der Hinweis wird also nie vorgelesen.
- Gezeigt wird das reine Lemma ohne Artikel, weil die Lücke bei Nomen nur das Nomen umfasst (R8.1).
- rulesVersion 1 -> 2 (LadderRules, doc-4 R11); doc-4 R8.1 um Regel und Begründung ergänzt. AnswerRecorder schreibt rulesVersion schon ins Antwortprotokoll (bestehender Test AnswerRecorderTest).
- Tests: ExerciseRulesTest (abweichende Form bei Verben, Wendung tener ganas de, gleiche Form auch mit Großschreibung und Satzzeichen, Alternative, weitere Form gleich Lemma, schwedisches att), ExerciseBuilderTest prüft den Hinweis in der Aufgabe, LadderRulesTest auf rulesVersion 2.

Prüfung: assembleDebug, testDebugUnitTest, spotlessCheck und lint fehlerfrei (Lint nur die bekannten Warnungen zu Versionen). Emulator (Pixel_8_API_35, echtes Lexikon, Debug-Modus aus SG-44): Stufe 4 für hablar zeigt ¿_____ (hablar) español?, nach der Antwort hablas wie bisher ¿Hablas español? ohne Hinweis; Stufe 4 für para (Form gleich Lemma) zeigt keinen Hinweis. Screenshots außerhalb des Repos.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Der Lückensatz in Stufe 4 zeigt die Grundform des Eintrags in Klammern hinter der Lücke, z. B. ¿_____ (hablar) español?, wenn keine akzeptierte Form der Lücke nach Normalisierung der Grundform gleicht. Der Hinweis wird nicht vorgelesen, die Lösung nach der Antwort bleibt unverändert, die Bewertung auch. Regel und Begründung in doc-4 R8.1, rulesVersion auf 2. Unit-Tests für Verb, Wendung und die Fälle ohne Hinweis; im Emulator geprüft.
<!-- SECTION:FINAL_SUMMARY:END -->
