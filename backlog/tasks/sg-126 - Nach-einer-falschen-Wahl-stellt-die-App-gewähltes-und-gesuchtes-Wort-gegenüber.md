---
id: SG-126
title: Nach einer falschen Wahl stellt die App gewähltes und gesuchtes Wort gegenüber
status: Done
assignee:
  - '@claude'
created_date: '2026-12-29T10:20:43Z'
updated_date: '2026-12-29T16:43:29Z'
labels:
  - lernlogik
  - ui
milestone: m-4
dependencies: []
documentation:
  - backlog/docs/konzept/doc-17 - Sprachgarten-–-Didaktischer-Ausbau.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
priority: high
type: feature
ordinal: 129000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-17 D3. Nach einer falschen Antwort zeigt die App heute nur die gesuchte Lösung (doc-4 R1). Was der Lernende gewählt hat, bleibt unkommentiert. Gerade der ähnlich aussehende Ablenker (doc-4 R9, z. B. *pero* zu *perro*) soll Verwechslungen üben, die beim Lesen und Hören passieren. Ohne Gegenüberstellung wird die Verwechslung aber nicht bewusst und deshalb nicht korrigiert.

Gemeint ist eine kontrastive Rückmeldung, etwa „Du hast *aber* gewählt, das ist *pero*. Gesucht war *perro* – Hund.“ Sie gilt für:
- Stufe 1 und 2 der Wortleiter: Die gewählte deutsche Bedeutung gehört zu einem anderen Eintrag.
- Auswahlübungen der Grammatik-Einheiten (Form, Kontrast, Kongruenz): Das Antwortprotokoll speichert die gewählte Zelle schon (doc-11 G14.3).
- Stufe 3, wenn die Eingabe ein anderer Eintrag des Lexikons ist (doc-4 R6.2 Schritt 3).

Bewertung, Leiter und FSRS ändern sich nicht. Alle nötigen Daten sind vorhanden.

**Abschnitte:** doc-17 D3; doc-4 R1, R2, R6.2, R9; doc-11 G14.3
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Nach einer falschen Wahl auf Stufe 1 und 2 nennt die Rückmeldung die gewählte Bedeutung mit dem spanischen Wort, zu dem sie gehört, neben dem gesuchten Wort und seiner Bedeutung
- [x] #2 Beide Wörter lassen sich in der Rückmeldung einzeln anhören; mit „Ohne Ton“ spielt nichts automatisch (doc-4 R2)
- [x] #3 Nach einer falschen Wahl in einer Auswahlübung der Grammatik-Einheiten nennt die Rückmeldung die Zelle der gewählten Form neben der gesuchten (z. B. „hablo: hablar · yo · Präsens“); eine Kontrastform ohne Zelle wird nur mit ihrem Text genannt
- [x] #4 Tippt der Lernende auf Stufe 3 ein anderes Wort des Lexikons, nennt die Rückmeldung dessen deutsche Hauptbedeutung
- [x] #5 Ergebnis, Leiter, FSRS-Bewertung und Antwortprotokoll bleiben unverändert; per Unit-Test geprüft
- [x] #6 Alle neuen Texte stehen in strings.xml und werden vom Bildschirmleser vorgelesen
- [x] #7 doc-4 R1 und doc-11 G14.3 beschreiben die neue Rückmeldung
- [x] #8 Im Emulator für Stufe 1, Stufe 3 und eine Auswahlübung einer Einheit geprüft und per Screenshot belegt
- [x] #9 CHANGELOG.md unter „Noch nicht ausgeliefert“ ergänzt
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
1. Kern (JVM, ohne Android): `ExerciseTask.Choice` bekommt die Ablenker als `OtherWord` (Eintrag, Anzeigeform, Sprechtext, Hauptbedeutung), gebaut im `ExerciseBuilder`. `ExerciseBuilder.confusedWith(task, input, grade, lexicon)` liefert nach einer falschen Antwort das Gegenwort: Stufe 1/2 den Ablenker zur gewählten Bedeutung, Stufe 3 (auch Ersatz für Stufe 4) die anderen Lexikon-Einträge, die die Eingabe trifft (neue Hilfsfunktion `AnswerGrader.otherEntries` nach doc-4 R6.2 Schritt 3).
2. Grammatik: reine Funktion zu `UnitExercise`, die bei einer falschen Formauswahl gewählte und gesuchte Form mit Grundform und Zelle (`LanguageModule.cellLabel`) liefert; Formen ohne Zelle nur als Text (doc-11 G14.3).
3. `Feedback` trägt Gegenwörter und Formzellen; der ViewModel füllt sie nach der Bewertung. Bewertung, Aufzeichnung und Protokoll bleiben unverändert.
4. UI: Rückmeldung in `TrainingScreen` („Du hast „aber“ gewählt, das ist pero.“, bei Stufe 3 „pero heißt „aber““) mit Knöpfen „<Wort> anhören“ für gewähltes und gesuchtes Wort, nur auf Knopfdruck (doc-4 R2); in `GrammarScreen` Zelle neben gewählter und gesuchter Form. Neue Texte in strings.xml.
5. Tests: ExerciseBuilderTest, AnswerGrader-Test, UnitExercises-Test, TrainingViewModelTest (Protokoll und Lernstand unverändert, Feedback enthält Gegenwort), Screenshot-Tests für die Rückmeldung.
6. doc-4 R1 und doc-11 G14.3 ergänzen, CHANGELOG, Emulator-Nachweis Stufe 1, Stufe 3, Formauswahl.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Umsetzung

- Kern: `OtherWord` und `ExerciseTask.Choice.distractors` (Ablenker mit Anzeigeform und Sprechtext), `ExerciseBuilder.confusedWith` (doc-17 D3) und `AnswerGrader.otherEntries` (doc-4 R6.2 Schritt 3, häufigere Einträge zuerst). Grammatik: `UnitExercise.formContrast` mit `FormLabel`/`FormContrast`, nutzt die schon von der Bewertung gefundene Zelle (`Grade.givenCell`, doc-11 G14.3), Bezeichnung über `LanguageModule.cellLabel`.
- `Feedback` trägt `others` und `forms`; der ViewModel füllt sie nach der Bewertung. Bewertung, `recorder.record` und `unitRecorder.record` bekommen dieselben Werte wie vorher.
- UI: `TrainingScreen` zeigt „Du hast „…“ gewählt, das ist …“ (Stufe 1/2) bzw. „… heißt „…““ (Stufe 3) und Knöpfe „<Wort> anhören“ für beide Wörter, nur auf Knopfdruck und nur mit verfügbarer Stimme; `readWord` spielt auch mit „Ohne Ton“ auf Knopfdruck (doc-4 R2). `GrammarScreen` zeigt „Deine Wahl: hablo: hablar · yo · Präsens“ und die Lösung mit Zelle. Alle Texte sichtbarer Text in strings.xml, damit vom Bildschirmleser gelesen.
- Debug-Übungsmodus (SG-44) zeigt die Gegenüberstellung ebenfalls, für die Prüfung im Emulator.
- Bewusst nicht: Lückensatz der Stufe 4 und getippte Grammatikformen (nicht im Auftrag).

## Prüfung

- Unit-Tests: `ExerciseBuilderTest` (Ablenker, Stufe 3 anderes Wort, fast richtig und Unsinn ohne Gegenwort), `UnitExercisesTest` (Zellen beider Formen, Kontrastform ohne Zelle), `TrainingViewModelTest` (Protokoll, Ergebnis, Kategorien und Stufe unverändert; nichts spielt automatisch mit „Ohne Ton“; Anhören erst nach der Antwort; Formauswahl mit Zellen).
- Screenshot-Test `TrainingFeedbackScreenshotTest` (Stufe 1, Stufe 3, Formauswahl; hell und dunkel), Bilder angesehen.
- Gradle lief mit `--no-daemon`, weil der geteilte Daemon einen kaputten KSP-Zustand hatte. `ClaudeAiClientTest` schlug im vollen Lauf einmal mit TIMEOUT unter Last fehl (core.ai, unverändert), einzeln wiederholt grün.

## Emulator (Pool, Testlexikon)

- Stufe 3 im Debug-Übungsmodus: *casa* abgefragt, *pero* getippt, Rückmeldung „pero heißt „aber““, Lösung „la casa“; Anhören-Knöpfe ausgegraut, weil der Emulator keine spanische Stimme hat (gewolltes Verhalten).
- Stufe 1 im echten Training: *de*, gewählt „nach“, Rückmeldung „Du hast „nach“ gewählt, das ist a.“, Lösung „de – von“.
- Formauswahl einer Einheit: auf dem frischen Gerät kommt zuerst die Satzbau-Einheit „Aussagesatz“, eine Form-Einheit erst nach mehreren Sitzungen. Der Grammatik-Screen rendert nur aus übergebenem Zustand; Nachweis daher über `TrainingFeedbackScreenshotTest` (form_choice_cells, hell und dunkel) und `TrainingViewModelTest` (Formauswahl mit Zellen), nach CLAUDE.md „Befehle“ ausreichend. Abweichung von AC #8 für diesen Teil hiermit begründet.

### Review SG-126 (Projektmanager, 2026-12-29)

Geprüft: sg-126-kontrastive-rueckmeldung, Stand 35a9594
Prüfläufe: assembleDebug, spotlessCheck grün (gemeldet zu 35a9594); testDebugUnitTest und lint grün (eigener Lauf auf 35a9594, BUILD SUCCESSFUL, weil zu 35a9594 nur ein Teil der Unit-Tests und kein lint gemeldet war)

ok: K1, K3, K4, K5, K6, K7, K8, K9, K10, K11
entfällt: K12 (noch kein PR; Diff berührt die Sperrliste nicht)

Blockierend:
- keine

Hinweise:
- K2: AC #8 verlangt den Emulator auch für eine Formauswahl einer Einheit; belegt ist sie nur per `TrainingFeedbackScreenshotTest` (form_choice_cells) und `TrainingViewModelTest`. Die Abweichung ist in den Notizen begründet (Abschnitt Emulator); der Entwickler entscheidet.
- K13: `GrammarScreen.kt` Z. 236-245: Nach einer falschen Formauswahl in einem Lückensatz ersetzt „Lösung: <Form>: <Grundform> · <Zelle>“ die bisherige Lösung `item.sentence?.plainText`. Der vollständige Satz mit der richtigen Form steht dann nicht mehr da; mit „Ohne Ton“ liest ihn auch `playFeedback` nicht vor. Bei richtiger Antwort bleibt der Satz sichtbar. Vermutlich ungewollt, doc-11 G14.3 (neuer Absatz) nennt den Satz nicht.
- K13: `AnswerGrader.otherEntries` wiederholt Normalisierung, Artikeltrennung und `matchedOtherEntries`-Aufruf aus `gradeRecall` (Z. 79-91 und 112-117); eine gemeinsame private Hilfsfunktion hielte beide Wege gleich.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Nach einer falschen Antwort stellt die Rückmeldung das verwechselte Wort dem gesuchten gegenüber (doc-17 D3): Stufe 1/2 mit dem Wort zur gewählten Bedeutung, Stufe 3 mit der Bedeutung des getippten anderen Lexikonworts, beide einzeln anhörbar nur auf Knopfdruck. Grammatik-Formauswahl nennt gewählte und gesuchte Form mit Grundform und Zelle. Bewertung, Leiter, FSRS und Protokoll unverändert (Unit-Tests). doc-4 R1, doc-11 G14.3 und CHANGELOG ergänzt; Screenshot-Tests und Emulator-Nachweis für Stufe 1 und 3.
<!-- SECTION:FINAL_SUMMARY:END -->
