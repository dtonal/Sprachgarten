---
id: SG-78
title: Inhalts-DB und Hintergrund-Erzeugung der KI-Lückensätze
status: Done
assignee:
  - '@claude'
created_date: '2026-12-21T19:18:07Z'
updated_date: '2026-12-22T11:20:47Z'
labels:
  - ki
milestone: m-2
dependencies:
  - SG-74
  - SG-77
documentation:
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
priority: high
type: feature
ordinal: 67000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Umsetzung von doc-12 I4, I5, I6, I9, I11.3 und I12 (SG-41): Die App erzeugt KI-Lückensätze vorab im Hintergrund und legt sie geprüft im Satzvorrat ab. Die Sitzung wartet nie auf eine Anfrage.

Umfang:
- Inhalts-DB als dritte Room-Datenbank (I12): Zwischenspeicher für Satzvorrat und Archiv der Geschichten, nicht im Backup, darf bei Schemaänderung neu angelegt werden. Verbindung nur über stabile IDs.
- Arbeitsanweisungen als versioniertes Asset (aiPromptVersion), Eingabedaten nach I5 (bekannter Wortschatz bis 400 Lemmata, freigeschaltete Einheiten mit Kurzregel für die Klasse „Hinweis“, vorhandene Sätze), Ausgabe nach dem Schema aus I6.
- Kandidaten nach I4.2 (fällig in den nächsten 2 Lerntagen, Lückenstufe, dünner Vorrat) in core.session.
- Auslöser nach I4.1: Sitzungsende und App-Start, nur mit Netz und Key, höchstens 3 Anfragen im Hintergrund pro Tag innerhalb des Tageslimits aus SG-74.
- Rückfall nach I9: keine Meldung im Training, nächster Anlass versucht es neu.
- Anfrageprotokoll in der Lerner-DB (I11.3), echte Migration.
- CLAUDE.md (Architekturregeln: drei Datenbanken) und doc-3 (E5, E6, E7, E9) an die Inhalts-DB anpassen.

Tests nur mit dem Fake bzw. nachgebautem Server aus SG-74, nie gegen die echte API.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Die Inhalts-DB ist als Zwischenspeicher angelegt, vom Backup ausgeschlossen und darf destruktiv neu angelegt werden; ein Test prüft die Backup-Regeln
- [x] #2 Die Hintergrund-Erzeugung läuft nach Sitzungsende und App-Start mit Netz und Key, wählt die Kandidaten nach doc-12 I4.2 und hält die Grenzen aus I4.1 ein
- [x] #3 Anfragen enthalten nur die Daten aus I5; die Arbeitsanweisung liegt versioniert als Asset
- [x] #4 Geprüfte Sätze landen im Satzvorrat, abgelehnte mit Grund im Anfrageprotokoll der Lerner-DB (echte Migration)
- [x] #5 Fehlerfälle aus I9 sind mit dem Fake getestet; das Training läuft ohne Netz und ohne Key unverändert
- [x] #6 CLAUDE.md und doc-3 beschreiben die dritte Datenbank
- [x] #7 Die Gegenform eines Kontrast-Lückensatzes darf auch dieselbe Zelle eines anderen bekannten Worts sein (ser/estar: es/está), umgesetzt im Prüfer aus SG-77 (AiContentChecker.isContrastForm) und in doc-12 I7.4/I7.7 nachgetragen
- [x] #8 Arbeitsanweisung und JSON-Schema der Lückensätze enthalten die optionale Liste names (doc-12 I6, festgelegt mit SG-77)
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
1. Prüfer (AK 7): AiContentChecker.isContrastForm lockern, Gegenform auch dieselbe Zelle eines anderen bekannten Worts ab Stufe 2 mit anderem Text; doc-12 I7.4/I7.7 nachtragen; KDoc von CheckedGapSentence (otherForms) angleichen. Tests.
2. Arbeitsanweisung und Schema (AK 3, 8): Arbeitsanweisung als versioniertes Asset (aiPromptVersion 1), sprachspezifischer Teil über lang.api/lang.es; JSON-Schema der Lückensätze mit optionaler Liste names. Eingabedaten nach I5 (Zielgegenstände, bekannter Wortschatz bis 400 Lemmata nach Häufigkeitsrang, freigeschaltete Einheiten mit Kurzregel bei Klasse Hinweis, vorhandene Sätze) als reiner Builder mit Unit-Tests.
3. Kandidaten nach I4.2 in core.session (fällig in 2 Lerntagen, Lückenstufe, zuletzt freigeschaltete Einheit, dünner Vorrat, Reihenfolge) mit Konfiguration nach I13 und Unit-Tests.
4. Inhalts-DB (AK 1): dritte Room-DB content.db in core.data.content, Satzvorrat mit stabilen IDs, destruktiv neu anlegbar; in backup_rules.xml und data_extraction_rules.xml ausgeschlossen; Test der Backup-Regeln.
5. Anfrageprotokoll (AK 4): neue Tabelle in der Lerner-DB nach I11.3 inkl. Ablehnungsgründe, echte Migration mit exportiertem Schema und Migrationstest.
6. Hintergrund-Erzeugung (AK 2, 5): Generator in core.data (Grenzen aus I4.1: je Anlass eine Anfrage, höchstens 3 pro Lerntag, App-Start nur ohne gelungene Erzeugung am Lerntag; Anfrage über AiService, Prüfung, Speichern, Protokoll; Rückfall nach I9 ohne Meldung). Ausführung per WorkManager mit Netz-Bedingung (neue Abhängigkeit, Hilt-Worker), Auslöser App-Start und Sitzungsende. Fehlerfälle mit FakeAiClient testen.
7. Doku (AK 6): CLAUDE.md (drei Datenbanken), doc-3 E5, E6, E7, E9; CHANGELOG falls auf dem Gerät spürbar.
8. Prüfen: Build, Unit-Tests, spotless, lint, Emulator (Debug mit Fake: Erzeugung nach App-Start und Sitzungsende, Training ohne Key unverändert).
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Entscheidung des Entwicklers vom 22.12.2026 (aus SG-77): Die Kontrast-Regel aus doc-12 I7.4 (Gegenform nur desselben Worts) wird für Kontraste zwischen zwei Wörtern gelockert, damit es.verb.ser-estar-adj KI-Sätze bekommen kann. Vorschlag für die Regel: Gegenform ist eine andere freigeschaltete Zelle desselben Worts oder dieselbe Zelle eines anderen bekannten Worts (ab Stufe 2) mit anderem Text; die genaue Fassung legt SG-78 fest.

Aus dem Review von SG-77: Die KDoc von CheckedGapSentence.sentence (core/learner/AiContent.kt) beschreibt otherForms noch als 'forms of the same entry'. Seit SG-77 gilt bei Form- und Kongruenz-Einheiten die engere Regel (nur Zellen der Ziel-Einheit, doc-12 I7.7). Beim nächsten Anfassen der Datei angleichen.

Umsetzung (SG-78):

- Prüfer (AK 7): Die Gegenform eines Kontrasts darf dieselbe Zelle eines anderen Worts ab Stufe 2 sein, wenn beide Wörter zu verschiedenen Voraussetzungen der Kontrast-Einheit gehören (ser: es.verb.ser, estar: es.verb.estar). So bleibt hablé als Gegenform zu desayuné beim Zeitkontrast ausgeschlossen. doc-12 I7.4/I7.7 nachgetragen, KDoc von CheckedGapSentence angeglichen.
- Arbeitsanweisung (AK 3, 8): Assets unter app/src/main/assets/ai/v1/ (Anweisung, spanische Hinweise, JSON-Schema mit names). Für die strukturierte Ausgabe sind im Schema alle Felder Pflicht, names und otherForms dürfen leer sein, contrastForm null. Der Parser aus SG-77 nimmt fehlende Felder weiter an. AiPrompts in core.ai baut die Anfrage nur aus den Daten nach I5.
- Klasse „Hinweis“: steht nicht im Lexikon, nur im Prüfwerkzeug. Neu ist LanguageModule.isStrictUnit (spanische Liste wie es_unitcheck.py). Kontrast-Einheiten gelten immer als Hinweis.
- Kandidaten (I4.2): GapSentenceCandidates und AiGenerationRules in core.session. Offene Stellen sind in doc-12 I4.4 festgehalten (Horizont, Lückenstufe je Leiter, sichtbare Sätze).
- Inhalts-DB (AK 1): content.db in core.data.content, destruktiv neu anlegbar, ohne exportiertes Schema, nicht im Backup (Regeln schließen nur ein). Der Migrationstest, der fallbackToDestructiveMigration verbietet, nimmt nur ContentDatabase.kt aus. Damit ist ein Test gelockert, mit Begründung in doc-3 E7.
- Anfrageprotokoll (AK 4): Tabellen ai_request und ai_rejection, Lerner-DB Version 6 mit Migration 5→6 und exportiertem Schema. Protokolliert werden nur gesendete Anfragen. Abgelehnte Sätze stehen mit Grund, Ziel und Text im Protokoll.
- Hintergrund (AK 2, 5): GapSentenceGenerator, WorkManager (neue Abhängigkeiten work-runtime-ktx 2.12.0, hilt-work 1.4.0, work-testing) mit Netz-Bedingung und Hilt-Worker. Auslöser sind App-Start (StartViewModel) und Sitzungsende (TrainingViewModel) über AiContentTrigger. Die Application konfiguriert WorkManager, der Standard-Initializer ist im Manifest abgeschaltet. WorkManager bringt per Manifest-Merge eigene Berechtigungen mit (u. a. ACCESS_NETWORK_STATE, WAKE_LOCK, RECEIVE_BOOT_COMPLETED).
- Fake: Im Debug-Build baut FakeAiClient die Lückensätze aus der Anfrage, damit der Satzvorrat im Emulator gefüllt wird. Ohne lesbare Eingabe bleibt das feste Beispiel.
- Doku (AK 6): CLAUDE.md (jetzt vier Datenbanken, weil personal.db aus SG-83 schon die dritte ist), doc-3 E5, E6, E7, E9, doc-12 I4.4, I6, I11.3, I12, CHANGELOG.

Beobachtungen:
- Einträge ohne Lückensatz im Lexikon haben Endstufe 3 und bekommen deshalb nach I4.2 keine KI-Sätze. Ob KI-Sätze die Endstufe heben, gehört zu SG-79.
- Eigene Vokabeln aus personal.db sind noch keine Kandidaten und zählen nicht zum bekannten Wortschatz der Anfrage. Sie trainieren bisher nicht.
- Emulator: Das private Lexikon-Asset aus local.properties hat noch Schema 3, die App erwartet seit SG-62 Schema 4. Die APK stürzt damit beim Öffnen des Lexikons ab, unabhängig von SG-78. Für den Nachweis wurde im Worktree mit dem Testlexikon gebaut. Das private Lexikon muss vor der nächsten Auslieferung neu gebaut werden.

Prüfungen: assembleDebug, testDebugUnitTest, spotlessCheck und lint grün. Lint meldet nur Versionshinweise wie bisher. Emulator (Pixel_8_API_35, Debug mit Fake, Testlexikon): Die vorhandene Lerner-DB migriert auf Version 6, content.db wird angelegt. Der Worker läuft nach App-Start und Sitzungsende (Logcat „Gap sentences on APP_START/SESSION_END: NOTHING_TO_DO“, weil im Emulator nur ein Wort im Training ist). Das Training läuft unverändert. Screenshots liegen in captures/sg-78/.

DoD 4: keine sichtbare UI-Änderung. Auslöser und Training sind trotzdem im Emulator geprüft.

### Review SG-78 (Projektmanager, 2026-12-22)

Geprüft: Branch sg-78-inhalts-db-ki-saetze, Stand 5e3c4fe

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- keine

Hinweise:
- K7/K13: Zuletzt freigeschaltete Einheit. doc-12 I4.2 nennt „die zuletzt freigeschaltete Einheit“, I4.4 präzisiert „zählt nur, wenn ihre Leiter eine Lücke hat“. Der Code nimmt dagegen die zuletzt freigeschaltete Einheit unter den Einheiten mit Lücke (`GapSentenceCandidates.kt` Z. 104-112, `sentenceUnits.maxByOrNull { unlockedAt }`), der Test `the unit unlocked last is a candidate even when not due` erwartet das ausdrücklich. Szenario: Form-Einheit A vor 30 Tagen freigeschaltet, nicht fällig, Stufe 0; Satzbau-Einheit B heute freigeschaltet. Nach dem Wortlaut von I4.4 kommt keine Einheit dazu, der Code nimmt A in die Anfrage. Wirkung gering (ein Zielgegenstand mehr), aber Doku und Code sagen Verschiedenes. Entscheidungsbedarf: I4.4 umformulieren („die zuletzt freigeschaltete Einheit mit Lücke“) oder Code anpassen.
- K13: Zählung im Anfrageprotokoll. `delivered` = `check.accepted.size + check.rejections.size`, `accepted` = Zahl nach `withinRoom` (`GapSentenceGenerator.kt` Z. 145-157). Sätze, die `withinRoom` wegen fehlendem Platz verwirft, sind damit weder angenommen noch abgelehnt und erscheinen ohne Grund im Protokoll. Die Annahmequote aus I11.3 sinkt dann ohne erkennbaren Anlass. Erreichbar, wenn das LLM mehr Sätze je Ziel liefert als Platz ist (das Schema begrenzt `sentences` nicht mit `maxItems`, `withinRoom` begrenzt nur auf `aiSentencesMaxPerItem`, nicht auf `aiSentencesPerItemPerRequest`). Kein Datenverlust, nur unscharfe Auswertung; ggf. eigener Grund oder Begrenzung auf 2 je Ziel.
- K13: `withinRoom` ist nicht direkt getestet. Der Test `a full pool takes no more sentences of a target` (GapSentenceGeneratorTest Z. 349-356) prüft tatsächlich die Schwelle `aiSentencePoolMin` der Kandidatenwahl (Ergebnis NOTHING_TO_DO), nicht das Abschneiden in `withinRoom`. Name irreführend.
- K13: Duplikat. `SpanishLanguageModule.strictUnits`/`strictPrefixes` spiegeln `STRICT_UNITS`/`STRICT_PREFIXES` aus `tools/lexicon/lexicon_tools/es_unitcheck.py`; nichts prüft, dass beide Listen gleich bleiben. Driftgefahr, Kommentar nennt die Quelle immerhin.
- K13: Performance. `plan()` lädt bei jedem Lauf die Sätze aller freigeschalteten Einheiten (`GapSentenceGenerator.kt` Z. 210-211) und berechnet `lexiconSentences` für die Kandidaten zweimal (Kandidatenwahl und `existing`). Bei der Größe des Katalogs unkritisch, läuft im Hintergrund.
- K10: Die Notizen nennen offene Arbeit ohne Task-Verweis: Das private Lexikon-Asset hat noch Schema 3 und muss vor der nächsten Auslieferung neu gebaut werden (unabhängig von SG-78, aber die APK stürzt damit ab). Ein Task dafür findet `backlog search` nicht; Folge-Task auf main anlegen oder in doc-10 verankern. Ebenso „Eigene Vokabeln aus personal.db sind noch keine Kandidaten“ ohne Task.

Geprüft im Einzelnen (ohne Befund):
- K4: eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL, Exit 0. Hook- und Lexikon-Tests entfallen (keine Änderung unter .claude/hooks, .codex/hooks, tools/lexicon).
- Migration 5→6: SQL in `LearnerDatabase.kt` stimmt mit `createSql` und Indizes in `app/schemas/.../LearnerDatabase/6.json` überein; der generische Migrationstest baut alle exportierten Versionen nach und prüft die Kette. Die Ausnahme für `ContentDatabase.kt` im Verbotstest ist eng (Pfadvergleich auf genau diese Datei) und in doc-3 E7 begründet.
- Grenzen I4.1: Zählung der Hintergrund-Anfragen des Lerntags aus dem Protokoll (nur GAP_SENTENCES mit APP_START/SESSION_END), App-Start nur ohne gelungene Anfrage am Lerntag, NO_KEY/DAILY_LIMIT ohne Protokolleintrag. WorkManager mit `enqueueUniqueWork(KEEP)` verhindert parallele Läufe, damit gibt es keine Race beim Zählen. Tests decken Limit, App-Start-Regel, abgelehnten Key, alle Fehlerfälle des Fakes und das Tageslimit aus E16 ab.
- Kandidaten I4.2: Horizont = Beginn des Lerntags + 3 Tage (Ende des übernächsten Lerntags, Überfälliges eingeschlossen), Einträge Stufe ≥ 3 mit Endstufe 4, Einheiten ab Lückenstufe − 1, Satzbau ohne Lücke, Filter dünner Vorrat und Platz, Sortierung kleinster Vorrat dann früher fällig, höchstens 10. Entspricht doc-12 I4.2/I4.4 (bis auf den Hinweis oben).
- `isContrastForm`: andere Wörter nur bei gleicher Zelle, Stufe ≥ 2, freigeschalteten Einheiten und disjunkten, nicht leeren Voraussetzungsmengen der Kontrast-Einheit. Szenarien es/está (angenommen), estoy, estar unter Stufe 2, estar gesperrt, hablé gegen desayuné (abgelehnt) sind getestet und entsprechen doc-12 I7.4/I7.7.
- WorkManager-Verdrahtung: `Configuration.Provider` mit `HiltWorkerFactory`, Standard-Initializer im Manifest entfernt, Worker liefert immer `success` (kein sofortiger Neuversuch, I9), Log nur mit Anlass und Ergebnis. Auslöser im `StartViewModel` (Activity-Scope, einmal je Erzeugung) und in `TrainingViewModel.finish`; beides fire-and-forget, Training wartet nicht.
- K6: `core.data.content` importiert nur `lang.api`; Versionen nur in `libs.versions.toml`; keine UI-Texte; Debug bindet weiter den Fake, Tests nutzen nur Fake/In-Memory. Inhalts-DB nicht im Backup (Regeln schließen nur ein, Test vorhanden).
- K11: Diff, Task-Datei und Commit-Nachrichten ohne Klarnamen, Pfade mit Benutzernamen, E-Mail-Adressen oder Secrets.
- K12: Es gibt noch keinen PR. Für den späteren PR gilt: nicht `low-risk` (CLAUDE.md, Gradle-Dateien, Abhängigkeiten, AndroidManifest.xml, gelockerter Migrationstest), wie in den Notizen festgehalten.

REVIEW-ERGEBNIS: BESTANDEN

Nach Review 1:
- Zuletzt freigeschaltete Einheit: Der Code folgt jetzt dem Wortlaut von doc-12 I4.4. Gezählt wird die zuletzt freigeschaltete Einheit überhaupt; ist sie eine Satzbau-Einheit, kommt keine Einheit dazu. Ein Test deckt das ab, I4.4 ist präzisiert.
- Zählung im Anfrageprotokoll: Je Ziel werden höchstens aiSentencesPerItemPerRequest (2) Sätze angenommen und nur so viele, wie im Pool Platz ist. Überzählige stehen mit dem neuen Grund NO_ROOM im Protokoll, damit delivered = accepted + rejections gilt. Ein neuer Test prüft das. Der irreführend benannte Test heißt jetzt „a target with enough sentences in lexicon and pool is no candidate“.
- Strenge Einheiten: Ein neuer Test in SpanishLanguageModuleTest gleicht isStrictUnit für jede Einheit des Katalogs mit STRICT_UNITS/STRICT_PREFIXES aus es_unitcheck.py ab.
- Performance von plan(): bleibt unverändert, weil sie im Hintergrund läuft und der Katalog klein ist.
- Folge-Tasks auf main: Neubau des privaten Lexikon-Assets und eigene Vokabeln als Kandidaten der KI-Sätze (IDs siehe unten).
Prüfungen nach den Änderungen: assembleDebug, testDebugUnitTest, spotlessCheck und lint grün.

Folge-Tasks: SG-87 (privates Lexikon-Asset auf Schema 4 neu bauen), SG-88 (eigene Vokabeln in der Erzeugung der KI-Lückensätze).

### Review 2 SG-78 (Projektmanager, 2026-12-22)

Geprüft: Branch sg-78-inhalts-db-ki-saetze, Stand c4f829a (Schwerpunkt: Änderungen seit Review 1, Stand 5e3c4fe)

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
| K9 Task-Dokumentation | Hinweis |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- keine

Hinweise:
- K13: `NO_ROOM` zählt im Anfrageprotokoll als Ablehnung. Damit gilt delivered = accepted + rejections (gewollt), die Annahmequote aus doc-12 I11.3 („taugt die Arbeitsanweisung?“) sinkt aber auch dann, wenn das Modell nur mehr Sätze liefert als verlangt. Die Auswertung muss `NO_ROOM` herausfiltern. doc-12 I4.4 (Z. 144) beschreibt den Grund, die Liste der Ablehnungsgründe (Z. 295) und I11.3 (Z. 359) nennen ihn nicht. Reiner Informationshinweis, keine Fehlfunktion.
- K13: Der neue Abgleichstest `the strict units match the lexicon tool for every unit of the catalog` (SpanishLanguageModuleTest.kt Z. 156-176) liest `../tools/lexicon/lexicon_tools/es_unitcheck.py` und `es.catalog.json`, die keine Gradle-Eingaben von `testDebugUnitTest` sind. Ändert sich nur eine dieser Dateien, bleibt der Test lokal UP-TO-DATE und läuft nicht neu; die CI baut frisch und fängt die Drift. Pfad relativ zum Modulordner, passt zum Gradle-Standard.
- K13: Performance von `plan()` (Review 1) bleibt bewusst unverändert, Begründung in den Notizen nachvollziehbar.
- K9: Die Final Summary nennt das private Lexikon-Asset mit Schema 3 weiterhin nur mit „siehe Notizen“, ohne Verweis auf den inzwischen angelegten Folge-Task SG-87.

Hinweise aus Review 1, Stand der Erledigung:
- K7/K13 zuletzt freigeschaltete Einheit: erledigt. `GapSentenceCandidates.kt` Z. 110-114 nimmt jetzt das Maximum über alle `units` und verwirft es, wenn die Leiter keine Lücke hat (`takeIf { gapStage(it.ladder) != null }`). Entspricht dem Wortlaut von doc-12 I4.4, der im Branch zusätzlich präzisiert ist (Z. 143). Neuer Test `a syntax unit unlocked last brings no unit`; der bisherige Test enthält die Satzbau-Einheit nicht mehr.
- K13 Zählung im Protokoll: erledigt. `withinRoom` (GapSentenceGenerator.kt Z. 190-207) begrenzt je Ziel auf min(`aiSentencesMaxPerItem` - Pool, `aiSentencesPerItemPerRequest`), nicht negativ, und gibt die überzähligen Sätze zurück; sie landen mit `NO_ROOM`, Ziel und Text in den Ablehnungen (Z. 146-154). kept + dropped = check.accepted, also bleibt delivered gleich der Zahl der gelieferten Sätze. Ziele ohne Plan-Eintrag bekommen Platz 0 (vorher schon durch UNKNOWN_TARGET im Prüfer abgefangen). Neuer Test `sentences beyond those asked for are logged without room` prüft 3 geliefert, 2 angenommen, 1 `NO_ROOM`.
- K13 irreführender Testname: erledigt (jetzt `a target with enough sentences in lexicon and pool is no candidate`).
- K13 Duplikat der strengen Einheiten: erledigt durch den Abgleichstest (siehe Hinweis oben zur Gradle-Eingabe). Regex auf `STRICT_UNITS = frozenset(` und `STRICT_PREFIXES = (` passt zum aktuellen Stand von es_unitcheck.py (Z. 49, 69); der Test prüft alle 50 Katalog-IDs und sichert gegen leere Treffer ab.
- K10 offene Arbeit ohne Task: erledigt. SG-87 und SG-88 sind auf main angelegt (Commit 7927625 „Backlog: SG-87 und SG-88 aus SG-78 anlegen“), die Notizen verweisen darauf.

Geprüft im Einzelnen (ohne Befund):
- K4: eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL (Aufgaben überwiegend UP-TO-DATE aus dem Lauf der umsetzenden Sitzung auf demselben Stand). Hook- und Lexikon-Tests entfallen (keine Änderung unter .claude/hooks, .codex/hooks, tools/lexicon).
- `AiRejectReason.NO_ROOM` am Ende des Enums: Room speichert Enums ohne eigenen Converter als Namen (LearnerConverters enthält keinen für AiRejectReason), daher keine Schemaänderung und keine Migration nötig. Kein erschöpfendes `when` über das Enum in app/src/main, das ergänzt werden müsste.
- K8: Die Änderungen seit Review 1 betreffen nur die Befunde des Reviews und die Doku dazu.
- K11: neue Commits, Notizen und Tests ohne Klarnamen, Pfade mit Benutzernamen oder Secrets.
- `git status`: sauber. Kein PR vorhanden (`gh pr list --head` leer); für den späteren PR gilt weiter: nicht `low-risk` (CLAUDE.md, Gradle-Dateien, Abhängigkeiten, AndroidManifest.xml, gelockerter Migrationstest).

REVIEW-ERGEBNIS: BESTANDEN

Nach Review 2: NO_ROOM steht in doc-12 I7.7 und I11.3. Für die Annahmequote wird NO_ROOM herausgerechnet. Die Zusammenfassung verweist auf SG-87. Nur Doku geändert, kein Code. Der Abgleichstest liest Dateien unter tools/, die keine Gradle-Eingaben sind. Lokal kann er deshalb UP-TO-DATE bleiben, die CI baut frisch und fängt Abweichungen; build.gradle.kts bleibt dafür unverändert.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die App erzeugt KI-Lückensätze jetzt vorab im Hintergrund und legt sie geprüft im Satzvorrat einer neuen Inhalts-DB ab (doc-12 I4, I5, I6, I9, I11.3, I12). Die Sitzung wartet nie darauf.

- Inhalts-DB content.db als Zwischenspeicher: destruktiv neu anlegbar, nicht im Backup, nur über stabile IDs verbunden.
- Anfrageprotokoll mit Ablehnungsgründen in der Lerner-DB (Version 6, echte Migration).
- Arbeitsanweisung und JSON-Schema (mit names) als versioniertes Asset ai/v1/, Anfrage nur mit den Daten aus I5.
- Kandidaten nach I4.2 in core.session; Generator mit den Grenzen aus I4.1 und dem Rückfall nach I9, höchstens 2 Sätze je Ziel (überzählige mit NO_ROOM im Protokoll).
- WorkManager mit Netz-Bedingung, ausgelöst bei App-Start und Sitzungsende.
- Kontrast-Gegenform auch vom anderen Wort der Kontrast-Einheit (ser/estar).
- Doku: CLAUDE.md, doc-3, doc-12, CHANGELOG.

Folge-Tasks: Anzeige der Sätze mit erneuter Prüfung (SG-79), Neubau des privaten Lexikon-Assets auf Schema 4 vor der nächsten Auslieferung (SG-87), eigene Vokabeln in der Erzeugung (SG-88).
<!-- SECTION:FINAL_SUMMARY:END -->
