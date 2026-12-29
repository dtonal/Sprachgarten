---
id: SG-70
title: Codex-Integration in CI, CLAUDE.md und doc-5 nachziehen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-21T09:42:31Z'
updated_date: '2026-12-21T09:50:58Z'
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

### Review SG-70 (Projektmanager, 2026-12-21)

Geprüft: Branch sg-70-codex-nachziehen, Stand ebbe653

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | entfällt |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok |

Blockierend:
- keine

Hinweise:
- K4: Der Diff ändert keine Datei aus der K4-Liste (`app/`, `gradle/`, `*.gradle.kts`, `.editorconfig`, `.claude/hooks/`), deshalb entfällt. Die umsetzende Sitzung meldet Gradle-Prüfungen sowie 7 Claude- und 5 Codex-Hook-Tests grün (Implementation Notes). Den Lauf `python -B -m unittest discover -s .codex/hooks` konnte der Projektmanager nicht selbst nachvollziehen, weil sein Bash-Wächter nur `-s .claude/hooks` und `-s tools/lexicon` zulässt (`.claude/hooks/projektmanager_bash_guard.py` Z. 37-38). Die CI führt ihn ab diesem PR aus (`gh pr checks`).
- K10: Der Claude-Projektmanager kann die Codex-Hook-Tests nicht ausführen (Wächter Z. 37-38, `.claude/settings.json` Z. 20-21, `.claude/agents/projektmanager.md` Schritt 4 nennt nur `.claude/hooks` und `tools/lexicon`). Ändert ein künftiger Task `.codex/hooks/`, bleibt für den lokalen Nachweis nur die Angabe der umsetzenden Sitzung oder die CI. Kein Akzeptanzkriterium von SG-70, aber ein möglicher Folge-Task (Wächter, Freigabe und Agentenanweisung um `-s .codex/hooks` ergänzen; doc-5 K4 nennt bisher ebenfalls nur `.claude/hooks/`).
- K13: Der neue Start-Befehl in CLAUDE.md Schritt 1 nutzt den Platzhalter `"backlog/tasks/sg-<nr> - <Titel>.md"`; die echten Dateinamen tragen den Titel mit Bindestrichen statt Leerzeichen (z. B. `sg-70 - Codex-Integration-in-CI-CLAUDE.md-und-doc-5-nachziehen.md`). Reine Lesbarkeit, ohne Entscheidungsbedarf.

Belege zu den übrigen Kriterien:
- K1: Branch `sg-70-codex-nachziehen`, ein Commit `ebbe653 SG-70: ...` ab Merge-Basis 7d8f55b.
- K2: AC 1 `.github/workflows/ci.yml` Z. 59-61 (Schritt „Codex hook tests“, `.codex/hooks/test_guard.py` existiert). AC 2 CLAUDE.md Architekturregeln (AGENTS.md, `.codex/`, Hook-Tests) und „Parallel arbeiten“ (Assignee `@claude`/`@codex`, Übernahme nur nach Übergabe, auf `main` nur eigene Dateien stagen). AC 3 doc-5 Z. 14-18 und Ablage Z. 219; Angaben stimmen mit `.codex/agents/projektmanager.toml` überein (`sandbox_mode = "read-only"`, Review nur zurückgeben) und mit AGENTS.md Z. 37-42.
- K3: DoD 1-3, 5, 6 abgehakt, DoD 4 in den Notizen als entfällt begründet (keine UI-Änderung).
- K6/K7: keine App-Änderung; neue Regeln widersprechen CLAUDE.md nicht und stimmen mit AGENTS.md Z. 21-25 überein. doc-5 ändert keine Kriterien, nur Verweise und Ablage, Statuszeile ergänzt.
- K8: Ersatz von `git add backlog/` im Start-Snippet ist eine kleine, direkt zugehörige Korrektur und in den Notizen genannt.
- K9: Task-Datei im Diff, Status Done, Assignee, Plan, Notizen und Final Summary vorhanden.
- K11: keine Namen, Pfade mit Benutzernamen oder Secrets im Diff; der CI-Schritt nutzt keine Secrets, `permissions: contents: read` unverändert.
- K12: noch kein PR; geplant ohne `low-risk`, was K12 entspricht (CLAUDE.md, `.github/`, doc-5 sind nie low-risk).
- K13: einzige Programmzeile ist der CI-Schritt. `discover -s .codex/hooks` findet `test_guard.py`, der Import `from guard import blocked` funktioniert, weil discover das Startverzeichnis in `sys.path` aufnimmt; `test_invalid_input_denied` nutzt `sys.executable`, die Tests haben keine Windows-Abhängigkeit. `if: !cancelled()` entspricht den Nachbarschritten.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die Codex-Integration aus SG-69 ist jetzt in CI, CLAUDE.md und doc-5 nachgezogen: Die CI testet auch den Codex-Hook, CLAUDE.md nennt AGENTS.md und .codex/ und regelt für beide Agenten Assignee, Übergabe und das Stagen nur eigener Dateien auf main, doc-5 führt den Codex-Reviewer samt Ablage.
<!-- SECTION:FINAL_SUMMARY:END -->
