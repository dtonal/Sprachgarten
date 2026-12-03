---
id: SG-25
title: Sitzungsplaner nach Zeitbudget umsetzen
status: To Do
assignee: []
created_date: '2026-12-02T18:38:05Z'
updated_date: '2026-12-03T17:38:51Z'
labels:
  - app
  - lernlogik
milestone: m-1
dependencies:
  - SG-18
  - SG-20
  - SG-23
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
priority: high
type: feature
ordinal: 26000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Der Lernende wählt nur eine Dauer, die App entscheidet, was drankommt (doc-2 #8–#10). Neue Wörter kommen nach Häufigkeitsrang ins Training, ohne Einstufungstest und ohne manuelle Pflege. Ihre Zahl richtet sich nach der Trefferquote der letzten Sitzungen. Fällige Wiederholungen bestimmt FSRS. Die Regeln für Länge, Mischung und Dosierung legt SG-18 fest. Die Lernregeln pro Antwort setzt SG-23 um, die Einträge nach Häufigkeit liefert die Lexikon-DB (SG-20).

Der Planer gehört nach `core.session`, bleibt frei von Android-Abhängigkeiten und läuft immer offline (doc-3 E18).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Alle Regeln aus dem Regel-Dokument von SG-18 sind in core.session umgesetzt
- [ ] #2 Neue Wörter kommen nach Häufigkeitsrang ins Training, übersprungen werden ignorierte und im Lexikon veraltete Einträge
- [ ] #3 Die Zahl neuer Wörter passt sich der Trefferquote der letzten auswertbaren Antworten an (doc-8 S4) und hält die Grenzen aus SG-18 ein
- [ ] #4 JVM-Unit-Tests decken ab: erste Sitzung, normaler Tag, Rückstau nach einer Pause, schwache und starke Trefferquote, abgebrochene Sitzung
- [ ] #5 Die Schwellwerte liegen als Konfiguration vor und lassen sich ohne Änderung der Logik anpassen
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
