---
id: SG-71
title: Projektmanager darf die Codex-Hook-Tests ausführen
status: To Do
assignee: []
created_date: '2026-12-21T09:52:20Z'
labels: []
dependencies:
  - SG-70
references:
  - .claude/hooks/projektmanager_bash_guard.py
  - .claude/settings.json
  - .claude/agents/projektmanager.md
  - backlog/docs/workflow/doc-5*
priority: low
type: chore
ordinal: 60000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Folge aus dem Review von SG-70 (K10): Der Claude-Subagent projektmanager darf nur die Tests unter .claude/hooks und tools/lexicon ausführen. Ändert ein Task .codex/hooks/, kann er die Codex-Hook-Tests lokal nicht nachprüfen. Kein low-risk, weil .claude/ geändert wird.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Der Bash-Wächter des Projektmanagers lässt `python -B -m unittest discover -s .codex/hooks` zu, mit Test im Wächter-Test
- [ ] #2 .claude/settings.json gibt den Befehl ohne Rückfrage frei
- [ ] #3 .claude/agents/projektmanager.md nennt die Codex-Hook-Tests in seinem Prüfablauf
- [ ] #4 doc-5 K4 nennt .codex/hooks/ neben .claude/hooks/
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
