---
id: SG-90
title: Version 1.3 auf das Gerät von Person A bringen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-22T17:36:28Z'
updated_date: '2026-12-22T18:00:15Z'
labels:
  - release
milestone: m-2
dependencies: []
priority: high
type: chore
ordinal: 79000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Auf dem Gerät von Person A läuft Version 1.2 (Build 3, Tag v1.2). Seitdem sind auf main viele spürbare Änderungen gemergt, die CHANGELOG.md unter „Noch nicht ausgeliefert“ listet, darunter die KI-Anbindung (SG-74), Lückensätze und Lesen mit KI (SG-78, SG-79, SG-80), eigene Vokabeln (SG-76, SG-83 bis SG-86, SG-89), Grammatik und Satzbau (SG-59 bis SG-65). Ausgeliefert wird das Lexikon Version 5 (Schema 4), gebaut in SG-87.

Auslieferung nach doc-10. Sie erhält Lernstand und Daten auf dem Gerät: Update ohne Deinstallation, derselbe Release-Schlüssel (doc-10 D5). Erste Auslieferung mit Internet-Berechtigung für die KI-Funktionen (doc-3 E16). Danach richtet der Entwickler den KI-Key auf dem Gerät ein (SG-82).

Den PR merged der Entwickler, weil er app/build.gradle.kts ändert (doc-10 A1). Die Schritte nach dem Merge (Tag, Ablage, Installation) folgen in einem eigenen Task.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Prüfliste doc-10 A4 (D1 bis D5) ist auf alle Änderungen seit v1.2 angewendet, das Ergebnis jedes Punkts steht in den Task-Notizen
- [x] #2 In den Notizen ist festgehalten, welche Lexikon-Version die APK enthält und dass ihre Prüfung der Eintrags-IDs bestanden ist
- [x] #3 versionCode ist 4 und versionName 1.3 in app/build.gradle.kts
- [x] #4 CHANGELOG.md hat den Abschnitt „1.3 (Build 4) – <Datum>“ mit den bisher nicht ausgelieferten Einträgen und darüber einen leeren Abschnitt „Noch nicht ausgeliefert“
- [x] #5 Im Emulator ist die Release-APK als Update über Version 1.2 installiert: Lernstand bleibt erhalten, „Über die App“ zeigt 1.3 und die erwartete Lexikon-Version, eine Sitzung läuft durch
- [x] #6 Signatur mit apksigner verify geprüft; die APK verlangt nur die Internet-Berechtigung und die normalen Berechtigungen von WorkManager (SG-78), keine, nach der Android fragt (aapt dump permissions)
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
1. Worktree sg-90-release-1-3 anlegen, local.properties mitkopieren
2. Prüfliste doc-10 A4 (D1–D5) seit v1.2 anwenden, Ergebnisse in die Notizen
3. Lexikon: Version 5 aus SG-87 prüfen (Schema 4, lexicon_info), kein neuer Bau
4. versionCode 4, versionName 1.3 in app/build.gradle.kts
5. CHANGELOG.md: Abschnitt 1.3 (Build 4) mit Datum, darüber leerer Abschnitt
6. Release-APK bauen, im Emulator als Update über sprachgarten-1.2.apk installieren, Lernstand, Über die App, Sitzung prüfen; apksigner verify, aapt dump permissions
7. Build, Tests, spotlessCheck, lint; Task abschließen, Review projektmanager, PR (kein low-risk)
8. Nach dem Merge: SG-91 (Tag v1.3, Ablage, Installation), danach SG-82 (Key auf dem Gerät)
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-22 – Prüfliste doc-10 A4, Ausgangspunkt Tag v1.2 (a5ff00f), 91 Commits bis a6e3888:

- D1 Lerner-DB: neue Schema-Dateien `LearnerDatabase/3.json` bis `8.json`, `1.json` und `2.json` unverändert. `LearnerDatabase.MIGRATIONS` enthält `Migration1To2` bis `Migration7To8`, alle nur additiv (neue Tabellen, neue Spalten nullable oder mit Standardwert 0); `LearnerDatabaseMigrationTest` deckt sie ab (grün). Kein `fallbackToDestructiveMigration` für die Lerner-DB. Neu sind `personal.db` (`PersonalDatabase/1.json`, SG-83, eigene Vokabeln, dauerhaft) und `content.db` (SG-78, Zwischenspeicher, bei Schemaänderung bewusst destruktiv nach doc-12 I12). Auf dem Gerät gibt es beide noch nicht, sie entstehen neu.
- D2 Lexikon: Die APK enthält Lexikon Version 5 (Schema 4, `PRAGMA user_version` 4, `lexicon_info` 5) aus der privaten Ablage, gebaut in SG-87 mit `--version 5`, P2-Prüfung gegen die vorige Zieldatei bestanden, Sicherung vom 22.12.2026 in Drive. Seit dem Bau ist in der privaten Ablage nur die Lizenzdatei der Sicherung neu, also kein neuer Bau. Inhalt: es 299 Einträge (1 veraltet, `es-000125` ohne Nachfolger wie schon in 1.2), 50 Grammatik-Einheiten, sv 50 Einträge. Lexikon-Schema 3 → 4 (SG-62); eine Migration braucht die Lexikon-DB nicht (`LexiconInstaller` ersetzt sie). Version 4 war nie auf dem Gerät, auf dem Gerät folgt also 3 → 5.
- D3 Lernregeln: `rulesVersion` 2 → 4 (SG-61, SG-62/SG-64). `minStage`, `maxStage` und die alten Werte unverändert, `core.srs` unverändert. Neu ist die Endstufe 3 für Verben ohne Lückensatz mit Grundform (SG-61). Gespeicherte Stufe 4 bei Verben wird beim Lesen über `LadderRules.effectiveStage` auf die Endstufe begrenzt, die gespeicherte Stufe bleibt; damit ist der Umgang mit vorhandenem Lernstand festgelegt (doc-11 G16.3). Übrige neue Werte betreffen nur Grammatik-Einheiten, für die es noch keinen Lernstand gibt.
- D4 Sonstige Daten: Neu sind zwei SharedPreferences, `EncryptedApiKeyStore` (KI-Key, mit Android Keystore verschlüsselt, SG-74) und `PreferencesAiQuotaStore` (Tageszähler der KI-Anfragen). Beide haben einen Standardwert, wenn sie fehlen (kein Key, 0 Anfragen). Die Sicherungsregeln schließen nur Datenbanken ein, SharedPreferences bleiben also außerhalb des Backups; das ist für den Key gewollt (CLAUDE.md, Secrets). Neu im Backup sind `personal.db` und `personal.db-wal`; `content.db` und `lexicon.db` bleiben bewusst draußen (`data_extraction_rules.xml`, `backup_rules.xml`).
- D5 Installation: Release-APK mit demselben Release-Schlüssel signiert wie `sprachgarten-1.2.apk` (gleicher SHA-256-Zertifikats-Digest), `adb install -r` über 1.2 im Emulator ohne Deinstallation erfolgreich.

Emulator-Test (Pixel_8_API_35):
- Auf dem Emulator lag ein Debug-Build (anderer Schlüssel); er wurde deinstalliert (nur Testdaten des Emulators). `sprachgarten-1.2.apk` aus der privaten Ablage installiert, Sitzung mit 5 Antworten: 5 Wörter im Training.
- 1.3 per `adb install -r` darüber: versionCode 4, versionName 1.3, firstInstallTime unverändert. Startbildschirm weiter 5 Wörter im Training, neu mit „Vokabeln suchen“, „Grammatik“, „Lesen“ und „KI-Funktionen“ (ohne Key: „Kein API-Key“, „Heute 0 von 20 KI-Anfragen genutzt“). „Über die App“: „App: Version 1.3 (Build 4)“, „Wortschatz: Version 5“. Neue Sitzung mit Grammatik-Einführung „Aussagesatz, Subjekt darf fehlen“ aus Lexikon 5 und weiteren Antworten bis zur Zusammenfassung, danach 9 Wörter im Training. Crash-Log leer. Screenshots unter captures/sg-90/ (nicht im Repo).
- `apksigner verify`: gültig. `aapt dump badging`: versionCode 4, versionName 1.3. `aapt dump permissions`: `INTERNET` (doc-3 E16) und die von WorkManager mitgebrachten normalen Berechtigungen `WAKE_LOCK`, `ACCESS_NETWORK_STATE`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE` (in SG-78 festgehalten), dazu `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. Keine Berechtigung, nach der Android fragt. AC 6 und der Satz in doc-10 A5 Schritt 6, der nur die Internet-Berechtigung nannte, sind entsprechend angepasst.
- Die APK ist mit rund 75 MB deutlich größer als 1.2 (24 MB), durch das Anthropic-SDK; im CHANGELOG unter SG-74 schon erwähnt.
- CHANGELOG: Abschnitt „1.3 (Build 4) – 22.12.2026“. Sätze, die sich innerhalb derselben Auslieferung überholt hatten („erscheinen erst mit einer der nächsten Versionen“, „mit dem heutigen Wortschatz ändert sich noch nichts“, „kommen mit dem nächsten Wortschatz“), sind entfernt; der Eintrag zu Wortschatz Version 4 ist zu Version 5 zusammengefasst, weil Version 4 nie ausgeliefert wurde.
- assembleDebug, testDebugUnitTest, spotlessCheck, lint, assembleRelease fehlerfrei.

Nach dem Merge folgt SG-91 (Release-APK vom gemergten main, Tag v1.3, private Ablage, Installation auf dem Gerät von Person A), danach SG-82 (KI-Key auf dem Gerät).

### Review SG-90 (Projektmanager, 2026-12-22)

Geprüft: Branch sg-90-release-1-3, Stand bcc7b76

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | entfällt |

Blockierend:
- keine

Hinweise:
- K2: AC 6 wurde während der Umsetzung umformuliert. Ursprünglich verlangte es „als einzige Berechtigung der App die Internet-Berechtigung“, das erfüllt die APK nicht (WorkManager bringt WAKE_LOCK, ACCESS_NETWORK_STATE, RECEIVE_BOOT_COMPLETED, FOREGROUND_SERVICE mit, dazu DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION). Die neue Fassung ist in den Notizen begründet (aapt dump permissions, Verweis auf SG-78) und sachlich gleichwertig, weil keine Berechtigung mit Rückfrage dazukommt. Der Entwickler bestätigt die Änderung beim Merge (Task-Datei, Diff im Abschnitt Acceptance Criteria; Notiz „AC 6 und der Satz in doc-10 A5 Schritt 6 ... angepasst“).
- K7: doc-10 A5 Schritt 6 zählt jetzt die vier WorkManager-Berechtigungen auf, nennt aber nicht DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION, die laut Notizen ebenfalls in der APK steht (App-eigene Signatur-Berechtigung von AndroidX, keine Rückfrage). Bei der nächsten Auslieferung könnte der Abgleich gegen die Liste deshalb als Abweichung erscheinen. Die Statuszeile von doc-10 nennt die Änderung nicht (doc-10 Zeile 12 und 95).

Belege und Prüfung:
- K1: Branch sg-90-release-1-3, ein Commit „SG-90: Version 1.3 auf das Gerät von Person A bringen“ (git log a6e3888..HEAD).
- K2/K3: AC 1 bis 6 und DoD 1 bis 6 abgehakt. D1 bis D5 einzeln in den Notizen. Stichproben: rulesVersion 4 in core/learner/LadderRules.kt Zeile 12; personal.db und personal.db-wal in backup_rules.xml und data_extraction_rules.xml, content.db nicht. versionCode 4 und versionName 1.3 in app/build.gradle.kts Zeile 52/53. CHANGELOG.md mit leerem Abschnitt „Noch nicht ausgeliefert“ und darunter „1.3 (Build 4) – 22.12.2026“, Wortschatz Version 5 mit Wortzahl (doc-10 A3). Emulator-Update über 1.2 mit erhaltenem Lernstand, Über die App und Sitzung in den Notizen, Screenshots unter captures/sg-90 (nicht im Repo).
- K4: Diff ändert app/build.gradle.kts. Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain`: BUILD SUCCESSFUL. assembleRelease laut Notizen grün (nicht selbst ausgeführt).
- K8: Diff nur CHANGELOG.md, app/build.gradle.kts, doc-10 (ein Satz zu Berechtigungen, im Task begründet) und die Task-Datei. Umformulierungen im CHANGELOG sind in den Notizen begründet (überholte Sätze, Version 4 nie ausgeliefert).
- K9: Status Done, Assignee @claude, Plan, Notizen und Final Summary vorhanden, Task-Datei im Diff; git status sauber.
- K10: Schritte nach dem Merge in SG-91 (auf main angelegt, Commit a6e3888), KI-Key in SG-82.
- K11: Personen nur als Person A, keine absoluten Pfade, keine Secrets, keine Signierdateien im Diff.
- K12: noch kein PR. Der PR ändert app/build.gradle.kts und ist nach doc-5 K12 und doc-10 A1 nie low-risk.
- K13: kein Programmcode im Diff, nur zwei Versionskonstanten im Build-Skript.

REVIEW-ERGEBNIS: BESTANDEN

2026-12-22: Hinweis K7 aus dem Review umgesetzt: doc-10 A5 Schritt 6 nennt jetzt auch die app-eigene DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION von AndroidX. Nur Dokumenttext, kein Code geändert. Die Änderung an AC 6 bestätigt der Entwickler beim Merge (Hinweis K2).
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Version 1.3 (Build 4) für das Gerät von Person A vorbereitet: versionCode 4, versionName 1.3, CHANGELOG.md mit Abschnitt 1.3 (Build 4) und neuem leeren Abschnitt „Noch nicht ausgeliefert“, überholte Sätze darin bereinigt. Prüfliste doc-10 A4 seit v1.2 ohne Hindernis: sieben additive Migrationen der Lerner-DB mit Test, neue personal.db im Backup, content.db als Zwischenspeicher, Lexikon Version 5 aus SG-87 ohne neuen Bau, rulesVersion 4 mit Begrenzung der Verb-Stufe beim Lesen, KI-Key und Tageszähler in SharedPreferences außerhalb des Backups. Im Emulator als Update über die ausgelieferte 1.2 installiert: Lernstand erhalten, Über die App zeigt 1.3 und Wortschatz Version 5, Sitzung mit Grammatik-Einführung läuft. Signatur und Berechtigungen geprüft, doc-10 nennt jetzt die WorkManager-Berechtigungen. Tag v1.3, Ablage und Installation auf dem Gerät folgen nach dem Merge in SG-91, der KI-Key in SG-82.
<!-- SECTION:FINAL_SUMMARY:END -->
