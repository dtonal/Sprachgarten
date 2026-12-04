---
id: SG-35
title: Projektmanager-Review im Worktree ermöglichen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-04T06:41:35Z'
updated_date: '2026-12-04T18:34:05Z'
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
- [x] #1 Der Projektmanager kann für einen Worktree-Branch git status, git diff und die Tests (Gradle, Lexikon-Werkzeuge, Hooks) im Worktree ausführen
- [x] #2 Das Review landet in der Task-Datei im Worktree, nicht auf main; der Hauptordner bleibt unverändert
- [x] #3 Der Wächter blockiert weiter schreibende Git-Befehle und Änderungen außerhalb der Task-Notizen; die Hook-Tests decken die neuen Fälle ab
- [x] #4 CLAUDE.md und die Anleitung des Projektmanagers beschreiben, wie er für einen Worktree aufgerufen wird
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
1. Bash-Wächter erweitern: genau ein Präfix `cd <worktree> && <erlaubter Befehl>` zulassen. Das Ziel muss ein verknüpfter Git-Worktree (`.git` ist eine Datei) in einem Ordner `Sprachgarten-worktrees` sein; Git-Bash-Pfade (`/d/...`) werden umgerechnet. Keine weitere Verkettung.
2. Schreiben nur im Worktree: `backlog task edit <nr> --append-notes` ist nur erlaubt, wenn das wirksame Arbeitsverzeichnis (cd-Ziel oder aktuelles Verzeichnis) ein verknüpfter Worktree ist, nie im Hauptordner auf main.
3. Lexikon-Tests zulassen: `python -m unittest discover -s tools/lexicon`.
4. Hook-Tests für die neuen Fälle (erlaubte und blockierte cd-Ziele, Pfadformen, Schreiben im Hauptordner, Verkettung nach dem Präfix).
5. Anleitung des Projektmanagers, doc-5 (Ablauf und Grenzen) und CLAUDE.md Schritt 4: Aufruf mit Task-Nummer und Worktree-Pfad, alle Befehle mit cd-Präfix, Dateien über Worktree-Pfade lesen.
6. Probelauf: Projektmanager prüft SG-35 selbst im Worktree; Review muss im Worktree landen, main unverändert bleiben.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-04 Umsetzung:
- Wächter: Ein vorangestelltes `cd <ziel> && ` ist erlaubt, wenn das Ziel ein verknüpfter Git-Worktree ist (`.git` ist eine Datei) und direkt in einem Ordner `Sprachgarten-worktrees` liegt. Relative, absolute und Git-Bash-Pfade (`/d/...`) werden aufgelöst. Danach muss genau ein erlaubter Befehl folgen; jede weitere Verkettung oder Umleitung bleibt blockiert.
- Das wirksame Arbeitsverzeichnis kommt aus dem `cd`-Ziel, sonst aus `cwd` der Hook-Eingabe. `backlog task edit <nr> --append-notes` ist nur in einem verknüpften Worktree erlaubt. Im Hauptordner (`.git` ist ein Ordner) wird es blockiert, damit kein Review mehr auf `main` landet. Startet eine Sitzung direkt im Worktree, funktioniert das Schreiben weiterhin ohne Präfix.
- Neu erlaubt: `python -m unittest discover -s tools/lexicon` für die Tests der Lexikon-Werkzeuge (K4).
- Hook-Tests mit eigenen Temp-Ordnern für Hauptordner, Worktree, Worktree außerhalb des Worktree-Ordners und Ordner ohne `.git`. Damit hängen sie nicht davon ab, wo sie laufen (CI läuft im Haupt-Checkout).
- Zusätzlich von Hand geprüft: Hook über stdin mit `cwd` im echten Hauptordner. `git status` ist erlaubt, `--append-notes` blockiert, mit `cd` auf den Worktree (Git-Bash- und relativer Pfad) erlaubt, `cd` auf den Hauptordner blockiert.
- Hinweis: Agent und Hook werden aus dem Ordner geladen, in dem die Sitzung startet (`$CLAUDE_PROJECT_DIR`). Die neue Fassung wirkt in Sitzungen im Hauptordner erst nach dem Merge.

DoD #1-#3 (Gradle-Build, Unit-Tests, spotlessCheck, lint) entfallen: Es ändert sich kein Kotlin-, Gradle- oder Android-Code, nur `.claude/`, CLAUDE.md und doc-5. Die geänderten Hook-Tests laufen lokal grün (7 Tests), die CI führt sie ebenfalls aus.
DoD #4 entfällt: keine UI-Änderung.

2026-12-04 Probelauf (Plan-Schritt 6): Erster Review-Lauf headless im Worktree (`claude -p --agent projektmanager`). Die lesenden Befehle mit `cd`-Präfix liefen durch den neuen Wächter. `python -m unittest …`, `gh pr list` und `backlog task edit … --append-notes` lehnte aber schon die Rechteprüfung von Claude Code ab, weil `.claude/settings.json` sie nicht freigab; im headless Lauf gibt es keine Rückfrage. Ergebnis BLOCKIERT (K4), Review nicht abgelegt.
Behebung nach Entscheidung des Entwicklers: `.claude/settings.json` gibt diese Befehle eng gefasst frei (`backlog task edit * --append-notes *`, die beiden Testläufe, `gh pr view/diff/checks/list`). CLAUDE.md (Abschnitt Secrets) nennt die Freigaben. Danach erneutes Review.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Der Projektmanager prüft und schreibt jetzt im Worktree des Task-Branches. Sein Bash-Wächter erlaubt genau ein vorangestelltes `cd <worktree> && `, aber nur auf einen verknüpften Git-Worktree unter `Sprachgarten-worktrees`. Das Review per `--append-notes` lässt er nur noch in einem Worktree zu, nie im Hauptordner auf `main`. Die Tests der Lexikon-Werkzeuge sind als Prüfbefehl erlaubt. Schreibende Git-Befehle, Verkettung und Umleitung bleiben gesperrt. Neue Hook-Tests decken erlaubte und blockierte Ziele, Pfadformen und das Schreiben im Hauptordner ab. Die Anleitung des Agenten, doc-5 und CLAUDE.md (Schritt 4) beschreiben den Aufruf mit Task-Nummer und Worktree-Pfad.
<!-- SECTION:FINAL_SUMMARY:END -->
