---
id: SG-117
title: Eigene Wörter auf Deutsch eingeben und per KI ins Spanische übersetzen
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-28T12:30:34Z'
updated_date: '2026-12-28T12:33:01Z'
labels: []
dependencies: []
type: enhancement
ordinal: 113000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Wer nur das deutsche Wort kennt, muss die spanische Übersetzung bisher vor dem manuellen Hinzufügen selbst nachschlagen. Die KI-Ergänzung soll deshalb auch mit einer deutschen Eingabe starten können.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Im Formular für eigene Wörter lässt sich die KI-Ergänzung allein mit dem deutschen Wort starten. Die Eingaberichtung ist erkennbar.
- [ ] #2 Bei der Eingabe Haus schlägt die KI beispielsweise casa vor und ergänzt die üblichen Wortangaben. Nach dem Speichern steht casa auf der spanischen und Haus auf der deutschen Seite.
- [ ] #3 Bei unterschiedlichen Bedeutungen wie Bank als Sitzmöbel oder Geldinstitut kann der Nutzer die Bedeutung auswählen. Auch im Schnellmodus wird keine ungeklärte Bedeutung automatisch gespeichert.
- [ ] #4 Bei einer fehlgeschlagenen KI-Anfrage bleibt die Eingabe zur manuellen Ergänzung erhalten.
- [ ] #5 Spanische Eingaben funktionieren weiterhin wie bisher. Tests mit Fake-Antworten decken beide Richtungen ab.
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
Eingaberichtung im Formular und in WordAssist berücksichtigen, KI-Anfrage und Bedeutungsauswahl erweitern, beide Richtungen mit Fake und im Emulator prüfen.
<!-- SECTION:PLAN:END -->
