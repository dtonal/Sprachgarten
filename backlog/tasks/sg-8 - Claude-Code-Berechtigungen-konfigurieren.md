---
id: SG-8
title: Claude-Code-Berechtigungen konfigurieren
status: To Do
assignee: []
created_date: '2026-12-01T18:43:10Z'
updated_date: '2026-12-02T16:59:34Z'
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
In .claude/settings.json die regelmäßig benötigten Befehle (Gradle-Builds/Tests, Git-Status/Diff/Commit) freigeben, damit Claude Code nicht bei jedem Aufruf nachfragt. Gefährliche Befehle (z. B. Push, Löschen) bewusst nicht freigeben.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 .claude/settings.json ist im Repo vorhanden
- [ ] #2 Gradle- und Git-Lesebefehle laufen ohne Rückfrage
- [ ] #3 Push und destruktive Befehle erfordern weiterhin Bestätigung
<!-- AC:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-02 (aus SG-3): Als Zusatzschutz sollen die Berechtigungen Claude Code das Lesen typischer Secret-Dateien verbieten (z. B. *.jks, *.keystore, .env, gradle.properties im Benutzerverzeichnis und der in SG-3 festgelegte Secret-Ordner). Das ist keine harte Garantie, weil Shell-Befehle das umgehen könnten; der eigentliche Schutz ist, dass Secrets nie im Projektordner liegen (SG-3). Ob dafür ein eigenes Akzeptanzkriterium aufgenommen wird, vor Bearbeitung mit Person A klären.

2026-12-02 (aus SG-3): Leseverbote für Secrets aufnehmen: ~/.android-signing/**, ~/.gradle/gradle.properties, *.jks, *.keystore, *.kdbx (Passwortmanager-Datenbanken). Zusatzschutz, keine harte Garantie.
<!-- SECTION:NOTES:END -->
