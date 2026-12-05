---
id: SG-32
title: Quellen- und Lizenzangaben in der App anzeigen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-03T15:04:35Z'
updated_date: '2026-12-05T18:44:45Z'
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
- [x] #1 Vom Startbildschirm aus ist ein Bereich mit Quellen- und Lizenzangaben erreichbar
- [x] #2 Die Angaben zu den Lexikon-Quellen werden aus den Daten der Lexikon-DB gelesen (Feld sources nach doc-7), nicht im Code wiederholt
- [x] #3 Für jede Lexikon-Quelle sind Name, Lizenz, Link und Zitat nach doc-6 sichtbar
- [x] #4 Die Lizenzen der eingebundenen Bibliotheken werden angezeigt und bleiben bei neuen Abhängigkeiten ohne Handarbeit aktuell
- [x] #5 Ist die Lexikon-DB ohne Quellenangaben (z. B. Testlexikon), zeigt der Bereich das ohne Fehler an
- [x] #6 UI-Texte stehen in strings.xml; ViewModel mit Unit-Tests abgedeckt
- [x] #7 Im Emulator geprüft, mit Screenshot-Nachweis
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

Umsetzung (05.12.2026):
- Lexikon-Quellen: `LexiconDao.sources()` liest `lexicon_source`, `LexiconRepository.sources()` liefert `LexiconSource` (core.model) nach Sprache und Position. Nichts davon steht im Code.
- Bibliothekslizenzen: Gradle-Plugin AboutLibraries `com.mikepenz.aboutlibraries.plugin.android` 14.2.1 schreibt bei jedem Build `res/raw/aboutlibraries.json` aus den aufgelösten Abhängigkeiten, gelesen mit `aboutlibraries-core` (`AboutLibrariesLicenseRepository`). Neue Abhängigkeiten erscheinen ohne Handarbeit. Das UI-Modul der Bibliothek wird nicht genutzt (eigene Compose-Liste, Texte in strings.xml).
- Version 14.2.1 statt 15.x: 15.x verlangt Kotlin 2.4 und Compose 1.12, das Projekt hat Kotlin 2.2.10 und Compose 1.10 (BOM 2026.02.01). Lint meldet die neuere Version als Hinweis.
- Die Lizenztexte holt das Plugin beim Build von SPDX. Mit `offlineMode = true` fehlten sie (nur Lizenzname), deshalb Standardmodus. Der Build braucht ohnehin Netz für die Abhängigkeiten.
- py-fsrs (portierter Code, MIT) steht als eigene Definition in `app/aboutlibraries/` und erscheint in derselben Liste, Hinweis in THIRD_PARTY_NOTICES.md.
- Bildschirm `core.ui.licenses` (LicensesViewModel, LicensesScreen): Abschnitt Wortschatz mit Name, Lizenz, Link und Quellenangabe je Sprache, Hinweis „Das installierte Lexikon nennt keine Quellen.“ ohne Quellen; Abschnitt Programmbibliotheken mit Version und Lizenzname, ein Tipp klappt Website, Lizenzlink und Lizenztext auf. Links öffnen den Browser, die App braucht keine Internet-Berechtigung.
- Einstieg: Textbutton „Quellen und Lizenzen“ auf dem vorläufigen Startbildschirm, Navigation per Zustand in MainActivity mit Zurück-Geste. SG-27 übernimmt den Einstieg (Hinweis dort).
- Sprachnamen kommen wie beim Sprachausgabe-Hinweis aus `Locale.getDefault()`; im englischen Emulator steht deshalb „Spanish“, auf deutschen Geräten „Spanisch“.
- Tests: LexiconRepositoryTest (Reihenfolge, alle Felder, Lexikon ohne Quellen), TestLexiconAssetTest liest die Quellen jetzt über das Repository, LibraryLicensesTest (Plugin-JSON, Robolectric, weil der Parser Android-Klassen braucht), LicensesViewModelTest (Gruppierung, ohne Quellen, Laden, Auf- und Zuklappen).
- Emulator (Pixel_8_API_35, Testlexikon): Einstieg, Quellen des Testlexikons, Bibliotheksliste, aufgeklappte Lizenztexte (Apache-2.0, py-fsrs MIT) und Zurück geprüft, Screenshots außerhalb des Repos.

DoD: alle Punkte erfüllt; `assembleDebug`, `testDebugUnitTest`, `spotlessCheck` und `lint` laufen fehlerfrei.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Neuer Bildschirm „Quellen und Lizenzen“, erreichbar vom vorläufigen Startbildschirm. Er zeigt die Quellen der Lexikon-Daten aus der Tabelle `lexicon_source` der Lexikon-DB (Name, Lizenz, Link, Quellenangabe je Sprache, Hinweis bei fehlenden Quellen) und die Lizenzen aller eingebundenen Bibliotheken. Diese erzeugt das Gradle-Plugin AboutLibraries bei jedem Build aus den Abhängigkeiten; die portierte FSRS-Referenz (py-fsrs, MIT) ist als eigener Eintrag ergänzt. ViewModel, Datenzugriff und Parser sind mit Unit-Tests abgedeckt, der Bildschirm ist im Emulator geprüft. SG-27 übernimmt den Einstieg in den endgültigen Startbildschirm.
<!-- SECTION:FINAL_SUMMARY:END -->
