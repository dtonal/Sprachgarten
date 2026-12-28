---
id: SG-117
title: Eigene Wörter auf Deutsch eingeben und per KI ins Spanische übersetzen
status: Done
assignee:
  - '@codex'
created_date: '2026-12-28T12:30:34Z'
updated_date: '2026-12-28T12:47:22Z'
labels: []
dependencies: []
type: enhancement
ordinal: 113000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Wer nur das deutsche Wort kennt, muss die spanische Übersetzung bisher vor dem manuellen Hinzufügen selbst nachschlagen. Die KI-Ergänzung soll deshalb auch mit einer deutschen Eingabe starten können.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Im Formular für eigene Wörter lässt sich die KI-Ergänzung allein mit dem deutschen Wort starten. Die Eingaberichtung ist erkennbar.
- [x] #2 Bei der Eingabe Haus schlägt die KI beispielsweise casa vor und ergänzt die üblichen Wortangaben. Nach dem Speichern steht casa auf der spanischen und Haus auf der deutschen Seite.
- [x] #3 Bei unterschiedlichen Bedeutungen wie Bank als Sitzmöbel oder Geldinstitut kann der Nutzer die Bedeutung auswählen. Auch im Schnellmodus wird keine ungeklärte Bedeutung automatisch gespeichert.
- [x] #4 Bei einer fehlgeschlagenen KI-Anfrage bleibt die Eingabe zur manuellen Ergänzung erhalten.
- [x] #5 Spanische Eingaben funktionieren weiterhin wie bisher. Tests mit Fake-Antworten decken beide Richtungen ab.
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
Bei leerer Grundform die deutsche Hauptbedeutung nach einmaliger Bestätigung pro Anfrage senden. Eigenes Antwortschema in Prompt v3 mit spanischer Grundform pro Lesart, Prüfung über WordSuggestionChecker. In WordAssist vor Übernahme die Lesart klären, manuelle Feldübernahme und Schnellmodus trennen. Fake, JVM-Tests, Emulator, Projektprüfungen, E20 und Änderungsverlauf.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Die bisherigen Freigaben beziehen sich auf spanische Grundformen. Daher eigene Vorschau pro deutscher Anfrage ohne Zusatzfelder. Prompt v3 mit separaten Einträgen je Lesart. Fehlerhafte Einträge verwerfen die Übersetzungsantwort, damit keine vermeintlich eindeutige Lesart übrig bleibt. Debug mit Testlexikon, assembleDebug, testDebugUnitTest, spotlessCheck, lint (0 Fehler, 21 Warnungen), Hook-Tests (5 und 7), 219 Lexikontests mit jsonschema und UTF-8 erfolgreich. Emulator mit fehlendem Key und QuickModeUiTest mit Fake für banco, agua, Bank und Haus bestanden. Nachweise unter captures/sg-117/03-deutsch.png bis 07-haus.png. Keine echte API verwendet.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die KI ergänzt eigene Wörter jetzt auch ausgehend von der deutschen Hauptbedeutung. Vor der Übernahme lassen sich verschiedene Bedeutungen auswählen. Die bisherige spanische Eingabe bleibt verfügbar. E20 und Änderungsverlauf ergänzt.
<!-- SECTION:FINAL_SUMMARY:END -->
