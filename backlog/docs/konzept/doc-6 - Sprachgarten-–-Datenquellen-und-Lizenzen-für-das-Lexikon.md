---
id: doc-6
title: Sprachgarten – Datenquellen und Lizenzen für das Lexikon
type: specification
created_date: '2026-12-03T12:00:00Z'
tags:
  - konzept
  - lexikon
---
# Sprachgarten – Datenquellen und Lizenzen für das Lexikon

*Ergebnis von SG-10.1 · Grundlage: doc-1 (Abschnitt 6), doc-2, doc-3 (E14, E15, E19) · Status: entschieden (03.12.2026) · Lizenzangaben geprüft am 03.12.2026*

Dieses Dokument legt fest, aus welchen Quellen das Lexikon für Spanisch und Schwedisch entsteht, unter welchen Lizenzen diese stehen, wo die abgeleiteten Daten liegen und wie groß der Grundwortschatz im MVP wird. Umgesetzt wird es in SG-10.3 (Rohlisten) und SG-10.4 (Anreicherung).

---

## 1. Entscheidungen auf einen Blick

| Zweck | Spanisch (`es-ES`) | Schwedisch (`sv-SE`) |
|---|---|---|
| Häufigkeit | FrequencyWords 2018 `es` (OpenSubtitles 2018) | Kelly-Liste (Språkbanken) |
| Lizenz | CC BY-SA 4.0 | CC BY 4.0 laut Dateien, CC BY-SA 3.0 laut Text (siehe 3.2) |
| Beispielsätze | Tatoeba, Lücken per LLM | Tatoeba, Lücken per LLM |
| Lizenz | CC BY 2.0 FR (Teil auch CC0) | CC BY 2.0 FR (Teil auch CC0) |
| Feste Wendungen | per LLM, keine eigene Quelle | per LLM, keine eigene Quelle |
| Umfang MVP | 2.000 Lemmata + ca. 150 Wendungen | 2.000 Lemmata + ca. 150 Wendungen |
| Ablage der Lexikon-Daten | öffentliches Repo, CC BY-SA 4.0 | öffentliches Repo, CC BY-SA 4.0 |

Alle gewählten Quellen erlauben den privaten Einsatz und die Weitergabe mit Quellen- und Lizenzangabe. Die private Ablage aus doc-3 E19 Bedingung 2 wird daher nicht gebraucht.

## 2. Umfang des Grundwortschatzes

**Entscheidung des Entwicklers (03.12.2026):** pro Sprache **2.000 Lemmata** nach Häufigkeit plus **ca. 150 feste Wendungen**.

- Das entspricht etwa A2/B1 und deckt den Alltagswortschatz zu einem großen Teil ab, was zum Lernziel aus doc-2 passt („alltagstauglicher Grundwortschatz“).
- Die Anreicherung über Claude Code (doc-3 E15) ist in diesem Umfang in Paketen machbar, und die Stichprobe aus SG-10.4 bleibt aussagekräftig.
- Später lässt sich das Lexikon erweitern: Neue Einträge bekommen neue IDs, der Lernstand bleibt erhalten (stabile IDs, SG-10.2).
- Die Zahl gilt nach der Bereinigung in SG-10.3, also ohne Eigennamen, Zahlen und Artefakte. Die Rohliste muss deshalb tiefer gelesen werden (Spanisch geschätzt die ersten 4.000–5.000 Wortformen, siehe 3.1).

## 3. Häufigkeitsquellen

### 3.1 Spanisch: FrequencyWords 2018 (`es`)

- **Was:** Häufigkeitsliste von Wortformen aus dem Untertitelkorpus OpenSubtitles 2018, zusammengestellt von Hermit Dave. Dateien `content/2018/es/es_50k.txt` (50.000 häufigste Formen) und `es_full.txt`, Format `wort anzahl`.
- **Quelle:** https://github.com/hermitdave/FrequencyWords
- **Lizenz:** Inhalt CC BY-SA 4.0 („CC-by-sa-4.0 for content“ in der README), Code MIT.
- **Warum diese Quelle:** Untertitel bilden gesprochene Alltagssprache gut ab, und darauf zielt der Grundwortschatz. Die Lizenz ist frei und eindeutig, die Daten sind direkt herunterladbar.
- **Einschränkungen und wie sie behandelt werden:**
  - *Wortformen statt Lemmata:* SG-10.3 führt die Formen auf Lemmata zurück (z. B. mit einem Lemmatisierer wie spaCy oder simplemma; die Wahl trifft SG-10.3) und summiert die Häufigkeiten pro Lemma.
  - *Keine Trennung nach Varietät (AC #5):* Der Ordner `es` mischt Untertitel aus Spanien und Lateinamerika, ein großer Teil davon sind Übersetzungen aus dem Englischen. Eine freie, lemmatisierte Häufigkeitsliste nur für Spanien wurde nicht gefunden (siehe Abschnitt 6). Die Abweichung wird so aufgefangen:
    - Die Häufigkeit dient nur zur **Reihenfolge**. Was ins Lexikon kommt, richtet sich nach doc-3 E14.
    - SG-10.3/10.4 prüfen jedes Lemma auf lateinamerikanische Prägung (z. B. *carro*, *computadora*, *manejar* im Sinn von „fahren“). Solche Einträge werden durch die Form aus Spanien ersetzt (*coche*, *ordenador*, *conducir*). Die lateinamerikanische Form darf als Zusatzinfo vorkommen.
    - *vosotros*-Formen werden in der Lemmatisierung wie alle anderen Verbformen behandelt; das Lemma ist ohnehin variantenneutral.
  - *Untertitel-Artefakte* (Namen, Ausrufe, Tippfehler) entfernt SG-10.3 (dort AC #3); die Datei `es_ignored.txt` zeigt, was der Ersteller schon herausgefiltert hat.

### 3.2 Schwedisch: Kelly-Liste (Språkbanken)

- **Was:** Lernwortschatz aus dem EU-Projekt Kelly. Die 8.425 häufigsten **Lemmata** des Webkorpus SweWaC (114 Mio. Wörter), je mit Wortart, Häufigkeit pro Million Wörter, Rang, CEFR-Stufe (A1–C2) und Herkunft des Eintrags (SweWaC, Übersetzungsliste T2 oder manuell ergänzt).
- **Quelle:** https://spraakbanken.gu.se/en/resources/kelly, Download als LMF-XML (`kelly.xml`) oder Excel (`Swedish-Kelly_M3_CEFR.xls`), DOI 10.23695/6act-rs25. Datenstand 15.09.2017.
- **Lizenz:** Die Download-Tabelle weist alle Dateien als **CC BY 4.0** aus. Der Beschreibungstext nennt dagegen noch „CC-BY-SA 3.0, LGPL 3.0“. Beide Lizenzen erlauben die Weitergabe mit Namensnennung. Vorsichtshalber wird die strengere Lesart angenommen (Share-Alike). Das ändert nichts, weil das Lexikon wegen der spanischen Quelle ohnehin unter CC BY-SA 4.0 steht (Abschnitt 5) und CC BY-SA 3.0 eine Bearbeitung unter späteren Versionen erlaubt.
- **Pflichtzitat laut Språkbanken:** Kilgarriff, A. et al. (2014): *Corpus-based vocabulary lists for language learners for nine languages.* Language Resources and Evaluation 48:121–163, DOI 10.1007/s10579-013-9251-2; Datensatz: Volodina, E. & Johansson Kokkinakis, S. (2017): *Kelly* (updated 2017-09-15), Språkbanken, DOI 10.23695/6act-rs25.
- **Warum diese Quelle:** Sie liefert bereits Lemmata mit Wortart und CEFR-Stufe. Das spart die Lemmatisierung und ermöglicht später eine Niveauangabe (doc-1, Abschnitt 6). Sie ist für Lernende gemacht und beruht auf Standardschwedisch aus schwedischen Webtexten, passt also zu `sv-SE` (AC #5).
- **Einschränkungen:**
  - Die Häufigkeiten stammen aus geschriebenen Webtexten. Wörter der gesprochenen Alltagssprache (Grüße, Höflichkeitsformeln) können zu weit hinten stehen. Sie werden größtenteils über die festen Wendungen abgedeckt. SG-10.3 darf die Reihenfolge zusätzlich mit FrequencyWords 2018 `sv` (CC BY-SA 4.0, gleiche Lizenzlage wie Spanisch) abgleichen.
  - Einträge aus der Übersetzungsliste (Herkunft T2, manuell) haben keine oder eine geringe Korpushäufigkeit. SG-10.3 legt fest, wie sie eingereiht werden (z. B. nach CEFR-Stufe).

## 4. Beispielsätze: Tatoeba, Lücken per LLM

- **Was:** Freie Sammlung von Sätzen mit Übersetzungen. Stand der Abfrage: 447.156 spanische, 57.524 schwedische und 788.604 deutsche Sätze. Download wöchentlich (pro Sprache `sentences`, dazu `links` für die Übersetzungspaare), alternativ als Satzpaar-Export Sprache A → Sprache B.
- **Quelle:** https://tatoeba.org/en/downloads
- **Lizenz:** „These files are released under CC BY 2.0 FR“; ein Teil der Sätze zusätzlich CC0 1.0. Tonaufnahmen haben eigene Lizenzen und werden **nicht** genutzt (Audio kommt aus TTS, doc-3).
- **Namensnennung:** Tatoeba als Quelle nennen, auf tatoeba.org verlinken, Lizenz CC BY 2.0 FR mit Link angeben.
- **Vorgehen (für SG-10.4):**
  - Echte Sätze werden bevorzugt, wie in SG-10.4 vorgesehen. Gibt es eine deutsche Übersetzung über `links`, wird sie übernommen (und geprüft). Fehlt sie, übersetzt das LLM.
  - Für Schwedisch gibt es deutlich weniger Sätze; dort füllt das LLM voraussichtlich mehr Lücken.
  - Tatoeba-Sätze sind von Freiwilligen geschrieben und nicht nach Varietät gekennzeichnet. Für Spanisch werden Sätze mit typisch lateinamerikanischem Wortschatz oder *ustedes* als vertraulicher Mehrzahl verworfen (AC #5). Sätze dürfen nur übernommen werden, wenn sie zu den Anfängerkriterien aus SG-10.4 passen (kurz, möglichst häufigere Wörter als das Zielwort).
  - Jeder übernommene Satz behält seine Tatoeba-ID, damit die Herkunft nachvollziehbar bleibt und die Namensnennung belegbar ist. Das Feld dafür legt SG-10.2 fest.

## 5. Ablageort und Lizenz der abgeleiteten Daten (AC #7, doc-3 E19)

| Quelle | Lizenz | Weitergabe im öffentlichen Repo | Pflichten |
|---|---|---|---|
| FrequencyWords 2018 | CC BY-SA 4.0 | erlaubt | Namensnennung, Lizenzangabe, Bearbeitungen unter CC BY-SA 4.0 |
| Kelly-Liste | CC BY 4.0 (Text: CC BY-SA 3.0) | erlaubt | Namensnennung mit Pflichtzitat, Lizenzangabe; vorsichtshalber Share-Alike |
| Tatoeba | CC BY 2.0 FR | erlaubt | Namensnennung, Link, Lizenzangabe |
| LLM-Ergänzungen (Claude über Claude Code) | eigene Erzeugung | erlaubt | keine fremden Rechte |

**Folgerungen:**

1. **Die Lexikon-Daten (JSON im Austauschformat und die daraus gebaute SQLite-Datei) liegen im öffentlichen Repo.** Eine private Ablage ist nicht nötig; damit entfällt auch die Entscheidung über einen privaten Ablageort in SG-10.
2. **Das Lexikon steht unter CC BY-SA 4.0.** Grund ist die Share-Alike-Pflicht von FrequencyWords (und vorsichtshalber Kelly). CC-BY-Inhalte (Tatoeba, Kelly in der CC-BY-Lesart) dürfen in ein CC-BY-SA-Werk übernommen werden. Diese Lizenz gilt nur für die Lexikon-Daten, nicht für den Code (doc-3 E19 Bedingung 6 bleibt unberührt).
3. **Quellen- und Lizenzangabe im Repo:** Neben den Lexikon-Daten liegt eine Datei (z. B. `SOURCES.md` im Datenordner), die alle Quellen mit Link, Lizenz, Datenstand, Pflichtzitat und Hinweis auf Bearbeitung nennt, dazu der Lizenzhinweis CC BY-SA 4.0 für das Lexikon selbst. Wo genau der Ordner liegt, entscheidet SG-10.2/10.5.
4. **Rohdaten kommen nicht ins Repo.** Erlaubt wäre es, aber die Dateien sind groß und jederzeit neu ladbar. Die Werkzeuge unter `tools/` laden eine fest angegebene Version (Commit-Hash bei FrequencyWords, Datum bzw. Prüfsumme bei Kelly und Tatoeba) herunter. Der Download-Ordner steht in `.gitignore`. So bleibt der Weg wiederholbar (SG-10 AC #3).
5. **Namensnennung in der App:** Die APK enthält das Lexikon und wird an zwei Geräte weitergegeben. Auch das ist Weitergabe. Die App braucht deshalb einen kurzen Quellen- und Lizenzhinweis (z. B. auf einem Info-Bildschirm). Wird bei der Ersteinrichtung/Fortschrittsanzeige (SG-27) mit eingeplant.
6. **Testlexikon:** SG-10 AC #4 (selbst geschriebenes Testlexikon) wird nicht mehr wegen der Lizenz gebraucht. SG-10.5 legt es trotzdem an, weil kleine, feste Testdaten für Unit-Tests und CI sinnvoll bleiben.

## 6. Geprüfte und verworfene Kandidaten

| Kandidat | Ergebnis | Grund |
|---|---|---|
| Plan Curricular des Instituto Cervantes (Nociones específicas) | verworfen | Keine Häufigkeitsliste, sondern ein offenes Inventar nach Themen und Niveaus. Alle Rechte vorbehalten („Reservados todos los derechos“); das Impressum erlaubt nur Kopien zum persönlichen Gebrauch, keine Bearbeitung oder Weitergabe. Höchstens als private Orientierung beim Nachprüfen nutzbar, nicht als Datenquelle. |
| ELELex (CENTAL, UCLouvain) | verworfen | Spanischer Lernwortschatz aus Lehrbüchern mit CEFR-Stufen (14.290 Einträge), aber CC BY-NC-SA 4.0: Nicht-kommerziell und Share-Alike passen nicht mit CC BY-SA 4.0 (FrequencyWords) zusammen. Varietät nicht angegeben. Kann vorgemerkt werden, falls später CEFR-Stufen für Spanisch gebraucht werden. |
| SVALex (CENTAL/Språkbanken) | verworfen | Schwedisches Gegenstück zu ELELex, CC BY-NC-SA 4.0, gleiche Lizenzunverträglichkeit. Kelly liefert CEFR-Stufen bereits. |
| SUBTLEX-ESP (Cuetos et al. 2011) | verworfen | Untertitel aus Spanien, aber über 92 % Übersetzungen aus dem Englischen; keine Lizenzangabe und keine offizielle Download-Seite gefunden. |
| Leipzig Corpora Collection | nicht prüfbar | Die Webseite war für automatische Abrufe gesperrt (Bot-Schutz), Lizenz und Varietäten ließen sich nicht bestätigen. Ein Korpus nur für Spanien (`spa-es_…`) war unter den naheliegenden Dateinamen nicht vorhanden. Kann der Entwickler bei Bedarf im Browser nachprüfen; für das MVP nicht nötig. |
| wordfreq (rspeer) | nicht gewählt | CC BY-SA 4.0, mischt mehrere Quellen, ebenfalls Wortformen ohne Varietätstrennung, seit 2024 nicht mehr gepflegt. Gegenüber FrequencyWords kein Vorteil für Anfänger-Alltagswortschatz. |
| Kommerzielle Listen (Davies, *A Frequency Dictionary of Spanish*; wordfrequency.info; Sketch Engine) | verworfen | Kostenpflichtig oder ohne Weitergaberecht. |

## 7. Folgen für andere Tasks

- **SG-10:** Ablageort ist das öffentliche Repo. Die Entscheidung über einen privaten Ablageort entfällt. AC #4 (Testlexikon) bleibt sinnvoll, wird aber nicht mehr durch die Lizenz erzwungen.
- **SG-10.2:** Feld für die Herkunft eines Beispielsatzes vorsehen (Tatoeba-ID oder „LLM“). Optionales Feld für die CEFR-Stufe (aus Kelly) ist bereits als spätere Erweiterung vorgesehen und kann für Schwedisch direkt befüllt werden.
- **SG-10.3:** Spanisch: Lemmatisierung von FrequencyWords und Varietätsprüfung nach Abschnitt 3.1. Schwedisch: Kelly übernehmen, Umgang mit T2-Einträgen festlegen. Umfang 2.000 Lemmata + ca. 150 Wendungen. Feste Versionen der Rohdaten notieren.
- **SG-10.4:** Tatoeba-Sätze bevorzugen, Herkunft je Satz speichern, Varietätsfilter für Spanisch.
- **SG-10.5:** Lizenzdatei CC BY-SA 4.0 und `SOURCES.md` neben den Lexikon-Daten.
- **SG-27:** Quellen- und Lizenzhinweis in der App einplanen.
