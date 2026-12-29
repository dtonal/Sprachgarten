---
id: SG-67
title: Worktrees nur noch vom Entwickler aufräumen lassen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-18T11:33:35Z'
updated_date: '2026-12-18T11:42:54Z'
labels:
  - workflow
dependencies: []
priority: medium
ordinal: 56000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Beim Aufräumen nach dem Merge (CLAUDE.md, Schritt 7) gibt es oft Probleme: gesperrte Ordner durch die eigene Sitzung, Gradle- oder Kotlin-Daemons und den adb-Server, zu lange Pfade im build-Ordner. Den Worktree-Ordner räumt der Entwickler deshalb künftig selbst per Hand auf, wenn es ihm passt (Entscheidung des Entwicklers, 18.12.2026). Claude Code ruft git worktree remove nicht mehr auf, auch nicht nach einem Auto-Merge; den Branch löscht es weiter, nachdem es ihn mit git switch --detach vom Worktree gelöst hat.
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
1. CLAUDE.md Schritt 7: Branch löscht Claude Code (vorher git switch --detach), den Worktree-Ordner der Entwickler per Hand; Befehle und Störungsfälle als Nachschlagehilfe.
2. Schritt 6: Sitzung räumt beim low-risk-PR nach dem Merge nur den Branch auf.
3. Abschnitt Secrets und Stolperfallen anpassen.
4. PR, nicht low-risk (CLAUDE.md).
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- CLAUDE.md Schritt 6: Beim low-risk-PR räumt die Sitzung nach dem Merge nur den Branch auf.
- Schritt 7: Den Worktree-Ordner räumt der Entwickler per Hand auf, auch gesammelt; Claude Code löscht den Branch nach git switch --detach im Worktree (Stand nach dem Nachtrag unten). Befehle und Störungsfälle (gesperrter Ordner, Filename too long) bleiben als knappe Nachschlagehilfe.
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

### Review SG-67 (Projektmanager, 2026-12-18)

Geprüft: Branch sg-67-aufraeumen-per-hand (PR #61), Stand 7c10862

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
| K9 Task-Dokumentation | Hinweis |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | Hinweis |
| K13 Code-Qualität und Korrektheit (nur lokal) | entfällt |

Belege:
- K1: Branch sg-67-aufraeumen-per-hand, Commits 036ef9f, 16d15bb, 7c10862 alle im Format „SG-67: …“ (git log 16b4dd1..HEAD); Basis 16b4dd1 ist der Start-Commit von SG-67.
- K2: AC 1 erfüllt durch CLAUDE.md Zeilen 145 bis 158 (Branch löscht Claude Code nach git switch --detach, Worktree-Ordner räumt der Entwickler per Hand auf, Claude Code ruft git worktree remove nicht auf). AC 2 durch Zeile 144 (bei MERGED räumt die Sitzung nur den Branch auf). AC 3 durch Zeile 212 (Verweis auf Schritt 7 entfernt, ask-Regeln unverändert) und Zeilen 219 bis 220. Grep nach Schritt 7, worktree remove und aufräum außerhalb von backlog/tasks findet keine weitere Stelle mit altem Ablauf; backlog/docs enthält keine.
- K3: DoD 5 und 6 abgehakt, DoD 1 bis 4 in den Notizen als entfällt begründet.
- K4, K5, K13: Diff ändert nur CLAUDE.md und die Task-Datei (git diff --stat), kein Programmcode, keine Build-Dateien. PR-Checks trotzdem grün (gh pr checks 61, Stand 16d15bb).
- K8: Nur die im Task genannten Abschnitte von CLAUDE.md geändert.
- K11: Keine Namen, Adressen oder Secrets im Diff; Commit-Autor nutzt die GitHub-noreply-Adresse.

Blockierend:
- keine

Hinweise:
- K9: Beschreibung, Plan (Schritte 1 und 2) und der Abschnitt „Umsetzung“ der Notizen beschreiben noch den ersten Stand: „Claude Code löscht keine Worktrees und Branches mehr, auch nicht nach einem Auto-Merge“ bzw. „Schritt 6: … meldet den Merge, statt aufzuräumen“. Der Nachtrag korrigiert das, die Task-Datei widerspricht sich aber in sich (backlog task view 67, Description und Implementation Notes). Beschreibung und Umsetzungsnotiz an den Nachtrag angleichen.
- K12: Die Beschreibung von PR #61 zeigt noch die alten AC 1 und 2 („Claude Code führt git worktree remove und git branch -D nicht aus“, „endet … mit einer Meldung an den Entwickler“) und unter „Änderungen“ den alten Schritt 6 und 7; sie weicht damit von der Task-Datei ab (gh pr view 61). Nach dem Push von 7c10862 anpassen. Label low-risk fehlt zu Recht, der PR ändert CLAUDE.md.
- K2: CLAUDE.md Zeile 148 nutzt `git -C ../Sprachgarten-worktrees/<branch>`, einen Pfad relativ zum Hauptordner, während die übrigen Zeilen `<Hauptordner>` als Platzhalter nehmen und Zeile 146 betont, die Sitzung müsse den Ordner nicht wechseln. Eine im Worktree gestartete Sitzung löst den Pfad zu Sprachgarten-worktrees/Sprachgarten-worktrees/<branch> auf; der Befehl scheitert dann, und branch -D bricht ab, weil der Branch noch ausgecheckt ist. Das schlägt sicher fehl, ohne Schaden; ein absoluter Platzhalter (z. B. `<Hauptordner>/../Sprachgarten-worktrees/<branch>`) wäre eindeutig. Kleine Unschärfe, der Entwickler entscheidet.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Den Worktree-Ordner räumt nach dem Merge nur noch der Entwickler per Hand auf, wann es ihm passt. Den Branch löscht Claude Code weiter, nachdem es ihn mit git switch --detach vom Worktree gelöst hat. CLAUDE.md Schritt 6 und 7 sowie die Verweise in Secrets und Stolperfallen sind angepasst.
<!-- SECTION:FINAL_SUMMARY:END -->
