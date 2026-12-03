# Lexikon-Werkzeuge

Werkzeuge für die Lexikon-Aufbereitung außerhalb der App (SG-10). Das Austauschformat beschreibt doc-7, die Quellen und Lizenzen doc-6.

| Pfad | Inhalt |
|---|---|
| `schema/`, `examples/` | Austauschformat Version 1 mit handgeschriebenen Beispielen (SG-10.2) |
| `fetch_sources.py` | lädt die Quelldateien in die private Ablage |
| `backup.py`, `LIZENZEN.md` | Sicherung der privaten Ablage mit Lizenzangaben (SG-10.6) |
| `build_raw.py` | baut die Rohlisten (SG-10.3) |
| `lexicon_tools/` | Einlesen der Quellen, Filter, Ranking, ID-Vergabe, Prüfung |
| `enrich.py`, `enrichment/anweisung.md` | Anreicherung in Paketen und Arbeitsanweisung dafür (SG-10.4) |
| `curation/es.tsv`, `curation/sv.tsv` | kuratierte Streichungen, Hinweise und Ergänzungen pro Sprache |
| `tests/` | Unit-Tests mit selbst geschriebenen Testdaten |

## Einrichtung

Python 3.10 oder neuer. Für die Prüfung gegen das JSON Schema wird `jsonschema` gebraucht, am besten in einer virtuellen Umgebung außerhalb des Repos:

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
    QUELLEN.md          Lizenzen und Zitate, von fetch_sources.py geschrieben
  lexicon/
    es.json, sv.json    Rohlisten im Austauschformat
    es.report.txt, sv.report.txt   Bericht des letzten Laufs
  LIZENZEN.md           Lizenzen aller Daten, von backup.py aus dem Repo kopiert
  backups/              Sicherungsarchive, wird selbst nicht mitgesichert
```

Den Ordner geben die Skripte mit `--data-dir` oder über die Umgebungsvariable `SPRACHGARTEN_LEXICON_DIR` an. Gesichert wird er in Google Drive (doc-6 Q5, Abschnitt „Sicherung“ unten).

## Sicherung

Die private Ablage wird in Google Drive gesichert, im Ordner `Sprachgarten-Lexikon-Sicherung` des Entwicklers (doc-6 Q5). Ordner und Archive sind nur für den Besitzer freigegeben. Gesichert wird nach jeder Änderung an den Lexikon-Daten, also nach jedem Lauf von `fetch_sources.py` oder `build_raw.py` und nach jedem Schritt der Anreicherung (SG-10.4). Spätestens vor dem Merge des PRs, der die Änderung bringt, muss die neue Sicherung in Drive liegen.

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

## Neuaufbau und stabile IDs

Liegt schon eine Datei `lexicon/<sprache>.json` vor, liest `build_raw.py` sie zuerst und hält die Regeln aus doc-7 F4 ein:

- Ein Eintrag mit gleicher Art, gleichem Lemma und gleicher Wortart behält seine ID. Hat sich nur die Wortart geändert und gibt es genau einen passenden Eintrag, bleibt die ID ebenfalls.
- `raw`-Einträge werden neu aufgebaut. Angereicherte Einträge (SG-10.4) behalten ihren Inhalt und bekommen nur Rang und Niveaustufe neu.
- Einträge, die nicht mehr in der Liste stehen, werden `deprecated`, nie gelöscht.
- Neue Einträge bekommen die nächste freie Nummer. Ein veralteter Eintrag wird nicht wieder aktiv, sondern bekommt eine neue ID.

Beim ersten Bau werden die IDs in Rangfolge vergeben. Sie sagen trotzdem nichts über die Häufigkeit aus.

## Anreicherung

Die Rohlisten bekommen Übersetzungen, Genus, Hinweise und Beispielsätze in Paketen (SG-10.4). Claude erledigt das in Claude Code nach der Arbeitsanweisung `enrichment/anweisung.md`, ohne KI-API (doc-3 E15). `enrich.py` schneidet die Pakete, prüft das Ergebnis und übernimmt es:

```
python tools/lexicon/enrich.py next   --data-dir ../Sprachgarten-lexikon --language es        # nächstes Paket
python tools/lexicon/enrich.py check  --data-dir ../Sprachgarten-lexikon --language es --package 1
python tools/lexicon/enrich.py merge  --data-dir ../Sprachgarten-lexikon --language es --package 1
python tools/lexicon/enrich.py status --data-dir ../Sprachgarten-lexikon --language es        # Stand und Gesamtprüfung
```

Ablauf je Paket:

1. `next` schreibt `enrichment/<sprache>/package-NNN.input.json` in die private Ablage: die 50 häufigsten Einträge im Stand `raw`, nach Rang und ID. Solange ein Paket nicht übernommen ist, legt `next` kein neues an.
2. Claude liest die Arbeitsanweisung und schreibt `package-NNN.output.json` mit denselben Einträgen im Stand `enriched` (oder `deprecated`) und einen Bericht `package-NNN.notes.md`.
3. `check` prüft das Ergebnis. **Fehler** (verhindern die Übernahme): Schema und Pflichtfelder für `enriched`, NFC (P5), jeder Eintrag des Pakets genau einmal, keine fremden Einträge, `id`, `kind`, `lemma`, `rank` und `level` unverändert, keine `synonyms` im Paket, `replacedBy` zeigt auf einen aktiven Eintrag (P4). **Warnungen** (werden einzeln angesehen): geänderte Wortart oder geändertes Genus, Nomen ohne deutschen Artikel in der Hauptbedeutung, Satz länger als 10 Wörter, Klammern in der Übersetzung, Markierung ohne Lücke, markierte Form passt nicht zum Lemma (meist unregelmäßige Formen), Wort mit mehreren markierten Wörtern, Wendung nicht ganz markiert, `otherForms` wiederholt die markierte Form.
4. `merge` prüft erneut, schreibt die Einträge in `lexicon/<sprache>.json`, prüft die ganze Datei gegen das Schema und vermerkt das Paket in `enrichment/<sprache>/log.tsv`.
5. Sicherung aktualisieren (Abschnitt „Sicherung“).

`status` führt die Gesamtprüfung über alle angereicherten Einträge aus: P7 (Hauptbedeutung plus Hinweis eindeutig) und P8 (Einträge derselben Wortart mit überschneidender deutscher Bedeutung, die keine Synonyme sind). Wörter verschiedener Wortarten mit gleicher deutscher Übersetzung (*ser* und *su*, beide „sein“) zählen für P8 nicht als Überschneidung. Synonyme werden erst nach allen Paketen gesetzt, weil sie über Paketgrenzen reichen.

Die Paketdateien und das Protokoll liegen in der privaten Ablage, weil sie Lexikon-Inhalte enthalten:

```
Sprachgarten-lexikon/
  enrichment/
    es/, sv/
      package-001.input.json, package-001.output.json, package-001.notes.md
      log.tsv           übernommene Pakete mit Datum und Zahl der Warnungen
```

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
