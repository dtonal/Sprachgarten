---
id: SG-75
title: Vokabeln pausieren und sperren
status: To Do
assignee: []
created_date: '2026-12-21T18:37:39Z'
labels: []
dependencies: []
priority: medium
type: feature
ordinal: 64000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Wunsch des Entwicklers: Als Nutzer möchte ich sagen können, dass ich eine bestimmte Vokabel erst mal nicht mehr lernen möchte (pausieren) oder dass sie ganz blockiert wird (sperren).

Ausgangslage:
- Die Lerner-DB kennt schon den Status *ignoriert* (doc-3 E11). Laut doc-4 ist er im MVP reserviert: Kein Eintrag wird automatisch ignoriert, es gibt keine Bedienung, ignorierte Einträge werden nie eingeplant. *Sperren* lässt sich darauf abbilden.
- *Pausieren* gibt es noch nicht. Zu klären: Pause ohne Ende oder bis zu einem Datum; was mit dem Stand in Leiter und FSRS passiert, wenn die Pause endet (z. B. fällig sofort, Intervall neu, Stufe bleibt); ob pausierte Wörter in der Dosierung neuer Wörter (doc-8) als Lücke gelten, die nachrückt.

Umfang:
- Regeln in doc-4 (Status, Übergänge, Rückkehr aus Pause und Sperre) und ggf. doc-8 (Dosierung) ergänzen.
- Bedienung: während einer Übung (z. B. Menü an der Karte) und in einer Liste der pausierten und gesperrten Wörter, aus der man sie zurückholen kann.
- Speicherung nur in der Lerner-DB über die Eintrags-ID; Migration, falls ein neuer Status oder ein Datum nötig ist (nie destruktiv).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 doc-4 (und falls nötig doc-8) legt Pausieren und Sperren fest: Wirkung auf Einplanung, Leiter, FSRS und Dosierung neuer Wörter sowie die Rückkehr
- [ ] #2 Ein Wort lässt sich während einer Übung pausieren oder sperren; es erscheint danach nicht mehr in Sitzungen
- [ ] #3 Eine Liste zeigt pausierte und gesperrte Wörter; von dort lassen sie sich wieder ins Training holen
- [ ] #4 Der Zustand liegt nur in der Lerner-DB über die Eintrags-ID, mit echter Migration; Fachlogik ist mit Unit-Tests abgedeckt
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
