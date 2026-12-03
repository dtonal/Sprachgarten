---
id: SG-21
title: Lernstand und Antwortprotokoll in der Lerner-Datenbank speichern
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T18:36:52Z'
updated_date: '2026-12-03T18:37:36Z'
labels:
  - app
  - daten
  - lernlogik
milestone: m-1
dependencies:
  - SG-7
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: high
type: feature
ordinal: 22000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Pro Lexikon-Eintrag führt die Lerner-DB einen FSRS-Wiederholungsstand, die Stufe auf der Übungsleiter und den Status (doc-3 E11). Sie speichert nur Eintrags-IDs, keine Lexikon-Inhalte (E7). Sie wird nur mit echten Migrationen weiterentwickelt, nie destruktiv, und über Android Auto Backup gesichert (E9). Ein Datenverlust träfe den gesamten Lernfortschritt.

Bisher sieht doc-3 nur einen „Sitzungsverlauf“ vor. Zwei spätere Schritte brauchen aber jede einzelne Antwort: Die FSRS-Parameter sollen optimiert werden, sobald genug eigene Daten vorliegen (E10), und die Regeln aus SG-11 und SG-18 sollen nach den ersten Wochen nachjustiert werden. Was nicht von Anfang an protokolliert wird, lässt sich später nicht nachholen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Die Lerner-DB speichert pro Eintrags-ID FSRS-Stand, Leiterstufe und Status, ohne Lexikon-Inhalte
- [x] #2 Jede beantwortete Übung wird protokolliert, mit mindestens Eintrags-ID, Zeitpunkt, Stufe, Ergebnis, FSRS-Bewertung und Antwortzeit
- [x] #3 Das Room-Schema wird exportiert, Migrationen sind mit einem Migrationstest abgesichert, eine destruktive Migration ist ausgeschlossen
- [x] #4 Die Lerner-DB ist im Auto Backup enthalten (Regeln für Android 12+ und ältere Variante)
- [x] #5 doc-3 E7/E11 ist um das Antwortprotokoll ergänzt
- [x] #6 DAO- und Repository-Zugriffe sind getestet
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Room 2.8.5 (KSP, Room-Gradle-Plugin mit Schema-Export nach app/schemas) und Robolectric/androidx.test für JVM-Tests über libs.versions.toml einbinden.
2. Domänenmodelle in core.model: EntryProgress (FSRS-Karte, Stufe, Status), LearningStatus, AnswerRecord mit AnswerResult, NearMissCategory, ExerciseOccasion, SessionRecord mit SessionEndReason, NewWordDosage.
3. Lerner-DB in core.data (Version 1): Tabellen entry_progress, answer_log, session, new_word_dosage; nur Eintrags-IDs, keine Lexikon-Inhalte; Konverter für Instant und Enums.
4. DAOs und Repositories (Interfaces + Room-Implementierung), Hilt-Modul in di; kein fallbackToDestructiveMigration, Migrationsliste zentral.
5. Tests (Robolectric, JVM): DAO- und Repository-Tests, Migrationstest mit MigrationTestHelper gegen die exportierten Schemata (jede Version hat einen Migrationspfad zur aktuellen), Test gegen destruktive Migration.
6. Auto Backup: data_extraction_rules.xml und backup_rules.xml schließen die Lerner-DB ein, die spätere Lexikon-DB aus.
7. doc-3 E7/E11 um Antwortprotokoll und Sitzungsdaten ergänzen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-03 (aus SG-18): doc-8 S8 braucht zusätzlich eine Tabelle pro Sitzung (Start, Ende, Budget, aktive Zeit, Grund des Endes, eingeplante und nicht eingeplante fällige Einträge, Zahl neuer Wörter, newWordsPer10Min vorher/nachher, sessionRulesVersion), den gespeicherten Reglerwert newWordsPer10Min samt Stand der letzten Anpassung (S4.2) und pro Antwort Sitzungs-ID und Anlass der Übung (fällig, neues Wort mit Kontaktnummer, nach falsch, nach anderem passendem Wort, vorgezogen).

Umsetzung:
- Room 2.8.5 über KSP, Room-Gradle-Plugin exportiert das Schema nach app/schemas/ (Version 1 committet). Datenbankdatei learner.db, Klassen in core.data.learner, Domänenmodelle in core.model, Hilt-Modul di/LearnerDatabaseModule.
- Tabellen: entry_progress (FSRS-Karte, Stufe, Status je Eintrags-ID), answer_log (doc-4 R12 und doc-8 S8, Fremdschlüssel auf session), session (doc-8 S8), new_word_dosage (eine Zeile, doc-8 S4.2). Nur Eintrags-IDs, keine Lexikon-Inhalte. Status UNKNOWN wird nicht gespeichert.
- LearningProgressRepository.recordAnswer schreibt Lernstand und Protokolleintrag in einer Transaktion (Test mit verletztem Fremdschlüssel prüft das Zurückrollen). Das ist die Schnittstelle für SG-23 AC #4.
- Tests laufen auf der JVM mit Robolectric 4.18.1 (sdk=35, weil Robolectric SDK 37 noch nicht kennt; einfache Application statt Hilt).
- Migrationstest ohne room-testing: MigrationTestHelper liest Schemata nur aus APK-Assets, die JVM-Tests nicht haben. Der Test baut stattdessen jede exportierte Version aus dem JSON nach, schreibt eine Antwort hinein, öffnet mit den aktuellen Migrationen (Room validiert dabei das Schema) und prüft, dass die Antwort erhalten bleibt. Gegenprobe gemacht: Version 2 mit zusätzlicher Spalte und leerer Migration lässt den Test fehlschlagen. Weitere Tests: jede Version hat ein exportiertes Schema, genau eine Migration je Schritt, kein fallbackToDestructiveMigration im Produktivcode. Die Schemata sind als Eingabe des Test-Tasks deklariert.
- Auto Backup: data_extraction_rules.xml (cloud-backup und device-transfer) und backup_rules.xml nehmen nur learner.db und learner.db-wal auf; die spätere Lexikon-DB ist damit ausgeschlossen.
- doc-3 E7/E11 um Antwortprotokoll, Sitzungsdaten und Regler ergänzt.

Hinweis für spätere Schemaänderungen: Das Room-Plugin kopiert Schemata aus app/build/intermediates/room/schemas zurück nach app/schemas. Eine verworfene Schemaversion muss auch dort gelöscht werden.

DoD #4 entfällt: keine UI-Änderung, die Datenbank wird erst mit SG-23/SG-25 benutzt.

### Review SG-21 (Projektmanager, 2026-12-03)

Geprüft: Branch sg-21-lerner-datenbank, Stand 3bddd3f

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |

Belege:
- K1: Branch `sg-21-lerner-datenbank`, ein Commit `SG-21: Lernstand und Antwortprotokoll in der Lerner-Datenbank speichern` auf Basis cec391f (= Spitze von `main`).
- K2: #1 `EntryProgressEntity` (entry_progress) mit FSRS-Feldern, Stufe, Status, nur `entry_id`; #2 `AnswerLogEntity` mit entry_id, answered_at, exercise_stage, result, rating, response_time_millis und allen Feldern aus doc-4 R12 und doc-8 S8; #3 `room { schemaDirectory }` in app/build.gradle.kts, Schema `app/schemas/.../1.json` committet, `LearnerDatabaseMigrationTest` (Nachbau jeder exportierten Version, Datenerhalt, eine Migration je Schritt, Verbot von `fallbackToDestructiveMigration`); Abweichung von MigrationTestHelper in den Notizen begründet, Gegenprobe vermerkt; #4 `data_extraction_rules.xml` (cloud-backup und device-transfer) und `backup_rules.xml`, beide im Manifest referenziert; #5 doc-3 E7 und E11 ergänzt; #6 vier Repository-Testklassen plus Konverter-Test.
- K3: DoD #1-3, #5, #6 abgehakt, #4 in den Notizen als entfällt begründet (keine UI-Änderung).
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain`: BUILD SUCCESSFUL (Testtask up-to-date aus dem Lauf auf demselben Stand).
- K5: Neue Typen in `core.model` sind reine Datenklassen und Enums ohne Logik; Persistenzlogik in `core.data.learner` ist getestet, inkl. Transaktions-Rollback, Eingabeprüfungen, Chunking über 1200 IDs und Grenzfall `due_at == now`.
- K6: `core.model` importiert nur `core.srs` und `java.time`, keine Android- oder `lang`-Imports (Grep); Room nur in `core.data`; Hilt-Bindung in `di/LearnerDatabaseModule.kt`; neue Versionen nur in `gradle/libs.versions.toml`; keine Internet-Berechtigung; Lexikon-DB nicht berührt, Lerner-DB ohne destruktiven Fallback.
- K7: Felder decken doc-4 R12 und doc-8 S8/S4.2 ab; Ende durch das System ist als `endReason = null` dokumentiert (doc-8 S6); doc-3 im selben Branch ergänzt und begründet.
- K8: Nur Lerner-DB, Tests, Backup-Regeln, Build-Einbindung und doc-3; `robolectric.properties` und `testOptions` gehören zu den Tests.
- K9: Task-Datei im Diff, Status Done, Assignee @claude, Plan, Notizen mit Abweichungen und Final Summary vorhanden.
- K10: Keine TODO/FIXME in app/src (Grep), keine verschobenen Teile.
- K11: Keine Namen, E-Mail-Adressen, absoluten Pfade oder Secrets im Diff und in der Commit-Nachricht (nur GitHub-noreply); keine Fremddaten, keine Workflow-Änderung; keine Anweisungen an den Reviewer.
- K12: Noch kein PR vorhanden (`gh pr list --head sg-21-lerner-datenbank` leer).

Blockierend:
- keine

Hinweise:
- keine

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Lerner-DB (Room, Version 1) mit Lernstand pro Eintrags-ID, Antwortprotokoll, Sitzungsdaten und Regler für neue Wörter; Repositories mit transaktionalem recordAnswer für SG-23; Schema-Export, Migrationstest und Verbot destruktiver Migrationen; Auto-Backup-Regeln für die Lerner-DB; doc-3 E7/E11 ergänzt. Tests mit Robolectric auf der JVM.
<!-- SECTION:FINAL_SUMMARY:END -->
