---
id: SG-27
title: Ersteinrichtung, Sitzungsstart und Fortschrittsanzeige umsetzen
status: To Do
assignee: []
created_date: '2026-12-02T18:38:07Z'
updated_date: '2026-12-03T15:05:42Z'
labels:
  - app
  - ui
milestone: m-1
dependencies:
  - SG-19
  - SG-21
  - SG-25
  - SG-26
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
- [ ] #7 Der Sitzungsstart führt in die Trainingsbildschirme aus SG-26; nach Ablauf des Zeitbudgets oder Abbruch kehrt der Lernende zum Startbildschirm zurück, und die Fortschrittsanzeige ist aktualisiert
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
2026-12-03 (Projekt-Review nach Abschluss m-0): Bisher hing weder SG-26 von SG-27 ab noch umgekehrt, sodass kein Task den Weg Startbildschirm → Sitzung → zurück verbunden hat. Abhängigkeit zu SG-26 und AC #7 ergänzt. SG-26 braucht für seinen Emulator-Nachweis nur einen vorläufigen Einstieg, den dieser Task durch den echten Startbildschirm ersetzt.
<!-- SECTION:NOTES:END -->
