---
id: SG-87
title: Privates Lexikon-Asset auf Schema 4 neu bauen
status: To Do
assignee: []
created_date: '2026-12-22T11:18:11Z'
labels:
  - lexikon
dependencies: []
priority: high
ordinal: 76000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Das private Lexikon-Asset (local.properties, sprachgarten.lexiconAssets) hat noch Room-Schema 3. Die App erwartet seit SG-62 Schema 4. Eine APK mit diesem Asset stürzt beim Öffnen des Lexikons ab (Migration 3 auf 4 fehlt). Aufgefallen bei der Emulator-Prüfung von SG-78. Vor der nächsten Auslieferung (doc-10) das echte Lexikon mit tools/lexicon/build_db.py neu bauen und die Sicherung aktualisieren.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Das private Asset hat das aktuelle Schema der Lexikon-DB und eine höhere Lexikon-Version
- [ ] #2 Eine Debug-APK mit dem privaten Asset startet im Emulator ohne Absturz
- [ ] #3 Die Sicherung in Google Drive ist aktualisiert (tools/lexicon/README.md, Abschnitt Sicherung)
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
