---
id: SG-144
title: Passende Reaktion im Gespräch wählen
status: To Do
assignee: []
created_date: '2026-12-29T10:26:00Z'
updated_date: '2026-12-29T12:36:03Z'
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
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
priority: low
type: feature
ordinal: 147000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-17 D7.6. Gespräche bestehen aus Paaren von Äußerung und erwarteter Reaktion, zum Beispiel:
- *¡Muchas gracias!* → *De nada*
- *¿Qué tal?* → *Bien, ¿y tú?*
- *Lo siento* → *No pasa nada*
- *¡Buen provecho!* → *Igualmente*

Wer die Wendungen einzeln kennt, reagiert im Gespräch trotzdem oft nicht schnell genug. Feste Wendungen sind heute eigene Einträge mit Bedeutung (doc-4 R10). Wie man auf sie antwortet, übt die App nicht.

Übung: Eine Äußerung wird gezeigt und vorgelesen, der Lernende wählt aus drei Reaktionen die passende. Das ist eine Vorstufe zu den Dialogen, die doc-12 I15 für später vorsieht.

Braucht SG-134. Dieser Task liefert die Reaktionspaare im Lexikon.

**Abschnitte:** doc-17 D7.6; doc-4 R10; doc-8 S2; doc-12 I15
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die Übung zeigt und spielt eine Äußerung und bietet drei Reaktionen, genau eine üblich; Ablenker sind Reaktionen anderer Paare, die nicht passen
- [ ] #2 Es kommen nur Wendungen vor, die der Lernende kennt (Status „im Training“ oder „sitzt“)
- [ ] #3 Wo die Übung läuft und ob sie den Lernstand der Wendung ändert, ist mit dem Entwickler entschieden und in doc-4 R10 bzw. doc-8 festgehalten; per Unit-Test geprüft
- [ ] #4 Nach der Antwort lässt sich das ganze Paar anhören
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
