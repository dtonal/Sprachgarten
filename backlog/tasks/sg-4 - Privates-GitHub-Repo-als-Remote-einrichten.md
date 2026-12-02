---
id: SG-4
title: Privates GitHub-Repo als Remote einrichten
status: To Do
assignee: []
created_date: '2026-12-01T18:42:52Z'
updated_date: '2026-12-02T09:46:52Z'
labels:
  - setup
milestone: m-0
dependencies:
  - SG-4.1
priority: high
type: chore
ordinal: 4000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Privates GitHub-Repo anlegen, als origin hinzufügen und pushen. Entscheidung: GitHub statt Forgejo, weil der geplante PR-Workflow mit Claude-Code-GitHub-Action, gh-CLI und Auto-Merge auf GitHub zugeschnitten ist. Dabei klären, welche Funktionen (Branch-Schutz, Auto-Merge) für private Repos im eigenen GitHub-Plan verfügbar sind.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Privates GitHub-Repo existiert
- [ ] #2 origin ist konfiguriert und der erste Push ist erfolgt
- [ ] #3 gh-CLI ist installiert und angemeldet
- [ ] #4 backlog-Warnung zu remoteOperations tritt nicht mehr auf
- [ ] #5 Geklärt und im Task notiert, ob Branch-Schutz und Auto-Merge im eigenen GitHub-Plan für private Repos verfügbar sind
<!-- AC:END -->

## Comments

<!-- COMMENTS:BEGIN -->
created: 2026-12-02T06:53:37Z

---

2026-12-02: Ziel auf GitHub festgelegt (vorher GitHub oder Forgejo). Abhängigkeit auf SG-4.1 ergänzt: Vor dem ersten Push werden private Informationen aus Dateien und Git-Historie entfernt.

---
<!-- COMMENTS:END -->
