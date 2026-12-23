---
id: SG-72
title: >-
  Gegenprüfung: Formtabellen für saber/hacer und Nachschärfungen aus dem Review
  von SG-60
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-21T15:27:37Z'
updated_date: '2026-12-23T12:03:31Z'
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
- [x] #1 Die Gegenprüfung erkennt die Präsensformen von saber und hacer; die beiden betroffenen Sätze sind gekennzeichnet und check_units.py meldet keine Fehler
- [x] #2 Die Ausnahme für feste Wendungen greift nur, wenn das Muster der eigenen Einheit in der Wendung steht; mit Unit-Test
- [x] #3 Korrekturen der Prüfrunde werden nur übernommen, wenn sie keine neuen Fehler einführen (auch keine Schemafehler); mit Unit-Test
- [ ] #4 Die private Sicherung ist aktualisiert, falls die Grammatik-Datei geändert wurde
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [ ] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Präsensformen mit Tests absichern und zwei private Beispiele samt Varianten so anpassen, dass die Formen außerhalb fester Wendungen stehen. G11.3 nur bei Nachweis des eigenen Musters anwenden. Neue Prüffehler einzeln abweisen, Lexikonindex wiederverwenden. Prüfungen, Sicherung und Review.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Befund zu AC 1: Beide Tabellen liegen im echten Lexikon vor. G11.3 blendet die Formen in festen Wendungen aus. Die Satznummern aus SG-60 sind nullbasiert.

Die beiden privaten Beispiele mitsamt Übersetzungen, falschen Varianten und weiteren Reihenfolgen sind angepasst und markiert. check_units.py meldet 0 Fehler. Die Gegenprüfung prüft bei fehlender eigener Einheit erneut mit sichtbaren Wendungen. Der Kontext hält den Index, die Prüfrunde vergleicht einzelne Meldungen inklusive Häufigkeit und verwendet die Prüfergebnisse für den Bericht erneut. 204 Lexikon-Tests und 7 Claude- sowie 5 Codex-Hook-Tests bestanden. DoD 4 entfällt (keine UI). Lokales Archiv vom 23.12. erstellt und geprüft, Grammatik und Bericht bytegleich. AC 4 offen bis zur Bestätigung der privaten Drive-Sicherung. Kein Auto-Merge vorher.
<!-- SECTION:NOTES:END -->
