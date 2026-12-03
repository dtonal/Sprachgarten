# Lexikon-Werkzeuge

Werkzeuge für die Lexikon-Aufbereitung außerhalb der App (SG-10). Das Austauschformat beschreibt doc-7, die Quellen und Lizenzen doc-6.

| Pfad | Inhalt |
|---|---|
| `schema/`, `examples/` | Austauschformat Version 1 mit handgeschriebenen Beispielen (SG-10.2) |
| `fetch_sources.py` | lädt die Quelldateien in die private Ablage |
| `build_raw.py` | baut die Rohlisten (SG-10.3) |
| `lexicon_tools/` | Einlesen der Quellen, Filter, Ranking, ID-Vergabe, Prüfung |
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
```

Den Ordner geben beide Skripte mit `--data-dir` oder über die Umgebungsvariable `SPRACHGARTEN_LEXICON_DIR` an. Wo der Ordner gesichert wird, entscheidet SG-10.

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
