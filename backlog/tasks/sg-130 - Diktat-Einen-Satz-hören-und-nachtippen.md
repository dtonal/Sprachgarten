---
id: SG-130
title: 'Diktat: Einen Satz hören und nachtippen'
status: To Do
assignee: []
created_date: '2026-12-29T10:22:18Z'
updated_date: '2026-12-29T12:35:47Z'
labels:
  - lernlogik
  - audio
  - ui
milestone: m-4
dependencies:
  - SG-128
documentation:
  - backlog/docs/konzept/doc-17 - Sprachgarten-–-Didaktischer-Ausbau.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
priority: high
type: feature
ordinal: 133000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-17 D5.3. Beim Diktat hört der Lernende einen Satz und tippt ihn nach. Das übt zwei Dinge, die die App heute nicht trainiert:
- die Zuordnung von Laut und Schrift, etwa stummes *h*, *ll/y*, *c/z/s* und *b/v*
- das Erkennen von Wortgrenzen im Redefluss

Für das Ziel „Gespräche führen“ (doc-2 Abschnitt 2) ist das zentral. Der Stoff sind die Beispielsätze aus dem Lexikon und der Satzvorrat. Bewertet wird offline, Wort für Wort, mit der Normalisierung aus doc-4 R6.1.

Braucht SG-128. Dieser Task liefert die Regeln für Ort, Lernstand, die Toleranz beim Diktat (Akzente, Tippfehler, Satzzeichen, Zahlen), die Höchstlänge der Sätze und die Dosierung.

**Abschnitte:** doc-17 D5.3; doc-4 R6.1, R6.3, R12; doc-8 S1, S2; doc-2 Abschnitt 2
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die Übung spielt einen Satz nur als Audio und nimmt die getippte Fassung entgegen; der Satz lässt sich wiederholen und langsamer abspielen
- [ ] #2 Bewertet wird Wort für Wort nach der Normalisierung aus doc-4 R6.1 und der Toleranz aus SG-128; per Unit-Test mit fehlenden, überzähligen und vertauschten Wörtern geprüft
- [ ] #3 Die Rückmeldung zeigt den Originalsatz und markiert falsche, fehlende und überzählige Wörter, auch für den Bildschirmleser
- [ ] #4 Einbau, Lernstand, Satzauswahl und Verhalten bei „Ohne Ton“ folgen SG-128
- [ ] #5 Antworten stehen mit eigener Übungsart und den Abweichungen je Wort im Antwortprotokoll (doc-4 R12)
- [ ] #6 doc-4 und doc-8 beschreiben die Übung
- [ ] #7 Im Emulator geprüft und per Screenshot belegt
- [ ] #8 CHANGELOG.md unter „Noch nicht ausgeliefert“ ergänzt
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
