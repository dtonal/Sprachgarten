---
id: SG-37
title: Verfügbarkeit der Stimme bei Rückkehr in die App erneut prüfen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-05T17:45:27Z'
updated_date: '2026-12-06T13:50:17Z'
labels:
  - app
  - audio
milestone: m-1
dependencies:
  - SG-24
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: medium
type: feature
ordinal: 43000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die App prüft beim Start, ob für die Lernsprache eine installierte Offline-Stimme vorhanden ist (SG-24). Fehlt sie, zeigt sie einen Hinweis und sperrt die Vorlese-Knöpfe. Installiert die Person die Stimme dann in den Android-Einstellungen und kehrt in die App zurück, bleibt der Hinweis bis zum nächsten Start der App stehen, weil die gesperrten Knöpfe keine neue Prüfung auslösen.

Aufgefallen im Review von SG-24 (K10).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Kehrt die App in den Vordergrund zurück, prüft sie die Verfügbarkeit der Stimme erneut
- [x] #2 Wurde die Stimme inzwischen installiert, verschwindet der Hinweis und die Vorlese-Knöpfe sind ohne Neustart der App bedienbar
- [x] #3 Wird die Stimme entfernt, erscheint der Hinweis beim nächsten Zurückkehren
- [x] #4 Gilt für alle Bildschirme mit Vorlese-Knöpfen (Startbildschirm, Trainingsbildschirme aus SG-26)
- [x] #5 Im Emulator geprüft: Stimme bei laufender App installieren, danach ohne Neustart vorlesen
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
1. StartViewModel: Prüfung der Stimme in eine öffentliche Methode `onForeground()` auslagern (init ruft sie weiterhin auf).
2. TrainingViewModel.onForeground(): zusätzlich die Stimme neu prüfen und `speech` der angezeigten Frage aktualisieren; fällt die Stimme weg, wird eine Hör-Übung (Stufe 2) wie bisher als Stufe 1 gezeigt (gemeinsame Hilfsfunktion mit `speak`). Folgende Übungen nutzen den neuen Stand, weil `showNext` ihn aus der Frage übernimmt.
3. MainActivity.onStart: beide ViewModels benachrichtigen.
4. SystemSpeechOutput: im Emulator prüfen, ob die laufende Engine eine neu installierte Stimme meldet; falls nicht, Engine bei nicht nutzbarer Stimme vor der erneuten Prüfung neu starten.
5. Unit-Tests für Start- und Trainings-ViewModel (Stimme kommt hinzu, Stimme fällt weg, Stufe 2 ohne Stimme).
6. Emulator: Stimme bei laufender App installieren und entfernen, ohne Neustart vorlesen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Umsetzung

- `StartViewModel.onForeground()` prüft die Stimme erneut; `init` prüft weiterhin beim Start. `MainActivity.onStart` ruft sie zusammen mit `TrainingViewModel.onForeground()` auf, also bei jeder Rückkehr in den Vordergrund (AK #1). Beim ersten Start prüft der Startbildschirm deshalb zweimal; das kostet nur eine Abfrage der Stimmenliste und hält das ViewModel unabhängig vom Aufrufer.
- `TrainingViewModel.onForeground()` prüft die Stimme erneut, sofern die Sitzung nicht wegen der Zeit im Hintergrund endet, und übernimmt das Ergebnis in die angezeigte Übung. Die Aktualisierung teilt sich die Hilfsfunktion `showSpeech` mit `speak`: Fällt die Stimme weg, wird eine Hör-Übung (Stufe 2) wie bisher als Stufe 1 gezeigt. Die folgenden Übungen nutzen den neuen Stand, weil `showNext` ihn aus der Frage übernimmt (AK #2 bis #4).
- `SystemSpeechOutput` bleibt unverändert: Die laufende Google-TTS-Engine meldet eine neu installierte oder entfernte Stimme in `getVoices()` sofort, ein Neustart der Engine ist nicht nötig (Planpunkt 4 entfällt, im Emulator geprüft).
- Unit-Tests: `StartViewModelTest` (Stimme kommt hinzu und fällt wieder weg), `TrainingViewModelTest` (Vorlesen sofort nach Installation, nächste Übung wieder als Hör-Übung, Stimme entfernt mit Hinweis und Stufe 2 als Stufe 1).

## Prüfung im Emulator (Pixel_8_API_35, Google-TTS)

- Stimmpaket Spanisch (Spanien) bei laufender App in den Google-TTS-Einstellungen gelöscht, App über den Launcher in den Vordergrund geholt (kein Neustart, Aufgabe nur nach vorn gebracht): Hinweis auf dem Startbildschirm erscheint (AK #3).
- Sitzung ohne Stimme gestartet: Hinweis im Training. Stimme bei laufender Sitzung heruntergeladen, zurückgekehrt: Hinweis weg, dieselbe Übung läuft weiter, „Vorlesen“ liest vor. Log: Synthese mit `es-es-x-eee-local`, Audio-Player mit `CONTENT_TYPE_SPEECH` gestartet (AK #2, #5).
- Stimme während der Sitzung erneut gelöscht und zurückgekehrt: Hinweis im Training erscheint wieder (AK #3, #4). Danach Stimme wieder installiert, Emulator im Ausgangszustand.
- Screenshots außerhalb des Repos.
- Hinweis: Am Rechner hing zusätzlich ein echtes Gerät mit installierter Version 2. Der erste `adb install` ohne Gerätewahl lief dorthin und scheiterte am Downgrade, am Gerät hat sich nichts geändert. Alle weiteren Befehle liefen mit `ANDROID_SERIAL=emulator-5554`.

## DoD

- #1 bis #4: `assembleDebug`, `testDebugUnitTest`, `spotlessCheck` und `lint` grün, UI im Emulator geprüft.

### Review SG-37 (Projektmanager, 2026-12-06)

Geprüft: Branch sg-37-stimme-erneut-pruefen, Stand 2a4ee2b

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

Befunde im Einzelnen:
- K1: Branch `sg-37-stimme-erneut-pruefen`, ein Commit `2a4ee2b SG-37: Verfügbarkeit der Stimme bei Rückkehr in die App erneut prüfen`.
- K2: AK #1 `MainActivity.onStart` ruft `startViewModel.onForeground()` und `trainingViewModel.onForeground()` (MainActivity.kt:95-99). AK #2/#3 über `StartViewModel.checkSpeech` und `TrainingViewModel.showSpeech`, belegt durch `StartViewModelTest` (checks the voice again when the app comes back) und drei neue Tests in `TrainingViewModelTest`. AK #4 Startbildschirm und Training abgedeckt. AK #5 Emulator-Nachweis in den Notizen (Löschen/Installieren der es-ES-Stimme bei laufender App, Log der Synthese).
- K3: alle sechs DoD-Punkte abgehakt, Emulator-Prüfung dokumentiert, Screenshots außerhalb des Repos.
- K4: eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL (Test- und Lint-Aufgaben UP-TO-DATE für denselben Stand).
- K5: Änderungen liegen in `core.ui` (keine Fachlogik nach CLAUDE.md), trotzdem mit JVM-Tests für beide ViewModels abgedeckt.
- K6: Sprachausgabe nur über `core.audio.SpeechOutput`, keine neuen Imports aus `lang.es`/`lang.sv`, keine UI-Texte, keine Versionen.
- K7: Rückfall von Stufe 2 auf Stufe 1 ohne Stimme bleibt wie bisher (doc-4 R2); Sitzungsende nach Hintergrund-Timeout (doc-8 S6) hat Vorrang, die Prüfung entfällt dann (`return` in TrainingViewModel.kt:218).
- K8: Diff enthält nur die drei Code-Dateien, zwei Testdateien und die Task-Datei.
- K9: Status Done, Assignee, Plan, Notizen (Abweichung Planpunkt 4 begründet) und Final Summary vorhanden, Task-Datei im Diff. Arbeitsverzeichnis sauber.
- K10: keine offenen Punkte, keine TODO/FIXME im Diff.
- K11: keine Namen, Pfade mit Benutzernamen oder Secrets; die Notiz zum zusätzlich angeschlossenen Gerät enthält keine Identifikatoren außer `emulator-5554`.
- K12: noch kein PR (`gh pr list --head sg-37-stimme-erneut-pruefen` leer).
- K13: Alle drei geänderten Code-Dateien vollständig gelesen. `onForeground` im Training kehrt ohne Sitzung (`run == null`) früh zurück, auch während `Starting`; `showSpeech` ändert nur einen `Question`-Zustand und lässt Feedback und Aufgabe sonst unverändert; `SpeechOutput.availability` wirft laut Vertrag nicht und läuft über `withEngine` im Main-Dispatcher ohne blockierende Zugriffe; die Coroutines laufen in `viewModelScope`. Ein fehlgeschlagener Engine-Start wird beim nächsten `onForeground` erneut versucht, weil `engine` dann `null` bleibt. Kein Fehler mit konkretem Szenario gefunden.

Blockierend:
- keine

Hinweise:
- K13 (Information, ohne Entscheidungsbedarf): Die erneute Prüfung in `TrainingViewModel.onForeground` (TrainingViewModel.kt:220) läuft asynchron. Tippt die Person direkt nach der Rückkehr auf Weiter, bevor die Prüfung fertig ist, baut `next()` die folgende Übung noch mit dem alten `question.speech` (TrainingViewModel.kt:177). Folge im schlimmsten Fall: eine Hör-Übung wird einmal als Stufe 1 gezeigt, oder eine Stufe-2-Übung ohne Stimme wird durch das `speak` in `showNext` sofort per `showSpeech` auf Stufe 1 zurückgesetzt. Kein falscher Lernstand, daher nur zur Kenntnis.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die App prüft die Verfügbarkeit der Offline-Stimme bei jeder Rückkehr in den Vordergrund erneut, auf dem Startbildschirm und im Training. Eine in den Android-Einstellungen installierte Stimme ist ohne Neustart nutzbar, der Hinweis verschwindet und die Vorlese-Knöpfe werden bedienbar; wird sie entfernt, erscheint der Hinweis wieder und eine Hör-Übung wird wie Stufe 1 gezeigt. Die Sprachausgabe selbst brauchte keine Änderung, weil die laufende TTS-Engine neue Stimmen sofort meldet. Unit-Tests für beide ViewModels, im Emulator mit Löschen und Installieren der es-ES-Stimme bei laufender App geprüft.
<!-- SECTION:FINAL_SUMMARY:END -->
