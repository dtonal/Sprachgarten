---
id: SG-45
title: Code-Qualität und Korrektheit im lokalen Review prüfen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-06T07:47:55Z'
updated_date: '2026-12-06T07:48:06Z'
labels:
  - workflow
dependencies: []
documentation:
  - backlog/docs/workflow/doc-5 - Sprachgarten-–-Review-Kriterien-für-Tasks.md
  - .claude/agents/projektmanager.md
  - .github/workflows/claude-review.yml
priority: medium
type: chore
ordinal: 50000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die Review-Kriterien K1–K12 aus doc-5 prüfen Prozess und Regeln (Akzeptanzkriterien, DoD, Build/Tests, Architektur, Scope, Datenschutz), aber nicht, ob der Code korrekt und gut ist: Logikfehler, fehlende Fehlerbehandlung, Coroutine-/Lifecycle-Probleme, Lesbarkeit, Duplikate und Performance fallen durch. Der Projektmanager darf laut seiner Anweisung keine weiteren Kriterien erfinden, der GitHub-Workflow prüft ausdrücklich nur K1–K12.

Entscheidung des Entwicklers: Ein neues Kriterium K13 „Code-Qualität und Korrektheit“ kommt nach doc-5, wird aber nur im lokalen Review mit dem Subagenten `projektmanager` geprüft. Im PR-Review auf GitHub (`claude-review.yml`) entfällt es; der Workflow selbst wird nicht geändert, damit der PR normal geprüft wird und kein Bypass nötig ist. Da K13 dann nur noch lokal geprüft wird, darf ein PR nur `low-risk` (Auto-Merge, K12) sein, wenn ein lokales Review mit bewertetem K13 in den Task-Notizen steht; das prüft auch der PR-Review.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 doc-5 enthält K13 „Code-Qualität und Korrektheit“ mit Einstufung: belegte Fehler (Logik, Fehlerbehandlung, Nebenläufigkeit/Lifecycle) blockieren, Lesbarkeit, Duplikate, Vereinfachungen und Performance sind Hinweise
- [ ] #2 doc-5 legt fest, dass K13 nur im lokalen Review mit dem projektmanager geprüft wird und im PR-Review auf GitHub als „entfällt“ ausgewiesen wird
- [ ] #3 Das Ausgabeformat in doc-5 enthält eine Zeile für K13
- [ ] #4 K12 in doc-5 verlangt für low-risk ein lokales Review in den Task-Notizen, in dem K13 bewertet ist; fehlt es, ist low-risk ein blockierender Befund
- [ ] #5 Die Anweisung des projektmanager nennt K13 als Teil seiner Prüfung
- [ ] #6 claude-review.yml bleibt unverändert
- [ ] #7 CLAUDE.md beschreibt, dass Code-Qualität (K13) nur lokal geprüft wird, falls die Review-Beschreibung dort das betrifft
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [ ] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [ ] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. doc-5: K13 (Code-Qualität und Korrektheit) mit Einstufung und Geltungsbereich nur lokal ergänzen, Ausgabeformat um K13-Zeile erweitern
2. doc-5 K12: low-risk nur mit lokalem Review inkl. bewertetem K13 in den Task-Notizen
3. doc-5 Anleitung/Grundsätze: Bezug K1–K12 auf K1–K13 anpassen, wo nötig
4. projektmanager.md: K13 als Teil der Prüfung nennen
5. CLAUDE.md: Hinweis, dass K13 nur lokal geprüft wird
6. claude-review.yml unverändert lassen
<!-- SECTION:PLAN:END -->
