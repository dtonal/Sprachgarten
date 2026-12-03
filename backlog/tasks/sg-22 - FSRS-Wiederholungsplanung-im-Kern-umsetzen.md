---
id: SG-22
title: FSRS-Wiederholungsplanung im Kern umsetzen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T18:36:54Z'
updated_date: '2026-12-03T18:07:44Z'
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
- [x] #1 FSRS ist in core.srs ohne Android-Abhängigkeiten umgesetzt; die umgesetzte FSRS-Version und die Standardparameter sind im Code dokumentiert
- [x] #2 Die Testfälle der Referenzimplementierung sind als JVM-Unit-Tests übernommen und grün
- [x] #3 Quelle, Version und Lizenz der Referenzimplementierung sind dokumentiert, die Lizenz erlaubt die Übernahme im öffentlichen Repo
- [x] #4 Die Parameter sind austauschbar, damit eine spätere Optimierung ohne Änderung des Algorithmus möglich ist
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

2026-12-03 Umsetzung:
- Vorlage py-fsrs v6.3.4 (Commit cb8b14e, MIT), umgesetzt ist FSRS-6 mit 21 Gewichten. MIT erlaubt Übernahme und Anpassung im öffentlichen Repo; Herkunftshinweis im Kopf jeder portierten Datei, Lizenztext in `THIRD_PARTY_NOTICES.md`.
- Lernschritte sind wie in der Vorlage konfigurierbar, damit deren Testfälle unverändert übertragbar sind. Die App nutzt `FsrsSettings.APP_DEFAULT` ohne Lern- und Wiederlernschritte (doc-8 S5.5); auch `FsrsScheduler()` ohne Argumente verwendet diese Voreinstellung.
- Python-Rundung nachgebildet: `round()` rundet zur geraden Zahl (`kotlin.math.round`), `timedelta.days` rundet ab (`daysBetween` mit `floorDiv`).
- Übertragen: 32 Testfälle aus `tests/test_basic.py` (gleiche Namen). Feste Zeitpunkte statt `now()`, für die Python-Seeds 42 und 12345 die Werte, die Pythons `random()` dafür liefert. Nicht übertragen, weil es kein Gegenstück gibt: Serialisierung (dict/JSON), `repr`, Card-IDs und Review-Logs mit Card-ID, Zeitzonen-Prüfungen (`Instant` ist immer UTC), Gleichheit von Kopien, Optimizer-Import.
- 9 eigene Tests für die App-Voreinstellung: kein Lernschritt, Wiederholung am selben Tag über Kurzzeit-Stabilität, Abrufwahrscheinlichkeit, austauschbare Parameter.
- Der Fuzz-Zufall ist als Funktion injizierbar, damit Tests deterministisch sind.
- Kein Review-Log und keine Persistenz in diesem Task: Antwortprotokoll und Speicherung folgen mit SG-21/SG-23.
- DoD #4 entfällt: keine UI-Änderung.

### Review SG-22 (Projektmanager, 2026-12-03)

Geprüft: Branch `sg-22-fsrs`, Stand ec049c5

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | Hinweis |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |

Belege:
- K1: Branch `sg-22-fsrs`, ein Commit `SG-22: FSRS-Wiederholungsplanung im Kern umsetzen` (ec049c5) auf Basis 5ac40f3 (`Backlog: SG-22 starten`).
- K2: AC #1: `core/srs/` nutzt nur `java.time` und `kotlin.math`; FSRS-6 und Standardgewichte in `FsrsParameters.DEFAULT` (KDoc), Gewichte und Grenzen stimmen mit `DEFAULT_PARAMETERS`, `LOWER_BOUNDS_PARAMETERS`, `UPPER_BOUNDS_PARAMETERS` der Vorlage überein. AC #2: 32 Tests in `FsrsSchedulerReferenceTest.kt` mit denselben Namen wie in `tests/test_basic.py`; die 11 nicht übertragenen Tests (Serialisierung, repr, Card-IDs, `test_review_card_accepts_any_utc_tzinfo`, `test_reschedule_card_wrong_review_logs`, eq, Optimizer) sind im Testkopf und in den Notizen begründet. Erwartungswerte (Intervallfolge 0,2,11,46,163,498,0,0,2,4,7,12,21; Stabilität 53.62691, Schwierigkeit 6.3574867; Fuzz 12 und 11 Tage; Fuzz-Kanten; Parameterlisten) stimmen mit der Vorlage überein. Die Fuzz-Übertragung mit konstantem Zufallswert ist gleichwertig, weil das zweite Intervall in `test_fuzz` 2 Tage beträgt und die Vorlage dort keinen Zufallswert verbraucht. Logik in `FsrsScheduler.review` Zweig für Zweig mit `Scheduler.review_card` verglichen (Kurzzeit-Stabilität bei unter einem Tag, Schritt-Übergänge inkl. Randfall mehr Schritte als konfiguriert, Rundung half-to-even, `timedelta.days` als `floorDiv`), keine Abweichung gefunden. AC #3: `THIRD_PARTY_NOTICES.md` mit Quelle, Version v6.3.4, Commit, FSRS-6 und vollem MIT-Text (identisch mit `LICENSE` der Vorlage), Herkunftskopf in allen portierten Dateien. AC #4: `FsrsSettings.parameters`, Test `parametersCanBeReplacedWithoutChangingTheAlgorithm`, dazu `reschedule`.
- K3: DoD #1-#3, #5, #6 abgehakt; #4 in den Notizen als „entfällt: keine UI-Änderung“ begründet, der Diff enthält keine UI-Dateien.
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL (Aufgaben überwiegend UP-TO-DATE vom vorigen Lauf auf demselben Stand). `.claude/hooks/` nicht geändert.
- K6: Keine Imports aus `lang.*`, keine Android-Abhängigkeiten in `core.srs`, keine UI-Texte, keine neuen Abhängigkeiten oder Versionen. Bezeichner und Kommentare englisch, Backlog deutsch.
- K7: doc-3 E10 (selbst in `core.srs`, Standardparameter, Referenz-Testfälle) umgesetzt; doc-8 S5.5 und doc-4 R3 über `FsrsSettings.APP_DEFAULT` ohne Lern- und Wiederlernschritte mit Kurzzeit-Stabilität. `reschedule` ermöglicht spätere Optimierung, ohne sie umzusetzen.
- K8: Diff enthält nur `core/srs/`, die zugehörigen Tests, `THIRD_PARTY_NOTICES.md` (Lizenzpflicht aus AC #3) und die Task-Datei.
- K9: Status Done, Assignee, Plan, Notizen mit Entscheidungen und Final Summary vorhanden, Task-Datei im Diff; `git status` sauber.
- K10: Keine TODO/FIXME; Review-Log und Persistenz sind auf die bestehenden Tasks SG-21 und SG-23 verwiesen.
- K11: Keine Namen, Pfade, Secrets; Commit-Autor GitHub-noreply. Übernommener Code und Testfälle stehen unter MIT, Quelle und Lizenztext sind angegeben. Keine Anweisungen an den Reviewer im Prüfgegenstand.
- K12: Es existiert noch kein PR (`gh pr list --head sg-22-fsrs --state all` ohne Ergebnis).

Blockierend:
- keine

Hinweise:
- K5: Einige Fehlerpfade sind ungetestet: die über die Vorlage hinaus ergänzten Prüfungen in `FsrsSettings.init` (`desiredRetention` in (0, 1), `maximumIntervalDays >= 1`) und die `check`-Aufrufe in `FsrsScheduler.review`/`stepTransition` für inkonsistente Karten (z. B. Zustand REVIEW ohne Stabilität, LEARNING ohne Schritt). Die zusätzliche Validierung in `FsrsSettings` ist zudem in den Notizen nicht als Abweichung von der Vorlage genannt (`FsrsSettings.kt` Zeilen 24-27). Reiner Informations-Hinweis ohne Entscheidungsbedarf.

REVIEW-ERGEBNIS: BESTANDEN

Nach Review (Hinweis K5): Tests für die Fehlerpfade ergänzt (ungültige Zielbehaltensrate und Höchstabstand, inkonsistente Karten). Die Prüfungen in FsrsSettings (desiredRetention in (0, 1), maximumIntervalDays >= 1) gehen bewusst über die Vorlage hinaus, die diese Werte nicht prüft.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
FSRS-6 als reine Kotlin-Portierung von py-fsrs v6.3.4 in `core.srs` umgesetzt (`FsrsScheduler`, `FsrsCard`, `FsrsParameters`, `FsrsSettings`, `Rating`, `FsrsState`), ohne Android-Abhängigkeiten.

- Standardgewichte von FSRS-6 in `FsrsParameters.DEFAULT`, Parameter als Daten austauschbar und gegen die Grenzen der Vorlage geprüft.
- `FsrsSettings.APP_DEFAULT` ohne Lernschritte (doc-8 S5.5); Antworten am selben Tag laufen über die Kurzzeit-Stabilität.
- `reschedule` berechnet eine Karte aus ihrer Bewertungsliste neu, z. B. nach einer späteren Optimierung.
- 32 übertragene Referenztests und 9 eigene Tests, alle grün; Quelle, Version und MIT-Lizenz in `THIRD_PARTY_NOTICES.md`.
<!-- SECTION:FINAL_SUMMARY:END -->
