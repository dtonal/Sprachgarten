---
id: SG-10
title: Lexikon für Spanisch und Schwedisch aufbereiten
status: To Do
assignee: []
created_date: '2026-12-01T18:59:55Z'
updated_date: '2026-12-02T18:30:44Z'
labels:
  - lexikon
  - daten
milestone: m-1
dependencies: []
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-1 - Sprachgarten-–-Konzeptentwurf.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: high
type: feature
ordinal: 10000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Das MVP von Sprachgarten ist ein adaptives Vokabeltraining für Person A (Spanisch) und Person B (Schwedisch), beide nahezu Anfänger. Es braucht pro Sprache einen fertig aufbereiteten Grundwortschatz, den die App mitbringt. Laut MVP-Entscheidung (doc-2) wird das Lexikon einmalig außerhalb der App erstellt (Häufigkeitsliste plus LLM-Anreicherung) und mit der App ausgeliefert, damit die App zur Laufzeit weder LLM noch Backend braucht.

Das Lexikon ist die Grundlage für die automatische Wortauswahl nach Häufigkeit und für die Übungsleiter (Stufe 1 Erkennen, 2 Hörverstehen, 3 Abrufen durch Tippen, 4 Lückensatz). Diese Arbeit ist unabhängig von der App-Architektur (SG-2) und kann parallel laufen.

Diese Task fasst die Teilaufgaben zusammen: Quellen klären, Austauschformat festlegen, Rohlisten erstellen, anreichern und prüfen.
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
<!-- SECTION:NOTES:END -->
