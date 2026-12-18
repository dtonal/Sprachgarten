# Arbeitsanweisung: Lexikon-Einträge anreichern (SG-10.4)

Diese Anweisung ist der Prompt für die Anreicherung der Rohlisten. Das Probepaket hat Claude in Claude Code danach angereichert, alle weiteren Pakete gehen mit ihr über die Batch-API (`enrich_batch.py`, doc-3 E15). Wer ein Paket anreichert, liest diese Datei vollständig, dazu doc-7 (Austauschformat) und die Beispiele unter `tools/lexicon/examples/`. Den Ablauf mit den Befehlen beschreibt `tools/lexicon/README.md`, Abschnitt „Anreicherung“.

## Aufgabe

Eingabe ist `package-NNN.input.json`: eine Lexikon-Datei im Austauschformat mit bis zu 50 Einträgen im Stand `raw`. Ausgabe ist `package-NNN.output.json` im selben Ordner: dieselbe Datei mit denselben Einträgen in derselben Reihenfolge, jeder Eintrag im Stand `enriched` oder, in Ausnahmen, `deprecated`.

Die Lernenden sind deutschsprachige Anfänger. Person A lernt Spanisch aus Spanien (`es-ES`), Person B Standardschwedisch (`sv-SE`). Alles, was ein Eintrag zeigt, muss für sie stimmen und verständlich sein. Lieber ein einfacher, sicher richtiger Satz als ein origineller.

## Was nicht geändert wird

- `id`, `kind`, `lemma`, `rank` und `level` bleiben genau so, wie sie sind. Die Prüfung bricht sonst ab.
- `synonyms` werden nicht gesetzt. Synonyme ergeben sich erst über alle Pakete hinweg und werden in der Gesamtprüfung (`enrich.py status`, Regeln P7 und P8) ergänzt.
- Keine Felder erfinden, die doc-7 nicht kennt. Unbekannte Felder sind verboten.

## Felder, die ergänzt werden

### `meanings` (Pflicht)

- Deutsche Bedeutungen als Liste, die häufigste und für Anfänger wichtigste zuerst. Die erste ist die Hauptbedeutung: Sie steht in Stufe 1 und 2 als Antwortoption und ist in Stufe 3 die Aufgabe.
- Ein bis vier Bedeutungen. Nur Bedeutungen, die bei einem Anfänger-Wortschatz wirklich vorkommen; keine Fachsprache, keine seltenen Lesarten.
- Nomen mit deutschem bestimmtem Artikel: `das Haus`, `die Frau`. Nomen, die nur im Plural vorkommen: `die Brille`, `die Ferien`.
- Verben im Infinitiv ohne „zu“: `sprechen`. Reflexive Verben mit „sich“: `sich freuen`.
- Adjektive in der Grundform: `schnell`.
- Funktionswörter (Präpositionen, Konjunktionen, Pronomen, Determinative) mit ihrer häufigsten deutschen Entsprechung: `von`, `und`, `dieser`. Auch bei Pronomen eine deutsche Wortform, keine grammatische Beschreibung: `ihn`, `es` mit Hinweis statt „Objektpronomen 3. Person“.
- Kleinschreibung außer bei deutschen Nomen.

### `hint` (bei Bedarf)

Die Hauptbedeutung plus Hinweis muss innerhalb einer Sprache eindeutig sein (doc-4 R7.3). Ein Hinweis ist nötig, wenn ein anderes häufiges Wort derselben Sprache dieselbe deutsche Hauptbedeutung haben könnte, typisch bei:

- Wörtern verschiedener Wortarten mit derselben Übersetzung (*rápido* „schnell“ als Adjektiv, *rápidamente* als Adverb): Hinweis `Adjektiv` bzw. `Adverb`.
- Spanisch *ser*/*estar* („sein“): `dauerhaft, Eigenschaft` bzw. `Zustand, Ort`.
- Spanisch *saber*/*conocer* („wissen“/„kennen“), *pedir*/*preguntar* („bitten“/„fragen“), *por*/*para* („für“).
- Schwedisch *veta*/*känna*/*kunna*, *ligga*/*stå*/*sitta*, *åka*/*gå*/*köra*.

Der Hinweis ist kurz (ein bis drei Wörter), auf Deutsch, ohne Klammern und ohne Punkt am Ende. Wo kein Verwechslungsrisiko besteht, kein Hinweis.

### `gender` und `articles` (nur Nomen)

- `gender` ist für Nomen Pflicht. Ein Wert, oder zwei, wenn das Wort mit beiden Genera dieselbe Bedeutung hat (*el/la estudiante*). Der Wert aus der Rohliste ist verrauscht und wird geprüft und korrigiert. Nomen mit eigener weiblicher Form (*amigo*/*amiga*) bekommen nur das Genus des Lemmas.
- `articles` nur für Ausnahmen, die das Sprachmodul nicht aus dem Genus ableiten kann. Spanisch: feminine Nomen mit betontem a- oder ha- am Anfang (*el agua*: `["el", "un"]`). Nomen nur im Plural (*las gafas*: `["las", "unas"]`).
- Ist ein Eintrag als Nomen getaggt, aber eigentlich etwas anderes (oder umgekehrt), wird `pos` korrigiert. Dann gelten die Regeln der richtigen Wortart; `gender` und `articles` sind bei anderen Wortarten verboten.

### `examples` (Pflicht)

Ein bis zwei Beispielsätze je Eintrag. Für Verben und häufige Wörter mit mehreren wichtigen Bedeutungen sind zwei Sätze gut, sonst reicht einer.

Regeln für jeden Satz:

1. **Kurz und einfach:** höchstens 10 Wörter, ein Hauptsatz. Nur Wörter, die ein Anfänger früher lernt als das Zielwort, also möglichst sehr häufige Wörter. Keine Namen außer sehr einfachen (*Ana*, *Erik*).
2. **Natürlich und richtig:** Ein Satz, wie ihn eine Muttersprachlerin aus Spanien bzw. Schweden im Alltag sagen würde. Keine wörtlich aus dem Deutschen übertragenen Sätze.
3. **Markierung nach doc-7 F6:** genau eine Stelle `[[…]]`, die das Zielwort in der Form enthält, in der es im Satz steht. Bei Nomen nur das Nomen, ein Artikel bleibt außerhalb (*El [[agua]] está fría.*). Schwedische Nomen mit angehängtem Artikel werden ganz markiert (*[[Huset]] är gammalt.*). Bei Wendungen die ganze Wendung (*Hoy [[tengo ganas de]] salir.*). Außerhalb der Markierung keine eckigen Klammern.
4. **Lücke eindeutig:** Wer die deutsche Übersetzung liest, soll genau auf das Zielwort und seine Form im Satz kommen. Sätze vermeiden, in die ebenso gut ein anderes Wort passt.
5. **Zeitformen der Verben:** Spanisch: Jeder Satz trägt die Einheiten, die er voraussetzt (Abschnitt „Kennzeichnung und Formangaben“). Deshalb darf die markierte Form jede Zeitform aus dem Katalog sein (doc-11 G16.1); die App zeigt den Satz erst, wenn die Einheiten freigeschaltet sind. Bevorzugt werden trotzdem Präsens und Infinitiv, weil Sätze mit wenigen und frühen Einheiten früher sichtbar werden. Ein Verb erreicht Stufe 4 der Wortleiter nur mit einem Satz, dessen markierte Form der Infinitiv ist (doc-11 G11.4); bei zwei Sätzen ist deshalb möglichst einer ein Infinitiv-Satz. Nicht erlaubt bleiben Formen außerhalb des Katalogs (Futur, Konditional, Subjunktiv, verneinter Imperativ). Schwedisch hat keinen Katalog: Dort ist die markierte Form bei Verben und Wendungen mit Verb (*tycka om*) Präsens oder Infinitiv (*Vi [[pratar]] svenska.*), keine Vergangenheit, kein Supinum oder Futur. Weitere Formen in `otherForms` dürfen in beiden Sprachen andere Zeitformen sein (*Te [[escribo]] mañana.* mit `["escribiré"]`), weil sie nicht verlangt, sondern nur als richtig akzeptiert werden.
6. **`otherForms`:** Passen grammatisch und inhaltlich weitere Formen in die Lücke (z. B. eine andere Zeitform, die zur Übersetzung passt, oder *tú*-Form bei offenem Subjekt), stehen sie in `otherForms`. Nicht die markierte Form selbst wiederholen. Besser einen Satz wählen, in dem die Form eindeutig ist.
7. **Übersetzung:** natürliches Deutsch, sinngemäß, ganzer Satz, ohne Klammern.
8. **Lückensatz muss eine Lücke lassen:** Die Markierung ist nie der ganze Satz.
9. **Satzanfang:** Steht das Zielwort am Satzanfang, wird es groß geschrieben markiert (*[[Hoy]] hace calor.*). Das ist in Ordnung, aber eine Stelle mitten im Satz ist besser.
10. **Wendungen, die selbst ein ganzer Satz sind** (*¿qué tal?*, *hur mår du?*), bekommen eine leere Liste `"examples": []`. Ein Lückensatz ist für sie nicht sinnvoll (doc-7 F3).

### `alternatives` (bei Bedarf)

Weitere gültige Schreibweisen des Lemmas, die in Stufe 3 als richtig gelten (*vídeo*/*video*, schwedisch *idag*/*i dag*). Keine Synonyme, keine Flexionsformen.

### `usageNote` (bei Bedarf)

Kurzer deutscher Hinweis für die Anzeige, wenn er Anfängern wirklich hilft. Vor allem zur Sprachvariante (doc-3 E14): *In Lateinamerika meist: el carro*. Einträge, die schon eine `usageNote` haben, behalten sie, wenn sie stimmt.

### `tags` (optional)

Themen in Kleinbuchstaben mit Bindestrich (`essen-trinken`, `familie`, `wohnen`, `zeit`, `zahlen`, `reisen`, `koerper`, `arbeit`, `natur`, `kleidung`, `gefuehle`). Nur bei Nomen, Verben und Adjektiven mit klarem Thema; Funktionswörter bekommen keine Tags.

### `pos` (Korrektur)

Ist die Wortart aus der Rohliste falsch, wird sie korrigiert. Maßgeblich ist der Gebrauch, den ein Anfänger zuerst lernt. Beispiele: *eso* ist ein Pronomen, *nada* ein Pronomen. Die Prüfung meldet jede Änderung als Warnung zur Kontrolle.

## Kennzeichnung und Formangaben (Formatversion 2, nur Sprachen mit Katalog)

Für Spanisch gibt es einen Katalog der Grammatik-Einheiten (`tools/lexicon/grammar/es.catalog.json`, doc-11 G3, im Prompt enthalten). Jeder Satz eines angereicherten Eintrags trägt seine Einheiten, Verben, Nomen und Adjektive tragen Formangaben (doc-7 F10). Schwedisch hat keinen Katalog: Dort gibt es weder `units` noch `inflection`.

### `units` je Beispielsatz (Pflicht)

Die Liste nennt die Einheiten, die ein Lernender kennen muss, um den Satz zu verstehen (doc-11 G11.1). Die App zeigt den Satz erst, wenn alle diese Einheiten freigeschaltet sind. Das Werkzeug prüft die Liste gegen eigene Regeln (doc-11 G12); bei strengen Einheiten ist jede Abweichung ein Fehler.

1. **Immer `es.satz.aussage`**, auch in Fragen. Die Liste ist nie leer.
2. **Jede Einheit, deren Muster im ganzen Satz vorkommt**, nicht nur am Zielwort: alle Verbformen, Artikel, Begleiter, Fragen, Verneinung, Pronomen, Nebensätze. Maßgeblich ist die Form im Satz, nicht das Verb: *tengo* ist `es.praes.yo-unreg`, *tienes* `es.praes.stamm-ie`, *tenemos* `es.praes.er-ir`. Eine Form von *ser*, *estar* oder *ir* im Präsens ist `es.verb.ser`, `es.verb.estar` bzw. `es.verb.ir`, keine Präsens-Einheit.
3. **Nur, was wirklich im Satz steht.** Voraussetzungen einer genannten Einheit kommen nicht zusätzlich in die Liste (doc-11 G11.1); eine strenge Einheit, die das Werkzeug im Satz nicht findet, ist ein Fehler. Ein Infinitiv allein braucht keine Form-Einheit.
4. **Häufige Fälle:** *el, la, un, una* vor einem Nomen: `es.nomen.genus-artikel`; Plural von Nomen oder *los, las, unos, unas*: `es.nomen.plural`; *mi, tu, su, nuestro, vuestro*: `es.det.possessiv`; *este, ese, aquel, esto, eso*: `es.det.demonstrativ`; *mucho, poco, otro, todo, algún, ningún*: `es.det.mengen`; *¿…?* mit Fragewort am Anfang: `es.frage.wort`, sonst `es.frage.janein`; *no* vor dem Verb: `es.neg.no`; *nada, nadie, nunca, ni*: `es.neg.doppelt`; *hay*: `es.verb.hay`; *ir a* + Infinitiv: `es.futur.ir-a`; *tener que*, *hay que* + Infinitiv: `es.verb.tener-que`; *querer, poder, saber, necesitar* + Infinitiv: `es.verb.modal-inf`; *he, has, ha* … + Partizip: `es.perf.regular` bzw. `es.perf.partizip-unreg`; *estar* + Gerundium: `es.verb.estar-gerundio`; *usted*: `es.pron.usted`; Adjektiv, das sich nach dem Nomen richtet: `es.adj.kongruenz`.
5. **Feste Wendungen zählen als Ganzes** (doc-11 G11.3). Steht eine feste Wendung des Lexikons im Satz (die Liste kommt mit dem Paket), zählt ihr Muster nicht: *Me [[llamo]] Ana.* zu *llamarse* braucht `es.praes.ar` und `es.verb.reflexiv`, aber in einem Satz zur Wendung *me llamo* nur `es.satz.aussage`. Muster außerhalb der Wendung zählen wie sonst: *No me llamo Ana.* braucht zusätzlich `es.neg.no`.
6. Nur Einheiten-IDs aus dem Katalog, ohne Doppelte.

### `inflection` (Verben, Nomen, Adjektive)

Aus `inflection` erzeugt das Werkzeug die Formtabelle des Eintrags (doc-11 G15). Regelmäßiges bildet es selbst, auch Schreibregeln (*busqué*, *cojo*, *leyó*, *construyo*). `inflection` beschreibt nur, was davon abweicht (doc-7 F10).

- **Pflicht** bei Verben, Nomen und Adjektiven. Bei Begleitern nur für *mi, tu, su, nuestro, vuestro, este, ese, aquel, mucho, poco, otro, todo, alguno, ninguno*. Bei allen anderen Wortarten, bei Pronomen und bei Wendungen kein `inflection`.
- **`paradigm`:** Verben nach der Endung des Infinitivs `ar`, `er` oder `ir`, reflexive Verben ohne *se* (*levantarse*: `ar`); Nomen `noun`, Adjektive `adjective`, Begleiter `determiner`.
- **`patterns`:** nur Unregelmäßigkeiten aus der Liste unten, höchstens ein Stammwechsel. Ein regelmäßiges Wort hat kein `patterns`.
- **`forms`:** nur Zellen, deren Form von der Regel abweicht, jede Form ein einzelnes Wort ohne Pronomen und ohne Hilfsverb. Jede Abweichung muss ein Muster erklären, und jedes Muster mit Pflichtzelle braucht mindestens eine Form (Prüfregel P12). Zellen: `pres.1sg` … `pres.3pl`, ebenso `indef.*` und `impf.*`, dazu `part`, `ger`, `imp.2sg`, `imp.2pl`, `imp.3sg`, `imp.3pl`; bei Nomen `sg`, `pl`; bei Adjektiven und Begleitern `m.sg`, `f.sg`, `m.pl`, `f.pl`. Das Perfecto entsteht aus *haber* und `part`.

| Muster | für | Bedeutung | `forms` |
|---|---|---|---|
| `stamm-ie` | ar, er, ir | e → ie im betonten Stamm (*pienso*) | keine nötig |
| `stamm-ue` | ar, er, ir | o → ue, u → ue im betonten Stamm (*duermo, juego*) | keine nötig |
| `stamm-i` | ir | e → i im betonten Stamm (*pido*) | keine nötig |
| `akzent-iu` | ar, er, ir | betontes i oder u des Stamms bekommt einen Akzent (*envío, actúo*) | keine nötig |
| `yo-unreg` | ar, er, ir | unregelmäßige yo-Form (*tengo, hago*) | `pres.1sg` |
| `praes-unreg` | ar, er, ir | weitere unregelmäßige Präsensformen (*soy, voy*) | die abweichenden `pres.*` |
| `indef-unreg` | ar, er, ir | unregelmäßiges Indefinido; aus einem starken Stamm in `indef.1sg` (*tuve*) folgen die übrigen Formen | mindestens `indef.1sg` |
| `impf-unreg` | ar, er, ir | unregelmäßiges Imperfecto (*era, iba, veía*) | die abweichenden `impf.*` |
| `part-unreg` | ar, er, ir | unregelmäßiges Partizip (*hecho, visto*) | `part` |
| `ger-unreg` | ar, er, ir | unregelmäßiges Gerundium (*yendo, pudiendo*) | `ger` |
| `imp-unreg` | ar, er, ir | unregelmäßiger Imperativ (*ten, haz, sal*) | die abweichenden `imp.*` |
| `plural-unreg` | noun | unregelmäßiger Plural | `pl` |
| `nur-plural` | noun | nur Plural (*gafas*), das Lemma ist der Plural | keine |
| `ohne-plural` | noun | kein Plural (*salud*) | keine |
| `fem-a` | adjective, determiner | Femininum auf -a nach Konsonant (*español, española*) | keine |
| `unveraenderlich` | adjective, determiner | eine Form für alle Zellen (*gratis*) | keine |
| `adj-unreg` | adjective, determiner | unregelmäßige Formen (*esta, aquella*) | die abweichenden Zellen |

Beispiele: *hablar* `{"paradigm": "ar"}`; *tener* `{"paradigm": "er", "patterns": ["stamm-ie", "yo-unreg", "indef-unreg", "imp-unreg"], "forms": {"pres.1sg": "tengo", "indef.1sg": "tuve", "imp.2sg": "ten"}}`; *casa* `{"paradigm": "noun"}`; *rojo* `{"paradigm": "adjective"}`; *este* `{"paradigm": "determiner", "patterns": ["adj-unreg"], "forms": {"m.pl": "estos", "f.sg": "esta", "f.pl": "estas"}}`.

## Spanisch (`es-ES`)

- Spanisch aus Spanien: *coche*, *ordenador*, *móvil*, *zumo*, *vale*. *vosotros* gehört zum Lernstoff und darf in Sätzen vorkommen (*¿Vosotros venís mañana?*). *ustedes* nur als Höflichkeitsform.
- Perfekt (*he comido*) für heute abgeschlossene Handlungen, wie in Spanien üblich. Jede Zeitform im Satz wird gekennzeichnet (Abschnitt „Kennzeichnung und Formangaben“), auch außerhalb der Markierung.
- Akzente und Satzzeichen vollständig: *¿…?*, *¡…!*, *está*, *más*, *qué*.
- Lateinamerikanisch geprägte Lemmata, die in der Liste stehen geblieben sind (z. B. mit `usageNote` „In Spanien meist …“), werden mit Bedeutung und spanischem Satz angereichert, die `usageNote` bleibt.

## Schwedisch (`sv-SE`)

- Standardschwedisch aus Schweden, keine finnlandschwedischen Formen.
- Genus: `common` für *en*-Wörter, `neuter` für *ett*-Wörter.
- Verben: Das Lemma ist der Infinitiv ohne *att*. Partikelverben (*tycka om*) werden im Satz zusammenhängend markiert; trennt die Satzstellung sie, einen anderen Satz wählen.
- Wortstellung (V2, Stellung von *inte*) besonders sorgfältig prüfen.

## Wenn ein Eintrag nicht passt

- **Falsches Lemma** (Fehllemmatisierung, Wort gibt es in dieser Form nicht, eindeutig ein Eigenname): `status` auf `deprecated` setzen, die übrigen Felder unverändert lassen, nichts ergänzen. Zeigt ein anderer aktiver Eintrag dasselbe Lernziel, `replacedBy` auf dessen ID setzen. Im Bericht (unten) begründen.
- **Zwei Lernziele in einem Eintrag** (*banco* als Bank und Sitzbank): Der Eintrag bekommt die Hauptbedeutung. Die zweite Bedeutung im Bericht vorschlagen; neue Einträge entstehen nicht im Paket, sondern über die Kuration.
- **Unsicherheit** bei Genus, Bedeutung oder Satz: das sicherste einfache Beispiel wählen und den Eintrag im Bericht nennen.

## Bericht

Zu jedem Paket gehört eine kurze Notiz `package-NNN.notes.md` im selben Ordner: welche Einträge veraltet sind und warum, vorgeschlagene Aufteilungen, Unsicherheiten und Korrekturen von Wortart oder Genus. Sie hilft bei der Stichprobe und bei späteren Durchläufen.

## Prüfung

Nach dem Schreiben `enrich.py check` ausführen. Fehler werden behoben. Warnungen werden einzeln angesehen: Unregelmäßige Formen (*es* zu *ser*) sind in Ordnung, ein zu langer Satz oder ein Nomen ohne deutschen Artikel wird korrigiert. Erst dann `enrich.py merge`.
