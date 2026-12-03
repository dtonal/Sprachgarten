---
id: SG-18
title: Regeln für Sitzungsplanung und adaptive Dosierung festlegen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T18:36:07Z'
updated_date: '2026-12-03T17:47:50Z'
labels:
  - konzept
  - lernlogik
milestone: m-1
dependencies:
  - SG-11
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - backlog/docs/konzept/doc-1 - Sprachgarten-–-Konzeptentwurf.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
priority: high
type: spike
ordinal: 15500
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Im MVP wählt der Lernende nur eine Dauer (z. B. 10 oder 20 Minuten), und die App stellt die Sitzung aus fälligen Wiederholungen und neuen Wörtern zusammen (doc-2 #10). Wie viele neue Wörter dazukommen, richtet sich nach der Trefferquote der letzten Sitzungen (doc-2 #9). Wie das genau geschieht, ist bisher nirgends festgelegt. SG-11 regelt nur, was mit einem einzelnen Eintrag nach einer Antwort passiert (Leiterstufe, FSRS-Bewertung, Status), nicht die Zusammenstellung einer ganzen Sitzung.

Die Regeln sollen wie die aus SG-11 nach den ersten Wochen echter Nutzung nachjustiert werden können. Grundprinzip aus doc-1: Der Lernende pflegt nichts selbst, die App entscheidet, was dran ist.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Festgelegt ist, wie aus dem Zeitbudget die Länge der Sitzung wird (z. B. geschätzte Dauer pro Übung oder Ende nach Ablauf der Zeit)
- [x] #2 Festgelegt ist, in welcher Reihenfolge und Mischung fällige Wiederholungen und neue Wörter kommen
- [x] #3 Festgelegt ist das Verhalten bei mehr fälligen Wiederholungen, als ins Budget passen (z. B. nach mehreren Tagen Pause)
- [x] #4 Die Dosierungsregel für neue Wörter ist festgelegt: Eingangsgröße (Trefferquote welcher Sitzungen), Ober- und Untergrenze, Startwert für die erste Sitzung
- [x] #5 Festgelegt ist, ob und wann ein falsch beantworteter Eintrag in derselben Sitzung noch einmal kommt
- [x] #6 Festgelegt ist, was bei einer abgebrochenen Sitzung mit dem bisherigen Fortschritt passiert
- [x] #7 Alle Schwellwerte sind als Konfiguration benannt, damit sie ohne Codeänderung der Logik angepasst werden können
- [x] #8 Regeln sind als Backlog-Dokument gespeichert und mit dieser Task verknüpft
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Entscheidungen des Entwicklers zu Zeitbudget, Mischung, Überlast, Dosierung, Wiederholung in der Sitzung, Abbruch und Restbudget festhalten (Fragedialog am 03.12.2026)
2. Regeldokument doc-8 im Stil von doc-4 schreiben: Regeln mit Begründung, Konfigurationstabelle, Bezug zum Antwortprotokoll
3. doc-8 mit SG-18 und SG-25 verknüpfen, Querverweise in doc-4 (R3) ergänzen
4. Hinweis zu Wiederholungen am selben Tag für SG-22 festhalten
5. Review mit projektmanager, PR (low-risk, nur Backlog-Dokumente)
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-03: Entscheidungen mit dem Entwickler per Fragedialog geklärt: Hybrid aus Vorab-Planung mit Schätzwerten und Ende nach echter Uhr; Budgets 5/10/20 Minuten; neue Wörter eingestreut in die ersten zwei Drittel; keine neuen Wörter, wenn fällige Wiederholungen ≥ 80 % des Budgets füllen; Trefferquote über die letzten 100 auswertbaren Antworten, fast richtig zählt als Treffer; Stufenregler Start 5 pro 10 Minuten, Grenzen 0–10, ±1 bei ≥ 90 % bzw. < 80 %; Tageslimit 20, „kenne ich schon“ zählt nicht mit (max. 15 pro Sitzung); falsch nach 3–5 Übungen erneut, höchstens 2-mal; neue Wörter bis zu 3 Kontakte; anderes passendes Wort einmal erneut; Abbruch: sofort gespeichert, keine Fortsetzung; Restbudget: nicht fällige Einträge mit niedrigster Abrufwahrscheinlichkeit vorziehen. Der Entwickler erwartet unregelmäßige Nutzung, die Überlast-Regel wird also oft greifen.

Von Claude ergänzt (ohne eigene Rückfrage, im Dokument begründet): Lerntag beginnt um 04:00 Uhr; Reserve von 15 % des Budgets für Wiederholungen in der Sitzung; Regler passt erst ab 20 auswertbaren Antworten und dann höchstens alle 20 neuen Antworten an; Hintergrund-Zeitüberschreitung 10 Minuten; Sitzungsdaten für das Nachjustieren (S8).

DoD #1–#4 entfallen: Konzept-Task (spike) ohne Code- und UI-Änderung, nur Backlog-Dokumente.

Folgen für andere Tasks: SG-22 (FSRS mit Wiederholungen am selben Tag, keine eigenen Lernschritte) und SG-21 (Sitzungstabelle, Reglerwert, Sitzungs-ID und Anlass pro Antwort) haben je eine Notiz bekommen; SG-25 verweist auf doc-8. Querverweise in doc-1 (12) und doc-4 (Einleitung, R3) zeigen auf doc-8.

### Review SG-18 (Projektmanager, 2026-12-03)

Geprüft: Branch sg-18-sitzungsplanung, Stand 80a144a

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | entfällt |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |

Blockierend:
- keine

Hinweise:
- K7 (Entscheidungsbedarf): doc-8 legt mehrere Regeln fest, die laut Implementation Notes von Claude ohne Rückfrage ergänzt wurden (Lerntag ab 04:00 Uhr, Reserve 15 %, Reglerrhythmus 20/20 Antworten, Hintergrund-Zeitüberschreitung 10 Minuten, Sitzungsdaten S8). Im Dokument selbst sind sie nicht von den Entscheidungen des Entwicklers unterschieden. Zusätzlich tragen die Begründungen von S1 und S7 den Vermerk „Entscheidung des Entwicklers“, obwohl die Schätzwerte 8/15 Sekunden (S1) und der Ausschluss der am selben Lerntag beantworteten Einträge (S7) in der Liste der Dialog-Entscheidungen nicht vorkommen. doc-8 ist verbindliche Vorgabe für SG-25 (AC #1); der Entwickler sollte diese Werte vor dem Merge bestätigen oder anpassen (doc-8 S1, S4.2, S6, S7, S8; Task SG-18, Implementation Notes Absatz 2).

Belege zu den übrigen Kriterien:
- K1: Branch sg-18-sitzungsplanung, Commit 80a144a „SG-18: Regeln für Sitzungsplanung und adaptive Dosierung festlegen“.
- K2: AC #1 bis #8 sind durch doc-8 S1 (Zeitbudget), S2 (Reihenfolge, Mischung), S3 (Überlast), S4 (Eingangsgröße letzte 100 auswertbare Antworten, Grenzen 0 bis 10, Startwert 5, Tageslimit 20), S5 (Wiederholung nach falsch), S6 (Abbruch), S9 (Konfigurationstabelle mit sessionRulesVersion) und die documentation-Verknüpfung im Task erfüllt. Die Eingangsgröße weicht vom Wortlaut „Trefferquote der letzten Sitzungen“ (doc-2 #9) bewusst ab; S4.1 begründet das, die Notizen nennen es als Entscheidung des Entwicklers.
- K3: DoD #5 und #6 abgehakt, #1 bis #4 in den Notizen als entfallend begründet (Spike ohne Code und UI).
- K4/K5: Diff enthält nur Dateien unter backlog/ (git diff --stat: 7 Dateien, doc-1, doc-4, doc-8, SG-18, SG-21, SG-22, SG-25), keinen Code.
- K6: Dokumente auf Deutsch, Konfigurationsnamen englisch; S9 verortet die Konfiguration in core.session getrennt von doc-4 R11 in core.learner, passend zu doc-3.
- K7 (übrige Prüfung): Kein Widerspruch zu doc-2, doc-3 E10 bis E12 oder doc-4 gefunden. doc-4 R3 wurde im selben Branch angepasst (S5.3, S5.5), die Abweichung von der Reihenfolge in doc-1 9 ist in S2.2 begründet, die FSRS-Anforderung (Wiederholungen am selben Tag) ist als Notiz an SG-22 übergeben.
- K8: Änderungen an SG-21, SG-22 und SG-25 sowie doc-1 sind direkte Folgen des Tasks und in den Notizen genannt.
- K9: Task-Datei im Diff, Status Done, Assignee @claude, Plan, Notizen und Final Summary vorhanden.
- K10: Folgen für SG-21, SG-22, SG-25 als Notizen bzw. Verknüpfung an bestehenden Tasks, keine neuen Tasks im Branch angelegt. Nicht-MVP-Punkte in S10 bewusst vertagt.
- K11: Keine Namen, Pfade, Adressen oder Secrets im Diff; Commit-Autor nutzt GitHub-noreply-Adresse.
- K12: Noch kein PR (gh pr list --head sg-18-sitzungsplanung ohne Ergebnis). Zur geplanten low-risk-Einstufung: Alle geänderten Pfade liegen unter backlog/ und nicht in backlog/config.yml oder doc-5, sind also zulässig. Der K7-Hinweis oben hat aber Entscheidungsbedarf und würde bei Label low-risk nach K12 blockieren. Label erst setzen, wenn der Entwickler die Werte bestätigt hat und ein erneutes Review ohne diesen Hinweis vorliegt.

REVIEW-ERGEBNIS: BESTANDEN

2026-12-03 (nach Review): Der Entwickler hat alle von Claude ergänzten Werte bestätigt (Lerntag ab 04:00 Uhr, Reserve 15 %, Reglerrhythmus 20/20 Antworten, Hintergrund-Zeitüberschreitung 10 Minuten, Ausschluss am selben Lerntag beantworteter Einträge in S7, Sitzungsdaten S8). Die Schätzwerte 8/15 Sekunden (S1) waren Teil der im Dialog gewählten Option. Damit sind alle Vermerke „Entscheidung des Entwicklers“ in doc-8 gedeckt. Zusätzlich: doc-8 S2.1 schließt im Lexikon veraltete Einträge als neue Wörter aus (passend zu SG-25 AC #2), SG-25 AC #3 nennt jetzt die Eingangsgröße aus doc-8 S4.

### Review SG-18 (Projektmanager, 2026-12-03)

Geprüft: Branch sg-18-sitzungsplanung, Stand b151a18

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | entfällt |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |

Blockierend:
- keine

Hinweise:
- keine

Belege:
- K1: Branch sg-18-sitzungsplanung, Commits 80a144a und b151a18, beide im Format „SG-18: …“.
- K2: AC #1 bis #8 erfüllt durch doc-8 S1 bis S9 und die documentation-Verknüpfung (siehe Review zu 80a144a). Die Eingangsgröße „letzte 100 auswertbare Antworten“ ist Entscheidung des Entwicklers und in S4.1 begründet; SG-25 AC #3 nennt sie jetzt ebenfalls.
- K3: DoD #5 und #6 abgehakt, #1 bis #4 in den Notizen als entfallend begründet.
- K4/K5: Diff (git diff 56e5b5b..HEAD) enthält nur Dateien unter backlog/, keinen Code.
- K6: Dokumente auf Deutsch, Konfigurationsnamen englisch, Konfiguration in core.session (S9).
- K7: Der Hinweis aus dem Review zu 80a144a ist erledigt. Die Notiz vom 2026-12-03 (nach Review) hält fest, dass der Entwickler alle von Claude ergänzten Werte bestätigt hat und die Schätzwerte 8/15 Sekunden Teil der im Dialog gewählten Option waren; damit sind die Vermerke „Entscheidung des Entwicklers“ in doc-8 gedeckt. Die Ergänzung in S2.1 (veraltete Einträge nie als neue Wörter) entspricht SG-25 AC #2 und doc-4 R9 („nicht veraltet“) und widerspricht keinem Konzept-Dokument. Kein Widerspruch zu doc-2, doc-3 E10 bis E12 oder doc-4; doc-4 R3 ist im Branch angepasst.
- K8: Änderungen an doc-1, doc-4, SG-21, SG-22, SG-25 sind direkte Folgen des Tasks und in den Notizen genannt.
- K9: Task-Datei im Diff, Status Done, Assignee @claude, Plan, Notizen mit Entscheidungen und Final Summary vorhanden.
- K10: Folgen an SG-21, SG-22, SG-25 übergeben, keine neuen Tasks im Branch angelegt.
- K11: Keine Namen, Pfade, Adressen oder Secrets im Diff und in den Commit-Nachrichten; Autor mit GitHub-noreply-Adresse.
- K12: Noch kein PR. Zur Einstufung low-risk: Alle geänderten Dateien liegen unter backlog/ (nicht config.yml, nicht doc-5), kein Code, keine Tests gelöscht, und das Review enthält keinen Hinweis mit Entscheidungsbedarf. Ein PR mit Label low-risk wäre nach K12 zulässig.

REVIEW-ERGEBNIS: BESTANDEN

2026-12-03 (nach Claude-Review auf PR #24): doc-2 #9 an doc-8 S4.1 angeglichen (Trefferquote über die letzten auswertbaren Antworten statt über die letzten Sitzungen), damit doc-2 als Vorgabe für SG-25 eindeutig ist.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Regeln für Sitzungsplanung und Dosierung in doc-8 festgelegt:
- Zeitbudget 5/10/20 Minuten: Vorab-Planung mit Schätzwerten je Stufe, Ende nach echter aktiver Zeit (S1)
- Fällige Wiederholungen nach größtem Vergessensrisiko, neue Wörter nach Häufigkeit eingestreut in die ersten zwei Drittel (S2)
- Überlast: nur so viele Wiederholungen wie ins Budget passen, keine neuen Wörter ab 80 % Wiederholungsanteil (S3)
- Dosierung: Trefferquote der letzten 100 auswertbaren Antworten, Stufenregler 5 pro 10 Minuten (0–10), Tageslimit 20, „kenne ich schon“ zählt nicht mit (S4)
- Wiederholung in derselben Sitzung: falsch bis zu 2-mal, neue Wörter bis zu 3 Kontakte, anderes passendes Wort einmal; keine zusätzlichen FSRS-Lernschritte (S5)
- Abbruch: jede Antwort sofort gespeichert, keine Fortsetzung (S6); Restbudget: nicht fällige Einträge vorziehen (S7)
- Sitzungsdaten zum Nachjustieren (S8), Konfiguration mit sessionRulesVersion (S9), bewusst nicht im MVP (S10)
- Folgen an SG-21, SG-22 und SG-25 übergeben, Querverweise in doc-1 und doc-4
<!-- SECTION:FINAL_SUMMARY:END -->
