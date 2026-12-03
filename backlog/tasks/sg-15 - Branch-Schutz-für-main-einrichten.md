---
id: SG-15
title: Branch-Schutz für main einrichten
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T09:47:12Z'
updated_date: '2026-12-03T10:26:58Z'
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
- [x] #1 CI- und Claude-Review-Job sind als erforderliche Prüfungen eingetragen
- [x] #2 Ein PR mit rotem Check kann nicht gemergt werden
- [x] #3 Direkte Pushes auf main sind ohne Bypass blockiert; Bypass nur für Backlog-Pflege und PRs, die claude-review.yml ändern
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
2026-12-02 (aus SG-12): Die CLAUDE.md erlaubt Backlog-Pflege ohne Umsetzung (Tasks anlegen, planen) als direkten Commit auf `main` im Hauptordner, damit Task-IDs nicht in parallelen Branches doppelt vergeben werden. Das kollidiert mit dem AC „keine direkten Pushes“. Vor der Umsetzung entscheiden: (a) der Repo-Besitzer steht im Ruleset auf der Bypass-Liste, oder (b) auch Backlog-Pflege läuft über kleine PRs. Ergebnis in der CLAUDE.md (Abschnitt „Arbeitsablauf pro Task“) nachziehen.

2026-12-03: Entscheidung des Entwicklers zum Konflikt mit der Backlog-Pflege: Variante (a). Der Repo-Besitzer steht im Ruleset auf der Bypass-Liste, Backlog-Pflege ohne Umsetzung wird weiter direkt auf `main` committet und gepusht. Alle anderen Änderungen laufen über PRs mit grünen Pflicht-Checks. Bei der Umsetzung den Abschnitt „Arbeitsablauf pro Task“ in der CLAUDE.md entsprechend ergänzen. Reihenfolge: SG-15 erst nach SG-14, weil das AC zu den Pflicht-Checks den Claude-Review-Job als Pflicht-Check verlangt.

2026-12-03: Entscheidungen des Entwicklers vor der Umsetzung:
- AC „Direkte Pushes“ umformuliert (jetzt #3): Mit Bypass-Variante (a) sind direkte Pushes nur ohne Bypass blockiert. Claude Code arbeitet mit dem Admin-Login des Entwicklers und verzichtet per Regel in der CLAUDE.md auf `gh pr merge --admin` und auf andere direkte Pushes als Backlog-Pflege; `.claude/settings.json` verbietet `gh pr merge --admin` zusätzlich.
- Ein PR muss vor dem Merge nicht auf dem neuesten main stehen (strict = false), sonst müsste nach jedem Backlog-Push jeder offene PR aktualisiert werden, und CI und Claude-Review liefen erneut.
- GitGuardian Security Checks ist kein Pflicht-Check (externer Dienst).
- Nachweis für AC #2 mit Test-PR, Ruleset durch Claude Code per `gh api` angelegt.

Umsetzung:
- Ruleset `main-schutz` (ID 28647671) per `POST repos/{owner}/{repo}/rulesets` angelegt, aktiv für `~DEFAULT_BRANCH`. Regeln: `deletion`, `non_fast_forward`, `pull_request` (0 Approvals, nur squash), `required_status_checks` mit `Build, Tests, Lint` und `Claude Review`, beide an GitHub Actions gebunden (integration_id 15368), strict false. Bypass: RepositoryRole Admin (actor_id 5), Modus `always`. Die Definition lässt sich mit `gh api repos/{owner}/{repo}/rulesets/28647671` abrufen; sie liegt bewusst nicht als Datei im Repo.
- CLAUDE.md: neuer Punkt „Branch-Schutz“ unter Grundregeln, Hinweis zu `claude-review.yml`-PRs auf Bypass angepasst, Verbot von `gh pr merge --admin` im Abschnitt Secrets.
- `.claude/settings.json`: deny für `gh pr merge --admin` (zwei Muster für Position der Option). Wie die anderen Bash-Regeln nur Zusatzschutz.

Nachweise:
- AC #3: `gh api repos/{owner}/{repo}/rules/branches/main` listet für main die Regeln `pull_request`, `non_fast_forward` und `deletion`; Bypass hat nur die Admin-Rolle. Ein abgelehnter Push wurde nicht praktisch getestet, weil es kein Konto ohne Admin-Recht gibt.
- AC #1: Dieselbe Abfrage listet `required_status_checks` mit `Build, Tests, Lint` und `Claude Review` (integration_id 15368).
- AC #2: Test-PR #16 (absichtlicher Formatierungsfehler in MainActivity.kt). `Build, Tests, Lint` wurde rot, `mergeStateStatus` = BLOCKED, `gh pr merge 16 --squash` ohne `--admin` lieferte „the base branch policy prohibits the merge“. Danach wurde der Claude-Review-Lauf abgebrochen und PR #16 ohne Merge geschlossen, der Branch ist gelöscht.

Definition of Done (dieser Task hat keine eigenen DoD-Einträge, Projekt-DoD sinngemäß):
- Build, Unit-Tests, spotlessCheck, lint: Es gibt keine Code-Änderung (nur CLAUDE.md, `.claude/settings.json` und Task-Datei); die CI prüft im PR. Die Hook-Tests sind lokal grün.
- UI-Änderungen: entfällt.
- Datenschutz: Diff ohne private Daten; Ruleset-ID und Rollen-ID sind keine Secrets.

### Review SG-15 (Projektmanager, 2026-12-03)

Geprüft: Branch sg-15-branch-schutz, Stand 6ceb6fa

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
| K3 Definition of Done | Hinweis |
| K4 Build, Tests, Stil | entfällt |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung | entfällt |

Blockierend:
- keine

Hinweise:
- K2: AC #3 wurde im Branch umformuliert („ohne Bypass blockiert; Bypass nur für Backlog-Pflege und PRs, die claude-review.yml ändern“) und die AC-Reihenfolge geändert. Die Umformulierung ist in den Notizen als Entscheidung des Entwicklers begründet und folgt aus Variante (a). Ein abgelehnter direkter Push wurde nicht praktisch getestet (kein Konto ohne Admin-Recht), belegt ist nur die aktive Regel per API. Der Entwickler entscheidet beim Merge (Task-Datei, Abschnitte Acceptance Criteria und Implementation Notes „Nachweise“).
- K2: Das Ruleset selbst (AC #1, AC #3) konnte der Reviewer nicht unabhängig prüfen, weil der Bash-Wächter `gh api` nicht zulässt (Aufruf `gh api repos/{owner}/{repo}/rulesets/28647671` blockiert). AC #2 ist unabhängig belegt: `gh pr view 16` zeigt state CLOSED, mergedAt null, `Build, Tests, Lint` = FAILURE, `Claude Review` = CANCELLED. Vor dem Merge die Ruleset-Definition kurz selbst abrufen; der PR zu diesem Branch ist zugleich der erste Lauf unter dem Ruleset.
- K3: Der Task enthält keine DoD-Punkte aus `backlog/config.yml` („No Definition of Done items defined“). Die Notizen behandeln die Projekt-DoD sinngemäß (Build/Tests/Lint ohne Code-Änderung über die CI, UI entfällt, Datenschutz geprüft).

Zur Einordnung: K4 entfällt, weil der Diff nur `CLAUDE.md`, `.claude/settings.json` und die Task-Datei ändert (keine Dateien unter `app/`, `gradle/`, `*.gradle.kts`, `.editorconfig` oder `.claude/hooks/`). Die neuen deny-Muster in `.claude/settings.json` Zeile 21-22 decken `--admin` am Anfang und nach weiteren Argumenten ab. Diff und Commit-Nachricht enthalten keine privaten Daten; Repo-Pfade sind als `{owner}/{repo}` geschrieben. Die CLAUDE.md-Ergänzung passt zu doc-3 E19 und zum Ausblick in doc-5. Working Tree sauber, ein Commit `SG-15: Branch-Schutz für main einrichten` auf Basis bb855f4.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
`main` ist durch das GitHub-Ruleset `main-schutz` (ID 28647671) geschützt:
- Merge nur per PR und Squash
- Pflicht-Checks `Build, Tests, Lint` und `Claude Review`, beide aus GitHub Actions; ein PR muss nicht auf dem neuesten `main` stehen
- Kein Force-Push, `main` lässt sich nicht löschen
- Die Admin-Rolle darf die Regeln umgehen. Laut CLAUDE.md nur für Backlog-Pflege auf `main` und für PRs, die `claude-review.yml` ändern.

CLAUDE.md und `.claude/settings.json` legen fest, dass Claude Code nie `gh pr merge --admin` nutzt.

Nachweis per Test-PR #16 mit rotem CI: Der Merge ohne Bypass wurde abgelehnt („base branch policy prohibits the merge“); der PR ist geschlossen. Einen abgelehnten direkten Push konnten wir nicht praktisch testen, weil es kein Konto ohne Admin-Recht gibt; die aktiven Regeln sind per API belegt.
<!-- SECTION:FINAL_SUMMARY:END -->
