---
id: SG-55
title: Version 1.2 auf das Gerät von Person A bringen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-17T12:50:44Z'
updated_date: '2026-12-17T13:21:52Z'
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

### Review SG-55 (Projektmanager, 2026-12-17)

Geprüft: Branch sg-55-release-1-2, Stand 641ee8c

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | Hinweis |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | blockiert |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok |

Blockierend:
- K9: Status der Task-Datei ist `In Progress`, nicht `Done` (Frontmatter `status: In Progress`, `backlog task view 55 --plain` zeigt „In Progress“). doc-5 K9 nennt „Status nicht Done“ ohne Ausnahme als blockierend; die Begründung in den Notizen (AC 7 und 8 erst nach dem Merge, doc-10 A5 Schritte 8 und 9) ändert daran nach doc-5 nichts. doc-10 A5 Schritt 7 verlangt außerdem selbst „Task abschließen, Review, PR“ vor dem Merge. Der Claude-Review auf GitHub prüft K9 nach demselben Dokument und wird den Pflicht-Check voraussichtlich ebenfalls rot melden. Mögliche Auflösungen (Entscheidung beim Entwickler): Status im Branch auf `Done` setzen und die Schritte nach dem Merge (AC 7 und 8) als eigenen Folge-Task auf `main` anlegen bzw. aus den AC dieses Tasks dorthin verschieben; oder doc-5 K9 und doc-10 für Auslieferungs-Tasks ausdrücklich um eine Ausnahme ergänzen (eigener Task, doc-5 ist nie `low-risk`).

Hinweise:
- K3: DoD #5 „Akzeptanzkriterien abgehakt“ ist abgehakt, obwohl AC 7 und 8 offen sind (Task-Datei, Abschnitte Acceptance Criteria und Definition of Done). Inhaltlich durch die Notizen erklärt, formal widersprüchlich. DoD #4 (UI im Emulator) ist für diesen Diff ohne UI-Änderung nicht zwingend, der Emulator-Nachweis der Auslieferung steht aber in den Notizen.
- K10: AC 7 und 8 sind auf nach dem Merge verschoben; ein Folge-Task existiert nicht, die Arbeit soll im selben Task auf `main` fertig werden (Notizen, letzter Absatz). Das ist nach K10 noch kein blockierender Befund, weil der Task selbst offen bleibt; wird K9 über einen Folge-Task aufgelöst, ist dieser auf `main` anzulegen.

Belege zu den übrigen Kriterien:
- K1: Branch `sg-55-release-1-2`, ein Commit `641ee8c SG-55: Version 1.2 auf das Gerät von Person A bringen` (`git log --oneline 494d88e..HEAD`).
- K2: AC 1 bis 6 abgehakt und belegt: `app/build.gradle.kts` Zeilen 52 und 53 `versionCode = 3`, `versionName = "1.2"`; `CHANGELOG.md` Zeilen 7 und 9 leerer Abschnitt „Noch nicht ausgeliefert“ über „1.2 (Build 3) – 17.12.2026“ mit allen bisher offenen Einträgen; Notizen mit D1 bis D5, Lexikon Version 3 aus SG-47, Emulator-Update über nachgebaute 1.1, `apksigner verify`, `aapt dump permissions` ohne INTERNET. AC 7 und 8 offen, in den Notizen begründet.
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL (Aufgaben überwiegend UP-TO-DATE aus dem Lauf der umsetzenden Sitzung im selben Worktree).
- K6: Die App-Version steht nach doc-10 A2 in `app/build.gradle.kts`; keine Abhängigkeitsversion außerhalb von `libs.versions.toml` geändert.
- K7: Versionierung nach doc-10 A2 (versionCode +1, versionName 1.x), CHANGELOG nach A3 inklusive Lexikon-Version und Wortzahl (Zeile 15), Prüfliste A4 vollständig in den Notizen.
- K8: Diff nur `CHANGELOG.md`, `app/build.gradle.kts`, Task-Datei (`git diff 494d88e..HEAD --stat`); keine fremden Commits.
- K11: Keine Namen, Pfade mit Benutzernamen oder Secrets in Diff und Commit-Nachricht; Signierdaten nur als „Release-Schlüssel“ erwähnt, APK wird nicht veröffentlicht.
- K12: Noch kein PR (`gh pr list --head sg-55-release-1-2` ohne Ausgabe). Nach Task und doc-10 A1 nicht `low-risk`, da `app/build.gradle.kts` geändert ist.
- K13: Einzige Code-Änderung sind die zwei Konstanten in `app/build.gradle.kts`; versionCode 3 ist höher als die ausgelieferte 2, damit ist `adb install -r` als Update möglich (doc-10 A2, D5). Keine weitere Logik.
- `git status`: sauber, nichts Uncommittetes.

REVIEW-ERGEBNIS: BLOCKIERT

2026-12-17: Auf Entscheidung des Entwicklers nach dem Review sind AC 7 und 8 (Release-APK vom gemergten Stand, Tag v1.2, Ablage der APK, Installation auf dem Gerät von Person A) in den Folge-Task SG-56 auf main verschoben, weil sie erst nach dem Merge möglich sind. SG-55 ist damit im Branch abgeschlossen (Done). Die APK wird in SG-56 privat im Ordner Sprachgarten-releases neben dem Projekt abgelegt.

### Review SG-55 (Projektmanager, 2026-12-17)

Geprüft: Branch sg-55-release-1-2, Stand 4cd549b

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | Hinweis |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok |

Blockierend:
- keine

Hinweise:
- K9: Der Absatz „Offen nach dem Merge (AC 7 und 8 …) Deshalb bleibt der Task im Branch In Progress; er wird danach auf main als Backlog-Pflege auf Done gesetzt“ in den Implementation Notes ist durch die spätere Notiz vom 17.12.2026 (Verschiebung nach SG-56, Status Done) überholt, steht aber unverändert da. Ebenso nennt Plan-Schritt 8 noch die Schritte nach dem Merge, und der Titel „Version 1.2 auf das Gerät von Person A bringen“ verspricht mehr, als der Task jetzt selbst leistet. Inhaltlich durch die letzte Notiz und die Final Summary („folgen nach dem Merge in SG-56“) aufgeklärt; reine Informations-Hinweise ohne Entscheidungsbedarf.

Belege zu den übrigen Kriterien:
- K1: Branch `sg-55-release-1-2`, Commits `641ee8c SG-55: Version 1.2 auf das Gerät von Person A bringen` und `4cd549b SG-55: Nachschritte in SG-56 verschieben, Task abschließen` (`git log --oneline 494d88e..HEAD`).
- K2: AC 1 bis 6 abgehakt und belegt wie im vorigen Review: `app/build.gradle.kts` `versionCode = 3`, `versionName = "1.2"`; `CHANGELOG.md` leerer Abschnitt „Noch nicht ausgeliefert“ über „1.2 (Build 3) – 17.12.2026“; Notizen mit D1 bis D5, Lexikon Version 3, Emulator-Update über nachgebaute 1.1, `apksigner verify`, `aapt dump permissions` ohne INTERNET. AC 7 und 8 sind aus dem Task entfernt (Diff von 4cd549b) und als AC 1 bis 4 in SG-56 übernommen.
- K3: Alle sechs DoD-Punkte abgehakt; der Widerspruch aus dem vorigen Review (DoD 5 abgehakt bei offenen AC) besteht nicht mehr, da alle verbliebenen AC abgehakt sind.
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL. Seit 641ee8c keine Änderung an Code- oder Build-Dateien (4cd549b ändert nur die Task-Datei).
- K6: Versionsangabe der App nach doc-10 A2 in `app/build.gradle.kts`, keine Abhängigkeitsversion außerhalb von `libs.versions.toml`.
- K7: Aufteilung entspricht doc-10 A5: Schritte 1 bis 7 vor dem Merge in SG-55, Schritte 8 und 9 nach dem Merge in SG-56 als Backlog-Pflege auf main.
- K8: Diff nur `CHANGELOG.md`, `app/build.gradle.kts` und Task-Datei (`git diff 494d88e..HEAD --stat`); keine fremden Commits, Merge-Basis 494d88e.
- K9: Status Done, Assignee @claude, Plan, Notizen mit Abweichung (Verschiebung nach SG-56) und Final Summary vorhanden; Task-Datei Teil des Diffs.
- K10: Folge-Task SG-56 „Version 1.2 nach dem Merge taggen und auf das Gerät von Person A installieren“ liegt auf main (Commit 942bdfe „Backlog: SG-56 anlegen“), Abhängigkeit SG-55, AC decken Build vom gemergten Stand, Tag v1.2, private Ablage und Installation ab.
- K11: Keine Namen, Pfade mit Benutzernamen oder Secrets in Diff und Commit-Nachrichten; Autor-Adresse ist GitHub-noreply; APK wird nicht veröffentlicht (Ablage nur privat außerhalb des Repos laut SG-56).
- K12: Noch kein PR (`gh pr list --head sg-55-release-1-2` ohne Ausgabe). Nicht `low-risk`, da `app/build.gradle.kts` geändert ist (doc-10 A1).
- K13: Einzige Code-Änderung sind die beiden Konstanten in `app/build.gradle.kts`; versionCode 3 liegt über der ausgelieferten 2, damit ist das Update per `adb install -r` möglich. Keine weitere Logik.
- `git status`: sauber, nichts Uncommittetes.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Version 1.2 (Build 3) für das Gerät von Person A vorbereitet: versionCode 3, versionName 1.2, CHANGELOG.md mit Abschnitt 1.2 (Build 3) und neuem leeren Abschnitt „Noch nicht ausgeliefert“. Prüfliste doc-10 A4 seit 9abb2e8 ohne Hindernis: eine Migration der Lerner-DB (SG-51) mit Test, Lexikon Version 3 aus SG-47 ohne neuen Bau, rulesVersion 2 ohne Einfluss auf gespeicherte Werte, keine neuen Speicherorte. Im Emulator als Update über eine nachgebaute 1.1 installiert: Lernstand erhalten, Über die App zeigt 1.2 und Wortschatz Version 3, Sitzung läuft. Signatur und Berechtigungen geprüft. Tag v1.2, Ablage der APK und Installation auf dem Gerät folgen nach dem Merge in SG-56.
<!-- SECTION:FINAL_SUMMARY:END -->
