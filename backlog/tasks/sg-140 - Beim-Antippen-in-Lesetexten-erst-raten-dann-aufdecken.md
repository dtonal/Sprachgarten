---
id: SG-140
title: Beim Antippen in Lesetexten erst raten, dann aufdecken
status: To Do
assignee: []
created_date: '2026-12-29T10:25:00Z'
updated_date: '2026-12-29T12:35:58Z'
labels:
  - ui
milestone: m-4
dependencies: []
documentation:
  - backlog/docs/konzept/doc-17 - Sprachgarten-–-Didaktischer-Ausbau.md
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
  - >-
    backlog/docs/konzept/doc-15 -
    Sprachgarten-–-Regeln-für-das-Lesen-von-Texten-aus-Fotos.md
priority: low
type: enhancement
ordinal: 143000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-17 D8.3. Beim Lesen echter Texte ist die wichtigste Strategie, die Bedeutung eines Worts aus dem Zusammenhang zu erschließen. Heute zeigt ein Tipp auf ein Wort in „Lesen“ oder „Text lesen“ sofort die Bedeutung (doc-12 I3.3, doc-15 T4.2). Wer gleich nachschaut, übt das Erschließen nicht.

Auf Wunsch fragt die App deshalb zuerst „Was könnte es heißen?“ und deckt die Bedeutung erst beim zweiten Tippen auf. Der Lernende tippt dabei nichts ein, und nichts wird bewertet. Der Modus ist ein Schalter, damit das Nachschlagen für alle, die es eilig haben, schnell bleibt.

**Abschnitte:** doc-17 D8.3; doc-12 I3.3, I11.2; doc-15 T4.2
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 In „Lesen“ und „Text lesen“ lässt sich „Erst raten“ ein- und ausschalten; die Einstellung bleibt gespeichert
- [ ] #2 Mit „Erst raten“ hebt das erste Tippen das Wort im Satz hervor und zeigt „Was könnte es heißen?“; das zweite Tippen zeigt die Angaben wie bisher
- [ ] #3 Ohne den Schalter verhält sich das Antippen unverändert
- [ ] #4 Kein Lernstand, keine Bewertung; die Lesedaten unterscheiden aufgedeckte von nur hervorgehobenen Wörtern, falls sie Antippen schon protokollieren (doc-12 I11.2)
- [ ] #5 doc-12 I3.3 und doc-15 T4.2 beschreiben den Modus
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
