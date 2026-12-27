---
id: SG-102
title: >-
  Satzpuzzle: andere erlaubte Reihenfolge verständlich zurückmelden und Kacheln
  richtig schreiben
status: Done
assignee:
  - '@codex'
created_date: '2026-12-27T16:36:42Z'
updated_date: '2026-12-27T18:14:25Z'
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
- [x] #1 Nach einer richtigen Antwort, die vom Hauptsatz abweicht, sagt die Rückmeldung ausdrücklich, dass diese Reihenfolge auch richtig ist, und zeigt den Hauptsatz als weitere Möglichkeit statt als „Lösung“
- [x] #2 Entspricht die Antwort dem Hauptsatz oder ist sie falsch, bleibt die Rückmeldung wie bisher
- [x] #3 Namen und andere großgeschriebene Wörter behalten auf den Kacheln ihre Großschreibung, auch am Satzanfang (z. B. „Marta“); andere Wörter am Satzanfang verraten den Satzanfang weiterhin nicht
- [x] #4 Gleiche Wörter in einem Satz erscheinen auf den Kacheln gleich geschrieben, und vertauschte gleiche Kacheln werden nicht als falsch gewertet (z. B. „¿La puerta? La abro yo.“)
- [x] #5 Unit-Tests decken die gemeldeten Beispiele ab (Marta/Bilbao, En clase nadie habla) sowie Namen am Satzanfang und gleiche Wörter in mehreren Teilsätzen
- [x] #6 Die geänderte Rückmeldung ist im Emulator mit Screenshots geprüft
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [x] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Erlaubte Abweichungen anhand der gelegten Kacheln in GrammarScreen kennzeichnen. 2. Kachelschreibung für Namen und mehrere Satzanfänge vereinheitlichen und G9.1 ergänzen. 3. Gemeldete Beispiele mit JVM- und Compose-Tests, Emulatorbildern und Projektprüfungen absichern.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
G9.1 präzisiert. Die vorhandene Bewertung bleibt unverändert. Das Lexikon hat keine Namensmarkierung. Für die Schreibung nutzen wir großgeschriebene Vorkommen in anderen Positionen und eine Liste im spanischen Sprachmodul für bekannte Namen. Neue Namen, die ausschließlich am Satzanfang vorkommen, müssen ggf. ergänzt werden. Der erste Gradle-Lauf scheiterte beim Initialisieren von KSP, erneuter Lauf mit eigenem Prozess.

assembleDebug, testDebugUnitTest, spotlessCheck und lint mit eigenem Gradle-Prozess bestanden. UnitExercisesTest prüft Marta, Inés, Nadie und vertauschte la-Kacheln. Alle drei Fälle im SentencePuzzleTest auf Pixel 8 API 35 bestanden. Screenshots im Worktree unter captures/sg-102/01-alternative.png und 02-hauptsatz.png geprüft. Diff auf private Angaben geprüft.

### Review SG-102 (Projektmanager, 2026-12-27)

Geprüft: sg-102-puzzle, Stand 4b11ab3

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok – ein Commit zu SG-102 seit 3e628dc |
| K2 Akzeptanzkriterien erfüllt | Hinweis – alle sechs abgehakt, Beispiele und Rückmeldungen belegt |
| K3 Definition of Done | ok – sechs Punkte erfüllt, beide Screenshots unter captures/sg-102 vorhanden |
| K4 Build, Tests, Stil | ok – assembleDebug, testDebugUnitTest (864 Tests), spotlessCheck und lint erfolgreich laut lokalem Lauf und check.log, drei Compose-Tests auf API 35 bestanden |
| K5 Tests für Fachlogik | ok – UnitExercisesTest prüft beide gemeldeten Reihenfolgen, Inés und die vertauschten Artikel |
| K6 Architekturregeln | ok – Sprachregeln über LanguageModule, UI-Texte in strings.xml |
| K7 Konsistenz mit Konzept-Dokumenten | ok – G9.1 präzisiert, Bewertung nach G14.3 unverändert |
| K8 Kein Scope Creep | ok – ausschließlich Satzpuzzle, Tests und zugehörige Dokumentation |
| K9 Task-Dokumentation | ok – Done, @codex, Plan, Notizen und Abschluss im Commit |
| K10 Folge-Tasks | entfällt |
| K11 Datenschutz, Secrets, Sicherheit | ok – Diff und Commit-Nachricht geprüft, keine privaten Angaben oder Secrets |
| K12 PR-Beschreibung und Label | entfällt – vor PR, keine Sperrlistentreffer, Tests weder entfernt noch gelockert, low-risk nach Ablage des Reviews möglich |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok – GrammarScreen vergleicht nur richtige Puzzleantworten mit der ersten Reihenfolge, SentencePuzzle verwendet die vereinheitlichten Kacheln auch für alternative Lösungen und Zusatzkacheln |

Blockierend:

keine

Hinweise:

- K2: AC 3 ist für den aktuellen spanischen Übungsbestand umgesetzt. Bei neuen Eigennamen, die ausschließlich am Satzanfang vorkommen und keine Binnenmajuskel haben, muss die Liste im Sprachmodul gegebenenfalls ergänzt werden. Diese Grenze ist in den Task-Notizen dokumentiert (SpanishLanguageModule.kt, Zeilen 34–62, SentencePuzzle.kt, Zeilen 21–24).

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Das Satzpuzzle bestätigt eine andere erlaubte Reihenfolge ausdrücklich und nennt den Originalsatz als weitere Möglichkeit. Hauptsatz und falsche Antworten behalten die bisherige Rückmeldung. Kacheln berücksichtigen Eigennamen und Satzgrenzen, sodass gleiche Artikel austauschbar sind. Mit JVM- und Emulator-Tests abgesichert.
<!-- SECTION:FINAL_SUMMARY:END -->
