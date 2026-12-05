---
id: SG-25
title: Sitzungsplaner nach Zeitbudget umsetzen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T18:38:05Z'
updated_date: '2026-12-05T16:10:09Z'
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
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Sitzungsplanung nach doc-8 in core.session umgesetzt: Konfiguration (SessionRules), Trefferquote und Regler für neue Wörter, Planer für Zeitbudget, Überlast, Dosierung, Mischung und Vorziehen, Zustandsmaschine für Wiederholungen in derselben Sitzung und Abbruch, Messung der aktiven Zeit sowie der Use-Case SessionStarter, der Lernstand, Antwortprotokoll und Lexikon zusammenführt und die Sitzungsdaten (S8) speichert. Abgedeckt durch 45 JVM-Unit-Tests, darunter erste Sitzung, normaler Tag, Rückstau nach Pause, schwache und starke Trefferquote und abgebrochene Sitzung. Die Bildschirme dazu folgen mit SG-26 und SG-27.
<!-- SECTION:FINAL_SUMMARY:END -->
