---
id: SG-93
title: >-
  Antwort zu einem Foto im Kern prüfen, dem Lexikon zuordnen und als Lektion
  planen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-23T09:11:58Z'
updated_date: '2026-12-23T11:15:36Z'
labels:
  - ki
  - lernlogik
milestone: m-2
dependencies:
  - SG-53
documentation:
  - backlog/docs/konzept/doc-13 - Sprachgarten-–-Regeln-für-Übungen-aus-Fotos.md
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
priority: medium
type: feature
ordinal: 87000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die KI liefert zu einem Foto Wörter, Texte und Lückensätze (doc-13 P2). Die App darf sich darauf nicht verlassen: Sie muss offline prüfen, was sie übernimmt, die Wörter selbst Lexikon und eigenen Wörtern zuordnen und daraus eine Übungsfolge mit akzeptierten Antworten bauen (doc-4 R14). Bewertete Sätze dürfen nur freigeschaltete Grammatik nutzen (SG-48). Reine Fachlogik in `core.learner` und `core.session`, ohne SG-92 umsetzbar.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die Antwort wird nach doc-13 P3.1 geprüft; eine Antwort, die als Ganzes nicht passt, und die Status `nothing_found` und `unsuitable` sind unterscheidbar, einzelne Wörter und Sätze entfallen mit Grund
- [ ] #2 Wörter werden nach doc-13 P3.2 zugeordnet: Form vor Grundform, Homographe über die Bedeutung oder als Auswahl, eigenes Wort vor neuem Eintrag, veraltete Einträge als nicht gefunden
- [ ] #3 Sätze werden nach doc-13 P6.3 geprüft (Wörter der Lektion gelten als bekannt, Zielform bei nicht gefundenen Wörtern nur Grundform oder Alternative, alle Einheiten freigeschaltet)
- [ ] #4 Die Übungsfolge mit Erkennen, Abrufen und Satz und die einmalige Wiederholung falscher Antworten folgen doc-13 P7.1 und P7.2, Werte benannt in einer Konfiguration
- [ ] #5 Akzeptierte Antworten und Bewertung folgen doc-13 P7.1 und doc-4 R6 und R7.2
- [ ] #6 Alles ist mit JVM-Unit-Tests abgedeckt, darunter ein Foto ohne Text, ein Homograph, eine gesperrte Form im Satz und ein nicht gefundenes Wort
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
1. Bestehende Bausteine lesen (AiContentChecker, Formabgleich, Bewertung R6, Ablenker R9, Sitzungsregeln).
2. core.learner: Prüfung der Foto-Antwort (P3.1), Zuordnung (P3.2), Satzprüfung (P6.3), akzeptierte Antworten (P7.1).
3. core.session: Übungsfolge mit PhotoLessonRules (P7.2), einmalige Wiederholung falscher Antworten.
4. JVM-Unit-Tests inkl. Foto ohne Text, Homograph, gesperrte Form, nicht gefundenes Wort.
5. Build, Tests, spotless, lint; Review; PR.
<!-- SECTION:PLAN:END -->
