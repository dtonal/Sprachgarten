---
id: SG-67
title: Worktrees nur noch vom Entwickler aufräumen lassen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-18T11:33:35Z'
updated_date: '2026-12-18T11:41:46Z'
labels:
  - workflow
dependencies: []
priority: medium
ordinal: 56000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Beim Aufräumen nach dem Merge (CLAUDE.md, Schritt 7) gibt es oft Probleme: gesperrte Ordner durch die eigene Sitzung, Gradle- oder Kotlin-Daemons und den adb-Server, zu lange Pfade im build-Ordner. Der Entwickler räumt Worktrees und Branches deshalb künftig selbst per Hand auf, wenn es ihm passt (Entscheidung des Entwicklers, 18.12.2026). Claude Code löscht keine Worktrees und Branches mehr, auch nicht nach einem Auto-Merge.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 CLAUDE.md Schritt 7: Den Worktree-Ordner räumt der Entwickler per Hand auf, Claude Code führt git worktree remove nicht aus; den Branch räumt Claude Code weiter auf (vorher git switch --detach im Worktree)
- [x] #2 Schritt 6 (low-risk-PR) räumt nach dem Merge nur den Branch auf, nicht den Worktree-Ordner
- [x] #3 Verweise auf das Aufräumen durch Claude Code (Abschnitt Secrets, Stolperfallen) sind angepasst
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
1. CLAUDE.md Schritt 7: Aufräumen als Handarbeit des Entwicklers, Befehle und Störungsfälle als Nachschlagehilfe für ihn.
2. Schritt 6: Sitzung meldet beim low-risk-PR den Merge, räumt nicht auf.
3. Abschnitt Secrets und Stolperfallen anpassen.
4. PR, nicht low-risk (CLAUDE.md).
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- CLAUDE.md Schritt 6: Beim low-risk-PR meldet die Sitzung den Merge, statt aufzuräumen.
- Schritt 7: Aufräumen ist Handarbeit des Entwicklers, auch gesammelt; Claude Code löscht keine Worktrees und Branches und schlägt das Aufräumen nicht von sich aus vor. Befehle und Störungsfälle (gesperrter Ordner, Filename too long) bleiben als knappe Nachschlagehilfe.
- Abschnitt Secrets: Verweis auf das Aufräumen in Schritt 7 entfernt, die ask-Regeln aus SG-36 bleiben unverändert als Schutz.
- Stolperfallen: Verweise auf Schritt 7 angepasst.
- DoD #1 bis #4 entfallen: nur CLAUDE.md und Backlog geändert, kein Code, keine UI; Build, Tests und Lint sind davon nicht betroffen (die CI läuft trotzdem).

### Review SG-67 (Projektmanager, 2026-12-18)

Geprüft: Branch sg-67-aufraeumen-per-hand, Stand 036ef9f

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
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | entfällt |

Belege:
- K1: Branch sg-67-aufraeumen-per-hand, einziger Commit 036ef9f „SG-67: Worktrees nur noch vom Entwickler aufräumen lassen“ (git log 16b4dd1..HEAD).
- K2: AC 1 erfüllt durch CLAUDE.md Schritt 7 (Zeile 145: Aufräumen per Hand durch den Entwickler, Claude Code löscht keine Worktrees und Branches). AC 2 durch Schritt 6 (Zeile 144: bei MERGED Meldung an den Entwickler). AC 3 durch Secrets (Zeile 208, Verweis „also bei jedem Aufräumen in Schritt 7“ entfernt, ask-Regeln unverändert) und Stolperfallen (Zeilen 215 und 216). Grep nach aufräum, Schritt 7 und worktree remove außerhalb von backlog/tasks findet keine weitere Stelle, an der Claude Code aufräumen soll; .claude/settings.json behält nur die ask-Regeln.
- K3: DoD 5 und 6 abgehakt, DoD 1 bis 4 in den Notizen als entfällt begründet (kein Code, keine UI).
- K4, K5, K13: Diff ändert nur CLAUDE.md und die Task-Datei (git diff --stat), kein Programmcode und keine Build-Dateien.
- K8: Nur die drei im Task genannten Abschnitte von CLAUDE.md geändert; die Kürzung der Störungsfälle in Schritt 7 gehört zum Task und ist in den Notizen genannt. Basis 16b4dd1 ist der Start-Commit von SG-67 auf main, keine fremden Commits.
- K9: Status Done, Assignee @claude, Plan, Notizen und Final Summary vorhanden, Task-Datei im Diff. Arbeitsverzeichnis sauber (git status).
- K11: Keine Namen, Adressen oder Secrets im Diff; der Beispielpfad im Remove-Item-Befehl ist unverändert und enthält keinen Benutzernamen.
- K12: Noch kein PR (gh pr view: no pull requests found). Der Plan sieht richtig vor, dass der PR nicht low-risk ist, weil er CLAUDE.md ändert.

Blockierend:
- keine

Hinweise:
- keine

REVIEW-ERGEBNIS: BESTANDEN

Nachtrag nach Rückmeldung des Entwicklers (18.12.2026): Gemeint war nur der Worktree-Ordner. Den Branch löscht Claude Code weiter. Weil Git keinen Branch löscht, der in einem Worktree ausgecheckt ist, löst Claude Code ihn vorher mit git switch --detach vom Worktree; der Ordner bleibt bis zum Aufräumen durch den Entwickler liegen. AC #1 und #2 entsprechend umformuliert, Schritt 6 und 7 angepasst.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Den Worktree-Ordner räumt nach dem Merge nur noch der Entwickler per Hand auf, wann es ihm passt. Den Branch löscht Claude Code weiter, nachdem es ihn mit git switch --detach vom Worktree gelöst hat. CLAUDE.md Schritt 6 und 7 sowie die Verweise in Secrets und Stolperfallen sind angepasst.
<!-- SECTION:FINAL_SUMMARY:END -->
