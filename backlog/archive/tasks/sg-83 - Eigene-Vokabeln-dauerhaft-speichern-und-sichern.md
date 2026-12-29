---
id: SG-83
title: Eigene Vokabeln dauerhaft speichern und sichern
status: Done
assignee:
  - '@codex'
created_date: '2026-12-22T07:34:08Z'
updated_date: '2026-12-22T08:15:28Z'
labels: []
dependencies: []
priority: medium
type: feature
ordinal: 72000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Privates Room-Repository neben dem ausgelieferten Lexikon einführen. E7 und E9 für eigene Inhalte ergänzen. Grundlage ist SG-76, doc-3 E20. Nur Spanisch.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Stabile UUIDs, beide Quellen und fehlende Verweise sind bei Update und Wiederherstellung getestet
- [x] #2 Backup enthält private DB samt WAL und Lernerdaten, keine Caches oder Keys
- [x] #3 Migrationen, Dubletten und Validierung nach E20 sind getestet, Architekturregeln sind nachgezogen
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
1. Eigenes spanisches Eingabemodell ohne Rang, Normalisierung und Validierung nach E20 testen. 2. personal.db mit UUIDv4 und Repository für beide Quellen, Korrekturen und fehlende IDs ergänzen. 3. Vormerkungen per Migration in learner.db speichern. Backup-Regeln, E7, E9 und Architektur aktualisieren. 4. Wiederherstellung, Dubletten und Migrationen mit Room testen, Projektprüfungen und Review durchführen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Room speichert eigene spanische Wörter mit UUIDv4 in personal.db v1. Lerner-Migration 4 auf 5 ergänzt ausschließlich eindeutige Vormerkungen in Reihenfolge. Die getrennten Schreibvorgänge erhalten Inhalte auch bei einem Abbruch. Fehlende IDs werden gesondert zurückgegeben und bleiben erhalten. Korrekturen behalten die normalisierte Hauptbedeutung, für eine andere Bedeutung ist ein neuer Eintrag erforderlich. SG-84 übernimmt Formular und Sicherungshinweis, SG-85 die Trainingsauswahl. DoD 4 entfällt ohne UI. Gradle assembleDebug, testDebugUnitTest (554 grün), spotlessCheck und lint erfolgreich. Lexikon-Tests 201, Claude-Hooks 7, Codex-Hooks 5 grün. Backup per XML-Prüfung und simulierte Teilsicherung mit Room getestet, kein echter Cloud-Transfer. Offen sind doc-3 E7 und E9 wegen der Windows-Längenbegrenzung von doc update sowie Abschluss und Review.

### Review SG-83 (Projektmanager, 2026-12-22)

Geprüft: sg-83-private-vokabeln, Stand c166995

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok – einziger Commit seit 740735e gehört zu SG-83 |
| K2 Akzeptanzkriterien erfüllt | blockiert – AC 1 und 2 belegt, AC 3 noch unvollständig |
| K3 Definition of Done | blockiert |
| K4 Build, Tests, Stil | ok – assembleDebug, testDebugUnitTest (554), spotlessCheck und lint erfolgreich laut Prüfprotokoll und Task-Notizen |
| K5 Tests für Fachlogik | Hinweis |
| K6 Architekturregeln | ok – getrennte Datenbanken, additive Migration 4 auf 5, keine Android-Abhängigkeit im Modell |
| K7 Konsistenz mit Konzept-Dokumenten | blockiert |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | blockiert |
| K10 Folge-Tasks | ok – SG-84 und SG-85 genannt |
| K11 Datenschutz, Secrets, Sicherheit | ok – keine vertraulichen Inhalte im Diff, Backup auf beide dauerhaften Datenbanken samt WAL beschränkt |
| K12 PR-Beschreibung und Label | entfällt – kein PR, low-risk wegen CLAUDE.md und app/schemas ausgeschlossen |
| K13 Code-Qualität und Korrektheit (nur lokal) | blockiert |

Blockierend:
- K2: AC 3 ist begründet offen. Die Validierung lässt unzulässige Kombinationen zu und die in der Task-Beschreibung geforderten Änderungen an E7 und E9 fehlen noch (siehe K7 und K13).
- K3: DoD 5 und 6 sind offen. DoD 4 entfällt laut Notizen nachvollziehbar.
- K7: doc-3 E7 nennt weiterhin zwei Datenbanken, E9 ausschließlich die Lerner-DB samt WAL. Die neuen Backup-Regeln und die private Datenbank entsprechen E20, müssen aber wie geplant auch in E7 und E9 dokumentiert werden.
- K9: SG-83 steht auf In Progress und hat keine Final Summary.
- K13: `VocabularyRepository.kt`, Methode `save`, Zeilen 92–96 und 115–118, prüft bei Korrekturen nur die deutsche Hauptbedeutung. Ein Wechsel von `castillo` zu `cerradura` bei unverändertem `das Schloss` überschreibt im leeren Lexikon den alten Eintrag unter derselben UUID und ordnet damit den Lernstand einem anderen Wort zu. E20 verlangt für einen Bedeutungswechsel einen neuen Eintrag. Den Wechsel der Identität von einer Korrektur abgrenzen und den Fall testen.
- K13: `PersonalWord.kt`, Zeilen 49–51, prüft bei Formen nur Zelleneindeutigkeit und Leerwerte. Das Nomen `casa` mit `FormCell("pres.1sg", "hablo", emptySet())` wird akzeptiert und gespeichert. Die Prüfung unzulässiger Feldkombinationen nach E20 muss auch benannte Formen berücksichtigen.

Hinweise:
- K5: `VocabularyRepositoryTest` prüft den Wechsel der deutschen Hauptbedeutung, jedoch keinen Wechsel des spanischen Wortes bei gleicher deutscher Aufgabe. `PersonalWordTest` deckt doppelte Zellennamen ab, aber keine fachlich unzulässige Zelle.
- K13: `VocabularyRepository.kt`, Zeilen 84–94, lädt bei jedem Speichern sämtliche spanischen Einträge samt Beispielen seitenweise und anschließend alle privaten Inhalte. Für die Dublettenprüfung reichen die Vergleichsfelder und Hinweise. Eine schmalere Abfrage würde Speicherbedarf und Laufzeit reduzieren.

REVIEW-ERGEBNIS: BLOCKIERT

Nach Review c166995: Korrekturen verlangen die gleiche normalisierte Grundform, Wortart und Hauptbedeutung. Andere Identitäten werden neu angelegt. Zellen je Wortart nach G15.1 geprüft. Dublettenprüfung beider Quellen lädt nur Vergleichsfelder und Hinweise. Regressionstests für Schloss, unpassende Formen und schmale Lexikonabfrage ergänzt. Erneut Gradle assembleDebug testDebugUnitTest (557 grün) spotlessCheck lint erfolgreich. Diff geprüft. E7 und E9 noch ausstehend.

### Review SG-83 (Projektmanager, 2026-12-22)

Geprüft: sg-83-private-vokabeln, Stand 39bc21b

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok – beide Commits seit 740735e gehören zu SG-83 |
| K2 Akzeptanzkriterien erfüllt | blockiert – AC 1 und 2 belegt, AC 3 noch offen |
| K3 Definition of Done | blockiert |
| K4 Build, Tests, Stil | ok – assembleDebug, testDebugUnitTest (557), spotlessCheck und lint laut Prüfprotokoll erfolgreich |
| K5 Tests für Fachlogik | ok – Regressionstests für Identität, Formzellen und Lexikonabfrage ergänzt |
| K6 Architekturregeln | ok – getrennte Datenbanken und additive Migration |
| K7 Konsistenz mit Konzept-Dokumenten | blockiert |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | blockiert |
| K10 Folge-Tasks | ok – SG-84 und SG-85 genannt |
| K11 Datenschutz, Secrets, Sicherheit | ok – keine vertraulichen Inhalte im Diff, Backup auf beide dauerhaften Datenbanken samt WAL beschränkt |
| K12 PR-Beschreibung und Label | entfällt – kein PR, low-risk wegen CLAUDE.md und app/schemas ausgeschlossen |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok – `VocabularyRepository.save` schützt die Wortidentität und nutzt schmale Abfragen. `PersonalWord.validCell` prüft die Wortart. Beide bisherigen Blocker behoben |

Blockierend:
- K2: AC 3 bleibt wegen der ausstehenden Architektur-Dokumentation offen (Task-Notizen).
- K3: DoD 5 steht noch aus. DoD 4 entfällt nachvollziehbar.
- K7: doc-3 E7 nennt weiterhin zwei Datenbanken und E9 ausschließlich die Lerner-DB samt WAL. Die Ergänzungen gemäß E20 fehlen.
- K9: SG-83 steht auf In Progress, die Final Summary fehlt.

Hinweise:
- keine

REVIEW-ERGEBNIS: BLOCKIERT

E7 und E9 mit Zustimmung des Entwicklers direkt in doc-3 aktualisiert. Eigene Inhalte müssen Lexikonwechsel überstehen und zusammen mit dem Lernstand gesichert werden. Die getrennten Dateien können aus unterschiedlichen Sicherungsständen stammen. Seit dem geprüften Code in 39bc21b nur Dokumentation geändert.

### Review SG-83 (Projektmanager, 2026-12-22)

Geprüft: sg-83-private-vokabeln, Stand 0d7f051

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok – alle vier Commits seit 740735e gehören zu SG-83 |
| K2 Akzeptanzkriterien erfüllt | ok – alle drei Kriterien abgehakt und durch Tests sowie Dokumentation belegt |
| K3 Definition of Done | ok – Emulatorprüfung entfällt begründet ohne UI-Änderung |
| K4 Build, Tests, Stil | ok – assembleDebug, testDebugUnitTest (557), spotlessCheck, lint sowie 201 Lexikon- und 12 Hook-Tests erfolgreich laut Prüfnachweisen |
| K5 Tests für Fachlogik | ok – einschließlich Regressionstests für Wortidentität und Formzellen |
| K6 Architekturregeln | ok – getrennte Datenbanken, versionierte Schemata und additive Migration |
| K7 Konsistenz mit Konzept-Dokumenten | ok – E7 und E9 aktualisiert und mit E20 vereinbar |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok – Done, Assignee, Plan, Notizen und Abschluss vollständig |
| K10 Folge-Tasks | ok – SG-84 und SG-85 genannt |
| K11 Datenschutz, Secrets, Sicherheit | ok – keine vertraulichen Inhalte im Diff, Sicherung auf beide dauerhaften Datenbanken samt WAL beschränkt |
| K12 PR-Beschreibung und Label | entfällt – noch kein PR, low-risk wegen CLAUDE.md und app/schemas ausgeschlossen |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok – bisherige Befunde behoben, seit dem geprüften Code in 39bc21b ausschließlich Dokumentation geändert |

Blockierend:
- keine

Hinweise:
- keine

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Eigene spanische Vokabeln und Vormerkungen sind getrennt und dauerhaft gespeichert. Die Migration erhält den Lernstand. Tests prüfen beide Quellen, fehlende IDs, Dubletten, Wortidentität, Formen und die Sicherungsregeln. 557 JVM-Tests, 201 Lexikon-Tests, 12 Hook-Tests, Build, Spotless und Lint erfolgreich. Formular und Trainingsintegration folgen in SG-84 und SG-85.
<!-- SECTION:FINAL_SUMMARY:END -->
