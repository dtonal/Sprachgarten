---
id: SG-62
title: Sichtbarkeit der Sätze nach Grammatik-Einheiten und Wortleiter anpassen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-18T07:04:32Z'
updated_date: '2026-12-18T17:00:57Z'
labels:
  - lernlogik
milestone: m-2
dependencies:
  - SG-61
documentation:
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
priority: high
type: feature
ordinal: 46100
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Nach doc-11 G11.2 und G11.4: Die App zeigt nur Sätze, deren Einheiten freigeschaltet sind. Lückensatz der Wortleiter nur aus sichtbaren Sätzen, Ersatzübung aus Stufe 3 bewertet wie Stufe 4, wenn kein Satz sichtbar ist. Verben enden auf der Wortleiter bei Stufe 3 außer mit Infinitiv-Satz. Bewertung OTHER_FORM_OF_WORD im Lückensatz der Wortleiter (G14.4).

Grundvorrat (SG-66, doc-11 G10.3, G11.2): In den Übungen und im Check einer Einheit gilt für ihre eigenen Sätze je Einheit auch der Grundvorrat (es.verb.ser, es.praes.ar) als freigeschaltet. Für andere Sätze gilt die Ausnahme nicht. Der Grundvorrat steht bisher nur im Katalog des Werkzeugs (Feld coreUnits), nicht in der Lexikon-DB. Zu entscheiden ist, wie die App ihn erfährt, z. B. über eine Spalte oder Tabelle in der Lexikon-DB (Schema-Änderung, Bautool und Testlexikon im selben PR) oder über das Sprachmodul.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Die Sichtbarkeitsregel ist zentral umgesetzt und mit Unit-Tests abgedeckt (auch unbekannte Einheiten-IDs)
- [x] #2 Ersatzübung und Endstufe der Verben sind umgesetzt und getestet; im Emulator geprüft
- [x] #3 Nach einem Update mit dem neuen Lexikon ist ohne freigeschaltete Einheit kein Satz sichtbar, Wörter auf Stufe 4 bekommen die Ersatzübung
- [x] #4 Die Ausnahme für den Grundvorrat (doc-11 G11.2) ist umgesetzt und getestet; die App bekommt den Grundvorrat aus dem Katalog (coreUnits), nicht hart im Kern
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
1. Grundvorrat in die Lexikon-DB: Spalte `core` in `grammar_unit` (aus `coreUnits` des Katalogs), Schemaversion der Lexikon-DB erhöhen, `build_db.py` und Testlexikon im selben PR anpassen; `GrammarUnit.core` im Modell. So kommt der Grundvorrat aus dem Katalog, nicht hart aus Kern oder Sprachmodul.
2. Zentrale Sichtbarkeitsregel in `core.learner` (`SentenceVisibility`): Satz sichtbar, wenn alle Einheiten seiner Liste freigeschaltet und bekannt sind; leere Liste nur für Sprachen ohne Katalog sichtbar. Ausnahmen als Parameter: geprüfte Einheit im Check, Grundvorrat nur für eigene Sätze der geübten Einheit. Unit-Tests inkl. unbekannter Einheiten-IDs.
3. Wortleiter: `ExerciseRules` wählt Lückensätze nur aus sichtbaren Sätzen. Stufe 4 ohne sichtbaren Satz: Ersatzübung aus Stufe 3 (Recall), bewertet und protokolliert als Stufe 4; Endstufe bleibt unverändert. Endstufe der Verben (Stufe 3 außer mit Infinitiv-Satz) prüfen und testen.
4. Lückensatz: Formtabelle des Worts an `gradeGap` übergeben, damit `OTHER_FORM_OF_WORD` (G14.4) in der App greift.
5. Verdrahtung in Training: freigeschaltete Einheiten aus der Lerner-DB und Formtabellen laden, an `ExerciseBuilder` geben.
6. Prüfen: Build, Unit-Tests, spotless, lint; im Emulator mit dem Testlexikon: ohne freigeschaltete Einheit kein Satz, Wort auf Stufe 4 bekommt die Ersatzübung. CHANGELOG ergänzen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- Grundvorrat (AC #4): Entscheidung für eine Spalte `core` in `grammar_unit` der Lexikon-DB (aus `coreUnits` des Katalogs), nicht im Sprachmodul, weil AC #4 „aus dem Katalog, nicht hart im Kern“ verlangt und das Sprachmodul den Katalog sonst doppelt führen müsste. Room-Schema der Lexikon-DB 3 → 4, `database.py` schreibt die Spalte, Testlexikon als Version 5 neu gebaut. `GrammarUnit.core` im Modell.
- Sichtbarkeitsregel zentral in `core.learner.SentenceVisibility`: sichtbar, wenn die Liste nicht leer ist und alle Einheiten freigeschaltet (Lernstand vorhanden) und in der Lexikon-DB bekannt sind. Unbekannte IDs sind nie freigeschaltet. `isVisibleInUnit` für Übungen und Check einer Einheit (SG-64/65): geprüfte Einheit im Check, Grundvorrat nur für eigene Sätze. Eine Sprache ohne Einheiten in der Lexikon-DB zeigt alle Sätze (Schwedisch; Spanisch bis SG-60 Einheiten mit geprüfter Karte liefert). Der Testmodus (SG-44) nutzt `SentenceVisibility.EVERYTHING`.
- Wortleiter: `ExerciseRules.visibleGapSentences`/`pickSentence` filtern nach Sichtbarkeit, die Endstufe zählt weiter alle Lückensätze (G11.4). `ExerciseBuilder`: Stufe 4 ohne sichtbaren Satz → `Recall` mit `replacesGap = true`, `stage` 4 (Bewertung und Protokoll als Stufe 4, ohne Satzindex). Titel der Ersatzübung „Abrufen“. Endstufe 3 der Verben ohne Infinitiv-Satz kam aus SG-61, hier mit Test auf Builder-Ebene und im Emulator geprüft.
- OTHER_FORM_OF_WORD: `ExerciseTask.Gap.wordCells`; `TrainingViewModel` lädt die Formtabelle je Übung aus der Lexikon-DB und die freigeschalteten Einheiten je Übung aus der Lerner-DB (Freischaltung während der Sitzung kommt mit SG-63). Der Testmodus gibt die Formtabelle ebenfalls mit.
- Doku: doc-11 G11.2 (Umsetzungsnotiz), doc-7 F10 (Schema 4), tools/lexicon/README.md, CHANGELOG.

Prüfung:
- assembleDebug, testDebugUnitTest, spotlessCheck, lint grün; Lexikon-Werkzeuge: 173 Tests OK (venv mit requirements.txt).
- Emulator (Testlexikon, Lerner-DB per run-as mit Stufe-4-Einträgen befüllt), Screenshots unter captures/sg-62/: hablar (Stufe 4 gespeichert) kommt als Stufe 3; casa auf Stufe 4 ohne sichtbaren Satz bekommt „Abrufen“, Protokoll exercise_stage 4 ohne sentence_index, Stufe bleibt 4; nach Freischaltung von es.satz.aussage und es.praes.ar zeigt bien seinen Lückensatz; im Testmodus gibt „casas“ für „casa“ „Fast richtig“ mit dem Hinweis zur Form. Keine Abstürze.
- Echtes Lexikon probeweise in einer Kopie im Scratchpad mit Schema 4 gebaut (Version 5, 0 Einheiten, 201 Formtabellen): baut fehlerfrei. Die private Ablage ist unverändert.

Folgen:
- Die App-Datei des echten Lexikons in der privaten Ablage hat noch Schema 3. Debug-Builds mit `sprachgarten.lexiconAssets` starten erst nach dem Neubau (`python tools/lexicon/build_db.py --data-dir ../Sprachgarten-lexikon --version 5`), danach Sicherung nach README. Im Worktree ist die Eigenschaft deshalb auskommentiert (wie in SG-57). Spätestens die nächste Auslieferung baut das echte Lexikon neu (doc-10, G16.4).
- DoD #4: Screenshots liegen im Worktree unter captures/sg-62/, nicht im Repo.

### Review SG-62 (Projektmanager, 2026-12-18)

Geprüft: Branch sg-62-sichtbarkeit-saetze, Stand af6c3e5

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | Hinweis |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- keine

Hinweise:
- K4: `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL (Exit 0). `python -m unittest discover -s tools/lexicon` mit dem System-Python scheitert nur an `ModuleNotFoundError: No module named jsonschema` (Umgebung, nicht Code); die venv mit requirements.txt lässt der Bash-Wächter nicht zu. Die Notizen melden 173 Tests OK mit venv, die CI führt die Werkzeug-Tests aus. Vor dem Merge den CI-Lauf abwarten.
- K7: doc-11 G11.2 bekommt im Branch die Umsetzungsnotiz, dass eine Sprache ohne Einheiten in der Lexikon-DB alle Sätze zeigt. Folge: Mit dem heutigen echten spanischen Lexikon (0 Einheiten, laut Notizen) bleiben nach dem Update alle Lückensätze sichtbar, obwohl G11.2/G16.2 „kein Satz sichtbar“ vorsehen; AC #3 ist nur mit dem Testlexikon nachgewiesen (TestLexiconAssetTest, Emulator). Die Abweichung ist dokumentiert und begründet (sonst hätte Spanisch bis SG-60 nie einen Lückensatz); der Entwickler bestätigt die Auslegung.
- K10: Der Neubau des echten Lexikons mit Schema 4 und die Sicherung sind offen und nur in Final Summary und Notizen genannt, ohne Folge-Task. Bis dahin starten Debug-Builds mit `sprachgarten.lexiconAssets` nicht (App-Datei hat Schema 3). Laut Notizen fängt spätestens die nächste Auslieferung das ab (doc-10, G16.4).
- K13: Performance, ohne Entscheidungsbedarf: `TrainingViewModel.showNext` (TrainingViewModel.kt:377-382) liest für jede Übung `unitProgress.allProgress()` komplett und `lexicon.formTables(...)`, auch für Übungen der Stufen 1-3, die weder Sichtbarkeit noch Formtabelle brauchen. Bei der Größe der Daten unkritisch; die Abfragen sind suspend (Room), also nicht auf dem Main-Thread. Logik geprüft ohne Befund: `SentenceVisibility` (unbekannte IDs nie freigeschaltet, auch nicht im Check; leere Liste mit Katalog unsichtbar; Grundvorrat nur bei eigenen Sätzen), `ExerciseBuilder.build` (Stufe 4 ohne sichtbaren Satz ergibt Recall mit stage 4 und replacesGap, kein checkNotNull-Absturz mehr; Endstufe weiter aus allen Lückensätzen), `stageName` in TrainingScreen.kt, `database.py` (core aus catalog.coreUnits, Spalte passt zu Room-Schema 4.json, INTEGER NOT NULL).

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Sätze erscheinen nur noch, wenn alle ihre Grammatik-Einheiten freigeschaltet sind (doc-11 G11.2), zentral in `SentenceVisibility` (core.learner), mit Ausnahmen für Check und Grundvorrat bei den eigenen Sätzen einer Einheit. Der Grundvorrat kommt aus `coreUnits` des Katalogs über die neue Spalte `grammar_unit.core` (Lexikon-DB Schema 4, Bautool und Testlexikon angepasst). Wortleiter: Lückensatz nur aus sichtbaren Sätzen; Stufe 4 ohne sichtbaren Satz zeigt „Abrufen“ und zählt als Stufe 4 (G11.4); Verben ohne Infinitiv-Satz enden auf Stufe 3. Im Lückensatz ist eine andere Form desselben Worts fast richtig (OTHER_FORM_OF_WORD, G14.4), weil Training und Testmodus jetzt die Formtabelle mitgeben. Unit-Tests, Werkzeug-Tests und Emulator-Prüfung grün. Offen für den Entwickler: echtes Lexikon mit Schema 4 neu bauen und sichern, sonst starten Debug-Builds mit dem echten Lexikon nicht.
<!-- SECTION:FINAL_SUMMARY:END -->
