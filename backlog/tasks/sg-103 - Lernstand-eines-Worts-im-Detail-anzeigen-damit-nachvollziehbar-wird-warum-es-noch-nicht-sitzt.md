---
id: SG-103
title: >-
  Lernstand eines Worts im Detail anzeigen, damit nachvollziehbar wird, warum es
  noch nicht sitzt
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-27T16:43:18Z'
updated_date: '2026-12-27T16:44:50Z'
labels: []
dependencies: []
documentation:
  - backlog/docs/konzept/doc-4 (R2, R3, R5, R12)
priority: medium
type: feature
ordinal: 97000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Rückmeldung des Entwicklers: Recht einfache Wörter bleiben gefühlt ewig „im Training“. Die App zeigt bisher nur den Status, nicht, woran es hängt. Damit ist für den Lernenden nicht nachvollziehbar, warum ein Wort noch nicht „sitzt“.

„Sitzt“ verlangt zwei Bedingungen zugleich (doc-4 R5): Das Wort steht auf seiner Endstufe der Übungsleiter (3 oder 4, R2), und seine FSRS-Stabilität beträgt mindestens `masteredMinStabilityDays` (21 Tage). Mögliche Bremsen sind die Zeitschwelle selbst, „fast richtig“ (FSRS Hard, R3), einzelne Fehler (Again senkt die Stabilität stark) und die strengere Stufe 4.

Die Daten liegen schon vor: der aktuelle Lernstand mit Stufe, Status und FSRS-Stand (Stabilität, Schwierigkeit, Fälligkeit, letzte Wiederholung) und das Antwortprotokoll (doc-4 R12) mit jeder Antwort samt Übungsstufe, Eingabe, Ergebnis, Kategorien bei „fast richtig“, FSRS-Bewertung, Stufe vorher und nachher und Stabilität danach. Gebraucht wird nur eine Ansicht dafür; Schema der Lerner-DB und Regeln (`rulesVersion`) bleiben unverändert.

Die Ansicht soll auch helfen zu entscheiden, ob die Schwellen in doc-4 später angepasst werden. Diese Anpassung ist nicht Teil dieses Tasks.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Unter „Meine Wörter“ öffnet ein Tippen auf ein Wort eine Detailansicht dieses Worts
- [ ] #2 Die Detailansicht zeigt beide Bedingungen für „sitzt“ getrennt: aktuelle Stufe gegenüber Endstufe und aktuelle Stabilität gegenüber der Schwelle aus `LadderRules`, jeweils mit erfüllt oder nicht erfüllt
- [ ] #3 Die Detailansicht zeigt den Status und den nächsten Wiederholungstermin des Worts
- [ ] #4 Die Detailansicht zeigt den Verlauf aller Antworten zu dem Wort, neueste zuerst, je mit Datum, Übung, Eingabe, Ergebnis samt Grund bei „fast richtig“ und Stufenwechsel
- [ ] #5 Ein Wort ohne Lernstand (nie beantwortet) zeigt einen verständlichen Hinweis statt leerer oder irreführender Werte
- [ ] #6 Schwellen und Endstufe werden aus den bestehenden Regeln gelesen, nicht in der Ansicht doppelt festgelegt
- [ ] #7 Schema der Lerner-DB und `rulesVersion` bleiben unverändert
- [ ] #8 Die Aufbereitung der Daten für die Ansicht ist mit Unit-Tests abgedeckt
- [ ] #9 Im Emulator geprüft, mit Screenshots unter `captures/sg-<nr>/` für ein Wort im Training, ein Wort, das sitzt, und ein Wort ohne Lernstand
- [ ] #10 `CHANGELOG.md` unter „Noch nicht ausgeliefert“ ergänzt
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
1. Lernstand und Antwortverlauf je Wort aus den vorhandenen Daten laden. 2. Bedingungen mit Leiterregeln aufbereiten und testen. 3. Details in Meine Wörter integrieren und Changelog ergänzen. 4. Projektprüfungen, drei Emulatorfälle und Review durchführen.
<!-- SECTION:PLAN:END -->
