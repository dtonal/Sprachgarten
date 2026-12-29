---
id: doc-3
title: Sprachgarten – Architektur-Entscheidungen
type: specification
created_date: '2026-12-01T19:06:15Z'
updated_date: '2026-12-03T19:00:00Z'
tags:
  - konzept
  - architektur
---
# Sprachgarten – Architektur-Entscheidungen

*Ergebnis von SG-2 · Grundlage: doc-1 (Konzeptentwurf), doc-2 (Vision & MVP) · Status: entschieden (Stand 01.12.2026, E19 ergänzt am 02.12.2026, Verweis auf doc-6 und Lizenz in E19 am 03.12.2026, Antwortprotokoll und Sitzungsdaten in E7/E11 am 03.12.2026, E15 geändert am 03.12.2026, Startpaket in E15 und Folgerung in E16 am 04.12.2026, E16 entschieden am 21.12.2026, Verweise auf doc-12 in E16 am 21.12.2026, Bild-Anfrage in E16 am 23.12.2026, Modellwahl in E15 am 27.12.2026, E21 Übernahme aus AnkiDroid am 28.12.2026)*

<!-- INDEX:BEGIN -->
**Index** (Abschnitte mit Kurzinhalt; bei Widerspruch gilt der Abschnitt; geprüft von `tools/docs/check_index.py`)

- Rahmen aus SG-1 (doc-2) — Android per APK, MVP lokal ohne LLM und Backend, nur Spanisch, ein Profil
- **E1** Sprache und UI — Kotlin, Jetpack Compose, Material 3
- **E2** Architekturmuster — MVVM mit unidirektionalem Datenfluss, Logik in Use-Cases, Daten in Repositories
- **E3** Dependency Injection — Hilt, Sprachmodule per Multibinding
- **E4** Mindest-Android-Version — `minSdk` 35 (Android 15)
- **E5** Modulstruktur — ein Modul `:app`, Packages, Abhängigkeitsregel, Schnittstelle `LanguageModule`
- **E6** Datenbank — Room; vier Datenbanken, KI-Lückensätze per WorkManager
- **E7** Trennung von Lexikon und Lernerdaten — Lexikon-DB, Lerner-DB, `personal.db`, `content.db`; Lerner-DB nur mit IDs; Migrationen, Austausch des Lexikons
- **E8** Auslieferung des Lexikons — SQLite aus dem Austauschformat als Asset, Room-Schema als Vertrag mit `build_db.py`
- **E9** Datensicherung — Auto Backup nur für `learner.db` und `personal.db` samt WAL, `content.db` nicht
- **E10** Spaced-Repetition-Algorithmus — FSRS selbst implementiert in `core.srs`, Standardparameter
- **E11** Lernstand pro Eintrag — ein FSRS-Stand, Leiterstufe und Status je Eintrag; Antwortprotokoll und Sitzungsdaten
- **E12** Automatische Bewertung — Bewertung aus der Antwort, keine Selbsteinschätzung; Regeln in doc-4
- **E13** Sprachausgabe (TTS) — System-TTS im MVP, später Cloud-TTS, beides hinter `core.audio`
- **E14** Sprachvarianten — `es-ES` mit *vosotros*, `sv-SE`
- **E15** KI für die Lexikon-Aufbereitung (MVP) — Claude-API mit Message-Batches, Modellwahl, Key nur beim Entwickler
- **E16** KI-Funktionen und Backend nach dem MVP — Claude-API direkt mit Key je Gerät, Kostenbremse, gesendete Daten, Fake, Umsetzung `core.ai`
- **E17** Aufbereitungs-Tools und Repository-Struktur — Python-Werkzeuge unter `tools/` im selben Repo
- **E18** Offline-Anforderungen — Training und Fortschritt immer offline, KI darf Netz voraussetzen
- **E19** Öffentliches GitHub-Repository — öffentlich wegen Free-Plan; Bedingungen zu Datenschutz, Lizenzen, Builds, Actions, Apache-2.0
- Bewusst vertagt — offene und inzwischen entschiedene Punkte
- **E20** Eigene spanische Vokabeln nach dem MVP (SG-76) — Zielbild für Suche, eigene Wörter, `personal.db` und KI-Hilfe
  - Suchen und auswählen (SG-84) — Offline-Suche über Lexikon und eigene Wörter, Vormerken
  - Von Hand ergänzen (SG-84) — Pflichtfelder, Dublettenprüfung, Vormerkung beim Speichern
  - Dauerhafte Daten und Sicherung (SG-83) — `personal:es:<UUIDv4>`, Vormerkungen nur als ID, Backup, Sammelliste (SG-94)
  - Optionale KI-Hilfe (SG-86) — Freigabe, Schnellmodus, Deutsch → Spanisch, Prüfung der Vorschläge
- **E21** Vokabeln aus AnkiDroid übernehmen (SG-81) — direkter Zugriff über `FlashCardsContract`, Sprachgarten übernimmt und setzt Karten aus
  - Schnittstelle und Voraussetzungen — AnkiDroid ab 2.24.0, Spalten, Recht, Verhalten ohne Anki
  - Ablauf — Abholen beim Start, eindeutige Notizen automatisch, übrige in der Prüfliste
  - Daten — Tabelle der Zuordnungen nur mit IDs und Zahlen, Aussetzen bestätigen
<!-- INDEX:END -->

Jede Entscheidung folgt dem Muster „Wir nehmen X, weil Y“. Bewusst vertagte Punkte stehen am Ende.

---

## Rahmen aus SG-1 (doc-2)

- Android, Installation per APK, kein Play Store
- MVP rein lokal: kein LLM und kein Backend zur Laufzeit, kein Konto, kein Sync
- MVP nur mit Spanisch, Schwedisch folgt danach (doc-2 Abschnitt 7, seit 03.12.2026); die Architektur bleibt mehrsprachig
- Ein Profil pro Gerät

---

## E1 – Sprache und UI

**Entscheidung:** Kotlin, Jetpack Compose mit Material 3.

**Begründung:** Heutiger Android-Standard. Compose ist deklarativ und gut testbar, und Claude Code kennt diesen Stack am besten. Kotlin ist für einen Java-Entwickler schnell lesbar.

## E2 – Architekturmuster

**Entscheidung:** MVVM mit unidirektionalem Datenfluss: Compose-Screens beobachten `StateFlow` aus `ViewModel`s, die Logik liegt in Use-Cases/Services, der Datenzugriff in Repositories.

**Begründung:** Von Google empfohlenes Muster für Compose, verbreitet und gut dokumentiert. Die Fachlogik (Lernermodell, Spaced Repetition, Sitzungsplaner) bleibt so UI-frei und unit-testbar.

## E3 – Dependency Injection

**Entscheidung:** Hilt.

**Begründung:** Android-Standard mit offizieller Integration für ViewModels und Compose-Navigation. Er erlaubt, die Sprachmodule als Implementierungen einer gemeinsamen Schnittstelle einzubinden (z. B. per Multibinding), ohne dass der Kern die konkreten Module kennt.

## E4 – Mindest-Android-Version

**Entscheidung:** `minSdk` 35 (Android 15). `targetSdk`/`compileSdk` = jeweils aktuelle stabile Version beim Anlegen des Projekts (SG-5).

**Begründung:** Beide Zielgeräte laufen mit Android 15. Da die App nur für den Eigengebrauch ist, gibt es keinen Grund, ältere Versionen zu unterstützen. Das vereinfacht Code und Tests.

## E5 – Modulstruktur

**Entscheidung:** Ein einziges Gradle-Modul (`:app`) mit klarer Package-Grenze zwischen sprachunabhängigem Kern und Sprachmodulen.

**Begründung:** Für ein kleines Projekt ist ein Modul einfacher zu bauen und für Claude Code leichter zu überblicken. Die Trennung von Kern und Sprachen aus doc-1 wird über Packages und eine Abhängigkeitsregel abgesichert. Ein späteres Aufteilen in Gradle-Module bleibt möglich, weil die Grenze von Anfang an sauber ist.

**Package-Struktur (relativ zum Basis-Package, das in SG-5 festgelegt wird):**

```
core/          sprachunabhängiger Kern
  model/       Domänenmodelle (Lemma, Lernstand, Sitzung …)
  learner/     Lernermodell
  srs/         Spaced Repetition
  session/     Sitzungsplaner
  data/        Datenbanken, Repositories, Hintergrund-Erzeugung der KI-Inhalte (SG-78)
  audio/       Schnittstelle Sprachausgabe (E13)
  ai/          Schnittstelle KI-Funktionen (E16) – im MVP noch leer, Implementierungen und Fake ab SG-74,
               Arbeitsanweisungen als Asset `ai/v<aiPromptVersion>/` ab SG-78
  ui/          Screens, ViewModels, Theme
lang/
  api/         Schnittstelle LanguageModule (Umfang im MVP siehe unten)
  es/          Sprachmodul Spanisch
  sv/          Sprachmodul Schwedisch
di/            Hilt-Module, verdrahtet Kern und Sprachmodule
```

**Abhängigkeitsregel:**

- `core` darf nur `lang.api` kennen, niemals `lang.es` oder `lang.sv`.
- `lang.es` und `lang.sv` dürfen `lang.api` und `core.model` nutzen.
- Nur `di` kennt die konkreten Sprachmodule.
- Die Regel soll automatisch geprüft werden (z. B. per Architektur-Test). Umsetzung in SG-7.

**Schnittstelle `LanguageModule` im MVP (SG-19):**

Ursprünglich waren Lemmatisierung, Besonderheiten und Metadaten vorgesehen. Lemmatisierung braucht das MVP zur Laufzeit nicht, weil das Lexikon fertig aufbereitet ausgeliefert wird (E8, doc-7); sie bleibt Aufgabe der Werkzeuge unter `tools/`. Die Schnittstelle enthält deshalb nur, was der Kern zur Laufzeit von einer Sprache wissen muss (doc-4 R6.4):

| Inhalt | Spanisch | Schwedisch |
|---|---|---|
| Sprach-Tag (BCP 47) und Locale für Kleinschreibung und Sprachausgabe (E14) | `es-ES` | `sv-SE` |
| Akzentfaltung für „fast richtig“ | á é í ó ú ü → a e i o u u, ñ → n | å ä → a, ö → o, é → e |
| Akzeptierte Artikel zum Genus; Ausnahmen aus dem Lexikon (`articles`) ersetzen sie | m: *el, un*; f: *la, una* | utrum: *en*; neutrum: *ett* |
| Anzeigeartikel, einer pro Genus | bestimmt: *la casa*, *el/la estudiante* | unbestimmt: *ett hus* |
| Erkannte Artikel am Anfang einer Nomen-Eingabe, zum Abtrennen | *el, la, los, las, un, una, unos, unas* | *en, ett* |
| Sprachspezifische Normalisierung (R6.1 Schritt 4) | – | optionales *att* vor Verben entfernen |
| Anzeigeform und Text für die Sprachausgabe | aus Lemma, Wortart, Genus und Artikeln | ebenso |

- Genus und Wortart sind als gemeinsame Typen in `core.model` definiert, weil Kern, Lexikon und Sprachmodule sie teilen.
- Der Kern holt ein Modul über `LanguageModules` (in `lang.api`) nach Sprach-Tag. `di` bindet die konkreten Module per Hilt-Multibinding in diese Menge; eine neue Sprache wird nur dort ergänzt.
- Ablauf der Antwortbewertung, Abstand und Vergleich bleiben im Kern (doc-4 R6.2, R6.3). Weitere Inhalte (z. B. Lemmatisierung zur Laufzeit) kommen erst dazu, wenn eine Funktion sie braucht.
- Für die KI-Funktionen (doc-12 I5, I14) kamen dazu: die Zerlegung eines Satzes in Wörter (SG-77) und die Klasse einer Einheit in der Lexikonprüfung (`isStrictUnit`, doc-11 G12.2, SG-78). Anfragen senden die Kurzregel nur bei Einheiten der Klasse „Hinweis“. Sprachspezifische Hinweise der Arbeitsanweisung liegen als Asset je Sprache (`gap-sentences.<sprache>.md`), damit der Kern keine Sprache kennt.

## E6 – Datenbank

**Entscheidung:** Room (SQLite).

**Begründung:** Offizielle Jetpack-Bibliothek, gut mit Kotlin Coroutines/Flow integriert, Schema-Migrationen eingebaut. Für eine rein lokale App mit relationalen Daten (Lexikon, Lernstand pro Lemma, Wiederholungsdaten) die naheliegende Wahl.

**Ergänzung (SG-78):** Die App hat vier Room-Datenbanken (E7): Lexikon, Lerner-DB, private Datenbank und die Inhalts-DB als Zwischenspeicher für KI-Inhalte. Die KI-Lückensätze erzeugt Android WorkManager im Hintergrund, nur mit Netz (doc-12 I4.1).

## E7 – Trennung von Lexikon und Lernerdaten

**Entscheidung:** Vier getrennte Room-Datenbanken: Lexikon-DB, Lerner-DB, private Datenbank und Inhalts-DB (SG-78, doc-12 I12).

- **Lexikon-DB:** schreibgeschützt, wird mit der App ausgeliefert, enthält Einträge beider Sprachen.
- **Lerner-DB:** enthält Lernstand, Wiederholungsdaten, Antwortprotokoll und Sitzungsdaten (E11). Seit Version 5 speichert sie für Vormerkungen nur die eindeutige Eintrags-ID und die Reihenfolge (SG-83).
- **Private Datenbank:** `personal.db` enthält eigene spanische Wörter und Wendungen samt Formen und Beispielen (E20). Die lokale ID `personal:es:<UUIDv4>` bleibt bei Korrekturen und Wiederherstellungen erhalten. Ein anderes Wort oder eine andere Bedeutung erhält eine neue ID.
- **Inhalts-DB:** `content.db` enthält den Satzvorrat der KI-Lückensätze (doc-12 I2.4) und seit Version 2 das Archiv der Geschichten aus „Lesen“ (doc-12 I3.5, SG-80). Sie ist ein Zwischenspeicher: nicht im Backup (E9), bei Schemaänderungen wird sie verworfen und leer neu angelegt, ihre Inhalte entstehen neu. Sie verweist nur über stabile IDs (Eintrags-, Einheiten-, Inhalts- und Anfrage-IDs) auf Lexikon und Lerner-DB und speichert außer dem erzeugten Text keine Lexikon-Inhalte.

Die Lerner-DB verweist ausschließlich über stabile Eintrags-IDs auf beide Quellen. Sie enthält keine Wortinhalte. Seit Version 6 enthält sie das Anfrageprotokoll der KI-Funktionen mit den Gründen abgelehnter Inhalte (doc-12 I11.3, SG-78). Seit Version 7 kommen die Lesedaten der Geschichten, die Meldungen von KI-Inhalten mit ihrem vollständigen Inhalt als Text und der Zeitpunkt der Freischaltung von „Lesen“ dazu (doc-12 I3.6, I11.1, I11.2, SG-80). Seit Version 9 speichert sie pausierte und gesperrte Wörter mit Eintrags-ID, Art, Beginn und Ende einer Pause (doc-4 R5.1, SG-75). Mit SG-81 kommen die Zuordnungen zu Notizen aus AnkiDroid dazu, nur als IDs und Zahlen (E21). Inhalte zum Anzeigen enthält sie nicht. Das `VocabularyRepository` löst private IDs nur in der privaten Datenbank auf und meldet fehlende Verweise gesondert.

**Begründung:** Das Lexikon wird außerhalb der App verbessert und per App-Update ersetzt. Durch die Trennung kann die Lexikon-DB komplett ausgetauscht werden, ohne den Lernfortschritt anzutasten. Die Anforderung an stabile IDs ist in SG-10.2 (AC #8) aufgenommen.

**Folgerungen:**

- Die Lexikon-DB trägt eine Versionsnummer. Bei neuer Version wird sie vollständig ersetzt; eine Migration ist nicht nötig, weil sie keine Nutzerdaten enthält.
- Für die Lerner-DB und die private Datenbank gelten versionierte Room-Schemata und getestete Migrationen ohne destruktiven Rückfall. Die private Datenbank startet mit Version 1 (SG-83).
- Die Inhalts-DB hat kein exportiertes Schema und keine Migrationen. Jede Versionsänderung verwirft sie (`fallbackToDestructiveMigration`). Der Test, der destruktive Migrationen verbietet, nimmt nur diese Datei aus (SG-78).
- Verweist die Lerner-DB auf eine ID, die im neuen Lexikon fehlt oder als veraltet markiert ist, wird der Eintrag beim Training übersprungen, aber nicht gelöscht.
- Umsetzung (SG-21): Room-Datenbank `learner.db` in `core.data.learner`. Ihr Schema wird nach `app/schemas/` exportiert und versioniert. Ein Migrationstest baut jede exportierte Version nach, öffnet sie mit den aktuellen Migrationen und prüft das Ergebnis gegen das aktuelle Schema; ein weiterer Test verbietet `fallbackToDestructiveMigration`. Sie ist im Auto Backup enthalten (E9).
- Umsetzung (SG-20): Room-Datenbank `lexicon.db` in `core.data.lexicon`, Zugriff nur lesend über `LexiconRepository`. Sie enthält nur aktive Einträge (Stand `enriched`); veraltete stehen als ID mit `replacedBy` in einer eigenen Tabelle, Einträge im Stand `raw` fehlen (doc-7 F3, F4). Übersprungen wird über das Repository: Es liefert zu Lerner-IDs nur aktive Einträge.
- Austausch (Entscheidung des Entwicklers, SG-20): Nach jedem App-Update, auch nach `adb install -r` derselben Version, löscht die App die installierte Lexikon-Datei vor dem Öffnen, und Room kopiert das Asset neu. Eine Markierungsdatei `lexicon.db.installation` hält Versionscode und Installationszeit fest. Es gibt keinen Versionsvergleich und keine Migrationen der Lexikon-DB; die Lexikon-Version steht in der Tabelle `lexicon_info`.

## E8 – Auslieferung des Lexikons

**Entscheidung:** Das Aufbereitungsskript erzeugt aus dem JSON-Austauschformat (SG-10.2) eine fertige SQLite-Datei mit dem Room-Schema der Lexikon-DB. Sie liegt in den App-Assets und wird per `createFromAsset` übernommen. Die App selbst liest kein JSON.

**Begründung:** Kein Importcode und keine Wartezeit beim ersten Start in der App. Das JSON bleibt die lesbare, versionierbare Quelle; die SQLite-Datei ist ein reines Build-Ergebnis.

**Folgerung:** Das Skript muss das Room-Schema der Lexikon-DB exakt treffen. Das exportierte Room-Schema (JSON) dient als Vertrag zwischen App und Skript, ein Test prüft die Übereinstimmung.

**Vertrag (SG-20):** Asset `lexicon/lexicon.db`. Das Schema ist nach `app/schemas/de.dtonal.sprachgarten.core.data.lexicon.LexiconDatabase/` exportiert (Tabellen `entry`, `example`, `deprecated_entry`, `lexicon_info`). Die Spalten enthalten die Werte des Austauschformats (`word`, `noun`, `masculine`), Listen als JSON-Arrays von Texten (`[]` wenn leer), Beispielsätze mit ihrer Position ab 0. `PRAGMA user_version` entspricht der Room-Schemaversion. Ändert sich das Schema, muss das Tool aus SG-10.5 im selben PR angepasst werden.

**Umsetzung (SG-10.5):** `tools/lexicon/build_db.py` legt die Tabellen mit den `CREATE`-Anweisungen des exportierten Schemas an und bricht ab, wenn dessen Spalten nicht zu den Spalten passen, die es füllt. Mit Schemaversion 2 kam die Tabelle `lexicon_source` dazu: die Quellenangaben (`sources`, doc-7 F1) je Sprache, die SG-32 in der App anzeigt. Die Lexikon-Version gibt der Entwickler bei jedem Bau an (`--version`); sie muss größer sein als die der vorigen Datei. Ins Repository kommt nur die Datei aus dem selbst geschriebenen Testlexikon (`app/testlexicon-assets/`). Das echte Lexikon bleibt in der privaten Ablage (doc-6 Q5); `local.properties` kann deren Asset-Ordner angeben, dann nimmt der Build diesen. Tests: der Abgleich der erzeugten Datei mit dem Schema (Python), das Öffnen mit Room (Unit-Test) und das Öffnen des APK-Assets im Emulator (Instrumented-Test).

**Ergänzung durch E19:** Ob das JSON im öffentlichen Repository liegt oder nur privat versioniert wird, hängt von den Lizenzen der Quellen ab (siehe E19).

## E9 – Datensicherung

**Entscheidung:** Android Auto Backup sichert den Lernstand und die eigenen Vokabeln. Ein manueller Export/Import kommt erst nach dem MVP. Die Inhalts-DB (`content.db`) ist ein Zwischenspeicher und wird nicht gesichert; das Anfrageprotokoll in der Lerner-DB ist dagegen mit gesichert (SG-78).

**Umsetzung (SG-83):** Cloud-Backup und Geräteübertragung schließen ausschließlich `learner.db`, `learner.db-wal`, `personal.db` und `personal.db-wal` ein. Lexikon, Markierungsdatei, Caches und Schlüssel bleiben ausgeschlossen. Tests prüfen die Dateiliste für jeden Sicherungsweg. Die Sicherung kann selbst eingegebene Texte enthalten. Vor dem ersten Speichern muss das Eingabeformular darauf hinweisen (SG-84).

Auto Backup garantiert keinen gemeinsamen aktuellen Stand beider Datenbanken. Deshalb wird der Inhalt vor der Vormerkung gespeichert. Fehlt nach einer Wiederherstellung ein Eintrag, bleibt seine ID erhalten. Die App überspringt ihn und kann ihn wieder auflösen, sobald er verfügbar ist. Eigene Wörter bleiben auch ohne Lernstand auffindbar.

**Begründung:** Auto Backup läuft ohne eigenen Code über das Google-Konto und deckt den Handywechsel ab. Das Lexikon kommt ohnehin mit der App und muss nicht gesichert werden. Ein eigener Export lohnt erst, wenn Auto Backup nicht reicht.

## E10 – Spaced-Repetition-Algorithmus

**Entscheidung:** FSRS, selbst implementiert im Package `core.srs`, mit den veröffentlichten Standardparametern und ohne Parameter-Optimierung. Eine offizielle Referenzimplementierung (z. B. py-fsrs) dient als Vorlage; deren Testfälle werden als Unit-Tests übernommen.

**Begründung:** Der Algorithmus besteht aus wenigen Formeln und ist gut dokumentiert. Eine eigene Umsetzung vermeidet eine Abhängigkeit von einer Community-Portierung mit unklarer Pflege im Kern der App. Die übernommenen Testfälle sichern die Korrektheit. Eine Optimierung der Parameter lohnt erst mit genug eigenen Wiederholungsdaten.

## E11 – Lernstand pro Eintrag

**Entscheidung:** Pro Lexikon-Eintrag und Lerner werden in der Lerner-DB geführt:

- **ein** FSRS-Wiederholungsstand (bestimmt, *wann* der Eintrag wieder dran ist)
- die **Stufe auf der Übungsleiter** (1–4, bestimmt, *welche* Übung kommt)
- der Status (*unbekannt → im Training → sitzt*, sowie *ignoriert*)

Rezeptives und produktives Wissen werden im MVP nicht getrennt geführt; die Stufe bildet es grob ab (Stufen 1–2 verstehen, 3–4 benutzen).

Zusätzlich speichert die Lerner-DB (ergänzt mit SG-21):

- ein **Antwortprotokoll** mit jeder einzelnen Antwort, auch Wiederholungen in derselben Sitzung: Zeitpunkt, Eintrags-ID, Sitzungs-ID, Stufe der Übung (bei Stufe 4 die Nummer des Satzes), rohe Eingabe, Ergebnisklasse samt Kategorien bei „fast richtig“, Antwortzeit, FSRS-Bewertung, Stufe vorher und nachher, Stabilität nachher, `rulesVersion` und Anlass der Übung (doc-4 R12, doc-8 S8). Es wird nur ergänzt, nie geändert. Lernstand und Protokolleintrag einer Antwort werden in einer Transaktion geschrieben.
- **Sitzungsdaten** pro Sitzung (Start, Ende, Budget, aktive Zeit, Grund des Endes, eingeplante und nicht eingeplante fällige Einträge, Zahl neuer Wörter, Reglerwert vorher und nachher, `sessionRulesVersion`, doc-8 S8)
- den Regler **neue Wörter pro 10 Minuten** mit Zeitpunkt und Stand (letzte berücksichtigte Antwort) der letzten Anpassung (doc-8 S4.2)

Der Status „unbekannt“ wird nicht gespeichert: Ein Eintrag ohne Lernstand ist unbekannt.

**Ergänzung (SG-48, 18.12.2026):** Grammatik-Einheiten sind eigene Lerngegenstände mit einem Lernstand derselben Art (Stufe, ein FSRS-Stand, Status) in einer eigenen Tabelle der Lerner-DB. Jede Antwort ändert genau einen Lernstand. Einzelheiten in doc-11 G8 und G14.

**Begründung für das Antwortprotokoll:** Die FSRS-Parameter sollen optimiert werden, sobald genug eigene Daten vorliegen (E10), und die Regeln aus doc-4 und doc-8 sollen nach den ersten Wochen anhand echter Antworten nachjustiert werden. Beides braucht jede einzelne Antwort; was nicht von Anfang an protokolliert wird, lässt sich später nicht nachholen.

**Begründung:** Ein Stand pro Eintrag hält Modell und Sitzungsplanung einfach. Eine Trennung nach rezeptiv/produktiv wird erst mit Stufe 5 und Gesprächen relevant und lässt sich dann ergänzen.

## E12 – Automatische Bewertung

**Entscheidung:** Die App leitet die FSRS-Bewertung automatisch aus der Antwort ab. Es gibt keine Selbsteinschätzung durch den Lernenden.

**Begründung:** Passt zum Grundprinzip „keine manuelle Pflege“ (doc-1) und hält die Sitzungen schnell.

**Nicht Teil dieser Entscheidung:** Die genauen Regeln für Auf- und Abstieg auf der Leiter, die Abbildung auf die FSRS-Bewertungen, die Wirkung von „kenne ich schon“ und die Kriterien für „sitzt“. Sie wurden in **SG-11** konzipiert und stehen in **doc-4 „Regeln für Übungsleiter und Wiederholung“**; ihre Schwellwerte sind Konfiguration, weil sie nach den ersten Wochen Nutzung nachjustiert werden sollen.

## E13 – Sprachausgabe (TTS)

**Entscheidung:**

- **MVP:** eingebaute Android-Sprachausgabe (System-TTS, offline).
- **Nach dem MVP (Zielbild):** Cloud-Sprachausgabe zur Laufzeit. Wie der Cloud-Dienst angebunden wird und wo sein Key liegt, wird mit dem Umstieg entschieden; E16 regelt nur die KI-Funktionen, ihr Weg (Key je Gerät hinter einer eigenen Schnittstelle) ist dafür eine naheliegende Vorlage.
- Beides steckt hinter einer gemeinsamen Schnittstelle in `core.audio`, sodass der Umstieg den Rest der App nicht berührt.

**Begründung:** System-TTS kostet nichts, braucht keine Aufbereitung und funktioniert offline – ideal für das MVP. Für später ist Cloud-TTS zur Laufzeit vorgegeben statt vorab erzeugter Audiodateien, weil sie auch Texte abdeckt, die die App erst zur Laufzeit erzeugt (Mini-Geschichten, Gespräche), die APK klein hält und keine Neuerzeugung bei Lexikon-Änderungen braucht.

**Folgerungen:**

- Vor dem Bau werden die System-Stimmen für Spanisch und Schwedisch auf beiden Zielgeräten installiert und angehört.
- Wie sich die Sprachausgabe nach dem Umstieg ohne Netz verhält, ist noch offen (siehe E18).
- Bereits abgespielte Cloud-Audios können lokal zwischengespeichert werden, um Kosten und Wartezeit zu sparen (Detail für später).

## E14 – Sprachvarianten

**Entscheidung:** Spanisch wird in der europäischen Variante gelernt (Spanien, `es-ES`), Schwedisch als Standardschwedisch (`sv-SE`). Die Variante ist eine Eigenschaft des Sprachmoduls.

**Begründung:** Person A will das Spanisch vor allem in Spanien nutzen. Für Schwedisch gibt es keine sinnvolle Alternative zum Standard.

**Folgerungen:**

- Sprachausgabe nutzt die Stimmen `es-ES` und `sv-SE`.
- Lexikon (SG-10): Wortschatz in spanischer Ausprägung (z. B. *coche*, *ordenador*); Häufigkeitslisten und Beispielsätze möglichst aus Quellen aus Spanien; lateinamerikanische Alternativen dürfen als Zusatzinfo vorkommen, sind aber nicht Lernziel.
- Grammatik: *vosotros* gehört zum Lernstoff.

## E15 – KI für die Lexikon-Aufbereitung (MVP)

**Entscheidung (geändert am 03.12.2026, SG-10.4):** Die einmalige KI-Anreicherung des Lexikons (Übersetzungen, Genus, Hinweise, Beispielsätze mit Markierung des Zielworts) läuft über die **Claude-API mit der Message-Batches-API**. Ein Python-Skript unter `tools/lexicon/` schickt die Pakete mit der Arbeitsanweisung als Prompt ab, holt die Ergebnisse und gibt sie an dieselbe Prüfung und Übernahme weiter, die auch für das Probepaket galt (`enrich.py check` und `merge`). Eine zweite Prüfrunde über die API sieht jedes Paket auf falsche Übersetzungen, falsches Genus und unnatürliche Sätze durch. Welches Modell welchen Schritt übernimmt, regelt der Abschnitt „Modellwahl“ unten (SG-73).

**Begründung:** Das Probepaket in Claude Code (je 50 Einträge Spanisch und Schwedisch) hat gezeigt, dass Werkzeug und Arbeitsanweisung tragen. Der volle Umfang von rund 43 Paketen je Sprache würde aber viele Sitzungen und das Claude-Abo des Entwicklers belasten. Die Batch-API kostet die Hälfte der normalen API-Preise; die Schätzung für das spanische Lexikon einschließlich zweiter Prüfrunde liegt bei etwa 10–20 $. Das ist die in der ursprünglichen Fassung vorgesehene Rückfallebene. Seit dem 04.12.2026 wird im MVP nur das Startpaket von ca. 300 Einträgen angereichert (doc-6 Q4); die Kosten sinken entsprechend. Weil weder der Entwickler noch Person A die Ergebnisse sprachlich prüfen können, prüft das stärkste Modell jedes Ergebnis (Modellwahl unten).

**Modellwahl (entschieden am 27.12.2026 in SG-73):**

| Werkzeug | Schritt | Modell | effort |
|---|---|---|---|
| Anreicherung (`enrich_batch.py`) | Herstellung, Nachanreicherung | Claude Sonnet 5.6 | `medium` |
| Anreicherung | Prüfrunde | Claude Opus 5.6 | `medium` |
| Karten und Sätze je Einheit (`units_batch.py`) | Herstellung und Prüfrunde | Claude Opus 5.6 | `medium` |

Begründung aus dem Vergleich an derselben Stichprobe (2 Pakete mit 100 Einträgen, 3 Einheiten, zusammen 2,78 USD; Einzelheiten in SG-73):

- Die Masse künftiger Läufe ist Wortschatz; die Einheiten kommen erst mit Schwedisch oder einer Stufe über A2 wieder.
- Sonnet 5.6 mit Opus-Prüfrunde kostet bei der Anreicherung 0,22 USD je Paket mit 50 Einträgen, Opus 5.6 allein 0,41 USD (Opus 5.5 mit effort `high` in SG-10.7: 0,40 USD). Für den restlichen Grundwortschatz sind das etwa 8 statt 16 USD. Die Bedeutungen stimmen weitgehend überein; die Prüfrunde durch Opus fand bei Sonnet echte Fehler (Übersetzung, unnatürlicher Satz, fehlende Kennzeichnung) und behebt sie. Opus erkennt Fehler der Quelle besser (Fehllemmatisierung), deshalb bleibt es in der Prüfrunde.
- Bei den Einheiten bleibt Opus 5.6: Sie laufen selten, ihre Karten liest Person A direkt, und der Aufpreis gegenüber Sonnet ist gering (0,23 statt 0,14 USD je Einheit, Opus 5.5 `high` in SG-60: 0,29 USD).
- Claude Haiku 5.5 scheidet aus: Bei der Anreicherung reichten selbst 64.000 Ausgabe-Tokens nicht über das Nachdenken hinaus, bei den Einheiten machte es sachliche Fehler, die erst die Prüfrunde behob.
- Andere Anbieter sind im Batch-Betrieb nicht deutlich günstiger und bräuchten ein zweites SDK und einen weiteren Key.

Die Werkzeuge halten die Wahl in `SETTINGS` (`tools/lexicon/lexicon_tools/batch.py`) und protokollieren Tokens und Kosten je Paket bzw. Einheit; für einen Vergleich weicht `submit --model --effort` für einen Batch ab. Erscheint ein neues Modell, wird an einer kleinen Stichprobe neu verglichen.

**Folgerungen:**

- Der API-Key ist ein Secret nach den Regeln aus SG-3. Claude Code bekommt keinen Zugriff darauf: Eine dauerhafte Umgebungsvariable oder ein Anmeldeprofil wäre für Claude Code lesbar, weil es mit den Rechten des Entwicklers arbeitet. Deshalb führt nur der Entwickler die Befehle mit API-Zugriff (`submit`, `collect`) in einem eigenen Terminal aus und setzt den Key nur für diese Terminal-Sitzung. Alles andere (Pakete vorbereiten, Ergebnisse prüfen und übernehmen) erledigt Claude Code ohne Key. Einzelheiten im Skill `lexikon` (`.claude/skills/lexikon/SKILL.md`), Grundregeln in der CLAUDE.md, Abschnitt „Secrets“. Die CI kommt ohne KI-Key aus; die Keys der App nach dem MVP regelt E16 (eigener Workspace, ein Key je Gerät).
- An die API gehen nur Einträge der Wortlisten (Lemma, Wortart, Rang) und die Arbeitsanweisung, keine personenbezogenen Daten.
- Ein Ausgabenlimit in der Anthropic-Console begrenzt die Kosten.
- Damit das Lexikon wiederholbar entsteht (SG-10, AC #3), liegen Arbeitsanweisung, Paketaufteilung, Prüfregeln und das Skript im Repository. Die Ergebnisse werden als JSON im Austauschformat versioniert (Ablageort nach E19, private Ablage).
- Die Qualitätsprüfung bleibt wie in SG-10.4 beschrieben: automatische Plausibilitätsprüfungen plus eine Stichprobe, die gegen ein Wörterbuch geprüft wird.
- Im MVP wird nur das Startpaket des spanischen Lexikons angereichert, ca. 300 Einträge (doc-2 Abschnitt 7, doc-6 Q4). Weitere Pakete laufen über denselben Weg, sobald sie anstehen.

**Ursprüngliche Fassung (01.12.2026):** Die Anreicherung sollte Claude direkt über Claude Code erledigen, ohne API-Zugang und ohne Skript, das eine KI-API aufruft; im MVP sollte es nirgends einen KI-API-Key geben. Rückfallebene war der Wechsel auf die API, falls der Umfang über Claude Code nicht sinnvoll machbar ist.

## E16 – KI-Funktionen und Backend nach dem MVP

*Entschieden am 21.12.2026 in SG-40 (Entscheidungen des Entwicklers). Ursprüngliche Fassung vom 01.12.2026 am Ende des Abschnitts.*

**Entscheidung:** Die App ruft die Claude-API direkt auf, mit einem **eigenen API-Key je Gerät, den der Entwickler auf dem Gerät eingibt** (Weg 1b). Der Key steckt nie in der APK, im Projektordner oder in der CI. Modell ist **Claude Sonnet 5.5 mit effort `low`**. Ein eigener Workspace „Sprachgarten App“ in der Claude-Console begrenzt die Kosten auf **10 USD im Monat**. Ein Weiterleitungsdienst oder ein Backend wird nicht betrieben.

**Abwägung der Wege:**

| Weg | Bewertung |
|---|---|
| 1a Key im Build (`BuildConfig`) | verworfen: Der Key stünde in jeder APK und nach jedem Build unter `app/build/` im Projektordner, wo Claude Code ihn lesen kann (CLAUDE.md, Secrets). Bei Geräteverlust müssten beide Geräte eine neue APK bekommen. |
| **1b Key auf dem Gerät eingeben** | **gewählt:** Key liegt nur im verschlüsselten Speicher des Geräts. Kein Konflikt mit den Secret-Regeln, kein Betrieb, ein Key je Gerät lässt sich einzeln widerrufen. Restrisiko: Auslesen mit Root- oder Debug-Zugriff auf das Gerät, begrenzt durch die Limits des Workspace. |
| 2 Weiterleitungsdienst (z. B. Cloudflare Worker, Gratis-Kontingent 100.000 Anfragen am Tag) | zurückgestellt: hält den Key ganz vom Gerät fern und erlaubt Limits pro Tag und Gerät, braucht aber ein weiteres Konto, Deploy und Pflege. Bei zwei eigenen Geräten bringt das gegenüber 1b mit Workspace-Limits wenig. |
| 3 Eigenes Backend | zurückgestellt: lohnt erst, wenn es mehr als Weiterleitung leisten soll, z. B. die Textquellen-Pipeline aus doc-1 (dafür wäre auch ein geplanter Job, z. B. GitHub Actions, denkbar). |

Ein Umstieg auf Weg 2 oder 3 bleibt möglich, ohne den Rest der App anzufassen: Nur die Implementierung hinter `core.ai` ändert sich. Anlass wären mehr Nutzer, Funktionen, die der Dienst selbst ausführen muss, oder ein Key, der sich auf dem Gerät nicht mehr ausreichend schützen lässt.

**Anbieter und Modell:** Claude (Anthropic), weil das Konto schon besteht (E15), das Spanisch gut ist und die Modelle Bilder verarbeiten (nötig für SG-53). Eine Probe am 21.12.2026 mit einer Mini-Geschichte aus einer A1-Wortliste (676 Tokens Eingabe, synchrone API) ergab:

| Modell, effort | Ausgabe-Tokens | Kosten | Dauer | Qualität |
|---|---|---|---|---|
| Sonnet 5.5, `low` | 738 | 0,0087 USD | 5,7 s | zusammenhängend und natürlich, kleine Schwächen |
| Sonnet 5.5, `medium` | 961 | 0,0110 USD | 6,4 s | am besten, nutzte aber eine nicht freigeschaltete Einheit (Objektpronomen) |
| Haiku 5.5, `medium` | 3.644 | 0,0019 USD | 15,0 s | hölzern, Format nicht eingehalten, Glossar unbrauchbar |

Eine Geschichte kostet damit knapp 1 Cent; bei täglichem Üben mit ein bis zwei Anfragen je Sitzung etwa 0,30 bis 0,60 USD im Monat. Ein Foto (SG-53) kommt verkleinert auf 1568 Pixel an der langen Seite mit etwa 2.350 Bild-Tokens Eingabe dazu, deutlich unter 1 Cent (doc-13 P12). Modell und effort sind Einstellungen der Implementierung hinter `core.ai` und lassen sich ohne Konzeptänderung anpassen. Auch Sonnet hält die Grammatik-Grenzen nicht immer ein; das fängt die automatische Prüfung in der App ab (doc-12 I7, SG-41).

**Kostenbremse:**

1. Eigener Workspace „Sprachgarten App“ in der Claude-Console mit Monatslimit 10 USD und einem Ratenlimit (Anfragen pro Minute) für Sonnet 5.5. Der Workspace der Lexikon-Anreicherung (E15) bleibt getrennt.
2. Je Gerät und Lerntag gelten zwei unabhängige Grenzen (SG-99). Eigene Wortvorschläge einschließlich Schnellmodus haben 100 Anfragen. Geschichten, Übungen, Foto-Lektionen, Lesetexte (doc-15) und Verbindungstests teilen sich 20 Anfragen, davon höchstens 3 für Lückensätze im Hintergrund. Auch fehlgeschlagene gesendete Anfragen zählen im jeweiligen Bereich. Beide Zähler bleiben bei Neustart erhalten. Bei erschöpftem Kontingent bleiben der andere Bereich, manuelle Eingabe und Lexikon verfügbar.
3. E-Mail-Benachrichtigung der Console bei einem Teil des Monatslimits, falls verfügbar.

**Schlüsselverwaltung:**

- Der Entwickler legt den Workspace und je Gerät einen Key an (persönlicher Key, auf den Workspace beschränkt, Name nach Gerät, z. B. „Gerät Person A“). Er gibt den Key auf dem Gerät in einem Einstellungsdialog der App ein, per Hand oder durch Einfügen aus der Zwischenablage; der Key wird dabei nirgends abgelegt außer auf dem Zielgerät.
- Die App speichert den Key verschlüsselt mit einem Schlüssel aus dem Android Keystore und zeigt ihn nie wieder an, nur seinen Zustand (gesetzt, fehlt, abgelehnt). Ohne Key oder bei einem abgelehnten Key (HTTP 401) läuft die App ohne KI-Inhalte weiter.
- Ablauf: Keys ohne Ablaufdatum, weil ein Wechsel jedes Mal den Weg zum Gerät braucht; geschützt durch die Limits. Bei Verdacht auf ein Leck oder bei Geräteverlust deaktiviert der Entwickler den Key dieses Geräts in der Console. Das andere Gerät läuft weiter; das verlorene Gerät bekommt nach Ersatz einen neuen Key.
- Der Key wird nicht gesichert (kein Android-Backup, `allowBackup` bzw. Backup-Regeln schließen ihn aus). Nach Neuinstallation oder Gerätewechsel gibt der Entwickler einen neuen Key ein.
- Claude Code bekommt keinen Zugriff: Der Key liegt nie in einer Datei im Projektordner, in einer Umgebungsvariable oder in einem Build. Claude Code liest keine Keys vom Gerät aus (z. B. per `adb`) und gibt keine ein. Im Emulator wird kein echter Key verwendet.

**Welche Daten an den Dienst gehen** (passend zu E19 und doc-2): Nur, was für die Erzeugung nötig ist: spanische Lemmata und Formen aus dem Lexikon, Lernstufen oder grobe Angaben zum Lernstand, Kennungen der freigeschalteten Grammatik-Einheiten und die Arbeitsanweisung. Maßgeblich für die KI-Inhalte ist die genaue Liste in doc-12 I5 (dort zusätzlich deutsche Bedeutungen, Namen und Kurzregeln der Einheiten, vorhandene Sätze und Titel früherer Geschichten, aus Lexikon, Katalog, schon erzeugten Inhalten und aus bekannten eigenen Vokabeln nach E20, bei Geschichten nur im bekannten Wortschatz). Bei der Foto-Funktion (SG-53, doc-13) zusätzlich das Foto, das Person A selbst auswählt und mit „Senden“ bestätigt, verkleinert und ohne Metadaten (EXIF und XMP mit Ort, Zeit und Gerät werden vor dem Senden entfernt, doc-13 P9.1). Das Foto wird nach der Verarbeitung auf dem Gerät gelöscht. Beim Modus „Text lesen“ (SG-97, doc-15 T6) ebenso ein Foto oder Screenshot, das vollständig hingeht, auch mit Angaben Dritter, oder ein geteilter bzw. eingefügter Text, in dem die App vorher E-Mail-Adressen und Telefonnummern ersetzt; Namen ersetzt die KI im Ergebnis durch Platzhalter. Aus der App nicht gesendet werden Namen, Geräte- oder Nutzerkennungen, das Antwortprotokoll im Ganzen oder sonstige Inhalte der Lerner-DB. Für die gesendeten Daten gelten die kommerziellen Aufbewahrungsregeln von Anthropic für die API.

**App, Emulator und CI ohne echten Key:**

- `core.ai` definiert die Schnittstelle (z. B. Inhalte erzeugen aus einer Anfrage mit Wortschatz und Einheiten, Ergebnis oder Fehler). Die echte Implementierung mit dem HTTP-Aufruf liegt dahinter; der Rest der App kennt weder Anbieter noch Key.
- Ein Fake hinter derselben Schnittstelle liefert feste, gültige Beispielinhalte und auf Wunsch Fehlerfälle (kein Netz, Zeitüberschreitung, 401, ungültiges JSON). Unit-Tests, Emulator-Prüfungen und CI nutzen nur den Fake. Welche Implementierung läuft, entscheidet die Hilt-Bindung in `di` (z. B. Fake im Debug-Build, solange kein Key gesetzt ist).
- Der HTTP-Teil wird mit einem nachgebauten Server getestet (z. B. MockWebServer), nie gegen die echte API. Die CI bekommt kein KI-Secret.

**Umsetzung (SG-74, 22.12.2026):** `core.ai` enthält die Schnittstelle `AiClient` (Anfrage mit Art, Arbeitsanweisung, Eingabe und optionalem JSON-Schema; Ergebnis Text mit Tokens und Dauer oder eine Fehlerart nach doc-12 I9), den `AiService` mit Key-Prüfung, getrennten Tageslimits (`AiLimits`, je Lerntag nach doc-8) und Markierung bei 401, den `ClaudeAiClient` und den `FakeAiClient`. Der echte Client nutzt das offizielle Anthropic-Java-SDK ohne automatische Neuversuche, mit 30 s Zeitlimit; strukturierte Ausgabe über `output_config.format`, wenn die Anfrage ein Schema hat. Das SDK vergrößert die APK deutlich (Release etwa 73 statt 34 MB, R8 ist aus); der Entwickler hat das gegen eigenen HTTP-Code abgewogen und das SDK gewählt. Der Key liegt AES-GCM-verschlüsselt mit einem Schlüssel aus dem Android Keystore in einer eigenen Preferences-Datei, die die Backup-Regeln nicht aufnehmen (Test). Der Debug-Build bindet immer den Fake, der Release-Build den echten Client. In den Einstellungen „KI-Funktionen“ sieht man den Zustand des Keys und die Anfragen des Tages, gibt einen Key ein oder entfernt ihn und testet die Verbindung mit einer kurzen Anfrage.

**Umsetzung der Bild-Anfrage (SG-92, 23.12.2026):** Eine Anfrage kann ein Bild mitschicken (`AiImage` mit Bytes und Medientyp in `AiRequest`); der echte Client sendet es als Base64-Bild-Block vor dem Text der Nutzernachricht. Die neue Anfrageart Foto-Lektion hat eine eigene Zeitgrenze von 45 s (`photoRequestTimeout` in `ClaudeSettings`, doc-13 P12), die anderen Arten behalten 30 s; Key, Tageslimit und Fehlerarten laufen unverändert über den `AiService`. Der Fake antwortet auf eine Foto-Lektion mit einer festen Beispiel-Lektion im Format von doc-13 P2.3. Das Foto bereitet `PhotoPreparer` in `core.data.photo` vor dem Senden auf: `ImageDecoder` dreht es nach der EXIF-Ausrichtung und verkleinert es schon beim Dekodieren auf höchstens 1568 Pixel an der langen Seite (sRGB), danach wird es neu als JPEG mit Qualität 85 kodiert (`PhotoImageSettings`). Weil der Encoder zwar kein EXIF, aber ein ICC-Profil schreiben kann, entfernt zum Schluss ein eigener Filter (`JpegMetadata`) alle Anwendungssegmente außer JFIF sowie Kommentare; Unit-Tests prüfen das an einem Foto mit EXIF, XMP und Ausrichtung. Arbeitsanweisung und Schema der Foto-Lektion folgen mit SG-95.

**Folgen:**

- Mit der ersten KI-Funktion bekommt die App die Internet-Berechtigung. Training und Fortschritt funktionieren weiter ohne Netz (CLAUDE.md, doc-2 Abschnitt 8).
- Die Keys der App sind das vierte Secret. CLAUDE.md (Architekturregeln: Internet-Berechtigung, KI-Key; Abschnitt Secrets) wird mit der Umsetzung angepasst, nicht vorher, weil bis dahin die MVP-Regeln gelten (Folge-Task SG-74).
- E19 Bedingung 3 gilt weiter (keine öffentlichen Builds), die APK enthält aber keinen Key.

**Ursprüngliche Fassung (01.12.2026):** Ob es nach dem MVP ein eigenes Backend gibt und welcher KI-Anbieter genutzt wird, sollte erst entschieden werden, wenn die erste KI-Funktion ansteht. Festgelegt war nur die Kapselung hinter `core.ai` und `core.audio`. Als Wege genannt waren: (1) API-Key direkt in der App, abgesichert über ein Ausgabenlimit; (2) ein schlanker Weiterleitungsdienst; (3) ein eigenes Backend, z. B. für die Textquellen-Pipeline. Folgerung damals: SG-3 betraf im MVP nur die Grundhygiene und den Key der Lexikon-Aufbereitung (E15). Hinweis aus E19: Weg 1 nur, wenn der Key nie im öffentlichen Repository oder einem öffentlichen Build-Artefakt steckt.

## E17 – Aufbereitungs-Tools und Repository-Struktur

**Entscheidung:** Die Werkzeuge rund um das Lexikon (Prüfskripte, Umwandlung JSON → SQLite, später ggf. Lemmatisierung) werden in **Python** geschrieben. Sie liegen im **selben Repository** wie die App, im Ordner `tools/` neben dem Android-Projekt.

```
Sprachgarten/        Repository-Wurzel
  app/               Android-App (Gradle-Modul :app)
  tools/             Python-Werkzeuge für die Lexikon-Aufbereitung
  backlog/           Backlog.md (Tasks, Dokumente)
```

**Begründung:** Die im Konzept vorgesehenen Sprachbibliotheken (spaCy, Stanza) sowie Werkzeuge für Datenaufbereitung sind in Python zu Hause. Ein gemeinsames Repository hält App, Room-Schema (Vertrag aus E8) und Tools in einem Stand, sodass Schemaänderungen und Tool-Anpassungen zusammen versioniert und gemeinsam getestet werden können.

**Folgerungen:**

- Die Python-Abhängigkeiten werden in einer Projektdatei unter `tools/` festgehalten, damit die Umgebung reproduzierbar ist.
- Wo die Lexikon-Daten (JSON, Prompts, Prüfregeln) genau abgelegt werden, legt SG-10 fest, unter den Bedingungen aus E19.

## E18 – Offline-Anforderungen

**Entscheidung:**

- **MVP:** Die App funktioniert vollständig offline – Training, Fortschritt und Sprachausgabe. Sie benötigt keine Internet-Berechtigung für ihre Funktionen.
- **Nach dem MVP:** Training und Fortschritt bleiben immer offline nutzbar. KI-Funktionen (Gespräche, Bewertung freier Antworten, Generierung) dürfen eine Internetverbindung voraussetzen und sind ohne Netz nicht verfügbar.

**Begründung:** Das tägliche Vokabeltraining soll überall funktionieren, auch unterwegs ohne Empfang. KI-Funktionen sind ohne Netz technisch nicht sinnvoll machbar und ein Zusatz, kein Kern.

**Bewusst offen:** Wie sich die Sprachausgabe nach dem Umstieg auf Cloud-TTS ohne Netz verhält (z. B. Rückfall auf System-TTS, nur zwischengespeicherte Audios oder keine Ausgabe). Wird zusammen mit dem Umstieg (E13/E16) entschieden.

## E19 – Öffentliches GitHub-Repository

*Entschieden am 02.12.2026 im Rahmen von SG-4.*

**Entscheidung:** Das Repository liegt **öffentlich** auf GitHub (Konto des Entwicklers, GitHub-Free-Plan).

**Begründung:**

- Im Free-Plan sind Branch-Schutz, Rulesets und Auto-Merge nur für öffentliche Repos verfügbar. Für ein privates Repo lieferte die API HTTP 403 („Upgrade to GitHub Pro or make this repository public“), und `allow_auto_merge` wurde ignoriert. Der geplante PR-Workflow (SG-14 bis SG-16) braucht diese Funktionen.
- Die Alternative GitHub Pro (ca. 4 USD/Monat) bringt für ein Eigengebrauchsprojekt keinen weiteren Nutzen.
- Öffentliche Repos haben unbegrenzte Actions-Minuten, was CI (SG-9) und Claude-Reviews (SG-14) entgegenkommt.
- Das Projekt wurde vorher bereinigt (SG-4.1): keine Klarnamen, Commits mit GitHub-noreply-Adresse, keine Secrets (SG-3). Das Handle des Entwicklers im Package-Namen und als Git-Autor ist freigegeben.

**Bedingungen und Folgerungen:**

1. **Keine privaten Informationen, keine Secrets.** Die Datenschutz- und Secret-Regeln aus CLAUDE.md gelten für jeden Commit, auch für Backlog-Notizen und Dokumente. Alles im Repo ist für jeden lesbar, auch rückwirkend über die Git-Historie.
2. **Lexikon-Daten nur bei passender Lizenz im Repo.** Daten aus Quellen, deren Lizenz die Weitergabe erlaubt (z. B. CC BY-SA, CC BY), dürfen als JSON ins Repo, mit Quellen- und Lizenzangabe. Daten aus Quellen ohne Weitergaberecht kommen nicht ins Repo. Dann gilt:
   - Ins Repo kommen nur die Werkzeuge unter `tools/`, die die Quelldaten laden und aufbereiten.
   - Rohdaten, JSON und SQLite stehen in `.gitignore` und werden privat gesichert und versioniert (z. B. privates Zweit-Repo oder Cloud-Speicher, Entscheidung in SG-10).
   - CI und Unit-Tests laufen gegen ein kleines, selbst geschriebenes Testlexikon im Repo.
   - Die Entscheidung je Quelle fällt in SG-10.1. Ergebnis (doc-6): Kelly-Liste (Schwedisch) und ELELex (Spanisch) würden die Weitergabe erlauben; der Entwickler hat trotzdem die private Ablage gewählt.
3. **Keine öffentlichen Builds.** Die APK wird nicht als GitHub-Release oder Actions-Artefakt veröffentlicht, weil sie das Lexikon enthält. Keys für KI-Dienste stecken nicht in der APK, sie werden auf dem Gerät eingegeben (E16). Verteilung weiter nur per Hand auf die beiden Geräte.
4. **GitHub Actions absichern.** Workflows aus Fork-PRs externer Personen laufen nur nach Freigabe (Repo-Einstellung `approval_policy = all_external_contributors`, gesetzt am 02.12.2026). Die Claude-Code-Action (SG-14) reagiert nur auf PRs und Kommentare des Repo-Besitzers, damit Fremde keine Läufe auf Kosten des Entwicklers auslösen oder Claude über Kommentare Anweisungen unterschieben können.
5. **Rückweg möglich, aber nicht vollständig.** Das Repo kann jederzeit wieder privat gestellt werden; bis dahin erstellte Klone und Forks bleiben jedoch bestehen.
6. **Apache License 2.0 für den eigenen Inhalt** (entschieden am 03.12.2026, SG-30). Ursprünglich gab es bewusst keine Lizenzdatei (Code nur ansehen, nicht weiterverwenden). Jetzt gilt:
   - Das ganze Repository steht unter Apache-2.0: Code, Dokumente, Backlog und selbst erstellte Testdaten. `LICENSE` enthält den unveränderten Standardtext, damit GitHub die Lizenz erkennt.
   - Rechteinhaber ist das Handle `dtonal`, kein Klarname (Bedingung 1). Es steht in `NOTICE`.
   - Fremde Inhalte fallen nicht darunter. `THIRD_PARTY_NOTICES.md` nennt sie: die Lexikon-Daten mit ihren eigenen Lizenzen (Kelly-Liste, ELELex, doc-6), die selbst nicht im Repo liegen, sowie Gradle Wrapper und Standard-Icons.
   - Begründung: Eine Standardlizenz macht klar, was mit dem öffentlichen Code erlaubt ist, statt es offen zu lassen. Apache-2.0 verlangt im Lizenztext keinen Namen, enthält eine Patentklausel und ist im Android-Umfeld üblich (AndroidX, Gradle); mit den Abhängigkeiten gibt es keine Konflikte. Eine Copyleft-Lizenz (GPL) brächte für ein Eigengebrauchsprojekt keinen Vorteil, „alle Rechte vorbehalten“ keinen Schutz, den das Projekt braucht.
   - Die Lizenzen der Lexikon-Daten bleiben getrennt. Gelangen abgeleitete Daten später doch ins Repo, stehen sie unter der Lizenz ihrer Quelle (z. B. CC BY-NC-SA 4.0 für das spanische Lexikon), nicht unter Apache-2.0.
7. **PRs und Merges eingeschränkt** (gesetzt am 02.12.2026 nach SG-12). Fremde Konten dürfen Issues und Kommentare schreiben, aber keine PRs mehr anlegen:
   - PRs dürfen nur Collaborators anlegen (`pull_request_creation_policy = collaborators_only`). Einziger Collaborator ist der Entwickler; Claude Code pusht mit dessen Konto. Fremder Code und fremde PR-Texte gelangen so gar nicht erst in Review-Läufe (zweite Schutzschicht zu Bedingung 4).
   - Nur Squash-Merge ist erlaubt, Commit-Titel ist der PR-Titel (`allow_merge_commit = false`, `allow_rebase_merge = false`, `squash_merge_commit_title = PR_TITLE`). Das setzt die Merge-Regel aus CLAUDE.md technisch durch.
   - Branches werden nach dem Merge automatisch gelöscht (`delete_branch_on_merge = true`).
   - Offen: Ob PRs von GitHub-Apps (z. B. Claude-App, Dependabot) unter `collaborators_only` angelegt werden dürfen, ist ungeprüft. Wird in SG-14 getestet, falls die Action selbst PRs anlegen soll.

---

## Bewusst vertagt

- ~~Backend und KI-Anbieter nach dem MVP (E16)~~ → entschieden in E16 (SG-40)
- Offline-Verhalten der Sprachausgabe nach dem Umstieg auf Cloud-TTS (E18)
- ~~Regeln für Übungsleiter und Wiederholung (SG-11)~~ → entschieden in doc-4
- ~~Lizenz für den eigenen Code (E19)~~ → entschieden in E19, Bedingung 6 (Apache-2.0)

## E20 – Eigene spanische Vokabeln nach dem MVP (SG-76)

Wer im Arbeitsbuch ein Wort entdeckt, kann es gezielt lernen. Ohne Vormerkungen bleibt die automatische Auswahl nach doc-2 Punkt 8 unverändert. Die folgenden Regeln sind Zielbild für SG-83 bis SG-86. SG-81 behandelt den Import getrennt.

### Suchen und auswählen (SG-84)

Die Suche läuft offline über aktive Lexikoneinträge und eigene Wörter. Sie vergleicht die Eingabe mit Grundformen (auch mit hinterlegtem Artikel), Alternativen, gespeicherten gebeugten Formen, Wendungen und deutschen Bedeutungen. Sie errät keine fehlenden Formen. Für den Vergleich Unicode-NFC verwenden, Rand- und Mehrfachleerzeichen bereinigen und Großschreibung ignorieren. Ganze Treffer vor Wortanfängen zeigen, innerhalb jeder Gruppe zuerst die genaue Schreibweise, danach Treffer ohne Akut. ñ bleibt von n verschieden. So findet „si“ auch „sí“, ohne beide gleichzusetzen. Die Bewertung nach doc-4 R6 bleibt unberührt.

Pro ID erscheint ein Ergebnis mit Grundform, passender Form, Wortart, Bedeutung, Quelle und Lernstatus. Bei mehreren Lesarten wählt der Nutzer selbst. „Zum Training vormerken“ setzt einen neuen Treffer einmal auf die Warteliste (doc-8 S4). Bei laufendem oder abgeschlossenem Lernen zeigt die App den Stand und lässt Fälligkeit und Fortschritt bestehen. Ignorierte, pausierte oder gesperrte Wörter werden nicht still reaktiviert.

### Von Hand ergänzen (SG-84)

Fehlt die gewünschte Bedeutung, darf der Nutzer auch neben vorhandenen Treffern einen Eintrag anlegen. Er bestätigt die spanische Grundform oder feste Wendung, Wortart bzw. Wendung und eine deutsche Hauptbedeutung. Bei Nomen gehören Genus und passender spanischer Artikel sowie der deutsche Artikel zur Eingabe, soweit anwendbar. Bei gleicher deutscher Aufgabe ist ein unterscheidender Hinweis Pflicht. Weitere Bedeutungen, Schreibvarianten, benannte Formen und Beispielsätze sind optional. Kein künstlicher Häufigkeitsrang.

Vor dem Speichern Leerwerte, unzulässige Kombinationen von Wortart und Feldern sowie doppelte Formen prüfen. Bei gleicher Grundform, Wortart und Hauptbedeutung nach genauem normalisiertem Vergleich den bestehenden Eintrag anbieten und keine Kopie erzeugen. Ähnliche Schreibweisen nur anzeigen. Speichern merkt das Wort standardmäßig vor, die Auswahl lässt sich abwählen. Die fachliche Bestätigung liegt beim Nutzer. Das Lexikon-Werkzeug erhält keine persönlichen Daten.

### Dauerhafte Daten und Sicherung (SG-83)

E7 bleibt für die ausgelieferte Datei und die Lerner-DB bestehen. Eine eigene Room-Datenbank `personal.db` hält die privaten Inhalte. Das Asset wird ersetzt, der KI-Cache darf verfallen, persönliche Wörter müssen beides überstehen. Das Repository löst `personal:es:<UUIDv4>` ausschließlich dort auf. Die ID wird lokal einmal vergeben und bleibt bei Korrekturen und Wiederherstellung erhalten. Ein Bedeutungswechsel zu einem anderen Wort verlangt einen neuen Eintrag. Keine IDs aus Text ableiten oder wiederverwenden.

Die Lerner-DB enthält für Vormerkungen nur ID und dauerhafte Reihenfolge mit eindeutiger ID. Erst den Inhalt speichern, dann vormerken. Nach einem Abbruch bleibt ein gespeichertes Wort über die Suche erreichbar. Bei einem Lexikon-Update bleiben beide IDs samt Lernstand erhalten, auch wenn ein neues Lexikonwort einem eigenen entspricht. Die Suche kennzeichnet die Überschneidung. Kein automatisches Zusammenführen oder doppeltes Einplanen identischer Wörter, bei der automatischen Auswahl hat ein schon gelerntes oder vorgemerktes eigenes Wort Vorrang vor einem neuen gleichlautenden Eintrag gleicher Wortart und Bedeutung.

E9 wird für Cloud-Backup und Geräteübertragung um `personal.db` und `personal.db-wal` erweitert. Die Sicherung kann damit selbst eingegebene Texte enthalten. Darauf weist die App vor dem ersten Speichern hin. Für beide dauerhaften Datenbanken gelten versionierte, getestete Migrationen ohne destruktiven Rückfall. Asset, Cache und Schlüssel bleiben ausgeschlossen. Nach einer Teilsicherung fehlende IDs überspringen, melden und erhalten. Wieder verfügbare IDs erneut auflösen. Inhalte ohne Lernstand bleiben auffindbar. Auto Backup garantiert keinen aktuellen, gemeinsamen Stand.

**Umsetzung der Sammelliste (SG-94):** `personal.db` enthält ab Schema-Version 2 auch die Lexikon-Wünsche aus Fotos (Tabelle `lexicon_wish`, doc-13 P5.1), angelegt mit der Migration 1→2 und geprüft durch einen Migrationstest wie bei der Lerner-DB. Ein Wunsch hat eine eigene zufällige UUID und keine Eintrags-ID; die Lerner-DB enthält von ihm nichts. Gleiche Grundform und Wortart nach Normalisierung (doc-4 R6.1) sind ein Wunsch (`WishKey` in `core.learner`), ein weiterer Fund erhöht die Zahl. Wünsche, die das installierte Lexikon als aktiven Eintrag gleicher Grundform und Wortart enthält, löscht die App beim Öffnen der Liste und vor dem Export. Ein aus einem Wunsch übernommenes eigenes Wort bleibt davon unberührt; der Wunsch merkt sich nur seine ID. Der Hinweis vor dem ersten Speichern nennt die Lexikon-Wünsche mit. Der Export schreibt eine JSON-Datei in den Cache der App (nicht im Backup) und reicht sie über einen nicht exportierten `FileProvider` an das Teilen-Menü; Schema in `tools/lexicon/schema/lexicon-wishes-v1.schema.json`.

### Optionale KI-Hilfe (SG-86)

**Deutsch → Spanisch (SG-117).** Bei leerer Grundform und ausgefüllter deutscher Hauptbedeutung gilt für beide Modi eine eigene Freigabe je Abruf. Die Vorschau zeigt die deutsche Eingabe als einziges Wortfeld. Bisherige Freigaben bleiben unverändert. Jede Lesart hat eine eigene spanische Grundform und eigene Felder. Im manuellen Modus übernimmt die Auswahl die Grundform und bietet die übrigen Felder einzeln an. Der Schnellmodus ergänzt den deutschen Artikel und fragt bei abweichender Bedeutung oder mehreren Lesarten vor dem Speichern nach.

**Schnellmodus (SG-86.1).** Die folgenden Regeln zur Gerätefreigabe und Übernahme gelten für die normale Eingabehilfe. Als Ausnahme kann der Nutzer nach einem Hinweis auf Anbieter, Daten, Kosten, Tageslimit und automatisches Speichern den Schnellmodus auf diesem Gerät aktivieren und jederzeit wieder ausschalten (standardmäßig aus, nicht im Backup). Nur das ausdrückliche Abschicken im sonst leeren Formular sendet einmal die Grundform. Suche und Tippen bleiben lokal. Die Antwort trennt Lesarten: Gleichbedeutende Übersetzungen gehören zu einer Lesart, eine weitere Lesart nur bei tatsächlich anderer Bedeutung (SG-105). Bei genau einer Lesart, gültigen Pflichtfeldern und neuer Grundform speichert die App die geprüften Felder samt gewählter Vormerkung; gleichbedeutende Übersetzungen werden weitere Bedeutungen. Bei mehreren Lesarten wählt der Nutzer eine anhand ihrer deutschen Bedeutung, danach gilt dasselbe; vorher speichert die App nichts. Fehlt eine Pflichtangabe oder passt sie nicht, übernimmt die App alle übrigen geprüften Angaben ins Formular, ohne Einzelbestätigung, und nennt die offenen Felder. Was der Nutzer eingetragen hat, überschreibt sie nicht. Bei vorhandener Grundform oder fehlendem Hinweis bleibt die Antwort im Formular, gespeichert wird erst von Hand. Änderungen oder Abbruch während der Anfrage verwerfen die Antwort. Direkt danach sind Korrekturen unter derselben ID möglich. Grundform, Wortart und Hauptbedeutung bleiben gemäß SG-83 fest.

Die manuelle Eingabehilfe (SG-86.2) fragt vor der ersten Übermittlung auf diesem Gerät nach der Freigabe. Der Dialog nennt Anbieter, Grundform, optionale Wortart und deutsche Hauptbedeutung, mögliche Kosten, Tageslimit und Gültigkeit. Abbrechen sendet nichts und lässt die Freigabe offen. Nach Zustimmung sendet jeder ausdrückliche Abruf die Grundform und nur die ausgewählten, ausgefüllten Zusatzfelder mit der Arbeitsanweisung über `core.ai`. Freigabe und Feldauswahl bleiben lokal über Neustarts erhalten. Im Formular lassen sich die Felder ändern und die Freigabe widerrufen. Danach fragt die App wieder. Tippen und Suche bleiben lokal. Der Schnellmodus hat eine eigene Freigabe. Keine Notizen, IDs, Lernstände oder anderen Einträge senden. Diese Bestätigung gilt für die Eingabehilfe. Für KI-Lückensätze darf die App bei eingerichtetem Key bekannte eigene Wörter automatisch nach doc-12 I5 übermitteln (Entscheidung des Entwicklers, SG-88). Für Geschichten gilt das nur für ihr Lemma im bekannten Wortschatz, nicht als Zielwort (Entscheidung des Entwicklers vom 22.12.2026, SG-89).

Die Antwort darf Übersetzung, Artikel, Genus, Wortart, Formen und übersetzte Beispielsätze mit markierter Zielstelle und Einheiten vorschlagen. Schema, Sprache der Felder, Formzuordnung und Pflichtangaben lokal prüfen. Nur einzeln bestätigte Vorschläge ins Formular übernehmen, erst auf Speichern dauerhaft ablegen. Ein unbekanntes Lemma darf als Entwurf erscheinen. Für Sätze gilt die strengere Prüfung aus doc-4 R2. Ohne Schlüssel, bei Abbruch, ungültiger Antwort oder Netzfehler bleibt das Formular unverändert und offline nutzbar. Keine automatische Wiederholung.

**Umsetzung (SG-86 und SG-86.2):** Das Eingabeformular hält seinen Stand im ViewModel (`WordDraft`, `WordAssist` in `core.ui.words`). „Vorschläge von der KI holen“ öffnet ohne Grundform oder ohne gültigen Key keine Vorschau und sendet nichts. Die Vorschau nennt den Anbieter des gebundenen Clients (`AiProvider`, im Debug-Build der Fake), die Grundform und, abwählbar, Wortart und Hauptbedeutung. „Erlauben und senden“ und danach jeder manuelle Abruf schicken die gewählten Daten jeweils einmal über `AiService` (Anfrageart `WORD_SUGGESTION`, Arbeitsanweisung `word-suggestion.md` mit Sprachhinweisen und Schema in `ai/v<aiPromptVersion>`; seit SG-105 `ai/v2` mit Lesarten und eigenem `formatVersion` 2 der Antwort, `WordSuggestionChecker.FORMAT_VERSION`, die übrigen Texte unverändert kopiert). Ohne Netz geht keine Anfrage hinaus und es wird nichts gezählt. „Abbrechen“ beendet das Warten, eine spätere Antwort wird verworfen. `WordSuggestionChecker` in `core.learner` prüft ohne Netz Schema, Sprache der Felder, Formzellen je Wortart, Genus und Artikel, deutsche Artikel bei Nomen und Dubletten. Eine abweichende Wortart der Anfrage bleibt bestehen. Sätze prüft er wie im Training nach doc-4 R2 gegen das ausgelieferte Lexikon (`PersonalExampleCheck`): Zielstelle ist die Grundform, alle übrigen Wörter stehen im Lexikon, ihre Einheiten im Katalog. Die Einheiten der Sätze kommen aus diesem Abgleich, nicht von der KI, weil die Anfrage keinen Katalog enthält. Ein übernommener Satz behält sie, solange seine Zeile unverändert bleibt. Unpassende Felder entfallen einzeln. Das Anfrageprotokoll erhält Zahlen und Gründe (`FIELD_MISMATCH`, `WRONG_LANGUAGE` und die bekannten), aber weder Wort noch Antwort.

## E21 – Vokabeln aus AnkiDroid übernehmen (SG-81)

**Entscheidung:** Der Sprachgarten liest AnkiDroid auf demselben Gerät direkt über dessen Schnittstelle für andere Apps (`FlashCardsContract`, Authority `com.ichi2.anki.flashcards`) und holt neue Karten bei jedem App-Start ab. Für ein übernommenes Wort ist danach nur noch der Sprachgarten zuständig: Er setzt die Karten der Notiz in AnkiDroid aus. Es gibt keinen Dateiimport und keinen Abgleich in beide Richtungen; Antworten aus dem Sprachgarten gehen nicht an Anki zurück (Entscheidung des Entwicklers vom 28.12.2026). Nur Spanisch.

**Begründung:** Der Entwickler legt neue Vokabeln weiter in AnkiDroid an. Der direkte Zugriff macht Anki zur Eingabequelle und den Sprachgarten zum Trainer, ohne Export von Hand. Zwei Planungsverfahren für dasselbe Wort würden auseinanderlaufen; deshalb hat jedes Wort genau eine zuständige App. Das Aussetzen macht die Übergabe in Anki sichtbar und lässt sich dort rückgängig machen. Antworten zurückzuschreiben lohnt nicht: Ein Leiterergebnis lässt sich nicht sauber auf eine Selbstbewertung in Anki abbilden.

### Schnittstelle und Voraussetzungen

- Geprüft am Quellcode von AnkiDroid (SG-81): Die Spalten mit dem Lernstand einer Karte gibt es ab **AnkiDroid 2.24.0** (Mai 2026): `type`, `queue`, `due`, `interval`, `reps`, `lapses`, `sm2_factor`, `last_review_time_secs` und, wenn in Anki FSRS aktiv ist, `fsrs_stability` und `fsrs_difficulty` (sonst `null`). Sie stehen nicht in der Standardprojektion und müssen ausdrücklich angefordert werden. Das Antwortprotokoll (`revlog`) gibt die Schnittstelle nicht heraus.
- Notizen liefern `_id`, `guid`, `mid` und die Felder in `flds` (getrennt durch `\x1f`). Aussetzen geht per `update` auf `ReviewInfo.CONTENT_URI` mit `note_id`, `ord` und `suspended = 1`, auch für Karten, die nicht fällig sind. AnkiDroid fängt Fehler dabei still ab; die App prüft deshalb danach `queue = -1`.
- Die App braucht das Recht `com.ichi2.anki.permission.READ_WRITE_DATABASE`, das der Nutzer zur Laufzeit erteilt, und für Android 11+ einen `<queries>`-Eintrag für `com.ichi2.anki`. Beides steht im `AndroidManifest.xml` (Sperrliste doc-5 K12). Die App fragt erst, wenn der Nutzer die Anbindung in den Einstellungen einschaltet.
- Fehlt AnkiDroid, ist es älter als 2.24.0, fehlt das Recht oder ist die Anbindung aus, passiert nichts. Training und Fortschritt laufen wie bisher (E18). Kein Netz nötig.

### Ablauf

- **Auslöser:** bei jedem App-Start im Hintergrund, nur lesend; geschrieben wird nur beim Aussetzen. In den Einstellungen wählt der Nutzer einmal einen oder mehrere Stapel; nur deren Notizen werden betrachtet. Gespeichert werden nur die Stapel-IDs.
- **Betrachtet** werden alle Notizen der gewählten Stapel, deren Karten nicht schon vor der Übernahme ausgesetzt waren und deren `guid` noch keine Zuordnung hat. Abgeglichen werden nur Notizen mit genau zwei Feldern (Notiztyp „Einfach (und umgekehrte Richtung)“ und gleich gebaute). Notizen anderer Typen bleiben in Anki unverändert und erscheinen in der Prüfliste als „nicht unterstützt“; dort lassen sie sich nur überspringen.
- **Text:** Die Felder sind reiner Text. Zur Sicherheit entfernt die App HTML-Markierungen und Entitäten und normalisiert wie die Suche aus E20 (NFC, Leerzeichen, Großschreibung, Artikel). Kommas, Semikolons und Schrägstriche trennen auf der deutschen Seite mehrere Bedeutungen.
- **Welche Seite Spanisch ist**, bestimmt der Abgleich: Die App prüft beide Richtungen. In einer Richtung trifft das spanische Feld eine Grundform, Alternative, gespeicherte Form oder Wendung eines Eintrags (Lexikon oder eigene Wörter) und das deutsche Feld eine seiner deutschen Bedeutungen. Gibt es genau ein solches Paar aus Richtung und Eintrag, ist die Notiz **eindeutig**. Typische Zeichen (ñ, ¿, ¡, Akut gegenüber ä, ö, ü, ß) dienen nur dazu, in der Prüfliste die Seiten vorzubelegen.
- **Eindeutige Notizen** übernimmt die App ohne Rückfrage: Zuordnung und Lernstand in einer Transaktion der Lerner-DB, danach das Aussetzen in Anki.
- **Alle anderen** zeigt die Liste „Aus Anki: bitte prüfen“, mit einem Hinweis auf dem Startbildschirm: mehrere Treffer, Treffer nur auf einer Seite, kein Treffer oder ein nicht unterstützter Notiztyp. Der Nutzer wählt einen Eintrag (bei Bedarf mit getauschten Seiten), legt ein eigenes Wort an (Formular aus SG-84, Grundform und Bedeutung aus Anki vorausgefüllt; Wortart, Genus und Artikel bestätigt er nach E20, die KI-Hilfe aus SG-86 ist möglich) oder überspringt die Notiz. Solange eine Notiz in der Liste steht, bleibt sie in Anki aktiv. Die Liste wird bei jedem Öffnen live aus AnkiDroid gelesen; die App speichert keine Anki-Inhalte.

### Daten

- Die Lerner-DB erhält eine Tabelle der Zuordnungen mit nur IDs und Zahlen: `guid` der Anki-Notiz, Eintrags-ID (leer bei „übersprungen“), Art (übernommen, Lernstand war schon da, übersprungen), Zeitpunkt, Regelversion des Imports, die übernommenen Werte zum späteren Auswerten (Stufe, Stabilität, Schwierigkeit, Intervall und Fehler aus Anki) und ob das Aussetzen bestätigt ist. Die `guid` bleibt über Synchronisation und Neuinstallation von Anki gleich, deshalb wird sie statt der Notiz-ID verwendet. Wortinhalte bleiben in Anki oder bei eigenen Wörtern in `personal.db` (E7, E20). Schemaänderung mit getesteter Migration.
- Ist das Aussetzen nicht bestätigt, versucht die App es beim nächsten Start erneut. Ist es einmal bestätigt, setzt sie die Karte nie wieder aus: Holt der Nutzer eine Karte in Anki zurück, ist das seine Entscheidung.
- Spätere Änderungen in Anki übernimmt die App nicht. Eine Notiz mit Zuordnung wird nicht noch einmal betrachtet. Wird sie in Anki gelöscht, bleiben Wort, Lernstand und Zuordnung im Sprachgarten.
- Den Lernstand übersetzt doc-4 R2.1, die Einplanung regelt doc-8 S4.5.
- Anki-Daten sind privat (E19). Tests nutzen nur erzeugte Testdaten und einen nachgebauten ContentProvider, nie einen echten Stapel.

**Folgerungen:** Der Zugriff auf AnkiDroid liegt in `core.data.anki` und kennt das Lexikon nur über die Repositories. Abgleich und Übersetzung des Lernstands sind reine Fachlogik in `core.learner` und werden mit JVM-Unit-Tests geprüft. Umsetzung in den Folge-Tasks von SG-81.
