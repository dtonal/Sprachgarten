---
id: SG-14
title: Claude-Code-GitHub-Action für PR-Reviews einrichten
status: To Do
assignee: []
created_date: '2026-12-02T09:47:06Z'
labels:
  - setup
  - workflow
  - qualitaet
milestone: m-0
dependencies:
  - SG-4
  - SG-12
  - SG-13
references:
  - https://code.claude.com/docs/en/github-actions
  - https://code.claude.com/docs/en/code-review
priority: medium
type: chore
ordinal: 9500
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Claude-Code-GitHub-Action per /install-github-app einrichten. Review-Workflow so konfigurieren, dass er bei jedem PR (opened, synchronize) mit dem Review-Prompt aus SG-13 läuft, das Ergebnis als Review im PR postet und bei blockierenden Befunden mit Fehler endet, damit der Job als erforderliche Prüfung taugt. Authentifizierung per OAuth-Token des Claude-Abos oder API-Key als Repo-Secret.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Claude GitHub App ist für das Repo installiert und das Secret hinterlegt
- [ ] #2 Review-Workflow läuft bei jedem neuen oder aktualisierten PR
- [ ] #3 Review nutzt die Kriterien aus SG-13 und postet das Ergebnis im PR
- [ ] #4 Bei blockierenden Befunden schlägt der Job fehl, sonst ist er grün
- [ ] #5 Ein Test-PR mit absichtlich verletztem Akzeptanzkriterium wird korrekt blockiert
<!-- AC:END -->
