---
id: SG-104
title: Hell- und Dunkelmodus in der App umschalten
status: To Do
assignee: []
created_date: '2026-12-27T18:53:36Z'
labels: []
dependencies: []
references:
  - >-
    backlog/tasks/sg-42 -
    Bestehende-Bildschirme-im-Stil-eines-Sprachgartens-gestalten.md
priority: medium
type: feature
ordinal: 99000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die App folgt bisher nur der Systemeinstellung des Geräts. Steht das Gerät auf dunkel, erscheint auch die App mit dunklem Hintergrund, und eine eigene Einstellung dafür gibt es nicht. Beim Lernen strengt der dunkle Hintergrund die Augen an. Man soll in der App selbst zwischen hellem und dunklem Erscheinungsbild wählen können, unabhängig davon, wie das restliche Gerät eingestellt ist.

Kontext: Das Farbschema mit heller und dunkler Variante stammt aus SG-42 (Gestaltung im Stil eines Sprachgartens). Beide Varianten gibt es also schon, es fehlt nur die Wahl in der App.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 In der App lässt sich das Erscheinungsbild zwischen „System“, „Hell“ und „Dunkel“ wählen
- [ ] #2 „System“ ist voreingestellt und verhält sich wie bisher (folgt der Geräteeinstellung)
- [ ] #3 Bei „Hell“ oder „Dunkel“ zeigt die App dieses Erscheinungsbild unabhängig von der Geräteeinstellung
- [ ] #4 Die Wahl wirkt sofort ohne Neustart der App und bleibt nach einem Neustart erhalten
- [ ] #5 Alle Bildschirme sind in beiden Modi gut lesbar (Kontrast von Text, Kacheln und Bedienelementen im Emulator geprüft, Screenshots beider Modi als Nachweis)
- [ ] #6 Die gespeicherte Wahl wird mit Unit-Tests geprüft (Voreinstellung, Speichern, Wiederherstellen)
- [ ] #7 CHANGELOG.md ist unter „Noch nicht ausgeliefert“ ergänzt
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
