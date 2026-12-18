---
id: doc-6
title: Sprachgarten – Datenquellen für das Lexikon
type: specification
created_date: '2026-12-03T06:23:11Z'
tags:
  - konzept
  - lexikon
---
# Sprachgarten – Datenquellen für das Lexikon

*Ergebnis von SG-10.1 · Grundlage: doc-1 (Abschnitt 6), doc-2, doc-3 (E14, E15, E19) · Status: entschieden (03.12.2026, Anreicherung in Stufen in Q4 am 04.12.2026, Quelle zum Abgleich der Verbformen in Q6 am 18.12.2026)*

Lizenzangaben wurden am 03.12.2026 auf den Seiten der Anbieter geprüft. Dieses Dokument ist keine Rechtsberatung. Vor dem ersten Download in SG-10.3 die Lizenzangabe der Quelle noch einmal prüfen.

## Ergebnis auf einen Blick

| Zweck | Quelle | Lizenz | Sprachvariante | Ablage der abgeleiteten Daten |
|---|---|---|---|---|
| Häufigkeit Schwedisch | Kelly-Liste (Språkbanken) | CC BY 4.0 (laut Seite teils CC BY-SA 3.0, siehe unten) | Standardschwedisch, passt zu `sv-SE` | private Ablage |
| Häufigkeit Spanisch | ELELex (CEFRLex, UCLouvain) | CC BY-NC-SA 4.0 | nicht dokumentiert, Abweichung begründet (siehe unten) | private Ablage |
| Beispielsätze | keine Fremdquelle, vollständig per LLM (doc-3 E15) | entfällt | `es-ES` mit *vosotros*, `sv-SE`, vom LLM vorgegeben | private Ablage |
| Übersetzungen, Tags, feste Wendungen | per LLM (doc-3 E15) | entfällt | wie oben | private Ablage |
| Abgleich der Verbformen Spanisch | Verbdatenbank von Fred Jehle, Aufbereitung von B. Ghidinelli (Q6) | CC BY-NC-SA 3.0 | nicht dokumentiert, nur zur Prüfung | private Ablage, nur im Werkzeug, nicht in der App |

**Umfang:** Rohliste mit ca. 2000 Einträgen pro Sprache aus der Häufigkeitsquelle, etwa Niveau A1–A2; angereichert wird in Stufen, im MVP das Startpaket mit ca. 300 Wörtern (Q4).

## Entscheidungen

### Q1 – Schwedisch: Kelly-Liste

**Entscheidung:** Grundlage des schwedischen Grundwortschatzes ist die schwedische Kelly-Liste von Språkbanken Text.

**Begründung:**

- 8 425 Lemmata mit Wortart, Häufigkeit (Rohzahl und *words per million*) und CEFR-Stufe A1–C2. Die Einträge sind schon lemmatisiert; in SG-10.3 ist keine eigene Lemmatisierung nötig.
- Grammatikmarker (Artikel *en/ett*, *att* beim Verb) sind teilweise enthalten und helfen bei Genus und Wortart.
- Grundlage ist das Webkorpus SweWaC (114 Mio. Wörter) mit allgemeinem modernem Schwedisch. Das passt zu `sv-SE` (doc-3 E14).
- Freie Lizenz, Download ohne Anmeldung (`Swedish-Kelly_M3_CEFR.xls`, `kelly.xml`).

**Lizenz:** Die Downloadtabelle nennt für beide Dateien CC BY 4.0, der Beschreibungstext der Seite nennt CC BY-SA 3.0 und LGPL 3.0. Beide Lizenzen erlauben den privaten Einsatz und die Weitergabe. Weil die Daten privat abgelegt werden (Q5), muss der Widerspruch nicht aufgelöst werden. Sollen die Daten später ins öffentliche Repo, wird vorsichtshalber CC BY-SA 3.0 angenommen (Weitergabe unter gleicher Lizenz).

**Quellenangabe:** Volodina, E. & Johansson Kokkinakis, S. (2012): *Introducing the Swedish Kelly-list, a new lexical e-resource for Swedish.* LREC 2012. DOI [10.23695/6act-rs25](https://doi.org/10.23695/6act-rs25). Quelle: <https://spraakbanken.gu.se/en/resources/kelly>

**Bekannte Schwäche:** Die CEFR-Einstufung der Kelly-Liste folgt der Häufigkeit und gilt als grob. Für die Reihenfolge im Training zählt die Häufigkeit, die CEFR-Stufe ist nur Zusatzinfo. SVALex (siehe Verworfene Quellen) wäre die genauere Alternative.

### Q2 – Spanisch: ELELex

**Entscheidung:** Grundlage des spanischen Grundwortschatzes ist ELELex aus dem CEFRLex-Projekt der UCLouvain.

**Begründung:**

- 14 290 Lemmata mit Wortart (FreeLing-Tagset) und Häufigkeiten je CEFR-Stufe A1–C1. Die Einträge sind lemmatisiert und enthalten auch Mehrwortausdrücke.
- Die Häufigkeiten stammen aus Leseaufgaben in Lehrwerken für Spanisch als Fremdsprache und aus vereinfachten Lektüren. Das ist genau der Wortschatz, den Anfänger zuerst brauchen, und passt besser zum Ziel „alltagstauglicher Grundwortschatz“ (doc-2) als Untertitel- oder Webkorpora.
- Eine CEFR-Stufe pro Eintrag (erste Stufe, auf der das Wort vorkommt) lässt sich direkt ableiten. Das liefert die Niveaustufe aus doc-1 Abschnitt 6.
- Download als eine TSV-Datei (`ELELex.tsv`) ohne Anmeldung.

**Lizenz:** CC BY-NC-SA 4.0. Der private, nicht kommerzielle Einsatz ist erlaubt. Abgeleitete Daten (das spanische Lexikon) müssen bei Weitergabe unter derselben Lizenz stehen und die Quelle nennen. Die App ist nicht kommerziell (zwei Nutzer, keine Einnahmen, kein Store), die NC-Klausel schränkt sie also nicht ein. Würde die App je kommerziell, müsste die spanische Quelle ersetzt werden.

**Quellenangabe:** ELELex, CEFRLex-Projekt, CENTAL, UCLouvain (T. François, B. De Cock). Das Referenzpapier ist laut Anbieter noch nicht erschienen. Quelle: <https://cental.uclouvain.be/cefrlex/elelex/download/>

**Sprachvariante (AC #5):** Die Herkunft der Lehrwerke ist nicht dokumentiert. ELELex kann also Wörter in lateinamerikanischer Ausprägung enthalten. Die Abweichung ist vertretbar:

- Der Grundwortschatz bis A2 ist zum größten Teil in allen Varianten gleich. Unterschiede betreffen einzelne Wörter (*coche/carro*, *ordenador/computadora*, *móvil/celular*, *zumo/jugo*) und die Anrede (*vosotros/ustedes*).
- Keine geprüfte Quelle erfüllt alle Anforderungen zugleich: frei lizenziert, lemmatisiert, mit Niveaustufen und nachweislich aus Spanien.
- Die Sprachvariante wird nicht durch die Häufigkeitsliste festgelegt, sondern durch die Anreicherung: Übersetzungen, Beispielsätze und Formen erzeugt das LLM ausdrücklich in `es-ES` (SG-10.4).

**Folgerung für SG-10.3 und SG-10.4:** Die Rohliste wird auf lateinamerikanisch geprägte Lemmata geprüft. Solche Einträge werden durch die Variante aus Spanien ersetzt, oder sie werden behalten und als Zusatzinfo markiert (doc-3 E14). Fehlende Wörter für Spanien, die in ELELex selten sind, werden ergänzt.

**Umsetzung in SG-10.3 (Entscheidung des Entwicklers):** Lateinamerikanische Wörter mit klarer Entsprechung in Spanien (*carro* → *coche*) werden vor der ID-Vergabe gestrichen, Wörter, die auch in Spanien üblich sind, bleiben mit `usageNote` (*acá*: „In Spanien meist: aquí“). Die Liste steht mit Begründungen in `tools/lexicon/curation/es.tsv`.

### Q3 – Beispielsätze: vollständig per LLM

**Entscheidung:** Beispielsätze werden vollständig per LLM in SG-10.4 erzeugt. Tatoeba wird im MVP nicht genutzt.

**Begründung:**

- Generierte Sätze lassen sich auf das Niveau des Lerners zuschneiden: kurz, mit möglichst bekanntem Wortschatz, mit markiertem Zielwort (doc-3 E15).
- Die Sprachvariante ist steuerbar (`es-ES` mit *vosotros*). Tatoeba-Sätze haben gemischte Varianten und schwankende Qualität und müssten gefiltert werden.
- Es entfällt die Quellenangabe pro Satz und die Mischung zweier Lizenzen im selben Datensatz.

**Lizenz:** Keine Fremdlizenz. Nach den Nutzungsbedingungen von Anthropic stehen die Rechte an den Ausgaben von Claude dem Nutzer zu. Stichproben prüft der Entwickler (SG-10.4).

**Rückweg:** Tatoeba (CC BY 2.0 FR, ein Teil zusätzlich CC0, Download unter <https://tatoeba.org/en/downloads>) bleibt eine Option, falls generierte Sätze bei der Prüfung nicht überzeugen.

### Q4 – Umfang: ca. 2000 Einträge pro Sprache

**Entscheidung (Entwickler):** Die Rohliste des Grundwortschatzes umfasst pro Sprache etwa 2000 Einträge aus der Häufigkeitsquelle. Angereichert und in die App übernommen wird sie in Stufen (unten, seit 04.12.2026).

**Begründung:**

- Etwa Niveau A1–A2, deckt den Alltagswortschatz ab, den beide Personen als Anfänger brauchen (doc-2).
- Bleibt in vertretbaren Paketen anreicherbar und stichprobenartig prüfbar (Werkzeug aus SG-10.4, Ausführung in Stufen: SG-10.7, SG-34).
- Ein Ausbau ist später ohne Verlust möglich: Die Lexikon-DB wird bei Updates ersetzt, der Lernstand hängt an stabilen IDs (doc-3 E7).

**Schnittregel (Entscheidung des Entwicklers, SG-10.3):**

- Nach dem Filtern bleiben die 2000 häufigsten Einträge jeder Quelle; die CEFR-Stufe wird nur als Niveaustufe übernommen.
- Zusätzlich kommen etwa 100–150 feste Wendungen pro Sprache: die aus der Quelle, ergänzt um eine kuratierte Liste im Repo mit geschätztem Rang.
- Zahlwörter bleiben als Vokabeln und werden ergänzt, weil beide Quellen sie kaum mit Häufigkeit führen. Ziffern und Jahreszahlen fallen weg.
- Artikel werden entfernt, weil die App sie aus dem Genus ableitet. Pronomen, Präpositionen und Konjunktionen bleiben.

Einzelheiten: `tools/lexicon/README.md`.

**Anreicherung in Stufen (Entscheidung des Entwicklers, 04.12.2026, SG-10.4):** Die Rohliste behält ihren Umfang von etwa 2000 Einträgen. Angereichert wird sie aber nicht auf einmal, sondern in Stufen nach Häufigkeitsrang:

1. Pilotpaket: 50 Einträge je Sprache, in SG-10.4 angereichert.
2. Startpaket für das MVP: ca. 300 Wörter je Sprache (die häufigsten, inkl. Pilotpaket).
3. Weitere Pakete erst, wenn das MVP sich bewährt hat und die vorhandenen Wörter knapp werden (SG-34).

Die Paketgrößen sind Richtwerte, keine harten Grenzen.

**Begründung:** Das MVP soll erst zeigen, ob Übungsleiter und Datenformat passen. Ein großer Schwung vorab wäre eine Wette darauf und bei Formatänderungen verloren.

**Folgerungen:**

- Die App-Datei des Lexikons enthält nur angereicherte Einträge; Einträge im Stand `raw` überspringt das Werkzeug aus SG-10.5 (doc-7 F3). Ein Lexikon mit 300 angereicherten Einträgen ist deshalb ohne Sonderfall vollständig nutzbar.
- Ein späteres Paket ersetzt die Lexikon-DB wie jedes Update; der Lernstand bleibt über die stabilen IDs erhalten (doc-3 E7).
- Im MVP gibt es das Startpaket nur für Spanisch (doc-2 Abschnitt 7). Schwedisch bekommt sein Startpaket mit SG-33.

### Q5 – Ablage: private Ablage

**Entscheidung (Entwickler):** Rohdaten, das abgeleitete JSON im Austauschformat und die SQLite-Datei kommen nicht ins öffentliche Repository, sondern in eine private Ablage. Das gilt für beide Sprachen.

**Weitergabe im öffentlichen Repo nach Lizenz (AC #7):**

| Quelle | Weitergabe im öffentlichen Repo erlaubt? | Bedingung |
|---|---|---|
| Kelly-Liste | ja | Quellenangabe; bei CC BY-SA 3.0 Weitergabe unter gleicher Lizenz |
| ELELex | ja, nicht kommerziell | Quellenangabe, abgeleitetes Lexikon unter CC BY-NC-SA 4.0 |
| LLM-Ausgaben | ja | keine |
| Jehle-Verbdatenbank (Q6) | nicht vorgesehen | nur Prüfung im Werkzeug; bei Weitergabe Quellenangabe und CC BY-NC-SA 3.0 |

**Begründung:** Die Lizenzen würden das öffentliche Repo erlauben. Der Entwickler hat sich trotzdem für die private Ablage entschieden. So veröffentlicht das Repo keine Daten, und eine spätere Änderung der Quellen oder Lizenzen betrifft keine bereits öffentlichen Daten in der Git-Historie.

**Folgerungen nach doc-3 E19:**

- Ins Repo kommen nur die Werkzeuge unter `tools/`, die die Quelldaten laden und aufbereiten, sowie Prompts, Paketaufteilung und Prüfregeln (doc-3 E15).
- Rohdaten, JSON und SQLite kommen nicht ins Repo. Rohdaten und Rohlisten liegen außerhalb des Repos im Geschwisterordner `../Sprachgarten-lexikon/` (`sources/`, `lexicon/`, SG-10.3), deshalb braucht es dafür keinen `.gitignore`-Eintrag. Gesichert wird der Ordner in Google Drive (siehe Sicherung unten, SG-10.6).
- CI und Unit-Tests laufen gegen ein kleines, selbst geschriebenes Testlexikon im Repo.
- Die Quellenangaben aus Q1 und Q2 werden trotzdem gepflegt (in der Lizenzdatei `LIZENZEN.md` neben den privaten Daten, SG-10.6, und in der App, SG-10), weil CC BY und CC BY-NC-SA sie auch für den privaten Einsatz verlangen, sobald die Daten auf die Geräte beider Personen gelangen.

**Sicherung (Entwickler, SG-10.6):** Der Ordner `../Sprachgarten-lexikon/` wird als datiertes ZIP-Archiv in einem eigenen Ordner im Google Drive des Entwicklers gesichert. Ordner und Archive sind nur für den Besitzer freigegeben, ohne Link-Freigabe und ohne geerbte Freigaben. Das Archiv erzeugt `tools/lexicon/backup.py`. Es enthält Quelldaten, Rohlisten, Berichte, die Lizenzangaben (`LIZENZEN.md`) und ein Manifest mit SHA-256-Prüfsummen. Jede Sicherung ist ein neues Archiv, ältere bleiben liegen. So lässt sich auch ein früherer Stand der IDs wiederherstellen.

Begründung:

- Der Entwickler nutzt Google Drive ohnehin. Die Daten liegen damit an einem zweiten Ort, getrennt vom Rechner, und ein Plattendefekt vernichtet weder die Kuration noch die Anreicherung (SG-10.4).
- Ein privates Zweit-Repo hätte eine Git-Historie geboten, aber ein zweites Repository mit eigener Pflege erfordert. Die datierten Archive mit Manifest decken den Bedarf: Wiederherstellen eines Stands mit unveränderten IDs (doc-7 F4, doc-3 E7).
- Ein externer Datenträger hätte manuelles Kopieren ohne zweiten Standort bedeutet.
- Die Lizenzen erlauben die private Ablage. Weitergegeben wird nur an Person A, Person B und den Entwickler (doc-3 E19).

Den Ablauf zum Aktualisieren und Wiederherstellen beschreibt `tools/lexicon/README.md`, Abschnitt „Sicherung“.

### Q6 – Abgleich der Verbformen: Jehle-Verbdatenbank

**Entscheidung (doc-11 G15.2, SG-58):** Die Formtabellen der spanischen Verben, die das Werkzeug aus Regeln und der Anreicherung erzeugt, werden mit der Verbdatenbank von Fred Jehle abgeglichen (Regel P13, doc-7 F10). Abweichungen sind Warnungen, der Entwickler entscheidet. Verben, die dort fehlen, kommen in die Stichprobe.

**Gewählte Aufbereitung:** das GitHub-Repository `ghidinelli/fred-jehle-spanish-verbs` von Brian Ghidinelli, Datei `jehle_verb_database.csv` (rund 600 Verben mit Indikativ, Subjunktiv, Imperativ, Gerundium und Partizip). Die Datei ist auf einen Commit festgelegt und mit Prüfsumme in `tools/lexicon/lexicon_tools/sources.py` hinterlegt.

**Lizenz (geprüft am 18.12.2026 anhand der Lizenzdatei `license.txt` des Repositorys):** „This work is licensed under the Creative Commons Attribution-NonCommercial-ShareAlike 3.0 Unported License.“ Laut derselben Datei hat Brian Ghidinelli die Datenbank mit Erlaubnis von Fred Jehle zusammengestellt. CC BY-NC-SA 3.0 erlaubt den privaten, nicht kommerziellen Einsatz; bei Weitergabe sind Quelle zu nennen und dieselbe Lizenz zu verwenden. Das sind dieselben Bedingungen wie bei ELELex (Q2).

**Nutzung:** nur zur Prüfung im Werkzeug unter `tools/lexicon/`. Die Datei liegt in der privaten Ablage (`sources/`, Q5) und wird mit ihr gesichert. Ihre Daten gehen weder in die App noch ins Repository; der Bericht des Abgleichs bleibt ebenfalls privat. Formen übernimmt das Werkzeug nicht aus ihr (doc-11 G15.2, Begründung dort).

**Quellenangabe:** Fred Jehle's Conjugated Spanish Verb Database, zusammengestellt von Brian Ghidinelli. Quelle: <https://github.com/ghidinelli/fred-jehle-spanish-verbs>, Beschreibung: <http://www.ghidinelli.com/free-spanish-conjugated-verb-database>

**Verworfen:** verbecc (Code unter LGPL-3.0), weil die Lizenz seiner spanischen Daten nicht geklärt ist (doc-11 G15.2).

## Verworfene Quellen

| Quelle | Lizenz | Grund für die Ablehnung |
|---|---|---|
| Plan Curricular des Instituto Cervantes | keine offene Lizenz; das Impressum erlaubt nur Ansehen und Kopien zum ausschließlich persönlichen Gebrauch | keine Weitergabe an zweite Person und kein Repo möglich; keine Häufigkeiten, kein Download als Datensatz |
| OpenSubtitles über FrequencyWords (Hermit Dave) | CC BY-SA 4.0 | nur Wortformen (Lemmatisierung nötig), keine Niveaustufen; Spanisch gemischt aus Spanien und Lateinamerika, größtenteils aus dem Englischen übersetzt |
| SUBTLEX-ESP | nicht geklärt | Lizenz und Bezugsquelle nicht auffindbar; laut Folgearbeit über 92 % aus dem Englischen übersetzte Untertitel |
| Leipzig Corpora Collection (Spanisch) | Downloads laut Nutzungsbedingungen CC BY, andere Angaben nennen CC BY-NC | nur Wortformen, keine Niveaustufen; Angaben widersprüchlich, Download-Seite für automatisierte Abrufe gesperrt |
| SVALex (CEFRLex, Schwedisch) | CC BY-NC-SA 4.0 | fachlich gut (15 681 Lemmata, Lehrwerke, Mehrwortausdrücke), aber Kelly reicht für 2000 Einträge und hat die freiere Lizenz; bleibt Option für eine genauere Niveaustufe |
| Tatoeba | CC BY 2.0 FR, teils CC0 | siehe Q3 |

## Quellen der Prüfung

- Kelly-Liste: <https://spraakbanken.gu.se/en/resources/kelly>
- ELELex: <https://cental.uclouvain.be/cefrlex/elelex/download/>
- SVALex: <https://cental.uclouvain.be/cefrlex/svalex/download/>
- Tatoeba: <https://tatoeba.org/en/downloads>
- Jehle-Verbdatenbank: <https://github.com/ghidinelli/fred-jehle-spanish-verbs> (Lizenzdatei `license.txt`)
- FrequencyWords: <https://github.com/hermitdave/FrequencyWords>
- Leipzig Corpora Collection: <https://wortschatz.uni-leipzig.de/en/usage>
- Instituto Cervantes, Impressum: <https://cervantes.org/es/aviso-legal>
- SUBTLEX-ESP: Cuetos, F. et al. (2011), *Psicológica* 32, 133–143
