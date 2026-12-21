---
id: SG-71
title: Projektmanager darf die Codex-Hook-Tests ausführen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-21T09:52:20Z'
updated_date: '2026-12-21T10:38:16Z'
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

### Review SG-71 (Projektmanager, 2026-12-21)

Geprüft: Branch sg-71-codex-hook-tests, Stand 3333f81

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok |

Blockierend:
- keine

Hinweise:
- K7: doc-5 K4 wurde ergänzt, die Statuszeile von doc-5 (Zeile 12, Änderungshistorie) nennt SG-71 aber nicht, anders als bei SG-16, SG-45 und SG-70. Reine Information, kein Entscheidungsbedarf.
- K4 (Information): `python -B -m unittest discover -s .codex/hooks` blockierte im Review der aktive Wächter, weil die Sitzung den Hook aus dem Hauptordner (Stand main) lädt; die neue Freigabe wirkt erst nach dem Merge. Für diesen Task nicht nötig, da der Diff `.codex/hooks/` nicht ändert. Die Notizen nennen einen eigenen Lauf mit 5 OK.

Belege:
- K1: Branch sg-71-codex-hook-tests, ein Commit 3333f81 „SG-71: Projektmanager darf die Codex-Hook-Tests ausführen“, Basis fe97bb0 (Backlog: SG-71 starten).
- K2: #1 `.claude/hooks/projektmanager_bash_guard.py` Z. 39 (PYTHON_TEST_COMMANDS), Tests in ALLOWED, ALLOWED_IN_WORKTREE und drei BLOCKED-Fälle in `test_projektmanager_bash_guard.py`; #2 `.claude/settings.json` Z. 22; #3 `projektmanager.md` Schritt 4 und Grenzen; #4 doc-5 Z. 75.
- K3: DoD #5, #6 abgehakt; #1 bis #4 in den Notizen als entfällt begründet (kein App-, Gradle- oder Build-Code, keine UI).
- K4: Eigener Lauf `python -m unittest discover -s .claude/hooks`: 7 Tests OK. Kein Gradle-Lauf nötig, kein App- oder Build-Code im Diff.
- K8: Diff umfasst nur die fünf im Task genannten Dateien plus Task-Datei.
- K9: Status Done, Assignee @claude, Plan, Notizen und Final Summary vorhanden, Task-Datei im Diff; Arbeitsverzeichnis sauber (`git status`).
- K11: Keine Namen, Pfade mit Benutzernamen oder Secrets im Diff oder in der Commit-Nachricht.
- K12: Noch kein PR (`gh pr list --head sg-71-codex-hook-tests` leer). Laut Task kein low-risk, passend zu K12, da `.claude/` geändert wird.
- K13: `is_allowed` vergleicht die Argumentliste exakt (`args in PYTHON_TEST_COMMANDS`, Z. 170). Damit sind nur genau `-B -m unittest discover -s .codex/hooks` zulässig; Varianten mit anderem Ordner, `-c` oder `-p` bleiben blockiert und sind getestet. Die Reihenfolge `-m … -B` ist nicht erlaubt, was sicherer Fehlschlag ist. Fehlermeldung (Z. 196 bis 197) nennt den neuen Befehl. Keine Logik- oder Fehlerbehandlungsprobleme gefunden.

REVIEW-ERGEBNIS: BESTANDEN

Nach dem Review: K7-Hinweis behoben, Statuszeile von doc-5 nennt SG-71. Keine Code-Änderung.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Der Projektmanager darf jetzt die Codex-Hook-Tests (`python -B -m unittest discover -s .codex/hooks`) ausführen: Wächter mit Tests, Freigabe in settings.json, Prüfablauf des Subagenten und doc-5 K4 nennen `.codex/hooks/` neben `.claude/hooks/`. Kein low-risk, weil `.claude/` geändert wird.
<!-- SECTION:FINAL_SUMMARY:END -->
