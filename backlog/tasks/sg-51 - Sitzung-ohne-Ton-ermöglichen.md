---
id: SG-51
title: Sitzung ohne Ton ermöglichen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-17T06:37:47Z'
updated_date: '2026-12-17T10:50:11Z'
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
- [ ] #1 Der Lernende kann vor dem Start einer Sitzung und während der Sitzung „ohne Ton“ einschalten und wieder ausschalten
- [ ] #2 Mit „ohne Ton“ erscheinen keine reinen Hörübungen; Stufe 2 wird wie bei fehlender Stimme als Stufe-1-Übung gezeigt und als Stufe 2 bewertet (doc-4 R2)
- [ ] #3 Mit „ohne Ton“ spielt die App nichts automatisch ab
- [ ] #4 Im Antwortprotokoll ist erkennbar, dass eine Stufe-2-Antwort ohne Ton gegeben wurde, ohne destruktive Migration der Lerner-DB
- [ ] #5 doc-4 R2 nennt den Schalter als zweiten Fall von „Stufe 2 ohne Sprachausgabe“, und festgehalten ist, ob die Einstellung gespeichert wird
- [ ] #6 Logik und ViewModel sind mit Unit-Tests abgedeckt, UI-Texte stehen in strings.xml
- [ ] #7 Im Emulator geprüft: Sitzung mit und ohne Ton, Umschalten während einer Hörübung, mit Screenshot-Nachweis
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
1. core.audio: SoundSetting (Singleton, StateFlow soundOff, nicht gespeichert, gilt bis App-Ende).
2. core.model: ListeningMode (AUDIO_ONLY, NO_VOICE, SOUND_OFF); ExerciseTask.Choice traegt listening statt audioOnly-Flag (audioOnly abgeleitet).
3. ExerciseBuilder: Stufe 2 mit soundOff als Stufe-1-Uebung, bewertet als Stufe 2.
4. Antwortprotokoll: Spalte listening_mode (nullable) in answer_log, Migration 1->2, Schema 2.json, Tests.
5. TrainingViewModel: Schalter waehrend der Sitzung, keine automatische Ausgabe bei soundOff, laufende Hoeruebung wird umgestellt; StartViewModel: Schalter vor dem Start.
6. UI: Schalter auf Start- und Trainingsbildschirm, Texte in strings.xml; Debug-Uebungen anpassen.
7. doc-4 R2 ergaenzen, CHANGELOG, Unit-Tests, Emulator-Pruefung mit Screenshots.
<!-- SECTION:PLAN:END -->
