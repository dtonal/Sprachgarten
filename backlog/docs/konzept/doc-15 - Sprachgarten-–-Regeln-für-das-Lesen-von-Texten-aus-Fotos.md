---
id: doc-15
title: Sprachgarten – Regeln für das Lesen von Texten aus Fotos
type: specification
created_date: '2026-12-28T10:18:42Z'
tags:
  - konzept
  - ki
  - lernlogik
---
# Sprachgarten – Regeln für das Lesen von Texten aus Fotos

*Ergebnis von SG-97 · Grundlage: doc-2 (2, 8), doc-3 (E9, E16, E20), doc-4 (R5.1, R6.1), doc-8 (S4.3), doc-11 (G18.1), doc-12 (I3.3, I3.5, I7.3, I8, I9, I11, I12), doc-13 (P1, P3, P4, P5, P8, P9) · Status: entschieden als Startstand (28.12.2026, Entscheidungen des Entwicklers), wird nach den ersten Wochen Nutzung nachjustiert*

<!-- INDEX:BEGIN -->
**Index** (Abschnitte mit Kurzinhalt; bei Widerspruch gilt der Abschnitt; geprüft von `tools/docs/check_index.py`)

- **T1** Ablauf aus Sicht von Person A — Modus „Text lesen“ im Bereich „Foto“: Foto, Screenshot, geteilter oder eingefügter Text
  - **T1.1** Abgrenzung zur Foto-Lektion (doc-13) — Ziel, Quelle, Inhalt und Wirkung beider Modi im Vergleich
- **T2** Anfrage und Ausgabeformat — Inhalt der Anfrage und der Antwort
  - **T2.1** Was in die Anfrage geht — Arbeitsanweisung, aufbereitetes Bild oder Text, bekannter Wortschatz
  - **T2.2** Was die KI liefert — Status, Titel, Sätze mit Übersetzung und Erklärungen, Glossar
  - **T2.3** Ausgabeformat, Grenzen, Wartezeit und Kosten — JSON nach Schema, höchstens 40 Sätze, Schätzung von Dauer und Kosten
- **T3** Prüfung der Antwort — offline vor jeder Anzeige: Schema, Sätze, Glossar
- **T4** Anzeige und Lesehilfe — Leseansicht, Antippen, offline lesbar
  - **T4.1** Leseansicht — Titel, Quelle, Text in Absätzen, Übersetzung je Satz zum Aufdecken
  - **T4.2** Antippen eines Worts — Angaben aus Lexikon, eigenen Wörtern oder Glossar wie in „Lesen“
  - **T4.3** Offline wieder lesbar — alles Angezeigte liegt in `content.db`
  - **T4.4** Erst hören (SG-127) — Lesetext verdeckt Satz für Satz hören, wie in „Lesen“
- **T5** Wörter in Vormerkung, Sammelliste und eigene Wörter — Person A wählt einzeln, was sie lernen will
  - **T5.1** Grundsatz — nichts kommt automatisch ins Training, kein Lernstand
  - **T5.2** Aktionen je Wort — Karte je Stand: vormerken, sammeln, als eigenes Wort übernehmen
  - **T5.3** Als eigenes Wort übernehmen — Formular vorbefüllt aus dem Glossar, ohne weitere Anfrage
  - **T5.4** Zurücknehmen — eigene Vormerkungen und Funde dieses Texts zurücknehmen
  - **T5.5** Vorschläge „Wörter aus diesem Text“ — bis zu 8 neue Lexikonwörter und Glossar-Wörter, nichts vorausgewählt
  - **T5.6** Lerner-DB ohne Wortinhalte — nur IDs, Nummern und Merkmale
- **T6** Datenschutz — was gesendet wird, Platzhalter, was bleibt, Hinweis
  - **T6.1** Was an den Anbieter geht — nur bestätigte Bilder oder Texte; Bilder ohne Metadaten, aber vollständig
  - **T6.2** Platzhalter — App ersetzt E-Mail und Telefon vor dem Senden, KI ersetzt Namen im Ergebnis
  - **T6.3** Was auf dem Gerät bleibt — Bild nach der Verarbeitung gelöscht
  - **T6.4** Hinweis für Person A — Text des einmaligen Hinweises vor dem ersten Lesetext
- **T7** Ohne Netz und bei Fehlern — Verhalten ohne Key, ohne Netz, bei Limit und Fehlern
- **T8** Ablage und Archiv — Bild im Cache, Lesetexte in `content.db`, Vormerkungen und Protokolle in der Lerner-DB
- **T9** Protokolle, Melden und Einbau — Anfrageprotokoll, Lesedaten, Melden, Sitzung
  - **T9.1** Anfrageprotokoll (doc-12 I11.3) — neue Art „Text lesen“ mit Zahlen ohne Text
  - **T9.2** Lesedaten (wie doc-12 I11.2) — je Öffnung und je angetipptem Wort, ohne Wortinhalte
  - **T9.3** Melden — je Satz und für den ganzen Text, gemeldeter Satz bleibt markiert stehen
  - **T9.4** Einbau in Sitzung und Lernstand — außerhalb der Sitzung, neue Wörter nur über Vormerkungen
- **T10** Datenquellen in der App — Teilen aus anderen Apps (Manifest), Zwischenablage nur auf Tippen, Lexikon-Wünsche mit Herkunft `text`
- **T11** Konfiguration — Startwerte wie Bildgröße 2048 px, 3000 Zeichen, 40 Sätze
- **T12** Aufteilung — Aufgaben von `core.ai`, `core.learner`, `core.data`, `core.ui`, Sprachmodul und `tools/lexicon`
- **T13** Bewusst nicht im ersten Ausbau — Texterkennung auf dem Gerät, mehrere Bilder und weitere spätere Punkte
- **T14** Umsetzungs-Tasks (Meilenstein m-2) — SG-112 bis SG-116
<!-- INDEX:END -->

Person A will echte spanische Texte lesen: eine Speisekarte, ein Schild, eine Buchseite, einen Artikel im Netz. Sie fotografiert den Text, macht einen Screenshot oder teilt den Text aus einer anderen App, und die App zeigt ihn satzweise mit Übersetzung, kurzen Erklärungen, Antippen und Vorlesen. Dabei kann Person A Wörter aus dem Text ins Training übernehmen. **Verstehen und Wörter sammeln sind gleichwertige Ziele** (Entscheidung des Entwicklers). Das führt direkt zum Ziel „Texte lesen“ (doc-2 Abschnitt 2), mit echten Texten statt erzeugter Geschichten.

Dieses Dokument regelt, was gegenüber der Foto-Lektion aus doc-13 und den Geschichten aus doc-12 anders ist. Was dort steht, gilt weiter, soweit hier nichts anderes steht: Anbindung über `core.ai` und `AiService` mit Key und Tageslimit (doc-3 E16), Aufbereitung des Bilds ohne Metadaten (doc-13 P9.1), Formabgleich und Antippen (doc-12 I3.3, I7.3), Vormerkungen, eigene Wörter und Sammelliste (doc-13 P3.3 bis P5), Inhalts-DB als Zwischenspeicher (doc-12 I12). **Gelesene Texte ergänzen das Training, sie ersetzen es nie.** Ohne Netz, ohne Key oder bei Fehlern läuft das Training unverändert.

Zunächst nur Spanisch. Alle Zahlen sind Startwerte und stehen als benannte Konfiguration in T11.

**Begriffe:**

- **Lesetext:** ein spanischer Text, den Person A in die App bringt, als Foto, Screenshot oder geteilter bzw. eingefügter Text, zusammen mit dem, was die KI dazu liefert (T2.2). Er wird gelesen, nie bewertet.
- **Satz:** die kleinste Einheit eines Lesetexts mit eigener Übersetzung. Bei Fließtext ein Satz, bei Speisekarten, Schildern und Listen eine Zeile oder ein Eintrag.
- **Erklärung:** ein kurzer deutscher Hinweis der KI zu einer schwierigen Form, Wendung oder Bedeutung in einem Satz (*„se puede“: unpersönlich, „man kann“*).
- **Platzhalter:** der Ersatz für eine personenbezogene Angabe im gelieferten Text, z. B. `[Name]` (T6.2).
- **Gefunden**, **bekannt**, **Lexikon-Wunsch:** wie in doc-13 (Begriffe).

---

## T1 – Ablauf aus Sicht von Person A

1. **Einstieg:** Der Bereich „Foto“ (doc-13 P1) bekommt zwei Modi: **„Übungen“** (die Foto-Lektion aus doc-13) und **„Text lesen“** (dieses Dokument). Ein Umschalter oben im Bereich wählt den Modus; die App merkt sich den zuletzt gewählten in den Einstellungen des Geräts. Im Modus „Text lesen“ stehen „Foto aufnehmen“, „Aus der Galerie“, **„Text einfügen“** und die Liste der gelesenen Texte (T8). Eine Schwelle wie bei „Lesen“ (doc-12 I3.6) gibt es nicht: Ein fremder Text richtet sich nicht nach dem Wortschatz, die Übersetzung hilft auch am Anfang.
2. **Hinweis beim ersten Mal:** Vor dem ersten Lesetext zeigt die App einmal den Hinweis aus T6.4 und wartet auf „Verstanden“. Er ist unabhängig vom Hinweis der Foto-Lektion, weil er mehr sagt (Angaben Dritter, gespeicherter Text).
3. **Quelle wählen:**
   - **Foto oder Screenshot:** „Foto aufnehmen“ und „Aus der Galerie“ arbeiten wie in doc-13 P1 Schritt 3. Ein Screenshot liegt in der Galerie.
   - **Text einfügen:** Ein Textfeld mit dem Inhalt der Zwischenablage, falls dort Text liegt. Person A kann ihn kürzen oder ändern, bevor sie sendet.
   - **Teilen aus einer anderen App:** Teilt Person A Text oder ein Bild (z. B. direkt aus der Vorschau eines Screenshots) mit Sprachgarten, öffnet sich der Bereich „Foto“ im Modus „Text lesen“ mit der Vorschau bzw. dem Textfeld. Nichts geht ohne Bestätigung hinaus.
4. **Vorschau und Senden:** Die Vorschau zeigt das Bild bzw. den Text mit **„Text lesen“** und „Anderes Foto“ bzw. „Abbrechen“, darunter in einer Zeile, dass das Bild bzw. der Text an Anthropic (Claude) geht. Beim eingefügten Text zeigt das Feld die Zahl der Zeichen und ab der Grenze aus T2.3 „Höchstens 3000 Zeichen, bitte kürzen“; „Text lesen“ ist dann gesperrt. Im Modus „Übungen“ bleibt die Vorschau wie in doc-13 mit „Senden“.
5. **Warten:** Wartehinweis wie bei der Foto-Lektion, mit der Dauer aus T2.3 („bei einer ganzen Seite bis zu einer Minute“). „Abbrechen“ beendet nur das Warten; die Anfrage läuft zu Ende, ein bestandener Lesetext landet ungeöffnet in der Liste (wie doc-13 P1 Schritt 5). Danach wird das Bild gelöscht (T6.3).
6. **Lesen:** Der Lesetext öffnet sich in der Leseansicht (T4): spanischer Text satzweise, Übersetzung und Erklärungen zum Aufdecken, Antippen, Vorlesen.
7. **Wörter übernehmen:** Beim Antippen eines Worts und in der Liste „Wörter aus diesem Text“ unter dem Text merkt Person A Wörter zum Training vor, sammelt sie fürs Lexikon oder übernimmt sie als eigenes Wort (T5).
8. **Später:** Ein Lesetext aus der Liste lässt sich jederzeit wieder lesen, auch ohne Netz (T8).

Ohne Key, ohne Netz oder bei erreichtem Tageslimit sind die drei Quellen und das Teilen deaktiviert bzw. enden mit Hinweis (T7). Die Liste der Lesetexte bleibt nutzbar.

### T1.1 Abgrenzung zur Foto-Lektion (doc-13)

| | Foto-Lektion (doc-13) | Text lesen (doc-15) |
|---|---|---|
| Ziel | neue Wörter aus einer Alltagssituation üben | einen echten Text verstehen und Wörter daraus sammeln |
| Quelle | Foto oder Bild aus der Galerie | Foto, Screenshot, geteilter oder eingefügter Text |
| Inhalt | auch Dinge ohne Text (Marktstand) | nur Text; ohne Text `nothing_found` |
| Länge | höchstens 12 Wörter, 6 kurze Texte | bis zu einer ganzen Seite (T2.3) |
| Ergebnis | Wörter mit Übungen, bewertet in der Lektion | Text mit Übersetzung und Erklärungen, nie bewertet |
| Wörter ins Training | alle neuen vorausgewählt, abwählbar | nichts vorausgewählt, Person A wählt einzeln (T5) |
| Angaben Dritter | Foto wird nicht ausgewertet (`unsuitable`) | zugelassen, Namen werden im Ergebnis ersetzt (T6) |
| Bewertete Sätze | ja, nur mit bekannter Grammatik (P6.3) | keine |

Beide Modi teilen sich die Aufnahme, die Aufbereitung des Bilds, die Sperren aus doc-13 P8, das Tageslimit und den Weg der Wörter in Vormerkung, Sammelliste und eigene Wörter. Aus einem Lesetext entsteht keine Foto-Lektion und umgekehrt; wer Wörter eines Texts üben will, merkt sie vor.

**Begründung:** Ein zweiter Modus im Bereich „Foto“ hält den Startbildschirm schlank, nutzt die vorhandene Aufnahme und macht den Unterschied vor dem Senden deutlich: Erst die Wahl entscheidet, welche Arbeitsanweisung die KI bekommt. Ein eigener Bereich wäre doppelt, und „Lesen“ bietet erst ab 150 bekannten Wörtern etwas an (doc-12 I3.6). Geteilter Text spart bei Webseiten und Artikeln das Bild ganz; eine Texterkennung auf dem Gerät ist nicht nötig, weil ein Bild ohnehin an die KI geht und sie schräg fotografierte Seiten besser liest (Entscheidungen des Entwicklers).

## T2 – Anfrage und Ausgabeformat

### T2.1 Was in die Anfrage geht

| Daten | Inhalt |
|---|---|
| Arbeitsanweisung | `text-reading.md` und `text-reading.es.md` mit Schema `text-reading.schema.json` im aktuellen Asset-Ordner der Arbeitsanweisungen (CLAUDE.md, doc-12 I5) |
| Bild (bei Foto und Screenshot) | aufbereitet wie doc-13 P9.1 (gedreht, verkleinert, neu als JPEG ohne Metadaten), lange Seite höchstens 2048 Pixel (`readingMaxImageEdgePx`) |
| Text (bei geteiltem oder eingefügtem Text) | der Text aus dem Feld nach der Vorab-Ersetzung aus T6.2, höchstens `readingMaxPastedChars` Zeichen |
| Freigeschaltete Einheiten | IDs und Namen wie in doc-12 I5, damit die Erklärungen vor allem Formen aufgreifen, die Person A noch nicht gelernt hat |

Aus der App gesendet werden nicht: der bekannte Wortschatz, Lernstufen, FSRS-Daten, Antworten, die Sammelliste, Namen von Person A und Geräte- oder Nutzerkennungen. Was das Bild oder der Text selbst enthält, geht mit, auch Angaben Dritter (T6.1). Bei eingefügtem Text geht kein Bild an den Anbieter.

**Begründung zu 2048 Pixeln:** Eine Buchseite oder ein langer Screenshot hat kleine Schrift; mit 1568 Pixeln (Foto-Lektion) wird sie unsicher lesbar. 2048 × 1536 Pixel kosten ⌈2048/28⌉ × ⌈1536/28⌉ = 74 × 55 = 4.070 Bild-Tokens und liegen unter der Grenze von 4.784 (doc-13 P12). Der bekannte Wortschatz fehlt, weil die App Antippen und Vorschläge selbst mit dem Lexikon löst (T4, T5); er würde nur Eingabe-Tokens kosten.

### T2.2 Was die KI liefert

- **Status:** `ok`, `nothing_found` (kein spanischer Text zu lesen) oder `unsuitable` (Ausweise, Bank-, Zahlungs- oder Gesundheitsunterlagen, Zugangsdaten, T6.1).
- **Titel:** ein kurzer deutscher Titel, was der Text ist („Speisekarte eines Restaurants“, „Zeitungsartikel über den Hafen“).
- **Absätze mit Sätzen:** der spanische Text wörtlich in Leserichtung, gegliedert in Absätze (bei Speisekarten die Abschnitte), je Satz der Text, eine deutsche Übersetzung, die sinngemäß und natürlich ist, und 0 bis 2 Erklärungen (`readingMaxNotesPerSentence`). Text in anderen Sprachen bleibt weg. Höchstens `readingMaxSentences` Sätze; ist der Text länger, endet die KI nach einem ganzen Satz und setzt `truncated`.
- **Erklärungen:** je Erklärung die Stelle (`phrase`, wörtlich aus dem Satz) und ein deutscher Hinweis mit höchstens 200 Zeichen (`readingMaxNoteChars`). Vorrang haben Formen und Wendungen, deren Einheiten nicht freigeschaltet sind (T2.1), feste Wendungen und Bedeutungen, die sich nicht aus den Einzelwörtern ergeben. Keine Erklärung für Wörter, die nur übersetzt werden müssen; das leistet das Antippen.
- **Glossar:** bis zu `readingMaxGlossaryWords` Wörter, die in einem Grundwortschatz fehlen dürften (seltene Wörter, Fachwörter, Regionales): Form im Text, Grundform, Wortart, bei Nomen Genus, deutsche Hauptbedeutung mit Artikel, weitere Schreibweisen (`alternatives`). Keine Eigennamen, Marken, Zahlen und Preise. Das Glossar dient nur als Rückfall beim Antippen (T4.2) und für die Sammelliste (T5).
- **Platzhalter:** Personenbezogene Angaben stehen in Text und Übersetzung als Platzhalter (T6.2).

### T2.3 Ausgabeformat, Grenzen, Wartezeit und Kosten

JSON nach festem Schema mit strukturierter Ausgabe, `formatVersion` wie doc-12 I6; wie dort sind alle Felder Pflicht, Listen dürfen leer sein:

```json
{
  "formatVersion": 1,
  "status": "ok",
  "title": "Speisekarte eines Restaurants",
  "truncated": false,
  "paragraphs": [
    {
      "sentences": [
        {
          "text": "Pulpo a la gallega con cachelos",
          "translation": "Pulpo nach galicischer Art mit Kartoffeln",
          "notes": [
            { "phrase": "cachelos", "explanation": "Galicisch für in Stücke gekochte Kartoffeln, sonst „patatas cocidas“." }
          ]
        },
        {
          "text": "Se puede pedir media ración.",
          "translation": "Man kann eine halbe Portion bestellen.",
          "notes": [
            { "phrase": "Se puede", "explanation": "Unpersönliches „se“: „man kann“." }
          ]
        }
      ]
    }
  ],
  "glossary": [
    { "form": "cachelos", "lemma": "cachelo", "pos": "noun", "gender": "m", "meaning": "die gekochte Kartoffel", "alternatives": [] }
  ]
}
```

Die Beispiele zeigen das Format; das genaue Schema legt die Umsetzung fest.

| Text | Umfang | Ausgabe (geschätzt) | Dauer (geschätzt) | Kosten (geschätzt) |
|---|---|---|---|---|
| Schild, Etikett | 1 bis 5 Zeilen | 300 bis 600 Tokens | 5 bis 10 s | unter 1 Cent |
| Speisekarte, kurzer Artikel | 15 bis 25 Sätze | 1.500 bis 2.500 Tokens | 15 bis 25 s | etwa 2 bis 3 Cent |
| Buchseite, langer Artikel | bis 40 Sätze (`readingMaxSentences`) | 3.000 bis 5.000 Tokens | 30 bis 50 s | etwa 4 bis 6 Cent |

Grundlage: Sonnet 5.5 kostet 2 USD je Million Eingabe- und 10 USD je Million Ausgabe-Tokens (Preisseite von Anthropic, abgerufen am 28.12.2026; passt zur Probe in doc-3 E16 mit 0,0087 USD). Die Ausgabe liefert rund 130 Tokens je Sekunde (Probe in E16). Eingabe: Arbeitsanweisung und Einheiten etwa 1.500 Tokens, dazu bis 4.070 Bild-Tokens, zusammen etwa 1 Cent. Die Ausgabe ist der größere Teil: Spanischer Text, Übersetzung, Erklärungen und Glossar wachsen mit der Länge.

- **Grenzen:** höchstens 40 Sätze, 2 Erklärungen je Satz, 30 Glossar-Wörter, eingefügter Text höchstens 3000 Zeichen (etwa 450 bis 500 Wörter, eine Buchseite). Die Ausgabe ist auf 8.000 Tokens begrenzt (`readingMaxOutputTokens`), also höchstens 8 Cent Ausgabe je Anfrage.
- **Zeitgrenze:** 90 s (`readingRequestTimeoutSeconds`), weil eine lange Antwort mehr als die 45 s der Foto-Lektion braucht.
- **Monatsbudget:** Bei 10 USD im Monat (doc-3 E16) wären das über 150 ganze Seiten neben den übrigen Anfragen. Das Tageslimit von 20 Anfragen bleibt die eigentliche Bremse; ein Lesetext zählt als eine Anfrage, unabhängig von seiner Länge.
- Die tatsächlichen Werte zeigt das Anfrageprotokoll (T9.1). Werden Seiten oft abgeschnitten oder dauern zu lange, ändern sich die Grenzen, nicht das Format.

## T3 – Prüfung der Antwort

Die App prüft offline, bevor sie etwas zeigt oder speichert:

- **Schema** wie doc-12 I7.1: JSON gültig, `formatVersion` bekannt, Pflichtfelder, Grenzen aus T2.3. Eine Antwort, die als Ganzes nicht passt, wird verworfen (T7). Bei `nothing_found` und `unsuitable` zeigt die App den Grund und speichert nichts.
- **Sätze:** Text und Übersetzung nicht leer. Ein Satz, der durchfällt, entfällt einzeln; ein Absatz ohne Sätze entfällt. Bleibt kein Satz, gilt die Antwort als `nothing_found`.
- **Erklärungen:** Die Stelle muss nach Normalisierung (doc-4 R6.1, Schritte 1 bis 3) im Satz vorkommen, der Hinweis ist nicht leer und nicht länger als die Grenze. Eine Erklärung, die durchfällt, entfällt einzeln.
- **Glossar:** wie die Wörter der Foto-Lektion (doc-13 P3.1): Grundform nicht leer, Wortart aus der Liste des Sprachmoduls, Genus nur bei Nomen, Bedeutung nicht leer, keine Dublette nach Normalisierung; zusätzlich muss die Form im Text vorkommen. Ein Wort, das durchfällt, entfällt einzeln.
- **Keine Prüfung der Grammatik:** Ein Lesetext wird nie bewertet. Er darf deshalb Formen enthalten, deren Einheiten nicht freigeschaltet sind, wie Texte vom Foto (doc-13 P6.2).

Die Zahl der entfallenen Teile und ihre Gründe kommen ohne Text ins Anfrageprotokoll (T9.1).

## T4 – Anzeige und Lesehilfe

### T4.1 Leseansicht

- Oben der Titel, die Quelle („Foto“, „Screenshot“ zählt als Bild; „Eingefügter Text“) und der Hinweis „Übersetzung und Erklärungen von der KI“. Bei `truncated`: „Nur der Anfang des Texts, höchstens 40 Sätze“.
- Darunter der spanische Text in seinen Absätzen, Satz für Satz wie eine Geschichte in „Lesen“ (doc-12 I3.3), Schrift und Abstände nach doc-9.
- **Übersetzung satzweise:** Antippen eines Satzes (oder ein Knopf am Satz) blendet die deutsche Übersetzung darunter ein und wieder aus. Oben steht „Alle Übersetzungen zeigen“ bzw. „verbergen“, damit sich ein Schild oder eine Speisekarte schnell erfassen lässt.
- **Erklärungen:** Ein Satz mit Erklärungen trägt eine unauffällige Marke. Mit der Übersetzung erscheinen darunter seine Erklärungen, je Erklärung die Stelle fett und der Hinweis. Die Stelle ist im spanischen Satz leicht hinterlegt, solange die Übersetzung offen ist.
- **Vorlesen:** ganzer Text oder einzelner Satz per Sprachausgabe (`core.audio`), wie in „Lesen“. Platzhalter liest die App nicht vor.
- **Platzhalter** erscheinen grau in eckigen Klammern und sind nicht antippbar.

### T4.2 Antippen eines Worts

Wie in „Lesen“ (doc-12 I3.3, I3.7): Die Wörter entstehen mit dem Formabgleich aus I7.3 und dem aktuellen Lexikon (`StoryWords`). Die Angaben kommen aus dem Lexikon, sonst aus den eigenen Wörtern (Hinweis „Eigenes Wort“), sonst aus dem Glossar (Hinweis „Erklärung von der KI“). Ist das Wort nirgends zu finden, zeigt die Karte die Form, „Keine Angabe, sieh dir die Übersetzung des Satzes an“ und „Als eigenes Wort übernehmen“ (T5.3). Unter mehreren Lesarten gilt die Reihenfolge aus I3.7. Eigennamen, Zahlen und Platzhalter sind nicht antippbar.

Die Karte zeigt außerdem den Stand des Worts und die Aktionen aus T5.

### T4.3 Offline wieder lesbar

Alles, was die Leseansicht zeigt, liegt nach der Prüfung in der Inhalts-DB (T8): Text, Übersetzungen, Erklärungen, Glossar und Titel. Ein gespeicherter Lesetext lässt sich deshalb ohne Netz vollständig lesen, aufdecken und antippen. Vorlesen braucht die Sprachausgabe des Geräts wie überall (doc-3 E13). Beim Öffnen ordnet die App die Wörter mit dem dann aktuellen Lexikon und den eigenen Wörtern neu zu (wie doc-12 I3.5), damit ein inzwischen ergänzter Eintrag gefunden wird. Das Bild gibt es nicht mehr (T6.3).

### T4.4 Erst hören (SG-127)

Wie bei Geschichten (doc-12 I3.8): „Erst hören“ steht an jedem Lesetext der Liste und oben in der Leseansicht. Der Text ist verdeckt, oben stehen nur Quelle und KI-Hinweis. Die App liest Satz für Satz vor, mit „Zurück“, „Nochmal“, „Weiter“ und „Langsamer“; „Text aufdecken“ führt jederzeit zur Leseansicht (T4.1). Platzhalter liest die App nicht vor; ein Satz nur aus Platzhaltern bleibt stumm, zählt aber als gehört. Lesetexte haben keine Verständnisfragen. Ohne Stimme gibt es „Erst hören“ nicht, mit kurzem Grund; „Ohne Ton“ verhindert nur das Abspielen des ersten Satzes beim Start. Das funktioniert offline wie die Leseansicht (T4.3), solange die Stimme des Geräts offline spricht.

## T5 – Wörter in Vormerkung, Sammelliste und eigene Wörter

### T5.1 Grundsatz

- **Nichts kommt automatisch ins Training** (Entscheidung des Entwicklers). Ein Text kann Dutzende unbekannte Wörter haben; Person A wählt einzeln, was sie lernen will.
- **Ein Lesetext ändert keinen Lernstand:** keine Stufe, kein FSRS-Stand, kein Status, kein Erstkontakt. Es entstehen nur Protokolle (T9).
- Die Aktionen wirken sofort, ohne Übernahme-Schritt wie in der Foto-Lektion, und lassen sich in derselben Karte zurücknehmen (T5.4).

### T5.2 Aktionen je Wort

Beim Antippen (T4.2) und in der Vorschlagsliste (T5.5) zeigt die Karte je nach Stand des Worts:

| Stand | Anzeige und Aktionen |
|---|---|
| gefunden, ohne Lernstand | „Zum Training vormerken“; danach „Vorgemerkt“ mit „Zurücknehmen“ |
| gefunden, schon vorgemerkt | „Schon vorgemerkt, der Platz bleibt“ (wie doc-13 P3.3) |
| gefunden, bekannt | Stand („im Training“, „sitzt“), keine Aktion |
| pausiert, gesperrt, ignoriert | Markierung, keine Aktion; Zurückholen unter „Meine Wörter“ (doc-3 E20, doc-4 R5.1) |
| nicht gefunden, im Glossar | „Für das Lexikon sammeln“ und „Als eigenes Wort übernehmen“ |
| nicht gefunden, ohne Angabe | „Als eigenes Wort übernehmen“ |

- **Vormerken:** Das Wort kommt ans Ende der Warteliste der Vormerkungen (doc-3 E20). Ab dann gelten die normalen Regeln: Die Sitzung plant vorgemerkte Wörter als neue Wörter ein, so viele die Dosierung erlaubt (doc-8 S4.3), Erstkontakt nach S5.2, danach FSRS. Die Karte zeigt nach dem Vormerken die Länge der Warteliste („12 Wörter vorgemerkt“), damit Person A sieht, wie viel schon wartet; eine Grenze gibt es nicht, die Dosierung bleibt bei der Sitzung.
- **Sammeln:** Das Wort kommt mit Grundform, Wortart, Genus und Bedeutung aus dem Glossar in die Sammelliste in `personal.db` (doc-13 P5.1), mit der neuen Herkunft `text`. Als Beispiel gilt der Satz mit Übersetzung, nur als Hinweis für die Anreicherung; ins Lexikon kommt er nie (doc-13 P5.4). Dubletten und weitere Funde wie in doc-13 P5.5.

### T5.3 Als eigenes Wort übernehmen

Wie doc-13 P4.3 und P5.5: Das Formular für eigene Wörter (doc-3 E20) öffnet sich vorbefüllt mit Grundform, Wortart, Genus mit Artikel und Bedeutung aus dem Glossar, ohne weitere Anfrage. Ohne Glossar-Eintrag ist nur die Form im Feld der Grundform vorbefüllt; die vorhandene Eingabehilfe (SG-86) steht im Formular wie immer zur Wahl. Als Beispiel bietet das Formular den Satz mit markierter Zielstelle an (`[[Form]]`), weil die App die angetippte Stelle kennt; enthält der Satz einen Platzhalter, bleibt das Beispiel leer. Person A bestätigt die Felder, es gelten die Regeln aus E20. Danach verweist der Lesetext auf die ID des eigenen Worts, und ein Wunsch desselben Worts verweist darauf (wie P5.5).

### T5.4 Zurücknehmen

- „Zurücknehmen“ entfernt eine Vormerkung, die dieser Lesetext angelegt hat, solange das Wort keinen Lernstand hat. Eine Vormerkung, die schon vorher bestand, bleibt.
- Ein gesammelter Fund lässt sich in der Karte zurücknehmen; die Zahl der Funde sinkt, ein Wunsch mit nur diesem Fund wird gelöscht (`LexiconWishRepository.withdraw`, wie doc-13 P7.4).
- Ein eigenes Wort bleibt; es wird unter „Meine Wörter“ gelöscht.
- Welche Vormerkungen und Funde ein Lesetext angelegt hat, steht in seinem Eintrag in der Inhalts-DB (T8). Geht er verloren, bleiben Vormerkungen, Wünsche und eigene Wörter einfach bestehen.

### T5.5 Vorschläge „Wörter aus diesem Text“

Unter dem Text steht eine kurze Liste, nichts ist vorausgewählt (Entscheidung des Entwicklers):

- **Neu für dich:** bis zu 8 gefundene Lexikon-Einträge ohne Lernstand und ohne Pause, Sperre oder „ignoriert“ (`readingMaxSuggestions`), nach Häufigkeitsrang des Lexikons, häufigste zuerst. Schon vorgemerkte zählen nicht mit. Eigene Wörter stehen nicht darin, weil sie keinen Rang haben.
- **Nicht im Lexikon:** bis zu 5 Glossar-Wörter, die weder im Lexikon noch unter den eigenen Wörtern stehen (`readingMaxWishSuggestions`), in der Reihenfolge des Texts.

Jede Zeile zeigt Grundform und Bedeutung und dieselben Aktionen wie die Karte (T5.2). Die Liste wird beim Öffnen neu berechnet. Die Häufigkeit ist das Maß, weil häufige Wörter in vielen Texten wiederkommen und damit am meisten fürs Lesen bringen (doc-2 #8).

### T5.6 Lerner-DB ohne Wortinhalte

In der Lerner-DB stehen für Vormerkungen nur ID und Reihenfolge (E20) und für die Protokolle nur IDs, Nummern und Merkmale (T9). Glossar-Wörter ohne Eintrag erscheinen dort nur über die ID des Lesetexts und die Nummer im Glossar; Text, Formen und Bedeutungen bleiben in der Inhalts-DB, Lexikon-Wünsche und eigene Wörter in `personal.db`.

**Begründung:** Einzelnes Antippen passt zum Lesen: Person A entscheidet beim Lesen, welches Wort sie wirklich braucht. Die kurze Vorschlagsliste nimmt die Suche nach den nützlichsten Wörtern ab, ohne die Warteliste zu fluten. Über die Warteliste gilt die Dosierung aus doc-8 unverändert, auch wenn viele Wörter vorgemerkt sind (Entscheidungen des Entwicklers).

## T6 – Datenschutz

### T6.1 Was an den Anbieter geht

- Nur das Bild bzw. der Text, das bzw. den Person A selbst ausgewählt, geteilt oder eingefügt und mit „Text lesen“ bestätigt hat, zusammen mit den Daten aus T2.1.
- **Bilder** werden aufbereitet wie in doc-13 P9.1: Alle Metadaten fallen weg (EXIF und XMP mit Ort, Zeit und Gerät). **Das Bild geht vollständig hin**, auch mit Namen, Nachrichten und Gesichtern anderer, die darauf zu sehen sind. Die App kann Bilder vor dem Senden nicht schwärzen.
- **Angaben Dritter sind zugelassen** (Entscheidung des Entwicklers), etwa ein Screenshot einer Nachricht oder eines Artikels mit Namen. Die KI ersetzt sie im Ergebnis (T6.2). Abgelehnt mit `unsuitable` werden nur Ausweise, Bank-, Zahlungs- und Gesundheitsunterlagen und Zugangsdaten (Passwörter, Codes).
- Für die gesendeten Daten gelten die kommerziellen Aufbewahrungsregeln von Anthropic für die API (doc-3 E16).

### T6.2 Platzhalter

- **Vor dem Senden (nur eingefügter oder geteilter Text):** Die App ersetzt E-Mail-Adressen und Telefonnummern per Muster durch `[E-Mail]` bzw. `[Telefon]` und zeigt das im Textfeld, bevor Person A sendet. Namen erkennt sie nicht; Person A kann sie im Feld selbst löschen.
- **In der Antwort:** Die Arbeitsanweisung verlangt, Namen von Personen, Benutzernamen, Telefonnummern, E-Mail-Adressen, Adressen und Kennzeichen in Text und Übersetzung durch `[Name]`, `[Benutzername]`, `[Telefon]`, `[E-Mail]`, `[Adresse]` bzw. `[Kennzeichen]` zu ersetzen. Namen öffentlicher Personen, Orte, Firmen und Marken bleiben, weil sie zum Verstehen gehören.
- Die App prüft das nicht nach: Sie kann im Text keine Namen erkennen. Platzhalter sind deshalb ein Schutz für Ablage und Anzeige, keine Garantie; das sagt der Hinweis (T6.4).

### T6.3 Was auf dem Gerät bleibt

- **Das Bild wird nach der Verarbeitung gelöscht**, genauso wie in doc-13 P9.2 (nach dem Lesetext, nach einem endgültigen Fehler, beim Verlassen des Bildschirms, bei „Anderes Foto“, Aufräumen beim App-Start). Ein geteiltes Bild liest die App nur und legt höchstens die verkleinerte Kopie im Cache ab.
- **Der Lesetext bleibt als Text** im Archiv der Inhalts-DB (T8), mit Platzhaltern, ohne Bild. Die Inhalts-DB ist nicht im Backup (doc-12 I12). Person A kann jeden Lesetext löschen.
- Der eingefügte Rohtext wird nicht gespeichert, nur das geprüfte Ergebnis.
- Die Lerner-DB enthält keinen Text aus Lesetexten, außer im Inhalt einer Meldung (T9.3).
- Die Sammelliste und eigene Wörter in `personal.db` gehen mit dem Backup (E9). Darin steht höchstens ein Satz des Texts als Beispiel (T5.2, T5.3).
- **Urheberrecht:** Fremde Texte sind meist geschützt. Für den Eigengebrauch auf dem Gerät ist das unkritisch; die App exportiert keine Lesetexte, übernimmt keine Sätze ins Lexikon (doc-13 P5.4) und hält das Archiv klein (T8).

### T6.4 Hinweis für Person A

Vor dem ersten Lesetext, einmal je Gerät, mit „Verstanden“:

> Bild oder Text gehen zur Übersetzung an Anthropic (Claude). Ort und Gerätedaten entfernt die App vorher, das Bild selbst geht aber vollständig hin, auch mit Namen und Nachrichten anderer. Namen ersetzt die KI nur im Ergebnis. Sende keine Ausweise, Kontodaten, Gesundheitsunterlagen oder Passwörter. Der Text bleibt ohne Bild auf dem Gerät, bis du ihn löschst. Jeder Text zählt zum Tageslimit für Lerninhalte.

Dazu die Zeile auf der Vorschau (T1 Schritt 4). Der Zustand „Hinweis bestätigt“ liegt in den Einstellungen des Geräts, nicht im Backup, getrennt vom Hinweis der Foto-Lektion (doc-13 P9.3).

## T7 – Ohne Netz und bei Fehlern

| Lage | Verhalten |
|---|---|
| kein Key oder Key abgelehnt (401) | „Foto aufnehmen“, „Aus der Galerie“ und „Text einfügen“ deaktiviert mit Hinweis; geteilte Inhalte öffnen den Bereich mit diesem Hinweis |
| kein Netz | wie oben, Abfrage beim Öffnen, bei Rückkehr in die App und nach jeder Anfrage (doc-13 P8) |
| Tageslimit erreicht (doc-3 E16) | wie oben |
| Netz fällt weg, Zeitüberschreitung (`readingRequestTimeoutSeconds`), 429, Serverfehler | Hinweis mit „Nochmal versuchen“; Bild bzw. Text bleibt dafür erhalten, bis Person A neu sendet oder den Bildschirm verlässt |
| ungültiges JSON oder Schema, abgeschnittene Antwort | ein automatischer Neuversuch (`readingAutoRetries`), danach Hinweis mit „Nochmal versuchen“ |
| `nothing_found`, `unsuitable`, kein Satz besteht die Prüfung | Hinweis „Hier habe ich keinen spanischen Text gefunden“ bzw. „Dieses Bild werte ich nicht aus“ mit kurzem Grund, kein Neuversuch |
| eingefügter Text zu lang | kein Senden, Hinweis im Feld (T1 Schritt 4) |

- Keine Warteschlange und keine Verarbeitung im Hintergrund, wie bei der Foto-Lektion (doc-13 P8). Ohne Netz fotografiert Person A mit der Kamera-App des Systems und wählt das Bild später aus der Galerie.
- Jede gesendete Anfrage zählt gegen das Tageslimit der Lerninhalte, auch eine fehlgeschlagene und der automatische Neuversuch (doc-12 I9).
- **Das Training ist davon nie betroffen.** Gespeicherte Lesetexte, Antippen und alle Aktionen aus T5 funktionieren offline, weil Zuordnung, Vorschläge, Vormerken und Sammeln auf dem Gerät laufen.

## T8 – Ablage und Archiv

| Was | Wo | Haltbarkeit |
|---|---|---|
| Bild | Cache-Verzeichnis der App | bis zum Ende der Verarbeitung (T6.3) |
| Lesetext (geprüfte Antwort im Format von T2.3, Quelle, Zeitpunkte, eigene Wörter, angelegte Vormerkungen und Funde, Meldungen) | Inhalts-DB `content.db`, neue Tabelle, neue Version (doc-12 I12) | die letzten 20 Lesetexte (`readingArchiveSize`), bis Person A einen löscht; geht bei einer Schemaänderung der Inhalts-DB verloren |
| Vormerkungen | Lerner-DB, Warteliste aus E20 (nur IDs) | dauerhaft |
| Lexikon-Wünsche, eigene Wörter | `personal.db` | wie doc-13 P11 |
| Protokolle, Meldungen | Lerner-DB (T9) | dauerhaft, im Backup |
| Hinweis bestätigt, zuletzt gewählter Modus | Einstellungen des Geräts | nicht im Backup |

- Die Liste im Modus „Text lesen“ zeigt Titel, Quelle und Datum, zuletzt geöffnet zuerst, eine nie geöffnete nach ihrer Entstehung (wie doc-13 P11). Ältere als `readingArchiveSize` fallen beim Speichern weg.
- „Löschen“ in der Liste entfernt den Lesetext sofort. In der Leseansicht fragt die App vorher einmal nach, weil der Knopf am Textende liegt und ein Fehltipp sonst den gerade gelesenen Text samt Ansicht schließt (SG-115). Löschen hat keine Folgen für Vormerkungen, Wünsche und eigene Wörter.
- Die Zuordnung der Wörter wird nicht gespeichert, sondern beim Öffnen neu berechnet (T4.3).
- Lesetexte stehen nicht im Archiv von „Lesen“ (doc-12 I3.5), weil „Lesen“ erst ab 150 bekannten Wörtern Geschichten anbietet und Geschichten andere Regeln haben.

## T9 – Protokolle, Melden und Einbau

### T9.1 Anfrageprotokoll (doc-12 I11.3)

Neue Art „Text lesen“ mit dem Anlass „auf Wunsch“ bzw. „automatischer Neuversuch“ und den üblichen Feldern (Modell, effort, Versionen, Tokens, Dauer, Ergebnis). Dazu ohne Text: Quelle (Bild oder Text), Status aus T2.2, `truncated`, Zahl der gelieferten und angenommenen Sätze, Erklärungen und Glossar-Wörter, Zahl der Platzhalter in der Antwort, bei eingefügtem Text Zahl der Zeichen und der Vorab-Ersetzungen, die Ablehnungsgründe nach T3.

### T9.2 Lesedaten (wie doc-12 I11.2)

In der Lerner-DB, nur angehängt, mit echter Migration, ohne Wortinhalte:

- **Je Öffnung eines Lesetexts:** ID des Lesetexts und der Anfrage, Zeitpunkt, aktive Lesezeit, ob bis zum Ende gescrollt, Zahl der aufgedeckten Übersetzungen, ob „Alle Übersetzungen zeigen“ genutzt wurde, Zahl der Vorlese-Aufrufe, ob erst gehört wurde und nach wie vielen gehörten Sätzen aufgedeckt (T4.4, wie doc-12 I3.8).
- **Je angetipptem Wort:** Eintrags-ID (Lexikon oder eigenes Wort) oder die Nummer im Glossar oder „ohne Angabe“. Anders als bei Geschichten **ohne Form**, weil der Text von außen kommt.
- **Je Aktion (T5):** ID des Lesetexts, Zeitpunkt, Eintrags-ID bzw. Glossar-Nummer, Art (vorgemerkt, Vormerkung zurückgenommen, gesammelt, Fund zurückgenommen, als eigenes Wort übernommen) und ob die Aktion aus der Vorschlagsliste kam.

Typische Auswertungen: Wie viele Wörter je Text werden vorgemerkt, wie viele davon sitzen später? Werden die Vorschläge genutzt? Wie oft wird eine Übersetzung aufgedeckt, und sinkt das mit dem Wortschatz?

### T9.3 Melden

- In der Leseansicht hat jeder Satz „Melden“ mit den Gründen „Text falsch gelesen“, „Übersetzung falsch“, „Erklärung falsch“, „Sonstiges“, dazu der Lesetext als Ganzes.
- Ein gemeldeter Satz bleibt stehen und trägt die Marke „Gemeldet“, damit der Text lesbar bleibt; eine gemeldete Erklärung verschwindet. Es gibt nichts zurückzunehmen, weil Lesetexte nicht bewertet werden.
- Meldungen liegen wie in doc-12 I8.4 in `ai_report` mit neuen Arten für Satz und Lesetext; Inhalt als JSON (der Satz bzw. die geprüfte Antwort mit Platzhaltern), nie das Bild.

### T9.4 Einbau in Sitzung und Lernstand

- Lesetexte liegen außerhalb der Sitzung und brauchen kein Budget (doc-8, doc-12 I10).
- Antippen, Aufdecken und Vorlesen ändern keinen Lernstand und zählen nicht für Trefferquote, Regler, Zusammenfassung, Tageslimit neuer Wörter und Sitzungsdaten.
- Neue Wörter kommen nur über die Vormerkungen in die Sitzung (doc-8 S4.3); doc-8 ändert sich nicht.
- `rulesVersion` (doc-4 R11) und `sessionRulesVersion` (doc-8 S9) bleiben, weil weder Antwortprotokoll noch Sitzungsplanung sich ändern.

## T10 – Datenquellen in der App

- **Teilen aus anderen Apps** braucht einen Intent-Filter für `ACTION_SEND` mit `text/plain` und `image/*` in `AndroidManifest.xml`. Das Manifest steht auf der Sperrliste (doc-5 K12); den PR merged der Entwickler.
- **Zwischenablage:** „Text einfügen“ liest sie nur auf Tippen; Android zeigt dabei den Hinweis auf den Zugriff.
- **Lexikon-Wünsche mit Herkunft `text`:** Das Exportschema `lexicon-wishes-v1.schema.json` erlaubt bisher nur `photo`. Es bekommt den zweiten Wert; ältere Dateien bleiben gültig, deshalb bleibt `formatVersion` 1. Das Werkzeug aus SG-96 behandelt beide gleich.

## T11 – Konfiguration

| Name | Startwert | Regel |
|---|---|---|
| `readingMaxImageEdgePx` | 2048 | T2.1 |
| `readingMaxPastedChars` | 3000 | T1, T2.1 |
| `readingMaxSentences` | 40 | T2.2, T2.3 |
| `readingMaxNotesPerSentence` | 2 | T2.2 |
| `readingMaxNoteChars` | 200 | T2.2, T3 |
| `readingMaxGlossaryWords` | 30 | T2.2 |
| `readingMaxOutputTokens` | 8000 | T2.3 |
| `readingRequestTimeoutSeconds` | 90 | T2.3, T7 |
| `readingAutoRetries` | 1 | T7 |
| `readingMaxSuggestions` | 8 | T5.5 |
| `readingMaxWishSuggestions` | 5 | T5.5 |
| `readingArchiveSize` | 20 | T8 |

JPEG-Qualität wie `photoJpegQuality` (doc-13 P12). Liest die KI kleine Schrift oft falsch (Meldungen „Text falsch gelesen“), steigt `readingMaxImageEdgePx` bis 2576.

## T12 – Aufteilung

| Teil | Aufgabe |
|---|---|
| `core.ai` | neue Anfrageart `TEXT_READING` mit Bild oder Text, eigener Zeitgrenze und Ausgabegrenze; Fake mit festem Beispiel-Lesetext und Keys für `nothing_found`, `unsuitable` und abgeschnittene Antwort; Arbeitsanweisung und Schema als Asset |
| `core.learner` | Prüfung der Antwort (T3), Vorab-Ersetzung im eingefügten Text (T6.2), Stand und Aktionen je Wort (T5.2), Vorschläge (T5.5), Zurücknehmen (T5.4). JVM-Unit-Tests. |
| `core.data` | Service für Anfrage, Prüfung und Ablage; Archiv in der Inhalts-DB (T8); Protokolle in der Lerner-DB mit Migration (T9); Vormerken über die Warteliste, Sammeln über `LexiconWishRepository`; Aufbereitung des Bilds mit eigener Kantenlänge |
| `core.ui` | Modus im Bereich „Foto“, Hinweis, Textfeld, Vorschau, Warten, Leseansicht mit Aufdecken, Erklärungen, Antippen, Aktionen, Vorschlägen, Melden und Liste; Teilen aus anderen Apps |
| `lang.api`, `lang.es` | sprachspezifische Teile der Arbeitsanweisung, Wortarten, Zerlegung und Anzeige der Zellen (vorhanden) |
| `tools/lexicon` | Herkunft `text` im Exportschema (T10) |

Die Abhängigkeitsregel bleibt (CLAUDE.md): `core` kennt nur `lang.api`.

## T13 – Bewusst nicht im ersten Ausbau

- **Texterkennung auf dem Gerät** (z. B. ML Kit): nicht nötig, solange das Bild an die KI geht (T1.1). Wieder prüfen, falls Bilder gar nicht mehr hinausgehen sollen.
- **Mehrere Bilder zu einem Text** (Doppelseite, langer Artikel in mehreren Screenshots) und **Ausschnitt wählen:** erst, wenn abgeschnittene Texte häufig sind.
- **Links und PDFs** einlesen: bräuchte Abruf aus dem Netz oder einen PDF-Leser.
- **Verständnisfragen und Übungen** zum Lesetext: Fragen gibt es bei Geschichten (doc-12 I3.4), Übungen in der Foto-Lektion.
- **Sätze aus Lesetexten als Satzvorrat** (doc-12 I2.4) oder als Beispiele des Lexikons (doc-13 P5.4).
- **Antippen als Signal für den Lernstand:** wie doc-12 I15, erst nach Auswertung der Lesedaten.
- **Schwärzen im Bild auf dem Gerät:** nicht machbar ohne Texterkennung; T6.2 regelt den Text.
- **Schwedisch:** folgt mit dem Ausbau für Schwedisch.

## T14 – Umsetzungs-Tasks (Meilenstein m-2)

Angelegt mit SG-97, Reihenfolge nach Abhängigkeit. SG-112 und SG-113 sind unabhängig voneinander umsetzbar:

1. **SG-112** Fachlogik der Lesetexte: Prüfung der Antwort, Vorab-Ersetzung im eingefügten Text, Stand und Aktionen je Wort, Vorschläge, Zurücknehmen (T3, T5, T6.2). Reine Fachlogik mit Unit-Tests, ohne die übrigen Tasks umsetzbar.
2. **SG-113** Protokolle der Lesetexte in der Lerner-DB (T9.1, T9.2, T9.3; Migration, Sperrliste).
3. **SG-114** Anfrage, Prüfung und Archiv: Anfrageart, Arbeitsanweisung, Schema, Fake, Service, Tabelle in der Inhalts-DB, Herkunft `text` der Lexikon-Wünsche mit Exportschema (T2, T7, T8, T10). Braucht SG-112 und SG-113.
4. **SG-115** Modus „Text lesen“ in der App: Umschalter, Hinweis, Quellen, Vorschau, Warten, Leseansicht, Antippen, Aktionen, Vorschläge, Melden, Liste (T1, T4, T5, T6.4, T7, T8). Braucht SG-114.
5. **SG-116** Teilen aus anderen Apps (T1 Schritt 3, T10; Manifest, Sperrliste). Braucht SG-115.
