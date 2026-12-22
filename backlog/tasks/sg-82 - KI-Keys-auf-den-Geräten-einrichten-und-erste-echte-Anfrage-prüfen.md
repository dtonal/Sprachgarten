---
id: SG-82
title: KI-Keys auf den Geräten einrichten und erste echte Anfrage prüfen
status: To Do
assignee: []
created_date: '2026-12-22T07:15:54Z'
updated_date: '2026-12-22T17:36:47Z'
labels:
  - ki
milestone: m-2
dependencies:
  - SG-74
  - SG-91
priority: high
ordinal: 71000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Abschluss von SG-74 auf den Geräten (AC #5 von SG-74, doc-3 E16). Erst möglich, wenn eine Release-APK mit SG-74 ausgeliefert ist (doc-10).

Der Entwickler:
- legt in der Claude-Console den Workspace „Sprachgarten App“ an, mit Monatslimit 10 USD, Ratenlimit für Sonnet 5.5 und, falls verfügbar, E-Mail-Benachrichtigung bei einem Teil des Limits;
- erzeugt je Gerät einen Key, benannt nach dem Gerät, ohne Ablaufdatum;
- gibt auf jedem Gerät unter „KI-Funktionen“ den Key ein und prüft ihn mit „Verbindung testen“.

Claude Code hat dabei keinen Zugriff auf die Keys und gibt keine ein (CLAUDE.md, Secrets).

Zu prüfen: Das Anthropic-Java-SDK sendet den Key als „Authorization: Bearer“ statt als „x-api-key“ (SG-74, Notizen). Erst die echte Anfrage zeigt, ob die API den Workspace-Key so annimmt; scheitert der Test mit „Key abgelehnt“, obwohl der Key gültig ist, muss der Client den Key als x-api-key senden.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Der Workspace „Sprachgarten App“ hat ein Monatslimit von 10 USD und ein Ratenlimit
- [ ] #2 Jedes Gerät hat einen eigenen, nach ihm benannten Key; „Verbindung testen“ ist auf beiden Geräten gelungen
- [ ] #3 Geklärt ist, dass die API den Key in der Form annimmt, in der das SDK ihn sendet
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
