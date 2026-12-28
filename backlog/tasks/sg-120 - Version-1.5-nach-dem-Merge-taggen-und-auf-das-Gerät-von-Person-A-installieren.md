---
id: SG-120
title: Version 1.5 nach dem Merge taggen und auf das Gerät von Person A installieren
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-28T18:49:41Z'
updated_date: '2026-12-28T20:21:34Z'
labels:
  - release
milestone: m-2
dependencies:
  - SG-119
priority: high
type: chore
ordinal: 119000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Abschluss der Auslieferung 1.5 nach doc-10 A5 Schritte 8 und 9, erst nach dem Merge von SG-119 möglich. Die Schritte laufen im Hauptordner auf main und ändern keinen Code; der Task wird als Backlog-Pflege auf main abgeschlossen. Die APK wird privat im Ordner Sprachgarten-releases neben dem Projekt abgelegt (außerhalb des Repos, nicht veröffentlicht). Die Installation auf dem Gerät macht der Entwickler; braucht die Übernahme aus AnkiDroid eine Berechtigung, erteilt Person A sie beim ersten Aufruf.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Release-APK vom gemergten Stand auf main gebaut (assembleRelease mit echtem Lexikon) oder code-gleich aus SG-119 übernommen, apksigner verify bestanden
- [ ] #2 Tag v1.5 auf den Merge-Commit von SG-119 gesetzt und gepusht
- [ ] #3 APK als sprachgarten-1.5.apk im privaten Ordner Sprachgarten-releases neben dem Projekt abgelegt, nicht veröffentlicht
- [ ] #4 Auf dem Gerät von Person A per adb install -r ohne Deinstallation installiert; Über die App zeigt Version 1.5 (Build 6) und die erwartete Wortschatz-Version, der Lernstand ist erhalten, der KI-Key ist noch gesetzt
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
1. Release-APK im Hauptordner vom gemergten main bauen (assembleRelease mit echtem Lexikon), apksigner verify und aapt prüfen
2. Tag v1.5 auf den Merge-Commit von SG-119 setzen und pushen
3. APK als sprachgarten-1.5.apk in Sprachgarten-releases ablegen
4. Per adb install -r auf das Gerät von Person A, ohne Deinstallation; Version, Wortschatz, Lernstand und KI-Key auf dem Gerät ablesen
5. AnkiDroid-Version auf dem Gerät festhalten (offener Punkt aus SG-81.1), Task als Backlog-Pflege auf main abschließen
<!-- SECTION:PLAN:END -->
