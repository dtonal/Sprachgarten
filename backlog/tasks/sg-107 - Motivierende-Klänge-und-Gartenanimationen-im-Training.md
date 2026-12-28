---
id: SG-107
title: Motivierende Klänge und Gartenanimationen im Training
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-28T05:46:39Z'
updated_date: '2026-12-28T06:03:00Z'
labels: []
dependencies: []
ordinal: 103000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Für einen ersten Praxistest soll jede richtige Antwort ein kleines Wachstumserlebnis auslösen. Auch bei Fehlern soll die Rückmeldung freundlich bleiben. Die Serie gilt nur innerhalb der Lektion und ändert die Lernbewertung nicht.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Bei richtiger Antwort sprießen zwei Blätter zu einem hellen aufsteigenden Glockenklang.
- [ ] #2 Bei fast richtiger Antwort leuchtet die Rückmeldung dezent zu einem sanften neutralen Ton auf.
- [ ] #3 Bei falscher Antwort wackelt die Rückmeldung kurz zu einem weichen tiefen Ton.
- [ ] #4 Bei fünf richtigen Antworten in Folge öffnet sich eine Blüte zu einem harmonischen Dreiklang.
- [ ] #5 Zum Lektionsabschluss fallen Blütenblätter zu einer kurzen Erfolgsmelodie.
- [ ] #6 Eigene Klänge und Animationen funktionieren offline und lassen sich unabhängig voneinander abschalten.
- [ ] #7 Die Effekte verdecken keine Sprachausgabe und erlauben sofortiges Weiterlernen.
- [ ] #8 Im Emulator sind die fünf Situationen und beide Schalter geprüft. Die Ergebnisse stehen in den Task-Notizen.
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
1. Beide Antwortpfade und den Abschluss im TrainingViewModel erfassen. Serie je Lektion getrennt von der Bewertung zählen und mit JVM-Tests prüfen. 2. In TrainingScreen Blätter, Leuchten, Wackeln, Blüte und Blütenregen einmal je Ereignis animieren. Eigene Offline-Klänge in core.audio abspielen, bei Sprache zurückstellen und Weiterlernen jederzeit erlauben. 3. Klänge und Animationen unabhängig schaltbar machen und CHANGELOG ergänzen. 4. Build, Unit-Tests, Spotless und Lint ausführen. Emulator mit SG-95.4 koordinieren, fünf Situationen und beide Schalter prüfen und dokumentieren. Danach Review und PR.
<!-- SECTION:PLAN:END -->
