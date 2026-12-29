---
id: SG-151
title: >-
  Konzeptdokumente gezielt lesbar machen: Regel-Index je Dokument und
  Abschnittsverweise in Tasks
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-29T10:44:43Z'
updated_date: '2026-12-29T12:26:08Z'
labels: []
milestone: m-5
dependencies:
  - SG-148
priority: low
type: docs
ordinal: 154000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die Konzeptdokumente unter `backlog/docs/konzept/` umfassen rund 520 KB, das sind etwa 150k Tokens. Die größten sind doc-11 (71 KB), doc-3 (62 KB), doc-16 (53 KB), doc-12 (49 KB) und doc-13 (48 KB). Tasks und Reviewer verweisen meist auf ganze Dokumente, und gelesen wird, „soweit der Task sie berührt“. In der Praxis lesen Agenten deshalb große Teile oder ganze Dokumente, um eine einzelne Regel wie doc-4 R5.1 zu finden. doc-16 (arc42) wiederholt außerdem vermutlich Begründungen aus doc-3. Steht oben in jedem großen Dokument ein knapper Index der Regel-IDs, und nennen Tasks gezielt Abschnitte, kann ein Agent den Abschnitt direkt ansteuern.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Jedes Konzeptdokument über 20 KB beginnt mit einem Index: je Regel- oder Entscheidungs-ID eine Zeile mit Kurzinhalt
- [ ] #2 Die Index-Einträge stimmen mit den Überschriften im Dokument überein; ein Test oder Prüfskript stellt das sicher und läuft in der CI
- [ ] #3 Überschneidungen zwischen doc-16 und doc-3 sind geprüft; doppelte Begründungen sind durch Verweise ersetzt, ohne Inhalt zu verlieren
- [ ] #4 Die Anleitung zur Task-Erstellung im Projekt (CLAUDE.md oder Skill) verlangt Verweise auf Abschnitte (z. B. „doc-12 I4.1“) statt auf ganze Dokumente
- [ ] #5 Die offenen Tasks im Meilenstein m-4 verweisen auf konkrete Abschnitte statt auf ganze Dokumente
- [ ] #6 Kein Regeltext ändert seine Bedeutung; die Änderungen sind rein strukturell, und das ist im Review nachvollziehbar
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
1. Index-Format festlegen: direkt nach Titel und Statuszeile ein Block zwischen `<!-- INDEX:BEGIN -->` und `<!-- INDEX:END -->`, je Überschrift (`##`, `###` eingerückt) eine Zeile `- **ID** Titel — Kurzinhalt`; Überschriften ohne ID ohne Fettdruck.
2. Prüfskript `tools/docs/check_index.py` mit Unit-Tests: findet alle Konzeptdokumente über 20 KB, verlangt den Index und prüft, dass Einträge, Ebenen und Reihenfolge genau den Überschriften entsprechen. CI-Schritt in `.github/workflows/ci.yml`, Befehl in `CLAUDE.md`.
3. Index für doc-3, doc-4, doc-7, doc-8, doc-11, doc-12, doc-13, doc-15, doc-16 schreiben; Kurzinhalt aus dem Abschnitt, ohne Regeltext zu ändern.
4. doc-16 gegen doc-3 prüfen; doppelte Begründungen in doc-16 durch Verweise auf die E-Nummern ersetzen, Ist-Stand-Aussagen bleiben.
5. `CLAUDE.md` (Konventionen): Verweise in Tasks und Reviews auf Abschnitte statt ganze Dokumente, Index oben nutzen.
6. Offene m-4-Tasks (SG-126 bis SG-145): je Task eine Zeile „Abschnitte:“ mit den konkreten Abschnitten zu den verlinkten Dokumenten.
7. Prüfung: Prüfskript und seine Tests, Gradle-Prüfungen der DoD; kein UI, Emulator entfällt.
<!-- SECTION:PLAN:END -->
