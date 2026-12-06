---
id: SG-44
title: Debug-Modus zum direkten Wählen der Übungsarten
status: Done
assignee:
  - '@claude'
created_date: '2026-12-06T07:04:28Z'
updated_date: '2026-12-06T07:36:37Z'
labels:
  - app
  - dev-tools
dependencies: []
priority: low
ordinal: 49000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Um die Trainingsbildschirme zu prüfen (z. B. Gestaltung in SG-42, Emulator-Screenshots hell/dunkel), muss man heute ganze Sitzungen durchspielen und das Gerätedatum vorstellen, bis Wörter Stufe 3 und 4 erreichen. Ein Debug-Modus soll die Übungsarten (Stufe 1 Erkennen, 2 Hörverstehen, 3 Abrufen, 4 Im Kontext) direkt mit einem wählbaren oder zufälligen Lexikoneintrag öffnen. Der Modus ist nur für Entwicklung und Prüfung gedacht und darf den Lernstand nicht verfälschen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Im Debug-Build lässt sich jede Übungsart (Stufen 1–4) direkt starten, ohne Sitzung und ohne passenden Lernstand
- [x] #2 Der Eintrag ist wählbar oder wird zufällig aus dem Lexikon genommen; für Stufe 4 nur Einträge mit Beispielsatz
- [x] #3 Antworten im Debug-Modus schreiben nichts in die Lerner-DB (Lernstand und Antwortprotokoll bleiben unverändert)
- [x] #4 Der Release-Build enthält den Debug-Modus nicht (z. B. über Source-Set debug oder BuildConfig.DEBUG)
- [x] #5 Rückmeldungen (richtig, fast richtig, falsch) lassen sich gezielt auslösen, um sie im Emulator zu prüfen
- [x] #6 Architekturregeln bleiben eingehalten; ArchitectureTest ist grün
- [x] #7 Mit dem Debug-Modus ist der für SG-42 offene Emulator-Nachweis nachgeholt: Stufe 4 (Im Kontext) hell und dunkel, Stufe 2 (Hörverstehen) hell, mit Screenshot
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
1. Debug-Source-Set: DebugExerciseActivity mit eigenem Launcher-Eintrag (app/src/debug/AndroidManifest.xml), steuerbar auch per adb-Extras (stage, entry, feedback).
2. Reine Logik DebugExercises (Kandidaten je Stufe, Eintragswahl, erzwungene Rückmeldung, Aufgabe über ExerciseBuilder mit künstlichem Lernstand) mit Unit-Tests unter src/testDebug.
3. DebugExerciseViewModel: nutzt TrainingScreen und ExerciseBuilder, kein AnswerRecorder, kein Repository-Schreibzugriff.
4. Auswahlbildschirm: Stufe, Rückmeldung (echt/richtig/fast richtig/falsch/anderes Wort), Suche oder Zufall.
5. Release-Build prüfen (Klasse fehlt im APK), Build/Tests/Lint, Emulator-Nachweis für SG-42 (Stufe 4 hell/dunkel, Stufe 2 hell).
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- Debug-Modus komplett im Source-Set debug (app/src/debug): DebugExerciseActivity mit eigenem Launcher-Eintrag Sprachgarten Debug (eigene taskAffinity), DebugExerciseViewModel, DebugPickerScreen, DebugExercises (reine Logik), Texte in app/src/debug/res/values/strings.xml.
- Start auch per adb: adb shell am start -n de.dtonal.sprachgarten/.core.ui.debug.DebugExerciseActivity --ei stage 4 --es feedback near_miss --es entry hablar (entry optional, sonst zufällig; feedback: real, correct, near_miss, wrong, other_matching_word).
- Aufgaben baut der vorhandene ExerciseBuilder mit einem nur im Speicher erzeugten Lernstand der gewählten Stufe; angezeigt wird der echte TrainingScreen. Stufe 4 bietet nur Einträge mit brauchbarem Beispielsatz (ExerciseRules.finalStage).
- Das ViewModel bekommt weder AnswerRecorder noch Repositories der Lerner-DB; ein Unit-Test sichert das ab. Im Emulator waren learner.db und learner.db-wal nach drei Debug-Antworten per md5sum unverändert.
- Release: app-release.apk enthält keine DebugExercise-Klassen (dex geprüft), app-debug.apk schon.
- Emulator-Nachweis für SG-42 nachgeholt (Screenshots nicht im Repo): Stufe 4 hell (Aufgabe und Rückmeldung Falsch), Stufe 4 dunkel (Aufgabe und erzwungene Rückmeldung Fast richtig), Stufe 2 hell (nur Anhören, Wort verborgen).
- Beim Emulator-Test aufgefallen und behoben: start() las die Stufe erst nach dem Laden des Lexikons; eine zwischenzeitliche Änderung der Auswahl wurde übernommen. Die Einstellungen werden jetzt beim Aufruf gelesen.
- Lint: keine neuen Warnungen; die übrigen (Manifest, Versionen) bestehen schon auf main.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Debug-Modus für die Übungsarten (nur Debug-Build): eigener Launcher-Eintrag und adb-Extras öffnen jede Stufe 1–4 direkt mit gewähltem oder zufälligem Eintrag auf dem echten Trainingsbildschirm, Rückmeldungen lassen sich erzwingen, und nichts wird in die Lerner-DB geschrieben. Damit ist der offene Emulator-Nachweis für SG-42 (Stufe 4 hell/dunkel, Stufe 2 hell) nachgeholt.
<!-- SECTION:FINAL_SUMMARY:END -->
