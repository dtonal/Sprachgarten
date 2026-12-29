---
id: SG-6
title: CLAUDE.md für Claude Code anlegen
status: Done
assignee: []
created_date: '2026-12-01T18:43:08Z'
updated_date: '2026-12-02T09:53:04Z'
labels:
  - setup
  - claude
milestone: m-0
dependencies:
  - SG-5
priority: high
type: docs
ordinal: 6000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Mit /init in Claude Code einen ersten Entwurf erzeugen und ergänzen: Tech-Stack, Architekturregeln, Build-/Test-/Lint-Befehle, Konventionen sowie den Hinweis, Tasks über den Backlog-MCP abzuarbeiten (backlog://workflow/overview lesen).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 CLAUDE.md liegt im Repo-Root
- [x] #2 Build-, Test- und Lint-Befehle sind eingetragen
- [x] #3 Architekturregeln und Konventionen sind beschrieben
- [x] #4 Hinweis auf den Backlog-Workflow ist enthalten
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Entscheidungen (Entwickler, 2026-12-02): CLAUDE.md auf Deutsch; Code (Bezeichner, Kommentare) englisch; Branch pro Task, Commit-Format „SG-x: …“; Lint vorerst ./gradlew lint, SG-7 ergänzt Formatter; persönliche Arbeitsweise (keine Lernaufgaben, Output-Style default) nicht in die geteilte CLAUDE.md, sondern in CLAUDE.local.md bzw. .claude/settings.local.json. Sonst Best Practices übernehmen.

1. Branch sg-6-claude-md anlegen.
2. CLAUDE.md schreiben statt /init: kurz, nur Nicht-Ableitbares. Abschnitte: Projekt, Befehle, Architekturregeln (aus doc-3 E2, E3, E5, E7, E16, E18, Verweis auf doc-3), Konventionen, Git-Ablauf, Datenschutzregel (für SG-4.1 AC #6), Stolperfallen (AGP 9, KSP). Backlog-Block zwischen den Markern unverändert lassen.
3. CLAUDE.local.md mit persönlichen Vorgaben anlegen; CLAUDE.local.md und .claude/settings.local.json in .gitignore.
4. Prüfen: git add -n zeigt keine lokalen Dateien; Build-Befehle aus der CLAUDE.md ausführen.
5. Commit auf dem Branch, Merge nach main nach Rücksprache.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-02: CLAUDE.md direkt geschrieben statt per /init (Kontext aus SG-2/SG-5 lag vor, /init hätte vor allem Ableitbares erzeugt). Backlog-Block zwischen den Markern unverändert. Inhalt: Befehle inkl. Emulator-Prüfung, Architekturregeln aus doc-3, Konventionen, Git (Branch-Schema und Commit-Format, PR-Ablauf folgt mit SG-12), Datenschutzregel für SG-4.1 AC #6, Stolperfallen (AGP 9, KSP). Abgeleitete Regel ohne wörtliche Vorlage in doc-3: Fachlogik in core.model/learner/srs/session ohne Android-Abhängigkeiten (aus E2 „UI-frei und unit-testbar“). Persönliche Vorgabe (keine Lernaufgaben) in CLAUDE.local.md; CLAUDE.local.md und .claude/settings.local.json in .gitignore. Prüfung: ./gradlew testDebugUnitTest lint grün; git add -n nimmt CLAUDE.local.md nicht auf.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
CLAUDE.md im Repo-Root ergänzt (deutsch, kurz gehalten, nur Nicht-Ableitbares):
- Befehle: assembleDebug, testDebugUnitTest, lint sowie Installation, Start und Screenshot im Emulator; UI-Änderungen gelten erst nach Emulator-Lauf als fertig.
- Architekturregeln aus doc-3: MVVM/StateFlow, Hilt, Package-Struktur und Abhängigkeitsregel, zwei Room-DBs über stabile IDs, offline, Kapselung in core.audio/core.ai.
- Konventionen: Code englisch, UI-Texte über strings.xml, Versionen im Version Catalog.
- Git: Branch pro Task (sg-<nr>-<kurztitel>), Commits „SG-<nr>: …“; der PR-Ablauf folgt mit SG-12.
- Datenschutzregel (erfüllt die Vorbedingung für SG-4.1 AC #6).
- Stolperfallen: AGP 9 mit eingebautem Kotlin, KSP statt kapt.
Der Backlog-Block bleibt unverändert. Persönliche Vorgaben stehen in CLAUDE.local.md (per .gitignore ausgeschlossen).

Verifikation: testDebugUnitTest und lint grün.
Folgepunkte: SG-7 ergänzt den Formatter-Befehl, SG-12 den PR-Ablauf. Der Template-Code in ui/theme liegt noch nicht unter core/ui.
<!-- SECTION:FINAL_SUMMARY:END -->
