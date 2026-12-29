---
id: SG-152
title: Erledigte Tasks aus dem aktiven Backlog auslagern
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-29T10:44:46Z'
updated_date: '2026-12-29T13:47:58Z'
labels: []
milestone: m-5
dependencies: []
priority: low
type: chore
ordinal: 155000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
`backlog/tasks/` enthält alle 175 Tasks, die erledigten eingeschlossen, insgesamt rund 1,6 MB. `backlog/completed/` und das Archiv sind leer. Ausgaben von `task list`, `task search` und Grep-Suchen der Agenten sind dadurch voll mit erledigten Tasks. Das kostet Tokens und macht Duplikatsuchen ungenauer. Backlog.md kann erledigte Tasks auslagern, sie bleiben dabei lesbar.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Erledigte Tasks, deren PR gemergt ist, liegen außerhalb von `backlog/tasks/` und lassen sich weiter mit `backlog task view` lesen
- [ ] #2 Tasks mit offenen Teilaufgaben oder Abhängigkeiten offener Tasks bleiben erreichbar; Verweise darauf funktionieren weiter
- [ ] #3 Der `projektmanager`, der Claude-Review und das Werkzeug für den Task-Ablauf finden die Task-Datei des geprüften Branches weiterhin
- [ ] #4 Ein regelmäßiger Ablauf für das Auslagern ist festgelegt und beschrieben (wer, wann, mit welchem Befehl) und kollidiert nicht mit parallelen Sitzungen auf `main`
- [ ] #5 Die Zahl der Dateien und die Größe von `backlog/tasks/` vorher und nachher sind in den Notizen festgehalten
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
1. Verhalten von `backlog task archive` (1.57.4) prüfen: Ziel `backlog/archive/tasks/`, Lesbarkeit mit `task view`, Verweise (parent, dependencies), Wirkung von `check_active_branches` mit älteren Branches.
2. `tools/task/task.py archive`: im Hauptordner auf `main`; holt origin wie `start`, wählt Tasks mit Status Done ohne lokalen Branch `sg-<nr>-*`, die weder Eltern eines offenen Tasks noch Abhängigkeit eines offenen Tasks sind und keine lokalen Änderungen haben; lagert sie per `backlog task archive` aus, committet nur diese Pfade als `Backlog: erledigte Tasks auslagern` und pusht. Option `--dry-run`. Unit-Tests in `tools/task/test_task.py`.
3. `cleanup` ruft nach dem Merge `archive` auf (wer: der aufräumende Agent, wann: nach jedem Merge). `task_file` meldet ausgelagerte Tasks verständlich.
4. Doku: `tools/task/README.md`, Skill `aufraeumen`, README.md.
5. Erste Auslagerung im Branch, Dateien und Größe von `backlog/tasks/` vorher/nachher in den Notizen.
6. Rücksicht auf SG-149.1: `.github/` (v. a. `claude-review.yml`) bleibt unverändert, damit der neue Claude-Review an diesem PR läuft; danach Laufzeit und Umfang für SG-149.1 festhalten.
<!-- SECTION:PLAN:END -->
