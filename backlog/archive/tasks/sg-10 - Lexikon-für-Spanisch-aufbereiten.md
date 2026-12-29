---
id: SG-10
title: Lexikon für Spanisch aufbereiten
status: Done
assignee: []
created_date: '2026-12-01T18:59:55Z'
updated_date: '2026-12-05T19:41:42Z'
labels:
  - lexikon
  - daten
milestone: m-1
dependencies: []
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-1 - Sprachgarten-–-Konzeptentwurf.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - backlog/docs/konzept/doc-6 - Sprachgarten-–-Datenquellen-für-das-Lexikon.md
priority: high
type: feature
ordinal: 10000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Das MVP von Sprachgarten ist ein adaptives Vokabeltraining für Person A (Spanisch) und Person B (Schwedisch), beide nahezu Anfänger. Es braucht pro Sprache einen fertig aufbereiteten Grundwortschatz, den die App mitbringt. Laut MVP-Entscheidung (doc-2) wird das Lexikon einmalig außerhalb der App erstellt (Häufigkeitsliste plus LLM-Anreicherung) und mit der App ausgeliefert, damit die App zur Laufzeit weder LLM noch Backend braucht.

Das Lexikon ist die Grundlage für die automatische Wortauswahl nach Häufigkeit und für die Übungsleiter (Stufe 1 Erkennen, 2 Hörverstehen, 3 Abrufen durch Tippen, 4 Lückensatz). Die Datenaufbereitung (SG-10.1, SG-10.3, SG-10.4) kann weitgehend parallel zur App-Entwicklung laufen. Zwei Schnittstellen verbinden beide Seiten: das Austauschformat (SG-10.2), das die Übungsregeln aus SG-11 bedienen muss, und die SQLite-Datei im Room-Schema der Lexikon-DB (doc-3 E8, SG-20), die SG-10.5 erzeugt.

Seit dem 04.12.2026 wird nicht der ganze Grundwortschatz auf einmal angereichert, sondern in Stufen (doc-6 Q4): Im MVP enthält das Lexikon das Startpaket mit den ca. 300 häufigsten Wörtern, weitere Pakete folgen, wenn das MVP sich bewährt hat.

Diese Task fasst die Teilaufgaben zusammen: Quellen klären, Austauschformat festlegen, Rohlisten erstellen, anreichern und prüfen, Lexikon-Datei für die App bauen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Alle Teilaufgaben sind abgeschlossen
- [x] #2 Für Spanisch liegt eine geprüfte Lexikon-Datei mit dem angereicherten Startpaket (doc-6 Q4) im festgelegten Austauschformat vor, im Repository oder – falls eine Quellenlizenz die Weitergabe nicht erlaubt – in der privaten Ablage nach doc-3 E19
- [x] #3 Der Weg von den Quelldaten zum fertigen Lexikon ist dokumentiert und wiederholbar
- [x] #4 Liegen Lexikon-Daten nicht im Repo, gibt es ein selbst geschriebenes Testlexikon im Repo, gegen das CI und Unit-Tests laufen
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [x] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-01 (aus SG-2, doc-3 E14): Spanisch wird in der Variante aus Spanien (es-ES) gelernt, Schwedisch als Standardschwedisch (sv-SE). Wortschatz, Häufigkeitslisten und Beispielsätze sollen sich daran ausrichten; vosotros gehört zum Lernstoff.

2026-12-02 (aus SG-4): Repo ist öffentlich, siehe doc-3 E19 Bedingung 2. Ablageort der Lexikon-Daten richtet sich nach den Lizenzen aus SG-10.1. Falls private Ablage: Ort (z. B. privates Zweit-Repo, Cloud-Speicher) hier entscheiden; Rohdaten, JSON und SQLite dann in `.gitignore`.

2026-12-02 (Projekt-Review): Teilaufgabe SG-10.5 (JSON → SQLite-Datei, Schema-Vertrag, Testlexikon) ergänzt. Die Beschreibung nennt nicht mehr „unabhängig von der App-Architektur“, weil seit doc-3 E8 das Room-Schema der Lexikon-DB die Zieldatei bestimmt.

Aus SG-10.1 (doc-6, Q5): Quellenangaben für die Kelly-Liste (CC BY 4.0 bzw. CC BY-SA 3.0) und ELELex (CC BY-NC-SA 4.0) pflegen, z. B. in einer Lizenzdatei neben den privaten Daten und in der App. Außerdem den Ort der privaten Sicherung der Lexikon-Daten festlegen (z. B. privates Zweit-Repo oder Cloud-Speicher).

2026-12-03 (Projekt-Review nach Abschluss m-0): Die beiden offenen Punkte aus SG-10.1 haben jetzt eigene Tasks: Ort der privaten Sicherung in SG-10.6 (Teilaufgabe), Quellenangaben in der App in SG-32 (eigener App-Task, weil er von SG-27 abhängt). In die Lizenzdatei neben den privaten Daten kommen sie mit SG-10.6.

2026-12-03 (aus SG-10.4, doc-2 Abschnitt 7): Das MVP enthält nur Spanisch, Schwedisch folgt nach dem MVP mit SG-33. Task darauf angepasst. Schwedische Rohliste und Probepaket bleiben in der privaten Ablage.

2026-12-05 Abschluss: Alle Teilaufgaben SG-10.1 bis SG-10.7 sind Done. AK #2: Startpaket (299 angereicherte Einträge, 1 veraltet) mit zweiter Prüfrunde und Stichprobe (2 % Fehlerquote) aus SG-10.7, Lexikon-Datei in der privaten Ablage, Sicherung in Google Drive aktuell. AK #3: Ablauf in tools/lexicon/README.md (Rohlisten, Kuration, Anreicherung inkl. Batch-API, Bau der App-Datei, Sicherung). AK #4: Testlexikon unter app/testlexicon-assets/lexicon/lexicon.db. DoD #1 bis #4 entfallen für diesen Sammel-Task: Er ändert selbst keinen Code; Build, Tests, Lint und Emulator-Prüfung liefen in den Teilaufgaben. DoD #6: Im Diff nur diese Task-Datei. Offen bleibt SG-39 (tatsächliche API-Kosten, Widerruf des Keys) als eigener Folge-Task, er gehört nicht zum Umfang von SG-10.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Spanisches Lexikon für das MVP ist aufbereitet: Quellen und Lizenzen geklärt (SG-10.1), Austauschformat festgelegt (SG-10.2), Rohlisten gebaut (SG-10.3), Anreicherungswerkzeug erstellt (SG-10.4), App-Datei und Testlexikon gebaut (SG-10.5), private Sicherung eingerichtet (SG-10.6) und das Startpaket mit ca. 300 Wörtern über die Batch-API angereichert und geprüft (SG-10.7). Der Weg von den Quelldaten zur App-Datei ist in tools/lexicon/README.md dokumentiert. Weitere Pakete folgen mit SG-34, Schwedisch mit SG-33.
<!-- SECTION:FINAL_SUMMARY:END -->
