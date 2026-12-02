---
id: SG-7
title: Tests, Lint und Definition of Done einrichten
status: To Do
assignee: []
created_date: '2026-12-01T18:43:09Z'
updated_date: '2026-12-02T18:30:41Z'
labels:
  - setup
  - qualitaet
milestone: m-0
dependencies:
  - SG-5
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: high
type: task
ordinal: 7000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Unit-Test-Setup und Lint/Formatter (z. B. ktlint oder detekt) einrichten, damit Claude Code selbst prüfen kann, ob eine Aufgabe fertig ist. Die Abhängigkeitsregel zwischen Kern und Sprachmodulen (doc-3 E5) wird automatisch geprüft. Projektweite Definition of Done in Backlog.md hinterlegen (z. B. Tests grün, Lint sauber, Task-Notizen aktualisiert, UI-Änderungen im Emulator geprüft).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 `./gradlew testDebugUnitTest` läuft grün; das Test-Setup für die Fachlogik in core (JVM-Tests, ggf. Coroutines-Test) ist eingerichtet
- [ ] #2 Lint/Formatter ist eingerichtet und per Gradle-Befehl ausführbar
- [ ] #3 Projektweite Definition of Done ist in Backlog.md hinterlegt, inkl. Emulator-Nachweis bei UI-Änderungen (CLAUDE.md)
- [ ] #4 Die Abhängigkeitsregel aus doc-3 E5 (core kennt nur lang.api, nur di kennt lang.es/lang.sv) wird automatisch geprüft (z. B. Architektur-Test) und ein Verstoß lässt den Testlauf fehlschlagen
<!-- AC:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-02 (Projekt-Review): AC #1 auf den Testbefehl aus der CLAUDE.md umgestellt (vorher `./gradlew test`, durch den Template-Test schon erfüllt). AC #4 ergänzt: doc-3 E5 weist die automatische Prüfung der Abhängigkeitsregel dieser Task zu.
<!-- SECTION:NOTES:END -->
