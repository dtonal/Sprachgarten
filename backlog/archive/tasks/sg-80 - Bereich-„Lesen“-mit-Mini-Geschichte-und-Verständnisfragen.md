---
id: SG-80
title: Bereich „Lesen“ mit Mini-Geschichte und Verständnisfragen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-21T19:18:16Z'
updated_date: '2026-12-22T13:43:58Z'
labels:
  - ki
  - ui
milestone: m-2
dependencies:
  - SG-78
documentation:
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
priority: high
type: feature
ordinal: 69000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Umsetzung von doc-12 I3, I8.3 und I11.2 (SG-41): Ein eigener Bereich „Lesen“ außerhalb der Sitzung erzeugt auf Wunsch eine Mini-Geschichte aus dem eigenen Wortschatz, mit Antippen zum Nachschlagen, Übersetzung je Satz, Vorlesen und Verständnisfragen. Die Geschichte ändert keinen Lernstand.

Umfang:
- Einstieg über den Startbildschirm; „Neue Geschichte“ mit Wartehinweis und Abbrechen, ein automatischer Neuversuch bei durchgefallener Prüfung (I3.1); deaktiviert mit Grund ohne Key, ohne Netz oder bei Tageslimit (I9).
- Zielwörter nach I3.2 (core.session), Eingabedaten nach I5, Prüfung nach I7 aus SG-77.
- Antippen: Angaben aus dem Lexikon, sonst aus dem Glossar mit Hinweis „Erklärung von der KI“; Übersetzung je Satz; Vorlesen über core.audio (I3.3).
- Verständnisfragen: 2–3 Auswahlfragen, ohne Wirkung auf Lernstand (I3.4).
- Archiv der letzten 20 Geschichten in der Inhalts-DB, offline lesbar (I3.5); „Geschichte melden“ (I8.3).
- Lesedaten in der Lerner-DB (I11.2), echte Migration.
- Texte nur über strings.xml; CHANGELOG.md ergänzen.

UI-Änderung: im Emulator mit dem Fake prüfen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 „Lesen“ erzeugt auf Wunsch eine geprüfte Geschichte nach doc-12 I3.1/I3.2 und ist ohne Key, Netz oder bei Tageslimit mit Grund deaktiviert
- [x] #2 Antippen, Übersetzung je Satz und Vorlesen funktionieren nach I3.3; Angaben aus dem Lexikon haben Vorrang vor dem Glossar
- [x] #3 Verständnisfragen werden angezeigt und ausgewertet, ohne Lernstand und FSRS zu ändern (I3.4)
- [x] #4 Die letzten 20 Geschichten bleiben offline lesbar; gemeldete verschwinden (I3.5, I8.3)
- [x] #5 Lesedaten stehen in der Lerner-DB (I11.2, echte Migration); die Oberfläche ist im Emulator mit dem Fake geprüft
- [x] #6 „Lesen“ schaltet sich nach doc-12 I3.6 frei und zeigt vorher den Fortschritt ohne Anfrage; bis 300 bekannte Wörter sind Geschichten kürzer (I3.2)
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
1. lang.api: LanguageModule.readingUnlockUnits (Standard leer), lang.es liefert es.satz.aussage, es.nomen.genus-artikel, es.praes.ar, es.verb.ser (I3.6).
2. core.session: StoryRules (storyMinKnownWords, storyTargetWords, storyAutoRetries, storyArchiveSize, letzte 3 Geschichten für Zielwörter, letzte 5 Titel); ReadingUnlock (Bedingungen I3.6, nur Einheiten, die im Lexikon-Katalog stehen; einmal frei bleibt frei); StoryTargetWords (Status im Training ab Stufe 2, niedrigste Abrufwahrscheinlichkeit, ohne Zielwörter der letzten 3 Geschichten). JVM-Tests.
3. core.learner: FormMatcher liefert Wörter mit ihrer Lage im Satz (Wortfolge nach Leerzeichen), match() bleibt gleich; StoryWordLookup erzeugt je Satz antippbare Abschnitte mit Angaben aus dem Lexikon (Grundform, Hauptbedeutung, Zelle über cellLabel), sonst aus dem Glossar (Hinweis KI). Tests.
4. core.ai: AiPrompts.story(StoryInput) mit Assets ai/v1/story.md, story.es.md, story.schema.json (neue Dateien, bestehende Texte unverändert, deshalb PROMPT_VERSION bleibt 1); FakeAiClient baut die Geschichte aus Zielwörtern und bekanntem Wortschatz der Anfrage, damit sie im Emulator die Prüfung besteht.
5. core.data.content: Inhalts-DB Version 2 mit Tabelle story (Archiv, angefragte Zielwörter, zuletzt gelesen), StoryArchiveRepository (höchstens 20, Löschen bei Meldung); StoryGenerator: Freischaltung prüfen, Eingaben nach I5, Anfrage über AiService, Prüfung mit AiContentChecker.checkStory, ein automatischer Neuversuch (Anlass AUTO_RETRY), Anfrageprotokoll mit allen Gründen.
6. core.data.learner: Version 7 mit echter Migration: reading_unlock (Sprache, Zeitpunkt), story_reading (je Öffnen: Geschichte, Anfrage, Zeitpunkt, aktive Lesezeit, bis zum Ende gescrollt, Übersetzungen, Vorlese-Aufrufe; beim Öffnen angelegt, beim Schließen/Pausieren nachgetragen), story_word_tap, story_answer, ai_report (Meldungen nach I11.1, für SG-79 mitnutzbar). Repository und Migrationstest.
7. core.data: NetworkStatus über ConnectivityManager (Netz vorhanden ja/nein).
8. core.ui.reading: ReadingViewModel und ReadingScreen: Freischalt-Fortschritt, Neue Geschichte (deaktiviert mit Grund: kein Key/abgelehnt, kein Netz, Tageslimit), Warten mit Abbrechen, Fehlerhinweis mit Nochmal versuchen, Archivliste; Geschichte mit antippbaren Wörtern, Übersetzung je Satz, Vorlesen (Satz und ganz), Verständnisfragen, Melden mit optionalem Grund. Einstieg vom Startbildschirm, Texte in strings.xml.
9. CHANGELOG, doc-12 Umsetzungsnotiz (I3.7) und CLAUDE.md/doc-3 nur falls nötig; Build, Tests, spotless, lint, Emulator mit dem Fake.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-21 aus SG-41: Freischaltung von „Lesen“ nach doc-12 I3.6 (ab 150 bekannten Wörtern und den Präsens-Einheiten aus dem Sprachmodul, einmalig in der Lerner-DB gespeichert; vorher Fortschrittsanzeige ohne Anfrage) und kürzere Geschichten bis 300 bekannte Wörter (I3.2) gehören zum Umfang.

2026-12-22 Umsetzung (Claude):
- Aufbau und offene Punkte von doc-12 sind in der neuen Umsetzungsnotiz I3.7 festgehalten (Arbeitsanweisung, Freischaltung, Zielwörter, Neuversuch, Archiv, Antippen, Lesedaten, Meldungen). Zum Nachlesen im Code: `core.session.StoryPlanning`, `core.learner.StoryWords`, `core.data.content.StoryService`/`StoryArchive`, `core.data.learner.ReadingLog`, `core.ui.reading`.
- Arbeitsanweisung: `story.md`, `story.es.md` und `story.schema.json` neu in `assets/ai/v1/`. Die Lückensatz-Texte sind unverändert, deshalb bleibt `AiPrompts.PROMPT_VERSION` 1 (die CLAUDE.md-Regel betrifft Textänderungen, hier kamen nur Dateien dazu).
- Lerner-DB Version 7 mit echter Migration 6→7: `reading_unlock`, `story_reading`, `story_word_tap`, `story_answer`, `ai_report`. Die SQL-Befehle sind aus dem exportierten Schema 7 übernommen; der Migrationstest prüft gegen das Schema. `ai_report` ist für SG-79 (Melden von Lückensätzen) mitgedacht.
- Inhalts-DB Version 2 mit Tabelle `story` (Archiv, höchstens 20 je Sprache).
- Fund im Emulator: Das Upgrade der Inhalts-DB von 1 auf 2 stürzte ab („A migration from 1 to 2 was required“). Ursache: `fallbackToDestructiveMigrationOnDowngrade` nach `fallbackToDestructiveMigration` schränkt den Rückfall auf Downgrades ein. Behoben, indem nur noch `fallbackToDestructiveMigration(dropAllTables = true)` gesetzt ist; `ContentDatabaseTest` prüft jetzt Upgrade und Downgrade (der neue Upgrade-Test schlug mit dem alten Builder fehl). Bisher fiel das nicht auf, weil content.db erst jetzt eine zweite Version bekommt.
- „Abbrechen“ beim Warten beendet nur das Warten. Die Anfrage läuft weiter, weil sie bezahlt ist und zum Tageslimit zählt; sie steht im Anfrageprotokoll und landet bei bestandener Prüfung im Archiv. Neue Geschichte während einer solchen Anfrage wartet auf dieselbe.
- Netzstatus über `NetworkStatus`/`AndroidNetworkStatus` (ConnectivityManager). `ACCESS_NETWORK_STATE` bringt WorkManager schon ins zusammengeführte Manifest, `AndroidManifest.xml` ist unverändert.
- Eigene Wörter zählen für Freischaltung und Zielwörter noch nicht, wie bei den Lückensätzen (SG-88).
- Der Sprachhinweis im Lesebereich ist die bestehende Komponente `SpeechHint` mit dem Text „Bis dahin geht das Training ohne Ton weiter“, wie auf dem Startbildschirm. Für „Lesen“ nicht ganz passend, aber gleich wie dort; nicht geändert.
- Lint: einzige neue Warnung PluralsCandidate für `reading_locked_words` (Zahl ab 150 bzw. „du kennst 4“, kein Singular nötig); die übrigen Warnungen gab es schon vorher.

Emulator (Pixel_8_API_35, Debug-Build mit FakeAiClient, kein echter Key), Screenshots unter captures/sg-80/:
- 01 Start mit „Lesen“; die Lerner-DB des Emulators wurde von 6 auf 7 migriert.
- 02 gesperrt: Fortschritt „du kennst 4“ und fehlende Einheiten, ohne Anfrage.
- Für die Freischaltung wurden im Emulator 160 Einträge auf Stufe 2 und die vier Einheiten per sqlite3 gesetzt, danach wurde der vorherige Stand der Lerner-DB wiederhergestellt.
- 03 frei, 04 neue Geschichte (vom Fake, Prüfung bestanden), 05 Wortkarte (ser → sein aus dem Lexikon), 06 Übersetzung, 07/08 Fragen mit Auswertung, 09 Archiv.
- 10 ohne Netz: „Neue Geschichte“ mit Grund deaktiviert, Archiv lesbar; 11/12 Melden mit Grund, Geschichte verschwindet.
- In der DB geprüft: reading_unlock, story_reading (aktive Zeit, Ende, Übersetzungen), story_word_tap (es-000005, Zielwort), story_answer (Antwortzeit), ai_report (SOLUTION_WRONG, Inhalt als JSON), ai_request STORY/ON_DEMAND/SUCCESS; entry_progress unverändert.
- Sprachausgabe: Die spanische Stimme fehlt im Emulator, der Hinweis erscheint; Vorlesen ist über FakeSpeechOutput in den ViewModel-Tests abgedeckt.

DoD:
- #1–#3 `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint` grün (22.12.2026, nach dem letzten Code-Stand).
- #4 Emulator wie oben.
- #6 Diff ohne private Daten geprüft; nur Fake-Keys in Tests.

### Review SG-80 (Projektmanager, 2026-12-22)

Geprüft: Branch sg-80-lesen, Stand 96ed034

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok (Hinweis) |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt (noch kein PR) |
| K13 Code-Qualität und Korrektheit (nur lokal) | blockiert |

Blockierend:
- K13: Eine geöffnete Archiv-Geschichte wird beim Eintreffen einer laufenden Anfrage ersetzt, ohne dass ihre Öffnung nachgetragen wird; die aktive Lesezeit dieser Öffnung geht still verloren. Ablauf: „Neue Geschichte“ tippen; während des Wartens bleibt die Archivliste sichtbar und antippbar (`ReadingScreen.kt` Z. 145-150, `NewStory` kehrt nur aus seiner eigenen Spalte zurück). Geschichte A aus dem Archiv öffnen (`ReadingViewModel.open` -> `show`, legt die Öffnung mit `activeMillis = 0` an), 30 s lesen. Die Anfrage kommt zurück, `showResult` ist noch true (`ReadingViewModel.kt` Z. 142-144), `show(neue Geschichte)` setzt `reading`, `activeBefore` und `foregroundSince` neu (Z. 322-330), ohne vorher `saveReading()` für A aufzurufen. Die Zeile von A in `story_reading` behält `active_millis` 0 (bzw. den Stand der letzten Zählung), und der Lesende wird ohne eigene Aktion aus A in die neue Geschichte versetzt; Sprachausgabe von A wird nicht gestoppt. Das widerspricht dem Klassenkommentar („brought up to date with every change, so the counts survive“) und doc-12 I3.7 („bei jeder Änderung, beim Schließen und beim Wechsel in den Hintergrund nachgetragen“). Abhilfe z. B.: in `show()` eine offene Öffnung zuerst wie in `close()` sichern, oder das Archiv während des Wartens sperren bzw. das Ergebnis bei offener Geschichte nur ins Archiv legen; dazu ein ViewModel-Test.

Hinweise:
- K2/K7: „Abbrechen“ beendet nur das Warten, die Anfrage läuft weiter und landet bei bestandener Prüfung im Archiv, ohne angezeigt zu werden. doc-12 I3.1 sagt „die Anfrage lässt sich abbrechen“, I3.5 „gilt als gelesen, sobald sie angezeigt wurde“. Die Abweichung ist in doc-12 I3.7 und den Notizen begründet (Anfrage bezahlt, zählt zum Tageslimit) und plausibel; der Entwickler sollte die Auslegung beim Merge bestätigen (Entscheidungsbedarf).
- K7/K13: Die „letzten 3 Geschichten“ für den Ausschluss von Zielwörtern ergeben sich aus der Archivreihenfolge nach letztem Lesen (`StoryService.newStory` Z. 133-137, `StoryDao.latest` sortiert nach `read_at`). Wer eine alte Geschichte erneut öffnet, schließt damit deren Zielwörter wieder aus und gibt die einer neueren frei. doc-12 I3.2 meint vermutlich die zuletzt erzeugten; I3.7 legt das nicht eindeutig fest (Entscheidungsbedarf, ggf. nach `created_at` sortieren).
- K13 (Performance): `StoryService.words` und `newStory` bauen den `FormIndex` über das ganze Lexikon und prüfen die Geschichte im `viewModelScope`, also auf dem Main-Thread (die Room-Aufrufe selbst sind suspend). `SearchViewModel` legt vergleichbare Arbeit auf `Dispatchers.Default`. Bei größerem Lexikon kann das Öffnen einer Geschichte kurz ruckeln.
- K13 (klein): `RoomStoryArchiveRepository.add` führt `insert` und `trim` ohne Transaktion aus; `ReadingViewModel.report` lässt bei schnellem Doppeltippen auf „Melden“ zwei Meldungen zu. Beides ohne spürbare Folgen.
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` mit BUILD SUCCESSFUL (Aufgaben großteils up-to-date aus dem Lauf auf demselben Stand). Neue Lint-Warnung PluralsCandidate für `reading_locked_words`, in den Notizen begründet.
- K10: Die Notizen verweisen für „eigene Wörter zählen bei Freischaltung und Zielwörtern noch nicht“ auf SG-88; SG-88 nennt in Titel und Kriterien aber nur die Lückensätze. Entweder SG-88 auf main um „Lesen“ erweitern oder einen eigenen Folge-Task anlegen.
- K6/UI (Information): Der Sprachhinweis in „Lesen“ nutzt `SpeechHint` mit dem Text zum Training („Bis dahin geht das Training ohne Ton weiter“); in den Notizen benannt, für „Lesen“ nicht ganz passend.

REVIEW-ERGEBNIS: BLOCKIERT

2026-12-22 Befunde aus dem Review behoben (Claude):
- K13 blockierend: Kommt eine Anfrage zurück, während eine Geschichte aus dem Archiv offen ist, bleibt diese offen, und die neue landet nur im Archiv. `show()` sichert außerdem eine noch offene Lesung und stoppt die Sprachausgabe, bevor es eine andere Geschichte zeigt. Neuer ViewModel-Test (aktive Lesezeit 30 s bleibt erhalten); er schlug ohne die Korrektur fehl.
- K7/K13 „letzte 3 Geschichten“: Gezählt wird jetzt nach Erstellung, nicht nach letztem Lesen (gilt auch für die letzten 5 Titel). Neuer Test in `StoryServiceTest`; doc-12 I3.7 ergänzt.
- K13 klein: Doppeltippen auf „Melden“ erzeugt nur noch eine Meldung.
- Offen gelassen: Transaktion um `insert`/`trim` im Archiv (nur Zwischenspeicher, höchstens eine Geschichte zu viel) und `FormIndex` auf dem Main-Thread (beim Testlexikon nicht spürbar; gehört, wenn nötig, zu einem eigenen Task).
- Entscheidungsbedarf für den Entwickler: „Abbrechen“ beendet nur das Warten, die bezahlte Anfrage läuft zu Ende und landet im Archiv (doc-12 I3.7). Eigene Wörter bei Freischaltung und Zielwörtern von „Lesen“: SG-88 nennt bisher nur die Lückensätze; Erweiterung von SG-88 oder eigener Folge-Task.
- `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint` danach erneut grün.

### Review SG-80 (Projektmanager, 2026-12-22)

Geprüft: Branch sg-80-lesen, Stand b554048

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok (Hinweis) |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt (noch kein PR) |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
keine

Hinweise:
- K13 (Nachprüfung des blockierenden Befunds aus Stand 96ed034, behoben): `ReadingViewModel.newStory` zeigt das Ergebnis nur noch, wenn keine Geschichte offen ist (`ReadingViewModel.kt` Z. 145-146); `show()` sichert eine noch offene Lesung und stoppt die Sprachausgabe, bevor es eine andere Geschichte zeigt (Z. 327-330). Der neue Test `a story read from the archive while waiting stays open and keeps its reading time` in `ReadingViewModelTest` belegt 30 000 ms aktive Lesezeit. Ebenfalls behoben: Doppeltippen auf „Melden“ (Z. 299, Guard über `reporting`-Job) und die „letzten 3 Geschichten“ bzw. letzten 5 Titel nach Erstellung (`StoryService.kt` Z. 133-134, 138, 167; `StoryDao.latest` liefert das ganze Archiv ohne LIMIT, die Sortierung im Speicher ist also vollständig), mit Test in `StoryServiceTest` und Ergänzung in doc-12 I3.7.
- K13 (klein, ohne Entscheidungsbedarf): `show()` prüft `reading != null` vor dem Suspendieren in `stories.words`. Starten zwei `show()` fast gleichzeitig (Ergebnis trifft bei leerer Ansicht ein und der Lesende tippt im selben Moment eine Archiv-Geschichte an), sichert die zweite die erste nicht nach; deren Öffnung behält nur die wenigen Millisekunden bis zum Wechsel. Folgen vernachlässigbar.
- K13 (offen gelassen, in den Notizen begründet): `insert`/`trim` im Archiv ohne Transaktion (`RoomStoryArchiveRepository.add`) und `FormIndex`-Aufbau sowie Prüfung im `viewModelScope` auf dem Main-Thread (`StoryService.words`, `newStory`). Bei großem Lexikon kann das Öffnen kurz ruckeln; ggf. eigener Task.
- K2/K7 (Entscheidungsbedarf, unverändert): „Abbrechen“ beendet nur das Warten, die bezahlte Anfrage läuft zu Ende und landet im Archiv; dasselbe gilt jetzt, wenn beim Eintreffen eine Archiv-Geschichte offen ist. Die neue Geschichte steht dann mit `read_at` = Erstellung oben im Archiv, obwohl sie nie angezeigt wurde, während doc-12 I3.1 „die Anfrage lässt sich abbrechen“ und I3.5 „gilt als gelesen, sobald sie angezeigt wurde“ sagen. Die Auslegung steht in doc-12 I3.7 und ist plausibel; der Entwickler bestätigt sie beim Merge.
- K10 (Entscheidungsbedarf, unverändert): Die Notizen und doc-12 I3.7 verweisen für „eigene Wörter zählen bei Freischaltung und Zielwörtern noch nicht“ auf SG-88; SG-88 nennt bisher nur die Lückensätze. SG-88 auf main erweitern oder eigenen Folge-Task anlegen.
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` auf b554048: BUILD SUCCESSFUL (Aufgaben up-to-date aus dem Lauf der Sitzung auf demselben Stand). Neue Lint-Warnung PluralsCandidate für `reading_locked_words`, in den Notizen begründet.
- K6/UI (Information): Der Sprachhinweis in „Lesen“ nutzt `SpeechHint` mit dem Trainingstext; in den Notizen benannt.

REVIEW-ERGEBNIS: BESTANDEN

2026-12-22 Entscheidungen des Entwicklers nach dem PR (Claude):
- „Abbrechen“ beendet nur das Warten, die Anfrage läuft zu Ende und landet im Archiv: bestätigt. doc-12 I3.1 und I3.7 entsprechend angepasst.
- Eigene Wörter im Bereich „Lesen“: SG-88 ist gemergt und deckt nur die Lückensätze ab; Folge-Task SG-89 auf main angelegt. Verweise in doc-12 I3.7 und im Code-Kommentar von `StoryService` zeigen jetzt auf SG-89 und doc-3 E20.
- Branch auf main mit SG-88 und SG-89 rebased (Konflikt nur in CHANGELOG.md). `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint` danach grün.

### Review SG-80 (Projektmanager, 2026-12-22)

Geprüft: Branch sg-80-lesen, Stand ebf41cf (PR #85, dort noch Stand ea8fe70)

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok (Hinweis) |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok (Hinweis) |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | Hinweis |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
keine

Hinweise:
- K7/K13 (Zusammenführung mit SG-88, geprüft, stimmig): Der Branch enthält nach dem Rebase nur die eigenen vier Commits auf Basis 507447f (Backlog: SG-89 anlegen). In `GapSentenceGenerator.kt` ändert der Branch gegenüber main nur die Auslagerung von `unlockedUnitInputs` (Z. 321, 399-408); die SG-88-Logik (personal.db über `TrainingVocabulary`, `knownPersonal`, Formtabellen eigener Wörter, Z. 228-296) ist unverändert, `GapSentenceGeneratorTest` aus SG-88 steht nicht im Diff und läuft grün. `StoryService.snapshot` filtert den Lernstand auf Lexikon-Einträge (`StoryService.kt` Z. 322-323), damit gehen keine eigenen Wörter in Freischaltung, Zielwörter oder Anfrage. Das deckt sich mit doc-12 I5 (aus SG-88: „Geschichten erhalten keine eigenen Wörter aus der privaten Datenbank“), doc-3 E20 (SG-86: „Für Geschichten gilt diese Ausnahme nicht“) und doc-12 I3.7 mit Verweis auf SG-89. SG-88 hat die Lerner-DB nicht geändert (`LearnerDatabase.kt` nicht in `git diff b554048 HEAD`), Version 7 und `Migration6To7` bleiben gültig. CHANGELOG: SG-80-Eintrag steht neu oben unter „Noch nicht ausgeliefert“, der SG-88-Eintrag zu eigenen Wörtern in Lückensätzen ist erhalten.
- K2/K7/K10 (früherer Entscheidungsbedarf, erledigt): „Abbrechen“ beendet nur das Warten, vom Entwickler bestätigt und in doc-12 I3.1 Punkt 2 und I3.7 nachgezogen. Eigene Wörter in „Lesen“: Folge-Task SG-89 liegt auf main (Teil der Basis 507447f), hängt von SG-80 ab und hält fest, dass die Übermittlung an den Anbieter eine Entscheidung mit Anpassung von E20 und I5 braucht.
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` auf ebf41cf: BUILD SUCCESSFUL (68 Aufgaben, 67 up-to-date aus dem Lauf der Sitzung auf demselben Stand). Neue Lint-Warnung PluralsCandidate für `reading_locked_words`, in den Notizen begründet. `gh pr checks 85` zeigt nur GitGuardian (pass) für den alten PR-Stand; CI und Claude-Review laufen erst nach dem Push von ebf41cf.
- K12: PR #85 steht auf ea8fe70, der lokale Branch ist davon abgewichen (Rebase, 8 und 3 Commits), also noch nicht gepusht. Die PR-Beschreibung nennt unter „Hinweise für das Review“ beide Entscheidungen noch als offen („SG-88 erweitern oder eigener Folge-Task“); nach dem Push auf den bestätigten Stand und SG-89 anpassen. Kein Label `low-risk`, zu Recht (CLAUDE.md, Lerner-DB-Migration).
- K9 (Information): Die erste Umsetzungsnotiz sagt noch „Eigene Wörter zählen für Freischaltung und Zielwörter noch nicht, wie bei den Lückensätzen (SG-88)“; seit SG-88 zählen sie bei Lückensätzen. Die letzte Notiz stellt das richtig, die alte Zeile ist nur historisch.
- K13 (offen gelassen, ohne Entscheidungsbedarf, unverändert seit b554048): `insert`/`trim` im Archiv ohne Transaktion (`RoomStoryArchiveRepository.add`), `FormIndex`-Aufbau und Prüfung im `viewModelScope` auf dem Main-Thread (`StoryService.words`, `newStory`), kleines Zeitfenster bei zwei fast gleichzeitigen `show()`-Aufrufen in `ReadingViewModel`.
- K6/UI (Information): Der Sprachhinweis in „Lesen“ nutzt `SpeechHint` mit dem Trainingstext; in den Notizen benannt.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Neuer Bereich „Lesen“ (doc-12 I3, I8.3, I11.2):
- Freischaltung nach I3.6 (150 bekannte Wörter und die vier Präsens-Einheiten aus `LanguageModule.readingUnlockUnits`), einmal gespeichert; vorher Fortschritt ohne Anfrage.
- „Neue Geschichte“ erzeugt über `AiService` eine Geschichte nach I5 mit Zielwörtern (ab Stufe 2, niedrigste Abrufwahrscheinlichkeit, nicht aus den letzten 3 Geschichten), prüft sie mit `AiContentChecker.checkStory`, versucht es bei Ablehnung einmal neu und protokolliert jede gesendete Anfrage mit allen Gründen. Unter 300 bekannten Wörtern sind Geschichten kürzer. Ohne Key, mit abgelehntem Key, ohne Netz oder am Tageslimit ist die Schaltfläche mit Grund deaktiviert.
- Lesen: Wörter antippen (Lexikon vor Glossar, mit Grundform, Bedeutung und Form), Übersetzung je Satz, Satz und ganze Geschichte vorlesen, freiwillige Verständnisfragen ohne Wirkung auf Lernstand und FSRS.
- Archiv der letzten 20 Geschichten in `content.db` (Version 2), offline lesbar; Melden mit optionalem Grund entfernt die Geschichte und speichert die Meldung.
- Lerner-DB Version 7 mit echter Migration: Freischaltung, Öffnungen mit aktiver Lesezeit, Antippen, Antworten und Meldungen (`ai_report`, auch für SG-79).
- Nebenbei behoben: Das Upgrade der Inhalts-DB stürzte ab, weil der destruktive Rückfall nur für Downgrades galt; Test für Upgrade und Downgrade ergänzt.
- Doku: doc-12 I3.7 (Umsetzung), doc-3 E7, CLAUDE.md, CHANGELOG.
- Geprüft: Build, alle Unit-Tests, spotless, lint, Emulator mit dem Fake (Screenshots unter captures/sg-80/).
<!-- SECTION:FINAL_SUMMARY:END -->
