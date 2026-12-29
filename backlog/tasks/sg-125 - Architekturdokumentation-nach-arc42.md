---
id: SG-125
title: Architekturdokumentation nach arc42
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-29T09:14:10Z'
updated_date: '2026-12-29T09:16:45Z'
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
- [ ] #1 Ein neues Backlog-Dokument enthält alle zwölf arc42-Abschnitte, jeder mit Inhalt oder begründetem Verweis
- [ ] #2 Kontext, Bausteinsicht (mindestens Ebene 1 und 2), Laufzeitszenarien und Verteilungssicht beschreiben den Ist-Stand des Codes auf main
- [ ] #3 Architekturentscheidungen verweisen auf doc-3 (E1–E21) statt sie zu wiederholen
- [ ] #4 Qualitätsziele und Qualitätsszenarien sind konkret und prüfbar formuliert
- [ ] #5 Risiken und technische Schulden nennen beim Analysieren gefundene Punkte mit Fundstelle
- [ ] #6 README.md verweist auf das neue Dokument
- [ ] #7 Keine privaten Informationen im Dokument (öffentliches Repo)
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
1. Ist-Stand analysieren: doc-2, doc-3, Regel-Dokumente, Code-Struktur, Build, CI, Tests.
2. Neues Dokument doc-16 unter backlog/docs/konzept/ mit den zwölf arc42-Abschnitten anlegen, Diagramme als Mermaid.
3. Entscheidungen und Fachregeln nur verweisen (doc-3, doc-4, doc-8, doc-11 bis doc-15).
4. Risiken und technische Schulden aus der Analyse mit Fundstellen.
5. README.md um den Verweis ergänzen.
<!-- SECTION:PLAN:END -->
