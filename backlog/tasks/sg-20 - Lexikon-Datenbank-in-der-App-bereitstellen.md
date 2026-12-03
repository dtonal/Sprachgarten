---
id: SG-20
title: Lexikon-Datenbank in der App bereitstellen
status: To Do
assignee: []
created_date: '2026-12-02T18:36:51Z'
updated_date: '2026-12-03T19:02:15Z'
labels:
  - app
  - daten
milestone: m-1
dependencies:
  - SG-7
  - SG-10.2
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: high
type: feature
ordinal: 21000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Das Lexikon wird außerhalb der App aufbereitet und als fertige SQLite-Datei in den Assets ausgeliefert (doc-3 E8). Die App liest kein JSON. Es liegt in einer eigenen, schreibgeschützten Room-Datenbank, getrennt von den Lernerdaten und nur über stabile Eintrags-IDs mit ihnen verbunden (E7). Bei einer neuen Lexikon-Version wird die Datenbank komplett ersetzt, ohne den Lernfortschritt anzutasten.

Room übernimmt eine Asset-Datenbank nur beim ersten Anlegen. Wie eine neue Lexikon-Version auf bereits installierten Geräten ankommt, ist deshalb bewusst festzulegen und zu testen. Das exportierte Room-Schema ist der Vertrag mit dem Aufbereitungs-Tool (E8, SG-10.5). Die Struktur der Einträge folgt dem Austauschformat aus SG-10.2.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die Lexikon-DB ist eine eigene Room-Datenbank, die aus einer Asset-Datei geöffnet und von der App nicht beschrieben wird
- [ ] #2 Das Room-Schema der Lexikon-DB wird exportiert und versioniert (Vertrag für SG-10.5)
- [ ] #3 Ein Test belegt: Eine neue Lexikon-Version ersetzt die alte vollständig, die Lerner-DB bleibt unverändert
- [ ] #4 Ein Test belegt: IDs, die im neuen Lexikon fehlen oder als veraltet markiert sind, werden übersprungen, ohne Fehler und ohne Löschung in der Lerner-DB (E7)
- [ ] #5 Ein Repository liefert Einträge einer Sprache nach Häufigkeitsrang und einzelne Einträge per ID
- [ ] #6 Die Lexikon-DB ist vom Auto Backup ausgeschlossen (E9)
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

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-03 (aus SG-23): core.model enthält jetzt das Lexikon-Domänenmodell LexiconEntry, ExampleSentence und EntryKind nach doc-7 F2/F6. Die Lernregeln in core.learner arbeiten auf diesem Typ; die Lexikon-DB bildet ihre Tabellen darauf ab (Beispielsätze mit Markierung [[…]], deprecated als Flag).
<!-- SECTION:NOTES:END -->
