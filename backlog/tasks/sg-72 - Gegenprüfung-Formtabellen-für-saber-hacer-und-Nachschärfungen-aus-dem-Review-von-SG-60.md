---
id: SG-72
title: >-
  Gegenprüfung: Formtabellen für saber/hacer und Nachschärfungen aus dem Review
  von SG-60
status: Done
assignee:
  - '@codex'
created_date: '2026-12-21T15:27:37Z'
updated_date: '2026-12-23T12:14:02Z'
labels:
  - lexikon
dependencies:
  - SG-60
priority: low
type: enhancement
ordinal: 61000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Aus SG-60 (Durchsicht und Review des projektmanager) offen geblieben:

- Die Gegenprüfung P11 (es_unitcheck.py) erkennt sé (saber) und hace (hacer) nicht, weil die Formtabellen fehlen. Deshalb bleiben es.satz.inhalt Satz 10 ohne es.praes.yo-unreg und es.satz.si-praes Satz 9 ohne es.praes.er-ir; eine Kennzeichnung wäre heute ein Fehler nach G12.
- check_unit_item stuft „eigene Einheit gekennzeichnet, aber nicht erkannt“ schon dann zur Warnung herab, wenn der Satz irgendeine feste Wendung enthält, nicht erst, wenn das Muster der Einheit in dieser Wendung steht (doc-11 G11.3).
- units_batch.py übernimmt Korrekturen der Prüfrunde, wenn danach nicht mehr Prüffehler bleiben als vorher; check_item bricht bei Schemafehlern früh ab, der Vergleich nur über die Anzahl ist deshalb schwach.
- Kleinigkeiten: unbenutzter Import Path in unitmake.py, Lexikon-Index wird in _handle_review mehrfach gebaut.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Die Gegenprüfung erkennt die Präsensformen von saber und hacer; die beiden betroffenen Sätze sind gekennzeichnet und check_units.py meldet keine Fehler
- [x] #2 Die Ausnahme für feste Wendungen greift nur, wenn das Muster der eigenen Einheit in der Wendung steht; mit Unit-Test
- [x] #3 Korrekturen der Prüfrunde werden nur übernommen, wenn sie keine neuen Fehler einführen (auch keine Schemafehler); mit Unit-Test
- [x] #4 Die private Sicherung ist aktualisiert, falls die Grammatik-Datei geändert wurde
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
Präsensformen mit Tests absichern und zwei private Beispiele samt Varianten so anpassen, dass die Formen außerhalb fester Wendungen stehen. G11.3 nur bei Nachweis des eigenen Musters anwenden. Neue Prüffehler einzeln abweisen, Lexikonindex wiederverwenden. Prüfungen, Sicherung und Review.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Befund zu AC 1: Beide Tabellen liegen im echten Lexikon vor. G11.3 blendet die Formen in festen Wendungen aus. Die Satznummern aus SG-60 sind nullbasiert.

Die beiden privaten Beispiele mitsamt Übersetzungen, falschen Varianten und weiteren Reihenfolgen sind angepasst und markiert. check_units.py meldet 0 Fehler. Die Gegenprüfung prüft bei fehlender eigener Einheit erneut mit sichtbaren Wendungen. Der Kontext hält den Index, die Prüfrunde vergleicht einzelne Meldungen inklusive Häufigkeit und verwendet die Prüfergebnisse für den Bericht erneut. 204 Lexikon-Tests und 7 Claude- sowie 5 Codex-Hook-Tests bestanden. DoD 4 entfällt (keine UI). Lokales Archiv vom 23.12. erstellt und geprüft, Grammatik und Bericht bytegleich. AC 4 offen bis zur Bestätigung der privaten Drive-Sicherung. Kein Auto-Merge vorher.

### Review SG-72 (Projektmanager, 2026-12-23)

Geprüft: sg-72-gegenpruefung, Stand 83ece91

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok – ein SG-72-Commit ab 4be515e |
| K2 Akzeptanzkriterien | Hinweis – AC 1–3 belegt, AC 4 begründet offen |
| K3 Definition of Done | blockiert |
| K4 Build, Tests, Stil | ok – assembleDebug, testDebugUnitTest (844 Tests), spotlessCheck und lint erfolgreich, 0 Lint-Fehler, 17 Warnungen. 204 Lexikon-Tests und 12 Hook-Tests bestanden |
| K5 Tests für Fachlogik | entfällt – keine Änderungen der JVM-Fachlogik |
| K6 Architekturregeln | ok – Änderungen auf Lexikonwerkzeuge, Tests und Dokumentation beschränkt |
| K7 Konsistenz mit Konzept-Dokumenten | blockiert |
| K8 Kein Scope Creep | ok – Diff und Commit betreffen SG-72 |
| K9 Task-Dokumentation | blockiert |
| K10 Folge-Tasks | ok – offene Arbeiten bleiben in SG-72 |
| K11 Datenschutz, Secrets, Sicherheit | ok – keine privaten Daten oder Secrets in Diff und Commit |
| K12 PR-Beschreibung und Label | entfällt – kein PR. Keine Sperrlistendatei betroffen, Tests ergänzt und keine gelockert. `low-risk` erst nach bestandenem Review |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok – erneute Erkennung bei fehlendem eigenem Muster, Vergleich der Fehler samt Häufigkeit, Wiederverwendung des Index und des zutreffenden Prüfberichts geprüft |

Blockierend:
- K3: Im geprüften Commit fehlen die Haken für DoD 1–3 und die Erfüllung von DoD 5. Die nachgereichten Gradle-Ergebnisse sind grün. DoD 4 entfällt laut Task-Notizen.
- K7: Bei der privaten Änderung von `es.satz.inhalt` Index 10 enthalten beide falschen Varianten nur Umstellungen. Dadurch fehlt die falsche Kachel für Stufe 3. Das geänderte Beispiel `es.satz.si-praes` Index 9 hat neun Wörter und überschreitet die vorgesehene Puzzlelänge von vier bis acht Wörtern (Änderungsnachweis des Hauptagenten, doc-11 G10.3, `tools/lexicon/units/anweisung.md` Zeilen 105–108). Varianten und Länge korrigieren, anschließend erneut prüfen und sichern.
- K9: Task steht auf `In Progress`, Final Summary fehlt (Task-Datei SG-72).

Hinweise:
- K2: Die vorhandenen Formtabellen genügen. Die dokumentierte Anpassung der Beispiele vermeidet die Maskierung gemäß G11.3. `check_units.py` meldete 0 Fehler. Für AC 4 fehlt die Bestätigung von Größe und privater Freigabe des aktualisierten Archivs in Drive (Task-Notizen, `tools/lexicon/README.md` Abschnitt Sicherung).

REVIEW-ERGEBNIS: BLOCKIERT

Nacharbeit: Beide Puzzles erfüllen jetzt die Längenvorgabe und haben eine zusätzliche falsche Kachel. _check_syntax ohne Fehler und Warnungen, check_units.py erneut 0 Fehler. Neues lokales Archiv unter backups/sg-72-final geprüft (3.402.613 Bytes, ZIP-Integrität und Bytevergleich von Grammatik und Bericht erfolgreich). AC 4 und damit DoD 5 und Abschluss bleiben bis zur Drive-Bestätigung offen.

### Review SG-72 (Projektmanager, 2026-12-23)

Geprüft: sg-72-gegenpruefung, Stand 89dbb93

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok – nur SG-72 seit 4be515e |
| K2 Akzeptanzkriterien | Hinweis – AC 1–3 erfüllt, AC 4 begründet offen |
| K3 Definition of Done | blockiert |
| K4 Build, Tests, Stil | ok – Build, 844 JVM-Tests, Spotless und Lint erfolgreich, 204 Lexikon- und 12 Hook-Tests bestanden. Seit 83ece91 kein Code geändert |
| K5 Tests für Fachlogik | entfällt – keine JVM-Fachlogik geändert |
| K6 Architekturregeln | ok – unverändert seit Erstprüfung |
| K7 Konsistenz mit Konzept-Dokumenten | ok – beide privaten Puzzles nachgeprüft, 4 bzw. 8 Wörter, je eine zusätzliche falsche Kachel und die geforderten Einheiten. `check_units.py` laut Nachweis ohne Fehler |
| K8 Kein Scope Creep | ok – Nachtrag nur in SG-72 |
| K9 Task-Dokumentation | blockiert |
| K10 Folge-Tasks | ok – Abschluss bleibt in SG-72 |
| K11 Datenschutz, Secrets, Sicherheit | ok – keine privaten Inhalte oder Secrets im Nachtrag |
| K12 PR-Beschreibung und Label | entfällt – kein PR. Keine Sperrlistendateien betroffen, `low-risk` erst nach bestandenem Review |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok – vollständige Codeprüfung zu 83ece91 bleibt gültig, seither nur Task-Dokumentation geändert |

Blockierend:
- K3: DoD 5 bleibt wegen der ausstehenden Drive-Bestätigung für AC 4 offen. DoD 1–3 und 6 sind abgehakt, DoD 4 entfällt (Task-Datei SG-72).
- K9: Die Abschlusszusammenfassung liegt vor. Der Status steht noch auf `In Progress` (Task-Datei SG-72).

Hinweise:
- K2: Das korrigierte Archiv unter `backups/sg-72-final` hat lokal 3.402.613 Bytes. Für AC 4 fehlen der Größenabgleich in Drive und die Bestätigung, dass nur der Besitzer Zugriff hat (`tools/lexicon/README.md`, Abschnitt Sicherung).

REVIEW-ERGEBNIS: BLOCKIERT

Der Entwickler hat die Sicherung des endgültigen Archivs aus sg-72-final nach Angabe der Größe (3.402.613 Bytes) und der Vorgabe zum privaten Zugriff bestätigt. AC 4 beruht auf dieser Rückmeldung. Kein eigener Zugriff auf Drive. DoD 4 entfällt weiterhin, da die App-Oberfläche unverändert bleibt.

### Review SG-72 (Projektmanager, 2026-12-23)

Geprüft: sg-72-gegenpruefung, Stand 01cb9e6

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok – vier SG-72-Commits ab 4be515e |
| K2 Akzeptanzkriterien | ok – alle vier erfüllt. Der Entwickler hat die private Sicherung des finalen Archivs bestätigt |
| K3 Definition of Done | ok – alle zutreffenden Punkte abgehakt, UI-Prüfung begründet entfallen |
| K4 Build, Tests, Stil | ok – Build, Spotless und Lint erfolgreich, 844 JVM-, 204 Lexikon- und 12 Hook-Tests bestanden |
| K5 Tests für Fachlogik | entfällt – keine JVM-Fachlogik geändert |
| K6 Architekturregeln | ok – nur Lexikonwerkzeuge, Tests und Dokumentation geändert |
| K7 Konsistenz mit Konzept-Dokumenten | ok – beide Puzzles gemäß G10.3 nachgeprüft, G11.3 berücksichtigt, `check_units.py` ohne Fehler |
| K8 Kein Scope Creep | ok – Änderungen auf SG-72 begrenzt |
| K9 Task-Dokumentation | ok – `Done`, Zuständigkeit, Plan, Notizen und Abschluss vollständig |
| K10 Folge-Tasks | ok – keine offenen Punkte |
| K11 Datenschutz, Secrets, Sicherheit | ok – keine privaten Daten oder Secrets im Diff |
| K12 PR-Beschreibung und Label | entfällt – kein PR. Keine Sperrlistendateien betroffen, Tests ergänzt und keine gelockert. `low-risk` nach Ablage dieses Reviews möglich |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok – Prüfung der Wendungen, Fehlervergleich und Indexwiederverwendung zu 83ece91 vollständig geprüft. Seither nur Task-Dokumentation geändert |

Blockierend:
keine

Hinweise:
keine

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Gegenprüfung für saber und hacer getestet, zwei private Satzpuzzles korrigiert und die Ausnahme für feste Wendungen auf tatsächlich erkannte Muster begrenzt. Die Prüfrunde lehnt neue Fehler einschließlich Schemafehlern ab und nutzt den Lexikonindex erneut. check_units.py ohne Fehler, 844 JVM-, 204 Lexikon- und 12 Hook-Tests sowie Build, Spotless und Lint erfolgreich. Private Sicherung durch den Entwickler bestätigt.
<!-- SECTION:FINAL_SUMMARY:END -->
