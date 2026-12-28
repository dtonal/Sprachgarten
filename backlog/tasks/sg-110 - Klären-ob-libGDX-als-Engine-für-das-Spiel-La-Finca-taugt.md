---
id: SG-110
title: Klären, ob libGDX als Engine für das Spiel La Finca taugt
status: To Do
assignee: []
created_date: '2026-12-28T09:58:36Z'
updated_date: '2026-12-28T10:11:21Z'
labels: []
milestone: m-3
dependencies: []
references:
  - https://claude.ai/artifact/VupQcHSAdsktrCGHCmPELS
  - https://libgdx.com
documentation:
  - backlog/docs/konzept/doc-14 - Sprachgarten-–-Spielkonzept-La-Finca.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: low
type: spike
ordinal: 106000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-14 beschreibt ein Spiel in der App: eine begehbare Finca in Pixelart, in der Samen aus dem Lernerfolg ausgegeben werden. Es beginnt mit Compose-Canvas. Für eine größere Welt mit Kachelkarten, Kamera, Animationen und Kollision kommt libGDX in Frage (Apache 2.0, in eine bestehende Android-App einbettbar). Godot ist verworfen (doc-14, Abschnitt 6).

Bevor der Entwickler sich für eine Engine entscheidet, soll ein Prototyp in einem Branch echte Zahlen und Erfahrungen liefern. Eine harte Vorgabe des Entwicklers: Alles muss sich mit Claude Code umsetzen lassen (doc-14, Abschnitt 7). Code, Karten, Grafiken und Texte liegen als Text oder per Skript erzeugt im Repo, Prüfungen laufen ohne Bedienung per Maus.

Der Prototyp-Code wird nicht nach `main` gemergt. Nach `main` kommen nur das Ergebnis in doc-14 und gegebenenfalls ein Vorschlag für eine Architekturentscheidung in doc-3.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Im Prototyp-Branch startet libGDX eingebettet in die bestehende App (Debug-Build) und ist von der App aus erreichbar, ohne die übrige App zu beeinträchtigen
- [ ] #2 Eine Kachelkarte aus einer Textdatei wird geladen, und ein Gärtner läuft mit Kollision darüber; im Emulator per Screenshot belegt
- [ ] #3 Der Prototyp zeigt eine Zahl aus dem echten Lernstand (z. B. Wörter, die sitzen), die er über eine Schnittstelle aus der App erhält, ohne dass die Spiellogik Android oder Room kennt
- [ ] #4 Ein Stück Spiellogik (z. B. Wachstum oder Samen-Ökonomie) ist ohne Engine als JVM-Unit-Test geprüft
- [ ] #5 Gemessen und dokumentiert: Zuwachs der Debug-APK, Startzeit der Spielansicht und Speicherbedarf im Emulator, Auswirkung auf Build-Zeit und CI
- [ ] #6 Bewertet und dokumentiert: Verträglichkeit mit den Architekturregeln aus CLAUDE.md (ein Modul, Package-Struktur, Abhängigkeitsregel, ArchitectureTest), mit Hilt und mit dem Lebenszyklus der Activity
- [ ] #7 Bewertet und dokumentiert: Ob sich Karten, Sprites und Logik vollständig mit Claude Code ohne grafische Werkzeuge erstellen, ändern und prüfen lassen
- [ ] #8 Vergleich mit Compose-Canvas für die Stufen 2 und 4 aus doc-14 mit klarer Empfehlung, Ergebnis in doc-14 festgehalten
- [ ] #9 Prototyp-Code bleibt im Branch und wird nicht nach main gemergt; Lizenzen aller genutzten Bibliotheken und Grafiken sind geprüft und notiert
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
