---
id: SG-107
title: Motivierende Gartenanimationen im Training
status: Done
assignee:
  - '@codex'
created_date: '2026-12-28T05:46:39Z'
updated_date: '2026-12-28T07:12:55Z'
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

### Review SG-107 (Projektmanager, 2026-12-28)

Geprüft: sg-107-gartenklang, Stand 07116d9

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok – ein SG-107-Commit ab Merge-Basis f148820, Worktree sauber |
| K2 Akzeptanzkriterien erfüllt | ok – alle acht Kriterien im abgegrenzten Umfang erfüllt, Klangdateien und Hörprüfung in SG-108 |
| K3 Definition of Done | ok – alle sechs Punkte abgehakt, neun Emulatoraufnahmen unter `captures/sg-107/` vorhanden |
| K4 Build, Tests, Stil | ok – `assembleDebug`, `assembleDebugAndroidTest`, `testDebugUnitTest`, `spotlessCheck` und `lint` im belegten Lauf erfolgreich (`split.log`, 0 Lintfehler, 20 Warnungen), drei Emulatortests bestanden |
| K5 Tests für Fachlogik | entfällt – keine Änderung an den Fachpaketen, zusätzliche JVM-Tests für Serie und Audiowarteschlange |
| K6 Architekturregeln | ok – StateFlow, Hilt, lokale Einstellungen, Sprachausgabe in `core.audio`, UI-Texte in Ressourcen |
| K7 Konsistenz mit Konzept-Dokumenten | blockiert |
| K8 Kein Scope Creep | ok – Vorbereitung der Wiedergabe durch Kriterium 7 gedeckt |
| K9 Task-Dokumentation | ok – Done, @codex, Plan, Notizen zur Aufteilung und Abschlusszusammenfassung vorhanden |
| K10 Folge-Tasks | ok – SG-108 auf `main` in 921eba0 |
| K11 Datenschutz, Secrets, Sicherheit | ok – keine privaten Daten, Secrets, Fremdassets oder APKs im Diff |
| K12 PR-Beschreibung und Label | entfällt – noch kein PR, keine Sperrlistentreffer und keine gelockerten Tests. `low-risk` erst nach bestandenem Folgereview |
| K13 Code-Qualität und Korrektheit (nur lokal) | blockiert |

Blockierend:
- K7: `doc-9`, Abschnitt 1, Zeile 18 schließt Streaks aus und beschränkt die Gartenbilder auf ohnehin numerisch dargestellte Größen. `LessonStreak.kt` und `GardenFeedback.kt` führen eine Blüte für fünf aufeinanderfolgende richtige Antworten ein, deren Anzahl nicht als Zahl erscheint. Die vom Entwickler gewünschte, auf eine Lektion begrenzte Ausnahme im Gestaltungskonzept festhalten und in den Task-Notizen begründen. Die bisherigen Ausschlüsse von Tages-Streaks und dauerhaften Vergleichen können bestehen bleiben.
- K13: Beim Kaltstart erzeugt `MainActivity.kt:71` über `EffectsViewModel` auf dem Hauptthread die neuen Abhängigkeiten. `TrainingSounds.kt:88–99` öffnet synchron fünf Asset-Dateien, die in diesem Stand alle fehlen, und `TrainingEffectsRepository.kt:22–26` liest synchron die neu angelegten SharedPreferences. Der erste `getBoolean` kann bis zum Abschluss des Dateiladens warten. Damit hängen die erste Darstellung und die gesamte Sprachausgabe von der synchronen Initialisierung optionaler Effekte ab. Datei- und Asset-Zugriffe außerhalb des Hauptthreads initialisieren und die Verfügbarkeit über beobachtbaren Zustand bereitstellen.

Hinweise:
- K13: `TrainingSounds.kt:91–99` wertet eine positive ID von `SoundPool.load` als Erfolg. Für SG-108 sollte die Freigabe auf den erfolgreichen Abschluss aller fünf asynchronen Ladevorgänge warten, damit auch bei einem nicht dekodierbaren Sample kein wirkungsloser Schalter erscheint.
- K13: `GardenFeedbackTest.kt:45–66,148–156` vergleicht jeweils den gesamten Gerätebildschirm. Schon eine Änderung der Systemleiste oder eines einzelnen Effekts genügt für einen erfolgreichen Vergleich. Die einzelnen Animationen möglichst getrennt und auf ihren jeweiligen Bildbereich begrenzt prüfen.

REVIEW-ERGEBNIS: BLOCKIERT

Nachbesserung K7 und K13: doc-9 Abschnitt 1 beschreibt die vom Entwickler gewünschte, nur in der Lektion geltende Ausnahme. Sie motiviert im Praxistest ohne dauerhafte Rangfolge oder Eingriff ins Lernen. Einstellungen und optionale Samples laden über Dispatchers.IO. Die Oberfläche beobachtet die Freigabe nach fünf bestätigten Dekodierungen. Die erneute Prüfung mit assembleDebug, assembleDebugAndroidTest, testDebugUnitTest, spotlessCheck und lint war erfolgreich (recheck.log). Alle drei Emulatortests bestanden erneut, Startseite ohne Klangschalter und Animationen an, aus, an erneut geprüft.

### Review SG-107 (Projektmanager, 2026-12-28)

Geprüft: sg-107-gartenklang, Stand f47997b

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok – zwei SG-107-Commits ab Merge-Basis f148820, Worktree sauber |
| K2 Akzeptanzkriterien erfüllt | ok – alle acht Kriterien erfüllt. Die fünf visuellen Effekte sind eingebunden, die Serie bleibt auf eine Lektion begrenzt. Ohne vollständigen Klangsatz bleibt die Wiedergabe inaktiv. |
| K3 Definition of Done | ok – alle sechs Punkte abgehakt, Emulatornachweise 01 bis 09 unter `captures/sg-107/` dokumentiert |
| K4 Build, Tests, Stil | ok – `assembleDebug`, `assembleDebugAndroidTest`, `testDebugUnitTest`, `spotlessCheck` und `lint` im belegten Lauf erfolgreich (`recheck.log`, Zeilen 87–155). Lint meldet 0 Fehler und 20 Warnungen. Alle drei Emulatortests bestanden erneut. |
| K5 Tests für Fachlogik | entfällt – keine Änderung an den Fachpaketen. `LessonStreakTest` und `TrainingSoundsTest` prüfen die neue Serien- und Warteschlangenlogik. |
| K6 Architekturregeln | ok – Hilt, StateFlow, lokale Einstellungen, Sprachausgabe in `core.audio` und Texte in Ressourcen |
| K7 Konsistenz mit Konzept-Dokumenten | ok – `doc-9`, Abschnitt 1, und die Nachbesserungsnotiz begründen die begrenzte Ausnahme für das Training. Die Serie verändert weder Lernbewertung noch dauerhaften Fortschritt. |
| K8 Kein Scope Creep | ok – die vorbereitete Klangwiedergabe ist durch Kriterium 7 abgedeckt |
| K9 Task-Dokumentation | ok – Done, @codex, Plan, Notizen zur Aufteilung und Nachbesserung sowie Abschlusszusammenfassung vorhanden |
| K10 Folge-Tasks | ok – SG-108 für Klangdateien und Hörprüfung auf `main` in 921eba0 angelegt |
| K11 Datenschutz, Secrets, Sicherheit | ok – keine privaten Daten, Secrets, Fremdassets oder APKs im Diff |
| K12 PR-Beschreibung und Label | entfällt – noch kein PR. Keine Sperrlistentreffer und keine gelockerten Tests. `low-risk` nach Ablage dieses Reviews möglich. |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis – beide bisherigen Blocker behoben. Einstellungen und Assets laden auf `Dispatchers.IO`. Erst nach fünf erfolgreichen Dekodierungen meldet der StateFlow die Klangverfügbarkeit. Fehlgeschlagene Ladeversuche geben den SoundPool frei. |

Blockierend:

keine

Hinweise:

- K13: `GardenFeedbackTest.kt:45–66,149–166` begrenzt den Bildvergleich jetzt auf die Compose-Wurzel. Die fünf Effekte werden weiterhin zusammen verglichen. Eine einzelne funktionierende Animation kann den Vergleich bestehen lassen, während eine andere ausfällt. Getrennte Bildbereiche würden die Fehlererkennung verbessern. Die dokumentierten Emulatoraufnahmen ergänzen den Test.

REVIEW-ERGEBNIS: BESTANDEN

Rebase auf 63c7bc7 nach SG-95.4. Beide ViewModels bleiben erhalten. 966 JVM-Tests und drei Emulatortests erfolgreich.

### Review SG-107 (Projektmanager, 2026-12-28)

Geprüft: sg-107-gartenklang, Stand b89a81f

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok – drei SG-107-Commits ab Merge-Basis 63c7bc7, Worktree sauber |
| K2 Akzeptanzkriterien erfüllt | ok – alle acht Kriterien erfüllt, Klangdateien und Hörprüfung in SG-108 |
| K3 Definition of Done | ok – alle sechs Punkte abgehakt, neun Emulatoraufnahmen vorhanden |
| K4 Build, Tests, Stil | ok – `assembleDebug`, `assembleDebugAndroidTest`, `testDebugUnitTest`, `spotlessCheck` und `lint` erfolgreich (`rebase.log`, Zeilen 84–157), 0 Lintfehler und 20 Warnungen. Drei Emulatortests erneut bestanden. |
| K5 Tests für Fachlogik | entfällt – Fachpakete unverändert, zusätzliche Tests für Serie und Audiowarteschlange vorhanden |
| K6 Architekturregeln | ok – Hilt, StateFlow, lokale Einstellungen und Sprachausgabe in `core.audio` |
| K7 Konsistenz mit Konzept-Dokumenten | ok – begrenzte Ausnahme für die Lektion in doc-9 Abschnitt 1 dokumentiert |
| K8 Kein Scope Creep | ok – `git range-diff` bestätigt die inhaltlich unveränderte Umsetzung nach dem Rebase |
| K9 Task-Dokumentation | ok – Done, Assignee, Plan, Notizen und Zusammenfassung vollständig |
| K10 Folge-Tasks | ok – SG-108 auf `main` angelegt |
| K11 Datenschutz, Secrets, Sicherheit | ok – keine privaten Daten, Secrets oder unzulässigen Fremdassets |
| K12 PR-Beschreibung und Label | Hinweis – `low-risk` zulässig, keine Sperrlistentreffer oder gelockerten Tests |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis – Konflikt in `MainActivity.kt` korrekt aufgelöst, beide ViewModels und ihre Verwendung erhalten. Asynchrone Initialisierung und Freigabe nach erfolgreicher Dekodierung unverändert. |

Blockierend:

keine

Hinweise:

- K12: PR 115 steht laut Auftrag vor der Aktualisierung. Der lokale Stand weicht nach dem Rebase noch vom Remote-Branch ab. PR-Beschreibung und Pflichtprüfungen für den neuen Stand sind lokal nicht abschließend verifiziert.
- K13: `GardenFeedbackTest.kt:45–66,149–166` vergleicht die fünf Effekte gemeinsam. Getrennte Bildbereiche könnten den Ausfall einzelner Animationen zuverlässiger erkennen.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Gartenanimationen begleiten Wort- und Grammatikantworten sowie den regulären Abschluss. Die Serie lebt nur in der laufenden Lektion. Der Animationsschalter wird lokal gespeichert. Die vorbereitete Wiedergabe priorisiert Sprache und wartet auf die fünf Klangdateien aus SG-108.
<!-- SECTION:FINAL_SUMMARY:END -->
