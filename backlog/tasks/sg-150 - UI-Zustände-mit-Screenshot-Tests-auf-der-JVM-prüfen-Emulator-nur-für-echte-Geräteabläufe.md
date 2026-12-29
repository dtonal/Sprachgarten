---
id: SG-150
title: >-
  UI-Zustände mit Screenshot-Tests auf der JVM prüfen, Emulator nur für echte
  Geräteabläufe
status: To Do
assignee: []
created_date: '2026-12-29T10:44:40Z'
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
- [ ] #1 Compose-Screens lassen sich in den JVM-Unit-Tests als Screenshot rendern und gegen eine Referenz vergleichen; eine Abweichung lässt `testDebugUnitTest` fehlschlagen
- [ ] #2 Referenzbilder werden mit einem dokumentierten Befehl erzeugt oder aktualisiert
- [ ] #3 Mindestens zwei bestehende Screens mit mehreren Zuständen (z. B. leer, gefüllt, Fehler) sind beispielhaft abgedeckt, einschließlich hellem und dunklem Erscheinungsbild
- [ ] #4 Die Tests laufen stabil in der CI unter Linux und lokal unter Windows mit identischem Ergebnis
- [ ] #5 Die erzeugten Bilder enthalten keine privaten Daten und nur Inhalte aus dem Testlexikon
- [ ] #6 Die Definition of Done in `backlog/config.yml` und CLAUDE.md legen fest, wann Screenshot-Tests als Nachweis reichen und wann der Emulator weiter nötig ist (mindestens: Abläufe über mehrere Screens, Audio, Kamera, Hintergrundarbeit, Anbindung an andere Apps)
- [ ] #7 Die Laufzeit von `testDebugUnitTest` steigt um höchstens einen in den Notizen begründeten Betrag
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
