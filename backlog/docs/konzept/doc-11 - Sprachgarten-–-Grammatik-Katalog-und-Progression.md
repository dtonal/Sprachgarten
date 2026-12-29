---
id: doc-11
title: Sprachgarten – Grammatik-Katalog und Progression
type: specification
created_date: '2026-12-18T10:00:00Z'
tags:
  - konzept
  - lernlogik
---
# Sprachgarten – Grammatik-Katalog und Progression

*Ergebnis von SG-54 (G1–G7) und SG-48 (G8–G18) · Grundlage: doc-1 (5, 8.6, 10), doc-2 (2, 5), doc-4, doc-6, doc-7, doc-8 · Status: Katalog für Spanisch bis A2 entschieden (18.12.2026); Modell der Lerneinheiten entschieden als Startstand (18.12.2026), wird nach den ersten Wochen Nutzung nachjustiert; Gegenprüfung zur Laufzeit für KI-Inhalte entschieden in SG-41 (21.12.2026, doc-12 I7.3)*

<!-- INDEX:BEGIN -->
**Index** (Abschnitte mit Kurzinhalt; bei Widerspruch gilt der Abschnitt; geprüft von `tools/docs/check_index.py`; Begriffe stehen vor G1)

- **G1** Aufbau einer Einheit — Felder einer Einheit: ID `<sprache>.<bereich>.<muster>`, Name, Typ (Form, Satzbau, Kongruenz), Niveau, Voraussetzungen
- **G2** Quellen und Lizenzen — Quellen nur zur Orientierung, alle Texte selbst formuliert
- **G3** Katalog Spanisch bis A2 — 50 Einheiten (33 A1, 17 A2) mit Nummer, ID, Typ, Niveau, Voraussetzungen, Beispiel
- **G4** Progression — Reihenfolge aus G3 und ihre drei Begründungen
- **G5** Auswertung des Startpakets und Basis-Einheiten — Zählung der Einheiten in den Sätzen des Startpakets, 42 Basis-Einheiten
- **G6** Folgen für andere Tasks — was SG-48, das Lexikonformat und weitere Tasks übernehmen
- **G7** Offene Fragen aus SG-54 und ihre Antworten — Kaltstart und drei weitere entschiedene Fragen
- **G8** Lernstand einer Einheit — Stufe, FSRS-Stand, Status, Freischaltung; „angekommen“ als einmaliges Ereignis
- **G9** Leiter je Typ — Stufen und Übungsstoff je Leiter
  - **G9.1** Stufen — Leitern Form, Kontrast, Satzbau, Kongruenz mit Endstufe; Grundform als Hinweis
  - **G9.2** Übungsstoff je Stufe — Formtabellen, Sätze je Einheit und Beispielsätze je Leiter und Stufe
  - **G9.3** Mehrere Einheiten in einer Form — nur Formen mit freigeschalteten übrigen Einheiten; Antwort zählt für die geübte
  - **G9.4** Auswahl innerhalb einer Einheit — neu je Übung, zuletzt falsche bevorzugt
- **G10** Einführungskarte und „kenne ich schon“ — Karte am Anfang, Check statt Selbstauskunft, Herstellung
  - **G10.1** Einführungskarte — Titel, Regel, Tabelle, Beispiele; immer zu Beginn einer Einheit
  - **G10.2** „Kenne ich schon“ mit kurzem Check — eine Übung je Stufe; bestanden: Endstufe mit Easy, sonst Stufe 1 mit Again
  - **G10.3** Herstellung von Karten und Sätzen je Einheit — vorab per LLM im Werkzeug, Grundvorrat, Prüfung
- **G11** Kennzeichnung der Sätze und Sichtbarkeit — `units` je Satz und wann ein Satz erscheint
  - **G11.1** Kennzeichnung — jeder Satz nennt alle Einheiten, die er voraussetzt
  - **G11.2** Sichtbarkeitsregel — ein Satz erscheint nur, wenn alle seine Einheiten freigeschaltet sind
  - **G11.3** Feste Wendungen — Vokabeln ohne Einheit; Muster in Wendungen zählen nicht
  - **G11.4** Folgen für die Wortleiter — Verben enden bei Stufe 3, außer mit Infinitiv-Satz
- **G12** Automatische Gegenprüfung der Kennzeichnung — Werkzeug prüft die Kennzeichnung mit sprachspezifischen Regeln
  - **G12.1** Erkennung — Formen aus Formtabellen und Muster im Satz finden
  - **G12.2** Strenge und Hinweise — Klassen „streng“ (Fehler) und „Hinweis“ (Warnung) je Einheit
- **G13** Freischaltung und Sitzungsplanung — wie neue Einheiten in Sitzungen kommen
  - **G13.1** Nächste Einheit — erste in der Progression mit angekommenen Voraussetzungen und genug Stoff
  - **G13.2** Stoff — mindestens 3 bekannte Wörter (ab Stufe 2) und 5 Sätze je Stufe
  - **G13.3** Wann eine neue Einheit kommt — vorige angekommen, Trefferquote ≥ 80 %, keine Überlast; Anlaufphase bis 10 Einheiten
  - **G13.4** Einbau in die Sitzung — vor neuen Wörtern, Karte nach 3 Übungen, Kontakte, Zusammenfassung
- **G14** Bewertung und Antwortprotokoll — wie Antworten zu Einheiten bewertet und protokolliert werden
  - **G14.1** Grundsatz — jede Antwort ändert genau einen Lernstand
  - **G14.2** Bewertung getippter Formen — Prüfreihenfolge nach doc-4 R6.2 mit Formverwechslung als falsch
  - **G14.3** Weitere Übungsarten — Bewertung von Form-, Satz- und Kongruenzauswahl mit Kategorien
  - **G14.4** Lückensatz der Wortleiter — andere Form desselben Worts ist fast richtig (`OTHER_FORM_OF_WORD`)
  - **G14.5** Antwortprotokoll — zusätzlich Lerngegenstand, Übungsart, Herkunft des Satzes, Zellen
- **G15** Daten im Lexikon — Überblick über Kennzeichnung, Formen und Grammatik-Datei (Format in doc-7 F10)
  - **G15.1** Was das Lexikon liefert — Daten, Datei und Inhalt; Zellen der Formtabellen
  - **G15.2** Herkunft der Formen — regelmäßige nach Regeln, Abweichungen aus `inflection`, Abgleich mit Fremdquelle
- **G16** Übergang — Wechsel auf Formatversion 2 und neues Lernermodell
  - **G16.1** Lexikon — Startpaket auf Version 2 heben, Nachanreicherung
  - **G16.2** Lerner-DB — nur hinzufügende Migration, keine Einheit freigeschaltet
  - **G16.3** Einträge auf Stufe 4 — wirksame Stufe = Minimum aus gespeicherter Stufe und Endstufe
  - **G16.4** Auslieferung — Lexikon und App in derselben Version, Prüfliste doc-10
- **G17** Konfiguration — Schwellwerte für Einheiten in `core.learner` und `core.session`
- **G18** Aufteilung und Umsetzung — Aufgaben von Kern, Sprachmodul und Lexikon, Umsetzungs-Tasks
  - **G18.1** Kern, Sprachmodul und Lexikon — was welcher Teil übernimmt
  - **G18.2** Umsetzungs-Tasks (Meilenstein m-2) — SG-57 bis SG-65
<!-- INDEX:END -->

Bisher lernt die App nur Wörter. Sätze setzen aber Grammatik voraus: Zeitformen, Verneinung, Fragen, Wortstellung, Kongruenz. Die erste Nutzung (SG-28) hat gezeigt, dass Lückensätze Formen verlangten, die nie eingeführt waren (Übergangslösung SG-47). doc-1 und doc-2 sehen Grammatik als eigene Wissenseinheiten mit einem Katalog pro Sprachmodul vor. Der erste Teil dieses Dokuments (G1–G7) legt den Katalog für Spanisch bis A2 fest: welche Einheiten es gibt, wie sie aufeinander aufbauen und in welcher Reihenfolge sie drankommen. Der zweite Teil (G8–G18) legt fest, wie eine Einheit im Lernermodell geführt, eingeführt, geübt, bewertet und freigeschaltet wird, welche Sätze die App zeigen darf und welche Daten das Lexikon dafür liefert.

Wie in doc-4 und doc-8 sind alle Zahlen Startwerte. Sie stehen als benannte Konfiguration in G17.

Schwedisch ist nicht Teil dieses Dokuments (Entscheidung des Entwicklers, 18.12.2026).

**Begriffe:**

- **Grammatik-Einheit (kurz Einheit):** ein klar abgegrenztes Muster, das man für sich einführen und üben kann, z. B. „Verneinung mit *no*“ oder „Indefinido regelmäßig“ (feiner Zuschnitt, Entscheidung des Entwicklers vom 17.12.2026).
- **Voraussetzung:** Eine Einheit setzt andere voraus, wenn man sie ohne diese nicht sinnvoll einführen kann. Die Voraussetzungen bilden einen gerichteten Graphen ohne Zyklen.
- **Ein Satz setzt eine Einheit voraus,** wenn man ihn ohne das Muster der Einheit nicht verstehen oder bilden kann.
- **Basis-Einheiten:** die Einheiten, die die heutigen Sätze des Startpakets voraussetzen (G5).

---

## G1 – Aufbau einer Einheit

Jede Einheit hat:

| Feld | Bedeutung |
|---|---|
| ID | stabiler Schlüssel der Form `<sprache>.<bereich>.<muster>`, z. B. `es.neg.no`. Kleinbuchstaben, Bindestriche, keine Umlaute. |
| Name | kurzer deutscher Name für Einführungskarte und Fortschritt |
| Typ | **Form**, **Satzbau** oder **Kongruenz** (unten) |
| Niveau | A1 oder A2 |
| Voraussetzungen | IDs der Einheiten, die vorher freigeschaltet sein müssen |
| Beispiel | ein selbst formulierter Satz, der das Muster zeigt |

**Typen:** Der Typ sagt, worin das Muster besteht, und bestimmt die Übungsleiter der Einheit (G9).

- **Form:** die richtige Wortform bilden oder auswählen, z. B. Konjugation, Partizip, Wahl zwischen *ser* und *estar*, Perfecto oder Indefinido. Passende Übungen: Form erkennen, Form bilden, Form im Satz.
- **Satzbau:** Stellung und Aufbau des Satzes, z. B. Verneinung, Fragen, Stellung der Pronomen, Nebensätze. Passende Übungen: Satzpuzzle, Umformen (doc-1 Abschnitte 8.5 und 8.6).
- **Kongruenz:** Übereinstimmung in Genus und Numerus, z. B. Artikel, Adjektiv, Possessiv. Passende Übung: im Satz mitprüfen (doc-1 Abschnitt 8.6).

**Stabile IDs:** Lernstand (G8), Antwortprotokoll (G14) und die Kennzeichnung der Sätze (G11) verweisen auf die IDs. Seit SG-48 gelten für sie deshalb dieselben Regeln wie für Eintrags-IDs (doc-7 F4): nie umbenennen, nie neu vergeben, nie löschen. Eine Einheit, die entfällt, bleibt als veraltet im Katalog; eine neue Einheit bekommt eine neue ID. Die Position in der Progression und der Name dürfen sich ändern.

**Abgrenzung zum Lexikon:** Präpositionen, Konjunktionen und Adverbien in ihrer Grundbedeutung sind Wörter, keine Einheiten (*para* „für“, *porque* „weil“). Eine Einheit entsteht erst, wo ein Muster über das einzelne Wort hinausgeht, z. B. der Nebensatz mit *porque* oder das *a* vor Personen als Objekt.

---

## G2 – Quellen und Lizenzen

Der Gemeinsame Europäische Referenzrahmen (GER) ist sprachneutral und ordnet den Niveaus keine Grammatik zu. Für Spanisch wurden deshalb diese Quellen genutzt, nur zur Orientierung. Alle Namen, Beschreibungen und Beispiele in diesem Dokument sind selbst formuliert. Aus keiner Quelle sind Texte, Listen oder Beispiele übernommen.

| Quelle | Lizenz | Nutzung |
|---|---|---|
| Instituto Cervantes: *Plan curricular del Instituto Cervantes. Niveles de referencia para el español*, Kapitel Gramática, Inventario A1–A2 (online im Centro Virtual Cervantes, `cvc.cervantes.es/ensenanza/biblioteca_ele/plan_curricular/`) | „© Instituto Cervantes. Reservados todos los derechos.“ Keine freie Lizenz. | Rückgrat für Umfang und Niveau: Welche Phänomene gehören zu A1–A2, welche erst zu B1? Das Inventar führt A1 und A2 gemeinsam; die Trennung in diesem Katalog stammt aus der Gegenprobe und der eigenen Auswertung. |
| A1-Programm eines Universitäts-Sprachenzentrums auf Basis des Lehrwerks *Aula Internacional Plus 1* (öffentliche Webseite) | Keine freie Lizenz. | Gegenprobe für die Reihenfolge innerhalb von A1: *hay*/*estar* vor dem unregelmäßigen Präsens, dann pronominale Verben, direkte Objektpronomen, zum Schluss Perfecto und *poder*/*saber* + Infinitiv. |
| Eigene Auswertung der 415 Sätze des spanischen Startpakets (G5) | Lexikon-Daten privat (doc-6 Q5) | Häufigkeit der Einheiten in den eigenen Daten, Basis-Einheiten. Ins Repo kommen nur Zahlen, keine Lexikon-Inhalte. |

Eine Studie zur Häufigkeit der Zeitformen im gesprochenen Spanisch (Troya Déniz 2007) war bei der Prüfung nicht abrufbar. Zahlen aus Häufigkeitsstudien sind deshalb nicht verwendet; die Reihenfolge der Vergangenheitsformen ist mit Referenzinventar, Lehrwerk und Lernziel begründet (G4).

Wie in doc-6 gilt: Werden später weitere Quellen herangezogen, kommen sie mit Lizenz und Art der Nutzung in diese Tabelle.

---

## G3 – Katalog Spanisch bis A2

50 Einheiten, 33 auf A1 und 17 auf A2. Die Nummer ist die Position in der Progression (G4). Voraussetzungen sind als Nummern angegeben; sie zeigen immer auf kleinere Nummern.

| # | ID | Einheit | Typ | Niveau | setzt voraus | Beispiel |
|---|---|---|---|---|---|---|
| 1 | `es.satz.aussage` | Aussagesatz, Subjekt darf fehlen | Satzbau | A1 | – | *Estudio en Bilbao.* |
| 2 | `es.nomen.genus-artikel` | Genus und Artikel el/la/un/una | Kongruenz | A1 | – | *la mesa, un libro* |
| 3 | `es.verb.ser` | *ser*: Herkunft, Beruf, Eigenschaft | Form | A1 | 1 | *Somos de Granada.* |
| 4 | `es.praes.ar` | Präsens der Verben auf -ar, regelmäßig | Form | A1 | 1 | *Hablo con mi vecina.* |
| 5 | `es.neg.no` | Verneinung mit *no* vor dem Verb | Satzbau | A1 | 1 | *Mi vecino no fuma.* |
| 6 | `es.frage.janein` | Ja-Nein-Frage | Satzbau | A1 | 1 | *¿Cantas bien?* |
| 7 | `es.nomen.plural` | Plural von Nomen und Artikel | Form | A1 | 2 | *las mesas, los libros* |
| 8 | `es.adj.kongruenz` | Adjektiv: Endung und Stellung nach dem Nomen | Kongruenz | A1 | 2 | *unas flores rojas* |
| 9 | `es.det.possessiv` | Possessiv mi/tu/su/nuestro | Kongruenz | A1 | 2 | *nuestro barrio, sus llaves* |
| 10 | `es.praes.er-ir` | Präsens der Verben auf -er und -ir, regelmäßig | Form | A1 | 4 | *Bebemos agua.* |
| 11 | `es.frage.wort` | Fragen mit Fragewort | Satzbau | A1 | 6 | *¿Dónde trabaja tu padre?* |
| 12 | `es.verb.estar` | *estar*: Ort und Befinden | Form | A1 | 3 | *Pedro está en casa.* |
| 13 | `es.verb.hay` | *hay* im Unterschied zu *está* | Satzbau | A1 | 12 | *Hay dos sillas en la cocina.* |
| 14 | `es.det.demonstrativ` | Demonstrativ este/ese/aquel, esto/eso | Kongruenz | A1 | 2 | *Esta silla es cómoda.* |
| 15 | `es.det.mengen` | Mengenwörter mucho/poco/otro/todo/algún/ningún | Kongruenz | A1 | 7 | *Hay pocas tiendas aquí.* |
| 16 | `es.verb.gustar` | Verben wie *gustar* (me gusta, me gustan) | Satzbau | A1 | 4, 7 | *Nos gustan las películas.* |
| 17 | `es.praes.stamm-ie` | Präsens mit Stammwechsel e → ie | Form | A1 | 10 | *Mi hijo prefiere el té.* |
| 18 | `es.praes.yo-unreg` | Präsens mit unregelmäßiger yo-Form | Form | A1 | 10 | *Hago la cena.* |
| 19 | `es.verb.ir` | *ir* und *a*/*al* | Form | A1 | 4 | *Vamos al mercado.* |
| 20 | `es.praes.stamm-ue` | Präsens mit Stammwechsel o → ue | Form | A1 | 17 | *Mi hija duerme mucho.* |
| 21 | `es.verb.modal-inf` | *querer*, *poder*, *saber*, *necesitar* + Infinitiv | Satzbau | A1 | 17, 20 | *¿Sabes cocinar?* |
| 22 | `es.verb.tener-que` | *tener que* und *hay que* + Infinitiv | Satzbau | A1 | 18, 21 | *Hay que comprar pan.* |
| 23 | `es.verb.reflexiv` | Reflexive Verben | Form | A1 | 10 | *Me ducho por la mañana.* |
| 24 | `es.praes.stamm-i` | Präsens mit Stammwechsel e → i | Form | A1 | 17 | *Repito la pregunta.* |
| 25 | `es.futur.ir-a` | Nahe Zukunft mit *ir a* + Infinitiv | Satzbau | A1 | 19, 21 | *Vamos a cenar fuera.* |
| 26 | `es.pron.usted` | Höfliche Anrede *usted* mit der 3. Person | Kongruenz | A1 | 10 | *¿Es usted la doctora?* |
| 27 | `es.pron.praep` | Pronomen nach Präposition: mí, ti, conmigo, contigo | Form | A1 | 1 | *¿Vienes conmigo?* |
| 28 | `es.neg.doppelt` | Doppelte Verneinung: no … nada/nadie/nunca/ni; *nunca* auch vor dem Verb ohne *no* | Satzbau | A1 | 5 | *No bebo nunca café.* |
| 29 | `es.pron.direkt` | Direkte Objektpronomen lo/la/los/las, me/te/nos vor dem Verb | Satzbau | A1 | 10 | *¿El pan? Lo compro mañana.* |
| 30 | `es.praep.a-personal` | *a* vor Personen als direktem Objekt | Satzbau | A1 | 10 | *Llamo a mi tía.* |
| 31 | `es.satz.vergleich` | Vergleich: más/menos … que, tan … como, mejor/peor | Satzbau | A1 | 8 | *Mi hermana es más alta que yo.* |
| 32 | `es.perf.regular` | Perfecto mit regelmäßigem Partizip | Form | A1 | 10 | *Esta semana he trabajado mucho.* |
| 33 | `es.verb.estar-gerundio` | Verlaufsform *estar* + Gerundium | Form | A1 | 12 | *Estamos cocinando.* |
| 34 | `es.pron.indirekt` | Indirekte Objektpronomen le/les, me/te/nos | Satzbau | A2 | 16, 29 | *Les escribo una carta.* |
| 35 | `es.pron.stellung` | Pronomen bei Infinitiv und Umschreibung (vor dem Verb oder angehängt) | Satzbau | A2 | 21, 25, 29 | *Quiero comprarla.* |
| 36 | `es.pron.se-lo` | Zwei Objektpronomen, *le* wird zu *se* | Satzbau | A2 | 34 | *Se lo explico.* |
| 37 | `es.satz.inhalt` | Inhaltssatz mit *que* und indirekte Frage mit *si*/Fragewort | Satzbau | A2 | 11 | *Pienso que tienes razón.* |
| 38 | `es.satz.kausal-temporal` | Nebensatz mit *porque*, *cuando*, *aunque* im Indikativ | Satzbau | A2 | 1 | *Como porque tengo hambre.* |
| 39 | `es.satz.si-praes` | Bedingung mit *si* + Präsens | Satzbau | A2 | 38 | *Si quieres, vamos.* |
| 40 | `es.satz.relativ` | Relativsatz mit *que* und *donde* | Satzbau | A2 | 1 | *el tren que sale a las diez* |
| 41 | `es.perf.partizip-unreg` | Unregelmäßige Partizipien | Form | A2 | 32 | *¿Has visto la película?* |
| 42 | `es.indef.regular` | Indefinido, regelmäßig | Form | A2 | 32 | *Ayer cené con Pedro.* |
| 43 | `es.indef.unreg` | Indefinido, unregelmäßig | Form | A2 | 42 | *El verano pasado estuve en Roma.* |
| 44 | `es.indef.perf-kontrast` | Perfecto oder Indefinido (Zeitbezug) | Form | A2 | 43 | *Esta mañana he desayunado, ayer no desayuné.* |
| 45 | `es.impf` | Imperfecto: Gewohnheit und Beschreibung | Form | A2 | 42 | *Antes vivíamos en el campo.* |
| 46 | `es.impf.kontrast` | Imperfecto oder Indefinido im Erzählen | Form | A2 | 43, 45 | *Estaba en casa cuando llamaste.* |
| 47 | `es.imperativ.tu` | Bejahter Imperativ tú/vosotros | Form | A2 | 18 | *Abre la ventana.* |
| 48 | `es.imperativ.usted` | Bejahter Imperativ usted/ustedes | Form | A2 | 26, 47 | *Pase, por favor.* |
| 49 | `es.imperativ.pron` | Pronomen am Imperativ | Satzbau | A2 | 29, 47 | *Cómpralo.* |
| 50 | `es.verb.ser-estar-adj` | *ser* oder *estar* beim Adjektiv | Form | A2 | 3, 8, 12 | *Pedro es nervioso, pero hoy está tranquilo.* |

**Bewusst nicht im Katalog:**

- Futur, Konditional, Plusquamperfekt und alle Formen des Subjunktivs: im Referenzinventar erst ab B1. Damit entfällt auch der verneinte Imperativ, der den Subjunktiv braucht.
- *por* und *para* sowie andere Präpositionen: Wörter im Lexikon, keine Einheiten (G1). Eine Einheit zum Unterschied *por*/*para* kann mit B1 dazukommen.
- Ausrufe mit *¡Qué …!*, Uhrzeit, Datum und Wetter (*hace frío*): feste Wendungen, die als Ganzes gelernt werden (G11.3).

---

## G4 – Progression

Die Reihenfolge in G3 ist die Progression: die Reihenfolge, in der die App neue Einheiten vorschlägt. Sie verbindet drei Begründungen.

**1. Referenzinventar:** Umfang und Grenze zu B1 folgen dem Grammatikinventar A1–A2 des Instituto Cervantes (G2). Innerhalb von A1 bestätigt das Lehrwerk die Grundordnung: erst *ser*, regelmäßiges Präsens, *hay*/*estar*, dann unregelmäßiges Präsens und pronominale Verben, am Ende das Perfecto.

**2. Häufigkeit in den eigenen Daten (G5):** Wo das Referenzinventar keine Reihenfolge vorgibt, kommt früher, was mehr Sätze des Lexikons nutzbar macht. Deshalb stehen Possessiva (23 % der Sätze) im ersten Drittel von A1 und Stammwechsel e → ie (11 %, vor allem *tener* und *querer*) sowie die unregelmäßige yo-Form (9 %, vor allem *tengo*) um die Mitte von A1, deutlich vor Einheiten wie *usted* oder doppelter Verneinung (unter 2 %).

**3. Lernziel von Person A (doc-2 Abschnitt 2):** erst Alltag, später Zeitungstexte und Gespräche. Daraus folgt die Ordnung von A2:

- Pronomen und Nebensätze (34–40) kommen vor den Vergangenheitsformen, weil sie schon im Präsens den Alltag erweitern und in fast jedem Text vorkommen.
- Das Perfecto steht schon am Ende von A1 (32): Im Spanischen Spaniens (`es-ES`) erzählt man damit, was heute oder in dieser Woche passiert ist, also im Alltagsgespräch sehr häufig.
- Das Indefinido (42–44) folgt vor dem Imperfecto (45–46): Zeitungstexte berichten überwiegend im Indefinido, Beschreibungen und Gewohnheiten im Imperfecto kommen danach.
- Der Imperativ (47–49) steht am Schluss: Für das Lesen und für Gespräche unter Bekannten ist er weniger wichtig als die Vergangenheit, im Alltag reichen anfangs Fragen mit *¿Puedes …?*.
- *ser*/*estar* beim Adjektiv (50) braucht viele bekannte Adjektive und beide Verben sicher und kommt deshalb zuletzt.

Die Progression ist ein Startstand. Die Freischaltung selbst ist adaptiv (G13): Die nächste Einheit kommt erst, wenn die vorige angekommen ist und genug Übungsstoff mit bekannten Wörtern da ist. Die Reihenfolge darf deshalb von der Nummer abweichen, solange die Voraussetzungen erfüllt sind.

---

## G5 – Auswertung des Startpakets und Basis-Einheiten

**Methode:** Die erste Zählung (SG-54) machte ein einmaliges Skript (nicht im Repo): Es hat allen 415 Beispielsätzen der 299 angereicherten Einträge des Startpakets die Einheiten zugeordnet, die sie voraussetzen. Grundlage waren reguläre Ausdrücke und eine Liste der vorkommenden Verben mit ihrer Konjugationsklasse und ihren Unregelmäßigkeiten. Alle Treffer wurden von Hand nachgeprüft und korrigiert. Die Zahlen sind belastbare Näherungswerte, keine vollständige grammatische Analyse. Die Zahlen unten stammen seit SG-59 aus der Kennzeichnung im Lexikon (`units`, geprüft nach G12), Bericht von `tools/lexicon/check_units.py`; die Verschiebungen gegenüber der ersten Zählung kommen vor allem von festen Wendungen (G11.3), deren Muster nicht zählen.

**Einschränkung:** Seit SG-47 stehen Verben im Lückensatz nur im Präsens oder Infinitiv. Die eigenen Daten zeigen deshalb gut, welche Einheiten des Präsens häufig sind, sagen aber wenig über die Reihenfolge der Vergangenheitsformen. Die begründet G4 mit Referenzinventar und Lernziel.

**Basis-Einheiten:** 42 der 50 Einheiten kommen in den Sätzen des Startpakets vor. Sie sind die Basis-Einheiten. Anteil der Sätze, die die Einheit voraussetzen:

| Einheit | Sätze | Anteil |
|---|---|---|
| `es.satz.aussage` | 415 | 100 % |
| `es.nomen.genus-artikel` | 165 | 40 % |
| `es.praes.ar` | 108 | 26 % |
| `es.det.possessiv` | 95 | 23 % |
| `es.nomen.plural` | 72 | 17 % |
| `es.adj.kongruenz` | 70 | 17 % |
| `es.praes.er-ir` | 69 | 17 % |
| `es.verb.ser` | 59 | 14 % |
| `es.praes.stamm-ie` | 46 | 11 % |
| `es.det.demonstrativ` | 37 | 9 % |
| `es.praes.yo-unreg` | 36 | 9 % |
| `es.neg.no` | 35 | 8 % |
| `es.frage.janein` | 33 | 8 % |
| `es.det.mengen` | 29 | 7 % |
| `es.praes.stamm-ue` | 28 | 7 % |
| `es.verb.modal-inf` | 23 | 6 % |
| `es.frage.wort` | 21 | 5 % |
| `es.verb.gustar` | 20 | 5 % |
| `es.pron.direkt`, `es.pron.indirekt` | je 16 | je 4 % |
| `es.verb.ir` | 14 | 3 % |
| `es.verb.estar`, `es.pron.praep` | je 10 | je 2 % |
| `es.verb.hay`, `es.praes.stamm-i` | je 7 | je 2 % |
| `es.verb.reflexiv`, `es.neg.doppelt`, `es.praep.a-personal`, `es.satz.inhalt` | je 6 | je 1 % |
| `es.satz.vergleich` | 5 | 1 % |
| `es.futur.ir-a`, `es.perf.regular`, `es.satz.relativ` | je 4 | je 1 % |
| `es.satz.kausal-temporal` | 3 | 1 % |
| `es.pron.stellung` | 2 | unter 1 % |
| `es.verb.tener-que`, `es.pron.usted`, `es.verb.estar-gerundio`, `es.satz.si-praes`, `es.indef.regular`, `es.indef.unreg`, `es.imperativ.tu` | je 1 | je unter 1 % |

Ein Satz setzt im Mittel etwa 3,6 Einheiten voraus (1 bis 7).

**Sätze über das Präsens hinaus:** 7 Sätze setzen Perfecto (4), Indefinido (2) oder Imperativ (1) voraus, obwohl ihr Zielwort kein Verb ist. SG-47 hat nur Verb-Lückensätze eingeschränkt. Weil alle Einheiten neu eingeführt werden (Entscheidung vom 17.12.2026), bleiben diese Sätze gesperrt, bis die Einheit freigeschaltet ist.

**Einheiten ohne Sätze im Startpaket:** `es.pron.se-lo`, `es.perf.partizip-unreg`, `es.indef.perf-kontrast`, `es.impf`, `es.impf.kontrast`, `es.imperativ.usted`, `es.imperativ.pron`, `es.verb.ser-estar-adj`. Auch die meisten anderen A2-Einheiten haben nur 1 bis 4 Sätze. Für Übungen in A2 reichen die Sätze aus der Anreicherung je Wort also nicht (G7).

**Abdeckung entlang der Progression:** Ein Satz ist erst nutzbar, wenn alle Einheiten, die er voraussetzt, freigeschaltet sind. Anteil der Sätze des Startpakets, die nach den ersten n Einheiten der Progression nutzbar sind:

| freigeschaltet | 5 | 10 | 15 | 20 | 25 | 31 | 33 (Ende A1) | 40 | 50 |
|---|---|---|---|---|---|---|---|---|---|
| nutzbare Sätze | 12 % | 35 % | 50 % | 73 % | 81 % | 91 % | 92 % | 99 % | 100 % |

Am Anfang gibt es also nur wenige Sätze für Übungen mit Satzbezug (Kaltstart, G7).

---

## G6 – Folgen für andere Tasks

- **SG-48 (Lerneinheiten):** hat Katalog und IDs übernommen und das Modell der Lerneinheiten in G8–G18 festgelegt. Die Umsetzungs-Tasks stehen in G18.
- **Neue Formatversion des Lexikons (doc-7 F10):** jeder Satz bekommt die IDs der Einheiten, die er voraussetzt (G11), Wörter bekommen ihre Formen (G15). Katalog, Einführungskarten und Sätze je Einheit stehen in einer eigenen Grammatik-Datei (G15).
- **SG-34 (weitere Pakete):** reichert erst mit der neuen Formatversion an (Entscheidung des Entwicklers vom 17.12.2026) und hängt deshalb von SG-57 und SG-59 ab.
- **SG-41 (KI-Inhalte):** erzeugte Sätze dürfen nur freigeschaltete Einheiten voraussetzen und werden mit ihnen gekennzeichnet (G11). Entschieden in SG-41 (doc-12 I7.3): Die Gegenprüfung (G12) wird nicht in die App übertragen. Stattdessen gleicht der Kern jedes Wort mit den Formtabellen und Einheiten je Zelle aus der Lexikon-DB ab.

---

## G7 – Offene Fragen aus SG-54 und ihre Antworten

SG-54 hat vier Fragen an SG-48 übergeben. Sie sind entschieden (Entscheidungen des Entwicklers vom 18.12.2026):

1. **Kaltstart:** Beides zusammen: eigene Sätze je Einheit (Punkt 3) und eine Anlaufphase, in der Einheiten schneller freigeschaltet werden (G13.3). Ein bestandener Check nach „kenne ich schon“ zählt nicht gegen das Limit (G10.2). Die Wortleiter ist nicht blockiert, weil die Stufen 1–3 keinen Satz brauchen (G11.4).
2. **Feste Wendungen:** gelten als Vokabel ohne Einheit und werden als Ganzes gelernt (Chunk). Ein Satz setzt für die Wendung selbst keine Einheit voraus (G11.3).
3. **Sätze je Einheit:** Jede Einheit bekommt eigene Sätze aus häufigen Wörtern, erzeugt im Werkzeug unter `tools/` und vom Entwickler geprüft wie die Einführungskarten (G10.3, G15).
4. **Automatische Gegenprüfung:** Das Werkzeug erkennt einen Teil der Einheiten an Formen und Signalwörtern und prüft die Kennzeichnung streng; die übrigen meldet es als Hinweis für die Stichprobe (G12).

---

**Teil 2 – Modell der Lerneinheiten (SG-48)**

**Begriffe:**

- **Lerngegenstand:** etwas, für das die Lerner-DB einen eigenen Lernstand führt: ein Lexikon-Eintrag (doc-4) oder eine Einheit (G8).
- **Wort und Form sind zwei Lernziele** (Entscheidung des Entwicklers vom 17.12.2026): Die Wortleiter prüft, ob man das Wort kennt; die Einheit prüft, ob man das Muster beherrscht. Beide haben getrennte Lernstände.
- **Freigeschaltet:** Die Einheit hat einen Lernstand, sie wurde also eingeführt (G10). Erst dann darf die App Sätze zeigen, die sie voraussetzen (G11).
- **Angekommen:** Die Einheit hat ihre Endstufe erreicht und mindestens eine richtige Antwort an einem späteren Lerntag als dem ihrer Freischaltung bekommen (G8). Nur angekommene Einheiten tragen neue Einheiten (G13).
- **Formtabelle:** die Formen eines Lexikon-Eintrags mit ihren Zellen, z. B. `pres.1pl` → *hablamos* (G15). Jede Zelle nennt die Einheiten, die man für diese Form braucht.
- **Satz je Einheit:** ein Satz aus der Grammatik-Datei, der für die Übungen einer Einheit geschrieben wurde (G10.3), im Unterschied zu den Beispielsätzen eines Lexikon-Eintrags (doc-7 F6).
- **Grundvorrat:** wenige frühe Form-Einheiten, die Sätze je Einheit und Beispiele der Einführungskarten immer nutzen dürfen, im Spanischen `es.verb.ser` und `es.praes.ar` (G10.3). Der Katalog führt sie im Feld `coreUnits` (doc-7 F10).

## G8 – Lernstand einer Einheit

Pro Einheit und Lerner führt die Lerner-DB, analog zum Eintrag (doc-3 E11):

| Feld | Bedeutung |
|---|---|
| Einheiten-ID | stabile ID aus dem Katalog (G1) |
| Stufe | aktuelle Stufe auf der Leiter der Einheit, 1 bis zur Endstufe (G9) |
| FSRS-Stand | ein Wiederholungsstand je Einheit, nicht je Form oder Satz |
| Status | *unbekannt*, *im Training*, *sitzt*, *ignoriert* wie doc-4 R5 |
| freigeschaltet am | Zeitpunkt der Einführung |
| angekommen am | Zeitpunkt, zu dem die Einheit angekommen ist; danach unverändert |

- **Unbekannt** heißt: kein Lernstand, also nicht freigeschaltet. Gespeichert wird der Status wie bei Einträgen nicht.
- **Ignoriert** bleibt wie bei Einträgen reserviert (doc-4 R5): Es gibt keine Bedienung dafür, und die App setzt den Status nicht selbst. Wird er später eingeführt, ist mit ihm zu regeln, ob eine ignorierte Einheit ihre Nachfolger sperrt (G13.1).
- **Sitzt** gilt wie bei Einträgen: Stufe = Endstufe und FSRS-Stabilität ≥ 21 Tage (`masteredMinStabilityDays`).
- **Angekommen** ist ein einmaliges Ereignis. Fällt die Einheit später zurück, bleibt sie angekommen; ihre Wiederholung regelt FSRS. So wird eine Einheit, die neue Einheiten schon getragen hat, nicht nachträglich zur Sperre.
- **Ein Lernstand je Einheit:** Eine Einheit hat viele Übungsgegenstände (Verben, Personen, Sätze). Ihr Wissen wird trotzdem als ein Stand geführt, weil das Muster gelernt wird, nicht die einzelne Form. Welche Form oder welcher Satz drankommt, wählt die App bei jeder Übung neu (G9.4).

**Begründung:** Derselbe Aufbau wie beim Eintrag hält Lernermodell, Sitzungsplanung und Fortschrittsanzeige einheitlich: FSRS bestimmt, wann die Einheit dran ist, die Stufe, welche Übung kommt. „Sitzt“ wäre als Bedingung für neue Einheiten zu langsam (mindestens drei Wochen je Einheit, bei 50 Einheiten über ein Jahr nur für die Freischaltung). „Angekommen“ verlangt stattdessen, dass das Muster über Nacht hält.

## G9 – Leiter je Typ

### G9.1 Stufen

Jede Einheit beginnt mit der Einführungskarte (G10) und steigt dann über die Stufen ihrer Leiter. Die Leiter hängt vom Typ ab (G1). Kontrast-Einheiten sind Form-Einheiten, die zwischen zwei schon bekannten Formen wählen lassen und keine eigenen Formen haben: `es.indef.perf-kontrast`, `es.impf.kontrast`, `es.verb.ser-estar-adj`. Der Katalog führt sie mit der Leiter „Kontrast“ (G15).

| Stufe | Form | Kontrast | Satzbau | Kongruenz |
|---|---|---|---|---|
| 1 Erkennen | Form auswählen: *hablar · nosotros · Präsens* → vier Formen desselben Worts | im Satz zwischen zwei Formen wählen: *Ayer (he cenado / cené) con Pedro.* | richtigen Satz aus drei Varianten wählen, deutsche Übersetzung als Vorgabe | passende Form im Satz auswählen: *unas flores (rojo / roja / rojos / rojas)* |
| 2 Bilden | Form tippen: *hablar · nosotros · Präsens* → ___ | Lücke im Satz tippen, Grundform als Hinweis | Satzpuzzle: Wortkacheln in die richtige Reihenfolge bringen, deutsche Übersetzung als Vorgabe | Form tippen in einer kurzen Wortgruppe: *flores + rojo* → ___ |
| 3 Im Satz | Lücke im Satz tippen, Grundform als Hinweis: *Ayer ___ (hablar) con mi madre.* | – | Satzpuzzle mit ein bis zwei zusätzlichen falschen Kacheln (z. B. ein überzähliges *no*) | Lücke im Satz tippen, Grundform als Hinweis |
| Endstufe | 3 | 2 | 3 | 3 |

- **Auf- und Abstieg, FSRS-Bewertung und Status** wie doc-4 R2, R3 und R5: richtig und fast richtig eine Stufe hoch, falsch eine Stufe runter (mindestens 1), Good/Hard/Again. Es gibt keine Selbsteinschätzung.
- **Kein Ton auf den Stufen der Einheit:** Die Übungen sind Lese- und Schreibübungen. Nach der Antwort liest die App den vollständigen Satz vor, wenn „Ohne Ton“ aus ist (doc-4 R2).
- **Lückensatz einer Einheit:** Die Lücke ist die Stelle, an der das Muster der Einheit sitzt (die markierte Form, G15). Die Grundform als Hinweis folgt doc-4 R8.1. Damit wandert der Lückensatz mit konjugierter Form von der Wortleiter in die Einheit (Entscheidung des Entwicklers vom 17.12.2026).
- **Satzpuzzle:** Die Kacheln sind die Wörter des Satzes; Satzzeichen an den Kachelrändern (auch bei wörtlicher Rede) und die rein satzbedingte Großschreibung entfallen auch bei mehreren Sätzen. Namen behalten ihre Schreibweise. Bei einer anderen erlaubten Reihenfolge bestätigt die Rückmeldung diese ausdrücklich und zeigt den Originalsatz als weitere Möglichkeit. Ab der ersten Kachel lässt sich der Satz prüfen. Die Oberfläche zeigt keine Ziellänge und erlaubt die Auswahl aller Kacheln einschließlich Zusatzkacheln. Die Auflösung zeigt den vollständigen Originalsatz mit Satzzeichen. Die Kacheln erscheinen gemischt, nie in der richtigen Reihenfolge.

### G9.2 Übungsstoff je Stufe

| Leiter | Stufe 1 | Stufe 2 | Stufe 3 |
|---|---|---|---|
| Form | Formtabellen bekannter Wörter (G13.2): eine Zelle der Einheit, drei Ablenker aus anderen Zellen desselben Worts | wie Stufe 1 | Sätze je Einheit und sichtbare Beispielsätze bekannter Wörter, deren markierte Form eine Zelle der Einheit ist |
| Kontrast | Sätze je Einheit mit markierter Form und der Gegenform (G15) | dieselben Sätze | – |
| Satzbau | Sätze je Einheit mit falschen Varianten (G15) | Sätze je Einheit und sichtbare Beispielsätze, die die Einheit voraussetzen | Sätze je Einheit mit falschen Varianten (für die falschen Kacheln) |
| Kongruenz | Sätze je Einheit, markierte Form aus einer Formtabelle, Ablenker aus anderen Zellen desselben Worts | Formtabellen bekannter Wörter | Sätze je Einheit und sichtbare Beispielsätze bekannter Wörter mit markierter Form aus einer Zelle der Einheit |

- **Ablenker für Formen** sind andere Zellen desselben Worts mit anderem Text (*hablamos* ist Präsens und Indefinido zugleich und taugt deshalb nicht als Ablenker gegeneinander). Bevorzugt werden Zellen aus freigeschalteten Einheiten, weil gerade sie verwechselt werden; reichen sie nicht, kommen beliebige Zellen dazu.
- **Sätze in Übungen einer Einheit** müssen sichtbar sein (G11): Sie dürfen nur freigeschaltete Einheiten voraussetzen, die geübte eingeschlossen. Für die eigenen Sätze je Einheit gilt zusätzlich der Grundvorrat als freigeschaltet (G11.2).
- **Reicht der Stoff für eine Stufe nicht,** wird die Einheit nicht freigeschaltet (G13.2). Ist sie schon freigeschaltet (z. B. nach einem Lexikon-Update), zeigt die App die Übung der nächstniedrigeren Stufe mit Stoff und bewertet sie wie die eigentliche Stufe, analog zur Hörübung ohne Ton (doc-4 R2). Ein sichtbarer KI-Lückensatz geht dieser Ersatzübung vor (doc-12 I2.3); für den Stoff zum Freischalten zählen KI-Sätze nicht.

### G9.3 Mehrere Einheiten in einer Form

Eine Form kann mehrere Einheiten voraussetzen: *me despierto* braucht `es.verb.reflexiv` und `es.praes.stamm-ie`. Die Zelle nennt dann beide (G15). In den Übungen einer Einheit kommen nur Formen vor, deren übrige Einheiten freigeschaltet sind. Eine Antwort zählt nur für die geübte Einheit (G14.1).

### G9.4 Auswahl innerhalb einer Einheit

- Bei jeder Übung wählt die App ein Wort, eine Zelle oder einen Satz neu aus dem Stoff der Stufe.
- Bevorzugt werden Gegenstände, die zuletzt falsch beantwortet wurden (aus dem Antwortprotokoll, G14.3), sonst zufällig. Derselbe Gegenstand kommt in einer Sitzung nicht zweimal.
- Bei Form-Einheiten wechseln Wort und Person, damit nicht eine Form auswendig gelernt wird.

**Begründung:** Erkennen vor Bilden vor Anwenden entspricht der Wortleiter (doc-1 8.1) und hält die Einheit in der Zone „fast schon gekonnt“. Für Satzbau ist Tippen eines ganzen Satzes schwer automatisch zu bewerten (doc-3 E12); das Satzpuzzle prüft die Stellung eindeutig und offline (doc-1 8.5). Kongruenz wird im Satz mitgeprüft (doc-1 8.6), braucht aber ein eigenes Erkennen, weil Endungen leicht überlesen werden. Kontrast-Einheiten haben keine eigenen Formen, die man isoliert bilden könnte; ihre Leiter ist deshalb kürzer.

## G10 – Einführungskarte und „kenne ich schon“

### G10.1 Einführungskarte

Eine neue Einheit beginnt immer mit ihrer Einführungskarte (Mischform, Entscheidung des Entwicklers vom 17.12.2026). Die Karte enthält:

| Teil | Inhalt |
|---|---|
| Titel | Name der Einheit (G3) |
| Regel | ein bis drei Sätze auf Deutsch, ohne Fachbegriffe, die nicht vorher erklärt sind |
| Tabelle | optional, höchstens 6 Zeilen, z. B. die Endungen des Präsens auf -ar |
| Beispiele | 2 bis 4 Sätze mit Übersetzung; sie setzen nur die Einheit selbst, ihre Voraussetzungen und den Grundvorrat voraus und nutzen nur häufige Wörter (G10.3) |

- Darunter stehen zwei Knöpfe: **„Verstanden, üben“** und **„Kenne ich schon“**.
- „Verstanden, üben“ legt den Lernstand an: Stufe 1, Status „im Training“. Eine FSRS-Bewertung gibt es erst mit der ersten Antwort. Danach folgen die Kontakte einer neuen Einheit (G13.4).
- Die Beispiele werden auf Knopfdruck vorgelesen, nicht automatisch.
- Nach der Freischaltung lässt sich die Karte jederzeit wieder öffnen: in den Übungen der Einheit über „Regel ansehen“, nach jeder falschen Antwort einer Einheit und in einer Übersicht der freigeschalteten Einheiten.
- Ausführliche Grammatik-Erklärungen bleiben außerhalb der App (Entscheidung des Entwicklers vom 17.12.2026).

### G10.2 „Kenne ich schon“ mit kurzem Check

„Kenne ich schon“ ist keine reine Selbstauskunft, sondern startet einen Check:

- Der Check besteht aus **einer Übung je Stufe** der Leiter (bei Kontrast zwei, sonst drei), jede mit einem anderen Gegenstand. Er nutzt den Stoff aus G9.2.
- **Bestanden**, wenn alle Antworten richtig oder fast richtig sind: Lernstand auf der Endstufe, FSRS-Bewertung **Easy**, Status „im Training“, die Einheit ist sofort angekommen. Weitere Kontakte in dieser Sitzung gibt es nicht.
- **Nicht bestanden** nach der ersten falschen Antwort: Der Check endet, die App zeigt die Lösung und noch einmal die Karte. Der Lernstand beginnt auf Stufe 1 mit der FSRS-Bewertung **Again**, danach folgen die Kontakte einer neuen Einheit.
- Ein bestandener Check zählt nicht gegen die Zahl neuer Einheiten (G13.3), höchstens **3 Checks pro Sitzung** (`maxUnitChecksPerSession`).
- Antworten im Check werden mit dem Anlass „Check“ protokolliert (G14.3) und zählen nicht für die Trefferquote (doc-8 S4.1), wie der Erstkontakt mit einem Wort.

**Begründung:** Person A kennt einige Basis-Einheiten schon (Aussagesatz, Artikel, Präsens auf -ar). Weil alles neu eingeführt wird (Entscheidung vom 17.12.2026), soll Bekanntes schnell durchlaufen, aber nicht ungeprüft, denn eine freigeschaltete Einheit gibt Sätze frei. Drei Übungen kosten unter einer Minute. Im Unterschied zu Wörtern (doc-4 R4) gilt deshalb Easy erst nach dem Check.

### G10.3 Herstellung von Karten und Sätzen je Einheit

Karten und Sätze je Einheit entstehen vorab im Werkzeug unter `tools/lexicon/` per LLM, nach dem Muster der Lexikon-Anreicherung (doc-3 E15). Zur Laufzeit ist kein Netz nötig.

1. **Eingabe je Einheit:** Zeile aus dem Katalog (ID, Name, Typ, Beispiel), Namen und Beispiele der Voraussetzungen, die Liste der häufigsten Wörter des Lexikons (Startpaket, nach Rang) und eine Arbeitsanweisung im Repo.
2. **Erzeugt werden:** die Karte (G10.1) und **15 bis 20 Sätze je Einheit** (`UNIT_SENTENCES_TARGET` im Werkzeug) mit Übersetzung, markierter Stelle, den Einheiten, die sie voraussetzen, und je nach Leiter den Ablenkern (G15). Für die Einheiten, die ein Satz voraussetzen darf, gilt (Entscheidung des Entwicklers vom 18.12.2026):
   - **Erlaubt** sind die Einheit, ihre Voraussetzungen (auch über mehrere Stufen), der **Grundvorrat** mit dessen Voraussetzungen und Einheiten mit kleinerer Nummer in der Progression. Die Beispiele der Karte dürfen dieselben Einheiten nutzen außer denen mit kleinerer Nummer.
   - **Grundvorrat** im Spanischen: `es.verb.ser` und `es.praes.ar` (Feld `coreUnits` im Katalog). Eine Einheit des Grundvorrats setzt nur die Basis-Einheit oder andere Einheiten des Grundvorrats voraus (P14).
   - **Grundsätze:** Mindestens 5 Sätze je Einheit (`UNIT_MIN_BASIC_SENTENCES` im Werkzeug) setzen nur die Einheit, ihre Voraussetzungen und den Grundvorrat voraus, damit die Einheit auch bei abweichender Reihenfolge übbar ist.
   - **Schwere:** Ein Satz oder Kartenbeispiel mit einer nicht erlaubten Einheit und eine Einheit mit weniger als 5 Grundsätzen sind Fehler der Gegenprüfung (P11, doc-7), wenn die Karte der Einheit im Stand `reviewed` ist; der Bau bricht ab. Bei einer Karte im Stand `draft` sind sie Warnungen, die `check_units.py` vollständig im Bericht auflistet (Entscheidung des Entwicklers vom 18.12.2026, SG-60). Fehler der Kennzeichnung (G12) bleiben auch bei `draft` Fehler.

   **Begründung der Schwere nach Stand:** Einheiten im Stand `draft` kommen nicht in die App (Punkt 6, P15). Wären ihre Verstöße Fehler, bräche der Bau des echten Lexikons ab, solange auch nur eine Einheit in Arbeit ist. Mit `reviewed` gibt der Entwickler die Einheit frei, ab dann muss sie die Regel erfüllen.

   **Begründung:** Ohne Grundvorrat ist die Regel für die ersten Einheiten nicht erfüllbar: Jeder Satz braucht eine Verbform, ein Satz zu `es.satz.aussage` (Nummer 1) also schon eine Form aus einer späteren Einheit. Dasselbe gilt für `es.nomen.genus-artikel`, `es.neg.no` und `es.frage.janein`. Mit *ser* und dem Präsens auf -ar lassen sich für jede frühe Einheit einfache Sätze bilden (*Soy de Madrid.*, *No hablo inglés.*, *¿Trabajas hoy?*). Beide Einheiten kommen ohnehin früh (Nummer 3 und 4), das Präsens auf -ar kennt Person A schon (G10.2). Weil die Regel damit erfüllbar ist, ist ein Verstoß ein Fehler und keine Warnung mehr.
3. **Ablauf:** Batch über die Claude-API wie bei der Anreicherung. Die Befehle mit API-Zugriff (`submit`, `collect`) führt nur der Entwickler aus (CLAUDE.md, Abschnitt „Secrets“). Eine zweite Prüfrunde über die API sieht Karten und Sätze auf sachliche Fehler, unnatürliche Sätze und Abweichungen von `es-ES` durch.
4. **Automatische Prüfung:** Länge der Teile (Regel höchstens 3 Sätze, Tabelle höchstens 6 Zeilen), Markierung und Ablenker im erwarteten Aufbau, Wörter aus dem Startpaket oder aus einer kleinen Liste von Funktionswörtern (sonst Warnung), Kennzeichnung nach G12.
5. **Prüfung durch den Entwickler:** Jede Karte wird gelesen: Ist die Regel verständlich und knapp? Passt die Tabelle zur Regel? Zeigen die Beispiele das Muster? Von den Sätzen wird eine Stichprobe gelesen und gegen eine Grammatik oder ein Wörterbuch geprüft. Weil weder der Entwickler noch Person A spanische Texte sicher prüfen können (doc-3 E15), tragen die zweite Prüfrunde und die Gegenprüfung (G12) den größeren Teil.
6. **Freigabe:** Eine Karte hat den Stand `draft` oder `reviewed`. Erst der Entwickler setzt `reviewed`. Die Durchsicht kann er an Claude Code übertragen, die Freigabe entscheidet er selbst (Entscheidung vom 21.12.2026, SG-60); die Befunde der Durchsicht stehen dann in den Notizen des Tasks. Das Bautool übernimmt nur Einheiten mit geprüfter Karte in die Lexikon-DB; eine Einheit ohne geprüfte Karte gibt es in der App nicht.

**Umsetzung (SG-60, Festlegungen des Entwicklers vom 21.12.2026):** Werkzeug `tools/lexicon/units_batch.py` mit `lexicon_tools/unitmake.py`, Arbeitsanweisungen und Funktionswörter unter `tools/lexicon/units/`, Ablauf in `tools/lexicon/README.md`, Abschnitt „Karten und Sätze je Einheit“.

- Eine Anfrage je Einheit; der System-Prompt mit Anweisung, Katalog, Auszug aus doc-11, Wortliste des Startpakets und Funktionswörtern ist für alle Einheiten gleich und wird zwischengespeichert.
- Bei den Leitern Form und Kongruenz ist die markierte Form eine Form der Einheit aus den Formtabellen des Startpakets, weil ein Satz je Einheit keinen Verweis auf einen Eintrag hat und die App Grundform-Hinweis und Ablenker nur darüber findet. Ausnahmen: der Artikel bei `es.nomen.genus-artikel` und Einheiten ohne eigene Zellen (`es.verb.reflexiv`, `es.pron.praep`, `es.pron.usted`).
- Ziel 18 Sätze, davon mindestens 7 Grundsätze (Reserve über die 5 der Gegenprüfung).
- Satzbau: genau 2 falsche Varianten je Satz, mindestens eine mit einem zusätzlichen oder anders gebeugten Wort für die falschen Kacheln des Satzpuzzles; Sätze für das Puzzle mit 4 bis 8 Wörtern.
- Höchstens 10 Wörter je Satz (Nebensatz-Einheiten 12), Regel höchstens etwa 50 Wörter, Tabelle höchstens 4 Spalten, Karte als reiner Text.
- Kein Wort in mehr als drei Sätzen als markierte Form; bei Konjugationen jede Person mindestens zweimal, bei Kongruenz jede Kombination aus Genus und Zahl.
- Fachbegriffe über Schulbegriffe hinaus nur mit kurzer Erklärung im selben Satz.

## G11 – Kennzeichnung der Sätze und Sichtbarkeit

### G11.1 Kennzeichnung

Jeder Satz trägt die Liste der Einheiten, die er voraussetzt (Feld `units`, G15). Das gilt für Beispielsätze im Lexikon, Sätze je Einheit, Beispiele auf Einführungskarten und KI-Inhalte (doc-12 I6, I7.3).

- Die Liste nennt jede Einheit, deren Muster im Satz vorkommt (Definition in G1), auch mehrere Zeitformen und Pronomen.
- `es.satz.aussage` steht in jedem Satz, auch in Fragen, weil es die Grundlage aller anderen Einheiten ist.
- Voraussetzungen der genannten Einheiten müssen nicht zusätzlich in der Liste stehen; sie sind durch die Freischaltung schon erfüllt (G13).
- Eine leere Liste ist nicht erlaubt.

### G11.2 Sichtbarkeitsregel

**Die App zeigt einen Satz nur, wenn alle Einheiten seiner Liste freigeschaltet sind.** Das ist das Gegenstück zur Regel „nur bekannte Wörter plus ein neues“ (doc-1 8.1) für die Grammatik.

- Die Regel gilt überall, wo ein Satz erscheint: Lückensatz der Wortleiter, Übungen der Einheiten, Check, später Texte und KI-Inhalte.
- Ausnahmen: Die Beispiele der Einführungskarte zeigen gerade die Einheit, die eingeführt wird. Im Check (G10.2) gilt die geprüfte Einheit als freigeschaltet. In den Übungen und im Check einer Einheit gilt für ihre eigenen Sätze je Einheit auch der Grundvorrat als freigeschaltet (G10.3); sonst hätten die ersten Einheiten keinen sichtbaren Satz. Für andere Sätze, auch Beispielsätze des Lexikons in denselben Übungen, gilt die Ausnahme nicht.
- Ein Satz mit einer unbekannten Einheiten-ID (z. B. aus einem neueren Lexikon) wird nie gezeigt.
- Folge von „alles neu einführen“ (Entscheidung vom 17.12.2026): Nach dem Update ist kein Satz sichtbar, bis die ersten Einheiten freigeschaltet sind, auch nicht für Wörter, die schon auf Stufe 4 standen (Übergang in G16).

**Umsetzung (SG-62):** Die Regel steht an einer Stelle, `SentenceVisibility` in `core.learner`. Freigeschaltet heißt: Die Einheit hat einen Lernstand (G8) und steht in der Lexikon-DB. Den Grundvorrat liest die App aus der Lexikon-DB (Spalte `core` in `grammar_unit`, aus `coreUnits` des Katalogs, doc-7 F10), nicht aus Kern oder Sprachmodul. Eine Sprache ohne Einheiten in der Lexikon-DB zeigt alle Sätze, weil es nichts freizuschalten gibt; das gilt heute für Schwedisch und für Spanisch, solange das Lexikon noch keine Einheit mit geprüfter Karte enthält (SG-60). Der Testmodus für Übungen (SG-44) zeigt alle Sätze, damit sich jede Übung öffnen lässt.

### G11.3 Feste Wendungen

Feste Wendungen sind Vokabeln ohne Einheit und werden als Ganzes gelernt (Entscheidung des Entwicklers vom 18.12.2026). Das betrifft Einträge wie *me llamo*, *tener … años*, *¿qué tal?*, Uhrzeit (*¿qué hora es?*), Wetter (*hace frío*) und Ausrufe (*¡qué bien!*).

- Das Muster innerhalb einer Wendung zählt nicht für die Kennzeichnung. *Me llamo Ana.* setzt nur `es.satz.aussage` voraus, nicht `es.verb.reflexiv`.
- Das gilt überall, wo die Wendung in einer Form steht, die das Lexikon für sie kennt (Lemma oder markierte Form in ihren eigenen Beispielsätzen). Das Werkzeug erkennt solche Stellen und nimmt sie von der Gegenprüfung aus (G12).
- Muster außerhalb der Wendung zählen wie sonst: *No me llamo Ana.* setzt zusätzlich `es.neg.no` voraus.
- **Ausnahme in den Sätzen einer Einheit** (Entscheidung des Entwicklers vom 21.12.2026, SG-60): Steht das Muster der Einheit selbst in einer festen Wendung des Lexikons (*tener que*, *hay que* in den Sätzen von `es.verb.tener-que`), ist „gekennzeichnet, aber nicht erkannt“ für diese Einheit nur eine Warnung. Sonst könnte die Einheit keine Sätze mit ihrem eigenen Muster haben.
- Die Wendung selbst durchläuft die Wortleiter wie bisher (doc-4 R10). Ihre Stufe 4 braucht einen sichtbaren Satz.

**Begründung:** Wendungen werden im Alltag früh gebraucht, lange bevor ihr Muster als Einheit an der Reihe ist (*me llamo* vor den reflexiven Verben, Position 23). Lernende speichern sie als Ganzes. Würden sie ihre Einheiten voraussetzen, wären viele Sätze mit Alltagswendungen erst spät nutzbar und der Kaltstart würde schwerer.

### G11.4 Folgen für die Wortleiter

- **Verben:** Die Wortleiter endet bei Stufe 3 (Entscheidung des Entwicklers vom 17.12.2026). Ausnahme: Hat das Verb einen brauchbaren Beispielsatz (doc-4 R8.1), dessen markierte Form der Infinitiv ist (Lemma oder Alternative), ist seine Endstufe 4. Sätze mit konjugierter Form dienen den Form-Einheiten (G9.2).
- **Andere Wörter und Wendungen:** Endstufe 4 wie bisher, wenn das Lexikon einen brauchbaren Satz hat (doc-4 R2, R8.1).
- **Stufe 4 ohne sichtbaren Satz:** Steht ein Eintrag auf Stufe 4, aber keiner seiner brauchbaren Sätze ist sichtbar, zeigt die App die Übung aus Stufe 3 und bewertet sie wie Stufe 4, analog zur Hörübung ohne Ton (doc-4 R2). Die Endstufe ändert sich dadurch nicht, ein „sitzt“ bleibt also stabil, wenn später Einheiten dazukommen. Ein sichtbarer KI-Lückensatz geht der Ersatzübung vor (doc-12 I2.3).
- Die Stufen 1–3 brauchen keinen Satz. Das Wortlernen läuft deshalb vom ersten Tag an ungebremst, auch wenn noch kaum Sätze sichtbar sind.

## G12 – Automatische Gegenprüfung der Kennzeichnung

Die Kennzeichnung entsteht bei der Anreicherung und beim Erzeugen der Sätze je Einheit durch das LLM. Das Werkzeug unter `tools/lexicon/` prüft sie gegen eigene Regeln, damit Prüfungen wie in SG-47 kein Handbetrieb bleiben. Die Regeln sind sprachspezifisch und liegen im Werkzeug, nicht in der App. KI-Inhalte prüft die App zur Laufzeit mit einem sprachunabhängigen Formabgleich (doc-12 I7.3).

### G12.1 Erkennung

Das Werkzeug zerlegt den Satz in Wörter, nimmt feste Wendungen aus (G11.3) und sucht:

1. **Formen aus den Formtabellen** aller Einträge (G15), auch Formen aus zwei Wörtern (*he hablado*, *me ducho*). Jede gefundene Form liefert die Einheiten ihrer Zelle. Gehört ein Wort zu mehreren Zellen mit unterschiedlichen Einheiten (*hablamos*: Präsens oder Indefinido), muss mindestens eine dieser Einheiten in der Liste stehen. Ein Partizip ohne *haber* (*estoy cansado*), die Grundform eines Adjektivs, die zugleich ein Nomen ist (*hablo español*), und ein Nomen im Singular ohne Artikel sind nur ein möglicher Beleg und lösen keinen Fehler aus; nach *hay* gilt ein Wort nicht als Verbform (*no hay duda*), SG-34.
2. **Signalwörter und Satzzeichen**, z. B. `¿…?` (Frage; mit Fragewort am Anfang `es.frage.wort`, sonst `es.frage.janein`), *no* vor einem Verb, *nada/nadie/nunca/ni*, *hay*, *más/menos … que*, *usted*, Formen von *ir a* + Infinitiv, *tener que/hay que* + Infinitiv, *estar* + Gerundium.
3. **Artikel und Begleiter** aus festen Listen (*el, la, un, una*; *los, las, unos, unas*; Possessiva, Demonstrativa, Mengenwörter). *la, los, las* direkt vor einer Verbform aus einer Formtabelle gelten nicht als Artikel, sondern als Kandidat für `es.pron.direkt` (Hinweis), damit *La compro mañana.* keinen Fehler bei den Artikel-Einheiten auslöst.

### G12.2 Strenge und Hinweise

| Klasse | Einheiten | Regel | Folge |
|---|---|---|---|
| streng | Zeitformen und Konjugation (`es.praes.*`, `es.perf.*`, `es.indef.*` außer Kontrast, `es.impf`, `es.imperativ.tu`, `es.imperativ.usted`, `es.verb.estar-gerundio`), `es.verb.ser`, `es.verb.estar`, `es.verb.ir`, `es.verb.hay`, `es.neg.no`, `es.neg.doppelt`, `es.frage.*`, `es.nomen.genus-artikel`, `es.nomen.plural`, `es.det.*`, `es.futur.ir-a`, `es.verb.tener-que`, `es.pron.usted`, `es.satz.aussage` | erkannt, aber nicht gekennzeichnet → Fehler; gekennzeichnet, aber nicht erkannt → Fehler | Bau bricht ab |
| Hinweis | Pronomen (`es.pron.direkt`, `es.pron.indirekt`, `es.pron.stellung`, `es.pron.se-lo`, `es.pron.praep`, `es.imperativ.pron`), Nebensätze (`es.satz.*` außer Aussage), `es.praep.a-personal`, `es.verb.gustar`, `es.verb.reflexiv`, `es.verb.modal-inf`, `es.adj.kongruenz`, Kontrast-Einheiten | Abweichung in einer der beiden Richtungen | Warnung im Bericht, Stichprobe von Hand |

- Unbekannte Einheiten-IDs und IDs einer anderen Sprache sind immer ein Fehler.
- Eine Form, die in keiner Formtabelle steht und wie ein Verb aussieht, meldet das Werkzeug als Warnung (fehlende Formtabelle oder Tippfehler).
- Bei Sätzen je Einheit prüft das Werkzeug zusätzlich, dass die eigene Einheit gekennzeichnet ist und nur erlaubte Einheiten vorkommen (G10.3).
- Die Einordnung in streng und Hinweis ist ein Startstand. Zeigt der Bericht, dass eine Regel verlässlich ist, wird die Einheit streng.

**Umsetzung (SG-58, Entscheidungen des Entwicklers vom 18.12.2026):**

- Das Bautool erzeugt die Formtabellen aus `inflection`, prüft P12 und P11 und bricht bei Fehlern ab; Warnungen zählt es nur. Den vollen Bericht mit allen Warnungen und dem Abgleich P13 schreibt `tools/lexicon/check_units.py` in die private Ablage (`lexicon/<sprache>.units-report.txt`), weil er Sätze zitiert.
- **Lücken:** Für Einträge ohne Formtabelle (`raw`) leitet das Werkzeug die regelmäßigen Formen aus dem Lemma ab, und es kennt eingebaute Verben (*ser, estar, ir, haber, tener, poder, querer, saber* u. a.), beides nur zur Erkennung, nicht für die App. Bleiben im Satz Wörter ohne Formtabelle, wird „gekennzeichnet, aber nicht erkannt“ bei strengen Form-Einheiten zur Warnung, weil die fehlende Tabelle die Ursache sein kann.
- **Voraussetzungen:** Eine Einheit gilt als gekennzeichnet, wenn eine gekennzeichnete Einheit sie (auch über mehrere Stufen) voraussetzt (G11.1), z. B. `es.verb.ir` bei `es.futur.ir-a`.
- **Sicherheit der Erkennung:** Mehrdeutige Fundstellen (*la* vor einer Verbform, ein Nomen ohne Artikel, ein Wort, das auch eine Verbform sein kann) zählen nur als möglich. Eine mögliche Fundstelle einer strengen Einheit gibt keinen Fehler. Seit SG-59 (Entscheidung des Entwicklers vom 18.12.2026) gilt das auch für Formen, die das Werkzeug nur für nicht angereicherte Einträge aus den Regeln ableitet (*cansado* als Partizip von *cansar*), und für Wörter, die zugleich ein Eintrag ohne Formtabelle sind (*mucho* als Adverb, *gracias*).
- Kontrast-Einheiten und `es.verb.ser-estar-adj` haben keine eigene Erkennung im einzelnen Satz; sie bleiben Hinweise.
- **Lücken, geschlossen in SG-60:** Infinitive mit drei Buchstaben (*ver*, *ser*, *dar*) nach *ir a*, *tener que* und den Modalverben erkennt das Werkzeug über die Verb-Lemmata des Lexikons. *no* vor *hay* ist eine sichere Fundstelle für `es.neg.no`, *no* vor einer festen Wendung eine mögliche.
- **Erlaubte Einheiten (G10.3, SG-66, SG-60):** Nicht erlaubte Einheiten in Sätzen je Einheit oder Kartenbeispielen und zu wenige Grundsätze meldet das Werkzeug bei Einheiten mit Karte im Stand `reviewed` als Fehler, bei `draft` als Warnung (bis SG-66 immer als Warnung, weil die Regel ohne Grundvorrat für frühe Einheiten nicht erfüllbar war; seit SG-60 nach Stand der Karte, damit unfertige Einheiten den Bau nicht anhalten).

**Begründung:** Die Auswertung in SG-54 (G5) hat gezeigt, dass Formen, Signalwörter und Satzzeichen für die meisten Einheiten reichen, Pronomen und Nebensätze aber Mehrdeutigkeiten haben (*lo* als Artikel oder Pronomen, *que* als Relativ- oder Inhaltssatz). Strenge Prüfung nur dort, wo die Regel trägt, verhindert, dass der Bau an Fehlalarmen scheitert.

## G13 – Freischaltung und Sitzungsplanung

Ergänzt doc-8. Was dort für neue Wörter gilt, gilt hier entsprechend für neue Einheiten.

### G13.1 Nächste Einheit

Die nächste Einheit ist die erste in der Progression (G3), die

1. noch nicht freigeschaltet ist,
2. deren Voraussetzungen alle angekommen sind (G8) und
3. deren Stoff reicht (G13.2).

Fehlt einer Einheit der Stoff, wird sie übersprungen; die Reihenfolge darf von der Nummer abweichen (G4). Der Lernende wählt die Einheit nicht selbst.

### G13.2 Stoff

Eine Einheit ist freischaltbar, wenn jede Stufe ihrer Leiter Stoff hat (G9.2):

- **Form und Kongruenz:** mindestens 3 bekannte Wörter mit Zellen der Einheit (`unitMinKnownWords`), bei Einheiten mit weniger Wörtern (z. B. `es.verb.ser`) alle. **Bekannt** ist ein Wort ab Stufe 2 (`unitKnownWordMinStage`), also wenn es schon einmal erkannt wurde.
- **Alle Leitern:** mindestens 5 Sätze für die Stufen mit Satz (`unitMinSentences`), Sätze je Einheit eingeschlossen. Gezählt werden Sätze, die nach der Freischaltung dieser Einheit sichtbar wären, eigene Sätze je Einheit mit der Ausnahme für den Grundvorrat (G11.2).

**Begründung:** Ohne bekannte Verben ist eine Konjugation nicht übbar (Entscheidung des Entwicklers vom 17.12.2026: „nur Verben, die der Lernende schon kennt“). Stufe 2 statt 3 als Grenze verhindert, dass die Grammatik am Anfang zu lange auf das Wortlernen wartet.

### G13.3 Wann eine neue Einheit kommt

Beim Planen einer Sitzung (doc-8 S2) kommt eine neue Einheit dazu, wenn alle Bedingungen erfüllt sind:

1. **Die zuletzt freigeschaltete Einheit ist angekommen** (G8).
2. **Trefferquote** der letzten auswertbaren Antworten (doc-8 S4.1, Wörter und Einheiten zusammen) mindestens 80 % (`accuracyLowerThreshold`), sobald es mindestens 20 auswertbare Antworten gibt.
3. **Keine Überlast:** Die fälligen Wiederholungen füllen weniger als 80 % des Budgets (doc-8 S3, `newWordsBlockedDueShare`).
4. **Tageslimit:** höchstens 1 neue Einheit pro Lerntag (`maxNewUnitsPerDay`).

**Anlaufphase:** Solange weniger als 10 Einheiten freigeschaltet sind (`unitRampUpCount`), gelten Bedingung 1 und 4 abgeschwächt:

- Die zuletzt freigeschaltete Einheit muss nur ihre Endstufe erreicht haben, der spätere Lerntag entfällt.
- Bis zu 2 neue Einheiten pro Sitzung (`maxNewUnitsPerSessionRampUp`) und 4 pro Lerntag (`maxNewUnitsPerDayRampUp`).
- Bedingung 2 gilt erst ab 20 auswertbaren Antworten, in der ersten Sitzung also nicht.

Ein bestandener Check (G10.2) zählt nicht gegen diese Limits. Sein Platz wird mit der nächsten freischaltbaren Einheit gefüllt, höchstens bis `maxUnitChecksPerSession`.

**Begründung:** Nach 10 Einheiten sind erst 29 % der Lexikon-Sätze nutzbar (G5). Die Anlaufphase bringt die ersten Basis-Einheiten in wenigen Sitzungen, Sätze je Einheit liefern Stoff für jede davon, und bekannte Einheiten lassen sich per Check überspringen (Entscheidung des Entwicklers vom 18.12.2026). Danach sorgt das Tageslimit dafür, dass jede Einheit über Nacht hält, bevor die nächste kommt.

### G13.4 Einbau in die Sitzung

- **Neue Einheit vor neuen Wörtern:** Eine neue Einheit wird vor den neuen Wörtern eingeplant, weil sie Sätze freigibt. Ihre geschätzte Dauer verringert den Platz für neue Wörter (doc-8 S4.3, Punkt 3). Passt sie nicht ins Budget, entfällt sie in dieser Sitzung.
- **Position:** Die Einführungskarte kommt nach den ersten 3 Übungen der Sitzung (`unitIntroAfterExercises`), damit die Sitzung mit bekannten Übungen anfängt, und bei kurzen Sitzungen spätestens nach einem Drittel.
- **Kontakte:** Eine neue Einheit bekommt in ihrer ersten Sitzung bis zu 3 Kontakte nach der Karte (`maxContactsNewUnit`), mit Abstand nach doc-8 S5. Bei richtigen Antworten steigt sie so von Stufe 1 bis zur Endstufe. Es gelten dieselben Regeln wie für neue Wörter (doc-8 S5.2).
- **Wiederholungen:** Fällige Einheiten werden mit den fälligen Einträgen zusammen nach Abrufwahrscheinlichkeit sortiert (doc-8 S2.1) und folgen denselben Regeln für Überlast, Wiederholung nach „falsch“ und Vorziehen (doc-8 S3, S5, S7). Eine fällige Einheit bekommt eine Übung auf ihrer aktuellen Stufe.
- **Geschätzte Dauer** (doc-8 S1): Einführungskarte 60 Sekunden (`estimatedSecondsIntroCard`), Auswahl 8 und Tippen 15 Sekunden wie bisher, Satzpuzzle 20 Sekunden (`estimatedSecondsPuzzle`).
- **Zusammenfassung** (doc-8 S6): Einheiten erscheinen in eigenen Zeilen „Grammatik neu“, „Grammatik schon gekannt“ (bestandener Check) und „braucht noch Übung“ mit ihrem Namen.
- **Sitzungsdaten** (doc-8 S8): zusätzlich Zahl der neuen Einheiten, der Checks und der bestandenen Checks je Sitzung.

## G14 – Bewertung und Antwortprotokoll

### G14.1 Grundsatz

**Jede Antwort ändert genau einen Lernstand: den des geübten Lerngegenstands** (Entscheidung des Entwicklers vom 18.12.2026). Übungen einer Einheit ändern nur die Einheit, auch wenn ein Verb als Hinweis vorgegeben ist. Übungen der Wortleiter ändern nur das Wort, auch wenn der Satz Einheiten enthält.

**Begründung:** Das trennt Wort- und Formwissen sauber (der Anlass von SG-48). Eine Gutschrift für das Verb im Lückensatz der Einheit wäre nicht verdient, weil das Verb vorgegeben ist; ein Abzug für die Einheit bei einer Wortübung wäre ungerecht, weil die Form dort nicht geprüft wird.

### G14.2 Bewertung getippter Formen

Für getippte Antworten in Übungen der Einheiten gilt die Reihenfolge aus doc-4 R6.2 mit diesen Schritten:

1. Eingabe stimmt nach Normalisierung (doc-4 R6.1) mit einer akzeptierten Antwort überein (Form der Zelle, im Satz auch die weiteren passenden Formen, doc-7 F6) → **richtig**.
2. Eingabe ist eine **andere Zelle desselben Worts** → **falsch**, Kategorie `FORM_CONFUSION`. Protokolliert werden die erwartete und die getippte Zelle (*hablo* statt *hablé*: `pres.1sg` statt `indef.1sg`). Weil dieser Schritt vor der Toleranz kommt, ist *hablo* für *habló* ein Formfehler und kein Akzentfehler: Der Akzent unterscheidet hier die Zeitform.
3. Eingabe ist das **Lemma**, und es ist keine akzeptierte Antwort → **falsch**, Kategorie `LEMMA_INSTEAD_OF_FORM`. In der Einheit ist die Form das Gelernte; anders als im Lückensatz der Wortleiter (doc-4 R8.2) ist das deshalb kein „fast richtig“.
4. Eingabe ist ein **anderer Eintrag** des Lexikons → **falsch** (doc-4 R6.2 Schritt 3).
5. Eingabe liegt in der **Toleranz** (doc-4 R6.3: `DIACRITIC`, `TYPO`) → **fast richtig**.
6. Sonst **falsch**.

Bei Kongruenz heißt die Kategorie in Schritt 2 `AGREEMENT_CONFUSION` (*roja* statt *rojas*: `f.sg` statt `f.pl`).

### G14.3 Weitere Übungsarten

| Übung | richtig | falsch, Kategorie |
|---|---|---|
| Auswahl einer Form (Form, Kontrast, Kongruenz) | gesuchte Option | andere Option; `FORM_CONFUSION` bzw. `AGREEMENT_CONFUSION` mit der gewählten Zelle |
| Auswahl eines Satzes (Satzbau) | richtiger Satz | falsche Variante, ohne Kategorie |
| Satzpuzzle | Reihenfolge wie im Satz oder wie eine erlaubte andere Reihenfolge (G15) | falsche Kachel verwendet `DISTRACTOR_TILE`, auch bei Teilantworten. Sonst bei fehlenden Kacheln falsch ohne Kategorie, bei vollständiger falscher Reihenfolge `WORD_ORDER` |

Auswahl und Satzpuzzle kennen kein „fast richtig“.

**Rückmeldung nach falscher Formauswahl (SG-126, doc-17 D3):** Bei der Auswahl einer Form (Form, Kontrast, Kongruenz) nennt die Rückmeldung die gewählte Form mit Grundform und Zelle neben der gesuchten, z. B. „Deine Wahl: hablo: hablar · yo · Präsens“ und „Lösung: habló: hablar · él / ella / usted · Indefinido“. Die Zelle der gewählten Form ist die, die das Antwortprotokoll schon speichert; die Bezeichnung liefert das Sprachmodul (`cellLabel`). Bei einer Übung mit Satz bleibt der ganze Satz die Lösung, darunter steht „Gesucht: …“ mit Grundform und Zelle. Eine Kontrastform ohne Zelle in der Formtabelle des Worts wird nur mit ihrem Text genannt. Bewertung und Protokoll ändern sich dadurch nicht.

### G14.4 Lückensatz der Wortleiter

doc-4 R8 bleibt für die Wortleiter gültig (Nomen, Adjektive, Wendungen und Verben mit Infinitiv im Satz) mit einer Ergänzung: Tippt der Lernende eine **andere Form desselben Worts** aus dessen Formtabelle (*casa* statt *casas*), ist die Antwort **fast richtig** mit der Kategorie `OTHER_FORM_OF_WORD`. Das Wort ist abgerufen; die Form prüft die Einheit. Das entspricht dem heutigen `LEMMA_INSTEAD_OF_FORM`.

### G14.5 Antwortprotokoll

Zusätzlich zu doc-4 R12 und doc-8 S8 speichert jede Antwort:

- **Lerngegenstand:** Eintrag oder Einheit. Bei Übungen einer Einheit stehen die Einheiten-ID und, wenn ein Wort geübt wurde, auch dessen Eintrags-ID im Protokoll.
- **Übungsart:** Auswahl, Tippen, Satzauswahl, Satzpuzzle, Einführungskarte, Check.
- **Satz:** Beispielsatz eines Eintrags (Eintrags-ID und Position) oder Satz je Einheit (Einheiten-ID und Position).
- **Zellen:** erwartete Zelle und bei `FORM_CONFUSION`/`AGREEMENT_CONFUSION` die gewählte oder getippte Zelle.
- **Anlass** (doc-8 S8) um zwei Werte erweitert: neue Einheit (mit Nummer des Kontakts) und Check.
- `rulesVersion` 3 (doc-4 R11).

Neue Kategorien für „fast richtig“ und „falsch“: `FORM_CONFUSION`, `AGREEMENT_CONFUSION`, `OTHER_FORM_OF_WORD`, `WORD_ORDER`, `DISTRACTOR_TILE`. Bisher hatte nur „fast richtig“ Kategorien (doc-4 R1); ab `rulesVersion` 3 kann auch „falsch“ welche haben.

**Umsetzung (SG-61, Entscheidungen des Entwicklers vom 18.12.2026):**

- `answer_log.entry_id` bleibt `NOT NULL`, damit die Migration nur hinzufügt. Antworten zu einer Einheit ohne Wort speichern dort einen leeren Text; die App liest ihn als „kein Eintrag“. Den Lerngegenstand zeigt `unit_id`: gesetzt heißt Einheit.
- Die Übungsart kennt Auswahl, Tippen, Satzauswahl und Satzpuzzle. „Check“ steht als Anlass im Protokoll (G10.2), die Übungsart ist die der jeweiligen Übung. Ob die Einführungskarte selbst einen Protokolleintrag bekommt (z. B. für ihre Dauer), regelt die Oberfläche (SG-64); bis dahin legt „Verstanden, üben“ nur den Lernstand an.
- Ein Check wird erst gespeichert, wenn er entschieden ist, mit allen Antworten in einer Transaktion. Nur die letzte, entscheidende Antwort trägt die FSRS-Bewertung (Easy oder Again); ein abgebrochener Check hinterlässt nichts.
- „Angekommen“ (G8) setzt eine Antwort mit Ergebnis „richtig“ voraus, „fast richtig“ zählt nicht. Ob die Antwort an einem späteren Lerntag liegt (`unitSettledMinLearningDays`), entscheidet `core.session` (SG-63) und übergibt es der Bewertung.
- Die Antworten zu einer Einheit zählen bei der Abfrage der Antworten eines Eintrags nicht mit, auch wenn sie dessen Eintrags-ID tragen (G14.1).

Typische Auswertungen: häufigste Verwechslungen je Einheit (welche Zeitform mit welcher), Fehlerquote je Stufe und Leiter, Erfolg der Checks und spätere Fehler nach bestandenem Check, Dauer von Karte und Puzzle gegen die Schätzwerte.

## G15 – Daten im Lexikon

Die Änderungen am Austauschformat stehen in doc-7 F10 (Formatversion 2, neue Katalog- und Grammatik-Datei). Hier der Überblick und die Herkunft der Formen.

### G15.1 Was das Lexikon liefert

| Daten | Datei | Inhalt |
|---|---|---|
| Kennzeichnung | Lexikon-Datei (`es.json`), Feld `units` je Beispielsatz | Einheiten, die der Satz voraussetzt (G11) |
| Formen | Lexikon-Datei, Feld `inflection` je Eintrag | Formenklasse, Muster und Abweichungen von der Regel; das Werkzeug erzeugt daraus die vollständige Formtabelle |
| Katalog | Katalog-Datei `tools/lexicon/grammar/es.catalog.json` (Repo) | je Einheit ID, Name, Typ, Leiter, Niveau, Position, Voraussetzungen, Status (`active`, `deprecated`) |
| Einführungskarten | Grammatik-Datei `grammar/es.json` (private Ablage), je Einheit | Regel, Tabelle, Beispiele, Stand `draft`/`reviewed` (G10) |
| Sätze je Einheit | Grammatik-Datei, je Einheit | Satz mit markierter Stelle, Übersetzung, `units`, weitere passende Formen und je nach Leiter Gegenform (Kontrast), falsche Varianten (Satzbau) oder erlaubte andere Reihenfolgen (Satzpuzzle) |

- **Zellen** sind Texte der Form `<bereich>.<person>`, z. B. `pres.1sg`, `indef.3pl`, `impf.1pl`, `perf.2sg`, `imp.2sg`, `ger`, `part`; bei Nomen `sg`, `pl`; bei Adjektiven und Begleitern `m.sg`, `f.sg`, `m.pl`, `f.pl`. Die Liste der Zellen und ihre Anzeige (*nosotros · Präsens*) liefert das Sprachmodul (G18). Erzeugt werden nur Zellen, die eine Einheit des Katalogs braucht.
- **Einheiten je Zelle** ordnet das Werkzeug zu, nicht das LLM: aus Formenklasse und Muster (z. B. *tener*: `pres.1sg` → `es.praes.yo-unreg`, `pres.2sg` → `es.praes.stamm-ie`, `pres.1pl` → `es.praes.er-ir`).
- Der **Katalog** ist selbst formuliert (G3) und liegt im Repo, auch weil das Testlexikon ihn braucht. Karten und Sätze je Einheit liegen wie die Beispielsätze in der privaten Ablage (doc-6 Q5); ins Repo kommt nur eine handgeschriebene Beispiel-Grammatik-Datei für das Testlexikon.
- Die **Lexikon-DB** bekommt Tabellen für Katalog, Karten, Sätze je Einheit und Formtabellen sowie die Kennzeichnung je Beispielsatz (neue Schemaversion, doc-3 E8).

### G15.2 Herkunft der Formen

Entscheidung des Entwicklers vom 18.12.2026:

1. **Regelmäßige Formen** erzeugt das Werkzeug nach den Regeln des Spanischen aus Lemma und Formenklasse (Verben `ar`, `er`, `ir`; Plural; Adjektivendungen). Das Perfecto entsteht aus *haber* und dem Partizip.
2. **Unregelmäßige Formen** liefert die LLM-Anreicherung: die Muster (z. B. `stamm-ie`, `yo-unreg`) und die Formen, die von der Regel abweichen. Das Werkzeug prüft, dass jede Abweichung durch ein Muster erklärt ist.
3. **Abgleich mit einer Fremdquelle:** Das Werkzeug vergleicht die Formtabellen der Verben mit der Verbdatenbank von Fred Jehle (rund 600 vollständig konjugierte Verben) und meldet Abweichungen als Warnung; der Entwickler entscheidet. Verben, die dort fehlen, kommen in die Stichprobe.

**Umsetzung (SG-58):** Regeln und Muster liegen in `tools/lexicon/lexicon_tools/es_forms.py`, die Liste der Muster in `tools/lexicon/README.md`. Der Abgleich der Regeln mit allen 637 Verben der Jehle-Datenbank ergab: 621 Verben lassen sich mit Mustern und Formen genau nachbilden, die übrigen Abweichungen sind Eigenheiten der Datenbank (z. B. fehlendes Pronomen in indef.2pl reflexiver Verben) oder Formen, die das Werkzeug bewusst anders bildet.

**Lizenzprüfung der Fremdquelle:** Die Jehle-Datenbank wird in mehreren Aufbereitungen auf GitHub und npm verbreitet und steht laut deren Paketangaben und einem Datensatz-Spiegel unter **CC BY-NC-SA 3.0** (Namensnennung, nicht kommerziell, Weitergabe unter gleichen Bedingungen). Das sind dieselben Bedingungen wie bei ELELex (doc-6 Q2). Sie wird nur zur Prüfung im Werkzeug genutzt: Die Datei liegt in der privaten Ablage, ihre Daten gehen weder in die App noch ins Repo. Vor dem Download bestätigt der Umsetzungs-Task die Lizenz anhand der Lizenzdatei der gewählten Aufbereitung und trägt die Quelle in doc-6 ein. Verworfen wurde verbecc (Code unter LGPL-3.0): Seine spanischen Daten stammen aus einem anderen Projekt, dessen Datenlizenz nicht geklärt ist.

**Begründung:** Regeln sind für regelmäßige Formen fehlerfrei und kosten nichts. Das LLM kennt die Unregelmäßigkeiten, kann sich aber vertun; der Abgleich mit einer unabhängigen Quelle fängt das ab, ohne deren Daten auszuliefern. Die Formen ganz aus der Fremdquelle zu übernehmen, würde Verben außerhalb ihrer rund 600 nicht abdecken und die Lizenz in die App tragen.

## G16 – Übergang

### G16.1 Lexikon

- Das Startpaket wird auf Formatversion 2 gehoben: Ein Schritt im Werkzeug ergänzt die neuen Felder, eine Batch-Anreicherung liefert Kennzeichnung und Formenklassen für die vorhandenen Einträge. IDs, Bedeutungen und Sätze bleiben unverändert.
- Die Einschränkung aus SG-47 (Verbsätze nur im Präsens und Infinitiv) entfällt für neue Sätze, weil jeder Satz gekennzeichnet ist. Bestehende Sätze bleiben.
- Der Hinweis mit der Grundform (SG-46, doc-4 R8.1) bleibt im Lückensatz der Wortleiter und gilt auch im Lückensatz der Einheiten (G9.1).

### G16.2 Lerner-DB

- **Nur hinzufügende Migration:** eine neue Tabelle für den Lernstand der Einheiten (G8) und neue Spalten im Antwortprotokoll (G14.5), die für alte Antworten leer bleiben. Keine Zeile wird geändert oder gelöscht (doc-3 E7).
- **Keine Einheit ist nach dem Update freigeschaltet.** Alle Einheiten werden neu eingeführt (Entscheidung vom 17.12.2026); die erste Sitzung beginnt mit `es.satz.aussage` und der Anlaufphase (G13.3). Bekannte Einheiten lassen sich per Check überspringen (G10.2).

### G16.3 Einträge auf Stufe 4

Die gespeicherte Stufe bleibt, wie sie ist. Die App rechnet mit der **wirksamen Stufe** = kleinerer Wert aus gespeicherter Stufe und Endstufe:

- **Verben ohne Infinitiv-Satz** haben die Endstufe 3 (G11.4). Ein Verb mit gespeicherter Stufe 4 hat die wirksame Stufe 3 und bekommt die Übung aus Stufe 3. Status: „sitzt“, wenn die wirksame Stufe die Endstufe ist und die Stabilität reicht (doc-4 R5). Bei der nächsten Antwort wird die neue Stufe aus der wirksamen Stufe berechnet und gespeichert, z. B. bleibt sie nach „richtig“ bei 3.
- **Andere Einträge auf Stufe 4** behalten die Endstufe 4. Solange keiner ihrer Sätze sichtbar ist, bekommen sie die Ersatzübung aus G11.4.
- Der FSRS-Stand bleibt unverändert. Er beschreibt weiter, wie gut das Wort sitzt.
- Die Wirkung ist eine reine Berechnungsregel ab `rulesVersion` 3, kein Umschreiben der Lerner-DB.

### G16.4 Auslieferung

Lexikon-DB mit der neuen Schemaversion und App mit dem neuen Lernermodell gehen in derselben Version auf die Geräte. Die Prüfliste aus doc-10 gilt: Migration der Lerner-DB, unveränderte Eintrags-IDs, neue `rulesVersion`.

## G17 – Konfiguration

Die Schwellwerte liegen wie in doc-4 R11 und doc-8 S9 als benannte Konfiguration vor: Werte für Leiter und Bewertung in `core.learner` (mit `rulesVersion`), Werte für Freischaltung und Planung in `core.session` (mit `sessionRulesVersion`). Beide Versionen steigen mit der Umsetzung.

| Name | Startwert | Regel | Ort |
|---|---|---|---|
| `unitFinalStage` | 3 (Kontrast 2) | G9.1 | `core.learner` |
| `unitRatingKnownAlready` | Easy | G10.2 | `core.learner` |
| `unitRatingCheckFailed` | Again | G10.2 | `core.learner` |
| `lemmaInsteadOfFormInUnitIsNearMiss` | false | G14.2 | `core.learner` |
| `otherFormOfWordIsNearMiss` | true | G14.4 | `core.learner` |
| `verbFinalStageWithoutInfinitiveSentence` | 3 | G11.4 | `core.learner` |
| `maxUnitChecksPerSession` | 3 | G10.2, G13.3 | `core.session` |
| `unitMinKnownWords` | 3 | G13.2 | `core.session` |
| `unitKnownWordMinStage` | 2 | G13.2 | `core.session` |
| `unitMinSentences` | 5 | G13.2 | `core.session` |
| `unitSettledMinLearningDays` | 1 | G8, G13.3 | `core.session` |
| `maxNewUnitsPerDay` | 1 | G13.3 | `core.session` |
| `unitRampUpCount` | 10 | G13.3 | `core.session` |
| `maxNewUnitsPerSessionRampUp` | 2 | G13.3 | `core.session` |
| `maxNewUnitsPerDayRampUp` | 4 | G13.3 | `core.session` |
| `unitIntroAfterExercises` | 3 | G13.4 | `core.session` |
| `maxContactsNewUnit` | 3 | G13.4 | `core.session` |
| `estimatedSecondsIntroCard` | 60 | G13.4 | `core.session` |
| `estimatedSecondsPuzzle` | 20 | G13.4 | `core.session` |

Werte des Werkzeugs (z. B. 15 bis 20 Sätze je Einheit, Grenzen für Karten) stehen in dessen Arbeitsanweisung, nicht in der App.

## G18 – Aufteilung und Umsetzung

### G18.1 Kern, Sprachmodul und Lexikon

Der Kern bleibt sprachunabhängig (doc-2 Abschnitt 7). Er kennt nur „Einheit mit Typ, Leiter, Voraussetzungen, Karte und Stoff“:

| Teil | Aufgabe |
|---|---|
| Kern (`core.model`, `core.learner`, `core.session`) | Lernstand je Einheit, Leiter, Bewertung nach G14, Sichtbarkeitsregel, Freischaltung und Planung. Einheiten-IDs und Zellen sind für ihn undurchsichtige Texte. |
| Lexikon-DB | Katalog, Karten, Sätze je Einheit, Formtabellen mit Einheiten je Zelle, Kennzeichnung der Beispielsätze |
| Sprachmodul (`lang.api`, `lang.es`) | Anzeige der Zellen (*nosotros · Präsens*), Zerlegung eines Satzes in Kacheln (Satzzeichen, Großschreibung am Satzanfang) |
| Werkzeug (`tools/lexicon/`) | Formen nach Regeln, Einheiten je Zelle, Gegenprüfung (G12), Abgleich mit der Fremdquelle, Herstellung von Karten und Sätzen je Einheit |

Sprachspezifische Regeln zum Bilden von Formen braucht die App nicht, weil das Lexikon die fertigen Tabellen liefert.

### G18.2 Umsetzungs-Tasks (Meilenstein m-2)

Angelegt mit SG-48:

1. **SG-57** Austauschformat Version 2 und Lexikon-DB: Schemata für Lexikon- und Grammatik-Datei, Bautool, neue Tabellen, Testlexikon (doc-7 F10).
2. **SG-58** Formen und Gegenprüfung im Werkzeug: Formen nach Regeln, Einheiten je Zelle, Gegenprüfung, Abgleich mit der Jehle-Datenbank samt Lizenzbestätigung.
3. **SG-59** Startpaket auf Formatversion 2 heben: Arbeitsanweisung für Kennzeichnung und Formen, Batch, Prüfung, Übernahme, Sicherung.
4. **SG-60** Einführungskarten und Sätze je Einheit herstellen: Arbeitsanweisung, Batch, zweite Prüfrunde, Prüfung durch den Entwickler.
5. **SG-61** Lernstand je Einheit und Bewertung: Lerner-DB-Migration, Modell, Leiter, Bewertung nach G14, Antwortprotokoll, wirksame Stufe (G16.3).
6. **SG-62** Sichtbarkeit der Sätze und Wortleiter: Sichtbarkeitsregel, Endstufe der Verben, Ersatzübung auf Stufe 4.
7. **SG-63** Freischaltung und Sitzungsplanung mit Einheiten (G13), Zusammenfassung und Sitzungsdaten.
8. **SG-64** Oberfläche für Einführungskarte, Check und Übungen der Form-, Kontrast- und Kongruenz-Einheiten.
9. **SG-65** Oberfläche für Satzbau: Satzauswahl und Satzpuzzle.
