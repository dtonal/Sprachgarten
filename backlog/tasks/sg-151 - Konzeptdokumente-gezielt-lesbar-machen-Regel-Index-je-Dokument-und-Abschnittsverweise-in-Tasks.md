---
id: SG-151
title: >-
  Konzeptdokumente gezielt lesbar machen: Regel-Index je Dokument und
  Abschnittsverweise in Tasks
status: Done
assignee:
  - '@claude'
created_date: '2026-12-29T10:44:43Z'
updated_date: '2026-12-29T12:50:12Z'
labels: []
milestone: m-5
dependencies:
  - SG-148
priority: low
type: docs
ordinal: 154000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die Konzeptdokumente unter `backlog/docs/konzept/` umfassen rund 520 KB, das sind etwa 150k Tokens. Die größten sind doc-11 (71 KB), doc-3 (62 KB), doc-16 (53 KB), doc-12 (49 KB) und doc-13 (48 KB). Tasks und Reviewer verweisen meist auf ganze Dokumente, und gelesen wird, „soweit der Task sie berührt“. In der Praxis lesen Agenten deshalb große Teile oder ganze Dokumente, um eine einzelne Regel wie doc-4 R5.1 zu finden. doc-16 (arc42) wiederholt außerdem vermutlich Begründungen aus doc-3. Steht oben in jedem großen Dokument ein knapper Index der Regel-IDs, und nennen Tasks gezielt Abschnitte, kann ein Agent den Abschnitt direkt ansteuern.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Jedes Konzeptdokument über 20 KB beginnt mit einem Index: je Regel- oder Entscheidungs-ID eine Zeile mit Kurzinhalt
- [x] #2 Die Index-Einträge stimmen mit den Überschriften im Dokument überein; ein Test oder Prüfskript stellt das sicher und läuft in der CI
- [x] #3 Überschneidungen zwischen doc-16 und doc-3 sind geprüft; doppelte Begründungen sind durch Verweise ersetzt, ohne Inhalt zu verlieren
- [x] #4 Die Anleitung zur Task-Erstellung im Projekt (CLAUDE.md oder Skill) verlangt Verweise auf Abschnitte (z. B. „doc-12 I4.1“) statt auf ganze Dokumente
- [x] #5 Die offenen Tasks im Meilenstein m-4 verweisen auf konkrete Abschnitte statt auf ganze Dokumente
- [x] #6 Kein Regeltext ändert seine Bedeutung; die Änderungen sind rein strukturell, und das ist im Review nachvollziehbar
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
1. Index-Format festlegen: direkt nach Titel und Statuszeile ein Block zwischen `<!-- INDEX:BEGIN -->` und `<!-- INDEX:END -->`, je Überschrift (`##`, `###` eingerückt) eine Zeile `- **ID** Titel — Kurzinhalt`; Überschriften ohne ID ohne Fettdruck.
2. Prüfskript `tools/docs/check_index.py` mit Unit-Tests: findet alle Konzeptdokumente über 20 KB, verlangt den Index und prüft, dass Einträge, Ebenen und Reihenfolge genau den Überschriften entsprechen. CI-Schritt in `.github/workflows/ci.yml`, Befehl in `CLAUDE.md`.
3. Index für doc-3, doc-4, doc-7, doc-8, doc-11, doc-12, doc-13, doc-15, doc-16 schreiben; Kurzinhalt aus dem Abschnitt, ohne Regeltext zu ändern.
4. doc-16 gegen doc-3 prüfen; doppelte Begründungen in doc-16 durch Verweise auf die E-Nummern ersetzen, Ist-Stand-Aussagen bleiben.
5. `CLAUDE.md` (Konventionen): Verweise in Tasks und Reviews auf Abschnitte statt ganze Dokumente, Index oben nutzen.
6. Offene m-4-Tasks (SG-126 bis SG-145): je Task eine Zeile „Abschnitte:“ mit den konkreten Abschnitten zu den verlinkten Dokumenten.
7. Prüfung: Prüfskript und seine Tests, Gradle-Prüfungen der DoD; kein UI, Emulator entfällt.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:

- Index-Format: Block zwischen `<!-- INDEX:BEGIN -->` und `<!-- INDEX:END -->` direkt nach Titel und Statuszeile, eine Zeile `- **ID** Titel — Kurzinhalt` je `##`-Überschrift, `###` zwei Leerzeichen eingerückt. Überschriften ohne ID (z. B. doc-3 „Bewusst vertagt“, die Unterabschnitte von E20/E21, doc-7 „Beispiele“) stehen ohne Fettdruck im Index, damit er vollständig ist. `####` und Überschriften in Codeblöcken zählen nicht.
- Prüfskript `tools/docs/check_index.py`: prüft jedes Dokument unter `backlog/docs/konzept/` über 20 KB (gemessen mit LF, damit Windows und CI gleich zählen). Index muss vor der ersten `##`-Überschrift stehen; Einträge, Ebene, ID, Titel und Reihenfolge müssen genau den Überschriften entsprechen; jeder Eintrag braucht einen Kurzinhalt. 13 Unit-Tests, davon einer gegen die echten Dokumente. CI-Schritt „Document index tests“ in `ci.yml`, Befehl in CLAUDE.md.
- Betroffen sind heute neun Dokumente: doc-3, doc-4, doc-7, doc-8, doc-11, doc-12, doc-13, doc-15, doc-16. doc-17 (15 KB) und doc-6 (17 KB) liegen darunter; wächst eines über 20 KB, schlägt der Test fehl, bis es einen Index hat.
- doc-16 gegen doc-3 geprüft. doc-16 wiederholte Begründungen an vier Stellen, ersetzt durch Verweise: 2.1 (Begründung zu `minSdk` 35 → doc-3 E4), 2.2 (Begründung für das öffentliche Repo → doc-3 E19), 8.3 (Begründung „erst Inhalt, dann Vormerkung“ → doc-3 E9, E20) und die Kurzfassungs-Tabelle E1–E21 in Abschnitt 9 (→ Index von doc-3, der dieselben Kurzinhalte trägt und geprüft wird). Die übrigen Abschnitte von doc-16 beschreiben den Ist-Stand mit Verweisen und bleiben. In 7.3 und 8.12 sind die neuen Tests ergänzt.
- CLAUDE.md, Konventionen: Tasks, Notizen und Reviews verweisen auf Abschnitte statt auf ganze Dokumente; erst den Index lesen, dann den Abschnitt; neue Überschriften im Index nachtragen. Die Regel steht in CLAUDE.md und nicht in einem Skill, weil sie bei jeder Task-Erstellung gilt; AGENTS.md verweist für Codex auf CLAUDE.md.
- m-4: Die 20 offenen Tasks SG-126 bis SG-145 haben am Ende der Beschreibung eine Zeile „**Abschnitte:**“ mit den konkreten Abschnitten zu jedem Dokument aus `documentation`. Das Feld `documentation` bleibt mit Dateipfaden, weil Backlog.md dort Pfade erwartet. Die Beschreibungen sonst unverändert (nur Zeilen hinzugefügt).
- Stolperfalle: `backlog task edit --description` über `backlog.cmd` schneidet mehrzeiligen Text nach der ersten Zeile ab (Windows-Wrapper). Abhilfe: die CLI direkt mit `node …/backlog.md/cli.js` und Argumentliste aufrufen; so ist es hier gemacht.

Nachweis „rein strukturell“ (AC #6): `git diff main -- backlog/docs` enthält außer den Indexblöcken nur in doc-16 entfernte Zeilen (die vier Stellen oben plus zwei ergänzte Aufzählungen in 7.3 und 8.12). In den übrigen acht Dokumenten gibt es keine entfernte Zeile; kein Regeltext ist geändert. Die m-4-Tasks haben nur hinzugefügte Zeilen.

Kurzinhalte im Index sind neue Zusammenfassungen, keine Regeln; bei Widerspruch gilt der Abschnitt. Das steht nicht eigens in jedem Index, folgt aber aus dem Aufbau.

DoD #4 (Emulator) entfällt: keine UI-Änderung. CHANGELOG entfällt: auf dem Gerät ändert sich nichts.

Hinweis zum Merge: Der PR berührt `.github/workflows/ci.yml` und CLAUDE.md (Sperrliste doc-5 K12), also merged der Entwickler. SG-149 ändert parallel womöglich CLAUDE.md; Konflikte wären auf je eine Zeile begrenzt.

### Review SG-151 (Projektmanager, 2026-12-29)

Geprüft: Branch sg-151-regel-index, Stand da9b52e

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | Hinweis |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | Hinweis |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- keine

Hinweise:
- K1: Alle sechs Commit-Nachrichten tragen den Zusatz „(WIP)“ (`git log --oneline 2b913a7..HEAD`), abweichend vom Format `SG-<nr>: <Titel>`. Beim Squash-Merge wird der PR-Titel maßgeblich; dort ohne Zusatz.
- K2: AC #6 nachvollzogen: `git diff --numstat 2b913a7..HEAD -- backlog` zeigt entfernte Zeilen nur in doc-16 (30) und in der eigenen Task-Datei; alle anderen Dokumente und die 20 m-4-Tasks nur hinzugefügte Zeilen. Die vier ersetzten Begründungen in doc-16 (2.1, 2.2, 8.3, Tabelle in 9) stehen inhaltlich in doc-3 (E4 Z. 85, E19 Z. 389-393, E9 Z. 190, Index Z. 15-48); kein Inhalt verloren. Die Kurzinhalte im Index sind aber neuer Text, den `check_index.py` nicht prüft (nur ID, Titel, Ebene, Reihenfolge). Dass bei Widerspruch der Abschnitt gilt, steht laut Notizen nirgends ausdrücklich; der Entwickler entscheidet, ob ein Satz in der Indexzeile „geprüft von …“ genügt.
- K4: Der Diff enthält keine Dateien aus `app/`, `gradle/`, `*.gradle.kts` oder `.editorconfig`; Gradle-Prüfungen sind nach K4 nicht nötig (laut Auftrag grün vor dem Rebase). Neu ist Python-Code unter `tools/docs/`. Den Lauf `python -B -m unittest discover -s tools/docs` blockiert der Bash-Wächter des Reviewers (`-s tools/docs` steht nicht auf seiner Liste); geprüft ist er hier nur durch Lesen, der Lauf mit 13 grünen Tests stammt aus der umsetzenden Sitzung, die CI führt ihn im neuen Schritt „Document index tests“ aus. Folge-Gedanke für den Entwickler: Wächter und K4 um `tools/docs` ergänzen (beides Sperrliste).
- K13: `tools/docs/check_index.py` Z. 98-101: Eine Indexzeile, die nach `strip()` mit „- “ beginnt, aber mit Tab oder anderem Nicht-Leerzeichen eingerückt ist (z. B. `\t- **R1** x — y`), passt nicht auf `_ENTRY`; `match` ist `None`, und `match.group(1)` bricht mit `AttributeError` ab statt einer Fehlermeldung. Folge nur ein roter Lauf mit Traceback, kein falsches Ergebnis.
- K13: Z. 105: Ein Überschriftstitel, der selbst „ — “ enthält, lässt sich im Index nicht abbilden, weil am ersten Trenner geteilt wird; heute kommt das nicht vor (Test gegen die echten Dokumente grün laut Notizen). Z. 90-92 sucht die erste Überschrift ohne Rücksicht auf Codeblöcke, anders als `headings()`; nur relevant, wenn vor dem Index ein Codeblock mit `## ` stünde.
- K12: Noch kein PR. Der Diff berührt `.github/workflows/ci.yml` und `CLAUDE.md` (Sperrliste K12); das Label `low-risk` darf nicht gesetzt werden, merged der Entwickler. Die Notizen nennen das.

Weitere Belege ohne Befund: Alle 20 offenen m-4-Tasks (SG-126 bis SG-145, `backlog task list --milestone m-4`) haben eine Zeile „**Abschnitte:**“; Stichproben (doc-17 D5.3, D7.5; doc-4 R6.3, R12; doc-8 S4.3, S9) existieren als Überschriften. CI-Schritt ohne Secrets, mit `if: !cancelled()` wie die übrigen Werkzeugtests. Keine privaten Daten in Diff und Commits (Autor nur mit noreply-Adresse).

REVIEW-ERGEBNIS: BESTANDEN

Nach dem Review behoben: `check_index.py` meldet tab-eingerückte Indexzeilen als Fehler statt abzustürzen, und die Suche nach der ersten Überschrift überspringt Codeblöcke (zwei neue Tests, jetzt 15). Die Kopfzeile jedes Index sagt jetzt „bei Widerspruch gilt der Abschnitt“. Nicht geändert: Titel mit „ — “ kommen heute nicht vor; Wächter und K4 um `tools/docs` zu ergänzen bleibt beim Entwickler (Sperrliste).
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Große Konzeptdokumente lassen sich jetzt gezielt lesen: Die neun Dokumente über 20 KB (doc-3, doc-4, doc-7, doc-8, doc-11, doc-12, doc-13, doc-15, doc-16) beginnen mit einem Index, je Abschnitt eine Zeile mit ID, Titel und Kurzinhalt. `tools/docs/check_index.py` prüft in der CI, dass der Index genau den Überschriften entspricht, und verlangt ihn für jedes Dokument, das über 20 KB wächst. doc-16 wiederholt keine Begründungen aus doc-3 mehr (vier Stellen durch Verweise ersetzt). CLAUDE.md verlangt Abschnittsverweise statt ganzer Dokumente, und die 20 offenen m-4-Tasks nennen ihre Abschnitte. Kein Regeltext wurde geändert.
<!-- SECTION:FINAL_SUMMARY:END -->
