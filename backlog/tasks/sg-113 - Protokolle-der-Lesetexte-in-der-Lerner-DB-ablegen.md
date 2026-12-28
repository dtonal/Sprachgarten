---
id: SG-113
title: Protokolle der Lesetexte in der Lerner-DB ablegen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-28T10:23:03Z'
updated_date: '2026-12-28T12:06:06Z'
labels:
  - ki
  - lernlogik
  - daten
milestone: m-2
dependencies:
  - SG-97
documentation:
  - >-
    backlog/docs/konzept/doc-15 -
    Sprachgarten-–-Regeln-für-das-Lesen-von-Texten-aus-Fotos.md
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
priority: medium
type: feature
ordinal: 109000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Lerner-DB-Migration für den Modus „Text lesen“ (doc-15 T9): Zählwerte der Anfragen (T9.1), Lesedaten mit Öffnungen, angetippten Wörtern ohne Form und Aktionen (T9.2), neue Arten der Meldungen (T9.3). Nur neue Tabellen, echte Migration mit Migrationstest, keine Wortinhalte. Berührt die Sperrliste (Schema der Lerner-DB), den PR merged der Entwickler.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die Lerner-DB bekommt mit einer echten Migration die Tabellen für Anfrage-Zählwerte, Öffnungen, angetippte Wörter und Aktionen nach doc-15 T9.1 und T9.2, geprüft durch einen Migrationstest
- [ ] #2 Angetippte Wörter und Aktionen stehen nur mit Eintrags-ID, Glossar-Nummer oder ohne Angabe in der Lerner-DB, ohne Form und ohne Text
- [ ] #3 ai_report kennt die Meldungsarten für Satz und Lesetext (T9.3)
- [ ] #4 Repositories zum Schreiben und Lesen der Protokolle sind getestet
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
1. Bestehende Lerner-DB (Schema, Migrationen, ai_request/ai_report, Story-Lesedaten) ansehen
2. Neue Entities: Zählwerte je Anfrage (T9.1), Öffnungen, angetippte Wörter, Aktionen (T9.2); neue ReportKinds für Satz und Lesetext (T9.3)
3. Migration N->N+1 mit exportiertem Schema und Migrationstest
4. Repository zum Schreiben/Lesen der Protokolle mit Tests
5. Build, Tests, spotless, lint; Task abschließen, Review, PR (ohne low-risk)
<!-- SECTION:PLAN:END -->
