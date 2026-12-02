---
id: SG-13
title: Projektmanager-Rolle und Review-Kriterien definieren
status: To Do
assignee: []
created_date: '2026-12-02T09:46:56Z'
labels:
  - konzept
  - workflow
  - qualitaet
milestone: m-0
dependencies:
  - SG-6
priority: high
type: task
ordinal: 7500
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Festlegen, was das Review eines Tasks prüft: Akzeptanzkriterien tatsächlich erfüllt, Tests/Lint grün, Konsistenz mit ADRs und Konzept-Docs, kein Scope Creep, Task-Notizen und Abschlusszusammenfassung vorhanden, Folge-Tasks angelegt. Festlegen, was blockierend ist (Review schlägt fehl) und was nur Hinweis ist. Ergebnis: Review-Prompt, der sowohl als lokaler Subagent (.claude/agents/projektmanager.md, nur Lese- und Backlog-Werkzeuge) als auch als Prompt der GitHub Action genutzt wird.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Prüfkriterien sind als Liste dokumentiert
- [ ] #2 Blockierende und nicht blockierende Befunde sind klar unterschieden
- [ ] #3 .claude/agents/projektmanager.md existiert und hat keine Schreibrechte auf Code
- [ ] #4 Der Agent hat ein Review für einen Beispiel-Task erfolgreich durchgeführt und als Task-Kommentar abgelegt
<!-- AC:END -->
