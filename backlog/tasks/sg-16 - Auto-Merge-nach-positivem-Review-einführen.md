---
id: SG-16
title: Auto-Merge nach positivem Review einführen
status: To Do
assignee: []
created_date: '2026-12-02T09:47:19Z'
updated_date: '2026-12-02T18:30:42Z'
labels:
  - workflow
milestone: m-0
dependencies:
  - SG-15
priority: low
type: chore
ordinal: 9700
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Später, wenn sich die Claude-Reviews als zuverlässig erwiesen haben: Auto-Merge im Repo aktivieren und Claude Code anweisen, PRs mit gh pr merge --auto zu erstellen. Zunächst nur für PRs mit dem Label low-risk; der Rest wird weiter manuell gemergt. Bis dahin merged der Entwickler selbst nach kurzem Blick auf die Review-Zusammenfassung.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Mindestens fünf PRs wurden mit Claude-Review manuell gemergt und die Review-Qualität bewertet
- [ ] #2 Auto-Merge ist im Repo aktiviert
- [ ] #3 Regel, welche PRs automatisch gemergt werden (Label low-risk), steht in der CLAUDE.md
- [ ] #4 Ein low-risk-PR wurde nach grünen Checks automatisch gemergt
<!-- AC:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-02 (aus SG-4): Auto-Merge ist verfügbar, weil das Repo öffentlich ist (doc-3 E19). `allow_auto_merge` wurde testweise erfolgreich gesetzt und danach wieder deaktiviert; das Aktivieren bleibt Teil dieser Task (AC #2).
<!-- SECTION:NOTES:END -->
