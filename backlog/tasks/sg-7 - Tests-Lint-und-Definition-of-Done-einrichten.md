---
id: SG-7
title: Tests, Lint und Definition of Done einrichten
status: To Do
assignee: []
created_date: '2026-12-01T18:43:09Z'
labels:
  - setup
  - qualitaet
milestone: m-0
dependencies:
  - SG-5
priority: high
type: task
ordinal: 7000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Unit-Test-Setup und Lint/Formatter (z. B. ktlint oder detekt) einrichten, damit Claude Code selbst prüfen kann, ob eine Aufgabe fertig ist. Projektweite Definition of Done in Backlog.md hinterlegen (z. B. Tests grün, Lint sauber, Task-Notizen aktualisiert).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 ./gradlew test läuft mit mindestens einem Beispieltest grün
- [ ] #2 Lint/Formatter ist eingerichtet und per Gradle-Befehl ausführbar
- [ ] #3 Projektweite Definition of Done ist in Backlog.md hinterlegt
<!-- AC:END -->
