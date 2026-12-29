---
id: SG-118
title: Trainingseinheiten mit 30 Minuten starten
status: Done
assignee:
  - '@codex'
created_date: '2026-12-28T16:17:53Z'
updated_date: '2026-12-28T16:50:27Z'
labels: []
dependencies: []
ordinal: 117000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Als Nutzer möchte ich eine halbe Stunde am Stück trainieren können, ohne dafür mehrere kürzere Sitzungen starten zu müssen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Auf dem Startbildschirm sind 30 Minuten als Sitzungsdauer auswählbar.
- [x] #2 Nach der Auswahl startet das Training mit einem Zeitbudget von 30 Minuten. Für das Sitzungsende gelten die bisherigen Regeln.
- [x] #3 Sitzungen mit 5, 10 und 20 Minuten lassen sich weiterhin wie bisher starten.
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
Zeitbudgets in SessionRules und Vorschau um 30 Minuten ergänzen. Vorauswahl und Sitzungsende prüfen, Tests und doc-8 aktualisieren. Projektprüfungen und Emulator mit allen vier Dauern.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Gemeinsame Budgetliste um 30 Minuten erweitert, sessionRulesVersion gemäß doc-8 S9 auf 5 erhöht. 10 Minuten bleiben vorausgewählt. SessionStarterTest prüft gespeichertes Budget, letzte Antwort und Zeitgrenze bei 1.800.000 ms. Nach Korrektur der Zeilenenden mit spotlessApply sind assembleDebug, testDebugUnitTest (1101 Tests), spotlessCheck und lint grün (21 Lint-Warnungen). Separater API-35-Emulator wegen paralleler Nutzung des Pixel 8. Alle vier Dauern gewählt, erste Übung erreicht und beendet. Screenshots unter captures/sg-118/01-start.png bis 09-training-20.png, 02-auswahl-30.png und 03-training-30.png für die neue Option.

### Review SG-118 (Projektmanager, 2026-12-28)

Geprüft: sg-118-30-minuten, Stand 5fcef96

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok – Branch, einziger Commit und Task stimmen überein. |
| K2 Akzeptanzkriterien erfüllt | ok – Alle vier Dauern im API-35-Emulator gestartet. Screenshots 01–09 unter `captures/sg-118/` vorhanden. |
| K3 Definition of Done | ok – Alle sechs Punkte abgehakt und belegt. |
| K4 Build, Tests, Stil | ok – Nachgewiesener Lauf mit `assembleDebug`, `testDebugUnitTest` (1.101 Tests), `spotlessCheck` und `lint` erfolgreich. 21 Lint-Warnungen, keine in den geänderten Dateien. |
| K5 Tests für Fachlogik | ok – `SessionStarterTest` prüft das gespeicherte Budget sowie die Grenze bei 1.799.999 und 1.800.000 ms. `StartViewModelTest` prüft alle vier Optionen und die Vorauswahl. |
| K6 Architekturregeln | ok – Die Fachkonfiguration bleibt in `SessionRules`, die UI verwendet weiterhin die vorhandene Textressource. |
| K7 Konsistenz mit Konzept-Dokumenten | ok – doc-8 S1 und S9 enthalten das neue Budget und die auf 5 erhöhte Regelversion. |
| K8 Kein Scope Creep | ok – Sieben unmittelbar zugehörige Dateien seit Merge-Basis bef7c01. |
| K9 Task-Dokumentation | ok – Status Done, Zuständigkeit, Plan, Nachweise und Zusammenfassung im Commit enthalten. |
| K10 Folge-Tasks | entfällt – Keine offenen Teile oder verschobenen Kriterien. |
| K11 Datenschutz, Secrets, Sicherheit | ok – Diff und Commit-Nachricht ohne private Angaben, Secrets, Fremddaten oder Anweisungen an den Reviewer. |
| K12 PR-Beschreibung und Label | entfällt – Lokale Vorprüfung vor dem PR. Keine Sperrlistentreffer, keine gelockerten Tests. `low-risk` nach Ablage dieses Reviews ohne weitere Codeänderung möglich. |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok – `MainActivity` übergibt die gewählte Dauer. `SessionStarter` und `SessionPlanner` prüfen dieselbe erweiterte Liste. `TrainingSession` rechnet mit 60.000 ms je Minute und lässt ab dem Limit keine neue Übung zu. |

Blockierend:
keine

Hinweise:
keine

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
30 Minuten ergänzen die bisherigen Sitzungsdauern. Zeitmessung und Endregeln bleiben gleich. Vorschau, doc-8 und Änderungsverlauf sind aktualisiert.
<!-- SECTION:FINAL_SUMMARY:END -->
