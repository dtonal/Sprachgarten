---
id: SG-124
title: Zwei Emulatoren sitzungsweise reservieren
status: Done
assignee:
  - '@codex'
created_date: '2026-12-29T07:22:43Z'
updated_date: '2026-12-29T08:00:29Z'
labels: []
dependencies: []
ordinal: 126000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Parallele Sitzungen beliebiger Agenten brauchen getrennte Geräte für ihre UI-Prüfung.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Zwei unabhängige API-35-Instanzen exklusiv vergeben
- [x] #2 Dritte Sitzung wartet bis zur Freigabe und Abbruch hinterlässt keine dauerhafte Sperre
- [x] #3 Geräteauswahl und Ablauf für beide Agenten dokumentiert und Reservierung getestet
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Zwei separate API-35-Profile mit demselben Systemabbild starten und über lokale Ports pro Prozess reservieren. Agentenanweisungen und Tests ergänzen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Gemeinsames AVD scheiterte mit laufender schreibbarer Instanz. Zwei eigene Read-only-Profile lassen das Entwicklergerät unberührt. Drei parallele Prozesse real getestet, 5560 und 5562 gleichzeitig, dritter wartet und erhält danach 5560, alle per adb get-serialno bestätigt. Kaltstart unter Last über drei Minuten, Bootlimit auf zehn Minuten erhöht. Freier Platz wird ohne Zeitlimit abgewartet. Gradle assembleDebug testDebugUnitTest spotlessCheck lint grün, 3 Pooltests, 5 Codex- und 7 Claude-Hooktests sowie 220 Lexikon-Tests mit lokalem jsonschema grün. DoD 4 entfällt, keine App-UI geändert. Manuelles Merge wegen Agentenanweisungen.

### Review SG-124 (Projektmanager, 2026-12-29)

Geprüft: sg-124-emulatoren, Stand ff88aac

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | blockiert |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok – Gradle mit allen vier Prüfungen erfolgreich, 3 Pooltests, 12 Hooktests und 220 Lexikontests grün |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | entfällt |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt – vor PR, kein low-risk wegen AGENTS.md und CLAUDE.md |
| K13 Code-Qualität und Korrektheit (nur lokal) | blockiert |

Blockierend:
- K2/K13: Bei hartem Abbruch allein des Python-Wrappers während einer Geräteprüfung gibt Windows dessen Sperrsocket frei. Das über `subprocess.call` gestartete Prüfskript kann weiterlaufen. Die nächste Sitzung übernimmt denselben Port und startet dort ein neues Gerät. Führt das alte Skript nach einer Pause weitere ADB-Befehle aus, treffen diese wegen derselben `ANDROID_SERIAL` die neue Sitzung. Damit ist die Exklusivität aus AC 1 verletzt (`tools/emulator/pool.py`, Funktionen `reserve`, `start` und `run`). Die Lebensdauer des Prüfprozesses samt Kindern an die Reservierung koppeln und einen Abbruch mit noch aktivem Prüfbefehl testen. Der bisherige Abbruchtest beendet nur einen Prozess ohne Kind.

Hinweise:
- K4: Der reale Lauf bestätigt die reguläre Übergabe an Sitzung drei nach belegten Plätzen 5560 und 5562 (`build/sg124-pool.log`, Zeilen 1–9, 234–235, 252 und 367).

REVIEW-ERGEBNIS: BLOCKIERT

Nachbesserung: Windows-Jobobjekt mit KILL_ON_JOB_CLOSE vor dem Start der Kindprozesse, gemeinsamer ADB-Server vorab gestartet. Neuer Test beendet den Besitzer bei aktivem Kindprozess und prüft das Schließen der geerbten Pipe. Alle vier Pooltests bestanden.

### Review SG-124 (Projektmanager, 2026-12-29)

Geprüft: sg-124-emulatoren, Stand e3410d8

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok – drei Commits zu SG-124 seit d8eb86a |
| K2 Akzeptanzkriterien erfüllt | ok – zwei Geräte, wartende dritte Sitzung, Freigabe und Abbruch getestet |
| K3 Definition of Done | ok – DoD 4 begründet entfallen |
| K4 Build, Tests, Stil | ok – assembleDebug, testDebugUnitTest, spotlessCheck, lint, 4 Pooltests, 12 Hooktests und 220 Lexikontests grün |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok – separates Python-Werkzeug ohne App-Änderung |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok – Pool, Tests, Anleitungen und Task |
| K9 Task-Dokumentation | ok – Done, Zuständigkeit, Plan, Nachbesserung und Zusammenfassung vorhanden |
| K10 Folge-Tasks | entfällt |
| K11 Datenschutz, Secrets, Sicherheit | ok – Diff und Commit-Nachrichten unauffällig |
| K12 PR-Beschreibung und Label | entfällt – vor PR, kein low-risk wegen AGENTS.md und CLAUDE.md |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok – Windows-Jobobjekt bindet Kindprozesse an den Besitzer, Abbruchtest mit aktivem Kind bestanden |

Blockierend:
- keine

Hinweise:
- K4: Der erste reale Lauf belegt die Übergabe an Sitzung drei (`build/sg124-pool.log`, Zeilen 1–9, 234–235, 252 und 367). Zum Zeitpunkt der Nachprüfung lief die Wiederholung mit dem Jobobjekt noch.

REVIEW-ERGEBNIS: BESTANDEN

Wiederholung mit Jobobjekt bestanden. Beide Geräte gleichzeitig belegt, dritte Sitzung wartet und übernimmt 5560. Alle drei Seriennummern durch adb bestätigt.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Jede Sitzung reserviert einen von zwei Emulatoren für einen Prozess. Bei Vollbelegung wartet sie, beim Ende wird der Platz frei.
<!-- SECTION:FINAL_SUMMARY:END -->
