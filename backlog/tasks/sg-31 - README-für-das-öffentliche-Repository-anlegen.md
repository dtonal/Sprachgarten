---
id: SG-31
title: README für das öffentliche Repository anlegen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-03T12:28:41Z'
updated_date: '2026-12-03T14:48:30Z'
labels:
  - setup
milestone: m-0
dependencies: []
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-und-MVP.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: medium
type: docs
ordinal: 34000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Das Repository ist öffentlich auf GitHub (doc-3 E19), hat aber keine README. Wer es öffnet, sieht nicht, worum es geht, in welchem Zustand es ist und wie man es baut. Die vorhandene CLAUDE.md richtet sich an Claude Code und ersetzt keine Projektbeschreibung für Menschen.

Rahmen aus dem Projekt: Die App ist für den Eigengebrauch von zwei Personen und wird nicht über einen Store oder als GitHub-Release verteilt. Es gibt keine APK-Downloads. Alles im Repo ist öffentlich, auch über die Git-Historie, deshalb gelten die Datenschutzregeln der CLAUDE.md. Die Lizenzfrage klärt ein eigener Task.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Im Projektwurzelverzeichnis liegt eine README, die kurz beschreibt, was Sprachgarten ist (Vokabellernen Spanisch und Schwedisch, Eigengebrauch) und welchen Stand das Projekt hat
- [x] #2 Die README nennt die Voraussetzungen und Befehle zum Bauen und Testen (Build, Unit-Tests, Stil-Prüfung, Lint)
- [x] #3 Die README sagt, dass keine APK veröffentlicht wird und das Projekt nicht für Beiträge von außen gedacht ist
- [x] #4 Die README verweist auf die Konzept-Dokumente im Backlog und auf die Lizenz bzw. darauf, dass die Lizenz noch offen ist
- [x] #5 Die README enthält keine Klarnamen, E-Mail-Adressen, Wohnorte oder persönlichen Pfade (Datenschutzregeln der CLAUDE.md)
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
1. README.md im Wurzelordner auf Deutsch: Was Sprachgarten ist (Vokabellernen Spanisch es-ES und Schwedisch sv-SE, Eigengebrauch, offline), Stand des Projekts (Grundgerüst, Workflow, Lexikon-Werkzeuge; App-Funktionen noch im Aufbau).
2. Voraussetzungen (JDK über Gradle-Toolchain, Android SDK, minSdk 35) und Befehle: assembleDebug, testDebugUnitTest, spotlessCheck, lint; Tests der Lexikon-Werkzeuge.
3. Hinweise: keine APK-Veröffentlichung, keine Beiträge von außen gedacht.
4. Verweise auf doc-2, doc-3 und die weiteren Dokumente unter backlog/docs/; Lizenz noch offen (SG-30), keine LICENSE-Datei in diesem Task.
5. Datenschutz prüfen (keine Namen, Pfade, Adressen).
6. Testobjekt für SG-16.1: PR mit Label low-risk und gh pr merge --auto --squash; beobachten, ob Auto-Merge bei laufenden Checks wartet, und Ergebnisse für SG-16.1 festhalten.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-03 Umsetzung:
- README.md im Wurzelordner auf Deutsch angelegt: Zweck, Stand, Voraussetzungen und Befehle, Verteilung und Beiträge, Dokumentation, Lizenz.
- Fakten aus dem Repo geprüft: minSdk 35 (app/build.gradle.kts), Daemon-JVM über Toolchain (gradle/gradle-daemon-jvm.properties), Hilt und ArchitectureTest vorhanden, Lexikon-Tests wie in ci.yml. Links auf doc-2 und doc-3 zeigen auf vorhandene Dateien.
- Lizenz: Zunächst irrtümlich als offen beschrieben (veralteter Stand; SG-30 war beim Abzweigen schon gemergt). Nach dem lokalen Review korrigiert: SG-30 ist Done, die README verweist auf LICENSE und NOTICE (Apache-2.0, doc-3 E19 Bedingung 6) und für Fremdinhalte auf THIRD_PARTY_NOTICES.md. Lizenzdateien selbst bleiben unverändert.
- Abweichung vom Plan: Punkt 4 (Lizenz offen) entfällt, die README verweist stattdessen auf die Lizenzdateien (siehe Lizenz-Punkt).
- Auto-Merge: Der PR ist nach doc-5 K12 low-risk (nur README.md im Wurzelordner und diese Task-Datei, kein Code). Er ist das Testobjekt für SG-16.1.

DoD: #1–#4 entfallen, der Diff ändert nur README.md und die Task-Datei, keinen Code und keine UI. #6: README und Task-Datei auf private Daten geprüft, keine gefunden.

### Review SG-31 (Projektmanager, 2026-12-03)

Geprüft: Branch sg-31-readme gegen main (Basis 2447445), Stand 649a179

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien | blockiert |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | entfällt |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | blockiert |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt (noch kein PR), Vorprüfung low-risk: nicht erfüllt |

Blockierend:
- K2: AC #4 ist abgehakt, aber nicht erfüllt. Die README sagt im Abschnitt Lizenz „Die Lizenz ist noch nicht festgelegt (eigener Task); bis dahin liegt keine Lizenzdatei im Repository und es ist keine Nutzungslizenz erteilt.“ (README.md:51). Das ist falsch: SG-30 ist Done und gemergt, `LICENSE`, `NOTICE` und `THIRD_PARTY_NOTICES.md` liegen im Branch (`git ls-files LICENSE NOTICE THIRD_PARTY_NOTICES.md` listet alle drei). Die README muss auf `LICENSE` (Apache-2.0) und für Fremddaten auf `THIRD_PARTY_NOTICES.md` verweisen. Auch die Implementation Notes („SG-30 ist offen“) und die Final Summary („noch offene Lizenz (SG-30)“) sind entsprechend zu korrigieren.
- K7: Die README widerspricht doc-3 E19 Bedingung 6 („Apache License 2.0 für den eigenen Inhalt“, entschieden am 03.12.2026, SG-30; doc-3 Zeilen 258-263 und 277), ohne dass doc-3 angepasst oder die Abweichung begründet ist. Die Aussage „es ist keine Nutzungslizenz erteilt“ ist im öffentlichen Repo zudem rechtlich irreführend.

Hinweise:
- keine

Vorprüfung low-risk (K12, für den geplanten PR):
- Pfade: Der Diff ändert nur `README.md` im Wurzelordner und `backlog/tasks/sg-31 - README-für-das-öffentliche-Repository-anlegen.md` (`git diff --stat`). Beide liegen in den erlaubten Pfaden, `backlog/config.yml` und doc-5 sind nicht berührt.
- Kein Code unter `app/src/main/` oder `tools/`, keine Tests gelöscht oder gelockert.
- Entscheidungsbedarf: Im aktuellen Stand nicht low-risk-fähig, weil K2 und K7 blockieren. Nach der Korrektur des Lizenzabschnitts (reine Faktenkorrektur gemäß doc-3 E19) entsteht kein Hinweis mit Entscheidungsbedarf, sofern der neue Text nur auf `LICENSE`, `NOTICE` und `THIRD_PARTY_NOTICES.md` verweist und doc-3 nicht ändert. Dann kann der PR das Label bekommen; das erneute Review muss das bestätigen.

Belege zu den übrigen Kriterien:
- K1: Branch `sg-31-readme`, ein Commit `SG-31: README für das öffentliche Repository anlegen` (`git log 2447445..HEAD`).
- K2 übrige AC: #1 Zweck und Stand (README.md:3-13), #2 Voraussetzungen und Befehle inkl. Lexikon-Tests wie in `.github/workflows/ci.yml:65` (README.md:15-31), #3 keine APK, keine Beiträge von außen (README.md:33-36), #5 keine Klarnamen, Adressen oder persönlichen Pfade. Links auf doc-2 und doc-3 zeigen auf vorhandene Dateien (`backlog/docs/konzept/`), minSdk 35 stimmt mit `app/build.gradle.kts:30` überein.
- K3: DoD #5 und #6 abgehakt, #1 bis #4 in den Notizen als entfällt begründet (nur README und Task-Datei).
- K4: Keine Code-, Build- oder Hook-Dateien im Diff.
- K6: README und Backlog-Text auf Deutsch.
- K8: Nur README und Task-Datei.
- K9: Task-Datei im Diff, Status Done, Assignee @claude, Plan, Notizen und Final Summary vorhanden (inhaltlich zur Lizenz zu korrigieren, siehe K2).
- K10: Plan-Punkt 6 (Beobachtung des Auto-Merge für SG-16.1) ist dort als Task geführt, kein verschobener AC-Teil.
- K11: Commit-Autor mit GitHub-noreply-Adresse, keine Secrets, keine absoluten Pfade, keine Anweisungen an den Reviewer im Prüfgegenstand. Der Link auf Backlog.md ist ein öffentliches Fremdprojekt.
- K12: `gh pr list --head sg-31-readme` ohne Ergebnis.
- `git status`: Arbeitsverzeichnis sauber.

REVIEW-ERGEBNIS: BLOCKIERT

### Review SG-31 (Projektmanager, 2026-12-03)

Geprüft: Branch sg-31-readme gegen main (Basis 2447445), Stand 42070da, erneute Prüfung nach dem Review vom selben Tag (Stand 649a179)

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | entfällt |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | Hinweis |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt (noch kein PR), Vorprüfung low-risk: erfüllt |

Blockierend:
- keine

Hinweise:
- K9 (nur Information, kein Entscheidungsbedarf): Die Implementation Notes sagen „Abweichung vom Plan: keine“, Plan-Punkt 4 sah aber „Lizenz noch offen (SG-30)“ vor. Die tatsächliche Abweichung (Verweis auf LICENSE, NOTICE, THIRD_PARTY_NOTICES.md) ist im Lizenz-Punkt derselben Notizen erklärt; die Zeile ist nur ungenau formuliert.

Vorprüfung low-risk (K12, für den geplanten PR):
- Pfade: `git diff 2447445..HEAD --stat` zeigt nur `README.md` im Wurzelordner und `backlog/tasks/sg-31 - README-für-das-öffentliche-Repository-anlegen.md`. Beide sind erlaubt; `backlog/config.yml`, doc-5, Lizenzdateien, `.github/`, `.claude/` und Build-Dateien sind nicht berührt.
- Kein Code unter `app/src/main/` oder `tools/`, keine Tests gelöscht oder gelockert.
- Hinweise mit Entscheidungsbedarf: keine. Unter K2, K7 und K8 gibt es keine Hinweise; der einzige Hinweis (K9) ist reine Information.
- Ergebnis: Der PR darf das Label `low-risk` bekommen. Das GitHub-Review prüft den PR-Stand (Beschreibung nach Vorlage) erneut.

Belege:
- K1: Branch `sg-31-readme`; Commits `SG-31: README für das öffentliche Repository anlegen`, `SG-31: Lizenzabschnitt nach Review korrigieren`, `SG-31: Notiz zur Lizenz präzisieren` (`git log 2447445..HEAD`).
- K2: #1 Zweck, Eigengebrauch, offline und Stand (README.md:3-13). #2 Voraussetzungen und Befehle für Build, Unit-Tests, spotlessCheck, Lint und Lexikon-Tests (README.md:15-31); referenzierte Dateien `gradle/gradle-daemon-jvm.properties` und `tools/lexicon/requirements.txt` existieren (`git ls-files`). #3 keine APK, keine Beiträge von außen (README.md:33-36). #4 Links auf doc-2 und doc-3 zeigen auf vorhandene Dateien unter `backlog/docs/konzept/`, Lizenzabschnitt verweist auf LICENSE, NOTICE und THIRD_PARTY_NOTICES.md (README.md:49-51), alle drei im Repo (`git ls-files`). Damit ist der Befund aus dem ersten Review behoben. #5 keine Klarnamen, Adressen, Wohnorte oder absoluten Pfade in README.md.
- K3: DoD #5 und #6 abgehakt, #1 bis #4 in den Notizen als entfällt begründet (nur README und Task-Datei, kein Code, keine UI).
- K4: Keine Code-, Build- oder Hook-Dateien im Diff.
- K6: README und Backlog-Texte auf Deutsch, keine Codeänderung.
- K7: README.md:51 stimmt mit doc-3 E19 Bedingung 6 überein (doc-3 Zeilen 258-263: Apache-2.0 für Code, Dokumente, Backlog und selbst erstellte Testdaten; Fremdinhalte und Lexikon-Daten getrennt in THIRD_PARTY_NOTICES.md). Der Befund aus dem ersten Review ist behoben.
- K8: Nur README und Task-Datei; Lizenzdateien unverändert.
- K9: Task-Datei im Diff, Status Done, Assignee @claude, Plan, Notizen und Final Summary vorhanden; Notizen und Final Summary zur Lizenz korrigiert.
- K10: Plan-Punkt 6 (Auto-Merge-Beobachtung) ist als SG-16.1 (To Do) auf main geführt (`backlog search`), kein verschobener AC-Teil.
- K11: Alle Commits mit GitHub-noreply-Adresse, keine Secrets, keine absoluten Pfade, keine Anweisungen an den Reviewer im Prüfgegenstand. Die Aussage im Notizen-Abschnitt zu low-risk ist Prüfgegenstand und wurde eigenständig bewertet.
- K12: `gh pr list --head sg-31-readme` ohne Ergebnis.
- `git status`: Arbeitsverzeichnis sauber.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
README.md für das öffentliche Repository angelegt: beschreibt Sprachgarten (Vokabellernen Spanisch und Schwedisch, Eigengebrauch, offline) und den frühen Projektstand, nennt Voraussetzungen und Befehle für Build, Unit-Tests, Stil, Lint und die Lexikon-Werkzeuge, stellt klar, dass keine APK veröffentlicht wird und keine Beiträge von außen vorgesehen sind, und verweist auf die Konzept-Dokumente, auf die Apache-2.0-Lizenz (LICENSE, NOTICE) und auf THIRD_PARTY_NOTICES.md für fremde Inhalte.
<!-- SECTION:FINAL_SUMMARY:END -->
