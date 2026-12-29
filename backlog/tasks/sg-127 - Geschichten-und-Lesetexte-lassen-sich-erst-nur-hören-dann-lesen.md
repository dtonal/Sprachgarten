---
id: SG-127
title: Geschichten und Lesetexte lassen sich erst nur hören, dann lesen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-29T10:21:21Z'
updated_date: '2026-12-29T16:02:01Z'
labels:
  - audio
  - ui
milestone: m-4
dependencies: []
documentation:
  - backlog/docs/konzept/doc-17 - Sprachgarten-–-Didaktischer-Ausbau.md
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
  - >-
    backlog/docs/konzept/doc-15 -
    Sprachgarten-–-Regeln-für-das-Lesen-von-Texten-aus-Fotos.md
priority: high
type: feature
ordinal: 130000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-17 D5.1. Gesprochene Sätze zu verstehen übt die App bisher nicht: Gehört wird nur auf Stufe 2, und dort ein einzelnes Wort (doc-17 D1.2 Punkt 1). Das Ziel „Gespräche führen“ (doc-2 Abschnitt 2) braucht aber Hörverstehen von zusammenhängendem Text.

Geschichten in „Lesen“ (doc-12 I3) und Lesetexte in „Text lesen“ (doc-15) haben das Vorlesen schon. Die klassische Abfolge „erst hören, dann lesen“ nutzt sie fürs Hörverstehen: Wer zuerst ohne Schriftbild zuhört, muss Wörter im Redefluss erkennen. Danach liest er den Text und sieht, was er verstanden hat.

Wie „Lesen“ ändert das keinen Lernstand (doc-12 I1). Neue Lesedaten können das Schema der Lerner-DB ändern. Der PR steht dann auf der Sperrliste (doc-5 K12), bekommt kein Label `low-risk`, und der Entwickler merged selbst.

**Abschnitte:** doc-17 D1.2, D5.1; doc-12 I1, I3.1–I3.5, I11.2; doc-15 T4; doc-4 R2; doc-2 Abschnitt 2
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Eine Geschichte in „Lesen“ lässt sich mit „Erst hören“ öffnen: Der Text ist verdeckt, die App liest Satz für Satz vor, und der Lernende kann zum vorigen und nächsten Satz springen und den Satz wiederholen
- [x] #2 Das Vorlesen lässt sich auf ein langsameres Tempo umschalten
- [x] #3 Der Text lässt sich jederzeit aufdecken; danach gilt die normale Leseansicht mit Antippen und Übersetzung (doc-12 I3.3)
- [x] #4 Die Verständnisfragen lassen sich vor dem Aufdecken beantworten
- [x] #5 Lesetexte in „Text lesen“ (doc-15) bieten denselben Modus
- [x] #6 Ohne verfügbare Stimme wird „Erst hören“ nicht angeboten, mit kurzem Grund; „Ohne Ton“ (doc-4 R2) verhindert nur automatisches Abspielen
- [x] #7 Die Lesedaten halten fest, ob erst gehört wurde und nach wie vielen Sätzen aufgedeckt wurde (doc-12 I11.2); ändert das die Lerner-DB, dann mit echter Migration, per Test geprüft
- [x] #8 doc-12 I3 und doc-15 T4 beschreiben den Modus
- [ ] #9 Im Emulator für eine Geschichte und einen Lesetext geprüft und per Screenshot belegt
- [x] #10 CHANGELOG.md unter „Noch nicht ausgeliefert“ ergänzt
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
1. `core.audio`: `SpeechOutput.speak` bekommt ein Tempo (`SpeechRate.NORMAL`/`SLOW`, Standard normal); `SystemSpeechOutput` setzt `setSpeechRate` vor jedem Sprechen. `FakeSpeechOutput` merkt sich das Tempo.
2. `core.learner`: reine Logik `ListeningProgress` (aktueller Satz, gehörte Sätze, vor/zurück, langsam) mit JVM-Unit-Tests.
3. Lerner-DB Version 13: `story_reading` und `text_reading` bekommen `listened_first` (NOT NULL DEFAULT 0) und `revealed_after_sentences` (NULL = nicht aufgedeckt). `Migration12To13` nur mit `ALTER TABLE … ADD COLUMN`, Schema 13 exportieren, Migrationstest mit Daten aus Version 12. Repositories und Modelle `StoryReading`/`TextReading` ergänzen.
4. `ReadingViewModel` und `TextReaderViewModel`: Modus „Erst hören“ (`startListening`, `next`, `previous`, `repeat`, `toggleSlow`, `reveal`); spielt beim Start den ersten Satz automatisch, außer bei „Ohne Ton“ (`SoundSetting`). Stimmenprüfung schon in der Übersicht/Liste; ohne Stimme kein „Erst hören“, kurzer Grund. Aufdecken schreibt „nach wie vielen Sätzen“ (Zahl verschiedener gehörter Sätze) in die Lesedaten.
5. UI: In der Geschichtenliste von „Lesen“ und der Liste von „Text lesen“ je Eintrag „Erst hören“; in der offenen Ansicht oben ebenfalls „Erst hören“ (für frisch erzeugte Inhalte). Höransicht: „Satz n von m“, Zurück/Nochmal/Weiter, „Langsamer“, „Text aufdecken“; bei Geschichten darunter die Verständnisfragen. Texte über `strings.xml`.
6. Tests: ViewModel-Tests für beide Ansichten (Autoplay, Ohne Ton, Tempo, Aufdecken, Lesedaten), Repository-Tests, Screenshot-Test der Höransicht hell/dunkel.
7. Doku: doc-12 I3 (neuer Abschnitt I3.8 + I11.2), doc-15 T4 (T4.4) und T9.2, Index nachtragen; CHANGELOG.
8. Emulator: Geschichte und Lesetext im Hörmodus, Screenshots.
PR berührt Schema/Migration → Sperrliste, kein `low-risk`, Merge durch den Entwickler.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- `core.audio`: `SpeechOutput.speak` hat jetzt ein Tempo (`SpeechRate.NORMAL`/`SLOW` = 0,7); `SystemSpeechOutput` setzt `setSpeechRate` vor jedem Text, auch zurück auf normal.
- `core.learner.ListeningProgress`: aktueller Satz, gehörte Sätze (verschiedene, übersprungene zählen nicht), langsam; JVM-Tests.
- Lerner-DB Version 13 (`Migration12To13`, nur `ALTER TABLE … ADD COLUMN`): `story_reading` und `text_reading` mit `listened_first` (NOT NULL DEFAULT 0) und `revealed_after_sentences` (NULL = nicht aufgedeckt). Schema 13 exportiert; Migrationstest mit Öffnungen aus Version 12. Der PR berührt damit Schema und Migration (Sperrliste doc-5 K12): kein `low-risk`, Merge durch den Entwickler.
- `ReadingViewModel`/`TextReaderViewModel`: `open(id, listen)`, `startListening`, `next/previous/repeatSentence`, `toggleSlow`, `reveal`; `SoundSetting` injiziert. Erster Satz spielt beim Start nur ohne „Ohne Ton“, die Knöpfe spielen immer. Stimmenprüfung in `refresh` bzw. `checkSpeech`, ohne Stimme kein Start. Aufdecken schreibt einmal je Öffnung die Zahl gehörter Sätze; Sätze aus „Erst hören“ zählen nicht als Vorlese-Aufruf.
- UI: gemeinsames `ListeningPanel` (Satz n von m, Fortschritt, Abspielen/Nochmal, Zurück/Weiter, Langsamer, Text aufdecken); „Erst hören“ an jedem Archiv- bzw. Listeneintrag und oben in der offenen Ansicht; Fragen der Geschichte unter der Höransicht; `ListenFirstUnavailableHint` mit kurzem Grund.
- Entscheidung in der Umsetzung: Eine frisch erzeugte Geschichte bzw. ein neuer Lesetext öffnet wie bisher lesbar; „Erst hören“ steht dann oben in der Ansicht. Beschrieben in doc-12 I3.8.
- Doku: doc-12 I3.8 (neu), I3.3 und I11.2; doc-15 T4.4 (neu) und T9.2; Indizes nachgetragen. CHANGELOG ergänzt.

Prüfläufe: `assembleDebug`, `testDebugUnitTest` (inkl. neue Tests `ListeningProgressTest`, `ListeningScreenshotTest`, ViewModel- und Migrationstest), `spotlessCheck`, `lint`, `python -B tools/docs/check_index.py` grün.

Screenshot-Test: `app/src/test/screenshots/reading_listening/` (Start und Satz 2 langsam mit beantworteter Frage, hell und dunkel), angesehen. Erste Fassung brach „Abspielen“ um; danach Abspielen breit, Zurück/Weiter darunter.

Emulator (Pool, Debug-Build, Geschichte und Lesetext per sqlite3 in content.db angelegt, kein Key): Der Pool-Emulator hat keine spanische Stimme (Google TTS ohne es-ES-Daten, Snapshot verwirft Nachladen). Belegt ist der Fall ohne Stimme: Archiv ohne „Erst hören“ mit „„Erst hören“ gibt es nur mit einer Stimme für Spanisch.“ (`captures/sg-127/01-lesen-archiv.png`; danach Sprachname von Gerätesprache auf Deutsch umgestellt). Die Höransicht mit echter Stimme prüft der Entwickler auf dem Handy (Entscheidung des Entwicklers vom 29.12.2026), AC #9 und DoD #4 entfallen deshalb hier, siehe Abschluss-Notiz (SG-157).

Befund aus der Geräteprüfung: Beim Start ANR, weil `RoomLexiconRepository.entriesByRank` die Lexikon-Zeilen im Dispatcher des Aufrufers (Main) umwandelt; nicht durch SG-127, Folge-Task SG-154 (Priorität high). Außerdem lief ein Emulator außerhalb des Pools (`Pixel_8_API_35`, seit 07:34) und lastete die CPU aus; dem Entwickler gemeldet.

- Frühere Runde: Review 2026-12-29 (Projektmanager), Stand f9a9363: BLOCKIERT – Blocker K9: Status ist In Progress statt Done, DoD #5 nicht abgehakt (`backlog task view 127`).; K3: DoD #4 offen. – 2 Hinweise – korrigiert bis bbca9fa

Nach dem Review (K3): Screenshot-Test TextListeningScreenshotTest für die Höransicht von „Text lesen“ ergänzt (app/src/test/screenshots/text_reader_listening/, hell und dunkel, angesehen). K13 (doppelte Hörlogik in beiden ViewModels) bewusst belassen: Text, Zustand und Lesedaten unterscheiden sich je Ansicht; ein gemeinsamer Helfer lohnt erst bei einer dritten Stelle.

Übergabe (29.12.2026): Umsetzung, Tests und Review fertig (Stand 638c352, noch nicht gepusht, kein PR). Offen ist nur der Handytest des Entwicklers mit Release-Build und echter Stimme (Geschichte und Lesetext: Abspielen, Weiter/Zurück, Langsamer, Aufdecken, Frage vor dem Aufdecken). Danach: AC #9, DoD #4 und #5 abhaken (Abweichung Handy statt Emulator vermerken), Status Done, committen, projektmanager mit „Folgerunde seit f9a9363“, python tools/task/task.py compact-reviews, Review committen, python tools/task/task.py pr --body-file <datei> (Sperrliste: Schema/Migration, Merge durch den Entwickler).

Abschluss (Entscheidung des Entwicklers vom 29.12.2026): Der Handytest mit echter Stimme ist nach SG-157 ausgelagert. AC #9 entfällt hier: Im Emulator ist der Fall ohne Stimme belegt (captures/sg-127/01-lesen-archiv.png), die Höransichten von Geschichte und Lesetext per Screenshot-Test (reading_listening, text_reader_listening), Abspielen, Tempo, „Ohne Ton“ und Lesedaten per ViewModel-Tests; die Prüfung mit Stimme folgt in SG-157. DoD #4 entfällt aus demselben Grund. Die Übergabe-Notiz oben ist damit überholt.

### Review SG-127 (Projektmanager, 2026-12-29)

Geprüft: sg-127-erst-hoeren, Stand bbca9fa, Folgerunde seit f9a9363
Prüfläufe: spotlessCheck und testDebugUnitTest --tests *Listening* grün (gemeldet zu 638c352; 638c352..bbca9fa ändert nur die Task-Datei, Code-Stand identisch, Worktree sauber); assembleDebug, lint unverändert seit f9a9363 (gemeldet zu f9a9363, danach nur Testdatei und Referenzbilder)

ok: K4, K8, K10, K11
übernommen: K1, K5, K6, K7 (aus Stand f9a9363)
entfällt: K12 (noch kein PR; Sperrliste durch Schema 13 und Migration der Lerner-DB, kein `low-risk`, Merge durch den Entwickler)

Blockierend:
keine

Hinweise:
- K2: AC #9 nicht abgehakt, in den Notizen als entfällt begründet (Abschluss-Notiz, Entscheidung des Entwicklers vom 29.12.2026, Prüfung mit Stimme in SG-157, auf main angelegt mit f2d4fd3). Der Entwickler entscheidet beim Merge.
- K3: DoD #4 als entfällt begründet. Die Höransichten beider Screens sind jetzt per Screenshot-Test belegt (`reading_listening`, `text_reader_listening`, Bild angesehen), der Fall ohne Stimme im Emulator. Audio und der Ablauf über mehrere Screens mit Stimme sind nach CLAUDE.md nur auf dem Gerät nachweisbar und bis SG-157 unbelegt; vorheriger Blocker damit durch Entscheidung des Entwicklers in einen Hinweis überführt.
- K9: Status Done, DoD #5 abgehakt, Final Summary angepasst (vorheriger Blocker behoben). Der Emulator-Absatz der Notizen sagt weiter „deshalb bleiben AC #9 und DoD #4 offen“; die Abschluss-Notiz erklärt nur die Übergabe-Notiz für überholt.
- K13: Doppelte Hörlogik in `ReadingViewModel.kt` und `TextReaderViewModel.kt` bleibt bewusst bestehen (Begründung in den Notizen). Neuer Code nur `TextListeningScreenshotTest.kt`, ohne Befund.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
„Erst hören“ für Geschichten in „Lesen“ und Lesetexte in „Text lesen“ (doc-17 D5.1, doc-12 I3.8, doc-15 T4.4): Text verdeckt, Satz für Satz vorlesen mit Zurück, Nochmal, Weiter und Langsamer, jederzeit aufdecken; Verständnisfragen schon vorher. Ohne Stimme nicht angeboten, mit kurzem Grund; „Ohne Ton“ verhindert nur das Abspielen des ersten Satzes. Lesedaten halten fest, ob erst gehört wurde und nach wie vielen Sätzen aufgedeckt (Lerner-DB Version 13, echte Migration mit Test). Tempo als Parameter von `SpeechOutput`. Die Prüfung mit echter Stimme auf dem Handy ist nach SG-157 ausgelagert, da der Emulator keine spanische Stimme hat (AC #9, DoD #4 entfallen hier). Schema/Migration: Merge durch den Entwickler.
<!-- SECTION:FINAL_SUMMARY:END -->
