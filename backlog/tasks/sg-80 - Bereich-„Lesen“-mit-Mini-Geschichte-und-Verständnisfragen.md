---
id: SG-80
title: Bereich „Lesen“ mit Mini-Geschichte und Verständnisfragen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-21T19:18:16Z'
updated_date: '2026-12-22T12:58:21Z'
labels:
  - ki
  - ui
milestone: m-2
dependencies:
  - SG-78
documentation:
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
priority: high
type: feature
ordinal: 69000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Umsetzung von doc-12 I3, I8.3 und I11.2 (SG-41): Ein eigener Bereich „Lesen“ außerhalb der Sitzung erzeugt auf Wunsch eine Mini-Geschichte aus dem eigenen Wortschatz, mit Antippen zum Nachschlagen, Übersetzung je Satz, Vorlesen und Verständnisfragen. Die Geschichte ändert keinen Lernstand.

Umfang:
- Einstieg über den Startbildschirm; „Neue Geschichte“ mit Wartehinweis und Abbrechen, ein automatischer Neuversuch bei durchgefallener Prüfung (I3.1); deaktiviert mit Grund ohne Key, ohne Netz oder bei Tageslimit (I9).
- Zielwörter nach I3.2 (core.session), Eingabedaten nach I5, Prüfung nach I7 aus SG-77.
- Antippen: Angaben aus dem Lexikon, sonst aus dem Glossar mit Hinweis „Erklärung von der KI“; Übersetzung je Satz; Vorlesen über core.audio (I3.3).
- Verständnisfragen: 2–3 Auswahlfragen, ohne Wirkung auf Lernstand (I3.4).
- Archiv der letzten 20 Geschichten in der Inhalts-DB, offline lesbar (I3.5); „Geschichte melden“ (I8.3).
- Lesedaten in der Lerner-DB (I11.2), echte Migration.
- Texte nur über strings.xml; CHANGELOG.md ergänzen.

UI-Änderung: im Emulator mit dem Fake prüfen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 „Lesen“ erzeugt auf Wunsch eine geprüfte Geschichte nach doc-12 I3.1/I3.2 und ist ohne Key, Netz oder bei Tageslimit mit Grund deaktiviert
- [x] #2 Antippen, Übersetzung je Satz und Vorlesen funktionieren nach I3.3; Angaben aus dem Lexikon haben Vorrang vor dem Glossar
- [x] #3 Verständnisfragen werden angezeigt und ausgewertet, ohne Lernstand und FSRS zu ändern (I3.4)
- [x] #4 Die letzten 20 Geschichten bleiben offline lesbar; gemeldete verschwinden (I3.5, I8.3)
- [x] #5 Lesedaten stehen in der Lerner-DB (I11.2, echte Migration); die Oberfläche ist im Emulator mit dem Fake geprüft
- [x] #6 „Lesen“ schaltet sich nach doc-12 I3.6 frei und zeigt vorher den Fortschritt ohne Anfrage; bis 300 bekannte Wörter sind Geschichten kürzer (I3.2)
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
1. lang.api: LanguageModule.readingUnlockUnits (Standard leer), lang.es liefert es.satz.aussage, es.nomen.genus-artikel, es.praes.ar, es.verb.ser (I3.6).
2. core.session: StoryRules (storyMinKnownWords, storyTargetWords, storyAutoRetries, storyArchiveSize, letzte 3 Geschichten für Zielwörter, letzte 5 Titel); ReadingUnlock (Bedingungen I3.6, nur Einheiten, die im Lexikon-Katalog stehen; einmal frei bleibt frei); StoryTargetWords (Status im Training ab Stufe 2, niedrigste Abrufwahrscheinlichkeit, ohne Zielwörter der letzten 3 Geschichten). JVM-Tests.
3. core.learner: FormMatcher liefert Wörter mit ihrer Lage im Satz (Wortfolge nach Leerzeichen), match() bleibt gleich; StoryWordLookup erzeugt je Satz antippbare Abschnitte mit Angaben aus dem Lexikon (Grundform, Hauptbedeutung, Zelle über cellLabel), sonst aus dem Glossar (Hinweis KI). Tests.
4. core.ai: AiPrompts.story(StoryInput) mit Assets ai/v1/story.md, story.es.md, story.schema.json (neue Dateien, bestehende Texte unverändert, deshalb PROMPT_VERSION bleibt 1); FakeAiClient baut die Geschichte aus Zielwörtern und bekanntem Wortschatz der Anfrage, damit sie im Emulator die Prüfung besteht.
5. core.data.content: Inhalts-DB Version 2 mit Tabelle story (Archiv, angefragte Zielwörter, zuletzt gelesen), StoryArchiveRepository (höchstens 20, Löschen bei Meldung); StoryGenerator: Freischaltung prüfen, Eingaben nach I5, Anfrage über AiService, Prüfung mit AiContentChecker.checkStory, ein automatischer Neuversuch (Anlass AUTO_RETRY), Anfrageprotokoll mit allen Gründen.
6. core.data.learner: Version 7 mit echter Migration: reading_unlock (Sprache, Zeitpunkt), story_reading (je Öffnen: Geschichte, Anfrage, Zeitpunkt, aktive Lesezeit, bis zum Ende gescrollt, Übersetzungen, Vorlese-Aufrufe; beim Öffnen angelegt, beim Schließen/Pausieren nachgetragen), story_word_tap, story_answer, ai_report (Meldungen nach I11.1, für SG-79 mitnutzbar). Repository und Migrationstest.
7. core.data: NetworkStatus über ConnectivityManager (Netz vorhanden ja/nein).
8. core.ui.reading: ReadingViewModel und ReadingScreen: Freischalt-Fortschritt, Neue Geschichte (deaktiviert mit Grund: kein Key/abgelehnt, kein Netz, Tageslimit), Warten mit Abbrechen, Fehlerhinweis mit Nochmal versuchen, Archivliste; Geschichte mit antippbaren Wörtern, Übersetzung je Satz, Vorlesen (Satz und ganz), Verständnisfragen, Melden mit optionalem Grund. Einstieg vom Startbildschirm, Texte in strings.xml.
9. CHANGELOG, doc-12 Umsetzungsnotiz (I3.7) und CLAUDE.md/doc-3 nur falls nötig; Build, Tests, spotless, lint, Emulator mit dem Fake.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-21 aus SG-41: Freischaltung von „Lesen“ nach doc-12 I3.6 (ab 150 bekannten Wörtern und den Präsens-Einheiten aus dem Sprachmodul, einmalig in der Lerner-DB gespeichert; vorher Fortschrittsanzeige ohne Anfrage) und kürzere Geschichten bis 300 bekannte Wörter (I3.2) gehören zum Umfang.

2026-12-22 Umsetzung (Claude):
- Aufbau und offene Punkte von doc-12 sind in der neuen Umsetzungsnotiz I3.7 festgehalten (Arbeitsanweisung, Freischaltung, Zielwörter, Neuversuch, Archiv, Antippen, Lesedaten, Meldungen). Zum Nachlesen im Code: `core.session.StoryPlanning`, `core.learner.StoryWords`, `core.data.content.StoryService`/`StoryArchive`, `core.data.learner.ReadingLog`, `core.ui.reading`.
- Arbeitsanweisung: `story.md`, `story.es.md` und `story.schema.json` neu in `assets/ai/v1/`. Die Lückensatz-Texte sind unverändert, deshalb bleibt `AiPrompts.PROMPT_VERSION` 1 (die CLAUDE.md-Regel betrifft Textänderungen, hier kamen nur Dateien dazu).
- Lerner-DB Version 7 mit echter Migration 6→7: `reading_unlock`, `story_reading`, `story_word_tap`, `story_answer`, `ai_report`. Die SQL-Befehle sind aus dem exportierten Schema 7 übernommen; der Migrationstest prüft gegen das Schema. `ai_report` ist für SG-79 (Melden von Lückensätzen) mitgedacht.
- Inhalts-DB Version 2 mit Tabelle `story` (Archiv, höchstens 20 je Sprache).
- Fund im Emulator: Das Upgrade der Inhalts-DB von 1 auf 2 stürzte ab („A migration from 1 to 2 was required“). Ursache: `fallbackToDestructiveMigrationOnDowngrade` nach `fallbackToDestructiveMigration` schränkt den Rückfall auf Downgrades ein. Behoben, indem nur noch `fallbackToDestructiveMigration(dropAllTables = true)` gesetzt ist; `ContentDatabaseTest` prüft jetzt Upgrade und Downgrade (der neue Upgrade-Test schlug mit dem alten Builder fehl). Bisher fiel das nicht auf, weil content.db erst jetzt eine zweite Version bekommt.
- „Abbrechen“ beim Warten beendet nur das Warten. Die Anfrage läuft weiter, weil sie bezahlt ist und zum Tageslimit zählt; sie steht im Anfrageprotokoll und landet bei bestandener Prüfung im Archiv. Neue Geschichte während einer solchen Anfrage wartet auf dieselbe.
- Netzstatus über `NetworkStatus`/`AndroidNetworkStatus` (ConnectivityManager). `ACCESS_NETWORK_STATE` bringt WorkManager schon ins zusammengeführte Manifest, `AndroidManifest.xml` ist unverändert.
- Eigene Wörter zählen für Freischaltung und Zielwörter noch nicht, wie bei den Lückensätzen (SG-88).
- Der Sprachhinweis im Lesebereich ist die bestehende Komponente `SpeechHint` mit dem Text „Bis dahin geht das Training ohne Ton weiter“, wie auf dem Startbildschirm. Für „Lesen“ nicht ganz passend, aber gleich wie dort; nicht geändert.
- Lint: einzige neue Warnung PluralsCandidate für `reading_locked_words` (Zahl ab 150 bzw. „du kennst 4“, kein Singular nötig); die übrigen Warnungen gab es schon vorher.

Emulator (Pixel_8_API_35, Debug-Build mit FakeAiClient, kein echter Key), Screenshots unter captures/sg-80/:
- 01 Start mit „Lesen“; die Lerner-DB des Emulators wurde von 6 auf 7 migriert.
- 02 gesperrt: Fortschritt „du kennst 4“ und fehlende Einheiten, ohne Anfrage.
- Für die Freischaltung wurden im Emulator 160 Einträge auf Stufe 2 und die vier Einheiten per sqlite3 gesetzt, danach wurde der vorherige Stand der Lerner-DB wiederhergestellt.
- 03 frei, 04 neue Geschichte (vom Fake, Prüfung bestanden), 05 Wortkarte (ser → sein aus dem Lexikon), 06 Übersetzung, 07/08 Fragen mit Auswertung, 09 Archiv.
- 10 ohne Netz: „Neue Geschichte“ mit Grund deaktiviert, Archiv lesbar; 11/12 Melden mit Grund, Geschichte verschwindet.
- In der DB geprüft: reading_unlock, story_reading (aktive Zeit, Ende, Übersetzungen), story_word_tap (es-000005, Zielwort), story_answer (Antwortzeit), ai_report (SOLUTION_WRONG, Inhalt als JSON), ai_request STORY/ON_DEMAND/SUCCESS; entry_progress unverändert.
- Sprachausgabe: Die spanische Stimme fehlt im Emulator, der Hinweis erscheint; Vorlesen ist über FakeSpeechOutput in den ViewModel-Tests abgedeckt.

DoD:
- #1–#3 `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint` grün (22.12.2026, nach dem letzten Code-Stand).
- #4 Emulator wie oben.
- #6 Diff ohne private Daten geprüft; nur Fake-Keys in Tests.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Neuer Bereich „Lesen“ (doc-12 I3, I8.3, I11.2):
- Freischaltung nach I3.6 (150 bekannte Wörter und die vier Präsens-Einheiten aus `LanguageModule.readingUnlockUnits`), einmal gespeichert; vorher Fortschritt ohne Anfrage.
- „Neue Geschichte“ erzeugt über `AiService` eine Geschichte nach I5 mit Zielwörtern (ab Stufe 2, niedrigste Abrufwahrscheinlichkeit, nicht aus den letzten 3 Geschichten), prüft sie mit `AiContentChecker.checkStory`, versucht es bei Ablehnung einmal neu und protokolliert jede gesendete Anfrage mit allen Gründen. Unter 300 bekannten Wörtern sind Geschichten kürzer. Ohne Key, mit abgelehntem Key, ohne Netz oder am Tageslimit ist die Schaltfläche mit Grund deaktiviert.
- Lesen: Wörter antippen (Lexikon vor Glossar, mit Grundform, Bedeutung und Form), Übersetzung je Satz, Satz und ganze Geschichte vorlesen, freiwillige Verständnisfragen ohne Wirkung auf Lernstand und FSRS.
- Archiv der letzten 20 Geschichten in `content.db` (Version 2), offline lesbar; Melden mit optionalem Grund entfernt die Geschichte und speichert die Meldung.
- Lerner-DB Version 7 mit echter Migration: Freischaltung, Öffnungen mit aktiver Lesezeit, Antippen, Antworten und Meldungen (`ai_report`, auch für SG-79).
- Nebenbei behoben: Das Upgrade der Inhalts-DB stürzte ab, weil der destruktive Rückfall nur für Downgrades galt; Test für Upgrade und Downgrade ergänzt.
- Doku: doc-12 I3.7 (Umsetzung), doc-3 E7, CLAUDE.md, CHANGELOG.
- Geprüft: Build, alle Unit-Tests, spotless, lint, Emulator mit dem Fake (Screenshots unter captures/sg-80/).
<!-- SECTION:FINAL_SUMMARY:END -->
