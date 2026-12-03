---
id: SG-10
title: Lexikon für Spanisch und Schwedisch aufbereiten
status: To Do
assignee: []
created_date: '2026-12-01T18:59:55Z'
updated_date: '2026-12-03T06:10:03Z'
labels:
  - lexikon
  - daten
milestone: m-1
dependencies: []
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-1 - Sprachgarten-–-Konzeptentwurf.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - >-
    backlog/docs/konzept/doc-6 -
    Sprachgarten-–-Datenquellen-und-Lizenzen-für-das-Lexikon.md
priority: high
type: feature
ordinal: 10000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Das MVP von Sprachgarten ist ein adaptives Vokabeltraining für Person A (Spanisch) und Person B (Schwedisch), beide nahezu Anfänger. Es braucht pro Sprache einen fertig aufbereiteten Grundwortschatz, den die App mitbringt. Laut MVP-Entscheidung (doc-2) wird das Lexikon einmalig außerhalb der App erstellt (Häufigkeitsliste plus LLM-Anreicherung) und mit der App ausgeliefert, damit die App zur Laufzeit weder LLM noch Backend braucht.

Das Lexikon ist die Grundlage für die automatische Wortauswahl nach Häufigkeit und für die Übungsleiter (Stufe 1 Erkennen, 2 Hörverstehen, 3 Abrufen durch Tippen, 4 Lückensatz). Die Datenaufbereitung (SG-10.1, SG-10.3, SG-10.4) kann weitgehend parallel zur App-Entwicklung laufen. Zwei Schnittstellen verbinden beide Seiten: das Austauschformat (SG-10.2), das die Übungsregeln aus SG-11 bedienen muss, und die SQLite-Datei im Room-Schema der Lexikon-DB (doc-3 E8, SG-20), die SG-10.5 erzeugt.

Diese Task fasst die Teilaufgaben zusammen: Quellen klären, Austauschformat festlegen, Rohlisten erstellen, anreichern und prüfen, Lexikon-Datei für die App bauen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Alle Teilaufgaben sind abgeschlossen
- [ ] #2 Für Spanisch und Schwedisch liegt je eine geprüfte Lexikon-Datei im festgelegten Austauschformat vor, im Repository oder – falls eine Quellenlizenz die Weitergabe nicht erlaubt – in der privaten Ablage nach doc-3 E19
- [ ] #3 Der Weg von den Quelldaten zum fertigen Lexikon ist dokumentiert und wiederholbar
- [ ] #4 Liegen Lexikon-Daten nicht im Repo, gibt es ein selbst geschriebenes Testlexikon im Repo, gegen das CI und Unit-Tests laufen
<!-- AC:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-01 (aus SG-2, doc-3 E14): Spanisch wird in der Variante aus Spanien (es-ES) gelernt, Schwedisch als Standardschwedisch (sv-SE). Wortschatz, Häufigkeitslisten und Beispielsätze sollen sich daran ausrichten; vosotros gehört zum Lernstoff.

2026-12-02 (aus SG-4): Repo ist öffentlich, siehe doc-3 E19 Bedingung 2. Ablageort der Lexikon-Daten richtet sich nach den Lizenzen aus SG-10.1. Falls private Ablage: Ort (z. B. privates Zweit-Repo, Cloud-Speicher) hier entscheiden; Rohdaten, JSON und SQLite dann in `.gitignore`.

2026-12-02 (Projekt-Review): Teilaufgabe SG-10.5 (JSON → SQLite-Datei, Schema-Vertrag, Testlexikon) ergänzt. Die Beschreibung nennt nicht mehr „unabhängig von der App-Architektur“, weil seit doc-3 E8 das Room-Schema der Lexikon-DB die Zieldatei bestimmt.

2026-12-03 (aus SG-10.1, doc-6): Alle Quellen erlauben die Weitergabe. Lexikon-Daten (JSON und SQLite) liegen unter CC BY-SA 4.0 im öffentlichen Repo, ein privater Ablageort muss nicht mehr entschieden werden. Das Testlexikon (AC #4) wird nicht mehr durch die Lizenz erzwungen, bleibt aber für Tests sinnvoll (SG-10.5).
<!-- SECTION:NOTES:END -->
