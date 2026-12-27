---
id: SG-105
title: Eigene Wörter im KI-Schnellmodus mit deutlich weniger Rückfragen hinzufügen
status: To Do
assignee: []
created_date: '2026-12-27T20:03:18Z'
labels: []
dependencies: []
type: enhancement
ordinal: 101000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Im Alltag erscheint zu häufig die Meldung Kein eindeutiger vollständiger Vorschlag. Dadurch müssen Nutzer viele Angaben von Hand übernehmen. Aufbauend auf SG-86.1 und SG-86.2 die Ursachen in WordAssist und der KI-Antwort prüfen und die manuelle Nacharbeit deutlich reduzieren. Die Freigabe für automatisches Speichern bleibt an den Schnellmodus gebunden (doc-3 E20).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Ein fester Satz typischer spanischer Wörter mit eindeutigen, mehrdeutigen und unvollständigen Vorschlägen zeigt im Vorher-Nachher-Vergleich die Zahl automatischer Speicherungen, Rückfragen und manuell auszufüllender Felder. Mindestens die Hälfte der bisherigen manuellen Feldeingaben entfällt.
- [ ] #2 Vollständige geprüfte Einträge werden im Schnellmodus automatisch gespeichert und bleiben korrigierbar. Gleichbedeutende Übersetzungen allein lösen keine Rückfrage aus.
- [ ] #3 Bei tatsächlich verschiedenen Bedeutungen genügt für sonst vollständige Vorschläge eine Auswahl anhand kurzer deutscher Bedeutungen. Die App speichert keine ungeklärte Bedeutung automatisch.
- [ ] #4 Bei fehlenden oder ungültigen Angaben benennt die App die betroffenen Felder und übernimmt alle übrigen geprüften Angaben ohne Einzelbestätigung. Eigene Eingaben bleiben erhalten.
- [ ] #5 Dubletten, Ausfälle und ungültige Daten führen zu keiner stillen Überschreibung oder fehlerhaften Speicherung. Die Fälle sind mit Fake-Antworten getestet.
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
