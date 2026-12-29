---
id: SG-158
title: Version 1.6 auf das Gerät von Person A bringen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-29T17:13:29Z'
updated_date: '2026-12-29T18:25:03Z'
labels:
  - release
milestone: m-4
dependencies:
  - SG-154
priority: high
type: chore
ordinal: 163000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Auf dem Gerät von Person A läuft Version 1.5 (Build 6, Tag v1.5, Lexikon Version 6). Seitdem sind auf main spürbare Änderungen gemergt, die CHANGELOG.md unter „Noch nicht ausgeliefert“ listet: „Erst hören“ für Geschichten und Lesetexte (SG-127), das auf 997 Einträge erweiterte Lexikon (SG-34, Lexikon-Version 8), die Gegenüberstellung nach falscher Wahl (SG-126), die Rückmeldung zur Übernahme aus AnkiDroid (SG-81.4), Trainingsklänge über die Medienlautstärke (SG-108.1), die Grammatik-Übersicht (SG-123), die Suche über die deutsche Bedeutung ohne Artikel (SG-122) und die Kacheln auf dem Startbildschirm (SG-121). Ausgeliefert wird erst, wenn SG-154 gemergt ist: Die Umwandlung der Lexikon-Einträge auf dem Main-Thread führte im Emulator zu ANRs beim Start, mit gut dreimal so vielen Einträgen wie bisher wäre das auf dem Gerät spürbar.

Auslieferung nach doc-10. Sie erhält Lernstand und Daten auf dem Gerät: Update ohne Deinstallation, derselbe Release-Schlüssel (doc-10 D5). Besonders zu prüfen ist D2: Es ist die erste Auslieferung eines neuen Lexikons seit Version 6. Laut SG-34 liegt Version 8 in der privaten Ablage, die P2-Prüfung gegen Version 6 ist bestanden (Version 7 war auf keinem Gerät); die APK muss das echte Lexikon 8 enthalten, nicht das Testlexikon (`sprachgarten.lexiconAssets` in `local.properties`, doc-10 D2). Einige bekannte Wörter haben neue unterscheidende Hinweise (SG-34); das ändert keine IDs, wird aber bei D2 notiert.

Den PR merged der Entwickler, weil er app/build.gradle.kts ändert (doc-10 A1). Die Schritte nach dem Merge (Release-APK vom gemergten main, Tag v1.6, private Ablage, Installation auf dem Gerät) folgen in einem eigenen Task.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Prüfliste doc-10 A4 (D1 bis D5) ist auf alle Änderungen seit v1.5 angewendet, das Ergebnis jedes Punkts steht in den Task-Notizen
- [x] #2 In den Notizen ist festgehalten, dass die APK Lexikon-Version 8 enthält, die Prüfung der Eintrags-IDs gegen Version 6 bestanden ist und wie viele Einträge veraltet sind
- [x] #3 versionCode ist 7 und versionName 1.6 in app/build.gradle.kts
- [x] #4 CHANGELOG.md hat den Abschnitt „1.6 (Build 7) – <Datum>“ mit den bisher nicht ausgelieferten Einträgen, das neue Lexikon mit Version und Zahl der Wörter erwähnt, und darüber einen leeren Abschnitt „Noch nicht ausgeliefert“
- [x] #5 Im Emulator ist die Release-APK als Update über Version 1.5 installiert: Lernstand bleibt erhalten, „Über die App“ zeigt 1.6 und Wortschatz-Version 8, „Neu in Version …“ und „Was ist neu?“ zeigen den Abschnitt 1.6 ohne Task-Nummern, die App startet ohne ANR, eine Sitzung läuft durch
- [x] #6 Signatur mit apksigner verify geprüft; aapt dump permissions entspricht doc-10 A5 Schritt 6, neue Berechtigungen sind dort mit Begründung nachgetragen
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [x] #4 UI-Änderungen sind nachgewiesen: Zustände einzelner Screens per Screenshot-Test (Referenzbilder angesehen); Abläufe über mehrere Screens, Audio, Kamera, Hintergrundarbeit und Anbindung an andere Apps im Emulator (Screenshot als Nachweis, nicht im Repo; Abgrenzung in CLAUDE.md)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Worktree anlegen, `local.properties` mitkopieren (echtes Lexikon, doc-10 A5 Schritt 1).
2. Prüfliste doc-10 A4 D1 bis D5 auf `v1.5..HEAD` anwenden, Ergebnisse in die Notizen; D2: Lexikon-Version, P2 gegen Version 6 (aus SG-34) und Zahl veralteter Einträge aus der Lexikon-Datei des Builds bestätigen.
3. `versionCode` 7, `versionName` 1.6 in `app/build.gradle.kts`.
4. `CHANGELOG.md`: Abschnitt „1.6 (Build 7) – 29.12.2026“ aus „Noch nicht ausgeliefert“, Lexikon 8 mit Zahl der Wörter, darüber leerer Abschnitt „Noch nicht ausgeliefert“.
5. Emulator (Pool): `sprachgarten-1.5.apk` installieren, eine Sitzung, dann Release-APK 1.6 als Update: Lernstand, „Über die App“ (1.6, Wortschatz 8), „Neu in Version …“, „Was ist neu?“, Start ohne ANR, Sitzung durch.
6. `apksigner verify`, `aapt dump permissions` gegen doc-10 A5 Schritt 6.
7. Build, Tests, spotlessCheck, lint; Review, PR ohne low-risk (Merge durch den Entwickler).
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-29 – Prüfliste doc-10 A4, Ausgangspunkt Tag v1.5 (a18f1cf), 66 Commits bis 66492c4 (20 gemergte PRs, u. a. SG-121, SG-122, SG-123, SG-108.1, SG-81.4, SG-34, SG-127, SG-126, SG-154; der Rest Werkzeuge, Konzepte und Backlog-Pflege):

- D1 Lerner-DB: neu nur `LearnerDatabase/13.json`, ältere Schema-Dateien unverändert. `Migration12To13` (SG-127) fügt `story_reading` und `text_reading` je zwei Spalten hinzu (`listened_first` mit Standard 0, `revealed_after_sentences` nullable), in `MIGRATIONS`, abgedeckt von `LearnerDatabaseMigrationTest` (grün). Bedeutung vorhandener Werte unverändert. `personal.db`, `content.db` und Lexikon-DB ohne neues Schema. `fallbackToDestructiveMigration` nur in `ContentDatabase` (gewollt, doc-12 I12).
- D2 Lexikon: neu. Die Release-APK enthält `assets/lexicon/lexicon.db` mit `lexicon_info` Version 8: 997 spanische Einträge (907 Wörter, 90 Wendungen) und das Testlexikon Schwedisch (50). Eintrags-IDs geprüft gegen die Lexikon-DB aus `sprachgarten-1.5.apk` (Version 6): alle 350 IDs (aktiv und veraltet) sind in Version 8 aktiv oder veraltet, keine veraltete ID wieder aktiv; deckt sich mit der P2-Prüfung von `build_db.py` in SG-34. Veraltet sind 3 Einträge: es-000125 ohne Nachfolger (schon in Version 6 veraltet, kein neuer Verlust), es-000387 → es-000293 und es-000707 → es-000416 (beide nie in einer App-Datei). Neue unterscheidende Hinweise bei bekannten Wörtern (SG-34) ändern keine IDs. Schema der Lexikon-DB unverändert.
- D3 Lernregeln: `LadderRules.kt` und `core.srs` seit v1.5 unverändert, `rulesVersion` bleibt 5.
- D4 Sonstige Daten: neu sind die SharedPreferences `anki_import` (SG-81.4, letzter Übernahmelauf; fehlt der Wert, zeigt die App keinen Lauf). Sicherungsregeln unverändert, sie schließen nur `learner.db`, `personal.db` und ihre WAL ein, `anki_import` bleibt also draußen.
- D5 Installation: Release-APK mit demselben Zertifikat signiert wie `sprachgarten-1.5.apk` (gleicher SHA-256-Digest), `adb install -r` über 1.5 im Emulator ohne Deinstallation erfolgreich.

Emulator-Test (Pool, Snapshot golden):
- `sprachgarten-1.5.apk` aus der privaten Ablage installiert, Sitzung mit einer richtigen Antwort, beendet: 1 Wort im Training.
- 1.6 per `adb install -r` darüber: versionCode 7, versionName 1.6, firstInstallTime unverändert. Start offline (WLAN und Mobilfunk aus), Kaltstart TotalTime 6,1 s: „Neu in Version 1.6“ zeigt die 9 Einträge von 1.6 ohne Task-Nummern und nichts aus 1.5. Mit „Verstanden“ geschlossen, App beendet und neu gestartet: Hinweis bleibt aus, weiter 1 Wort im Training.
- „Über die App“: „App: Version 1.6 (Build 7)“, „Wortschatz: Version 8“. „Was ist neu?“: Version 1.6 · 29.12.2026 oben aufgeklappt, 1.5 bis 1.0 zugeklappt, 1.4 auf- und zugeklappt; kein Abschnitt „Noch nicht ausgeliefert“, keine Task-Nummern.
- Sitzung offline mit Grammatik-Einführung „Aussagesatz, Subjekt darf fehlen“ bis zur Zusammenfassung (Zeit abgelaufen), danach 2 Wörter im Training. Crash-Log leer, kein ANR des Sprachgartens; die Dateien unter `/data/anr` betreffen nur Systemprozesse (Telefondienst, Google Play-Dienste) beim Start des Emulators.
- Befund im Test: Die App zeigt Markdown nicht an, `*tiempo*` und `*época*` erschienen mit Sternchen. Im CHANGELOG entfernt, Release-APK neu gebaut, Asset ohne Sternchen geprüft.
- Screenshots 01 bis 11 unter captures/sg-158/ (nicht im Repo).
- `apksigner verify`: gültig (v2). `aapt dump badging`: versionCode 7, versionName 1.6. `aapt dump permissions`: `INTERNET`, `com.ichi2.anki.permission.READ_WRITE_DATABASE`, `WAKE_LOCK`, `ACCESS_NETWORK_STATE`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`, `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`; wie in doc-10 A5 Schritt 6, keine neue Berechtigung, doc-10 unverändert.
- CHANGELOG: Abschnitt „1.6 (Build 7) – 29.12.2026“ mit den 9 bisher nicht ausgelieferten Einträgen, der Lexikon-Eintrag beginnt mit „Wortschatz Version 8“ (997 Wörter und Wendungen), darüber leerer Abschnitt „Noch nicht ausgeliefert“.
- assembleDebug, assembleRelease, testDebugUnitTest, spotlessCheck, lint fehlerfrei. Der erste Lauf scheiterte am Speicher des geteilten Gradle-Daemons (OutOfMemoryError beim Dexen bzw. in ktlint), danach die Aufgaben einzeln bzw. mit `--no-daemon` und `spotlessCheck --rerun-tasks` ausgeführt.

Nach dem Merge folgt SG-159 (Release-APK vom gemergten main, Tag v1.6, private Ablage als sprachgarten-1.6.apk, Installation durch den Entwickler).

### Review SG-158 (Projektmanager, 2026-12-29)

Geprüft: sg-158-release-1-6, Stand 3104d0c
Prüfläufe: assembleDebug, assembleRelease, testDebugUnitTest, spotlessCheck (--rerun-tasks), lint ohne Fehler, gemeldet zu 3104d0c (Worktree sauber); Python-Tests entfallen (keine Hooks oder Tools im Diff)

ok: K1, K2, K3, K4, K6, K8, K9, K10, K11
entfällt: K5 (keine Fachlogik im Diff), K12 (noch kein PR; Diff ändert versionCode/versionName und berührt damit die Sperrliste, kein low-risk nach doc-10 A1), K13 (kein Programmcode, nur Versionswerte in app/build.gradle.kts und CHANGELOG.md)

Blockierend:
- keine

Hinweise:
- K7: doc-10 A4 D4 führt die SharedPreferences mit „Stand 28.12.2026 (1.5)“; das neue `anki_import` (SG-81.4, in den Notizen unter D4 belegt, `git log -G` v1.5..HEAD zeigt nur fbc34d8) steht dort noch nicht. Die Liste könnte bei dieser Auslieferung auf 1.6 nachgezogen werden, kein Widerspruch zu einer Entscheidung.

REVIEW-ERGEBNIS: BESTANDEN

Nach Review-Hinweis K7: doc-10 A4 D4 auf Stand 1.6 gebracht, SharedPreferences anki_import ergänzt.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Version 1.6 (Build 7) vorbereitet: versionCode/versionName erhöht, CHANGELOG-Abschnitt 1.6 mit 9 Einträgen und Wortschatz Version 8 (997 Wörter und Wendungen). Prüfliste doc-10 A4 ohne Befund: Lerner-DB-Migration 12→13 fügt nur Spalten hinzu, alle 350 Lexikon-IDs aus 1.5 erhalten, Lernregeln unverändert, neue Einstellung anki_import mit Standardwert. Im Emulator als Update über 1.5 offline installiert: Lernstand erhalten, Hinweis und Was ist neu? korrekt, Sitzung bis zur Zusammenfassung, kein ANR. Gleiche Signatur wie 1.5, keine neuen Berechtigungen.
<!-- SECTION:FINAL_SUMMARY:END -->
