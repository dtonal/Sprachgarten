---
id: SG-62
title: Sichtbarkeit der Sätze nach Grammatik-Einheiten und Wortleiter anpassen
status: To Do
assignee: []
created_date: '2026-12-18T07:04:32Z'
labels:
  - lernlogik
milestone: m-2
dependencies:
  - SG-61
documentation:
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
priority: high
type: feature
ordinal: 46100
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Nach doc-11 G11.2 und G11.4: Die App zeigt nur Sätze, deren Einheiten freigeschaltet sind. Lückensatz der Wortleiter nur aus sichtbaren Sätzen, Ersatzübung aus Stufe 3 bewertet wie Stufe 4, wenn kein Satz sichtbar ist. Verben enden auf der Wortleiter bei Stufe 3 außer mit Infinitiv-Satz. Bewertung OTHER_FORM_OF_WORD im Lückensatz der Wortleiter (G14.4).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die Sichtbarkeitsregel ist zentral umgesetzt und mit Unit-Tests abgedeckt (auch unbekannte Einheiten-IDs)
- [ ] #2 Ersatzübung und Endstufe der Verben sind umgesetzt und getestet; im Emulator geprüft
- [ ] #3 Nach einem Update mit dem neuen Lexikon ist ohne freigeschaltete Einheit kein Satz sichtbar, Wörter auf Stufe 4 bekommen die Ersatzübung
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
