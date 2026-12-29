---
id: SG-123
title: Grammatik-Seite zeigt den Lernstand je Thema
status: Done
assignee:
  - '@codex'
created_date: '2026-12-29T06:19:38Z'
updated_date: '2026-12-29T08:48:05Z'
labels: []
dependencies: []
documentation:
  - backlog/docs/konzept/doc-11
priority: medium
type: enhancement
ordinal: 122000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Rückmeldung aus der Nutzung (Person A): Bei Wörtern sieht man unter „Meine Wörter“, was schon sitzt (SG-50, SG-103). Bei der Grammatik zeigt die Seite „Grammatik“ nur die freigeschalteten Themen und ihre Regeln, nicht, wie weit ein Thema ist. Zudem ist unklar, wie viele Themen parallel geübt werden und warum am Anfang häufig neue dazukommen.

Hintergrund: Jedes Thema hat bereits einen Lernstand (Stufe auf der Leiter, FSRS-Wiederholungsplanung, Zeitpunkt „sitzt“, doc-11 G8). In der Hochlaufphase kommen bis zu 2 neue Themen pro Sitzung und 4 pro Tag dazu, bis 10 freigeschaltet sind; danach höchstens 1 pro Tag und nur, wenn das zuletzt neue sitzt; bei Trefferquote unter 80 % keines (SessionRules). Das soll für die Nutzer nachvollziehbar werden.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Die Seite „Grammatik“ zeigt je freigeschaltetem Thema, ob es sitzt oder noch geübt wird, und die aktuelle Stufe
- [x] #2 Je Thema ist erkennbar, wann es wieder dran ist (z. B. heute fällig oder Datum)
- [x] #3 Eine Übersicht nennt, wie viele Themen freigeschaltet sind und wie viele davon sitzen
- [x] #4 Ein kurzer Hinweistext erklärt in einfachen Worten, wann neue Themen dazukommen
- [x] #5 Logik für Status und Fälligkeit ist mit JVM-Unit-Tests abgedeckt
- [x] #6 Im Emulator geprüft (Screenshot unter captures/), CHANGELOG.md ergänzt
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
Bestehende Lernstände und Planungsregeln prüfen. Grammatikliste um Status, Stufe, Fälligkeit, Übersicht und Freischalthinweis ergänzen. JVM-Grenzfälle testen, Changelog aktualisieren, Projektprüfungen und Emulator mit Screenshot durchführen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Abweichung im Aufgabentext zu doc-11 G8 und UnitLadderPolicy: Für Sitzt zählt LearningStatus.MASTERED. Das einmalige Ankommen (settledAt) steuert die Freischaltung, auch nach bestandenem Check. Die Ansicht nutzt den Stand beim Öffnen, den exakten FSRS-Termin und die lokale Zeitzone.

assembleDebug, testDebugUnitTest, spotlessCheck, lint erfolgreich. Python-Tests für Lexikon (mit lokal installiertem jsonschema), Hooks und Emulatorpool bestanden. Android 35 mit synthetischen Testdaten: 2 freigeschaltet, davon 1 sitzt (Stufe 3, Datum und Uhrzeit), 1 in Übung (Stufe 1, jetzt fällig). Umlautfehler im ersten Durchlauf korrigiert und erneut geprüft. Nachweis lokal unter captures/sg-123/02-lernstand.png. Diff auf Datenschutz geprüft.

### Review SG-123 (Projektmanager, 2026-12-29)

Geprüft: sg-123-grammatik, Stand 75b2795

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok – Branch und einziger Commit seit 3830cd8 gehören zu SG-123 |
| K2 Akzeptanzkriterien erfüllt | ok – alle sechs belegt durch RulesScreen, JVM-Test, CHANGELOG.md und captures/sg-123/02-lernstand.png |
| K3 Definition of Done | ok – alle sechs Punkte abgehakt und nachgewiesen |
| K4 Build, Tests, Stil | ok – assembleDebug, testDebugUnitTest, spotlessCheck und lint laut captures/sg-123/final.log erfolgreich |
| K5 Tests für Fachlogik | ok – TrainingViewModelTest prüft Status und Zeitpunkte vor, auf und nach der Fälligkeit |
| K6 Architekturregeln | ok – bestehende Repositories, StateFlow und strings.xml, offline nutzbar |
| K7 Konsistenz mit Konzept-Dokumenten | ok – MASTERED und Ankommen gemäß doc-11 G8 und G13.3 getrennt |
| K8 Kein Scope Creep | ok – sechs unmittelbar zugehörige Dateien |
| K9 Task-Dokumentation | ok – Done, @codex, Plan, Entscheidungsnotiz und Abschluss vorhanden |
| K10 Folge-Tasks | entfällt – keine verschobenen Punkte |
| K11 Datenschutz, Secrets, Sicherheit | ok – Diff und Commit-Nachricht ohne private Daten, Secrets oder Fremdmaterial |
| K12 PR-Beschreibung und Label | entfällt – vor PR-Erstellung. low-risk zulässig nach Ablage dieses Reviews, keine Sperrlistentreffer oder Testlockerungen |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok – Zuordnung über Einheiten-ID, inklusive Fälligkeitsgrenze beim Öffnen, konsistente Zählung und weiterhin erreichbare Regelkarten |

Blockierend:
keine

Hinweise:
keine

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die Grammatikseite zeigt die Zahl der freigeschalteten und beherrschten Themen, je Thema Status, Stufe und nächsten Termin sowie einen Hinweis zur Freischaltung. Regelkarten bleiben erreichbar. JVM-Test für Status und Fälligkeitsgrenze ergänzt. Build, Tests, Stil, Lint und Emulator erfolgreich.
<!-- SECTION:FINAL_SUMMARY:END -->
