---
id: SG-33
title: Schwedisch nach dem MVP ergänzen
status: To Do
assignee: []
created_date: '2026-12-03T18:41:10Z'
updated_date: '2026-12-05T19:40:15Z'
labels:
  - lexikon
  - sprache
dependencies:
  - SG-28
references:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: low
type: feature
ordinal: 38000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Seit dem 03.12.2026 enthält das MVP nur Spanisch für Person A (doc-2 Abschnitt 7). Grund sind die Kosten der Lexikon-Anreicherung über die Claude-API (doc-3 E15). Schwedisch für Person B folgt nach dem MVP, seit 05.12.2026 erst nach dem Ausbau der App (doc-2 Abschnitt 8).

Vorhanden sind schon: das Sprachmodul Schwedisch (SG-19), die schwedische Rohliste mit Kuration (SG-10.3) und das erste angereicherte Paket mit 50 Einträgen (SG-10.4) in der privaten Ablage.

Offene Punkte aus dem Probepaket (SG-10.4, package-001.notes.md): finnas fehlt in der Rohliste und soll per Kuration ergänzt werden; finna (gehoben) und dess stehen sehr weit oben.

Wenn der Umfang beim Planen zu groß ist, wird der Task in Teilaufgaben zerlegt (Lexikon, Stimme, App).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Das Startpaket des schwedischen Lexikons (ca. 300 häufigste Einträge inkl. Probepaket, doc-6 Q4) ist mit dem Werkzeug aus SG-10.4 angereichert und geprüft, einschließlich Stichprobe gegen ein Wörterbuch
- [ ] #2 finnas ist per Kuration ergänzt; die Ränge von finna und dess sind geprüft
- [ ] #3 Die App-Datei des Lexikons enthält Spanisch und Schwedisch (Werkzeug aus SG-10.5)
- [ ] #4 Eine Stimme für sv-SE ist auf dem Gerät von Person B geprüft (wie SG-17)
- [ ] #5 Die App bietet die Wahl der Lernsprache; ob und wie sie gewechselt werden kann, ist mit dem Entwickler entschieden und in doc-2 nachgetragen
- [ ] #6 Eine Sitzung ist im Emulator auf Schwedisch durchgespielt und die App auf dem Gerät von Person B in Betrieb genommen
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
2026-12-05 (Entscheidung des Entwicklers, doc-2 Abschnitt 8): Schwedisch kommt nicht direkt nach dem MVP, sondern erst deutlich später, wenn die App für Spanisch ausgebaut ist. Erster Ausbau nach dem MVP sind KI-generierte Inhalte (Meilenstein m-2, SG-40, SG-41). Priorität auf Low gesetzt.
<!-- SECTION:NOTES:END -->
