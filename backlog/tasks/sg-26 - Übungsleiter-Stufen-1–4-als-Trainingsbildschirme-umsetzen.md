---
id: SG-26
title: Übungsleiter Stufen 1–4 als Trainingsbildschirme umsetzen
status: To Do
assignee: []
created_date: '2026-12-02T18:38:06Z'
updated_date: '2026-12-03T18:42:35Z'
labels:
  - app
  - ui
milestone: m-1
dependencies:
  - SG-23
  - SG-24
  - SG-25
  - SG-10.5
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: high
type: feature
ordinal: 27000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die Übungsleiter ist das, was Person A und Person B täglich sehen (doc-2 #6):
1. Erkennen: Wort sehen und hören, Bedeutung aus vier Optionen wählen; „kenne ich schon“ stuft das Wort direkt höher ein
2. Hörverstehen: nur Audio, Bedeutung wählen
3. Abrufen: Deutsch sehen, Zielwort tippen
4. Im Kontext: Lückensatz

Aus der Architekturdiskussion (SG-2) stammt der Wunsch, dass immer nur eine Frage auf einmal zu sehen ist. Die Bewertung der Antworten, die Wahl der Ablenker und die Tipp-Toleranz regelt SG-11 (umgesetzt in SG-23). Die Reihenfolge der Übungen kommt aus dem Sitzungsplaner (SG-25), die Sprachausgabe aus SG-24. Die Bildschirme folgen MVVM mit `StateFlow` (doc-3 E2). UI-Texte stehen nur in `strings.xml`.

Falls der Umfang für einen PR zu groß ist, wird die Task bei der Planung in Teilaufgaben je Stufe zerlegt.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Alle vier Stufen sind als Bildschirme umgesetzt und zeigen immer nur eine Frage auf einmal
- [ ] #2 Stufe 1 bietet „kenne ich schon“ mit der Wirkung aus SG-11
- [ ] #3 Nach jeder Antwort sieht der Lernende, ob sie richtig war, und bei falscher Antwort die richtige Lösung
- [ ] #4 In Stufe 1, 2 und 4 kann das Wort bzw. der Satz vorgelesen werden; Stufe 2 spielt das Audio automatisch ab
- [ ] #5 Sonderzeichen der Zielsprache (im MVP Spanisch: ñ, á, é, í, ó, ú, ü) lassen sich in Stufe 3 und 4 eingeben
- [ ] #6 ViewModels sind mit Unit-Tests abgedeckt
- [ ] #7 Eine komplette Sitzung mit dem Testlexikon (SG-10.5) ist im Emulator auf Spanisch durchgespielt, mit Screenshot-Nachweis je Stufe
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

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-03 (aus SG-10.4, doc-2 Abschnitt 7): Das MVP enthält nur Spanisch, Schwedisch folgt nach dem MVP mit SG-33. Task darauf angepasst. Die Bildschirme bleiben sprachunabhängig, durchgespielt wird im MVP nur Spanisch.
<!-- SECTION:NOTES:END -->
