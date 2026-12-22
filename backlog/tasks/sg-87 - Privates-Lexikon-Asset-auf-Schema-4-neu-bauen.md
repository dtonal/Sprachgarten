---
id: SG-87
title: Privates Lexikon-Asset auf Schema 4 neu bauen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-22T11:18:11Z'
updated_date: '2026-12-22T11:45:45Z'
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

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Worktree sg-87-lexikon-schema-4 anlegen
2. Echtes Lexikon mit build_db.py --data-dir ../Sprachgarten-lexikon --version 5 neu bauen (Schema 4, P2-Prüfung gegen vorige Zieldatei)
3. Schema und Version des Assets prüfen, Debug-APK mit privatem Asset bauen, im Emulator starten und Lexikon öffnen (Screenshot)
4. Sicherung mit backup.py create erzeugen, Archiv per Drive-Connector hochladen, Größe und Freigabe prüfen
5. Gradle-Prüfungen, Task-Notizen, Abschluss, Review, PR
<!-- SECTION:PLAN:END -->
