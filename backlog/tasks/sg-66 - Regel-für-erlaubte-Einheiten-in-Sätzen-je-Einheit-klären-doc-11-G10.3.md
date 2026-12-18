---
id: SG-66
title: Regel für erlaubte Einheiten in Sätzen je Einheit klären (doc-11 G10.3)
status: To Do
assignee: []
created_date: '2026-12-18T10:44:03Z'
labels:
  - lexikon
  - lernlogik
milestone: m-2
dependencies:
  - SG-58
priority: high
ordinal: 55000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-11 G10.3 verlangt, dass Sätze je Einheit nur die Einheit, ihre Voraussetzungen und Einheiten mit kleinerer Nummer in der Progression voraussetzen. Für frühe Einheiten ist das nicht erfüllbar: Ein Satz zu es.satz.aussage (Nummer 1) braucht schon eine Verbform (es.praes.ar, Nummer 4). Das Werkzeug meldet Verstöße seit SG-58 nur als Warnung (check_units.py). Vor der Herstellung der Sätze (SG-60) festlegen, welche Einheiten ein Satz zusätzlich nutzen darf (z. B. Basis-Formen wie Präsens der ar-Verben und ser), doc-11 G10.3 anpassen und die Prüfung im Werkzeug darauf umstellen (Fehler statt Warnung, falls die Regel dann trägt).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 doc-11 G10.3 nennt eine erfüllbare Regel für erlaubte Einheiten in Sätzen je Einheit, auch für die ersten Einheiten der Progression
- [ ] #2 allowed_units in tools/lexicon/lexicon_tools/es_unitcheck.py setzt die Regel um und ist mit Unit-Tests abgedeckt
- [ ] #3 Die Schwere der Meldung (Fehler oder Warnung) ist in doc-11 festgelegt und im Werkzeug umgesetzt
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
