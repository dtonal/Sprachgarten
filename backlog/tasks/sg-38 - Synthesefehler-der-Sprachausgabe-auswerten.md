---
id: SG-38
title: Synthesefehler der Sprachausgabe auswerten
status: To Do
assignee: []
created_date: '2026-12-05T17:45:30Z'
labels:
  - app
  - audio
milestone: m-1
dependencies:
  - SG-24
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: low
type: feature
ordinal: 44000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die Android-Sprachausgabe meldet manche Fehler erst während der Synthese, asynchron über `UtteranceProgressListener.onError` (z. B. Netzwerkfehler -4, wenn die Engine trotz allem eine Netzwerk-Stimme nutzt). SG-24 wertet nur die Rückgabe von `speak` aus; ein späterer Fehler bleibt still, die Person hört nichts und sieht keinen Hinweis. Durch die Wahl installierter Offline-Stimmen tritt der bekannte Fall nicht mehr auf, andere Engines oder Gerätezustände können ihn aber auslösen.

Aufgefallen im Review von SG-24 (K10).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Fehler, die die Engine während der Synthese meldet, kommen über die Schnittstelle in core.audio bei der UI an, ohne Android-TTS-Typen außerhalb von core.audio und di
- [ ] #2 Nach einem solchen Fehler zeigt die App einen verständlichen Hinweis, und das Training ohne Audio bleibt möglich
- [ ] #3 Die Abbildung der Fehlercodes ist mit Unit-Tests abgedeckt
- [ ] #4 Im Emulator geprüft, z. B. mit einer erzwungenen Netzwerk-Stimme im Flugmodus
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
