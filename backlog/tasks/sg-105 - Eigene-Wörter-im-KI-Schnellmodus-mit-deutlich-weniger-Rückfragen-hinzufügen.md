---
id: SG-105
title: Eigene Wörter im KI-Schnellmodus mit deutlich weniger Rückfragen hinzufügen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-27T20:03:18Z'
updated_date: '2026-12-27T22:40:18Z'
labels: []
dependencies: []
type: enhancement
ordinal: 101000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Im Alltag erscheint zu häufig die Meldung Kein eindeutiger vollständiger Vorschlag. Dadurch müssen Nutzer viele Angaben von Hand übernehmen. Aufbauend auf SG-86.1 und SG-86.2 die Ursachen in WordAssist und der KI-Antwort prüfen und die manuelle Nacharbeit deutlich reduzieren. Die Freigabe für automatisches Speichern bleibt an den Schnellmodus gebunden (doc-3 E20).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Ein fester Satz typischer spanischer Wörter mit eindeutigen, mehrdeutigen und unvollständigen Vorschlägen zeigt im Vorher-Nachher-Vergleich die Zahl automatischer Speicherungen, Rückfragen und manuell auszufüllender Felder. Mindestens die Hälfte der bisherigen manuellen Feldeingaben entfällt.
- [x] #2 Vollständige geprüfte Einträge werden im Schnellmodus automatisch gespeichert und bleiben korrigierbar. Gleichbedeutende Übersetzungen allein lösen keine Rückfrage aus.
- [x] #3 Bei tatsächlich verschiedenen Bedeutungen genügt für sonst vollständige Vorschläge eine Auswahl anhand kurzer deutscher Bedeutungen. Die App speichert keine ungeklärte Bedeutung automatisch.
- [x] #4 Bei fehlenden oder ungültigen Angaben benennt die App die betroffenen Felder und übernimmt alle übrigen geprüften Angaben ohne Einzelbestätigung. Eigene Eingaben bleiben erhalten.
- [x] #5 Dubletten, Ausfälle und ungültige Daten führen zu keiner stillen Überschreibung oder fehlerhaften Speicherung. Die Fälle sind mit Fake-Antworten getestet.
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
Ursachen (Stand SG-86.1): Prompt v1 verlangt bis zu vier Bedeutungen, der Schnellmodus speichert nur bei genau einer; ohne Speichern bleibt das Formular leer und jeder Vorschlag muss einzeln übernommen werden; bei NeedsHint und vorhandener Grundform gehen die geprüften Vorschläge verloren.

1. Vorher messen: fester Satz typischer spanischer Wörter (eindeutig, mehrdeutig, unvollständig) als Fake-Antworten, Zähltest auf dem Stand von main (automatische Speicherungen, Rückfragen, manuell auszufüllende Pflichtfelder).
2. Arbeitsanweisung ai/v2 (AiPrompts.PROMPT_VERSION 2, übrige Texte unverändert kopiert): Antwort mit Lesarten (senses), je Lesart deutsche Hauptbedeutung, gleichbedeutende Übersetzungen und Beispielsätze; neue Lesart nur bei tatsächlich anderer Bedeutung. Eigenes formatVersion 2 für die Eingabehilfe.
3. WordSuggestionChecker prüft Lesarten; manuelle Eingabehilfe bekommt weiter flache Vorschläge.
4. WordAssist im Schnellmodus: eine Lesart -> vollständig speichern, sonst alle geprüften Angaben übernehmen und fehlende Felder benennen; mehrere Lesarten -> Auswahl anhand der deutschen Bedeutungen, danach wie eine Lesart; nie ungeklärte Bedeutung speichern. NeedsHint und vorhandene Grundform füllen das Formular, ohne zu speichern. Eigene Eingaben werden nicht überschrieben.
5. Tests mit Fake-Antworten für Dubletten, Ausfälle, ungültige Daten; Nachher-Messung mit Ziel mindestens halbe manuelle Feldeingaben.
6. FakeAiClient auf neues Format, UI für Auswahl und fehlende Felder, Emulator, doc-3 E20, CHANGELOG.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Ursachen (Stand SG-86.1, main e7fbbee):
- Arbeitsanweisung v1 verlangt bis zu vier Bedeutungen, der Schnellmodus speicherte nur bei genau einer. Damit scheiterten fast alle Wörter, auch wenn die Übersetzungen nur gleichbedeutend waren.
- Ohne Speichern blieb das Formular leer, jeder Vorschlag musste einzeln übernommen werden.
- Bei NeedsHint und vorhandener Grundform gingen die geprüften Vorschläge verloren.

Umsetzung:
- Arbeitsanweisung ai/v2 (AiPrompts.PROMPT_VERSION 2; Lückensätze und Geschichten unverändert kopiert): Antwort mit Lesarten (senses), je Lesart meaning, synonyms und examples; eine weitere Lesart nur bei tatsächlich anderer Bedeutung. Eigenes formatVersion 2 der Eingabehilfe (WordSuggestionChecker.FORMAT_VERSION), aiFormatVersion 1 der Inhalte bleibt.
- WordSuggestionChecker prüft je Lesart Bedeutung und Synonyme (deutsch, Artikel bei Nomen, Dubletten auch über Lesarten); passt die Bedeutung nicht, rückt das erste passende Synonym nach. Lesarten ohne eigene passende Bedeutung entfallen samt Sätzen. Die manuelle Eingabehilfe bekommt weiter flache Vorschläge (items), der Schnellmodus common und senses.
- WordAssist (Schnellmodus): eine Lesart -> alle geprüften Felder ins Formular, bei vollständigem Eintrag speichern. Mehrere Lesarten oder eine von der Prüfung verworfene Lesart -> Auswahl anhand der deutschen Bedeutungen, vorher wird nichts gespeichert. Sonst nennt die App die offenen Felder (DraftField, WordDraft.missing). WordDraft.fill füllt nur leere Felder, Eingaben des Nutzers bleiben. NeedsHint und vorhandene Grundform lassen die Antwort im Formular.
- FakeAiClient im Format v2 mit tetera (eine Übersetzung), banco (zwei Lesarten) und agua (Bedeutung ohne deutschen Artikel).
- doc-3 E20, doc-12 I5 und CHANGELOG aktualisiert.

Vorher-Nachher (AC1), fester Satz aus 12 Wörtern in QuickModeSamples: eindeutig (tetera, perro), gleichbedeutende Übersetzungen (mesa, casa, hablar, rápido, gracias), mehrdeutig (banco, tiempo, llevar), unvollständig (agua ohne deutschen Artikel, mano ohne Genus). Gezählt werden die Pflichtfelder Wortart, Genus und Artikel, Bedeutung, die noch von Hand auszufüllen sind.
- Vorher (Logik von SG-86.1 auf main e7fbbee, Antworten im Format v1, mit demselben Zähltest gemessen): 2 von 12 gespeichert, 0 Rückfragen, 26 Felder von Hand.
- Nachher (QuickModeComparisonTest): 10 von 12 gespeichert (7 direkt, 3 nach Auswahl), 3 Rückfragen, 2 Felder von Hand (agua Bedeutung, mano Genus und Artikel). Die manuellen Feldeingaben sinken um 92 %.
- Einschränkung: Die Antworten sind gebaute Fake-Antworten, wie die Arbeitsanweisung sie verlangt. Ob das echte Modell Lesarten so trennt, zeigt erst der Release-Build; Fake und Tests nutzen nie die echte API.

Prüfung:
- assembleDebug, testDebugUnitTest (101 Testklassen, 0 Fehler), spotlessCheck, lint, Claude- und Codex-Hook-Tests grün. Gradle mit --no-daemon wegen des KSP-Fehlers im geteilten Daemon (siehe SG-104.1).
- Emulator (Pixel_8_API_35): Im Emulator ist kein API-Key hinterlegt, und Claude Code gibt keine Keys ein (CLAUDE.md). Die Oberfläche ist deshalb mit dem instrumentierten Test QuickModeUiTest geprüft (Fake-Antworten wie im Debug-Build, im Emulator gelaufen, zusammen mit ManualSharingTest grün). Screenshots captures/sg-105/01-auswahl-bedeutung, 02-gespeichert-nach-auswahl, 03-offene-felder. Den Ablauf über die echte App mit Fake-Key kann der Entwickler bei Bedarf selbst nachstellen (Lemmas banco, agua, tetera).

### Review SG-105 (Projektmanager, 2026-12-27)

Geprüft: Branch sg-105-ki-schnellmodus, Stand e1fa934

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
| K3 Definition of Done | Hinweis |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Belege zu den ok-Punkten:
- K1: Branch sg-105-ki-schnellmodus, ein Commit `SG-105: …` ab Basis e7fbbee (`git log --oneline e7fbbee..HEAD`).
- K4: `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL (Aufgaben auf diesem Stand up-to-date). Die Variante mit `--no-daemon` blockiert der Wächter-Hook; der Lauf ohne die Option reichte. Keine Hook- oder tools-Dateien im Diff.
- K5: Neue Logik in `core.learner` (WordSuggestionChecker mit Lesarten) ist in WordSuggestionCheckerTest abgedeckt (Lesarten getrennt, verworfene Lesart samt Sätzen, Synonym rückt nach, altes Format 1 und `meanings` abgelehnt). WordAssist und WordDraft haben eigene Tests (WordAssistTest, WordDraftTest), dazu QuickModeComparisonTest.
- K6: Keine Android-Imports in `core/learner/WordSuggestion.kt`, alle neuen UI-Texte in strings.xml (`v_quick_choose`, `v_quick_missing`, `v_field_*`), KI nur über `core.ai`/WordSuggestionSource, Fake in Tests. Arbeitsanweisung neu unter `assets/ai/v2/` mit `PROMPT_VERSION = 2`; `git diff --no-index assets/ai/v1 assets/ai/v2` zeigt nur Änderungen an word-suggestion.md und word-suggestion.schema.json, Lückensätze und Geschichten sind gleich. PROMPT_VERSION wird nur protokolliert (GapSentenceGenerator, StoryService, WordSuggestionService), kein Cache hängt daran.
- K7: doc-3 E20 (Schnellmodus, Umsetzung) und doc-12 I5 im selben Branch angepasst; die neue Regel (Auswahl vor dem Speichern bei mehreren Lesarten, nichts überschreiben) steht dort.
- K8: Nebenänderungen (Helfer im Companion private, AiContentRules nicht mehr in WordSuggestionService) gehören direkt zum Formatwechsel.
- K9: Status Done, Assignee @claude, Plan, Notizen mit Ursachen, Vorher-Nachher und Prüfung, Final Summary; Task-Datei im Diff.
- K11: Keine Pfade, Namen oder Keys im Diff und in der Task-Datei; Screenshots liegen nur unter captures/ (ignoriert).
- K12: Noch kein PR (`gh pr list --head sg-105-ki-schnellmodus` leer). Für den späteren PR: Der Diff berührt nichts von der Sperrliste (keine Lerner-DB-Entities, kein Manifest, keine Version), `low-risk` ist zulässig.

Blockierend:
- keine

Hinweise:
- K2 (AC1): Der Vorher-Wert 26 steht als Konstante BEFORE_MANUAL in QuickModeComparisonTest und ist im Branch nicht nachrechenbar; die v1-Antworten in QuickModeSamples werden nur noch für `noun` gelesen. Nachgerechnet passt die Zahl zur Logik von SG-86.1 (2 gespeichert, 10 leere Formulare mit je 3 Feldern bei Nomen und 2 sonst = 26). Beide Messungen beruhen auf gebauten Fake-Antworten; ob das echte Modell Lesarten so trennt, ist offen (in den Notizen genannt).
- K3 (DoD 4): Die UI ist über den instrumentierten Test QuickModeUiTest im Emulator geprüft, nicht über die laufende App. Die Verdrahtung in MainActivity (`onChooseSense` mit busy-Sperre, SearchViewModel.saveQuick mit NeedsHint) ist damit nicht im Emulator gelaufen. Die Begründung (kein Key im Emulator) steht in den Notizen; der Debug-Build nutzt allerdings ohnehin FakeAiClient, und laut CLAUDE.md lösen Fake-Keys dort die Fälle aus. Der Entwickler entscheidet, ob ihm der Testnachweis genügt.
- K10: Die Prüfung des echten Modells mit Arbeitsanweisung v2 (Trennung der Lesarten, Anteil automatischer Speicherungen) hat keinen Folge-Task; sie steht nur als Einschränkung in den Notizen.
- K13: WordAssist.request (WordAssist.kt Zeile 253) setzt im Zweig `result.unclear` den Zustand aus `current`, also dem Stand vor der Anfrage. Dadurch kehren alte Werte zurück. Szenario 1: Schnellmodus abschicken, Abbrechen (message = v_ai_cancelled), erneut abschicken, Antwort mit zwei Lesarten: Unter der Auswahl steht wieder „abgebrochen“. Szenario 2: Eine Antwort ohne verwertbare Felder lässt das Formular leer (canSubmit bleibt true, missing = Wortart, Bedeutung); erneutes Abschicken mit mehreren Lesarten zeigt die Auswahl und weiter „Ergänze noch: Wortart, Bedeutung“, obwohl die Wortart nun gefüllt ist. Nichts wird falsch gespeichert, nur die Anzeige ist veraltet; `mutable.update { it.copy(waiting = false, draft = draft, senses = …, message = null, missing = emptySet()) }` wie in `finish` würde das beheben.
- K13: WordSuggestionChecker.check (WordSuggestion.kt Zeile 231 bis 245): Wiederholen zwei Lesarten die Bedeutung der Anfrage, bleiben beide als Lesart mit derselben Bedeutung stehen, weil `repeatsQuery` die Dublettenprüfung überspringt. Betrifft nur die manuelle Eingabehilfe (der Schnellmodus sendet keine Bedeutung), dort entstehen keine doppelten Einzelvorschläge; vermuteter Randfall ohne Folgen.
- K13: Die Arbeitsanweisung begrenzt auf höchstens drei Lesarten und drei Synonyme, der Checker setzt keine Grenze durch. Bei einer längeren Antwort zeigt die Auswahl entsprechend mehr Knöpfe; kein Fehler, nur zur Kenntnis.

REVIEW-ERGEBNIS: BESTANDEN

Nach dem Review (Stand e1fa934):
- K13 behoben: Im Zweig mit Auswahl der Lesarten setzt WordAssist den Zustand jetzt aus dem aktuellen Stand wie finish (Meldung und offene Felder früherer Versuche verschwinden). Test: the choice of readings shows no outcome of an earlier try.
- K13 behoben: Nur eine Lesart kann die Bedeutung der Anfrage wiederholen, eine zweite gilt als Dublette. Test: only one reading can repeat the meaning of the request.
- K13 Grenze von drei Lesarten und drei Synonymen: bewusst nicht im Prüfer erzwungen; mehr Knöpfe in der Auswahl sind kein Fehler.
- K10: Folge-Task SG-106 auf main angelegt (Prüfung am echten Modell; nur der Entwickler kann sie mit echtem Key ausführen).
- K2 und K3: Hinweise bleiben stehen, Begründung siehe oben.
- Prüfung: assembleDebug, testDebugUnitTest, spotlessCheck, lint grün (--no-daemon), QuickModeUiTest und ManualSharingTest erneut im Emulator grün.

### Review SG-105 (Projektmanager, 2026-12-27)

Geprüft: Branch sg-105-ki-schnellmodus, Stand 33c9075

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
| K3 Definition of Done | Hinweis |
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

Belege (Schwerpunkt Commit 33c9075, übrige Punkte unverändert gegenüber dem Review von e1fa934):
- K1: Zwei Commits `SG-105: …` ab Basis e7fbbee (`git log --oneline main..HEAD`), keine fremden Commits.
- K4: `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL (Kompilierung und Tests up-to-date auf diesem Stand, spotlessKotlin und lint ausgeführt). Keine Hook- oder tools-Dateien im Diff.
- K5: Beide Korrekturen haben neue Tests: `only one reading can repeat the meaning of the request` (WordSuggestionCheckerTest) und `the choice of readings shows no outcome of an earlier try` (WordAssistTest). Kein Test gelöscht oder gelockert (`git show 33c9075 -- app` nur Ergänzungen in den Tests).
- K9: Status Done, Assignee @claude, Plan, Notizen mit Nachtrag zum Review, Final Summary; Task-Datei im Diff.
- K10: Folge-Task SG-106 (Prüfung am echten Modell) liegt auf main (`git show main:backlog/tasks`), in den Notizen genannt.
- K11: Neuer Commit enthält nur Code, Tests und Task-Notizen, keine Pfade, Namen oder Keys; Autor-Adresse ist GitHub-noreply.
- K12: Noch kein PR (`gh pr list --head sg-105-ki-schnellmodus` leer). Der Diff berührt nichts von der Sperrliste, `low-risk` ist zulässig.
- K13: WordAssist.request (WordAssist.kt Zeile 253 bis 265) setzt im Zweig `result.unclear` den Zustand jetzt per `mutable.update` aus dem aktuellen Stand und leert message, missing, suggestions, accepted und invalid wie `finish`; beide Szenarien aus dem vorigen Review (Meldung abgebrochen, veraltete offene Felder) sind damit behoben und durch den neuen Test abgedeckt. Dass `draft` weiter aus `current.draft` gefaltet wird, ist korrekt: Jede Eingabe während der Anfrage ruft `update` und damit `cancel`, die Antwort verfällt dann. WordSuggestionChecker.check (WordSuggestion.kt Zeile 197 bis 243): `queryReadingFound` lässt nur die erste Lesart mit der Bedeutung der Anfrage gelten, eine zweite fällt samt Übersetzungen als Dublette weg; der Test prüft Lesarten und Ablehnungsgründe (zwei DUPLICATE). Keine neuen Funde in den geänderten Funktionen. Die nicht erzwungene Grenze von drei Lesarten und drei Synonymen ist in den Notizen bewusst entschieden.

Blockierend:
- keine

Hinweise:
- K2 (AC1): Unverändert gegenüber dem vorigen Review: Der Vorher-Wert 26 steht als Konstante in QuickModeComparisonTest, beide Messungen beruhen auf gebauten Fake-Antworten; die Prüfung am echten Modell folgt mit SG-106.
- K3 (DoD 4): Unverändert: Die UI ist über den instrumentierten Test QuickModeUiTest im Emulator geprüft (erneut grün laut Notizen), nicht über die laufende App mit Fake-Key. Der Entwickler entscheidet, ob ihm der Testnachweis genügt.

REVIEW-ERGEBNIS: BESTANDEN

Nach dem Rebase auf main (SG-95.2 mit Foto-Lektionen kam dazu): Die CI des PR scheiterte, weil ai/v2 die neuen Dateien photo-lesson.* aus ai/v1 fehlten (PhotoLessonServiceTest, IllegalStateException in AiPrompts). Die Dateien sind unverändert nach ai/v2 kopiert, PhotoLessonServiceTest liest das Schema jetzt aus ai/v<PROMPT_VERSION>, doc-13 nennt v2. Prüfung danach: assembleDebug, testDebugUnitTest (inkl. PhotoLessonServiceTest), spotlessCheck, lint grün (--no-daemon).

### Review SG-105 (Projektmanager, 2026-12-27)

Geprüft: Branch sg-105-ki-schnellmodus (PR #113), Stand fd7ac3d

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
| K3 Definition of Done | Hinweis |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | Hinweis |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok |

Belege (Schwerpunkt Commit fd7ac3d nach dem Rebase, übrige Punkte unverändert gegenüber dem Review von 33c9075):
- K1: Vier Commits `SG-105: …` ab Basis c35d6c3 (= origin/main), keine fremden Commits (`git log --oneline c35d6c3..HEAD`).
- K4: `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL (Kompilierung und testDebugUnitTest up-to-date auf diesem Stand, spotlessKotlin und lint ausgeführt). Keine Hook- oder tools-Dateien im Diff. Die Checks von PR #113 gehören noch zum alten Kopf 8c56ebe, der neue Stand ist nicht gepusht.
- K6: `git diff --no-index --stat app/src/main/assets/ai/v1 app/src/main/assets/ai/v2` zeigt nur word-suggestion.md und word-suggestion.schema.json; photo-lesson.md, photo-lesson.es.md und photo-lesson.schema.json sind in v2 identisch mit v1, ebenso Lückensätze und Geschichten. PROMPT_VERSION wird nur im Anfrageprotokoll mitgeschrieben (PhotoLessonService Zeile 175, GapSentenceGenerator, StoryService, WordSuggestionService); keine gespeicherte Lektion hängt an der Version.
- K5/K12: PhotoLessonServiceTest liest das Schema jetzt aus `ai/v${AiPrompts.PROMPT_VERSION}/` wie AiPromptsTest (Zeilen 64 und 153); die Prüfung bleibt gleich streng, kein Test gelöscht oder gelockert. Kein Test verweist mehr fest auf ai/v1 (Grep `assets/ai/` in app/src).
- K7: doc-13 (Umsetzung SG-95.2, Arbeitsanweisung) nennt jetzt ai/v2 und begründet den Wechsel mit SG-105 und doc-3 E20.
- K9: Status Done, Assignee @claude, Plan, Notizen mit Nachtrag zum Rebase, Final Summary; Task-Datei im Diff.
- K11: Neuer Commit enthält nur Assets, Test, doc-13 und Task-Notizen, keine Pfade, Namen oder Keys; Autor-Adresse ist GitHub-noreply.
- K12: PR #113 hat Label low-risk, Titel im Format, Beschreibung nach Vorlage. Der Diff berührt nichts von der Sperrliste (keine Lerner-DB-Entities, kein Manifest, keine Version, nichts unter .github oder .claude). Dieses Review deckt den letzten Code-Stand fd7ac3d ab.
- K13: Einzige Code-Änderung ist der Pfad im Test (PhotoLessonServiceTest Zeile 150 bis 153, Import von AiPrompts vorhanden); die kopierten Assets sind byte-gleich. Keine neuen Funde.

Blockierend:
- keine

Hinweise:
- K2 (AC1): Unverändert: Der Vorher-Wert 26 steht als Konstante in QuickModeComparisonTest, beide Messungen beruhen auf gebauten Fake-Antworten; die Prüfung am echten Modell folgt mit SG-106.
- K3 (DoD 4): Unverändert: Die UI ist über den instrumentierten Test QuickModeUiTest im Emulator geprüft, nicht über die laufende App mit Fake-Key. Nach dem Rebase ist dieser Test laut Notizen nicht erneut gelaufen; der neue Commit ändert keine UI.
- K12: Die PR-Beschreibung nennt unter Änderungen nur „Lückensätze und Geschichten unverändert kopiert“; die Foto-Lektion (photo-lesson.*, PhotoLessonServiceTest, doc-13) aus dem neuen Commit fehlt dort (`gh pr view 113 --json body`).

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Der KI-Schnellmodus fragt deutlich seltener nach. Die Arbeitsanweisung v2 liefert Lesarten statt einer flachen Liste von Bedeutungen: Gleichbedeutende Übersetzungen werden weitere Bedeutungen und lösen keine Rückfrage mehr aus. Bei tatsächlich verschiedenen Lesarten wählt der Nutzer eine anhand der deutschen Bedeutung, vorher wird nichts gespeichert. Unvollständige Antworten füllen alle geprüften Felder ins Formular und nennen die offenen Felder, ohne Eingaben zu überschreiben. Im festen Satz von 12 Wörtern sinken die von Hand auszufüllenden Pflichtfelder von 26 auf 2, die automatischen Speicherungen steigen von 2 auf 10. Dubletten, Hinweispflicht, Ausfälle und ungültige Daten speichern nichts und sind mit Fake-Antworten getestet.
<!-- SECTION:FINAL_SUMMARY:END -->
