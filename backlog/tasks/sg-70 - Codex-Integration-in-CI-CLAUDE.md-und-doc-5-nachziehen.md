---
id: SG-70
title: Codex-Integration in CI, CLAUDE.md und doc-5 nachziehen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-21T09:42:31Z'
updated_date: '2026-12-21T09:50:00Z'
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
- [x] #1 Die CI führt zusätzlich die Tests unter .codex/hooks aus
- [x] #2 CLAUDE.md nennt AGENTS.md und .codex/ und regelt agentenneutral, dass laufende Tasks eines anderen Agenten (Assignee @codex bzw. @claude) nur nach Übergabe übernommen werden und auf main nur eigene Dateien gestagt werden
- [x] #3 doc-5 nennt .codex/agents/projektmanager.toml als weitere Stelle, die auf die Kriterien verweist
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. ci.yml: Schritt für die Tests unter .codex/hooks neben den Claude-Hook-Tests.
2. CLAUDE.md: kurzer Abschnitt zu Codex (AGENTS.md, .codex/), agentenneutrale Regeln zu Assignee, Übergabe und Stagen auf main; Hook-Tests von Codex erwähnen.
3. doc-5: .codex/agents/projektmanager.toml als dritte verweisende Stelle.
4. Prüfungen (Gradle, Hook-Tests), projektmanager-Review, PR ohne low-risk.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- ci.yml: neuer Schritt "Codex hook tests" (python3 -B -m unittest discover -s .codex/hooks) nach den Claude-Hook-Tests.
- CLAUDE.md: Codex unter Architekturregeln verortet (AGENTS.md, .codex/, Hook-Tests); unter "Parallel arbeiten" agentenneutrale Regeln zu Assignee, Übergabe und Stagen auf main. Im Start-Snippet (Schritt 1) git add backlog/ durch die eigene Task-Datei ersetzt, passend zur neuen Regel.
- doc-5: Codex-Subagent als dritte verweisende Stelle und eigene Ablage-Variante (Review gibt der Subagent zurück, der Hauptagent hängt es an).

Prüfung: assembleDebug, testDebugUnitTest, spotlessCheck, lint grün; 7 Claude- und 5 Codex-Hook-Tests grün. DoD 4 entfällt (keine UI-Änderung). Kein low-risk (CLAUDE.md, .github/).
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die Codex-Integration aus SG-69 ist jetzt in CI, CLAUDE.md und doc-5 nachgezogen: Die CI testet auch den Codex-Hook, CLAUDE.md nennt AGENTS.md und .codex/ und regelt für beide Agenten Assignee, Übergabe und das Stagen nur eigener Dateien auf main, doc-5 führt den Codex-Reviewer samt Ablage.
<!-- SECTION:FINAL_SUMMARY:END -->
