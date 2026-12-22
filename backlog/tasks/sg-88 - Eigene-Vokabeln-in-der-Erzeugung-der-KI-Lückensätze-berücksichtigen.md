---
id: SG-88
title: Eigene Vokabeln in der Erzeugung der KI-Lückensätze berücksichtigen
status: Done
assignee:
  - '@codex'
created_date: '2026-12-22T11:18:16Z'
updated_date: '2026-12-22T12:48:56Z'
labels:
  - ki
dependencies:
  - SG-78
ordinal: 77000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die Hintergrund-Erzeugung aus SG-78 nimmt nur Einträge des Lexikons als Kandidaten (doc-12 I4.2). Eigene Wörter aus personal.db zählen weder als Kandidaten noch zum bekannten Wortschatz der Anfrage (I5), und der Formabgleich (I7.3) kennt sie nicht. Sobald eigene Vokabeln trainiert werden, sollen sie wie Lexikon-Einträge behandelt werden.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Trainierte eigene Wörter sind Kandidaten nach doc-12 I4.2 und stehen im bekannten Wortschatz der Anfrage
- [x] #2 Der Formabgleich erkennt eigene Wörter samt Formen als bekannt
- [x] #3 Tests mit dem Fake decken eigene Wörter in Kandidaten, Anfrage und Prüfung ab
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
1. Entscheidung des Entwicklers zur automatischen Übermittlung für KI-Lückensätze in E16, E20 und I5 festhalten. 2. Trainierte eigene Einträge und Formen im GapSentenceGenerator für Auswahl, Anfrage und FormIndex ergänzen. SG-80 bearbeitet separat die freigeschalteten Einheiten. 3. Fake-Tests für Ziel, Wortschatz und Prüfung sowie Projektprüfungen und Review.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Entscheidung des Entwicklers vom 22.12.2026 zur bisherigen Sperre in doc-3 E20 und doc-12 I5: Bekannte eigene Wörter dürfen für KI-Lückensätze automatisch übermittelt werden. Die Bestätigung für die Eingabehilfe (SG-86) bleibt bestehen. SG-80 bearbeitet im selben Generator die Einheiten, SG-88 die Wortdaten. Eigene Beispiele durchlaufen trainingEntry wie im Training (doc-4 R2). Der erweiterte FormIndex gilt für die KI-Antwort. Zielwörter haben Vorrang, ungerankte eigene Wörter folgen im übrigen Wortschatz nach dem Lexikon.

Gradle BUILD SUCCESSFUL für assembleDebug, testDebugUnitTest, spotlessCheck und lint. PowerShell wertet eine Robolectric-Warnung zu System.load als stderr. Alle 13 Generatortests grün, darunter der Fake-Test mit eigenem Ziel und Beispielsatz, bekanntem Adjektiv in gebeugter Form und Ablehnung eines unbekannten Worts. DoD 4 entfällt ohne UI-Änderung. Diff auf private Angaben und Secrets geprüft.

### Review SG-88 (Projektmanager, 2026-12-22)

Geprüft: sg-88-ki-vokabeln, Stand 4e4bf1b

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
- keine

Hinweise:
- K1/K8/K9: Ein Commit ab c6b2eac, sauberer Worktree, Task vollständig dokumentiert.
- K2/K5/K13: Der Fake-Test prüft das eigene Ziel mit Beispielsatz, die bekannte Form „bonita“ und die Ablehnung von „azul“. Der Generator trennt die Prüfung eigener Beispiele nach R2 vom erweiterten Formabgleich der KI-Antwort.
- K3/K4: Lokaler Nachweis für assembleDebug, testDebugUnitTest, spotlessCheck und lint mit BUILD SUCCESSFUL. XML-Bericht mit 13 erfolgreichen Generatortests. Ohne UI-Änderung entfällt der Emulator.
- K6/K7/K11: Zugriff über TrainingVocabulary und AiService. Die automatische Übermittlung bekannter eigener Wörter für Lückensätze entspricht der dokumentierten Entscheidung in E16, E20 und I5. Keine privaten Daten oder Secrets im Diff.
- K12: Vor dem PR geprüft. Kein low-risk, da CHANGELOG.md außerhalb der erlaubten Pfade liegt.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die Hintergrund-Erzeugung berücksichtigt trainierte eigene spanische Wörter als Ziele und im bekannten Wortschatz. Der Formabgleich nutzt auch ihre Formen. Automatische Übermittlung nach Entscheidung des Entwicklers in E16, E20, I5 und Änderungsverlauf dokumentiert. Build, Unit-Tests, Stil und Lint erfolgreich.
<!-- SECTION:FINAL_SUMMARY:END -->
