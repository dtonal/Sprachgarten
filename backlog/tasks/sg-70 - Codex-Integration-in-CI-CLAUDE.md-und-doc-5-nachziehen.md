---
id: SG-70
title: Codex-Integration in CI, CLAUDE.md und doc-5 nachziehen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-21T09:42:31Z'
updated_date: '2026-12-21T09:45:52Z'
labels: []
dependencies:
  - SG-69
references:
  - AGENTS.md
  - .codex/
  - .github/workflows/ci.yml
  - backlog/docs/workflow/doc-5*
priority: low
type: chore
ordinal: 59000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Nach SG-69 arbeiten Claude Code und Codex parallel im Projekt. Drei Stellen wissen davon noch nichts: Die CI testet nur den Claude-Hook, CLAUDE.md nennt Codex nicht, und doc-5 zählt nur zwei Stellen, die auf die Review-Kriterien verweisen. Kein low-risk, weil CLAUDE.md und .github/ geändert werden.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die CI führt zusätzlich die Tests unter .codex/hooks aus
- [ ] #2 CLAUDE.md nennt AGENTS.md und .codex/ und regelt agentenneutral, dass laufende Tasks eines anderen Agenten (Assignee @codex bzw. @claude) nur nach Übergabe übernommen werden und auf main nur eigene Dateien gestagt werden
- [ ] #3 doc-5 nennt .codex/agents/projektmanager.toml als weitere Stelle, die auf die Kriterien verweist
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [ ] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [ ] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. ci.yml: Schritt für die Tests unter .codex/hooks neben den Claude-Hook-Tests.
2. CLAUDE.md: kurzer Abschnitt zu Codex (AGENTS.md, .codex/), agentenneutrale Regeln zu Assignee, Übergabe und Stagen auf main; Hook-Tests von Codex erwähnen.
3. doc-5: .codex/agents/projektmanager.toml als dritte verweisende Stelle.
4. Prüfungen (Gradle, Hook-Tests), projektmanager-Review, PR ohne low-risk.
<!-- SECTION:PLAN:END -->
