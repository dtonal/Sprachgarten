---
id: SG-105
title: Eigene Wörter im KI-Schnellmodus mit deutlich weniger Rückfragen hinzufügen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-27T20:03:18Z'
updated_date: '2026-12-27T22:17:31Z'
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
- [x] #1 Ein fester Satz typischer spanischer Wörter mit eindeutigen, mehrdeutigen und unvollständigen Vorschlägen zeigt im Vorher-Nachher-Vergleich die Zahl automatischer Speicherungen, Rückfragen und manuell auszufüllender Felder. Mindestens die Hälfte der bisherigen manuellen Feldeingaben entfällt.
- [x] #2 Vollständige geprüfte Einträge werden im Schnellmodus automatisch gespeichert und bleiben korrigierbar. Gleichbedeutende Übersetzungen allein lösen keine Rückfrage aus.
- [x] #3 Bei tatsächlich verschiedenen Bedeutungen genügt für sonst vollständige Vorschläge eine Auswahl anhand kurzer deutscher Bedeutungen. Die App speichert keine ungeklärte Bedeutung automatisch.
- [x] #4 Bei fehlenden oder ungültigen Angaben benennt die App die betroffenen Felder und übernimmt alle übrigen geprüften Angaben ohne Einzelbestätigung. Eigene Eingaben bleiben erhalten.
- [x] #5 Dubletten, Ausfälle und ungültige Daten führen zu keiner stillen Überschreibung oder fehlerhaften Speicherung. Die Fälle sind mit Fake-Antworten getestet.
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
Ursachen (Stand SG-86.1): Prompt v1 verlangt bis zu vier Bedeutungen, der Schnellmodus speichert nur bei genau einer; ohne Speichern bleibt das Formular leer und jeder Vorschlag muss einzeln übernommen werden; bei NeedsHint und vorhandener Grundform gehen die geprüften Vorschläge verloren.

1. Vorher messen: fester Satz typischer spanischer Wörter (eindeutig, mehrdeutig, unvollständig) als Fake-Antworten, Zähltest auf dem Stand von main (automatische Speicherungen, Rückfragen, manuell auszufüllende Pflichtfelder).
2. Arbeitsanweisung ai/v2 (AiPrompts.PROMPT_VERSION 2, übrige Texte unverändert kopiert): Antwort mit Lesarten (senses), je Lesart deutsche Hauptbedeutung, gleichbedeutende Übersetzungen und Beispielsätze; neue Lesart nur bei tatsächlich anderer Bedeutung. Eigenes formatVersion 2 für die Eingabehilfe.
3. WordSuggestionChecker prüft Lesarten; manuelle Eingabehilfe bekommt weiter flache Vorschläge.
4. WordAssist im Schnellmodus: eine Lesart -> vollständig speichern, sonst alle geprüften Angaben übernehmen und fehlende Felder benennen; mehrere Lesarten -> Auswahl anhand der deutschen Bedeutungen, danach wie eine Lesart; nie ungeklärte Bedeutung speichern. NeedsHint und vorhandene Grundform füllen das Formular, ohne zu speichern. Eigene Eingaben werden nicht überschrieben.
5. Tests mit Fake-Antworten für Dubletten, Ausfälle, ungültige Daten; Nachher-Messung mit Ziel mindestens halbe manuelle Feldeingaben.
6. FakeAiClient auf neues Format, UI für Auswahl und fehlende Felder, Emulator, doc-3 E20, CHANGELOG.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Ursachen (Stand SG-86.1, main e7fbbee):
- Arbeitsanweisung v1 verlangt bis zu vier Bedeutungen, der Schnellmodus speicherte nur bei genau einer. Damit scheiterten fast alle Wörter, auch wenn die Übersetzungen nur gleichbedeutend waren.
- Ohne Speichern blieb das Formular leer, jeder Vorschlag musste einzeln übernommen werden.
- Bei NeedsHint und vorhandener Grundform gingen die geprüften Vorschläge verloren.

Umsetzung:
- Arbeitsanweisung ai/v2 (AiPrompts.PROMPT_VERSION 2; Lückensätze und Geschichten unverändert kopiert): Antwort mit Lesarten (senses), je Lesart meaning, synonyms und examples; eine weitere Lesart nur bei tatsächlich anderer Bedeutung. Eigenes formatVersion 2 der Eingabehilfe (WordSuggestionChecker.FORMAT_VERSION), aiFormatVersion 1 der Inhalte bleibt.
- WordSuggestionChecker prüft je Lesart Bedeutung und Synonyme (deutsch, Artikel bei Nomen, Dubletten auch über Lesarten); passt die Bedeutung nicht, rückt das erste passende Synonym nach. Lesarten ohne eigene passende Bedeutung entfallen samt Sätzen. Die manuelle Eingabehilfe bekommt weiter flache Vorschläge (items), der Schnellmodus common und senses.
- WordAssist (Schnellmodus): eine Lesart -> alle geprüften Felder ins Formular, bei vollständigem Eintrag speichern. Mehrere Lesarten oder eine von der Prüfung verworfene Lesart -> Auswahl anhand der deutschen Bedeutungen, vorher wird nichts gespeichert. Sonst nennt die App die offenen Felder (DraftField, WordDraft.missing). WordDraft.fill füllt nur leere Felder, Eingaben des Nutzers bleiben. NeedsHint und vorhandene Grundform lassen die Antwort im Formular.
- FakeAiClient im Format v2 mit tetera (eine Übersetzung), banco (zwei Lesarten) und agua (Bedeutung ohne deutschen Artikel).
- doc-3 E20, doc-12 I5 und CHANGELOG aktualisiert.

Vorher-Nachher (AC1), fester Satz aus 12 Wörtern in QuickModeSamples: eindeutig (tetera, perro), gleichbedeutende Übersetzungen (mesa, casa, hablar, rápido, gracias), mehrdeutig (banco, tiempo, llevar), unvollständig (agua ohne deutschen Artikel, mano ohne Genus). Gezählt werden die Pflichtfelder Wortart, Genus und Artikel, Bedeutung, die noch von Hand auszufüllen sind.
- Vorher (Logik von SG-86.1 auf main e7fbbee, Antworten im Format v1, mit demselben Zähltest gemessen): 2 von 12 gespeichert, 0 Rückfragen, 26 Felder von Hand.
- Nachher (QuickModeComparisonTest): 10 von 12 gespeichert (7 direkt, 3 nach Auswahl), 3 Rückfragen, 2 Felder von Hand (agua Bedeutung, mano Genus und Artikel). Die manuellen Feldeingaben sinken um 92 %.
- Einschränkung: Die Antworten sind gebaute Fake-Antworten, wie die Arbeitsanweisung sie verlangt. Ob das echte Modell Lesarten so trennt, zeigt erst der Release-Build; Fake und Tests nutzen nie die echte API.

Prüfung:
- assembleDebug, testDebugUnitTest (101 Testklassen, 0 Fehler), spotlessCheck, lint, Claude- und Codex-Hook-Tests grün. Gradle mit --no-daemon wegen des KSP-Fehlers im geteilten Daemon (siehe SG-104.1).
- Emulator (Pixel_8_API_35): Im Emulator ist kein API-Key hinterlegt, und Claude Code gibt keine Keys ein (CLAUDE.md). Die Oberfläche ist deshalb mit dem instrumentierten Test QuickModeUiTest geprüft (Fake-Antworten wie im Debug-Build, im Emulator gelaufen, zusammen mit ManualSharingTest grün). Screenshots captures/sg-105/01-auswahl-bedeutung, 02-gespeichert-nach-auswahl, 03-offene-felder. Den Ablauf über die echte App mit Fake-Key kann der Entwickler bei Bedarf selbst nachstellen (Lemmas banco, agua, tetera).
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Der KI-Schnellmodus fragt deutlich seltener nach. Die Arbeitsanweisung v2 liefert Lesarten statt einer flachen Liste von Bedeutungen: Gleichbedeutende Übersetzungen werden weitere Bedeutungen und lösen keine Rückfrage mehr aus. Bei tatsächlich verschiedenen Lesarten wählt der Nutzer eine anhand der deutschen Bedeutung, vorher wird nichts gespeichert. Unvollständige Antworten füllen alle geprüften Felder ins Formular und nennen die offenen Felder, ohne Eingaben zu überschreiben. Im festen Satz von 12 Wörtern sinken die von Hand auszufüllenden Pflichtfelder von 26 auf 2, die automatischen Speicherungen steigen von 2 auf 10. Dubletten, Hinweispflicht, Ausfälle und ungültige Daten speichern nichts und sind mit Fake-Antworten getestet.
<!-- SECTION:FINAL_SUMMARY:END -->
