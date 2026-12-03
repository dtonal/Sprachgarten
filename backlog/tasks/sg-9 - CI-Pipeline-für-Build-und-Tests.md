---
id: SG-9
title: CI-Pipeline für Build und Tests
status: Done
assignee:
  - '@claude'
created_date: '2026-12-01T18:43:11Z'
updated_date: '2026-12-03T06:30:25Z'
labels:
  - setup
milestone: m-0
dependencies:
  - SG-4
  - SG-7
priority: medium
type: chore
ordinal: 9000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Automatischer Build, Testlauf und Lint bei jedem Pull Request und Push auf main per GitHub Actions. Die Jobs dienen später als erforderliche Prüfungen im Branch-Schutz.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 GitHub-Actions-Workflow baut das Projekt bei jedem PR und Push auf main
- [x] #2 Tests und Lint laufen in der Pipeline
- [x] #3 Fehlschläge sind im PR sichtbar
- [x] #4 Die Pipeline veröffentlicht keine APK als Artefakt oder Release (doc-3 E19, Bedingung 3)
- [x] #5 Die Pipeline läuft ohne private Lexikon-Daten, notfalls gegen ein Testlexikon im Repo (doc-3 E19, Bedingung 2)
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Workflow .github/workflows/ci.yml anlegen: Trigger pull_request und push auf main, nur Lesezugriff (permissions: contents: read), kein Secret.
2. Ein Job "build" auf ubuntu-latest: Checkout, JDK 25 (passend zur Daemon-JVM), Gradle-Setup mit Cache, dann assembleDebug, testDebugUnitTest, spotlessCheck, lint; zusätzlich die Python-Tests der Hooks.
3. Keine upload-artifact- oder Release-Schritte. Lint- und Testberichte nur bei Fehlschlag als Job-Summary bzw. Annotationen, keine APK.
4. Prüfen, dass der Build keine ignorierten Lexikon-Daten braucht (aktuell gibt es keine Assets).
5. CLAUDE.md um einen Abschnitt zur CI ergänzen.
6. Wirkung im PR prüfen: Pipeline läuft auf dem eigenen PR grün.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- Workflow `.github/workflows/ci.yml`: Trigger `pull_request` und `push` auf `main`, ein Job "Build, Tests, Lint" auf `ubuntu-latest` mit JDK 25 (passend zu `gradle-daemon-jvm.properties`) und `gradle/actions/setup-gradle` (Cache schreibt nur `main`).
- Schritte: `assembleDebug`, `testDebugUnitTest`, `spotlessCheck`, `lint`, Hook-Tests (`python3 -m unittest discover -s .claude/hooks`). Spätere Schritte laufen auch nach einem Fehlschlag weiter (Tests und Lint nur bei grünem Build), damit ein Lauf alle kaputten Prüfungen auf einmal zeigt.
- `permissions: contents: read`, keine Secrets, kein `upload-artifact`, kein Release-Schritt.
- Fund: `gradlew` war in Git nicht ausführbar (100644), auf Linux wäre `./gradlew` gescheitert. Mit `git update-index --chmod=+x` korrigiert, Hinweis in CLAUDE.md.
- Hook-Tests zusätzlich aufgenommen: Sie sind die einzigen weiteren Tests im Repo, kosten Sekunden und decken AC #2 ("Tests laufen in der Pipeline") vollständig ab.

Nachweis in PR #8:
- Erster Lauf rot: Plugin `foojay-resolver-convention` 1.0.0 ließ sich auf dem Runner nicht auflösen, obwohl die Version im Plugin-Portal vorhanden ist. Der Check erschien im PR als "fail" mit Link auf den Schritt (AC #3 beobachtet).
- Neustart desselben Laufs ohne Änderung: alle Schritte grün. Der Fehler war vorübergehend. Tritt er öfter auf, wäre ein Retry oder ein Verzicht auf das Plugin (JDK kommt in der CI ohnehin von setup-java) ein Folge-Task.

AC #5: Die App hat aktuell keine Assets und keine ignorierten Lexikon-Daten; der Build braucht nur, was im Repo liegt. Sobald SG-10.x private Lexikon-Daten einführt, muss der Build ohne sie lauffähig bleiben (Testlexikon im Repo).

DoD: Der Task wurde vor Einführung von `definition_of_done` angelegt und hat keine DoD-Einträge. Geprüft nach der Projekt-DoD:
- `assembleDebug`, `testDebugUnitTest`, `spotlessCheck`, `lint` lokal und in der CI grün; keine neue Fachlogik.
- UI-Prüfung im Emulator: entfällt, keine UI-Änderung.
- Keine privaten Informationen oder Secrets im Diff.

### Review SG-9 (Projektmanager, 2026-12-03)

Geprüft: Branch sg-9-ci-pipeline (Draft-PR #8), Stand e599c6c

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | Hinweis |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung | Hinweis |

Belege zu den ok-Kriterien:
- K1: Branch sg-9-ci-pipeline, Commits 0083020 und e599c6c mit Präfix `SG-9:`, PR-Titel `SG-9: CI-Pipeline für Build und Tests`.
- K2: #1 `.github/workflows/ci.yml` Trigger `pull_request` und `push` auf `main`, Schritt Build `./gradlew assembleDebug`. #2 Schritte `testDebugUnitTest`, `spotlessCheck`, `lint`, Hook-Tests. #3 erster roter Lauf in den Notizen beschrieben, Check `Build, Tests, Lint` erscheint in `gh pr checks 8`. #4 kein `upload-artifact`, kein Release-Schritt im Workflow. #5 keine Assets oder ignorierten Lexikon-Daten nötig; spätere Absicherung über SG-10 AC #4 und SG-10.5 AC #5 (Testlexikon).
- K4: `gh pr checks 8`: `Build, Tests, Lint` pass (3m44s), GitGuardian pass, auf PR-Head 0083020. Der lokale Folge-Commit e599c6c ändert nur die Task-Datei. `.claude/hooks/` ist nicht geändert; die Hook-Tests laufen trotzdem in der CI mit.
- K6: Keine App-Code-Änderung; `gradlew` nur Mode 100644 -> 100755.
- K8: `gradlew`-Mode und CI-Absatz in CLAUDE.md gehören direkt zum Task und sind in den Notizen genannt.
- K9: Status Done, Assignee @claude, Plan, Notizen und Final Summary vorhanden, Task-Datei im Diff.
- K11: `permissions: contents: read`, keine Secrets, kein `pull_request_target`, keine Artefakte. Keine privaten Angaben im Diff oder in den Commit-Nachrichten.

Blockierend:
- keine

Hinweise:
- K3: Der Task hat keine DoD-Einträge aus `backlog/config.yml` (Task-Ausgabe „No Definition of Done items defined“). In den Notizen begründet und nach Projekt-DoD geprüft.
- K10: Die Notizen nennen für das vorübergehende Auflösungsproblem von `foojay-resolver-convention` einen möglichen Folge-Task (Retry oder Verzicht auf das Plugin) ohne Task-Verweis. Bei Wiederholung auf `main` anlegen.
- K12: Die Beschreibung von PR #8 ist noch der Entwurf („wird nach dem ersten CI-Lauf vervollständigt“); es fehlen die Abschnitte Akzeptanzkriterien, Prüfung und Hinweise für das Review aus `.github/pull_request_template.md`. Vor dem Merge vervollständigen.
- Allgemein: Commit e599c6c ist noch nicht gepusht (`git status`: ahead 1); die grünen Checks beziehen sich auf 0083020.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
GitHub-Actions-Workflow für Build, Unit-Tests, Spotless, Lint und Hook-Tests bei jedem PR und Push auf main. Läuft ohne Secrets und ohne Artefakte, nur mit Lesezugriff. gradlew in Git ausführbar gemacht, CLAUDE.md um einen CI-Abschnitt ergänzt. In PR #8 nachgewiesen: Fehlschlag sichtbar als roter Check, Neustart komplett grün. Der Job-Name "Build, Tests, Lint" ist der Kandidat für den erforderlichen Check in SG-15.
<!-- SECTION:FINAL_SUMMARY:END -->
