---
id: SG-17
title: System-Stimmen für Spanisch und Schwedisch auf den Zielgeräten prüfen
status: To Do
assignee: []
created_date: '2026-12-02T18:36:05Z'
updated_date: '2026-12-03T15:05:13Z'
labels:
  - audio
  - konzept
milestone: m-1
dependencies: []
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
priority: high
type: spike
ordinal: 16000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Das MVP spricht Wörter und Beispielsätze mit der eingebauten Android-Sprachausgabe (doc-3 E13), offline und ohne Kosten. Ob die Stimmen für `es-ES` und `sv-SE` (E14) auf den beiden Zielgeräten verfügbar, offline nutzbar und gut genug zum Lernen sind, ist ungeprüft. Laut E13 soll das vor dem Bau geschehen. Für Schwedisch ist es besonders wichtig, weil die Aussprache stark vom Schriftbild abweicht und Stufe 2 der Übungsleiter (Hörverstehen) nur über Audio läuft.

Person A nutzt das Spanische, Person B das Schwedische (Android 15, je ein eigenes Gerät). Die Qualität der jeweiligen Stimme beurteilt die Person, die mit ihr lernt. Der Emulator ersetzt diese Prüfung nicht.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Auf dem Gerät von Person A ist eine Stimme für es-ES installiert und funktioniert ohne Netzverbindung
- [ ] #2 Auf dem Gerät von Person B ist eine Stimme für sv-SE installiert und funktioniert ohne Netzverbindung
- [ ] #3 Je Sprache wurde eine Probeliste aus häufigen Wörtern, festen Wendungen und kurzen Sätzen angehört; Person A (es) und Person B (sv) haben die Verständlichkeit beurteilt
- [ ] #4 Ergebnis ist in den Task-Notizen festgehalten: TTS-Engine, Stimme, Offline-Fähigkeit, Beurteilung, auffällige Fehlaussprachen
- [ ] #5 Ist eine Stimme unbrauchbar, ist eine Alternative benannt (z. B. andere TTS-Engine) und die Folge für doc-3 E13 mit dem Entwickler entschieden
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
