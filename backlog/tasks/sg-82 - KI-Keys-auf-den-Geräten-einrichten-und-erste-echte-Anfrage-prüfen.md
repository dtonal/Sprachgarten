---
id: SG-82
title: KI-Keys auf den Geräten einrichten und erste echte Anfrage prüfen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-22T07:15:54Z'
updated_date: '2026-12-23T07:24:32Z'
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
- [x] #1 Der Workspace „Sprachgarten App“ hat ein Monatslimit von 10 USD und ein Ratenlimit
- [ ] #2 Jedes Gerät hat einen eigenen, nach ihm benannten Key; „Verbindung testen“ ist auf beiden Geräten gelungen
- [x] #3 Geklärt ist, dass die API den Key in der Form annimmt, in der das SDK ihn sendet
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
1. Entwickler: Workspace „Sprachgarten App“ in der Claude-Console mit Monatslimit 10 USD und Ratenlimit für claude-sonnet-5-5 anlegen, E-Mail-Benachrichtigung falls verfügbar
2. Entwickler: Key „Gerät Person A“ ohne Ablaufdatum erzeugen, auf dem Gerät unter KI-Funktionen eingeben, Verbindung testen
3. Claude Code: Ergebnis auf dem Gerät ablesen (Status in der App, Anfrageprotokoll), ohne Key-Zugriff; Bearer-Form (AC 3) aus dem Ergebnis festhalten
4. Bei „Key abgelehnt“ trotz gültigem Key: eigener Task, Client auf x-api-key umstellen
5. Gerät von Person B: erst mit Schwedisch (Entscheidung des Entwicklers), sonst offen in den Notizen
6. Notizen, AC, Abschluss als Backlog-Pflege auf main
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Der Entwickler hat die Einrichtung am 22.12.2026 als erledigt gemeldet. Grundlage für den Abschluss ist seine Rückmeldung. AC #2 bleibt offen, da das Gerät von Person B laut Plan erst mit Schwedisch folgt. DoD #1 bis #4 entfallen bei der Geräteeinrichtung ohne Code- oder UI-Änderung.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Am 22.12.2026 hat der Entwickler den Workspace mit den vorgesehenen Limits eingerichtet und die Verbindung mit dem eigenen Key auf dem Gerät von Person A erfolgreich getestet. Die API akzeptiert die vom SDK verwendete Authentifizierung. Die Einrichtung für Person B folgt mit Schwedisch.
<!-- SECTION:FINAL_SUMMARY:END -->
