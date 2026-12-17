---
id: SG-38
title: Synthesefehler der Sprachausgabe auswerten
status: Done
assignee:
  - '@claude'
created_date: '2026-12-05T17:45:30Z'
updated_date: '2026-12-17T11:48:20Z'
labels:
  - app
  - audio
milestone: m-1
dependencies:
  - SG-24
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: low
type: feature
ordinal: 44000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die Android-Sprachausgabe meldet manche Fehler erst während der Synthese, asynchron über `UtteranceProgressListener.onError` (z. B. Netzwerkfehler -4, wenn die Engine trotz allem eine Netzwerk-Stimme nutzt). SG-24 wertet nur die Rückgabe von `speak` aus; ein späterer Fehler bleibt still, die Person hört nichts und sieht keinen Hinweis. Durch die Wahl installierter Offline-Stimmen tritt der bekannte Fall nicht mehr auf, andere Engines oder Gerätezustände können ihn aber auslösen.

Aufgefallen im Review von SG-24 (K10).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Fehler, die die Engine während der Synthese meldet, kommen über die Schnittstelle in core.audio bei der UI an, ohne Android-TTS-Typen außerhalb von core.audio und di
- [x] #2 Nach einem solchen Fehler zeigt die App einen verständlichen Hinweis, und das Training ohne Audio bleibt möglich
- [x] #3 Die Abbildung der Fehlercodes ist mit Unit-Tests abgedeckt
- [x] #4 Im Emulator geprüft, z. B. mit einer erzwungenen Netzwerk-Stimme im Flugmodus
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
1. core.audio: neues Enum `SpeechError` (NEEDS_NETWORK, NOT_INSTALLED_YET, FAILED) und `SpeechOutput.errors: Flow<SpeechError>` für Fehler, die die Engine erst während der Synthese meldet.
2. SystemSpeechOutput: beim Start der Engine einen `UtteranceProgressListener` setzen; `onError(id, code)` über die reine Funktion `speechErrorOf(code)` abbilden und in einen `MutableSharedFlow` (Puffer, ältestes verwerfen) geben. Android-Typen bleiben in core.audio.
3. TrainingViewModel sammelt `errors`: `TrainingUiState.Question.speechError` wird gesetzt, eine Hör-Aufgabe der Stufe 2 wird wie Stufe 1 gezeigt (NO_VOICE, doc-4 R2), und bis zur nächsten Prüfung beim Zurückkehren in den Vordergrund baut der Übungsleiter Aufgaben ohne Hören (speechAvailable = false). Vorlesen auf Wunsch bleibt möglich.
4. SpeechHint bekommt den Fehler und zeigt einen eigenen Hinweis (strings.xml), der Vorrang vor dem Verfügbarkeitshinweis hat.
5. Tests: Abbildung der Fehlercodes (SpeechErrorTest), TrainingViewModelTest für Hinweis, Stufe 2 ohne Ton, Folgeaufgaben und Zurücksetzen bei onForeground; FakeSpeechOutput um `errors` erweitern.
6. Emulator: Fehler während der Synthese erzwingen (z. B. Engine-Prozess während des Vorlesens beenden oder Netzwerk-Stimme im Flugmodus) und Hinweis per Screenshot prüfen. CHANGELOG ergänzen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- core.audio: `SpeechError` (NEEDS_NETWORK, NOT_INSTALLED_YET, FAILED) und `SpeechOutput.errors: Flow<SpeechError>`. SystemSpeechOutput setzt beim Start der Engine einen UtteranceProgressListener; onError läuft über `speechErrorOf(code)` in einen MutableSharedFlow (Puffer 8, ältestes verwerfen, tryEmit blockiert den Engine-Thread nicht). Ein durch QUEUE_FLUSH ersetztes Vorlesen endet mit onStop und zählt nicht als Fehler.
- TrainingViewModel sammelt `errors`: `Question.speechError` zeigt den Hinweis, eine nur gehörte Stufe-2-Aufgabe wird wie Stufe 1 gezeigt (NO_VOICE, doc-4 R2). Der Fehler wird an die Folgeaufgaben weitergegeben, die dann ohne Hören gebaut werden; Vorlesen per Knopf bleibt möglich. Bei onForeground wird die Stimme neu geprüft und der Fehler vergessen. Außerhalb einer Sitzung wird ein Fehler verworfen.
- SpeechHint: Fehlerhinweis hat Vorrang vor dem Verfügbarkeitshinweis; drei neue Texte in strings.xml.
- Start-Bildschirm und Debug-Übungsbildschirm sprechen nicht automatisch im Training bzw. sind nur Debug; sie sammeln die Fehler nicht.

Emulator (Pixel_8_API_35): Google TTS fällt bei einer erzwungenen spanischen Netzwerk-Stimme im Flugmodus immer auf eine installierte spanische Offline-Stimme zurück (Log: "Falling back to local"), der Fehler ließ sich so nicht auslösen. Deshalb mit einer vorübergehenden, nicht committeten Änderung eine schwedische Netzwerk-Stimme ohne Offline-Daten erzwungen, Flugmodus an: Google TTS meldet "Synthesis failure with error status code: -4", onError kommt mit -4 an, das Training zeigt „Die Sprachausgabe konnte nichts vorlesen. Das Training geht ohne Ton weiter.“, Antworten und Weiter funktionieren. Danach Änderung zurückgenommen, Flugmodus aus, normaler Stand neu installiert: Vorlesen mit es-ES-Offline-Stimme, kein Hinweis. Screenshot im Scratchpad, nicht im Repo.

Beobachtung: Google TTS meldet den Netzwerkfehler mit -4 (ERROR_SERVICE), nicht mit ERROR_NETWORK (-6). Die Abbildung folgt den Android-Konstanten, -4 ergibt deshalb den allgemeinen Hinweis (FAILED). Ein Netzwerk-Hinweis erscheint nur bei Engines, die -6/-7 melden.

Prüfungen: assembleDebug, testDebugUnitTest (neu: SpeechErrorTest, 4 Fälle in TrainingViewModelTest), spotlessCheck, lint grün.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Fehler, die die Sprachausgabe erst während der Synthese meldet (UtteranceProgressListener.onError), kommen jetzt über `SpeechOutput.errors` als `SpeechError` im Training an. Das Training zeigt einen Hinweis, zeigt nur gehörte Stufe-2-Aufgaben zum Lesen und baut bis zur nächsten Prüfung der Stimme (Rückkehr in den Vordergrund) keine reinen Höraufgaben mehr; Vorlesen per Knopf bleibt möglich. Abbildung der Fehlercodes und Verhalten im ViewModel sind mit Unit-Tests abgedeckt, im Emulator mit einer erzwungenen Netzwerk-Stimme im Flugmodus geprüft. CHANGELOG ergänzt.
<!-- SECTION:FINAL_SUMMARY:END -->
