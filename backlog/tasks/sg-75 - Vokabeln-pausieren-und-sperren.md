---
id: SG-75
title: Vokabeln pausieren und sperren
status: Done
assignee:
  - '@claude'
created_date: '2026-12-21T18:37:39Z'
updated_date: '2026-12-23T08:16:05Z'
labels: []
dependencies: []
priority: medium
type: feature
ordinal: 64000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Wunsch des Entwicklers: Als Nutzer möchte ich sagen können, dass ich eine bestimmte Vokabel erst mal nicht mehr lernen möchte (pausieren) oder dass sie ganz blockiert wird (sperren).

Ausgangslage:
- Die Lerner-DB kennt schon den Status *ignoriert* (doc-3 E11). Laut doc-4 ist er im MVP reserviert: Kein Eintrag wird automatisch ignoriert, es gibt keine Bedienung, ignorierte Einträge werden nie eingeplant. *Sperren* lässt sich darauf abbilden.
- *Pausieren* gibt es noch nicht. Zu klären: Pause ohne Ende oder bis zu einem Datum; was mit dem Stand in Leiter und FSRS passiert, wenn die Pause endet (z. B. fällig sofort, Intervall neu, Stufe bleibt); ob pausierte Wörter in der Dosierung neuer Wörter (doc-8) als Lücke gelten, die nachrückt.

Umfang:
- Regeln in doc-4 (Status, Übergänge, Rückkehr aus Pause und Sperre) und ggf. doc-8 (Dosierung) ergänzen.
- Bedienung: während einer Übung (z. B. Menü an der Karte) und in einer Liste der pausierten und gesperrten Wörter, aus der man sie zurückholen kann.
- Speicherung nur in der Lerner-DB über die Eintrags-ID; Migration, falls ein neuer Status oder ein Datum nötig ist (nie destruktiv).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 doc-4 (und falls nötig doc-8) legt Pausieren und Sperren fest: Wirkung auf Einplanung, Leiter, FSRS und Dosierung neuer Wörter sowie die Rückkehr
- [x] #2 Ein Wort lässt sich während einer Übung pausieren oder sperren; es erscheint danach nicht mehr in Sitzungen
- [x] #3 Eine Liste zeigt pausierte und gesperrte Wörter; von dort lassen sie sich wieder ins Training holen
- [x] #4 Der Zustand liegt nur in der Lerner-DB über die Eintrags-ID, mit echter Migration; Fachlogik ist mit Unit-Tests abgedeckt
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
Entscheidungen des Entwicklers (23.12.2026):
- Pause mit wählbarer Dauer (1 Woche, 1 Monat, 3 Monate), danach kommt das Wort von selbst zurück; vorzeitig über die Liste.
- Rückkehr ändert nichts: Stufe und FSRS-Stand bleiben, ein überfälliges Wort kommt über seine niedrige Abrufwahrscheinlichkeit früh dran.
- Bedienung im Training (Menü an der Karte) und in der Wörter-Übersicht (Filter Pausiert/Gesperrt, Zurückholen).
- Pause und Sperre gelten nur fürs Vokabeltraining (Wiederholung, Vorziehen, neue Wörter, Vormerkungen). Geschichten, Lesen, Grammatik-Einheiten bleiben unberührt.

Umsetzung:
1. doc-4 R5 um Pausieren/Sperren ergänzen (eigene Markierung neben dem Status, kein neuer Status; "ignoriert" bleibt reserviert), doc-8 S2.1, S4.3 (Lücke rückt nach), S9 (pauseDurationsDays, sessionRulesVersion 4).
2. core.model: EntryHold (entryId, kind PAUSED/BLOCKED, since, until?) mit isActive(now).
3. Lerner-DB: Tabelle entry_hold, DAO, EntryHoldRepository, Migration 8->9 (nur CREATE TABLE), Schema 9 exportieren, Migrationstest.
4. SessionStarter: aktive Sperren/Pausen aus Wiederholungen, Vorziehen und neuen Wörtern ausnehmen; Grammatik-Planung sieht weiter alle gelernten Wörter.
5. TrainingSession.hold(entryId): aktuelle Übung und ausstehende Wiederholungen des Worts entfallen; beim ersten Kontakt rückt ein Reservewort nach (wie S4.4).
6. GapSentenceCandidates: keine KI-Lückensätze für gesperrte/pausierte Wörter.
7. UI: Menü im Training (Pausieren 1 Woche/1 Monat/3 Monate, Sperren), Wörter-Übersicht mit Filtern Pausiert/Gesperrt und Zurückholen.
8. Unit-Tests (Fachlogik, Planung, Session, Repository, Migration), Emulator-Prüfung mit Screenshots, CHANGELOG.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung (23.12.2026):
- Entscheidung Speicherung: eigene Tabelle `entry_hold` (Eintrags-ID, Art PAUSED/BLOCKED, Beginn, Ende) statt Status IGNORED. Grund: auch Wörter ohne Lernstand (erster Kontakt) müssen sich sperren lassen, und Stufe, FSRS-Stand und Status bleiben so unangetastet. IGNORED bleibt reserviert (doc-4 R5).
- Lerner-DB Version 9, Migration 8->9 legt nur die Tabelle an; Schema 9 exportiert, Migrationstest deckt alle Versionen ab.
- Pause endet am Beginn des Lerntags nach der gewählten Dauer (7/30/90 Tage, `pauseDurationsDays`), `sessionRulesVersion` 4. `rulesVersion` bleibt 5, die Bewertung ändert sich nicht.
- Planung (`SessionStarter`) nimmt gehaltene Wörter aus Fälligen, Vorziehen und neuen Wörtern samt Vormerkungen; die Grammatik-Planung sieht sie weiter als bekannt. `TrainingSession.hold` lässt die offene Übung und Wiederholungen entfallen; beim ersten Kontakt rückt ein Reservewort nach (doc-8 S2.3).
- `GapSentenceGenerator` erzeugt keine KI-Lückensätze für gehaltene Wörter (doc-12 I4.2). Geschichten, Lesen und Grammatik bleiben unberührt (Wunsch des Entwicklers).
- UI: Menü ⋮ in der Übung (vor und nach der Antwort), Wörter-Übersicht mit Filtern „Pausiert“/„Gesperrt“, Rückkehrdatum und „Zurückholen“.
- Doku: doc-4 R5.1, doc-8 S2.1/S2.3/S9, doc-3 E7, doc-12 I4.2, CLAUDE.md (Inhalt der Lerner-DB), CHANGELOG.

Prüfung:
- assembleDebug, testDebugUnitTest (784 Tests), spotlessCheck, lint grün.
- Neue Tests: WordHoldsTest, EntryHoldRepositoryTest (Room), TrainingSessionTest (4), SessionStarterTest (2), WordOverviewTest, WordsViewModelTest, TrainingViewModelTest (2), GapSentenceGeneratorTest.
- Emulator (Pixel_8_API_35, Debug-Build; alte App mit anderer Signatur nach Rückfrage deinstalliert): Menü geöffnet, „de“ vor der Antwort gesperrt (nächste Übung folgt sofort), „que“ nach falscher Antwort 1 Woche pausiert, Liste zeigt beide mit „gesperrt“ bzw. „zurück am 30.12.2026“, Zurückholen setzt „que“ wieder auf „im Training“, neue Sitzung zeigt „que“ wieder und „de“ nicht. Dabei gefunden und behoben: Datum erschien in Gerätesprache (englisch), jetzt festes deutsches Format aus strings.xml. Screenshots in captures/sg-75/01–10.

DoD #6: Diff ohne private Informationen oder Secrets geprüft.
Label low-risk: nein (Migration mit Schema-Datei unter app/schemas/ und CLAUDE.md geändert).
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Wörter lassen sich im Training pausieren (1 Woche, 1 Monat, 3 Monate) oder sperren und unter „Meine Wörter“ zurückholen. Die Markierung liegt in einer neuen Tabelle der Lerner-DB (Version 9, nur hinzugefügt) über die Eintrags-ID und lässt Stufe, FSRS-Stand und Status unverändert; ein zurückkehrendes Wort ist so fällig, wie FSRS es vorsieht. Pause und Sperre wirken nur aufs Vokabeltraining (Wiederholung, Vorziehen, neue Wörter, Vormerkungen, KI-Lückensätze); ein gesperrtes neues Wort macht Platz für das nächste. Regeln in doc-4 R5.1 und doc-8 S2.3, Unit-Tests für Fachlogik, Planung, Sitzung, Datenbank und ViewModels, im Emulator geprüft.
<!-- SECTION:FINAL_SUMMARY:END -->
