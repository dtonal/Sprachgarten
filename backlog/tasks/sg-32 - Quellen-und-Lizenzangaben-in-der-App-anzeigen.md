---
id: SG-32
title: Quellen- und Lizenzangaben in der App anzeigen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-03T15:04:35Z'
updated_date: '2026-12-05T18:27:10Z'
labels:
  - app
  - lizenz
milestone: m-1
dependencies:
  - SG-10.5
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

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Lexikon-Quellen: Modell `LexiconSource` in core.model, DAO-Abfrage auf `lexicon_source`, `LexiconRepository.sources()` (nach Sprache und Position), Repository-Test mit Robolectric.
2. Bibliothekslizenzen: Gradle-Plugin AboutLibraries (Android-Variante, 14.2.1, passt zu Compose 1.10/AGP 9) erzeugt beim Build `res/raw/aboutlibraries.json` aus den echten Abhängigkeiten, gelesen über `aboutlibraries-core`. Kein UI-Modul der Bibliothek, eigene Compose-Liste. Die portierte FSRS-Referenz (py-fsrs, MIT) kommt als eigene Bibliotheksdefinition in die Plugin-Konfiguration, damit sie in derselben Liste erscheint.
3. Bildschirm „Quellen und Lizenzen“ (core.ui.licenses): ViewModel mit StateFlow, Lexikon-Quellen je Sprache mit Name, Lizenz, Link, Zitat, Hinweis bei fehlenden Quellen; Bibliotheken mit Lizenzname und aufklappbarem Lizenztext. Texte in strings.xml, ViewModel-Unit-Tests.
4. Einstieg vom vorläufigen Startbildschirm (Textbutton), Navigation per Zustand in MainActivity mit Zurück-Geste. SG-27 übernimmt den Einstieg in den endgültigen Startbildschirm.
5. Build, Tests, Spotless, Lint, Emulator mit Screenshot.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Aus SG-10.5 (04.12.2026): Die Quellenangaben stehen in der Tabelle lexicon_source der Lexikon-DB (Sprache, Position, Name, Lizenz, URL, Zitat; Schema-Version 2). Ein DAO zum Lesen fehlt noch. Im Testlexikon hat Spanisch eine Quelle, Schwedisch bewusst keine.

Start ohne SG-27 (05.12.2026): Von SG-27 wird nur der Startbildschirm gebraucht. Der Einstieg kommt vorerst auf den vorläufigen Startbildschirm, SG-27 übernimmt ihn (Hinweis dort). Deshalb Abhängigkeit zu SG-27 entfernt.
<!-- SECTION:NOTES:END -->
