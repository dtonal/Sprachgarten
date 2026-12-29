---
id: SG-4
title: GitHub-Repo als Remote einrichten
status: Done
assignee:
  - '@claude'
created_date: '2026-12-01T18:42:52Z'
updated_date: '2026-12-02T18:30:43Z'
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
- [x] #1 Privates GitHub-Repo existiert
- [x] #2 origin ist konfiguriert und der erste Push ist erfolgt
- [x] #3 gh-CLI ist installiert und angemeldet
- [x] #4 backlog-Warnung zu remoteOperations tritt nicht mehr auf
- [x] #5 Geklärt und im Task notiert, ob Branch-Schutz und Auto-Merge im eigenen GitHub-Plan für private Repos verfügbar sind
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Branch `sg-4-github-remote` anlegen.
2. gh-CLI per `winget install GitHub.cli` installieren (war nicht installiert).
3. Entwickler meldet sich interaktiv mit `gh auth login` an (HTTPS, Browser-Login); Claude Code fasst keine Tokens an.
4. Privates Repo `Sprachgarten` mit `gh repo create --private --source . --remote origin` anlegen, `main` pushen.
5. Prüfen, dass `backlog` keine remoteOperations-Warnung mehr ausgibt (z. B. `backlog task list --plain`).
6. GitHub-Plan per `gh api user` (Feld plan) ermitteln und gegen GitHub-Doku prüfen, ob Branch-Schutz/Rulesets und Auto-Merge für private Repos verfügbar sind; Ergebnis in den Notizen festhalten.
7. Task-Datei auf dem Branch committen, Branch per Fast-Forward nach main mergen und pushen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
gh-CLI 2.106.0 per winget installiert (Pfad `C:\Program Files\GitHub CLI\gh.exe`; in bereits offenen Shells erst nach Neustart im PATH). Anmeldung hat der Entwickler selbst per `gh auth login --web` erledigt (HTTPS, Token im Windows-Schlüsselbund, Scopes repo/workflow/read:org/gist).

Privates Repo `Sprachgarten` im GitHub-Konto des Entwicklers mit `gh repo create --private --source . --remote origin` angelegt, `main` gepusht und als Upstream gesetzt. `backlog task list --plain` läuft ohne remoteOperations-Warnung.

GitHub-Plan: Free (persönliches Konto). Ergebnis für private Repos:
- Branch-Schutz: nicht verfügbar. `GET .../branches/main/protection` liefert HTTP 403 „Upgrade to GitHub Pro or make this repository public to enable this feature.“
- Rulesets: ebenfalls HTTP 403 mit derselben Meldung.
- Auto-Merge: nicht verfügbar. `PATCH allow_auto_merge=true` wird stillschweigend ignoriert (Antwort bleibt false); laut GitHub-Doku gibt es Auto-Merge bei Free nur für öffentliche Repos.
- Konsequenz für SG-15/SG-16: entweder GitHub Pro (ca. 4 USD/Monat) oder Repo öffentlich machen oder Schutz und Merge per Konvention bzw. eigener Action lösen. Entscheidung offen, gehört zu SG-15/SG-16.

2026-12-02, Nachtrag: Entscheidung des Entwicklers, das Repo **öffentlich** zu machen, statt GitHub Pro zu buchen. Festgehalten als doc-3 E19 mit allen Bedingungen.
- Vorab geprüft: Arbeitsbaum und gesamte Git-Historie enthalten nur den freigegebenen Handle (Package-Name, Git-Autor) und die GitHub-noreply-Adresse, keine Klarnamen oder echte E-Mail-Adresse.
- `gh repo edit --visibility public` ausgeführt; Sichtbarkeit jetzt PUBLIC.
- Actions-Einstellung gesetzt: Workflows aus Fork-PRs aller externen Personen brauchen Freigabe (`approval_policy = all_external_contributors`).
- Nachgeprüft: Branch-Schutz-API antwortet jetzt mit 404 „Branch not protected“ statt 403, Rulesets-API liefert eine leere Liste, `allow_auto_merge` lässt sich setzen (testweise true, danach wieder false). Damit sind SG-15 und SG-16 ohne Pro-Abo umsetzbar.
- Folgeanpassungen: CLAUDE.md (Datenschutz-Abschnitt), SG-9, SG-10, SG-10.1, SG-14, SG-15, SG-16.

2026-12-02 (Projekt-Review): Titel von „Privates GitHub-Repo als Remote einrichten“ geändert, weil das Repo inzwischen öffentlich ist (doc-3 E19). AC #1 und #2 beschreiben den Stand zum Abschluss der Task und bleiben unverändert.
<!-- SECTION:NOTES:END -->

## Comments

<!-- COMMENTS:BEGIN -->
created: 2026-12-02T06:53:37Z

---

2026-12-02: Ziel auf GitHub festgelegt (vorher GitHub oder Forgejo). Abhängigkeit auf SG-4.1 ergänzt: Vor dem ersten Push werden private Informationen aus Dateien und Git-Historie entfernt.

---
<!-- COMMENTS:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Privates GitHub-Repo als origin eingerichtet.

- gh-CLI installiert, der Entwickler hat sich selbst angemeldet.
- Privates Repo `Sprachgarten` angelegt, origin gesetzt, `main` gepusht und als Upstream eingetragen.
- Die backlog-Warnung zu remoteOperations tritt nicht mehr auf.
- Geprüft: Mit GitHub Free sind Branch-Schutz, Rulesets und Auto-Merge für private Repos nicht verfügbar (HTTP 403 bzw. Einstellung wird ignoriert). Das betrifft SG-15 und SG-16. Dort muss zwischen GitHub Pro, öffentlichem Repo und einer Lösung per Konvention entschieden werden.

Nachtrag: Statt GitHub Pro wurde das Repo öffentlich gemacht (doc-3 E19). Branch-Schutz, Rulesets und Auto-Merge sind damit verfügbar. Workflows aus Fork-PRs externer Personen laufen nur nach Freigabe. Die Bedingungen (Lexikon-Lizenzen, keine öffentlichen Builds, abgesicherte Claude-Action) sind in die betroffenen Tasks übernommen.
<!-- SECTION:FINAL_SUMMARY:END -->
