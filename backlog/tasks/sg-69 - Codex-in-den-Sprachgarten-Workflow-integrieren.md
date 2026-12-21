---
id: SG-69
title: Codex in den Sprachgarten-Workflow integrieren
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-21T06:42:36Z'
labels: []
dependencies: []
ordinal: 58000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Claude Code und Codex teilen Backlog.md und die Projektregeln. App, Claude-Konfiguration und CI bleiben unverändert.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Gemeinsame Regeln und sichere Task-Übergabe sind in AGENTS.md verankert.
- [ ] #2 Backlog-MCP ist lesend konfiguriert und der Projektmanager folgt doc-5.
- [ ] #3 Schutzregeln und Tests ergänzen die bestehende Claude-Umgebung ohne App-Änderungen.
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
AGENTS.md, lesendes MCP, Projektmanager und Schutzregeln ergänzen. Integration und bestehende Tests im Worktree prüfen.
<!-- SECTION:PLAN:END -->
