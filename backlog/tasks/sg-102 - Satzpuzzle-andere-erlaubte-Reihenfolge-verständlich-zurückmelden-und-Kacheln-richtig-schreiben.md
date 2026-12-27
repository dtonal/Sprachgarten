---
id: SG-102
title: >-
  Satzpuzzle: andere erlaubte Reihenfolge verständlich zurückmelden und Kacheln
  richtig schreiben
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-27T16:36:42Z'
updated_date: '2026-12-27T17:59:49Z'
labels: []
dependencies: []
documentation:
  - backlog/docs/konzept/doc-11 (G9.1, G14.3)
  - backlog/docs/konzept/doc-7 (altOrders)
priority: medium
type: bug
ordinal: 96000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Rückmeldung von Person A: Satzpuzzle-Aufgaben würden „manchmal korrekt gezählt, obwohl die Reihenfolge falsch war“. Die Analyse ergab, dass die Bewertung stimmt: Die gemeldeten Antworten sind laut Lexikon (`altOrders`) erlaubte und sprachlich richtige Reihenfolgen. Gemeldete Fälle:

- „Ist Marta aus Bilbao?“: gelegt „¿Es Marta de Bilbao?“, als Lösung gezeigt „¿Marta es de Bilbao?“
- „Im Unterricht spricht niemand.“: gelegt „En clase nadie habla.“, als Lösung gezeigt „Nadie habla en clase.“

Das Problem liegt in der Rückmeldung. Bei einer richtigen Antwort zeigt der Grammatik-Screen immer den Hauptsatz als „Lösung“. Wer eine andere erlaubte Reihenfolge gelegt hat, sieht „Richtig“ und darunter eine abweichende Lösung. Das wirkt wie ein Bewertungsfehler und untergräbt das Vertrauen in die Übung.

Dabei fielen zwei Fehler in der Schreibung der Kacheln auf:

- Das erste Wort des Satzes wird kleingeschrieben, damit die Kachel nicht verrät, wo der Satz anfängt. Das trifft auch Namen: Im ersten Beispiel erscheint „marta“.
- Bei Sätzen aus mehreren Teilsätzen, z. B. „¿La puerta? La abro yo.“, entstehen gleiche Wörter in unterschiedlicher Schreibung („la“ und „La“). Legt man sie vertauscht, gilt die Antwort als falsch, obwohl die Wörter dieselben sind.

Nicht Teil dieses Tasks: die Prüfung der `altOrders` in den Lexikon-Daten auf sprachlich fragwürdige Reihenfolgen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Nach einer richtigen Antwort, die vom Hauptsatz abweicht, sagt die Rückmeldung ausdrücklich, dass diese Reihenfolge auch richtig ist, und zeigt den Hauptsatz als weitere Möglichkeit statt als „Lösung“
- [ ] #2 Entspricht die Antwort dem Hauptsatz oder ist sie falsch, bleibt die Rückmeldung wie bisher
- [ ] #3 Namen und andere großgeschriebene Wörter behalten auf den Kacheln ihre Großschreibung, auch am Satzanfang (z. B. „Marta“); andere Wörter am Satzanfang verraten den Satzanfang weiterhin nicht
- [ ] #4 Gleiche Wörter in einem Satz erscheinen auf den Kacheln gleich geschrieben, und vertauschte gleiche Kacheln werden nicht als falsch gewertet (z. B. „¿La puerta? La abro yo.“)
- [ ] #5 Unit-Tests decken die gemeldeten Beispiele ab (Marta/Bilbao, En clase nadie habla) sowie Namen am Satzanfang und gleiche Wörter in mehreren Teilsätzen
- [ ] #6 Die geänderte Rückmeldung ist im Emulator mit Screenshots geprüft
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
1. Erlaubte Abweichungen anhand der gelegten Kacheln in GrammarScreen kennzeichnen. 2. Kachelschreibung für Namen und mehrere Satzanfänge vereinheitlichen und G9.1 ergänzen. 3. Gemeldete Beispiele mit JVM- und Compose-Tests, Emulatorbildern und Projektprüfungen absichern.
<!-- SECTION:PLAN:END -->
