---
id: SG-27
title: Sitzungsstart und Fortschrittsanzeige umsetzen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T18:38:07Z'
updated_date: '2026-12-05T19:49:07Z'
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
Jede Person nutzt die App auf ihrem eigenen Gerät mit einem Profil (doc-2 #12). Das MVP enthält nur Spanisch für Person A (doc-2 Abschnitt 7). Eine Sprachwahl braucht es erst, wenn Schwedisch dazukommt (SG-33).

Vor jeder Sitzung wählt der Lernende eine Dauer (z. B. 10 oder 20 Minuten, doc-2 #10). Eine einfache Übersicht zeigt, wie viele Wörter im Training sind und wie viele sitzen (doc-2 #11). Gamification wie Streaks oder Punkte gehört ausdrücklich nicht zum MVP (doc-2, Nicht-Ziele).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Die App startet ohne Sprachwahl mit Spanisch; die Lernsprache kommt aus einer einzigen Stelle, die SG-33 durch eine Auswahl ersetzen kann
- [x] #2 Der Startbildschirm bietet die Wahl der Sitzungsdauer und startet die Sitzung
- [x] #3 Die Fortschrittsanzeige zeigt die Zahl der Wörter im Training und der Wörter, die sitzen, für die Lernsprache
- [x] #4 Es gibt keine Gamification-Elemente (Streaks, Punkte, Ranglisten)
- [x] #5 ViewModels sind mit Unit-Tests abgedeckt
- [x] #6 Im Emulator geprüft: Sitzungsstart und Fortschrittsanzeige, mit Screenshot-Nachweis
- [x] #7 Der Sitzungsstart führt in die Trainingsbildschirme aus SG-26; nach Ablauf des Zeitbudgets oder Abbruch kehrt der Lernende zum Startbildschirm zurück, und die Fortschrittsanzeige ist aktualisiert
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
1. LearningLanguage bleibt die einzige Stelle für die Lernsprache.
2. Fortschritt: Zählung der Lernstände je Status, beschränkt auf aktive Einträge der Lernsprache (Use-Case in core.session).
3. SessionStarter schließt offene Sitzungen (ohne Ende) vor der Planung ab: Grund BACKGROUND_TIMEOUT (doc-8 S6: vom System beendet), Ende = letzte Antwort, sonst Start; aktive Zeit bleibt unbekannt.
4. StartViewModel/StartScreen: Wahl der Dauer aus SessionRules.sessionBudgetsMinutes, Start, Fortschritt, Hinweis bei fehlender Stimme, Einstieg Quellen und Lizenzen. Vorläufiger Vorlese-Test entfällt.
5. MainActivity: Start mit gewählter Dauer, nach Ende/Abbruch zurück zum Start, Fortschritt neu laden.
6. Unit-Tests (StartViewModel, SessionStarter, Fortschritt), Emulator-Prüfung mit Screenshots.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-03 (Projekt-Review nach Abschluss m-0): Bisher hing weder SG-26 von SG-27 ab noch umgekehrt, sodass kein Task den Weg Startbildschirm → Sitzung → zurück verbunden hat. Abhängigkeit zu SG-26 und AC #7 ergänzt. SG-26 braucht für seinen Emulator-Nachweis nur einen vorläufigen Einstieg, den dieser Task durch den echten Startbildschirm ersetzt.

2026-12-03 (aus SG-10.4, doc-2 Abschnitt 7): Das MVP enthält nur Spanisch, Schwedisch folgt nach dem MVP mit SG-33. Task darauf angepasst. Die Sprachwahl beim ersten Start entfällt im MVP und kommt mit SG-33.

Aus SG-32 (05.12.2026): Der vorläufige Startbildschirm hat einen Einstieg zu „Quellen und Lizenzen“ (Lizenzpflicht, doc-6). Der neue Startbildschirm muss ihn behalten.

Aus SG-26 (05.12.2026): Wird der App-Prozess während einer Sitzung vom System beendet, bleibt der Sitzungsdatensatz ohne Ende (endedAt, activeMillis, endReason leer); die Antworten sind gespeichert (doc-8 S6). Der Sitzungsstart soll solche offenen Sitzungen abschließen, bevor er eine neue plant.

Umsetzung (05.12.2026):
- Startbildschirm: Fortschritt (Wörter im Training, Wörter, die sitzen), Wahl der Dauer aus SessionRules.sessionBudgetsMinutes (5/10/20, vorgewählt 10), Sitzung starten, Hinweis bei fehlender Stimme, Einstieg Quellen und Lizenzen (aus SG-32). Der vorläufige Vorlese-Test mit Beispielwort aus SG-24 entfällt; die Prüfung der Stimme beim Start bleibt.
- Lernsprache weiter nur aus core.ui.LearningLanguage. Der Sprachname auf dem Startbildschirm ist deutsch (Locale.GERMAN), weil alle Texte der App deutsch sind.
- Fortschritt (core.session.ProgressOverview): Zählung nach Status (doc-4 R5), getrennt: im Training = IN_TRAINING, sitzen = MASTERED; IGNORED zählt nicht. Nur aktive Einträge des Lexikons der Lernsprache zählen, wie in der Planung (doc-8 S2.1), denn die Lerner-DB speichert keine Sprache. Nach jeder Sitzung lädt MainActivity den Fortschritt beim Schließen des Endbildschirms neu.
- Offene Sitzungen (Hinweis aus SG-26): SessionStarter.start schließt vor der Planung alle Sitzungen ohne Ende ab. Grund BACKGROUND_TIMEOUT, weil doc-8 S6 „vom System beendet“ wie die Zeitüberschreitung im Hintergrund behandelt; Ende = Zeitpunkt der letzten gespeicherten Antwort, ohne Antwort der Start; activeMillis bleibt leer, weil die aktive Zeit unbekannt ist. Neue Abfrage SessionRepository.unfinished(), ohne Schemaänderung.
- Emulator (Pixel_8_API_35): Startbildschirm, Wahl 5 Min., Sitzung gestartet, eine Antwort, beendet, zurück zum Start; Fortschritt von 13 auf 14 Wörter im Training gestiegen. Abgebrochene Sitzung per force-stop simuliert: beim nächsten Start in der Lerner-DB mit Ende = letzte Antwort und BACKGROUND_TIMEOUT abgeschlossen. Screenshots lokal, nicht im Repo.
- Keine Gamification-Elemente (AC #4).
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Echter Startbildschirm statt des vorläufigen Einstiegs: Fortschritt in der Lernsprache (Wörter im Training, Wörter, die sitzen), Wahl der Sitzungsdauer (5/10/20 Minuten), Sitzungsstart in die Trainingsbildschirme aus SG-26 und Rückkehr mit aktualisiertem Fortschritt. Der Sitzungsstart schließt Sitzungen ab, deren App-Prozess vorher beendet wurde (doc-8 S6). Tests für StartViewModel, ProgressOverview, SessionStarter und die neue Repository-Abfrage; Build, Unit-Tests, spotlessCheck und lint grün, im Emulator geprüft.
<!-- SECTION:FINAL_SUMMARY:END -->
