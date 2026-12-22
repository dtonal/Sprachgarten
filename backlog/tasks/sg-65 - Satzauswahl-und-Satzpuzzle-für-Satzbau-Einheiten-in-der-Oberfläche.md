---
id: SG-65
title: Satzauswahl und Satzpuzzle für Satzbau-Einheiten in der Oberfläche
status: Done
assignee:
  - '@codex'
created_date: '2026-12-18T07:04:43Z'
updated_date: '2026-12-22T06:02:19Z'
labels:
  - lernlogik
  - ui
milestone: m-2
dependencies:
  - SG-64
documentation:
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
priority: medium
type: feature
ordinal: 46400
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Oberfläche nach doc-11 G9.1 für die Leiter Satzbau: richtigen Satz aus drei Varianten wählen, Satzpuzzle mit Wortkacheln, Satzpuzzle mit falschen Kacheln. Zerlegung in Kacheln über das Sprachmodul, Bewertung nach doc-11 G14.3 (erlaubte weitere Reihenfolgen, WORD_ORDER, DISTRACTOR_TILE).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Satzauswahl und beide Puzzle-Stufen funktionieren nach doc-11 G9.1 und G14.3; die Zerlegung in Kacheln ist im Sprachmodul umgesetzt und getestet
- [x] #2 Im Emulator mit dem echten Lexikon geprüft, Screenshots als Nachweis; CHANGELOG ergänzt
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
1. Sprachmodul um Kachelzerlegung ergänzen und mit JVM-Tests absichern. 2. Satzwahl und beide Puzzle-Stufen in Aufgabenaufbau, TrainingViewModel, Bewertung und Compose einbinden. 3. Grenzfälle testen, echtes Lexikon im Emulator prüfen, Screenshots sichern, CHANGELOG ergänzen und Projektprüfungen durchführen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Die lokale Lexikon-DB enthielt keine Einheiten. Für die Emulatorprüfung wurde aus den freigegebenen privaten Quelldaten eine separate Kopie mit 299 Einträgen, 50 Einheiten und 914 Sätzen gebaut. Alternative Reihenfolgen werden auf die angebotenen Kacheln abgebildet, auch wenn Satzzeichen und Großschreibung beim Umstellen wandern. Gleiche Wörter bleiben einzeln antippbar. Die 497 JVM-Tests, 201 Lexikon-Tests und beide Hook-Suiten sind grün. Lint beanstandete beim ersten Lauf den Laufwerksbuchstaben der lokalen SDK-Konfiguration, die Schreibweise wurde korrigiert.

Auf Pixel_8_API_35 mit separater Debug-Paketkennung und frischem Lernstand die Einführung zum Aussagesatz und den gesamten Check durchgespielt. Satzauswahl, Puzzle aus einem Beispielsatz und Puzzle mit überzähliger Kachel wurden jeweils als richtig bewertet, abschließend Check bestanden. Acht lokale Screenshots in captures/sg-65. Spanische Stimme auf dem Emulator nicht installiert. Build, JVM-Tests, Spotless und Lint erfolgreich (build/verified.log, 0 Fehler und 12 Warnungen). Keine privaten Daten im Diff.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die Satzbau-Leiter ist für Einführung, Check und Training verfügbar. Die App zeigt drei Satzvarianten oder gemischte Wortkacheln mit und ohne Ablenker. Der Formabgleich für Wortkacheln berücksichtigt erlaubte Reihenfolgen, die Bewertung unterscheidet Wortstellung und falsche Kacheln. CHANGELOG ergänzt.
<!-- SECTION:FINAL_SUMMARY:END -->
