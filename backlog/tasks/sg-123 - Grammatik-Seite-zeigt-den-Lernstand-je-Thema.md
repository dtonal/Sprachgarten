---
id: SG-123
title: Grammatik-Seite zeigt den Lernstand je Thema
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-29T06:19:38Z'
updated_date: '2026-12-29T08:14:25Z'
labels: []
dependencies: []
documentation:
  - backlog/docs/konzept/doc-11
priority: medium
type: enhancement
ordinal: 122000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Rückmeldung aus der Nutzung (Person A): Bei Wörtern sieht man unter „Meine Wörter“, was schon sitzt (SG-50, SG-103). Bei der Grammatik zeigt die Seite „Grammatik“ nur die freigeschalteten Themen und ihre Regeln, nicht, wie weit ein Thema ist. Zudem ist unklar, wie viele Themen parallel geübt werden und warum am Anfang häufig neue dazukommen.

Hintergrund: Jedes Thema hat bereits einen Lernstand (Stufe auf der Leiter, FSRS-Wiederholungsplanung, Zeitpunkt „sitzt“, doc-11 G8). In der Hochlaufphase kommen bis zu 2 neue Themen pro Sitzung und 4 pro Tag dazu, bis 10 freigeschaltet sind; danach höchstens 1 pro Tag und nur, wenn das zuletzt neue sitzt; bei Trefferquote unter 80 % keines (SessionRules). Das soll für die Nutzer nachvollziehbar werden.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die Seite „Grammatik“ zeigt je freigeschaltetem Thema, ob es sitzt oder noch geübt wird, und die aktuelle Stufe
- [ ] #2 Je Thema ist erkennbar, wann es wieder dran ist (z. B. heute fällig oder Datum)
- [ ] #3 Eine Übersicht nennt, wie viele Themen freigeschaltet sind und wie viele davon sitzen
- [ ] #4 Ein kurzer Hinweistext erklärt in einfachen Worten, wann neue Themen dazukommen
- [ ] #5 Logik für Status und Fälligkeit ist mit JVM-Unit-Tests abgedeckt
- [ ] #6 Im Emulator geprüft (Screenshot unter captures/), CHANGELOG.md ergänzt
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
Bestehende Lernstände und Planungsregeln prüfen. Grammatikliste um Status, Stufe, Fälligkeit, Übersicht und Freischalthinweis ergänzen. JVM-Grenzfälle testen, Changelog aktualisieren, Projektprüfungen und Emulator mit Screenshot durchführen.
<!-- SECTION:PLAN:END -->
