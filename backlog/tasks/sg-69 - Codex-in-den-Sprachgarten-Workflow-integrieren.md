---
id: SG-69
title: Codex in den Sprachgarten-Workflow integrieren
status: Done
assignee:
  - '@codex'
created_date: '2026-12-21T06:42:36Z'
updated_date: '2026-12-21T07:20:52Z'
labels: []
dependencies: []
ordinal: 58000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Claude Code und Codex teilen Backlog.md und die Projektregeln. App, Claude-Konfiguration und CI bleiben unverändert.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Gemeinsame Regeln und sichere Task-Übergabe sind in AGENTS.md verankert.
- [x] #2 Backlog-MCP ist lesend konfiguriert und der Projektmanager folgt doc-5.
- [x] #3 Schutzregeln und Tests ergänzen die bestehende Claude-Umgebung ohne App-Änderungen.
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
AGENTS.md, lesendes MCP, Projektmanager und Schutzregeln ergänzen. Integration und bestehende Tests im Worktree prüfen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Gradle assembleDebug, testDebugUnitTest, spotlessCheck und lint grün. DoD 4 entfällt ohne UI. 7 Claude- und 4 Codex-Hook-Tests grün. 173 Lexikon-Tests mit requirements.txt in separater venv und Python -X utf8 grün. Codex mcp get backlog und MCP-Workflow über stdio geprüft. Hook mit erlaubtem und gesperrtem Beispiel getestet. Nach Merge neue Sitzung und lokale Hook-Bestätigung erforderlich. Kein low-risk.

### Review SG-69 (Projektmanager, 2026-12-21)

Geprüft: sg-69-codex, Stand 3912642

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | entfällt |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | entfällt |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
keine

Hinweise:
- K13: Der zusätzliche Hook prüft den gesamten Patch auf geschützte Dateinamen (`.codex/hooks/guard.py`, Zeilen 22–26). Dadurch kann er auch Dokumentation oder Tests mit solchen Beispielen blockieren. Bei einer Weiterentwicklung Patch-Zielpfade gesondert prüfen und einen Test für harmlose Erwähnungen ergänzen.

REVIEW-ERGEBNIS: BESTANDEN

K13 behoben. Patch-Ziele einschließlich Verschiebungen geprüft, 5 Codex-Tests grün. Desktop-Aktivierung und Hook-Vertrauen nach Merge prüfen.

### Review SG-69 (Projektmanager, 2026-12-21)

Geprüft: sg-69-codex, Stand f08e1c4

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | entfällt |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | entfällt |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok |

Blockierend:
keine

Hinweise:
keine

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Codex nutzt die gemeinsamen Regeln und Backlog.md. MCP liest, CLI schreibt im geprüften Checkout. Der schreibgeschützte Reviewer liefert das Review an den Hauptagenten. App und Claude bleiben unberührt. Aktivierung im Desktop nach Merge separat prüfen.
<!-- SECTION:FINAL_SUMMARY:END -->
