---
id: SG-35
title: Projektmanager-Review im Worktree ermöglichen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-04T06:41:35Z'
updated_date: '2026-12-04T18:28:06Z'
labels:
  - workflow
dependencies: []
references:
  - .claude/agents
  - .claude/hooks/projektmanager_bash_guard.py
priority: high
ordinal: 41000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Beim Review von SG-10.4 (04.12.2026) hat der Subagent projektmanager sein Review in die Task-Datei im Hauptordner auf main geschrieben statt in den Worktree des Task-Branches. Ursache laut Subagent: Seine Bash startet im Hauptordner, und der Bash-Wächter (.claude/hooks/projektmanager_bash_guard.py) erlaubt weder cd noch git -C. Dadurch schreibt backlog task edit --append-notes auf main, und im Worktree kann er weder git status noch die Python-Tests der Lexikon-Werkzeuge ausführen. Die umsetzende Sitzung musste die Änderung auf main verwerfen und das Review per Hand übertragen; unbemerkt wäre es unter falschem Titel in den nächsten Task-Branch gerutscht.

Da jeder Task im Worktree läuft (CLAUDE.md, Arbeitsablauf), betrifft das jedes Review. Ziel: Der Projektmanager prüft und schreibt im Worktree des Branches, ohne dass der Wächter seine Schutzwirkung verliert (keine schreibenden Git-Befehle, kein Code ändern).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Der Projektmanager kann für einen Worktree-Branch git status, git diff und die Tests (Gradle, Lexikon-Werkzeuge, Hooks) im Worktree ausführen
- [ ] #2 Das Review landet in der Task-Datei im Worktree, nicht auf main; der Hauptordner bleibt unverändert
- [ ] #3 Der Wächter blockiert weiter schreibende Git-Befehle und Änderungen außerhalb der Task-Notizen; die Hook-Tests decken die neuen Fälle ab
- [ ] #4 CLAUDE.md und die Anleitung des Projektmanagers beschreiben, wie er für einen Worktree aufgerufen wird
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
1. Bash-Wächter erweitern: genau ein Präfix `cd <worktree> && <erlaubter Befehl>` zulassen. Das Ziel muss ein verknüpfter Git-Worktree (`.git` ist eine Datei) in einem Ordner `Sprachgarten-worktrees` sein; Git-Bash-Pfade (`/d/...`) werden umgerechnet. Keine weitere Verkettung.
2. Schreiben nur im Worktree: `backlog task edit <nr> --append-notes` ist nur erlaubt, wenn das wirksame Arbeitsverzeichnis (cd-Ziel oder aktuelles Verzeichnis) ein verknüpfter Worktree ist, nie im Hauptordner auf main.
3. Lexikon-Tests zulassen: `python -m unittest discover -s tools/lexicon`.
4. Hook-Tests für die neuen Fälle (erlaubte und blockierte cd-Ziele, Pfadformen, Schreiben im Hauptordner, Verkettung nach dem Präfix).
5. Anleitung des Projektmanagers, doc-5 (Ablauf und Grenzen) und CLAUDE.md Schritt 4: Aufruf mit Task-Nummer und Worktree-Pfad, alle Befehle mit cd-Präfix, Dateien über Worktree-Pfade lesen.
6. Probelauf: Projektmanager prüft SG-35 selbst im Worktree; Review muss im Worktree landen, main unverändert bleiben.
<!-- SECTION:PLAN:END -->
