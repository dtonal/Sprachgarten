---
id: SG-51
title: Sitzung ohne Ton ermöglichen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-17T06:37:47Z'
updated_date: '2026-12-17T11:00:56Z'
labels:
  - ui
  - lernlogik
  - rueckmeldung
milestone: m-1
dependencies: []
documentation:
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
priority: medium
type: feature
ordinal: 29900
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Rückmeldung von Person A nach der ersten Nutzungswoche (SG-28, 17.12.2026): Oft kann man gerade nicht hören, z. B. unterwegs ohne Kopfhörer oder neben anderen Menschen. Dann blockieren Hörübungen (Stufe 2) die Sitzung, und die automatische Sprachausgabe stört.

Das Verhalten dafür gibt es schon: Ist keine Stimme verfügbar, zeigt die App statt der Hörübung die Übung aus Stufe 1 und bewertet sie wie Stufe 2, damit der Eintrag nicht hängen bleibt (doc-4 R2, „Stufe 2 ohne Sprachausgabe“). Der Lernende soll dieses Verhalten selbst einschalten können. Ob die Einstellung nur für die aktuelle Sitzung gilt oder gespeichert wird, legt der Task fest; die Rückmeldung spricht von „gerade nicht hören können“, also eher vorübergehend.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Der Lernende kann vor dem Start einer Sitzung und während der Sitzung „ohne Ton“ einschalten und wieder ausschalten
- [x] #2 Mit „ohne Ton“ erscheinen keine reinen Hörübungen; Stufe 2 wird wie bei fehlender Stimme als Stufe-1-Übung gezeigt und als Stufe 2 bewertet (doc-4 R2)
- [x] #3 Mit „ohne Ton“ spielt die App nichts automatisch ab
- [x] #4 Im Antwortprotokoll ist erkennbar, dass eine Stufe-2-Antwort ohne Ton gegeben wurde, ohne destruktive Migration der Lerner-DB
- [x] #5 doc-4 R2 nennt den Schalter als zweiten Fall von „Stufe 2 ohne Sprachausgabe“, und festgehalten ist, ob die Einstellung gespeichert wird
- [x] #6 Logik und ViewModel sind mit Unit-Tests abgedeckt, UI-Texte stehen in strings.xml
- [x] #7 Im Emulator geprüft: Sitzung mit und ohne Ton, Umschalten während einer Hörübung, mit Screenshot-Nachweis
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
1. core.audio: SoundSetting (Singleton, StateFlow soundOff, nicht gespeichert, gilt bis App-Ende).
2. core.model: ListeningMode (AUDIO_ONLY, NO_VOICE, SOUND_OFF); ExerciseTask.Choice traegt listening statt audioOnly-Flag (audioOnly abgeleitet).
3. ExerciseBuilder: Stufe 2 mit soundOff als Stufe-1-Uebung, bewertet als Stufe 2.
4. Antwortprotokoll: Spalte listening_mode (nullable) in answer_log, Migration 1->2, Schema 2.json, Tests.
5. TrainingViewModel: Schalter waehrend der Sitzung, keine automatische Ausgabe bei soundOff, laufende Hoeruebung wird umgestellt; StartViewModel: Schalter vor dem Start.
6. UI: Schalter auf Start- und Trainingsbildschirm, Texte in strings.xml; Debug-Uebungen anpassen.
7. doc-4 R2 ergaenzen, CHANGELOG, Unit-Tests, Emulator-Pruefung mit Screenshots.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Entscheidungen:
- „Ohne Ton“ wird nicht gespeichert (SoundSetting in core.audio, Singleton im Speicher). Es gilt bis zum nächsten Start der App. Begründung: Die Rückmeldung beschreibt einen vorübergehenden Zustand, und so bleiben Hörübungen nicht dauerhaft abgeschaltet. Passt zu doc-10 D4 (keine gespeicherten Einstellungen). Festgehalten in doc-4 R2.
- Antwortprotokoll: neue nullable Spalte answer_log.listening_mode (HEARD, NO_VOICE, SOUND_OFF), nur bei Stufe 2 gesetzt, bei älteren Antworten NULL. Lerner-DB Version 2 mit Migration 1->2 (ALTER TABLE ADD COLUMN), Schema 2.json exportiert. Bei der nächsten Auslieferung greift doc-10 D1.
- Gelten keine Stimme und „Ohne Ton“ zugleich, wird SOUND_OFF protokolliert.
- Wird „Ohne Ton“ während einer Hörübung eingeschaltet, stoppt die Ausgabe, das Wort erscheint sofort, und die Antwort zählt als SOUND_OFF. Beim Ausschalten bleibt eine schon gezeigte Übung, wie sie ist.
- „Vorlesen“ auf Knopfdruck bleibt mit „Ohne Ton“ möglich; nur die automatische Ausgabe (Stufe 1/2 beim Zeigen, Satz in Stufe 4 nach der Antwort) entfällt.
- rulesVersion bleibt 2: Bewertung und Schwellwerte ändern sich nicht, nur Darstellung und Protokoll.
- Der Testbildschirm für Übungen (Debug) bekommt keinen Schalter (onSetSoundOff ist optional).

Prüfung:
- assembleDebug, testDebugUnitTest, spotlessCheck, lint grün.
- Emulator (Pixel_8_API_35): Startbildschirm mit Schalter; Sitzung mit Ton (Hörübung nur hörbar), „Ohne Ton“ während der Hörübung eingeschaltet (Wort erscheint, Protokoll SOUND_OFF), wieder ausgeschaltet (Übung bleibt gezeigt, nächste ist Hörübung, Protokoll HEARD), Startbildschirm übernimmt den Stand, Sitzung mit „Ohne Ton“ vom Start aus (Stufe 2 gezeigt), nach Neustart der App ist der Ton wieder an. Screenshots im Scratchpad, nicht im Repo.
- Die Lerner-DB des Emulators wurde vor der Installation gesichert und danach wiederhergestellt (Version 1), damit parallele Branches mit Version 1 nicht an einem Downgrade scheitern.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Schalter „Ohne Ton“ auf dem Startbildschirm und als Chip im Training. Eingeschaltet spielt die App nichts automatisch ab, und Stufe 2 erscheint wie Stufe 1, bewertet als Stufe 2 (doc-4 R2, zweiter Fall). Die Einstellung liegt nur im Speicher (SoundSetting) und gilt bis zum nächsten App-Start. Das Antwortprotokoll speichert für Stufe 2 den ListeningMode (HEARD, NO_VOICE, SOUND_OFF) in der neuen Spalte listening_mode; Lerner-DB Version 2 mit nicht-destruktiver Migration. Unit-Tests für Builder, Recorder, Repository, Migration und beide ViewModels; im Emulator geprüft. doc-4 R2/R12 und CHANGELOG ergänzt.
<!-- SECTION:FINAL_SUMMARY:END -->
