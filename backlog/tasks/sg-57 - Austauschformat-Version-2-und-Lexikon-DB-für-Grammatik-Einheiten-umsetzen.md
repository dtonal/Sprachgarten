---
id: SG-57
title: Austauschformat Version 2 und Lexikon-DB für Grammatik-Einheiten umsetzen
status: To Do
assignee: []
created_date: '2026-12-18T07:03:44Z'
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
