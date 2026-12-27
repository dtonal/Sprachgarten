---
id: SG-101
title: Version 1.4 nach dem Merge taggen und auf das Gerät von Person A installieren
status: Done
assignee:
  - '@claude'
created_date: '2026-12-23T12:32:53Z'
updated_date: '2026-12-27T16:49:39Z'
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
- [x] #1 Release-APK vom gemergten Stand auf main gebaut (assembleRelease mit echtem Lexikon), apksigner verify bestanden
- [x] #2 Tag v1.4 auf den Merge-Commit von SG-100 gesetzt und gepusht
- [x] #3 APK als sprachgarten-1.4.apk im privaten Ordner Sprachgarten-releases neben dem Projekt abgelegt, nicht veröffentlicht
- [x] #4 Auf dem Gerät von Person A per adb install -r ohne Deinstallation installiert; Über die App zeigt Version 1.4 (Build 5) und die erwartete Wortschatz-Version, der Lernstand ist erhalten, der KI-Key ist noch gesetzt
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

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-27 – Abschluss nach doc-10 A5 Schritte 8 und 9:

- Release-APK: nicht neu gebaut, sondern die APK aus dem Worktree von SG-100 übernommen (gebaut am 23.12. vom Branch-Stand 1b55c4d). Code identisch mit dem gemergten main (941a3f4, PR #103): dazwischen nur die Task-Dateien von SG-102 und SG-103, die nicht in die APK gehen. So ist die abgelegte Datei genau die installierte; ein Neubau hätte eine zweite Datei gleichen Inhalts ergeben.
- apksigner verify bestanden, Zertifikats-Digest (SHA-256) gleich wie bei sprachgarten-1.3.apk. aapt dump badging: versionCode 5, versionName 1.4. Asset assets/lexicon/lexicon.db mit 733184 Bytes, also Lexikon Version 6 wie in SG-100 (D2).
- Tag v1.4 auf 941a3f4 gesetzt und gepusht (einfaches Tag wie v1.3).
- APK als sprachgarten-1.4.apk in der privaten Ablage Sprachgarten-releases neben dem Projekt abgelegt, nicht veröffentlicht.
- Gerät von Person A: Installation per adb install -r ohne Deinstallation durch den Entwickler mit dieser APK. Vom Entwickler bestätigt: Über die App zeigt Version 1.4 (Build 5) und Wortschatz Version 6, Lernstand erhalten, KI-Key noch gesetzt. Das Gerät war bei diesem Abschluss nicht angeschlossen, die Angaben sind deshalb nicht per adb gegengeprüft.
- DoD 1 bis 4 entfallen: keine Code- oder UI-Änderung, nur Tag, Ablage und Installation. Build, Tests, spotlessCheck und lint liefen für denselben Code in SG-100 und in der CI von PR #103 grün. DoD 6: nur die Task-Datei geändert, ohne private Angaben.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Auslieferung 1.4 abgeschlossen: Release-APK (Version 1.4, Build 5, Lexikon Version 6) aus SG-100 übernommen, code-gleich mit dem gemergten main, Signatur geprüft; Tag v1.4 auf den Merge-Commit von SG-100 gesetzt und gepusht; APK als sprachgarten-1.4.apk privat abgelegt; Installation auf dem Gerät von Person A ohne Deinstallation, vom Entwickler bestätigt (Version, Wortschatz, Lernstand, KI-Key).
<!-- SECTION:FINAL_SUMMARY:END -->
