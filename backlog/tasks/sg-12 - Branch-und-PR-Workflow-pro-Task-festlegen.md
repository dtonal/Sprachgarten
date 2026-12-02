---
id: SG-12
title: Branch- und PR-Workflow pro Task festlegen
status: To Do
assignee: []
created_date: '2026-12-02T09:46:54Z'
labels:
  - setup
  - workflow
milestone: m-0
dependencies:
  - SG-4
  - SG-6
priority: high
type: docs
ordinal: 6500
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Arbeitsablauf für Claude Code definieren und in der CLAUDE.md festhalten: pro Task ein Branch (Schema sg-<nr>-<kurztitel>), Umsetzung inkl. aktualisierter Task-Datei committen, PR per gh pr create öffnen (Titel mit Task-ID, Beschreibung mit Verweis auf Task und Akzeptanzkriterien). Merge = Task Done.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Branch-Namensschema ist in der CLAUDE.md beschrieben
- [ ] #2 Ablauf Umsetzung → Commit → PR ist in der CLAUDE.md beschrieben
- [ ] #3 PR-Vorlage (.github/pull_request_template.md) mit Task-ID und Akzeptanzkriterien existiert
- [ ] #4 Ein erster Test-PR wurde nach dem Ablauf erstellt
<!-- AC:END -->
