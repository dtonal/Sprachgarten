---
id: SG-154
title: Lexikon-Einträge nicht auf dem Main-Thread umwandeln
status: To Do
assignee: []
created_date: '2026-12-29T15:32:13Z'
labels:
  - daten
  - lexikon
dependencies: []
priority: high
type: bug
ordinal: 1000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Beim App-Start blockiert die Umwandlung der Lexikon-Zeilen in Modelle den Main-Thread. Im Emulator führte das bei SG-127 mehrfach zum ANR "isn't responding" (Input dispatching timed out, 5 s). Der Stack zeigte den Main-Thread in RoomLexiconRepository.entriesByRank -> LexiconMappers.toModel -> EntryKind.valueOf.

Ursache: Room führt die suspend-Abfrage dao.byRank auf einem Hintergrund-Thread aus, das anschließende .map { it.toModel() } läuft aber im Kontext des Aufrufers. Die Aufrufer (u. a. core.session ProgressOverview, SessionStarter, WordOverview, WordDetails, core.data.content StoryService, TextReaderService, GapSentenceGenerator, PhotoLessonService, core.data.personal WordSuggestionService) laufen im viewModelScope, also auf Dispatchers.Main. Je Aufruf werden so Tausende Einträge auf dem UI-Thread umgewandelt. Unter Last (parallele Agenten, Gradle, zwei Emulatoren) reicht das für einen ANR und bremst Geräteprüfungen aus.

Vorschlag: die Umwandlung in den Repositories der Lexikon-DB (und gleichartige Stellen in anderen Repositories) mit withContext auf einen Hintergrund-Dispatcher legen, der per DI injiziert und in Tests ersetzbar ist; prüfen, ob die Liste beim Start mehrfach geladen wird und sich ein Zwischenspeicher lohnt.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Kein Repository wandelt Zeilen der Lexikon-DB auf dem Main-Thread in Modelle um; der Dispatcher ist injiziert und in Tests ersetzbar
- [ ] #2 Gleichartige Umwandlungen großer Listen in den Repositories von personal.db, Lerner-DB und content.db sind geprüft und bei Bedarf ebenso verlagert
- [ ] #3 Ein Test belegt, dass entriesByRank die Umwandlung nicht im Dispatcher des Aufrufers ausführt
- [ ] #4 Im Emulator startet die App aus dem Snapshot golden ohne ANR; Start bis bedienbarer Startbildschirm vorher und nachher gemessen und in den Notizen festgehalten
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind nachgewiesen: Zustände einzelner Screens per Screenshot-Test (Referenzbilder angesehen); Abläufe über mehrere Screens, Audio, Kamera, Hintergrundarbeit und Anbindung an andere Apps im Emulator (Screenshot als Nachweis, nicht im Repo; Abgrenzung in CLAUDE.md)
- [ ] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [ ] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->
