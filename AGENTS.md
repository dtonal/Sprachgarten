# Sprachgarten mit Codex

## Bei jedem Sitzungsbeginn

1. Lies `CLAUDE.md` vollständig. Alle Regeln dort gelten auch für Codex; „Claude Code“
   steht dort für den jeweiligen Agenten. Beachte eine vorhandene `CLAUDE.local.md`
   lokal und veröffentliche sie nie.
2. Die Abschnitte unter „Bei Bedarf laden“ in `CLAUDE.md` sind Dateien unter
   `.claude/skills/<name>/SKILL.md`. Lies die passende Datei per Pfad, sobald ihr
   Anlass eintritt (z. B. `aufraeumen` nach dem Merge, `geraetepruefung` vor der
   Emulator-Prüfung). Sie gelten für Codex genauso.
3. Lies den betroffenen Task samt Notizen, Abhängigkeiten und verlinkten Dokumenten.
   Die Backlog-Leitfäden (`get_backlog_instructions`) nur in den Fällen aus `CLAUDE.md`
   laden. Bei Widersprüchen die Implementierung prüfen und die Abweichung im Task notieren.
4. Prüfe `git status -sb`, `git worktree list`, jüngste Commits und lokale Diffs.
   Bewahre unversionierte Arbeiten, keine fremden Änderungen zurücksetzen, stagen
   oder überschreiben. Bei Überschneidungen zuerst abstimmen.

## Codex-spezifisch

- Assignee `@codex`; beim Start `python tools/task/task.py start <nr> <kurztitel> --agent codex --plan-file <datei>`.
  Die Befehle von `task.py` sind in `.codex/rules/task.rules` freigegeben; keine Einzelbefehle
  statt `start`, `pr`, `cleanup`, `stale` und `archive`. Bei abgewiesenem Push keine Umsetzung starten.
- MCP ist auf Lesezugriffe begrenzt. Prüfe dessen Projektwurzel vor der Nutzung. Änderungen
  am Backlog nur mit der CLI im verifizierten Checkout (`git rev-parse --show-toplevel`,
  Branch prüfen), unter Windows z. B. `backlog.cmd task view 69 --plain`. Keine manuellen
  Task-Edits. Ohne MCP die Dateien lokal lesen und Leitfäden über `backlog mcp start` laden.
- Review: Nach dem Implementierungscommit den Subagenten `projektmanager`
  (`.codex/agents/projektmanager.toml`) mit Task, absolutem Worktree, HEAD und
  Prüfergebnissen samt Kurz-Hash beauftragen, nach BLOCKIERT als Folgerunde mit dem
  Hash des letzten Reviews (doc-5). Der Hauptagent hängt das vollständige Review mit
  `backlog task edit <nr> --append-notes` im Task-Worktree an und kürzt nach einer
  Folgerunde mit `python tools/task/task.py compact-reviews`. Ohne unabhängiges
  Review keinen Freigabestatus behaupten.
- Label und Auto-Merge setzt `task.py pr` nach `CLAUDE.md` und doc-5 K12.

## Schutz und lokale Aktivierung

Der Hook unter `.codex/hooks/` blockiert typische gefährliche Aufrufe zusätzlich zu den
Regeln aus `CLAUDE.md` (Secrets, Löschen). Er ersetzt weder Sandbox noch Berechtigungen und
erfasst keine beliebig verschleierten Befehle. Keine Schutzregel umgehen; bei blockierten
Löschaktionen den Entwickler übernehmen lassen.

Nach dem Merge Codex im vertrauenswürdigen Projekt neu öffnen. Prüfe die Regeln unter `.codex/rules/` und den Hook
in den Einstellungen unter Hooks bzw. mit `/hooks` und bestätige ihn nach Sichtung.
Prüfe mit `/mcp` den Server backlog und mit einer lesenden Abfrage den richtigen Task.
Voraussetzungen sind Git, Python 3 und die installierte Backlog.md-CLI im PATH.
Nach Änderungen an Projektkonfiguration oder Agenten eine neue Sitzung starten.
