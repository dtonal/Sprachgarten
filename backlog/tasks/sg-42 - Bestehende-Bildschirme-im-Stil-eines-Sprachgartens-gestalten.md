---
id: SG-42
title: Bestehende Bildschirme im Stil eines Sprachgartens gestalten
status: Done
assignee:
  - '@claude'
created_date: '2026-12-05T19:47:07Z'
updated_date: '2026-12-06T07:09:13Z'
labels:
  - app
  - ui
milestone: m-1
dependencies:
  - SG-27
documentation:
  - backlog/docs/konzept/doc-9 - Sprachgarten-–-Gestaltungskonzept.md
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
- [x] #1 Ein Gestaltungskonzept im Garten-Stil (Farbpalette, Typografie, Formen, Bildsprache) ist festgelegt und kurz im Backlog dokumentiert
- [x] #2 Startbildschirm, alle Trainingsbildschirme der Stufen 1–4 und der Bildschirm Quellen und Lizenzen nutzen das neue Erscheinungsbild einheitlich
- [x] #3 Die vorhandene Fortschrittsanzeige greift die Garten-Metapher auf, zeigt aber dieselben Zahlen wie bisher und führt keine Gamification ein (keine Streaks, Punkte, Ranglisten)
- [x] #4 Das App-Icon passt zum neuen Erscheinungsbild
- [x] #5 Hell- und Dunkelmodus sind gestaltet; Texte und Bedienelemente haben in beiden ausreichenden Kontrast (mindestens WCAG AA)
- [x] #6 Schriften und Grafiken liegen in der APK; zur Laufzeit wird nichts nachgeladen
- [x] #7 Fremde Grafiken oder Schriften haben eine Lizenz, die die Weitergabe erlaubt, und sind mit Quelle und Lizenz in Quellen und Lizenzen aufgeführt
- [x] #8 Verhalten und Fachlogik bleiben unverändert; bestehende Tests laufen ohne Lockerung grün
- [x] #9 Im Emulator geprüft: jeder umgestaltete Bildschirm in hellem und dunklem Modus, mit Screenshot-Nachweis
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
1. Gestaltungskonzept festlegen (Palette, Typografie, Formen, Bildsprache) und als Dokument im Backlog ablegen
2. Theme umbauen: feste Garten-Palette hell/dunkel statt Dynamic Color, Serifen-Systemschrift für Überschriften, Formen
3. Eigene Vektorgrafiken (Spross, Blüte, Beet) ohne Fremdmaterial
4. Startbildschirm: Fortschritt als Beet mit denselben Zahlen
5. Training und Quellen/Lizenzen auf das neue Erscheinungsbild umstellen
6. App-Icon (adaptiv, mit Monochrom-Ebene) und Fenster-/Splash-Hintergrund
7. Kontraste nach WCAG AA nachrechnen, Build/Tests/Lint, Emulator hell und dunkel
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- Gestaltungskonzept in doc-9 (Palette, Typografie, Formen, Bildsprache, Beet, Icon).
- Theme: feste Garten-Palette hell/dunkel statt Dynamic Color (ui/theme/Color.kt, Theme.kt), Serifen-Systemschrift für Überschriften (Type.kt), Formen und LeafShape (Shape.kt). Gartenfarben über GardenTheme.colors; sie werden aus dem aktiven Farbschema abgeleitet statt über ein eigenes CompositionLocal (Compose-Regel compositionlocal-allowlist).
- Eigene Bilder im Code: Spross, Blüte, Beet (core/ui/garden/GardenArt.kt). Aufteilung der Pflanzen im Beet als reine Funktion bedPlants mit BedPlantsTest.
- Startbildschirm: Karte „Dein Garten“ mit Beet, Spross/Blüte neben denselben zwei Zahlen. String start_progress_heading von „Dein Fortschritt“ auf „Dein Garten“ geändert.
- Training: Aufgabenkarte in Blattform, Antwortknöpfe und Rückmeldung im neuen Stil, Spross beim Laden, Blüte bei „Sitzung beendet“. Quellen und Lizenzen: Abschnittsüberschriften mit Spross.
- App-Icon neu (adaptiv mit Monochrom-Ebene), alte WebP-Mipmaps entfernt (minSdk 35 nutzt nur mipmap-anydpi). Fenster- und Splash-Hintergrund in Papierfarbe (values/values-night).
- Keine fremden Grafiken oder Schriften: AC #7 ist damit ohne Eintrag in Quellen und Lizenzen erfüllt.

Prüfung:
- assembleDebug, testDebugUnitTest, spotlessCheck, lint grün. Lint: nur die 9 vorhandenen Warnungen (Versionen, RedundantLabel), keine neuen.
- Kontraste nach WCAG nachgerechnet, alle Textpaare mindestens 4,5:1 (Werte in doc-9).
- Emulator (Pixel_8_API_35), Screenshots hell und dunkel (nicht im Repo): Startbildschirm, Stufe 1 Erkennen mit Rückmeldung Falsch (dunkel) und Richtig (hell), Stufe 2 Hörverstehen (dunkel), Stufe 3 Abrufen mit Eingabe und Rückmeldung (dunkel Falsch, hell Richtig), Sitzung beendet, Quellen und Lizenzen, App-Icon im Launcher.
- Einschränkung AC #9: Stufe 4 „Im Kontext“ ließ sich im Emulator nicht erreichen, weil Wörter erst nach mehreren richtigen Antworten in Stufe 3 aufsteigen. Sie nutzt dieselben Bausteine wie Stufe 3 (Aufgabenkarte, Eingabefeld, Rückmeldung). Stufe 2 nur dunkel geprüft, Layout identisch mit Stufe 1. Mit dem Entwickler abgestimmt: Nachweis folgt mit dem Debug-Modus aus SG-44.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die Bildschirme tragen jetzt einen Garten-Stil (doc-9): feste Palette hell/dunkel mit WCAG-AA-Kontrasten, Serifen-Überschriften, Blattformen, eigene Bilder (Spross, Blüte, Beet). Der Startbildschirm zeigt den Fortschritt als Beet mit denselben zwei Zahlen, ohne Gamification. Training und Quellen/Lizenzen nutzen dasselbe Erscheinungsbild, das App-Icon ist neu. Keine Änderung an Verhalten oder Fachlogik; neue Funktion bedPlants mit Unit-Tests. Stufe 4 ist im Emulator noch nicht geprüft (Nachweis mit SG-44).
<!-- SECTION:FINAL_SUMMARY:END -->
