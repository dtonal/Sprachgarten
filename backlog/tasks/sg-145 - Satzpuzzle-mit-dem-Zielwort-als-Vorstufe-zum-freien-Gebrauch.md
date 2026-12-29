---
id: SG-145
title: Satzpuzzle mit dem Zielwort als Vorstufe zum freien Gebrauch
status: To Do
assignee: []
created_date: '2026-12-29T10:26:03Z'
updated_date: '2026-12-29T12:36:04Z'
labels:
  - lernlogik
  - ui
milestone: m-4
dependencies: []
documentation:
  - backlog/docs/konzept/doc-17 - Sprachgarten-–-Didaktischer-Ausbau.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: low
type: feature
ordinal: 148000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-17 D8.4. Die Wortleiter endet beim Lückensatz (doc-4 R8). Dort wird ein einzelnes Wort in einen fertigen Satz eingesetzt. Einen Satz mit dem Wort selbst zu bauen, ist der nächste Schritt zum freien Gebrauch („Stufe 5“, doc-2 Abschnitt 5).

Das Satzpuzzle der Satzbau-Einheiten (doc-11 G9.1) lässt sich offline eindeutig bewerten. Es eignet sich deshalb als Vorstufe: aus Kacheln einen Satz mit dem Zielwort bauen, die deutsche Übersetzung ist vorgegeben.

Zu entscheiden ist mit dem Entwickler:
- Wird das Puzzle eine neue Endstufe der Wortleiter oder eine Variante für Wörter, die sitzen?
- Wie wirkt es auf Leiter und FSRS?

doc-3 E11 sieht eine Trennung von Verstehen und Sprechen erst mit Stufe 5 vor. Die Entscheidung kann E11 deshalb berühren.

**Abschnitte:** doc-17 D8.4; doc-4 R2, R8; doc-11 G9.1, G11.2, G14.3; doc-3 E11; doc-2 Abschnitt 5
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Stufe, Wirkung auf Leiter, Endstufe und FSRS sind mit dem Entwickler entschieden und in doc-4 festgehalten; berührt das E11, ist doc-3 ergänzt
- [ ] #2 Die Übung zeigt die deutsche Übersetzung und gemischte Kacheln eines sichtbaren Satzes mit dem Zielwort (doc-11 G11.2); Kacheln, Prüfung und Auflösung folgen doc-11 G9.1
- [ ] #3 Bewertung nach doc-11 G14.3 für den Eintrag des Zielworts; per Unit-Test geprüft
- [ ] #4 Eine Leiteränderung, die bestehende Lernstände berührt, erhöht rulesVersion und überführt die Stände ohne Zurücksetzen
- [ ] #5 Im Emulator geprüft und per Screenshot belegt
- [ ] #6 CHANGELOG.md unter „Noch nicht ausgeliefert“ ergänzt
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
