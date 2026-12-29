---
id: SG-93
title: >-
  Antwort zu einem Foto im Kern prüfen, dem Lexikon zuordnen und als Lektion
  planen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-23T09:11:58Z'
updated_date: '2026-12-23T11:34:53Z'
labels:
  - ki
  - lernlogik
milestone: m-2
dependencies:
  - SG-53
documentation:
  - backlog/docs/konzept/doc-13 - Sprachgarten-–-Regeln-für-Übungen-aus-Fotos.md
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
priority: medium
type: feature
ordinal: 87000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die KI liefert zu einem Foto Wörter, Texte und Lückensätze (doc-13 P2). Die App darf sich darauf nicht verlassen: Sie muss offline prüfen, was sie übernimmt, die Wörter selbst Lexikon und eigenen Wörtern zuordnen und daraus eine Übungsfolge mit akzeptierten Antworten bauen (doc-4 R14). Bewertete Sätze dürfen nur freigeschaltete Grammatik nutzen (SG-48). Reine Fachlogik in `core.learner` und `core.session`, ohne SG-92 umsetzbar.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Die Antwort wird nach doc-13 P3.1 geprüft; eine Antwort, die als Ganzes nicht passt, und die Status `nothing_found` und `unsuitable` sind unterscheidbar, einzelne Wörter und Sätze entfallen mit Grund
- [x] #2 Wörter werden nach doc-13 P3.2 zugeordnet: Form vor Grundform, Homographe über die Bedeutung oder als Auswahl, eigenes Wort vor neuem Eintrag, veraltete Einträge als nicht gefunden
- [x] #3 Sätze werden nach doc-13 P6.3 geprüft (Wörter der Lektion gelten als bekannt, Zielform bei nicht gefundenen Wörtern nur Grundform oder Alternative, alle Einheiten freigeschaltet)
- [x] #4 Die Übungsfolge mit Erkennen, Abrufen und Satz und die einmalige Wiederholung falscher Antworten folgen doc-13 P7.1 und P7.2, Werte benannt in einer Konfiguration
- [x] #5 Akzeptierte Antworten und Bewertung folgen doc-13 P7.1 und doc-4 R6 und R7.2
- [x] #6 Alles ist mit JVM-Unit-Tests abgedeckt, darunter ein Foto ohne Text, ein Homograph, eine gesperrte Form im Satz und ein nicht gefundenes Wort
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
1. Bestehende Bausteine lesen (AiContentChecker, Formabgleich, Bewertung R6, Ablenker R9, Sitzungsregeln).
2. core.learner: Prüfung der Foto-Antwort (P3.1), Zuordnung (P3.2), Satzprüfung (P6.3), akzeptierte Antworten (P7.1).
3. core.session: Übungsfolge mit PhotoLessonRules (P7.2), einmalige Wiederholung falscher Antworten.
4. JVM-Unit-Tests inkl. Foto ohne Text, Homograph, gesperrte Form, nicht gefundenes Wort.
5. Build, Tests, spotless, lint; Review; PR.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- core.learner/PhotoLesson.kt: Modelle der Foto-Antwort (Entwürfe, Zuordnung Found/Ambiguous/NotFound, geprüfte Lektion, Ablehnungen ohne Text, Ergebnis ACCEPTED/INVALID/NOTHING_FOUND/UNSUITABLE/NO_WORDS).
- AiContentSchema.photoLesson: Schema nach P2.3/P3.1, Grenzen photoMaxWords/Texts/Sentences in AiContentRules (P12). Wortart aus LanguageModule.partsOfSpeech (neu, Standard alle Wortarten), Genus m/f nur bei Nomen (sonst FIELD_MISMATCH), Dubletten nach normalisierter Grundform.
- PhotoLessonChecker: Zuordnung P3.2 (Form vor Grundform, nur Wortart der KI, eigenes Wort im Training oder vorgemerkt vor gleichem Lexikonwort, Bedeutung entscheidet Homographe, sonst Auswahl; Wahl als choices-Parameter fürs erneute Öffnen). Satzprüfung P6.3 über AiContentChecker.recheck: Wörter der Lektion gelten als bekannt, nicht gefundene Wörter als Eintrag photo:<nr> nur mit Grundform und Alternativen (FormIndex.plus), höchstens ein Satz je Wort (NO_ROOM), Dubletten.
- PhotoLessonPractice: Eintrag je Wort (Lexikon bzw. Angaben der KI), Ablenker (Lektion gleiche Wortart, andere Wortart, dann Lexikon nach R9), akzeptierte Antworten, Bewertung über AnswerGrader (R6, R7.2, R8.2).
- core.session/PhotoLessonRun.kt: PhotoLessonRules (photoRetryWrongOnce, photoExerciseGapMin = relearnGapMin), PhotoLessonPlanner (Erkennen zuerst, dann Abrufen und Sätze mit Abstand soweit möglich), PhotoLessonRun mit einmaliger Wiederholung und Entfernen gemeldeter Wörter/Sätze (P7.4).
Auslegungen:
- Einmalige Wiederholung je Wort, nicht je Übung (P7.2 „kommt am Ende einmal wieder, nicht öfter“), mit der Übungsart der ersten falschen Antwort. Als falsch gilt nur WRONG.
- Ein mehrdeutiges Wort ohne Wahl wird mit den Angaben der KI geübt; sein Satz gilt, wenn er zu einem der Kandidaten passt.
- Dubletten von Wörtern nach Grundform allein, weil Sätze ihr Wort über target = Grundform finden.
DoD #4 entfällt: keine UI-Änderung (UI folgt in SG-95).
Tests: PhotoLessonCheckTest (20), PhotoLessonPracticeTest (7), PhotoLessonRunTest (6); assembleDebug, testDebugUnitTest, spotlessCheck, lint grün.

### Review SG-93 (Projektmanager, 2026-12-23)

Geprüft: Branch sg-93-foto-antwort-kern, Stand fd3a59e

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
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Belege:
- K1: Branch sg-93-foto-antwort-kern, ein Commit `fd3a59e SG-93: Antwort zu einem Foto im Kern prüfen, ...`, keine fremden Commits (`git log caa2d33..HEAD`).
- K2: AC1 `PhotoLessonChecker.check` mit `PhotoCheckOutcome` INVALID/NOTHING_FOUND/UNSUITABLE/NO_WORDS, Ablehnungen je Teil mit Grund (`PhotoRejection`); AC2 `match`/`entriesFor`/`withoutShadowed`, veraltete Einträge über `FormIndex.entries` (filterNot deprecated); AC3 `sentences` mit Lektionswörtern als bekannt, `photo:<nr>`-Einträge ohne Formtabelle, Prüfung über `AiContentChecker.recheck`; AC4 `PhotoLessonPlanner`/`PhotoLessonRun` mit `PhotoLessonRules`; AC5 `PhotoLessonPractice` über `AnswerGrader`; AC6 Tests `a photo without text is a full lesson...`, `a homograph is decided by the meaning...`, `a form with a locked unit is never graded`, `a word not found ...`.
- K3: DoD 1-3, 5, 6 abgehakt; DoD 4 in den Notizen als entfällt begründet (keine UI, folgt in SG-95).
- K4: eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` -> BUILD SUCCESSFUL (1m 9s). Keine Hook- oder Tool-Dateien geändert.
- K6: Neue Fachlogik nur in core.learner und core.session ohne Android-Importe; core importiert kein lang.es (nur Tests nutzen SpanishLanguageModule wie bisher); `LanguageModule.partsOfSpeech` in lang.api mit Standardwert; keine UI-Texte, keine Versionen.
- K7: Umsetzung folgt doc-13 P3.1, P3.2, P6.3, P7.1, P7.2, P12; die Auslegungen (Wiederholung je Wort, mehrdeutiges Wort ohne Wahl mit Angaben der KI, Dubletten nach Grundform) sind in den Notizen begründet und mit dem Wortlaut vereinbar.
- K9: Task-Datei im Diff, Status Done, Assignee @claude, Plan, Notizen und Final Summary vorhanden; Arbeitsbaum sauber.
- K10: UI-Teil liegt in SG-95 (To Do, hängt von SG-93 ab).
- K11: Diff enthält nur Testwörter und Code, keine Namen, Pfade oder Secrets.

Blockierend:
- keine

Hinweise:
- K13: `AiContentSchema.photoWord` verwirft ein Wort mit `"gender": ""` als SCHEMA (Lookup in `GENDERS` liefert null -> `return schema`). Liefert die KI bei Nicht-Nomen einen leeren String statt null, fallen alle Verben und Adjektive weg. Das Schema `photo-lesson.schema.json` gibt es noch nicht; beim Anlegen gender als nullable (oder Enum m/f/null) festlegen oder hier "" wie null behandeln. Ebenso verwirft `optionalTexts("alternatives")` das ganze Wort bei einer leeren Alternative, obwohl `PhotoLessonChecker.alternatives` leere Einträge ohnehin herausfiltert (dort damit nur für Normalisierung zu leer wirksam).
- K13: Dubletten werden nur nach der Grundform der KI erkannt (`words`, `seen.add(index.normalize(draft.lemma))`). Zwei Foto-Wörter mit verschiedenen Grundformen, die über Form oder Alternative auf denselben Eintrag fallen (z. B. lemma "tomates" mit form "tomates" und lemma "tomate"), werden beide als Found desselben Eintrags geübt. Vermuteter Randfall, in den Notizen als bewusste Auslegung genannt; ggf. in SG-95 beim Ergebnis zusammenfassen.
- K13: `FormIndex.plus` baut bei jedem `check` mit einem nicht gefundenen Wort den ganzen Index des Lexikons neu auf (`PhotoLessonChecker.sentences`, `index.plus(missing)`); bei echtem Lexikon spürbar, der Aufruf in SG-95 gehört deshalb auf einen Hintergrund-Dispatcher. Kleinigkeit: in `PhotoLessonChecker.check(checker, draft, word)` wird die lazy Sequence zweimal ausgewertet (`firstOrNull` und `first`), passt kein Kandidat, läuft `recheck` für den ersten doppelt.
- K5: `PhotoLessonPractice` ist für ein mehrdeutiges Wort ohne Wahl nicht getestet (Übung mit `aiEntry`, Satz gegen einen Kandidaten geprüft, `gradeSentence` mit leerer Formtabelle); `PhotoLessonCheckTest` deckt nur die Satzprüfung dieses Falls ab.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Fachlogik für Foto-Lektionen ohne UI: Prüfung der KI-Antwort zu einem Foto (doc-13 P3.1) mit unterscheidbaren Ergebnissen, Zuordnung der Wörter zu Lexikon und eigenen Wörtern (P3.2), Satzprüfung mit freigeschalteter Grammatik (P6.3), akzeptierte Antworten und Bewertung offline (P7.1) sowie die Übungsfolge mit einmaliger Wiederholung (P7.2) in PhotoLessonRules. 33 JVM-Unit-Tests, darunter Foto ohne Text, Homograph, gesperrte Form im Satz und nicht gefundenes Wort.
<!-- SECTION:FINAL_SUMMARY:END -->
