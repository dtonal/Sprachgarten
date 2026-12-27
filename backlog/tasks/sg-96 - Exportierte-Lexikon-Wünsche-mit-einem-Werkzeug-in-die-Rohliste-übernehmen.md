---
id: SG-96
title: Exportierte Lexikon-Wünsche mit einem Werkzeug in die Rohliste übernehmen
status: Done
assignee:
  - '@codex'
created_date: '2026-12-23T09:12:41Z'
updated_date: '2026-12-27T19:27:07Z'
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
- [x] #1 Ein Werkzeug unter `tools/lexicon/` prüft eine Exportdatei gegen ihr Schema und lehnt ungültige Dateien mit verständlicher Meldung ab
- [x] #2 Mehrere Exporte werden zusammengeführt (Zahl der Funde addiert), Dubletten nach Normalisierung erkannt
- [x] #3 Wünsche, die die Rohliste schon als Lemma gleicher Wortart enthält, werden übersprungen und gemeldet; die übrigen kommen als Einträge im Stand `raw` mit Herkunft „Wunsch“ und stabiler ID nach den Regeln der Rohliste dazu, das Ergebnis besteht die Prüfungen der Rohliste
- [x] #4 Bedeutung und Beispiel vom Gerät stehen nur als Hinweis für die Anreicherung, Texte vom Foto werden keine Beispielsätze (doc-13 P5.4); Wünsche haben bei der nächsten Anreicherung Vorrang
- [x] #5 Tests unter `tools/lexicon` decken Prüfung, Zusammenführen und Übernahme ab und laufen in der CI
- [x] #6 `tools/lexicon/README.md` beschreibt den Ablauf, SG-34 verweist darauf, die Sicherung der privaten Ablage ist danach aktualisiert
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Exporte vorab validieren und normalisiert zusammenführen. 2. Stabile IDs vergeben, private Hinweise und Vorrang in beiden Paketwegen berücksichtigen. 3. Neuaufbau und Fehlerfälle testen, README und SG-34 ergänzen, Sicherungsbedarf prüfen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Die Datei-Notiz hält Herkunft Wunsch und Hinweise nach ID getrennt von App-Feldern, weil doc-7 F7 für neue Felder eine neue Formatversion verlangt. Hinweise gehen nur im jeweiligen Anreicherungspaket mit. Die Prüfung erkennt normalisierte Satzkopien einschließlich Markierungen. 218 Lexikon-Tests sowie 7 Claude- und 5 Codex-Hook-Tests grün. AC6: README und SG-34 verweisen auf Import und Sicherung. Kein App-Export in der privaten Ablage, ausschließlich synthetische Testdaten in temporären Ordnern. Damit entfällt eine neue Drive-Sicherung bis zum echten Import. DoD4 entfällt ohne UI-Änderung.

Nach KSP-Initialisierungsfehler im geteilten Daemon isoliert mit --no-daemon --no-configuration-cache erfolgreich: assembleDebug, testDebugUnitTest, spotlessCheck, lint.

### Review SG-96 (Projektmanager, 2026-12-27)

Geprüft: sg-96-wuensche, Stand 7440bde

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien | Hinweis |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok – assembleDebug, testDebugUnitTest, spotlessCheck und lint erfolgreich, 218 Lexikon- und 12 Hook-Tests grün laut Laufnachweis |
| K5 Tests für Fachlogik | entfällt – keine Android-Fachlogik |
| K6 Architekturregeln | ok |
| K7 Konzepttreue | ok – doc-13 P5.4 und doc-7 F4/F7 |
| K8 Umfang | ok – ein Task-Commit ab b5003f0 |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok – SG-34 ergänzt |
| K11 Datenschutz und Secrets | ok – ausschließlich synthetische Testdaten im Diff |
| K12 PR-Beschreibung und Label | entfällt – noch kein PR, keine Sperrlistendateien oder Testlockerungen |
| K13 Code-Qualität und Korrektheit (nur lokal) | blockiert |

Blockierend:
- K13: Die gemeinsame Paketauswahl lässt `enrich.py next --size 0` bei vorhandener Rohliste und ohne offenes Paket mit unbehandeltem `ValueError` abbrechen. `tools/lexicon/enrich.py:157` akzeptiert 0 als Integer, `lexicon_tools/enrich.py:36,46` reicht den Wert als Schrittweite an `range` weiter. Bei negativer Größe entstehen falsche Ausschnitte. Paketgrößen in beiden CLI-Einstiegen vor der Auswahl auf positive Werte prüfen und den Fehlerfall testen.

Hinweise:
- K2: AC6 ist hinsichtlich der Sicherung bedingt erfüllt. Laut Task-Notizen blieb die private Ablage unverändert. README und SG-34 verlangen die Sicherung nach dem ersten echten Import.

REVIEW-ERGEBNIS: BLOCKIERT

K13 behoben. Beide CLIs weisen nichtpositive Paketgrößen ab. 219 Lexikon-Tests grün einschließlich Regressionstest für beide Befehle.

### Review SG-96 (Projektmanager, 2026-12-27)

Geprüft: sg-96-wuensche, Stand 55acb57

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok – Branch und beide Commits gehören zu SG-96 |
| K2 Akzeptanzkriterien | Hinweis |
| K3 Definition of Done | ok – Emulator entfällt ohne UI-Änderung |
| K4 Build, Tests, Stil | ok – assembleDebug, testDebugUnitTest, spotlessCheck, lint, 219 Lexikon- und 12 Hook-Tests laut Laufnachweis grün |
| K5 Tests für Fachlogik | entfällt – keine Android-Fachlogik |
| K6 Architekturregeln | ok – Änderungen auf Werkzeuge und Dokumentation begrenzt |
| K7 Konzepttreue | ok – doc-13 P5.4 und doc-7 F4/F7 |
| K8 Umfang | ok – zwei Task-Commits ab b5003f0 |
| K9 Task-Dokumentation | ok – Plan, Notizen, Abschluss und Nachbesserung dokumentiert |
| K10 Folge-Tasks | ok – SG-34 ergänzt |
| K11 Datenschutz und Secrets | ok – ausschließlich synthetische Testdaten im Diff |
| K12 PR-Beschreibung und Label | entfällt – noch kein PR, low-risk nach Ablage dieses Reviews möglich |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok – beide CLI-Einstiege weisen nichtpositive Paketgrößen vor der Auswahl ab, `test_invalid_size` prüft 0 und −1 für beide Befehle |

Blockierend:

keine

Hinweise:
- K2: AC6 ist hinsichtlich der Sicherung bedingt erfüllt. Laut Task-Notizen blieb die private Ablage unverändert. README und SG-34 verlangen die Sicherung nach dem ersten echten Import.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
import_wishes.py übernimmt geprüfte Exporte mit stabilen IDs und priorisiert neue Wünsche in Einzel- und Batchpaketen. Tests prüfen Dubletten, Neuaufbau, Vorrang, Satzkopien und Fehlerfälle. Ablauf und Sicherung für SG-34 dokumentiert.
<!-- SECTION:FINAL_SUMMARY:END -->
