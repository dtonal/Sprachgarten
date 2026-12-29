---
id: doc-16
title: Sprachgarten – Architekturdokumentation (arc42)
type: specification
created_date: '2026-12-29T09:18:20Z'
tags:
  - konzept
  - architektur
---
# Sprachgarten – Architekturdokumentation (arc42)

*Ergebnis von SG-125 · Stand: 29.12.2026, App-Version 1.5 (Build 6) plus „Noch nicht ausgeliefert“ · Gliederung nach dem arc42-Template (Version 8)*

<!-- INDEX:BEGIN -->
**Index** (Abschnitte mit Kurzinhalt; bei Widerspruch gilt der Abschnitt; geprüft von `tools/docs/check_index.py`)

- **1** Einführung und Ziele — Aufgabe, Qualitätsziele, Stakeholder
  - **1.1** Aufgabenstellung — Kernfunktionen im Ist-Stand und Leitprinzip
  - **1.2** Qualitätsziele — fünf Ziele nach Priorität: Datenintegrität, Offline, Datenschutz, Wartbarkeit, Lernlogik
  - **1.3** Stakeholder — Person A und B, Entwickler, Agenten, Claude-Review, Öffentlichkeit
- **2** Randbedingungen — technische und organisatorische Vorgaben, Konventionen
  - **2.1** Technische Randbedingungen — Android 15, Kotlin/Compose, Hilt/KSP, Room, kein Server, APK, Python-Werkzeuge
  - **2.2** Organisatorische Randbedingungen — Eigengebrauch, Agenten, öffentliches Repo, Task-Ablauf, Kosten, private Lexikon-Daten, Emulator-Pool
  - **2.3** Konventionen — Sprache, Stil, Tests, Commits, Regelkennungen
- **3** Kontextabgrenzung — Partner der App und Entwicklungsumgebung
  - **3.1** Fachlicher Kontext — Person A, Entwickler, Claude-API, AnkiDroid, TTS, Backup, Kamera mit Ein- und Ausgaben
  - **3.2** Technischer Kontext — Kanäle: Anthropic-SDK, ContentResolver, TTS, Backup-Regeln, Intents, Netzstatus
  - **3.3** Entwicklungskontext — private Ablage, `tools/lexicon`, Batch-API, Repo, CI, Agenten
- **4** Lösungsstrategie — Strategie je Qualitätsziel mit Verweis auf die Entscheidung
- **5** Bausteinsicht — Bausteine von Repo, App und `core.data`/`core.ai`
  - **5.1** Ebene 1: Gesamtsystem — `:app`, Werkzeuge, Agenten, Backlog, `.github`; Schema als Schnittstelle
  - **5.2** Ebene 2: Packages der App — Packages mit Verantwortung und wichtigen Typen, Abhängigkeitsregeln
  - **5.3** Ebene 3: `core.data` — Sub-Packages je Datenquelle mit Datei auf dem Gerät
  - **5.4** Ebene 3: `core.ai` — `AiService`, Port `AiClient`, echter Client und Fake, Arbeitsanweisungen
- **6** Laufzeitsicht — wichtige Abläufe Schritt für Schritt
  - **6.1** App-Start — Hilt, Lexikon-Austausch, Startseite, Hintergrund-Erzeugung, Anki-Abholung
  - **6.2** Trainingssitzung und eine Antwort — Sequenz von Start über Bewertung bis Speichern
  - **6.3** KI-Lückensätze im Hintergrund — WorkManager, Anfrage, Prüfung, Satzvorrat, stiller Rückfall
  - **6.4** Foto-Lektion — vorbereiten, senden, prüfen, vormerken oder sammeln
  - **6.5** Übernahme aus AnkiDroid — lesen, abgleichen, übernehmen und aussetzen, Prüfliste
  - **6.6** Neues Lexikon ausliefern — bauen, Asset wählen, ersetzen ohne Verlust von Lernständen
- **7** Verteilungssicht — Geräte, Build-Varianten, Entwicklungsumgebung
  - **7.1** Laufzeitumgebung — Dateien in der App-Sandbox mit Sicherung und Lebenszyklus
  - **7.2** Build-Varianten — Debug mit Fake, Release mit echtem Client, ohne R8
  - **7.3** Entwicklungs- und Prüfumgebung — Entwickler-PC, GitHub, Actions, Anthropic Console
- **8** Querschnittliche Konzepte — Konzepte, die mehrere Bausteine betreffen
  - **8.1** Domänenmodell — Eintrag, eigenes Wort, Lernstand, Antwort, Sitzung, Einheit
  - **8.2** Persistenz, stabile IDs und Migrationen — Trennung nach Lebenszyklus, IDs, Migrationstests, Transaktionen
  - **8.3** Datensicherung — Einschlussliste des Auto Backups, Verweis auf doc-3 E9 und E20
  - **8.4** Offline-First und Rückfall — kein Warten aufs Netz, Rückfall auf das Lexikon
  - **8.5** KI-Integration — Kapselung, versionierte Arbeitsanweisungen, Schema, lokale Prüfung, Melden, Protokoll
  - **8.6** Sicherheit und Secrets — vier Secrets, App-Key verschlüsselt, Agenten- und GitHub-Schutz
  - **8.7** Datenschutz — Rollen statt Namen, minimale Daten an die KI, private Lexikon- und Anki-Daten
  - **8.8** Sprachmodule und Mehrsprachigkeit — `LanguageModule` nach Sprach-Tag, Hinweise je Sprache
  - **8.9** Konfiguration und Regelversionen — Konfigurationsobjekte, Regelversion je Antwort und Sitzung
  - **8.10** UI und Zustandsführung — `StateFlow`, Navigation in `MainActivity`, Gestaltung nach doc-9
  - **8.11** Nebenläufigkeit — Coroutines, IO-Dispatcher, WorkManager
  - **8.12** Testkonzept — Testebenen mit Werkzeug und Gegenstand
  - **8.13** Entwicklungsprozess als Architekturbestandteil — Worktree, Reviews, Auto-Merge außerhalb der Sperrliste
- **9** Architekturentscheidungen — Verweis auf doc-3 und seinen Index
- **10** Qualitätsanforderungen — Qualitätsbaum und Szenarien
  - **10.1** Qualitätsbaum — Unterziele der sechs Qualitäten
  - **10.2** Qualitätsszenarien — QS-1 bis QS-14 mit Absicherung
- **11** Risiken und technische Schulden — Befund vom 29.12.2026
  - **11.1** Risiken — R-1 bis R-8 mit Gegenmaßnahme
  - **11.2** Technische Schulden — TS-1 bis TS-8 mit Vorschlag
- **12** Glossar — Begriffe von Eintrag bis Fake
<!-- INDEX:END -->

Dieses Dokument beschreibt den **Ist-Stand** der Architektur als Ganzes. Es wiederholt keine Begründungen und keine Fachregeln, sondern verweist darauf:

| Thema | Maßgebliches Dokument |
|---|---|
| Vision, MVP, Ausbau | doc-2 |
| Architekturentscheidungen E1–E21 mit Begründung | doc-3 |
| Übungsleiter, Bewertung, Wiederholung | doc-4 |
| Lexikon: Quellen, Austauschformat | doc-6, doc-7 |
| Sitzungsplanung und Dosierung | doc-8 |
| Gestaltung, Garten, Spiel | doc-9, doc-14 |
| Grammatik-Einheiten | doc-11 |
| KI-Inhalte, Fotos, Lesen | doc-12, doc-13, doc-15 |
| Review und Auslieferung | doc-5, doc-10 |
| Arbeitsablauf, Regeln, Secrets | `CLAUDE.md` |

Widerspricht dieses Dokument einem der genannten, gilt das genannte. Wer eine Entscheidung in doc-3 ergänzt oder eine neue Datenbank, ein neues Fremdsystem oder einen neuen Baustein der Ebene 2 einführt, passt die betroffenen Abschnitte hier im selben PR an.

---

## 1. Einführung und Ziele

### 1.1 Aufgabenstellung

Sprachgarten ist eine Android-App zum Vokabel- und Grammatiklernen für den Eigengebrauch von zwei Personen (doc-2). Ausgeliefert wird Spanisch (`es-ES`) für Person A; Schwedisch (`sv-SE`) für Person B ist im Code vorbereitet und folgt später.

Kernfunktionen im Ist-Stand:

- **Adaptives Training** nach Zeitbudget: Übungsleiter mit vier Stufen (Erkennen, Hörverstehen, Abrufen, Lückensatz), Spaced Repetition mit FSRS, automatische Bewertung getippter Antworten, Dosierung neuer Wörter nach Trefferquote (doc-4, doc-8).
- **Grammatik-Einheiten** als eigene Lerngegenstände mit eigenem Lernstand (doc-11).
- **Lexikon** mit Grundwortschatz nach Häufigkeit, vorab aufbereitet und mit der App ausgeliefert (doc-6, doc-7).
- **Eigene Vokabeln**: suchen, vormerken, von Hand anlegen, optional mit KI-Hilfe (doc-3 E20).
- **KI-Inhalte**: Lückensätze im Hintergrund, Mini-Geschichten unter „Lesen“, Foto-Lektionen und „Text lesen“ aus Fotos oder geteiltem Text (doc-12, doc-13, doc-15).
- **Übernahme aus AnkiDroid** auf demselben Gerät (doc-3 E21).
- **Fortschritt als Garten** ohne Druck, ohne Streaks (doc-9, doc-14).

Leitprinzip: Der Lernende pflegt nichts selbst, die App entscheidet, was als Nächstes dran ist. Training und Fortschritt funktionieren immer ohne Netz; KI ergänzt, ersetzt aber nie (doc-2 Abschnitt 8, doc-12 I9).

### 1.2 Qualitätsziele

Die fünf wichtigsten Qualitätsziele, nach Priorität. Die zugehörigen Szenarien stehen in Abschnitt 10.

| Prio | Qualitätsziel | Bedeutung für Sprachgarten |
|---|---|---|
| 1 | **Datenintegrität des Lernstands** | Lernfortschritt, Antwortprotokoll und eigene Wörter überstehen jedes App- und Lexikon-Update, Neuinstallation per Backup und Gerätewechsel. Nichts geht still verloren. |
| 2 | **Offline-Verfügbarkeit** | Training, Fortschritt und Sprachausgabe laufen vollständig ohne Netz, ohne Key und bei Fehlern des KI-Dienstes. |
| 3 | **Datenschutz und Sicherheit** | Öffentliches Repository ohne private Daten und Secrets; an die KI geht nur das Nötigste; API-Keys nur verschlüsselt auf dem Gerät. |
| 4 | **Wartbarkeit und Erweiterbarkeit** | Neue Sprache, neuer KI-Anbieter oder Cloud-Sprachausgabe lassen sich ergänzen, ohne den Kern anzufassen. Die Weiterentwicklung erfolgt überwiegend durch KI-Agenten; Regeln müssen deshalb automatisch prüfbar sein. |
| 5 | **Korrektheit der Lernlogik** | Bewertung, Leiter und FSRS verhalten sich nachvollziehbar nach doc-4 und doc-8 und sind über Regelversionen und Protokolle nachjustierbar. |

### 1.3 Stakeholder

| Rolle | Erwartung an die Architektur |
|---|---|
| **Person A** (Lernende, Spanisch) | App funktioniert unterwegs ohne Netz, verliert nie Lernstand, keine Pflegearbeit, kein Druck. |
| **Person B** (Lernende, Schwedisch, später) | Schwedisch kommt ohne Umbau des Kerns dazu. |
| **Der Entwickler** | Betreibt alles selbst ohne Backend, hält Kosten klein (Workspace-Limits), behält die Kontrolle über Secrets, Merges der Sperrliste und Auslieferungen. |
| **Claude Code und Codex** (KI-Agenten, die den Code schreiben) | Klare, automatisch geprüfte Regeln (Architektur-Test, Lint, Review nach doc-5), ein überschaubares Modul, Tests ohne echte API. |
| **Claude-Review in GitHub Actions** | Prüft jeden PR nach doc-5; braucht deterministische CI-Ergebnisse. |
| **Öffentlichkeit** (lesend auf GitHub) | Kann die Arbeit nachvollziehen; darf keine privaten Daten finden. |

---

## 2. Randbedingungen

### 2.1 Technische Randbedingungen

| Randbedingung | Erläuterung |
|---|---|
| Android ab 15 (`minSdk` 35), `targetSdk`/`compileSdk` 37 | Begründung in doc-3 E4. |
| Kotlin, Jetpack Compose, Material 3 | doc-3 E1. AGP 9 bringt Kotlin mit, kein eigenes Kotlin-Plugin. |
| Hilt für DI, KSP statt kapt | doc-3 E3. |
| Room (SQLite) | doc-3 E6. |
| Keine eigene Server-Infrastruktur | Kein Backend, kein Konto, kein Sync (doc-2, doc-3 E16). |
| Installation nur per APK | Kein Play Store, keine öffentlichen Builds (doc-3 E19, Bedingung 3). |
| Internet-Berechtigung nur für KI | Alles andere offline (doc-3 E16, E18). |
| Versionen nur über `gradle/libs.versions.toml` | Konvention, CLAUDE.md. |
| Lexikon-Werkzeuge in Python | `tools/lexicon/`, eigene Tests (doc-3 E17). |

### 2.2 Organisatorische Randbedingungen

| Randbedingung | Erläuterung |
|---|---|
| Eigengebrauch, zwei Nutzer, ein Profil je Gerät | Keine Mandanten, keine Rollen in der App. |
| Ein Entwickler, Umsetzung durch KI-Agenten | Claude Code und Codex arbeiten parallel nach denselben Regeln (`CLAUDE.md`, `AGENTS.md`). |
| Öffentliches GitHub-Repository, Apache-2.0 | Begründung und Bedingungen in doc-3 E19. |
| Task-Ablauf mit Backlog.md | Ein Task = ein Branch = ein Worktree = ein Squash-Merge-PR (CLAUDE.md). |
| Kostengrenzen | KI der App: Workspace mit 10 USD/Monat und Tageslimits je Gerät (doc-3 E16); Lexikon-Anreicherung über Batch-API mit eigenem Workspace (E15). |
| Lexikon-Daten privat | Quelldaten und echtes Lexikon außerhalb des Repos (doc-6 Q5); CI nutzt ein selbst geschriebenes Testlexikon. |
| Emulator-Pool | Zwei geteilte Emulator-Plätze für alle Sitzungen, nur über `tools/emulator/pool.py`. |

### 2.3 Konventionen

- Code, Bezeichner und Kommentare auf Englisch; Backlog, Dokumente und UI-Texte auf Deutsch, UI-Texte nur über `strings.xml`.
- Stil: ktlint (`ktlint_official`) mit Compose-Regeln über Spotless; Android Lint.
- Tests: JUnit 4, `kotlinx-coroutines-test`, Robolectric für Room-Tests auf der JVM, Konsist für Architekturregeln.
- Commits `SG-<nr>: <Titel>`, Branches `sg-<nr>-<kurztitel>`.
- Fachliche Regeln tragen Kennungen (R…, S…, G…, I…, P…, T…), auf die Code-Kommentare verweisen.

---

## 3. Kontextabgrenzung

### 3.1 Fachlicher Kontext

```mermaid
flowchart LR
    PA([Person A<br/>Lernende])
    DEV([Entwickler])
    SG[[Sprachgarten-App]]
    ANKI[AnkiDroid<br/>auf demselben Gerät]
    CLAUDE[Claude-API<br/>Anthropic]
    TTS[System-Sprachausgabe]
    BACKUP[Android Auto Backup<br/>Google-Konto]
    CAM[Kamera-App, Galerie,<br/>Teilen-Menü]

    PA -- "Antworten, Sitzungsdauer,<br/>eigene Wörter, Fotos, Texte" --> SG
    SG -- "Übungen, Fortschritt, Garten,<br/>Lesetexte, Lektionen" --> PA
    DEV -- "API-Key je Gerät,<br/>APK-Installation" --> SG
    SG -- "Lemmata, Einheiten, Fotos<br/>(nur nach doc-12 I5, doc-13 P9, doc-15 T6)" --> CLAUDE
    CLAUDE -- "Sätze, Geschichten,<br/>Lektionen, Vorschläge (JSON)" --> SG
    ANKI -- "Notizen und Lernstand<br/>gewählter Stapel" --> SG
    SG -- "Karten aussetzen" --> ANKI
    SG -- "Text, Locale es-ES" --> TTS
    TTS -- "Audio" --> PA
    SG -- "learner.db, personal.db" --> BACKUP
    CAM -- "Foto, Screenshot, Text" --> SG
    SG -- "Export Lexikon-Wünsche (JSON)" --> CAM
```

| Partner | Eingabe an Sprachgarten | Ausgabe von Sprachgarten | Regeln |
|---|---|---|---|
| Person A | Antworten, Sitzungsdauer, „kenne ich schon“, Suche, eigene Wörter, Fotos, Texte, Meldungen | Übungen, Rückmeldung, Fortschritt, Garten, Lesetexte | doc-4, doc-8, doc-12 bis doc-15 |
| Entwickler | API-Key je Gerät (Einstellungen „KI-Funktionen“), APK | – | doc-3 E16, doc-10 |
| Claude-API | Erzeugte Inhalte als JSON nach Schema | Arbeitsanweisung, Lemmata, Einheiten, ggf. Foto oder Text | doc-3 E16, doc-12 I5 |
| AnkiDroid (ab 2.24.0) | Notizen, Felder, Lernstand der Karten | Aussetzen übernommener Karten | doc-3 E21 |
| System-Sprachausgabe | – | Text mit Locale | doc-3 E13 |
| Android Auto Backup | Wiederherstellung | `learner.db`, `personal.db` samt WAL | doc-3 E9 |
| Kamera, Galerie, Teilen | Foto, Screenshot, geteilter Text | Datei der Lexikon-Wünsche | doc-13, doc-15 |

### 3.2 Technischer Kontext

| Kanal | Technik | Richtung |
|---|---|---|
| Claude-API | HTTPS über das offizielle Anthropic-Java-SDK (OkHttp), strukturierte Ausgabe über `output_config.format`, keine automatischen Neuversuche, Zeitlimits 30/45 s und länger für Lesetexte (`ClaudeSettings`) | ausgehend |
| AnkiDroid | `ContentResolver` auf `FlashCardsContract` (Authority `com.ichi2.anki.flashcards`), Laufzeitrecht `READ_WRITE_DATABASE`, `<queries>`-Eintrag | lesend, Aussetzen schreibend |
| Sprachausgabe | `android.speech.tts.TextToSpeech`, gekapselt in `core.audio.SystemSpeechOutput` | ausgehend |
| Auto Backup | `data_extraction_rules.xml` und `backup_rules.xml` mit reiner Einschlussliste | Plattform |
| Fotos | Intent der Kamera-App bzw. Foto-Auswahl ohne Berechtigung, Teilen-Intent; Ausgabe über nicht exportierten `FileProvider` | ein- und ausgehend |
| Netzstatus | `ConnectivityManager` hinter `NetworkStatus` | lesend |

### 3.3 Entwicklungskontext

Nicht Teil der Laufzeit, aber prägend für die Architektur:

```mermaid
flowchart LR
    SRC[(Private Ablage<br/>Sprachgarten-lexikon)]
    TOOLS[tools/lexicon<br/>Python]
    BATCH[Claude Message-<br/>Batches-API]
    ASSET[lexicon.db<br/>App-Asset]
    REPO[(GitHub-Repo<br/>öffentlich)]
    CI[GitHub Actions<br/>CI + Claude-Review]
    AGENTS[Claude Code / Codex<br/>im Worktree]
    DRIVE[(Sicherung<br/>Cloud-Speicher)]

    SRC --> TOOLS
    TOOLS -- "submit/collect nur<br/>durch den Entwickler" --> BATCH
    BATCH --> TOOLS
    TOOLS -- build_db.py --> ASSET
    TOOLS -- Sicherung --> DRIVE
    AGENTS -- PR --> REPO
    REPO --> CI
    CI -- "Pflicht-Checks" --> REPO
```

---

## 4. Lösungsstrategie

| Ziel | Strategie | Wo |
|---|---|---|
| Datenintegrität | Vier getrennte Datenbanken nach Lebenszyklus: Lexikon wird ersetzt, Lerner-DB und `personal.db` nur mit getesteten Migrationen, `content.db` darf verfallen. Verweise nur über stabile IDs. | doc-3 E7, Abschnitt 8.2 |
| Offline | Lexikon als fertige SQLite-Datei im APK, System-TTS, KI-Inhalte nur als Zusatz mit Rückfall auf das Lexikon, Hintergrund-Erzeugung mit Netzbedingung. | doc-3 E8, E13, E18, doc-12 I9 |
| Erweiterbarkeit Sprachen | Sprachunabhängiger Kern, Sprachen als `LanguageModule` hinter `lang.api`, per Hilt-Multibinding verdrahtet, durch Architektur-Test abgesichert. | doc-3 E5 |
| Austauschbare Anbieter | Ports in `core.ai` (`AiClient`) und `core.audio` (`SpeechOutput`); Debug-Build mit Fake, Release mit echtem Client. | doc-3 E13, E16 |
| Testbare Lernlogik | MVVM mit unidirektionalem Datenfluss; Fachlogik in reinem Kotlin (`core.model`, `core.learner`, `core.srs`, `core.session`), JVM-Unit-Tests, FSRS-Testfälle aus der Referenzimplementierung. | doc-3 E2, E10 |
| Nachjustierbarkeit | Schwellwerte als Konfiguration mit Regelversion (`rulesVersion`, `sessionRulesVersion`), vollständiges Antwortprotokoll, Anfrageprotokoll der KI. | doc-4 R11/R12, doc-8 S8/S9 |
| Kostenkontrolle ohne Backend | Key je Gerät, Workspace-Limit, Tageslimits im `AiService`. | doc-3 E16 |
| Qualität bei KI-gestützter Entwicklung | Ein Gradle-Modul, harte Regeln in `CLAUDE.md`, Konsist-Architektur-Test, CI, lokales Review (`projektmanager`) und Claude-Review nach doc-5, Auto-Merge nur außerhalb der Sperrliste. | CLAUDE.md, doc-5 |
| Vertrauen in KI-Inhalte | Jede KI-Antwort wird lokal gegen Schema, Lexikon und Grammatik-Katalog geprüft, bevor sie gezeigt oder gespeichert wird; Nutzer kann melden. | doc-12 I7, I8 |

---

## 5. Bausteinsicht

### 5.1 Ebene 1: Gesamtsystem

```mermaid
flowchart TB
    subgraph Repo[Repository]
        APP[":app<br/>Android-App"]
        LEX["tools/lexicon<br/>Lexikon-Aufbereitung (Python)"]
        EMU["tools/emulator<br/>Emulator-Pool"]
        SND["tools/sounds<br/>Trainingsklänge"]
        AG[".claude / .codex<br/>Agenten, Hooks"]
        BL["backlog<br/>Tasks, Dokumente"]
        GH[".github<br/>CI, Claude-Review"]
    end
    LEX -- "lexicon.db (Vertrag: exportiertes Room-Schema)" --> APP
    SND -- "WAV-Assets" --> APP
```

| Baustein | Verantwortung |
|---|---|
| `:app` | Die einzige Laufzeitkomponente; ein Gradle-Modul, Basis-Package `de.dtonal.sprachgarten` (doc-3 E5). |
| `tools/lexicon` | Rohlisten bauen, kuratieren, per Batch-API anreichern, prüfen, `lexicon.db` bauen, Grammatik-Einheiten, Import der Lexikon-Wünsche, Sicherung (README dort). |
| `tools/emulator` | Reserviert einen von zwei Emulator-Plätzen exklusiv für einen Prozess. |
| `tools/sounds` | Erzeugt die Trainingsklänge als Asset. |
| `.claude`, `.codex` | Review-Subagent `projektmanager` und Schutz-Hooks für die Agenten. |
| `backlog` | Tasks, Konzepte, Workflow-Dokumente (Backlog.md). |
| `.github` | CI (`ci.yml`) und Claude-Review (`claude-review.yml`). |

Schnittstelle zwischen `tools/lexicon` und `:app` ist das exportierte Room-Schema unter `app/schemas/…LexiconDatabase/`: `build_db.py` legt die Tabellen mit dessen `CREATE`-Anweisungen an und bricht bei Abweichungen ab (doc-3 E8).

### 5.2 Ebene 2: Packages der App

```mermaid
flowchart TB
    UI["core.ui<br/>Screens, ViewModels"]
    MAIN["MainActivity,<br/>SprachgartenApplication"]
    SESSION["core.session<br/>Sitzungsplanung"]
    LEARNER["core.learner<br/>Bewertung, Leiter, Prüfung KI"]
    SRS["core.srs<br/>FSRS"]
    MODEL["core.model<br/>Domänenmodell"]
    DATA["core.data<br/>Datenbanken, Repositories,<br/>Hintergrundarbeit"]
    AI["core.ai<br/>KI-Port, AiService"]
    AUDIO["core.audio<br/>Sprachausgabe-Port"]
    API["lang.api<br/>LanguageModule"]
    ES["lang.es"]
    SV["lang.sv"]
    DI["di<br/>Hilt-Module"]

    MAIN --> UI
    UI --> SESSION & LEARNER & DATA & AI & AUDIO
    SESSION --> LEARNER & SRS & MODEL & API
    SESSION -. Repository-Schnittstellen .-> DATA
    LEARNER --> SRS & MODEL & API
    LEARNER -. Repository-Schnittstellen .-> DATA
    DATA --> AI & MODEL & API
    AI --> MODEL
    AI -. LearningDay .-> SESSION
    ES & SV --> API & MODEL
    DI --> ES & SV & DATA & AI & AUDIO
```

| Package | Verantwortung | Wichtige Typen |
|---|---|---|
| `core.model` | Gemeinsame Domänentypen ohne Logik-Abhängigkeiten. | `LexiconEntry`, `PersonalWord`, `EntryProgress`, `UnitProgress`, `AnswerRecord`, `SessionRecord`, `Gender`, `PartOfSpeech`, `GrammarUnit` |
| `core.srs` | FSRS, portiert nach py-fsrs mit Standardparametern (doc-3 E10). | `FsrsScheduler`, `FsrsParameters`, `Rating` |
| `core.learner` | Lernermodell: Antwortbewertung (doc-4 R6), Leiter (R2), Abbildung auf FSRS (R3), Ablenker, Prüfung von KI-Antworten (doc-12 I7), Abgleich von Anki-Notizen, Normalisierung. | `AnswerGrader`, `LadderPolicy`, `LadderRules`, `AnswerRecorder`, `AiContentChecker`, `PhotoLessonChecker`, `ReadingTextChecker`, `WordSuggestionChecker`, `AnkiNoteMatcher`, `TextNormalizer` |
| `core.session` | Sitzungen: Planung nach Budget (doc-8 S1–S3), Dosierung (S4), Aufbau der Übungen, Einheiten, Geschichten- und Foto-Planung, Lerntag. | `SessionStarter`, `SessionPlanner`, `NewWordDosageController`, `ExerciseBuilder`, `TrainingSession`, `UnitPlanning`, `LearningDay` |
| `core.data` | Persistenz und Android-nahe Dienste, gegliedert nach Datenquelle (Ebene 3). | Datenbanken, Repositories, `GapSentenceWork`, `PhotoPreparer`, `AnkiImporter` |
| `core.ai` | Port zum KI-Dienst und seine Regeln: Key, Tageslimits, 401-Markierung; Implementierungen echt und Fake. | `AiClient`, `AiService`, `AiLimits`/`AiRequestQuota`, `ClaudeAiClient`, `FakeAiClient`, `ApiKeyStore`, `NetworkStatus` |
| `core.audio` | Port zur Sprachausgabe, Stimmenwahl, Trainingsklänge. | `SpeechOutput`, `SystemSpeechOutput`, `VoiceSelection`, `TrainingSounds` |
| `core.ui` | Compose-Screens und ViewModels je Bereich: `start`, `training`, `garden`, `words`, `reading`, `photo`, `anki`, `ai`, `appearance`, `licenses`, `speech`. | `TrainingViewModel`, `StartViewModel`, … |
| `ui.theme` | Material-3-Theme nach doc-9. | `SprachgartenTheme` |
| `lang.api` | Was der Kern zur Laufzeit von einer Sprache wissen muss (doc-3 E5). | `LanguageModule`, `LanguageModules` |
| `lang.es`, `lang.sv` | Konkrete Sprachmodule. | `SpanishLanguageModule`, `SwedishLanguageModule` |
| `di` | Hilt-Module; einziger Ort, der konkrete Sprachmodule und Implementierungen kennt. `AiClientModule` liegt je Build-Typ in `src/debug` bzw. `src/release`. | `LanguageModuleBindings`, `*DatabaseModule`, `AiModule`, `AudioModule` |

**Abhängigkeitsregeln** (CLAUDE.md, geprüft von `ArchitectureTest` mit Konsist):

1. `core` kennt nur `lang.api`, nie `lang.es` oder `lang.sv`.
2. `lang.es` und `lang.sv` nutzen nur `lang.api`, `core.model` und das eigene Package.
3. Nur `di` kennt die konkreten Sprachmodule.
4. Nur `core.audio` und `di` nutzen die Android-Sprachausgabe.

Zusätzlich gilt als Regel ohne eigenen Test: Die Fachlogik (`core.model`, `core.learner`, `core.srs`, `core.session`) bleibt frei von Android- und UI-Importen (Stand 29.12.2026 eingehalten, siehe Abschnitt 11).

### 5.3 Ebene 3: `core.data`

| Sub-Package | Inhalt | Datei auf dem Gerät |
|---|---|---|
| `lexicon` | `LexiconDatabase` (schreibgeschützt), `LexiconRepository`, `LexiconInstaller` (ersetzt die Datei nach jedem App-Update aus dem Asset) | `lexicon.db`, Markierung `lexicon.db.installation` |
| `learner` | `LearnerDatabase` (Schema 12) mit Lernstand je Eintrag und Einheit, Antwortprotokoll, Sitzungen, Dosierung, Vormerkungen, Pausen/Sperren, Anfrageprotokoll KI, Lesedaten, Meldungen, Anki-Zuordnungen; Repository-Schnittstellen in `LearnerRepositories.kt`, Room-Implementierungen in `RoomLearnerRepositories.kt` | `learner.db` (+ WAL) |
| `personal` | `PersonalDatabase` (Schema 2) mit eigenen Wörtern (`personal:es:<UUIDv4>`) und Lexikon-Wünschen; `VocabularyRepository` vereint Lexikon und eigene Wörter; `WordSuggestionService` | `personal.db` (+ WAL) |
| `content` | `ContentDatabase` als Zwischenspeicher: Satzvorrat der Lückensätze, Archive für Geschichten, Foto-Lektionen und Lesetexte; Dienste `GapSentenceGenerator`, `StoryService`, `PhotoLessonService`, `TextReadingService`; WorkManager-Job `GapSentenceWork` | `content.db` |
| `ai` | Android-Teile des KI-Ports: `EncryptedApiKeyStore` mit `KeyCipher` (AES-GCM, Android Keystore), `PreferencesAiQuotaStore`, `AssetAiAssets` (Arbeitsanweisungen aus `assets/ai/v<n>/`), `AndroidNetworkStatus` | eigene Preferences-Dateien, nicht im Backup |
| `anki` | Zugriff auf AnkiDroid (`ContentResolverAnkiDroid`, `AnkiDroidContract`), `AnkiImporter`, Einstellungen | nur Stapel-IDs |
| `photo` | `PhotoPreparer` (drehen, verkleinern, neu kodieren), `JpegMetadata` (entfernt EXIF/XMP/ICC), `PhotoStore` (temporär, wird beim Start geleert) | Cache |
| `app` | Version, Änderungsverlauf als Asset, Erscheinungsbild, Effekte, Gartenbesuch, Update-Hinweis | Preferences |
| `licenses` | Lizenzen der Bibliotheken (AboutLibraries) | – |

### 5.4 Ebene 3: `core.ai`

```mermaid
flowchart LR
    CALLER["Dienste in core.data<br/>(GapSentenceGenerator, StoryService,<br/>PhotoLessonService, TextReadingService,<br/>WordSuggestionService)"]
    SVC["AiService<br/>Key, Tageslimit, 401"]
    PORT{{"AiClient"}}
    REAL["ClaudeAiClient<br/>(Release)"]
    FAKE["FakeAiClient<br/>(Debug, Tests)"]
    KEY["ApiKeyStore"]
    QUOTA["AiRequestQuota"]
    CHECK["Prüfer in core.learner"]

    CALLER --> SVC --> PORT
    PORT -.-> REAL
    PORT -.-> FAKE
    SVC --> KEY & QUOTA
    CALLER --> CHECK
```

Eine Anfrage (`AiRequest`) trägt Art (`AiRequestKind`), Arbeitsanweisung, Eingabe, optional JSON-Schema und Bild. Das Ergebnis ist `AiResult.Success` mit Text, Tokens und Dauer oder `AiResult.Failure` mit einer Fehlerart nach doc-12 I9. Arbeitsanweisungen und Schemas liegen versioniert unter `assets/ai/v<aiPromptVersion>/`, je Inhaltsart mit einem allgemeinen und einem sprachspezifischen Teil (`gap-sentences.md`, `gap-sentences.es.md`, …).

---

## 6. Laufzeitsicht

### 6.1 App-Start

1. `SprachgartenApplication` startet Hilt, konfiguriert WorkManager mit der Hilt-Worker-Factory und leert liegen gebliebene Fotos (doc-13 P9.2).
2. Beim ersten Zugriff auf das Lexikon prüft `LexiconInstaller` die Markierungsdatei; nach jedem App-Update löscht er `lexicon.db`, Room kopiert das Asset neu (doc-3 E7).
3. `MainActivity` setzt Theme und Erscheinungsbild und zeigt Startseite und Garten in einem Pager; ein Update-Hinweis zeigt neue Einträge aus `CHANGELOG.md`.
4. `StartViewModel` lädt Fortschritt, stößt die Hintergrund-Erzeugung der Lückensätze an (`AiContentTrigger` in `GapSentenceWork.kt`) und, wenn eingeschaltet, die Übernahme aus AnkiDroid (`AnkiImportTrigger`, umgesetzt von `AnkiImporter`).

### 6.2 Trainingssitzung und eine Antwort

```mermaid
sequenceDiagram
    actor PA as Person A
    participant VM as TrainingViewModel
    participant ST as SessionStarter
    participant PL as SessionPlanner
    participant EB as ExerciseBuilder
    participant GR as AnswerGrader
    participant RC as AnswerRecorder
    participant LP as LadderPolicy + FsrsScheduler
    participant DB as learner.db

    PA->>VM: Dauer wählen, starten
    VM->>ST: start(budget)
    ST->>DB: fällige Einträge, Dosierung, letzte Antworten
    ST->>ST: Dosierung einmal anpassen (doc-8 S4.2)
    ST->>PL: planen (doc-8 S2–S4)
    PL-->>ST: Reihenfolge fällig/neu/Einheiten
    ST->>DB: Sitzung anlegen
    loop je Übung
        VM->>EB: Übung bauen (Stufe, Ablenker, Satz aus Lexikon oder content.db)
        EB-->>VM: Übung
        VM-->>PA: anzeigen, vorlesen (SpeechOutput)
        PA->>VM: Antwort
        VM->>GR: bewerten (doc-4 R6, LanguageModule)
        GR-->>VM: richtig / fast richtig / falsch
        VM->>RC: record(answer)
        RC->>LP: neue Stufe, FSRS-Stand, Status
        RC->>DB: Lernstand + Protokolleintrag in einer Transaktion
    end
    VM->>ST: finish (Sitzungsdaten schreiben, doc-8 S6, S8)
    ST->>DB: Sitzung abschließen
    VM->>VM: AiContentTrigger (Satzvorrat auffüllen)
```

Grammatik-Einheiten laufen über dieselbe Schleife mit `UnitAnswerGrader`, `UnitLadderPolicy` und `UnitAnswerRecorder` (doc-11 G14). Jede Antwort ändert genau einen Lernstand.

### 6.3 KI-Lückensätze im Hintergrund

1. `AiContentTrigger` reiht bei App-Start und Sitzungsende `GapSentenceWork` als eindeutige Arbeit ein (`ExistingWorkPolicy.KEEP`) mit Netzbedingung.
2. `GapSentenceGenerator` wählt Kandidaten (`GapSentenceCandidates`), baut die Anfrage aus Lexikon, freigeschalteten Einheiten und bekannten eigenen Wörtern (doc-12 I5) und sendet über `AiService` (Teilkontingent für Hintergrund, doc-3 E16).
3. `AiContentChecker` prüft jeden Satz gegen Schema, Lexikon und Katalog (doc-12 I7); abgelehnte Sätze landen nur mit Grund im Anfrageprotokoll der Lerner-DB.
4. Gültige Sätze gehen in den Satzvorrat von `content.db`; die nächste Sitzung nutzt sie neben den Lexikon-Sätzen für Stufe 4.
5. Jede Fehlerart (kein Netz, kein Key, Limit, 401, ungültige Antwort) endet still; das Training merkt davon nichts (doc-12 I9).

### 6.4 Foto-Lektion

1. Person A nimmt ein Foto auf oder wählt eines; vor dem ersten Mal erscheint ein Datenschutzhinweis.
2. `PhotoPreparer` dreht, verkleinert auf höchstens 1568 px, kodiert neu als JPEG; `JpegMetadata` entfernt alle Metadaten.
3. Erst „Senden“ schickt das Bild über `AiService` (Zeitgrenze 45 s); danach wird das Foto gelöscht.
4. `PhotoLessonChecker` prüft die Antwort, ordnet Wörter dem Lexikon und den eigenen Wörtern zu (doc-13 P3).
5. Person A prüft die Liste: vormerken (Lerner-DB, nur IDs), für das Lexikon sammeln (`personal.db`, Lexikon-Wünsche) oder als eigenes Wort übernehmen. Die Lektion selbst ändert keinen Lernstand und liegt im Archiv von `content.db`.

### 6.5 Übernahme aus AnkiDroid

1. Beim App-Start liest `AnkiImporter` die Notizen der gewählten Stapel ohne Zuordnung.
2. `AnkiNoteMatcher` prüft beide Richtungen gegen Lexikon und eigene Wörter; `AnkiLearningState` übersetzt den Anki-Lernstand (doc-4 R2.1).
3. Eindeutige Notizen: Zuordnung und Lernstand in einer Transaktion der Lerner-DB, danach Aussetzen in Anki und Kontrolle von `queue = -1`; unbestätigtes Aussetzen wird beim nächsten Start wiederholt. `AnkiDueSpreader` verteilt viele gleichzeitig fällige Wörter auf Folgetage.
4. Alle anderen erscheinen live gelesen in „Aus Anki: bitte prüfen“; die App speichert keine Anki-Inhalte (doc-3 E21).

### 6.6 Neues Lexikon ausliefern

1. Der Entwickler baut mit `build_db.py --data-dir … --version <n>`; das Tool prüft, dass jede alte Eintrags-ID aktiv oder als veraltet geführt bleibt (doc-7 F8).
2. Der Build nimmt das Asset aus dem Ordner in `local.properties`, sonst das Testlexikon.
3. Nach der Installation ersetzt `LexiconInstaller` die Datei; Lernstände mit IDs, die fehlen oder veraltet sind, bleiben erhalten und werden übersprungen (doc-3 E7). Ablauf und Prüfliste: doc-10 A4.

---

## 7. Verteilungssicht

### 7.1 Laufzeitumgebung

```mermaid
flowchart TB
    subgraph Phone["Android-Gerät (Android 15+), je Person eines"]
        subgraph Sandbox["App-Sandbox de.dtonal.sprachgarten"]
            APK["APK: Code, lexicon.db-Asset,<br/>assets/ai/v*, Klänge, CHANGELOG"]
            LDB[("lexicon.db")]
            LRN[("learner.db + WAL")]
            PER[("personal.db + WAL")]
            CNT[("content.db")]
            PREF["Preferences:<br/>Key (verschlüsselt), Kontingent,<br/>Einstellungen"]
            CACHE["Cache: Fotos, Export"]
        end
        KS["Android Keystore"]
        ANKIAPP["AnkiDroid"]
        TTSENG["TTS-Engine mit Stimme es-ES"]
    end
    GOOGLE["Google-Konto<br/>Auto Backup"]
    ANTH["api.anthropic.com<br/>Workspace „Sprachgarten App“"]

    APK --> LDB
    PREF --- KS
    LRN & PER -- Backup --> GOOGLE
    Sandbox -- HTTPS --> ANTH
    Sandbox -- ContentProvider --> ANKIAPP
    Sandbox --> TTSENG
```

| Artefakt | Sicherung | Lebenszyklus |
|---|---|---|
| `lexicon.db` | nein | nach jedem App-Update aus dem Asset ersetzt |
| `learner.db`, `personal.db` (+ WAL) | Auto Backup (Cloud und Geräteübertragung) | nur echte Migrationen, nie destruktiv |
| `content.db` | nein | bei Schemaänderung verworfen und neu angelegt |
| Key-Preferences | nein | nach Neuinstallation neu eingeben |
| Fotos | nein | nach Verarbeitung und beim App-Start gelöscht |

### 7.2 Build-Varianten

| Variante | KI-Client | Signierung | Verwendung |
|---|---|---|---|
| Debug | immer `FakeAiClient`; Keys wie `fake-401` oder `fake-offline` lösen Fehlerfälle aus | Debug-Schlüssel | Emulator, Unit- und Instrumented-Tests, CI |
| Release | `ClaudeAiClient` | Release-Schlüssel aus `~/.gradle/gradle.properties`, sonst unsigniert | Auslieferung auf die beiden Geräte per Hand (doc-10) |

Release-Builds laufen ohne R8-Optimierung (`optimization.enable = false`).

### 7.3 Entwicklungs- und Prüfumgebung

| Knoten | Rolle |
|---|---|
| Entwickler-PC (Windows) | Hauptordner auf `main`, ein Worktree je Task unter `../Sprachgarten-worktrees/`, geteilter Gradle-Daemon und Build-Cache, zwei Emulator-Plätze (Ports 5560/5562) über `pool.py`, private Lexikon-Ablage als Geschwisterordner. |
| GitHub | Öffentliches Repo, Ruleset `main-schutz` (Squash-Merge, Pflicht-Checks), Auto-Merge bei Label `low-risk`. |
| GitHub Actions | `ci.yml`: Build, Unit-Tests, Spotless, Lint, Hook-Tests, Tests von Task-Werkzeug und Dokument-Index, Lexikon-Tool-Tests, ohne Secrets und ohne APK-Upload. `claude-review.yml`: Review nach doc-5 mit dem einzigen Repo-Secret, nur für PRs des Repo-Besitzers. |
| Anthropic Console | Zwei getrennte Workspaces: Lexikon-Anreicherung und App, jeweils mit Ausgabenlimit. |

---

## 8. Querschnittliche Konzepte

### 8.1 Domänenmodell

```mermaid
classDiagram
    class LexiconEntry {
      id: stabil
      lemma, partOfSpeech, genders
      translations, examples, forms
      units
    }
    class PersonalWord {
      id: personal:es:UUIDv4
    }
    class EntryProgress {
      entryId
      stage 1..4
      fsrs: Stabilität, Schwierigkeit, fällig
      status
    }
    class UnitProgress {
      unitId
      stage, fsrs, status
    }
    class AnswerRecord {
      entryId oder unitId
      sessionId, result, rating
      stageBefore, stageAfter
      rulesVersion
    }
    class SessionRecord {
      budget, activeTime, endReason
      sessionRulesVersion
    }
    class GrammarUnit
    LexiconEntry "1" <.. "0..1" EntryProgress : über ID
    PersonalWord "1" <.. "0..1" EntryProgress : über ID
    GrammarUnit "1" <.. "0..1" UnitProgress : über ID
    SessionRecord "1" -- "*" AnswerRecord
```

Ein Eintrag ohne Lernstand gilt als unbekannt (doc-3 E11). Die Begriffe stehen im Glossar (Abschnitt 12).

### 8.2 Persistenz, stabile IDs und Migrationen

- **Trennung nach Lebenszyklus** (doc-3 E7): Inhalte, die die App ersetzt (Lexikon) oder neu erzeugen kann (`content.db`), liegen getrennt von Nutzerdaten (`learner.db`, `personal.db`).
- **Verweise nur über stabile IDs**: Die Lerner-DB enthält keine Wortinhalte, nur Eintrags-, Einheiten-, Inhalts- und Anfrage-IDs. Lexikon-IDs bleiben über Versionen stabil, veraltete IDs stehen mit `replacedBy` in `deprecated_entry`. Eigene Wörter haben `personal:es:<UUIDv4>`.
- **Migrationen**: Schemas von Lerner-, Personal- und Lexikon-DB sind unter `app/schemas/` exportiert. Für Lerner- und Personal-DB bauen Migrationstests (`LearnerDatabaseMigrationTest`, `PersonalDatabaseMigrationTest`) jede exportierte Version nach und führen sie auf das aktuelle Schema; ein Test verbietet `fallbackToDestructiveMigration` außer für `content.db`. Eine ausgelieferte Schema-Version wird nie geändert (doc-10 D1).
- **Transaktionen**: Lernstand und Protokolleintrag einer Antwort, Anki-Zuordnung samt Lernstand und Satzverwaltung werden jeweils in einer Room-Transaktion geschrieben.
- **Fehlende Verweise**: IDs, die nicht auflösbar sind, werden übersprungen und gemeldet, nicht gelöscht (doc-3 E9, E20).
- **Lexikon als Vertrag**: Das exportierte Room-Schema der Lexikon-DB ist die Schnittstelle zum Python-Werkzeug (doc-3 E8).

### 8.3 Datensicherung

Auto Backup mit reiner Einschlussliste: `learner.db`, `learner.db-wal`, `personal.db`, `personal.db-wal`. Tests prüfen die Dateiliste für jeden Sicherungsweg. Regeln und Begründung, auch für die Reihenfolge „erst Inhalt, dann Vormerkung“: doc-3 E9 und E20.

### 8.4 Offline-First und Rückfall

- Kein Ablauf im Training wartet auf das Netz. KI-Inhalte entstehen vorab (Lückensätze) oder nur auf ausdrücklichen Wunsch (Geschichten, Fotos, Lesetexte, Wortvorschläge).
- Jede `AiResult.Failure` führt zum Rückfall auf das Lexikon oder zu einem unveränderten Formular (doc-12 I9).
- Archive (Geschichten, Foto-Lektionen, Lesetexte) sind ohne Netz lesbar.
- Ohne Netz geht keine Anfrage hinaus und es wird nichts gezählt.

### 8.5 KI-Integration

- **Kapselung**: Nur `core.ai` kennt den Anbieter; Anfragen nur über `AiService` (Key, Tageslimits nach Bereich, 401-Markierung). Modell und effort in `ClaudeSettings` (Sonnet 5.5, `low`).
- **Versionierte Arbeitsanweisungen**: Jede Textänderung bekommt einen neuen Ordner `assets/ai/v<n>/` und eine höhere `AiPrompts.PROMPT_VERSION`; Antwortformate tragen eigene `formatVersion`.
- **Strukturierte Ausgabe**: Jede Anfrageart hat ein JSON-Schema; der echte Client erzwingt es über `output_config.format`.
- **Lokale Prüfung**: Prüfer in `core.learner` kontrollieren Schema, Sprache, Formen, Lexikon-Abdeckung und Grammatik-Einheiten (doc-12 I7, doc-13, doc-15 T3). Unpassende Teile entfallen einzeln.
- **Melden**: Nutzer können KI-Inhalte melden; Meldungen liegen vollständig in der Lerner-DB (doc-12 I8, I11).
- **Protokoll**: Das Anfrageprotokoll enthält Art, Zahlen, Gründe und Tokens, aber keine Wörter oder Antworten der Eingabehilfe.

### 8.6 Sicherheit und Secrets

- Vier Secrets, keines im Projektordner (CLAUDE.md, „Secrets“): Release-Keystore, OAuth-Token des Claude-Reviews (nur als Repo-Secret), API-Key der Lexikon-Anreicherung (nur in einer Terminal-Sitzung des Entwicklers), API-Keys der App (nur auf dem Gerät).
- App-Key: AES-GCM mit Schlüssel aus dem Android Keystore, eigene Preferences-Datei außerhalb des Backups, nie wieder angezeigt.
- Agenten lesen, erzeugen oder übertragen keine Secrets; `.claude/settings.json` sperrt typische Secret-Dateien zusätzlich, Hooks schützen vor riskanten Befehlen.
- GitHub: Workflows mit Secret nur für den Repo-Besitzer, kein `pull_request_target` mit fremdem Code, PRs nur durch Collaborators (doc-3 E19).
- `FileProvider` nicht exportiert, Zugriff nur über das Teilen-Intent.

### 8.7 Datenschutz

- Öffentliches Repo: Personen nur als Rollen, keine Klarnamen, Pfade mit Benutzernamen oder privaten Daten (CLAUDE.md, „Datenschutz“).
- An die KI geht nur, was doc-12 I5, doc-13 P9 und doc-15 T6 erlauben. Fotos ohne Metadaten, eingefügter Text ohne E-Mail-Adressen und Telefonnummern. Nie gesendet: Namen, Geräte-IDs, Lerner-DB im Ganzen.
- Freigaben für die Eingabehilfe je Gerät und widerrufbar (doc-3 E20).
- Lexikon-Daten und Anki-Daten bleiben privat; Tests nutzen nur selbst erzeugte Daten.

### 8.8 Sprachmodule und Mehrsprachigkeit

Der Kern holt ein `LanguageModule` über `LanguageModules` nach Sprach-Tag. Das Modul liefert Locale, Akzentfaltung, Artikel je Genus, Normalisierung der Antwort, Zerlegung in Wörter, Klassen von Einheiten und sprachspezifische Anzeigeformen (doc-3 E5). Sprachspezifische Hinweise an die KI liegen als `<art>.<sprache>.md` im Asset. Neue Kernfunktionen dürfen nichts Spanisch-Spezifisches voraussetzen (doc-2 Abschnitt 7).

### 8.9 Konfiguration und Regelversionen

Schwellwerte der Lernlogik sind Konfigurationsobjekte (`LadderRules`, `SessionRules`, `FsrsSettings`, `AiLimits`, `ClaudeSettings`, `PhotoImageSettings`) mit Standardwerten im Code. Jede Änderung der Bedeutung erhöht die Regelversion, die jede Antwort und jede Sitzung mitspeichert (doc-4 R11, doc-8 S9). Vor einer Auslieferung prüft doc-10 D3, ob gespeicherte Werte ihre Bedeutung behalten.

### 8.10 UI und Zustandsführung

- Compose-Screens beobachten `StateFlow` der ViewModels; Ereignisse gehen als Methodenaufrufe zurück (unidirektional, doc-3 E2).
- Navigation ohne Navigationsbibliothek: `MainActivity` hält die ViewModels und schaltet über gespeicherte Zustände zwischen Bereichen (`rememberSaveable`), Startseite und Garten liegen in einem Pager.
- Gestaltung nach doc-9 (Palette, Typografie, Beet und Garten), Erscheinungsbild hell/dunkel/System unabhängig vom Gerät.
- Animationen und Klänge abschaltbar; keine Streaks, keine Strafen (doc-2 Abschnitt 4).

### 8.11 Nebenläufigkeit

Kotlin Coroutines und Flow; Datenbank- und Schlüsselzugriffe auf einem injizierten IO-Dispatcher, nie auf dem Aufrufer-Thread. Hintergrundarbeit mit Netzbedarf läuft über WorkManager mit Hilt-Worker-Factory. Abbrechen einer KI-Anfrage verwirft eine spätere Antwort.

### 8.12 Testkonzept

| Ebene | Werkzeug | Gegenstand |
|---|---|---|
| Fachlogik | JUnit 4, `kotlinx-coroutines-test` | `core.model`, `core.learner`, `core.srs` (Testfälle aus py-fsrs), `core.session` |
| Persistenz | Robolectric, Room | DAOs, Repositories, Migrationstests, Verbot destruktiver Migration, Backup-Dateiliste |
| KI | `FakeAiClient`, `MockWebServer` | `AiService`, `ClaudeAiClient`, Prüfer, Generatoren; nie die echte API |
| Architektur | Konsist | Abhängigkeitsregeln (Abschnitt 5.2) |
| Gerät | Instrumented-Tests (`am instrument` im reservierten Emulator), Compose-UI-Tests | Lexikon-Asset im APK, ausgewählte Abläufe |
| Manuell | Emulator mit Screenshots unter `captures/sg-<nr>/` | Jede UI-Änderung vor Abschluss (DoD) |
| Werkzeuge | `unittest` | `tools/lexicon`, `tools/emulator`, `tools/task`, `tools/docs` (Index der Konzeptdokumente), Hooks unter `.claude` und `.codex` |

Größenordnung am 29.12.2026: rund 39.000 Zeilen Kotlin in `src/main`, 147 Testdateien unter `src/test`, 10 unter `src/androidTest`.

### 8.13 Entwicklungsprozess als Architekturbestandteil

Weil Agenten den Code schreiben, sind Regeln Teil der Architektur: ein Task je Worktree, lokales Review mit dem `projektmanager` (einzige Prüfung von Code-Qualität, doc-5 K13), Claude-Review in der CI, Auto-Merge nur außerhalb der Sperrliste (Regeln, Agenten, `.github/`, Schemas der dauerhaften Datenbanken, Signierung und Version, Manifest, Wrapper, Lizenzdateien). Änderungen an diesen Stellen merged der Entwickler selbst.

---

## 9. Architekturentscheidungen

Alle Entscheidungen E1–E21 mit Begründung, Alternativen und Folgen stehen in **doc-3**; eine Übersicht mit Kurzinhalt je Entscheidung steht im Index am Anfang von doc-3.

Bewusst vertagt (doc-3): Offline-Verhalten der Sprachausgabe nach dem Umstieg auf Cloud-TTS.

---

## 10. Qualitätsanforderungen

### 10.1 Qualitätsbaum

```mermaid
flowchart LR
    Q((Qualität))
    Q --> I[Datenintegrität]
    Q --> O[Offline-Verfügbarkeit]
    Q --> S[Datenschutz & Sicherheit]
    Q --> W[Wartbarkeit]
    Q --> K[Korrektheit Lernlogik]
    Q --> U[Benutzbarkeit]
    I --> I1[Updates ohne Verlust]
    I --> I2[Backup & Wiederherstellung]
    O --> O1[Training ohne Netz]
    O --> O2[Rückfall bei KI-Fehlern]
    S --> S1[Keine Secrets im Repo]
    S --> S2[Minimale Daten an die KI]
    S --> S3[Kostengrenzen]
    W --> W1[Neue Sprache]
    W --> W2[Anbieterwechsel]
    W --> W3[Agententauglichkeit]
    K --> K1[Bewertung nach doc-4]
    K --> K2[Nachjustierbar]
    U --> U1[Keine Pflege, kein Druck]
```

### 10.2 Qualitätsszenarien

| Nr. | Qualität | Szenario (Auslöser → Reaktion → Messgröße) | Absicherung |
|---|---|---|---|
| QS-1 | Integrität | Eine neue APK mit neuem Lexikon wird über die alte installiert → Lexikon wird ersetzt, Lernstand bleibt → 0 verlorene Lernstände; Einträge ohne Nachfolger werden übersprungen, nicht gelöscht. | `LexiconInstaller`, ID-Prüfung in `build_db.py`, doc-10 D2 |
| QS-2 | Integrität | Lerner-DB-Schema steigt von 12 auf 13 → Migration aus jeder exportierten Version → Migrationstest grün, kein destruktiver Rückfall. | Migrationstest, Verbotstest, Sperrliste K12 |
| QS-3 | Integrität | Neues Gerät, Wiederherstellung aus Auto Backup → Lernstand und eigene Wörter sind da, Lexikon kommt aus dem APK; fehlende IDs werden gemeldet und erhalten. | Backup-Regeln, Tests der Dateiliste |
| QS-4 | Offline | Flugmodus, Person A startet eine 10-Minuten-Sitzung → Sitzung läuft vollständig mit Lexikon-Sätzen und System-TTS → keine Fehlermeldung, kein Warten. | doc-12 I9, Fake-Fehlerkeys `fake-offline` |
| QS-5 | Offline | Claude-API antwortet mit HTTP 401 → Key wird als abgelehnt markiert, keine weiteren Anfragen, Training unverändert → Zustand in „KI-Funktionen“ sichtbar. | `AiService`, Fake-Key `fake-401` |
| QS-6 | Sicherheit | Ein Agent baut die Release-APK → APK und `app/build/` enthalten keinen Key → Key existiert nur verschlüsselt auf dem Gerät. | doc-3 E16 Weg 1b |
| QS-7 | Datenschutz | Person A sendet ein Foto mit GPS-Daten → gesendetes JPEG enthält kein EXIF/XMP/ICC → Unit-Test an Foto mit Metadaten. | `JpegMetadata`, Tests |
| QS-8 | Kosten | Ein Fehler löst Anfragen in Schleife aus → nach 20 Anfragen je Lerntag (Bereich Inhalte) stoppt `AiService` → höchstens Tageslimit, darüber Workspace-Limit 10 USD/Monat. | `AiLimits`, Console-Limit |
| QS-9 | Wartbarkeit | Schwedisch wird aktiviert → `lang.sv`, `di`, Lexikon-Asset und Sprachwahl in der UI ändern sich, im Kern nur die heute auf Spanisch festgelegten Stellen (TS-8) → kein Import von `lang.sv` in `core`. | `ArchitectureTest` |
| QS-10 | Wartbarkeit | Wechsel von direkter API zu einem Weiterleitungsdienst → nur eine neue `AiClient`-Implementierung und ihre Bindung in `di` → keine Änderung außerhalb `core.ai`/`di`. | Port `AiClient`, doc-3 E16 |
| QS-11 | Wartbarkeit | Ein Agent importiert versehentlich `lang.es` in `core.session` → `testDebugUnitTest` schlägt lokal und in der CI fehl → PR kann nicht gemergt werden. | Konsist, Pflicht-Check |
| QS-12 | Korrektheit | Person A tippt „la casa“ statt „casa“ oder vergisst einen Akzent → Ergebnis „richtig“ bzw. „fast richtig“ nach doc-4 R6 → Unit-Tests der Bewertung. | `AnswerGrader`, Tests |
| QS-13 | Korrektheit | Ein KI-Lückensatz nutzt eine nicht freigeschaltete Grammatik-Einheit → Satz wird verworfen, Grund protokolliert → erscheint nie im Training. | `AiContentChecker`, doc-12 I7 |
| QS-14 | Nachjustierbarkeit | Nach vier Wochen sollen Schwellwerte angepasst werden → jede Antwort mit Regelversion, Stufe vorher/nachher und Stabilität liegt vor. | Antwortprotokoll, doc-4 R12 |

---

## 11. Risiken und technische Schulden

Gefunden bei der Analyse am 29.12.2026. Bewertung: **hoch** = kann Nutzerdaten oder Betrieb gefährden, **mittel** = erschwert Weiterentwicklung spürbar, **niedrig** = beobachten.

### 11.1 Risiken

| Nr. | Risiko | Bewertung | Fundstelle | Gegenmaßnahme heute / Vorschlag |
|---|---|---|---|---|
| R-1 | **Auto Backup ohne gemeinsamen Stand** von `learner.db` und `personal.db`: Nach einer Wiederherstellung können Vormerkungen auf fehlende eigene Wörter zeigen oder umgekehrt. | mittel | doc-3 E9; `res/xml/data_extraction_rules.xml` | Inhalt vor Vormerkung speichern, fehlende IDs überspringen und erhalten. Ein manueller Export kommt laut doc-3 E9 erst nach dem MVP und hat noch keinen Task; bei wachsendem Datenbestand neu bewerten. |
| R-2 | **Key auf dem Gerät** lässt sich mit Root- oder Debug-Zugriff auslesen. | niedrig | doc-3 E16, `core/data/ai/EncryptedApiKeyStore.kt` | Workspace- und Tageslimits begrenzen den Schaden, Key je Gerät widerrufbar. |
| R-3 | **Abhängigkeit vom KI-Modell**: Modell-ID und effort sind fest im Code; wird `claude-sonnet-5-5` abgekündigt, schlagen alle KI-Funktionen fehl, bis eine neue APK ausgeliefert ist. | mittel | `core/ai/AiSettings.kt` (`ClaudeSettings`) | Rückfall hält das Training am Laufen. Vorschlag: Abkündigungen von Anthropic beobachten und Modellwechsel als regelmäßige Auslieferungsprüfung in doc-10 aufnehmen. |
| R-4 | **AnkiDroid-Schnittstelle** ist erst ab 2.24.0 vollständig und schluckt Fehler beim Aussetzen still. | niedrig | doc-3 E21, `core/data/anki/` | Kontrolle `queue = -1`, Wiederholung beim nächsten Start; ohne Anki passiert nichts. |
| R-5 | **Echtes Lexikon nur privat**: CI und Agenten prüfen nur das Testlexikon; Fehler, die nur mit echten Daten auftreten, sieht erst der Entwickler. | mittel | `app/build.gradle.kts` (`sprachgarten.lexiconAssets`), doc-10 D2 | ID-Prüfung im Werkzeug, Emulator-Prüfung mit echtem Lexikon vor jeder Auslieferung. |
| R-6 | **Datenverlust bei Fehlbedienung des Lexikon-Baus**: Geht die vorige `lexicon.db` verloren, greift die ID-Prüfung nicht. | mittel | doc-10 D2, `tools/lexicon/README.md` („Sicherung“) | Sicherung nach jeder Änderung; vor dem Bau aus der Sicherung zurückholen. |
| R-7 | **Prozesskomplexität**: Viele Regeln (Worktrees, Sperrliste, zwei Reviews, Emulator-Pool) für einen Entwickler; ein Regelbruch durch einen Agenten wird erst im Review sichtbar. | niedrig | `CLAUDE.md`, doc-5 | Hooks, Architektur-Test, Pflicht-Checks, Sperrliste. |
| R-8 | **Offen: Sprachausgabe nach Cloud-TTS-Umstieg ohne Netz** | niedrig | doc-3 E13, E18 | Wird mit dem Umstieg entschieden; Port `SpeechOutput` hält die Wahl offen. |

### 11.2 Technische Schulden

| Nr. | Schuld | Bewertung | Fundstelle | Vorschlag |
|---|---|---|---|---|
| TS-1 | **Navigation und ViewModel-Haltung in `MainActivity`**: 642 Zeilen, 19 ViewModels auf Activity-Ebene, Bereiche über `rememberSaveable`-Flags. Jeder neue Bereich vergrößert die Datei, Zustände leben länger als nötig. | mittel | `MainActivity.kt` | Navigation-Compose mit Hilt-ViewModels je Ziel einführen, sobald ein weiterer Bereich (z. B. Spiel La Finca, doc-14) dazukommt. |
| TS-2 | **Große Trainingsdateien**: `TrainingViewModel.kt` (958 Zeilen, 15+ Abhängigkeiten) und `TrainingScreen.kt` (934 Zeilen). | mittel | `core/ui/training/` | Übungstypen bzw. Einheiten-Ablauf in eigene Zustandshalter auslagern; Orchestrierung in einen Use-Case in `core.session`. |
| TS-3 | **Repository-Schnittstellen im Daten-Package**: `core.learner` (2 Dateien) und `core.session` (5 Dateien) importieren Schnittstellen und Typen aus `core.data.*`, darunter `TrainingVocabulary`/`TrainingWords` aus `core.data.personal`. Die Schnittstellen sind reines Kotlin, die Regel „Fachlogik frei von Android“ ist eingehalten, aber die Richtung Fachlogik → Datenschicht ist ungewöhnlich und nicht automatisch begrenzt. | niedrig | `core/data/learner/LearnerRepositories.kt`, `core/data/lexicon/LexiconRepository.kt`, `core/data/personal/TrainingVocabulary.kt`; Nutzer z. B. `SessionStarter.kt`, `ProgressOverview.kt`, `WordOverview.kt`, `WordDetails.kt` | Schnittstellen nach `core.model` oder ein eigenes `core.repository` verschieben, oder Regel im Architektur-Test festhalten. |
| TS-4 | **Android-Freiheit der Fachlogik ungeprüft**: `ArchitectureTest` prüft die Sprachregeln und die TTS-Regel, nicht aber, dass `core.model`, `core.learner`, `core.srs`, `core.session` keine `android.*`- oder `core.ui`-Importe haben. | niedrig | `app/src/test/.../ArchitectureTest.kt` | Zusätzliche Konsist-Regel; heute 0 Verstöße, die Regel wäre also sofort grün. |
| TS-5 | **Release ohne R8**: APK etwa 73 MB statt 34 MB, vor allem durch das Anthropic-SDK. | niedrig | `app/build.gradle.kts` (`optimization.enable = false`), doc-3 E16 | Bewusst abgewogen; R8 mit Keep-Regeln für SDK und Room prüfen, falls Größe oder Startzeit stören. |
| TS-6 | **doc-3 mischt Entscheidung und Umsetzung**: Viele „Umsetzung (SG-…)“-Absätze mit Klassen- und Dateinamen veralten schneller als die Entscheidung. | niedrig | doc-3 E7, E16, E20 | Neue Umsetzungsdetails eher in dieses Dokument (Abschnitte 5–8) oder in Code-Kommentare; doc-3 auf Entscheidung, Begründung, Folgen begrenzen. |
| TS-7 | **Ein Gradle-Modul**: Build- und Testzeiten wachsen mit dem Code (~39.000 Zeilen), Grenzen sind nur per Test abgesichert. | niedrig | doc-3 E5 | Aufteilen erst bei spürbaren Build-Zeiten; Kandidaten: `core.model`+`core.srs`+`core.learner` als reines Kotlin-Modul, `lang.*`. |
| TS-8 | **Spanisch im Kern festgelegt**: Mehrere Stellen in `core` verzweigen auf Spanisch oder nennen `es`/`es-ES` direkt. Teils gewollt (eigene Wörter nur Spanisch, doc-3 E20), aber Schwedisch braucht dort Änderungen im Kern, die der Architektur-Test nicht erkennt. Außerdem nutzt `core.ai` den Lerntag aus `core.session`. | niedrig | `SessionStarter.kt`, `ProgressOverview.kt`, `GapSentenceGenerator.kt`, `StoryService.kt`, `PhotoLessonService.kt`, `VocabularyIndex.kt` (`modules["es-ES"]`), `WordSuggestionService.kt`, `core/ui/LearningLanguage.kt`; `core/ai/AiRequestQuota.kt` | Mit SG-33 (Schwedisch) die Sprache aus `LearningLanguage` durchreichen; bis dahin keine neuen festen Sprachkennungen im Kern. |

---

## 12. Glossar

| Begriff | Bedeutung |
|---|---|
| **Eintrag** | Ein Lerngegenstand des Wortschatzes: Lexikon-Eintrag oder eigenes Wort, identifiziert durch eine stabile Eintrags-ID. |
| **Lexikon** | Schreibgeschützte, mit der App ausgelieferte Datenbank des Grundwortschatzes (`lexicon.db`). |
| **Testlexikon** | Kleines, selbst geschriebenes Lexikon im Repo für CI und Tests. |
| **Eigenes Wort** | Vom Nutzer angelegter Eintrag in `personal.db` mit ID `personal:es:<UUIDv4>`. |
| **Lexikon-Wunsch** | Gesammeltes Wort ohne Lexikon-Eintrag, Kandidat für die nächste Lexikon-Erweiterung (doc-13 P5). |
| **Einheit** | Grammatik-Einheit aus dem Katalog (doc-11), eigener Lerngegenstand mit eigenem Lernstand. |
| **Übungsleiter / Stufe** | Vier Übungsstufen: 1 Erkennen, 2 Hörverstehen, 3 Abrufen, 4 Im Kontext (doc-4). |
| **Lernstand** | Stufe, FSRS-Stand und Status eines Eintrags oder einer Einheit. |
| **Status** | *unbekannt* (kein Lernstand), *im Training*, *sitzt*, *ignoriert*; dazu pausiert/gesperrt (doc-4 R5). |
| **FSRS** | Free Spaced Repetition Scheduler; bestimmt, wann ein Lerngegenstand wieder fällig ist. |
| **Antwortprotokoll** | Nur ergänzte Liste aller Antworten mit Regelversion, Grundlage zum Nachjustieren. |
| **Vormerkung** | Eintrag auf der Warteliste für neue Wörter, nur ID und Reihenfolge (doc-8 S4). |
| **Dosierung / Regler** | Neue Wörter je 10 Minuten, angepasst nach Trefferquote (doc-8 S4). |
| **Lerntag** | Tagesgrenze für Planung und Limits (doc-8). |
| **Satzvorrat** | KI-Lückensätze in `content.db`, die Sätze aus dem Lexikon ergänzen (doc-12 I2). |
| **Foto-Lektion** | Kurze Lektion, die die KI aus einem Foto erstellt (doc-13). |
| **Text lesen** | Modus unter „Foto“: Text satzweise mit Übersetzung und Erklärungen (doc-15). |
| **Arbeitsanweisung** | Versionierter Prompt mit Schema unter `assets/ai/v<n>/`. |
| **Regelversion** | `rulesVersion`, `sessionRulesVersion`: Version der Schwellwerte, mit jeder Antwort bzw. Sitzung gespeichert. |
| **Sprachmodul** | Implementierung von `LanguageModule` für eine Sprache (`lang.es`, `lang.sv`). |
| **Sperrliste** | Dateien und Bereiche, deren Änderung der Entwickler selbst merged (doc-5 K12). |
| **Worktree** | Eigener Git-Arbeitsordner je Task unter `../Sprachgarten-worktrees/`. |
| **Fake** | `FakeAiClient`, ersetzt die echte KI in Debug-Build, Tests und Emulator. |
