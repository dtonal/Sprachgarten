---
id: SG-159
title: Version 1.6 nach dem Merge taggen und auf das Gerät von Person A installieren
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-29T17:13:41Z'
updated_date: '2026-12-29T18:43:03Z'
labels:
  - release
milestone: m-4
dependencies:
  - SG-158
priority: high
type: chore
ordinal: 164000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Abschluss der Auslieferung 1.6 nach doc-10 A5 Schritte 8 und 9, erst nach dem Merge von SG-158 möglich. Die Schritte laufen im Hauptordner auf main und ändern keinen Code; der Task wird als Backlog-Pflege auf main abgeschlossen. Die APK wird privat im Ordner Sprachgarten-releases neben dem Projekt abgelegt (außerhalb des Repos, nicht veröffentlicht); dort liegt auch sprachgarten-1.5.apk für den Update-Test in SG-158. Die Installation auf dem Gerät macht der Entwickler. Danach kann SG-157 („Erst hören“ mit echter Stimme auf dem Handy) geprüft werden.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Release-APK vom gemergten Stand auf main gebaut (assembleRelease mit echtem Lexikon 8) oder code-gleich aus SG-158 übernommen, apksigner verify bestanden
- [ ] #2 Tag v1.6 auf den Merge-Commit von SG-158 gesetzt und gepusht
- [ ] #3 APK als sprachgarten-1.6.apk im privaten Ordner Sprachgarten-releases neben dem Projekt abgelegt, nicht veröffentlicht
- [ ] #4 Auf dem Gerät von Person A per adb install -r ohne Deinstallation installiert; Über die App zeigt Version 1.6 (Build 7) und Wortschatz-Version 8, der Lernstand ist erhalten, der KI-Key ist noch gesetzt, die Verbindung zu AnkiDroid besteht weiter
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind nachgewiesen: Zustände einzelner Screens per Screenshot-Test (Referenzbilder angesehen); Abläufe über mehrere Screens, Audio, Kamera, Hintergrundarbeit und Anbindung an andere Apps im Emulator (Screenshot als Nachweis, nicht im Repo; Abgrenzung in CLAUDE.md)
- [ ] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [ ] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->
