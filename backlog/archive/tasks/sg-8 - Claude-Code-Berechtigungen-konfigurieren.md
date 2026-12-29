---
id: SG-8
title: Claude-Code-Berechtigungen konfigurieren
status: Done
assignee:
  - '@claude'
created_date: '2026-12-01T18:43:10Z'
updated_date: '2026-12-02T19:23:10Z'
labels:
  - setup
  - claude
milestone: m-0
dependencies:
  - SG-6
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: medium
type: chore
ordinal: 8000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
In .claude/settings.json die regelmäßig benötigten Befehle (Gradle-Builds/Tests/Lint, Git-Lesebefehle wie status/diff/log) freigeben, damit Claude Code nicht bei jedem Aufruf nachfragt. Ob `git commit` freigegeben wird, entscheidet der Entwickler bei der Umsetzung. Gefährliche Befehle (z. B. Push, Löschen) bewusst nicht freigeben. Als Zusatzschutz wird das Lesen typischer Secret-Dateien verboten (SG-3).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 .claude/settings.json ist im Repo vorhanden
- [x] #2 Gradle-Befehle (Build, Tests, Lint) und Git-Lesebefehle laufen ohne Rückfrage; ob `git commit` freigegeben ist, ist mit dem Entwickler entschieden
- [x] #3 Push und destruktive Befehle erfordern weiterhin Bestätigung
- [x] #4 Leseverbote für Secret-Pfade sind eingetragen: ~/.android-signing/**, ~/.gradle/gradle.properties, *.jks, *.keystore, *.kdbx
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
- [x] #2 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. .claude/settings.json anlegen.
2. allow: Gradle-Wrapper (assembleDebug, testDebugUnitTest, spotlessCheck/Apply, lint, --stop) für Bash und PowerShell; Git-Lesebefehle (status, diff, log, show, branch, fetch, worktree list) und git add/commit.
3. deny: Read-Verbote für ~/.android-signing/**, ~/.gradle/gradle.properties, **/*.jks, **/*.keystore, **/*.kdbx, **/.env.
4. Push, reset, clean, rm usw. nicht aufnehmen, damit sie weiter nachfragen.
5. JSON prüfen, CLAUDE.md um kurzen Hinweis ergänzen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-02 (aus SG-3): Als Zusatzschutz sollen die Berechtigungen Claude Code das Lesen typischer Secret-Dateien verbieten (z. B. *.jks, *.keystore, .env, gradle.properties im Benutzerverzeichnis und der in SG-3 festgelegte Secret-Ordner). Das ist keine harte Garantie, weil Shell-Befehle das umgehen könnten; der eigentliche Schutz ist, dass Secrets nie im Projektordner liegen (SG-3). Ob dafür ein eigenes Akzeptanzkriterium aufgenommen wird, vor Bearbeitung mit Person A klären.

2026-12-02 (aus SG-3): Leseverbote für Secrets aufnehmen: ~/.android-signing/**, ~/.gradle/gradle.properties, *.jks, *.keystore, *.kdbx (Passwortmanager-Datenbanken). Zusatzschutz, keine harte Garantie.

2026-12-02 (Projekt-Review): Die offene Frage aus der ersten Notiz ist mit der zweiten Notiz beantwortet; die Leseverbote sind jetzt AC #4. Beschreibung und AC #2 abgeglichen (vorher Beschreibung mit Git-Commit, AC nur Lesebefehle).

2026-12-02: Entscheidung des Entwicklers zu AC #2: `git commit` wird ohne Rückfrage freigegeben. `git push` und destruktive Befehle bleiben bestätigungspflichtig.

2026-12-02: In einer frischen Headless-Sitzung (claude -p) im Worktree geprüft: Read auf eine Test-Datei *.jks wird verweigert, git status und ./gradlew --version laufen ohne Rückfrage, git push --dry-run verlangt Bestätigung. Regeln für das PowerShell-Tool sind nicht eingetragen; die Befehle in CLAUDE.md sind Bash-Syntax.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
- .claude/settings.json angelegt (im Repo, gilt für alle Sitzungen und Worktrees).
- Freigegeben ohne Rückfrage: ./gradlew (alle Tasks), git status/diff/log/show/rev-parse/ls-files/worktree list/branch --show-current/fetch, git add, git commit (Entscheidung des Entwicklers), backlog task view/list.
- Nicht freigegeben, fragt weiter nach: git push, reset, clean, branch -D, rm usw.
- Leseverbote: ~/.android-signing/**, ~/.gradle/gradle.properties, *.jks, *.keystore, *.kdbx, .env (im Projekt und im Benutzerverzeichnis). Nur Zusatzschutz, Shell-Befehle können ihn umgehen.
- CLAUDE.md im Abschnitt Secrets um einen Hinweis auf die Datei ergänzt.
- Geprüft per Headless-Sitzung: .jks-Read verweigert, git status und gradlew frei, git push braucht Bestätigung.
<!-- SECTION:FINAL_SUMMARY:END -->
