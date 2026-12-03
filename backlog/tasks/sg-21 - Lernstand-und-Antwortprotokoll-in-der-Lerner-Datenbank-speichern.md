---
id: SG-21
title: Lernstand und Antwortprotokoll in der Lerner-Datenbank speichern
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-02T18:36:52Z'
updated_date: '2026-12-03T18:20:58Z'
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
- [ ] #1 Die Lerner-DB speichert pro Eintrags-ID FSRS-Stand, Leiterstufe und Status, ohne Lexikon-Inhalte
- [ ] #2 Jede beantwortete Übung wird protokolliert, mit mindestens Eintrags-ID, Zeitpunkt, Stufe, Ergebnis, FSRS-Bewertung und Antwortzeit
- [ ] #3 Das Room-Schema wird exportiert, Migrationen sind mit einem Migrationstest abgesichert, eine destruktive Migration ist ausgeschlossen
- [ ] #4 Die Lerner-DB ist im Auto Backup enthalten (Regeln für Android 12+ und ältere Variante)
- [ ] #5 doc-3 E7/E11 ist um das Antwortprotokoll ergänzt
- [ ] #6 DAO- und Repository-Zugriffe sind getestet
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [ ] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [ ] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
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
<!-- SECTION:NOTES:END -->
