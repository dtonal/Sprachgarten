---
id: SG-18
title: Regeln für Sitzungsplanung und adaptive Dosierung festlegen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-02T18:36:07Z'
updated_date: '2026-12-03T17:36:07Z'
labels:
  - konzept
  - lernlogik
milestone: m-1
dependencies:
  - SG-11
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - backlog/docs/konzept/doc-1 - Sprachgarten-–-Konzeptentwurf.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
priority: high
type: spike
ordinal: 15500
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Im MVP wählt der Lernende nur eine Dauer (z. B. 10 oder 20 Minuten), und die App stellt die Sitzung aus fälligen Wiederholungen und neuen Wörtern zusammen (doc-2 #10). Wie viele neue Wörter dazukommen, richtet sich nach der Trefferquote der letzten Sitzungen (doc-2 #9). Wie das genau geschieht, ist bisher nirgends festgelegt. SG-11 regelt nur, was mit einem einzelnen Eintrag nach einer Antwort passiert (Leiterstufe, FSRS-Bewertung, Status), nicht die Zusammenstellung einer ganzen Sitzung.

Die Regeln sollen wie die aus SG-11 nach den ersten Wochen echter Nutzung nachjustiert werden können. Grundprinzip aus doc-1: Der Lernende pflegt nichts selbst, die App entscheidet, was dran ist.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Festgelegt ist, wie aus dem Zeitbudget die Länge der Sitzung wird (z. B. geschätzte Dauer pro Übung oder Ende nach Ablauf der Zeit)
- [ ] #2 Festgelegt ist, in welcher Reihenfolge und Mischung fällige Wiederholungen und neue Wörter kommen
- [ ] #3 Festgelegt ist das Verhalten bei mehr fälligen Wiederholungen, als ins Budget passen (z. B. nach mehreren Tagen Pause)
- [ ] #4 Die Dosierungsregel für neue Wörter ist festgelegt: Eingangsgröße (Trefferquote welcher Sitzungen), Ober- und Untergrenze, Startwert für die erste Sitzung
- [ ] #5 Festgelegt ist, ob und wann ein falsch beantworteter Eintrag in derselben Sitzung noch einmal kommt
- [ ] #6 Festgelegt ist, was bei einer abgebrochenen Sitzung mit dem bisherigen Fortschritt passiert
- [ ] #7 Alle Schwellwerte sind als Konfiguration benannt, damit sie ohne Codeänderung der Logik angepasst werden können
- [ ] #8 Regeln sind als Backlog-Dokument gespeichert und mit dieser Task verknüpft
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
1. Entscheidungen des Entwicklers zu Zeitbudget, Mischung, Überlast, Dosierung, Wiederholung in der Sitzung, Abbruch und Restbudget festhalten (Fragedialog am 03.12.2026)
2. Regeldokument doc-8 im Stil von doc-4 schreiben: Regeln mit Begründung, Konfigurationstabelle, Bezug zum Antwortprotokoll
3. doc-8 mit SG-18 und SG-25 verknüpfen, Querverweise in doc-4 (R3) ergänzen
4. Hinweis zu Wiederholungen am selben Tag für SG-22 festhalten
5. Review mit projektmanager, PR (low-risk, nur Backlog-Dokumente)
<!-- SECTION:PLAN:END -->
