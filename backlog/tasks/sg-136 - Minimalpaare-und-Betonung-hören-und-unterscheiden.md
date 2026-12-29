---
id: SG-136
title: Minimalpaare und Betonung hören und unterscheiden
status: To Do
assignee: []
created_date: '2026-12-29T10:24:14Z'
updated_date: '2026-12-29T12:35:54Z'
labels:
  - audio
  - sprachmodul
  - lernlogik
milestone: m-4
dependencies:
  - SG-128
documentation:
  - backlog/docs/konzept/doc-17 - Sprachgarten-–-Didaktischer-Ausbau.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
priority: medium
type: feature
ordinal: 139000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-17 D5.4. Im Spanischen unterscheiden einzelne Laute und die Betonung Wörter und Formen:
- *pero/perro* und *caro/carro* (r/rr)
- *papa/papá*
- *término/termino/terminó*
- *hablo/habló*

Ein Lernender, der den Unterschied nicht hört, versteht im Gespräch das falsche Wort oder die falsche Zeit. *b/v* klingen im Spanischen gleich und sind kein Minimalpaar.

Übung: „Was hast du gehört?“ Die App spielt eines von zwei bis drei Wörtern vor, der Lernende wählt. Die Paare kommen aus ähnlich aussehenden Einträgen (doc-4 R9) und aus Formtabellen (doc-11 G15). Die Paare und die Laut-Regeln liefert das Sprachmodul über `lang.api`.

Voraussetzung ist, dass die Sprachausgabe die Formen hörbar verschieden ausspricht. Das prüft der Task zuerst, im Emulator und mit dem Entwickler auf dem Gerät von Person A.

Braucht SG-128. Dieser Task liefert Ort, Lernstand und Dosierung der Hörübungen.

**Abschnitte:** doc-17 D5.4; doc-4 R9; doc-11 G15; doc-8 S2, S4
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Vor der Umsetzung ist geprüft und in den Notizen festgehalten, ob die Sprachausgabe r/rr und die Betonung bei Formpaaren wie hablo/habló hörbar unterscheidet; Paare ohne hörbaren Unterschied werden nicht verwendet
- [ ] #2 Die Übung spielt ein Wort vor und bietet zwei bis drei Wahlmöglichkeiten, die sich nur in einem Laut oder der Betonung unterscheiden
- [ ] #3 Das Sprachmodul liefert die Paare; b/v und andere gleich klingende Schreibungen kommen nicht als Paar vor; per Unit-Test geprüft
- [ ] #4 Es kommen nur Wörter und Formen vor, die der Lernende kennt
- [ ] #5 Einbau, Lernstand und Verhalten bei „Ohne Ton“ folgen SG-128
- [ ] #6 doc-4 bzw. doc-8 beschreiben die Übung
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
