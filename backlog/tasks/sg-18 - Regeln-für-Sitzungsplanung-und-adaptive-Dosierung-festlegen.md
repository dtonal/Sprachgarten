---
id: SG-18
title: Regeln für Sitzungsplanung und adaptive Dosierung festlegen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T18:36:07Z'
updated_date: '2026-12-03T17:38:54Z'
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
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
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
- [x] #1 Festgelegt ist, wie aus dem Zeitbudget die Länge der Sitzung wird (z. B. geschätzte Dauer pro Übung oder Ende nach Ablauf der Zeit)
- [x] #2 Festgelegt ist, in welcher Reihenfolge und Mischung fällige Wiederholungen und neue Wörter kommen
- [x] #3 Festgelegt ist das Verhalten bei mehr fälligen Wiederholungen, als ins Budget passen (z. B. nach mehreren Tagen Pause)
- [x] #4 Die Dosierungsregel für neue Wörter ist festgelegt: Eingangsgröße (Trefferquote welcher Sitzungen), Ober- und Untergrenze, Startwert für die erste Sitzung
- [x] #5 Festgelegt ist, ob und wann ein falsch beantworteter Eintrag in derselben Sitzung noch einmal kommt
- [x] #6 Festgelegt ist, was bei einer abgebrochenen Sitzung mit dem bisherigen Fortschritt passiert
- [x] #7 Alle Schwellwerte sind als Konfiguration benannt, damit sie ohne Codeänderung der Logik angepasst werden können
- [x] #8 Regeln sind als Backlog-Dokument gespeichert und mit dieser Task verknüpft
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Entscheidungen des Entwicklers zu Zeitbudget, Mischung, Überlast, Dosierung, Wiederholung in der Sitzung, Abbruch und Restbudget festhalten (Fragedialog am 03.12.2026)
2. Regeldokument doc-8 im Stil von doc-4 schreiben: Regeln mit Begründung, Konfigurationstabelle, Bezug zum Antwortprotokoll
3. doc-8 mit SG-18 und SG-25 verknüpfen, Querverweise in doc-4 (R3) ergänzen
4. Hinweis zu Wiederholungen am selben Tag für SG-22 festhalten
5. Review mit projektmanager, PR (low-risk, nur Backlog-Dokumente)
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-03: Entscheidungen mit dem Entwickler per Fragedialog geklärt: Hybrid aus Vorab-Planung mit Schätzwerten und Ende nach echter Uhr; Budgets 5/10/20 Minuten; neue Wörter eingestreut in die ersten zwei Drittel; keine neuen Wörter, wenn fällige Wiederholungen ≥ 80 % des Budgets füllen; Trefferquote über die letzten 100 auswertbaren Antworten, fast richtig zählt als Treffer; Stufenregler Start 5 pro 10 Minuten, Grenzen 0–10, ±1 bei ≥ 90 % bzw. < 80 %; Tageslimit 20, „kenne ich schon“ zählt nicht mit (max. 15 pro Sitzung); falsch nach 3–5 Übungen erneut, höchstens 2-mal; neue Wörter bis zu 3 Kontakte; anderes passendes Wort einmal erneut; Abbruch: sofort gespeichert, keine Fortsetzung; Restbudget: nicht fällige Einträge mit niedrigster Abrufwahrscheinlichkeit vorziehen. Der Entwickler erwartet unregelmäßige Nutzung, die Überlast-Regel wird also oft greifen.

Von Claude ergänzt (ohne eigene Rückfrage, im Dokument begründet): Lerntag beginnt um 04:00 Uhr; Reserve von 15 % des Budgets für Wiederholungen in der Sitzung; Regler passt erst ab 20 auswertbaren Antworten und dann höchstens alle 20 neuen Antworten an; Hintergrund-Zeitüberschreitung 10 Minuten; Sitzungsdaten für das Nachjustieren (S8).

DoD #1–#4 entfallen: Konzept-Task (spike) ohne Code- und UI-Änderung, nur Backlog-Dokumente.

Folgen für andere Tasks: SG-22 (FSRS mit Wiederholungen am selben Tag, keine eigenen Lernschritte) und SG-21 (Sitzungstabelle, Reglerwert, Sitzungs-ID und Anlass pro Antwort) haben je eine Notiz bekommen; SG-25 verweist auf doc-8. Querverweise in doc-1 (12) und doc-4 (Einleitung, R3) zeigen auf doc-8.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Regeln für Sitzungsplanung und Dosierung in doc-8 festgelegt:
- Zeitbudget 5/10/20 Minuten: Vorab-Planung mit Schätzwerten je Stufe, Ende nach echter aktiver Zeit (S1)
- Fällige Wiederholungen nach größtem Vergessensrisiko, neue Wörter nach Häufigkeit eingestreut in die ersten zwei Drittel (S2)
- Überlast: nur so viele Wiederholungen wie ins Budget passen, keine neuen Wörter ab 80 % Wiederholungsanteil (S3)
- Dosierung: Trefferquote der letzten 100 auswertbaren Antworten, Stufenregler 5 pro 10 Minuten (0–10), Tageslimit 20, „kenne ich schon“ zählt nicht mit (S4)
- Wiederholung in derselben Sitzung: falsch bis zu 2-mal, neue Wörter bis zu 3 Kontakte, anderes passendes Wort einmal; keine zusätzlichen FSRS-Lernschritte (S5)
- Abbruch: jede Antwort sofort gespeichert, keine Fortsetzung (S6); Restbudget: nicht fällige Einträge vorziehen (S7)
- Sitzungsdaten zum Nachjustieren (S8), Konfiguration mit sessionRulesVersion (S9), bewusst nicht im MVP (S10)
- Folgen an SG-21, SG-22 und SG-25 übergeben, Querverweise in doc-1 und doc-4
<!-- SECTION:FINAL_SUMMARY:END -->
