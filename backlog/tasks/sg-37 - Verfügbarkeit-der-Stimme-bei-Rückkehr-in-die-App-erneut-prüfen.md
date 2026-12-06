---
id: SG-37
title: Verfügbarkeit der Stimme bei Rückkehr in die App erneut prüfen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-05T17:45:27Z'
updated_date: '2026-12-06T13:49:00Z'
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
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die App prüft die Verfügbarkeit der Offline-Stimme bei jeder Rückkehr in den Vordergrund erneut, auf dem Startbildschirm und im Training. Eine in den Android-Einstellungen installierte Stimme ist ohne Neustart nutzbar, der Hinweis verschwindet und die Vorlese-Knöpfe werden bedienbar; wird sie entfernt, erscheint der Hinweis wieder und eine Hör-Übung wird wie Stufe 1 gezeigt. Die Sprachausgabe selbst brauchte keine Änderung, weil die laufende TTS-Engine neue Stimmen sofort meldet. Unit-Tests für beide ViewModels, im Emulator mit Löschen und Installieren der es-ES-Stimme bei laufender App geprüft.
<!-- SECTION:FINAL_SUMMARY:END -->
