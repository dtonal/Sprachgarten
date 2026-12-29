---
id: SG-84
title: Vokabeln offline suchen und von Hand ergänzen
status: Done
assignee:
  - '@codex'
created_date: '2026-12-22T07:34:15Z'
updated_date: '2026-12-22T11:14:10Z'
labels: []
dependencies:
  - SG-83
priority: medium
type: feature
ordinal: 73000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Beide Quellen durchsuchen und Treffer oder neue Wörter für das Training vormerken. Grundlage ist SG-76, doc-3 E20. Nur Spanisch.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Suche nach Formen, Akzenten und deutschen Bedeutungen ist getestet
- [x] #2 Pflichtfelder, Mehrdeutigkeit und Dubletten werden offline geprüft
- [x] #3 Vormerken und Zurücknehmen ohne Lernstandsverlust sind im Emulator geprüft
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
1. Offline-Suche für beide spanischen Quellen nach E20 implementieren und Rangfolge, Formen und Akzente testen. 2. Treffer mit Lernstatus und Vormerkung sowie Formular mit Validierung, Dublettenprüfung und Sicherungshinweis integrieren. 3. Vormerken und Zurücknehmen im Emulator prüfen, Projektprüfungen und Review durchführen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
E20 über aktives spanisches Lexikon und private Einträge. Separate Suche ohne Änderung an der Antwortbewertung. Lernstatus wird nur gelesen. Formular nutzt die Validierung und Dublettenprüfung aus SG-83. Bei gleicher deutscher Aufgabe neuen Hinweis verlangen. Offline im Emulator mit Testlexikon geprüft, da das lokal konfigurierte Asset noch Schema 3 statt 4 hat und beim Start scheitert. Nur im Worktree auf Testlexikon umgestellt. Screenshots unter captures/sg-84, 01b bis 03 casa vormerken und zurücknehmen, 04 bis 06 remar speichern und Vormerkung zurücknehmen, 07 bis 09 ser nach einer Übung weiterhin im Training während estar vorgemerkt und wieder zurückgenommen wird. Gradle assembleDebug, testDebugUnitTest (559), spotlessCheck und lint grün. 201 Lexikon-Tests mit isoliertem jsonschema sowie 7 Claude- und 5 Codex-Hook-Tests grün. Diff geprüft. SG-85 übernimmt die Einplanung, SG-86 die optionale KI.

### Review SG-84 (Projektmanager, 2026-12-22)

Geprüft: sg-84-vokabelsuche, Stand 73d029c

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok – einziger Commit seit 1736866 gehört zu SG-84 |
| K2 Akzeptanzkriterien erfüllt | ok – Suchtests, lokale Validierung mit SG-83 und Emulator-Nachweise zu beiden Quellen und Lernstand |
| K3 Definition of Done | ok – alle sechs Punkte abgehakt, Screenshots 01b bis 09 im Worktree vorhanden |
| K4 Build, Tests, Stil | ok – laut Prüfprotokoll assembleDebug, testDebugUnitTest (559), spotlessCheck und lint erfolgreich, 201 Lexikon- und 12 Hook-Tests grün |
| K5 Tests für Fachlogik | ok – VocabularySearchTest prüft Rangfolge, Unicode, Akzente, Formen, Artikel, Varianten und deutsche Bedeutungen |
| K6 Architekturregeln | ok – Suchlogik ohne Android-Abhängigkeit, getrennte Datenbanken, Sprachzugriff über lang.api, UI-Texte in Ressourcen |
| K7 Konsistenz mit Konzept-Dokumenten | ok – E20 einschließlich Sicherungshinweis, Überschneidungen und unverändertem Lernstatus berücksichtigt |
| K8 Kein Scope Creep | ok – Suche, manuelle Eingabe, Vormerkungen und zugehörige Dokumentation |
| K9 Task-Dokumentation | ok – Done, @codex, Plan, Notizen und Abschluss vollständig |
| K10 Folge-Tasks | ok – SG-85 und SG-86 genannt. Abweichendes lokales Lexikonschema im PR erwähnen |
| K11 Datenschutz, Secrets, Sicherheit | ok – Diff und Commit-Nachricht ohne private Angaben, Secrets oder unzulässige Fremddaten |
| K12 PR-Beschreibung und Label | entfällt – noch kein PR. CHANGELOG.md liegt außerhalb der erlaubten Pfade für low-risk |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- keine

Hinweise:
- K13: `SearchViewModel.kt`, `load()` und `save()`, bauen beim Öffnen sowie nach jedem Speichern und Dublettentreffer den kompletten Suchindex neu auf. `LexiconDao.kt:19` lädt dafür alle Spalten der spanischen Einträge. Den unveränderten Lexikonteil während der Nutzung wiederzuverwenden und nur die benötigten Spalten abzufragen würde Aufwand und Speicherbedarf senken.
- K13: `SearchScreen.kt:63–69` lässt das Suchfeld während `busy` aktiv, während `SearchViewModel.search()` dann sofort zurückkehrt. Das Feld während des Ladens sichtbar deaktivieren oder Eingaben für die anschließende Suche puffern.

REVIEW-ERGEBNIS: BESTANDEN

Beide K13-Hinweise umgesetzt. Schmale Projektion für die Suche, Wiederverwendung des unveränderten Lexikons im ViewModel und deaktiviertes Suchfeld beim Laden. assembleDebug, testDebugUnitTest, spotlessCheck und lint erneut grün. Der gemeinsame Emulator hat inzwischen Lerner-Schema 6 aus SG-78. SG-84 startet mit dessen Daten nicht (kein Downgrade auf 5). Deshalb erneuten UI-Test mit eigener lokaler App-ID durchgeführt. Beim ersten und erneuten Öffnen liefert casa denselben Treffer, Screenshots 10 und 11.

### Review SG-84 (Projektmanager, 2026-12-22)

Geprüft: sg-84-vokabelsuche, Stand 997491a

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok – beide Commits seit 1736866 gehören zu SG-84 |
| K2 Akzeptanzkriterien erfüllt | ok – Suchtests, lokale Validierung und Emulatorprüfung belegt |
| K3 Definition of Done | ok – alle sechs Punkte erfüllt, Screenshots bis 11 vorhanden |
| K4 Build, Tests, Stil | ok – assembleDebug, testDebugUnitTest, spotlessCheck und lint laut Prüfprotokoll erneut grün |
| K5 Tests für Fachlogik | ok – VocabularySearchTest deckt Suchregeln und Sonderfälle ab |
| K6 Architekturregeln | ok – getrennte Datenhaltung, reine Suchlogik und UI-Ressourcen |
| K7 Konsistenz mit Konzept-Dokumenten | ok – Suche und Vormerkungen entsprechen E20 |
| K8 Kein Scope Creep | ok – Änderungen auf SG-84 begrenzt |
| K9 Task-Dokumentation | ok – Abschluss, erstes Review und Nachprüfung dokumentiert |
| K10 Folge-Tasks | ok – SG-85 und SG-86 genannt |
| K11 Datenschutz, Secrets, Sicherheit | ok – Diff und Commit-Nachrichten ohne vertrauliche Angaben |
| K12 PR-Beschreibung und Label | entfällt – noch kein PR. CHANGELOG.md schließt low-risk aus |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok – beide Hinweise behoben. SearchRow beschränkt die Abfrage, SearchViewModel verwendet das Lexikon erneut und SearchScreen sperrt das Suchfeld während des Ladens |

Blockierend:
- keine

Hinweise:
- keine

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Spanische Vokabeln offline über beide Quellen finden, eigene Einträge mit Sicherungshinweis ergänzen und Vormerkungen unabhängig vom Lernstand verwalten. Suchreihenfolge und Formen getestet, Bedienung im Emulator geprüft.
<!-- SECTION:FINAL_SUMMARY:END -->
