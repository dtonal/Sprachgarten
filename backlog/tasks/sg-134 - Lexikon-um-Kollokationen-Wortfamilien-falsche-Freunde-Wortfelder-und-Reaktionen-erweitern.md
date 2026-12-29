---
id: SG-134
title: >-
  Lexikon um Kollokationen, Wortfamilien, falsche Freunde, Wortfelder und
  Reaktionen erweitern
status: To Do
assignee: []
created_date: '2026-12-29T10:23:27Z'
updated_date: '2026-12-29T12:35:51Z'
labels:
  - lexikon
  - daten
  - ki
milestone: m-4
dependencies: []
references:
  - SG-34
documentation:
  - backlog/docs/konzept/doc-17 - Sprachgarten-–-Didaktischer-Ausbau.md
  - >-
    backlog/docs/konzept/doc-7 -
    Sprachgarten-–-Austauschformat-für-Lexikon-Daten.md
  - backlog/docs/konzept/doc-6 - Sprachgarten-–-Datenquellen-für-das-Lexikon.md
  - tools/lexicon/README.md
priority: medium
type: feature
ordinal: 137000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-17 D7. Das Lexikon kennt Wörter, Formen, Beispielsätze und feste Wendungen. Für vertiefte Wortschatzarbeit fehlen fünf Angaben:
- **Kollokationen** (D7.1): *tomar una decisión*
- **Wortfamilien** (D7.2): *trabajar – el trabajo – el trabajador*
- **Falsche Freunde** (D7.3): *el gimnasio* ist kein Gymnasium
- **Enge Wortfelder** (D7.5): Farben, Wochentage, Besteck
- **Reaktionen** auf feste Wendungen (D7.6): *¡Muchas gracias!* → *De nada*

Sechs Umsetzungs-Tasks brauchen diese Daten: SG-135, SG-138, SG-141, SG-142, SG-143 und SG-144.

Die Angaben entstehen bei der Lexikon-Aufbereitung per LLM nach dem Muster aus doc-3 E15. Abgestimmt mit SG-34 (weitere Pakete) wird jeder Eintrag nur einmal angereichert. Die Befehle mit API-Zugriff (`enrich_batch.py submit` und `collect`) führt nur der Entwickler aus (CLAUDE.md, Secrets). Ändert sich das Room-Schema der Lexikon-DB, werden im selben PR das Werkzeug angepasst und das Testlexikon neu gebaut. Quelldaten und das echte Lexikon bleiben privat (doc-6 Q5).

**Abschnitte:** doc-17 D7; doc-7 F2, F7, F8; doc-6 Q3, Q5; doc-3 E8, E15
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 doc-7 beschreibt die fünf neuen Angaben mit Format, Pflicht oder optional und Beispielen
- [ ] #2 Kollokationen nennen das Lemma des Eintrags, die Verbindung auf Spanisch und ihre deutsche Entsprechung
- [ ] #3 Wortfamilien und Reaktionen verweisen nur auf vorhandene Einträge oder werden bei fehlendem Ziel verworfen; das prüft die Aufbereitung automatisch
- [ ] #4 Falsche Freunde nennen das deutsche Scheinwort und die richtige Bedeutung
- [ ] #5 Wortfelder kommen aus einer festen, in doc-7 festgehaltenen Liste; ein Eintrag hat höchstens eines
- [ ] #6 Die Plausibilitätsprüfungen der Aufbereitung decken die neuen Angaben ab und sind mit den Tests unter tools/lexicon geprüft
- [ ] #7 Die Lexikon-DB stellt die Angaben bereit; Lexikon-Schema, build_db.py und Testlexikon sind im selben PR angepasst, und das Testlexikon enthält Beispiele jeder Angabe
- [ ] #8 Die Anreicherung des echten Lexikons ist vorbereitet (submit --dry-run); die Befehle für submit und collect sind dem Entwickler genannt
- [ ] #9 Nach Übernahme ist die Sicherung der privaten Ablage aktualisiert (tools/lexicon/README.md, Abschnitt „Sicherung“)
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
