---
id: SG-150
title: >-
  UI-Zustände mit Screenshot-Tests auf der JVM prüfen, Emulator nur für echte
  Geräteabläufe
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-29T10:44:40Z'
updated_date: '2026-12-29T12:06:04Z'
labels: []
milestone: m-5
dependencies:
  - SG-146
priority: medium
type: enhancement
ordinal: 153000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Heute gilt jede UI-Änderung erst als fertig, wenn sie im Emulator gelaufen ist. Dafür reserviert die Sitzung einen der beiden Plätze im Pool, installiert die APK, steuert die App per adb und legt Screenshots von Hand an. Das ist der langsamste Schritt eines UI-Tasks. Parallele Sitzungen warten dabei aufeinander, und die Prüfung lässt sich nicht wiederholen. Layout, Zustände und Texte einzelner Screens lassen sich auch mit Compose-Screenshot-Tests auf der JVM prüfen (Robolectric ist schon eingebunden). Die Bilder kann der Agent direkt lesen, und unbeabsichtigte Änderungen fallen in den Unit-Tests auf. Der Emulator bleibt für das, was nur auf einem Gerät prüfbar ist.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Compose-Screens lassen sich in den JVM-Unit-Tests als Screenshot rendern und gegen eine Referenz vergleichen; eine Abweichung lässt `testDebugUnitTest` fehlschlagen
- [x] #2 Referenzbilder werden mit einem dokumentierten Befehl erzeugt oder aktualisiert
- [x] #3 Mindestens zwei bestehende Screens mit mehreren Zuständen (z. B. leer, gefüllt, Fehler) sind beispielhaft abgedeckt, einschließlich hellem und dunklem Erscheinungsbild
- [ ] #4 Die Tests laufen stabil in der CI unter Linux und lokal unter Windows mit identischem Ergebnis
- [x] #5 Die erzeugten Bilder enthalten keine privaten Daten und nur Inhalte aus dem Testlexikon
- [x] #6 Die Definition of Done in `backlog/config.yml` und CLAUDE.md legen fest, wann Screenshot-Tests als Nachweis reichen und wann der Emulator weiter nötig ist (mindestens: Abläufe über mehrere Screens, Audio, Kamera, Hintergrundarbeit, Anbindung an andere Apps)
- [x] #7 Die Laufzeit von `testDebugUnitTest` steigt um höchstens einen in den Notizen begründeten Betrag
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [ ] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Roborazzi (Gradle-Plugin + roborazzi, roborazzi-compose, roborazzi-junit-rule, compose-ui-test-junit4 für JVM) über libs.versions.toml einbinden, Robolectric mit GraphicsMode NATIVE.
2. Gemeinsame Test-Hilfe: festes Gerät (qualifiers), Theme hell/dunkel, feste Locale de, Referenzbilder unter app/src/test/screenshots/.
3. roborazzi.test.verify=true als Standard, damit testDebugUnitTest bei Abweichung fehlschlägt; Aufnahme per ./gradlew recordRoborazziDebug.
4. Beispiele: AiSettingsScreen (kein Key, Key gesetzt + Test ok, Key abgelehnt) und LexiconWishesScreen (leer, gefüllt, Fehler), je hell und dunkel; Inhalte nur aus Testlexikon bzw. fiktiv.
5. Toleranz für Linux/Windows bestimmen: lokal aufnehmen, in der CI verifizieren.
6. Laufzeit testDebugUnitTest vorher/nachher messen.
7. DoD in backlog/config.yml und CLAUDE.md: wann Screenshot-Tests reichen, wann Emulator nötig ist.
8. Build, Tests, spotlessCheck, lint; Review projektmanager; PR ohne low-risk (Sperrliste: CLAUDE.md, backlog/config.yml).
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung (SG-150):
- Werkzeug: Roborazzi 1.84.0 (Gradle-Plugin, roborazzi, roborazzi-compose, roborazzi-junit-rule) auf dem vorhandenen Robolectric 4.18.1 mit `@GraphicsMode(NATIVE)`, dazu compose-ui-test-junit4 für die JVM-Tests. Paparazzi schied aus: nicht voll mit Gradle 9 verträglich und zweite Render-Umgebung neben Robolectric.
- Hilfe `core.ui.Screenshots`: festes Gerät `de-w411dp-h891dp-port-xhdpi`, `Appearance` LIGHT/DARK, `captureScreen(screen, state, appearance)` rendert in `SprachgartenTheme` und vergleicht mit `app/src/test/screenshots/<screen>/<state>_<light|dark>.png`.
- `roborazzi.test.verify=true` in `gradle.properties`: `testDebugUnitTest` vergleicht und schlägt bei Abweichung fehl. Geprüft durch absichtliche Änderung (3× → 4× gefunden): 2 Tests rot; `recordRoborazziDebug` nimmt trotz des Verify-Standards auf und überschreibt die Referenz.
- Vergleich mit Roborazzi-Voreinstellung (keine Pixeländerung, kleine Farbabstände erlaubt). Ein erster Versuch mit `changeThreshold = 0.01` ließ die geänderte Ziffer durch und wurde verworfen.
- Beispiele: AI-Einstellungen (kein Key, Key funktioniert, Key abgelehnt + Limit erreicht) und Lexikon-Wünsche (leer, gefüllt, Laden fehlgeschlagen), je hell und dunkel, 12 Bilder, zusammen rund 900 KB.
- Inhalte: Wörter aus dem Testlexikon (el coche, el agua), Datum 12 Uhr UTC, keine privaten Daten, keine Keys.
- Doku: Abschnitt in CLAUDE.md (Befehl, Abgrenzung Screenshot-Test/Emulator), DoD in `backlog/config.yml`, Beispiel in doc-5 (B-Befund) angepasst, `app/src/test/screenshots/README.md`.
- Laufzeit `testDebugUnitTest --rerun` (Daemon warm, lokal Windows): vorher 57 s, nachher 66 s, also +9 s (+16 %). Die 12 Tests brauchen zusammen 8,6 s, davon 7,1 s die erste Klasse für das einmalige Laden der nativen Grafik und der Compose-Umgebung; jeder weitere Screen kostet etwa 0,25 s je Bild. Begründung: einmaliger Grundbetrag, danach billig; ersetzt für Einzel-Screens die Emulator-Prüfung (Minuten).
- Abhängigkeit SG-146 (Build-Cache) ist noch In Progress; für diese Umsetzung nicht nötig. Beide ändern `gradle.properties` an verschiedenen Stellen, beim späteren Merge ggf. rebasen.
- Sperrliste: CLAUDE.md, `backlog/config.yml`, doc-5 → kein `low-risk`, der Entwickler merged.
- DoD 4 (Emulator) entfällt: Die App-UI ändert sich nicht, nur Tests und Doku.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Compose-Screens werden jetzt in testDebugUnitTest mit Robolectric (native Grafik) und Roborazzi gerendert und mit Referenzbildern unter app/src/test/screenshots/ verglichen; eine Abweichung lässt den Lauf fehlschlagen, ./gradlew recordRoborazziDebug nimmt neu auf. Beispielhaft abgedeckt: AI-Einstellungen und Lexikon-Wünsche mit je drei Zuständen in hell und dunkel (12 Bilder, Inhalte aus dem Testlexikon). CLAUDE.md, DoD in backlog/config.yml und doc-5 grenzen ab, wann Screenshot-Tests als Nachweis reichen und wann der Emulator nötig bleibt. Laufzeit von testDebugUnitTest +9 s (57 s -> 66 s), überwiegend einmaliger Start der nativen Grafik.
<!-- SECTION:FINAL_SUMMARY:END -->
