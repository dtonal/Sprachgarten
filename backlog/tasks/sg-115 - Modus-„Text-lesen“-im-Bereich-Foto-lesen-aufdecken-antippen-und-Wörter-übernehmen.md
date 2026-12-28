---
id: SG-115
title: >-
  Modus „Text lesen“ im Bereich Foto: lesen, aufdecken, antippen und Wörter
  übernehmen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-28T10:23:44Z'
updated_date: '2026-12-28T16:01:36Z'
labels:
  - ki
  - ui
  - lernlogik
milestone: m-2
dependencies:
  - SG-114
documentation:
  - >-
    backlog/docs/konzept/doc-15 -
    Sprachgarten-–-Regeln-für-das-Lesen-von-Texten-aus-Fotos.md
  - backlog/docs/konzept/doc-13 - Sprachgarten-–-Regeln-für-Übungen-aus-Fotos.md
priority: medium
type: feature
ordinal: 111000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Oberfläche des Modus „Text lesen“ (doc-15 T1, T4, T5, T6.4, T7, T8, T9.3): Umschalter im Bereich Foto, Hinweis beim ersten Mal, Foto, Galerie und Text einfügen, Vorschau mit „Text lesen“, Warten, Leseansicht mit satzweiser Übersetzung, „Alle Übersetzungen zeigen“, Erklärungen, Antippen mit Aktionen, Vorschläge, Vorlesen, Melden, Liste mit Löschen. Ändert CHANGELOG.md.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Der Bereich Foto hat die Modi Übungen und Text lesen; der zuletzt gewählte bleibt in den Geräteeinstellungen (T1)
- [ ] #2 Der Hinweis aus T6.4 erscheint vor dem ersten Lesetext, getrennt vom Hinweis der Foto-Lektion
- [ ] #3 Text einfügen zeigt Zeichenzahl und Vorab-Ersetzungen und sperrt das Senden über 3000 Zeichen
- [ ] #4 Die Leseansicht zeigt Übersetzungen satzweise und gesamt aufdeckbar, Erklärungen, Platzhalter, Antippen nach T4.2 und Vorlesen; ein gespeicherter Lesetext ist offline vollständig lesbar (T4.3)
- [ ] #5 Vormerken, Sammeln, Als eigenes Wort übernehmen und Zurücknehmen wirken nach T5 aus Karte und Vorschlagsliste
- [ ] #6 Sperren und Fehler verhalten sich nach T7; die Liste der Lesetexte bleibt ohne Netz nutzbar
- [ ] #7 Melden nach T9.3 und Löschen nach T8 funktionieren; Lesedaten werden nach T9.2 geschrieben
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
1. Bestand sichten: Foto-Bereich (core.ui.photo), TextReadingService/Archiv (SG-114), Fachlogik (SG-112), Protokolle (SG-113).
2. Geräteeinstellungen: zuletzt gewählter Modus und Hinweis bestätigt.
3. ViewModel für Text lesen: Quellen, Textfeld mit Vorab-Ersetzung und Zeichengrenze, Vorschau, Warten, Fehler nach T7, Liste mit Löschen.
4. Leseansicht: satzweise und gesamt aufdeckbar, Erklärungen, Platzhalter, Antippen mit Karte, Vorschläge, Vorlesen, Melden, Lesedaten.
5. Strings, CHANGELOG, Unit-Tests für ViewModels, Emulator-Prüfung mit Screenshots.
<!-- SECTION:PLAN:END -->
