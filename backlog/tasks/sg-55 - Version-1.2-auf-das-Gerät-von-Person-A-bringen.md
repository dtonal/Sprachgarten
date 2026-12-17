---
id: SG-55
title: Version 1.2 auf das Gerät von Person A bringen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-17T12:50:44Z'
updated_date: '2026-12-17T13:06:55Z'
labels:
  - release
milestone: m-1
dependencies: []
documentation:
  - >-
    backlog/docs/workflow/doc-10 -
    Sprachgarten-–-Auslieferung-einer-neuen-App-Version.md
  - CHANGELOG.md
priority: medium
type: chore
ordinal: 53000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Auf dem Gerät von Person A läuft noch Version 1.1 (Build 2, Merge von SG-28, Commit 9abb2e8). Seitdem sind auf `main` mehrere spürbare Änderungen gemergt, die nur mit einer neuen APK bei Person A ankommen. `CHANGELOG.md` listet sie unter „Noch nicht ausgeliefert“, darunter SG-46, SG-47 (Wortschatz Version 3), SG-49, SG-50, SG-51, SG-52 und SG-38.

Dies ist die erste Auslieferung nach dem Ablauf aus doc-10 (SG-52). Es gibt noch kein Tag `v1.1`, deshalb ist der Ausgangspunkt der Prüfliste der Commit 9abb2e8 (doc-10 A4). Die Auslieferung muss Lernstand und Daten auf dem Gerät erhalten: Das Update wird ohne Deinstallation über die vorhandene App installiert und ist mit demselben Release-Schlüssel signiert (doc-10 D5).

Den PR merged der Entwickler, weil er `app/build.gradle.kts` ändert und deshalb nie `low-risk` ist (doc-10 A1).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Prüfliste doc-10 A4 (D1 bis D5) ist auf alle Änderungen seit 9abb2e8 angewendet, das Ergebnis jedes Punkts steht in den Task-Notizen
- [x] #2 Wird ein neues Lexikon ausgeliefert, ist es mit höherer Version gebaut, die Prüfung der Eintrags-IDs ist bestanden und die Sicherung aktualisiert; sonst ist in den Notizen festgehalten, welche Lexikon-Version die APK enthält
- [x] #3 versionCode ist 3 und versionName 1.2 in app/build.gradle.kts
- [x] #4 CHANGELOG.md hat den Abschnitt „1.2 (Build 3) – <Datum>“ mit den bisher nicht ausgelieferten Einträgen und darüber einen leeren Abschnitt „Noch nicht ausgeliefert“
- [x] #5 Im Emulator ist die Release-APK als Update über Version 1.1 installiert: Lernstand bleibt erhalten, „Über die App“ zeigt 1.2 und die erwartete Lexikon-Version, eine Sitzung läuft durch
- [x] #6 Signatur mit apksigner verify geprüft und keine Internet-Berechtigung in der APK (aapt dump permissions)
- [ ] #7 Nach dem Merge: Release-APK vom gemergten Stand gebaut, Tag v1.2 auf den Merge-Commit gesetzt und gepusht, APK privat außerhalb des Repos abgelegt
- [ ] #8 Auf dem Gerät von Person A per adb install -r ohne Deinstallation installiert; „Über die App“ zeigt Version und Lexikon-Version wie in CHANGELOG.md, und der Lernstand ist erhalten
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

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Worktree sg-55-release-1-2 anlegen, local.properties mitkopieren
2. Prüfliste doc-10 A4 (D1–D5) seit 9abb2e8 anwenden, Ergebnisse in die Notizen
3. Lexikon: prüfen, welche Version aktuell in der privaten Ablage liegt (SG-47 = Version 3), ob neu gebaut werden muss
4. versionCode 3, versionName 1.2 in app/build.gradle.kts
5. CHANGELOG.md: Abschnitt 1.2 (Build 3) mit Datum, darüber leerer Abschnitt
6. Release-APK bauen, im Emulator als Update über 1.1 installieren, Lernstand, Über die App und Sitzung prüfen; apksigner verify, aapt dump permissions
7. Build, Tests, spotlessCheck, lint; Task abschließen, Review projektmanager, PR (kein low-risk)
8. Nach dem Merge: Release-APK vom main bauen, Tag v1.2, APK privat ablegen, Installation auf dem Gerät von Person A
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-17 – Prüfliste doc-10 A4, Ausgangspunkt 9abb2e8 (kein Tag v1.1), 17 Commits bis 494d88e:

- D1 Lerner-DB: neue Schema-Datei `LearnerDatabase/2.json` (SG-51), `1.json` unverändert. `Migration1To2` (Spalte `answer_log.listening_mode`, nullable) steht in `LearnerDatabase.MIGRATIONS`, `LearnerDatabaseMigrationTest` deckt sie ab (grün). Kein `fallbackToDestructiveMigration`. Die neue Spalte ändert keine Bedeutung vorhandener Werte (alte Zeilen NULL), D3 nicht betroffen.
- D2 Lexikon: Die APK enthält Lexikon Version 3 aus der privaten Ablage (`sprachgarten.lexiconAssets` gesetzt), gebaut in SG-47 mit `--version 3` (vorher 2), Prüfung der Eintrags-IDs (P2) bestanden, Sicherung vom 17.12.2026 in Drive. Kein neuer Bau in diesem Task. Inhalt: 349 Einträge (es 299, sv 50), wie in Version 2. Veraltet ist nur `es-000125` (gran) ohne Nachfolger; das war schon in Version 1 und 2 so, es geht also kein Lernstand neu verloren. Schema der Lexikon-DB seit 9abb2e8 unverändert.
- D3 Lernregeln: `rulesVersion` 1 → 2 (SG-46, Grundform als Hinweis im Lückensatz). `minStage`, `maxStage` und die übrigen Werte unverändert, `core.srs` unverändert. Kein Einfluss auf gespeicherte Werte, nur notiert; das Antwortprotokoll trennt alte und neue Antworten über `rulesVersion`.
- D4 Sonstige Daten: `git diff 9abb2e8..HEAD -- app/src/main | grep` auf SharedPreferences/DataStore/filesDir/getDatabasePath ohne Treffer. „Ohne Ton“ (SG-51) wird nicht gespeichert. Sicherungsregeln unverändert.
- D5 Installation: Release-APK mit demselben Release-Schlüssel signiert, `adb install -r` über 1.1 im Emulator ohne Deinstallation erfolgreich.

Emulator-Test (Pixel_8_API_35):
- Die APK von 1.1 war nicht abgelegt. Nachgebaut aus 9abb2e8 (versionCode 2) mit Lexikon Version 2 aus der Sicherung vom 06.12.2026, Release-Schlüssel, in einem temporären Worktree. Auf dem Emulator lag ein Debug-Build (anderer Schlüssel); er wurde deinstalliert (nur Testdaten des Emulators).
- 1.1 installiert, Sitzung mit 4 Antworten: 3 Wörter im Training.
- 1.2 per `adb install -r` darüber: versionCode 3, versionName 1.2, firstInstallTime unverändert. Startbildschirm weiter 3 Wörter im Training. „Über die App“: „App: Version 1.2 (Build 3)“, „Wortschatz: Version 3“ (Lexikon 2 → 3 ersetzt). Neue Sitzung mit 7 Antworten bis zur Zusammenfassung (SG-49), danach 8 Wörter im Training. Screenshots außerhalb des Repos.
- `apksigner verify`: v2-Signatur gültig. `aapt dump permissions`: nur `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, keine Internet-Berechtigung. `aapt dump badging`: versionCode 3, versionName 1.2.
- assembleDebug, testDebugUnitTest, spotlessCheck, lint, assembleRelease fehlerfrei.

Offen nach dem Merge (AC 7 und 8, doc-10 A5 Schritte 8 und 9): Release-APK vom gemergten main bauen, Tag v1.2 setzen und pushen, APK privat ablegen, Installation auf dem Gerät von Person A. Deshalb bleibt der Task im Branch In Progress; er wird danach auf main als Backlog-Pflege auf Done gesetzt.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Version 1.2 (Build 3) für das Gerät von Person A vorbereitet: versionCode 3, versionName 1.2, CHANGELOG.md mit Abschnitt 1.2 (Build 3) und neuem leeren Abschnitt „Noch nicht ausgeliefert“. Prüfliste doc-10 A4 seit 9abb2e8 ohne Hindernis: eine Migration der Lerner-DB (SG-51) mit Test, Lexikon Version 3 aus SG-47 ohne neuen Bau, rulesVersion 2 ohne Einfluss auf gespeicherte Werte, keine neuen Speicherorte. Im Emulator als Update über eine nachgebaute 1.1 installiert: Lernstand erhalten, Über die App zeigt 1.2 und Wortschatz Version 3, Sitzung läuft. Signatur und Berechtigungen geprüft. Nach dem Merge folgen Tag v1.2, Ablage der APK und Installation auf dem Gerät (AC 7, 8).
<!-- SECTION:FINAL_SUMMARY:END -->
