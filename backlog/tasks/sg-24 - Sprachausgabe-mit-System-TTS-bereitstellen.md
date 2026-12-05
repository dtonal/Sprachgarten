---
id: SG-24
title: Sprachausgabe mit System-TTS bereitstellen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-02T18:37:32Z'
updated_date: '2026-12-05T16:44:01Z'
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
- [ ] #1 Die Sprachausgabe ist über eine Schnittstelle in core.audio nutzbar, die System-TTS ist eine Implementierung davon
- [ ] #2 Die Stimme richtet sich nach dem Sprachmodul (es-ES bzw. sv-SE)
- [ ] #3 Die Ausgabe funktioniert ohne Netzverbindung; das Manifest enthält keine Internet-Berechtigung
- [ ] #4 Fehlt die Stimme auf dem Gerät, zeigt die App einen verständlichen Hinweis statt abzustürzen, und das Training ohne Audio bleibt möglich
- [ ] #5 Außerhalb von core.audio und di greift kein Code auf die Android-TTS zu
- [ ] #6 Im Emulator geprüft: Wort und Satz werden auf Spanisch vorgelesen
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
<!-- SECTION:NOTES:END -->
