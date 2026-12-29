---
id: SG-157
title: Erst hören auf dem Handy mit echter Stimme prüfen
status: To Do
assignee: []
created_date: '2026-12-29T16:00:09Z'
updated_date: '2026-12-29T17:13:52Z'
labels:
  - audio
  - ui
dependencies:
  - SG-127
  - SG-159
priority: medium
type: task
ordinal: 160000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Folge aus SG-127 (doc-12 I3.8, doc-15 T4.4). Der Pool-Emulator hat keine spanische Stimme; im Emulator ist nur der Fall ohne Stimme belegt, die Höransichten per Screenshot-Test und die Abläufe per ViewModel-Tests. Der Entwickler prüft „Erst hören“ mit Release-Build und echter Stimme auf dem Handy. Fallen dabei Fehler auf, entstehen daraus eigene Tasks.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Geschichte in „Lesen“: „Erst hören“ aus dem Archiv und aus der offenen Geschichte; erster Satz spielt, Weiter, Zurück, Nochmal und Langsamer wirken hörbar; eine Frage lässt sich vor dem Aufdecken beantworten; „Text aufdecken“ zeigt die normale Leseansicht
- [ ] #2 Lesetext in „Text lesen“: dieselben Punkte ohne Fragen; Platzhalter werden nicht vorgelesen
- [ ] #3 Mit „Ohne Ton“ spielt beim Start nichts von selbst, die Knöpfe spielen
- [ ] #4 Ergebnis und eventuelle Funde in den Notizen festgehalten, Funde als eigene Tasks angelegt
<!-- AC:END -->
