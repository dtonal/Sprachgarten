---
id: SG-38
title: Synthesefehler der Sprachausgabe auswerten
status: Done
assignee:
  - '@claude'
created_date: '2026-12-05T17:45:30Z'
updated_date: '2026-12-17T11:52:57Z'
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

### Review SG-38 (Projektmanager, 2026-12-17)

Geprüft: Branch sg-38-synthesefehler, Stand 24017c4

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

Blockierend:
- keine

Hinweise:
- K13: Kleines Zeitfenster, in dem ein Synthesefehler verloren geht. `next()` und `knownAlready()` lesen `question.speechError` beim Tippen und übergeben ihn an `showNext`; dort überschreibt `mutableState.value = TrainingUiState.Question(..., speechError = speechError)` (TrainingViewModel.kt Z. 366-374) den Zustand. Ablauf: Stufe 4, nach der Antwort wird der Satz automatisch vorgelesen (Z. 297), die Person tippt sofort auf Weiter, `onError` kommt an, während `showNext` noch in `session.next`/`progress.progress` hängt. `showSpeechError` setzt den Fehler auf die alte Frage, die neue Frage wird danach mit `speechError = null` gesetzt und kann eine reine Höraufgabe sein. Die Folge heilt sich meist selbst, weil das nächste automatische Vorlesen erneut scheitert und `showSpeechError` die Aufgabe dann auf NO_VOICE umstellt. Abhilfe wäre, den Fehler in `showNext` aus dem aktuellen Zustand bzw. einem Feld in `Run` zu lesen statt aus dem beim Tippen gelesenen Wert. Kein Entscheidungsbedarf für den Merge.
- K13: Nach einem Fehler versucht Stufe 1 weiterhin bei jeder Aufgabe automatisch vorzulesen (`speakAutomatically` in Z. 376 prüft `speechError` nicht). Das ist laut CHANGELOG gewollt („Vorlesen per Knopf lässt sich weiter versuchen“) und harmlos, nur als Information.
- K2: AC #4 wurde mit einer vorübergehenden, nicht committeten schwedischen Netzwerk-Stimme geprüft, weil Google TTS für es-ES auf die Offline-Stimme zurückfällt; der Emulator zeigte dabei den allgemeinen Hinweis (Fehlercode -4 = FAILED). Die Texte für NEEDS_NETWORK und NOT_INSTALLED_YET sind nur über Unit-Tests der Abbildung abgedeckt. In den Notizen begründet, AC nennt die Prüfung als Beispiel; reine Information.

Belege: `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL. Android-TTS-Typen nur in core.audio (SystemSpeechOutput.kt), UI-Texte in strings.xml, Tests in SpeechErrorTest.kt und vier neuen Fällen in TrainingViewModelTest.kt. Kein PR vorhanden (`gh pr list --head sg-38-synthesefehler` leer). git status sauber.

REVIEW-ERGEBNIS: BESTANDEN

Nach dem Review: K13-Hinweis 1 behoben. Der Fehler beim Sprechen liegt jetzt in `Run.speechError` und wird von showNext von dort gelesen, nicht mehr aus der beim Tippen gelesenen Frage. Ein Fehler, der ankommt, während die nächste Aufgabe gebaut wird, geht so nicht mehr verloren. onForeground setzt ihn zurück. Build, Unit-Tests, spotlessCheck und lint erneut grün. Hinweis 2 (Stufe 1 versucht weiter automatisch vorzulesen) bleibt bewusst so.

### Review SG-38 (Projektmanager, 2026-12-17)

Geprüft: Branch sg-38-synthesefehler, Stand a3a9ccb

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

Blockierend:
- keine

Hinweise:
- K13: Der Hinweis aus dem Review zu 24017c4 ist behoben. `showSpeechError` schreibt den Fehler zuerst nach `Run.speechError` (TrainingViewModel.kt Z. 426-427), `showNext` liest ihn erst beim Bauen der Aufgabe (Z. 366) und beim Setzen des Zustands (Z. 379). Zwischen beiden Stellen liegt kein Suspend-Punkt (`ExerciseBuilder.build` ist nicht `suspend`, ExerciseBuilder.kt Z. 133), Aufgabe und Hinweis sind also konsistent. `onForeground` setzt `Run.speechError` und den angezeigten Fehler zurück (Z. 276-277), `knownAlready` und `next` übergeben keinen Fehler mehr. Für den behobenen Zeitablauf gibt es keinen eigenen Test; die vier bestehenden Fälle in TrainingViewModelTest.kt (Z. 626-680) decken das Verhalten weiter ab. Reine Information.
- K13: Restfenster in `onForeground`: Ein Fehler, der während `speech.availability(...)` (Z. 275) ankommt, wird in Z. 276 gleich wieder vergessen. Praktisch kaum erreichbar, weil `onBackground` vorher `speech.stop()` aufruft und ein gestopptes Vorlesen mit onStop statt onError endet; das nächste automatische Vorlesen würde den Fehler erneut melden. Reine Information, kein Entscheidungsbedarf.
- K13: Stufe 1 versucht nach einem Fehler weiter automatisch vorzulesen (Z. 382). In den Notizen als bewusst begründet; reine Information.
- K2: AC #4 mit einer vorübergehenden, nicht committeten schwedischen Netzwerk-Stimme geprüft (Fehlercode -4 = FAILED); die Texte für NEEDS_NETWORK und NOT_INSTALLED_YET sind nur über die Unit-Tests der Abbildung abgedeckt. In den Notizen begründet, AC nennt die Prüfung als Beispiel; reine Information.

Belege: `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree auf a3a9ccb: BUILD SUCCESSFUL. Der Nachbesserungs-Commit a3a9ccb ändert nur TrainingViewModel.kt und die Task-Datei, Commit-Nachricht im Format `SG-38: <Titel>`. Android-TTS-Typen weiter nur in core.audio, UI-Texte in strings.xml. Task Done, AC und DoD abgehakt, Nachbesserung in den Notizen beschrieben. Kein PR vorhanden (`gh pr list --head sg-38-synthesefehler` leer). git status sauber.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Fehler, die die Sprachausgabe erst während der Synthese meldet (UtteranceProgressListener.onError), kommen jetzt über `SpeechOutput.errors` als `SpeechError` im Training an. Das Training zeigt einen Hinweis, zeigt nur gehörte Stufe-2-Aufgaben zum Lesen und baut bis zur nächsten Prüfung der Stimme (Rückkehr in den Vordergrund) keine reinen Höraufgaben mehr; Vorlesen per Knopf bleibt möglich. Abbildung der Fehlercodes und Verhalten im ViewModel sind mit Unit-Tests abgedeckt, im Emulator mit einer erzwungenen Netzwerk-Stimme im Flugmodus geprüft. CHANGELOG ergänzt.
<!-- SECTION:FINAL_SUMMARY:END -->
