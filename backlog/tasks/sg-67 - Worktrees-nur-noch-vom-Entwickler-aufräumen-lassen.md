---
id: SG-67
title: Worktrees nur noch vom Entwickler aufräumen lassen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-18T11:33:35Z'
updated_date: '2026-12-18T11:34:52Z'
labels:
  - workflow
dependencies: []
priority: medium
ordinal: 56000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Beim Aufräumen nach dem Merge (CLAUDE.md, Schritt 7) gibt es oft Probleme: gesperrte Ordner durch die eigene Sitzung, Gradle- oder Kotlin-Daemons und den adb-Server, zu lange Pfade im build-Ordner. Der Entwickler räumt Worktrees und Branches deshalb künftig selbst per Hand auf, wenn es ihm passt (Entscheidung des Entwicklers, 18.12.2026). Claude Code löscht keine Worktrees und Branches mehr, auch nicht nach einem Auto-Merge.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 CLAUDE.md Schritt 7 beschreibt das Aufräumen als Handarbeit des Entwicklers; Claude Code führt git worktree remove und git branch -D nicht aus
- [x] #2 Schritt 6 (low-risk-PR) endet nach dem Merge mit einer Meldung an den Entwickler statt mit dem Aufräumen
- [x] #3 Verweise auf das Aufräumen durch Claude Code (Abschnitt Secrets, Stolperfallen) sind angepasst
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. CLAUDE.md Schritt 7: Aufräumen als Handarbeit des Entwicklers, Befehle und Störungsfälle als Nachschlagehilfe für ihn.
2. Schritt 6: Sitzung meldet beim low-risk-PR den Merge, räumt nicht auf.
3. Abschnitt Secrets und Stolperfallen anpassen.
4. PR, nicht low-risk (CLAUDE.md).
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- CLAUDE.md Schritt 6: Beim low-risk-PR meldet die Sitzung den Merge, statt aufzuräumen.
- Schritt 7: Aufräumen ist Handarbeit des Entwicklers, auch gesammelt; Claude Code löscht keine Worktrees und Branches und schlägt das Aufräumen nicht von sich aus vor. Befehle und Störungsfälle (gesperrter Ordner, Filename too long) bleiben als knappe Nachschlagehilfe.
- Abschnitt Secrets: Verweis auf das Aufräumen in Schritt 7 entfernt, die ask-Regeln aus SG-36 bleiben unverändert als Schutz.
- Stolperfallen: Verweise auf Schritt 7 angepasst.
- DoD #1 bis #4 entfallen: nur CLAUDE.md und Backlog geändert, kein Code, keine UI; Build, Tests und Lint sind davon nicht betroffen (die CI läuft trotzdem).
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Worktrees und Branches räumt nach dem Merge nur noch der Entwickler per Hand auf, wann es ihm passt. CLAUDE.md Schritt 6 und 7 sowie die Verweise in Secrets und Stolperfallen sind angepasst; die Befehle bleiben als Nachschlagehilfe für den Entwickler.
<!-- SECTION:FINAL_SUMMARY:END -->
