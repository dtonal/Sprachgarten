---
id: SG-125
title: Architekturdokumentation nach arc42
status: Done
assignee:
  - '@claude'
created_date: '2026-12-29T09:14:10Z'
updated_date: '2026-12-29T09:23:47Z'
labels: []
dependencies: []
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
priority: medium
type: docs
ordinal: 127000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die Architektur ist über viele Dokumente verteilt: doc-3 sammelt die Entscheidungen E1–E21 chronologisch, die Fachregeln stehen in doc-4, doc-8, doc-11 bis doc-15, Betrieb und Ablauf in CLAUDE.md und doc-10. Wer das System als Ganzes verstehen will (Kontext, Bausteine, Laufzeit, Verteilung, Qualitätsziele, Risiken), muss das selbst zusammensetzen. Eine Architekturdokumentation nach dem arc42-Template bündelt den Ist-Stand an einer Stelle und verweist für Details und Begründungen auf die vorhandenen Dokumente, statt sie zu wiederholen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Ein neues Backlog-Dokument enthält alle zwölf arc42-Abschnitte, jeder mit Inhalt oder begründetem Verweis
- [x] #2 Kontext, Bausteinsicht (mindestens Ebene 1 und 2), Laufzeitszenarien und Verteilungssicht beschreiben den Ist-Stand des Codes auf main
- [x] #3 Architekturentscheidungen verweisen auf doc-3 (E1–E21) statt sie zu wiederholen
- [x] #4 Qualitätsziele und Qualitätsszenarien sind konkret und prüfbar formuliert
- [x] #5 Risiken und technische Schulden nennen beim Analysieren gefundene Punkte mit Fundstelle
- [x] #6 README.md verweist auf das neue Dokument
- [x] #7 Keine privaten Informationen im Dokument (öffentliches Repo)
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Ist-Stand analysieren: doc-2, doc-3, Regel-Dokumente, Code-Struktur, Build, CI, Tests.
2. Neues Dokument doc-16 unter backlog/docs/konzept/ mit den zwölf arc42-Abschnitten anlegen, Diagramme als Mermaid.
3. Entscheidungen und Fachregeln nur verweisen (doc-3, doc-4, doc-8, doc-11 bis doc-15).
4. Risiken und technische Schulden aus der Analyse mit Fundstellen.
5. README.md um den Verweis ergänzen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- Analyse von doc-2, doc-3, den Regel-Dokumenten (doc-4, doc-8, doc-11 bis doc-15), doc-5, doc-10, CLAUDE.md, Build-Skript, Manifest, Backup-Regeln, CI und Package-Struktur des Codes auf main (Stand 60500b4).
- Neues Dokument doc-16 mit allen zwölf arc42-Abschnitten, Diagramme als Mermaid. Entscheidungen nur als Übersichtstabelle mit Verweis auf doc-3, Fachregeln nur verwiesen.
- Klassen- und Dateinamen, Zähler (19 ViewModels in MainActivity, Zeilenzahlen, Testdateien) und Importe der Fachlogik gegen den Code geprüft.
- Risiken R-1 bis R-8 und technische Schulden TS-1 bis TS-7 mit Fundstellen. Folge-Tasks dazu sind nicht angelegt; die Vorschläge dort sind Entscheidungsbedarf für den Entwickler.
- README.md verweist auf doc-16.

DoD:
- #1 bis #3 entfallen: Der Task ändert nur Markdown (doc-16, README.md, Task-Datei), keinen Code und keine Build-Dateien. Die CI prüft Build, Tests, Spotless und Lint trotzdem.
- #4 entfällt: keine UI-Änderung.
- #6: Diff auf Namen, E-Mail-Adressen und Pfade mit Benutzernamen geprüft; nur das freigegebene Handle im Package-Namen (doc-3 E19).
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Neue Architekturdokumentation doc-16 nach arc42 (alle zwölf Abschnitte) beschreibt den Ist-Stand: Ziele und Stakeholder, Randbedingungen, fachlicher, technischer und Entwicklungskontext, Lösungsstrategie, Bausteinsicht auf drei Ebenen (Repo, Packages, core.data und core.ai), sechs Laufzeitszenarien, Verteilung auf Gerät, Build-Varianten und Entwicklungsumgebung, querschnittliche Konzepte, Entscheidungsübersicht mit Verweis auf doc-3, Qualitätsbaum mit 14 prüfbaren Szenarien, Risiken und technische Schulden mit Fundstellen sowie ein Glossar. README.md verweist darauf. Keine Code-Änderung.
<!-- SECTION:FINAL_SUMMARY:END -->
