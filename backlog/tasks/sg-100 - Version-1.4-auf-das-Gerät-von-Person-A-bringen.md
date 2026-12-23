---
id: SG-100
title: Version 1.4 auf das Gerät von Person A bringen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-23T12:31:53Z'
updated_date: '2026-12-23T13:10:26Z'
labels:
  - release
milestone: m-2
dependencies:
  - SG-99
priority: high
type: chore
ordinal: 94000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Auf dem Gerät von Person A läuft Version 1.3 (Build 4, Tag v1.3, Lexikon Version 5). Seitdem sind auf main spürbare Änderungen gemergt, die CHANGELOG.md unter „Noch nicht ausgeliefert“ listet, darunter „Was ist neu?“ nach Updates (SG-52.1, SG-52.2), Wörter pausieren und sperren (SG-75), Verbesserungen am Satzpuzzle (SG-65.1), „Auch richtig“ bei gleicher Bedeutung (SG-23.1), Lexikon-Wünsche mit Export (SG-94) und der KI-Schnellmodus für eigene Wörter (SG-86.1). Ausgeliefert wird erst, wenn SG-99 (getrennte KI-Tageslimits) gemergt ist.

Auslieferung nach doc-10. Sie erhält Lernstand und Daten auf dem Gerät: Update ohne Deinstallation, derselbe Release-Schlüssel (doc-10 D5). Ob ein neues Lexikon nötig ist, klärt die Prüfliste (D2).

Den PR merged der Entwickler, weil er app/build.gradle.kts ändert (doc-10 A1). Die Schritte nach dem Merge (Release-APK vom gemergten main, Tag v1.4, private Ablage in Sprachgarten-releases, Installation auf dem Gerät) folgen wie bei 1.3 (SG-91) in einem eigenen Task.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Prüfliste doc-10 A4 (D1 bis D5) ist auf alle Änderungen seit v1.3 angewendet, das Ergebnis jedes Punkts steht in den Task-Notizen
- [x] #2 In den Notizen ist festgehalten, welche Lexikon-Version die APK enthält und dass ihre Prüfung der Eintrags-IDs bestanden ist
- [x] #3 versionCode ist 5 und versionName 1.4 in app/build.gradle.kts
- [x] #4 CHANGELOG.md hat den Abschnitt „1.4 (Build 5) – <Datum>“ mit den bisher nicht ausgelieferten Einträgen und darüber einen leeren Abschnitt „Noch nicht ausgeliefert“
- [x] #5 Im Emulator ist die Release-APK als Update über Version 1.3 installiert: Lernstand bleibt erhalten, „Über die App“ zeigt 1.4 und die erwartete Lexikon-Version, „Was ist neu?“ zeigt den Abschnitt 1.4 ohne Task-Nummern, eine Sitzung läuft durch
- [x] #6 Signatur mit apksigner verify geprüft; aapt dump permissions zeigt dieselben Berechtigungen wie in doc-10 A5 Schritt 6, keine, nach der Android fragt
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
1. Worktree sg-100-release-1-4 anlegen, local.properties mitkopieren
2. Prüfliste doc-10 A4 (D1–D5) seit v1.3 anwenden, Ergebnisse in die Notizen
3. Lexikon: prüfen, ob seit Version 5 ein neuer Bau nötig ist (private Ablage, lexicon_info)
4. versionCode 5, versionName 1.4 in app/build.gradle.kts
5. CHANGELOG.md: Abschnitt 1.4 (Build 5) mit Datum, darüber leerer Abschnitt
6. Release-APK bauen, im Emulator als Update über sprachgarten-1.3.apk installieren: Lernstand, Über die App, Was ist neu?, Sitzung; apksigner verify, aapt dump permissions
7. Build, Tests, spotlessCheck, lint; Task abschließen, Review projektmanager, PR (kein low-risk)
8. Nach dem Merge: SG-101 (Tag v1.4, Ablage, Installation)
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-23 – Prüfliste doc-10 A4, Ausgangspunkt Tag v1.3 (fcaa7e8), 39 Commits bis 6292424 (13 Umsetzungen: SG-86.1, SG-23.1, SG-65.1, SG-75, SG-52.1, SG-53, SG-52.2, SG-92, SG-98, SG-93, SG-72, SG-94, SG-99):

- D1 Lerner-DB: neue Schema-Datei `LearnerDatabase/9.json`, `1.json` bis `8.json` unverändert. `Migration8To9` (SG-75) legt nur die Tabelle `entry_hold` an (pausierte und gesperrte Wörter, nur IDs). Neu ist außerdem `PersonalDatabase/2.json`, `1.json` unverändert: `PersonalMigration1To2` (SG-94) legt nur die Tabelle `lexicon_wish` mit Unique-Index an. Beide in `MIGRATIONS`, abgedeckt von `LearnerDatabaseMigrationTest` und `PersonalDatabaseMigrationTest` (grün). Kein `fallbackToDestructiveMigration` für Lerner-DB und `personal.db` (nur `content.db`, gewollt nach doc-12 I12). Keine Migration ändert die Bedeutung vorhandener Werte.
- D2 Lexikon: Die private Quelle `grammar/es.json` war nach dem Bau von Version 5 in SG-72 geändert (zwei korrigierte Satzpuzzles: `es.satz.inhalt` Satz 10 jetzt „Sé [[que]] Elena viene.“, `es.satz.si-praes` Satz 9 jetzt „Si Elena hace la cena, preparo el café.“). Abgleich Quelle gegen Version 5: genau diese zwei Sätze unterschiedlich, sonst alles gleich. Nach Entscheidung des Entwicklers neu gebaut: `build_db.py --data-dir <private Ablage> --version 6`, an derselben Stelle (`app-assets/`), P2-Prüfung gegen Version 5 bestanden (das Tool hat geschrieben). Ergebnis: Lexikon Version 6, Room-Schema 4 (unverändert, keine Tool-Anpassung nötig), es 299 Einträge, 1 veraltet (`es-000125` ohne Nachfolger wie schon in 1.2 und 1.3), 50 Grammatik-Einheiten mit 914 Sätzen, 201 Formtabellen; sv 50 Einträge. Warnungen wie bisher (eine überflüssige Form bei dar, P11-Stichprobe). Die APK enthält diese Datei (`assets/lexicon/lexicon.db`, 733184 Bytes), die App zeigt „Wortschatz: Version 6“. Sicherung: `backup.py create` → `sprachgarten-lexikon-2026-12-23-2.zip`, in den Drive-Ordner der Sicherung hochgeladen, gleiche Größe (3402652 Bytes), nur für den Besitzer freigegeben.
- D3 Lernregeln: `rulesVersion` 4 → 5 (SG-23.1). `minStage`, `maxStage` und alle übrigen Werte in `LadderRules` unverändert, `core.srs` unverändert. Die Änderung betrifft nur das Bewerten im freien Abruf („Auch richtig“ bei gleicher Hauptbedeutung ohne unterscheidenden Hinweis); gespeicherte Stufen und FSRS-Werte behalten ihre Bedeutung. Nur notiert, das Antwortprotokoll trennt alt und neu über `rulesVersion`.
- D4 Sonstige Daten: Neu sind SharedPreferences `update_notice` (zuletzt behandelte Build-Nummer, SG-52.2; fehlt sie, gilt das Update als neu) und `word_assist` (Schalter KI-Schnellmodus, SG-86.1; Standard aus). In `ai_quota` kommt der Schlüssel `word_count` dazu (SG-99; fehlt er, 0; der bisherige `count` zählt weiter für Lerninhalte). Alle haben einen Standardwert, wenn sie fehlen. Die Sicherungsregeln sind unverändert und schließen nur `learner.db`, `personal.db` und ihre WAL ein, SharedPreferences bleiben also draußen; für `update_notice` verlangt SG-52.2 das ausdrücklich. Neu ist der Export der Lexikon-Wünsche in `cacheDir/exports/` mit FileProvider (nicht exportiert, Zugriff nur per Teilen-Intent, SG-94), ein Zwischenspeicher ohne Sicherung.
- D5 Installation: Release-APK mit demselben Release-Schlüssel signiert wie `sprachgarten-1.3.apk` (gleicher SHA-256-Zertifikats-Digest), `adb install -r` über 1.3 im Emulator ohne Deinstallation erfolgreich.

Emulator-Test (Pixel_8_API_35, alle adb-Befehle mit `-s emulator-5554`, weil zugleich ein echtes Gerät verbunden war; am Gerät nichts geändert):
- Auf dem Emulator lag ein Debug-Build (anderer Schlüssel); er wurde deinstalliert (nur Testdaten des Emulators). `sprachgarten-1.3.apk` aus der privaten Ablage installiert, Sitzung mit einer Antwort: 1 Wort im Training.
- 1.4 per `adb install -r` darüber: versionCode 5, versionName 1.4, firstInstallTime unverändert. Start offline (WLAN und Mobilfunk aus): „Neu in Version 1.4“ zeigt nur die Einträge von 1.4, ohne Task-Nummern, bis „Wortschatz Version 6“. Mit „Verstanden“ geschlossen, App beendet und neu gestartet: Hinweis bleibt aus. Startbildschirm weiter 1 Wort im Training.
- „Über die App“: „App: Version 1.4 (Build 5)“, „Wortschatz: Version 6“. „Was ist neu?“: Version 1.4 · 23.12.2026 oben aufgeklappt, Inhalt wie in CHANGELOG.md; 1.3, 1.2, 1.1 zugeklappt, 1.3 auf- und zugeklappt; kein Abschnitt „Noch nicht ausgeliefert“, keine Task-Nummern.
- Sitzung offline mit Grammatik-Einführung „Aussagesatz, Subjekt darf fehlen“ und drei Antworten bis zur Zusammenfassung, danach 4 Wörter im Training. Das neue Menü „Wort pausieren oder sperren“ erscheint im Training. Crash-Log leer. Screenshots unter captures/sg-100/ (nicht im Repo).
- `apksigner verify`: gültig (v2). `aapt dump badging`: versionCode 5, versionName 1.4. `aapt dump permissions`: `INTERNET`, `WAKE_LOCK`, `ACCESS_NETWORK_STATE`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE` und die app-eigene `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`, genau wie in doc-10 A5 Schritt 6. Keine Berechtigung, nach der Android fragt; der FileProvider bringt keine dazu.
- CHANGELOG: Abschnitt „1.4 (Build 5) – 23.12.2026“ mit allen bisher nicht ausgelieferten Einträgen, darüber leerer Abschnitt „Noch nicht ausgeliefert“. Ergänzt: Task-Nummer beim Eintrag zu SG-99 (fehlte) und die Zeile zu Wortschatz Version 6 (doc-10 A3). Leerzeilen innerhalb der Liste entfernt. SG-53, SG-92 und SG-93 haben keinen Eintrag, weil die Foto-Lektion noch keine Oberfläche hat (folgt mit SG-95); der Eintrag zu SG-94 sagt das schon.
- assembleDebug, testDebugUnitTest, spotlessCheck, lint, assembleRelease fehlerfrei. Die APK ist rund 75 MB groß wie 1.3.
- Geprüft und verworfen: Bei `es.satz.si-praes` Satz 2 sah eine falsche Variante wie der richtige Satz aus; es ist „toméis“ statt „tomáis“, also korrekt.

Nach dem Merge folgt SG-101 (Release-APK vom gemergten main, Tag v1.4, private Ablage als sprachgarten-1.4.apk, Installation auf dem Gerät von Person A).

### Review SG-100 (Projektmanager, 2026-12-23)

Geprüft: Branch sg-100-release-1-4, Stand ac19f62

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
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | entfällt |

Belege:
- K1: Branch sg-100-release-1-4, ein Commit ac19f62 „SG-100: Version 1.4 auf das Gerät von Person A bringen“ direkt auf main (6292424).
- K2: AC 3 im Diff (`app/build.gradle.kts` Zeile 52 f.: versionCode 5, versionName „1.4“). AC 4 im Diff von `CHANGELOG.md`: Abschnitt „1.4 (Build 5) – 23.12.2026“ mit allen bisherigen Einträgen, darüber leerer Abschnitt „Noch nicht ausgeliefert“; Format nach doc-10 A3, die Zeile zu Wortschatz Version 6 ist ergänzt. AC 1, 2, 5, 6 durch die Notizen belegt (D1 bis D5 einzeln, Lexikon Version 6 mit bestandener P2-Prüfung, Emulator-Update über 1.3 mit unveränderter firstInstallTime und erhaltenem Trainingsstand, apksigner verify gültig, Berechtigungsliste wie doc-10 A5 Schritt 6).
- K3: alle sechs DoD-Punkte abgehakt; UI-Prüfung im Emulator mit Screenshots unter captures/sg-100/ beschrieben.
- K4: eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL (Aufgaben überwiegend UP-TO-DATE aus dem vorherigen Lauf auf demselben Stand). Keine Hook- oder Tool-Dateien geändert.
- K6: keine Codeänderung außer den Versionswerten; Lexikon nur als privates Asset, nicht im Repo.
- K7: Ablauf folgt doc-10 (A3, A4, A5); Lerner-DB und personal.db nur mit additiven, getesteten Migrationen (D1).
- K8: Diff nur `CHANGELOG.md`, `app/build.gradle.kts` und die Task-Datei; die Nebenkorrekturen im CHANGELOG (Task-Nummer bei SG-99, Leerzeilen) sind in den Notizen genannt.
- K9: Status Done, Assignee @claude, Plan, Notizen und Final Summary vorhanden, Task-Datei im Commit.
- K10: Schritte nach dem Merge stehen in SG-101 (auf main angelegt, 5ac5927).
- K11: Diff ohne absolute Pfade, Namen oder Secrets; die private Ablage ist nur als Platzhalter genannt, Personen als Person A.
- K12: noch kein PR. Nach K12 berührt der Diff die Sperrliste (`versionCode`/`versionName` in `app/build.gradle.kts`), der PR darf also kein Label `low-risk` bekommen und wird vom Entwickler gemergt; so steht es auch im Task.
- K13: kein Programmcode geändert, nur zwei Versionswerte im Build-Skript.

Blockierend:
- keine

Hinweise:
- K2: Die Release-APK für SG-101 wird vom gemergten main neu gebaut; sie enthält nur dann Lexikon Version 6, wenn `sprachgarten.lexiconAssets` dabei auf denselben privaten Ordner zeigt. Vor der Installation dort „Wortschatz: Version 6“ erneut prüfen (Notizen D2, SG-101).

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Version 1.4 (Build 5) für das Gerät von Person A vorbereitet: versionCode 5, versionName 1.4, CHANGELOG.md mit Abschnitt 1.4 (Build 5) und neuem leeren Abschnitt „Noch nicht ausgeliefert“. Prüfliste doc-10 A4 seit v1.3 ohne Hindernis: je eine Migration für Lerner-DB (entry_hold) und personal.db (lexicon_wish), beide nur additiv und getestet; rulesVersion 5 ändert nur das Bewerten; neue SharedPreferences mit Standardwerten außerhalb des Backups. Lexikon Version 6 neu gebaut, weil SG-72 zwei Satzpuzzles in der privaten Quelle korrigiert hatte; P2-Prüfung bestanden, Sicherung in Drive. Im Emulator als Update über die ausgelieferte 1.3 installiert: Lernstand erhalten, Hinweis „Neu in Version 1.4“ einmalig und ohne Task-Nummern, Über die App zeigt 1.4 und Wortschatz Version 6, Sitzung läuft offline. Signatur und Berechtigungen wie in doc-10. Tag v1.4, Ablage und Installation folgen nach dem Merge in SG-101.
<!-- SECTION:FINAL_SUMMARY:END -->
