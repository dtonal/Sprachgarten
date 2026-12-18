---
id: SG-59
title: Spanisches Startpaket auf Formatversion 2 heben
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-18T07:03:52Z'
updated_date: '2026-12-18T14:26:03Z'
labels:
  - lexikon
  - daten
  - ki
milestone: m-2
dependencies:
  - SG-58
documentation:
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
  - >-
    backlog/docs/konzept/doc-7 -
    Sprachgarten-–-Austauschformat-für-Lexikon-Daten.md
priority: high
type: task
ordinal: 45800
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die angereicherten Einträge des Startpakets bekommen Kennzeichnung (units je Beispielsatz) und Formangaben (inflection) nach doc-7 F10 und doc-11 G16.1. Arbeitsanweisung der Anreicherung erweitern, Nachanreicherung per Batch (submit und collect führt nur der Entwickler aus), Gegenprüfung und Abgleich aus dem Werkzeug, Übernahme, Sicherung. IDs, Bedeutungen und Sätze bleiben unverändert. Die Einschränkung aus SG-47 entfällt für künftige Sätze. Die erweiterte Arbeitsanweisung gilt danach auch für SG-34.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die Arbeitsanweisung verlangt Kennzeichnung und Formangaben nach doc-7 F10 und behandelt feste Wendungen als Chunk (doc-11 G11.3)
- [ ] #2 Alle angereicherten Einträge des Startpakets haben Formatversion 2, die Gegenprüfung meldet keine Fehler, Warnungen sind gesichtet
- [ ] #3 Die Abdeckung entlang der Progression ist mit der neuen Kennzeichnung neu berechnet und in doc-11 G5 nachgetragen (nur Zahlen)
- [ ] #4 Die private Sicherung ist aktualisiert (tools/lexicon/README.md, Abschnitt Sicherung)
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
1. Private Ablage heben: upgrade_format.py auf es.json und sv.json (legt <sprache>.v1.json daneben), Sicherung.
2. Arbeitsanweisung (AC1): neuer Abschnitt Kennzeichnung und Formangaben in enrichment/anweisung.md nach doc-7 F10 und doc-11 G11 (units je Satz mit Basis-Einheit, Muster in festen Wendungen zählen nicht, G11.3), inflection mit paradigm/patterns/forms nach der Musterliste aus es_forms; Satzregel 5 (SG-47) für neue Sätze aufheben, pruefung.md entsprechend. Katalog es.catalog.json kommt in den Prompt.
3. Neue Batch-Art "label" (Nachanreicherung) in enrich_batch.py und lexicon_tools/batch.py: prepare-label schneidet die enriched-Einträge des Lexikons in Pakete (label-NNN.input.json, eigener Namensraum neben package-NNN). Das Modell antwortet nur mit id, inflection und units je Satz (in Satzreihenfolge); das Werkzeug setzt sie in die Einträge ein, so bleiben IDs, Bedeutungen und Sätze per Konstruktion unverändert. collect prüft: alle IDs genau einmal, Satzzahl passt, Schema v2, P10, P12 (Formtabellen) und P11-Fehler über das Lexikon mit eingesetzten Ergebnissen; Fehler lassen das Paket offen, Warnungen für die Sichtung. merge übernimmt geprüfte Pakete in lexicon/es.json. Unit-Tests ohne Netz wie test_batch.py.
4. Dry-Run vorbereiten (submit --kind label --dry-run), Befehle für den Entwickler: submit und collect (API-Key nur im eigenen Terminal).
5. Ergebnisse prüfen, Fehler beheben (Nachlauf oder Handkorrektur), merge, check_units.py: keine Fehler, Warnungen und P13 (Jehle) sichten (AC2).
6. Abdeckung (AC3): Auswertung je Einheit und entlang der Progression aus der Kennzeichnung (Funktion im Werkzeug, getestet), Zahlen in doc-11 G5 nachtragen.
7. Echtes Lexikon mit build_db.py --version <n+1> bauen, App mit echtem Lexikon im Emulator starten, LexiconAssetInstrumentedTest; README (Nachanreicherung, Hinweis zum Übergang entfernen), Sicherung (AC4).
<!-- SECTION:PLAN:END -->
