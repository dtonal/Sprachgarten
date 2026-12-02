---
id: SG-15
title: Branch-Schutz für main einrichten
status: To Do
assignee: []
created_date: '2026-12-02T09:47:12Z'
updated_date: '2026-12-02T18:16:57Z'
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

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-02 (aus SG-12): Die CLAUDE.md erlaubt Backlog-Pflege ohne Umsetzung (Tasks anlegen, planen) als direkten Commit auf `main` im Hauptordner, damit Task-IDs nicht in parallelen Branches doppelt vergeben werden. Das kollidiert mit AC #1 (keine direkten Pushes). Vor der Umsetzung entscheiden: (a) der Repo-Besitzer steht im Ruleset auf der Bypass-Liste, oder (b) auch Backlog-Pflege läuft über kleine PRs. Ergebnis in der CLAUDE.md (Abschnitt „Arbeitsablauf pro Task“) nachziehen.
<!-- SECTION:NOTES:END -->
