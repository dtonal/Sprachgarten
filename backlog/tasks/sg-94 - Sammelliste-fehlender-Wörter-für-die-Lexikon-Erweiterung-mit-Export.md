---
id: SG-94
title: Sammelliste fehlender Wörter für die Lexikon-Erweiterung mit Export
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-23T09:12:12Z'
updated_date: '2026-12-23T11:47:11Z'
labels:
  - ki
  - lexikon
milestone: m-2
dependencies:
  - SG-53
documentation:
  - backlog/docs/konzept/doc-13 - Sprachgarten-–-Regeln-für-Übungen-aus-Fotos.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: medium
type: feature
ordinal: 88000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Wörter von Fotos, die nicht im Lexikon stehen, sollen nicht verloren gehen: Sie werden gesammelt, damit sie mit der nächsten Lexikon-Erweiterung (SG-34) ins Lexikon kommen (Entscheidung des Entwicklers, doc-13 P5). Die Liste stammt von Person A, muss Lexikon-Updates und das Verwerfen der Inhalts-DB überstehen und gehört deshalb in `personal.db` (doc-3 E20), nicht in die Lerner-DB. Ohne Backend gelangt sie per Teilen-Menü als Datei zum Entwickler. Die Foto-Lektion (eigener Task) füllt die Liste; dieser Task stellt Ablage, Ansicht und Export bereit.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Lexikon-Wünsche liegen nach doc-13 P5.1 in `personal.db` mit echter, getesteter Migration; Dubletten erhöhen die Zahl der Funde
- [ ] #2 Wünsche, die das aktuelle Lexikon als aktiven Eintrag gleicher Grundform und Wortart enthält, verschwinden aus Liste und Export (P5.1); ein übernommenes eigenes Wort bleibt unberührt
- [ ] #3 Unter „Meine Wörter“ zeigt „Lexikon-Wünsche“ die Liste; ein Wunsch lässt sich löschen oder als eigenes Wort übernehmen (vorbefülltes Formular aus E20, doc-13 P4.3)
- [ ] #4 „Lexikon-Wünsche exportieren“ schreibt eine JSON-Datei nach doc-13 P5.3 und öffnet das Teilen-Menü; die App lädt nichts selbst hoch, der Export löscht keine Wünsche
- [ ] #5 Der Hinweis zu eigenen Texten im Backup (E20) nennt auch die Lexikon-Wünsche
- [ ] #6 Schema der Exportdatei liegt im Repository, damit das Werkzeug für die Rohliste es prüfen kann
- [ ] #7 Im Emulator geprüft; doc-3 E20 nennt die Sammelliste in der Umsetzung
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
1. personal.db: Tabelle lexicon_wishes mit Migration (Schema-Export, Migrationstest)
2. Kern: Normalisierung/Dubletten, Erledigt-Abgleich gegen aktives Lexikon, Exportformat (JSON, formatVersion) mit Unit-Tests
3. Repository: addFinding (Dublette erhöht Funde), list (räumt Erledigte ab), delete, export (setzt lastExportedAt)
4. UI: 'Lexikon-Wünsche' unter 'Meine Wörter' mit Löschen, Als eigenes Wort übernehmen (vorbefülltes Formular), Export per Teilen-Menü (FileProvider)
5. Backup-Hinweis E20 nennt Lexikon-Wünsche; JSON-Schema der Exportdatei im Repo
6. doc-3 E20 Umsetzung ergänzen, CHANGELOG, Emulator-Prüfung
<!-- SECTION:PLAN:END -->
