---
id: SG-79
title: KI-Lückensätze in den Übungen mit Melden und Zurücknahme
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-21T19:18:11Z'
updated_date: '2026-12-22T16:17:44Z'
labels:
  - ki
  - lernlogik
milestone: m-2
dependencies:
  - SG-78
documentation:
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
priority: high
type: feature
ordinal: 68000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Umsetzung von doc-12 I2, I8.1, I10 und I11.1 (SG-41): KI-Lückensätze aus dem Satzvorrat erscheinen in der Sitzung als gleichberechtigte Sätze ihres Worts bzw. ihrer Einheit und werden offline nach doc-4 R6/R8 bzw. doc-11 G14 bewertet.

Umfang:
- Auswahl unter sichtbaren Sätzen aus Lexikon und Satzvorrat (I2.3) mit erneuter Prüfung vor der Anzeige (I7.6 aus SG-77); KI-Satz vor der Ersatzübung auf Stufe 4 bzw. der Lückenstufe einer Einheit. Endstufe und Stoff bleiben beim Lexikon.
- Lückenstufen: Wortleiter Stufe 4 (Verben nur mit Infinitiv), Form und Kongruenz Stufe 3, Kontrast Stufe 1 und 2 (I2.1).
- Ergebnisanzeige mit Hinweis „Satz von der KI“ und „Satz melden“ mit optionalem Grund (I8.1).
- Zurücknahme: Lernstand von vor der Antwort wiederherstellen (Stufe, FSRS, Status, bei Einheiten „angekommen am“), geplante Wiederholung streichen, Satz löschen; zurückgenommene Antworten zählen nicht für Trefferquote, Zusammenfassung und Regler.
- Antwortprotokoll: Satzquelle AI_SENTENCE mit ID von Inhalt und Anfrage; Meldungen mit vollständigem Inhalt in der Lerner-DB (I11.1); rulesVersion 4; echte Migration.

UI-Änderung: im Emulator mit dem Fake prüfen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 KI-Lückensätze erscheinen auf den Lückenstufen nach doc-12 I2.1/I2.3 und werden nach denselben Regeln wie Lexikon-Sätze bewertet
- [ ] #2 Ein KI-Satz ersetzt die Ersatzübung, wenn kein Lexikon-Satz sichtbar ist; Endstufe und Freischaltung hängen weiter nur am Lexikon
- [ ] #3 „Satz melden“ auf der Ergebnisanzeige stellt den Lernstand von vor der Antwort wieder her, streicht die geplante Wiederholung und löscht den Satz (I8.1)
- [ ] #4 Zurückgenommene Antworten zählen nicht für Trefferquote, Zusammenfassung und Regler; Meldung und Satzquelle stehen in der Lerner-DB (echte Migration, rulesVersion 4)
- [ ] #5 Die Fachlogik ist mit Unit-Tests abgedeckt; die Oberfläche ist im Emulator mit dem Fake geprüft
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
1. Satzvorrat vor Anzeige erneut prüfen und in Wort- und Einheitenübungen integrieren. 2. Satzquelle, Meldungen und Rücknahme mit Room-Migration und rulesVersion 4 umsetzen. 3. Ergebnisansicht und Meldedialog ergänzen. 4. Fachlogik, Migration, Projektprüfungen und Fake im Emulator prüfen, Review und PR.
<!-- SECTION:PLAN:END -->
