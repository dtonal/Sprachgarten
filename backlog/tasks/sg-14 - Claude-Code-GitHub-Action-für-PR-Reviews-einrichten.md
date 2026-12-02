---
id: SG-14
title: Claude-Code-GitHub-Action für PR-Reviews einrichten
status: To Do
assignee: []
created_date: '2026-12-02T09:47:06Z'
updated_date: '2026-12-02T18:30:42Z'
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
- [ ] #6 Workflow reagiert nur auf PRs und Kommentare des Repo-Besitzers; PRs oder Kommentare anderer Konten lösen keinen Claude-Lauf aus (doc-3 E19, Bedingung 4)
- [ ] #7 Die Repo-Einstellung, dass Workflows aus Fork-PRs externer Personen eine Freigabe brauchen, ist weiterhin aktiv
- [ ] #8 Das Repo-Secret für die Action hat der Entwickler per Hand hinterlegt (Claude Code erzeugt oder liest es nicht); der Abschnitt „Secrets“ der CLAUDE.md nennt es als zweites Secret neben dem Signierschlüssel, ohne Wert
<!-- AC:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-02 (aus SG-4): Das Repo ist öffentlich (doc-3 E19). Jeder kann Issues, PRs und Kommentare schreiben. Fork-PRs bekommen keine Secrets, Kommentar-Trigger (issue_comment, pull_request_review_comment) laufen aber im Kontext des Repos mit Secrets. Deshalb Trigger auf den Besitzer beschränken (z. B. über `author_association == 'OWNER'` bzw. die entsprechenden Optionen der Action) und keine Workflows mit `pull_request_target` verwenden, die fremden Code auschecken. Die Fork-Freigabe (`approval_policy = all_external_contributors`) ist bereits gesetzt.

2026-12-02 (nach SG-12): PR-Erstellung ist auf Collaborators beschränkt (`pull_request_creation_policy = collaborators_only`, doc-3 E19 Bedingung 7). Falls die Claude-Action selbst PRs anlegen soll, prüfen, ob die GitHub-App das unter dieser Einstellung darf.

2026-12-02 (Projekt-Review): Die CLAUDE.md nennt den Signierschlüssel als einziges Secret im MVP. Das Token bzw. der API-Key für die Action ist ein weiteres Secret, deshalb AC #8 ergänzt. AC #1 („Secret hinterlegt“) erledigt der Entwickler selbst, z. B. über `/install-github-app` oder die Repo-Einstellungen.
<!-- SECTION:NOTES:END -->
