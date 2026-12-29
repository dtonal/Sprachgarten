---
id: SG-154
title: Lexikon-Einträge nicht auf dem Main-Thread umwandeln
status: Done
assignee:
  - '@claude'
created_date: '2026-12-29T15:32:13Z'
updated_date: '2026-12-29T17:31:24Z'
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
- [x] #1 Kein Repository wandelt Zeilen der Lexikon-DB auf dem Main-Thread in Modelle um; der Dispatcher ist injiziert und in Tests ersetzbar
- [x] #2 Gleichartige Umwandlungen großer Listen in den Repositories von personal.db, Lerner-DB und content.db sind geprüft und bei Bedarf ebenso verlagert
- [x] #3 Ein Test belegt, dass entriesByRank die Umwandlung nicht im Dispatcher des Aufrufers ausführt
- [x] #4 Im Emulator startet die App aus dem Snapshot golden ohne ANR; Start bis bedienbarer Startbildschirm vorher und nachher gemessen und in den Notizen festgehalten
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [x] #4 UI-Änderungen sind nachgewiesen: Zustände einzelner Screens per Screenshot-Test (Referenzbilder angesehen); Abläufe über mehrere Screens, Audio, Kamera, Hintergrundarbeit und Anbindung an andere Apps im Emulator (Screenshot als Nachweis, nicht im Repo; Abgrenzung in CLAUDE.md)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Qualifier `@DataDispatcher` in `core.data` (Hintergrund-Dispatcher für Umwandlungen), bereitgestellt in neuem `di/DispatcherModule` mit `Dispatchers.Default`.
2. `RoomLexiconRepository`: alle Abfragen samt Umwandlung mit `withContext(dispatcher)`; Dispatcher per Konstruktor injiziert, Tests übergeben ihn.
3. Gleichartige Stellen geprüft: `VocabularyIndex.bundled` (ganze Lexikon-DB), Lerner-DB `allProgress`/`due`/`progress(ids)` und `AnswerLog.since`/`latest`, `personal.db` `personalWords`. Archive in `content.db` liefern nur die letzten Einträge und bleiben unverändert (Begründung in den Notizen).
4. Test: `entriesByRank` läuft über den injizierten Dispatcher (aufzeichnender Dispatcher, Aufrufer auf eigenem Thread).
5. Mehrfaches Laden beim Start prüfen (Aufrufe zählen), Zwischenspeicher nur bei klarem Nutzen, sonst Folge-Task.
6. Emulator: Kaltstart aus Snapshot `golden` vor (main) und nach der Änderung messen, ANR prüfen, Werte in die Notizen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- Qualifier `@DataDispatcher` (`core.data`), bereitgestellt in `di/DispatcherModule` mit `Dispatchers.Default`. Tests übergeben `Dispatchers.Unconfined` oder einen eigenen Dispatcher.
- `RoomLexiconRepository`: alle Methoden laufen samt Umwandlung in `withContext(dispatcher)`; die Abfragen selbst bleiben auf Rooms Executor.
- Geprüfte gleichartige Stellen (AK #2):
  - Lexikon-DB außerhalb des Repositories: `VocabularyIndex.bundled` (ganzes spanisches Lexikon samt Formen) und `statuses` verlagert. `SearchViewModel` hatte dafür schon `Dispatchers.Default`.
  - Lerner-DB: `RoomLearningProgressRepository.allProgress`, `due`, `progress(ids)` verlagert (wächst mit jedem gelernten Wort, wird beim Start und bei jeder Sitzungsplanung gelesen). Einheiten-Fortschritt (wenige Themen), Antwortprotokoll (`since(dayStart)`, `latest(limit)` begrenzt), Sitzungen und Protokolle zu Lesen/Foto/KI bleiben unverändert: kleine oder begrenzte Listen.
  - personal.db: `VocabularyRepository.personalWords` verlagert (JSON-Umwandlung je Wort, nach Anki-Übernahme Hunderte möglich); `save` nutzt statt fest `Dispatchers.Default` jetzt den injizierten Dispatcher. Lexikon-Wünsche bleiben (wenige Einträge, `summaries` läuft schon im Lexikon-Repository im Hintergrund).
  - content.db: Archive liefern nur die letzten Einträge einer Sprache, Satzpool ist je Ziel begrenzt; keine Änderung.
- Test `entries by rank are mapped on the injected dispatcher, not the caller's` (`LexiconRepositoryTest`): Aufrufer auf eigenem Thread, zählender Dispatcher im Repository; Room setzt nach der Abfrage im Kontext des Aufrufs fort, also muss der injizierte Dispatcher mindestens zweimal laufen. Gegenprobe ohne `withContext` in `entriesByRank`: Test rot (1 von 14), danach wiederhergestellt.
- Zwischenspeicher: Beim Start lädt nur `ProgressOverview` das ganze Lexikon (für die IDs), dazu die Lückensatz-Erzeugung im Hintergrund, falls ein Key hinterlegt ist. Ein bis zwei Ladevorgänge im Hintergrund rechtfertigen keinen Speicher für alle Einträge samt Beispielen; kein Zwischenspeicher.

Messung im Emulator (Pool, Snapshot golden, Debug-Build mit vollem Lexikon, je 5 Starts: erster Start nach Installation, dann 4 Kaltstarts nach force-stop; „bedienbar“ = uiautomator-Abfrage sieht „Vokabeln suchen“ und „Wörter im Training“, Auflösung rund 1 s). Vorher und nachher je zwei Runden abwechselnd in einer Sitzung:
- Vorher: TotalTime (erster Frame) 10,7 bis 13,9 s, Median 12,7 s, gemessen in 6 von 10 Starts (sonst Zeitüberschreitung von `am start -W` nach 10 s); bedienbar nach 16,2 bis 22,8 s, Median 18,5 s.
- Nachher: TotalTime 6,7 bis 9,2 s, Median 8,3 s, gemessen in 7 von 10 Starts; bedienbar nach 12,2 bis 17,4 s, Median 15,2 s.
- In allen 20 Starts kein ANR (logcat). Die ANRs aus SG-127 traten unter zusätzlicher Last auf, die hier nicht nachgestellt ist.
- Stack-Proben des Main-Threads nach der Änderung (jede Sekunde, zwei Starts, `debuggerd -j`): nur Compose-Aufbau, Messen und Zeichnen, keine Umwandlung von Lexikon-Zeilen mehr. Die übrigen Sekunden bis zum ersten Frame sind Compose im Debug-Build auf dem Software-gerenderten Emulator, nicht Teil dieses Tasks.

Prüfläufe: `assembleDebug`, `assembleDebugAndroidTest`, `testDebugUnitTest`, `spotlessCheck`, `lint` ohne Fehler.

- Frühere Runde: Review 2026-12-29 (Projektmanager), Stand 96ebd5e: BESTANDEN – keine Blocker – 1 Hinweise – Folgestand 5ecc4a4

Nach Review-Hinweis K13: VocabularyIndex.personal() wandelt die eigenen Wörter ebenfalls auf dem injizierten Dispatcher um. assembleDebug, testDebugUnitTest, spotlessCheck, lint ohne Fehler.

### Review SG-154 (Projektmanager, 2026-12-29)

Geprüft: sg-154-lexikon-hintergrund, Stand 5ecc4a4, Folgerunde seit 96ebd5e
Prüfläufe: assembleDebug, testDebugUnitTest, spotlessCheck, lint ohne Fehler (gemeldet zu 5ecc4a4, Worktree sauber)

ok: K4, K8, K11, K13
übernommen: K1, K2, K3, K5, K6, K7, K9, K10 (aus Stand 96ebd5e)
entfällt: K12 (noch kein PR)

Blockierend:
- keine

Hinweise:
- K13: Der erste Teil des Hinweises aus 96ebd5e ist umgesetzt, `personal()` wandelt jetzt in `withContext(dispatcher)` um (VocabularyIndex.kt:51-65), einheitlich zu `bundled()`. Offen bleibt der zweite Teil: Der Test belegt den Dispatcher weiter nur indirekt über die Zahl der Dispatches (>= 2, LexiconRepositoryTest). Bleibt als Hinweis stehen und blockiert nicht.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Repositories wandeln Zeilen der Lexikon-DB, den Lernstand der Lerner-DB und die eigenen Wörter aus personal.db jetzt auf einem injizierten Hintergrund-Dispatcher (@DataDispatcher, Dispatchers.Default) in Modelle um statt im Kontext des Aufrufers (Main-Thread der ViewModels). Ein Test belegt das für entriesByRank. Im Emulator kam der erste Frame danach rund 4 s früher, kein ANR in 20 Starts; Messwerte in den Notizen. Kein Zwischenspeicher, da beim Start nur ein bis zwei Ladevorgänge im Hintergrund anfallen.
<!-- SECTION:FINAL_SUMMARY:END -->
