---
id: SG-22
title: FSRS-Wiederholungsplanung im Kern umsetzen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-02T18:36:54Z'
updated_date: '2026-12-03T17:57:38Z'
labels:
  - app
  - lernlogik
milestone: m-1
dependencies:
  - SG-7
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: high
type: feature
ordinal: 23000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
FSRS bestimmt, wann ein Eintrag wieder dran ist (doc-3 E10, E11). Laut E10 wird der Algorithmus selbst in `core.srs` umgesetzt, mit den veröffentlichten Standardparametern und ohne Parameter-Optimierung, damit der Kern der App nicht von einer Community-Portierung mit unklarer Pflege abhängt. Eine offizielle Referenzimplementierung (z. B. py-fsrs) dient als Vorlage, und ihre Testfälle sichern die Korrektheit.

Fachlogik bleibt frei von Android-Abhängigkeiten (CLAUDE.md). Das Repo ist öffentlich (E19), deshalb muss die Lizenz der Vorlage die Übernahme von Testfällen erlauben und genannt werden.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 FSRS ist in core.srs ohne Android-Abhängigkeiten umgesetzt; die umgesetzte FSRS-Version und die Standardparameter sind im Code dokumentiert
- [ ] #2 Die Testfälle der Referenzimplementierung sind als JVM-Unit-Tests übernommen und grün
- [ ] #3 Quelle, Version und Lizenz der Referenzimplementierung sind dokumentiert, die Lizenz erlaubt die Übernahme im öffentlichen Repo
- [ ] #4 Die Parameter sind austauschbar, damit eine spätere Optimierung ohne Änderung des Algorithmus möglich ist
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
1. Vorlage: py-fsrs v6.3.4 (Open Spaced Repetition, MIT-Lizenz, Commit cb8b14e), setzt FSRS-6 mit 21 Standardparametern um. MIT erlaubt Übernahme und Anpassung im öffentlichen Repo, verlangt aber Copyright- und Lizenzhinweis.
2. `core.srs` (reines Kotlin, `java.time`): `Rating` (Again/Hard/Good/Easy), `FsrsState` (Learning/Review/Relearning), `FsrsCard` (Zustand, Schritt, Stabilität, Schwierigkeit, Fälligkeit, letzte Wiederholung; ohne eigene ID, die Verbindung zum Eintrag hält die Lerner-DB), `FsrsParameters` (21 Gewichte, validiert gegen die Grenzen der Vorlage, `DEFAULT` = FSRS-6-Standardwerte), `FsrsSettings` (Parameter, Zielbehaltensrate, Lern- und Wiederlernschritte, Höchstabstand, Fuzz), `FsrsScheduler` (Bewerten, Abrufwahrscheinlichkeit, Neuberechnung aus einer Bewertungsliste). Zufall für Fuzz injizierbar.
3. Lernschritte werden wie in der Vorlage unterstützt, damit deren Testfälle 1:1 übertragbar sind. Die App-Voreinstellung `FsrsSettings.APP_DEFAULT` hat laut doc-8 S5.5 keine Lern- und Wiederlernschritte; Wiederholungen am selben Tag laufen über die Kurzzeit-Stabilität.
4. Tests: Testfälle aus `tests/test_basic.py` als JUnit-4-Tests übertragen (feste Zeitpunkte statt `now()`, Python-Zufallswerte für Seed 42/12345 als feste Werte). Nicht übertragbar und begründet weggelassen: Serialisierung (dict/JSON), `repr`, Card-IDs, Zeitzonen-Prüfungen (Instant ist immer UTC), Optimizer-Import. Dazu eigene Tests für die App-Voreinstellung (kein Lernschritt, Wiederholung am selben Tag).
5. Lizenz: Dateikopf mit Herkunft und MIT-Hinweis in den portierten Dateien, Eintrag mit MIT-Lizenztext in `THIRD_PARTY_NOTICES.md`.
6. Build, Tests, spotlessCheck, lint; keine UI-Änderung.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-03 (aus SG-18): Laut doc-8 S5.5 kommen Einträge in derselben Sitzung erneut dran, und jede dieser Antworten geht als normale Bewertung an FSRS. Die umgesetzte FSRS-Version muss deshalb Wiederholungen am selben Tag verarbeiten (ab FSRS-5, Kurzzeit-Stabilität). Eigene Lernschritte (learning steps) innerhalb eines Tages werden nicht zusätzlich umgesetzt.
<!-- SECTION:NOTES:END -->
