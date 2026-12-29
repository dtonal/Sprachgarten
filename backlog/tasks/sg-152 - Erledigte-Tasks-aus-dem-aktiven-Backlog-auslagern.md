---
id: SG-152
title: Erledigte Tasks aus dem aktiven Backlog auslagern
status: To Do
assignee: []
created_date: '2026-12-29T10:44:46Z'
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
