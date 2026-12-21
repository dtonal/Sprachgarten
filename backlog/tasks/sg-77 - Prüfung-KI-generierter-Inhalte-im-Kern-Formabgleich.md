---
id: SG-77
title: Prüfung KI-generierter Inhalte im Kern (Formabgleich)
status: To Do
assignee: []
created_date: '2026-12-21T19:17:37Z'
labels:
  - ki
  - lernlogik
milestone: m-2
dependencies:
  - SG-41
documentation:
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
priority: high
type: feature
ordinal: 66000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Umsetzung von doc-12 I7 (SG-41): Die App prüft jeden KI-Inhalt, bevor sie ihn speichert, und jeden KI-Lückensatz erneut vor der Anzeige. Statt die Gegenprüfung des Werkzeugs (doc-11 G12) nach Kotlin zu übertragen, gleicht der Kern jedes Wort mit dem Lexikon ab (Formabgleich).

Umfang:
- Schemaprüfung der Antworten für Lückensätze und Geschichten (I6, I7.1) als fachliches Modell, unabhängig vom HTTP-Teil aus SG-74.
- Zerlegung in Wörter über das Sprachmodul (vorhanden für das Satzpuzzle), Eigennamen und Zahlen ausgenommen (I7.2).
- Formabgleich nach I7.3: feste Wendungen zuerst, längste Form, mehrere Lesarten, bekannte Einträge, freigeschaltete Einheiten (SentenceVisibility); Ergänzung der Einheitenliste um erkannte Zellen.
- Schwellen: Lückensatz streng, Geschichte mindestens 95 % bekannt, höchstens 3 unbekannte Wörter mit Glossar (I7.3); Zielwörter der Geschichte (I7.5).
- Zielform, weitere passende Formen und Gegenform der Lückensätze (I7.4), Dubletten.
- Erneute Prüfung vor der Anzeige mit Unterscheidung „löschen“ und „nur jetzt überspringen“ (I7.6).
- Ablehnungsgründe als Aufzählung für das Anfrageprotokoll (I11.3); Werte aus I13 als benannte Konfiguration in core.learner.

Reine Fachlogik ohne Android-Abhängigkeit, ohne SG-74 umsetzbar.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die Schemaprüfung für Lückensätze und Geschichten nach doc-12 I6/I7.1 ist umgesetzt und getestet
- [ ] #2 Der Formabgleich nach I7.3 erkennt Wendungen, Formen aus mehreren Wörtern und mehrere Lesarten und prüft bekannte Einträge und freigeschaltete Einheiten
- [ ] #3 Die Schwellen für Lückensätze und Geschichten, Zielform, weitere passende Formen, Gegenform und Zielwörter sind nach I7.3–I7.5 geprüft
- [ ] #4 Die erneute Prüfung vor der Anzeige unterscheidet löschen und überspringen (I7.6)
- [ ] #5 Ablehnungsgründe und Konfigurationswerte aus I13 liegen benannt in core.learner; die Logik ist mit JVM-Unit-Tests abgedeckt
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
