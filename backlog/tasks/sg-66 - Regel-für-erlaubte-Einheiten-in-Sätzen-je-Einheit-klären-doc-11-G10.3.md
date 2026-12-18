---
id: SG-66
title: Regel für erlaubte Einheiten in Sätzen je Einheit klären (doc-11 G10.3)
status: Done
assignee:
  - '@claude'
created_date: '2026-12-18T10:44:03Z'
updated_date: '2026-12-18T12:17:43Z'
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
- [x] #1 doc-11 G10.3 nennt eine erfüllbare Regel für erlaubte Einheiten in Sätzen je Einheit, auch für die ersten Einheiten der Progression
- [x] #2 allowed_units in tools/lexicon/lexicon_tools/es_unitcheck.py setzt die Regel um und ist mit Unit-Tests abgedeckt
- [x] #3 Die Schwere der Meldung (Fehler oder Warnung) ist in doc-11 festgelegt und im Werkzeug umgesetzt
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [x] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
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

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- Entscheidungen des Entwicklers (18.12.2026): Grundvorrat-Regel; Grundvorrat im Spanischen es.verb.ser und es.praes.ar; Verstöße sind Fehler.
- Befund vor der Entscheidung: Nach G11.2 und G13.2 wäre ohne Ausnahme kein Satz zu es.satz.aussage sichtbar (jeder Satz braucht eine Verbform), die erste Einheit ließe sich nie freischalten. Deshalb gilt der Grundvorrat in Übungen und Check der eigenen Einheit als freigeschaltet (doc-11 G11.2, G9.2, G13.2).
- Katalog: neues optionales Feld coreUnits (Schema grammar-catalog-v1, es.catalog.json), P14 prüft es (aktiv, nicht die Basis-Einheit, Voraussetzungen nur Basis-Einheit oder Grundvorrat); doc-7 F10 und P11/P14 ergänzt.
- es_unitcheck: Catalog.core, basic_units, allowed_units mit Grundvorrat; nicht erlaubte Einheiten in Kartenbeispielen und Sätzen je Einheit sowie weniger als 5 Grundsätze (UNIT_MIN_BASIC_SENTENCES) sind Fehler.
- Testlexikon: Grammatik-Datei angepasst (je Einheit mindestens 5 Grundsätze, Kartenbeispiele ohne nicht erlaubte Einheiten), Asset als Version 4 neu gebaut; TestLexiconAssetTest auf die neuen Gegenformen angepasst. Test-Fixtures in test_grammar und test_database erzeugen jetzt Grundsätze.
- Folge für die App (nicht Teil dieses Tasks): Die Ausnahme für den Grundvorrat setzen SG-62 (Sichtbarkeit) und SG-63 (Stoff-Zählung) um. coreUnits steht bisher nur im Katalog des Werkzeugs, nicht in der Lexikon-DB; wie die App den Grundvorrat erfährt, entscheidet SG-62.

DoD:
- #4 UI-Änderungen im Emulator: entfällt, keine Änderung an der Oberfläche (nur Werkzeug, Testlexikon und Dokumente).
- CHANGELOG: entfällt, auf dem Gerät ändert sich nichts.

Prüfungen: assembleDebug, testDebugUnitTest, spotlessCheck, lint grün; Lexikon-Tests (150) und Hook-Tests grün.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
doc-11 G10.3 nennt eine erfüllbare Regel: Sätze je Einheit dürfen die Einheit, ihre Voraussetzungen, den Grundvorrat (es.verb.ser, es.praes.ar; Katalogfeld coreUnits) und frühere Einheiten nutzen, Kartenbeispiele dieselben ohne frühere Einheiten; mindestens 5 Grundsätze je Einheit. In Übungen und Check der eigenen Einheit gilt der Grundvorrat als freigeschaltet (G11.2, G13.2), sonst hätte die erste Einheit keinen sichtbaren Satz. Das Werkzeug meldet Verstöße als Fehler (P11), P14 prüft coreUnits. Testlexikon angepasst und als Version 4 neu gebaut. Die App-Seite der Ausnahme folgt in SG-62 und SG-63.
<!-- SECTION:FINAL_SUMMARY:END -->
