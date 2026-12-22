---
id: SG-76
title: 'Eigene Vokabeln eingeben: im Lexikon suchen und fehlende ergänzen (Konzept)'
status: Done
assignee:
  - '@codex'
created_date: '2026-12-21T18:37:41Z'
updated_date: '2026-12-22T07:42:16Z'
labels: []
dependencies: []
priority: medium
type: spike
ordinal: 65000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Wunsch des Entwicklers: Als Nutzer möchte ich Vokabeln von Hand eingeben, sehen, ob sie schon im Lexikon sind, und sie ergänzen, wenn nicht. Das passt z. B. beim Arbeiten mit einem Arbeitsbuch.

Warum zuerst ein Konzept: Der Wunsch berührt mehrere Grundentscheidungen.
- doc-2 Punkt 8 und doc-3 setzen auf automatische Wortauswahl ohne manuelle Pflege. Eigene Vokabeln wären eine bewusste Ergänzung dazu.
- Die Lexikon-DB ist schreibgeschützt und wird bei Updates komplett ersetzt; die Lerner-DB speichert keine Lexikon-Inhalte, nur Eintrags-IDs (CLAUDE.md, doc-3). Eigene Einträge brauchen also einen eigenen Ort und eigene stabile IDs, die ein Lexikon-Update überstehen.
- Ein Eintrag braucht mehr als Wort und Bedeutung (Wortart, Genus, Formen, Beispielsätze, Kennzeichnung für Grammatik-Einheiten, doc-7). Wer liefert das: Eingabe von Hand, die KI-Anbindung aus SG-74 auf dem Gerät oder das Lexikon-Werkzeug beim nächsten Build?

Zu entscheiden:
- Suche: wie Eingaben gegen das Lexikon gesucht werden (Grundform und gebeugte Formen, Akzente, Deutsch nach Spanisch), und was bei einem Treffer passiert (z. B. Wort sofort ins Training holen, auch wenn es nach Häufigkeit erst später käme).
- Ablage eigener Einträge (z. B. eigene Tabelle in der Lerner-DB als Ausnahme von der Regel, eigene dritte DB oder Übernahme ins private Lexikon beim nächsten Build mit späterem Abgleich der IDs) und wie sie Backup und Lexikon-Updates überstehen.
- Welche Felder Pflicht sind, wie sie entstehen und wie sie geprüft werden; welche Übungsstufen für eigene Einträge möglich sind, wenn Formen oder Sätze fehlen.
- Einordnung in Sitzungsplanung und Dosierung (doc-8): zählen eigene Wörter zu den neuen Wörtern pro Tag oder kommen sie zusätzlich.

Nur Spanisch.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Entschieden ist, wie die Suche im Lexikon funktioniert und was bei einem Treffer passiert
- [x] #2 Entschieden ist, wo eigene Einträge liegen, welche stabilen IDs sie bekommen und wie sie Lexikon-Updates und Backup überstehen; die Abweichung von doc-2 Punkt 8 und den DB-Regeln aus doc-3 ist begründet
- [x] #3 Entschieden ist, welche Felder ein eigener Eintrag braucht, wer sie liefert (Hand, KI aus SG-74 oder Lexikon-Werkzeug) und welche Übungen damit möglich sind
- [x] #4 Entschieden ist, wie eigene Wörter in Sitzungsplanung und Dosierung (doc-8) eingehen
- [x] #5 Das Ergebnis steht in den Konzept-Dokumenten (doc-3, ggf. doc-4/doc-8); die Umsetzung ist als Folge-Task(s) angelegt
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
Bestehende Regeln und Datenmodell prüfen, Suche, Ablage, Übungen und Dosierung abstimmen, Entscheidungen dokumentieren und freigegebene Folgeaufgaben anlegen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Mit dem Entwickler abgestimmt einschließlich optionaler KI und vier Folgeaufgaben. SG-83 bis SG-86 auf main angelegt (07b5655). E20 ergänzt E7/E9/E16 nach dem MVP. Der aktuelle Stand sichert nur Lernerdaten. R2 erlaubt bereits Endstufe 3 ohne Satz. Gradle assembleDebug, testDebugUnitTest, spotlessCheck und lint mit Testlexikon erfolgreich. Hook-Tests grün. Lexikon-Tests nach isolierter Installation des fehlenden jsonschema 4.26.0 grün. DoD 4 entfällt bei reinem Konzept ohne UI. Diff auf private Angaben geprüft.

### Review SG-76 (Projektmanager, 2026-12-22)

Geprüft: sg-76-eigene-vokabeln, Stand 9214c6d

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok – Branch und einziger Commit seit e600a0f gehören zu SG-76 |
| K2 Akzeptanzkriterien erfüllt | ok – AC 1–5 durch doc-3 E20, doc-4 R2, doc-8 S4 und SG-83 bis SG-86 belegt |
| K3 Definition of Done | ok – DoD 1–3 und 5–6 abgehakt, 4 ohne UI begründet entfallen |
| K4 Build, Tests, Stil | entfällt – reine Dokumentation. Zusätzlich belegte erfolgreiche Gradle-Prüfungen, 201 Lexikon- und 12 Hook-Tests |
| K5 Tests für Fachlogik | entfällt – keine Änderung an Fachlogik |
| K6 Architekturregeln | ok – getrennte dauerhafte Daten, stabile IDs, echte Migrationen und optionale KI über core.ai nach dem MVP |
| K7 Konsistenz mit Konzept-Dokumenten | ok – doc-2 Punkt 8 und E20 begründen die Ergänzung, R2 und S4 regeln Übungen und Dosierung |
| K8 Kein Scope Creep | ok – vier Konzeptdokumente und Task-Datei |
| K9 Task-Dokumentation | ok – Done, @codex, Plan, Notizen und Abschluss vollständig |
| K10 Folge-Tasks | ok – SG-83 bis SG-86 auf main nachgewiesen |
| K11 Datenschutz, Secrets, Sicherheit | ok – vollständiger Diff und Commit-Nachricht ohne private Angaben, Secrets oder Fremddaten |
| K12 PR-Beschreibung und Label | entfällt – vor PR-Erstellung. Nur zulässige Backlog-Pfade, keine Hinweise mit Entscheidungsbedarf. Nach Ablage des Reviews für low-risk geeignet |
| K13 Code-Qualität und Korrektheit (nur lokal) | entfällt – kein Programmcode |

Blockierend:
keine

Hinweise:
keine

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Offline-Suche, private Einträge mit gesicherten UUIDs, bestätigte KI-Vorschläge und Vormerkungen im bestehenden Budget sind in doc-2, doc-3 E20, doc-4 R2 und doc-8 S4 festgelegt. Umsetzung in SG-83 bis SG-86.
<!-- SECTION:FINAL_SUMMARY:END -->
