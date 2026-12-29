---
id: SG-120
title: Version 1.5 nach dem Merge taggen und auf das Gerät von Person A installieren
status: Done
assignee:
  - '@claude'
created_date: '2026-12-28T18:49:41Z'
updated_date: '2026-12-29T05:37:19Z'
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
- [x] #1 Release-APK vom gemergten Stand auf main gebaut (assembleRelease mit echtem Lexikon) oder code-gleich aus SG-119 übernommen, apksigner verify bestanden
- [x] #2 Tag v1.5 auf den Merge-Commit von SG-119 gesetzt und gepusht
- [x] #3 APK als sprachgarten-1.5.apk im privaten Ordner Sprachgarten-releases neben dem Projekt abgelegt, nicht veröffentlicht
- [x] #4 Auf dem Gerät von Person A per adb install -r ohne Deinstallation installiert; Über die App zeigt Version 1.5 (Build 6) und die erwartete Wortschatz-Version, der Lernstand ist erhalten, der KI-Key ist noch gesetzt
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
1. Release-APK im Hauptordner vom gemergten main bauen (assembleRelease mit echtem Lexikon), apksigner verify und aapt prüfen
2. Tag v1.5 auf den Merge-Commit von SG-119 setzen und pushen
3. APK als sprachgarten-1.5.apk in Sprachgarten-releases ablegen
4. Per adb install -r auf das Gerät von Person A, ohne Deinstallation; Version, Wortschatz, Lernstand und KI-Key auf dem Gerät ablesen
5. AnkiDroid-Version auf dem Gerät festhalten (offener Punkt aus SG-81.1), Task als Backlog-Pflege auf main abschließen
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-28 – Abschluss nach doc-10 A5 Schritte 8 und 9:

- Release-APK im Hauptordner vom gemergten main gebaut (assembleRelease mit echtem Lexikon), Stand a18f1cf (PR #131); danach nur die Task-Datei von SG-120, die nicht in die APK geht. Neu gebaut statt aus SG-119 übernommen, weil SG-119 nach dem Emulator-Test noch zwei Sätze im CHANGELOG geändert hat, der als Asset in die APK geht.
- apksigner verify gültig (v2), Zertifikats-Digest (SHA-256) gleich wie bei sprachgarten-1.4.apk. aapt dump badging: versionCode 6, versionName 1.5. aapt dump permissions wie in doc-10 A5 Schritt 6 (sieben uses-permission, darunter die für AnkiDroid). Asset assets/lexicon/lexicon.db mit 733184 Bytes, also Lexikon Version 6; assets/CHANGELOG.md mit den Korrekturen aus dem Review.
- Tag v1.5 auf a18f1cf gesetzt und gepusht (einfaches Tag wie v1.4).
- APK als sprachgarten-1.5.apk in der privaten Ablage Sprachgarten-releases neben dem Projekt abgelegt, nicht veröffentlicht; gleiche Prüfsumme wie die gebaute Datei.
- Gerät von Person A (per USB, Auftrag des Entwicklers): vorher 1.4 (Build 5). adb install -r ohne Deinstallation erfolgreich: versionCode 6, versionName 1.5, firstInstallTime unverändert (06.12.2026), also Update mit erhaltenen Daten. Kalter Start ohne Absturz, Hinweis „Neu in Version 1.5“ erscheint; er bleibt für Person A stehen, nichts auf dem Gerät angetippt.
- AnkiDroid auf dem Gerät: Version 2.25.3 (per adb gelesen), also 2.24.0 oder neuer; damit ist der offene Punkt aus SG-81.1 AC #5 erfüllt.
- Offen bis zur Bestätigung durch den Entwickler (AC #4): Über die App zeigt Version 1.5 (Build 6) und Wortschatz Version 6, Lernstand erhalten, KI-Key gesetzt.
- DoD 1 bis 4 entfallen: keine Code- oder UI-Änderung, nur Bau, Tag, Ablage und Installation; Build, Tests, spotlessCheck und lint liefen für denselben Code in SG-119 und in der CI von PR #131 grün. DoD 6: nur Task-Dateien geändert, ohne private Angaben.

2026-12-29 – Der Entwickler hat den Abschluss bestätigt: Über die App zeigt auf dem Gerät von Person A Version 1.5 (Build 6) und Wortschatz Version 6, Lernstand erhalten, KI-Key gesetzt (AC #4). DoD 1 bis 4 entfallen wie oben begründet.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Auslieferung 1.5 abgeschlossen (doc-10 A5 Schritte 8 und 9): Release-APK vom gemergten Stand a18f1cf gebaut und geprüft (apksigner gültig, gleiches Zertifikat wie 1.4, versionCode 6, Lexikon Version 6), Tag v1.5 gesetzt und gepusht, APK als sprachgarten-1.5.apk privat in Sprachgarten-releases abgelegt. Per adb install -r ohne Deinstallation auf das Gerät von Person A gebracht; Version, Wortschatz, Lernstand und KI-Key vom Entwickler bestätigt. AnkiDroid 2.25.3 auf dem Gerät, damit SG-81.1 AC #5 erfüllt. Keine Code-Änderung.
<!-- SECTION:FINAL_SUMMARY:END -->
