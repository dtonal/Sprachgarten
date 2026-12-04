---
id: SG-35
title: Projektmanager-Review im Worktree ermöglichen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-04T06:41:35Z'
updated_date: '2026-12-04T18:35:02Z'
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

### Review SG-35 (Projektmanager, 2026-12-04)

Geprüft: Branch `sg-35-projektmanager-worktree`, Stand 2157542

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | Hinweis |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |

Blockierend:
- keine

Hinweise:
- K8: Die Freigabe `Bash(backlog task edit * --append-notes *)` in `.claude/settings.json` gilt für alle Sitzungen, nicht nur für den `projektmanager`, und das Muster passt auch auf Aufrufe mit weiteren Optionen vor `--append-notes` (z. B. `-s Done` oder `--final-summary`). Für den Subagenten begrenzt der Wächter das weiter auf genau fünf Argumente; für die Hauptsitzung fragen solche Aufrufe nun nicht mehr nach. CLAUDE.md (Abschnitt Secrets) beschreibt die Freigabe als „für den projektmanager“. Die Änderung ist in den Notizen genannt und vom Entwickler entschieden; ob das Muster enger gefasst werden soll, entscheidet der Entwickler (`.claude/settings.json` Zeile 18, CLAUDE.md Abschnitt Secrets).

Belege:
- K1: Branch `sg-35-projektmanager-worktree`, Commits e663d95 und 2157542 im Format `SG-35: …`, nur diese zwei Commits ab Merge-Basis 04897da.
- K2: #1 Wächter erlaubt `cd <worktree> && ` mit git, Gradle-Aufgaben, Hook- und Lexikon-Tests (`projektmanager_bash_guard.py` `is_allowed`, `PYTHON_TEST_COMMANDS`); in diesem Lauf liefen `git status`, `git diff`, `backlog task view` und die Hook-Tests mit cd-Präfix. #2 `is_allowed_backlog` verlangt `is_linked_worktree(workdir)`; dieses Review wird im Worktree abgelegt. #3 `BLOCKED_IN_WORKTREE` deckt Verkettung nach dem Präfix, `git commit`, Umleitung, Hauptordner, fremde Ordner, Unterordner und `..` ab. #4 CLAUDE.md Schritt 4, `.claude/agents/projektmanager.md` Abschnitt Arbeitsverzeichnis, doc-5 Ablauf Schritt 2.
- K3: DoD #5 und #6 abgehakt, #1–#4 in den Notizen als entfällt begründet (kein Kotlin-, Gradle- oder UI-Code).
- K4: `python -m unittest discover -s .claude/hooks` im Worktree: 7 Tests, OK. Kein Code unter `app/`, `gradle/` oder `tools/lexicon/` geändert, Gradle-Lauf und Lexikon-Tests entfallen.
- K11: Keine Namen, E-Mail-Adressen oder Benutzerpfade im Diff; Beispielpfad im Agenten mit Auslassung `D:/…/`. Keine Secrets, kein Workflow geändert.
- K12: Kein PR vorhanden (`gh pr list --head sg-35-projektmanager-worktree` ohne Ergebnis). Hinweis für später: Der Diff ändert `CLAUDE.md` und `.claude/`, der PR ist daher nie `low-risk`.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Der Projektmanager prüft und schreibt jetzt im Worktree des Task-Branches. Sein Bash-Wächter erlaubt genau ein vorangestelltes `cd <worktree> && `, aber nur auf einen verknüpften Git-Worktree unter `Sprachgarten-worktrees`. Das Review per `--append-notes` lässt er nur noch in einem Worktree zu, nie im Hauptordner auf `main`. Die Tests der Lexikon-Werkzeuge sind als Prüfbefehl erlaubt. Schreibende Git-Befehle, Verkettung und Umleitung bleiben gesperrt. Neue Hook-Tests decken erlaubte und blockierte Ziele, Pfadformen und das Schreiben im Hauptordner ab. Die Anleitung des Agenten, doc-5 und CLAUDE.md (Schritt 4) beschreiben den Aufruf mit Task-Nummer und Worktree-Pfad.
<!-- SECTION:FINAL_SUMMARY:END -->
