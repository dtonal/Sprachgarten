---
id: SG-36
title: Löschbefehle nur nach Rückfrage ausführen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-04T18:38:43Z'
updated_date: '2026-12-04T18:46:00Z'
labels:
  - workflow
dependencies: []
priority: medium
ordinal: 42000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Im Auto-Modus fragt Claude Code nicht bei jedem Befehl nach, eine Sicherheitsprüfung entscheidet. Ein Löschbefehl wie `rm -rf` lief beim Aufräumen von SG-10.4 ohne Rückfrage durch. Bash ist nicht auf die Arbeitsordner beschränkt; ein Pfadfehler (z. B. eine leere Variable im Pfad) kann Daten außerhalb des gedachten Ziels löschen. Am meisten gefährdet ist nicht committete Arbeit in Worktrees, auch von parallelen Sitzungen, und die private Lexikon-Ablage.
Ziel: Löschbefehle fragen immer den Entwickler, über `ask`-Regeln in `.claude/settings.json`. Das ist keine lückenlose Grenze (Löschen geht auch über Skripte), verhindert aber versehentliche Fälle. Eine echte Schreibgrenze (Sandbox) ist nicht Teil dieses Tasks.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 In .claude/settings.json fragen rm, rmdir, Remove-Item, del und git clean immer nach, auch in verketteten Befehlen
- [x] #2 Geprüft ist, dass die Regeln greifen (Probelauf), und wie sie sich im Auto-Modus verhalten
- [x] #3 CLAUDE.md nennt die Regel und ihre Grenzen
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
1. ask-Regeln für rm, rmdir, Remove-Item, del und git clean in .claude/settings.json (Bash und, falls vorhanden, PowerShell-Werkzeug).
2. Verhalten prüfen: Probelauf headless im Worktree (Befehl wird ohne Freigabe abgelehnt), Verhalten im Auto-Modus laut Doku klären.
3. CLAUDE.md: Regel und Grenzen nennen (an einer Stelle, die nicht mit SG-35 kollidiert).
4. Review durch den Projektmanager, PR (nicht low-risk).
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-04 Umsetzung:
- `.claude/settings.json`, neuer Block `ask`: `Bash(rm *)`, `Bash(rmdir *)`, `Bash(git clean *)`, `Bash(git worktree remove * --force*)`, `PowerShell(Remove-Item *)`, `PowerShell(git clean *)`, `PowerShell(git worktree remove * --force*)`. Beim PowerShell-Werkzeug löst Claude Code Aliase auf, `Remove-Item` deckt also auch `rm`, `del`, `rd` und `rmdir` ab. Ein `del` für die Bash entfällt, das gibt es in Git Bash nicht. `git worktree remove` ohne `--force` fragt nicht nach, weil es einen Worktree mit Änderungen ohnehin nicht löscht (Schritt 7 im Ablauf).
- Laut Doku (permissions, permission-modes) gelten `ask`-Regeln vor `allow` und in jedem Modus, auch im Auto-Modus. Sie greifen auf jeden Teil eines verketteten Befehls, auch in `$(...)`. Die Sandbox läuft nur unter macOS, Linux und WSL2, unter nativem Windows nicht.
- Probelauf headless (`claude -p … --allowedTools "Bash(rm *)"`, Testdatei im Ordner der Sitzung): Im Worktree mit der neuen Regel wurde `rm` trotz Freigabe abgelehnt (1 Ablehnung, Datei blieb). Im Hauptordner ohne die Regel wurde gelöscht. Damit ist belegt, dass die Regel greift und Vorrang vor `allow` hat. Ein interaktiver Probelauf im Auto-Modus ist erst nach dem Merge möglich, weil Sitzungen ihre Einstellungen beim Start aus ihrem Ordner laden.
- CLAUDE.md, Abschnitt Secrets: Regel, Grenzen (nur Befehlstext, keine Sandbox unter Windows) und die Arbeitsregel, in Löschbefehlen nur ausgeschriebene Pfade ohne Variablen zu verwenden. Der Eintrag steht am Ende des Abschnitts, damit er nicht mit dem geänderten Satz aus SG-35 kollidiert.

DoD #1-#4 entfallen: kein Kotlin-, Gradle- oder UI-Code geändert, nur `.claude/settings.json` und CLAUDE.md.

### Review SG-36 (Projektmanager, 2026-12-04)

Geprüft: Branch `sg-36-loeschen-rueckfrage`, Stand 2172033

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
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

Blockierend:
- keine

Hinweise:
- K2: AC #1 und #2 sind teils über die Doku statt per Probelauf belegt. Getestet wurde nur `Bash(rm *)` headless; dass `PowerShell(Remove-Item *)` auch die Aliase `del`, `rd`, `rmdir` abdeckt, dass die Regeln in verketteten Befehlen greifen und wie sie sich im Auto-Modus verhalten, stützt sich auf die Doku (Implementation Notes, Punkte 1 bis 3). `del` hat bewusst keine Bash-Regel (in Git Bash nicht vorhanden). Abweichung ist begründet; der Entwickler entscheidet, ob das genügt.
- K2: Die Regel `Bash(git worktree remove * --force*)` (`.claude/settings.json` Zeile 45, ebenso Zeile 48 für PowerShell) verlangt Text zwischen `remove` und `--force`. Die übliche Reihenfolge `git worktree remove --force <pfad>` und die Kurzform `-f` passen dem Muster nach vermutlich nicht und würden ohne Rückfrage laufen. CLAUDE.md (Abschnitt Secrets, neuer Punkt) nennt `git worktree remove … --force` ohne diese Einschränkung. Nicht Teil von AC #1, aber Teil der dokumentierten Regel; nicht per Probelauf belegt, daher nur Hinweis.
- K10: Der interaktive Probelauf im Auto-Modus ist laut Implementation Notes (Punkt 3) erst nach dem Merge möglich; ein Folge-Task oder Vermerk dafür fehlt.
- K4 entfällt: Der Diff ändert nur `.claude/settings.json`, `CLAUDE.md` und die Task-Datei, keine Code-, Build- oder Hook-Dateien (`git diff 0dcef89..HEAD --stat`). K12 entfällt: kein PR vorhanden (`gh pr list --head sg-36-loeschen-rueckfrage --state all` ohne Ausgabe). Nach Plan Schritt 4 und CLAUDE.md (`.claude/` ist nie `low-risk`) bekommt der PR kein Label `low-risk`.

REVIEW-ERGEBNIS: BESTANDEN

2026-12-04 Nach dem Review: Hinweis K2 umgesetzt. Das Muster `git worktree remove * --force*` ließ `git worktree remove --force <pfad>` und `-f` durch. Jetzt fragt jedes `git worktree remove` nach (Bash und PowerShell), CLAUDE.md entsprechend angepasst. Probelauf headless mit `--force` vor einem nicht vorhandenen Pfad und Freigabe per `--allowedTools`: abgelehnt (1 Ablehnung). Hinweis K10: Den interaktiven Probelauf im Auto-Modus macht die nächste Sitzung nach dem Merge (im PR vermerkt); ein eigener Task lohnt dafür nicht.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Löschbefehle fragen jetzt immer den Entwickler, auch im Auto-Modus: `ask`-Regeln in `.claude/settings.json` für `rm`, `rmdir`, `git clean` und `git worktree remove --force` (Bash) sowie `Remove-Item` mit seinen Aliasen (PowerShell). Ein Probelauf belegt, dass die Regel Vorrang vor einer Freigabe hat. CLAUDE.md nennt die Regel und ihre Grenzen: Löschen über Skripte erkennt sie nicht, und unter nativem Windows gibt es keine Sandbox.
<!-- SECTION:FINAL_SUMMARY:END -->
