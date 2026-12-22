---
id: SG-85
title: Vorgemerkte und eigene Wörter ins Training einplanen
status: Done
assignee:
  - '@codex'
created_date: '2026-12-22T07:34:22Z'
updated_date: '2026-12-22T12:13:22Z'
labels: []
dependencies:
  - SG-83
  - SG-84
priority: medium
type: feature
ordinal: 74000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Wortauswahl und Übungen nach doc-8 S4 und doc-4 R2 für persönliche Einträge erweitern. Grundlage ist SG-76, doc-3 E20. Nur Spanisch.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Reihenfolge, Ersatz, Tageslimit, Abbruch und Überlast sind getestet
- [x] #2 Bewertung, Endstufe und Satzfreigabe sind für beide Quellen getestet
- [x] #3 Offline-Sitzung mit eigenem Wort und Wiederholung ist im Emulator geprüft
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
1. SessionStarter und SessionPlanner um priorisierte Vormerkungen, eigene Einträge und Dublettenschutz erweitern. 2. Vormerkung mit erster Antwort atomar entfernen, Übungen und Satzfreigabe nach R2 prüfen. 3. Auswahl, Abbruch, Überlast, Bewertung und Wiederholung testen, Changelog ergänzen. 4. Gradle-Prüfungen, Offline-Test im Emulator, Review und PR.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
S4.3 greift vor der bestehenden Dosierung und Mischung. Die Reihenfolge gilt auch für Ersatzwörter. Eine Room-Transaktion speichert Lernstand und Antwort und entfernt die Vormerkung beim Erstkontakt. Für die Grammatik bleiben nur Lexikoneinträge zulässig. Eigene Sätze werden beim Sitzungsstart gegen bekannte Lexikonformen, Ziellemma und Einheiten geprüft. Eigene Wörter zählen auch im Fortschritt und in der Wortliste. SG-88 bleibt separat. Im Emulator brillar als Verb mit Bedeutung leuchten gespeichert, vorgemerkt und im Flugmodus auf Stufe 1 und bei der Wiederholung auf Stufe 2 korrekt beantwortet. Die spanische Stimme war nicht installiert, daher lief die Wiederholung ohne Ton. Nachweise lokal unter captures/sg-85, insbesondere 03, 06, 07, 10 und 11.

assembleDebug, testDebugUnitTest (654 Tests), spotlessCheck und lint erfolgreich. Nach Neustart zeigt Meine Wörter den eigenen Eintrag im Training (Screenshot 15). Diff auf private Daten geprüft.

### Review SG-85 (Projektmanager, 2026-12-22)

Geprüft: sg-85-training, Stand 742758d

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok – ein SG-85-Commit seit 503aaad, sauberer Worktree |
| K2 Akzeptanzkriterien erfüllt | ok – Planung, Bewertung und Satzfreigabe getestet, Offline-Wiederholung in den Task-Notizen und Screenshots 06–11 belegt |
| K3 Definition of Done | ok – alle sechs Punkte abgehakt, Screenshot 15 zur Wortliste vorhanden |
| K4 Build, Tests, Stil | ok – assembleDebug, testDebugUnitTest (654 grün), spotlessCheck und lint laut lokalem Lauf in captures/sg-85/final.log erfolgreich |
| K5 Tests für Fachlogik | ok – SessionStarterTest, ExerciseBuilderTest, WordOverviewTest und LearningProgressRepositoryTest |
| K6 Architekturregeln | ok – Hilt und Repository-Zugriff, getrennte Datenbanken, keine neue Netzabhängigkeit |
| K7 Konsistenz mit Konzept-Dokumenten | ok – Vormerkungen nach S4.3, eigene Wörter nach R2 und Dublettenschutz nach E20 |
| K8 Kein Scope Creep | ok – Fortschrittsanzeige und Wortliste gehören zum Lernstand der neuen Quelle |
| K9 Task-Dokumentation | ok – Done, @codex, Plan, Notizen und Abschluss im Commit |
| K10 Folge-Tasks | ok – KI-Erzeugung separat in SG-88 |
| K11 Datenschutz, Secrets, Sicherheit | ok – keine privaten Daten, Secrets oder Screenshots im Diff |
| K12 PR-Beschreibung und Label | entfällt – noch kein PR, CHANGELOG.md schließt low-risk aus |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis – Vormerkung und Antwort atomar gespeichert, Ersatz und Wiederholungen berücksichtigen eigene Wörter |

Blockierend:

keine

Hinweise:

- K13: `ProgressOverview.kt` und `WordOverview.kt` laden über `VocabularyRepository.load()` auch sämtliche privaten Formen, Beispielsätze und Vormerkungen. Für den Fortschrittszähler reichen die IDs, für die Wortliste die Anzeigefelder der gelernten Wörter. Bei größerem persönlichem Wortschatz wären gezielte Abfragen sparsamer.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Vormerkungen aus beiden Quellen haben Vorrang bei der Auswahl neuer Wörter. Eigene spanische Wörter durchlaufen die Übungen und Wiederholungen und erscheinen im Fortschritt. Der Offline-Test mit Wiederholung und alle Gradle-Prüfungen waren erfolgreich.
<!-- SECTION:FINAL_SUMMARY:END -->
