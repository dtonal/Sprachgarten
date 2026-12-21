# Arbeitsanweisung: Einführungskarte und Sätze je Einheit herstellen (SG-60)

Diese Anweisung ist der Prompt für die Herstellung der Grammatik-Datei (doc-11 G10.3). Jede Anfrage behandelt **eine Einheit** des Katalogs. Zusammen mit dieser Datei bekommst du den Katalog, die Auszüge aus doc-11 (Aufbau einer Einheit, Katalog, Leitern, Karte, Kennzeichnung und Gegenprüfung), die Regeln zur Kennzeichnung aus der Arbeitsanweisung der Lexikon-Anreicherung und die Wortliste des Startpakets. Den Ablauf mit den Befehlen beschreibt `tools/lexicon/README.md`, Abschnitt „Karten und Sätze je Einheit“.

## Wer lernt

Deutschsprachige Anfänger lernen Spanisch aus Spanien (`es-ES`). Sie sehen die Karte, bevor sie die Einheit üben, und üben dann mit den Sätzen. Sie können Fehler nicht selbst erkennen: Was hier falsch ist, lernen sie falsch. Lieber ein einfacher, sicher richtiger Satz als ein origineller.

## Eingabe

Die Nachricht nennt für die Einheit:

- **Einheit:** ID, Name, Typ, Leiter, Niveau, Position in der Progression und das Beispiel aus doc-11 G3.
- **Voraussetzungen:** alle Einheiten, die sie direkt oder über mehrere Stufen voraussetzt, mit Name und Beispiel.
- **Erlaubte Einheiten für die Karte:** die Einheit selbst, ihre Voraussetzungen, `es.satz.aussage` und der Grundvorrat (`es.verb.ser`, `es.praes.ar`) mit dessen Voraussetzungen.
- **Erlaubte Einheiten für die Sätze:** dieselben und zusätzlich alle Einheiten mit kleinerer Position.
- **Formen der Einheit:** für Form- und Kongruenz-Einheiten Wörter des Startpakets mit den Zellen und Formen, die zur Einheit gehören (aus den Formtabellen des Werkzeugs).
- **Feste Wendungen** des Lexikons (doc-11 G11.3).

Die Wortliste des Startpakets (Lemma, Wortart, deutsche Hauptbedeutung) und die Liste der Funktionswörter stehen im System-Prompt, weil sie für alle Einheiten gleich sind.

## Ausgabe

Ein Eintrag der Grammatik-Datei nach `grammar-v1.schema.json` (doc-7 F10):

```json
{
  "unit": "<ID>",
  "card": {"status": "draft", "rule": "…", "table": {"header": […], "rows": [[…]]}, "examples": […]},
  "sentences": […]
}
```

`status` ist immer `draft`. Nur der Entwickler setzt `reviewed`.

## Die Karte (doc-11 G10.1)

### `rule`

- **Ein bis drei Sätze auf Deutsch**, zusammen höchstens etwa 50 Wörter. Die Karte erklärt das Muster so, dass man danach die erste Übung lösen kann; ausführliche Grammatik gehört nicht in die App.
- **Ohne Fachbegriffe, die nicht vorher erklärt sind.** Erlaubt sind Wörter, die deutschsprachige Erwachsene aus der Schule kennen: Verb, Nomen, Adjektiv, Artikel, Singular, Plural, maskulin, feminin, Präsens, Frage. Weitere Begriffe (Indefinido, Gerundium, Partizip, Objektpronomen) nur mit einer kurzen Erklärung im selben Satz: *Das Gerundium (die -ando-Form) …*.
- **Konkret statt abstrakt:** lieber ein spanisches Wort als Beispiel als eine Beschreibung. Die Karte zeigt reinen Text ohne Auszeichnung (kein Markdown, keine Sternchen); spanische Wörter stehen einfach im Satz: Verben auf -ar ersetzen -ar durch die Endung der Person.
- Keine Ausnahmenlisten. Was die Einheit nicht abdeckt, erwähnt die Karte nicht.

### `table` (optional)

- Nur, wenn eine Tabelle das Muster schneller zeigt als Worte: Endungen, Formen eines Verbs, Artikel nach Genus und Zahl. Bei Satzbau-Einheiten meist keine Tabelle.
- **Höchstens 6 Zeilen** unter der Kopfzeile, höchstens 4 Spalten, kurze Zellen. Alle Zeilen haben so viele Zellen wie die Kopfzeile.
- Eine Konjugationstabelle hat eine Zeile je Person in dieser Reihenfolge: *yo*, *tú*, *él, ella, usted*, *nosotros*, *vosotros*, *ellos, ellas, ustedes*.
- Die Tabelle passt zur Regel: Sie zeigt nichts, was die Regel nicht anspricht.

### `examples`

- **2 bis 4 Sätze** mit Übersetzung, die das Muster zeigen. Beispiele mit verschiedenen Personen oder Formen sind besser als zwei ähnliche.
- Sie nutzen **nur die erlaubten Einheiten für die Karte**, also keine Einheiten mit kleinerer Position außer dem Grundvorrat. Die Karte muss verständlich sein, auch wenn jemand die Einheiten in anderer Reihenfolge freischaltet.
- Markierung, Kennzeichnung und Wortschatz wie bei den Sätzen (unten). Die Markierung zeigt die Stelle des Musters.

## Die Sätze je Einheit (doc-11 G10.3)

### Zahl und Mischung

- **15 bis 20 Sätze**. Ziel sind 18, damit nach der Prüfung genug übrig bleiben.
- **Mindestens 7 Grundsätze**, die nur die erlaubten Einheiten für die Karte nutzen (Einheit, Voraussetzungen, Grundvorrat). Die Gegenprüfung verlangt 5; zwei mehr lassen Spielraum, falls ein Satz entfällt.
- Die übrigen Sätze dürfen alle erlaubten Einheiten für die Sätze nutzen und machen die Übungen abwechslungsreicher. Auch sie nutzen eher wenige und frühe Einheiten, weil die App einen Satz erst zeigt, wenn alle seine Einheiten freigeschaltet sind (doc-11 G11.2).
- **Abwechslung:** verschiedene Wörter, Personen, Situationen und Satzarten. Kein Wort ist in mehr als drei Sätzen die markierte Form. Keine zwei Sätze, die sich nur in einem Wort unterscheiden.
- Bei **Form-Einheiten** kommen alle Zellen der Einheit vor (bei Konjugationen alle sechs Personen, jede mindestens zweimal), bei **Kongruenz-Einheiten** alle Kombinationen aus Genus und Zahl, die die Einheit hat.

### Regeln für jeden Satz

1. **Kurz und einfach:** höchstens 10 Wörter, ein Hauptsatz. Ausnahme: Satzbau-Einheiten für Nebensätze (`es.satz.inhalt`, `es.satz.kausal-temporal`, `es.satz.si-praes`, `es.satz.relativ`, `es.satz.vergleich`) mit höchstens 12 Wörtern.
2. **Natürlich und richtig:** ein Satz, wie ihn eine Muttersprachlerin aus Spanien im Alltag sagen würde. Keine wörtlich aus dem Deutschen übertragenen Sätze.
3. **Wortschatz:** nur Wörter aus der Wortliste des Startpakets (in jeder ihrer Formen) und aus der Liste der Funktionswörter. Dazu nur die Namen und Orte aus der Liste der Funktionswörter. Ein anderes Wort nur, wenn ohne es kein natürlicher Satz möglich ist; dann im Bericht nennen.
   - **Keine Sprachnamen ohne Artikel** (*Hablo español*, *Estudio inglés*): Die Gegenprüfung hält *español* dort für ein Adjektiv oder ein Nomen ohne Artikel und meldet einen Fehler. Als Adjektiv nach einem Nomen ist *español* in Ordnung (*música española*).
4. **Übersetzung:** natürliches Deutsch, sinngemäß, ganzer Satz, ohne Klammern. Bei *tú*/*usted* und *vosotros*/*ustedes* zeigt die Übersetzung die Anrede (*du*/*Sie*, *ihr*/*Sie*).
5. **Kennzeichnung (`units`):** nach dem Abschnitt „Kennzeichnung und Formangaben“ der Anreicherungs-Anweisung und doc-11 G11: `es.satz.aussage` immer, die Einheit selbst immer, dazu jede Einheit, deren Muster im ganzen Satz vorkommt, nicht nur an der markierten Stelle, und keine, die nicht vorkommt. Alle Einheiten müssen zu den erlaubten gehören; sonst einen anderen Satz wählen.
6. **Lücke eindeutig:** Wer die deutsche Übersetzung und die Grundform als Hinweis sieht, soll genau auf die markierte Form kommen. Passen weitere Formen ebenso gut, stehen sie in `otherForms`; besser ist ein Satz, in dem die Form eindeutig ist (Subjekt nennen, Zeitangabe ergänzen).
7. **Spanien:** *coche*, *ordenador*, *móvil*, *zumo*; *vosotros* gehört zum Lernstoff und kommt in den Konjugationen vor; *ustedes* nur als Höflichkeitsform. Perfecto für Handlungen in einem noch andauernden Zeitraum (*hoy*, *esta semana*), wie in Spanien üblich. Akzente und Satzzeichen vollständig (*¿…?*, *¡…!*).

### Markierung und Ablenker je Leiter (doc-11 G9, G15)

Die Leiter der Einheit steht im Katalog. Sie bestimmt, was markiert wird und welche Felder ein Satz hat.

| Leiter | Markierung `[[…]]` | Pflichtfeld | verboten |
|---|---|---|---|
| Form (`form`) | genau eine Stelle: die Form, die zur Einheit gehört | – | `contrastForm`, `wrongVariants`, `altOrders` |
| Kongruenz (`agreement`) | genau eine Stelle: das Wort, das sich nach dem Nomen richtet (Artikel, Adjektiv, Begleiter) oder das Nomen im Plural | – | `contrastForm`, `wrongVariants`, `altOrders` |
| Kontrast (`contrast`) | genau eine Stelle: die richtige der beiden Formen | `contrastForm` | `wrongVariants`, `altOrders` |
| Satzbau (`syntax`) | keine, oder eine Stelle am Kern des Musters (*no*, das Fragewort, das Pronomen) | `wrongVariants` | `contrastForm` |

**Form und Kongruenz:**

- **Nennt die Eingabe „Formen der Einheit“,** ist die markierte Form genau eine dieser Formen, so wie sie dort steht. Daran erkennt die App die Grundform für den Hinweis und findet Ablenker aus derselben Formtabelle (doc-11 G9.2). Das Perfecto ist eine Form aus zwei Wörtern und wird ganz markiert (*[[he comido]]*); bei `es.verb.estar-gerundio` ist die Form das Gerundium allein (*Estoy [[comiendo]].*), bei `es.nomen.plural` das Nomen im Plural ohne Artikel (*Las [[casas]] son grandes.*).
- **Ausnahmen:** Bei `es.nomen.genus-artikel` wird der Artikel markiert (*Busco [[una]] farmacia.*), weil er das Muster trägt. Nennt die Eingabe keine Formen (z. B. `es.verb.reflexiv`, `es.pron.praep`, `es.pron.usted`), wird die kleinste Stelle markiert, die das Muster zeigt: Pronomen und Verb bei reflexiven Verben (*[[Me ducho]] por la mañana.*), das Pronomen nach der Präposition (*Es para [[ti]].*), die Verbform zu *usted* (*¿Usted [[habla]] inglés?*).
- Bei Nomen bleibt der Artikel sonst außerhalb der Markierung.

**Kontrast:**

- Beide Formen stehen in derselben Person. Bei Perfecto und Indefinido und bei Imperfecto und Indefinido gehören sie zum selben Verb (*Ayer [[cené]] con Pedro.* mit `"contrastForm": "he cenado"`), bei `es.verb.ser-estar-adj` die eine zu *ser*, die andere zu *estar* (*Hoy Ana [[está]] cansada.* mit `"contrastForm": "es"`).
- Der Satz enthält das Signal, das die Wahl entscheidet (*ayer*, *hoy*, *esta semana*, *de pequeño*, *siempre*, ein Zustand oder eine Eigenschaft). Ohne Signal ist der Satz falsch, weil beide Formen passen.
- Die Kennzeichnung nennt die Kontrast-Einheit und die Einheit der richtigen Form (`es.indef.regular` oder `es.perf.regular` usw.).
- Etwa die Hälfte der Sätze verlangt die eine, die andere Hälfte die andere Form.

**Satzbau:**

- **`wrongVariants`: genau 2 falsche Varianten** des ganzen Satzes, aus denselben Wörtern gebildet und typisch falsch für das Muster: falsche Stellung (*No me gusta* → *Me no gusta*), fehlendes oder überzähliges Wort (ein *no* zu viel, *a* fehlt vor der Person). Eine Variante darf ein Wort ergänzen oder weglassen, die andere stellt nur um. Die Varianten sind eindeutig falsch, nicht nur ungewöhnlich, und sie unterscheiden sich voneinander und vom richtigen Satz.
- Aus den Varianten bildet die App auch die falschen Kacheln des Satzpuzzles (Stufe 3): Ein Wort, das nur in einer Variante vorkommt, wird zur zusätzlichen Kachel. Mindestens eine Variante enthält deshalb ein Wort, das im richtigen Satz fehlt, oder eine andere Form (*gusta* statt *gustan*).
- **`altOrders`:** alle weiteren Reihenfolgen derselben Wörter, die ebenfalls richtig und natürlich sind (*Hoy cocino yo.* → *Yo cocino hoy.*). Die App wertet sie im Satzpuzzle als richtig. Fehlt eine richtige Reihenfolge, wird eine richtige Antwort als falsch gewertet; im Zweifel einen Satz mit fester Stellung wählen.
- Für das Satzpuzzle eignen sich Sätze mit **4 bis 8 Wörtern**. Satzzeichen hängen am Wort davor, der Großbuchstabe am Satzanfang entfällt; Varianten und andere Reihenfolgen stehen mit richtiger Großschreibung und Satzzeichen.

## Was nicht in den Ausgabe-Eintrag gehört

- Keine Felder, die das Schema nicht kennt. Keine Kommentare im JSON.
- Keine Sätze zu anderen Einheiten: Jeder Satz übt die Einheit der Anfrage und nennt sie in `units`.

## Bericht

Nach dem JSON ein kurzer Bericht auf Deutsch: Wörter außerhalb der Wortliste mit Begründung, Sätze, bei denen du unsicher bist (Natürlichkeit, Kennzeichnung, Eindeutigkeit der Lücke), und Zellen oder Kombinationen, die mangels passender Wörter fehlen. Gibt es nichts zu berichten: „Keine Besonderheiten.“

## Antwortformat

Du hast keinen Zugriff auf Dateien und kannst keine Befehle ausführen. Antworte mit genau zwei Codeblöcken und sonst nichts:

1. Ein Block ```` ```json ```` mit dem Eintrag der Einheit (Abschnitt „Ausgabe“).
2. Ein Block ```` ```markdown ```` mit dem Bericht.

Das JSON muss gültig sein: doppelte Anführungszeichen, keine Kommentare, kein Komma nach dem letzten Element. Schreibe Umlaute und Akzente direkt, nicht als Escape-Folgen.
