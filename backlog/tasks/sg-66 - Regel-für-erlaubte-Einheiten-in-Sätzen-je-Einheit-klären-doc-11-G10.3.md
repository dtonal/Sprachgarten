---
id: SG-66
title: Regel für erlaubte Einheiten in Sätzen je Einheit klären (doc-11 G10.3)
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-18T10:44:03Z'
updated_date: '2026-12-18T12:08:45Z'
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

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Entscheidungen des Entwicklers (18.12.2026): Grundvorrat-Regel, Grundvorrat = es.verb.ser und es.praes.ar, Verstöße sind Fehler.

1. doc-11: G10.3 Punkt 2 auf die Grundvorrat-Regel umstellen (erlaubt: Einheit, Voraussetzungen, Grundvorrat, frühere Einheiten; mindestens 5 Sätze nur aus Einheit, Voraussetzungen und Grundvorrat), G10.1 Beispiele der Karte entsprechend, G11.2 Ausnahme (Grundvorrat gilt in Übungen und Check der eigenen Einheit als freigeschaltet), G13.2 Zählung, G12 Umsetzungsnotiz (Fehler statt Warnung), Begründung.
2. Katalog: Feld coreUnits in es.catalog.json und grammar-catalog-v1.schema.json, P14 prüft es (aktiv, nicht die Basis-Einheit, Voraussetzungen nur Basis oder Grundvorrat); doc-7 Katalogtabelle und P14 ergänzen.
3. es_unitcheck: Catalog kennt den Grundvorrat, allowed_units setzt die Regel um, check_document meldet nicht erlaubte Einheiten und zu wenige Grundsätze als Fehler; Unit-Tests.
4. Testlexikon: Grammatik-Datei an die Regel anpassen, Testlexikon neu bauen, abhängige App-Tests anpassen.
5. Build, Tests, spotless, lint, Lexikon-Tests; Review durch projektmanager, PR.
<!-- SECTION:PLAN:END -->
