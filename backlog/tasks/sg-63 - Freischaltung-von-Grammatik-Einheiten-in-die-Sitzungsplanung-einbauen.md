---
id: SG-63
title: Freischaltung von Grammatik-Einheiten in die Sitzungsplanung einbauen
status: Done
assignee:
  - '@codex'
created_date: '2026-12-18T07:04:36Z'
updated_date: '2026-12-21T10:44:36Z'
labels:
  - lernlogik
milestone: m-2
dependencies:
  - SG-62
documentation:
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
priority: high
type: feature
ordinal: 46200
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Nach doc-11 G13: nächste Einheit nach Progression, Voraussetzungen angekommen und Stoff vorhanden; Bedingungen für eine neue Einheit (zuletzt freigeschaltete angekommen, Trefferquote, Überlast, Tageslimit), Anlaufphase, Checks außerhalb des Limits, Position der Einführungskarte, Kontakte einer neuen Einheit, fällige Einheiten in den Wiederholungen, geschätzte Dauer, Zusammenfassung und Sitzungsdaten.

Grundvorrat (SG-66, doc-11 G13.2, G11.2): Beim Zählen des Stoffs einer Einheit gelten ihre eigenen Sätze je Einheit auch dann als sichtbar, wenn sie nur zusätzlich den Grundvorrat (es.verb.ser, es.praes.ar) voraussetzen. Ohne diese Ausnahme hätte es.satz.aussage keinen Stoff und ließe sich nie freischalten. Den Grundvorrat liefert die Umsetzung aus SG-62.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Auswahl der nächsten Einheit und die Bedingungen aus doc-11 G13.1 bis G13.3 sind in core.session umgesetzt und mit JVM-Unit-Tests abgedeckt
- [x] #2 Einheiten sind in Planung, Wiederholung nach falsch und Vorziehen eingebaut (doc-11 G13.4, doc-8 S2, S5, S7) und getestet
- [x] #3 Die Konfigurationswerte aus doc-11 G17 für core.session stehen in SessionRules, sessionRulesVersion ist erhöht, Sitzungsdaten und Zusammenfassung sind ergänzt
- [x] #4 Die Zählung des Stoffs berücksichtigt die Ausnahme für den Grundvorrat (doc-11 G13.2); ein Test zeigt, dass die erste Einheit der Progression ohne freigeschaltete Einheit freischaltbar ist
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
1. Regeln aus doc-11 G13/G17 und doc-8 mit SessionStarter und Planer abgleichen. 2. Freischaltung, Grundvorrat, Tageslimit und getrennte Wort- und Einheitenzählung mit JVM-Tests umsetzen. 3. Wiederholungen, Vorziehen, Dauer, Sitzungsdaten und Zusammenfassung integrieren und SessionRules versionieren. 4. Projektprüfungen, unabhängiges Review und PR.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Hinweis aus dem Review von SG-61 (K13): SessionStarter.planningInput (answeredToday) und SessionStarter.isNewWordOfTheDay (stageBefore == null) unterscheiden noch nicht zwischen Antworten zu Wörtern und zu Einheiten. Check-Antworten haben stageBefore = null und würden als neues Wort des Tages zählen; eine Antwort zu einer Einheit mit entryId würde das Wort vom Vorziehen ausschließen. Beim Einbau der Einheiten nach unitId == null bzw. nach Anlass filtern.

G13 und G17 in core.session, sessionRulesVersion 2. Die bestehende SentenceVisibility berücksichtigt den Grundvorrat nur für eigene Sätze. Formzellen mit weiteren gesperrten Einheiten zählen nicht. Ein bestandener Check prüft Voraussetzungen und Stoff erneut. SessionStarter.isLaterLearningDay dient UnitAnswerRecorder als Callback. Die drei Ist-Zähler kommen über die additive Room-Migration 3 auf 4 mit Standardwert 0. Bei Prozessabbruch rekonstruiert der Starter die Zahlen aus Freischaltungen und entschiedenen Checks unter der bestehenden Annahme einer laufenden Sitzung. DoD 4 entfällt, da die sichtbare Oberfläche unverändert bleibt. Das Worttraining fordert bis SG-64/65 explizit nur Wörter an, da es sonst eine Einheit als Wort nachschlagen würde. SG-64/65 verbinden die Karten und Übungen mit UnitAnswerRecorder, onIntroduction und der gemeinsamen Zusammenfassung. Kein low-risk wegen app/schemas. assembleDebug, testDebugUnitTest einschließlich Migrationen, spotlessCheck, lint, beide Hook-Suiten und Lexikon-Tests grün (jsonschema gemäß requirements im lokalen Build-Ordner).

### Review SG-63 (Projektmanager, 2026-12-21)

Geprüft: sg-63-grammatik-planung, Stand 99ec8e8

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | blockiert |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | blockiert |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | blockiert |

Blockierend:
- K2, K7, K13: Nach einem bestandenen Check fehlen bei der Stoffprüfung die in derselben Sitzung regulär freigeschalteten Einheiten. Beispiel in der Anlaufphase mit zwei Karten A und B. Der Lernende wählt bei A „Verstanden, üben“ und besteht den Check für B. Die nächste Einheit C hat bereits erfüllte Voraussetzungen und genügend Sätze. Eine für die Mindestzahl bekannter Wörter benötigte Formzelle von C setzt zusätzlich A voraus. Obwohl A jetzt freigeschaltet ist, überspringt der Planer C. `TrainingSession.onIntroduction` führt nur `passed` an `UnitPlanning.candidates` weiter. Dort entsteht `available` aus dem Stand beim Sitzungsstart und `passed`. Reguläre Freischaltungen fehlen. Die Sichtbarkeit muss alle inzwischen freigeschalteten Einheiten berücksichtigen, die Prüfung der angekommenen Voraussetzungen weiterhin nur die angekommenen und per Check bestandenen Einheiten. Einen Regressionstest mit regulärer Einführung und anschließendem Check ergänzen (AC 1, doc-11 G9.3, G13.1–G13.3).

Hinweise:
- K4: Die vorgelegten Ergebnisse für Build, 486 JVM-Tests, Spotless, Lint, beide Hook-Suiten und Lexikon-Tests sind grün. Die unveränderte Wortansicht und die ausstehende Anbindung durch SG-64/65 sind dokumentiert.
- K12: Vor PR geprüft. Wegen der Schemaänderung unter `app/schemas/` ist der Verzicht auf `low-risk` richtig.

REVIEW-ERGEBNIS: BLOCKIERT

Nachbesserung zum ersten Review: TrainingSession führt reguläre Freischaltungen getrennt von bestandenen Checks. Beim Nachrücken werden beide für sichtbare Formen und Sätze berücksichtigt, nur bestandene Checks ergänzen die angekommenen Voraussetzungen. Regressionstest mit zwei Einführungskarten und anschließendem Nachrücken sowie alle vier Gradle-Prüfungen grün.

### Review SG-63 (Projektmanager, 2026-12-21)

Geprüft: sg-63-grammatik-planung, Stand 878a264

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok |

Blockierend:

keine

Hinweise:
- K2, K7, K13: Der frühere Blocker ist behoben. `TrainingSession` erfasst regulär eingeführte Einheiten getrennt von bestandenen Checks. `UnitPlanning.candidates` berücksichtigt beide für die Sichtbarkeit. Für angekommene Voraussetzungen zählen weiterhin nur bereits angekommene Einheiten und bestandene Checks. Der neue Regressionstest prüft beide Bedingungen gemeinsam.
- K4: Build, 487 JVM-Tests, Spotless und Lint sind für den korrigierten Stand grün. Die unveränderten Hook- und Lexikon-Suiten waren zuvor grün.
- K6: Die additive Room-Migration von Schema 3 auf 4 erhält die bestehenden Sitzungsdaten und setzt die drei neuen Zähler für frühere Sitzungen auf null.
- K12: Vor PR geprüft. Wegen der Änderung unter `app/schemas/` bleibt der PR ohne `low-risk`.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die Sitzungsplanung berücksichtigt Grammatik mit Progression, Material, Anlaufphase, Trefferquote und Tageslimits. Einheiten teilen Zeitbudget und Risikosortierung mit Wörtern und erhalten eigene Kontakte, Checks, Zusammenfassung und persistente Zähler. Tests sichern die erste Freischaltung, Grenzen, Nachrücken, Wiederholungen und die Trennung von Wort- und Einheitenantworten ab.
<!-- SECTION:FINAL_SUMMARY:END -->
