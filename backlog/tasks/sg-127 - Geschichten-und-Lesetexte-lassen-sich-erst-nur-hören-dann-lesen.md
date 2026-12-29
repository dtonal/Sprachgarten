---
id: SG-127
title: Geschichten und Lesetexte lassen sich erst nur hören, dann lesen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-29T10:21:21Z'
updated_date: '2026-12-29T14:37:32Z'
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
- [ ] #1 Eine Geschichte in „Lesen“ lässt sich mit „Erst hören“ öffnen: Der Text ist verdeckt, die App liest Satz für Satz vor, und der Lernende kann zum vorigen und nächsten Satz springen und den Satz wiederholen
- [ ] #2 Das Vorlesen lässt sich auf ein langsameres Tempo umschalten
- [ ] #3 Der Text lässt sich jederzeit aufdecken; danach gilt die normale Leseansicht mit Antippen und Übersetzung (doc-12 I3.3)
- [ ] #4 Die Verständnisfragen lassen sich vor dem Aufdecken beantworten
- [ ] #5 Lesetexte in „Text lesen“ (doc-15) bieten denselben Modus
- [ ] #6 Ohne verfügbare Stimme wird „Erst hören“ nicht angeboten, mit kurzem Grund; „Ohne Ton“ (doc-4 R2) verhindert nur automatisches Abspielen
- [ ] #7 Die Lesedaten halten fest, ob erst gehört wurde und nach wie vielen Sätzen aufgedeckt wurde (doc-12 I11.2); ändert das die Lerner-DB, dann mit echter Migration, per Test geprüft
- [ ] #8 doc-12 I3 und doc-15 T4 beschreiben den Modus
- [ ] #9 Im Emulator für eine Geschichte und einen Lesetext geprüft und per Screenshot belegt
- [ ] #10 CHANGELOG.md unter „Noch nicht ausgeliefert“ ergänzt
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [ ] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [ ] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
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
