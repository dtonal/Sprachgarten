---
id: SG-19
title: Sprachmodule über eine gemeinsame Schnittstelle einbinden
status: To Do
assignee: []
created_date: '2026-12-02T18:36:49Z'
labels:
  - app
  - sprachmodul
milestone: m-1
dependencies:
  - SG-7
  - SG-11
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: high
type: feature
ordinal: 20000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Der Kern ist sprachunabhängig, Spanisch und Schwedisch sind austauschbare Sprachmodule (doc-3 E3, E5): `core` kennt nur `lang.api`, nur `di` kennt `lang.es` und `lang.sv`. doc-3 nennt als Inhalt der Schnittstelle Lemmatisierung, Besonderheiten und Metadaten. Lemmatisierung braucht das MVP zur Laufzeit aber nicht, weil das Lexikon fertig aufbereitet ausgeliefert wird. Was die Schnittstelle im MVP wirklich leisten muss, ist offen. Naheliegend sind Sprachcode und Variante (`es-ES`, `sv-SE`, E14), die Stimme für die Sprachausgabe, die Anzeige von Genus und Artikel (el/la, en/ett) und die sprachspezifische Normalisierung getippter Antworten nach den Regeln aus SG-11.

Ohne diese Klärung bleibt die Schnittstelle leer oder wächst zufällig, und sprachspezifische Regeln wandern in den Kern.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Der Umfang der Schnittstelle für das MVP ist festgelegt und in doc-3 E5 nachgetragen
- [ ] #2 lang.es und lang.sv implementieren die Schnittstelle
- [ ] #3 Der Kern erhält die Module über Hilt nach Sprachcode, ohne die konkreten Module zu kennen; der Architektur-Test aus SG-7 ist grün
- [ ] #4 Sprachspezifische Regeln (z. B. Artikel zum Genus, Normalisierung von Antworten nach SG-11) sind mit JVM-Unit-Tests für beide Sprachen abgedeckt
<!-- AC:END -->
