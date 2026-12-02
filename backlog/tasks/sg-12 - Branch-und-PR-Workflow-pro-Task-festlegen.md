---
id: SG-12
title: Branch- und PR-Workflow pro Task festlegen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T09:46:54Z'
updated_date: '2026-12-02T18:13:25Z'
labels:
  - setup
  - workflow
milestone: m-0
dependencies:
  - SG-4
  - SG-6
priority: high
type: docs
ordinal: 6500
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Arbeitsablauf für Claude Code definieren und in der CLAUDE.md festhalten: pro Task ein Branch (Schema sg-<nr>-<kurztitel>), Umsetzung inkl. aktualisierter Task-Datei committen, PR per gh pr create öffnen (Titel mit Task-ID, Beschreibung mit Verweis auf Task und Akzeptanzkriterien). Merge = Task Done.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Branch-Namensschema ist in der CLAUDE.md beschrieben
- [x] #2 Ablauf Umsetzung → Commit → PR ist in der CLAUDE.md beschrieben
- [x] #3 PR-Vorlage (.github/pull_request_template.md) mit Task-ID und Akzeptanzkriterien existiert
- [x] #4 Ein erster Test-PR wurde nach dem Ablauf erstellt
- [x] #5 Arbeit an einem Task im eigenen Git-Worktree ist in der CLAUDE.md beschrieben, inkl. Ort, Einrichtung, Backlog-Nutzung und Aufräumen
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Ziel: Ablauf pro Task (Branch, Worktree, Commit, PR, Merge) in der CLAUDE.md festhalten, PR-Vorlage anlegen, Ablauf mit einem echten PR erproben.

Erweiterung gegenüber der Beschreibung (Wunsch des Entwicklers): Jeder Task bekommt neben dem Branch einen eigenen Git-Worktree, damit mehrere Tasks parallel in getrennten Claude-Code-Sitzungen laufen können.

Schritte:
1. CLAUDE.md, Abschnitt „Git“ wird zu „Arbeitsablauf pro Task“:
   - Branch `sg-<nr>-<kurztitel>` von aktuellem `main`.
   - Worktree als Geschwisterordner außerhalb des Projekts: `../Sprachgarten-worktrees/sg-<nr>-<kurztitel>` (nicht im Projektordner, damit Gradle, Android Studio und Backlog.md ihn nicht mitscannen). Anlegen: `git worktree add ../Sprachgarten-worktrees/<branch> -b <branch> main`.
   - Einrichtung des Worktrees: ignorierte lokale Dateien (`local.properties`, `CLAUDE.local.md`) aus dem Hauptordner kopieren.
   - Pro Worktree eine eigene Claude-Code-Sitzung, gestartet im Worktree-Ordner.
   - Backlog-Änderungen im Worktree mit der `backlog`-CLI aus dem Worktree-Ordner, nicht über den MCP-Server, weil der an den Hauptordner gebunden ist und sonst in den falschen Branch schreibt.
   - Ablauf: Task auf In Progress → Plan → Umsetzung → Tests/Lint → Commit (inkl. Task-Datei) → Push → `gh pr create` mit Vorlage → Merge durch den Entwickler (Squash) → Worktree und Branch entfernen. Merge = Task Done.
   - Task-Status Done wird vor dem PR im Branch gesetzt, damit er mit dem Merge auf `main` landet.
   - Hinweise zu Parallelität: ein Emulator wird geteilt (APK-Installationen überschreiben sich), neue Tasks möglichst auf `main` anlegen, um ID-Kollisionen zu vermeiden.
2. `.github/pull_request_template.md` mit Task-ID, Link auf die Task-Datei, Akzeptanzkriterien als Checkliste, Prüfnachweis (Build/Tests/Emulator).
3. Test-PR: SG-12 selbst als erster PR nach dem Ablauf (Kriterium #4).

SG-12 selbst läuft ausnahmsweise im Hauptordner auf Branch `sg-12-pr-workflow`, weil der Ablauf erst mit diesem Task festgelegt wird.

Offene Entscheidungen zu Worktree-Ort und Merge-Strategie wurden vor der Umsetzung mit dem Entwickler geklärt (siehe unten).

Entscheidungen des Entwicklers (2026-12-02): Worktrees werden Teil von SG-12 (neues Akzeptanzkriterium #5). Ort: Geschwisterordner `../Sprachgarten-worktrees/<branch>`. Merge-Strategie: Squash-Merge, Commit-Titel `SG-<nr>: <Titel>`.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-02: Worktree-Ablauf mit einem Wegwerf-Worktree (`../Sprachgarten-worktrees/wt-probe`) erprobt: `backlog`-CLI aus dem Worktree liest und schreibt die Task-Dateien des Worktrees, der Backlog-MCP-Server schreibt in den Hauptordner. `./gradlew help` lief im Worktree nach dem Kopieren von `local.properties` (ca. 30 s beim ersten Lauf). Wegwerf-Worktree und Branch danach entfernt.

`gh` ist installiert und angemeldet, liegt in dieser Claude-Code-Sitzung aber nicht im PATH (vermutlich nach dem Start der Sitzung installiert). Nach einem Neustart der Sitzung sollte `gh` direkt funktionieren.

Zusätzlich festgelegt: Der Hauptordner bleibt auf `main`; Backlog-Pflege ohne Umsetzung (Tasks anlegen, planen) wird dort direkt committet, damit Task-IDs nicht in parallelen Branches doppelt vergeben werden. Claude Code merged nicht; gemergt wird per Squash durch den Entwickler.

2026-12-02: Erster PR nach dem Ablauf erstellt: https://github.com/dtonal/Sprachgarten/pull/1
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Arbeitsablauf pro Task festgelegt und in der CLAUDE.md beschrieben (Abschnitt „Arbeitsablauf pro Task“ ersetzt den bisherigen Abschnitt „Git“).

- Jeder Task läuft auf einem eigenen Branch `sg-<nr>-<kurztitel>` in einem eigenen Git-Worktree unter `../Sprachgarten-worktrees/<branch>`, damit mehrere Tasks parallel in getrennten Claude-Code-Sitzungen bearbeitet werden können.
- Ablauf: Worktree anlegen (inkl. Kopie von `local.properties` und `CLAUDE.local.md`), Task starten, umsetzen und prüfen, Task im Branch abschließen, Push und `gh pr create`, Squash-Merge durch den Entwickler, Worktree und Branch aufräumen. Merge = Task Done.
- Im Worktree wird das Backlog über die `backlog`-CLI gepflegt, weil der MCP-Server an den Hauptordner gebunden ist. Neue Tasks entstehen im Hauptordner auf `main`.
- Hinweise für paralleles Arbeiten: gemeinsamer Emulator, Konflikte bei zentralen Dateien, geteilter Gradle-Daemon.
- PR-Vorlage `.github/pull_request_template.md` mit Task-ID, Task-Datei, Akzeptanzkriterien, Prüfnachweis und Hinweisen für das Review.

Prüfung: Worktree-Ablauf mit einem Wegwerf-Worktree erprobt (CLI-Schreibzugriffe landen im Worktree, Gradle läuft dort). Dieser Task ist der erste PR nach dem neuen Ablauf. Ausnahme: SG-12 selbst lief im Hauptordner, weil der Ablauf erst hier festgelegt wurde.
<!-- SECTION:FINAL_SUMMARY:END -->
