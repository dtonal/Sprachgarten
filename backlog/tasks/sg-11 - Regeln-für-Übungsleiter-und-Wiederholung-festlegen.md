---
id: SG-11
title: Regeln für Übungsleiter und Wiederholung festlegen
status: To Do
assignee: []
created_date: '2026-12-01T19:19:37Z'
updated_date: '2026-12-02T18:30:43Z'
labels:
  - konzept
  - lernlogik
milestone: m-1
dependencies:
  - SG-2
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-1 - Sprachgarten-–-Konzeptentwurf.md
priority: high
type: spike
ordinal: 15000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
In SG-2 ist nur das Datenmodell festgelegt (doc-3): Jeder Lexikon-Eintrag hat pro Lerner einen FSRS-Wiederholungsstand und eine Stufe auf der Übungsleiter (Stufen 1–4 aus doc-2). FSRS bestimmt, wann ein Eintrag wieder dran ist, die Stufe bestimmt, welche Übung kommt. Bewertet wird automatisch aus der Antwort, ohne Selbsteinschätzung.

Offen sind die didaktischen Regeln, die beides verbinden. Sie sind bewusst aus der Architektur herausgelöst, weil sie nach den ersten Wochen echter Nutzung durch Person A und Person B nachjustiert werden sollen.

Startvorschlag aus der Diskussion zu SG-2 (noch nicht entschieden):
- richtig: eine Stufe hoch (max. Stufe 4), FSRS-Bewertung „Good“
- falsch: eine Stufe runter, FSRS-Bewertung „Again“
- „kenne ich schon“ in Stufe 1: direkt auf Stufe 3
- „sitzt“ = Stufe 4 und FSRS-Stabilität über einer Schwelle (z. B. 21 Tage)
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Regeln für Auf- und Abstieg auf der Übungsleiter sind für richtige und falsche Antworten festgelegt
- [ ] #2 Abbildung einer Antwort auf die FSRS-Bewertung (Again/Hard/Good/Easy) ist festgelegt, inkl. ob die Antwortzeit einfließt
- [ ] #3 Wirkung von „kenne ich schon“ auf Stufe und FSRS-Stand ist festgelegt
- [ ] #4 Kriterien für die Status „im Training“ und „sitzt“ sind festgelegt
- [ ] #5 Verhalten bei vertippten, aber fast richtigen Antworten in Stufe 3 ist festgelegt
- [ ] #6 Alle Schwellwerte sind als Konfiguration benannt, damit sie ohne Codeänderung der Logik angepasst werden können
- [ ] #7 Regeln sind als Backlog-Dokument gespeichert und mit dieser Task verknüpft
<!-- AC:END -->
