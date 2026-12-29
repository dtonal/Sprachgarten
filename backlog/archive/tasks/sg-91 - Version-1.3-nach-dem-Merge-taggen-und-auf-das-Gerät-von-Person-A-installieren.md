---
id: SG-91
title: Version 1.3 nach dem Merge taggen und auf das Gerät von Person A installieren
status: Done
assignee:
  - '@claude'
created_date: '2026-12-22T17:36:41Z'
updated_date: '2026-12-22T18:11:49Z'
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
- [x] #1 Release-APK vom gemergten Stand auf main gebaut (assembleRelease mit echtem Lexikon), apksigner verify bestanden
- [x] #2 Tag v1.3 auf den Merge-Commit von SG-90 gesetzt und gepusht
- [x] #3 APK als sprachgarten-1.3.apk im privaten Ordner Sprachgarten-releases neben dem Projekt abgelegt, nicht veröffentlicht
- [x] #4 Auf dem Gerät von Person A per adb install -r ohne Deinstallation installiert; Über die App zeigt Version 1.3 (Build 4) und Wortschatz Version 5, der Lernstand ist erhalten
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
1. Release-APK auf main (fcaa7e8) mit echtem Lexikon bauen, apksigner verify, aapt badging
2. Tag v1.3 auf fcaa7e8 setzen und pushen
3. APK als sprachgarten-1.3.apk in Sprachgarten-releases ablegen
4. Gerät von Person A per adb install -r aktualisieren, Über die App und Lernstand prüfen
5. Notizen, AC, Done als Backlog-Pflege auf main
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-22: Release-APK auf main fcaa7e8 (Merge von SG-90) mit assembleRelease und echtem Lexikon gebaut. apksigner verify gültig, gleicher Zertifikats-Digest wie 1.2. aapt: versionCode 4, versionName 1.3; Lexikon im Asset: lexicon_info 5, Schema 4. Tag v1.3 auf fcaa7e8 gesetzt und gepusht. APK als sprachgarten-1.3.apk im privaten Ordner Sprachgarten-releases neben dem Projekt abgelegt, nicht veröffentlicht.

2026-12-22: Gerät von Person A per USB: vorher versionCode 3 / 1.2, Startbildschirm 20 Wörter im Training, 6 sitzen. adb install -r ohne Deinstallation erfolgreich, firstInstallTime unverändert (06.12.2026), danach versionCode 4 / 1.3. Startbildschirm nachher 20 im Training, 6 sitzen, also Lernstand erhalten. Über die App: App: Version 1.3 (Build 4), Wortschatz: Version 5, wie in CHANGELOG.md. Crash-Log leer. Screenshots nur außerhalb des Repos (captures/, ignoriert).
DoD: assembleDebug, testDebugUnitTest, spotlessCheck, lint entfallen (kein Code geändert, Backlog-Pflege auf main; die Prüfungen liefen für denselben Stand in SG-90 und in der CI von PR #89). UI-Prüfung auf dem Gerät statt im Emulator, siehe oben.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Auslieferung 1.3 abgeschlossen: Release-APK vom Merge-Commit fcaa7e8 gebaut und geprüft, Tag v1.3 gesetzt und gepusht, APK privat in Sprachgarten-releases abgelegt. Auf dem Gerät von Person A per adb install -r über 1.2 installiert, Lernstand erhalten (20 im Training, 6 sitzen), Über die App zeigt Version 1.3 (Build 4) und Wortschatz Version 5. Als Nächstes richtet der Entwickler den KI-Key ein (SG-82).
<!-- SECTION:FINAL_SUMMARY:END -->
