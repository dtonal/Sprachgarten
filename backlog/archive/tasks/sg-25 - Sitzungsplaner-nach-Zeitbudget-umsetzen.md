---
id: SG-25
title: Sitzungsplaner nach Zeitbudget umsetzen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T18:38:05Z'
updated_date: '2026-12-05T16:15:31Z'
labels:
  - app
  - lernlogik
milestone: m-1
dependencies:
  - SG-18
  - SG-20
  - SG-23
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
priority: high
type: feature
ordinal: 26000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Der Lernende wählt nur eine Dauer, die App entscheidet, was drankommt (doc-2 #8–#10). Neue Wörter kommen nach Häufigkeitsrang ins Training, ohne Einstufungstest und ohne manuelle Pflege. Ihre Zahl richtet sich nach der Trefferquote der letzten Sitzungen. Fällige Wiederholungen bestimmt FSRS. Die Regeln für Länge, Mischung und Dosierung legt SG-18 fest. Die Lernregeln pro Antwort setzt SG-23 um, die Einträge nach Häufigkeit liefert die Lexikon-DB (SG-20).

Der Planer gehört nach `core.session`, bleibt frei von Android-Abhängigkeiten und läuft immer offline (doc-3 E18).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Alle Regeln aus dem Regel-Dokument von SG-18 sind in core.session umgesetzt
- [x] #2 Neue Wörter kommen nach Häufigkeitsrang ins Training, übersprungen werden ignorierte und im Lexikon veraltete Einträge
- [x] #3 Die Zahl neuer Wörter passt sich der Trefferquote der letzten auswertbaren Antworten an (doc-8 S4) und hält die Grenzen aus SG-18 ein
- [x] #4 JVM-Unit-Tests decken ab: erste Sitzung, normaler Tag, Rückstau nach einer Pause, schwache und starke Trefferquote, abgebrochene Sitzung
- [x] #5 Die Schwellwerte liegen als Konfiguration vor und lassen sich ohne Änderung der Logik anpassen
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
Umsetzung in `core.session` (frei von Android), Regeln aus doc-8:

1. `SessionRules`: alle Schwellwerte aus doc-8 S9 als data class mit Startwerten (`DEFAULT`), Bereitstellung über Hilt in `di`.
2. `LearningDay`: Beginn des Lerntags (Ortszeit, `dayStartHour`).
3. `NewWordDosageController`: Trefferquote über die letzten auswertbaren Antworten (S4.1) und Regler `newWordsPer10Min` mit Grenzen und Mindestabständen (S4.2).
4. `SessionPlanner` (reine Logik): fällige Wiederholungen nach Abrufwahrscheinlichkeit bis Budget minus Reserve (S1, S3), Sperre neuer Wörter bei Überlast, Zahl neuer Wörter als Minimum aus Regler, Tageslimit, Platz und Vorrat (S4.3), Auswahl nach Häufigkeitsrang ohne ignorierte und veraltete Einträge (S2.1), Mischung in die ersten zwei Drittel (S2.2), Nachrückvorrat für "kenne ich schon" (S4.4).
5. `TrainingSession` (reine Zustandsmaschine): nächste Übung mit Anlass und Kontaktnummer, Wiederholungen in derselben Sitzung nach 3–5 anderen Übungen (S5.1–S5.4), Nachrücken nach "kenne ich schon" (S4.4), Ende nach aktiver Zeit, Hintergrund-Timeout und Ende durch den Lernenden (S1, S6), Vorziehen nicht fälliger Einträge bei übrigem Budget (S7).
6. `SessionStarter` (Use-Case mit Repositories): lädt Lernstand, Antwortprotokoll, Lexikon und Regler, passt den Regler an und speichert ihn, plant und legt den `SessionRecord` an (S8); beendet Sitzungen mit Grund und aktiver Zeit.
7. JVM-Unit-Tests: erste Sitzung, normaler Tag, Rückstau nach Pause, schwache und starke Trefferquote, abgebrochene Sitzung, dazu Mischung, Abstände, Tageslimit, "kenne ich schon", Vorziehen. Use-Case-Test mit Fake-Repositories.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung in `core.session`:
- `SessionRules`: alle Werte aus doc-8 S9 mit Startwerten. Die Zuordnung "Stufe 1 und 2 = Auswahl, 3 und 4 = Tippen" für die Schätzdauer ist eine Konstante, weil sie aus doc-4 R2 folgt und kein Schwellwert ist. Die Schätzdauer eines neuen Worts ergibt sich aus `maxContactsNewWord` (8 + 8 + 15 s).
- `NewWordDosageController` (S4.1, S4.2): Eine Auswertung im Zielband (80–90 %) zählt ebenfalls als Anpassung und setzt `lastAdjustmentAnswerId`. So werden dieselben Antworten nicht in mehreren Sitzungen hintereinander bewertet.
- `SessionPlanner` (S1–S4, S7): Fällige Wiederholungen werden in strenger Risiko-Reihenfolge eingeplant, bis die nächste nicht mehr passt. Es werden keine späteren, kürzeren Übungen nachgeschoben, damit die riskantesten zuerst drankommen. Die Sperre für neue Wörter (S3) richtet sich nach der geschätzten Dauer aller fälligen Einträge. Neue Wörter kommen auf die Plätze `i * spread / n` innerhalb der ersten zwei Drittel.
- S7 (Vorziehen): Zuerst kommen fällige Einträge, die wegen Überlast nicht eingeplant waren (Anlass DUE), danach nicht fällige nach Abrufwahrscheinlichkeit (Anlass PULLED_FORWARD). doc-8 S7 nennt nur nicht fällige Einträge. Bleibt nach einer Überlast-Planung trotzdem Zeit, sind aber die übrig gebliebenen fälligen Einträge eindeutig dringender.
- `TrainingSession`: Zustandsmaschine für eine laufende Sitzung (S1, S4.4, S5, S6, S7). Sie wiederholt Einträge nach 3–5 anderen Übungen bzw. so spät wie möglich, füllt nach "kenne ich schon" höchstens 15-mal nach und begrenzt die Wiederholungen nach "falsch" und "anderes passendes Wort". Ein neues Wort bekommt bis zu 3 Kontakte mit Anlass NEW_WORD und Kontaktnummer, auch nach "falsch".
- `ActiveTimeTracker` (S1, S6): aktive Zeit und Hintergrund-Timeout; die Bildschirme melden Vorder- und Hintergrund (SG-26/SG-27).
- `SessionStarter` (Use-Case): lädt die aktiven Einträge der Sprache aus dem Lexikon. So fallen veraltete, fehlende und fremdsprachige Ids heraus, denn die Lerner-DB ist nicht nach Sprache getrennt. Danach passt der Use-Case den Regler an, plant und legt den `SessionRecord` an (S8). `finish` speichert Ende, Grund und aktive Zeit. Pro Planung wird die ganze Rangliste der Sprache geladen; bei einigen tausend Einträgen ist das unkritisch.
- `di/SessionModule` stellt `SessionRules` und `Clock` (Ortszeit für den Lerntag) bereit. Noch injiziert niemand `SessionStarter`; alle Abhängigkeiten sind gebunden, Hilt prüft den Graphen ab SG-26/SG-27.

Prüfung: assembleDebug, testDebugUnitTest (inkl. ArchitectureTest), spotlessCheck und lint grün. 45 neue JVM-Tests in `core.session`.
DoD #4 entfällt: keine UI-Änderung.

### Review SG-25 (Projektmanager, 2026-12-05)

Geprüft: Branch sg-25-sitzungsplaner, Stand 7f0e331

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt (noch kein PR) |

Belege zu ok:
- K1: Branch `sg-25-sitzungsplaner`, ein Commit `7f0e331 SG-25: Sitzungsplaner nach Zeitbudget umsetzen` mit Aufzählung im Body; Basis e29138d (Backlog: SG-25 starten), keine fremden Commits.
- K2: #1 alle Werte aus doc-8 S9 in `SessionRules.kt`, Regeln S1 bis S8 in `SessionPlanner`, `TrainingSession`, `NewWordDosageController`, `ActiveTimeTracker`, `LearningDay`, `SessionStarter`. #2 `SessionStarter.planningInput` nimmt nur aktive Einträge der Sprache aus `LexiconRepository.entriesByRank`, filtert IGNORED; Test `ignored and deprecated entries are never planned`. #3 Regler mit Fenster 100, Mindestzahl 20, Abstand 20, Grenzen 0..10; Tests in `NewWordDosageControllerTest`. #4 Tests vorhanden: erste Sitzung, normaler Tag, Rückstau nach Pause, schwache/starke Quote, abgebrochene Sitzung (`SessionPlannerTest`, `NewWordDosageControllerTest`, `SessionStarterTest`, `TrainingSessionTest`). #5 Schwellwerte nur in `SessionRules`, Logik liest sie über `rules.*`.
- K3: DoD #1-#3, #5, #6 abgehakt; #4 in den Notizen als entfällt begründet (keine UI-Änderung).
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` -> BUILD SUCCESSFUL (testDebugUnitTest UP-TO-DATE aus einem grünen Lauf mit identischen Eingaben).
- K5: Neue Logik in `core.session` vollständig mit JVM-Tests abgedeckt, inkl. Randfälle (genau 80/90 %, genau 10 min Hintergrund, Liste zu kurz für Abstand, Tageslimit überschritten, Regler 0).
- K6: `core.session` importiert nur `core.model`, `core.srs` und die reinen Repository-Interfaces aus `core.data` (ohne Android-Imports, wie `core.learner.AnswerRecorder`); keine Imports aus `lang.es`/`lang.sv`; Hilt-Modul `di/SessionModule.kt`; keine UI-Texte, keine Versionen, keine Berechtigungen. Alle Abhängigkeiten von `SessionStarter` sind in `di` gebunden.
- K8: Diff enthält nur `core.session`, `di/SessionModule.kt`, Tests und die Task-Datei.
- K9: Status Done, Assignee @claude, Plan, Notizen mit Abweichungen und Final Summary vorhanden, Task-Datei im Diff.
- K10: Offener Punkt (Hilt-Graph wird erst mit Injektion geprüft) nennt SG-26/SG-27; keine TODO/FIXME.
- K11: Keine Namen, Pfade, Secrets oder Fremddaten; Zeitzone `Europe/Berlin` in Tests ist eine Standard-Zeitzonen-ID, kein Personenbezug.

Blockierend:
- keine

Hinweise:
- K7 (Entscheidungsbedarf): Das Vorziehen nimmt zuerst fällige Einträge, die wegen Überlast nicht eingeplant waren (Anlass DUE), danach erst nicht fällige (`SessionPlanner.plan`, Feld `pullForward`; Test `backlog after a pause plans the riskiest reviews and no new words`). doc-8 S7 nennt nur nicht fällige Einträge, doc-8 S3 sagt, der Rest kommt in einer späteren Sitzung. Die Abweichung ist in den Notizen begründet, doc-8 wurde aber nicht angepasst. Der Entwickler entscheidet, ob doc-8 S3/S7 im Branch nachgezogen wird oder das Verhalten an den Wortlaut angeglichen wird.
- K7 (Information): doc-8 S4.2 lässt offen, ob eine Auswertung im Zielband 80-90 % als Anpassung gilt. Die Umsetzung zählt sie mit (`NewWordDosageController.adjust` setzt `lastAdjustmentAnswerId` auch ohne Änderung; in den Notizen begründet). Passt zur Begründung in S4.2; eine Klarstellung in doc-8 wäre sinnvoll.

REVIEW-ERGEBNIS: BESTANDEN

Entscheidung des Entwicklers zum Review-Hinweis K7 (05.12.2026): Das Verhalten beim Vorziehen bleibt. doc-8 wurde im Branch nachgezogen: In S3 und S7 kommen fällige Einträge, die wegen Überlast nicht eingeplant waren, bei übriger Zeit zuerst. S4.2 stellt klar, dass eine Auswertung im Zielband als Anpassung zählt. sessionRulesVersion bleibt 1, weil noch keine Sitzung mit den Regeln gespeichert wurde.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Sitzungsplanung nach doc-8 in core.session umgesetzt: Konfiguration (SessionRules), Trefferquote und Regler für neue Wörter, Planer für Zeitbudget, Überlast, Dosierung, Mischung und Vorziehen, Zustandsmaschine für Wiederholungen in derselben Sitzung und Abbruch, Messung der aktiven Zeit sowie der Use-Case SessionStarter, der Lernstand, Antwortprotokoll und Lexikon zusammenführt und die Sitzungsdaten (S8) speichert. Abgedeckt durch 45 JVM-Unit-Tests, darunter erste Sitzung, normaler Tag, Rückstau nach Pause, schwache und starke Trefferquote und abgebrochene Sitzung. Die Bildschirme dazu folgen mit SG-26 und SG-27.
<!-- SECTION:FINAL_SUMMARY:END -->
