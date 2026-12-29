---
id: SG-30
title: Lizenz für den eigenen Code festlegen und Lizenzdatei anlegen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-03T12:28:38Z'
updated_date: '2026-12-03T14:28:38Z'
labels:
  - setup
milestone: m-0
dependencies: []
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - backlog/docs/konzept/doc-6 - Sprachgarten-–-Datenquellen-für-das-Lexikon.md
priority: medium
type: docs
ordinal: 33000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Das Repository ist öffentlich (doc-3 E19). Laut E19, Punkt 6, gibt es bisher bewusst keine Lizenzdatei: Der Code darf angesehen, aber nicht weiterverwendet werden, und ob eine Open-Source-Lizenz hinzukommt, ist offen (auch unter den offenen Punkten von doc-3 geführt). Der Entwickler will das jetzt klären und eine Lizenzdatei im Projekt haben.

Zu beachten: Die Lizenz für den eigenen Code ist getrennt von den Lizenzen der Lexikon-Daten (doc-6). Die spanische Quelle steht unter CC BY-NC-SA 4.0, die schwedische Kelly-Liste unter CC BY-SA 3.0 bzw. CC BY 4.0. Abgeleitete Daten liegen derzeit privat und nicht im Repo. Die Code-Lizenz darf nicht den Eindruck erwecken, auch für diese Daten zu gelten.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Der Entwickler hat entschieden, unter welcher Lizenz der eigene Code steht (Open-Source-Lizenz oder ausdrücklich alle Rechte vorbehalten), und die Entscheidung mit Begründung steht in doc-3 E19; der offene Punkt dort ist erledigt
- [x] #2 Im Projektwurzelverzeichnis liegt eine Lizenzdatei mit dem vollständigen Lizenztext, ohne Klarnamen oder E-Mail-Adresse (Datenschutzregeln der CLAUDE.md)
- [x] #3 Die Lizenzdatei oder ein Hinweis daneben stellt klar, dass Lexikon-Daten aus Fremdquellen eigenen Lizenzen unterliegen und nicht unter die Code-Lizenz fallen
- [x] #4 GitHub erkennt die Lizenz in der Repo-Übersicht (falls eine Standardlizenz gewählt wurde)
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Entscheidung des Entwicklers einholen: Lizenz für den eigenen Code (Open-Source-Lizenz oder alle Rechte vorbehalten), Rechteinhaber-Angabe ohne Klarnamen, Ort des Hinweises zu den Lexikon-Daten, Geltungsbereich (Code, Dokumente, eigene Testdaten).
2. Lizenzdatei im Projektwurzelverzeichnis mit dem unveränderten Standardtext anlegen, damit GitHub sie erkennt.
3. Hinweis zu den Fremddaten (Kelly-Liste, ELELex, siehe doc-6) in eigener Datei neben der Lizenzdatei, nicht im Lizenztext selbst.
4. doc-3 E19 Punkt 6 und „Bewusst vertagt“ aktualisieren, Entscheidung mit Begründung festhalten.
5. Diff auf private Angaben prüfen, nach dem Merge die Lizenzerkennung auf GitHub prüfen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Entscheidungen des Entwicklers (03.12.2026): Apache-2.0, Rechteinhaber `dtonal`, Hinweis zu Fremddaten in eigener Datei, Lizenz gilt für das ganze Repo.

Umsetzung:
- `LICENSE` ist der unveränderte Apache-2.0-Text aus der GitHub-Lizenz-API (`gh api licenses/apache-2.0`), byte-gleich verglichen. Rechteinhaber steht deshalb nicht in `LICENSE`, sondern in `NOTICE`, damit die Erkennung durch GitHub nicht gestört wird.
- `THIRD_PARTY_NOTICES.md` nennt die Lexikon-Quellen (Kelly-Liste, ELELex) mit Lizenzen und Zitaten aus doc-6 und stellt klar, dass die Daten nicht im Repo liegen. Die Testdateien unter `tools/lexicon/tests/fixtures/` enthalten nur selbst erstellte Werte im Format der Quellen. Zusätzlich aufgeführt: Gradle Wrapper und Standard-Launcher-Icons (beide Apache-2.0).
- AC #4: GitHub erkennt Lizenzen nur auf dem Standard-Branch (`/license` und `contents?ref=` liefern für den Branch nichts). Prüfung nach dem Merge mit `gh api repos/{owner}/{repo}/license --jq .license.spdx_id` (erwartet: Apache-2.0).

DoD:
- #1–#3 entfallen: keine Änderung an Code oder Build, nur Text-Dateien im Wurzelverzeichnis und doc-3. CI führt die Prüfungen trotzdem aus.
- #4 entfällt: keine UI-Änderung.
- #6: Diff enthält nur das freigegebene Handle, keine Klarnamen, E-Mail-Adressen oder Secrets.

### Review SG-30 (Projektmanager, 2026-12-03)

Geprüft: Branch sg-30-lizenz gegen main (Basis c2d2249), Stand 03e2eb3

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien | Hinweis |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | entfällt |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung | entfällt |

Blockierend:
- keine

Hinweise:
- K2: AC #4 (GitHub erkennt die Lizenz) ist nicht abgehakt. Die Notizen begründen das: GitHub wertet Lizenzen nur auf dem Standard-Branch aus, die Prüfung folgt nach dem Merge mit `gh api repos/{owner}/{repo}/license --jq .license.spdx_id`. Die Voraussetzung ist erfüllt: `LICENSE` hat 202 Zeilen Apache-2.0-Standardtext mit unverändertem Anhang (`Copyright [yyyy] [name of copyright owner]`, LICENSE:189), der Rechteinhaber steht getrennt in `NOTICE`. Der Entwickler entscheidet beim Merge (Task-Datei, Implementation Notes, Abschnitt Umsetzung).
- K10: Die Prüfung von AC #4 wird auf nach dem Merge verschoben, ohne Folge-Task. Da sie nur aus einem Lesebefehl besteht, genügt die Nennung im PR unter „Hinweise für das Review“; dort aufnehmen und nach dem Merge ausführen.

Belege zu den übrigen Kriterien:
- K1: Branch `sg-30-lizenz`, Commits `SG-30: Lizenz für den eigenen Code festlegen und Lizenzdatei anlegen` und `SG-30: Task abschließen` (`git log --oneline c2d2249..HEAD`).
- K3: DoD #5 und #6 abgehakt, #1 bis #4 in den Notizen als entfällt begründet (nur Text-Dateien, keine UI).
- K4: Diff enthält nur `LICENSE`, `NOTICE`, `THIRD_PARTY_NOTICES.md`, doc-3 und die Task-Datei (`git diff --stat`), keine Code-, Build- oder Hook-Dateien.
- K6: Dokumente auf Deutsch, `NOTICE` als Standarddatei auf Englisch.
- K7: doc-3 E19 Bedingung 6 neu gefasst mit Begründung (Patentklausel, Android-Umfeld, keine Konflikte mit Abhängigkeiten, Abgrenzung zu GPL und alle Rechte vorbehalten), offener Punkt unter „Bewusst vertagt“ durchgestrichen. Kein Widerspruch zu doc-6 Q5: Lexikon-Daten bleiben privat, ihre Lizenzen bleiben getrennt.
- K8: Die Aufnahme von Gradle Wrapper und Launcher-Icons in `THIRD_PARTY_NOTICES.md` gehört direkt zum Thema und ist in den Notizen genannt.
- K9: Task-Datei im Diff, Status Done, Assignee @claude, Plan, Notizen mit Entscheidungen des Entwicklers und Final Summary vorhanden.
- K11: Keine Klarnamen, E-Mail-Adressen, absoluten Pfade oder Secrets im Diff. Rechteinhaber ist das öffentliche GitHub-Handle, vom Entwickler freigegeben und in doc-3 E19 festgehalten. Commit-Autor nutzt die GitHub-noreply-Adresse. Die Autorennamen in `THIRD_PARTY_NOTICES.md` sind die von den Lizenzen geforderten Quellenangaben aus doc-6 (Zeilen 42 und 59). Lizenzangaben stimmen mit doc-6 und `tools/lexicon/lexicon_tools/sources.py` überein. Keine Anweisungen an den Reviewer im Prüfgegenstand.
- K12: Noch kein PR vorhanden (`gh pr list --head sg-30-lizenz` ohne Ergebnis).

REVIEW-ERGEBNIS: BESTANDEN

AC #4 nach dem Merge geprüft (03.12.2026): `gh api repos/{owner}/{repo}/license` liefert `Apache-2.0`, die Repo-Übersicht zeigt die Lizenz an.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Der eigene Inhalt des Repos steht unter Apache-2.0 (LICENSE mit Standardtext, Rechteinhaber dtonal in NOTICE). THIRD_PARTY_NOTICES.md trennt die Lexikon-Daten (Kelly-Liste, ELELex) und fremde Dateien von der Code-Lizenz. Entscheidung mit Begründung in doc-3 E19 Bedingung 6, offener Punkt erledigt. Die Lizenzerkennung durch GitHub (AC #4) ist erst nach dem Merge prüfbar.
<!-- SECTION:FINAL_SUMMARY:END -->
