---
id: SG-24
title: Sprachausgabe mit System-TTS bereitstellen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T18:37:32Z'
updated_date: '2026-12-05T16:58:48Z'
labels:
  - app
  - audio
milestone: m-1
dependencies:
  - SG-17
  - SG-19
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: high
type: feature
ordinal: 25000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Wörter und Beispielsätze werden vorgelesen (doc-2 #7). Stufe 2 der Übungsleiter (Hörverstehen) funktioniert nur mit Audio. Im MVP kommt die eingebaute Android-Sprachausgabe zum Einsatz, offline und ohne Kosten (doc-3 E13). Später soll Cloud-TTS sie ersetzen. Deshalb steckt die Sprachausgabe hinter einer Schnittstelle in `core.audio`, und der Rest der App kennt keinen Anbieter (E16, CLAUDE.md).

Die App funktioniert im MVP vollständig offline und hat keine Internet-Berechtigung (E18). Welche Stimmen auf den Zielgeräten taugen, klärt SG-17. Welche Sprache und Variante gesprochen wird (`es-ES`, `sv-SE`), liefert das Sprachmodul (SG-19).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Die Sprachausgabe ist über eine Schnittstelle in core.audio nutzbar, die System-TTS ist eine Implementierung davon
- [x] #2 Die Stimme richtet sich nach dem Sprachmodul (es-ES bzw. sv-SE)
- [x] #3 Die Ausgabe funktioniert ohne Netzverbindung; das Manifest enthält keine Internet-Berechtigung
- [x] #4 Fehlt die Stimme auf dem Gerät, zeigt die App einen verständlichen Hinweis statt abzustürzen, und das Training ohne Audio bleibt möglich
- [x] #5 Außerhalb von core.audio und di greift kein Code auf die Android-TTS zu
- [x] #6 Im Emulator geprüft: Wort und Satz werden auf Spanisch vorgelesen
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
1. `core.audio`: Schnittstelle `SpeechOutput` (Verfügbarkeit einer Locale prüfen, Text in einer Locale sprechen, stoppen) und Ergebnistyp `SpeechAvailability` (verfügbar, Sprachdaten fehlen, Sprache nicht unterstützt, keine Engine). Kein Anbieter in der Schnittstelle.
2. `core.audio`: Implementierung `SystemSpeechOutput` mit `android.speech.tts.TextToSpeech` (Initialisierung asynchron abwarten, `isLanguageAvailable` auswerten, Fehler abfangen statt abzustürzen). Abbildung der TTS-Rückgabecodes als reine Funktion, mit JVM-Unit-Tests.
3. `di`: Hilt-Modul bindet `SpeechOutput` an die System-TTS. Locale kommt aus `LanguageModule.locale` (es-ES/sv-SE).
4. `ArchitectureTest`: neue Regel, dass `android.speech.tts` nur in `core.audio` und `di` importiert wird.
5. Minimale UI, damit AK #6 prüfbar ist und SG-26 darauf aufsetzt: wiederverwendbarer Vorlese-Knopf und Hinweis bei fehlender Stimme in `core.ui`, ViewModel mit `StateFlow`; Startbildschirm zeigt ein Beispielwort und einen Beispielsatz aus dem Lexikon zum Vorlesen. Texte nur über `strings.xml`.
6. Manifest ohne Internet-Berechtigung prüfen (zusammengeführtes Manifest), Emulator-Prüfung mit es-ES-Stimme und ohne Netz, Fall „Stimme fehlt“ prüfen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-03 (aus SG-10.4, doc-2 Abschnitt 7): Das MVP enthält nur Spanisch, Schwedisch folgt nach dem MVP mit SG-33. Task darauf angepasst. AC #2 bleibt: Die Stimme richtet sich weiter nach dem Sprachmodul, geprüft wird im MVP nur Spanisch.

## Umsetzung (2026-12-05)

- `core.audio.SpeechOutput`: anbieterneutrale Schnittstelle (`availability`, `speak`, `stop`), Ergebnis `SpeechAvailability` (verfügbar, andere Variante, Sprachdaten fehlen, nicht unterstützt, nicht verfügbar). Wirft nie, damit eine kaputte Engine das Training nicht beendet.
- `core.audio.SystemSpeechOutput`: Implementierung mit der Android-TTS, gebunden in `di.AudioModule`. Die Locale kommt aus `LanguageModule.locale` (AK #2).
- Befund im Emulator: Die Google-TTS meldet `es-ES` über `isLanguageAvailable` als verfügbar, obwohl nur eine Netzwerk-Stimme da ist. Offline schlägt die Synthese dann still fehl (Fehler -4), ohne Hinweis. Deshalb wählt die App die Stimme selbst (`chooseVoice`, reine Funktion mit Unit-Tests): Es zählen nur Stimmen ohne Netzbedarf und ohne `notInstalled`, zuerst die exakte Variante, sonst eine andere Variante der Sprache mit Hinweis. Pseudo-Stimmen für `setLanguage` (`legacySetLanguageVoice`, z. B. `es-ES-language`) zählen nicht, weil sie auf eine Netzwerk-Stimme zeigen können. Nur Engines ohne Stimmenliste fallen auf `isLanguageAvailable` zurück.
- `ArchitectureTest`: neue Regel, `android.speech.tts` nur in `core.audio` und `di` (AK #5).
- UI: Bis zum Sitzungsstart (SG-27) zeigt der Startbildschirm ein Beispielwort und einen Beispielsatz aus dem Lexikon mit „Wort vorlesen“ und „Satz vorlesen“ (`core.ui.start`, ViewModel mit `StateFlow`). Der Hinweis bei fehlender Stimme ist ein eigenes Composable `core.ui.speech.SpeechHint`, das SG-26 in den Trainingsbildschirmen wiederverwenden kann. Ohne nutzbare Stimme sind die Vorlese-Knöpfe deaktiviert, der Rest bleibt bedienbar.
- Keine neue Abhängigkeit: ViewModel über `by viewModels()` in der Activity statt `hiltViewModel()`.

## Prüfung im Emulator (Pixel_8_API_35, Google-TTS)

- Manifest: Das zusammengeführte Manifest enthält keine `INTERNET`-Berechtigung (AK #3).
- Flugmodus, WLAN und mobile Daten aus, es-ES-Stimme nicht installiert: Hinweis „Die Stimme für … ist nicht installiert …“, Knöpfe deaktiviert, kein Absturz (AK #4).
- es-ES-Stimmpaket in der Google-TTS installiert, danach wieder offline: kein Hinweis, „Wort vorlesen“ und „Satz vorlesen“ synthetisieren mit `es-es-x-eee-local` (eingebettet), je ein Audio-Player der TTS-Engine mit `CONTENT_TYPE_SPEECH`, keine Fehler im Log (AK #6). Gehört wurde die Ausgabe nicht, sie ist über Log und Audio-Dump belegt; die Stimme selbst hat SG-17 auf dem Gerät von Person A angehört.

## Offen für Folge-Tasks

- Wird die Stimme installiert, während die App läuft, verschwindet der Hinweis erst beim nächsten Start, weil die Knöpfe ohne Stimme deaktiviert sind. Für die Trainingsbildschirme in SG-26 sinnvoll: Verfügbarkeit beim Zurückkehren in die App erneut prüfen.
- Fehler, die die Engine erst während der Synthese meldet (asynchron), werden nicht ausgewertet; durch die Wahl einer installierten Offline-Stimme tritt der bekannte Fall nicht mehr auf.

## DoD

- #1 bis #4: `assembleDebug`, `testDebugUnitTest`, `spotlessCheck` und `lint` grün (Lint nur mit den bekannten Warnungen aus `main`), UI im Emulator geprüft, Screenshots außerhalb des Repos.

### Review SG-24 (Projektmanager, 2026-12-05)

Geprüft: Branch sg-24-system-tts, Stand c76580e

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |

Blockierend:
- keine

Hinweise:
- K2: AK #6 („Wort und Satz werden auf Spanisch vorgelesen“) ist nur indirekt belegt. Die Ausgabe wurde im Emulator nicht angehört, sondern über Log (Synthese mit `es-es-x-eee-local`, keine Fehler) und Audio-Dump (je ein Player mit `CONTENT_TYPE_SPEECH`) nachgewiesen; die Abweichung ist begründet (Task-Notizen, Abschnitt „Prüfung im Emulator“). Der Entwickler entscheidet, ob das als gleichwertig gilt oder ob er die Ausgabe vor dem Merge selbst anhört.
- K10: Die Notizen nennen unter „Offen für Folge-Tasks“ zwei offene Punkte (Verfügbarkeit nach Installation der Stimme zur Laufzeit erneut prüfen; asynchrone Synthesefehler werden nicht ausgewertet), ohne dass ein Folge-Task existiert oder SG-26 sie aufnimmt (`backlog/tasks/sg-26 - …md` erwähnt SG-24 nur als Quelle der Sprachausgabe). Vorschlag: auf `main` als Folge-Task anlegen oder in SG-26 ergänzen.

Belege und Einzelbefunde:
- K1: Branch `sg-24-system-tts`, ein Commit `c76580e SG-24: Sprachausgabe mit System-TTS bereitstellen`.
- K2: AK #1 `core/audio/SpeechOutput.kt` (Schnittstelle), `SystemSpeechOutput.kt` (Implementierung), `di/AudioModule.kt` (Bindung). AK #2 Locale aus `LanguageModule.locale` in `StartViewModel`. AK #3 Manifest im Diff unverändert, Notiz zum zusammengeführten Manifest, Stimmenwahl nur offline (`VoiceSelection.kt`). AK #4 `SpeechHint` mit Texten aus `strings.xml`, Knöpfe deaktiviert, `withEngine` fängt RuntimeException; Emulator-Notiz offline ohne Stimme. AK #5 neue Regel in `ArchitectureTest` (`android.speech.tts` nur in `core.audio` und `di`).
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL (Aufgaben aus dem Build-Cache bzw. up-to-date). Keine Änderungen unter `.claude/hooks/` oder `tools/lexicon/`.
- K5: `core.audio` und `core.ui.start` gehören nicht zu den Fachlogik-Paketen, sind aber getestet: `VoiceSelectionTest`, `SpeechAvailabilityTest`, `StartViewModelTest`.
- K6: `core` importiert nur `lang.api` (Grep); der Import von `lang.es.SpanishLanguageModule` in `StartViewModelTest` liegt im Testcode, wie bereits in `core.learner`-Tests üblich. UI-Texte nur in `strings.xml`, keine neuen Abhängigkeiten, kein Build-File geändert.
- K7: Entspricht doc-3 E13 (System-TTS hinter `core.audio`), E14 (`es-ES`, andere Variante nur mit Hinweis), E16 (kein Anbieter außerhalb `core.audio`/`di`), E18 (offline, keine Internet-Berechtigung).
- K8: Startbildschirm mit Beispielwort/-satz steht im Implementation Plan (Schritt 5) und dient AK #6.
- K9: Status Done, Assignee, Plan, Notizen mit Abweichungen (Stimmenwahl wegen Netzwerk-Stimme, `by viewModels()` statt `hiltViewModel()`), Final Summary; Task-Datei im Diff. Arbeitsverzeichnis sauber.
- K11: Diff und Commit-Nachricht ohne Namen, Pfade mit Benutzernamen, Secrets oder Fremddaten.
- K12: Noch kein PR (`gh pr list --head sg-24-system-tts` leer). Zum Label `low-risk`: Die Pfade wären zulässig (nur `app/src/main/` ohne Manifest, `app/src/test/`, `backlog/tasks/`), Tests vorhanden, kein Test gelockert. Die Hinweise unter K2 und K10 verlangen aber eine Entscheidung des Entwicklers; nach doc-5 K12 bekommt der PR deshalb kein Label `low-risk`.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Sprachausgabe hinter der Schnittstelle `core.audio.SpeechOutput`, im MVP mit der Android-System-TTS (`SystemSpeechOutput`, gebunden in `di`). Die Stimme folgt der Locale des Sprachmoduls; gesprochen wird nur mit installierten Offline-Stimmen, weil die Google-TTS sonst eine Netzwerk-Stimme meldet, die offline still scheitert. Fehlt die Stimme, zeigt die App einen Hinweis und deaktiviert nur die Vorlese-Knöpfe. Startbildschirm mit Beispielwort und -satz zum Vorlesen bis SG-27, Hinweis-Composable für SG-26. Architekturtest sichert, dass nur `core.audio` und `di` die Android-TTS nutzen. Unit-Tests für Stimmenwahl, Abbildung der TTS-Ergebnisse und das ViewModel; im Emulator offline mit und ohne es-ES-Stimme geprüft.
<!-- SECTION:FINAL_SUMMARY:END -->
