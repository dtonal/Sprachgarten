---
id: SG-89
title: Eigene Vokabeln im Bereich „Lesen“ berücksichtigen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-22T13:37:39Z'
updated_date: '2026-12-22T14:51:22Z'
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
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Trainierte eigene spanische Wörter zählen in „Lesen“ für die Freischaltung, die Prüfung der Geschichten und beim Antippen (Wortkarte mit eigenen Angaben und Hinweis „Eigenes Wort“; Vorrang Lexikon vor eigenen Wörtern vor Glossar, unter bekannten Lesarten). Nach Entscheidung des Entwicklers gehen sie als Lemma in den bekannten Wortschatz der Geschichten-Anfrage, nie als Zielwörter; doc-3 E16/E20, doc-12 I3.3/I3.7/I5/I11.2 und CHANGELOG angepasst. Unit-Tests und Emulator mit dem Fake.
<!-- SECTION:FINAL_SUMMARY:END -->
