---
id: SG-78
title: Inhalts-DB und Hintergrund-Erzeugung der KI-Lückensätze
status: To Do
assignee: []
created_date: '2026-12-21T19:18:07Z'
updated_date: '2026-12-22T10:02:31Z'
labels:
  - ki
milestone: m-2
dependencies:
  - SG-74
  - SG-77
documentation:
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
priority: high
type: feature
ordinal: 67000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Umsetzung von doc-12 I4, I5, I6, I9, I11.3 und I12 (SG-41): Die App erzeugt KI-Lückensätze vorab im Hintergrund und legt sie geprüft im Satzvorrat ab. Die Sitzung wartet nie auf eine Anfrage.

Umfang:
- Inhalts-DB als dritte Room-Datenbank (I12): Zwischenspeicher für Satzvorrat und Archiv der Geschichten, nicht im Backup, darf bei Schemaänderung neu angelegt werden. Verbindung nur über stabile IDs.
- Arbeitsanweisungen als versioniertes Asset (aiPromptVersion), Eingabedaten nach I5 (bekannter Wortschatz bis 400 Lemmata, freigeschaltete Einheiten mit Kurzregel für die Klasse „Hinweis“, vorhandene Sätze), Ausgabe nach dem Schema aus I6.
- Kandidaten nach I4.2 (fällig in den nächsten 2 Lerntagen, Lückenstufe, dünner Vorrat) in core.session.
- Auslöser nach I4.1: Sitzungsende und App-Start, nur mit Netz und Key, höchstens 3 Anfragen im Hintergrund pro Tag innerhalb des Tageslimits aus SG-74.
- Rückfall nach I9: keine Meldung im Training, nächster Anlass versucht es neu.
- Anfrageprotokoll in der Lerner-DB (I11.3), echte Migration.
- CLAUDE.md (Architekturregeln: drei Datenbanken) und doc-3 (E5, E6, E7, E9) an die Inhalts-DB anpassen.

Tests nur mit dem Fake bzw. nachgebautem Server aus SG-74, nie gegen die echte API.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die Inhalts-DB ist als Zwischenspeicher angelegt, vom Backup ausgeschlossen und darf destruktiv neu angelegt werden; ein Test prüft die Backup-Regeln
- [ ] #2 Die Hintergrund-Erzeugung läuft nach Sitzungsende und App-Start mit Netz und Key, wählt die Kandidaten nach doc-12 I4.2 und hält die Grenzen aus I4.1 ein
- [ ] #3 Anfragen enthalten nur die Daten aus I5; die Arbeitsanweisung liegt versioniert als Asset
- [ ] #4 Geprüfte Sätze landen im Satzvorrat, abgelehnte mit Grund im Anfrageprotokoll der Lerner-DB (echte Migration)
- [ ] #5 Fehlerfälle aus I9 sind mit dem Fake getestet; das Training läuft ohne Netz und ohne Key unverändert
- [ ] #6 CLAUDE.md und doc-3 beschreiben die dritte Datenbank
- [ ] #7 Die Gegenform eines Kontrast-Lückensatzes darf auch dieselbe Zelle eines anderen bekannten Worts sein (ser/estar: es/está), umgesetzt im Prüfer aus SG-77 (AiContentChecker.isContrastForm) und in doc-12 I7.4/I7.7 nachgetragen
- [ ] #8 Arbeitsanweisung und JSON-Schema der Lückensätze enthalten die optionale Liste names (doc-12 I6, festgelegt mit SG-77)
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

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Entscheidung des Entwicklers vom 22.12.2026 (aus SG-77): Die Kontrast-Regel aus doc-12 I7.4 (Gegenform nur desselben Worts) wird für Kontraste zwischen zwei Wörtern gelockert, damit es.verb.ser-estar-adj KI-Sätze bekommen kann. Vorschlag für die Regel: Gegenform ist eine andere freigeschaltete Zelle desselben Worts oder dieselbe Zelle eines anderen bekannten Worts (ab Stufe 2) mit anderem Text; die genaue Fassung legt SG-78 fest.

Aus dem Review von SG-77: Die KDoc von CheckedGapSentence.sentence (core/learner/AiContent.kt) beschreibt otherForms noch als 'forms of the same entry'. Seit SG-77 gilt bei Form- und Kongruenz-Einheiten die engere Regel (nur Zellen der Ziel-Einheit, doc-12 I7.7). Beim nächsten Anfassen der Datei angleichen.
<!-- SECTION:NOTES:END -->
