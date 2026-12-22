---
id: SG-91
title: Version 1.3 nach dem Merge taggen und auf das Gerät von Person A installieren
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-22T17:36:41Z'
updated_date: '2026-12-22T18:05:06Z'
labels:
  - release
milestone: m-2
dependencies:
  - SG-90
priority: high
type: chore
ordinal: 80000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Abschluss der Auslieferung 1.3 nach doc-10 A5 Schritte 8 und 9, erst nach dem Merge von SG-90 möglich. Die Schritte laufen im Hauptordner auf main und ändern keinen Code; der Task wird als Backlog-Pflege auf main abgeschlossen. Die APK wird privat im Ordner Sprachgarten-releases neben dem Projekt abgelegt (außerhalb des Repos, nicht veröffentlicht). Danach folgt die Einrichtung des KI-Keys auf dem Gerät (SG-82).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Release-APK vom gemergten Stand auf main gebaut (assembleRelease mit echtem Lexikon), apksigner verify bestanden
- [ ] #2 Tag v1.3 auf den Merge-Commit von SG-90 gesetzt und gepusht
- [ ] #3 APK als sprachgarten-1.3.apk im privaten Ordner Sprachgarten-releases neben dem Projekt abgelegt, nicht veröffentlicht
- [ ] #4 Auf dem Gerät von Person A per adb install -r ohne Deinstallation installiert; Über die App zeigt Version 1.3 (Build 4) und Wortschatz Version 5, der Lernstand ist erhalten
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
1. Release-APK auf main (fcaa7e8) mit echtem Lexikon bauen, apksigner verify, aapt badging
2. Tag v1.3 auf fcaa7e8 setzen und pushen
3. APK als sprachgarten-1.3.apk in Sprachgarten-releases ablegen
4. Gerät von Person A per adb install -r aktualisieren, Über die App und Lernstand prüfen
5. Notizen, AC, Done als Backlog-Pflege auf main
<!-- SECTION:PLAN:END -->
