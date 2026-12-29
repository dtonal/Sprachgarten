---
id: SG-119
title: Version 1.5 auf das Gerät von Person A bringen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-28T18:49:06Z'
updated_date: '2026-12-28T20:13:45Z'
labels:
  - release
milestone: m-2
dependencies:
  - SG-81.1
  - SG-81.2
  - SG-81.3
priority: high
type: chore
ordinal: 118000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Auf dem Gerät von Person A läuft Version 1.4 (Build 5, Tag v1.4, Lexikon Version 6). Seitdem sind auf main spürbare Änderungen gemergt, die CHANGELOG.md unter „Noch nicht ausgeliefert“ listet, darunter Foto-Lektionen (SG-95.3 bis SG-95.5), der Modus „Text lesen“ (SG-115), der Garten (SG-109), Gartenanimationen und Trainingsklänge (SG-107, SG-108), eigene Wörter auf Deutsch (SG-117), Sitzungen mit 30 Minuten (SG-118) und die Übernahme aus AnkiDroid (SG-81.1 bis SG-81.3). Ausgeliefert wird erst, wenn SG-81.1, SG-81.2 und SG-81.3 gemergt sind.

Auslieferung nach doc-10. Sie erhält Lernstand und Daten auf dem Gerät: Update ohne Deinstallation, derselbe Release-Schlüssel (doc-10 D5). Ob ein neues Lexikon nötig ist, klärt die Prüfliste (D2). Besonders zu prüfen: Mit SG-95.2 verwirft die App einmal die Inhalts-DB (content.db, gewollt nach doc-12 I12); die Anbindung an AnkiDroid (SG-81.1) bringt voraussichtlich eine neue Berechtigung, die Liste aus doc-10 A5 Schritt 6 ändert sich dann und wird nachgezogen.

Den PR merged der Entwickler, weil er app/build.gradle.kts ändert (doc-10 A1). Die Schritte nach dem Merge (Release-APK vom gemergten main, Tag v1.5, private Ablage in Sprachgarten-releases, Installation auf dem Gerät) folgen in einem eigenen Task.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Prüfliste doc-10 A4 (D1 bis D5) ist auf alle Änderungen seit v1.4 angewendet, das Ergebnis jedes Punkts steht in den Task-Notizen
- [x] #2 In den Notizen ist festgehalten, welche Lexikon-Version die APK enthält und dass ihre Prüfung der Eintrags-IDs bestanden ist
- [x] #3 versionCode ist 6 und versionName 1.5 in app/build.gradle.kts
- [x] #4 CHANGELOG.md hat den Abschnitt „1.5 (Build 6) – <Datum>“ mit den bisher nicht ausgelieferten Einträgen und darüber einen leeren Abschnitt „Noch nicht ausgeliefert“
- [x] #5 Im Emulator ist die Release-APK als Update über Version 1.4 installiert: Lernstand bleibt erhalten, „Über die App“ zeigt 1.5 und die erwartete Lexikon-Version, „Was ist neu?“ zeigt den Abschnitt 1.5 ohne Task-Nummern, eine Sitzung läuft durch
- [x] #6 Signatur mit apksigner verify geprüft; aapt dump permissions entspricht doc-10 A5 Schritt 6, neue Berechtigungen sind dort mit Begründung nachgetragen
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
1. Worktree sg-119-release-1-5 anlegen, local.properties und CLAUDE.local.md mitkopieren
2. Prüfliste doc-10 A4 (D1–D5) seit v1.4 anwenden, Ergebnisse in die Notizen
3. Lexikon: prüfen, ob seit Version 6 ein neuer Bau nötig ist (private Ablage, Quelle gegen Version 6)
4. versionCode 6, versionName 1.5 in app/build.gradle.kts
5. CHANGELOG.md: Abschnitt 1.5 (Build 6) mit Datum, darüber leerer Abschnitt
6. Release-APK bauen, im Emulator als Update über sprachgarten-1.4.apk installieren: Lernstand, Über die App, Was ist neu?, Sitzung; apksigner verify, aapt dump permissions; neue Berechtigung von SG-81.1 in doc-10 A5 Schritt 6 nachtragen
7. Build, Tests, spotlessCheck, lint; Task abschließen, Review projektmanager, PR (kein low-risk)
8. Nach dem Merge: SG-120 (Tag v1.5, Ablage, Installation)
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-28 – Prüfliste doc-10 A4, Ausgangspunkt Tag v1.4 (941a3f4), 77 Commits bis bd8fb4c (27 Umsetzungen: SG-103, SG-102, SG-73, SG-86.2, SG-104, SG-96, SG-104.1, SG-95.1, SG-95.2, SG-105, SG-95.3, SG-95.4, SG-107, SG-95.5, SG-97, SG-112, SG-109, SG-113, SG-117, SG-81, SG-108, SG-114, SG-118, SG-115, SG-81.1, SG-81.2, SG-81.3):

- D1 Lerner-DB: neue Schema-Dateien `LearnerDatabase/10.json`, `11.json` und `12.json`, `1.json` bis `9.json` unverändert. `Migration9To10` (SG-95.1, Tabellen der Foto-Lektion), `Migration10To11` (SG-113, Tabellen der Lesetexte) und `Migration11To12` (SG-81.2, Tabelle `anki_note_link`) legen nur neue Tabellen und Indizes an. Alle in `MIGRATIONS`, `VERSION` 12, abgedeckt von `LearnerDatabaseMigrationTest` (grün). `personal.db` unverändert (Version 2). Kein `fallbackToDestructiveMigration` für Lerner-DB und `personal.db`. Keine Migration ändert die Bedeutung vorhandener Werte.
- D2 Lexikon: kein neuer Bau, die APK enthält Lexikon Version 6 wie 1.4 (`assets/lexicon/lexicon.db`, 733184 Bytes, die App zeigt „Wortschatz: Version 6“). In der privaten Ablage ist seit dem Bau von Version 6 (23.12.) keine Quelldatei neuer; neuer sind nur `LIZENZEN.md` und die Sicherung vom selben Bau (Sekunden danach) und der Bericht `lexicon/es.units-report.txt` vom 27.12. (Ausgabe, keine Quelle). Das Schema der Lexikon-DB ist unverändert. Die Änderung in `build.py` (SG-96, Wünsche nicht als veraltet führen) betrifft nur künftige Bauten. Die Prüfung der Eintrags-IDs fällt deshalb diesmal weg; sie lief für Version 6 in SG-100.
- D3 Lernregeln: `rulesVersion` bleibt 5. `LadderRules` bekommt nur `ankiRecallMinIntervalDays` und `ankiImportRulesVersion` für die Übernahme aus Anki (SG-81.2), `FsrsScheduler` nur die neuen Funktionen `takenOver` und `memoryStateFromSm2`; vorhandene Parameter unverändert, gespeicherte Stufen und FSRS-Werte behalten ihre Bedeutung.
- D4 Sonstige Daten: Neu sind die SharedPreferences `appearance` (SG-104, fehlt der Wert: System), `photo` (SG-95.3, Hinweis bestätigt, Standard nein), `training_effects` (SG-107/SG-108, Standard an), `garden` (SG-109, letzter Besuch, Standard 0), `text_reading` (SG-115, Modus und Hinweis, Standard Übungen und nein) und `anki` (SG-81.1, Standard aus, nur Stapel-IDs). Alle haben einen Standardwert. Die Sicherungsregeln sind unverändert und schließen nur `learner.db`, `personal.db` und ihre WAL ein. Neu in `file_paths.xml` ist der Cache-Ordner `photos/capture/` für die Kamera-App (SG-95.3, nur über die mit dem Intent erteilte Freigabe). Die Inhalts-DB `content.db` geht von Version 2 auf 6 und wird beim Update einmal neu angelegt (gewollt nach doc-12 I12; der Eintrag im CHANGELOG sagt es).
- D5 Installation: Release-APK mit demselben Release-Schlüssel signiert wie `sprachgarten-1.4.apk` (gleicher SHA-256-Zertifikats-Digest), `adb install -r` über 1.4 im Emulator ohne Deinstallation erfolgreich.

Emulator-Test (Pixel_8_API_35, `-s emulator-5554`):
- Auf dem Emulator lag ein Debug-Build (anderer Schlüssel); er wurde deinstalliert (nur Testdaten des Emulators). `sprachgarten-1.4.apk` aus der privaten Ablage installiert, Sitzung mit einer Antwort: 1 Wort im Training.
- 1.5 per `adb install -r` darüber: versionCode 6, versionName 1.5, firstInstallTime unverändert. Start offline (WLAN und Mobilfunk aus): „Neu in Version 1.5“ zeigt die 19 Einträge von 1.5 bis zum letzten, ohne Task-Nummern. Mit „Verstanden“ geschlossen, App beendet und neu gestartet: Hinweis bleibt aus. Startbildschirm weiter 1 Wort im Training.
- „Über die App“: „App: Version 1.5 (Build 6)“, „Wortschatz: Version 6“. „Was ist neu?“: Version 1.5 · 28.12.2026 oben aufgeklappt; 1.4, 1.3, 1.2, 1.1 und 1.0 zugeklappt, 1.4 auf- und zugeklappt; kein Abschnitt „Noch nicht ausgeliefert“, keine Task-Nummern.
- Sitzung offline mit Grammatik-Einführung „Aussagesatz, Subjekt darf fehlen“ bis zur Zusammenfassung, danach 2 neue Wörter gesät. Crash-Log leer.
- „AnkiDroid“: Vor dem Einschalten ist die Berechtigung nicht erteilt; der Systemdialog erscheint erst beim Tippen auf „Mit AnkiDroid verbinden“. Abgelehnt, der Bildschirm zeigt dann den Hinweis mit „Zugriff erlauben“.
- Screenshots 01 bis 10 unter captures/sg-119/ (nicht im Repo).
- `apksigner verify`: gültig (v2). `aapt dump badging`: versionCode 6, versionName 1.5. `aapt dump permissions`: `INTERNET`, `com.ichi2.anki.permission.READ_WRITE_DATABASE`, `WAKE_LOCK`, `ACCESS_NETWORK_STATE`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE` und die app-eigene `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. Neu ist die Berechtigung für AnkiDroid (SG-81.1), die einzige, nach der Android fragt; in doc-10 A5 Schritt 6 nachgetragen.
- CHANGELOG: Abschnitt „1.5 (Build 6) – 28.12.2026“ mit allen 19 bisher nicht ausgelieferten Einträgen, darüber leerer Abschnitt „Noch nicht ausgeliefert“. Ergänzt: fehlende Task-Nummern bei SG-118, SG-117, SG-86.2, SG-102 und SG-103; Leerzeilen innerhalb der Liste entfernt. Keine Zeile zum Lexikon, weil es nicht neu ist (doc-10 A3). SG-73, SG-81, SG-95.1, SG-96, SG-97, SG-112, SG-113 und SG-114 haben keinen Eintrag (Werkzeuge, Konzepte oder Unterbau ohne eigene Oberfläche).
- assembleDebug, testDebugUnitTest (1226 Tests, 0 Fehler), spotlessCheck, lint und assembleRelease fehlerfrei. Die APK ist rund 77 MB groß.
- Offen aus SG-81.1 (AC #5): die AnkiDroid-Version auf dem Gerät des Entwicklers (2.24.0 oder neuer). Gehört zur Installation in SG-120.

Nach dem Merge folgt SG-120 (Release-APK vom gemergten main, Tag v1.5, private Ablage als sprachgarten-1.5.apk, Installation auf dem Gerät von Person A).

### Review SG-119 (Projektmanager, 2026-12-28)

Geprüft: Branch sg-119-release-1-5, Stand fc6cccc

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
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | entfällt |

Belege:
- K1: Branch `sg-119-release-1-5`, ein Commit `fc6cccc SG-119: Version 1.5 auf das Gerät von Person A bringen` auf Basis `bd8fb4c` (Backlog-Start auf main). `git status` sauber.
- K2: AC #3 belegt durch `app/build.gradle.kts` (versionCode 6, versionName "1.5"). AC #4 belegt durch `CHANGELOG.md` Z. 7-29 (leerer Abschnitt, darüber 1.5 (Build 6) – 28.12.2026, 19 Einträge); das Format passt zu `parseReleases` in `core/data/app/AppRelease.kt` (Überschrift-Regex, Zeilen mit `- `, Leerzeilen nicht nötig). AC #6 belegt durch doc-10 A5 Schritt 6 im Diff (neue AnkiDroid-Berechtigung mit Begründung, deckt sich mit `AndroidManifest.xml` Z. 10). AC #1, #5 durch Notizen mit Befehlen und Ergebnissen. D1 stichprobenartig nachvollzogen: `git diff --stat v1.4..HEAD -- app/schemas` zeigt nur neue `10.json`-`12.json`, `LadderRules.rulesVersion` = 5, `fallbackToDestructiveMigration` nur in `ContentDatabase.kt` (gewollt nach doc-12 I12).
- K3: alle sechs DoD-Punkte abgehakt; Emulator-Nachweis mit Screenshots unter captures/sg-119/ in den Notizen.
- K4: eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` -> BUILD SUCCESSFUL. assembleRelease laut Notizen fehlerfrei (nicht selbst ausgeführt, braucht private Signierdaten).
- K5/K13: Diff enthält keinen Programmcode und keine Fachlogik (nur Versionszahlen in `app/build.gradle.kts`, CHANGELOG, doc-10, Task-Datei).
- K6: keine Abhängigkeiten oder Versionen außerhalb von `libs.versions.toml` berührt; versionCode/versionName gehören nach doc-10 A2 in `app/build.gradle.kts`.
- K8: doc-10-Nachtrag ist von AC #6 verlangt; ergänzte Task-Nummern und entfernte Leerzeilen im CHANGELOG sind kleine, in den Notizen genannte Nebenkorrekturen.
- K9: Status Done, Assignee @claude, Plan, Notizen mit D1-D5 und Final Summary vorhanden, Task-Datei im Diff.
- K11: keine Klarnamen, Pfade mit Benutzernamen, Secrets oder Signierdateien im Diff; APK und echtes Lexikon bleiben privat. Keine Anweisungen an den Reviewer im Prüfgegenstand.
- K12: noch kein PR. Der spätere PR ändert versionCode/versionName (Sperrliste doc-5 K12) und bekommt richtigerweise kein `low-risk`; der Entwickler merged.

Blockierend:
- keine

Hinweise:
- K2: AC #2 verlangt, dass die Prüfung der Eintrags-IDs der ausgelieferten Lexikon-Version bestanden ist. Diesmal lief kein Bau, die APK enthält wie 1.4 Lexikon Version 6, dessen Prüfung in SG-100 lief; die Notizen begründen das (D2). Für den Zweck gleichwertig, der Entwickler entscheidet beim Merge.
- K2: Zwei Einträge im Abschnitt 1.5 kündigen etwas als „folgt noch“ an, das in derselben Version schon enthalten ist: SG-81.1 („Die Übernahme der Vokabeln samt Lernstand folgt noch“, `CHANGELOG.md` Z. 11, erfüllt durch SG-81.2 in Z. 12) und SG-95.3 („Anzeige und Üben der Lektion folgen noch“, Z. 20, erfüllt durch SG-95.4/95.5 in Z. 21-22). Person A sieht diese Sätze in „Neu in Version 1.5“ und „Was ist neu?“. doc-10 A3 verlangt kein Zusammenführen, die Formulierung ist aber für die Nutzer irreführend; ggf. vor dem Merge die beiden Halbsätze streichen.
- K7: doc-10 A4 D4 nennt weiter „Stand 17.12.2026: Die App speichert nur die Lerner-DB ... Einstellungen werden nicht gespeichert“. Das ist seit 1.4/1.5 überholt (`personal.db`, `content.db`, SharedPreferences `appearance`, `photo`, `training_effects`, `garden`, `text_reading`, `anki` laut Notizen D4). Nicht Teil dieses Diffs, aber bei dieser Auslieferung aufgefallen; Nachziehen in doc-10 wäre sinnvoll.
- K10: Die Notizen nennen als offen die AnkiDroid-Version (2.24.0 oder neuer) auf dem Gerät und verweisen auf SG-120. Die Akzeptanzkriterien von SG-120 enthalten diese Prüfung nicht ausdrücklich; dort ergänzen, damit sie nicht verloren geht.

REVIEW-ERGEBNIS: BESTANDEN

Nach dem Review: In den Einträgen zu SG-81.1 und SG-95.3 die Halbsätze „folgt noch“ gestrichen, weil 1.5 die Übernahme aus Anki und die Foto-Lektion schon enthält. doc-10 A4 D4 auf den Stand von 1.5 gebracht (gespeicherte Daten). Die AnkiDroid-Version auf dem Gerät des Entwicklers ist per adb gelesen: 2.25.3, also 2.24.0 oder neuer (offener Punkt aus SG-81.1 AC #5); das wird in SG-120 vermerkt. Die Release-APK des Emulator-Tests ist durch die Textänderung im CHANGELOG überholt; SG-120 baut die ausgelieferte APK neu vom gemergten main.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Version 1.5 (Build 6) für das Gerät von Person A vorbereitet: versionCode 6, versionName 1.5, CHANGELOG.md mit Abschnitt 1.5 (Build 6) und neuem leeren Abschnitt „Noch nicht ausgeliefert“. Prüfliste doc-10 A4 seit v1.4 ohne Hindernis: drei Migrationen der Lerner-DB (10 bis 12), alle nur additiv und getestet; rulesVersion unverändert; neue SharedPreferences mit Standardwerten außerhalb des Backups; die Inhalts-DB wird wie vorgesehen einmal neu angelegt. Kein neues Lexikon, die APK enthält Version 6. Im Emulator als Update über die ausgelieferte 1.4 installiert: Lernstand erhalten, Hinweis „Neu in Version 1.5“ einmalig und ohne Task-Nummern, Über die App zeigt 1.5 und Wortschatz Version 6, Sitzung läuft offline. Signatur wie 1.4; neu ist die Berechtigung für AnkiDroid, nach der Android erst beim Einschalten der Anbindung fragt; in doc-10 A5 nachgetragen. Tag v1.5, Ablage und Installation folgen nach dem Merge in SG-120.
<!-- SECTION:FINAL_SUMMARY:END -->
