---
id: SG-135
title: 'Kollokationen üben: Welches Wort passt zu welchem?'
status: To Do
assignee: []
created_date: '2026-12-29T10:24:11Z'
updated_date: '2026-12-29T12:35:53Z'
labels:
  - lernlogik
  - ui
milestone: m-4
dependencies:
  - SG-134
documentation:
  - backlog/docs/konzept/doc-17 - Sprachgarten-–-Didaktischer-Ausbau.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
priority: medium
type: feature
ordinal: 138000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-17 D7.1. Stufe 1 bis 3 üben Wortgleichungen nach dem Muster „Deutsch = Spanisch“. In gesprochener Sprache sind aber feste Verbindungen häufig und für Deutschsprachige schwer: Auf Deutsch trifft man eine Entscheidung, auf Spanisch nimmt man sie (*tomar una decisión*). Ebenso *hacer la cama* und *poner la mesa*. Wer nur das Einzelwort kennt, bildet falsche Verbindungen.

Übung: „Welches Verb passt?“ *___ una decisión*, zuerst als Auswahl aus vier Verben, später getippt. Die Wortleiter der Verben endet heute meist bei Stufe 3 (doc-4 R2). doc-17 empfiehlt die Übung deshalb als Variante der Stufe 4 für Verben, gewertet für das Verb. Die Entscheidung trifft dieser Task mit dem Entwickler und hält sie in doc-4 fest.

Braucht SG-134. Dieser Task liefert die Kollokationen im Lexikon.

**Abschnitte:** doc-17 D7.1; doc-4 R2 (Endstufe, Verben), R8, R9
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 doc-4 legt fest, auf welcher Stufe die Übung steht, für welchen Eintrag sie zählt und wie sie die Endstufe beeinflusst; Entscheidung des Entwicklers festgehalten
- [ ] #2 Die Übung zeigt eine Kollokation mit Lücke und ihre deutsche Entsprechung; Ablenker sind andere Verben derselben Wortart, die mit dem Nomen nicht üblich sind
- [ ] #3 Bewertung und Leiter folgen der Festlegung in doc-4; per Unit-Test geprüft
- [ ] #4 Es kommen nur Kollokationen vor, deren Wörter der Lernende kennt oder die das Zielwort sind
- [ ] #5 Antworten stehen mit eigener Übungsart im Antwortprotokoll
- [ ] #6 Im Emulator geprüft und per Screenshot belegt
- [ ] #7 CHANGELOG.md unter „Noch nicht ausgeliefert“ ergänzt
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
