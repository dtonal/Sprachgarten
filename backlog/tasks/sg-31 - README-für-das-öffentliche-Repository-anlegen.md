---
id: SG-31
title: README für das öffentliche Repository anlegen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-03T12:28:41Z'
updated_date: '2026-12-03T14:46:04Z'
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
- [x] #1 Im Projektwurzelverzeichnis liegt eine README, die kurz beschreibt, was Sprachgarten ist (Vokabellernen Spanisch und Schwedisch, Eigengebrauch) und welchen Stand das Projekt hat
- [x] #2 Die README nennt die Voraussetzungen und Befehle zum Bauen und Testen (Build, Unit-Tests, Stil-Prüfung, Lint)
- [x] #3 Die README sagt, dass keine APK veröffentlicht wird und das Projekt nicht für Beiträge von außen gedacht ist
- [x] #4 Die README verweist auf die Konzept-Dokumente im Backlog und auf die Lizenz bzw. darauf, dass die Lizenz noch offen ist
- [x] #5 Die README enthält keine Klarnamen, E-Mail-Adressen, Wohnorte oder persönlichen Pfade (Datenschutzregeln der CLAUDE.md)
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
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

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-03 Umsetzung:
- README.md im Wurzelordner auf Deutsch angelegt: Zweck, Stand, Voraussetzungen und Befehle, Verteilung und Beiträge, Dokumentation, Lizenz.
- Fakten aus dem Repo geprüft: minSdk 35 (app/build.gradle.kts), Daemon-JVM über Toolchain (gradle/gradle-daemon-jvm.properties), Hilt und ArchitectureTest vorhanden, Lexikon-Tests wie in ci.yml. Links auf doc-2 und doc-3 zeigen auf vorhandene Dateien.
- Lizenz: SG-30 ist offen. Die README sagt, dass die Lizenz noch nicht festgelegt ist; keine LICENSE-Datei in diesem Task.
- Abweichung vom Plan: keine.
- Auto-Merge: Der PR ist nach doc-5 K12 low-risk (nur README.md im Wurzelordner und diese Task-Datei, kein Code). Er ist das Testobjekt für SG-16.1.

DoD: #1–#4 entfallen, der Diff ändert nur README.md und die Task-Datei, keinen Code und keine UI. #6: README und Task-Datei auf private Daten geprüft, keine gefunden.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
README.md für das öffentliche Repository angelegt: beschreibt Sprachgarten (Vokabellernen Spanisch und Schwedisch, Eigengebrauch, offline) und den frühen Projektstand, nennt Voraussetzungen und Befehle für Build, Unit-Tests, Stil, Lint und die Lexikon-Werkzeuge, stellt klar, dass keine APK veröffentlicht wird und keine Beiträge von außen vorgesehen sind, und verweist auf die Konzept-Dokumente sowie auf die noch offene Lizenz (SG-30).
<!-- SECTION:FINAL_SUMMARY:END -->
