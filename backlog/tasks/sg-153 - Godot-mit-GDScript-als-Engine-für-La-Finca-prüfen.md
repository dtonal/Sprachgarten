---
id: SG-153
title: Godot mit GDScript als Engine für La Finca prüfen
status: To Do
assignee: []
created_date: '2026-12-29T15:18:46Z'
labels: []
milestone: m-3
dependencies: []
references:
  - https://godotengine.org/
  - >-
    backlog/tasks/sg-110 -
    Klären-ob-libGDX-als-Engine-für-das-Spiel-La-Finca-taugt.md
documentation:
  - backlog/docs/konzept/doc-14 - Sprachgarten-–-Spielkonzept-La-Finca.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: low
type: spike
ordinal: 150000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Doc-14 Abschnitt 6 schließt Godot wegen Editor, Build, zweiter Codebasis, APK-Größe und Datenaustausch aus. Ein eigenständiger Prototyp soll diese Einwände unter denselben Bedingungen wie der libGDX-Spike SG-110 überprüfen. Ziel ist eine Entscheidung für die Stufen 2 und 4 aus doc-14 Abschnitt 8.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Godot startet eingebettet in der Debug-App. Rückkehr zum Training, Pause und Wiederaufnahme sind im Emulator geprüft.
- [ ] #2 GDScript steuert den Gärtner auf einer aus Text geladenen Kachelkarte mit Kollision. Screenshots im Emulator belegen den Ablauf.
- [ ] #3 Ein echter Lernstand gelangt über eine Kotlin-Schnittstelle zu GDScript und wird angezeigt. Das Spiel greift weder direkt auf Room zu noch verändert es den Lernstand.
- [ ] #4 Eine Spielregel wie Pflanzenwachstum ist in reinem Kotlin per JVM-Test geprüft. Die Aufgabenverteilung zwischen Kotlin und GDScript sowie der Test der Schnittstelle sind dokumentiert.
- [ ] #5 APK-Zuwachs, Startzeit der Spielansicht, Speicherbedarf und Build-Zeit sind mit Referenzbuild und Messbedingungen dokumentiert. Der zusätzliche CI-Aufwand ist bewertet.
- [ ] #6 Einbettung, Activity-Lebenszyklus, Hilt, Modulstruktur und ArchitectureTest sind anhand von doc-3 E1 bis E5 und CLAUDE.md bewertet.
- [ ] #7 Für Szenen, Karten, Sprites, Skripte, Import, Export und Tests ist gemäß doc-14 Abschnitt 7 belegt, welche Schritte mit Claude Code ohne grafischen Editor möglich sind und wo manuelle Schritte bleiben.
- [ ] #8 Doc-14 Abschnitte 6 und 9 enthalten eine begründete Empfehlung je Stufe gegenüber Compose-Canvas und libGDX. Verfügbare Messwerte aus SG-110 sind einbezogen, offene Vergleiche gekennzeichnet.
- [ ] #9 Quellen und Lizenzen der Bibliotheken und Grafiken sind dokumentiert. Der Prototyp bleibt im Branch, nur die Auswertung und gegebenenfalls ein Architekturvorschlag gelangen nach main.
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind nachgewiesen: Zustände einzelner Screens per Screenshot-Test (Referenzbilder angesehen); Abläufe über mehrere Screens, Audio, Kamera, Hintergrundarbeit und Anbindung an andere Apps im Emulator (Screenshot als Nachweis, nicht im Repo; Abgrenzung in CLAUDE.md)
- [ ] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [ ] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->
