---
id: SG-152
title: Erledigte Tasks aus dem aktiven Backlog auslagern
status: Done
assignee:
  - '@claude'
created_date: '2026-12-29T10:44:46Z'
updated_date: '2026-12-29T14:10:05Z'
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
- [x] #1 Erledigte Tasks, deren PR gemergt ist, liegen außerhalb von `backlog/tasks/` und lassen sich weiter mit `backlog task view` lesen
- [x] #2 Tasks mit offenen Teilaufgaben oder Abhängigkeiten offener Tasks bleiben erreichbar; Verweise darauf funktionieren weiter
- [x] #3 Der `projektmanager`, der Claude-Review und das Werkzeug für den Task-Ablauf finden die Task-Datei des geprüften Branches weiterhin
- [x] #4 Ein regelmäßiger Ablauf für das Auslagern ist festgelegt und beschrieben (wer, wann, mit welchem Befehl) und kollidiert nicht mit parallelen Sitzungen auf `main`
- [x] #5 Die Zahl der Dateien und die Größe von `backlog/tasks/` vorher und nachher sind in den Notizen festgehalten
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [x] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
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

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Messung (`ls backlog/tasks | wc -l`, `du -sb backlog/tasks`):

- Vorher: 184 Dateien, 1 739 866 Bytes (1,7 MB) in `backlog/tasks/`, davon 153 Done; `backlog/archive/tasks/` leer.
- Nachher: 51 Dateien, 305 665 Bytes (0,3 MB) in `backlog/tasks/`; 133 Dateien, 1 434 201 Bytes in `backlog/archive/tasks/`. Reine Umbenennungen, Inhalte unverändert (`git diff --cached -M`: 133 Renames, 0 Änderungen).

Umsetzung:

- `backlog task archive` (1.57.4) verschiebt nach `backlog/archive/tasks/`, ändert keine andere Datei. `backlog task view` liest ausgelagerte Tasks weiter (Status „Done (archived)“), `task list` und `search` blenden sie aus. Ein älterer Stand auf `origin/main` mit den Dateien unter `backlog/tasks/` holt sie trotz `check_active_branches` nicht zurück (geprüft im Worktree gegen `origin/main`). `backlog doctor`: keine Befunde.
- Neuer Befehl `task.py archive [--dry-run]`, `cleanup` ruft ihn nach jedem Merge auf; ein Fehler beim Auslagern lässt `cleanup` nicht scheitern. Auswahl in `archivable()`: Done, kein lokaler Branch `sg-<nr>-*`, nicht Eltern eines offenen Tasks, keine Abhängigkeit eines offenen Tasks, keine lokalen Änderungen. Commit nur der verschobenen Pfade, dann Push; Abgleich mit origin wie bei `start` (dazu `sync_main()` aus `start` herausgelöst).
- `task_file()` meldet einen ausgelagerten Task mit Hinweis auf `backlog task restore`.
- 20 Done-Tasks bleiben vorerst: Abhängigkeit eines offenen Tasks SG-10.7, 28, 47, 57, 59, 109, 115, 122; Eltern eines offenen Tasks SG-117, 149, 151; noch vorhandener lokaler Branch SG-86.2, 94, 96, 99, 109, 117, 118, 121, 123, 125, 150. Sie wandern beim jeweiligen `cleanup` bzw. sobald die offenen Tasks erledigt sind; alte Branches gemergter Tasks halten ihren Task, bis `cleanup <nr>` läuft.
- Erste Auslagerung im Branch mit derselben Auswahl wie `task.py archive` (`archivable()` gegen die Branches des Repos), damit die Zahlen hier stehen; ab dem Merge übernimmt `cleanup`.
- Doku: `tools/task/README.md` (Abschnitt `archive`: wer, wann, Befehl, Auswahl, parallele Sitzungen), Skill `aufraeumen`, `CLAUDE.md` Schritt 6, `AGENTS.md`, `.codex/rules/task.rules`, `README.md`.
- Rücksicht auf SG-149.1: `.github/` bleibt unverändert, vor allem `claude-review.yml`, damit die Claude-GitHub-App ein Token ausgibt und der schlankere Review an diesem PR (erster PR nach SG-149) läuft und gemessen werden kann. Wegen `CLAUDE.md`, `AGENTS.md`, `.claude/` und `.codex/` (Sperrliste doc-5 K12) merged der Entwickler.
- AC #3: Die Task-Datei eines Branches ist während Review und PR nie Done auf `main` und hat einen lokalen Branch, liegt also immer unter `backlog/tasks/`. `projektmanager`, Claude-Review (`claude-review.yml` Schritt 1, doc-5 „Gegenstand des Reviews“) und `task.py start/pr/compact-reviews` brauchen keine Änderung.
- AC #4, parallele Sitzungen: Der Commit enthält nur die verschobenen Pfade; Task-Dateien mit lokalen Änderungen werden übersprungen; ist `main` zugleich ahead und behind, bricht der Befehl vor jeder Änderung ab; ein abgelehnter Push hinterlässt einen reinen Backlog-Commit, den der nächste `start` pusht.
- DoD #4 entfällt: keine UI-Änderung.

- Prüfläufe: `python -B -m unittest discover -s tools/task` (62 OK), `-s .codex/hooks` OK, `python -m unittest discover -s .claude/hooks` OK; `./gradlew --no-daemon assembleDebug testDebugUnitTest spotlessCheck lint` grün (erster Lauf im geteilten Daemon scheiterte an KSP `Could not initialize class PluginEnabler`, ohne Bezug zum Diff).

### Review SG-152 (Projektmanager, 2026-12-29)

Geprüft: sg-152-erledigte-tasks-auslagern, Stand 660c147
Prüfläufe: `python -B -m unittest discover -s tools/task` 62 OK, `-s .codex/hooks` OK, `python -m unittest discover -s .claude/hooks` OK, `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint` grün (gemeldet zu 660c147, Worktree sauber; Gradle wäre mangels Code- und Build-Dateien nicht nötig gewesen)

ok: K1, K2, K3, K4, K6, K7, K8, K9, K10, K11
entfällt: K5 (keine Fachlogik in core), K12 (noch kein PR; der Diff berührt die Sperrliste mit CLAUDE.md, AGENTS.md, .claude/, .codex/, also kein low-risk)

Blockierend:
- keine

Hinweise:
- K13: `archivable()` entscheidet nach dem Status aus `backlog task list --json`; bei `check_active_branches: true` kann dieser Stand aus einem anderen Branch stammen. Vor dem Verschieben wird der Status der Datei auf main nicht geprüft, obwohl `tools/task/README.md` „Status Done auf main“ zusagt. Der Ausschluss lokaler Branches `sg-<nr>-*` deckt den Normalfall ab; ein billiger Schutz wäre `front_matter(matches[0])["status"] == "Done"` in `archive()` (tools/task/task.py, Schleife über `archivable(...)`). Ohne konkretes Szenario nur Hinweis.
- K13: Scheitert `backlog task archive` oder die Zielprüfung beim n-ten Task, bleiben die zuvor verschobenen Dateien unkommittet im Hauptordner liegen (tools/task/task.py, Schleife vor `git add`). Ein späterer `archive`-Lauf findet sie nicht mehr unter `backlog/tasks/` und überspringt sie; aufräumen muss dann jemand von Hand. Die Fehlermeldung „Erst prüfen“ nennt das nicht.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Erledigte Tasks liegen jetzt unter `backlog/archive/tasks/`: 133 von 184 Dateien ausgelagert, `backlog/tasks/` von 1,7 MB auf 0,3 MB. Neuer Befehl `task.py archive [--dry-run]`, den `cleanup` nach jedem Merge aufruft; er lässt Tasks mit Branch, offenen Teilaufgaben oder offenen Abhängigen stehen, committet nur die verschobenen Pfade und pusht. `backlog task view` liest ausgelagerte Tasks weiter. Doku in `tools/task/README.md`, Skill `aufraeumen`, CLAUDE.md, AGENTS.md. `.github/` unverändert, damit der Claude-Review an diesem PR für SG-149.1 gemessen werden kann.
<!-- SECTION:FINAL_SUMMARY:END -->
