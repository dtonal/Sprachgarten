---
id: SG-1
title: Vision & MVP-Umfang festlegen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-01T18:42:35Z'
updated_date: '2026-12-02T14:32:42Z'
labels:
  - konzept
milestone: m-0
dependencies: []
documentation:
  - backlog/docs/konzept/doc-1 - Sprachgarten-–-Konzeptentwurf.md
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
priority: high
type: docs
ordinal: 1000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Festhalten, für wen Sprachgarten ist (Person A: Spanisch, Person B: Schwedisch), welches Problem die App löst, was die erste Version können muss und was bewusst noch nicht. Ergebnis als Backlog-Dokument "Vision & MVP".
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Zielgruppe und Lernziele beschrieben
- [x] #2 MVP-Funktionen als Liste festgelegt
- [x] #3 Bewusst ausgeschlossene Funktionen (Nicht-Ziele) benannt
- [x] #4 Ergebnis als Backlog-Dokument gespeichert
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Mit Person A die offenen Produktentscheidungen klären: Sprachen im MVP, MVP-Bausteine, Nutzer-/Geräte-Modell, Nicht-Ziele.
2. Entscheidungen in einem neuen Backlog-Dokument "Vision & MVP" festhalten (Zielgruppe/Lernziele aus doc-1 übernehmen, MVP-Funktionsliste, Nicht-Ziele).
3. doc-1 bei Bedarf angleichen (Abschnitt 13 auf Entscheidung verweisen).
4. Akzeptanzkriterien prüfen und abhaken, Task nach Finalisierungs-Guide abschließen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Konzeptentwurf v0.1 als doc-1 angelegt (Chat 01.12.2026). Stand gegenüber den Akzeptanzkriterien:
- #1 Zielgruppe und Lernziele: im Entwurf beschrieben (Abschnitt 2 Rahmen, 1 Vision).
- #2 MVP-Funktionen: nur als Vorschlag in Abschnitt 13, noch nicht entschieden.
- #3 Nicht-Ziele: noch nicht benannt (bisher nur 'kein marktreifes Produkt' und 'Ideen für später').
- #4 Eigenes Dokument 'Vision & MVP' steht noch aus; kann aus doc-1 abgeleitet werden.

Entscheidungen Person A (01.12.2026): beide Sprachen im MVP; MVP-Umfang nur Vokabeltraining (Mini-Geschichten, echte Artikel, Gespräche erst danach); jeder nutzt eigenes Handy, Daten lokal; Nicht-Ziele: Konten/Cloud-Sync, Play Store, weitere Sprachen/iOS. Gamification wurde nicht ausgeschlossen. Ergebnis in doc-2 festgehalten. Offen: Bestätigung der Präzisierungen in doc-2 Abschnitt 3.2.

Person A hat die Präzisierungen (adaptive Dosierung, Sitzung nach Zeitbudget, kein Einstufungstest/'kenne ich schon', Lexikon vorab aufbereitet ohne LLM zur Laufzeit, Fortschrittsanzeige, Sprechen noch nicht) bestätigt. Gamification bewusst aus dem MVP genommen, für später vorgesehen. doc-2 entsprechend finalisiert, doc-1 Abschnitt 13 verweist jetzt auf doc-2.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Vision und MVP-Umfang für Sprachgarten festgelegt und in doc-2 „Sprachgarten – Vision & MVP“ dokumentiert.

- Zielgruppe/Lernziele: Person A (Spanisch) und Person B (Schwedisch), beide nahezu Anfänger, Eigengebrauch.
- MVP: adaptives Vokabeltraining für beide Sprachen (Lexikon nach Häufigkeit, Lernermodell pro Lemma, Spaced Repetition, Übungsleiter Stufen 1–4, TTS, automatische Wortauswahl, adaptive Dosierung, Sitzung nach Zeitbudget, Fortschrittsanzeige), ein Profil pro Gerät, alles lokal, kein LLM zur Laufzeit.
- Nicht-Ziele: Konten/Cloud-Sync, Play Store, weitere Sprachen/iOS, Gamification, Sprechen.
- Alle Entscheidungen von Person A im Chat bestätigt (01.12.2026).

Folgen: SG-2 kann von einer rein lokalen App ausgehen (Backend erst später); SG-3 braucht zur Laufzeit keinen KI-Key, nur für die einmalige Lexikon-Aufbereitung außerhalb der App.
<!-- SECTION:FINAL_SUMMARY:END -->
