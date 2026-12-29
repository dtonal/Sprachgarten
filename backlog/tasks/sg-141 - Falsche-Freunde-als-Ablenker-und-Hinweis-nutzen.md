---
id: SG-141
title: Falsche Freunde als Ablenker und Hinweis nutzen
status: To Do
assignee: []
created_date: '2026-12-29T10:25:49Z'
updated_date: '2026-12-29T12:35:59Z'
labels:
  - lernlogik
  - ui
milestone: m-4
dependencies:
  - SG-134
documentation:
  - backlog/docs/konzept/doc-17 - Sprachgarten-–-Didaktischer-Ausbau.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
priority: low
type: enhancement
ordinal: 144000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-17 D7.3. Manche spanischen Wörter klingen wie ein deutsches Wort, bedeuten aber etwas anderes:
- *el gimnasio* ist ein Fitnessstudio, kein Gymnasium
- *el bufete* ist eine Kanzlei, kein Büfett
- *constipado* heißt erkältet, nicht verstopft

Deutschsprachige übernehmen hier leicht die falsche Bedeutung. Gerade dieser Fehler ist peinlich und hält sich.

Die deutsche Scheinbedeutung ist deshalb der beste Ablenker auf Stufe 1 und 2. Sie ist eindeutig falsch und genau die Verwechslung, die vorkommt. In der Rückmeldung und in den Wortdetails warnt ein Hinweis vor dem falschen Freund.

Braucht SG-134. Dieser Task liefert die falschen Freunde mit Scheinwort und richtiger Bedeutung.

**Abschnitte:** doc-17 D7.3; doc-4 R9
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Hat ein Eintrag einen falschen Freund, ist dessen deutsche Scheinbedeutung auf Stufe 1 und 2 einer der Ablenker, sofern sie nach doc-4 R9 eindeutig falsch ist
- [ ] #2 Die Rückmeldung nach jeder Antwort zu solchen Einträgen und die Wortdetails zeigen den Hinweis „Falscher Freund: nicht …“
- [ ] #3 Wird die Scheinbedeutung gewählt, wird die Antwort mit eigener Kategorie protokolliert
- [ ] #4 doc-4 R9 ist ergänzt; per Unit-Test geprüft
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
