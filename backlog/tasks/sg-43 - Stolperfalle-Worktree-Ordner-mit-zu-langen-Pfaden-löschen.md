---
id: SG-43
title: 'Stolperfalle: Worktree-Ordner mit zu langen Pfaden löschen'
status: Done
assignee:
  - '@claude'
created_date: '2026-12-05T20:13:00Z'
updated_date: '2026-12-05T20:14:14Z'
labels:
  - workflow
dependencies: []
priority: low
ordinal: 48000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Beim Aufräumen von SG-27 brach git worktree remove mit „Filename too long“ ab: Pfade im build-Ordner des Worktrees überschritten die Windows-Grenze. Git hatte den Worktree schon abgemeldet, der Ordner blieb liegen. Der Ablauf in CLAUDE.md (Schritt 7, Stolperfallen) nennt diesen Fall noch nicht.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 CLAUDE.md beschreibt in Schritt 7 und unter Stolperfallen, wie ein Worktree-Ordner mit zu langen Pfaden gelöscht wird
- [x] #2 Der beschriebene Befehl nutzt einen ausgeschriebenen Pfad ohne Variablen und läuft über die Rückfrage aus SG-36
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
CLAUDE.md: Schritt 7 um einen Unterpunkt für „Filename too long“ ergänzen, Stolperfallen um einen Eintrag. Branch, PR.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
DoD #1–#4 entfallen: Der Task ändert nur CLAUDE.md, keinen Code und keine UI.
Der Befehl stammt aus dem Aufräumen von SG-27 (05.12.2026), dort erfolgreich ausgeführt. Remove-Item fällt unter die ask-Regeln aus SG-36 und fragt den Entwickler. Der Pfad ist ausgeschrieben, nur <branch> ist Platzhalter; er enthält keinen Benutzernamen.

### Review SG-43 (Projektmanager, 2026-12-05)

Geprüft: Branch sg-43-worktree-lange-pfade, Stand 3754caa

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

Blockierend:
- keine

Hinweise:
- K6: Der neue Befehl in CLAUDE.md Schritt 7 nennt einen absoluten Pfad mit Laufwerk (`D:\workspace\android\Sprachgarten-worktrees\<branch>`), der Rest von CLAUDE.md beschreibt Worktrees relativ (`../Sprachgarten-worktrees/<branch>`). Das Präfix `\?\` verlangt einen absoluten Pfad, der Pfad enthält keinen Benutzernamen, und AC #2 fordert ausdrücklich einen ausgeschriebenen Pfad. Reine Information, keine Entscheidung nötig (CLAUDE.md, Diff-Hunk @@ -153 +153).

Belege:
- K1: Branch sg-43-worktree-lange-pfade, ein Commit 3754caa „SG-43: Stolperfalle: Worktree-Ordner mit zu langen Pfaden löschen“.
- K2: AC #1 erfüllt durch neuen Absatz in Schritt 7 (nach Unterpunkt 3) und neuen Stolperfallen-Eintrag „Filename too long“. AC #2 erfüllt: `Remove-Item -LiteralPath` mit ausgeschriebenem Pfad ohne Variablen, nur `<branch>` als Platzhalter; `.claude/settings.json` Zeile 46 enthält die ask-Regel `PowerShell(Remove-Item *)` aus SG-36.
- K3: DoD #5 und #6 abgehakt, #1 bis #4 in den Notizen als „entfällt“ begründet (nur CLAUDE.md geändert).
- K4/K5: Diff enthält nur CLAUDE.md und die Task-Datei, keine Code-, Build- oder Hook-Dateien.
- K8: Merge-Basis c035591 entspricht origin/main; keine fremden Commits.
- K9: Status Done, Assignee @claude, Plan, Notizen und Final Summary vorhanden, Task-Datei im Diff; Arbeitsbaum sauber (git status).
- K11: Kein Klarname, keine E-Mail, kein Benutzername im Pfad, keine Secrets, kein an den Reviewer gerichteter Text.
- K12: Noch kein PR (gh pr list --head ohne Ergebnis). Ein PR, der CLAUDE.md ändert, darf nach K12 kein Label low-risk bekommen.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
CLAUDE.md nennt in Schritt 7 und unter Stolperfallen den Fall „Filename too long“ beim Löschen eines Worktrees: Ursache sind zu lange Pfade im build-Ordner. Den restlichen Ordner löscht man per Remove-Item mit dem Präfix für lange Pfade, danach folgt git worktree prune.
<!-- SECTION:FINAL_SUMMARY:END -->
