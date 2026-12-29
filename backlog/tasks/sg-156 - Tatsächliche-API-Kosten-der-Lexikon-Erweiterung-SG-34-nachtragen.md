---
id: SG-156
title: Tatsächliche API-Kosten der Lexikon-Erweiterung SG-34 nachtragen
status: To Do
assignee: []
created_date: '2026-12-29T15:56:27Z'
labels:
  - lexikon
  - ki
dependencies:
  - SG-34
priority: low
ordinal: 159000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die Anthropic-Console zeigt die Kosten der Batches vom 29.12.2026 aus SG-34 erst mit Verzögerung. Geschätzt laut enrich_batch.py status: enrich 1,64 USD, review 1,23 USD, zusammen 2,87 USD. Der Key ist bereits deaktiviert (Entwickler, 29.12.2026).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die tatsächlichen Kosten laut Anthropic-Console für die Batches vom 29.12.2026 (SG-34) stehen in den Notizen und sind mit der Schätzung von 2,87 USD verglichen
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind nachgewiesen: Zustände einzelner Screens per Screenshot-Test (Referenzbilder angesehen); Abläufe über mehrere Screens, Audio, Kamera, Hintergrundarbeit und Anbindung an andere Apps im Emulator (Screenshot als Nachweis, nicht im Repo; Abgrenzung in CLAUDE.md)
- [ ] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [ ] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->
