---
id: SG-13
title: Projektmanager-Rolle und Review-Kriterien definieren
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T09:46:56Z'
updated_date: '2026-12-02T19:36:31Z'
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
3. Hook-Skript .claude/hooks/projektmanager-bash-guard.py und Tests der Allowlist.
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
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Review-Rolle Projektmanager eingeführt:
- doc-5 Review-Kriterien: K1–K12 (Task-Bezug, AC, DoD, Build/Tests, Fachlogik-Tests, Architektur, Konzept-Konsistenz, Scope, Task-Doku, Folge-Tasks, Datenschutz, PR-Beschreibung), jeweils blockierend oder Hinweis, festes Ausgabeformat mit auswertbarer Ergebniszeile
- Subagent .claude/agents/projektmanager.md ohne Schreibwerkzeuge, Bash per PreToolUse-Hook auf lesende Befehle und das Ablegen des Reviews begrenzt, mit Unit-Tests
- Beispiel-Review für SG-29 abgelegt (BESTANDEN, drei Hinweise)
- CLAUDE.md: Review-Schritt im Arbeitsablauf, Weiterarbeit in der Sitzung, die den Worktree anlegt
<!-- SECTION:FINAL_SUMMARY:END -->
