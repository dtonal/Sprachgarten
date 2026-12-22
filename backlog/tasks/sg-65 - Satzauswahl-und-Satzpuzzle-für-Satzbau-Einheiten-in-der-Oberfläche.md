---
id: SG-65
title: Satzauswahl und Satzpuzzle für Satzbau-Einheiten in der Oberfläche
status: Done
assignee:
  - '@codex'
created_date: '2026-12-18T07:04:43Z'
updated_date: '2026-12-22T06:13:03Z'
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

### Review SG-65 (Projektmanager, 2026-12-22)

Geprüft: sg-65-satzbau, Stand 48ce50e

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | blockiert |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | entfällt |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | blockiert |

Blockierend:
- K7, K13: Die Satzbau-Auswahl auf Stufe 2 bevorzugt systematisch Beispielsätze gegenüber den eigenen Sätzen der Einheit. Bei leerem Antwortverlauf und einem vorherigen Satz der Stufe 1 ist `previous.entry` null. Jeder Beispielsatz erhält wegen seiner Eintragsreferenz einen Zusatzpunkt, jeder eigene Satz null Punkte. Bereits ein einziger geeigneter Beispielsatz verdrängt damit alle eigenen Sätze unabhängig von der Mischung. Das betrifft auch den ersten regulären Kontakt der Stufe 2 ohne Vorgänger. Doc-11 G9.4 verlangt nach Berücksichtigung der zuletzt falschen Antworten eine zufällige Auswahl, den Wort- und Personenwechsel nur für Form-Einheiten. Die Sortierung für Satzbau sollte ausschließlich die Fehlerhistorie berücksichtigen. Ein Regressionstest mit beiden Satzquellen sollte die Auswahl absichern (`UnitExercises.kt:84–109, 253–265`).

Hinweise:
- K2, K3: Acht Screenshots unter `captures/sg-65` belegen den vollständigen Check mit echtem Lexikon. `CHANGELOG.md` ist ergänzt.
- K4: `build/verified.log` belegt erfolgreiche Ausführung von `assembleDebug`, `testDebugUnitTest`, `spotlessCheck` und `lint`. 497 JVM-Tests erfolgreich, Lint ohne Fehler mit zwölf Warnungen.
- K12: Noch kein PR. `CHANGELOG.md` liegt außerhalb der für `low-risk` zugelassenen Pfade.

REVIEW-ERGEBNIS: BLOCKIERT

K7 und K13 nachgebessert. Die Auswahl der Satzbauübungen priorisiert nur zuletzt falsche Antworten und mischt bei Gleichstand beide Satzquellen zufällig. Regressionstest mit 32 festen Seeds. Erneut grün sind Build, 498 JVM-Tests, Spotless und Lint (build/review2.log). Die Änderung betrifft ausschließlich die Gewichtung vor der Anzeige.

### Review SG-65 (Projektmanager, 2026-12-22)

Geprüft: sg-65-satzbau, Stand 0957b88

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | entfällt |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok |

Blockierend:

keine

Hinweise:

- K2, K3: Satzauswahl und beide Puzzle-Stufen sind umgesetzt. Acht lokale Screenshots unter `captures/sg-65` belegen den vollständigen Check mit echtem Lexikon. `CHANGELOG.md` ist ergänzt.
- K4: `build/review2.log` belegt den erfolgreichen erneuten Lauf von `assembleDebug`, `testDebugUnitTest`, `spotlessCheck` und `lint`. 498 JVM-Tests erfolgreich, Lint ohne Fehler mit zwölf Warnungen.
- K5, K7, K13: Der vorherige Blocker ist behoben. `UnitExercises.kt:262` priorisiert bei Satzbau ausschließlich die Fehlerhistorie. Die vorherige Mischung bleibt bei Gleichstand erhalten. Der neue Regressionstest in `UnitExercisesTest.kt:53–73` prüft mit 32 festen Seeds, dass beide Satzquellen tatsächlich zum Zug kommen. Die Prüfung der alternativen Reihenfolgen, wiederholten Wörter und Fehlerkategorien bleibt abgedeckt.
- K11: Der vollständige Diff enthält keine privaten Daten, Secrets, Screenshots oder privaten Lexikondateien.
- K12: Noch kein PR. `CHANGELOG.md` liegt außerhalb der für `low-risk` zugelassenen Pfade.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die Satzbau-Leiter ist für Einführung, Check und Training verfügbar. Die App zeigt drei Satzvarianten oder gemischte Wortkacheln mit und ohne Ablenker. Der Formabgleich für Wortkacheln berücksichtigt erlaubte Reihenfolgen, die Bewertung unterscheidet Wortstellung und falsche Kacheln. CHANGELOG ergänzt.
<!-- SECTION:FINAL_SUMMARY:END -->
