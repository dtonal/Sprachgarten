---
id: SG-96
title: Exportierte Lexikon-Wünsche mit einem Werkzeug in die Rohliste übernehmen
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-23T09:12:41Z'
updated_date: '2026-12-27T19:15:19Z'
labels:
  - lexikon
  - daten
milestone: m-2
dependencies:
  - SG-94
documentation:
  - backlog/docs/konzept/doc-13 - Sprachgarten-–-Regeln-für-Übungen-aus-Fotos.md
  - >-
    backlog/docs/konzept/doc-7 -
    Sprachgarten-–-Austauschformat-für-Lexikon-Daten.md
  - tools/lexicon/README.md
priority: low
type: feature
ordinal: 90000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die App exportiert Wörter von Fotos, die im Lexikon fehlen, als JSON-Datei (SG-94, doc-13 P5.3). Damit sie mit der nächsten Lexikon-Erweiterung (SG-34) ins Lexikon kommen, ohne dass der Entwickler sie abtippt, braucht es ein Werkzeug, das sie unter Einhaltung der Regeln der Rohliste (stabile IDs, Schema, doc-7) übernimmt (Entscheidung des Entwicklers, doc-13 P5.4). Die Exporte und die Kandidaten bleiben privat in `../Sprachgarten-lexikon/`, nie im Repository.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Ein Werkzeug unter `tools/lexicon/` prüft eine Exportdatei gegen ihr Schema und lehnt ungültige Dateien mit verständlicher Meldung ab
- [ ] #2 Mehrere Exporte werden zusammengeführt (Zahl der Funde addiert), Dubletten nach Normalisierung erkannt
- [ ] #3 Wünsche, die die Rohliste schon als Lemma gleicher Wortart enthält, werden übersprungen und gemeldet; die übrigen kommen als Einträge im Stand `raw` mit Herkunft „Wunsch“ und stabiler ID nach den Regeln der Rohliste dazu, das Ergebnis besteht die Prüfungen der Rohliste
- [ ] #4 Bedeutung und Beispiel vom Gerät stehen nur als Hinweis für die Anreicherung, Texte vom Foto werden keine Beispielsätze (doc-13 P5.4); Wünsche haben bei der nächsten Anreicherung Vorrang
- [ ] #5 Tests unter `tools/lexicon` decken Prüfung, Zusammenführen und Übernahme ab und laufen in der CI
- [ ] #6 `tools/lexicon/README.md` beschreibt den Ablauf, SG-34 verweist darauf, die Sicherung der privaten Ablage ist danach aktualisiert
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
1. Exporte vorab validieren und normalisiert zusammenführen. 2. Stabile IDs vergeben, private Hinweise und Vorrang in beiden Paketwegen berücksichtigen. 3. Neuaufbau und Fehlerfälle testen, README und SG-34 ergänzen, Sicherungsbedarf prüfen.
<!-- SECTION:PLAN:END -->
