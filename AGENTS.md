# Sprachgarten mit Codex

## Bei jedem Sitzungsbeginn

1. Lies `CLAUDE.md` vollständig. Alle gemeinsamen Regeln einschließlich Architektur,
   Befehlen, Git-Ablauf, Datenschutz, Secrets und Stolperfallen gelten auch für Codex.
   Beachte eine vorhandene `CLAUDE.local.md` lokal und veröffentliche sie nie.
2. Lies Backlog.md unter `backlog/` als einzige gemeinsame Wissensbasis. Lade
   `backlog://workflow/overview` oder `get_backlog_instructions` und die jeweils
   erforderlichen Leitfäden für Erstellung, Ausführung und Abschluss. Lies
   `backlog/config.yml`, aktuelle Aufgaben, Zuständigkeiten und letzte Änderungen.
   Lies den betroffenen Task samt Notizen, Abhängigkeiten und zugehörigen Dokumenten
   vollständig. Suche vor neuen Tasks nach vorhandenen Arbeiten. Bei Widersprüchen
   prüfe die Implementierung und dokumentiere die Abweichung im Task.
3. Prüfe `git status -sb`, `git worktree list`, jüngste Commits und lokale Diffs.
   Bewahre auch unversionierte Arbeiten. Bei Überschneidungen zuerst abstimmen.
   Keine fremden Änderungen zurücksetzen, stagen oder überschreiben.

## Zusammenarbeit

- Folge „Arbeitsablauf pro Task“ in `CLAUDE.md`. Verwende für eigene Tasks
  `@codex`. Start, PR und Aufräumen laufen über `tools/task/task.py`
  (`start <nr> <kurztitel> --agent codex --plan-file <datei>`, `pr --body-file <datei>`,
  `cleanup <nr>`, `stale`), freigegeben in `.codex/rules/task.rules`; keine Einzelbefehle. Übernimm laufende Aufgaben nur nach vereinbarter Übergabe.
  Vergib IDs ausschließlich über Backlog.md im synchronisierten Hauptordner.
  Koordiniere Starts auf main, prüfe vor dem Commit erneut Status und Zuständigkeit
  und stage nur die eigenen Dateien. Bei abgewiesenem Push keine Umsetzung starten.
- MCP ist auf Lesezugriffe begrenzt. Prüfe dessen Projektwurzel vor der Nutzung.
  Für den maßgeblichen Branch-Stand und alle Änderungen nutze die Backlog-CLI
  im verifizierten Checkout (`git rev-parse --show-toplevel`, Branch prüfen).
  Unter Windows z. B. `backlog.cmd task view 69 --plain`. Keine manuellen Task-Edits.
  Ohne MCP lies die Dateien lokal und lade die Leitfäden über `backlog mcp start`.
- Nach dem Start auf main ausschließlich im eigenen Geschwister-Worktree arbeiten.
  Bei fehlenden Rechten gezielt Zugriff anfordern. Zentrale Dateien koordinieren.
  Jede Sitzung reserviert für ihre Geräteprüfung über `tools/emulator/pool.py`
  gemäß CLAUDE.md, wartet bei Vollbelegung und beendet danach den Prozess.
  Bei Übergabe Zwischenstand, offene Punkte und Tests im Task ergänzen.
- Pflege Plan, Erkenntnisse, Entscheidungen, Probleme, Kriterien, DoD und
  Abschluss gemäß Backlog-Workflow. Ergänze bestehende Notizen. Neue Aufgaben
  wie in `CLAUDE.md` zentral anlegen. Keine zweite Wissensbasis.
- Führe die Projektprüfungen durch, bei Integrationsänderungen zusätzlich
  `python -B -m unittest discover -s .codex/hooks`. Nach dem Implementierungscommit
  beauftrage den Subagenten `projektmanager` mit Task, absolutem Worktree, HEAD
  und Prüfergebnissen. Der Hauptagent hängt das vollständige Review mit
  `backlog task edit <nr> --append-notes` im Task-Worktree an. Bei Blockern
  nachbessern und neu prüfen. Ohne unabhängiges Review keinen Freigabestatus behaupten.
- Auto-Merge mit `low-risk` ist der Normalfall (SG-98, Sperrliste in doc-5 K12).
  Label und Auto-Merge setzt `task.py pr` nach dieser Liste.
  Kein `low-risk` für Agentenanweisungen und Hooks, `.github/`, Schema und
  Migrationen der dauerhaften Datenbanken, Signierung und Version, Manifest,
  Gradle-Wrapper und Lizenz.
  Kein administrativer Merge. Worktree-Ordner räumt nur der Entwickler auf.

## Schutz und lokale Aktivierung

Secrets nie lesen, erzeugen, kopieren oder ausgeben. Vor Löschaktionen rückfragen.
Der Hook blockiert typische gefährliche Aufrufe zusätzlich. Er ersetzt weder Sandbox
noch Berechtigungen und erfasst keine beliebig verschleierten Befehle.
Keine Schutzregel umgehen. Bei blockierten Löschaktionen den Entwickler übernehmen lassen.

Nach dem Merge Codex im vertrauenswürdigen Projekt neu öffnen. Prüfe die Regeln unter `.codex/rules/` und den Hook
in den Einstellungen unter Hooks bzw. mit `/hooks` und bestätige ihn nach Sichtung.
Prüfe mit `/mcp` den Server backlog und mit einer lesenden Abfrage den richtigen Task.
Voraussetzungen sind Git, Python 3 und die installierte Backlog.md-CLI im PATH.
Nach Änderungen an Projektkonfiguration oder Agenten eine neue Sitzung starten.
