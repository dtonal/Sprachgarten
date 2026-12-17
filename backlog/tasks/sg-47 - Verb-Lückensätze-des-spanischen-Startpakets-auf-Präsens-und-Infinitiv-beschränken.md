---
id: SG-47
title: >-
  Verb-Lückensätze des spanischen Startpakets auf Präsens und Infinitiv
  beschränken
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-17T06:27:24Z'
updated_date: '2026-12-17T09:02:04Z'
labels:
  - lexikon
  - lernlogik
milestone: m-1
dependencies: []
documentation:
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
  - >-
    backlog/docs/konzept/doc-7 -
    Sprachgarten-–-Austauschformat-für-Lexikon-Daten.md
  - tools/lexicon/enrichment/anweisung.md
  - tools/lexicon/README.md
priority: high
type: task
ordinal: 29600
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Rückmeldung aus der ersten Nutzung (SG-28): Der Lückensatz (Stufe 4, doc-4 R8) verlangt Konjugationen, die die App nie eingeführt hat. Eine Auswertung des Startpakets (17.12.2026) ergab für die 153 Verb-Lückensätze: rund 105 im Präsens, 15 im Infinitiv, 18 Partizipien im Perfekt (*he [[comido]]*), 12 im Indefinido (*hablé*, *vino*, *murió*), je ein Konditional (*debería*) und ein Imperativ (*siéntate*). Für einen Anfänger ist das Präsens die erste Zeitform; Perfekt, Indefinido und weitere sollen erst kommen, wenn die App sie als eigene Lerneinheiten einführt (Spike zur Konjugation, m-2).

Entscheidung des Entwicklers (17.12.2026): Die Verb-Lückensätze des Startpakets werden bereinigt, sodass die markierte Form nur Präsens Indikativ oder Infinitiv ist. Das gilt auch für Wendungen mit Verb (*tener que*). Weitere passende Formen (`otherForms`) in anderen Zeiten dürfen als akzeptierte Antworten bleiben, weil sie nicht verlangt werden.

Rahmen:
- Die Bereinigung erledigt Claude Code ohne API-Zugriff, wie beim Probepaket (doc-3 E15). Es entstehen keine API-Kosten.
- Die echten Lexikon-Daten liegen privat in `../Sprachgarten-lexikon/` (doc-6 Q5) und kommen nicht ins Repo. Ins Repo kommen nur die Regel in der Arbeitsanweisung und die Doku.
- Eintrags-IDs bleiben, geänderte Sätze ändern das Lernziel nicht (doc-7 F4 Regel 2). Der Lernstand bleibt erhalten.
- SG-28 testet das Update mit neuer Lexikon-Version; die bereinigte Version kann dafür dienen.
- Unabhängig davon zeigt SG-46 die Grundform als Hinweis im Lückensatz.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Im spanischen Lexikon der privaten Ablage ist jede markierte Verbform in Lückensätzen von Verben und Wendungen mit Verb Präsens Indikativ oder Infinitiv
- [ ] #2 Ersetzte Sätze erfüllen die Satzregeln der Arbeitsanweisung (kurz, einfach, Lücke eindeutig aus der Übersetzung, es-ES), und jedes Verb hat weiterhin mindestens einen brauchbaren Lückensatz
- [ ] #3 Eintrags-IDs sind unverändert, `enrich.py check` meldet keine Fehler, Warnungen sind einzeln angesehen
- [ ] #4 Die Lexikon-Datei für die App ist mit erhöhter Lexikon-Version neu gebaut, und die Sicherung in Google Drive ist aktualisiert (SG-10.6)
- [ ] #5 `tools/lexicon/enrichment/anweisung.md` schreibt für künftige Pakete vor, dass Verb-Lückensätze nur Präsens Indikativ oder Infinitiv markieren, bis Konjugation als eigene Lerneinheiten eingeführt ist
- [ ] #6 Die Liste der geänderten Einträge (nur IDs und Zeitform vorher, keine Lexikon-Inhalte) steht in den Task-Notizen
- [ ] #7 Die App mit dem neuen Lexikon ist im Emulator gestartet und zeigt einen bereinigten Lückensatz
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
1. Verb-Lückensätze in lexicon/es.json der privaten Ablage auswerten: markierte Formen außerhalb von Präsens Indikativ und Infinitiv finden (auch präsensgleiche Formen mit Vergangenheitskontext wie 'Ayer visitamos').
2. Betroffene Sätze ersetzen, nur das Feld examples, in es.json und gleich in den Paketdateien package-NNN.output.json (kein erneutes merge, weil es.json nach dem Merge Hinweise und Synonyme bekommen hat).
3. enrich.py check für alle Pakete, Warnungen einzeln ansehen; Schema- und Regelprüfung von es.json.
4. Lexikon-Datei mit erhöhter Version bauen, App im Emulator mit bereinigtem Lückensatz prüfen.
5. Sicherung erzeugen und nach Google Drive hochladen.
6. Regel in tools/lexicon/enrichment/anweisung.md ergänzen (ggf. pruefung.md), Liste der geänderten IDs mit Zeitform in die Notizen.
<!-- SECTION:PLAN:END -->
