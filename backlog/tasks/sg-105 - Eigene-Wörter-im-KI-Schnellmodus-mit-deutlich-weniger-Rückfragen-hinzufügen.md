---
id: SG-105
title: Eigene Wörter im KI-Schnellmodus mit deutlich weniger Rückfragen hinzufügen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-27T20:03:18Z'
updated_date: '2026-12-27T21:51:53Z'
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

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Ursachen (Stand SG-86.1): Prompt v1 verlangt bis zu vier Bedeutungen, der Schnellmodus speichert nur bei genau einer; ohne Speichern bleibt das Formular leer und jeder Vorschlag muss einzeln übernommen werden; bei NeedsHint und vorhandener Grundform gehen die geprüften Vorschläge verloren.

1. Vorher messen: fester Satz typischer spanischer Wörter (eindeutig, mehrdeutig, unvollständig) als Fake-Antworten, Zähltest auf dem Stand von main (automatische Speicherungen, Rückfragen, manuell auszufüllende Pflichtfelder).
2. Arbeitsanweisung ai/v2 (AiPrompts.PROMPT_VERSION 2, übrige Texte unverändert kopiert): Antwort mit Lesarten (senses), je Lesart deutsche Hauptbedeutung, gleichbedeutende Übersetzungen und Beispielsätze; neue Lesart nur bei tatsächlich anderer Bedeutung. Eigenes formatVersion 2 für die Eingabehilfe.
3. WordSuggestionChecker prüft Lesarten; manuelle Eingabehilfe bekommt weiter flache Vorschläge.
4. WordAssist im Schnellmodus: eine Lesart -> vollständig speichern, sonst alle geprüften Angaben übernehmen und fehlende Felder benennen; mehrere Lesarten -> Auswahl anhand der deutschen Bedeutungen, danach wie eine Lesart; nie ungeklärte Bedeutung speichern. NeedsHint und vorhandene Grundform füllen das Formular, ohne zu speichern. Eigene Eingaben werden nicht überschrieben.
5. Tests mit Fake-Antworten für Dubletten, Ausfälle, ungültige Daten; Nachher-Messung mit Ziel mindestens halbe manuelle Feldeingaben.
6. FakeAiClient auf neues Format, UI für Auswahl und fehlende Felder, Emulator, doc-3 E20, CHANGELOG.
<!-- SECTION:PLAN:END -->
