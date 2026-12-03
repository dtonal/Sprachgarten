---
id: SG-19
title: Sprachmodule über eine gemeinsame Schnittstelle einbinden
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-02T18:36:49Z'
updated_date: '2026-12-03T17:39:30Z'
labels:
  - app
  - sprachmodul
milestone: m-1
dependencies:
  - SG-7
  - SG-11
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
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
1. Umfang der Schnittstelle festlegen und in doc-3 E5 nachtragen: Sprach-Tag und Locale (es-ES, sv-SE, E14), Akzentfaltung, Artikel zum Genus (mit Ausnahmen aus dem Lexikon) samt Anzeigeartikel, Erkennen und Abtrennen eines Artikels am Anfang der Eingabe, sprachspezifische Normalisierung (sv: optionales att vor Verben), Anzeigeform und Sprachausgabe-Text. Keine Lemmatisierung im MVP (doc-4 R6.4, doc-7).
2. Gemeinsame Typen in core.model (Genus, Wortart), Schnittstelle LanguageModule in lang.api.
3. SpanishLanguageModule in lang.es und SwedishLanguageModule in lang.sv implementieren.
4. Hilt-Modul in di bindet beide Module per Multibinding nach Sprach-Tag; der Kern bekommt eine Zuordnung Sprach-Tag -> LanguageModule über lang.api, ohne die konkreten Module zu kennen.
5. JVM-Unit-Tests für beide Sprachen (Artikel, Ausnahmen, Abtrennen, Akzentfaltung, Normalisierung, Anzeigeform) und für die Zuordnung; ArchitectureTest bleibt grün.
6. Build, Tests, spotlessCheck, lint; keine UI-Änderung.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-02 (aus SG-11): Sprachspezifische Teile der Antwortbewertung stehen in doc-4 R6.4: Locale für Kleinschreibung, Akzentfaltung (es: á é í ó ú ü ñ; sv: å ä ö é), akzeptierte Artikel zum Genus samt Erkennen und Abtrennen am Anfang der Eingabe, optionales „att“ vor schwedischen Verben, Anzeigeform und Sprachausgabe-Text mit Artikel. Ablauf, Abstand und Vergleich liegen im Kern.
<!-- SECTION:NOTES:END -->
