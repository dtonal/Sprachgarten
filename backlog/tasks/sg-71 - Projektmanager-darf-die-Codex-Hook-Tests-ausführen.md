---
id: SG-71
title: Projektmanager darf die Codex-Hook-Tests ausführen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-21T09:52:20Z'
updated_date: '2026-12-21T10:37:09Z'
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
- [x] #1 Der Bash-Wächter des Projektmanagers lässt `python -B -m unittest discover -s .codex/hooks` zu, mit Test im Wächter-Test
- [x] #2 .claude/settings.json gibt den Befehl ohne Rückfrage frei
- [x] #3 .claude/agents/projektmanager.md nennt die Codex-Hook-Tests in seinem Prüfablauf
- [x] #4 doc-5 K4 nennt .codex/hooks/ neben .claude/hooks/
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Wächter: Codex-Hook-Testbefehl (python -B -m unittest discover -s .codex/hooks) in PYTHON_TEST_COMMANDS und Fehlermeldung aufnehmen, Test im Wächter-Test ergänzen.
2. .claude/settings.json: Befehl in allow aufnehmen.
3. projektmanager.md: K4-Schritt und Werkzeugliste um die Codex-Hook-Tests ergänzen.
4. doc-5 K4: .codex/hooks/ neben .claude/hooks/ nennen.
5. Hook-Tests (Claude und Codex) laufen lassen, Review, PR ohne low-risk.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- Wächter lässt genau `python -B -m unittest discover -s .codex/hooks` zu (ohne `cd` und mit `cd <worktree> && `); Varianten mit anderem Ordner, `-c` oder Zusatzoptionen bleiben blockiert, je ein Test in ALLOWED, ALLOWED_IN_WORKTREE und BLOCKED. Fehlermeldung des Wächters nennt den Befehl.
- Freigabe in `.claude/settings.json`, Prüfablauf (K4) und Werkzeugliste in `projektmanager.md`, doc-5 K4 ergänzt.
- Tests: `python -m unittest discover -s .claude/hooks` (7 OK), `python -B -m unittest discover -s .codex/hooks` (5 OK).

DoD:
- #1–#3 entfällt: kein App-, Gradle- oder Build-Code im Diff; die CI baut trotzdem.
- #4 entfällt: keine UI-Änderung.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Der Projektmanager darf jetzt die Codex-Hook-Tests (`python -B -m unittest discover -s .codex/hooks`) ausführen: Wächter mit Tests, Freigabe in settings.json, Prüfablauf des Subagenten und doc-5 K4 nennen `.codex/hooks/` neben `.claude/hooks/`. Kein low-risk, weil `.claude/` geändert wird.
<!-- SECTION:FINAL_SUMMARY:END -->
