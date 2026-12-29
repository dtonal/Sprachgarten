---
id: SG-121
title: 'Startbildschirm: Funktionen als Kacheln mit Icons'
status: Done
assignee:
  - '@codex'
created_date: '2026-12-29T06:19:22Z'
updated_date: '2026-12-29T06:59:00Z'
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
- [x] #1 „Vokabeln suchen“, „Grammatik“, „Lesen“ und „Foto“ erscheinen auf dem Startbildschirm als Kacheln in einem Raster, jede mit eigenem Icon und Beschriftung
- [x] #2 Jede Kachel öffnet dieselbe Funktion wie bisher der Knopf; gesperrte Zustände (z. B. „Lesen“ noch nicht freigeschaltet) bleiben erkennbar
- [x] #3 Kacheln sind im hellen und dunklen Erscheinungsbild gut lesbar und haben eine Beschreibung für Bedienungshilfen
- [x] #4 Beschriftungen kommen aus strings.xml; die Icons sind lizenzrechtlich unbedenklich (eigene oder Material-Icons)
- [x] #5 Im Emulator geprüft, Screenshots hell und dunkel liegen unter captures/
- [x] #6 CHANGELOG.md unter „Noch nicht ausgeliefert“ ergänzt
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
Umfang abstimmen. StartScreen mit zweispaltigem Raster, eigenen Vektoricons und vorhandenen Texten und Aktionen gestalten. Lesezugang und Bedienungshilfen prüfen. Changelog ergänzen, Gradle-Prüfungen und Emulator in beiden Designs, Review und PR.

Abgestimmt: nur Suche, Grammatik, Lesen und Foto im 2×2-Raster. Alle anderen Einträge bleiben an ihrem Platz.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Abgestimmt sind vier Kacheln in Blattform mit eigenen Vektoren und bestehenden strings.xml-Texten. Alle anderen Einträge bleiben unverändert. Wie zuvor zeigt Lesen die Freischaltbedingungen auf der Zielseite. API 35 separat getestet wegen abweichender Signatur im gemeinsamen AVD. Alle vier Ziele angetippt, Lesen zeigt 0 von 150 und fehlende Grammatik. UI Automator bestätigt vier fokussierbare, klickbare Elemente mit Text. Nachweise lokal unter captures/sg-121/01-hell.png, 02-dunkel.png und 03 bis 06 für die Ziele. Nach Zeilenendenkorrektur assembleDebug, testDebugUnitTest (1226 Tests), spotlessCheck und lint grün. Keine neue Fachlogik. Diff auf private Daten geprüft.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Suche, Grammatik, Lesen und Foto sind im 2×2-Raster mit eigenen Symbolen erreichbar. Navigation, Freischalthinweise, helles und dunkles Design im Emulator geprüft. Alle Projektprüfungen bestanden.
<!-- SECTION:FINAL_SUMMARY:END -->
