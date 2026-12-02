---
id: SG-29
title: Worktree-Ablauf gegen ungepushte Commits und gesperrte Ordner absichern
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T19:12:17Z'
updated_date: '2026-12-02T19:35:21Z'
labels:
  - setup
  - workflow
milestone: m-0
dependencies: []
priority: medium
type: docs
ordinal: 30000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Beim Aufräumen nach SG-11 sind zwei Schwachstellen im Ablauf aus SG-12 aufgefallen:

1. Ein Backlog-Commit lag nur lokal auf main. Der SG-11-Worktree wurde von diesem Stand abgezweigt, der Squash-Merge von PR #3 hat den Commit mitgenommen, und lokales main lief danach von origin/main auseinander.
2. Der Worktree-Ordner ließ sich nach git worktree remove nicht löschen, weil Prozesse ihn als Arbeitsverzeichnis offen hielten: der Gradle-Daemon (./gradlew), der adb-Server (adb install) und die eigene Claude-Code-Sitzung. Der adb-Server läuft auch nach dem Ende der Sitzung weiter.

Der Ablauf in CLAUDE.md soll beides verhindern.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Schritt 1 prüft vor dem Anlegen des Worktrees, dass main weder vor noch hinter origin/main liegt, und pusht Backlog-Commits vorher
- [x] #2 Schritt 7 beendet vor git worktree remove Gradle-Daemons und adb-Server und wird aus einer Sitzung ausgeführt, die nicht im Worktree steht
- [x] #3 Stolperfallen nennen die Ursache, wenn Windows den Worktree-Ordner als belegt meldet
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
1. CLAUDE.md Schritt 1: Prüfung von main gegen origin/main, Push von Backlog-Commits
2. CLAUDE.md Schritt 7: Gradle-Daemons und adb-Server vor git worktree remove beenden, Aufräumen nur aus Sitzung außerhalb des Worktrees
3. Stolperfallen: belegter Worktree-Ordner unter Windows
4. PR
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Zusätzlich aufgenommen (beim Aufräumen nach SG-11 ebenfalls aufgefallen): adb muss im PATH liegen; typografische Anführungszeichen zerlegen backlog-Argumente in Windows PowerShell 5.1.

### Review SG-29 (Projektmanager, 2026-12-02)

Geprüft: PR #4 (Branch sg-29-worktree-ablauf-absichern, bereits per Squash gemergt), Stand a3820b4

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | Hinweis |
| K4 Build, Tests, Stil | entfällt |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | Hinweis |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung | Hinweis |

Blockierend:
- keine

Hinweise:
- K3: Alle sechs DoD-Punkte sind nicht abgehakt. #5 (AC abgehakt, Notizen, Final Summary) und #6 (keine privaten Daten) treffen zu und sind inhaltlich erfüllt, aber nicht abgehakt. #1 bis #4 (Build, Tests, Lint, Emulator) treffen bei einer reinen Doku-Änderung nicht zu, sind aber in den Task-Notizen nicht als „entfällt“ vermerkt; das steht nur in der PR-Beschreibung unter „Prüfung“ (Task-Datei, Abschnitt Definition of Done und Implementation Notes).
- K8: Zwei Stolperfallen gehen über die AC hinaus (`adb` im PATH, typografische Anführungszeichen in PowerShell 5.1). Klein, direkt zugehörig und in den Implementation Notes sowie im PR unter „Hinweise für das Review“ genannt (CLAUDE.md, letzte zwei Zeilen im Abschnitt Stolperfallen).
- K12: Die Akzeptanzkriterien im PR sind gekürzt und weichen im Wortlaut von der Task-Datei ab, z. B. #1 ohne „weder vor noch hinter“, #2 ohne „vor git worktree remove“ (gh pr view 4, Abschnitt Akzeptanzkriterien). Die Vorlage verlangt, sie aus der Task-Datei zu übernehmen. Sonst folgt die Beschreibung der Vorlage, „Prüfung“ begründet die gestrichenen Punkte.

Belege zu den ok-Kriterien:
- K1: Commit- und PR-Titel „SG-29: Worktree-Ablauf gegen ungepushte Commits und gesperrte Ordner absichern (#4)“, Branch sg-29-worktree-ablauf-absichern (gh pr view 4 --json headRefName).
- K2: AC #1 durch `git fetch`, `git status -sb`, `git push` (nur falls ahead) und die Regel „ahead und behind zugleich: Entwickler fragen“ in Schritt 1; AC #2 durch `./gradlew --stop` und `adb kill-server` vor `git worktree remove` sowie „aus einer Sitzung, die nicht im Worktree steht“ in Schritt 7; AC #3 durch die neue Stolperfalle zum belegten Worktree-Ordner (git diff a3820b4~1 a3820b4, CLAUDE.md).
- K4: Diff enthält nur CLAUDE.md und die Task-Datei, keine Code- oder Build-Dateien (git show --stat a3820b4). PR-Check GitGuardian: pass (gh pr checks 4).
- K6/K7: Texte auf Deutsch; Squash-Regel und E19 aus doc-3 werden nicht berührt, die Ergänzung zu ungepushten main-Commits stützt die Squash-Titel-Regel aus doc-3 E19.
- K8: Der vorangehende Backlog-Commit d58c9a3 ist nicht im Squash-Commit enthalten (2 Dateien in a3820b4).
- K9: Task-Datei im Diff, Status Done, Assignee @claude, Plan, Notes und Final Summary vorhanden.
- K11: Keine Namen, E-Mail-Adressen (nur noreply im Co-authored-by), absoluten Benutzerpfade oder Secrets im Diff und in der Commit-Nachricht; Pfad als Platzhalter `<Android-SDK>/platform-tools`.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
CLAUDE.md-Ablauf abgesichert:
- Grundregeln: Backlog-Commits auf main sofort pushen
- Schritt 1: main per git status -sb gegen origin/main prüfen, bei ahead zuerst pushen, bei Abweichung den Entwickler fragen
- Schritt 7: aus einer Sitzung außerhalb des Worktrees aufräumen, vorher ./gradlew --stop und adb kill-server
- Stolperfallen: gesperrter Worktree-Ordner, adb im PATH, typografische Anführungszeichen in PowerShell
<!-- SECTION:FINAL_SUMMARY:END -->
