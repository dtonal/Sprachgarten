---
id: SG-45
title: Code-Qualität und Korrektheit im lokalen Review prüfen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-06T07:47:55Z'
updated_date: '2026-12-06T07:49:42Z'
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
- [x] #1 doc-5 enthält K13 „Code-Qualität und Korrektheit“ mit Einstufung: belegte Fehler (Logik, Fehlerbehandlung, Nebenläufigkeit/Lifecycle) blockieren, Lesbarkeit, Duplikate, Vereinfachungen und Performance sind Hinweise
- [x] #2 doc-5 legt fest, dass K13 nur im lokalen Review mit dem projektmanager geprüft wird und im PR-Review auf GitHub als „entfällt“ ausgewiesen wird
- [x] #3 Das Ausgabeformat in doc-5 enthält eine Zeile für K13
- [x] #4 K12 in doc-5 verlangt für low-risk ein lokales Review in den Task-Notizen, in dem K13 bewertet ist; fehlt es, ist low-risk ein blockierender Befund
- [x] #5 Die Anweisung des projektmanager nennt K13 als Teil seiner Prüfung
- [x] #6 claude-review.yml bleibt unverändert
- [x] #7 CLAUDE.md beschreibt, dass Code-Qualität (K13) nur lokal geprüft wird, falls die Review-Beschreibung dort das betrifft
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
1. doc-5: K13 (Code-Qualität und Korrektheit) mit Einstufung und Geltungsbereich nur lokal ergänzen, Ausgabeformat um K13-Zeile erweitern
2. doc-5 K12: low-risk nur mit lokalem Review inkl. bewertetem K13 in den Task-Notizen
3. doc-5 Anleitung/Grundsätze: Bezug K1–K12 auf K1–K13 anpassen, wo nötig
4. projektmanager.md: K13 als Teil der Prüfung nennen
5. CLAUDE.md: Hinweis, dass K13 nur lokal geprüft wird
6. claude-review.yml unverändert lassen
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- doc-5: neues Kriterium K13 Code-Qualität und Korrektheit (nur lokal) nach K12. Blockierend nur mit Stelle und konkretem Szenario (Logik, Fehlerbehandlung, Nebenläufigkeit/Lebenszyklus); vermutete Fehler, Lesbarkeit, Duplikate und Performance sind Hinweise. Im PR-Review auf GitHub steht K13 immer auf entfällt.
- doc-5 K12: neuer blockierender Punkt für low-risk: lokales Review mit bewertetem K13 muss in den Notizen stehen, darf nicht BLOCKIERT sein, keinen vermuteten Fehler unter K13 nennen, und nach seinem Stand darf kein Commit mehr Code ändern (git log <hash>..HEAD -- app tools .claude). Vermutete Fehler unter K13 gelten als Hinweis mit Entscheidungsbedarf, Stil-/Performance-Hinweise nicht.
- doc-5: Ausgabeformat um K13-Zeile, Anleitung (K1–K13) und Ausblick ergänzt, Statuszeile mit SG-45.
- projektmanager.md: K1–K13, eigener Schritt für K13 (geänderte Code-Dateien vollständig lesen), Beschreibung um Code-Qualität ergänzt.
- CLAUDE.md: Claude-Review-Absatz und low-risk-Regel um K13 ergänzt.
- claude-review.yml unverändert: Der Prompt nennt weiter K1–K12 und liest doc-5, das K13 für den PR-Review als entfällt festlegt. So läuft der Claude-Review für diesen PR normal, kein Bypass nötig.

Prüfung: python -m unittest discover -s .claude/hooks -> 7 Tests OK; git diff main -- .github leer.

DoD 1–4 entfällt: keine Code- oder Build-Dateien geändert, keine UI.

Hinweis: Die laufende Sitzung hat den Subagenten projektmanager mit der alten Anweisung (K1–K12) geladen; geänderte Agenten wirken erst in neuen Sitzungen. Für dieses Review wird er ausdrücklich auf doc-5 im Branch inkl. K13 verwiesen.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Code-Qualität und Korrektheit sind jetzt Teil des Reviews, aber nur lokal: doc-5 hat ein neues Kriterium K13, das nur der Subagent projektmanager prüft; der PR-Review auf GitHub weist K13 als entfällt aus. Damit low-risk-PRs nicht ohne diese Prüfung automatisch gemergt werden, verlangt K12 dafür ein lokales Review mit bewertetem K13 ohne spätere Code-Commits. projektmanager.md und CLAUDE.md sind angepasst, claude-review.yml bleibt unverändert.
<!-- SECTION:FINAL_SUMMARY:END -->
