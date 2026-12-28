---
id: SG-112
title: Lesetexte im Kern prüfen, Wörter zuordnen und Vorschläge bilden
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-28T10:22:53Z'
updated_date: '2026-12-28T11:32:25Z'
labels:
  - ki
  - lernlogik
milestone: m-2
dependencies:
  - SG-97
documentation:
  - >-
    backlog/docs/konzept/doc-15 -
    Sprachgarten-–-Regeln-für-das-Lesen-von-Texten-aus-Fotos.md
  - backlog/docs/konzept/doc-13 - Sprachgarten-–-Regeln-für-Übungen-aus-Fotos.md
priority: medium
type: feature
ordinal: 108000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Fachlogik für den Modus „Text lesen“ (doc-15, SG-97), ohne Android und ohne Anfrage an die KI. Prüfung der Antwort nach T3, Vorab-Ersetzung von E-Mail-Adressen und Telefonnummern im eingefügten Text (T6.2), Stand und Aktionen je Wort (T5.2), Zurücknehmen (T5.4) und Vorschläge „Wörter aus diesem Text“ (T5.5). Werte aus T11 als benannte Konfiguration. Zunächst nur Spanisch.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die Prüfung nach doc-15 T3 verwirft eine ungültige Antwort als Ganzes und einzelne Sätze, Erklärungen und Glossar-Wörter einzeln, mit Gründen ohne Text
- [ ] #2 Die Vorab-Ersetzung ersetzt E-Mail-Adressen und Telefonnummern durch Platzhalter und meldet die Zahl der Ersetzungen (T6.2)
- [ ] #3 Stand und mögliche Aktionen je Wort folgen der Tabelle in T5.2, auch für pausierte, gesperrte, ignorierte und schon vorgemerkte Wörter
- [ ] #4 Zurücknehmen entfernt nur Vormerkungen und Funde, die der Lesetext selbst angelegt hat, und Vormerkungen nur ohne Lernstand (T5.4)
- [ ] #5 Die Vorschläge liefern höchstens 8 Lexikon-Einträge nach Häufigkeitsrang und 5 nicht gefundene Glossar-Wörter in Textreihenfolge, ohne Vorauswahl (T5.5)
- [ ] #6 Die Logik liegt in core.learner und ist mit JVM-Unit-Tests abgedeckt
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
1. Bestehende Fachlogik der Foto-Lektion (PhotoLessonChecker, PhotoLessonReview, LexiconWishes, StoryWords, TextNormalizer) als Vorbild lesen.
2. ReadingText-Modell und ReadingRules (T11) in core.learner anlegen.
3. ReadingTextChecker (T3): Schema, Sätze, Erklärungen, Glossar einzeln verwerfen, Gründe ohne Text.
4. PastedTextScrubber (T6.2): E-Mail und Telefon durch Platzhalter ersetzen, Zahl melden.
5. ReadingWordActions (T5.2) und Zurücknehmen (T5.4).
6. ReadingSuggestions (T5.5).
7. JVM-Unit-Tests, Build, spotless, lint, Review, PR.
<!-- SECTION:PLAN:END -->
