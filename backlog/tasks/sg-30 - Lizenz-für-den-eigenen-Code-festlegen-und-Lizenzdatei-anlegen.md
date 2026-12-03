---
id: SG-30
title: Lizenz für den eigenen Code festlegen und Lizenzdatei anlegen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-03T12:28:38Z'
updated_date: '2026-12-03T14:09:35Z'
labels:
  - setup
milestone: m-0
dependencies: []
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - backlog/docs/konzept/doc-6 - Sprachgarten-–-Datenquellen-für-das-Lexikon.md
priority: medium
type: docs
ordinal: 33000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Das Repository ist öffentlich (doc-3 E19). Laut E19, Punkt 6, gibt es bisher bewusst keine Lizenzdatei: Der Code darf angesehen, aber nicht weiterverwendet werden, und ob eine Open-Source-Lizenz hinzukommt, ist offen (auch unter den offenen Punkten von doc-3 geführt). Der Entwickler will das jetzt klären und eine Lizenzdatei im Projekt haben.

Zu beachten: Die Lizenz für den eigenen Code ist getrennt von den Lizenzen der Lexikon-Daten (doc-6). Die spanische Quelle steht unter CC BY-NC-SA 4.0, die schwedische Kelly-Liste unter CC BY-SA 3.0 bzw. CC BY 4.0. Abgeleitete Daten liegen derzeit privat und nicht im Repo. Die Code-Lizenz darf nicht den Eindruck erwecken, auch für diese Daten zu gelten.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Der Entwickler hat entschieden, unter welcher Lizenz der eigene Code steht (Open-Source-Lizenz oder ausdrücklich alle Rechte vorbehalten), und die Entscheidung mit Begründung steht in doc-3 E19; der offene Punkt dort ist erledigt
- [ ] #2 Im Projektwurzelverzeichnis liegt eine Lizenzdatei mit dem vollständigen Lizenztext, ohne Klarnamen oder E-Mail-Adresse (Datenschutzregeln der CLAUDE.md)
- [ ] #3 Die Lizenzdatei oder ein Hinweis daneben stellt klar, dass Lexikon-Daten aus Fremdquellen eigenen Lizenzen unterliegen und nicht unter die Code-Lizenz fallen
- [ ] #4 GitHub erkennt die Lizenz in der Repo-Übersicht (falls eine Standardlizenz gewählt wurde)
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
1. Entscheidung des Entwicklers einholen: Lizenz für den eigenen Code (Open-Source-Lizenz oder alle Rechte vorbehalten), Rechteinhaber-Angabe ohne Klarnamen, Ort des Hinweises zu den Lexikon-Daten, Geltungsbereich (Code, Dokumente, eigene Testdaten).
2. Lizenzdatei im Projektwurzelverzeichnis mit dem unveränderten Standardtext anlegen, damit GitHub sie erkennt.
3. Hinweis zu den Fremddaten (Kelly-Liste, ELELex, siehe doc-6) in eigener Datei neben der Lizenzdatei, nicht im Lizenztext selbst.
4. doc-3 E19 Punkt 6 und „Bewusst vertagt“ aktualisieren, Entscheidung mit Begründung festhalten.
5. Diff auf private Angaben prüfen, nach dem Merge die Lizenzerkennung auf GitHub prüfen.
<!-- SECTION:PLAN:END -->
