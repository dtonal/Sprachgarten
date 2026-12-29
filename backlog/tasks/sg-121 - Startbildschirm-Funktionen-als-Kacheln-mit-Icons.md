---
id: SG-121
title: 'Startbildschirm: Funktionen als Kacheln mit Icons'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-29T06:19:22Z'
updated_date: '2026-12-29T06:34:04Z'
labels: []
dependencies: []
priority: medium
type: enhancement
ordinal: 120000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Rückmeldung aus der Nutzung (Person A): Auf dem Startbildschirm stehen die Funktionen „Vokabeln suchen“, „Grammatik“, „Lesen“ und „Foto“ als einfache Knöpfe untereinander. Sie sollen als Kacheln in einem Raster (bei vier Funktionen 2×2) mit je einem passenden, schönen Icon erscheinen, damit der Startbildschirm übersichtlicher und einladender wirkt.

Offen bei der Umsetzung: ob weitere Einträge des Startbildschirms (z. B. „Meine Wörter“, „AnkiDroid“, „KI-Funktionen“) ebenfalls Kacheln werden; vor der Umsetzung mit dem Entwickler klären. Der Stil folgt dem Sprachgarten-Design (SG-42) und funktioniert im hellen und dunklen Erscheinungsbild (SG-104).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 „Vokabeln suchen“, „Grammatik“, „Lesen“ und „Foto“ erscheinen auf dem Startbildschirm als Kacheln in einem Raster, jede mit eigenem Icon und Beschriftung
- [ ] #2 Jede Kachel öffnet dieselbe Funktion wie bisher der Knopf; gesperrte Zustände (z. B. „Lesen“ noch nicht freigeschaltet) bleiben erkennbar
- [ ] #3 Kacheln sind im hellen und dunklen Erscheinungsbild gut lesbar und haben eine Beschreibung für Bedienungshilfen
- [ ] #4 Beschriftungen kommen aus strings.xml; die Icons sind lizenzrechtlich unbedenklich (eigene oder Material-Icons)
- [ ] #5 Im Emulator geprüft, Screenshots hell und dunkel liegen unter captures/
- [ ] #6 CHANGELOG.md unter „Noch nicht ausgeliefert“ ergänzt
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
Umfang abstimmen. StartScreen mit zweispaltigem Raster, eigenen Vektoricons und vorhandenen Texten und Aktionen gestalten. Lesezugang und Bedienungshilfen prüfen. Changelog ergänzen, Gradle-Prüfungen und Emulator in beiden Designs, Review und PR.
<!-- SECTION:PLAN:END -->
