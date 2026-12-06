---
id: SG-42
title: Bestehende Bildschirme im Stil eines Sprachgartens gestalten
status: Done
assignee:
  - '@claude'
created_date: '2026-12-05T19:47:07Z'
updated_date: '2026-12-06T07:10:52Z'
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

### Review SG-42 (Projektmanager, 2026-12-06)

Geprüft: Branch sg-42-garten-gestaltung, Stand ae3a214

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
| K3 Definition of Done | Hinweis |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |

Blockierend:
- keine

Hinweise:
- K2: AC #9 ist abgehakt, aber nur teilweise erfüllt: Stufe 4 (Im Kontext) ist im Emulator weder hell noch dunkel geprüft, Stufe 2 nur dunkel. Die Abweichung ist in den Implementation Notes begründet (Stufe 4 im Emulator nicht erreichbar, nutzt dieselben Bausteine wie Stufe 3; im Diff bestätigt: GapExercise nutzt PromptCard und TypedAnswer wie RecallExercise in TrainingScreen.kt) und laut Notiz mit dem Entwickler abgestimmt. Der Entwickler entscheidet beim Merge, ob das genügt. (Task-Datei, Abschnitt Implementation Notes, Einschränkung AC #9)
- K3: DoD #4 (UI im Emulator geprüft) ist abgehakt, gilt aber aus demselben Grund nur mit der Einschränkung zu Stufe 4 und Stufe 2 hell. (Task-Datei, DoD #4 und Notizen)
- K10: Der Nachweis für Stufe 4 ist auf SG-44 verschoben. SG-44 existiert auf main (Commit 999fa56, Backlog: SG-44 anlegen) und nennt SG-42 in der Beschreibung als Anlass, hat aber kein Akzeptanzkriterium, das den nachgeholten Emulator-Nachweis für SG-42 (Stufe 4 hell/dunkel, Stufe 2 hell) festhält. Empfehlung: dort ergänzen, damit der Nachweis nicht verloren geht. (backlog/tasks/sg-44 auf main, Acceptance Criteria)

Belege zu den übrigen Kriterien:
- K1: Branch sg-42-garten-gestaltung, ein Commit ae3a214 mit Titel SG-42: Bestehende Bildschirme im Stil eines Sprachgartens gestalten.
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL. Lint-Bericht app/build/reports/lint-results-debug.txt: 0 errors, 9 warnings (RedundantLabel in AndroidManifest.xml, Versionshinweise in libs.versions.toml), keine in geänderten Dateien, also keine neuen.
- K5: Keine Änderung in core.model, core.learner, core.srs, core.session. Neue reine Funktion bedPlants (core/ui/garden/BedPlants.kt) mit BedPlantsTest inkl. Rand- und Fehlerfällen (leer, Proportion, Mindestens-eine-Pflanze, negative Werte).
- K6: Keine Imports aus lang.es/lang.sv; UI-Texte weiter aus strings.xml (nur start_progress_heading geändert); keine neuen Abhängigkeiten oder Versionen; keine Berechtigungen; Schriften sind Systemschriften (FontFamily.Serif), Grafiken im Code bzw. als Vektor-Ressourcen, nichts wird nachgeladen. Bezeichner und Kommentare englisch, doc-9 und Task deutsch.
- K7: Fortschritt als Beet zeigt dieselben zwei Zahlen ohne Streaks/Punkte/Ranglisten (StartScreen.kt ProgressCard), passend zu doc-2 Nicht-Ziele. Neues doc-9 dokumentiert Palette, Typografie, Formen, Bildsprache; Kontrast-Stichprobe hell primary #3B6B34 auf surfaceContainer #EFEDE0 nachgerechnet: ca. 5,35:1 wie in doc-9 angegeben.
- K8: Alle Änderungen gehören zur Gestaltung; Entfernen der WebP-Mipmaps und der Template-Farben ist direkt zugehörig und in den Notizen genannt (minSdk 35 laut app/build.gradle.kts, mipmap-anydpi genügt). Keine fremden Commits im Branch (Basis ecef0c0 liegt auf main).
- K9: Status Done, Assignee @claude, Plan, Notes und Final Summary vorhanden, Task-Datei Teil des Commits. Arbeitsverzeichnis sauber.
- K11: Keine privaten Daten oder Secrets im Diff; Commit-Autor mit GitHub-noreply-Adresse; Icon und Bilder laut Kommentaren und doc-9 eigene Entwürfe, keine Fremddaten.
- K12: Noch kein PR. Wegen der Hinweise unter K2 mit Entscheidungsbedarf ist der spätere PR nicht low-risk (zudem ändert er nur zulässige Pfade).

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die Bildschirme tragen jetzt einen Garten-Stil (doc-9): feste Palette hell/dunkel mit WCAG-AA-Kontrasten, Serifen-Überschriften, Blattformen, eigene Bilder (Spross, Blüte, Beet). Der Startbildschirm zeigt den Fortschritt als Beet mit denselben zwei Zahlen, ohne Gamification. Training und Quellen/Lizenzen nutzen dasselbe Erscheinungsbild, das App-Icon ist neu. Keine Änderung an Verhalten oder Fachlogik; neue Funktion bedPlants mit Unit-Tests. Stufe 4 ist im Emulator noch nicht geprüft (Nachweis mit SG-44).
<!-- SECTION:FINAL_SUMMARY:END -->
