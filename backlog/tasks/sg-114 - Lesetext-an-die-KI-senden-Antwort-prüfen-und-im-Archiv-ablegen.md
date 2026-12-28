---
id: SG-114
title: Lesetext an die KI senden, Antwort prüfen und im Archiv ablegen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-28T10:23:35Z'
updated_date: '2026-12-28T12:31:41Z'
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
- [ ] #1 AiRequestKind TEXT_READING sendet Bild oder Text mit eigener Zeitgrenze und Ausgabegrenze aus doc-15 T11; Key und Tageslimit laufen über den AiService
- [ ] #2 Arbeitsanweisung text-reading.md, text-reading.es.md und text-reading.schema.json liegen im aktuellen Asset-Ordner und verlangen die Platzhalter aus T6.2
- [ ] #3 Der Fake liefert einen festen Beispiel-Lesetext und mit eigenen Keys nothing_found, unsuitable und eine abgeschnittene Antwort
- [ ] #4 Der Service prüft nach T3, macht einen automatischen Neuversuch nach T7 und schreibt das Anfrageprotokoll mit den Zählwerten aus T9.1
- [ ] #5 Lesetexte liegen in einer neuen Tabelle der Inhalts-DB mit Obergrenze 20, Reihenfolge nach letztem Öffnen und Löschen (T8)
- [ ] #6 Das Bild wird mit höchstens 2048 Pixeln und ohne Metadaten aufbereitet und nach der Verarbeitung gelöscht (T2.1, T6.3)
- [ ] #7 Lexikon-Wünsche kennen die Herkunft text; das Exportschema erlaubt sie bei formatVersion 1, Tests der App und der Werkzeuge sind angepasst (T10)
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
1. core.ai: AiRequestKind TEXT_READING, Anfrage mit Bild oder Text, Zeitgrenze 90 s, Ausgabegrenze 8000, Konfiguration ReadingLimits (T11)
2. Assets text-reading.md, text-reading.es.md, text-reading.schema.json im aktuellen Prompt-Ordner
3. FakeAiClient: Beispiel-Lesetext, Keys für nothing_found, unsuitable, abgeschnittene Antwort
4. Service in core.data: Anfrage über AiService, Prüfung mit SG-112-Logik, ein automatischer Neuversuch, Anfrageprotokoll mit Zählwerten (SG-113)
5. content.db: Tabelle für Lesetexte, Obergrenze 20, Reihenfolge nach letztem Öffnen, Löschen; neue DB-Version
6. Bildaufbereitung mit 2048 Pixeln, Löschen nach Verarbeitung
7. Lexikon-Wünsche: Herkunft text, Exportschema und Werkzeug-Tests
8. Tests, Build, Lint, Review
<!-- SECTION:PLAN:END -->
