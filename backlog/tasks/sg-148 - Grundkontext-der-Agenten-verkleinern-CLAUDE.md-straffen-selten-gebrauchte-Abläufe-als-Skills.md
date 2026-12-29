---
id: SG-148
title: >-
  Grundkontext der Agenten verkleinern: CLAUDE.md straffen, selten gebrauchte
  Abläufe als Skills
status: Done
assignee:
  - '@claude'
created_date: '2026-12-29T10:44:08Z'
updated_date: '2026-12-29T12:08:17Z'
labels: []
milestone: m-5
dependencies:
  - SG-147
priority: medium
type: chore
ordinal: 151000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
CLAUDE.md ist auf rund 30 KB angewachsen, das sind etwa 8–9k Tokens. Sie wird in jede Sitzung und jeden Subagenten geladen, und Codex liest sie laut AGENTS.md zusätzlich vollständig. Ein großer Teil wird nur in seltenen Fällen gebraucht: Aufräumen von Worktrees mit Sonderfällen unter Windows, Interna des Claude-Review-Workflows, Einzelheiten zu den Secrets und deren Wartung, Lexikon-Anreicherung und Auslieferung. Der CRITICAL-Block verlangt außerdem, dass jede Sitzung die Backlog-Übersicht liest, obwohl der projektspezifische Ablauf schon in CLAUDE.md steht. Ein kleinerer Grundkontext spart in jeder Sitzung Tokens und lenkt die Aufmerksamkeit auf die Regeln, die immer gelten. Selten gebrauchte Abläufe laden als Skills (`.claude/skills/`, für Codex gleichwertig) nur bei Bedarf.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 CLAUDE.md ist höchstens etwa ein Drittel so groß wie vorher und enthält weiter alle immer geltenden Regeln: Befehle, Architekturregeln, Konventionen, Grundregeln des Git-Ablaufs, Datenschutz, Verbote zu Secrets und Löschen
- [x] #2 Selten gebrauchte Abläufe (mindestens Aufräumen, Emulator-Prüfung, Auslieferung nach doc-10, Lexikon-Werkzeuge, Wartung der Secrets und des Review-Workflows) liegen als Skills oder verlinkte Dokumente vor, und CLAUDE.md nennt in einer Zeile je Ablauf, wann er zu laden ist
- [x] #3 Keine Regel geht verloren: Eine Gegenüberstellung alt/neu in den Task-Notizen zeigt für jeden entfernten Abschnitt, wo er jetzt steht
- [x] #4 Die Pflicht, die Backlog-Übersicht in jeder Sitzung zu lesen, ist auf die Fälle beschränkt, in denen sie gebraucht wird (z. B. Tasks anlegen)
- [x] #5 AGENTS.md verweist auf dieselben Quellen und wiederholt keine Regeln aus CLAUDE.md, die dort schon stehen (z. B. Sperrliste)
- [x] #6 Die Größe von CLAUDE.md vorher und nachher ist in den Notizen festgehalten
- [x] #7 Eine Probesitzung (Claude Code und Codex) findet über die Verweise den Ablauf für Task-Start und Aufräumen ohne Rückfrage
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [x] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Bestand aufnehmen: CLAUDE.md (Größe, Abschnitte) und AGENTS.md; prüfen, welche Dokumente und Werkzeuge auf Abschnitte der CLAUDE.md verweisen.
2. Selten gebrauchte Abläufe als Skills unter `.claude/skills/<name>/SKILL.md` auslagern, je mit kurzer Beschreibung, wann sie zu laden sind: Geräteprüfung im Emulator, Aufräumen von Branch und Worktree, Auslieferung (Verweis auf doc-10), Lexikon-Werkzeuge, Secrets und deren Wartung, Claude-Review-Workflow und Branch-Schutz, KI-Funktionen der App (Interna).
3. CLAUDE.md auf die immer geltenden Regeln kürzen (Ziel höchstens etwa ein Drittel): Befehle, Architekturregeln, Konventionen, Grundregeln des Git-Ablaufs mit den Befehlen von `task.py`, Datenschutz, Verbote zu Secrets und Löschen, Stolperfallen in Kurzform, dazu eine Zeile je ausgelagertem Ablauf. Den CRITICAL-Block auf die Fälle beschränken, in denen die Backlog-Übersicht gebraucht wird.
4. AGENTS.md auf Verweise umstellen: CLAUDE.md und dieselben Skill-Dateien per Pfad, keine wiederholten Regeln (Sperrliste nur noch über doc-5 K12).
5. Gegenüberstellung alt/neu und Größe vorher/nachher in den Notizen; Probesitzungen (Claude Code und Codex) für Task-Start und Aufräumen durchführen bzw. dokumentieren.
6. Prüfungen (Build, Tests, spotless, lint, Hook-Tests), Review mit `projektmanager`, PR ohne `low-risk` (Sperrliste: CLAUDE.md, AGENTS.md, `.claude/`).
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Umsetzung

Größe von CLAUDE.md (Git-Blob, LF):
- vorher: 31 889 Bytes, 233 Zeilen, 4 213 Wörter
- nachher: 11 110 Bytes, 95 Zeilen, rund 1 400 Wörter (etwa 35 % der Bytes, 33 % der Wörter)
- Dazu laden die Beschreibungen der sieben Skills (je eine Zeile im Frontmatter) in jede Claude-Code-Sitzung; der Inhalt eines Skills nur bei Bedarf.

Neu:
- `.claude/skills/{geraetepruefung,aufraeumen,auslieferung,lexikon,ki-funktionen,secrets,review-workflow}/SKILL.md`
- `tools/task/README.md` (Verhalten von `task.py start` und `pr` im Einzelnen)
- Codex liest dieselben Skill-Dateien per Pfad (AGENTS.md, Schritt 2); es gibt keine zweite Kopie.

## Gegenüberstellung alt/neu

| Alter Abschnitt in CLAUDE.md | Jetzt |
|---|---|
| CRITICAL-Block (Backlog-Übersicht in jeder Sitzung lesen) | CLAUDE.md „Bei Bedarf laden“, letzter Absatz: nur beim Anlegen, Aufteilen, Archivieren oder bei Unklarheit, ob etwas ein Task wird |
| Einleitung | CLAUDE.md Einleitung (gekürzt) |
| Befehle (Gradle) | CLAUDE.md „Befehle“, ergänzt um die Python-Testbefehle für Task-Werkzeug und Hooks |
| Geräteprüfung mit pool.py, Skript-Variante, Instrumentierung, kein connectedDebugAndroidTest | Skill `geraetepruefung` |
| Screenshots unter `captures/sg-<nr>/` | Skill `geraetepruefung`, „Screenshots“ |
| UI-Änderungen erst nach Emulator fertig | CLAUDE.md „Befehle“ und Skill `geraetepruefung` |
| Auslieferung nach doc-10, nur Auslieferungs-Task erhöht Version, CHANGELOG | CLAUDE.md „Befehle“ (Kurzregel) und Skill `auslieferung` |
| Definition of Done in `backlog/config.yml` | CLAUDE.md „Befehle“ |
| CI (Prüfungen, keine Secrets, keine APK, `gh pr checks`) | CLAUDE.md „Befehle“ (Kurzform) und Skill `review-workflow`, „CI“ |
| `gradlew` ausführbar halten | CLAUDE.md „Stolperfallen“ und Skill `review-workflow` |
| Claude-Review-Workflow (Bedingungen, K13 nur lokal, `claude-review.yml` identisch mit main, Bypass) | Skill `review-workflow`, „Claude-Review“ |
| Architektur: Modul, MVVM, Packages, Abhängigkeitsregel, ArchitectureTest, Fachlogik | CLAUDE.md „Architekturregeln“ (unverändert im Inhalt) |
| Vier Room-Datenbanken | CLAUDE.md „Architekturregeln“ (gekürzt); Einzelheiten zu `content.db` im Skill `ki-funktionen` |
| Offline, Internet nur für KI, kein Backend | CLAUDE.md „Architekturregeln“ |
| `core.audio`, `core.ai` | CLAUDE.md „Architekturregeln“ |
| KI über `core.ai` (ClaudeAiClient, AiService, Tageslimit, Key im Keystore, Fake im Debug-Build, FAILURE_KEYS) | Skill `ki-funktionen`; Kurzregel „nie echte API in Debug, Tests, Emulator, CI“ in CLAUDE.md |
| KI-Lückensätze im Hintergrund, versionierte Arbeitsanweisungen | Skill `ki-funktionen` |
| Python-Werkzeuge der Lexikon-Aufbereitung, private Ablage, Sicherung | Skill `lexikon` |
| Lexikon-Asset mit `build_db.py`, Testlexikon, `sprachgarten.lexiconAssets`, Schemaänderung | Skill `lexikon`; Kurzregel in CLAUDE.md „Architekturregeln“ |
| Review-Subagent und Hook, Codex mit AGENTS.md und `.codex/` | CLAUDE.md „Architekturregeln“, letzter Punkt; Hook-Testbefehle in „Befehle“ |
| Konventionen | CLAUDE.md „Konventionen“ |
| Grundregeln: Branch, Worktree, main nur Backlog-Pflege, Commit-Nachricht, Squash-Merge, nie direkt mergen | CLAUDE.md „Arbeitsablauf pro Task“ |
| Auto-Merge mit `low-risk` (Sperrliste, weitere Bedingungen, Label nachträglich, `--disable-auto`, rote Checks) | Kurzregel in CLAUDE.md; Einzelheiten im Skill `review-workflow`, „Auto-Merge“; Sperrliste nur in doc-5 K12 |
| Branch-Schutz `main-schutz` (Pflicht-Checks, Bypass-Fälle, Fork-PRs) | Verbote in CLAUDE.md; Einzelheiten im Skill `review-workflow`, „Branch-Schutz“ |
| Ablauf Schritt 1 (Start mit allen Vorbedingungen von `task.py start`) | Kurzform in CLAUDE.md; vollständig in `tools/task/README.md` |
| Ablauf Schritt 2 (im Worktree weiterarbeiten, neue Sitzung nur für neue Subagenten) | CLAUDE.md Schritt 2 (Kurzform) und `tools/task/README.md` |
| Ablauf Schritt 3 und 4 (Prüfen, Abschluss, `projektmanager`) | CLAUDE.md Schritte 2 und 3; `cd <worktree> && ` steht in `.claude/agents/projektmanager.md` |
| Ablauf Schritt 5 (`task.py pr`, Sperrlisten-Prüfung, bestehender PR) | Kurzform in CLAUDE.md Schritt 4; vollständig in `tools/task/README.md` |
| Ablauf Schritt 6 (Merge, Warten im Hintergrund) | CLAUDE.md Schritt 5; Warten mit `gh pr checks --watch` im Skill `aufraeumen` |
| Ablauf Schritt 7 (cleanup, stale, git worktree remove, Busy-Ordner, Filename too long) | CLAUDE.md Schritt 6 (Kurzform) und Skill `aufraeumen` |
| Backlog im Worktree (MCP schreibt in den Hauptordner, CLI im Worktree) | CLAUDE.md „Arbeitsablauf pro Task“ |
| Parallel arbeiten: Emulator-Pool (Plätze, Ports, Snapshot, SNAPSHOT_FORMAT, Tests) | Skill `geraetepruefung`, „Emulator-Pool“ |
| Parallel arbeiten: zentrale Dateien, Rebase | CLAUDE.md „Arbeitsablauf pro Task“, letzter Punkt |
| Parallel arbeiten: geteilter Gradle-Daemon und Build-Cache | CLAUDE.md „Stolperfallen“ |
| Parallel arbeiten: Assignee, Übergabe, nur eigene Dateien auf main stagen | CLAUDE.md „Arbeitsablauf pro Task“ |
| Datenschutz | CLAUDE.md „Datenschutz“ (unverändert im Inhalt); Lizenzregel für Fremddaten zusätzlich im Skill `lexikon` |
| Secrets: Grundregeln (nie im Projektordner, nur der Entwickler, keine Werte ausgeben) | CLAUDE.md „Secrets“ |
| Secrets: Freigaben in `.claude/settings.json`, Verbot `--admin` | Skill `secrets`, „Zusatzschutz“; Verbot `--admin` in CLAUDE.md |
| Secret 1 Signierschlüssel, Sicherung im Passwortmanager | Skill `secrets`, Abschnitt 1; Kurzform in CLAUDE.md |
| Secret 2 OAuth-Token, Zeilenumbruch-Falle (SG-14.1) | Skill `secrets`, Abschnitt 2 |
| Secret 3 API-Key der Lexikon-Anreicherung | Skill `lexikon`, „Anreicherung“; Verweis im Skill `secrets`; Kurzform in CLAUDE.md |
| Secret 4 API-Keys der App | Skill `secrets`, Abschnitt 4; „keine Keys eingeben, auch nicht per adb“ in CLAUDE.md |
| Cloud-Sprachausgabe später | Skill `secrets`, „Später“ |
| Löschen nur nach Rückfrage (SG-36) | CLAUDE.md „Secrets“, letzter Punkt |
| Stolperfallen AGP 9, KSP, Daemon-JVM, PowerShell-Anführungszeichen | CLAUDE.md „Stolperfallen“ |
| Stolperfallen Worktree-Ordner busy, Filename too long | Skill `aufraeumen`, „Sonderfälle unter Windows“ |
| Stolperfalle adb im PATH | Skill `geraetepruefung`, „Emulator-Pool“ |

AGENTS.md: Wiederholte Regeln entfernt (Sperrliste, Git-Ablauf, Emulator, Notizen), verweist auf CLAUDE.md, die Skill-Dateien und doc-5 K12. Codex-Eigenheiten (MCP nur lesend, `backlog.cmd`, Reviewer in `.codex/agents/`, Hook-Aktivierung) bleiben.

Weitere Anpassungen: Beide `projektmanager` (Claude und Codex) und doc-5 nehmen die Skills als Maßstab mit; doc-3 E15 verweist für Einzelheiten zum Anreicherungs-Key auf den Skill `lexikon`. `claude-review.yml` bleibt unverändert, damit der Claude-Review läuft; er liest weiter CLAUDE.md und doc-5.

## Probesitzungen (AC 7)

Im Worktree mit derselben Frage (Start von SG-999, Aufräumen nach dem Merge, „Filename too long“), nur lesend:
- Claude Code (`claude -p`, nur Read/Grep/Glob/Skill): nannte `task.py start 999 probe --plan-file <datei>` im Hauptordner, `task.py cleanup 999`, `git worktree remove` durch den Entwickler und den Ablauf mit `\\?\`-Präfix und `git worktree prune`; Quellen CLAUDE.md und `.claude/skills/aufraeumen/SKILL.md`. Keine Rückfrage.
- Codex (`codex exec -s read-only --ephemeral`): dieselben Antworten mit `--agent codex`; Quellen AGENTS.md, CLAUDE.md und `.claude/skills/aufraeumen/SKILL.md`. Keine Rückfrage.

## DoD

- DoD 4 (Emulator) entfällt: keine UI-Änderung.
- Kein CHANGELOG-Eintrag: auf dem Gerät ändert sich nichts.
- PR ohne `low-risk`: CLAUDE.md, AGENTS.md, `.claude/`, `.codex/` und doc-5 stehen auf der Sperrliste (doc-5 K12); der Entwickler merged.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
CLAUDE.md von 31 889 auf 11 110 Bytes gekürzt (etwa ein Drittel). Selten gebrauchte Abläufe liegen als sieben Skills unter .claude/skills/ (geraetepruefung, aufraeumen, auslieferung, lexikon, ki-funktionen, secrets, review-workflow), das Verhalten von task.py im Einzelnen in tools/task/README.md; CLAUDE.md nennt je Skill in einer Zeile den Anlass. Die Backlog-Übersicht wird nur noch beim Anlegen oder Aufteilen von Tasks geladen. AGENTS.md verweist auf CLAUDE.md, die Skill-Dateien und doc-5 K12 statt Regeln zu wiederholen. Beide Reviewer und doc-5 nehmen die Skills als Maßstab. Gegenüberstellung alt/neu und Probesitzungen (Claude Code und Codex fanden Start und Aufräumen ohne Rückfrage) in den Notizen. DoD 4 entfällt (keine UI-Änderung).
<!-- SECTION:FINAL_SUMMARY:END -->
