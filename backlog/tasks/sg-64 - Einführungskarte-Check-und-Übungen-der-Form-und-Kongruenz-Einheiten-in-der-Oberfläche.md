---
id: SG-64
title: >-
  Einführungskarte, Check und Übungen der Form- und Kongruenz-Einheiten in der
  Oberfläche
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-18T07:04:40Z'
updated_date: '2026-12-21T18:13:51Z'
labels:
  - lernlogik
  - ui
milestone: m-2
dependencies:
  - SG-63
  - SG-60
documentation:
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
priority: high
type: feature
ordinal: 46300
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Oberfläche nach doc-11 G9 und G10 für die Leitern Form, Kontrast und Kongruenz: Einführungskarte mit Verstanden, üben und Kenne ich schon, Check, Auswahl einer Form, Form tippen, Lücke im Satz mit Grundform als Hinweis, Regel ansehen, Übersicht der freigeschalteten Einheiten, Anzeige der Zellen über das Sprachmodul. Texte über strings.xml.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Einführungskarte und Check funktionieren nach doc-11 G10.1 und G10.2
- [ ] #2 Die Übungen der Leitern Form, Kontrast und Kongruenz funktionieren nach doc-11 G9.1, die Zellen zeigt das Sprachmodul an
- [ ] #3 Die Karte lässt sich nach der Freischaltung wieder öffnen (Übung, nach falscher Antwort, Übersicht)
- [ ] #4 Im Emulator mit dem echten Lexikon geprüft, Screenshots als Nachweis; CHANGELOG ergänzt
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
1. TrainingSession und UnitAnswerRecorder für Form, Kontrast und Kongruenz an die Trainingsansicht und Zusammenfassung anbinden. Satzbau bleibt SG-65. 2. Einführungskarte, beide Einstiege und Check nach G10 umsetzen und Freischaltungen über onIntroduction melden. 3. Formauswahl, Tippen und Satzlücken nach G9 mit Zellanzeigen des Sprachmoduls und Texten aus strings.xml ergänzen. Regel aus Übung, Fehleransicht und Übersicht erneut öffnen. 4. Übergänge und Worttraining mit Tests absichern, Gradle-Prüfungen ausführen, im Emulator mit echtem Lexikon prüfen, Screenshots unter captures/sg-64 sichern und CHANGELOG ergänzen.
<!-- SECTION:PLAN:END -->
