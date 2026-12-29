---
id: SG-132
title: Zahlen, Uhrzeit und Datum hören und schreiben üben
status: To Do
assignee: []
created_date: '2026-12-29T10:23:11Z'
updated_date: '2026-12-29T12:35:49Z'
labels:
  - sprachmodul
  - audio
  - ui
milestone: m-4
dependencies: []
documentation:
  - backlog/docs/konzept/doc-17 - Sprachgarten-–-Didaktischer-Ausbau.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
priority: medium
type: feature
ordinal: 135000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-17 D8.1. Gehörte Zahlen sind für Lernende besonders schwer, weil sie schnell gesprochen werden und lang sind (*setecientos cuarenta y tres*). Im Alltag braucht man sie ständig: Preise, Uhrzeiten, Telefonnummern, Daten. Das Lexikon enthält einzelne Zahlwörter, aber keine Übung, die beliebige Zahlen abfragt.

Die Aufgaben erzeugt die App selbst, unbegrenzt und offline. Gelernt wird in Stufen:
- 0 bis 20
- bis 100
- bis 1000
- große Zahlen
- Uhrzeit
- Datum
- Preise

Geübt wird in zwei Richtungen: eine Zahl hören und als Ziffern tippen, oder Ziffern sehen und auf Spanisch tippen.

Der Ort ist ein eigener Bereich außerhalb der Sitzung, ohne Lernstand, wie die Foto-Lektion (doc-13). Zahlen sind keine Lexikon-Einträge, und das Zeitbudget der Sitzung bleibt beim Training (doc-8).

Die Zahlwörter und die Formen von Uhrzeit und Datum liefert das Sprachmodul über `lang.api`, denn der Kern bleibt sprachunabhängig. Spanische Besonderheiten:
- *uno/un/una*
- *veintiuno* bis *veintinueve* als ein Wort, mit Akzent bei *veintidós*, *veintitrés*, *veintiséis*
- *cien/ciento*
- *quinientos*, *setecientos*, *novecientos*
- feminine Hunderter (*doscientas*)
- *mil* ohne *un*
- *un millón de*
- *es la una* gegenüber *son las dos*
- *y cuarto*, *y media*, *menos cuarto*

**Abschnitte:** doc-17 D8.1; doc-4 R6; doc-8 S1; doc-13 P10.1
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Vom Startbildschirm aus öffnet sich ein Bereich „Zahlen“ mit den Stufen 0–20, bis 100, bis 1000, große Zahlen, Uhrzeit, Datum und Preise
- [ ] #2 Jede Stufe bietet „Hören und als Ziffern tippen“ und „Ziffern sehen und auf Spanisch tippen“
- [ ] #3 Das Sprachmodul erzeugt Zahlwörter, Uhrzeiten und Daten; per Unit-Test für die Sonderfälle aus der Beschreibung geprüft, mindestens 0, 1, 16, 21, 22, 100, 101, 500, 700, 900, 1000, 2000, 1 000 000
- [ ] #4 Getippte Zahlwörter werden nach doc-4 R6 bewertet; gleichwertige Formen (z. B. maskuline und feminine Hunderter, wo beide passen) gelten als richtig
- [ ] #5 Eine Runde hat eine feste Zahl Aufgaben und zeigt am Ende, welche falsch waren; es gibt keinen Lernstand, keine Punkte und kein Zeitlimit
- [ ] #6 Der Bereich läuft offline; ohne Stimme entfällt die Hörrichtung mit kurzem Grund
- [ ] #7 Der Kern kennt keine spanischen Zahlwörter; der ArchitectureTest ist grün
- [ ] #8 doc-17 D8.1 ist um die getroffenen Festlegungen ergänzt
- [ ] #9 Im Emulator für beide Richtungen geprüft und per Screenshot belegt
- [ ] #10 CHANGELOG.md unter „Noch nicht ausgeliefert“ ergänzt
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
