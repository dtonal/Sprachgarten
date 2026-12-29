---
id: SG-139
title: Neue Wörter beginnen mit einer kurzen Einführung statt mit Raten
status: To Do
assignee: []
created_date: '2026-12-29T10:24:56Z'
updated_date: '2026-12-29T12:35:57Z'
labels:
  - lernlogik
  - ui
milestone: m-4
dependencies:
  - SG-131
documentation:
  - backlog/docs/konzept/doc-17 - Sprachgarten-–-Didaktischer-Ausbau.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
priority: medium
type: feature
ordinal: 142000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-17 D4. Ein neues Wort beginnt heute mit der Auswahl aus vier Bedeutungen, ohne Einführung (doc-4 R3). Wer falsch rät, hat sich zuerst eine falsche Bedeutung vorgestellt. Eine kurze Einführung vermeidet das. Sie zeigt:
- das Wort mit Audio
- die Hauptbedeutung
- einen Beispielsatz mit Übersetzung
- die Knöpfe „Weiter“ und „Kenne ich schon“

Die erste Übung kommt erst nach einigen anderen Übungen. Sonst fragt sie nur ab, was gerade noch auf dem Bildschirm stand.

Hat das neue Wort einen bekannten Verwandten in der Wortfamilie, empfiehlt doc-17 diesen als Hinweis zum Erschließen statt der fertigen Bedeutung. Das gehört zu SG-143.

Braucht SG-131. Dort entscheidet der Entwickler anhand des Antwortprotokolls, ob die Einführung kommt. Fällt die Entscheidung dagegen, wird dieser Task archiviert.

**Abschnitte:** doc-17 D4; doc-4 R2, R3, R4, R14; doc-8 S1, S4.1, S5, S5.2; doc-11 G11.2
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Beim ersten Kontakt zeigt die App vor der ersten Übung eine Einführung mit Wort, Audio, Hauptbedeutung, einem sichtbaren Beispielsatz mit Übersetzung (doc-11 G11.2), „Weiter“ und „Kenne ich schon“
- [ ] #2 „Kenne ich schon“ wirkt wie bisher nach doc-4 R4
- [ ] #3 Die Einführung ist keine Antwort: kein Eintrag im Antwortprotokoll, keine FSRS-Bewertung, zählt nicht für die Trefferquote (doc-8 S4.1)
- [ ] #4 Die erste Übung folgt nach dem Abstand aus doc-8 S5, nicht direkt; die Kontakte eines neuen Worts nach doc-8 S5.2 bleiben erhalten; per Unit-Test geprüft
- [ ] #5 Die geschätzte Dauer der Einführung geht in die Planung ein (doc-8 S1)
- [ ] #6 Mit „Ohne Ton“ spielt die Einführung nichts automatisch ab (doc-4 R2)
- [ ] #7 doc-4 R3, R4 und R14 sowie doc-8 S1 und S5.2 beschreiben die Einführung
- [ ] #8 Im Emulator geprüft und per Screenshot belegt
- [ ] #9 CHANGELOG.md unter „Noch nicht ausgeliefert“ ergänzt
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
