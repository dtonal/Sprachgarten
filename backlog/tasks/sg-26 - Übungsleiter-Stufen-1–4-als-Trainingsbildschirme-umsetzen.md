---
id: SG-26
title: Übungsleiter Stufen 1–4 als Trainingsbildschirme umsetzen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T18:38:06Z'
updated_date: '2026-12-05T19:26:02Z'
labels:
  - app
  - ui
milestone: m-1
dependencies:
  - SG-23
  - SG-24
  - SG-25
  - SG-10.5
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: high
type: feature
ordinal: 27000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die Übungsleiter ist das, was Person A und Person B täglich sehen (doc-2 #6):
1. Erkennen: Wort sehen und hören, Bedeutung aus vier Optionen wählen; „kenne ich schon“ stuft das Wort direkt höher ein
2. Hörverstehen: nur Audio, Bedeutung wählen
3. Abrufen: Deutsch sehen, Zielwort tippen
4. Im Kontext: Lückensatz

Aus der Architekturdiskussion (SG-2) stammt der Wunsch, dass immer nur eine Frage auf einmal zu sehen ist. Die Bewertung der Antworten, die Wahl der Ablenker und die Tipp-Toleranz regelt SG-11 (umgesetzt in SG-23). Die Reihenfolge der Übungen kommt aus dem Sitzungsplaner (SG-25), die Sprachausgabe aus SG-24. Die Bildschirme folgen MVVM mit `StateFlow` (doc-3 E2). UI-Texte stehen nur in `strings.xml`.

Falls der Umfang für einen PR zu groß ist, wird die Task bei der Planung in Teilaufgaben je Stufe zerlegt.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Alle vier Stufen sind als Bildschirme umgesetzt und zeigen immer nur eine Frage auf einmal
- [x] #2 Stufe 1 bietet „kenne ich schon“ mit der Wirkung aus SG-11
- [x] #3 Nach jeder Antwort sieht der Lernende, ob sie richtig war, und bei falscher Antwort die richtige Lösung
- [x] #4 In Stufe 1, 2 und 4 kann das Wort bzw. der Satz vorgelesen werden; Stufe 2 spielt das Audio automatisch ab
- [x] #5 Sonderzeichen der Zielsprache (im MVP Spanisch: ñ, á, é, í, ó, ú, ü) lassen sich in Stufe 3 und 4 eingeben
- [x] #6 ViewModels sind mit Unit-Tests abgedeckt
- [x] #7 Eine komplette Sitzung mit dem Testlexikon (SG-10.5) ist im Emulator auf Spanisch durchgespielt, mit Screenshot-Nachweis je Stufe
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
Ein PR für alle vier Stufen (Aufteilen nicht nötig, die Fachlogik steht seit SG-23/SG-25).

1. lang.api: Sonderzeichen der Zielsprache ins LanguageModule (es: ñ á é í ó ú ü, sv: å ä ö é), mit Tests.
2. core.session: ExerciseBuilder macht aus Exercise, Lexikon-Eintrag und Lernstand die anzuzeigende Aufgabe (Stufe aus dem Lernstand, begrenzt auf die Endstufe; Stufe 2 ohne Stimme wie Stufe 1, doc-4 R2; Ablenker R9; Lückensatz R8.1; „kenne ich schon“ nur beim ersten Kontakt, R4) und bewertet die Antwort über AnswerGrader. JVM-Tests.
3. core.ui.training: TrainingViewModel (StateFlow) führt die Sitzung: SessionStarter, TrainingSession, AnswerRecorder, ActiveTimeTracker, Sprachausgabe über core.audio (Stufe 1 und 2 automatisch, Stufe 4 erst nach der Antwort), Feedback nach jeder Antwort, Ende nach Budget, Abbruch oder Hintergrund-Timeout (doc-8 S1, S6, S7). Unit-Tests mit Fakes.
4. TrainingScreen in Compose: eine Frage auf einmal, Auswahl-, Hör- und Tippansicht, Sonderzeichen-Leiste, Feedback mit Lösung, Ende-Ansicht. Texte nur in strings.xml.
5. Vorläufiger Einstieg auf dem Startbildschirm (ein Budget), den SG-27 durch die Dauerwahl ersetzt.
6. Emulator: Sitzung mit dem Testlexikon durchspielen, Screenshots je Stufe (Stufe 3/4 über spätere Fälligkeit, z. B. Emulatorzeit vorstellen).
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-03 (aus SG-10.4, doc-2 Abschnitt 7): Das MVP enthält nur Spanisch, Schwedisch folgt nach dem MVP mit SG-33. Task darauf angepasst. Die Bildschirme bleiben sprachunabhängig, durchgespielt wird im MVP nur Spanisch.

2026-12-05 Umsetzung (ein PR, keine Teilaufgaben nötig):
- `lang.api`: `LanguageModule.specialCharacters` (es: ñ á é í ó ú ü, sv: å ä ö é) als Zusatztasten für Stufe 3 und 4.
- `core.session.ExerciseBuilder`: macht aus Exercise, Eintrag und Lernstand die Aufgabe (`ExerciseTask.Choice/Recall/Gap`): Stufe aus dem Lernstand, begrenzt auf die Endstufe; Stufe 2 ohne Stimme wie Stufe 1 und als Stufe 2 bewertet (doc-4 R2); Ablenker neu je Übung (R9); Satzwahl ohne Wiederholung des letzten Satzes (R8.1); „kenne ich schon“ nur in Stufe 1 beim ersten Kontakt (R4). Bewertet über `AnswerGrader`.
- `core.ui.training`: `TrainingViewModel` (StateFlow) mit SessionStarter, TrainingSession, AnswerRecorder und ActiveTimeTracker. Jede Antwort wird sofort gespeichert (doc-8 S6), Feedback nach jeder Antwort, Ende nach Zeitbudget, durch „Beenden“/Zurück oder nach mehr als 10 Minuten im Hintergrund. Sprachausgabe nur über `core.audio`: Stufe 1 und 2 spielen das Wort automatisch ab, Stufe 3 und 4 lesen erst nach der Antwort vor (R8.1). Fällt die Stimme während der Sitzung aus, wird Stufe 2 sichtbar gezeigt.
- `TrainingScreen`: eine Frage auf einmal, Lösung bei „fast richtig“, „falsch“ und „anderes passendes Wort“ („Auch richtig, gesucht war: …“, R7.3), Hinweise zu den Kategorien von „fast richtig“, Ende-Ansicht mit „Fertig für heute“ (S7). Tastatur mit Locale-Hinweis der Zielsprache (Gboard bietet dann Spanisch an).
- Vorläufiger Einstieg: Button „Training starten (5 Minuten)“ auf dem Startbildschirm; SG-27 ersetzt ihn durch die Dauerwahl. Lernsprache steht jetzt an einer Stelle (`core.ui.LearningLanguage`), die StartViewModel und TrainingViewModel nutzen.
- Fehler aus SG-23 behoben, im Emulator aufgefallen: In Stufe 4 wurde eine Lücke, deren Form gleich dem Lemma ist (*en*, *casa*), bei einem Akzentfehler zusätzlich als `LEMMA_INSTEAD_OF_FORM` gewertet und so protokolliert. `AnswerGrader.gradeGap` prüft Schritt 4 jetzt nur mit Lemma-Formen, die nicht selbst akzeptiert sind; Test ergänzt.
- Nicht umgesetzt: Wird der Prozess vom System beendet, bleibt der Sitzungsdatensatz ohne Ende (Antworten sind gespeichert, S6). Das Nachtragen gehört zum Sitzungsstart in SG-27.

Emulator (Pixel_8_API_35, Testlexikon, App-Daten zurückgesetzt): Sitzung 1 komplett bis „Fertig für heute“ (9 Antworten) mit Stufe 1 (falsch mit Lösung), Stufe 2 (nur Audio, Wort nach der Antwort sichtbar) und Stufe 3 (getippt). Für Stufe 4 die Emulatorzeit um 30 bzw. 60 Tage vorgestellt (danach zurückgesetzt): „kenne ich schon“ springt ohne Feedback zum nächsten Wort, Lückensatz mit Übersetzung, Eingabe über die Taste á, „fast richtig“ mit Akzent-Hinweis, „Beenden“ führt zur Ende-Ansicht. Screenshots je Stufe liegen außerhalb des Repos.

### Review SG-26 (Projektmanager, 2026-12-05)

Geprüft: Branch sg-26-trainingsbildschirme, Stand e2892be

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | Hinweis |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |

Blockierend:
- keine

Hinweise:
- K8: Nebenkorrektur in `AnswerGrader.gradeGap` (Fehler aus SG-23): Schritt 4 prüft nur noch Lemma-Formen, die nicht selbst akzeptiert sind (`(lemmaForms - accepted)`, AnswerGrader.kt Zeile 104). Klein, im Emulator aufgefallen, in den Notizen begründet und mit Test abgesichert (AnswerGraderTest, `a gap form equal to the lemma is no lemma instead of the form`). Ebenfalls klein und genannt: Lernsprache an einer Stelle (`core.ui.LearningLanguage`), was SG-27 AC #1 vorwegnimmt. Der Entwickler entscheidet beim Merge.
- K10: Die Notiz „Nicht umgesetzt: Wird der Prozess vom System beendet, bleibt der Sitzungsdatensatz ohne Ende ... gehört zum Sitzungsstart in SG-27“ verweist auf SG-27, dort steht der Punkt aber weder in Beschreibung, AC noch Notizen (`backlog task view 27 --plain`). doc-8 S6 nennt „vom System beendet“ als Endegrund. Empfehlung: den Punkt auf `main` in SG-27 nachtragen.

Belege zu den übrigen Kriterien:
- K1: Branch `sg-26-trainingsbildschirme`, ein Commit e2892be `SG-26: Übungsleiter Stufen 1–4 als Trainingsbildschirme umsetzen`.
- K2: AC #1 TrainingScreen zeigt je Zustand genau eine Aufgabe; #2 `offersKnownAlready` nur Stufe 1 beim Erstkontakt (ExerciseBuilder.kt Zeile 144f.), gespeichert als `Grade.KNOWN_ALREADY`; #3 FeedbackPanel mit Lösung bei falsch und fast richtig; #4 Stufe 1/2 automatisch, Stufe 4 nach der Antwort (doc-4 R8.1); #5 `specialCharacters` im Sprachmodul plus Locale-Hinweis der Tastatur; #6 TrainingViewModelTest (17 Tests), ExerciseBuilderTest (10 Tests); #7 Emulator-Durchlauf in den Notizen beschrieben, Screenshots außerhalb des Repos.
- K4: eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` mit BUILD SUCCESSFUL, Exit-Code 0 (Aufgaben weitgehend aus dem Cache).
- K5: ExerciseBuilder (core.session) und die AnswerGrader-Änderung (core.learner) sind mit JVM-Tests abgedeckt, inkl. Stufe 2 ohne Stimme, Endstufe ohne Satz, Satzwechsel.
- K6: core-Dateien importieren nur `lang.api`; ExerciseBuilder ohne Android-Imports; UI-Texte in strings.xml (inkl. Plurals); Sprachausgabe nur über `core.audio.SpeechOutput`; keine Build- oder Manifest-Änderung.
- K7: Umsetzung folgt doc-2 #6, doc-4 R2, R4, R8.1, R9 und doc-8 S1, S6, S7.
- K9: Status Done, Assignee @claude, Plan, Notizen und Final Summary vorhanden, Task-Datei im Diff; Arbeitsbaum sauber.
- K11: keine Namen, Pfade, Secrets oder Fremddaten im Diff und in der Commit-Nachricht.
- K12: Es gibt noch keinen PR (`gh pr list --head sg-26-trainingsbildschirme --state all` leer).

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die vier Stufen der Übungsleiter laufen als Trainingsbildschirm: ExerciseBuilder (core.session) erzeugt die Aufgabe je Stufe, TrainingViewModel führt die Sitzung mit Speichern jeder Antwort, Feedback, Sprachausgabe und Sitzungsende nach doc-8, TrainingScreen zeigt immer nur eine Frage. Sonderzeichen kommen aus dem Sprachmodul. Nebenbei behoben: falsche Kategorie LEMMA_INSTEAD_OF_FORM in Stufe 4, wenn Form und Lemma gleich sind. Vorläufiger Einstieg mit 5 Minuten bis SG-27.
<!-- SECTION:FINAL_SUMMARY:END -->
