---
id: SG-15
title: Branch-Schutz für main einrichten
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-02T09:47:12Z'
updated_date: '2026-12-03T09:58:14Z'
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

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Ist-Zustand (2026-12-03): Repo öffentlich, nur Squash-Merge, Branch wird nach Merge gelöscht. Für main gibt es weder Ruleset noch klassischen Branch-Schutz. Check-Namen aus PR #15: `Build, Tests, Lint` (CI, GitHub Actions, App-ID 15368), `Claude Review` (GitHub Actions) und `GitGuardian Security Checks` (externe App).

1. Ein Repository-Ruleset `main-schutz` für `~DEFAULT_BRANCH` per `gh api` anlegen (die JSON-Definition kommt in den Task, nicht als Datei ins Repo):
   - Bypass: Rolle Repository-Admin, Modus `always` (Entscheidung (a) vom 2026-12-03, für Backlog-Pflege und PRs, die `claude-review.yml` ändern)
   - `pull_request` mit 0 Approvals, `allowed_merge_methods: [squash]`
   - `required_status_checks`: `Build, Tests, Lint` und `Claude Review`, beide an GitHub Actions (15368) gebunden; strict nach Entscheidung des Entwicklers
   - `non_fast_forward` (keine Force-Pushes), `deletion` (main nicht löschbar)
2. Prüfen:
   - AC #1: ein direkter Push mit einem Konto/Token ohne Bypass wird abgelehnt, oder mindestens zeigt `gh api .../rules/branches/main` die aktiven Regeln und ein Bypass-Push die Meldung „Bypassed rule violations“
   - AC #2: Die Regeln listen beide Checks.
   - AC #3: Ein Test-PR mit rotem CI-Check lässt sich mit `gh pr merge --squash` ohne `--admin` nicht mergen; danach den PR schließen und den Branch löschen.
3. In der CLAUDE.md im Abschnitt „Arbeitsablauf pro Task“ ergänzen: Ruleset, Bypass nur für Backlog-Pflege und `claude-review.yml`-PRs, Claude Code nutzt nie `--admin` und pusht auf main nur Backlog-Commits.
4. Den Task abschließen, den `projektmanager` prüfen lassen, dann PR. Dieser PR ist der erste, der unter dem Ruleset läuft.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-02 (aus SG-12): Die CLAUDE.md erlaubt Backlog-Pflege ohne Umsetzung (Tasks anlegen, planen) als direkten Commit auf `main` im Hauptordner, damit Task-IDs nicht in parallelen Branches doppelt vergeben werden. Das kollidiert mit AC #1 (keine direkten Pushes). Vor der Umsetzung entscheiden: (a) der Repo-Besitzer steht im Ruleset auf der Bypass-Liste, oder (b) auch Backlog-Pflege läuft über kleine PRs. Ergebnis in der CLAUDE.md (Abschnitt „Arbeitsablauf pro Task“) nachziehen.

2026-12-03: Entscheidung des Entwicklers zum Konflikt mit der Backlog-Pflege: Variante (a). Der Repo-Besitzer steht im Ruleset auf der Bypass-Liste, Backlog-Pflege ohne Umsetzung wird weiter direkt auf `main` committet und gepusht. Alle anderen Änderungen laufen über PRs mit grünen Pflicht-Checks. Bei der Umsetzung den Abschnitt „Arbeitsablauf pro Task“ in der CLAUDE.md entsprechend ergänzen. Reihenfolge: SG-15 erst nach SG-14, weil AC #2 den Claude-Review-Job als Pflicht-Check verlangt.
<!-- SECTION:NOTES:END -->
