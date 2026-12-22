---
id: SG-78
title: Inhalts-DB und Hintergrund-Erzeugung der KI-Lückensätze
status: Done
assignee:
  - '@claude'
created_date: '2026-12-21T19:18:07Z'
updated_date: '2026-12-22T11:09:04Z'
labels:
  - ki
milestone: m-2
dependencies:
  - SG-74
  - SG-77
documentation:
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
priority: high
type: feature
ordinal: 67000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Umsetzung von doc-12 I4, I5, I6, I9, I11.3 und I12 (SG-41): Die App erzeugt KI-Lückensätze vorab im Hintergrund und legt sie geprüft im Satzvorrat ab. Die Sitzung wartet nie auf eine Anfrage.

Umfang:
- Inhalts-DB als dritte Room-Datenbank (I12): Zwischenspeicher für Satzvorrat und Archiv der Geschichten, nicht im Backup, darf bei Schemaänderung neu angelegt werden. Verbindung nur über stabile IDs.
- Arbeitsanweisungen als versioniertes Asset (aiPromptVersion), Eingabedaten nach I5 (bekannter Wortschatz bis 400 Lemmata, freigeschaltete Einheiten mit Kurzregel für die Klasse „Hinweis“, vorhandene Sätze), Ausgabe nach dem Schema aus I6.
- Kandidaten nach I4.2 (fällig in den nächsten 2 Lerntagen, Lückenstufe, dünner Vorrat) in core.session.
- Auslöser nach I4.1: Sitzungsende und App-Start, nur mit Netz und Key, höchstens 3 Anfragen im Hintergrund pro Tag innerhalb des Tageslimits aus SG-74.
- Rückfall nach I9: keine Meldung im Training, nächster Anlass versucht es neu.
- Anfrageprotokoll in der Lerner-DB (I11.3), echte Migration.
- CLAUDE.md (Architekturregeln: drei Datenbanken) und doc-3 (E5, E6, E7, E9) an die Inhalts-DB anpassen.

Tests nur mit dem Fake bzw. nachgebautem Server aus SG-74, nie gegen die echte API.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Die Inhalts-DB ist als Zwischenspeicher angelegt, vom Backup ausgeschlossen und darf destruktiv neu angelegt werden; ein Test prüft die Backup-Regeln
- [x] #2 Die Hintergrund-Erzeugung läuft nach Sitzungsende und App-Start mit Netz und Key, wählt die Kandidaten nach doc-12 I4.2 und hält die Grenzen aus I4.1 ein
- [x] #3 Anfragen enthalten nur die Daten aus I5; die Arbeitsanweisung liegt versioniert als Asset
- [x] #4 Geprüfte Sätze landen im Satzvorrat, abgelehnte mit Grund im Anfrageprotokoll der Lerner-DB (echte Migration)
- [x] #5 Fehlerfälle aus I9 sind mit dem Fake getestet; das Training läuft ohne Netz und ohne Key unverändert
- [x] #6 CLAUDE.md und doc-3 beschreiben die dritte Datenbank
- [x] #7 Die Gegenform eines Kontrast-Lückensatzes darf auch dieselbe Zelle eines anderen bekannten Worts sein (ser/estar: es/está), umgesetzt im Prüfer aus SG-77 (AiContentChecker.isContrastForm) und in doc-12 I7.4/I7.7 nachgetragen
- [x] #8 Arbeitsanweisung und JSON-Schema der Lückensätze enthalten die optionale Liste names (doc-12 I6, festgelegt mit SG-77)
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
1. Prüfer (AK 7): AiContentChecker.isContrastForm lockern, Gegenform auch dieselbe Zelle eines anderen bekannten Worts ab Stufe 2 mit anderem Text; doc-12 I7.4/I7.7 nachtragen; KDoc von CheckedGapSentence (otherForms) angleichen. Tests.
2. Arbeitsanweisung und Schema (AK 3, 8): Arbeitsanweisung als versioniertes Asset (aiPromptVersion 1), sprachspezifischer Teil über lang.api/lang.es; JSON-Schema der Lückensätze mit optionaler Liste names. Eingabedaten nach I5 (Zielgegenstände, bekannter Wortschatz bis 400 Lemmata nach Häufigkeitsrang, freigeschaltete Einheiten mit Kurzregel bei Klasse Hinweis, vorhandene Sätze) als reiner Builder mit Unit-Tests.
3. Kandidaten nach I4.2 in core.session (fällig in 2 Lerntagen, Lückenstufe, zuletzt freigeschaltete Einheit, dünner Vorrat, Reihenfolge) mit Konfiguration nach I13 und Unit-Tests.
4. Inhalts-DB (AK 1): dritte Room-DB content.db in core.data.content, Satzvorrat mit stabilen IDs, destruktiv neu anlegbar; in backup_rules.xml und data_extraction_rules.xml ausgeschlossen; Test der Backup-Regeln.
5. Anfrageprotokoll (AK 4): neue Tabelle in der Lerner-DB nach I11.3 inkl. Ablehnungsgründe, echte Migration mit exportiertem Schema und Migrationstest.
6. Hintergrund-Erzeugung (AK 2, 5): Generator in core.data (Grenzen aus I4.1: je Anlass eine Anfrage, höchstens 3 pro Lerntag, App-Start nur ohne gelungene Erzeugung am Lerntag; Anfrage über AiService, Prüfung, Speichern, Protokoll; Rückfall nach I9 ohne Meldung). Ausführung per WorkManager mit Netz-Bedingung (neue Abhängigkeit, Hilt-Worker), Auslöser App-Start und Sitzungsende. Fehlerfälle mit FakeAiClient testen.
7. Doku (AK 6): CLAUDE.md (drei Datenbanken), doc-3 E5, E6, E7, E9; CHANGELOG falls auf dem Gerät spürbar.
8. Prüfen: Build, Unit-Tests, spotless, lint, Emulator (Debug mit Fake: Erzeugung nach App-Start und Sitzungsende, Training ohne Key unverändert).
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Entscheidung des Entwicklers vom 22.12.2026 (aus SG-77): Die Kontrast-Regel aus doc-12 I7.4 (Gegenform nur desselben Worts) wird für Kontraste zwischen zwei Wörtern gelockert, damit es.verb.ser-estar-adj KI-Sätze bekommen kann. Vorschlag für die Regel: Gegenform ist eine andere freigeschaltete Zelle desselben Worts oder dieselbe Zelle eines anderen bekannten Worts (ab Stufe 2) mit anderem Text; die genaue Fassung legt SG-78 fest.

Aus dem Review von SG-77: Die KDoc von CheckedGapSentence.sentence (core/learner/AiContent.kt) beschreibt otherForms noch als 'forms of the same entry'. Seit SG-77 gilt bei Form- und Kongruenz-Einheiten die engere Regel (nur Zellen der Ziel-Einheit, doc-12 I7.7). Beim nächsten Anfassen der Datei angleichen.

Umsetzung (SG-78):

- Prüfer (AK 7): Die Gegenform eines Kontrasts darf dieselbe Zelle eines anderen Worts ab Stufe 2 sein, wenn beide Wörter zu verschiedenen Voraussetzungen der Kontrast-Einheit gehören (ser: es.verb.ser, estar: es.verb.estar). So bleibt hablé als Gegenform zu desayuné beim Zeitkontrast ausgeschlossen. doc-12 I7.4/I7.7 nachgetragen, KDoc von CheckedGapSentence angeglichen.
- Arbeitsanweisung (AK 3, 8): Assets unter app/src/main/assets/ai/v1/ (Anweisung, spanische Hinweise, JSON-Schema mit names). Für die strukturierte Ausgabe sind im Schema alle Felder Pflicht, names und otherForms dürfen leer sein, contrastForm null. Der Parser aus SG-77 nimmt fehlende Felder weiter an. AiPrompts in core.ai baut die Anfrage nur aus den Daten nach I5.
- Klasse „Hinweis“: steht nicht im Lexikon, nur im Prüfwerkzeug. Neu ist LanguageModule.isStrictUnit (spanische Liste wie es_unitcheck.py). Kontrast-Einheiten gelten immer als Hinweis.
- Kandidaten (I4.2): GapSentenceCandidates und AiGenerationRules in core.session. Offene Stellen sind in doc-12 I4.4 festgehalten (Horizont, Lückenstufe je Leiter, sichtbare Sätze).
- Inhalts-DB (AK 1): content.db in core.data.content, destruktiv neu anlegbar, ohne exportiertes Schema, nicht im Backup (Regeln schließen nur ein). Der Migrationstest, der fallbackToDestructiveMigration verbietet, nimmt nur ContentDatabase.kt aus. Damit ist ein Test gelockert, mit Begründung in doc-3 E7.
- Anfrageprotokoll (AK 4): Tabellen ai_request und ai_rejection, Lerner-DB Version 6 mit Migration 5→6 und exportiertem Schema. Protokolliert werden nur gesendete Anfragen. Abgelehnte Sätze stehen mit Grund, Ziel und Text im Protokoll.
- Hintergrund (AK 2, 5): GapSentenceGenerator, WorkManager (neue Abhängigkeiten work-runtime-ktx 2.12.0, hilt-work 1.4.0, work-testing) mit Netz-Bedingung und Hilt-Worker. Auslöser sind App-Start (StartViewModel) und Sitzungsende (TrainingViewModel) über AiContentTrigger. Die Application konfiguriert WorkManager, der Standard-Initializer ist im Manifest abgeschaltet. WorkManager bringt per Manifest-Merge eigene Berechtigungen mit (u. a. ACCESS_NETWORK_STATE, WAKE_LOCK, RECEIVE_BOOT_COMPLETED).
- Fake: Im Debug-Build baut FakeAiClient die Lückensätze aus der Anfrage, damit der Satzvorrat im Emulator gefüllt wird. Ohne lesbare Eingabe bleibt das feste Beispiel.
- Doku (AK 6): CLAUDE.md (jetzt vier Datenbanken, weil personal.db aus SG-83 schon die dritte ist), doc-3 E5, E6, E7, E9, doc-12 I4.4, I6, I11.3, I12, CHANGELOG.

Beobachtungen:
- Einträge ohne Lückensatz im Lexikon haben Endstufe 3 und bekommen deshalb nach I4.2 keine KI-Sätze. Ob KI-Sätze die Endstufe heben, gehört zu SG-79.
- Eigene Vokabeln aus personal.db sind noch keine Kandidaten und zählen nicht zum bekannten Wortschatz der Anfrage. Sie trainieren bisher nicht.
- Emulator: Das private Lexikon-Asset aus local.properties hat noch Schema 3, die App erwartet seit SG-62 Schema 4. Die APK stürzt damit beim Öffnen des Lexikons ab, unabhängig von SG-78. Für den Nachweis wurde im Worktree mit dem Testlexikon gebaut. Das private Lexikon muss vor der nächsten Auslieferung neu gebaut werden.

Prüfungen: assembleDebug, testDebugUnitTest, spotlessCheck und lint grün. Lint meldet nur Versionshinweise wie bisher. Emulator (Pixel_8_API_35, Debug mit Fake, Testlexikon): Die vorhandene Lerner-DB migriert auf Version 6, content.db wird angelegt. Der Worker läuft nach App-Start und Sitzungsende (Logcat „Gap sentences on APP_START/SESSION_END: NOTHING_TO_DO“, weil im Emulator nur ein Wort im Training ist). Das Training läuft unverändert. Screenshots liegen in captures/sg-78/.

DoD 4: keine sichtbare UI-Änderung. Auslöser und Training sind trotzdem im Emulator geprüft.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die App erzeugt KI-Lückensätze jetzt vorab im Hintergrund und legt sie geprüft im Satzvorrat einer neuen Inhalts-DB ab (doc-12 I4, I5, I6, I9, I11.3, I12). Die Sitzung wartet nie darauf.

- Inhalts-DB content.db als Zwischenspeicher: destruktiv neu anlegbar, nicht im Backup, nur über stabile IDs verbunden.
- Anfrageprotokoll mit Ablehnungsgründen in der Lerner-DB (Version 6, echte Migration).
- Arbeitsanweisung und JSON-Schema (mit names) als versioniertes Asset ai/v1/, Anfrage nur mit den Daten aus I5.
- Kandidaten nach I4.2 in core.session; Generator mit den Grenzen aus I4.1 und dem Rückfall nach I9.
- WorkManager mit Netz-Bedingung, ausgelöst bei App-Start und Sitzungsende.
- Kontrast-Gegenform auch vom anderen Wort der Kontrast-Einheit (ser/estar).
- Doku: CLAUDE.md, doc-3, doc-12, CHANGELOG.

Offen für Folge-Tasks: Anzeige der Sätze mit erneuter Prüfung (SG-79). Das private Lexikon-Asset hat noch Schema 3 und muss vor der nächsten Auslieferung neu gebaut werden (siehe Notizen).
<!-- SECTION:FINAL_SUMMARY:END -->
