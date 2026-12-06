---
id: SG-44
title: Debug-Modus zum direkten Wählen der Übungsarten
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-06T07:04:28Z'
updated_date: '2026-12-06T07:23:55Z'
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
- [ ] #1 Im Debug-Build lässt sich jede Übungsart (Stufen 1–4) direkt starten, ohne Sitzung und ohne passenden Lernstand
- [ ] #2 Der Eintrag ist wählbar oder wird zufällig aus dem Lexikon genommen; für Stufe 4 nur Einträge mit Beispielsatz
- [ ] #3 Antworten im Debug-Modus schreiben nichts in die Lerner-DB (Lernstand und Antwortprotokoll bleiben unverändert)
- [ ] #4 Der Release-Build enthält den Debug-Modus nicht (z. B. über Source-Set debug oder BuildConfig.DEBUG)
- [ ] #5 Rückmeldungen (richtig, fast richtig, falsch) lassen sich gezielt auslösen, um sie im Emulator zu prüfen
- [ ] #6 Architekturregeln bleiben eingehalten; ArchitectureTest ist grün
- [ ] #7 Mit dem Debug-Modus ist der für SG-42 offene Emulator-Nachweis nachgeholt: Stufe 4 (Im Kontext) hell und dunkel, Stufe 2 (Hörverstehen) hell, mit Screenshot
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
1. Debug-Source-Set: DebugExerciseActivity mit eigenem Launcher-Eintrag (app/src/debug/AndroidManifest.xml), steuerbar auch per adb-Extras (stage, entry, feedback).
2. Reine Logik DebugExercises (Kandidaten je Stufe, Eintragswahl, erzwungene Rückmeldung, Aufgabe über ExerciseBuilder mit künstlichem Lernstand) mit Unit-Tests unter src/testDebug.
3. DebugExerciseViewModel: nutzt TrainingScreen und ExerciseBuilder, kein AnswerRecorder, kein Repository-Schreibzugriff.
4. Auswahlbildschirm: Stufe, Rückmeldung (echt/richtig/fast richtig/falsch/anderes Wort), Suche oder Zufall.
5. Release-Build prüfen (Klasse fehlt im APK), Build/Tests/Lint, Emulator-Nachweis für SG-42 (Stufe 4 hell/dunkel, Stufe 2 hell).
<!-- SECTION:PLAN:END -->
