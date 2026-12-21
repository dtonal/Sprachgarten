---
id: SG-40
title: Anbindung von KI-Diensten in der App entscheiden (E16)
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-05T19:39:26Z'
updated_date: '2026-12-21T18:14:02Z'
labels:
  - konzept
  - ki
milestone: m-2
dependencies: []
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: high
type: spike
ordinal: 46000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Der erste Ausbau nach dem MVP sind KI-generierte Inhalte, die zum Lernstand passen und vor bzw. zu Beginn einer Sitzung erzeugt werden (Entscheidung des Entwicklers vom 05.12.2026, doc-2 Abschnitt 5). Damit braucht die App erstmals Netz und Zugang zu einem KI-Dienst. doc-3 E16 hat diese Entscheidung bewusst bis hierher vertagt und nennt drei Wege: API-Key direkt in der App, schlanker Weiterleitungsdienst, eigenes Backend.

Vorüberlegung aus der Planung (05.12.2026), im Spike zu diskutieren:
- Ein Key in der App landet in jedem Build unter app/build/ im Projektordner und wäre damit für Claude Code lesbar (Konflikt mit CLAUDE.md, Abschnitt Secrets). Er ließe sich außerdem aus der APK auslesen; bei Geräteverlust müsste er widerrufen und die APK neu verteilt werden.
- Ein Weiterleitungsdienst hält den Key außerhalb von App und Projektordner, die App bekommt nur ein schwaches Geräte-Token, und der Dienst kann ein Limit pro Tag und Gerät setzen. Vorläufige Empfehlung, noch nicht entschieden.

Die Regeln für die Inhalte selbst (Inhaltsarten, Zeitpunkt, Validierung, Rückfall) klärt SG-41. Beide beeinflussen sich (z. B. Kosten pro Sitzung) und können parallel laufen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Der Weg zum KI-Dienst ist entschieden (Key in der App, Weiterleitungsdienst oder Backend), mit Begründung und Abwägung der Secret-Regeln aus der CLAUDE.md
- [ ] #2 Anbieter und Modell sind gewählt; die Kosten pro Sitzung sind mit einer kleinen Probe geschätzt und eine Kostenbremse ist festgelegt (Ausgabenlimit, ggf. Limit pro Tag und Gerät)
- [ ] #3 Schlüsselverwaltung ist festgelegt: wo der Key liegt, wer ihn anlegt und widerruft, was bei Geräteverlust passiert; Claude Code bekommt keinen Zugriff auf den Key
- [ ] #4 Festgelegt ist, welche Daten die App an den Dienst sendet (z. B. nur Wörter und Lernstufen, keine persönlichen Daten), passend zu doc-3 E19
- [ ] #5 Festgelegt ist, wie App-Code, Emulator-Prüfung und CI ohne echten Key auskommen (Fake hinter core.ai)
- [ ] #6 Das Ergebnis steht in doc-3 E16; die Folgen für die CLAUDE.md (Secrets, Internet-Berechtigung) sind dort eingetragen oder als Folge-Task erfasst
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
1. Ausgangslage sammeln: doc-2 Abschnitt 5/8, doc-3 E15/E16/E19, SG-41, SG-53 (Foto braucht Bildeingabe), Secret-Regeln der CLAUDE.md.
2. Die drei Wege (Key in der App, Weiterleitungsdienst, Backend) mit Kosten, Betrieb, Sicherheit und Secret-Regeln abwägen; Kandidaten für einen Weiterleitungsdienst (Hosting, Gratis-Kontingent, Limits) recherchieren.
3. Anbieter und Modell wählen (Bildeingabe für SG-53, Preis, Qualität für A1/A2-Texte); Kosten pro Sitzung mit einer kleinen Probe schätzen (API-Aufruf nur durch den Entwickler), Kostenbremse festlegen.
4. Schlüsselverwaltung und Geräte-Token, Vorgehen bei Geräteverlust; Claude Code ohne Zugriff auf den Key.
5. Festlegen, welche Daten an den Dienst gehen (doc-3 E19), und wie App, Emulator und CI ohne echten Key auskommen (Fake hinter core.ai).
6. Ergebnis in doc-3 E16, Folgen für CLAUDE.md (Secrets, Internet-Berechtigung) eintragen oder als Folge-Task anlegen; Entscheidungen jeweils durch den Entwickler.
<!-- SECTION:PLAN:END -->
