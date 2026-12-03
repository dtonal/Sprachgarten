---
id: SG-27
title: Ersteinrichtung, Sitzungsstart und Fortschrittsanzeige umsetzen
status: To Do
assignee: []
created_date: '2026-12-02T18:38:07Z'
updated_date: '2026-12-03T06:10:07Z'
labels:
  - app
  - ui
milestone: m-1
dependencies:
  - SG-19
  - SG-21
  - SG-25
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
priority: high
type: feature
ordinal: 28000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Jede Person nutzt die App auf ihrem eigenen Gerät mit einem Profil (doc-2 #12): Person A lernt Spanisch, Person B Schwedisch. Die App bringt aber beide Sprachen mit. Sie muss also wissen, welche Sprache auf diesem Gerät gelernt wird. Wie das festgelegt wird, ist bisher nicht entschieden.

Vor jeder Sitzung wählt der Lernende eine Dauer (z. B. 10 oder 20 Minuten, doc-2 #10). Eine einfache Übersicht zeigt, wie viele Wörter im Training sind und wie viele sitzen (doc-2 #11). Gamification wie Streaks oder Punkte gehört ausdrücklich nicht zum MVP (doc-2, Nicht-Ziele).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Beim ersten Start wählt der Lernende die Lernsprache; ob und wie sie später gewechselt werden kann, ist mit dem Entwickler entschieden und in doc-2 nachgetragen
- [ ] #2 Der Startbildschirm bietet die Wahl der Sitzungsdauer und startet die Sitzung
- [ ] #3 Die Fortschrittsanzeige zeigt die Zahl der Wörter im Training und der Wörter, die sitzen, für die gewählte Sprache
- [ ] #4 Es gibt keine Gamification-Elemente (Streaks, Punkte, Ranglisten)
- [ ] #5 ViewModels sind mit Unit-Tests abgedeckt
- [ ] #6 Im Emulator geprüft: Ersteinrichtung, Sitzungsstart und Fortschrittsanzeige, mit Screenshot-Nachweis
<!-- AC:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-03 (aus SG-10.1, doc-6): Die APK enthält das Lexikon unter CC BY-SA 4.0 (Quellen: FrequencyWords/OpenSubtitles, Kelly-Liste, Tatoeba). Die App braucht einen kurzen Quellen- und Lizenzhinweis, z. B. auf einem Info-Bildschirm (UI-Texte über strings.xml).
<!-- SECTION:NOTES:END -->
