---
id: SG-146
title: Gradle-Build-Cache zwischen Worktrees wirksam machen und Speicher erhöhen
status: To Do
assignee: []
created_date: '2026-12-29T10:43:36Z'
updated_date: '2026-12-29T10:45:00Z'
labels: []
milestone: m-5
dependencies: []
priority: high
type: chore
ordinal: 149000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
CLAUDE.md sagt, Gradle-Daemon und Build-Cache würden zwischen den Worktrees geteilt. In `gradle.properties` fehlt aber `org.gradle.caching=true`, deshalb wird der Build-Cache gar nicht genutzt. Jeder neue Task-Worktree baut beim ersten Mal alles neu, und die CI nutzt den Cache auch nicht. Bei vielen parallelen Tasks kostet das jedes Mal Minuten. Die Daemon-JVM hat außerdem nur `-Xmx2048m`. Für KSP, Hilt, Room und Lint ist das knapp, und es führt zu langsamen Läufen oder Abbrüchen wegen Speichermangel.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Der Build-Cache ist eingeschaltet, und ein zweiter Worktree auf demselben Stand holt beim ersten `assembleDebug` Ergebnisse aus dem Cache (FROM-CACHE in der Build-Ausgabe belegt)
- [ ] #2 Paralleles Bauen und ein angemessener Speicher für Gradle- und Kotlin-Daemon sind gesetzt und in den Task-Notizen begründet
- [ ] #3 Die Laufzeit des ersten Builds in einem frischen Worktree ist vorher und nachher gemessen und in den Notizen festgehalten
- [ ] #4 Die CI nutzt den Cache weiterhin nur lesend für PRs und bleibt grün
- [ ] #5 Die Aussage zum geteilten Build-Cache in CLAUDE.md stimmt mit der Konfiguration überein (Anpassung von CLAUDE.md ggf. als Hinweis für den Entwickler, falls Sperrliste)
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
