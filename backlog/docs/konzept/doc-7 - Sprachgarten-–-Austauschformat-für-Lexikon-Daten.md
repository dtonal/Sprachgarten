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

*Ergebnis von SG-10.2 · Grundlage: doc-2, doc-3 (E7, E8, E14, E15), doc-4 (R13), doc-6 · Status: entschieden (03.12.2026), Formatversion 1, P2 um zurückgestufte Einträge ergänzt mit SG-52 (17.12.2026); Formatversion 2 festgelegt mit SG-48 (18.12.2026, F10, noch nicht umgesetzt)*

Das Austauschformat ist die Schnittstelle zwischen der Lexikon-Aufbereitung außerhalb der App (SG-10.3, SG-10.4) und dem Tool, das daraus die SQLite-Datei für die App baut (SG-10.5, doc-3 E8). Die App liest kein JSON. Wie die App das Lexikon intern speichert (Room-Schema, SG-20), regelt dieses Dokument nicht.

Zum Format gehören drei Dateien im Repository:

| Datei | Inhalt |
|---|---|
| `tools/lexicon/schema/lexicon-format-v1.schema.json` | maschinenlesbares JSON Schema (Draft 2020-12), verbindlich für Aufbau und Pflichtfelder |
| `tools/lexicon/examples/es.example.json` | handgeschriebenes Beispiel Spanisch, 10 Einträge |
| `tools/lexicon/examples/sv.example.json` | handgeschriebenes Beispiel Schwedisch, 7 Einträge |

Bei Widersprüchen zwischen diesem Dokument und dem Schema gilt das Schema. Was ein Schema nicht prüfen kann, steht in F8 und wird vom Tool aus SG-10.5 geprüft.

---

## F1 – Dateiaufbau

**Entscheidung:** Eine JSON-Datei pro Sprache, UTF-8, alle Texte in Unicode-Normalform NFC. Beide Sprachen haben denselben Aufbau. Sprachspezifisches steht in Feldern, deren erlaubte Werte von der Sprache der Datei abhängen (Genus, ID-Präfix).

```json
{
  "formatVersion": 1,
  "language": "es",
  "variant": "es-ES",
  "note": "…",
  "sources": [ { "name": "ELELex", "license": "CC BY-NC-SA 4.0", "url": "…", "citation": "…" } ],
  "entries": [ … ]
}
```

| Feld | Pflicht | Bedeutung |
|---|---|---|
| `formatVersion` | ja | Version dieses Formats, derzeit `1` (F7) |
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

**Markierung (Entscheidung des Entwicklers):** Die Stelle des Zielworts steht zwischen doppelten eckigen Klammern, in der Form, die im Satz steht. Die Form ist der markierte Text und wird nicht zusätzlich gespeichert.

```json
{
  "text": "Mañana [[hablo]] con el jefe.",
  "translation": "Morgen spreche ich mit dem Chef.",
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

- **Formatversion:** `formatVersion` ist eine ganze Zahl. Version 2 ist in F10 festgelegt (Grammatik-Einheiten, doc-11). Jede Änderung am Format erhöht sie, auch neue optionale Felder, weil unbekannte Felder verboten sind (F2). Zu jeder Version gibt es ein eigenes Schema (`lexicon-format-v<N>.schema.json`); alte Schemata bleiben liegen. Dieses Dokument beschreibt die aktuelle Version und nennt Änderungen in einem Abschnitt „Änderungen“.
- **Tools:** Das Tool aus SG-10.5 verarbeitet nur Versionen, die es kennt, und bricht bei einer unbekannten Version mit einer klaren Meldung ab.
- **Lexikon-Version:** Die Versionsnummer der Lexikon-DB (doc-3 E7) ist nicht Teil des Austauschformats. Sie entsteht beim Bauen der App-Datei (SG-10.5), weil eine DB beide Sprachen enthält.

## F8 – Prüfregeln außerhalb des Schemas

Das Schema prüft Aufbau, Pflichtfelder je Stand, erlaubte Werte, ID-Format und die Markierung im Satz. Folgendes kann es nicht prüfen; das Tool aus SG-10.5 prüft es und bricht bei Verstößen ab (Fehler) oder meldet sie (Warnung):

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

Die Beispieldateien wurden mit dem Schema und mit P1, P3–P6 geprüft (SG-10.2).

## F9 – Ablage

- Schema und Beispiele liegen im öffentlichen Repository unter `tools/lexicon/`. Die Beispiele sind selbst geschrieben, ihre Ränge und Niveaustufen sind ausgedacht.
- Die echten Lexikon-Dateien beider Sprachen liegen nicht im Repository, sondern in der privaten Ablage (doc-6 Q5). Sie heißen `es.json` und `sv.json` und liegen im Ordner `lexicon/` der privaten Ablage `../Sprachgarten-lexikon/` (SG-10.3, `tools/lexicon/README.md`).
- Das Testlexikon für CI und Unit-Tests (SG-10.5) nutzt dasselbe Format und kann auf den Beispielen aufbauen.

## F10 – Formatversion 2 (festgelegt mit SG-48, noch nicht umgesetzt)

Mit den Grammatik-Einheiten (doc-11) braucht das Lexikon neue Angaben. Sie sind hier festgelegt und werden mit dem Umsetzungs-Task für die Formatversion 2 in Schema, Beispiele und Bautool übernommen (SG-57). Bis dahin gilt Version 1 (F1–F9). Gründe und Zusammenhänge stehen in doc-11 G11, G12 und G15.

**1. Lexikon-Datei (`formatVersion` 2, Schema `lexicon-format-v2.schema.json`):**

| Feld | Ort | Pflicht | Bedeutung |
|---|---|---|---|
| `units` | Beispielsatz (F6) | bei `enriched` | Liste der Einheiten-IDs, die der Satz voraussetzt (doc-11 G11.1). Nicht leer, enthält immer `es.satz.aussage`; Muster innerhalb fester Wendungen zählen nicht (doc-11 G11.3) |
| `inflection` | Eintrag (F2) | bei `enriched` für Einträge, deren Formen eine Einheit übt (Verben, Nomen, Adjektive, Begleiter, Pronomen nach Präposition); sonst verboten | Angaben, aus denen das Werkzeug die Formtabelle erzeugt (doc-11 G15) |

`inflection` ist ein Objekt:

| Feld | Pflicht | Bedeutung |
|---|---|---|
| `paradigm` | ja | Formenklasse, z. B. `ar`, `er`, `ir` bei Verben, `noun`, `adjective` |
| `patterns` | nein | Unregelmäßigkeiten nach festen Namen, z. B. `stamm-ie`, `yo-unreg`, `indef-unreg`, `part-unreg` |
| `forms` | nein | Formen, die von der Regel abweichen, als Zuordnung Zelle → Form, z. B. `"pres.1sg": "tengo"` |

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

(Auszug: übrige Pflichtfelder und die Formen des Indefinido weggelassen. Wie die Muster die Formen beschreiben, legt die Umsetzung fest.)

**2. Katalog-Datei (neu, `tools/lexicon/grammar/<sprache>.catalog.json`, im Repo):** Liste der Einheiten mit `id`, `status` (`active`, `deprecated`), `name`, `type` (`form`, `syntax`, `agreement`), `ladder` (`form`, `contrast`, `syntax`, `agreement`), `level`, `position` und `prerequisites`. Inhalt nach doc-11 G3. Für die IDs gelten die Regeln aus F4 sinngemäß (doc-11 G1).

**3. Grammatik-Datei (neu, `grammar/<sprache>.json` in der privaten Ablage):** je Einheiten-ID die Einführungskarte (`status` `draft`/`reviewed`, `rule`, `table`, `examples`) und die Sätze je Einheit (doc-11 G10). Ein Satz je Einheit hat `text` mit Markierung `[[…]]` (die Stelle des Musters), `translation`, `units`, optional `otherForms` und je nach Leiter `contrastForm` (Kontrast: die falsche Gegenform), `wrongVariants` (Satzbau: falsche Varianten des ganzen Satzes) und `altOrders` (Satzbau: weitere richtige Reihenfolgen). Satzbau-Sätze dürfen ohne Markierung sein.

**4. Neue Prüfregeln** (Bautool und Werkzeug, F8):

| Nr. | Regel | Art |
|---|---|---|
| P10 | Jede ID in `units` steht im Katalog derselben Sprache und ist nicht veraltet | Fehler |
| P11 | Kennzeichnung passt zur Gegenprüfung (doc-11 G12) | Fehler bei strengen Einheiten, sonst Warnung |
| P12 | Jede Abweichung in `forms` ist durch ein Muster in `patterns` erklärt, jedes Muster zeigt sich in mindestens einer Form | Fehler |
| P13 | Formtabellen der Verben stimmen mit der Fremdquelle zum Abgleich überein (doc-11 G15.2) | Warnung |
| P14 | Katalog: IDs eindeutig, keine ID fehlt gegenüber der vorigen Version, Voraussetzungen zeigen auf vorhandene Einheiten mit kleinerer Position (zyklenfrei) | Fehler |
| P15 | Grammatik-Datei: Einheiten-IDs stehen im Katalog; nur Einheiten mit Karte im Stand `reviewed` kommen in die App-Datei | Fehler bzw. Meldung |

**5. Übergang:** Das Werkzeug hebt eine Datei der Version 1 einmalig auf Version 2, indem es die neuen Felder ergänzt; die Inhalte liefert eine Nachanreicherung (doc-11 G16.1). Das Bautool verarbeitet danach nur Version 2 und bricht bei Version 1 mit einer klaren Meldung ab (F7). IDs bleiben unverändert.

## Beispiele

Die vollständigen Beispiele stehen in `tools/lexicon/examples/`. Sie zeigen je Sprache: ein Verb mit gebeugter Form im Satz, Nomen mit Genus, feste Wendungen mit und ohne Lückensatz, einen Eintrag im Stand `raw` und einen veralteten Eintrag. Das spanische Beispiel zeigt zusätzlich Artikel-Ausnahme (*el agua*), Nomen mit zwei Genera (*estudiante*), Synonyme mit Hinweis (*coche*/*auto*), alternative Schreibweise (*vídeo*/*video*), `otherForms` und `usageNote`.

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
  "examples": [
    { "text": "El [[agua]] está muy fría.", "translation": "Das Wasser ist sehr kalt." }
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
    { "text": "Hoy [[tengo ganas de]] ir a la playa.", "translation": "Heute habe ich Lust, an den Strand zu gehen." }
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
