---
id: SG-101
title: Version 1.4 nach dem Merge taggen und auf das Gerät von Person A installieren
status: To Do
assignee: []
created_date: '2026-12-23T12:32:53Z'
labels:
  - release
milestone: m-2
dependencies:
  - SG-100
priority: high
type: chore
ordinal: 95000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Abschluss der Auslieferung 1.4 nach doc-10 A5 Schritte 8 und 9, erst nach dem Merge von SG-100 möglich. Die Schritte laufen im Hauptordner auf main und ändern keinen Code; der Task wird als Backlog-Pflege auf main abgeschlossen. Die APK wird privat im Ordner Sprachgarten-releases neben dem Projekt abgelegt (außerhalb des Repos, nicht veröffentlicht).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Release-APK vom gemergten Stand auf main gebaut (assembleRelease mit echtem Lexikon), apksigner verify bestanden
- [ ] #2 Tag v1.4 auf den Merge-Commit von SG-100 gesetzt und gepusht
- [ ] #3 APK als sprachgarten-1.4.apk im privaten Ordner Sprachgarten-releases neben dem Projekt abgelegt, nicht veröffentlicht
- [ ] #4 Auf dem Gerät von Person A per adb install -r ohne Deinstallation installiert; Über die App zeigt Version 1.4 (Build 5) und die erwartete Wortschatz-Version, der Lernstand ist erhalten, der KI-Key ist noch gesetzt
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
