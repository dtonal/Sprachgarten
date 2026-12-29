---
id: SG-79
title: KI-Lückensätze in den Übungen mit Melden und Zurücknahme
status: Done
assignee:
  - '@codex'
created_date: '2026-12-21T19:18:11Z'
updated_date: '2026-12-22T16:53:55Z'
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
- [x] #1 KI-Lückensätze erscheinen auf den Lückenstufen nach doc-12 I2.1/I2.3 und werden nach denselben Regeln wie Lexikon-Sätze bewertet
- [x] #2 Ein KI-Satz ersetzt die Ersatzübung, wenn kein Lexikon-Satz sichtbar ist; Endstufe und Freischaltung hängen weiter nur am Lexikon
- [x] #3 „Satz melden“ auf der Ergebnisanzeige stellt den Lernstand von vor der Antwort wieder her, streicht die geplante Wiederholung und löscht den Satz (I8.1)
- [x] #4 Zurückgenommene Antworten zählen nicht für Trefferquote, Zusammenfassung und Regler; Meldung und Satzquelle stehen in der Lerner-DB (echte Migration, rulesVersion 4)
- [x] #5 Die Fachlogik ist mit Unit-Tests abgedeckt; die Oberfläche ist im Emulator mit dem Fake geprüft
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

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Satzvorrat vor Anzeige erneut prüfen und in Wort- und Einheitenübungen integrieren. 2. Satzquelle, Meldungen und Rücknahme mit Room-Migration und rulesVersion 4 umsetzen. 3. Ergebnisansicht und Meldedialog ergänzen. 4. Fachlogik, Migration, Projektprüfungen und Fake im Emulator prüfen, Review und PR.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Satzvorrat vor Anzeige per AiContentChecker nachprüfen. Die Antwort wird sofort gespeichert, Wiederholung und Zusammenfassung erst beim Weitergehen oder Beenden übernommen. Bei Meldung stellt eine Room-Transaktion den vorherigen Lernstand wieder her und verknüpft die Meldung mit der Antwort. Die Abfragen schließen gemeldete Antworten aus. Migration 7 auf 8, rulesVersion 4 und sessionRulesVersion 3 (doc-8 führte noch 1, Implementierung bereits 2). Emulator mit FakeAiClient und SentenceReportTest bestanden, Screenshot captures/sg-79/61-satzmeldung.png. Kodierungsfehler im ersten Durchlauf korrigiert.

Prüfung mit gradlew.bat assembleDebug testDebugUnitTest spotlessCheck lint erfolgreich. 720 JVM-Tests inklusive Migration, Wort- und Einheitenrücknahme, Sitzungsplanung und Auswahl. Android Lint 0 Fehler, 16 Warnungen, 1 Hinweis. Instrumentierter Compose-Test mit Fake-Satz auf dem Emulator grün. Python unittest discover mit tools/lexicon (201, requirements.txt lokal im ignorierten Build-Ordner), .claude/hooks (7) und .codex/hooks (5) grün. Diff geprüft. Kein low-risk wegen Room-Schema und CHANGELOG.md.

### Review SG-79 (Projektmanager, 2026-12-22)

Geprüft: sg-79-ki-luecken, Stand 879048f

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | blockiert |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | blockiert |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | entfällt |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | blockiert |

Blockierend:
- K2, K7, K13: `TrainingSentences.kt:55–60` löscht einen Satz auch nach erfolgreicher erneuter Prüfung, sobald sich die ermittelte Eintrags-ID oder Zelle geändert hat. Bei einer mehrdeutigen Form einer Einheit sind zunächst zwei passende Wörter auf Stufe 2, daher ist die gespeicherte `entryId` null. Fällt eines auf Stufe 1, liefert `AiContentChecker.unitReadings` nur noch das andere Wort und damit eine eindeutige `entryId`. Obwohl das Lexikon unverändert und der Satz weiterhin gültig ist, wird der Satz dauerhaft gelöscht. Das widerspricht doc-12 I7.6/I7.7 und kann zur Ersatzübung trotz gültigem Vorrat führen. Die Entscheidung über Löschen und Überspringen dem `RecheckOutcome` überlassen und bei `SHOW` die neu geprüften Daten verwenden. Den Fall mit einem Regressionstest absichern.

Hinweise:
- K4: Der vorgelegte Gradle-Lauf in `build/checks.log` ist erfolgreich. 720 JVM-Tests, 201 Lexikon-Tests, 7 Claude- und 5 Codex-Hooktests sowie der Emulator-Test mit Fake sind belegt. Der Screenshot `captures/sg-79/61-satzmeldung.png` zeigt den Meldedialog mit ausgewähltem Grund.
- K12: Noch kein PR vorhanden. Wegen `app/schemas/` und `CHANGELOG.md` ist `low-risk` ausgeschlossen.

REVIEW-ERGEBNIS: BLOCKIERT

Nachbesserung zum Review 879048f. Nur RecheckOutcome.DELETE entfernt einen Satz. Die Auswahl der Einheit verwendet die aktuell geprüfte Zuordnung von Wort und Zelle. validAmbiguousSentenceSurvivesChangeInKnownWords prüft den Wechsel von zwei möglichen Wörtern zu einem bei unveränderter Inhalts-ID und erhaltenem Vorrat. Erneut gradlew.bat assembleDebug testDebugUnitTest spotlessCheck lint erfolgreich, 721 JVM-Tests ohne Fehler oder Auslassungen. Keine Änderung am Meldedialog.

### Review SG-79 (Projektmanager, 2026-12-22)

Geprüft: sg-79-ki-luecken, Stand 02ab00c

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | entfällt |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok |

Blockierend:

keine

Hinweise:
- K2, K7, K13: Der Blocker aus dem Review von 879048f ist behoben. `TrainingSentences.visible` löscht nur bei `RecheckOutcome.DELETE`. `UnitExercises.select` verwendet die erneut geprüfte Zuordnung. Der Regressionstest `validAmbiguousSentenceSurvivesChangeInKnownWords` belegt den Erhalt eines weiterhin gültigen Satzes einschließlich Inhalts-ID bei verändertem Lernstand.
- K4: Der erneute Gradle-Lauf in `build/checks.log` ist erfolgreich. 721 JVM-Tests, keine Lintfehler. Die Nachweise für den unveränderten Meldedialog im Emulator mit Fake und die Python-Tests liegen vor.
- K12: Noch kein PR vorhanden. Wegen `app/schemas/` und `CHANGELOG.md` ist `low-risk` ausgeschlossen.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Das Training wählt zusätzlich erneut geprüfte KI-Lückensätze aus dem lokalen Vorrat. Auf der Ergebnisanzeige kann der Lernende sie mit optionalem Grund melden. Die Meldung nimmt die Bewertung zurück, entfernt den Satz und schließt die Antwort von Statistik und Regler aus. Endstufe und Freischaltung bleiben vom Lexikon abhängig.
<!-- SECTION:FINAL_SUMMARY:END -->
