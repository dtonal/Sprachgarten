---
id: SG-15
title: Branch-Schutz für main einrichten
status: To Do
assignee: []
created_date: '2026-12-02T09:47:12Z'
updated_date: '2026-12-02T17:30:21Z'
labels:
  - setup
  - workflow
milestone: m-0
dependencies:
  - SG-9
  - SG-14
priority: medium
type: chore
ordinal: 9600
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Branch-Schutzregel bzw. Ruleset für main anlegen: keine direkten Pushes, Merge nur per PR, erforderliche Prüfungen sind CI (SG-9) und Claude-Review (SG-14). Verfügbarkeit geklärt in SG-4: Das Repo ist öffentlich (doc-3 E19), dadurch sind Branch-Schutz und Rulesets im GitHub-Free-Plan nutzbar.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Direkte Pushes auf main sind blockiert
- [ ] #2 CI- und Claude-Review-Job sind als erforderliche Prüfungen eingetragen
- [ ] #3 Ein PR mit rotem Check kann nicht gemergt werden
<!-- AC:END -->
