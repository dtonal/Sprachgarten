---
id: SG-31
title: README für das öffentliche Repository anlegen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-03T12:28:41Z'
updated_date: '2026-12-03T14:45:16Z'
labels:
  - setup
milestone: m-0
dependencies: []
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-und-MVP.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: medium
type: docs
ordinal: 34000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Das Repository ist öffentlich auf GitHub (doc-3 E19), hat aber keine README. Wer es öffnet, sieht nicht, worum es geht, in welchem Zustand es ist und wie man es baut. Die vorhandene CLAUDE.md richtet sich an Claude Code und ersetzt keine Projektbeschreibung für Menschen.

Rahmen aus dem Projekt: Die App ist für den Eigengebrauch von zwei Personen und wird nicht über einen Store oder als GitHub-Release verteilt. Es gibt keine APK-Downloads. Alles im Repo ist öffentlich, auch über die Git-Historie, deshalb gelten die Datenschutzregeln der CLAUDE.md. Die Lizenzfrage klärt ein eigener Task.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Im Projektwurzelverzeichnis liegt eine README, die kurz beschreibt, was Sprachgarten ist (Vokabellernen Spanisch und Schwedisch, Eigengebrauch) und welchen Stand das Projekt hat
- [ ] #2 Die README nennt die Voraussetzungen und Befehle zum Bauen und Testen (Build, Unit-Tests, Stil-Prüfung, Lint)
- [ ] #3 Die README sagt, dass keine APK veröffentlicht wird und das Projekt nicht für Beiträge von außen gedacht ist
- [ ] #4 Die README verweist auf die Konzept-Dokumente im Backlog und auf die Lizenz bzw. darauf, dass die Lizenz noch offen ist
- [ ] #5 Die README enthält keine Klarnamen, E-Mail-Adressen, Wohnorte oder persönlichen Pfade (Datenschutzregeln der CLAUDE.md)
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
1. README.md im Wurzelordner auf Deutsch: Was Sprachgarten ist (Vokabellernen Spanisch es-ES und Schwedisch sv-SE, Eigengebrauch, offline), Stand des Projekts (Grundgerüst, Workflow, Lexikon-Werkzeuge; App-Funktionen noch im Aufbau).
2. Voraussetzungen (JDK über Gradle-Toolchain, Android SDK, minSdk 35) und Befehle: assembleDebug, testDebugUnitTest, spotlessCheck, lint; Tests der Lexikon-Werkzeuge.
3. Hinweise: keine APK-Veröffentlichung, keine Beiträge von außen gedacht.
4. Verweise auf doc-2, doc-3 und die weiteren Dokumente unter backlog/docs/; Lizenz noch offen (SG-30), keine LICENSE-Datei in diesem Task.
5. Datenschutz prüfen (keine Namen, Pfade, Adressen).
6. Testobjekt für SG-16.1: PR mit Label low-risk und gh pr merge --auto --squash; beobachten, ob Auto-Merge bei laufenden Checks wartet, und Ergebnisse für SG-16.1 festhalten.
<!-- SECTION:PLAN:END -->
