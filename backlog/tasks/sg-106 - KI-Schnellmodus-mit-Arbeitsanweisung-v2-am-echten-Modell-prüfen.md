---
id: SG-106
title: KI-Schnellmodus mit Arbeitsanweisung v2 am echten Modell prüfen
status: To Do
assignee: []
created_date: '2026-12-27T22:25:26Z'
labels:
  - ki
dependencies: []
priority: low
ordinal: 102000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
SG-105 trennt in der Antwort der Eingabehilfe Lesarten und gleichbedeutende Übersetzungen (ai/v2). Gemessen ist das nur mit gebauten Fake-Antworten. Auf dem Gerät mit echtem Key prüfen, ob das Modell Lesarten wie verlangt trennt und wie oft der Schnellmodus direkt speichert, nachfragt oder Felder offen lässt. Bei Bedarf die Arbeitsanweisung in einer neuen Version nachschärfen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Mindestens 20 typische spanische Wörter aus dem Arbeitsbuch sind im Release-Build mit dem Schnellmodus erfasst, Ergebnis je Wort notiert (gespeichert, Auswahl, offene Felder)
- [ ] #2 Fälle mit falsch getrennten oder zusammengelegten Lesarten sind beschrieben und, falls nötig, mit einer neuen Version der Arbeitsanweisung behoben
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
