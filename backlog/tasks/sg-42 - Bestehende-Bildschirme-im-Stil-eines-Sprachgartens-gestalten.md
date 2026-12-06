---
id: SG-42
title: Bestehende Bildschirme im Stil eines Sprachgartens gestalten
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-05T19:47:07Z'
updated_date: '2026-12-06T06:24:10Z'
labels:
  - app
  - ui
milestone: m-1
dependencies:
  - SG-27
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
priority: medium
type: enhancement
ordinal: 28500
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die bisherigen Bildschirme (Startbildschirm mit Sitzungsdauer und Fortschritt aus SG-27, Trainingsbildschirme der Stufen 1–4 aus SG-26, Quellen und Lizenzen aus SG-32) sind funktional, wirken aber nüchtern und generisch. Der Name „Sprachgarten“ verspricht ein Bild: Wortschatz, der wächst und gepflegt wird. Die App soll diesen Charakter vor der Inbetriebnahme bei Person A (SG-28) auch sichtbar tragen, damit das tägliche Lernen einladender wirkt.

Der Task ist reine Gestaltung der bestehenden Bildschirme. Neue Funktionen, neue Bildschirme und Änderungen an Lernlogik oder Datenmodell gehören nicht dazu. Gamification wie Streaks, Punkte oder Ranglisten bleibt ausgeschlossen (doc-2, Nicht-Ziele); die Garten-Metapher darf den vorhandenen Fortschritt bildlich darstellen, aber keine Belohnungsmechanik einführen.

Rahmenbedingungen: Das Repo ist öffentlich, deshalb nur eigene Grafiken oder Fremdmaterial mit Lizenz, die die Weitergabe erlaubt (mit Quellenangabe). Die App hat keine Internet-Berechtigung und muss offline funktionieren, also nichts zur Laufzeit nachladen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Ein Gestaltungskonzept im Garten-Stil (Farbpalette, Typografie, Formen, Bildsprache) ist festgelegt und kurz im Backlog dokumentiert
- [ ] #2 Startbildschirm, alle Trainingsbildschirme der Stufen 1–4 und der Bildschirm Quellen und Lizenzen nutzen das neue Erscheinungsbild einheitlich
- [ ] #3 Die vorhandene Fortschrittsanzeige greift die Garten-Metapher auf, zeigt aber dieselben Zahlen wie bisher und führt keine Gamification ein (keine Streaks, Punkte, Ranglisten)
- [ ] #4 Das App-Icon passt zum neuen Erscheinungsbild
- [ ] #5 Hell- und Dunkelmodus sind gestaltet; Texte und Bedienelemente haben in beiden ausreichenden Kontrast (mindestens WCAG AA)
- [ ] #6 Schriften und Grafiken liegen in der APK; zur Laufzeit wird nichts nachgeladen
- [ ] #7 Fremde Grafiken oder Schriften haben eine Lizenz, die die Weitergabe erlaubt, und sind mit Quelle und Lizenz in Quellen und Lizenzen aufgeführt
- [ ] #8 Verhalten und Fachlogik bleiben unverändert; bestehende Tests laufen ohne Lockerung grün
- [ ] #9 Im Emulator geprüft: jeder umgestaltete Bildschirm in hellem und dunklem Modus, mit Screenshot-Nachweis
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
1. Gestaltungskonzept festlegen (Palette, Typografie, Formen, Bildsprache) und als Dokument im Backlog ablegen
2. Theme umbauen: feste Garten-Palette hell/dunkel statt Dynamic Color, Serifen-Systemschrift für Überschriften, Formen
3. Eigene Vektorgrafiken (Spross, Blüte, Beet) ohne Fremdmaterial
4. Startbildschirm: Fortschritt als Beet mit denselben Zahlen
5. Training und Quellen/Lizenzen auf das neue Erscheinungsbild umstellen
6. App-Icon (adaptiv, mit Monochrom-Ebene) und Fenster-/Splash-Hintergrund
7. Kontraste nach WCAG AA nachrechnen, Build/Tests/Lint, Emulator hell und dunkel
<!-- SECTION:PLAN:END -->
