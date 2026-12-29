---
id: SG-143
title: Wortfamilien zeigen und neue Wörter aus bekannten erschließen
status: To Do
assignee: []
created_date: '2026-12-29T10:25:56Z'
updated_date: '2026-12-29T12:36:02Z'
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
  - >-
    backlog/docs/konzept/doc-15 -
    Sprachgarten-–-Regeln-für-das-Lesen-von-Texten-aus-Fotos.md
priority: low
type: feature
ordinal: 146000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-17 D7.2. Wer *trabajar* kennt, kann *el trabajo* und *el trabajador* erschließen. Regelmäßige Entsprechungen zum Deutschen helfen ebenso: *-tät* wird zu *-dad* (*la universidad*), *-tion* zu *-ción* (*la información*). So öffnet ein bekanntes Wort mehrere neue. Das ist besonders beim Lesen echter Texte wertvoll (doc-15).

Heute steht jedes Wort für sich. Dieser Task zeigt die Wortfamilie an zwei Stellen:
- in den Wortdetails
- beim Antippen in „Lesen“ und „Text lesen“

Außerdem nutzt er sie beim Erstkontakt: Hat ein neues Wort einen bekannten Verwandten, kann der Erstkontakt zum Erschließen werden statt zum Raten. Zum Beispiel: „Du kennst *trabajar*. Was heißt *el trabajador*?“ Ob und wie das die Regeln für den Erstkontakt ändert, stimmt der Task mit SG-139 und doc-4 R3 ab.

Braucht SG-134. Dieser Task liefert die Wortfamilien im Lexikon.

**Abschnitte:** doc-17 D7.2; doc-4 R3; doc-15 T4.2, T5.5
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die Wortdetails zeigen verwandte Einträge der Wortfamilie, bekannte zuerst
- [ ] #2 Beim Antippen in „Lesen“ und „Text lesen“ nennen die Angaben einen bekannten Verwandten, falls vorhanden
- [ ] #3 Hat ein neues Wort einen bekannten Verwandten, nennt der Erstkontakt ihn als Hinweis; die Regel steht in doc-4 R3 und ist mit SG-139 abgestimmt; per Unit-Test geprüft
- [ ] #4 Bewertung, Leiter und FSRS bleiben sonst unverändert
- [ ] #5 Im Emulator geprüft und per Screenshot belegt
- [ ] #6 CHANGELOG.md unter „Noch nicht ausgeliefert“ ergänzt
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
