---
id: SG-9
title: CI-Pipeline für Build und Tests
status: To Do
assignee: []
created_date: '2026-12-01T18:43:11Z'
labels:
  - setup
milestone: m-0
dependencies:
  - SG-4
  - SG-7
priority: low
type: chore
ordinal: 9000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Später: automatischer Build und Testlauf bei jedem Push (z. B. GitHub Actions oder Forgejo Actions, je nach gewähltem Remote).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Pipeline baut das Projekt bei jedem Push
- [ ] #2 Tests und Lint laufen in der Pipeline
- [ ] #3 Fehlschläge sind im Remote-Repo sichtbar
<!-- AC:END -->
