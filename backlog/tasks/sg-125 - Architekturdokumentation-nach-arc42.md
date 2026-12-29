---
id: SG-125
title: Architekturdokumentation nach arc42
status: Done
assignee:
  - '@claude'
created_date: '2026-12-29T09:14:10Z'
updated_date: '2026-12-29T09:32:15Z'
labels: []
dependencies: []
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
priority: medium
type: docs
ordinal: 127000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die Architektur ist über viele Dokumente verteilt: doc-3 sammelt die Entscheidungen E1–E21 chronologisch, die Fachregeln stehen in doc-4, doc-8, doc-11 bis doc-15, Betrieb und Ablauf in CLAUDE.md und doc-10. Wer das System als Ganzes verstehen will (Kontext, Bausteine, Laufzeit, Verteilung, Qualitätsziele, Risiken), muss das selbst zusammensetzen. Eine Architekturdokumentation nach dem arc42-Template bündelt den Ist-Stand an einer Stelle und verweist für Details und Begründungen auf die vorhandenen Dokumente, statt sie zu wiederholen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Ein neues Backlog-Dokument enthält alle zwölf arc42-Abschnitte, jeder mit Inhalt oder begründetem Verweis
- [x] #2 Kontext, Bausteinsicht (mindestens Ebene 1 und 2), Laufzeitszenarien und Verteilungssicht beschreiben den Ist-Stand des Codes auf main
- [x] #3 Architekturentscheidungen verweisen auf doc-3 (E1–E21) statt sie zu wiederholen
- [x] #4 Qualitätsziele und Qualitätsszenarien sind konkret und prüfbar formuliert
- [x] #5 Risiken und technische Schulden nennen beim Analysieren gefundene Punkte mit Fundstelle
- [x] #6 README.md verweist auf das neue Dokument
- [x] #7 Keine privaten Informationen im Dokument (öffentliches Repo)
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
1. Ist-Stand analysieren: doc-2, doc-3, Regel-Dokumente, Code-Struktur, Build, CI, Tests.
2. Neues Dokument doc-16 unter backlog/docs/konzept/ mit den zwölf arc42-Abschnitten anlegen, Diagramme als Mermaid.
3. Entscheidungen und Fachregeln nur verweisen (doc-3, doc-4, doc-8, doc-11 bis doc-15).
4. Risiken und technische Schulden aus der Analyse mit Fundstellen.
5. README.md um den Verweis ergänzen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- Analyse von doc-2, doc-3, den Regel-Dokumenten (doc-4, doc-8, doc-11 bis doc-15), doc-5, doc-10, CLAUDE.md, Build-Skript, Manifest, Backup-Regeln, CI und Package-Struktur des Codes auf main (Stand 60500b4).
- Neues Dokument doc-16 mit allen zwölf arc42-Abschnitten, Diagramme als Mermaid. Entscheidungen nur als Übersichtstabelle mit Verweis auf doc-3, Fachregeln nur verwiesen.
- Klassen- und Dateinamen, Zähler (19 ViewModels in MainActivity, Zeilenzahlen, Testdateien) und Importe der Fachlogik gegen den Code geprüft.
- Risiken R-1 bis R-8 und technische Schulden TS-1 bis TS-7 mit Fundstellen. Folge-Tasks dazu sind nicht angelegt; die Vorschläge dort sind Entscheidungsbedarf für den Entwickler.
- README.md verweist auf doc-16.

DoD:
- #1 bis #3 entfallen: Der Task ändert nur Markdown (doc-16, README.md, Task-Datei), keinen Code und keine Build-Dateien. Die CI prüft Build, Tests, Spotless und Lint trotzdem.
- #4 entfällt: keine UI-Änderung.
- #6: Diff auf Namen, E-Mail-Adressen und Pfade mit Benutzernamen geprüft; nur das freigegebene Handle im Package-Namen (doc-3 E19).

### Review SG-125 (Projektmanager, 2026-12-29)

Geprüft: Branch sg-125-arc42-doku, Stand bdd84bd

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | entfällt |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Belege zu ok/entfällt:
- K1: Branch `sg-125-arc42-doku`, ein Commit `bdd84bd SG-125: Architekturdokumentation nach arc42` (`git log --oneline main..HEAD`).
- K2: doc-16 hat alle zwölf arc42-Abschnitte; Bausteinsicht auf drei Ebenen, sechs Laufzeitszenarien, Verteilungssicht; Abschnitt 9 nur Übersicht mit Verweis auf doc-3 (E1 bis E21 stimmen mit den Überschriften in doc-3 überein); 14 Qualitätsszenarien; R-1 bis R-8 und TS-1 bis TS-7 mit Fundstellen; README.md Zeile 44 verweist auf doc-16. Zu #2 siehe K7.
- K3: DoD #1 bis #4 in den Notizen begründet als entfällt (nur Markdown, keine UI), #5 und #6 abgehakt.
- K4/K5: Diff ändert nur README.md, doc-16 und die Task-Datei (`git diff main...HEAD --stat`), kein Code, keine Build-Dateien.
- K6: Dokument und Task auf Deutsch; Bezeichner im Dokument wie im Code.
- K8: nur doc-16, README-Verweis, Task-Datei.
- K9: Status Done, Assignee @claude, Plan, Notizen mit DoD-Begründung, Final Summary; Task-Datei im Diff.
- K11: Grep in doc-16 und Task-Datei auf Laufwerkspfade, Benutzerordner und E-Mail-Adressen ohne Treffer; einziges Handle ist der Package-Name `de.dtonal.sprachgarten` (doc-16 Zeilen 228, 414), freigegeben nach doc-3 E19. Personen nur als Rollen. Keine Anweisungen an den Reviewer.
- K12: kein PR vorhanden (`gh pr list --head sg-125-arc42-doku --state all` leer). Der Diff berührt nichts von der Sperrliste; `low-risk` wäre zulässig.
- K13 (sinngemäß für die fachliche Korrektheit des Dokuments, formal entfällt K13 ohne Programmcode): gegen den Code geprüft und zutreffend: `minSdk` 35, `targetSdk`/`compileSdk` 37, `versionCode` 6/`versionName` 1.5, `optimization.enable = false` (app/build.gradle.kts 44-53, 74-75); Schemaversionen Lerner 12, Personal 2, Lexikon 4, Content 6 (`VERSION`-Konstanten und `app/schemas/`); `ClaudeSettings` mit `claude-sonnet-5-5`, `low`, 30/45/90 s (AiSettings.kt 17-23); `AiLimits` 20 und 100; `AiService` mit Key, Kontingent und 401-Markierung; SDK ohne Neuversuche (`maxRetries(0)`, `outputConfig`); `ExistingWorkPolicy.KEEP` mit `NetworkType.CONNECTED` (GapSentenceWork.kt 50-53); `aiMaxBackgroundRequestsPerDay` (GapSentenceGenerator.kt 114); `StartViewModel` stößt `AiContentTrigger` und `AnkiImportTrigger` an; `SprachgartenApplication` leert Fotos und setzt die Hilt-Worker-Factory; Markierung `.installation` in `LexiconInstaller`; `PHOTO_MAX_EDGE_PX = 1568`; Authority `com.ichi2.anki.flashcards`, `READ_WRITE_DATABASE`, `MIN_VERSION` 2.24.0, Kontrolle von `queue`; Backup-Einschlussliste in data_extraction_rules.xml; `deprecated_entry` mit `replaced_by`; Verbotstest für destruktive Migration mit Ausnahme `ContentDatabase.kt` (LearnerDatabaseMigrationTest.kt 210-222); Regeln im `ArchitectureTest` wie in 5.2 beschrieben; MainActivity 642 Zeilen mit 19 ViewModels (Zeilen 86-104), TrainingViewModel 958, TrainingScreen 934 Zeilen; 147 Kotlin-Dateien unter src/test, 10 unter src/androidTest; rund 38.900 Zeilen Kotlin in src/main; Importe aus `core.data` in 2 Dateien von `core.learner` und 5 von `core.session`, keine Android-Importe in der Fachlogik; Prompt-Assets `ai/v1` bis `ai/v3`, `PROMPT_VERSION = 3`; Angaben zu E9, E16 (Weg 1b, 73 statt 34 MB), doc-7 F8 und doc-10 D2 stimmen mit den Quellen überein.

Blockierend:
keine

Hinweise:
- K7: doc-16 Abschnitt 6.2 lässt die Dosierung am Sitzungsende anpassen (`VM->>DB: Sitzung beenden, Dosierung anpassen (S4.2, S6)`). Das widerspricht doc-8 S4.2 (Zeile 100: „Beim Planen einer Sitzung wird er einmal angepasst“) und dem Code: `controller.adjust` läuft nur in `SessionStarter.start` vor `planner.plan` (SessionStarter.kt 65-75), das Sitzungsende schreibt `SessionStarter.finish` (SessionStarter.kt 120-138, aufgerufen in TrainingViewModel.kt 877). Vorschlag: Anpassung der Dosierung als Schritt von ST vor PL, das Ende als `VM->>ST: finish`. Das betrifft auch AC #2 (Ist-Stand), ist aber eine Einzelstelle.
- K13: Diagramm in 5.2 zeigt `core.ai` nur mit Abhängigkeit zu `core.model`; tatsächlich importiert `core.ai` auch `core.session.LearningDay` (AiRequestQuota.kt Zeile 3). Kante ergänzen oder als Auffälligkeit in Kapitel 11 nennen.
- K13: QS-9 nennt als Messgröße, dass für Schwedisch nur `lang.sv`, `di`, Lexikon-Asset und Sprachwahl in der UI geändert werden. Der Ist-Stand enthält im Kern Verzweigungen und Konstanten für Spanisch, z. B. SessionStarter.kt 72, ProgressOverview.kt 36, GapSentenceGenerator.kt 230, StoryService.kt 345, PhotoLessonService.kt 771, VocabularyIndex.kt 20 (`modules["es-ES"]`), WordSuggestionService.kt 158-159, LearningLanguage.kt 9. Teils bewusst (eigene Wörter nur Spanisch, doc-3 E20), das Szenario ist so aber nicht erfüllt. Entweder QS-9 einschränken oder als Risiko/Schuld in Kapitel 11 aufnehmen.
- K13: TS-3 nennt als Fundstelle nur LearnerRepositories.kt und LexiconRepository.kt; `core.session` importiert auch `core.data.personal.TrainingVocabulary`/`TrainingWords` (SessionStarter.kt 10-11, ProgressOverview.kt 5-6, WordOverview.kt 6-7, WordDetails.kt 7).
- K13: Kleinigkeiten: Die Liste der UI-Bereiche in 5.2 lässt `core.ui.speech` (SpeechHint.kt) aus. R-1 nennt den manuellen Export „bewusst vertagt“; doc-3 E9 sagt „kommt erst nach dem MVP“, die Liste „Bewusst vertagt“ in doc-3 (Zeilen 388-393) führt ihn nicht.
- K10: Die Vorschläge zu R-1 bis R-8 und TS-1 bis TS-7 sind laut Notizen bewusst ohne Folge-Tasks, als Entscheidungsbedarf für den Entwickler. Kein Akzeptanzkriterium ist verschoben; offene Arbeit ohne Task-Verweis bleibt aber als Hinweis.

REVIEW-ERGEBNIS: BESTANDEN

Hinweise aus dem Review umgesetzt (nur doc-16, kein Code):
- 6.2: Die Dosierung wird beim Sitzungsstart in SessionStarter angepasst, das Ende läuft über SessionStarter.finish (doc-8 S4.2, S6).
- 5.2: Kante core.ai -> core.session (LearningDay) ergänzt, core.ui.speech in der Liste nachgetragen.
- QS-9 eingeschränkt, neue Schuld TS-8 (Spanisch im Kern festgelegt) mit Fundstellen, TS-3 um TrainingVocabulary ergänzt.
- R-1: manueller Export nach doc-3 E9 'nach dem MVP', nicht 'bewusst vertagt'.
- K10: bewusst keine Folge-Tasks, Entscheidung beim Entwickler.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Neue Architekturdokumentation doc-16 nach arc42 (alle zwölf Abschnitte) beschreibt den Ist-Stand: Ziele und Stakeholder, Randbedingungen, fachlicher, technischer und Entwicklungskontext, Lösungsstrategie, Bausteinsicht auf drei Ebenen (Repo, Packages, core.data und core.ai), sechs Laufzeitszenarien, Verteilung auf Gerät, Build-Varianten und Entwicklungsumgebung, querschnittliche Konzepte, Entscheidungsübersicht mit Verweis auf doc-3, Qualitätsbaum mit 14 prüfbaren Szenarien, Risiken und technische Schulden mit Fundstellen sowie ein Glossar. README.md verweist darauf. Keine Code-Änderung.
<!-- SECTION:FINAL_SUMMARY:END -->
