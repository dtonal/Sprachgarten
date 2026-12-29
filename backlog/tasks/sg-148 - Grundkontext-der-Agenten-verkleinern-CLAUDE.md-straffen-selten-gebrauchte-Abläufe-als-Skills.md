---
id: SG-148
title: >-
  Grundkontext der Agenten verkleinern: CLAUDE.md straffen, selten gebrauchte
  Abläufe als Skills
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-29T10:44:08Z'
updated_date: '2026-12-29T11:49:17Z'
labels: []
milestone: m-5
dependencies:
  - SG-147
priority: medium
type: chore
ordinal: 151000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
CLAUDE.md ist auf rund 30 KB angewachsen, das sind etwa 8–9k Tokens. Sie wird in jede Sitzung und jeden Subagenten geladen, und Codex liest sie laut AGENTS.md zusätzlich vollständig. Ein großer Teil wird nur in seltenen Fällen gebraucht: Aufräumen von Worktrees mit Sonderfällen unter Windows, Interna des Claude-Review-Workflows, Einzelheiten zu den Secrets und deren Wartung, Lexikon-Anreicherung und Auslieferung. Der CRITICAL-Block verlangt außerdem, dass jede Sitzung die Backlog-Übersicht liest, obwohl der projektspezifische Ablauf schon in CLAUDE.md steht. Ein kleinerer Grundkontext spart in jeder Sitzung Tokens und lenkt die Aufmerksamkeit auf die Regeln, die immer gelten. Selten gebrauchte Abläufe laden als Skills (`.claude/skills/`, für Codex gleichwertig) nur bei Bedarf.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 CLAUDE.md ist höchstens etwa ein Drittel so groß wie vorher und enthält weiter alle immer geltenden Regeln: Befehle, Architekturregeln, Konventionen, Grundregeln des Git-Ablaufs, Datenschutz, Verbote zu Secrets und Löschen
- [ ] #2 Selten gebrauchte Abläufe (mindestens Aufräumen, Emulator-Prüfung, Auslieferung nach doc-10, Lexikon-Werkzeuge, Wartung der Secrets und des Review-Workflows) liegen als Skills oder verlinkte Dokumente vor, und CLAUDE.md nennt in einer Zeile je Ablauf, wann er zu laden ist
- [ ] #3 Keine Regel geht verloren: Eine Gegenüberstellung alt/neu in den Task-Notizen zeigt für jeden entfernten Abschnitt, wo er jetzt steht
- [ ] #4 Die Pflicht, die Backlog-Übersicht in jeder Sitzung zu lesen, ist auf die Fälle beschränkt, in denen sie gebraucht wird (z. B. Tasks anlegen)
- [ ] #5 AGENTS.md verweist auf dieselben Quellen und wiederholt keine Regeln aus CLAUDE.md, die dort schon stehen (z. B. Sperrliste)
- [ ] #6 Die Größe von CLAUDE.md vorher und nachher ist in den Notizen festgehalten
- [ ] #7 Eine Probesitzung (Claude Code und Codex) findet über die Verweise den Ablauf für Task-Start und Aufräumen ohne Rückfrage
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
1. Bestand aufnehmen: CLAUDE.md (Größe, Abschnitte) und AGENTS.md; prüfen, welche Dokumente und Werkzeuge auf Abschnitte der CLAUDE.md verweisen.
2. Selten gebrauchte Abläufe als Skills unter `.claude/skills/<name>/SKILL.md` auslagern, je mit kurzer Beschreibung, wann sie zu laden sind: Geräteprüfung im Emulator, Aufräumen von Branch und Worktree, Auslieferung (Verweis auf doc-10), Lexikon-Werkzeuge, Secrets und deren Wartung, Claude-Review-Workflow und Branch-Schutz, KI-Funktionen der App (Interna).
3. CLAUDE.md auf die immer geltenden Regeln kürzen (Ziel höchstens etwa ein Drittel): Befehle, Architekturregeln, Konventionen, Grundregeln des Git-Ablaufs mit den Befehlen von `task.py`, Datenschutz, Verbote zu Secrets und Löschen, Stolperfallen in Kurzform, dazu eine Zeile je ausgelagertem Ablauf. Den CRITICAL-Block auf die Fälle beschränken, in denen die Backlog-Übersicht gebraucht wird.
4. AGENTS.md auf Verweise umstellen: CLAUDE.md und dieselben Skill-Dateien per Pfad, keine wiederholten Regeln (Sperrliste nur noch über doc-5 K12).
5. Gegenüberstellung alt/neu und Größe vorher/nachher in den Notizen; Probesitzungen (Claude Code und Codex) für Task-Start und Aufräumen durchführen bzw. dokumentieren.
6. Prüfungen (Build, Tests, spotless, lint, Hook-Tests), Review mit `projektmanager`, PR ohne `low-risk` (Sperrliste: CLAUDE.md, AGENTS.md, `.claude/`).
<!-- SECTION:PLAN:END -->
