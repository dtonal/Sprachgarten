---
id: SG-5
title: Android-Projekt-Grundgerüst anlegen
status: Done
assignee: []
created_date: '2026-12-01T18:42:53Z'
updated_date: '2026-12-02T06:47:47Z'
labels:
  - setup
milestone: m-0
dependencies:
  - SG-2
priority: high
type: task
ordinal: 1000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Leeres Android-Projekt gemäß Architekturentscheidungen erzeugen (Gradle, Kotlin, Compose), .gitignore für Android ergänzen, App baut und startet im Emulator.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Projekt baut mit ./gradlew assembleDebug
- [x] #2 App startet im Emulator mit einem leeren Startbildschirm
- [x] #3 Android-.gitignore ist vorhanden
- [x] #4 Hilt ist eingerichtet (Application mit @HiltAndroidApp, MainActivity mit @AndroidEntryPoint) und der Build ist grün
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. .gitignore ergänzen: .idea/ komplett ignorieren (Person A, 2026-12-02), .kotlin/ ignorieren; gradle/gradle-daemon-jvm.properties wird committet (einheitliche Daemon-JVM).
2. Hilt einrichten (Person A: direkt in SG-5): Hilt 2.60.1 + KSP 2.3.14 im Version Catalog, Plugins in Root- und App-Build, SprachgartenApplication mit @HiltAndroidApp im Manifest, MainActivity mit @AndroidEntryPoint.
3. Startbildschirm: Template-Greeting durch leeren StartScreen ersetzen (Person A implementiert den Composable selbst, TODO(human)).
4. assembleDebug ausführen, App auf Emulator Pixel_8_API_35 installieren und starten, Screenshot als Nachweis.
5. Erster Commit nach Rücksprache.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-02: Bestandsaufnahme: assembleDebug grün (Template aus Android Studio, AGP 9.3.3 mit eingebautem Kotlin, minSdk 35, targetSdk 37). Offen: .gitignore-Lücken (.idea/, .kotlin/), Template-Greeting statt leerem Startbildschirm, Emulator-Nachweis. Person A hat entschieden: .idea/ komplett ignorieren, Hilt direkt in SG-5 (AC #4 ergänzt).

2026-12-02: .gitignore ergänzt (.idea/ komplett, .kotlin). Hilt 2.60.1 + KSP 2.3.14 eingerichtet; SprachgartenApplication (@HiltAndroidApp) im Manifest, MainActivity mit @AndroidEntryPoint. assembleDebug grün, Hilt_SprachgartenApplication und Hilt_MainActivity werden generiert. Template-Greeting entfernt, StartScreen-Composable als TODO(human) für Person A angelegt.

2026-12-02: StartScreen auf Wunsch von Person A von Claude umgesetzt (Scaffold, innerPadding, App-Name mittig via stringResource). Nachweis: assembleDebug grün; APK auf Emulator Pixel_8_API_35 installiert, `am start` Status ok (Cold Start), Crash-Log leer, Screenshot zeigt „Sprachgarten“ zentriert unter korrekter Statusleiste. `git add -n` bestätigt: .idea/, .kotlin und build/ werden nicht aufgenommen, gradle-daemon-jvm.properties schon.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Android-Grundgerüst steht und entspricht den Architekturentscheidungen aus doc-3.

Änderungen:
- Projekt aus dem Android-Studio-Template: AGP 9.3.3 (eingebautes Kotlin), Compose/Material 3, minSdk 35, targetSdk 37.
- Hilt 2.60.1 mit KSP 2.3.14: SprachgartenApplication (@HiltAndroidApp) im Manifest, MainActivity mit @AndroidEntryPoint.
- Template-Greeting durch einen leeren StartScreen ersetzt (Scaffold, App-Name zentriert, innerPadding für Edge-to-Edge).
- .gitignore: .idea/ komplett und .kotlin ignoriert; gradle-daemon-jvm.properties wird mitversioniert (einheitliche Daemon-JVM 25).

Verifikation: ./gradlew assembleDebug grün; App auf Emulator Pixel_8_API_35 installiert und gestartet, kein Crash, Screenshot bestätigt den Startbildschirm.

Folgepunkte: Package-Struktur (core / lang.api / lang.es / lang.sv / di) wird mit den ersten Features angelegt, die automatische Prüfung der Package-Grenzen gehört zu SG-7. hilt-lifecycle-viewmodel-compose kommt mit dem ersten ViewModel dazu. Der erste Commit steht noch aus.
<!-- SECTION:FINAL_SUMMARY:END -->
