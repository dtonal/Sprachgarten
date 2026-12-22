---
id: SG-86
title: Eigene Vokabeln auf Wunsch per KI vervollständigen
status: To Do
assignee: []
created_date: '2026-12-22T07:34:28Z'
labels: []
dependencies:
  - SG-84
  - SG-74
  - SG-77
priority: medium
type: feature
ordinal: 75000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Vorschläge im Eingabeformular über core.ai anbieten. Manuelle Eingabe bleibt unabhängig nutzbar. Grundlage ist SG-76, doc-3 E20. Nur Spanisch.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Datenvorschau und ausdrückliche Freigabe je Anfrage sind umgesetzt
- [ ] #2 Antwortprüfung und feldweise Übernahme einschließlich Satzprüfung sind mit Fake getestet
- [ ] #3 Abbruch, fehlender Key und Netzfehler erhalten die Eingaben, keine automatische Übertragung privater Wörter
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
