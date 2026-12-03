---
id: SG-9
title: CI-Pipeline für Build und Tests
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-01T18:43:11Z'
updated_date: '2026-12-03T06:20:41Z'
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
- [ ] #4 Die Pipeline veröffentlicht keine APK als Artefakt oder Release (doc-3 E19, Bedingung 3)
- [ ] #5 Die Pipeline läuft ohne private Lexikon-Daten, notfalls gegen ein Testlexikon im Repo (doc-3 E19, Bedingung 2)
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Workflow .github/workflows/ci.yml anlegen: Trigger pull_request und push auf main, nur Lesezugriff (permissions: contents: read), kein Secret.
2. Ein Job "build" auf ubuntu-latest: Checkout, JDK 25 (passend zur Daemon-JVM), Gradle-Setup mit Cache, dann assembleDebug, testDebugUnitTest, spotlessCheck, lint; zusätzlich die Python-Tests der Hooks.
3. Keine upload-artifact- oder Release-Schritte. Lint- und Testberichte nur bei Fehlschlag als Job-Summary bzw. Annotationen, keine APK.
4. Prüfen, dass der Build keine ignorierten Lexikon-Daten braucht (aktuell gibt es keine Assets).
5. CLAUDE.md um einen Abschnitt zur CI ergänzen.
6. Wirkung im PR prüfen: Pipeline läuft auf dem eigenen PR grün.
<!-- SECTION:PLAN:END -->
