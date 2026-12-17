---
id: SG-38
title: Synthesefehler der Sprachausgabe auswerten
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-05T17:45:30Z'
updated_date: '2026-12-17T11:37:29Z'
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
- [ ] #1 Fehler, die die Engine während der Synthese meldet, kommen über die Schnittstelle in core.audio bei der UI an, ohne Android-TTS-Typen außerhalb von core.audio und di
- [ ] #2 Nach einem solchen Fehler zeigt die App einen verständlichen Hinweis, und das Training ohne Audio bleibt möglich
- [ ] #3 Die Abbildung der Fehlercodes ist mit Unit-Tests abgedeckt
- [ ] #4 Im Emulator geprüft, z. B. mit einer erzwungenen Netzwerk-Stimme im Flugmodus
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
1. core.audio: neues Enum `SpeechError` (NEEDS_NETWORK, NOT_INSTALLED_YET, FAILED) und `SpeechOutput.errors: Flow<SpeechError>` für Fehler, die die Engine erst während der Synthese meldet.
2. SystemSpeechOutput: beim Start der Engine einen `UtteranceProgressListener` setzen; `onError(id, code)` über die reine Funktion `speechErrorOf(code)` abbilden und in einen `MutableSharedFlow` (Puffer, ältestes verwerfen) geben. Android-Typen bleiben in core.audio.
3. TrainingViewModel sammelt `errors`: `TrainingUiState.Question.speechError` wird gesetzt, eine Hör-Aufgabe der Stufe 2 wird wie Stufe 1 gezeigt (NO_VOICE, doc-4 R2), und bis zur nächsten Prüfung beim Zurückkehren in den Vordergrund baut der Übungsleiter Aufgaben ohne Hören (speechAvailable = false). Vorlesen auf Wunsch bleibt möglich.
4. SpeechHint bekommt den Fehler und zeigt einen eigenen Hinweis (strings.xml), der Vorrang vor dem Verfügbarkeitshinweis hat.
5. Tests: Abbildung der Fehlercodes (SpeechErrorTest), TrainingViewModelTest für Hinweis, Stufe 2 ohne Ton, Folgeaufgaben und Zurücksetzen bei onForeground; FakeSpeechOutput um `errors` erweitern.
6. Emulator: Fehler während der Synthese erzwingen (z. B. Engine-Prozess während des Vorlesens beenden oder Netzwerk-Stimme im Flugmodus) und Hinweis per Screenshot prüfen. CHANGELOG ergänzen.
<!-- SECTION:PLAN:END -->
