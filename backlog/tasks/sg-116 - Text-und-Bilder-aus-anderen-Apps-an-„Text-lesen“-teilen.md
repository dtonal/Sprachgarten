---
id: SG-116
title: Text und Bilder aus anderen Apps an „Text lesen“ teilen
status: To Do
assignee: []
created_date: '2026-12-28T10:23:55Z'
labels:
  - ki
  - ui
milestone: m-2
dependencies:
  - SG-115
documentation:
  - >-
    backlog/docs/konzept/doc-15 -
    Sprachgarten-–-Regeln-für-das-Lesen-von-Texten-aus-Fotos.md
priority: low
type: feature
ordinal: 112000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Intent-Filter für ACTION_SEND mit text/plain und image/* (doc-15 T1 Schritt 3, T10). Geteilte Inhalte öffnen den Bereich Foto im Modus „Text lesen“ mit Vorschau bzw. Textfeld; nichts geht ohne Bestätigung hinaus. Berührt AndroidManifest.xml (Sperrliste), den PR merged der Entwickler. Ändert CHANGELOG.md.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Sprachgarten erscheint im Teilen-Menü für Text und Bilder
- [ ] #2 Geteilter Text öffnet das Textfeld mit Vorab-Ersetzung, ein geteiltes Bild die Vorschau, beides im Modus Text lesen
- [ ] #3 Ohne Key, Netz oder Tageslimit zeigt der Bereich den Hinweis aus T7 statt zu senden
- [ ] #4 Ein geteiltes Bild wird nur gelesen; die verkleinerte Kopie im Cache wird nach T6.3 gelöscht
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
