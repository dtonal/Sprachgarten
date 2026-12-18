---
id: SG-57
title: Austauschformat Version 2 und Lexikon-DB für Grammatik-Einheiten umsetzen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-18T07:03:44Z'
updated_date: '2026-12-18T09:06:55Z'
labels:
  - lexikon
  - lernlogik
milestone: m-2
dependencies: []
documentation:
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
  - >-
    backlog/docs/konzept/doc-7 -
    Sprachgarten-–-Austauschformat-für-Lexikon-Daten.md
priority: high
type: feature
ordinal: 45600
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Setzt die Formatversion 2 aus doc-7 F10 um (Entscheidungen in doc-11 G11, G15, SG-48): Kennzeichnung der Beispielsätze mit Einheiten (units), Angaben zu den Formen je Eintrag (inflection), neue Katalog-Datei im Repo (tools/lexicon/grammar/es.catalog.json nach doc-11 G3) und Grammatik-Datei mit Einführungskarten und Sätzen je Einheit in der privaten Ablage. Das Bautool übernimmt alles in eine neue Schemaversion der Lexikon-DB (Tabellen für Katalog, Karten, Sätze je Einheit, Formtabellen mit Einheiten je Zelle, Kennzeichnung je Beispielsatz). Das Erzeugen der Formtabellen nach Regeln und die Gegenprüfung kommen aus dem Folge-Task für das Werkzeug; hier reicht eine Schnittstelle, die vorhandene Formtabellen übernimmt.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Schemata lexicon-format-v2, Katalog und Grammatik-Datei liegen unter tools/lexicon/schema/, Beispiele unter tools/lexicon/examples/ sind angepasst
- [x] #2 Die Katalog-Datei für Spanisch enthält alle 50 Einheiten aus doc-11 G3 mit Leiter (Kontrast-Einheiten nach doc-11 G9.1)
- [x] #3 Das Bautool prüft P10, P14 und P15 aus doc-7 F10, hebt eine Datei der Version 1 einmalig auf Version 2 und bricht bei Version 1 mit klarer Meldung ab
- [x] #4 Die Lexikon-DB hat eine neue Schemaversion mit den Tabellen aus doc-11 G15.1; Room-Entities und LexiconRepository lesen sie, der Schema-Abgleich (doc-3 E8) ist grün
- [x] #5 Das Testlexikon im Repo enthält eine handgeschriebene Grammatik-Datei und Formtabellen für einige Einträge und ist neu gebaut
- [x] #6 doc-7 beschreibt Version 2 als aktuelle Version (F10 eingearbeitet, Abschnitt Änderungen)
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
Entscheidungen des Entwicklers (18.12.2026):
- units/inflection sind im Schema v2 optional (erlaubt/verboten je Wortart prüft das Schema); das Bautool verlangt sie für jeden enriched-Eintrag der App-Datei. Das Heben auf v2 setzt nur formatVersion und meldet, was fehlt. Bis SG-59 lässt sich das echte Lexikon nicht neu bauen.
- units und inflection sind nur für Sprachen mit Katalog-Datei Pflicht. sv wird nur auf formatVersion 2 gehoben, Sätze ohne units.
- Formtabellen: build() bekommt sie als Parameter (Eintrags-ID -> Zelle -> Form + Einheiten); build_db.py liest sie optional aus <sprache>.forms.json neben der Lexikon-Datei (eigenes Schema). SG-58 erzeugt sie später.

Schritte:
1. Schemata unter tools/lexicon/schema/: lexicon-format-v2 (units je Satz, inflection je Eintrag), grammar-catalog-v1, grammar-v1 (Karten, Sätze je Einheit), form-tables-v1. validate.py wählt das Schema nach formatVersion.
2. Katalog tools/lexicon/grammar/es.catalog.json mit allen 50 Einheiten aus doc-11 G3 (Leiter nach G9.1, Kontrast für die drei Kontrast-Einheiten), baseUnit es.satz.aussage.
3. Bautool: liest Katalog, Grammatik-Datei und Formtabellen; prüft P10, P14 (inkl. Abgleich mit der vorigen App-Datei), P15; verlangt units/inflection bei Sprachen mit Katalog; bricht bei Version 1 mit Hinweis auf das Heben ab. Neues Skript upgrade_format.py hebt eine Datei einmalig von 1 auf 2. build_raw/enrich behalten die Formatversion der Datei.
4. Lexikon-DB Schemaversion 3: Tabellen grammar_unit, deprecated_unit, unit_card, unit_card_example, unit_sentence, form_cell, Spalte units in example. Room-Entities, DAO, Mapper, Domänenmodell (core.model) und LexiconRepository; Tests.
5. Testlexikon und Beispiele auf v2: units und inflection, handgeschriebene Grammatik-Datei (einige Einheiten, eine draft-Karte) und Formtabellen für einige Einträge; neu bauen.
6. doc-7 auf Version 2 als aktuelle Version, README des Werkzeugs, CHANGELOG nur falls spürbar (nicht der Fall).
7. Build, Unit-Tests, spotless, lint, Python-Tests, Instrumented-Test des Assets.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung (18.12.2026):
- Entscheidungen des Entwicklers vor der Umsetzung: units/inflection Pflicht nur im Bautool; Pflicht nur für Sprachen mit Katalog (sv ohne units); Formtabellen als Parameter von build() und optional aus <sprache>.forms.json.
- Schemata: lexicon-format-v2, grammar-catalog-v1 (mit baseUnit), grammar-v1, form-tables-v1. validate.py wählt das Lexikon-Schema nach formatVersion; build_raw behält die Version einer vorhandenen Datei.
- Katalog tools/lexicon/grammar/es.catalog.json per Skript aus der G3-Tabelle von doc-11 erzeugt (50 Einheiten, 33 A1, 17 A2, drei Kontrast-Leitern); ein Test hält Anzahl, Reihenfolge und Leitern fest.
- Neues Modul lexicon_tools/grammar.py (P10, P14 inkl. Abgleich mit der vorigen App-Datei, P15, Felder je Leiter, Formtabellen), lexicon_tools/upgrade.py und upgrade_format.py (hebt einmalig, alte Datei bleibt als <sprache>.v1.json).
- Über F10 hinaus geprüft: Sätze je Einheit nennen die eigene Einheit (doc-11 G12.2 letzter Punkt); eine Einheit der vorigen App-Datei darf nicht herausfallen (analog SG-52).
- Lexikon-DB Room-Schema 3: grammar_unit, deprecated_unit, unit_card, unit_card_example, unit_sentence, form_cell, example.units. Domänenmodell GrammarUnit, UnitCard, UnitSentence, FormCell, ExampleSentence.units; Markierung in Marking gebündelt. LexiconRepository: grammarUnits, deprecatedUnits, unitCard, unitSentences, formTables.
- Testlexikon auf v2: alle es-Sätze gekennzeichnet, inflection für 14 Einträge, Grammatik-Datei mit 5 Einheiten aller Leitern (es.verb.ser als draft), Formtabellen für hablar, ser, casa, grande; neu gebaut mit Lexikon-Version 2.
- Folge für die private Ablage: Das echte Lexikon (v1) lässt sich bis SG-59 nicht neu bauen, und die alte App-Datei (Schema 2) öffnet nicht mit Schema 3. Im Worktree war sprachgarten.lexiconAssets deshalb auskommentiert; README beschreibt das. Heben der privaten Dateien ist Teil von SG-59 (nicht hier ausgeführt).
- Prüfungen: assembleDebug, testDebugUnitTest, spotlessCheck, lint (nur bestehende Versions-Hinweise), python -m unittest discover -s tools/lexicon (101 Tests), connectedDebugAndroidTest (4 Tests grün). Emulator: App startet mit dem neuen Testlexikon, Sitzung beginnt (Screenshot außerhalb des Repos). Dafür musste eine Sprachgarten-Installation mit anderer Signatur vom Emulator deinstalliert werden (mit Zustimmung des Entwicklers).
- DoD 4: keine UI-Änderung; Startprüfung im Emulator trotzdem gemacht.
- CHANGELOG: entfällt, auf dem Gerät nicht spürbar (Lexikon-Schema kommt erst mit der gemeinsamen Auslieferung, doc-11 G16.4).

### Review SG-57 (Projektmanager, 2026-12-18)

Geprüft: Branch sg-57-format-v2-grammatik, Stand bd988af

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | Hinweis |
| K5 Tests für Fachlogik | Hinweis |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- keine

Hinweise:
- K4: `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL. Die Werkzeug-Tests konnte der Reviewer nicht selbst grün sehen: Der Bash-Wächter lässt nur `python -m unittest discover -s tools/lexicon` zu, nicht den Interpreter aus der venv; das System-Python hat kein `jsonschema` und bricht mit `ModuleNotFoundError` ab (Umgebungsproblem, kein Befund am Code). Die Notizen nennen 101 grüne Werkzeug-Tests; die CI führt sie beim PR erneut aus, ihr Ergebnis vor dem Merge ansehen.
- K5: `Marking.find` (core/model/Marking.kt) hat einen neuen Fehlerpfad „Unclosed marking“ (z. B. `Ayer [[hablé.`), den weder `UnitSentenceTest` noch `ExampleSentenceTest` abdeckt. Verhalten bleibt eine IllegalArgumentException wie zuvor; reiner Randfall-Hinweis.
- K13: `upgrade_format.py` Zeilen 41-42: Zwischen `os.replace(path, copy)` und `os.replace(temporary, path)` fehlt bei einem Fehler im zweiten Schritt (z. B. Datei durch Sync gesperrt) die Datei `es.json`; ein erneuter Lauf verweigert dann wegen der vorhandenen `es.v1.json`. Daten gehen nicht verloren (alte Datei als .v1.json, neue als .tmp), Wiederherstellung ist Handarbeit. Nur Robustheit, kein Entscheidungsbedarf.
- K13: Sonst ohne Befund gelesen: grammar.py (P10, P14 inkl. Abgleich mit der vorigen App-Datei, P15, Felder je Leiter, Formtabellen), upgrade.py, database.py (read_previous liest Schema-2-Dateien ohne Einheiten-Tabellen korrekt, Grammatikprüfung erst nach fehlerfreier Formatprüfung, Formtabellen nur für angereicherte Einträge), validate.py, build_db.py, build_raw.py; App: Entities, DAO (alle Zugriffe suspend, Kartenbeispiele per @Transaction), Mapper, Repository (Chunking wie bisher), Domänenmodell. Mehrfach-Markierungen schließt zusätzlich das Schema grammar-v1 aus, ein Absturz beim Lesen der Sätze ist damit nicht zu erwarten.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Formatversion 2 des Austauschformats und Room-Schema 3 der Lexikon-DB für Grammatik-Einheiten (doc-7 F10, doc-11 G15).

- Werkzeug: Schemata für Lexikon v2, Katalog, Grammatik-Datei und Formtabellen; spanischer Katalog mit allen 50 Einheiten aus doc-11 G3; Bautool prüft P10, P14, P15 und die Felder je Leiter, verlangt units/inflection für Sprachen mit Katalog und lehnt Version 1 mit Hinweis auf upgrade_format.py ab; Formtabellen werden übernommen (Parameter oder <sprache>.forms.json).
- App: neue Tabellen, Entities, DAO, Mapper, Domänenmodell und Repository-Methoden für Einheiten, Karten, Sätze je Einheit, Formtabellen und die Kennzeichnung der Beispielsätze.
- Testlexikon und Beispiele auf v2, mit Grammatik-Datei und Formtabellen, neu gebaut; doc-7 und README nachgezogen.
- Geprüft: Build, Unit-Tests, spotless, lint, 101 Werkzeug-Tests, Instrumented-Tests, Start und Sitzung im Emulator.
- Risiko/Folge: Bis SG-59 lässt sich das echte Lexikon nicht neu bauen, und Debug-Builds mit dem echten Lexikon starten nicht (Schema 2 gegen 3); Muster-Namen in inflection legt SG-58 fest.
<!-- SECTION:FINAL_SUMMARY:END -->
