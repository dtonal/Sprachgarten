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
5. **Verben nur im Präsens oder Infinitiv:** Bei Verben und bei Wendungen mit Verb (*tener que*, *tycka om*) ist die markierte Form Präsens Indikativ oder Infinitiv (*Ana [[habla]] inglés.*, *Quiero [[aprender]] español.*). Keine Partizipien (*he [[comido]]*), keine Vergangenheit (*Ayer [[hablé]]*, *Vi [[pratade]]*), kein Futur, Konditional, Subjunktiv oder Imperativ. Auch eine Präsensform mit Vergangenheitsbezug im Satz (*Ayer [[visitamos]] el museo.*) zählt als Vergangenheit. Die Lernenden kennen sonst nur die Grundform; andere Zeitformen kommen erst, wenn die App sie als eigene Lerneinheiten einführt (SG-48). Bis dahin gilt diese Regel. Weitere Formen in `otherForms` dürfen andere Zeitformen sein (*Te [[escribo]] mañana.* mit `["escribiré"]`), weil sie nicht verlangt, sondern nur als richtig akzeptiert werden.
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

## Spanisch (`es-ES`)

- Spanisch aus Spanien: *coche*, *ordenador*, *móvil*, *zumo*, *vale*. *vosotros* gehört zum Lernstoff und darf in Sätzen vorkommen (*¿Vosotros venís mañana?*). *ustedes* nur als Höflichkeitsform.
- Perfekt (*he comido*) für heute abgeschlossene Handlungen, wie in Spanien üblich. Das gilt nur außerhalb der Markierung; eine markierte Verbform ist nach Regel 5 Präsens oder Infinitiv. Auch bei *haber* zählt nur die markierte Form: *Hoy [[he]] comido.* ist Präsens von *haber* und erlaubt.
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
