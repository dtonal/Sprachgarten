---
id: SG-56
title: Version 1.2 nach dem Merge taggen und auf das Gerät von Person A installieren
status: Done
assignee:
  - '@claude'
created_date: '2026-12-17T13:20:23Z'
updated_date: '2026-12-17T18:03:20Z'
labels:
  - release
milestone: m-1
dependencies:
  - SG-55
documentation:
  - >-
    backlog/docs/workflow/doc-10 -
    Sprachgarten-–-Auslieferung-einer-neuen-App-Version.md
priority: medium
type: chore
ordinal: 54000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Abschluss der Auslieferung 1.2 nach doc-10 A5 Schritte 8 und 9, erst nach dem Merge von SG-55 möglich. SG-55 bereitet die Version vor (versionCode 3, versionName 1.2, CHANGELOG, Prüfliste A4, Update-Test im Emulator). Die Schritte hier laufen im Hauptordner auf main und ändern keinen Code; der Task wird als Backlog-Pflege auf main abgeschlossen.

Die APK wird privat im Ordner Sprachgarten-releases neben dem Projekt abgelegt (außerhalb des Repos, nicht veröffentlicht).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Release-APK vom gemergten Stand auf main gebaut (assembleRelease mit echtem Lexikon), apksigner verify bestanden
- [x] #2 Tag v1.2 auf den Merge-Commit von SG-55 gesetzt und gepusht
- [x] #3 APK als sprachgarten-1.2.apk im privaten Ordner Sprachgarten-releases neben dem Projekt abgelegt, nicht veröffentlicht
- [x] #4 Auf dem Gerät von Person A per adb install -r ohne Deinstallation installiert; Über die App zeigt Version 1.2 (Build 3) und Wortschatz Version 3, der Lernstand ist erhalten
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Release-APK auf main (a5ff00f) mit echtem Lexikon bauen, apksigner verify, aapt badging
2. Tag v1.2 auf a5ff00f setzen und pushen
3. APK als sprachgarten-1.2.apk in Sprachgarten-releases ablegen
4. Gerät von Person A per adb install -r aktualisieren, Über die App und Lernstand prüfen
5. Notizen, AC, Done als Backlog-Pflege auf main
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-17: Release-APK auf main a5ff00f (Merge von SG-55) mit assembleRelease und echtem Lexikon gebaut. apksigner verify gültig, gleicher Zertifikats-Digest wie die im Emulator getestete APK aus SG-55. aapt: versionCode 3, versionName 1.2, keine Internet-Berechtigung; lexicon_info Version 3. Tag v1.2 auf a5ff00f gesetzt und gepusht. APK als sprachgarten-1.2.apk im privaten Ordner Sprachgarten-releases neben dem Projekt abgelegt, nicht veröffentlicht.

2026-12-17: Gerät von Person A per USB: vorher versionCode 2 / 1.1, gleiche Signatur wie die neue APK. Startbildschirm vorher 20 Wörter im Training, 6 sitzen. adb install -r ohne Deinstallation erfolgreich, firstInstallTime unverändert (06.12.2026), danach versionCode 3 / 1.2. Startbildschirm nachher 20 im Training, 6 sitzen, also Lernstand erhalten. Über die App: App: Version 1.2 (Build 3), Wortschatz: Version 3, wie in CHANGELOG.md. Screenshots nur außerhalb des Repos.
DoD: assembleDebug, testDebugUnitTest, spotlessCheck, lint entfallen (kein Code geändert, Backlog-Pflege auf main; die Prüfungen liefen für denselben Stand in SG-55 und in der CI von PR #56). UI-Prüfung auf dem Gerät statt im Emulator, siehe oben.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Auslieferung 1.2 abgeschlossen: Release-APK vom Merge-Commit a5ff00f gebaut und geprüft, Tag v1.2 gesetzt und gepusht, APK privat in Sprachgarten-releases abgelegt. Auf dem Gerät von Person A per adb install -r über 1.1 installiert, Lernstand erhalten (20 im Training, 6 sitzen), Über die App zeigt Version 1.2 (Build 3) und Wortschatz Version 3.
<!-- SECTION:FINAL_SUMMARY:END -->
