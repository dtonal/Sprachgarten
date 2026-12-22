---
id: SG-89
title: Eigene Vokabeln im Bereich „Lesen“ berücksichtigen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-22T13:37:39Z'
updated_date: '2026-12-22T14:53:03Z'
labels:
  - ki
dependencies:
  - SG-80
priority: medium
ordinal: 78000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Nach SG-80 zählen für „Lesen“ nur Einträge des Lexikons. Trainierte eigene spanische Wörter (personal.db, SG-83/SG-85) sollen wie bei den Lückensätzen (SG-88) mitzählen. Lokal betrifft das die Freischaltung (doc-12 I3.6, bekannte Wörter) und das Antippen in der Geschichte (I3.3, StoryWords mit den Formen aus personal.db). Die Übermittlung an den Anbieter als bekanntes Wort oder Zielwort ist nach doc-3 E20 und doc-12 I5 für Geschichten bisher ausdrücklich ausgeschlossen (SG-88). Sie kommt nur nach Entscheidung des Entwicklers dazu, dann mit Anpassung von E20 und I5.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Trainierte eigene Wörter zählen für die Freischaltung von „Lesen“ (I3.6)
- [x] #2 Eigene Wörter und ihre Formen sind in Geschichten antippbar und zeigen ihre eigenen Angaben; Lexikon vor eigenen Wörtern vor Glossar ist festgelegt und getestet
- [x] #3 Ob eigene Wörter als bekannte Wörter oder Zielwörter in die Anfrage gehen, ist vom Entwickler entschieden; falls ja, sind doc-3 E20 und doc-12 I5 angepasst und die Prüfung (I7) kennt diese Wörter
- [x] #4 UI im Emulator mit dem Fake geprüft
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
1. Entscheidung des Entwicklers (22.12.2026): Eigene trainierte Wörter gehen als bekannte Wörter (nicht als Zielwörter) in die Geschichten-Anfrage; doc-3 E20, doc-12 I3.6 und I5 anpassen. 2. Freischaltung von Lesen (I3.6) zählt trainierte eigene Wörter mit. 3. StoryWords: eigene Wörter samt Formen antippbar mit eigenen Angaben, Vorrang Lexikon vor eigenen Wörtern vor Glossar, mit Unit-Tests. 4. StoryService: eigene Wörter im bekannten Wortschatz der Anfrage, Formabgleich (I7) kennt sie; Fake-Tests. 5. CHANGELOG, Projektprüfungen, Emulator mit Fake, Review.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Entscheidung des Entwicklers vom 22.12.2026 (AC #3): Eigene Wörter im Training oder mit Status „sitzt“ gehen für Geschichten nur als Lemma in den bekannten Wortschatz der Anfrage, nicht als Zielwörter. doc-3 E16 („Welche Daten an den Dienst gehen“) und E20 sowie doc-12 I3.3, I3.7 (Freischaltung, Antippen), I5 und I11.2 sind angepasst; CHANGELOG ergänzt.

Umsetzung:
- `StoryService` lädt die eigenen Wörter über `TrainingVocabulary` (nur Spanisch). Bekannte eigene Wörter zählen in `AiLearnerState` und damit für Freischaltung (I3.6), Satzzahl und Prüfung (I7.3, FormIndex mit ihren eigenen Formen). Zielwörter wählt `StoryTargetWords` weiter nur aus dem Lernstand der Lexikon-Einträge. Im Wortschatz folgen eigene Lemmata nach den rangierten Einträgen.
- `StoryWords` hat die neue Variante `WordInfo.Personal` mit Grundform, Hauptbedeutung und Zellen aus den eigenen Formen. Reihenfolge der Lesarten: bekannte vor unbekannten, darunter Lexikon vor eigenen Wörtern, dann Zielwörter, dann Rang; das Glossar kommt erst, wenn keine Lesart passt. Ein bekanntes eigenes Wort steht damit vor einem unbekannten Lexikon-Eintrag derselben Form (in doc-12 I3.7 festgehalten).
- Wortkarte zeigt bei eigenen Wörtern den Hinweis „Eigenes Wort“ (`reading_word_personal`). Das Antipp-Protokoll speichert die private Eintrags-ID (nur IDs in der Lerner-DB, keine Schemaänderung).
- Beispielsätze eigener Wörter werden für Geschichten nicht gebraucht und deshalb nicht nach doc-4 R2 geprüft (`trainingEntry` ohne Index).

Tests: `StoryWordsTest` (+4: eigenes Wort mit Form und Lemma, Lexikon vor bekanntem eigenem Wort, bekanntes eigenes Wort vor unbekanntem Lexikon-Eintrag, eigenes Wort vor Glossar), `StoryServiceTest` (+3 mit dem Fake: Freischaltung zählt eigene Wörter, Anfrage enthält bekannte eigene Wörter am Ende des Wortschatzes und nie als Ziel, ungeplante bleiben privat; Prüfung kennt die eigene Form *bonita*, Antippen zeigt `WordInfo.Personal`).

`./gradlew assembleDebug testDebugUnitTest spotlessCheck lint`: BUILD SUCCESSFUL (22.12.2026, letzter Code-Stand).

Emulator (Pixel_8_API_35, Debug-Build mit FakeAiClient, kein echter Key eingegeben), Screenshots unter captures/sg-89/:
- Lerner-DB, personal.db und content.db vorher gesichert, Lernstand per sqlite3 gesetzt: 148 Lexikon-Einträge, das eigene Wort *brillar* im Training, die vier Einheiten für die Freischaltung.
- 01 Start, 02 „Lesen“ gesperrt mit „du kennst 149“ (148 + eigenes Wort).
- 03 Nach Training des zweiten eigenen Worts *remar*: 150, „Lesen“ frei, Freischaltung gespeichert.
- 04 Danach Lexikon-Stand wieder auf 4 Einträge reduziert, neue Geschichte vom Fake mit *remar* und *brillar*, Prüfung bestanden (ai_request STORY/ON_DEMAND/SUCCESS, 1/1).
- 05 Wortkarte „brillar – leuchten – Eigenes Wort“; story_word_tap mit der privaten ID, kein Ziel-/Glossarwort.
- Danach Datenbanken aus der Sicherung wiederhergestellt (5 Einträge, 1 Einheit, keine Freischaltung).

DoD #6: Diff auf private Angaben und Secrets geprüft, keine gefunden.

### Review SG-89 (Projektmanager, 2026-12-22)

Geprüft: Branch sg-89-lesen-eigene-vokabeln, Stand 1af9b87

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
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Belege:
- K1: Branch `sg-89-lesen-eigene-vokabeln`, ein Commit `1af9b87 SG-89: Eigene Vokabeln im Bereich „Lesen“ berücksichtigen` auf Basis `b57c36e` (Start-Commit auf main).
- K2: AC #1 `StoryService.snapshot` nimmt den Lernstand bekannter eigener Wörter in `AiLearnerState` auf, `unlock` zählt `knownEntries.size`; Test `own words in training count for the unlocking`, Emulator 02/03. AC #2 `WordInfo.Personal` und Sortierung `compareBy({ it.id in personalEntries }, …)` in `StoryWords.kt`, vier neue Tests in `StoryWordsTest` (Form und Lemma, Lexikon vor eigenem Wort, bekanntes eigenes Wort vor unbekanntem Lexikon-Eintrag, eigenes Wort vor Glossar), Emulator 05. AC #3 Entscheidung des Entwicklers vom 22.12.2026 in Plan und Notizen; doc-3 E16 und E20 sowie doc-12 I3.3, I3.7, I5, I11.2 angepasst; `AiContentChecker` bekommt `snapshot.index(lexicon)` mit eigenen Formen, Test `the checks know the forms of own words…` (Form *bonita* ohne Ablehnung). Zielwörter nur aus `lexiconProgress`, Test prüft `targetWords == targetIds`. AC #4 Emulator-Nachweise 01–05 in den Notizen.
- K3: alle sechs DoD-Punkte abgehakt und belegt (Gradle-Lauf, Screenshots unter captures/sg-89/, DoD #6 vermerkt).
- K4: eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` am 22.12.2026: BUILD SUCCESSFUL. Keine Hook- oder Lexikon-Werkzeug-Dateien im Diff.
- K5: `StoryWords` (core.learner) mit vier neuen JVM-Tests; Service-Verhalten mit drei Fake-Tests in `StoryServiceTest`.
- K6: `core` importiert kein `lang.es`/`lang.sv` im Hauptcode (`SpanishLanguageModule` nur in Tests, wie bisher); neuer UI-Text `reading_word_personal` in `strings.xml`; keine Schemaänderung der Lerner-DB (Antipp-Protokoll speichert nur die ID); KI weiter nur über `core.ai`.
- K7: Die bisherigen Ausschlüsse in doc-3 E20 und doc-12 I5 sind im selben Branch angepasst und mit der Entscheidung des Entwicklers begründet.
- K8: Diff beschränkt sich auf StoryService, StoryWords, Wortkarte, Antipp-Protokoll, Tests, Doku und CHANGELOG.
- K9: Status Done, Assignee @claude, Plan, Notizen mit Entscheidungen (z. B. keine R2-Prüfung eigener Beispielsätze für Geschichten), Final Summary vorhanden; Task-Datei Teil des Diffs; `git status` sauber.
- K10: keine verschobenen Teile, keine TODO/FIXME im Diff.
- K11: keine Namen, Pfade mit Benutzernamen, Secrets oder Fremddaten im Diff; Testdaten nur generische spanische Wörter.
- K12: noch kein PR.

Blockierend:
- keine

Hinweise:
- K13: Eigene Lemmata stehen in `knownByRank` hinter allen rangierten Einträgen (`StoryService.kt` Z. 148), und `GapSentenceCandidates.vocabulary` kappt auf `aiMaxVocabularyWords = 400`. Kennt der Lernende mehr als 400 Lexikon-Einträge, gehen keine eigenen Wörter mehr in die Anfrage, zählen aber weiter für Freischaltung und Prüfung. Das entspricht der in doc-12 I5 festgehaltenen Reihenfolge (wie SG-88) und ist kein Fehler, nur zur Kenntnis.
- K13: Hat der Lernende ein eigenes Wort und einen Lexikon-Eintrag mit gleichem Lemma beide im Training (z. B. Lexikon-Eintrag vor Anlage des eigenen Worts trainiert), zählt `ReadingUnlock` sie über `knownEntries.size` doppelt (`StoryService.kt` Z. 304). Im Wortschatz der Anfrage entfernt `distinct()` das Duplikat. Geringe Auswirkung auf die Schwelle, gleiche Zählweise wie `ProgressOverview`; nur zur Kenntnis.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Trainierte eigene spanische Wörter zählen in „Lesen“ für die Freischaltung, die Prüfung der Geschichten und beim Antippen (Wortkarte mit eigenen Angaben und Hinweis „Eigenes Wort“; Vorrang Lexikon vor eigenen Wörtern vor Glossar, unter bekannten Lesarten). Nach Entscheidung des Entwicklers gehen sie als Lemma in den bekannten Wortschatz der Geschichten-Anfrage, nie als Zielwörter; doc-3 E16/E20, doc-12 I3.3/I3.7/I5/I11.2 und CHANGELOG angepasst. Unit-Tests und Emulator mit dem Fake.
<!-- SECTION:FINAL_SUMMARY:END -->
