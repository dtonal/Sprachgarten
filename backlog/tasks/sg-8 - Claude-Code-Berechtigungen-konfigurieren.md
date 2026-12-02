---
id: SG-8
title: Claude-Code-Berechtigungen konfigurieren
status: To Do
assignee: []
created_date: '2026-12-01T18:43:10Z'
updated_date: '2026-12-02T18:30:41Z'
labels:
  - setup
  - claude
milestone: m-0
dependencies:
  - SG-6
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: medium
type: chore
ordinal: 8000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
In .claude/settings.json die regelmäßig benötigten Befehle (Gradle-Builds/Tests/Lint, Git-Lesebefehle wie status/diff/log) freigeben, damit Claude Code nicht bei jedem Aufruf nachfragt. Ob `git commit` freigegeben wird, entscheidet der Entwickler bei der Umsetzung. Gefährliche Befehle (z. B. Push, Löschen) bewusst nicht freigeben. Als Zusatzschutz wird das Lesen typischer Secret-Dateien verboten (SG-3).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 .claude/settings.json ist im Repo vorhanden
- [ ] #2 Gradle-Befehle (Build, Tests, Lint) und Git-Lesebefehle laufen ohne Rückfrage; ob `git commit` freigegeben ist, ist mit dem Entwickler entschieden
- [ ] #3 Push und destruktive Befehle erfordern weiterhin Bestätigung
- [ ] #4 Leseverbote für Secret-Pfade sind eingetragen: ~/.android-signing/**, ~/.gradle/gradle.properties, *.jks, *.keystore, *.kdbx
<!-- AC:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-02 (aus SG-3): Als Zusatzschutz sollen die Berechtigungen Claude Code das Lesen typischer Secret-Dateien verbieten (z. B. *.jks, *.keystore, .env, gradle.properties im Benutzerverzeichnis und der in SG-3 festgelegte Secret-Ordner). Das ist keine harte Garantie, weil Shell-Befehle das umgehen könnten; der eigentliche Schutz ist, dass Secrets nie im Projektordner liegen (SG-3). Ob dafür ein eigenes Akzeptanzkriterium aufgenommen wird, vor Bearbeitung mit Person A klären.

2026-12-02 (aus SG-3): Leseverbote für Secrets aufnehmen: ~/.android-signing/**, ~/.gradle/gradle.properties, *.jks, *.keystore, *.kdbx (Passwortmanager-Datenbanken). Zusatzschutz, keine harte Garantie.

2026-12-02 (Projekt-Review): Die offene Frage aus der ersten Notiz ist mit der zweiten Notiz beantwortet; die Leseverbote sind jetzt AC #4. Beschreibung und AC #2 abgeglichen (vorher Beschreibung mit Git-Commit, AC nur Lesebefehle).
<!-- SECTION:NOTES:END -->
