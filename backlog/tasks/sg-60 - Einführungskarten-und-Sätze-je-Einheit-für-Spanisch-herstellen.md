---
id: SG-60
title: Einführungskarten und Sätze je Einheit für Spanisch herstellen
status: To Do
assignee: []
created_date: '2026-12-18T07:04:24Z'
updated_date: '2026-12-18T12:35:46Z'
labels:
  - lexikon
  - daten
  - ki
milestone: m-2
dependencies:
  - SG-58
  - SG-66
documentation:
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
priority: high
type: task
ordinal: 45900
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Nach doc-11 G10.3: Werkzeug und Arbeitsanweisung für Einführungskarten (Regel, Tabelle, Beispiele) und 15 bis 20 Sätze je Einheit mit Kennzeichnung und je nach Leiter Gegenform, falschen Varianten oder weiteren Reihenfolgen. Batch über die Claude-API (submit und collect nur durch den Entwickler), zweite Prüfrunde, automatische Prüfung, Prüfung der Karten durch den Entwickler, Stand reviewed. Ergebnis ist die Grammatik-Datei in der privaten Ablage.

Vor der Herstellung (Entscheidung des Entwicklers vom 18.12.2026, aus SG-66): Verstöße gegen doc-11 G10.3 (nicht erlaubte Einheiten, weniger als 5 Grundsätze) sind nur bei Einheiten mit Karte im Stand reviewed Fehler, bei draft Warnungen. Sonst bricht der Bau des echten Lexikons ab, solange eine Einheit unfertig ist, obwohl draft-Einheiten nach P15 gar nicht in die App kommen. check_units.py listet die Warnungen weiter vollständig. Umsetzung in check_document (tools/lexicon/lexicon_tools/es_unitcheck.py) mit Tests, doc-11 G10.3 und doc-7 P11 anpassen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Arbeitsanweisung und Werkzeug liegen unter tools/lexicon/, die automatische Prüfung nach doc-11 G10.3 Punkt 4 ist mit Unit-Tests abgedeckt
- [ ] #2 Für alle 50 Einheiten gibt es eine Karte und mindestens 15 Sätze, davon mindestens 5 nur mit der Einheit, ihren Voraussetzungen und dem Grundvorrat (doc-11 G10.3); die Gegenprüfung meldet keine Fehler
- [ ] #3 Der Entwickler hat alle Karten gelesen und auf reviewed gesetzt und eine Stichprobe der Sätze geprüft; Befunde stehen in den Task-Notizen
- [ ] #4 Die private Sicherung ist aktualisiert
- [ ] #5 Verstöße gegen doc-11 G10.3 sind nur bei Einheiten mit Karte reviewed Fehler, bei draft Warnungen; mit Unit-Tests abgedeckt, doc-11 G10.3 und doc-7 P11 angepasst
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
