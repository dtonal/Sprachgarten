---
id: SG-103
title: >-
  Lernstand eines Worts im Detail anzeigen, damit nachvollziehbar wird, warum es
  noch nicht sitzt
status: Done
assignee:
  - '@codex'
created_date: '2026-12-27T16:43:18Z'
updated_date: '2026-12-27T17:15:41Z'
labels: []
dependencies: []
documentation:
  - backlog/docs/konzept/doc-4 (R2, R3, R5, R12)
priority: medium
type: feature
ordinal: 97000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Rückmeldung des Entwicklers: Recht einfache Wörter bleiben gefühlt ewig „im Training“. Die App zeigt bisher nur den Status, nicht, woran es hängt. Damit ist für den Lernenden nicht nachvollziehbar, warum ein Wort noch nicht „sitzt“.

„Sitzt“ verlangt zwei Bedingungen zugleich (doc-4 R5): Das Wort steht auf seiner Endstufe der Übungsleiter (3 oder 4, R2), und seine FSRS-Stabilität beträgt mindestens `masteredMinStabilityDays` (21 Tage). Mögliche Bremsen sind die Zeitschwelle selbst, „fast richtig“ (FSRS Hard, R3), einzelne Fehler (Again senkt die Stabilität stark) und die strengere Stufe 4.

Die Daten liegen schon vor: der aktuelle Lernstand mit Stufe, Status und FSRS-Stand (Stabilität, Schwierigkeit, Fälligkeit, letzte Wiederholung) und das Antwortprotokoll (doc-4 R12) mit jeder Antwort samt Übungsstufe, Eingabe, Ergebnis, Kategorien bei „fast richtig“, FSRS-Bewertung, Stufe vorher und nachher und Stabilität danach. Gebraucht wird nur eine Ansicht dafür; Schema der Lerner-DB und Regeln (`rulesVersion`) bleiben unverändert.

Die Ansicht soll auch helfen zu entscheiden, ob die Schwellen in doc-4 später angepasst werden. Diese Anpassung ist nicht Teil dieses Tasks.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Unter „Meine Wörter“ öffnet ein Tippen auf ein Wort eine Detailansicht dieses Worts
- [x] #2 Die Detailansicht zeigt beide Bedingungen für „sitzt“ getrennt: aktuelle Stufe gegenüber Endstufe und aktuelle Stabilität gegenüber der Schwelle aus `LadderRules`, jeweils mit erfüllt oder nicht erfüllt
- [x] #3 Die Detailansicht zeigt den Status und den nächsten Wiederholungstermin des Worts
- [x] #4 Die Detailansicht zeigt den Verlauf aller Antworten zu dem Wort, neueste zuerst, je mit Datum, Übung, Eingabe, Ergebnis samt Grund bei „fast richtig“ und Stufenwechsel
- [x] #5 Ein Wort ohne Lernstand (nie beantwortet) zeigt einen verständlichen Hinweis statt leerer oder irreführender Werte
- [x] #6 Schwellen und Endstufe werden aus den bestehenden Regeln gelesen, nicht in der Ansicht doppelt festgelegt
- [x] #7 Schema der Lerner-DB und `rulesVersion` bleiben unverändert
- [x] #8 Die Aufbereitung der Daten für die Ansicht ist mit Unit-Tests abgedeckt
- [x] #9 Im Emulator geprüft, mit Screenshots unter `captures/sg-<nr>/` für ein Wort im Training, ein Wort, das sitzt, und ein Wort ohne Lernstand
- [x] #10 `CHANGELOG.md` unter „Noch nicht ausgeliefert“ ergänzt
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
1. Lernstand und Antwortverlauf je Wort aus den vorhandenen Daten laden. 2. Bedingungen mit Leiterregeln aufbereiten und testen. 3. Details in Meine Wörter integrieren und Changelog ergänzen. 4. Projektprüfungen, drei Emulatorfälle und Review durchführen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Die Übersicht umfasst auch vor der ersten Antwort gesperrte Wörter. Eigene Beispiele werden für die Endstufe wie im Training gegen Wortformen, Grammatik und bekannte Wörter geprüft. Die bestehende Abfrage forEntry blendet zurückgenommene KI-Bewertungen aus. Für den vollständigen Verlauf liefert history diese mit Kennzeichnung, ohne sie wieder zu werten. Antworten auf Grammatik-Einheiten gehören nach doc-11 G14.1 nicht zur Wortleiter. Keine Schema- oder Regeländerung. Testlexikon im flüchtigen Emulator mit eigenem Testprofil und synthetischen Lerndaten. 206 Lexikontests mit lokalem jsonschema sowie 7 Claude- und 5 Codex-Hook-Tests bestanden.

Gradle mit frischer JVM nach KSP-Initialisierungsfehler und getrenntem spotlessApply erfolgreich: assembleDebug, testDebugUnitTest (863 Tests), spotlessCheck, lint. git diff --check sauber. Pixel_8_API_35 unter captures/sg-103/ mit 01-training.png (el agua, Stufe 4 erreicht, 7,23 von 21 Tagen, fehlender Artikel), 02-sitzt.png (beide erfüllt) und 03-ohne-lernstand.png (gesperrt vor Erstkontakt). Datums- und Zahlenformat folgen der Geräteeinstellung.

### Review SG-103 (Projektmanager, 2026-12-27)

Geprüft: sg-103-details, Stand a615702

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok, einziger Commit ab 2bb2892 |
| K2 Akzeptanzkriterien erfüllt | ok, zehn Kriterien durch Dialog, Verlauf, Tests, Screenshots und Changelog belegt |
| K3 Definition of Done | ok, sechs Punkte und drei Nachweise unter captures/sg-103/ |
| K4 Build, Tests, Stil | ok, final.log belegt assembleDebug, testDebugUnitTest, spotlessCheck und lint mit BUILD SUCCESSFUL |
| K5 Tests für Fachlogik | ok, WordsViewModelTest und AnswerLogRepositoryTest |
| K6 Architekturregeln | ok, StateFlow, Use-Case, Repository und Ressourcen |
| K7 Konsistenz mit Konzept-Dokumenten | ok, doc-4 R2/R5/R12 und doc-12 I8.1 berücksichtigt |
| K8 Kein Scope Creep | ok, ausschließlich SG-103 |
| K9 Task-Dokumentation | ok, Done, @codex, Plan, Notizen und Abschluss vorhanden |
| K10 Folge-Tasks | ok, keine verschobenen Kriterien |
| K11 Datenschutz, Secrets, Sicherheit | ok, keine privaten Angaben oder Secrets im Diff und Commit |
| K12 PR-Beschreibung und Label | entfällt, noch kein PR. Keine Sperrlistendateien geändert |
| K13 Code-Qualität und Korrektheit (nur lokal) | blockiert |

Blockierend:
- K13: Während ein eigenes Wort mit Beispielsätzen lädt, kann der Nutzer die Liste über Zurück verlassen. Der Ladejob im Activity-ViewModel setzt anschließend weiterhin details. Beim nächsten Öffnen erscheint der alte Dialog ohne Auswahl und kann nach weiterem Training veraltete Werte zeigen. Beide Zurück-Wege setzen nur showWords zurück. refresh aktualisiert nur words. Die Auswahl muss beim Verlassen abgebrochen und gelöscht werden (MainActivity.kt:218–229, WordsViewModel.kt:90–117, WordDetails.kt:72–89).

Hinweise:
keine

REVIEW-ERGEBNIS: BLOCKIERT

Nacharbeit: Nach dem Rebase auf Version 1.4 steht der Eintrag weiterhin unter Noch nicht ausgeliefert. refresh verwirft die Auswahl und bricht laufende Detailabfragen beim erneuten Laden der Liste ab. WordsViewModelTest prüft das Zurücksetzen.

Nach der Korrektur im Emulator erneut geöffnet und Rückkehr zur Liste geprüft (04-nach-review.png, 05-rueckkehr.png).

### Review SG-103 (Projektmanager, 2026-12-27)

Geprüft: sg-103-details, Stand 1f4b643

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok, beide Commits ab e8c8574 gehören zu SG-103 |
| K2 Akzeptanzkriterien erfüllt | ok, alle zehn Kriterien durch Wortdialog, Verlaufsabfrage, Tests, Screenshots und Changelog belegt |
| K3 Definition of Done | ok, alle sechs Punkte erfüllt, drei Emulatorfälle unter captures/sg-103/ |
| K4 Build, Tests, Stil | ok, review.log Zeilen 63, 80, 106, 114 und 116 belegen spotlessCheck, assembleDebug, testDebugUnitTest und lint mit BUILD SUCCESSFUL |
| K5 Tests für Fachlogik | ok, WordsViewModelTest prüft wirksame Stufe, Stabilitätsschwelle, Sortierung, fehlenden Lernstand und Zurücksetzen. AnswerLogRepositoryTest prüft zurückgenommene Bewertungen |
| K6 Architekturregeln | ok, StateFlow, Use-Case, Repository und Ressourcen. Keine Schemaänderung |
| K7 Konsistenz mit Konzept-Dokumenten | ok, bestehende Leiterregeln und getrennte Behandlung zurückgenommener Bewertungen gemäß doc-4 und doc-12 I8.1 |
| K8 Kein Scope Creep | ok, der Rebase passt nur den Kontext des Changelog-Eintrags an |
| K9 Task-Dokumentation | ok, Done, @codex, Plan, Notizen, erstes Review, Nacharbeit und Abschluss vorhanden |
| K10 Folge-Tasks | ok, keine verschobenen Kriterien |
| K11 Datenschutz, Secrets, Sicherheit | ok, keine privaten Angaben oder Secrets im Diff und in den Commit-Nachrichten |
| K12 PR-Beschreibung und Label | entfällt, noch kein PR. Keine Sperrlistendateien oder Testlockerungen. Nach Ablage dieses Reviews ist low-risk zulässig |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok, der vorherige Blocker ist behoben. Beim erneuten Öffnen ruft MainActivity refresh auf. WordsViewModel.kt:89–97 und 108–118 verwerfen die Auswahl und brechen laufende Detailabfragen ab |

Blockierend:
keine

Hinweise:
keine

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Unter Meine Wörter öffnet ein Tipp den Lernstand mit Status, Fälligkeit, beiden Bedingungen aus den Leiterregeln und chronologisch absteigendem Antwortverlauf. Der Verlauf zeigt auch die Stabilität nach der Antwort und kennzeichnet zurückgenommene Bewertungen. Geprüft mit JVM-Tests, Lint, Spotless und drei Emulatorfällen.
<!-- SECTION:FINAL_SUMMARY:END -->
