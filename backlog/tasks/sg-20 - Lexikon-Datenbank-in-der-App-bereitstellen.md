---
id: SG-20
title: Lexikon-Datenbank in der App bereitstellen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T18:36:51Z'
updated_date: '2026-12-04T19:05:47Z'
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
- [x] #1 Die Lexikon-DB ist eine eigene Room-Datenbank, die aus einer Asset-Datei geöffnet und von der App nicht beschrieben wird
- [x] #2 Das Room-Schema der Lexikon-DB wird exportiert und versioniert (Vertrag für SG-10.5)
- [x] #3 Ein Test belegt: Eine neue Lexikon-Version ersetzt die alte vollständig, die Lerner-DB bleibt unverändert
- [x] #4 Ein Test belegt: IDs, die im neuen Lexikon fehlen oder als veraltet markiert sind, werden übersprungen, ohne Fehler und ohne Löschung in der Lerner-DB (E7)
- [x] #5 Ein Repository liefert Einträge einer Sprache nach Häufigkeitsrang und einzelne Einträge per ID
- [x] #6 Die Lexikon-DB ist vom Auto Backup ausgeschlossen (E9)
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Entscheidungen des Entwicklers (04.12.2026):
- Austausch: Bei jedem App-Update (geänderte lastUpdateTime/versionCode des Pakets, auch bei `adb install -r`) wird lexicon.db gelöscht und von Room neu aus dem Asset kopiert. Eine Markierungsdatei neben der DB hält fest, für welche Installation kopiert wurde. Kein Versionsvergleich; die Lexikon-Version steht trotzdem in der DB (Tabelle lexicon_info).
- Veraltete Einträge: eigene Tabelle deprecated_entry(id, language, replaced_by). Die Eintragstabelle enthält nur aktive (enriched) Einträge mit Pflichtspalten; raw-Einträge kommen nicht hinein (doc-7 F3).

Umsetzung in `core.data.lexicon`:
1. Room-Entities nur mit einfachen Spalten (Vertrag für SG-10.5): `entry` (Felder aus doc-7 F2, Werte wie im Austauschformat, z. B. `word`, `noun`, `masculine`; Listen als JSON-Arrays in TEXT-Spalten; Index language+rank), `example` (entry_id, position, text, translation, other_forms), `deprecated_entry`, `lexicon_info` (eine Zeile mit version).
2. LexiconDatabase (Version 1, Schema-Export nach app/schemas), Öffnen per createFromInputStream aus dem Asset `lexicon/lexicon.db`; LexiconInstaller ersetzt die Datei bei neuer Installation.
3. LexiconDao nur mit SELECT-Abfragen; Mapper auf LexiconEntry (Modell um level, tags, usageNote ergänzt).
4. LexiconRepository: Version, Einträge einer Sprache nach Rang (mit limit/offset), Eintrag per ID, Einträge zu ID-Liste (fehlende und veraltete übersprungen), veraltete IDs mit replacedBy.
5. DI-Modul `di/LexiconDatabaseModule`.
6. Backup: Regeln sind schon Include-only (nur learner.db); Kommentar und Test, dass lexicon.db nicht gesichert wird.
7. Tests (Robolectric): Repository-Abfragen und Abbildung, Austausch bei App-Update (neue Version ersetzt alte vollständig, learner.db byte-gleich), fehlende/veraltete IDs werden übersprungen ohne Löschung in der Lerner-DB, DAO schreibt nicht, Schema exportiert, Backup-Regeln.
8. doc-3 E7/E8/E9 um Umsetzungshinweise ergänzen (Vertrag für SG-10.5: user_version, Spaltenwerte, Asset-Pfad).

Das echte Asset liefert SG-10.5; die Tests bauen die Asset-Datei selbst.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-03 (aus SG-23): core.model enthält jetzt das Lexikon-Domänenmodell LexiconEntry, ExampleSentence und EntryKind nach doc-7 F2/F6. Die Lernregeln in core.learner arbeiten auf diesem Typ; die Lexikon-DB bildet ihre Tabellen darauf ab (Beispielsätze mit Markierung [[…]], deprecated als Flag).

2026-12-04 Umsetzung:
- `core.data.lexicon`: LexiconDatabase (Room, Version 1, Schema exportiert), Entities `entry`, `example`, `deprecated_entry`, `lexicon_info` mit einfachen Spalten (Werte des Austauschformats, Listen als JSON-Arrays), LexiconDao nur mit SELECT, Mapper auf LexiconEntry, LexiconRepository mit RoomLexiconRepository, LexiconInstaller. DI: `di/LexiconDatabaseModule`.
- LexiconEntry um `level`, `tags` und `usageNote` ergänzt, damit die DB alle Felder eines enriched-Eintrags abbildet.
- Room öffnet die Datei erst beim ersten Zugriff. Ein Test, der die DB nur öffnet und wieder schließt, kopiert also nichts. Die Austausch-Tests lesen deshalb beim Installieren die Version. Gegenprobe: Mit abgeschaltetem Installer schlagen 3 der 6 Austausch-Tests fehl.
- Lesend wird über createFromInputStream geöffnet. Das echte Asset `assets/lexicon/lexicon.db` liefert erst SG-10.5. Bis dahin injiziert noch niemand das Repository; ein Zugriff ohne Asset würde scheitern.
- Backup: Die Regeln waren schon Include-only. Ein neuer Test belegt, dass nur learner.db gesichert wird.
- doc-3 E7, E8 und E9 sind um Umsetzung, Austauschregel und Vertrag für SG-10.5 ergänzt.
- DoD #4 entfällt: keine UI-Änderung, nichts im Emulator Sichtbares.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Lexikon-DB als eigene, schreibgeschützte Room-Datenbank `lexicon.db` in `core.data.lexicon` (doc-3 E7, E8).

- Schema (Version 1) nach `app/schemas/` exportiert, als Vertrag für SG-10.5: Tabellen `entry` (nur aktive Einträge), `example`, `deprecated_entry` (ID und replacedBy) und `lexicon_info` (Lexikon-Version). Die Spaltenwerte folgen dem Austauschformat.
- Austausch nach Entscheidung des Entwicklers: Nach jedem App-Update löscht LexiconInstaller die installierte Kopie, Room kopiert das Asset neu. Es gibt keine Migrationen der Lexikon-DB.
- LexiconRepository: Version, Einträge einer Sprache nach Rang (mit Paging), Eintrag per ID, aktive Einträge zu einer ID-Liste (veraltete und fehlende werden übersprungen), veraltete IDs mit Ersatz.
- Hilt-Modul `LexiconDatabaseModule`. LexiconEntry hat jetzt auch level, tags und usageNote.
- Tests (Robolectric): Abfragen und Abbildung, vollständiger Austausch bei App-Update, Lerner-DB bleibt byte-gleich, Lernstand zu veralteten oder fehlenden IDs wird übersprungen und nicht gelöscht, DAO nur mit SELECT, Schema exportiert, Backup nur für learner.db.
- Geprüft: assembleDebug, testDebugUnitTest, spotlessCheck und lint sind grün.

Offen für SG-10.5: das echte Asset `app/src/main/assets/lexicon/lexicon.db` und der Abgleich mit dem exportierten Schema.
<!-- SECTION:FINAL_SUMMARY:END -->
