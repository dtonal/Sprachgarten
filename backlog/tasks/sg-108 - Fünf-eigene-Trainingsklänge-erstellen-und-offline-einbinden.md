---
id: SG-108
title: Fünf eigene Trainingsklänge erstellen und offline einbinden
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-28T06:38:24Z'
updated_date: '2026-12-28T07:36:29Z'
labels: []
dependencies: []
ordinal: 104000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Separat durch den Entwickler bearbeitbarer Audioanteil aus SG-107. Die Klänge können unabhängig erstellt werden. Für die Integration stellt SG-107 TrainingSounds, die Ereignisse und den Schalter bereit. Ablage unter app/src/main/assets/training/. Die früher erzeugten Clips liegen nicht im Repository. Nur eigenes oder zur Veröffentlichung freigegebenes Material verwenden.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 sprout.wav enthält für richtige Antworten einen hellen aufsteigenden Glockenklang.
- [ ] #2 glow.wav enthält für fast richtige Antworten einen sanften neutralen Ton.
- [ ] #3 shake.wav enthält für falsche Antworten einen weichen tiefen Ton.
- [ ] #4 bloom.wav enthält für die fünfte richtige Antwort in Folge einen harmonischen Dreiklang.
- [ ] #5 finish.wav enthält zum regulären Abschluss eine kurze eigene Erfolgsmelodie.
- [ ] #6 Alle fünf WAVs sind in der APK offline hörbar und unabhängig von Animationen abschaltbar. Ohne Ton schaltet sie stumm.
- [ ] #7 Die Klänge überdecken keine Sprachausgabe und verzögern das Weiterlernen nicht.
- [ ] #8 Die fünf Situationen, beide Schalter und die Sprachausgabe sind im Emulator geprüft und die Ergebnisse dokumentiert.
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
1. Fünf WAVs (Mono, 16 bit, 44,1 kHz, kurz) mit einem eigenen Python-Skript aus Sinus-Partialtönen synthetisieren, kein Fremdmaterial.
2. Skript unter tools/sounds/ ablegen, Ausgabe nach app/src/main/assets/training/.
3. Prüfen, dass TrainingSounds alle fünf dekodiert und der Klangschalter erscheint.
4. Emulator: fünf Situationen, Klangschalter, Ohne Ton und Sprachausgabe prüfen und dokumentieren.
5. Projektprüfungen, CHANGELOG, Review, PR.
<!-- SECTION:PLAN:END -->
