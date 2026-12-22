---
id: SG-85
title: Vorgemerkte und eigene Wörter ins Training einplanen
status: Done
assignee:
  - '@codex'
created_date: '2026-12-22T07:34:22Z'
updated_date: '2026-12-22T12:11:36Z'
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
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Vormerkungen aus beiden Quellen haben Vorrang bei der Auswahl neuer Wörter. Eigene spanische Wörter durchlaufen die Übungen und Wiederholungen und erscheinen im Fortschritt. Der Offline-Test mit Wiederholung und alle Gradle-Prüfungen waren erfolgreich.
<!-- SECTION:FINAL_SUMMARY:END -->
