---
id: SG-63
title: Freischaltung von Grammatik-Einheiten in die Sitzungsplanung einbauen
status: To Do
assignee: []
created_date: '2026-12-18T07:04:36Z'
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
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Auswahl der nächsten Einheit und die Bedingungen aus doc-11 G13.1 bis G13.3 sind in core.session umgesetzt und mit JVM-Unit-Tests abgedeckt
- [ ] #2 Einheiten sind in Planung, Wiederholung nach falsch und Vorziehen eingebaut (doc-11 G13.4, doc-8 S2, S5, S7) und getestet
- [ ] #3 Die Konfigurationswerte aus doc-11 G17 für core.session stehen in SessionRules, sessionRulesVersion ist erhöht, Sitzungsdaten und Zusammenfassung sind ergänzt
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
