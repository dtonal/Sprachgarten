---
id: SG-57
title: Austauschformat Version 2 und Lexikon-DB für Grammatik-Einheiten umsetzen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-18T07:03:44Z'
updated_date: '2026-12-18T08:20:26Z'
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
- [ ] #1 Schemata lexicon-format-v2, Katalog und Grammatik-Datei liegen unter tools/lexicon/schema/, Beispiele unter tools/lexicon/examples/ sind angepasst
- [ ] #2 Die Katalog-Datei für Spanisch enthält alle 50 Einheiten aus doc-11 G3 mit Leiter (Kontrast-Einheiten nach doc-11 G9.1)
- [ ] #3 Das Bautool prüft P10, P14 und P15 aus doc-7 F10, hebt eine Datei der Version 1 einmalig auf Version 2 und bricht bei Version 1 mit klarer Meldung ab
- [ ] #4 Die Lexikon-DB hat eine neue Schemaversion mit den Tabellen aus doc-11 G15.1; Room-Entities und LexiconRepository lesen sie, der Schema-Abgleich (doc-3 E8) ist grün
- [ ] #5 Das Testlexikon im Repo enthält eine handgeschriebene Grammatik-Datei und Formtabellen für einige Einträge und ist neu gebaut
- [ ] #6 doc-7 beschreibt Version 2 als aktuelle Version (F10 eingearbeitet, Abschnitt Änderungen)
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
