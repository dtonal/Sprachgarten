---
id: SG-44
title: Debug-Modus zum direkten Wählen der Übungsarten
status: To Do
assignee: []
created_date: '2026-12-06T07:04:28Z'
updated_date: '2026-12-06T07:11:19Z'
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
