---
id: SG-58
title: Formtabellen und Gegenprüfung der Kennzeichnung im Lexikon-Werkzeug
status: To Do
assignee: []
created_date: '2026-12-18T07:03:48Z'
labels:
  - lexikon
  - lernlogik
milestone: m-2
dependencies:
  - SG-57
documentation:
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
  - backlog/docs/konzept/doc-6 - Sprachgarten-–-Datenquellen-für-das-Lexikon.md
priority: high
type: feature
ordinal: 45700
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Werkzeug unter tools/lexicon/ nach doc-11 G12 und G15.2: Formtabellen aus inflection erzeugen (regelmäßige Formen nach Regeln des Spanischen, Perfecto aus haber + Partizip, Zellen nach doc-11 G15.1), Einheiten je Zelle zuordnen, Kennzeichnung der Sätze gegenprüfen (streng und Hinweis nach doc-11 G12.2, feste Wendungen ausgenommen nach G11.3) und die Verbformen mit der Jehle-Verbdatenbank abgleichen. Die Datenbank liegt nur in der privaten Ablage und geht weder in die App noch ins Repo.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Formtabellen für Verben (ar, er, ir mit den Mustern des Katalogs), Nomen und Adjektive werden erzeugt und mit Unit-Tests abgedeckt
- [ ] #2 P12 aus doc-7 F10 wird geprüft: jede Abweichung ist durch ein Muster erklärt
- [ ] #3 Die Gegenprüfung meldet Fehler für strenge und Warnungen für übrige Einheiten nach doc-11 G12.2 und ist mit Unit-Tests abgedeckt
- [ ] #4 Vor dem Download ist die Lizenz der gewählten Aufbereitung der Jehle-Datenbank anhand ihrer Lizenzdatei bestätigt und die Quelle in doc-6 eingetragen
- [ ] #5 Der Abgleich mit der Jehle-Datenbank (P13) meldet Abweichungen als Warnung; Ablage und Sicherung stehen in tools/lexicon/README.md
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
