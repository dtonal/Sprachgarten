---
id: SG-63
title: Freischaltung von Grammatik-Einheiten in die Sitzungsplanung einbauen
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-18T07:04:36Z'
updated_date: '2026-12-21T09:52:21Z'
labels:
  - lernlogik
milestone: m-2
dependencies:
  - SG-62
documentation:
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
priority: high
type: feature
ordinal: 46200
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Nach doc-11 G13: nächste Einheit nach Progression, Voraussetzungen angekommen und Stoff vorhanden; Bedingungen für eine neue Einheit (zuletzt freigeschaltete angekommen, Trefferquote, Überlast, Tageslimit), Anlaufphase, Checks außerhalb des Limits, Position der Einführungskarte, Kontakte einer neuen Einheit, fällige Einheiten in den Wiederholungen, geschätzte Dauer, Zusammenfassung und Sitzungsdaten.

Grundvorrat (SG-66, doc-11 G13.2, G11.2): Beim Zählen des Stoffs einer Einheit gelten ihre eigenen Sätze je Einheit auch dann als sichtbar, wenn sie nur zusätzlich den Grundvorrat (es.verb.ser, es.praes.ar) voraussetzen. Ohne diese Ausnahme hätte es.satz.aussage keinen Stoff und ließe sich nie freischalten. Den Grundvorrat liefert die Umsetzung aus SG-62.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Auswahl der nächsten Einheit und die Bedingungen aus doc-11 G13.1 bis G13.3 sind in core.session umgesetzt und mit JVM-Unit-Tests abgedeckt
- [ ] #2 Einheiten sind in Planung, Wiederholung nach falsch und Vorziehen eingebaut (doc-11 G13.4, doc-8 S2, S5, S7) und getestet
- [ ] #3 Die Konfigurationswerte aus doc-11 G17 für core.session stehen in SessionRules, sessionRulesVersion ist erhöht, Sitzungsdaten und Zusammenfassung sind ergänzt
- [ ] #4 Die Zählung des Stoffs berücksichtigt die Ausnahme für den Grundvorrat (doc-11 G13.2); ein Test zeigt, dass die erste Einheit der Progression ohne freigeschaltete Einheit freischaltbar ist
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
1. Regeln aus doc-11 G13/G17 und doc-8 mit SessionStarter und Planer abgleichen. 2. Freischaltung, Grundvorrat, Tageslimit und getrennte Wort- und Einheitenzählung mit JVM-Tests umsetzen. 3. Wiederholungen, Vorziehen, Dauer, Sitzungsdaten und Zusammenfassung integrieren und SessionRules versionieren. 4. Projektprüfungen, unabhängiges Review und PR.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Hinweis aus dem Review von SG-61 (K13): SessionStarter.planningInput (answeredToday) und SessionStarter.isNewWordOfTheDay (stageBefore == null) unterscheiden noch nicht zwischen Antworten zu Wörtern und zu Einheiten. Check-Antworten haben stageBefore = null und würden als neues Wort des Tages zählen; eine Antwort zu einer Einheit mit entryId würde das Wort vom Vorziehen ausschließen. Beim Einbau der Einheiten nach unitId == null bzw. nach Anlass filtern.
<!-- SECTION:NOTES:END -->
