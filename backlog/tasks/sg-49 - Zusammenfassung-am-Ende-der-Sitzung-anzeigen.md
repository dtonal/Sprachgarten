---
id: SG-49
title: Zusammenfassung am Ende der Sitzung anzeigen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-17T06:37:43Z'
updated_date: '2026-12-17T08:47:40Z'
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
- [x] #1 Nach Ablauf des Zeitbudgets zeigt die App eine Zusammenfassung der Sitzung, bevor sie zum Startbildschirm zurückkehrt
- [x] #2 Die Zusammenfassung nennt mindestens die neu begonnenen Wörter und die Wörter, die in der Sitzung falsch beantwortet wurden, jeweils mit Wort und deutscher Bedeutung
- [x] #3 Bei Abbruch einer Sitzung mit mindestens einer Antwort erscheint die Zusammenfassung ebenfalls; ohne Antwort kehrt die App direkt zum Startbildschirm zurück
- [x] #4 Die Zusammenfassung enthält keine Gamification-Elemente (Punkte, Streaks, Ranglisten)
- [x] #5 Die Regeln zum Sitzungsende in doc-8 S6 sind um die Zusammenfassung ergänzt
- [x] #6 Die Logik der Zusammenfassung ist mit Unit-Tests abgedeckt, UI-Texte stehen in strings.xml
- [x] #7 Im Emulator geprüft: Zusammenfassung nach Ablauf des Budgets und nach Abbruch, mit Screenshot-Nachweis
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
1. core.session: reine Klasse SessionSummary/SessionSummaryCollector, sammelt je Antwort Eintrag, Wort, Bedeutung, Ergebnis, Kontakt und Status vorher/nachher; liefert neu begonnene Wörter, falsch beantwortete Wörter (noch üben), Wörter, die jetzt sitzen, und die Zahl geübter Wörter. Unit-Tests.
2. TrainingViewModel: Collector pro Sitzung füttern (Status aus AnswerRecorder), Finished trägt die Zusammenfassung. Abbruch (Lernender oder Hintergrund) ohne Antwort: direkt Idle.
3. TrainingScreen: Finished-Bildschirm zur Zusammenfassung im Garten-Stil ausbauen (doc-9), scrollbar, Texte in strings.xml, keine Punkte/Streaks.
4. ViewModel-Tests erweitern, doc-8 S6 ergänzen, CHANGELOG.
5. Build, Tests, spotless, lint; Emulator mit Screenshot nach Budgetende und nach Abbruch.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- Fachlogik in core.session: SessionSummaryCollector sammelt je Antwort Wort, Hauptbedeutung, Ergebnis, Kontakt und Status vorher/nachher; SessionSummary liefert geübte Wörter, neu gesät, sitzt jetzt, braucht noch Übung, schon gekannt (SessionSummaryTest).
- TrainingViewModel füttert den Collector nach jeder gespeicherten Antwort; Finished trägt die Zusammenfassung. Abbruch (Lernender oder langer Hintergrund) ohne Antwort setzt direkt Idle; „Fertig für heute“ erscheint immer (neue Tests in TrainingViewModelTest).
- Abschluss-Bildschirm scrollbar mit Blattkarten je Gruppe (Spross, Blüte), Texte in strings.xml; der alte Plural „Antworten sind gespeichert“ entfällt, die Zahl geübter Wörter ersetzt ihn. Keine Punkte, Serien oder Vergleiche.
- doc-8 S6 um die Zusammenfassung ergänzt, doc-9 Abschnitt 5 um die Gestaltung, CHANGELOG unter „Noch nicht ausgeliefert“.
- Keine Änderung an Lerner-DB, Eintrags-IDs oder rulesVersion.

Prüfung: assembleDebug, testDebugUnitTest, spotlessCheck und lint grün. Emulator (Pixel_8_API_35): Abbruch ohne Antwort kehrt direkt zum Start zurück; Abbruch nach vier Antworten zeigt die Zusammenfassung (neu gesät 2, braucht noch Übung 1); 5-Minuten-Sitzung nach Ablauf des Budgets zeigt „Die gewählte Zeit ist um.“ mit neu gesät und braucht noch Übung. Screenshots liegen außerhalb des Repos.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Am Ende einer Sitzung zeigt die App jetzt eine Zusammenfassung: Zahl der geübten Wörter sowie die Gruppen neu gesät, sitzt jetzt, braucht noch Übung und schon gekannt, jeweils Wort mit deutscher Hauptbedeutung. Logik als reine Klasse SessionSummaryCollector in core.session mit Unit-Tests, eingebunden im TrainingViewModel; ein Abbruch ohne Antwort führt direkt zum Start. Regeln in doc-8 S6, Gestaltung in doc-9 Abschnitt 5, CHANGELOG ergänzt. Keine Gamification, keine Änderung an Lerner-DB oder rulesVersion.
<!-- SECTION:FINAL_SUMMARY:END -->
