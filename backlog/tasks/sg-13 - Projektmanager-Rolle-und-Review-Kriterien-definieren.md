---
id: SG-13
title: Projektmanager-Rolle und Review-Kriterien definieren
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T09:46:56Z'
updated_date: '2026-12-02T19:47:22Z'
labels:
  - konzept
  - workflow
  - qualitaet
milestone: m-0
dependencies:
  - SG-6
priority: high
type: task
ordinal: 7500
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Festlegen, was das Review eines Tasks prüft: Akzeptanzkriterien tatsächlich erfüllt, Tests/Lint grün, Konsistenz mit ADRs und Konzept-Docs, kein Scope Creep, Task-Notizen und Abschlusszusammenfassung vorhanden, Folge-Tasks angelegt. Festlegen, was blockierend ist (Review schlägt fehl) und was nur Hinweis ist. Ergebnis: Review-Prompt, der sowohl als lokaler Subagent (.claude/agents/projektmanager.md, nur Lese- und Backlog-Werkzeuge) als auch als Prompt der GitHub Action genutzt wird.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Prüfkriterien sind als Liste dokumentiert
- [x] #2 Blockierende und nicht blockierende Befunde sind klar unterschieden
- [x] #3 .claude/agents/projektmanager.md existiert und hat keine Schreibrechte auf Code
- [x] #4 Der Agent hat ein Review für einen Beispiel-Task erfolgreich durchgeführt und als Task-Kommentar abgelegt
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Review-Kriterien als eigenes Dokument (doc-5) unter backlog/docs/workflow/: Prüfkriterien, blockierend vs. Hinweis, Ablauf, Ausgabeformat. Einzige Quelle für lokalen Agenten und GitHub Action (SG-14).
2. .claude/agents/projektmanager.md: Werkzeuge Read, Grep, Glob, Bash; kein Edit/Write. Bash nur über PreToolUse-Hook mit Allowlist lesender Befehle (git, gh pr view/diff/checks, backlog view/list/search, gradlew-Prüfaufgaben) plus backlog task edit --append-notes zum Ablegen des Reviews.
3. Hook-Skript .claude/hooks/projektmanager_bash_guard.py und Tests der Allowlist.
4. Beispiel-Review für SG-29 durchführen, Ergebnis in den Implementation Notes von SG-29 ablegen (Backlog.md hat keine Kommentare).
5. CLAUDE.md: Review-Schritt und Arbeiten aus der Sitzung, die den Worktree anlegt.
6. PR.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- Prüfkriterien K1–K12 mit Einstufung blockierend/Hinweis, Ausgabeformat und Ablage in doc-5 (backlog/docs/workflow/). doc-5 ist die einzige Quelle; Agent und spätere GitHub Action (SG-14) verweisen nur darauf. Die letzte Zeile REVIEW-ERGEBNIS: BESTANDEN|BLOCKIERT ist für SG-14 maschinell auswertbar.
- .claude/agents/projektmanager.md: Werkzeuge Read, Grep, Glob, Bash; kein Edit/Write. Subagent-Frontmatter kennt keine Bash-Befehlsmuster in tools, deshalb begrenzt ein PreToolUse-Hook (.claude/hooks/projektmanager_bash_guard.py) Bash auf einzelne lesende Befehle (git, gh pr, backlog view/list/search, Gradle-Prüfaufgaben). Einzige Schreibaktion: backlog task edit <nr> --append-notes. Verkettung, Umleitung, $ und Backticks außerhalb einfacher Anführungszeichen werden blockiert. Tests: python -m unittest discover -s .claude/hooks (grün).

Abweichungen:
- AC #4 Task-Kommentar: Backlog.md hat keine Kommentare. Das Review steht in den Implementation Notes des geprüften Tasks (SG-29).
- Beispiel-Review lief per claude -p --agent projektmanager im Worktree, weil die Sitzung im Hauptordner gestartet war und den im Branch neuen Agenten nicht kannte. Hook-Funktionstest dabei: ls wurde blockiert. Ergebnis SG-29: BESTANDEN, Hinweise zu K3 (DoD nicht abgehakt), K8, K12.
- CLAUDE.md: Die Sitzung, die den Worktree anlegt, arbeitet direkt darin weiter (Wunsch des Entwicklers). Review-Schritt nach Schritt 4 ergänzt, DoD-Punkte als entfällt begründen (Befund aus dem SG-29-Review).
- DoD #1–#4 entfallen: keine Änderung an App-Code, Build oder UI.

### Review SG-13 (Projektmanager, 2026-12-02)

Geprüft: Branch sg-13-projektmanager-review, Stand 51e720d

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | entfällt |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | Hinweis |
| K9 Task-Dokumentation | Hinweis |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung | entfällt |

Blockierend:
- keine

Hinweise:
- K2: AC #4 verlangt einen Task-Kommentar. Backlog.md kennt keine Kommentare, das Beispiel-Review steht in den Implementation Notes von SG-29 (Diff von `backlog/tasks/sg-29 - …md`, Abschnitt „Review SG-29“ mit Ergebniszeile BESTANDEN). Die Abweichung ist in den Notizen begründet und für den Zweck gleichwertig. Die Hook-Tests (`python -m unittest discover -s .claude/hooks`) konnte der Reviewer nicht selbst ausführen, weil der Bash-Wächter `python` nicht zulässt; Grundlage ist die Notiz „grün“.
- K8: Commit 51e720d ergänzt `__pycache__/` in `.gitignore` (Zeile 23); klein und direkt zugehörig (Python-Hook-Tests), aber in den Notizen nicht genannt. Die Änderung in CLAUDE.md Schritt 1 und 7 (Sitzung, die den Worktree anlegt, arbeitet darin weiter) geht über die AC hinaus, ist aber in den Notizen als Wunsch des Entwicklers begründet und im Plan (Schritt 5) angekündigt.
- K9: Plan Schritt 3 nennt `.claude/hooks/projektmanager-bash-guard.py` (Bindestriche), die Datei heißt `projektmanager_bash_guard.py`. Die Notizen nennen den richtigen Namen, erklären die Abweichung aber nicht.

Belege zu den ok- und entfällt-Kriterien:
- K1: Branch sg-13-projektmanager-review, beide Commits mit Titel „SG-13: …“ (git log --oneline 9f1d9da..HEAD: 40d4795, 51e720d).
- K2 (sonst): AC #1 und #2 durch doc-5, Abschnitt Prüfkriterien K1–K12 mit B/H je Kriterium; AC #3 durch `.claude/agents/projektmanager.md` mit `tools: Read, Grep, Glob, Bash` ohne Edit/Write und PreToolUse-Hook, der Bash auf eine Allowlist begrenzt (`projektmanager_bash_guard.py`, Tests für Verkettung, Umleitung, `$()`, Backticks, Zeilenumbrüche, `git diff --output`, `gradlew spotlessApply`, `gh pr merge`).
- K3: DoD #5 und #6 abgehakt; #1–#4 in den Notizen als „entfallen: keine Änderung an App-Code, Build oder UI“ begründet. DoD-Punkte entsprechen `backlog/config.yml`.
- K4: Diff enthält keine Dateien unter `app/`, `gradle/`, `*.gradle.kts` oder `.editorconfig` (git diff --stat: nur `.claude/`, `.gitignore`, CLAUDE.md, Backlog-Dateien).
- K5: Keine Änderung in `core.*`.
- K6: Python-Code, Bezeichner und Kommentare auf Englisch; doc-5, Agent-Prompt, CLAUDE.md und Task-Texte auf Deutsch. Keine App-Architektur berührt.
- K7: doc-5 ist neu und widerspricht doc-3 E19 nicht; Ablage als PR-Review in SG-14 und Beschränkung auf den Repo-Besitzer (E19 Bedingung 4) bleiben unberührt.
- K10: Offene Punkte (GitHub Action) liegen in SG-14, das als Folge-Task existiert; keine TODO/FIXME im Diff.
- K11: Keine Namen, E-Mail-Adressen (nur noreply im Co-Authored-By), absoluten Benutzerpfade, Secrets oder Workflows im Diff und in den Commit-Nachrichten; Personen nur als „der Entwickler“.
- K12: Noch kein PR.

REVIEW-ERGEBNIS: BESTANDEN

Nach dem Selbst-Review von SG-13 (BESTANDEN, drei Hinweise) ergänzt:
- .gitignore: __pycache__/, weil die Hook-Tests Python-Cache erzeugen
- Der Wächter erlaubt genau python -m unittest discover -s .claude/hooks, damit der Reviewer die Hook-Tests selbst ausführen kann (doc-5 K4, Agent-Vorgehen Schritt 4)
- Dateiname im Plan korrigiert (projektmanager_bash_guard.py)

Auf Wunsch des Entwicklers: doc-5 um eine Anleitung zur Nutzung des Projektmanagers ergänzt (ersetzt den kurzen Abschnitt Ablauf eines lokalen Reviews), CLAUDE.md verweist darauf.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Review-Rolle Projektmanager eingeführt:
- doc-5 Review-Kriterien: K1–K12 (Task-Bezug, AC, DoD, Build/Tests, Fachlogik-Tests, Architektur, Konzept-Konsistenz, Scope, Task-Doku, Folge-Tasks, Datenschutz, PR-Beschreibung), jeweils blockierend oder Hinweis, festes Ausgabeformat mit auswertbarer Ergebniszeile
- Subagent .claude/agents/projektmanager.md ohne Schreibwerkzeuge, Bash per PreToolUse-Hook auf lesende Befehle und das Ablegen des Reviews begrenzt, mit Unit-Tests
- Beispiel-Review für SG-29 abgelegt (BESTANDEN, drei Hinweise)
- CLAUDE.md: Review-Schritt im Arbeitsablauf, Weiterarbeit in der Sitzung, die den Worktree anlegt
<!-- SECTION:FINAL_SUMMARY:END -->
