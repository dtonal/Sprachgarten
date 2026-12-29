---
id: doc-7
title: Sprachgarten – Austauschformat für Lexikon-Daten
type: specification
created_date: '2026-12-03T12:00:00Z'
tags:
  - konzept
  - lexikon
---
# Sprachgarten – Austauschformat für Lexikon-Daten

*Ergebnis von SG-10.2 · Grundlage: doc-2, doc-3 (E7, E8, E14, E15), doc-4 (R13), doc-6 · Status: entschieden (03.12.2026), Formatversion 1, P2 um zurückgestufte Einträge ergänzt mit SG-52 (17.12.2026); Formatversion 2 festgelegt mit SG-48 und umgesetzt mit SG-57 (18.12.2026, F10)*

<!-- INDEX:BEGIN -->
**Index** (Abschnitte mit Kurzinhalt; bei Widerspruch gilt der Abschnitt; geprüft von `tools/docs/check_index.py`)

- **F1** Dateiaufbau — eine JSON-Datei je Sprache in NFC mit `formatVersion`, `language`, `variant`, `sources`, `entries`
- **F2** Felder eines Eintrags — alle Felder mit Typ und Regel aus doc-4; unbekannte Felder verboten
- **F3** Bearbeitungsstände und Pflichtfelder — `raw`, `enriched`, `deprecated` und ihre Pflichtfelder; nur `enriched` kommt in die App
- **F4** Stabile Eintrags-IDs — `es-000123`, fortlaufend vergeben, nie wiederverwendet; Regeln für Ändern, Aufteilen, Zusammenführen
- **F5** Lemma und Schreibweisen — Grundformen je Wortart und für Wendungen
- **F6** Beispielsätze und Markierung des Zielworts — `text` mit genau einer Markierung `[[…]]`, `translation`, `otherForms`, `units`
- **F7** Versionierung — ganzzahlige Formatversion, ein Schema je Version, Lexikon-Version entsteht beim Bauen
- **F8** Prüfregeln außerhalb des Schemas — P1 bis P9 im Bautool, Fehler oder Warnung
- **F9** Ablage — Schema und Beispiele im Repo, echte Lexikon- und Grammatik-Dateien in der privaten Ablage
- **F10** Formatversion 2 (festgelegt mit SG-48, umgesetzt mit SG-57) — `units` und `inflection`, Katalog-, Grammatik- und Formtabellen-Dateien, P10 bis P15, Übergang, Lexikon-DB
- Beispiele — Auszüge aus den Beispieldateien unter `tools/lexicon/examples/`
- Abbildung der Anforderungen aus doc-4 R13 — welches Feld welche Anforderung aus doc-4 R13 erfüllt
- Änderungen — Änderungen am Format je Version und Task
<!-- INDEX:END -->

Das Austauschformat ist die Schnittstelle zwischen der Lexikon-Aufbereitung außerhalb der App (SG-10.3, SG-10.4) und dem Tool, das daraus die SQLite-Datei für die App baut (SG-10.5, doc-3 E8). Die App liest kein JSON. Wie die App das Lexikon intern speichert (Room-Schema, SG-20), regelt dieses Dokument nicht.

Aktuell ist die Formatversion 2 (F10). Zum Format gehören diese Dateien im Repository:

| Datei | Inhalt |
|---|---|
| `tools/lexicon/schema/lexicon-format-v2.schema.json` | maschinenlesbares JSON Schema (Draft 2020-12) der Lexikon-Datei, verbindlich für Aufbau und Pflichtfelder |
| `tools/lexicon/schema/lexicon-format-v1.schema.json` | Schema der Version 1; bleibt liegen (F7), das Bautool baut sie nicht mehr |
| `tools/lexicon/schema/grammar-catalog-v1.schema.json` | Schema der Katalog-Datei (F10 Punkt 2) |
| `tools/lexicon/schema/grammar-v1.schema.json` | Schema der Grammatik-Datei (F10 Punkt 3) |
| `tools/lexicon/schema/form-tables-v1.schema.json` | Schema der Formtabellen (F10 Punkt 4) |
| `tools/lexicon/grammar/es.catalog.json` | Katalog der spanischen Einheiten nach doc-11 G3 |
| `tools/lexicon/examples/es.example.json` | handgeschriebenes Beispiel Spanisch, 10 Einträge |
| `tools/lexicon/examples/sv.example.json` | handgeschriebenes Beispiel Schwedisch, 7 Einträge |

Bei Widersprüchen zwischen diesem Dokument und dem Schema gilt das Schema. Was ein Schema nicht prüfen kann, steht in F8 und F10 und wird vom Bautool (`tools/lexicon/build_db.py`) geprüft.

---

## F1 – Dateiaufbau

**Entscheidung:** Eine JSON-Datei pro Sprache, UTF-8, alle Texte in Unicode-Normalform NFC. Beide Sprachen haben denselben Aufbau. Sprachspezifisches steht in Feldern, deren erlaubte Werte von der Sprache der Datei abhängen (Genus, ID-Präfix).

```json
{
  "formatVersion": 2,
  "language": "es",
  "variant": "es-ES",
  "note": "…",
  "sources": [ { "name": "ELELex", "license": "CC BY-NC-SA 4.0", "url": "…", "citation": "…" } ],
  "entries": [ … ]
}
```

| Feld | Pflicht | Bedeutung |
|---|---|---|
| `formatVersion` | ja | Version dieses Formats, derzeit `2` (F7) |
| `language` | ja | `es` oder `sv` |
| `variant` | ja | Sprachvariante nach doc-3 E14: `es-ES` bzw. `sv-SE`, muss zur Sprache passen |
| `note` | nein | freie Anmerkung zur Datei |
| `sources` | nein | Quellenangaben (Name, Lizenz, URL, Zitat). Pflicht nach den Lizenzen aus doc-6, sobald die Datei Daten aus Kelly oder ELELex enthält; das Tool aus SG-10.5 übernimmt sie in die App |
| `entries` | ja | Liste der Einträge (F2) |

Die Reihenfolge der Einträge hat keine Bedeutung. Empfohlen ist die Sortierung nach ID, weil dann neue Einträge am Ende stehen und Diffs klein bleiben.

**Begründung:** Eine Datei pro Sprache passt zur Aufbereitung, die pro Sprache läuft, und zu den unterschiedlichen Quellen und Lizenzen (doc-6). JSON ist lesbar, versionierbar und für das LLM einfach zu erzeugen (doc-3 E8, E15).

## F2 – Felder eines Eintrags

Ein Eintrag ist ein Wort oder eine feste Wendung (doc-1 Abschnitt 6, doc-4 R10). Jedes Feld hat genau eine Bedeutung. Unbekannte Felder sind verboten, damit Tippfehler in Feldnamen (z. B. bei LLM-Ausgaben) sofort auffallen.

| Feld | Typ | Bedeutung | Regel aus doc-4 |
|---|---|---|---|
| `id` | Text | stabile Eintrags-ID, z. B. `es-000123` (F4) | E7 |
| `status` | `raw`, `enriched`, `deprecated` | Bearbeitungsstand (F3) | – |
| `replacedBy` | ID | nur bei `deprecated`: Eintrag, der diesen ersetzt | – |
| `kind` | `word`, `phrase` | Wort oder feste Wendung | R13.1 |
| `lemma` | Text | Grundform in der Zielsprache (F5) | R7 |
| `pos` | Wortart | nur bei `word`, verboten bei `phrase`: `noun`, `verb`, `adjective`, `adverb`, `pronoun`, `determiner`, `preposition`, `conjunction`, `interjection`, `numeral`, `particle` | R13.1, R9 |
| `rank` | Ganzzahl ≥ 1 | Häufigkeitsrang, 1 = am häufigsten; auch für Wendungen. Gleiche Ränge sind erlaubt | R13.8, R9 |
| `gender` | Liste, 1–2 Werte | nur bei Nomen. Spanisch `masculine`, `feminine`; Schwedisch `common` (utrum, *en*), `neuter` (neutrum, *ett*). Zwei Werte bei Nomen mit beiden Genera (*el/la estudiante*) | R13.6, R7.2 |
| `articles` | Liste von Texten | nur bei Nomen, nur für Ausnahmen: ersetzt die Artikel, die das Sprachmodul aus dem Genus ableitet. Der erste ist der Anzeigeartikel. Beispiel *agua*: `["el", "un"]` | R13.6, R7.2 |
| `meanings` | Liste von Texten | deutsche Bedeutungen, die erste ist die Hauptbedeutung. Nomen mit deutschem Artikel (*das Haus*) | R13.2 |
| `hint` | Text | Hinweis zur Abgrenzung, wird in Stufe 3 mit der Hauptbedeutung angezeigt (*Adverb*). Pflicht, wenn die Hauptbedeutung in der Sprache nicht eindeutig ist (F8, Prüfung in SG-10.4) | R13.3, R7.3 |
| `alternatives` | Liste von Texten | weitere Schreibweisen des Lemmas, gelten in Stufe 3 als richtig (*video* zu *vídeo*) | R13.4, R7.1 |
| `synonyms` | Liste von IDs | Einträge derselben Datei mit überschneidender Bedeutung | R13.5, R7.3 |
| `examples` | Liste | Beispielsätze (F6) | R13.7, R8 |
| `level` | `A1` … `C2` | Niveaustufe, optional (später: Auswahl nach Niveau) | – |
| `tags` | Liste von Texten | Themen, optional (später: Themenauswahl). Kleinbuchstaben, Wörter mit Bindestrich (`essen-trinken`) | – |
| `usageNote` | Text | Zusatzinfo für die Anzeige, z. B. zur Sprachvariante: *In Lateinamerika meist: el carro* (doc-3 E14, doc-6 Q2) | – |
| `inflection` | Objekt | Angaben, aus denen das Werkzeug die Formtabelle erzeugt; nur bei Verben, Nomen, Adjektiven, Begleitern und Pronomen (F10) | doc-11 G15 |

Alle Texte sind nicht leer und haben keine Leerzeichen am Anfang oder Ende. Listen enthalten keine doppelten Werte.

**Nicht im Format:** Anzeigeform und Text für die Sprachausgabe (*la casa*, *ett hus*) entstehen im Sprachmodul aus Lemma, Genus und Artikeln (doc-4 R6.4). Das Lexikon speichert sie nicht doppelt.

## F3 – Bearbeitungsstände und Pflichtfelder

Ein Eintrag durchläuft die Aufbereitung in Ständen. Das Feld `status` legt fest, welche Felder Pflicht sind. So kann die Rohliste aus SG-10.3 schon im Austauschformat vorliegen, bevor SG-10.4 Übersetzungen und Sätze ergänzt.

| Feld | `raw` (SG-10.3) | `enriched` (SG-10.4) | `deprecated` |
|---|---|---|---|
| `id`, `status` | Pflicht | Pflicht | Pflicht |
| `kind`, `lemma`, `rank` | Pflicht | Pflicht | optional |
| `pos` | Pflicht bei `word` | Pflicht bei `word` | optional |
| `gender` | optional | Pflicht bei Nomen | optional |
| `meanings` | optional | Pflicht | optional |
| `examples` | optional | Pflicht; bei `word` mindestens ein Satz, bei `phrase` darf die Liste leer sein | optional |
| `replacedBy` | verboten | verboten | optional |
| `units` je Satz, `inflection` | optional | Pflicht im Bautool bei Sprachen mit Katalog (F10) | optional |
| alle übrigen | optional | optional | optional |

- `raw`: Lemma mit Wortart und Häufigkeitsrang aus der Quelle, sonst nur, was die Quelle schon liefert (z. B. Genus aus Kelly, Niveaustufe aus ELELex).
- `enriched`: vollständig für die App. Nur solche Einträge baut das Tool aus SG-10.5 in die App-Datei ein; `raw`-Einträge überspringt es mit einer Meldung.
- Leere Satzliste bei Wendungen: Wendungen, die selbst ein ganzer Satz sind (*¿qué tal?*, *hur mår du?*), haben keinen brauchbaren Lückensatz (doc-4 R10). Ihre Endstufe ist 3.
- Ob ein `enriched`-Eintrag in der Stichprobe geprüft wurde, hält SG-10.4 außerhalb des Formats fest. Ein eigener Stand dafür lässt sich mit einer neuen Formatversion ergänzen (F7).

## F4 – Stabile Eintrags-IDs

Die Lerner-DB verweist nur über diese ID auf das Lexikon (doc-3 E7). Wer ein Wort gelernt hat, behält seinen Lernstand über alle Lexikon-Versionen, solange die ID bleibt.

**Aufbau:** Sprachcode, Bindestrich, sechsstellige Nummer: `es-000123`, `sv-000045`. Das Präfix muss zur Sprache der Datei passen. Die ID sagt nichts über den Inhalt aus.

**Regeln (Entscheidung des Entwicklers):**

1. **Vergabe:** Ein neuer Eintrag bekommt die nächste freie Nummer seiner Sprache: höchste Nummer in der Datei plus eins, veraltete Einträge eingeschlossen. Die Nummern sagen nichts über Häufigkeit oder Reihenfolge; Lücken sind erlaubt. Die ID wird vergeben, sobald der Eintrag zum ersten Mal in der Datei steht (in der Regel mit der Rohliste aus SG-10.3), und nie von Hand gewählt.
2. **Änderung:** Die ID bleibt, solange es um dasselbe Lernziel geht. Faustregel: Wer den alten Eintrag konnte, kann auch den korrigierten. Das gilt für korrigierte Schreibweise (*video* → *vídeo*), Wortart, Genus, Bedeutungen, Sätze, Rang, Tags und Hinweise.
3. **Aufteilen:** Stellt sich heraus, dass ein Eintrag zwei Lernziele mischt (*banco* als Bank und als Sitzbank), behält der Eintrag seine ID für die Hauptbedeutung, die zweite Bedeutung bekommt einen neuen Eintrag mit neuer ID. Gleiche Lemmata mit gleicher Wortart sind erlaubt und werden über `hint` unterschieden.
4. **Zusammenführen:** Bei doppelten Einträgen bleibt einer bestehen, der andere wird `deprecated` mit `replacedBy` auf den bleibenden.
5. **Entfernen:** Einträge werden nie aus der Datei gelöscht, sondern auf `deprecated` gesetzt. `replacedBy` ist optional und zeigt auf einen aktiven Eintrag, der dasselbe Lernziel abdeckt (z. B. *carro* → *coche*, doc-6 Q2). Die übrigen Felder dürfen stehen bleiben, damit erkennbar bleibt, was der Eintrag war.
6. **Nie wiederverwenden:** Eine einmal vergebene ID bezeichnet für immer denselben Eintrag. Weil veraltete Einträge in der Datei bleiben, zählt Regel 1 sie mit, und eine Nummer kann nicht erneut vergeben werden.
7. **Lernziel geändert:** Ändert eine Korrektur das Lernziel grundsätzlich (falsches Wort erfasst), wird der alte Eintrag `deprecated` und das richtige Wort bekommt eine neue ID. Sonst würde ein gelernter Stand für ein anderes Wort gelten.

**In der App:** Veraltete Einträge werden nie eingeplant. Verweist die Lerner-DB auf eine veraltete oder fehlende ID, wird der Eintrag übersprungen, aber nicht gelöscht (doc-3 E7). Ob der Lernstand bei `replacedBy` übertragen wird, ist im MVP nicht vorgesehen; das Feld macht es später möglich. Ob veraltete Einträge in die App-Datei übernommen werden, entscheidet SG-10.5 bzw. SG-20.

**Begründung:** Eine aus Lemma und Wortart abgeleitete ID wäre lesbar, würde sich aber bei jeder Korrektur ändern und den Lernstand abhängen. Eine UUID wäre stabil, aber in Protokollen, Diffs und Stichproben schlecht lesbar. Die fortlaufende Nummer pro Sprache ist kurz, lesbar und unabhängig vom Inhalt.

## F5 – Lemma und Schreibweisen

- **Nomen:** Singular ohne Artikel (*casa*, *hus*). Nomen, die nur im Plural vorkommen, im Plural mit passenden `articles` (*gafas*: `["las", "unas"]`).
- **Verben:** Infinitiv, im Schwedischen ohne *att* (*prata*). Das optionale *att* bei der Eingabe behandelt das Sprachmodul (doc-4 R6.4). Schwedische Partikelverben sind Wörter mit Leerzeichen im Lemma (*tycka om*, `pos` = `verb`).
- **Adjektive:** Spanisch maskulin Singular (*rápido*), Schwedisch Utrum-Form (*stor*).
- **Wendungen:** Grundform mit Satzzeichen, wie sie gelernt wird (*¿qué tal?*, *tener ganas de*, *hur mår du?*). Satzzeichen werden bei der Bewertung ignoriert (doc-4 R6.1).
- Groß- und Kleinschreibung wie im Wörterbuch; Lemmata beginnen in der Regel klein.

## F6 – Beispielsätze und Markierung des Zielworts

Jeder Beispielsatz ist ein Objekt:

| Feld | Pflicht | Bedeutung |
|---|---|---|
| `text` | ja | Satz in der Zielsprache mit genau einer markierten Stelle `[[…]]` |
| `translation` | ja | deutsche Übersetzung des ganzen Satzes |
| `otherForms` | nein | weitere Formen, die grammatisch und inhaltlich in die Lücke passen und in Stufe 4 als richtig gelten (doc-4 R8.2) |
| `units` | bei `enriched` in Sprachen mit Katalog | Einheiten, die der Satz voraussetzt (F10, doc-11 G11.1) |

**Markierung (Entscheidung des Entwicklers):** Die Stelle des Zielworts steht zwischen doppelten eckigen Klammern, in der Form, die im Satz steht. Die Form ist der markierte Text und wird nicht zusätzlich gespeichert.

```json
{
  "text": "Mañana [[hablo]] con el jefe.",
  "translation": "Morgen spreche ich mit dem Chef.",
  "units": ["es.satz.aussage", "es.praes.ar", "es.nomen.genus-artikel"],
  "otherForms": ["hablaré"]
}
```

Regeln:

1. Genau eine Markierung je Satz, zusammenhängend, ohne Leerzeichen direkt innerhalb der Klammern. Außerhalb der Markierung kommen keine eckigen Klammern vor.
2. Bei Nomen umfasst die Markierung nur das Nomen; ein Artikel im Satz bleibt sichtbar (*El [[agua]] está muy fría.*, doc-4 R8.1). Schwedische Formen mit angehängtem bestimmtem Artikel werden ganz markiert (*[[Huset]] ligger nära sjön.*).
3. Bei Wendungen umfasst die Markierung die ganze Wendung in ihrer Form im Satz (*Hoy [[tengo ganas de]] ir a la playa.*). Lässt sich das Zielwort nicht zusammenhängend markieren (z. B. getrenntes Partikelverb), wird ein anderer Satz gewählt.
4. Die Lückenübung entsteht, indem die App die Markierung durch eine Lücke ersetzt; die Sprachausgabe nutzt den Satz ohne Klammern. Ob ein Satz für Stufe 4 brauchbar ist (markierte Stelle kürzer als der Satz, doc-4 R8.1), entscheidet die App.
5. Hinweise für die Erzeugung der Sätze (einfacher Wortschatz, Lücke eindeutig aus der Übersetzung, Variante `es-ES` mit *vosotros*) stehen in doc-4 R13.9 und doc-6 Q3 und werden in SG-10.4 zu Arbeitsanweisungen.

**Begründung:** Die Markierung im Text ist beim Lesen sichtbar, für das LLM einfach zu erzeugen und mit einer einfachen Regel prüfbar. Zeichen-Offsets wären genauso präzise, aber das LLM verzählt sich leicht, und Fehler fallen beim Lesen nicht auf.

## F7 – Versionierung

- **Formatversion:** `formatVersion` ist eine ganze Zahl. Aktuell ist Version 2 (F10, Grammatik-Einheiten, doc-11). Jede Änderung am Format erhöht sie, auch neue optionale Felder, weil unbekannte Felder verboten sind (F2). Zu jeder Version gibt es ein eigenes Schema (`lexicon-format-v<N>.schema.json`); alte Schemata bleiben liegen. Dieses Dokument beschreibt die aktuelle Version und nennt Änderungen in einem Abschnitt „Änderungen“.
- **Tools:** Das Tool aus SG-10.5 verarbeitet nur Versionen, die es kennt, und bricht bei einer unbekannten Version mit einer klaren Meldung ab.
- **Lexikon-Version:** Die Versionsnummer der Lexikon-DB (doc-3 E7) ist nicht Teil des Austauschformats. Sie entsteht beim Bauen der App-Datei (SG-10.5), weil eine DB beide Sprachen enthält.

## F8 – Prüfregeln außerhalb des Schemas

Das Schema prüft Aufbau, Pflichtfelder je Stand, erlaubte Werte, ID-Format und die Markierung im Satz. Folgendes kann es nicht prüfen; das Bautool prüft es und bricht bei Verstößen ab (Fehler) oder meldet sie (Warnung). Die Regeln P10 bis P15 für die Grammatik-Einheiten stehen in F10.

| Nr. | Regel | Art |
|---|---|---|
| P1 | IDs sind innerhalb der Datei eindeutig | Fehler |
| P2 | Gegenüber der vorigen Version der Datei fehlt keine ID; eine ID, die schon `deprecated` war, wird nicht wieder aktiv (F4). Für die App-Datei (SG-10.5) gilt zusätzlich: Ein Eintrag, der in der vorigen App-Datei aktiv war, wird nicht zu `raw`, weil er sonst aus der App fiele und sein Lernstand verwaiste (SG-52) | Fehler |
| P3 | `synonyms` zeigen auf vorhandene, nicht veraltete Einträge derselben Datei, nie auf den Eintrag selbst | Fehler |
| P4 | `replacedBy` zeigt auf einen vorhandenen, nicht veralteten Eintrag | Fehler |
| P5 | alle Texte sind in NFC | Fehler |
| P6 | Synonyme sind gegenseitig eingetragen | Warnung |
| P7 | Hauptbedeutung plus `hint` ist unter den aktiven Einträgen eindeutig (doc-4 R7.3) | Warnung, Prüfung gehört zu SG-10.4 |
| P8 | Einträge mit überschneidenden Bedeutungen sind als Synonyme geführt (doc-4 R13.5) | Warnung, Prüfung gehört zu SG-10.4 |
| P9 | `sources` ist gefüllt, sobald die Datei Einträge aus einer Fremdquelle enthält (doc-6) | Warnung |

Die Beispieldateien wurden mit dem Schema und mit P1, P3–P6 geprüft (SG-10.2), seit SG-57 zusätzlich mit P10 gegen den Katalog; ein Test im Werkzeug hält das fest.

## F9 – Ablage

- Schema und Beispiele liegen im öffentlichen Repository unter `tools/lexicon/`. Die Beispiele sind selbst geschrieben, ihre Ränge und Niveaustufen sind ausgedacht.
- Die echten Lexikon-Dateien beider Sprachen liegen nicht im Repository, sondern in der privaten Ablage (doc-6 Q5). Sie heißen `es.json` und `sv.json` und liegen im Ordner `lexicon/` der privaten Ablage `../Sprachgarten-lexikon/` (SG-10.3, `tools/lexicon/README.md`).
- Das Testlexikon für CI und Unit-Tests (SG-10.5) nutzt dasselbe Format und kann auf den Beispielen aufbauen. Es hat eine handgeschriebene Grammatik-Datei (`testlexicon/grammar/es.json`); die Formtabellen erzeugt das Bautool aus `inflection` (SG-58).
- Katalog-Dateien liegen im Repository unter `tools/lexicon/grammar/`, Grammatik-Dateien in der privaten Ablage unter `grammar/<sprache>.json`. Formtabellen liegen nicht als Datei vor, das Bautool erzeugt sie aus `inflection` (F10, SG-58).

## F10 – Formatversion 2 (festgelegt mit SG-48, umgesetzt mit SG-57)

Mit den Grammatik-Einheiten (doc-11) braucht das Lexikon neue Angaben. Gründe und Zusammenhänge stehen in doc-11 G11, G12 und G15. Version 2 ergänzt Version 1 nur um Felder; alles aus F1–F9 gilt weiter.

**Pflicht nur im Bautool (Entscheidung des Entwicklers, SG-57):** `units` und `inflection` sind im Schema optional. Das Schema prüft nur ihren Aufbau und dass `inflection` bei anderen Wortarten fehlt. Ob sie da sein müssen, prüft das Bautool: bei jedem `enriched`-Eintrag einer Sprache, für die es eine Katalog-Datei gibt. So bleibt eine gehobene Datei gültig, bis die Nachanreicherung die Inhalte liefert (Punkt 6), und die Werkzeuge der Anreicherung können sie weiter prüfen.

**Sprachen ohne Katalog (Entscheidung des Entwicklers, SG-57):** Eine Sprache ohne Katalog-Datei hat keine Einheiten. Ihre Sätze tragen kein `units`, ihre Einträge brauchen kein `inflection`. Das gilt derzeit für Schwedisch; die Datei hat trotzdem Formatversion 2.

**1. Lexikon-Datei (`formatVersion` 2, Schema `lexicon-format-v2.schema.json`):**

| Feld | Ort | Pflicht (Bautool, Sprachen mit Katalog) | Bedeutung |
|---|---|---|---|
| `units` | Beispielsatz (F6) | bei `enriched` | Liste der Einheiten-IDs, die der Satz voraussetzt (doc-11 G11.1). Nicht leer, ohne Doppelte, enthält immer die Basis-Einheit des Katalogs (`es.satz.aussage`); Muster innerhalb fester Wendungen zählen nicht (doc-11 G11.3) |
| `inflection` | Eintrag (F2) | bei `enriched` für Verben, Nomen und Adjektive; erlaubt auch bei Begleitern und Pronomen (nur, wenn eine Einheit ihre Formen übt, z. B. Possessiv, Pronomen nach Präposition); bei allen anderen Wortarten und bei Wendungen verboten | Angaben, aus denen das Werkzeug die Formtabelle erzeugt (doc-11 G15) |

`inflection` ist ein Objekt:

| Feld | Pflicht | Bedeutung |
|---|---|---|
| `paradigm` | ja | Formenklasse, z. B. `ar`, `er`, `ir` bei Verben, `noun`, `adjective`; Kleinbuchstaben, Wörter mit Bindestrich |
| `patterns` | nein | Unregelmäßigkeiten nach festen Namen, z. B. `stamm-ie`, `yo-unreg`, `indef-unreg`, `part-unreg`; nicht leer, wenn angegeben |
| `forms` | nein | Formen, die von der Regel abweichen, als Zuordnung Zelle → Form, z. B. `"pres.1sg": "tengo"`; Zellen wie in Punkt 4 |

```json
{
  "id": "es-000050",
  "lemma": "tener",
  "pos": "verb",
  "inflection": {
    "paradigm": "er",
    "patterns": ["stamm-ie", "yo-unreg", "indef-unreg"],
    "forms": { "pres.1sg": "tengo", "imp.2sg": "ten" }
  },
  "examples": [
    { "text": "Hoy no [[tengo]] tiempo.", "translation": "Heute habe ich keine Zeit.",
      "units": ["es.satz.aussage", "es.neg.no", "es.praes.yo-unreg"] }
  ]
}
```

(Auszug: übrige Pflichtfelder und die Formen des Indefinido weggelassen.) Die Namen der Muster und wie sie die Formen beschreiben, legt `tools/lexicon/lexicon_tools/es_forms.py` fest (SG-58, Liste in `tools/lexicon/README.md`); das Schema prüft nur ihre Schreibweise.

**2. Katalog-Datei (`tools/lexicon/grammar/<sprache>.catalog.json`, im Repo, Schema `grammar-catalog-v1.schema.json`):**

| Feld | Pflicht | Bedeutung |
|---|---|---|
| `formatVersion` | ja | Version der Katalog-Datei, derzeit `1` |
| `language` | ja | `es` oder `sv` |
| `baseUnit` | ja | Einheit, die jeder Satz voraussetzt (doc-11 G11.1), z. B. `es.satz.aussage` |
| `coreUnits` | nein | Grundvorrat (doc-11 G10.3): Einheiten, die jeder Satz je Einheit und jedes Beispiel einer Einführungskarte nutzen darf, z. B. `es.verb.ser`; fehlt das Feld, gibt es keinen |
| `note` | nein | freie Anmerkung |
| `units` | ja | Liste der Einheiten, in der Reihenfolge der Progression |

Eine Einheit hat `id` (Form nach doc-11 G1, Präfix der Sprache), `status` (`active`, `deprecated`) und bei `active` außerdem `name`, `type` (`form`, `syntax`, `agreement`), `ladder` (`form`, `contrast`, `syntax`, `agreement`), `level`, `position` (ab 1) und `prerequisites`. Die Leiter passt zum Typ: `form` oder `contrast` bei `form`, sonst gleich dem Typ. Veraltete Einheiten brauchen nur `id` und `status`. Für die IDs gelten die Regeln aus F4 sinngemäß (doc-11 G1). Inhalt nach doc-11 G3, Kontrast-Einheiten nach doc-11 G9.1.

**3. Grammatik-Datei (`grammar/<sprache>.json` in der privaten Ablage, Schema `grammar-v1.schema.json`):** `formatVersion` (derzeit `1`), `language`, optional `note` und `units`, eine Liste mit einem Objekt je Einheit:

| Feld | Pflicht | Bedeutung |
|---|---|---|
| `unit` | ja | Einheiten-ID aus dem Katalog |
| `card` | ja | Einführungskarte (doc-11 G10.1): `status` (`draft`, `reviewed`), `rule` (Text), optional `table` mit `header` (Liste von Texten) und `rows` (1 bis 6 Zeilen, je eine Liste von Texten), `examples` (2 bis 4 Sätze mit `text`, `translation`, `units`) |
| `sentences` | ja | Sätze je Einheit (doc-11 G10.3); das Format erlaubt eine leere Liste, die Gegenprüfung verlangt aber mindestens 5 Sätze, die nur die Einheit, ihre Voraussetzungen und den Grundvorrat voraussetzen (P11; Fehler bei Karte `reviewed`, Warnung bei `draft`) |

Ein Satz je Einheit hat `text` mit höchstens einer Markierung `[[…]]` (die Stelle des Musters), `translation`, `units`, optional `otherForms` und je nach Leiter `contrastForm` (Kontrast: die falsche Gegenform), `wrongVariants` (Satzbau: falsche Varianten des ganzen Satzes) und `altOrders` (Satzbau: weitere richtige Reihenfolgen). Varianten und Reihenfolgen haben keine Markierung. Beispiele der Karte dürfen ohne Markierung sein. Das Bautool prüft:

- Jeder Satz je Einheit nennt die eigene Einheit in `units`.
- Außer auf der Leiter Satzbau hat jeder Satz eine Markierung; `otherForms` setzt eine Markierung voraus.
- `contrastForm` ist Pflicht auf der Leiter Kontrast und sonst verboten; `wrongVariants` und `altOrders` gibt es nur auf der Leiter Satzbau.

Die Grammatik-Datei ist optional. Fehlt sie, kommt keine Einheit in die App-Datei.

**4. Formtabellen (Schema `form-tables-v1.schema.json`, Entscheidung des Entwicklers, SG-57):** `formatVersion` (derzeit `1`), `language`, optional `note` und `entries`, eine Zuordnung Eintrags-ID → Zelle → `{"form": …, "units": […]}`. Zellen sind Texte der Form `<bereich>.<person>` wie in doc-11 G15.1 (`pres.1sg`, `indef.3pl`, `ger`, `part`, `sg`, `pl`, `m.sg`, `f.pl`), `units` nennt die Einheiten der Zelle (mindestens eine). Seit SG-58 erzeugt das Bautool die Tabellen selbst aus `inflection` und liest keine `<sprache>.forms.json` mehr; das Format bleibt für übergebene Tabellen (Tests) und für `check_units.py --forms-out` zur Ansicht. Tabellen für Einträge, die nicht `enriched` sind, lässt es mit einer Warnung weg.

**5. Neue Prüfregeln** (Bautool und Werkzeug, F8):

| Nr. | Regel | Art | Umsetzung |
|---|---|---|---|
| P10 | Jede ID in `units` (Beispielsätze, Karten, Sätze je Einheit, Zellen der Formtabellen) steht im Katalog derselben Sprache und ist nicht veraltet; Sätze nennen die Basis-Einheit; ohne Katalog gibt es kein `units` | Fehler | Bautool (SG-57) |
| P11 | Kennzeichnung passt zur Gegenprüfung (doc-11 G12). Sätze je Einheit und Beispiele der Karten nutzen nur erlaubte Einheiten, und jede Einheit hat genug Sätze aus Einheit, Voraussetzungen und Grundvorrat (doc-11 G10.3) | Fehler bei strengen Einheiten und bei Verstößen gegen G10.3 in Einheiten mit Karte `reviewed`, sonst Warnung (Verstöße gegen G10.3 bei Karte `draft`, SG-60) | Bautool (Fehler, Warnungen gezählt) und `check_units.py` (voller Bericht, SG-58) |
| P12 | Jede Abweichung in `forms` ist durch ein Muster in `patterns` erklärt, jedes Muster zeigt sich in mindestens einer Form | Fehler | Bautool und `check_units.py` (SG-58) |
| P13 | Formtabellen der Verben stimmen mit der Fremdquelle zum Abgleich überein (doc-11 G15.2) | Warnung | `check_units.py` (SG-58) |
| P14 | Katalog: IDs eindeutig, Positionen aktiver Einheiten eindeutig, Basis-Einheit aktiv, Einheiten des Grundvorrats aktiv, nicht die Basis-Einheit und nur mit Voraussetzungen aus Basis-Einheit und Grundvorrat, Voraussetzungen zeigen auf vorhandene aktive Einheiten mit kleinerer Position (damit zyklenfrei). Gegenüber der vorigen App-Datei fehlt keine Einheit, eine veraltete wird nicht wieder aktiv, und eine Einheit der vorigen App-Datei fällt nicht heraus (Karte wieder `draft`), außer sie wird veraltet | Fehler | Bautool (SG-57) |
| P15 | Grammatik-Datei: Einheiten-IDs stehen im Katalog und kommen nur einmal vor; nur aktive Einheiten mit Karte im Stand `reviewed` kommen in die App-Datei, die übrigen meldet das Bautool | Fehler bzw. Meldung | Bautool (SG-57) |

Fehlt einer Einheit der App-Datei eine Voraussetzung, weil deren Karte noch nicht geprüft ist, meldet das Bautool eine Warnung.

**6. Übergang:** `tools/lexicon/upgrade_format.py` hebt eine Datei der Version 1 einmalig auf Version 2. Weil Version 2 nur Felder ergänzt, ändert es nur `formatVersion`, legt die alte Datei als `<sprache>.v1.json` daneben und meldet, wie viele Sätze ohne `units` und wie viele Einträge ohne `inflection` noch fehlen. Die Inhalte liefert eine Nachanreicherung (SG-59, doc-11 G16.1). Das Bautool verarbeitet nur Version 2 und bricht bei Version 1 mit einem Hinweis auf das Heben ab (F7). Bis zur Nachanreicherung lässt sich deshalb das echte spanische Lexikon nicht neu bauen. IDs bleiben unverändert.

**7. Lexikon-DB:** Die App-Datei bekommt mit Room-Schema 3 die Tabellen `grammar_unit`, `deprecated_unit`, `unit_card`, `unit_card_example`, `unit_sentence`, `form_cell` und die Spalte `units` in `example` (doc-11 G15.1, doc-3 E8). Listen stehen wie bisher als JSON-Arrays darin (`[]` wenn leer), die Tabelle der Karte als JSON-Array von Zeilen. Room-Schema 4 (SG-62) ergänzt in `grammar_unit` die Spalte `core` (1 für die Einheiten aus `coreUnits` des Katalogs, sonst 0), damit die App den Grundvorrat kennt (doc-11 G11.2).

## Beispiele

Die vollständigen Beispiele stehen in `tools/lexicon/examples/`. Sie zeigen je Sprache: ein Verb mit gebeugter Form im Satz, Nomen mit Genus, feste Wendungen mit und ohne Lückensatz, einen Eintrag im Stand `raw` und einen veralteten Eintrag. Das spanische Beispiel zeigt außerdem Kennzeichnung mit `units` (auch eine Wendung als Chunk, doc-11 G11.3) und `inflection`, das schwedische kommt ohne beides aus (keine Katalog-Datei). Das spanische Beispiel zeigt zusätzlich Artikel-Ausnahme (*el agua*), Nomen mit zwei Genera (*estudiante*), Synonyme mit Hinweis (*coche*/*auto*), alternative Schreibweise (*vídeo*/*video*), `otherForms` und `usageNote`.

Auszug Spanisch:

```json
{
  "id": "es-000002",
  "status": "enriched",
  "kind": "word",
  "lemma": "agua",
  "pos": "noun",
  "rank": 312,
  "gender": ["feminine"],
  "articles": ["el", "un"],
  "meanings": ["das Wasser"],
  "inflection": { "paradigm": "noun" },
  "examples": [
    { "text": "El [[agua]] está muy fría.", "translation": "Das Wasser ist sehr kalt.",
      "units": ["es.satz.aussage", "es.nomen.genus-artikel", "es.verb.estar", "es.adj.kongruenz"] }
  ],
  "level": "A1",
  "tags": ["essen-trinken"]
},
{
  "id": "es-000008",
  "status": "enriched",
  "kind": "phrase",
  "lemma": "tener ganas de",
  "rank": 860,
  "meanings": ["Lust haben zu", "Lust haben auf"],
  "examples": [
    { "text": "Hoy [[tengo ganas de]] ir a la playa.", "translation": "Heute habe ich Lust, an den Strand zu gehen.",
      "units": ["es.satz.aussage", "es.nomen.genus-artikel"] }
  ],
  "level": "A2"
}
```

Auszug Schwedisch:

```json
{
  "id": "sv-000002",
  "status": "enriched",
  "kind": "word",
  "lemma": "hus",
  "pos": "noun",
  "rank": 330,
  "gender": ["neuter"],
  "meanings": ["das Haus"],
  "examples": [
    { "text": "Vårt [[hus]] är gammalt.", "translation": "Unser Haus ist alt." },
    { "text": "[[Huset]] ligger nära sjön.", "translation": "Das Haus liegt in der Nähe des Sees." }
  ],
  "level": "A1",
  "tags": ["wohnen"]
},
{
  "id": "sv-000006",
  "status": "raw",
  "kind": "word",
  "lemma": "bil",
  "pos": "noun",
  "rank": 405,
  "gender": ["common"]
},
{
  "id": "sv-000007",
  "status": "deprecated",
  "replacedBy": "sv-000005",
  "kind": "phrase",
  "lemma": "ha ont",
  "rank": 1400
}
```

## Abbildung der Anforderungen aus doc-4 R13

| R13 | Abgebildet durch |
|---|---|
| 1 Art des Eintrags, Wortart | `kind`, `pos` |
| 2 Bedeutungen als Liste, Hauptbedeutung zuerst | `meanings` |
| 3 Hinweis zur Abgrenzung | `hint`, Prüfung P7 |
| 4 erlaubte Alternativen | `alternatives` |
| 5 Synonym-Einträge als ID-Liste | `synonyms`, Prüfungen P3, P6, P8 |
| 6 Genus und ausdrücklicher Artikel | `gender` (1–2 Werte), `articles` |
| 7 Sätze mit Übersetzung, markierter Form, weiteren Formen | `examples` mit `text` (`[[…]]`), `translation`, `otherForms` |
| 8 Häufigkeitsrang auch für Wendungen | `rank`, Pflicht für alle aktiven Einträge |
| 9 Hinweise für die Aufbereitung | F6 Regel 5, P7, P8 |

## Änderungen

| Version | Task | Änderung |
|---|---|---|
| 1 | SG-10.2 | erste Fassung (03.12.2026) |
| 1 | SG-52 | P2: ein in der App aktiver Eintrag wird nicht wieder `raw` (17.12.2026) |
| 2 | SG-48, SG-57 | `units` je Beispielsatz und `inflection` je Eintrag, Pflicht im Bautool nur für Sprachen mit Katalog; neue Katalog-, Grammatik- und Formtabellen-Dateien mit eigenen Schemata; Prüfregeln P10 bis P15; Heben von Version 1 mit `upgrade_format.py`, das Bautool baut nur noch Version 2 (18.12.2026) |
