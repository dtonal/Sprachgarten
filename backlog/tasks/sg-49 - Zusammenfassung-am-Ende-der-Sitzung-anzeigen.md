---
id: SG-49
title: Zusammenfassung am Ende der Sitzung anzeigen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-17T06:37:43Z'
updated_date: '2026-12-17T08:32:51Z'
labels:
  - ui
  - rueckmeldung
milestone: m-1
dependencies: []
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
  - backlog/docs/konzept/doc-9 - Sprachgarten-–-Gestaltungskonzept.md
priority: medium
type: feature
ordinal: 29700
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Rückmeldung von Person A nach der ersten Nutzungswoche (SG-28, 17.12.2026): Heute kehrt die App nach Ablauf des Zeitbudgets oder nach Abbruch direkt zum Startbildschirm zurück (SG-27, doc-8 S6). Was in der Sitzung passiert ist, sieht man nicht. Eine kleine Zusammenfassung am Ende zeigt, was gelernt wurde, und macht den Fortschritt einer einzelnen Sitzung greifbar.

Rahmen: Keine Gamification (doc-2 Abschnitt 4, Nicht-Ziele): keine Punkte, Streaks oder Ranglisten, auch nicht versteckt in der Zusammenfassung. Gestaltung im Garten-Stil nach doc-9. Welche Zahlen und Wörter genau gezeigt werden, legt der Task fest; Kandidaten sind neue Wörter, Wörter mit Aufstieg auf der Leiter, Wörter, die jetzt sitzen, und Wörter, die noch Übung brauchen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Nach Ablauf des Zeitbudgets zeigt die App eine Zusammenfassung der Sitzung, bevor sie zum Startbildschirm zurückkehrt
- [ ] #2 Die Zusammenfassung nennt mindestens die neu begonnenen Wörter und die Wörter, die in der Sitzung falsch beantwortet wurden, jeweils mit Wort und deutscher Bedeutung
- [ ] #3 Bei Abbruch einer Sitzung mit mindestens einer Antwort erscheint die Zusammenfassung ebenfalls; ohne Antwort kehrt die App direkt zum Startbildschirm zurück
- [ ] #4 Die Zusammenfassung enthält keine Gamification-Elemente (Punkte, Streaks, Ranglisten)
- [ ] #5 Die Regeln zum Sitzungsende in doc-8 S6 sind um die Zusammenfassung ergänzt
- [ ] #6 Die Logik der Zusammenfassung ist mit Unit-Tests abgedeckt, UI-Texte stehen in strings.xml
- [ ] #7 Im Emulator geprüft: Zusammenfassung nach Ablauf des Budgets und nach Abbruch, mit Screenshot-Nachweis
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
1. core.session: reine Klasse SessionSummary/SessionSummaryCollector, sammelt je Antwort Eintrag, Wort, Bedeutung, Ergebnis, Kontakt und Status vorher/nachher; liefert neu begonnene Wörter, falsch beantwortete Wörter (noch üben), Wörter, die jetzt sitzen, und die Zahl geübter Wörter. Unit-Tests.
2. TrainingViewModel: Collector pro Sitzung füttern (Status aus AnswerRecorder), Finished trägt die Zusammenfassung. Abbruch (Lernender oder Hintergrund) ohne Antwort: direkt Idle.
3. TrainingScreen: Finished-Bildschirm zur Zusammenfassung im Garten-Stil ausbauen (doc-9), scrollbar, Texte in strings.xml, keine Punkte/Streaks.
4. ViewModel-Tests erweitern, doc-8 S6 ergänzen, CHANGELOG.
5. Build, Tests, spotless, lint; Emulator mit Screenshot nach Budgetende und nach Abbruch.
<!-- SECTION:PLAN:END -->
