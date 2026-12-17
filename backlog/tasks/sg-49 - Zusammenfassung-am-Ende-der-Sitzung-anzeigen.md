---
id: SG-49
title: Zusammenfassung am Ende der Sitzung anzeigen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-17T06:37:43Z'
updated_date: '2026-12-17T08:52:30Z'
labels:
  - ui
  - rueckmeldung
milestone: m-1
dependencies: []
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
  - backlog/docs/konzept/doc-9 - Sprachgarten-–-Gestaltungskonzept.md
priority: medium
type: feature
ordinal: 29700
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Rückmeldung von Person A nach der ersten Nutzungswoche (SG-28, 17.12.2026): Heute kehrt die App nach Ablauf des Zeitbudgets oder nach Abbruch direkt zum Startbildschirm zurück (SG-27, doc-8 S6). Was in der Sitzung passiert ist, sieht man nicht. Eine kleine Zusammenfassung am Ende zeigt, was gelernt wurde, und macht den Fortschritt einer einzelnen Sitzung greifbar.

Rahmen: Keine Gamification (doc-2 Abschnitt 4, Nicht-Ziele): keine Punkte, Streaks oder Ranglisten, auch nicht versteckt in der Zusammenfassung. Gestaltung im Garten-Stil nach doc-9. Welche Zahlen und Wörter genau gezeigt werden, legt der Task fest; Kandidaten sind neue Wörter, Wörter mit Aufstieg auf der Leiter, Wörter, die jetzt sitzen, und Wörter, die noch Übung brauchen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Nach Ablauf des Zeitbudgets zeigt die App eine Zusammenfassung der Sitzung, bevor sie zum Startbildschirm zurückkehrt
- [x] #2 Die Zusammenfassung nennt mindestens die neu begonnenen Wörter und die Wörter, die in der Sitzung falsch beantwortet wurden, jeweils mit Wort und deutscher Bedeutung
- [x] #3 Bei Abbruch einer Sitzung mit mindestens einer Antwort erscheint die Zusammenfassung ebenfalls; ohne Antwort kehrt die App direkt zum Startbildschirm zurück
- [x] #4 Die Zusammenfassung enthält keine Gamification-Elemente (Punkte, Streaks, Ranglisten)
- [x] #5 Die Regeln zum Sitzungsende in doc-8 S6 sind um die Zusammenfassung ergänzt
- [x] #6 Die Logik der Zusammenfassung ist mit Unit-Tests abgedeckt, UI-Texte stehen in strings.xml
- [x] #7 Im Emulator geprüft: Zusammenfassung nach Ablauf des Budgets und nach Abbruch, mit Screenshot-Nachweis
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
1. core.session: reine Klasse SessionSummary/SessionSummaryCollector, sammelt je Antwort Eintrag, Wort, Bedeutung, Ergebnis, Kontakt und Status vorher/nachher; liefert neu begonnene Wörter, falsch beantwortete Wörter (noch üben), Wörter, die jetzt sitzen, und die Zahl geübter Wörter. Unit-Tests.
2. TrainingViewModel: Collector pro Sitzung füttern (Status aus AnswerRecorder), Finished trägt die Zusammenfassung. Abbruch (Lernender oder Hintergrund) ohne Antwort: direkt Idle.
3. TrainingScreen: Finished-Bildschirm zur Zusammenfassung im Garten-Stil ausbauen (doc-9), scrollbar, Texte in strings.xml, keine Punkte/Streaks.
4. ViewModel-Tests erweitern, doc-8 S6 ergänzen, CHANGELOG.
5. Build, Tests, spotless, lint; Emulator mit Screenshot nach Budgetende und nach Abbruch.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- Fachlogik in core.session: SessionSummaryCollector sammelt je Antwort Wort, Hauptbedeutung, Ergebnis, Kontakt und Status vorher/nachher; SessionSummary liefert geübte Wörter, neu gesät, sitzt jetzt, braucht noch Übung, schon gekannt (SessionSummaryTest).
- TrainingViewModel füttert den Collector nach jeder gespeicherten Antwort; Finished trägt die Zusammenfassung. Abbruch (Lernender oder langer Hintergrund) ohne Antwort setzt direkt Idle; „Fertig für heute“ erscheint immer (neue Tests in TrainingViewModelTest).
- Abschluss-Bildschirm scrollbar mit Blattkarten je Gruppe (Spross, Blüte), Texte in strings.xml; der alte Plural „Antworten sind gespeichert“ entfällt, die Zahl geübter Wörter ersetzt ihn. Keine Punkte, Serien oder Vergleiche.
- doc-8 S6 um die Zusammenfassung ergänzt, doc-9 Abschnitt 5 um die Gestaltung, CHANGELOG unter „Noch nicht ausgeliefert“.
- Keine Änderung an Lerner-DB, Eintrags-IDs oder rulesVersion.

Prüfung: assembleDebug, testDebugUnitTest, spotlessCheck und lint grün. Emulator (Pixel_8_API_35): Abbruch ohne Antwort kehrt direkt zum Start zurück; Abbruch nach vier Antworten zeigt die Zusammenfassung (neu gesät 2, braucht noch Übung 1); 5-Minuten-Sitzung nach Ablauf des Budgets zeigt „Die gewählte Zeit ist um.“ mit neu gesät und braucht noch Übung. Screenshots liegen außerhalb des Repos.

### Review SG-49 (Projektmanager, 2026-12-17)

Geprüft: Branch sg-49-sitzungs-zusammenfassung, Stand d280d67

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
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt (noch kein PR; low-risk nicht zulässig, siehe Hinweise) |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- keine

Hinweise:
- K12: Noch kein PR (`gh pr list --head sg-49-sitzungs-zusammenfassung` leer). Für das Label `low-risk` kommt der PR nicht in Frage: `CHANGELOG.md` im Wurzelordner liegt außerhalb der erlaubten Pfade aus doc-5 K12 (erlaubt sind nur `backlog/`, `README.md`, `app/src/main/` ohne Manifest, `app/src/test/`, `app/src/androidTest/`, `tools/`). Der Merge erfolgt durch den Entwickler.
- K13: Kleines Zeitfenster beim Abbruch: `end()` prüft `busy` nicht (TrainingViewModel.kt:200-203). Tippt man eine Antwort und gleich danach auf Beenden, kann `finish()` (Z. 323-344) die Zusammenfassung bilden, bevor `record()` nach dem suspendierenden `recorder.record` die Antwort per `current.summary.add` (Z. 275) einträgt. Folge: Die gespeicherte Antwort fehlt in der Zusammenfassung; war es die einzige, zeigt die App Idle statt der Zusammenfassung (abweichend vom neuen Text in doc-8 S6). Kein Datenverlust, die Antwort ist gespeichert; dasselbe Rennen bestand schon für den alten Zähler `answered`. Fenster ist eine Datenbank-Schreibzeit lang, daher Hinweis; ein Folge-Task oder ein Abwarten laufender Antworten in `end()` wäre möglich.
- K13: Doppelte Abfrage je Antwort: `progress.progress(task.entry.id)` in TrainingViewModel.kt:258 liest denselben Stand, den `AnswerRecorder.record` (AnswerRecorder.kt:42) direkt danach noch einmal liest. Der Recorder könnte den Stand vorher mitliefern. Nur Performance/Duplikat, ohne Entscheidungsbedarf.
- K13: `SummarySection(title: Int, ...)` in TrainingScreen.kt ohne `@StringRes`; Lint kann falsche Ressourcen-IDs so nicht erkennen. Nur Lesbarkeit.

Belege zu den übrigen Kriterien:
- K2/K3: AC 1-7 und DoD 1-6 abgehakt; AC 3 durch `finish()` (Idle bei leerer Zusammenfassung außer COMPLETED) und die Tests „ended early without an answer ...“ sowie „a long time in the background without an answer ...“; AC 2 durch Test „the summary names the new words and the words answered wrong with their meaning“; Emulator-Nachweis in den Notizen (Abbruch ohne/mit Antwort, Budgetende), Screenshots außerhalb des Repos.
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL.
- K5: `SessionSummaryCollector` in core.session ist rein (Imports nur core.model) und durch SessionSummaryTest abgedeckt (leer, Zählung, neu nur bei Kontakt 1, Kenne ich schon, falsch trotz späterer richtiger Antwort, sitzt jetzt mit Rückfall). Der geänderte Test „a long time in the background ends the session“ bekommt eine Antwort, weil sich das Verhalten bewusst ändert; keine Lockerung.
- K6: UI-Texte neu in strings.xml (`training_summary_*`), keine Versionen, keine DB-Änderung.
- K7: doc-8 S6 um die Zusammenfassung ergänzt, doc-9 Abschnitt 5 um die Gestaltung; keine Punkte, Serien oder Vergleiche (doc-2 Nicht-Ziele).
- K8: Diff nur Task-bezogen, ein Commit `SG-49: ...` auf dem Start-Commit von main.
- K9: Status Done, Assignee, Plan, Notizen und Final Summary vorhanden; Task-Datei im Diff; `git status` sauber.
- K11: Nur Rollen („Person A“), keine privaten Daten oder Secrets.
- K13 sonst: Logik von neu gesät, sitzt jetzt (Status vor der ersten, nach der letzten Antwort), braucht noch Übung (nur WRONG) und schon gekannt entspricht doc-8 S6; `Finished.answered` bleibt als abgeleitete Eigenschaft für bestehende Tests.

REVIEW-ERGEBNIS: BESTANDEN

Nach dem Review: K13-Hinweise 1 und 3 behoben. end() wartet auf eine gerade gespeicherte Antwort (Run.recording), damit sie in der Zusammenfassung steht; im Emulator geprüft (antworten und sofort beenden zeigt die Zusammenfassung mit dem Wort). SummarySection nimmt @StringRes. Hinweis 2 (doppelte Abfrage des Lernstands je Antwort) bleibt bewusst: eine kleine Abfrage je Antwort, die Signatur von AnswerRecorder bleibt unverändert. Build, Tests, spotlessCheck und lint erneut grün.

### Review SG-49 (Projektmanager, 2026-12-17, Nach-Review)

Geprüft: Branch sg-49-sitzungs-zusammenfassung, Stand 0c9513f (Fokus K13 auf d280d67..0c9513f)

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
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt (noch kein PR; low-risk nicht zulässig, siehe Hinweise) |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- keine

Hinweise:
- K12: Unverändert gilt: `CHANGELOG.md` im Wurzelordner liegt außerhalb der erlaubten Pfade aus doc-5 K12, der PR bekommt kein Label `low-risk`; Merge durch den Entwickler.
- K13: Die doppelte Abfrage des Lernstands je Antwort (TrainingViewModel.kt, `progress.progress` vor `recorder.record`) bleibt wie angekündigt; nur Performance, ohne Entscheidungsbedarf.
- K13: Für das Warten von `end()` auf `Run.recording` gibt es keinen eigenen ViewModel-Test (Antwort tippen, vor Abschluss des Speicherns beenden). Das ist kein Fachlogik-Code nach K5; nur Information.

Prüfung des Fix-Commits 0c9513f:
- `end()` wartet per `current.recording?.join()` auf die laufende Antwort, dann `finish()`. Gesetzt wird `recording` in `answer()` und `knownAlready()`. Bei `knownAlready()` umfasst der Job auch `showNext()`. Löst `showNext()` dabei selbst das Ende aus (Budget um), kehrt das `finish()` aus `end()` über `run !== current` zurück: kein doppeltes Ende. Ein zweiter Tipp auf Beenden ist ebenso harmlos. Kein Deadlock: `join()` wartet auf eine andere Coroutine im selben Scope; beim Abbau des ViewModels werden beide abgebrochen. Ein beendeter Job bleibt in `recording` stehen, `join()` kehrt dann sofort zurück. Der Abbruch nach langem Hintergrund (`onForeground`) wartet nicht, dort ist eine laufende Speicherung nach über 10 Minuten nicht realistisch. Der K13-Hinweis aus dem ersten Review ist damit behoben.
- `@StringRes` an `SummarySection(title)` ergänzt: behoben.
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain`: BUILD SUCCESSFUL.
- K9: Task-Datei mit erstem Review im Commit, `git status` sauber; der Diff enthält nur die zwei Code-Dateien und die Task-Datei, keine Änderung an Tests oder Dokumenten.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Am Ende einer Sitzung zeigt die App jetzt eine Zusammenfassung: Zahl der geübten Wörter sowie die Gruppen neu gesät, sitzt jetzt, braucht noch Übung und schon gekannt, jeweils Wort mit deutscher Hauptbedeutung. Logik als reine Klasse SessionSummaryCollector in core.session mit Unit-Tests, eingebunden im TrainingViewModel; ein Abbruch ohne Antwort führt direkt zum Start. Regeln in doc-8 S6, Gestaltung in doc-9 Abschnitt 5, CHANGELOG ergänzt. Keine Gamification, keine Änderung an Lerner-DB oder rulesVersion.
<!-- SECTION:FINAL_SUMMARY:END -->
