---
id: SG-32
title: Quellen- und Lizenzangaben in der App anzeigen
status: To Do
assignee: []
created_date: '2026-12-03T15:04:35Z'
updated_date: '2026-12-04T19:44:03Z'
labels:
  - app
  - lizenz
milestone: m-1
dependencies:
  - SG-10.5
  - SG-27
documentation:
  - backlog/docs/konzept/doc-6 - Sprachgarten-–-Datenquellen-für-das-Lexikon.md
  - >-
    backlog/docs/konzept/doc-7 -
    Sprachgarten-–-Austauschformat-für-Lexikon-Daten.md
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
priority: medium
type: feature
ordinal: 37000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Das Lexikon in der APK beruht auf der Kelly-Liste (CC BY 4.0 bzw. CC BY-SA 3.0) und ELELex (CC BY-NC-SA 4.0). Diese Lizenzen verlangen eine Quellenangabe, sobald die Daten weitergegeben werden. Das gilt auch beim privaten Einsatz, weil die App auf die Geräte von Person A und Person B kommt (doc-6 Q5). doc-6 sieht die Angaben „in der App“ vor und weist die Umsetzung SG-10 zu. Das Austauschformat trägt sie im Feld `sources`, und SG-10.5 übernimmt sie in die App-Datei (doc-7). Einen Bildschirm, der sie zeigt, plant aber kein Task.

Dazu kommen die Lizenzen der eigenen Abhängigkeiten (u. a. Apache-2.0, das Hinweise bei Weitergabe verlangt) und gegebenenfalls die Quelle der FSRS-Referenzimplementierung aus SG-22. Ohne einen festen Ort in der App bleiben die Lizenzpflichten bei der Inbetriebnahme (SG-28) unerfüllt.

Gamification oder weitere Menüs gehören nicht dazu (doc-2, Nicht-Ziele). Es genügt ein schlichter, vom Startbildschirm aus erreichbarer Bereich.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Vom Startbildschirm aus ist ein Bereich mit Quellen- und Lizenzangaben erreichbar
- [ ] #2 Die Angaben zu den Lexikon-Quellen werden aus den Daten der Lexikon-DB gelesen (Feld sources nach doc-7), nicht im Code wiederholt
- [ ] #3 Für jede Lexikon-Quelle sind Name, Lizenz, Link und Zitat nach doc-6 sichtbar
- [ ] #4 Die Lizenzen der eingebundenen Bibliotheken werden angezeigt und bleiben bei neuen Abhängigkeiten ohne Handarbeit aktuell
- [ ] #5 Ist die Lexikon-DB ohne Quellenangaben (z. B. Testlexikon), zeigt der Bereich das ohne Fehler an
- [ ] #6 UI-Texte stehen in strings.xml; ViewModel mit Unit-Tests abgedeckt
- [ ] #7 Im Emulator geprüft, mit Screenshot-Nachweis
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
Aus SG-10.5 (04.12.2026): Die Quellenangaben stehen in der Tabelle lexicon_source der Lexikon-DB (Sprache, Position, Name, Lizenz, URL, Zitat; Schema-Version 2). Ein DAO zum Lesen fehlt noch. Im Testlexikon hat Spanisch eine Quelle, Schwedisch bewusst keine.
<!-- SECTION:NOTES:END -->
