---
id: SG-37
title: Verfügbarkeit der Stimme bei Rückkehr in die App erneut prüfen
status: To Do
assignee: []
created_date: '2026-12-05T17:45:27Z'
labels:
  - app
  - audio
milestone: m-1
dependencies:
  - SG-24
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: medium
type: feature
ordinal: 43000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die App prüft beim Start, ob für die Lernsprache eine installierte Offline-Stimme vorhanden ist (SG-24). Fehlt sie, zeigt sie einen Hinweis und sperrt die Vorlese-Knöpfe. Installiert die Person die Stimme dann in den Android-Einstellungen und kehrt in die App zurück, bleibt der Hinweis bis zum nächsten Start der App stehen, weil die gesperrten Knöpfe keine neue Prüfung auslösen.

Aufgefallen im Review von SG-24 (K10).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Kehrt die App in den Vordergrund zurück, prüft sie die Verfügbarkeit der Stimme erneut
- [ ] #2 Wurde die Stimme inzwischen installiert, verschwindet der Hinweis und die Vorlese-Knöpfe sind ohne Neustart der App bedienbar
- [ ] #3 Wird die Stimme entfernt, erscheint der Hinweis beim nächsten Zurückkehren
- [ ] #4 Gilt für alle Bildschirme mit Vorlese-Knöpfen (Startbildschirm, Trainingsbildschirme aus SG-26)
- [ ] #5 Im Emulator geprüft: Stimme bei laufender App installieren, danach ohne Neustart vorlesen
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
