# Lexikon-Werkzeuge

Werkzeuge für die Lexikon-Aufbereitung außerhalb der App (SG-10). Das Austauschformat beschreibt doc-7, die Quellen und Lizenzen doc-6.

| Pfad | Inhalt |
|---|---|
| `schema/`, `examples/` | Austauschformat (aktuell Version 2) mit handgeschriebenen Beispielen, Schemata für Katalog, Grammatik-Datei und Formtabellen (SG-10.2, SG-57) sowie für den Export der Lexikon-Wünsche aus der App (SG-94, doc-13 P5.3) |
| `grammar/` | Katalog der Grammatik-Einheiten je Sprache, `es.catalog.json` nach doc-11 G3 (SG-57) |
| `upgrade_format.py` | hebt eine Lexikon-Datei einmalig von Version 1 auf Version 2 (SG-57) |
| `fetch_sources.py` | lädt die Quelldateien in die private Ablage |
| `backup.py`, `LIZENZEN.md` | Sicherung der privaten Ablage mit Lizenzangaben (SG-10.6) |
| `build_raw.py` | baut die Rohlisten (SG-10.3) |
| `lexicon_tools/` | Einlesen der Quellen, Filter, Ranking, ID-Vergabe, Prüfung |
| `enrich.py`, `enrich_batch.py`, `enrichment/` | Anreicherung in Paketen, über die Batch-API, mit Arbeitsanweisungen für Anreicherung und Prüfung (SG-10.4) |
| `units_batch.py`, `units/` | Einführungskarten und Sätze je Einheit über die Batch-API, mit Arbeitsanweisungen für Herstellung und Prüfung und der Liste der Funktionswörter (SG-60) |
| `build_db.py` | baut die Lexikon-Datei der App aus dem Austauschformat (SG-10.5), erzeugt dabei die Formtabellen und prüft die Kennzeichnung (SG-58) |
| `check_units.py` | Bericht zu Formtabellen (P12), Kennzeichnung (P11) und Abgleich mit der Jehle-Verbdatenbank (P13) (SG-58) |
| `testlexicon/` | selbst geschriebenes Testlexikon für CI, Tests und Debug-Builds (SG-10.5) |
| `curation/es.tsv`, `curation/sv.tsv` | kuratierte Streichungen, Hinweise und Ergänzungen pro Sprache |
| `tests/` | Unit-Tests mit selbst geschriebenen Testdaten |

## Einrichtung

Python 3.10 oder neuer. Für die Prüfung gegen das JSON Schema wird `jsonschema` gebraucht, für die Batch-API `anthropic`, am besten in einer virtuellen Umgebung außerhalb des Repos:

```
python -m venv <ordner>
<ordner>/Scripts/pip install -r tools/lexicon/requirements.txt     # Linux/macOS: <ordner>/bin/pip
```

## Private Ablage

Quelldaten und erzeugte Listen kommen nicht ins öffentliche Repository (doc-6 Q5). Sie liegen in einem Geschwisterordner des Projekts, `../Sprachgarten-lexikon/`. Weil er außerhalb des Repos liegt, braucht es keinen Eintrag in `.gitignore`, und alle Worktrees nutzen dieselben Daten.

```
Sprachgarten-lexikon/
  sources/
    ELELex.tsv          Spanisch, CC BY-NC-SA 4.0
    kelly.xml           Schwedisch, CC BY-SA 3.0 bzw. CC BY 4.0
    jehle_verb_database.csv   Jehle-Verbdatenbank, CC BY-NC-SA 3.0, nur für den Abgleich P13 (doc-6 Q6)
    QUELLEN.md          Lizenzen und Zitate, von fetch_sources.py geschrieben
  lexicon/
    es.json, sv.json    Rohlisten im Austauschformat
    es.units-report.txt Bericht von check_units.py (zitiert Sätze, bleibt privat)
    es.v1.json, sv.v1.json   Stand vor dem Heben auf Version 2 (upgrade_format.py)
    es.report.txt, sv.report.txt   Bericht des letzten Laufs
  grammar/
    es.json             Grammatik-Datei: Einführungskarten und Sätze je Einheit (SG-60)
  units/
    es/                 Arbeitsdateien von units_batch.py je Einheit (Eingabe, Antworten, Prüfung)
  app-assets/
    lexicon/lexicon.db  Lexikon-Datei der App, von build_db.py geschrieben
  LIZENZEN.md           Lizenzen aller Daten, von backup.py aus dem Repo kopiert
  backups/              Sicherungsarchive, wird selbst nicht mitgesichert
```

Den Ordner geben die Skripte mit `--data-dir` oder über die Umgebungsvariable `SPRACHGARTEN_LEXICON_DIR` an. Gesichert wird er in Google Drive (doc-6 Q5, Abschnitt „Sicherung“ unten).

## Sicherung

Die private Ablage wird in Google Drive gesichert, im Ordner `Sprachgarten-Lexikon-Sicherung` des Entwicklers (doc-6 Q5). Ordner und Archive sind nur für den Besitzer freigegeben. Gesichert wird nach jeder Änderung an den Lexikon-Daten, also nach jedem Lauf von `fetch_sources.py`, `build_raw.py` oder `check_units.py` und nach jedem Schritt der Anreicherung (SG-10.4). Spätestens vor dem Merge des PRs, der die Änderung bringt, muss die neue Sicherung in Drive liegen.

**Sicherung aktualisieren:**

1. Archiv erzeugen:
   ```
   python tools/lexicon/backup.py create --data-dir ../Sprachgarten-lexikon
   ```
   Das Skript kopiert `LIZENZEN.md` in die Ablage und schreibt `backups/sprachgarten-lexikon-<datum>.zip` mit allen Dateien und einem Manifest (`MANIFEST.sha256`). Es gibt Pfad und SHA-256 des Archivs aus.
2. Das Archiv in den Drive-Ordner hochladen, im Browser oder in einer Claude-Code-Sitzung über den Google-Drive-Connector. Der Connector liest nur Dateien aus den Arbeitsordnern der Sitzung, das Archiv dafür vorher ins Scratchpad kopieren. Ältere Archive bleiben liegen.
3. In Drive prüfen, dass das Archiv die gleiche Größe hat und nur für den Besitzer freigegeben ist.

`LIZENZEN.md` wird im Repo gepflegt (`tools/lexicon/LIZENZEN.md`). Ändert sich eine Quelle oder Lizenz in doc-6, wird die Datei mit angepasst.

**Wiederherstellen:**

1. Das gewünschte Archiv aus Drive herunterladen.
2. In einen leeren Ordner entpacken und prüfen lassen:
   ```
   python tools/lexicon/backup.py restore --archive <zip> --target <leerer-ordner>
   ```
   Das Skript bricht ab, wenn eine Datei fehlt, nicht im Manifest steht oder eine andere Prüfsumme hat.
3. Liegt noch eine lokale Ablage vor, mit `--compare-with ../Sprachgarten-lexikon` zusätzlich prüfen, dass die Rohlisten dieselben IDs mit derselben Art, demselben Lemma, derselben Wortart und demselben Status haben. Bei einem Unterschied den neueren Stand verwenden und klären, wie er entstanden ist.
4. Den wiederhergestellten Ordner als `../Sprachgarten-lexikon/` verwenden.

Die Wiederherstellung wurde in SG-10.6 einmal mit dem ersten Archiv aus Drive erprobt.

## Rohlisten bauen

```
python tools/lexicon/fetch_sources.py --data-dir ../Sprachgarten-lexikon
python tools/lexicon/build_raw.py --data-dir ../Sprachgarten-lexikon            # beide Sprachen
python tools/lexicon/build_raw.py --data-dir ../Sprachgarten-lexikon --language es
```

Vor dem ersten Download die Lizenzangabe auf den Seiten der Anbieter erneut prüfen (doc-6). `sources.py` legt die Prüfsumme jeder Quelldatei fest. Weicht eine Datei ab, weil der Anbieter eine neue Fassung veröffentlicht hat, bricht der Bau ab. Die Prüfsumme wird erst angepasst, wenn Lizenz und geänderte Liste geprüft sind. So entsteht aus denselben Quelldaten immer dieselbe Liste.

`build_raw.py` prüft das Ergebnis gegen das Schema und die Regeln P1, P5 und P9 aus doc-7 F8. Nur ein gültiges Ergebnis wird geschrieben.

## Regeln des Baus

Die Schritte stehen in `lexicon_tools/build.py` und laufen in dieser Reihenfolge:

1. **Einlesen.** Beide Quellen sind schon lemmatisiert, eine eigene Lemmatisierung entfällt.
   - ELELex: Wortart und Genus aus dem FreeLing-Tag (`NCF` = Nomen, feminin). Gezählt wird `total_freq@total`. Die Niveaustufe ist die erste Stufe, auf der das Lemma vorkommt.
   - Kelly: Wortart und Genus aus `pos` (`noun-en`, `noun-ett`), Häufigkeit aus `wpm`, Niveaustufe aus `cefr`. Zusätze in Klammern werden zerlegt: Schreibvarianten („el.“) kommen in `alternatives`, Umgangssprache und Abkürzungen („vardagl.“, „förk.“) fallen weg.
2. **Filtern.** Entfernt werden:
   - Eigennamen (Tag `NP`, `proper name`) und Artikel (*el*, *un*, *en*, *ett*). Die App leitet Artikel aus dem Genus ab.
   - Wörter mit Ziffern, Sonderzeichen oder Großbuchstaben (Namen, Abkürzungen, E-Mail-Adressen).
   - Einzelbuchstaben, außer Präpositionen und Konjunktionen (*a*, *y*, *i*).
   - Mehrwortausdrücke aus ELELex. Das sind fast nur Orts- und Institutionsnamen.
   - Kelly-Einträge, die von Hand ohne Häufigkeit ergänzt wurden.
3. **Kuration anwenden.** Die `drop`-Regeln entfernen Artefakte, die die Regeln nicht erkennen (Fehllemmatisierungen wie *vengar* aus *venga*), und lateinamerikanische Wörter mit einer Entsprechung in Spanien.
4. **Zusammenfassen.**
   - Lesarten mit gleichem Lemma und gleicher Wortart werden ein Eintrag.
   - Determinativ und Pronomen desselben Lemmas (*este*, *den*) werden ein Eintrag, die häufigere Wortart zählt.
   - Eine Lesart mit weniger als 1 % der Häufigkeit der häufigsten Lesart desselben Lemmas fällt weg (Tagging-Rauschen wie *a* als Nomen).
   - Ein Genus mit weniger als 20 % des häufigsten Genus fällt ebenfalls weg.
   - Bei ELELex werden Häufigkeiten addiert, bei Kelly zählt das Maximum, weil Kelly manche Lemmata mehrfach mit denselben Zahlen führt.
5. **Schneiden.** Nach Häufigkeit sortiert, die 2000 häufigsten Einträge bleiben (doc-6 Q4). Der Rang ist die Position, 1 bis 2000. Die CEFR-Stufe wird nur als `level` übernommen und schneidet nicht mit: Bei Kelly folgt sie selbst der Häufigkeit, bei ELELex wären allein die A1-Wörter über 3600.
6. **Ergänzen.**
   - `note`-Regeln setzen `usageNote`, z. B. *acá*: „In Spanien meist: aquí“.
   - `add`-Regeln ergänzen Einträge, die der Quelle fehlen: feste Wendungen, Zahlwörter (beide Quellen enthalten sie kaum mit Häufigkeit), schwedische Partikelverben und Wörter aus Spanien (*vale*).
   - Ihr Rang ist geschätzt, nach dem Zeitpunkt, zu dem ein Anfänger sie braucht. Gleiche Ränge sind erlaubt.
   - Die Ergänzungen kommen zu den 2000 Einträgen hinzu.

Feste Wendungen aus Kelly (*till exempel*, *i alla fall*) bleiben mit ihrer Häufigkeit in der Liste. Partikel- und reflexive Verben (*bry sig*, *tycka om*) sind Wörter mit der Wortart `verb` (doc-7 F5).

## Kuration

Eine Regel pro Zeile, Spalten mit Tabulator getrennt, Kommentare mit `#`:

```
drop  carro   noun          Latin American, Spain: coche (in the list)
note  acá     adverb        In Spanien meist: aquí
add   vale    interjection  150     Spain: "okay"
add   fin de semana  noun:masculine  400
add   ¿qué tal?      phrase         60
```

- Eine `drop`-Regel, die nichts trifft, bricht den Bau ab. Ebenso eine `add`-Regel für einen Eintrag, der schon in der Liste steht. So bleibt die Kuration aktuell.
- `note`-Regeln für Einträge außerhalb der Liste meldet der Bericht nur.
- Begründungen stehen auf Englisch (Code-Konvention), Hinweise für die App auf Deutsch.

## Lexikon-Wünsche übernehmen (SG-96, vor SG-34)

Die JSON-Exporte aus dem Teilen-Menü in der privaten Ablage unter `wishes/` speichern.
Vor der Anreicherung alle gewünschten Dateien **einer Sprache zusammen** angeben.
Der Befehl läuft vom Hauptordner aus.

```
python tools/lexicon/import_wishes.py --data-dir ../Sprachgarten-lexikon ../Sprachgarten-lexikon/wishes/a.json ../Sprachgarten-lexikon/wishes/b.json
```

Der Import prüft alle Exporte gegen das Schema und die Rohliste vor und nach der Änderung.
Er addiert die Funde gleicher normalisierter Grundform und Wortart. Überlappende
Momentaufnahmen desselben Geräts daher vermeiden. Die erste Bedeutung und das erste
verfügbare Beispiel bleiben erhalten. Bereits vorhandene Paare einschließlich veralteter
Einträge meldet und überspringt das Werkzeug. Ein erneuter Import erhöht deren Zähler nicht.

Neue Wörter bekommen fortlaufende IDs und Ränge am Listenende. Die Herkunft »Wunsch«,
Funde und privaten Hinweise stehen nach ID in der Datei-Notiz (`note`). Der Neuaufbau
behält Wünsche auch außerhalb der Häufigkeitsliste. Beide Paketwege wählen zuerst
Wünsche nach Zahl der Funde. Nur die Hinweise der ausgewählten Wörter gelangen ins
Eingabepaket und beim späteren API-Versand an den Anbieter. Vor dem Versand auf
private Angaben prüfen. Eigene Sätze erzeugen und bei der Prüfrunde auf Übernahmen
achten. Die Paketprüfung blockiert normalisierte Kopien von Fototext und Übersetzung.

Exporte, Rohliste und Pakete bleiben außerhalb des Repositories. Nach dem Import
sofort die [Sicherung](#sicherung) einschließlich Drive-Kontrolle aktualisieren.

## Neuaufbau und stabile IDs

Liegt schon eine Datei `lexicon/<sprache>.json` vor, liest `build_raw.py` sie zuerst und hält die Regeln aus doc-7 F4 ein:

- Ein Eintrag mit gleicher Art, gleichem Lemma und gleicher Wortart behält seine ID. Hat sich nur die Wortart geändert und gibt es genau einen passenden Eintrag, bleibt die ID ebenfalls.
- `raw`-Einträge werden neu aufgebaut. Angereicherte Einträge (SG-10.4) behalten ihren Inhalt und bekommen nur Rang und Niveaustufe neu.
- Einträge, die nicht mehr in der Liste stehen, werden `deprecated`, nie gelöscht.
- Neue Einträge bekommen die nächste freie Nummer. Ein veralteter Eintrag wird nicht wieder aktiv, sondern bekommt eine neue ID.

Beim ersten Bau werden die IDs in Rangfolge vergeben. Sie sagen trotzdem nichts über die Häufigkeit aus.

## Anreicherung

Die Rohlisten bekommen Übersetzungen, Genus, Hinweise und Beispielsätze in Paketen (SG-10.4). Grundlage ist die Arbeitsanweisung `enrichment/anweisung.md`. Seit dem 03.12.2026 läuft die Anreicherung über die Batch-API der Claude-API (doc-3 E15, Abschnitt „Anreicherung über die Batch-API“ unten); das Probepaket entstand noch in Claude Code. `enrich.py` schneidet einzelne Pakete, prüft das Ergebnis und übernimmt es:

```
python tools/lexicon/enrich.py next   --data-dir ../Sprachgarten-lexikon --language es        # nächstes Paket
python tools/lexicon/enrich.py check  --data-dir ../Sprachgarten-lexikon --language es --package 1
python tools/lexicon/enrich.py merge  --data-dir ../Sprachgarten-lexikon --language es --package 1
python tools/lexicon/enrich.py status --data-dir ../Sprachgarten-lexikon --language es        # Stand und Gesamtprüfung
```

Ablauf je Paket:

1. `next` schreibt `enrichment/<sprache>/package-NNN.input.json` in die private Ablage: 50 Einträge im Stand `raw`, zuerst Wünsche, danach nach Rang und ID. Solange ein Paket nicht übernommen ist, legt `next` kein neues an.
2. Claude liest die Arbeitsanweisung und schreibt `package-NNN.output.json` mit denselben Einträgen im Stand `enriched` (oder `deprecated`) und einen Bericht `package-NNN.notes.md`.
3. `check` prüft das Ergebnis. **Fehler** (verhindern die Übernahme): Schema und Pflichtfelder für `enriched`, NFC (P5), jeder Eintrag des Pakets genau einmal, keine fremden Einträge, `id`, `kind`, `lemma`, `rank` und `level` unverändert, keine `synonyms` im Paket, `replacedBy` zeigt auf einen aktiven Eintrag (P4). **Warnungen** (werden einzeln angesehen): geänderte Wortart oder geändertes Genus, Nomen ohne deutschen Artikel in der Hauptbedeutung, Satz länger als 10 Wörter, Klammern in der Übersetzung, Markierung ohne Lücke, markierte Form passt nicht zum Lemma (meist unregelmäßige Formen), Wort mit mehreren markierten Wörtern, Wendung nicht ganz markiert, `otherForms` wiederholt die markierte Form.
4. `merge` prüft erneut, schreibt die Einträge in `lexicon/<sprache>.json`, prüft die ganze Datei gegen das Schema und vermerkt das Paket in `enrichment/<sprache>/log.tsv`.
5. Sicherung aktualisieren (Abschnitt „Sicherung“).

`status` führt die Gesamtprüfung über alle angereicherten Einträge aus: P7 (Hauptbedeutung plus Hinweis eindeutig) und P8 (fehlende Synonyme). Synonyme im Sinn von doc-4 R7.3 sind nach der Entscheidung in SG-10.4 nur Einträge derselben Wortart mit gleicher Hauptbedeutung, die nicht durch zwei verschiedene Hinweise unterschieden sind (*coche*/*auto*: ja; *ser*/*estar* mit Hinweisen: nein). Eine gemeinsame Nebenbedeutung (*por*/*para* „für“) oder ein deutsches Wort für verschiedene Wortarten (*ser*/*su* „sein“) macht keine Synonyme. Synonyme werden erst nach allen Paketen gesetzt, weil sie über Paketgrenzen reichen.

Die Paketdateien und das Protokoll liegen in der privaten Ablage, weil sie Lexikon-Inhalte enthalten:

```
Sprachgarten-lexikon/
  enrichment/
    es/, sv/
      package-001.input.json, package-001.output.json, package-001.notes.md
      log.tsv           übernommene Pakete mit Datum und Zahl der Warnungen
```

## Anreicherung über die Batch-API

`enrich_batch.py` schickt viele Pakete auf einmal über die Message-Batches-API der Claude-API (doc-3 E15). Die Batch-API kostet die Hälfte der normalen Preise und liefert die Ergebnisse meist innerhalb einer Stunde, spätestens nach 24 Stunden. Preise für die Kostenschätzung stehen in `lexicon_tools/batch.py` (`PRICES`).

**Modell und Denkaufwand** je Werkzeug und Schritt legt `SETTINGS` in `lexicon_tools/batch.py` fest, entschieden in SG-73 (doc-3 E15):

| Werkzeug | Schritt | Modell | effort |
|---|---|---|---|
| `enrich_batch.py` | Anreicherung (`enrich`), Nachanreicherung (`label`) | Claude Sonnet 5.6 | `medium` |
| `enrich_batch.py` | Prüfrunde (`review`) | Claude Opus 5.6 | `medium` |
| `units_batch.py` | Herstellung (`make`) und Prüfrunde (`review`) | Claude Opus 5.6 | `medium` |

`submit --model <id> --effort <stufe>` weicht für einen Batch davon ab, z. B. für einen Vergleich. Claude Haiku 5.5 taugt für die Anreicherung nicht: Im Vergleich von SG-73 verbrauchte es selbst 64.000 Tokens nur zum Nachdenken.

**Wer was ausführt:** `submit` und `collect` brauchen den API-Key und laufen nur beim Entwickler, in einem eigenen Terminal außerhalb von Claude Code (CLAUDE.md, Abschnitt „Secrets“). Der Key gilt nur für diese Terminal-Sitzung, z. B. in PowerShell:

```powershell
$env:ANTHROPIC_API_KEY = "<Key aus dem Passwortmanager>"
python tools/lexicon/enrich_batch.py submit --data-dir ../Sprachgarten-lexikon --language es --kind enrich
```

Mit dem Schließen des Fensters ist der Key weg. Alle anderen Befehle, auch `submit --dry-run`, brauchen keinen Key; sie kann Claude Code ausführen. Ein Ausgabenlimit in der Anthropic-Console begrenzt die Kosten.

```
python tools/lexicon/enrich_batch.py prepare --data-dir ../Sprachgarten-lexikon --language es --count 10
python tools/lexicon/enrich_batch.py submit  --data-dir ../Sprachgarten-lexikon --language es --kind enrich
python tools/lexicon/enrich_batch.py collect --data-dir ../Sprachgarten-lexikon --language es
python tools/lexicon/enrich_batch.py submit  --data-dir ../Sprachgarten-lexikon --language es --kind review
python tools/lexicon/enrich_batch.py collect --data-dir ../Sprachgarten-lexikon --language es
python tools/lexicon/enrich_batch.py merge   --data-dir ../Sprachgarten-lexikon --language es
python tools/lexicon/enrich_batch.py status  --data-dir ../Sprachgarten-lexikon --language es
```

1. `prepare` schneidet die nächsten Pakete (je 50 Einträge im Stand `raw`, zuerst Wünsche, dann nach Rang), ohne Einträge, die schon in einem offenen Paket stehen. `--count` legt fest, wie viele. Angereichert wird in Stufen (doc-6 Q4): im MVP nur das Startpaket mit den ca. 300 häufigsten Einträgen, also etwa 6 Pakete einschließlich des Probepakets.
2. `submit --kind enrich` schickt alle offenen Pakete als einen Batch ab. Der Prompt besteht aus Arbeitsanweisung, doc-7, der Beispieldatei der Sprache und `enrichment/api-ausgabe.md`; dieser Teil ist für alle Pakete gleich und wird zwischengespeichert (Prompt-Caching). `--limit` begrenzt die Zahl der Pakete, `--dry-run` schreibt die Anfragen nur nach `enrichment/<sprache>/dry-run-enrich.json` und schickt nichts.
3. `collect` holt fertige Batches ab. Jede Antwort wird als `package-NNN.enrich.response.md` gespeichert und mit denselben Regeln geprüft wie in `enrich.py check`. Nur ein Ergebnis ohne Fehler wird `package-NNN.output.json`, der Bericht des Modells `package-NNN.notes.md`. Scheitert ein Paket (Prüffehler, ungültiges JSON, Ablehnung, Abbruch), bleibt es offen und geht mit dem nächsten `submit` erneut raus. Ist ein Batch noch nicht fertig, meldet `collect` das und kann später wiederholt werden.
4. `submit --kind review` schickt die angereicherten Pakete in die zweite Prüfrunde nach `enrichment/pruefung.md`. Das Modell gibt nur Korrekturen zurück, jeweils als vollständigen Eintrag mit Begründung.
5. `collect` übernimmt die Korrekturen in `package-NNN.output.json`, wenn das korrigierte Paket die Prüfung besteht, sonst keine. Ergebnis und Begründungen stehen in `package-NNN.review.json` und am Ende von `package-NNN.notes.md`.
6. `merge` übernimmt alle geprüften Pakete in `lexicon/<sprache>.json`, wie `enrich.py merge`. Ein Paket, das schon vor der Prüfrunde übernommen war (das Probepaket), wird mit den Korrekturen erneut übernommen.
7. Sicherung aktualisieren (Abschnitt „Sicherung“).

Für Spanisch enthält der Prompt seit SG-59 auch den Katalog (`grammar/es.catalog.json`) und die Abschnitte G1, G3, G11 und G12 aus doc-11: Neue Pakete werden gleich mit Kennzeichnung und Formangaben angereichert (Arbeitsanweisung, Abschnitt „Kennzeichnung und Formangaben“).

### Nachanreicherung mit Kennzeichnung und Formangaben

Einträge, die vor Formatversion 2 angereichert wurden, bekommen `units` je Satz und `inflection` nachträglich (doc-7 F10, doc-11 G16.1, SG-59). Das geht nur für Sprachen mit Katalog und erst, wenn die Datei auf Version 2 gehoben ist (`upgrade_format.py`).

```
python tools/lexicon/enrich_batch.py prepare --data-dir ../Sprachgarten-lexikon --language es --kind label
python tools/lexicon/enrich_batch.py submit  --data-dir ../Sprachgarten-lexikon --language es --kind label [--dry-run]
python tools/lexicon/enrich_batch.py collect --data-dir ../Sprachgarten-lexikon --language es
python tools/lexicon/enrich_batch.py check   --data-dir ../Sprachgarten-lexikon --language es --kind label
python tools/lexicon/enrich_batch.py merge   --data-dir ../Sprachgarten-lexikon --language es --kind label
```

1. `prepare --kind label` schneidet alle angereicherten Einträge, denen `units` an einem Satz oder ein nötiges `inflection` fehlt, nach Rang in Pakete `label-NNN.input.json` (je 50 Einträge, `--size`). Sie haben eigene Nummern neben den Paketen `package-NNN`.
2. `submit --kind label` schickt die offenen Pakete ab. Der Prompt besteht aus Arbeitsanweisung, doc-7, Beispieldatei, Katalog, dem Auszug aus doc-11 und `enrichment/nachanreicherung.md`; die Nachricht nennt zusätzlich die festen Wendungen des Lexikons (doc-11 G11.3). Wie oben führt nur der Entwickler `submit` und `collect` aus.
3. Das Modell antwortet nur mit `id`, `inflection` und einer Liste `units` je Satz. `collect` setzt sie in die Einträge ein; IDs, Bedeutungen und Sätze bleiben dadurch unverändert. Passt die Antwort nicht zum Paket (fehlende oder fremde IDs, falsche Zahl der Listen, ungültiges JSON), bleibt das Paket offen und geht mit dem nächsten `submit` erneut raus. Sonst entstehen `label-NNN.output.json`, der Bericht `label-NNN.notes.md` und das Prüfergebnis `label-NNN.check.txt`.
4. Die Prüfung läuft über das ganze Lexikon mit allen abgeholten Paketen: Schema, P10, P12 (Formtabellen aus `inflection`) und P11 (Gegenprüfung der Kennzeichnung) sind Fehler, die übrigen Meldungen von P11 und der Formtabellen Warnungen. Fehler werden in `label-NNN.output.json` von Hand behoben, nur in `units` und `inflection`; `check --kind label` prüft erneut.
5. `merge --kind label` übernimmt jedes Paket ohne Fehler in `lexicon/<sprache>.json` und vermerkt es in `label-log.tsv`. Es prüft vorher, dass sich außer `units` und `inflection` nichts geändert hat.
6. `check_units.py` schreibt den vollständigen Bericht mit dem Abgleich P13 und der Abdeckung entlang der Progression (doc-11 G5), danach Sicherung aktualisieren.

`status` zeigt den Stand jedes Pakets (`open`, `enriching`, `enriched`, `reviewing`, `reviewed`, `merged`, für die Nachanreicherung `label open`, `label labelling`, `label labelled`, `label merged`) und je abgeholtem Batch Modell, effort, Tokens (Eingabe, Cache lesen und schreiben, Ausgabe einschließlich Nachdenken) und geschätzte Kosten, auch je Anfrage, zuletzt die Summe. Die Batch-IDs, Ergebnisse, Tokens und Kosten je Paket stehen in `enrichment/<sprache>/batches.json`. Abgerechnet wird nach der Anthropic-Console, nicht nach der Schätzung.

## Lexikon-Datei für die App bauen

Die App liest kein JSON, sondern bekommt das Lexikon als fertige SQLite-Datei in den Assets (doc-3 E8). `build_db.py` baut sie aus den Dateien im Austauschformat, beide Sprachen in eine Datei:

```
python tools/lexicon/build_db.py --data-dir ../Sprachgarten-lexikon --version <n>   # echtes Lexikon
python tools/lexicon/build_db.py --test-lexicon --version <n>                       # Testlexikon im Repo
```

| | liest | schreibt |
|---|---|---|
| `--data-dir` | `lexicon/es.json`, `lexicon/sv.json` der privaten Ablage, soweit vorhanden; dazu `grammar/<sprache>.json`, falls vorhanden | `app-assets/lexicon/lexicon.db` in der privaten Ablage |
| `--test-lexicon` | `tools/lexicon/testlexicon/es.json`, `sv.json`, `testlexicon/grammar/es.json` | `app/testlexicon-assets/lexicon/lexicon.db` im Repo |

Die Katalog-Dateien kommen in beiden Fällen aus `tools/lexicon/grammar/`. Für eine Sprache mit Katalog verlangt das Bautool `units` an jedem Satz und `inflection` an jedem Verb, Nomen und Adjektiv der `enriched`-Einträge (doc-7 F10); Sprachen ohne Katalog (derzeit Schwedisch) haben keine Einheiten.

**Formatversion 2:** Das Bautool baut nur Dateien der Version 2. Eine Datei der Version 1 wird einmalig gehoben, danach die Sicherung aktualisieren:

```
python tools/lexicon/upgrade_format.py --data-dir ../Sprachgarten-lexikon
```

Das Skript ändert nur `formatVersion`, legt die alte Datei als `<sprache>.v1.json` daneben und meldet, wie viele Sätze ohne `units` und Einträge ohne `inflection` noch fehlen. Die liefert die Nachanreicherung (Abschnitt „Nachanreicherung mit Kennzeichnung und Formangaben“); bis dahin lässt sich die Datei nicht bauen. Das spanische Startpaket ist seit SG-59 (Lexikon-Version 4) gehoben und vollständig gekennzeichnet.

**Ablauf:**

1. **Prüfen.** Jede Datei wird gegen das Schema ihrer Formatversion geprüft (Version 1 und unbekannte Versionen brechen ab, doc-7 F7) und gegen die Regeln aus doc-7 F8 und F10 (P10, P14, P15 für Katalog, Grammatik-Datei und Formtabellen): P1, P3, P4 und P5 sind Fehler, P6 und P9 Warnungen. P2 prüft gegen die vorige Zieldatei: Keine ihrer IDs darf fehlen, ein dort aktiver Eintrag darf nicht `raw` geworden sein (er fiele sonst aus der App, SG-52), und eine veraltete ID darf nicht wieder aktiv werden. Lernstand auf den Geräten verweist auf diese IDs; deshalb die vorige Zieldatei nie von Hand löschen, sonst entfällt die Prüfung (doc-10, D2). Bei einem Fehler bricht das Tool mit allen gefundenen Fehlern ab und schreibt nichts; eine vorhandene Zieldatei bleibt unverändert.
2. **Version.** `--version` ist die Lexikon-Version (doc-3 E7) und Pflicht. Sie muss größer sein als die Version der vorhandenen Zieldatei. Jede Datei, die auf ein Gerät kommt, bekommt so eine eigene Nummer.
3. **Tabellen anlegen.** Das Tool liest das exportierte Room-Schema mit der höchsten Version aus `app/schemas/de.dtonal.sprachgarten.core.data.lexicon.LexiconDatabase/` und führt dessen `CREATE`-Anweisungen und `setupQueries` aus. `PRAGMA user_version` wird die Schemaversion. Passen die Spalten des Schemas nicht zu den Spalten, die das Tool füllt (`ROW_COLUMNS` in `lexicon_tools/database.py`), bricht es ab: Dann muss das Tool im selben PR wie die Schemaänderung angepasst werden.
4. **Füllen.**
   - In `entry` kommen nur `enriched`-Einträge, `raw`-Einträge werden übersprungen und gezählt (doc-7 F3).
   - Veraltete Einträge kommen nur als ID mit `replacedBy` in `deprecated_entry`.
   - Listen werden als JSON-Arrays gespeichert (`[]` wenn leer), Beispielsätze mit ihrer Position ab 0, `sources` je Sprache in `lexicon_source` (für SG-32).
   - Synonyme, die auf einen noch nicht angereicherten Eintrag zeigen, fehlen in der App-Datei; das Tool meldet sie als Warnung.
   - Grammatik-Einheiten kommen nur mit Karte im Stand `reviewed` in `grammar_unit` (Spalte `core` = 1 für den Grundvorrat aus `coreUnits`), mit Karte, Kartenbeispielen und Sätzen je Einheit; veraltete Einheiten in `deprecated_unit`, Formtabellen angereicherter Einträge in `form_cell` (erzeugt aus `inflection`, Abschnitt „Formtabellen und Gegenprüfung“), die Kennzeichnung je Beispielsatz in `example.units`.
5. **Schreiben.** Die Datei entsteht als `.tmp` daneben und ersetzt die Zieldatei erst, wenn alles geschrieben ist. Sie hat kein `-wal` oder `-journal`, wie Room es für eine mitgelieferte Datenbank erwartet.

**In die App bringen:** Ins Repo kommt nur die Datei aus dem Testlexikon. Ein frischer Klon, jeder Worktree und die CI bauen damit eine lauffähige App mit wenigen Testwörtern. Für das echte Lexikon trägt der Entwickler den Asset-Ordner der privaten Ablage mit absolutem Pfad in `local.properties` ein:

```
sprachgarten.lexiconAssets=D\:/…/Sprachgarten-lexikon/app-assets
```

Dann nimmt der Build (Debug und Release) diese Datei statt des Testlexikons. `local.properties` wird nicht committet und beim Anlegen eines Worktrees mitkopiert, deshalb der absolute Pfad. Fehlt die Datei unter dem Pfad, bricht der Build mit einer Meldung ab. Nach jedem Bau des echten Lexikons die Sicherung aktualisieren (Abschnitt „Sicherung“), `app-assets/` wird mitgesichert.

**Testlexikon:** `testlexicon/` enthält selbst geschriebene Einträge beider Sprachen (Stand `enriched`, `raw` und `deprecated`, feste Wendungen mit und ohne Lückensatz, Artikel-Ausnahme, zwei Genera, Synonyme, Hinweise), für Spanisch mit Kennzeichnung und Formangaben, eine Grammatik-Datei mit Einheiten jeder Leiter und einer Karte im Stand `draft`. Die Formtabellen erzeugt das Bautool aus `inflection`. Ränge und Niveaustufen sind ausgedacht. Die spanische Datei hat eine Quellenangabe, die schwedische bewusst keine (SG-32). Nach einer Änderung am Testlexikon oder am Room-Schema die Datei mit höherer `--version` neu bauen und mitcommitten; ein Test prüft, dass sie zum Testlexikon passt.

**Tests des Vertrags (doc-3 E8):**

- `tests/test_database.py` gleicht die erzeugte Datei mit dem exportierten Room-Schema ab (Tabellen, Spalten, Typen, `NOT NULL`, Schlüssel, Indizes, Schemaversion, Identity-Hash).
- `TestLexiconAssetTest` (Unit-Test der App) öffnet die Datei aus `app/testlexicon-assets/` mit Room. Room prüft dabei den Identity-Hash gegen das kompilierte Schema.
- `LexiconAssetInstrumentedTest` öffnet im Emulator das Asset der APK, auch wenn es das echte Lexikon ist: `./gradlew connectedDebugAndroidTest`.

## Formtabellen und Gegenprüfung

Formtabellen und die Prüfung der Kennzeichnung laufen für Sprachen mit Katalog und Formregeln, derzeit Spanisch (doc-11 G12, G15, SG-58).

**Im Bautool:** `build_db.py` erzeugt die Formtabellen aller `enriched`-Einträge aus `inflection` (`lexicon_tools/es_forms.py`) und schreibt sie in `form_cell`. Eine Datei `<sprache>.forms.json` liest es nicht mehr. Es bricht ab bei:

- **P12:** unbekanntes Muster, Form in `forms`, die kein Muster erklärt, Muster, das sich in keiner Form zeigt, Form aus mehreren Wörtern.
- **P11:** Fehler bei strengen Einheiten (doc-11 G12.2) in Beispielsätzen, Kartenbeispielen und Sätzen je Einheit (`lexicon_tools/es_unitcheck.py`).
- **P11, erlaubte Einheiten (doc-11 G10.3):** Kartenbeispiel oder Satz je Einheit mit einer Einheit außerhalb von Einheit, Voraussetzungen und Grundvorrat (`coreUnits` im Katalog), bei Sätzen je Einheit auch außerhalb der früheren Einheiten; weniger als 5 Sätze je Einheit, die nur Einheit, Voraussetzungen und Grundvorrat voraussetzen.

Warnungen von P11 nennt das Bautool nur als Anzahl.

**Bericht:**

```
python tools/lexicon/check_units.py --data-dir ../Sprachgarten-lexikon [--forms-out <datei>]
python tools/lexicon/check_units.py --test-lexicon [--jehle <csv>]
```

Mit `--data-dir` schreibt das Skript den Bericht nach `lexicon/<sprache>.units-report.txt` in der privaten Ablage, weil er Sätze zitiert. Er enthält P12, alle P11-Fehler und -Warnungen für die Stichprobe von Hand und den Abgleich P13: Die Verbtabellen werden mit `sources/jehle_verb_database.csv` verglichen, Abweichungen sind Warnungen, Verben, die dort fehlen, stehen in einer eigenen Liste. Die Datenbank lädt `fetch_sources.py` (Lizenz und Prüfsumme in doc-6 Q6, `sources/QUELLEN.md`). Sie bleibt in der privaten Ablage und wird mit ihr gesichert (Abschnitt „Sicherung“); ins Repo oder in die App kommt nichts aus ihr. Am Ende steht die Abdeckung (doc-11 G5): Sätze je Einheit und Anteil der Sätze, die nach den ersten n Einheiten der Progression nutzbar sind; diese Zahlen enthalten keine Sätze und dürfen in doc-11. `--forms-out` schreibt die erzeugten Tabellen zur Ansicht im Format von `form-tables-v1.schema.json`. Exit-Code 1 bei Fehlern.

**Muster** (`inflection.patterns`, doc-7 F10):

| Muster | Formenklassen | Bedeutung |
|---|---|---|
| `stamm-ie` | ar, er, ir | e → ie im betonten Stamm (*pienso*) |
| `stamm-ue` | ar, er, ir | o → ue, u → ue im betonten Stamm (*duermo, juego*) |
| `stamm-i` | ir | e → i im betonten Stamm (*pido*) |
| `akzent-iu` | ar, er, ir | betontes i oder u des Stamms bekommt einen Akzent (*envío, actúo*) |
| `yo-unreg` | ar, er, ir | unregelmäßige yo-Form, `forms` nennt `pres.1sg` |
| `praes-unreg` | ar, er, ir | weitere unregelmäßige Präsensformen |
| `indef-unreg` | ar, er, ir | unregelmäßiges Indefinido; aus einem starken Stamm in `indef.1sg` (*tuve*) folgen die übrigen Formen |
| `impf-unreg` | ar, er, ir | unregelmäßiges Imperfecto |
| `part-unreg` | ar, er, ir | unregelmäßiges Partizip, auch im Perfecto |
| `ger-unreg` | ar, er, ir | unregelmäßiges Gerundium |
| `imp-unreg` | ar, er, ir | unregelmäßiger Imperativ |
| `plural-unreg` | noun | unregelmäßiger Plural |
| `nur-plural` | noun | nur Plural (*gafas*), das Lemma ist der Plural |
| `ohne-plural` | noun | kein Plural (*salud*) |
| `fem-a` | adjective, determiner | Femininum auf -a nach Konsonant (*español, española*) |
| `unveraenderlich` | adjective, determiner | eine Form für alle Zellen (*gratis*) |
| `adj-unreg` | adjective, determiner | unregelmäßige Formen (*esta, aquella*) |

Regelmäßiges, auch Schreibregeln (*busqué, cojo, leyó, construyo*), bildet das Werkzeug selbst. Reflexive Verben tragen das Pronomen in den finiten Zellen und haben keine Imperativ-Zellen.

## Karten und Sätze je Einheit

`units_batch.py` stellt die Einführungskarten und die Sätze je Einheit der Grammatik-Datei her (doc-11 G10.3, SG-60), eine Anfrage je Einheit über die Batch-API. Wer was ausführt, gilt wie bei der Anreicherung: `submit` und `collect` nur der Entwickler mit dem Key in einem eigenen Terminal, alles andere auch Claude Code.

```
python tools/lexicon/units_batch.py prepare --data-dir ../Sprachgarten-lexikon --language es
python tools/lexicon/units_batch.py submit  --data-dir ../Sprachgarten-lexikon --language es --kind make [--dry-run]
python tools/lexicon/units_batch.py collect --data-dir ../Sprachgarten-lexikon --language es
python tools/lexicon/units_batch.py submit  --data-dir ../Sprachgarten-lexikon --language es --kind review [--dry-run]
python tools/lexicon/units_batch.py collect --data-dir ../Sprachgarten-lexikon --language es
python tools/lexicon/units_batch.py check   --data-dir ../Sprachgarten-lexikon --language es
python tools/lexicon/units_batch.py merge   --data-dir ../Sprachgarten-lexikon --language es
python tools/lexicon/units_batch.py status  --data-dir ../Sprachgarten-lexikon --language es
```

1. `prepare` schreibt für jede aktive Einheit des Katalogs die Eingabe `units/<sprache>/<einheit>.input.json`: Einheit mit Beispiel aus doc-11 G3, alle Voraussetzungen, die erlaubten Einheiten für Karte und Sätze, Wörter des Startpakets mit ihren Formen der Einheit (aus den Formtabellen) und die festen Wendungen. Eine vorhandene Eingabe bleibt, außer mit `--redo`.
2. `submit --kind make` schickt alle offenen Einheiten ab. Der Prompt besteht aus `units/anweisung.md`, dem Abschnitt „Kennzeichnung und Formangaben“ der Anreicherungs-Anweisung, dem Schema der Grammatik-Datei, dem Katalog, den Abschnitten G1, G3, G9 bis G12 aus doc-11, der Wortliste des Startpakets und `units/funktionswoerter.<sprache>.txt`; er ist für alle Einheiten gleich und wird zwischengespeichert. `--units` wählt einzelne Einheiten, `--limit` begrenzt die Zahl, `--redo` stellt schon hergestellte Einheiten neu her.
3. `collect` speichert jede Antwort als `<einheit>.make.response.md`. Besteht der Eintrag das Schema, wird er `<einheit>.output.json` (Karte immer `draft`), der Bericht des Modells `<einheit>.notes.md` und das Ergebnis der automatischen Prüfung `<einheit>.check.txt`. Sonst bleibt die Einheit offen.
4. `submit --kind review` schickt die hergestellten Einheiten mit ihrer Eingabe in die zweite Prüfrunde nach `units/pruefung.md`. `collect` übernimmt die Korrekturen, wenn sie keine neuen Prüffehler verursachen; Ergebnis in `<einheit>.review.json` und am Ende von `<einheit>.notes.md`.
5. Prüffehler werden in `<einheit>.output.json` von Hand behoben oder die Einheit wird mit `--redo` neu hergestellt; `check` prüft erneut.
6. `merge` übernimmt jede geprüfte Einheit ohne Prüffehler in `grammar/<sprache>.json`, die Karte als `draft`. Einheiten, deren Karte dort schon `reviewed` ist, bleiben unverändert (außer mit `--replace-reviewed`). `--without-review` übernimmt auch Einheiten ohne zweite Prüfrunde.
7. Der Entwickler liest jede Karte und eine Stichprobe der Sätze und setzt in `grammar/<sprache>.json` den Stand der Karte auf `reviewed` (doc-11 G10.3 Punkt 5 und 6). Erst dann kommt die Einheit in die App, und erst dann sind Verstöße gegen G10.3 Fehler des Baus.
8. `check_units.py` für den vollständigen Bericht, danach Sicherung aktualisieren.

**Automatische Prüfung** (doc-11 G10.3 Punkt 4) in `lexicon_tools/unitmake.py`:

| Prüfung | Schwere |
|---|---|
| Schema, Regeln der Grammatik-Datei je Leiter (P15), Stand `draft` | Fehler |
| Regel höchstens 3 Sätze, Tabellenzeilen so lang wie die Kopfzeile | Fehler |
| 15 bis 20 Sätze (weniger: Fehler, mehr: Warnung), kein Satz doppelt | Fehler bzw. Warnung |
| Kennzeichnung (P11) und erlaubte Einheiten mit mindestens 5 Grundsätzen (G10.3), auch bei `draft` | Fehler wie im Bau bei `reviewed` |
| Satzbau: falsche Varianten vorhanden und nicht zugleich richtig, andere Reihenfolgen aus denselben Wörtern | Fehler |
| Regel länger als etwa 60 Wörter, Auszeichnungszeichen, mehr als 4 Spalten, weniger als 7 Grundsätze | Warnung |
| Satz länger als 10 Wörter (Nebensatz-Einheiten 12), Wörter außerhalb von Startpaket und Funktionswörtern | Warnung |
| markierte Form keine Form der Einheit in den Formtabellen (Ausnahme: Artikel bei `es.nomen.genus-artikel`), Kontrastform keine Form desselben Worts, nicht genau 2 falsche Varianten, keine Variante mit zusätzlichem Wort | Warnung |

`status` zeigt den Stand jeder Einheit (`new`, `open`, `making`, `made`, `reviewing`, `reviewed`, `merged`), die Zahl der geprüften Karten in der Grammatik-Datei und wie bei der Anreicherung je Batch Modell, effort, Tokens und Kosten; Tokens und Kosten je Einheit stehen in `units/<sprache>/batches.json`. Eine Einheit bleibt `merged`, wenn der Entwickler in der Grammatik-Datei nur den Stand der Karte ändert.

## Tests

```
python -m unittest discover -s tools/lexicon
```

Die Tests nutzen selbst geschriebene Testdaten unter `tests/fixtures/`, die nur den Aufbau von ELELex und Kelly nachbilden. Sie prüfen außerdem, dass die Kurationsdateien und die Beispiele aus `examples/` gültig sind. Die CI führt sie bei jedem PR aus.

## Stand der Rohlisten (SG-10.3)

| | Spanisch | Schwedisch |
|---|---|---|
| Einträge aus der Quelle | 2000 | 2000 |
| davon feste Wendungen | 0 | 53 |
| kuratierte Ergänzungen | 164 (126 Wendungen, 35 Zahlwörter, 3 Wörter) | 142 (90 Wendungen, 36 Zahlwörter, 16 Wörter) |
| Einträge gesamt | 2164 | 2142 |
| Streichungen per Kuration | 30 | 43 |

**Bekannte Grenzen, zu beachten in SG-10.4:**

- Das Genus aus ELELex ist verrauscht. Nomen mit zwei Formen (*amigo/amiga*) haben zwei Genera, einzelne Fehltags bleiben möglich. Für `enriched`-Einträge ist das Genus Pflicht und wird bei der Anreicherung geprüft.
- Die Wortart einzelner Einträge ist falsch getaggt (z. B. *eso* als Determinativ). Eine Korrektur in SG-10.4 behält die ID.
- Kelly stammt aus einem Webkorpus von etwa 2010. Politik- und Blogwortschatz (*riksdag*, *blogg*) steht weiter oben als in einem Lehrwerk.
- Die Ränge der Ergänzungen sind Schätzungen.
- Der Neuaufbau erkennt einen Eintrag nur an Art, Lemma und Wortart (oder einer reinen Wortart-Änderung). Wird in SG-10.4 die Schreibweise eines Lemmas korrigiert (*video* → *vídeo*) oder ein Eintrag aufgeteilt (doc-7 F4 Regeln 2 und 3), würde ein erneuter Lauf von `build_raw.py` eine neue ID vergeben bzw. nur einen der Einträge aktualisieren. Vor einem Neuaufbau nach SG-10.4 muss die Zuordnung deshalb erweitert werden, z. B. über eine Zuordnungstabelle in der Kuration.
