---
id: SG-107
title: Motivierende Gartenanimationen im Training
status: Done
assignee:
  - '@codex'
created_date: '2026-12-28T05:46:39Z'
updated_date: '2026-12-28T06:46:22Z'
labels: []
dependencies: []
ordinal: 103000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Für einen ersten Praxistest soll jede richtige Antwort ein kleines Wachstumserlebnis auslösen. Auch bei Fehlern soll die Rückmeldung freundlich bleiben. Die Serie gilt nur innerhalb der Lektion und ändert die Lernbewertung nicht.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Bei richtiger Antwort sprießen zwei Blätter.
- [x] #2 Bei fast richtiger Antwort leuchtet die Rückmeldung dezent auf.
- [x] #3 Bei falscher Antwort wackelt die Rückmeldung kurz.
- [x] #4 Bei fünf richtigen Antworten in Folge öffnet sich eine Blüte. Die Serie gilt nur für die Lektion und ändert die Bewertung nicht.
- [x] #5 Zum regulären Lektionsabschluss fallen Blütenblätter.
- [x] #6 Die Gartenanimationen funktionieren offline und lassen sich unabhängig von der Sprachausgabe abschalten.
- [x] #7 Die Effekte erlauben sofortiges Weiterlernen. Die Wiedergabe für SG-108 ist vorbereitet und bleibt ohne vollständigen Klangsatz inaktiv.
- [x] #8 Die fünf visuellen Situationen und der Animationsschalter sind im Emulator geprüft und dokumentiert.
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
Serie je Lektion unabhängig von der Bewertung erfassen und testen. Fünf Animationen für Wort- und Grammatiktraining sowie Abschluss einbinden. Optionen lokal speichern und Klangschalter erst mit vollständigem Klangsatz anbieten. Sprachausgabe priorisieren. Projektprüfungen, Emulator, Review und PR.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Zwischenstand im Worktree sg-107-gartenklang: Beide Antwortpfade verwenden dieselbe Serie je Run. Bei der fünften richtigen Antwort blüht die Pflanze, bei Fehler und Fast richtig beginnt die Serie neu. Nur ein regulärer Abschluss löst den Blütenregen aus. Beide Einstellungen sind lokal gespeichert, Ohne Ton hat Vorrang. Audio-Warteschlange und Animationen implementiert. Sound hat fünf Clips erzeugt, aber der sichere Dateidownload ist in dieser Sitzung nicht verfügbar. WAVs unter app/src/main/assets/training/ als sprout.wav, glow.wav, shake.wav, bloom.wav und finish.wav fehlen noch. Keine Freigabe ohne Audioprüfung.

Prüfstand: assembleDebug, assembleDebugAndroidTest, testDebugUnitTest (938 Tests, keine Fehler), spotlessCheck und lint grün. GardenFeedbackTest im Emulator mit zwei erfolgreichen Compose-Komponententests. Aufnahmen unter captures/sg-107/01-start.png bis 05-switches.png zeigen die Phasen für Sprössling, Leuchten, Wackeln, Blüte und Blütenregen sowie die separaten Schalter. Screenshot-Erfassung per UiAutomation nach Timeout mit captureToImage. Offen bleiben die fünf Audiodateien, Hörtest mit Sprachausgabe und die Gesamtprüfung in einer echten Trainingsrunde sowie Review und PR. Status bleibt In Progress.

Auf Wunsch des Entwicklers sind die Erzeugung und Einbindung der fünf Audiodateien sowie die Hörprüfung in SG-108 ausgelagert. Diese Abgrenzung ersetzt den früheren Audiovorbehalt. SG-107 enthält die vorbereitete Schnittstelle. Ohne vollständige Samples bleibt die App bei der bisherigen Sprachausgabe und zeigt nur den Animationsschalter.

Nach der Trennung von SG-108: assembleDebug, assembleDebugAndroidTest, testDebugUnitTest, spotlessCheck und lint erfolgreich. Alle drei GardenFeedbackTest-Tests im Emulator bestanden. 01 bis 05 zeigen die fünf visuellen Effekte und unabhängigen Optionen im Komponententest. 06-training und 07-finished belegen Weiter während des Aufblühens am Trainingsbildschirm mit Testzustand und anschließenden Blütenregen. In der installierten App war nur Gartenanimationen sichtbar, der Schalter wechselte von an nach aus und wieder zurück (08-start-settings, 09-toggled unter captures/sg-107). Ohne WAVs bleibt der Tonpfad inaktiv. Keine privaten Informationen oder Secrets im Diff.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Gartenanimationen begleiten Wort- und Grammatikantworten sowie den regulären Abschluss. Die Serie lebt nur in der laufenden Lektion. Der Animationsschalter wird lokal gespeichert. Die vorbereitete Wiedergabe priorisiert Sprache und wartet auf die fünf Klangdateien aus SG-108.
<!-- SECTION:FINAL_SUMMARY:END -->
