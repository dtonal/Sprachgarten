---
id: SG-114
title: Lesetext an die KI senden, Antwort prüfen und im Archiv ablegen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-28T10:23:35Z'
updated_date: '2026-12-28T13:06:30Z'
labels:
  - ki
  - daten
milestone: m-2
dependencies:
  - SG-112
  - SG-113
documentation:
  - >-
    backlog/docs/konzept/doc-15 -
    Sprachgarten-–-Regeln-für-das-Lesen-von-Texten-aus-Fotos.md
  - backlog/docs/konzept/doc-13 - Sprachgarten-–-Regeln-für-Übungen-aus-Fotos.md
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
priority: medium
type: feature
ordinal: 110000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Anfrage, Prüfung und Ablage für den Modus „Text lesen“ ohne UI (doc-15 T2, T7, T8, T10): neue Anfrageart TEXT_READING mit Bild oder Text, Zeitgrenze 90 s und Ausgabegrenze, Arbeitsanweisung und Schema als Asset im aktuellen Ordner, Fake, Service mit Neuversuch und Anfrageprotokoll, Tabelle in content.db mit Obergrenze und Löschen, Aufbereitung des Bilds mit 2048 Pixeln, Herkunft text der Lexikon-Wünsche samt Exportschema.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 AiRequestKind TEXT_READING sendet Bild oder Text mit eigener Zeitgrenze und Ausgabegrenze aus doc-15 T11; Key und Tageslimit laufen über den AiService
- [x] #2 Arbeitsanweisung text-reading.md, text-reading.es.md und text-reading.schema.json liegen im aktuellen Asset-Ordner und verlangen die Platzhalter aus T6.2
- [x] #3 Der Fake liefert einen festen Beispiel-Lesetext und mit eigenen Keys nothing_found, unsuitable und eine abgeschnittene Antwort
- [x] #4 Der Service prüft nach T3, macht einen automatischen Neuversuch nach T7 und schreibt das Anfrageprotokoll mit den Zählwerten aus T9.1
- [x] #5 Lesetexte liegen in einer neuen Tabelle der Inhalts-DB mit Obergrenze 20, Reihenfolge nach letztem Öffnen und Löschen (T8)
- [x] #6 Das Bild wird mit höchstens 2048 Pixeln und ohne Metadaten aufbereitet und nach der Verarbeitung gelöscht (T2.1, T6.3)
- [x] #7 Lexikon-Wünsche kennen die Herkunft text; das Exportschema erlaubt sie bei formatVersion 1, Tests der App und der Werkzeuge sind angepasst (T10)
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
1. core.ai: AiRequestKind TEXT_READING, Anfrage mit Bild oder Text, Zeitgrenze 90 s, Ausgabegrenze 8000, Konfiguration ReadingLimits (T11)
2. Assets text-reading.md, text-reading.es.md, text-reading.schema.json im aktuellen Prompt-Ordner
3. FakeAiClient: Beispiel-Lesetext, Keys für nothing_found, unsuitable, abgeschnittene Antwort
4. Service in core.data: Anfrage über AiService, Prüfung mit SG-112-Logik, ein automatischer Neuversuch, Anfrageprotokoll mit Zählwerten (SG-113)
5. content.db: Tabelle für Lesetexte, Obergrenze 20, Reihenfolge nach letztem Öffnen, Löschen; neue DB-Version
6. Bildaufbereitung mit 2048 Pixeln, Löschen nach Verarbeitung
7. Lexikon-Wünsche: Herkunft text, Exportschema und Werkzeug-Tests
8. Tests, Build, Lint, Review
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung (SG-114):
- core.ai: AiRequestKind.TEXT_READING; ClaudeSettings.readingRequestTimeout 90 s, in di aus ReadingRules.readingRequestTimeoutSeconds; AiPrompts.textReading mit TextReadingContent (Image oder Text) und TextReadingInput (Grenzen aus T2.3, freigeschaltete Einheiten, keine bekannten Wörter), maxOutputTokens = readingMaxOutputTokens (8000).
- Assets text-reading.md, text-reading.es.md, text-reading.schema.json neu im aktuellen Ordner v2. Bestehende Texte bleiben unverändert, daher keine neue PROMPT_VERSION. Die Anweisung verlangt alle Platzhalter aus ReadingPlaceholders.ALL (Test).
- FakeAiClient: SAMPLE_TEXT_READING (Schild vor einem Café, Wörter des Testlexikons, Platzhalter [Name], zwei Erklärungen, Glossar-Wort barra), Keys fake-reading-nothing, fake-reading-unsuitable und fake-reading-truncated (truncated = true). Die abgeschnittene Antwort im Sinne von T7 deckt der vorhandene Key fake-cut-off ab (INVALID_RESPONSE, automatischer Neuversuch).
- TextReadingService (core.data.content): block, texts, prepareImage (PhotoStore mit readingMaxImageEdgePx 2048), sendImage, sendText (Vorab-Ersetzung erneut, Grenze 3000 Zeichen nach der Ersetzung, TooLong ohne Senden), open (erneute Prüfung ohne gemeldete Erklärungen, kaputte Einträge fliegen raus), delete, discardImage. Ein automatischer Neuversuch nach readingAutoRetries; Anfrageprotokoll mit AiReadingRequestDetails aus SG-113. Das Bild wird nach einem endgültigen Ergebnis gelöscht und bleibt bei Failed, InvalidAnswer und Blocked für Vorschau bzw. Nochmal versuchen (keepsInput), wie im PhotoViewModel. Läuft wie die Foto-Lektion NonCancellable zu Ende.
- content.db Version 6 mit Tabelle reading_text (RoomReadingTextArchiveRepository): Obergrenze readingArchiveSize je Sprache, Reihenfolge nach letztem Öffnen bzw. Entstehung, Löschen; dazu Vormerkungen und Funde (ReadingTakeovers), eigene Wörter je Form, gemeldete Sätze und Erklärungen für SG-115. Gespeichert wird die Antwort als Ganzes wie bei der Foto-Lektion, damit Satz- und Glossar-Nummern zum Anfrageprotokoll passen.
- PhotoPreparer und PhotoStore.prepare nehmen eine Kantenlänge, Standard bleibt 1568 (PhotoImageSettings.PHOTO_MAX_EDGE_PX).
- AiRequestLog lehnt Lese-Details bei anderen Arten ab (wie bei Foto-Details); dafür Testdaten im AiRequestLogRepositoryTest und LearnerDatabaseMigrationTest auf TEXT_READING gesetzt. Kein Schema- oder Migrationseingriff.
- WishOrigin.TEXT; Exportschema erlaubt photo und text bei formatVersion 1; Fixture mit einem Wunsch je Herkunft, App-Test und Schema-Tests angepasst. Die Werkzeuge lesen origin nicht und behandeln beide gleich.
- Ohne UI: Aktionen, Antippen, Lesedaten und Melden verdrahtet SG-115.

DoD #4 entfällt: keine UI-Änderung, die Oberfläche folgt mit SG-115.
Prüfungen: assembleDebug, testDebugUnitTest, spotlessCheck, lint grün; Lexikon-Werkzeuge 220 Tests OK.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Anfrage, Prüfung und Ablage für den Modus „Text lesen“ ohne UI: neue Anfrageart TEXT_READING mit Bild oder Text, 90 s Zeitgrenze und 8000 Tokens Ausgabe; Arbeitsanweisung und Schema als Asset in v2; Fake mit Beispiel-Lesetext und Keys für nothing_found, unsuitable und abgeschnittenen Text; TextReadingService mit Prüfung nach T3, einem automatischen Neuversuch, Anfrageprotokoll nach T9.1, Bildaufbereitung mit 2048 Pixeln und Löschen des Bilds; Archiv reading_text in content.db (Version 6) mit Obergrenze 20, Reihenfolge nach letztem Öffnen und Löschen; Lexikon-Wünsche mit Herkunft text samt Exportschema und Tests.
<!-- SECTION:FINAL_SUMMARY:END -->
