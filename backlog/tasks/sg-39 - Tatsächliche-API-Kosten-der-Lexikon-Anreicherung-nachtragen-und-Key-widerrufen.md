---
id: SG-39
title: Tatsächliche API-Kosten der Lexikon-Anreicherung nachtragen und Key widerrufen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-05T19:13:54Z'
updated_date: '2026-12-06T06:15:02Z'
labels:
  - lexikon
  - ki
milestone: m-1
dependencies:
  - SG-10.7
priority: low
type: chore
ordinal: 45000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Aus SG-10.7: Die Kosten der Batch-API für das Startpaket des spanischen Lexikons sind in der Anthropic-Console erst mit Verzögerung sichtbar. Geschätzt hat enrich_batch.py 2,18 USD für vier Batches vom 05.12.2026 (enrich Paket 2, review Paket 1–2, enrich Paket 3–6, review Paket 3–6). Der Entwickler liest die tatsächlichen Kosten ab und widerruft danach den API-Key, der nur für die Lexikon-Anreicherung angelegt wurde (CLAUDE.md, Abschnitt Secrets). Für SG-34 wird der Key neu angelegt.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Die tatsächlichen Kosten laut Anthropic-Console für die Batches vom 05.12.2026 sind in den Notizen dieses Tasks festgehalten und mit der Schätzung von 2,18 USD verglichen
- [x] #2 Der API-Key für die Lexikon-Anreicherung ist in der Console deaktiviert und wird für SG-34 wieder aktiviert (Entscheidung des Entwicklers statt Widerruf)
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
1. Tatsächliche Kosten (2,19 USD laut Entwickler) in den Notizen festhalten und mit der Schätzung 2,18 USD vergleichen.
2. AC #2 an die Entscheidung des Entwicklers anpassen: Key bleibt bestehen, ist aber in der Console deaktiviert.
3. Task abschließen, Review durch projektmanager, PR (low-risk, nur Backlog).
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Tatsächliche Kosten laut Anthropic-Console für die vier Batches vom 05.12.2026: 2,19 USD. Schätzung von enrich_batch.py: 2,18 USD. Abweichung 0,01 USD (unter 1 %); die Schätzung im Werkzeug ist für weitere Pakete (SG-34) brauchbar.

Key: Der Entwickler hat entschieden, den Key nicht zu widerrufen, sondern in der Console zu deaktivieren. Für SG-34 wird er wieder aktiviert statt neu angelegt. AC #2 entsprechend angepasst. Bei Verdacht auf Offenlegung gilt weiter CLAUDE.md, Abschnitt Secrets: widerrufen.

DoD #1–#4 entfallen: nur Backlog-Änderung, kein App-Code und keine UI.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Tatsächliche API-Kosten der Lexikon-Anreicherung vom 05.12.2026 nachgetragen: 2,19 USD gegenüber geschätzten 2,18 USD. Der API-Key ist auf Wunsch des Entwicklers deaktiviert statt widerrufen und wird für SG-34 wieder aktiviert; AC #2 entsprechend angepasst.
<!-- SECTION:FINAL_SUMMARY:END -->
