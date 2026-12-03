---
id: SG-14
title: Claude-Code-GitHub-Action für PR-Reviews einrichten
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T09:47:06Z'
updated_date: '2026-12-03T15:04:13Z'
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
- [x] #1 Claude GitHub App ist für das Repo installiert und das Secret hinterlegt
- [x] #2 Review-Workflow läuft bei jedem neuen oder aktualisierten PR
- [x] #3 Review nutzt die Kriterien aus SG-13 und postet das Ergebnis im PR
- [x] #4 Bei blockierenden Befunden schlägt der Job fehl, sonst ist er grün
- [x] #5 Ein Test-PR mit absichtlich verletztem Akzeptanzkriterium wird korrekt blockiert
- [x] #6 Workflow reagiert nur auf PRs und Kommentare des Repo-Besitzers; PRs oder Kommentare anderer Konten lösen keinen Claude-Lauf aus (doc-3 E19, Bedingung 4)
- [x] #7 Die Repo-Einstellung, dass Workflows aus Fork-PRs externer Personen eine Freigabe brauchen, ist weiterhin aktiv
- [x] #8 Das Repo-Secret für die Action hat der Entwickler per Hand hinterlegt (Claude Code erzeugt oder liest es nicht); der Abschnitt „Secrets“ der CLAUDE.md nennt es als zweites Secret neben dem Signierschlüssel, ohne Wert
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Eigener Workflow .github/workflows/claude-review.yml (ci.yml bleibt ohne Secrets): Trigger nur pull_request (opened, synchronize, reopened, ready_for_review), keine Kommentar-Trigger. Job läuft nur, wenn PR-Autor und auslösender Actor der Repo-Besitzer sind und der PR nicht aus einem Fork kommt.
2. Vor dem Review auf den CI-Check "Build, Tests, Lint" desselben Commits warten, damit K4 auf echten Ergebnissen beruht.
3. claude-code-action@v1 mit OAuth-Token des Abos (Secret CLAUDE_CODE_OAUTH_TOKEN). Prompt verweist nur auf doc-5 (Kriterien werden nicht wiederholt). Claude bekommt nur lesende Werkzeuge (Read, Grep, Glob, git diff/log/show/merge-base, gh pr view/diff/checks) und liefert das Review als strukturierte Ausgabe (--json-schema: review, ergebnis).
4. Ein eigener Schritt postet das Review mit GITHUB_TOKEN als PR-Review (gh pr review --comment) und lässt den Job fehlschlagen, wenn das Ergebnis nicht BESTANDEN ist, die letzte Zeile nicht passt oder die Ausgabe fehlt (fail closed).
5. CLAUDE.md: Secret-Abschnitt um das Action-Secret ergänzen, Workflow im Abschnitt CI nennen; doc-5 Ablage/Ausblick kurz nachziehen.
6. Entwickler installiert die Claude GitHub App und hinterlegt das Secret per Hand.
7. Test-PR mit absichtlich verletztem AC (Branch auf Basis dieses Branches, AC #8 abgehakt, CLAUDE.md-Änderung zurückgenommen) muss BLOCKIERT liefern und rot sein; danach schließen.
8. Fork-Freigabe-Einstellung per API prüfen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-02 (aus SG-4): Das Repo ist öffentlich (doc-3 E19). Jeder kann Issues, PRs und Kommentare schreiben. Fork-PRs bekommen keine Secrets, Kommentar-Trigger (issue_comment, pull_request_review_comment) laufen aber im Kontext des Repos mit Secrets. Deshalb Trigger auf den Besitzer beschränken (z. B. über `author_association == 'OWNER'` bzw. die entsprechenden Optionen der Action) und keine Workflows mit `pull_request_target` verwenden, die fremden Code auschecken. Die Fork-Freigabe (`approval_policy = all_external_contributors`) ist bereits gesetzt.

2026-12-02 (nach SG-12): PR-Erstellung ist auf Collaborators beschränkt (`pull_request_creation_policy = collaborators_only`, doc-3 E19 Bedingung 7). Falls die Claude-Action selbst PRs anlegen soll, prüfen, ob die GitHub-App das unter dieser Einstellung darf.

2026-12-02 (Projekt-Review): Die CLAUDE.md nennt den Signierschlüssel als einziges Secret im MVP. Das Token bzw. der API-Key für die Action ist ein weiteres Secret, deshalb AC #8 ergänzt. AC #1 („Secret hinterlegt“) erledigt der Entwickler selbst, z. B. über `/install-github-app` oder die Repo-Einstellungen.

2026-12-03 Umsetzung:
- Eigener Workflow `.github/workflows/claude-review.yml`, `ci.yml` bleibt ohne Secrets. Trigger nur `pull_request` (opened, synchronize, reopened, ready_for_review). Job läuft nur, wenn PR-Autor und Actor der Repo-Besitzer sind und der Head-Branch im Repo selbst liegt. Keine Kommentar-Trigger, kein `pull_request_target` (AC #6).
- Der Job wartet auf den CI-Check "Build, Tests, Lint" desselben Commits, damit K4 auf echten Ergebnissen beruht.
- Claude bekommt nur lesende Werkzeuge und liefert das Review als strukturierte Ausgabe (`--json-schema`: `ergebnis`, `review`). Ein eigener Schritt postet es mit dem Workflow-Token als PR-Review (`gh pr review --comment`) und lässt den Job fehlschlagen, wenn das Ergebnis nicht BESTANDEN ist, die letzte Zeile nicht passt oder die Ausgabe fehlt. Abweichung vom Wortlaut der Beschreibung: Claude postet nicht selbst, damit es keine Schreibrechte braucht.
- Prompt verweist nur auf doc-5, die Kriterien werden nicht wiederholt. doc-5 (Ablage) und CLAUDE.md (CI, Secrets) nachgezogen.
- AC #1/#8: Claude-App installiert und Secret `CLAUDE_CODE_OAUTH_TOKEN` vom Entwickler per Hand hinterlegt; `gh secret list` zeigt nur den Namen.
- AC #7: `gh api repos/<repo>/actions/permissions/fork-pr-contributor-approval` liefert `all_external_contributors`.
- Test-PR #10 (Branch sg-14-test-blockiert, AC #8 abgehakt, CLAUDE.md-Ergänzung entfernt): Workflow wurde ausgelöst (AC #2), CI lief grün, die Action hat sich aber übersprungen: Über die Claude-App gibt es das Token nur, wenn die Workflow-Datei identisch auf `main` liegt. Der Job wurde wie vorgesehen rot (keine Ausgabe = blockiert), ein Review entstand nicht.
- Entscheidung des Entwicklers: App-Weg beibehalten statt `github_token`. Folge: PRs, die `claude-review.yml` ändern, bekommen kein Review und einen roten Check, auch der PR dieses Tasks. In CLAUDE.md und im Workflow-Kommentar dokumentiert.
- AC #3, #4 und #5 lassen sich deshalb erst nach dem Merge nachweisen: Folge-Task SG-14.1 (auf main angelegt). AC #4 ist zur Hälfte belegt (fehlende Ausgabe führt zu rotem Job).
- DoD: Der Task hat keine DoD-Punkte (vor Einführung der Vorgaben angelegt). Build, Tests, Lint entfallen, der Diff enthält keinen Code und keine Build-Dateien; CI im Test-PR war trotzdem grün. Keine privaten Informationen oder Secrets im Diff.
- Offen für den Entwickler: Test-PR #10 schließen und Branch sg-14-test-blockiert löschen (für Claude Code gesperrt).

### Review SG-14 (Projektmanager, 2026-12-03)

Geprüft: Branch `sg-14-claude-review-action`, Stand 1fd13b4

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien | Hinweis |
| K3 Definition of Done | Hinweis |
| K4 Build, Tests, Stil | entfällt |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | Hinweis |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung | entfällt |

Blockierend:
- keine

Hinweise:
- K2: AC #3, #4 und #5 sind nicht abgehakt. Die Notizen begründen das (Action läuft über die Claude-App nur, wenn `claude-review.yml` identisch auf `main` liegt), der Nachweis ist in SG-14.1 (AC #1, #2) ausgelagert. Belegt: `gh pr checks 10` zeigt „Build, Tests, Lint“ pass und „Claude Review“ fail, passend zur Notiz. Der Entwickler entscheidet beim Merge, ob der Task mit drei offenen AC als Done gelten soll. AC #7 (Fork-Freigabe) ist nur über die Notiz belegt, `gh api` ist für den Reviewer gesperrt.
- K3: Dem Task fehlen die DoD-Punkte aus `backlog/config.yml` (Task-Ansicht: „No Definition of Done items defined“). Die Notizen begründen das und vermerken Build/Tests/Lint als entfällt sowie keine privaten Daten im Diff.
- K9: Plan Schritt 5 nennt „doc-5 Ablage/Ausblick kurz nachziehen“, geändert wurde nur der Abschnitt Ablage (Diff doc-5, Zeile 188). Der Abschnitt Ausblick sagt weiter „auf jedem PR“, ohne die Ausnahme für PRs, die `claude-review.yml` ändern; die Abweichung vom Plan ist in den Notizen nicht erklärt.
- K10: Die Notizen nennen offene Arbeit ohne Task-Verweis: „Test-PR #10 schließen und Branch sg-14-test-blockiert löschen“. SG-14.1 AC #3 betrifft nur die neuen Test-PRs, nicht PR #10.

Begründungen zu ok/entfällt:
- K1: Branch `sg-14-claude-review-action`, beide Commits `SG-14: …`, Task SG-14 existiert.
- K4: Diff enthält keine Dateien unter `app/`, `gradle/`, `*.gradle.kts`, `.editorconfig` oder `.claude/hooks/` (nur `.github/workflows/claude-review.yml`, `CLAUDE.md`, doc-5, Task-Datei).
- K6/K7: `ci.yml` bleibt ohne Secrets; Workflow erfüllt doc-3 E19 Bedingung 4 (Job-Bedingung `pull_request.user.login`, `github.actor` und `head.repo.full_name`, Zeilen 30-33), keine Kommentar-Trigger. Die bewusste Abweichung „Claude postet nicht selbst“ ist begründet.
- K8: Nur die zwei SG-14-Commits ab `268ec42`; `main` entspricht `origin/main`. `git status` sauber.
- K11: Kein `pull_request_target`, kein Artefakt-Upload, Secret nur per Name referenziert; Notizen nutzen den Platzhalter `<repo>`; keine Klarnamen, Mailadressen außer noreply oder Pfade mit Benutzernamen im Diff oder in den Commit-Nachrichten.

REVIEW-ERGEBNIS: BESTANDEN

2026-12-03 nach dem Projektmanager-Review: Hinweise behoben. doc-5 Ausblick um die Ausnahme für Änderungen an claude-review.yml ergänzt (Plan Schritt 5), actions/checkout auf v7 wie in ci.yml angeglichen, Aufräumen von Test-PR #10 in SG-14.1 aufgenommen (K10). AC #7 ist nur per Notiz belegt, weil gh api für den Reviewer gesperrt ist.

2026-12-03 (Projekt-Review nach Abschluss m-0): AC #3, #4 und #5 sind mit SG-14.1 nach dem Merge nachgewiesen (Test-PR #12: BLOCKIERT und roter Check, Test-PR #14: BESTANDEN und grüner Check) und deshalb nachträglich abgehakt.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Review-Workflow `.github/workflows/claude-review.yml` eingerichtet: Er prüft jeden PR des Repo-Besitzers nach doc-5 mit der Claude-Code-Action (OAuth-Token des Abos), postet das Review als PR-Review und lässt den Job rot werden, wenn das Ergebnis nicht BESTANDEN ist oder fehlt. Der Workflow hat keine Kommentar-Trigger und läuft nicht für Forks oder fremde Konten. CLAUDE.md nennt das zweite Secret `CLAUDE_CODE_OAUTH_TOKEN` und erklärt, dass PRs mit Änderungen an diesem Workflow kein Review bekommen (App-Token nur bei identischer Datei auf main). Der Nachweis mit echten Reviews (AC #3, #4, #5) folgt nach dem Merge in SG-14.1.
<!-- SECTION:FINAL_SUMMARY:END -->
