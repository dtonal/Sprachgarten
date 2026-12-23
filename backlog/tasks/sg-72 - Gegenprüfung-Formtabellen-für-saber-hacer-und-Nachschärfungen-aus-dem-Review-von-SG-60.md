---
id: SG-72
title: >-
  Gegenprüfung: Formtabellen für saber/hacer und Nachschärfungen aus dem Review
  von SG-60
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-21T15:27:37Z'
updated_date: '2026-12-23T11:50:17Z'
labels:
  - lexikon
dependencies:
  - SG-60
priority: low
type: enhancement
ordinal: 61000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Aus SG-60 (Durchsicht und Review des projektmanager) offen geblieben:

- Die Gegenprüfung P11 (es_unitcheck.py) erkennt sé (saber) und hace (hacer) nicht, weil die Formtabellen fehlen. Deshalb bleiben es.satz.inhalt Satz 10 ohne es.praes.yo-unreg und es.satz.si-praes Satz 9 ohne es.praes.er-ir; eine Kennzeichnung wäre heute ein Fehler nach G12.
- check_unit_item stuft „eigene Einheit gekennzeichnet, aber nicht erkannt“ schon dann zur Warnung herab, wenn der Satz irgendeine feste Wendung enthält, nicht erst, wenn das Muster der Einheit in dieser Wendung steht (doc-11 G11.3).
- units_batch.py übernimmt Korrekturen der Prüfrunde, wenn danach nicht mehr Prüffehler bleiben als vorher; check_item bricht bei Schemafehlern früh ab, der Vergleich nur über die Anzahl ist deshalb schwach.
- Kleinigkeiten: unbenutzter Import Path in unitmake.py, Lexikon-Index wird in _handle_review mehrfach gebaut.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die Gegenprüfung erkennt die Präsensformen von saber und hacer; die beiden betroffenen Sätze sind gekennzeichnet und check_units.py meldet keine Fehler
- [ ] #2 Die Ausnahme für feste Wendungen greift nur, wenn das Muster der eigenen Einheit in der Wendung steht; mit Unit-Test
- [ ] #3 Korrekturen der Prüfrunde werden nur übernommen, wenn sie keine neuen Fehler einführen (auch keine Schemafehler); mit Unit-Test
- [ ] #4 Die private Sicherung ist aktualisiert, falls die Grammatik-Datei geändert wurde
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
Präsensformen und gezielte Prüfung innerhalb fester Wendungen in es_unitcheck ergänzen. Prüfrunde anhand konkreter Fehler absichern, Kontext wiederverwenden. Regressionstests, private Satzmarkierungen, check_units und Sicherung, Projektprüfungen und Review.
<!-- SECTION:PLAN:END -->
