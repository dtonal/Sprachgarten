---
id: SG-34
title: Lexikon um weitere Pakete erweitern
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-04T06:31:05Z'
updated_date: '2026-12-29T14:45:30Z'
labels:
  - lexikon
  - daten
  - ki
dependencies:
  - SG-10.7
  - SG-47
  - SG-57
  - SG-59
references:
  - backlog/docs/konzept/doc-6 - Sprachgarten-–-Datenquellen-für-das-Lexikon.md
  - tools/lexicon/README.md
priority: low
ordinal: 40000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Seit dem 04.12.2026 wird das Lexikon in Stufen angereichert (doc-6 Q4): Pilotpaket (50 Einträge, SG-10.4), Startpaket für das MVP (ca. 300 Wörter je Sprache, SG-10.7 bzw. SG-33), weitere Pakete erst danach. Diese Task ist die nächste Stufe für Spanisch.

Sie startet erst, wenn zwei Bedingungen erfüllt sind: Das MVP hat sich bewährt, Übungsleiter und Datenformat passen also, und die vorhandenen Wörter werden knapp (an der Fortschrittsanzeige bzw. am Lernstand von Person A ablesbar). Ändert sich bis dahin das Format (doc-7), wird es zuerst an den angereicherten Einträgen nachgezogen.

Größe des nächsten Pakets ist beim Start festzulegen; die Paketgrößen sind Richtwerte. Ablauf wie SG-10.7 (Batch-API, Key nur beim Entwickler, zweite Prüfrunde, Stichprobe, Sicherung).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Vor dem Start ist mit dem Entwickler festgehalten, dass das MVP sich bewährt hat und die Wörter knapp werden, und wie viele Einträge die nächste Stufe umfasst
- [ ] #2 Die nächste Stufe des spanischen Lexikons ist mit dem Werkzeug aus SG-10.4 angereichert, durch die zweite Prüfrunde gelaufen und übernommen; enrich.py check meldet keine Fehler
- [ ] #3 Eine Stichprobe gegen ein Wörterbuch ist geprüft und die Fehlerquote dokumentiert
- [ ] #4 Die App-Datei des Lexikons ist neu gebaut, der Lernstand bleibt über die stabilen IDs erhalten
- [ ] #5 Die tatsächlichen API-Kosten sind in den Notizen festgehalten, der Key ist vorher in der Console aktiviert und danach wieder deaktiviert (SG-39), die Sicherung in Google Drive ist aktuell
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
Festlegung mit dem Entwickler (29.12.2026): MVP hat sich bewährt, die Wörter werden knapp. Nächste Stufe: ca. 700 neue Einträge (14 Pakete à 50), Ziel ca. 1000 angereicherte spanische Einträge. Die 299 angereicherten Einträge und der veraltete Eintrag bleiben mit ID und Inhalt erhalten.

1. Lexikon-Wünsche: Falls der Entwickler Exporte vom Gerät liefert, unter `wishes/` der privaten Ablage ablegen, mit `import_wishes.py` übernehmen, Hinweise auf private Angaben prüfen, Sicherung aktualisieren. Ohne Exporte entfällt der Schritt.
2. `enrich_batch.py prepare --count 14` (zuerst Wünsche, dann nach Rang), `submit --kind enrich --dry-run`, Anfragen und Kostenschätzung prüfen.
3. Entwickler aktiviert den Key (SG-39) und führt `submit --kind enrich` und `collect` in eigenem Terminal aus. Ergebnisse und Warnungen auswerten, fehlgeschlagene Pakete erneut senden lassen.
4. Entwickler führt `submit --kind review` und `collect` aus. Korrekturen sichten, `merge`, `status` (P7/P8, Synonyme über Paketgrenzen), `check_units.py`, Sicherung.
5. Stichprobe von 50 neuen Einträgen (mit Seed) gegen ein Wörterbuch, Fehlerquote dokumentieren, Fehler korrigieren.
6. App-Datei mit `build_db.py --version 7` neu bauen (P2 sichert die IDs der Version 6), Debug-Build mit echtem Lexikon, Gerät/Emulator-Prüfung: Training läuft, Lernstand bleibt erhalten.
7. Kosten laut `status` und Console notieren, Entwickler deaktiviert den Key, Sicherung in Google Drive aktualisieren. CHANGELOG unter „Noch nicht ausgeliefert“ ergänzen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-05 (aus SG-10.7): Die nächste Stufe baut auf dem Startpaket auf, sie fängt nicht von vorn an. Die 299 angereicherten Einträge und der veraltete Eintrag gran bleiben mit ID und Inhalt in lexicon/es.json der privaten Ablage. enrich_batch.py prepare schneidet nur Einträge im Stand raw, also ab Rang 276. Ein Neuaufbau der Rohliste mit build_raw.py lässt angereicherte Einträge unverändert (README, Abschnitt Neuaufbau und stabile IDs). build_db.py prüft, dass keine ID der vorigen App-Datei fehlt (P2); der Lernstand bleibt so erhalten. Die neue App-Datei braucht --version 2 oder höher. Kandidaten für zusätzliche Einträge aus den Modellvorschlägen in SG-10.7: tiempo „das Wetter“, uno als Zahlwort, bueno als Interjektion, el sobre „der Briefumschlag“; Tag einheitlich begruessung.

2026-12-17 (Rückmeldung aus SG-28, Entscheidung des Entwicklers): Zurückgestellt, bis Konjugation als eigene Lerneinheiten eingeführt ist (SG-48). Neue Pakete brauchen dann eine neue Formatversion mit Zuordnung der Lückensätze zu Lerneinheiten und den Formen der Verben; ohne sie müssten die Pakete später erneut kostenpflichtig über die API nachbearbeitet werden. SG-48 ersetzt die Abhängigkeit durch den Umsetzungs-Task der neuen Formatversion. Bis dahin gilt die Regel aus SG-47: Verb-Lückensätze markieren nur Präsens Indikativ oder Infinitiv (`anweisung.md`).

2026-12-17 (aus SG-53, Entscheidung des Entwicklers): Wörter aus Fotos, die im Lexikon fehlen, werden in der App gesammelt und sollen mit der nächsten Erweiterung ins Lexikon aufgenommen werden. Wo die Liste liegt und wie sie hierher gelangt, legt SG-53 fest. Beim Start dieser Task die gesammelten Wörter als Kandidaten berücksichtigen.

2026-12-18 (aus SG-48): Abhängigkeit von SG-48 ersetzt durch SG-57 (Formatversion 2) und SG-59 (Startpaket auf Formatversion 2, erweiterte Arbeitsanweisung für Kennzeichnung und Formen). Neue Pakete werden direkt in Formatversion 2 angereichert; die Einschränkung aus SG-47 gilt dann nicht mehr (doc-11 G16.1).

2026-12-23 (aus SG-53): Wörter von Fotos, die im Lexikon fehlen, sammelt die App als Lexikon-Wünsche (doc-13 P5, SG-94). Der Entwickler exportiert sie vom Gerät und übernimmt sie mit dem Werkzeug aus SG-96 in die Rohliste; sie haben bei der nächsten Stufe Vorrang vor weiteren Wörtern nach Häufigkeit.

Vor prepare die Exporte gemäß tools/lexicon/README.md, Abschnitt Lexikon-Wünsche übernehmen (SG-96), mit import_wishes.py importieren und die Sicherung aktualisieren. Hinweise vor dem Versand auf private Angaben prüfen.
<!-- SECTION:NOTES:END -->
