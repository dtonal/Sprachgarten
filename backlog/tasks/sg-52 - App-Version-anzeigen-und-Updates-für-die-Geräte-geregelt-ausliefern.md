---
id: SG-52
title: App-Version anzeigen und Updates für die Geräte geregelt ausliefern
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-17T08:10:28Z'
updated_date: '2026-12-17T08:13:02Z'
labels:
  - release
  - ui
  - daten
milestone: m-1
dependencies: []
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: medium
type: enhancement
ordinal: 51000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Rückfrage des Entwicklers nach SG-46: Auf den Geräten ist nicht erkennbar, welche App-Version läuft und was sich seit der letzten geändert hat. versionCode 2 / versionName 1.1 wurden einmal in SG-28 von Hand gesetzt; seitdem hat kein Task sie erhöht, die App zeigt keine Version an und es gibt keinen Änderungsverlauf.

Ziel: Jede APK, die auf ein Gerät geht, hat eine eindeutige, sichtbare Version und einen kurzen Eintrag, was sich geändert hat. Vor jeder Auslieferung wird geprüft, ob die Änderung mit dem vorhandenen Datenstand auf dem Gerät verträglich ist oder ob etwas migriert werden muss.

Zu prüfen ist dabei mindestens:
- Lerner-DB: Schemaänderung nur mit echter Room-Migration und Migrationstest (doc-3, nie destruktiv).
- Lexikon: Wird die Lexikon-DB ersetzt, bleiben alle Eintrags-IDs mit Lernstand gültig oder sind als veraltet mit Nachfolger geführt (deprecated_entry); sonst verwaister Lernstand.
- Lernregeln: Ändert eine neue rulesVersion die Bedeutung gespeicherter Werte (z. B. Endstufe oder maxStage für Verben nach SG-48), wird festgelegt, wie vorhandener Lernstand behandelt wird.
- Sonstige gespeicherte Einstellungen, falls vorhanden.

Wo die Version angezeigt wird (z. B. Startbildschirm oder Quellen und Lizenzen) und ob der Änderungsverlauf in der App, als CHANGELOG.md oder beides geführt wird, entscheidet der Task.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die App zeigt App-Version (versionName und versionCode) und Lexikon-Version an; die Texte stehen in strings.xml
- [ ] #2 Es gibt einen Änderungsverlauf je ausgelieferter Version, in dem auf dem Gerät spürbare Änderungen verständlich beschrieben sind
- [ ] #3 Ein dokumentierter Ablauf für eine neue Geräte-APK legt fest: versionCode und versionName erhöhen, Änderungsverlauf ergänzen, Release-Build signiert bauen und installieren
- [ ] #4 Der Ablauf enthält eine Prüfliste zur Verträglichkeit mit dem Datenstand: Schema der Lerner-DB mit Migration und Migrationstest, Stabilität der Eintrags-IDs bei neuem Lexikon, Auswirkung einer neuen rulesVersion auf gespeicherten Lernstand
- [ ] #5 Die Prüfliste ist einmal auf die Änderungen seit versionCode 2 angewendet und das Ergebnis in den Notizen festgehalten
- [ ] #6 Eine automatische Prüfung (Test oder Build-Schritt) schlägt fehl, wenn eine Eintrags-ID des bisherigen Lexikons im neuen weder vorkommt noch als veraltet geführt ist, oder es ist begründet, warum sie entfällt
- [ ] #7 Im Emulator ist die Versionsanzeige geprüft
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
1. Versionsanzeige: Abschnitt 'Über die App' oben im Bildschirm Quellen und Lizenzen (versionName, versionCode, Lexikon-Version), Texte in strings.xml, Version über PackageManager in core.data
2. Änderungsverlauf als CHANGELOG.md im Repo, Einträge für 1.0, 1.1 und 1.2 in verständlicher Sprache
3. Ablauf für eine neue Geräte-APK mit Prüfliste zur Datenverträglichkeit als Dokument unter backlog/docs/workflow/, Verweis in CLAUDE.md
4. Automatische ID-Prüfung: Regel P2 in build_db.py prüft gegen die vorige Lexikon-Datei; zusätzlich Option, gegen die ausgelieferte Lexikon-Datei zu prüfen, mit Tests
5. versionCode 3 / versionName 1.2, Prüfliste auf Änderungen seit versionCode 2 anwenden, Ergebnis in Notizen
6. Build, Tests, Lint, Emulator
<!-- SECTION:PLAN:END -->
