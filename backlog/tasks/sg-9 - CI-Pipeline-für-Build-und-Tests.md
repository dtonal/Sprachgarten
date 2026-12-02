---
id: SG-9
title: CI-Pipeline für Build und Tests
status: To Do
assignee: []
created_date: '2026-12-01T18:43:11Z'
updated_date: '2026-12-02T09:46:54Z'
labels:
  - setup
milestone: m-0
dependencies:
  - SG-4
  - SG-7
priority: medium
type: chore
ordinal: 9000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Automatischer Build, Testlauf und Lint bei jedem Pull Request und Push auf main per GitHub Actions. Die Jobs dienen später als erforderliche Prüfungen im Branch-Schutz.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 GitHub-Actions-Workflow baut das Projekt bei jedem PR und Push auf main
- [ ] #2 Tests und Lint laufen in der Pipeline
- [ ] #3 Fehlschläge sind im PR sichtbar
<!-- AC:END -->
