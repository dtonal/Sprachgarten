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

*Ergebnis von SG-54 · Grundlage: doc-1 (5, 8.6, 10), doc-2 (2, 5), doc-6, doc-8 · Status: Katalog für Spanisch bis A2 entschieden (18.12.2026); SG-48 schreibt dieses Dokument mit dem Modell der Lerneinheiten fort*

Bisher lernt die App nur Wörter. Sätze setzen aber Grammatik voraus: Zeitformen, Verneinung, Fragen, Wortstellung, Kongruenz. Die erste Nutzung (SG-28) hat gezeigt, dass Lückensätze Formen verlangten, die nie eingeführt waren (Übergangslösung SG-47). doc-1 und doc-2 sehen Grammatik als eigene Wissenseinheiten mit einem Katalog pro Sprachmodul vor. Dieses Dokument legt den Katalog für Spanisch bis A2 fest: welche Einheiten es gibt, wie sie aufeinander aufbauen und in welcher Reihenfolge sie drankommen. Wie eine Einheit eingeführt, geübt und im Lernermodell geführt wird, legt SG-48 fest.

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

**Typen:** Der Typ sagt, worin das Muster besteht. Er ist ein Hinweis für SG-48, welche Übungsformen passen (Skizze aus SG-48).

- **Form:** die richtige Wortform bilden oder auswählen, z. B. Konjugation, Partizip, Wahl zwischen *ser* und *estar*, Perfecto oder Indefinido. Passende Übungen: Form erkennen, Form bilden, Form im Satz.
- **Satzbau:** Stellung und Aufbau des Satzes, z. B. Verneinung, Fragen, Stellung der Pronomen, Nebensätze. Passende Übungen: Satzpuzzle, Umformen (doc-1 Abschnitte 8.5 und 8.6).
- **Kongruenz:** Übereinstimmung in Genus und Numerus, z. B. Artikel, Adjektiv, Possessiv. Passende Übung: im Satz mitprüfen (doc-1 Abschnitt 8.6).

**Stabile IDs:** Sobald der Lernstand Einheiten speichert (SG-48), gelten für ihre IDs dieselben Regeln wie für Eintrags-IDs (doc-7 F4): nie umbenennen, nie neu vergeben. Bis dahin dürfen sich IDs in diesem Dokument noch ändern.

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
- Ausrufe mit *¡Qué …!*, Uhrzeit, Datum und Wetter (*hace frío*): feste Wendungen. Wie sie behandelt werden, ist eine offene Frage für SG-48 (G7).

---

## G4 – Progression

Die Reihenfolge in G3 ist die Progression: die Reihenfolge, in der die App neue Einheiten vorschlägt. Sie verbindet drei Begründungen.

**1. Referenzinventar:** Umfang und Grenze zu B1 folgen dem Grammatikinventar A1–A2 des Instituto Cervantes (G2). Innerhalb von A1 bestätigt das Lehrwerk die Grundordnung: erst *ser*, regelmäßiges Präsens, *hay*/*estar*, dann unregelmäßiges Präsens und pronominale Verben, am Ende das Perfecto.

**2. Häufigkeit in den eigenen Daten (G5):** Wo das Referenzinventar keine Reihenfolge vorgibt, kommt früher, was mehr Sätze des Lexikons nutzbar macht. Deshalb stehen Possessiva (23 % der Sätze) im ersten Drittel von A1 und Stammwechsel e → ie (12 %, vor allem *tener* und *querer*) sowie die unregelmäßige yo-Form (11 %, vor allem *tengo*) um die Mitte von A1, deutlich vor Einheiten wie *usted* oder doppelter Verneinung (unter 2 %).

**3. Lernziel von Person A (doc-2 Abschnitt 2):** erst Alltag, später Zeitungstexte und Gespräche. Daraus folgt die Ordnung von A2:

- Pronomen und Nebensätze (34–40) kommen vor den Vergangenheitsformen, weil sie schon im Präsens den Alltag erweitern und in fast jedem Text vorkommen.
- Das Perfecto steht schon am Ende von A1 (32): Im Spanischen Spaniens (`es-ES`) erzählt man damit, was heute oder in dieser Woche passiert ist, also im Alltagsgespräch sehr häufig.
- Das Indefinido (42–44) folgt vor dem Imperfecto (45–46): Zeitungstexte berichten überwiegend im Indefinido, Beschreibungen und Gewohnheiten im Imperfecto kommen danach.
- Der Imperativ (47–49) steht am Schluss: Für das Lesen und für Gespräche unter Bekannten ist er weniger wichtig als die Vergangenheit, im Alltag reichen anfangs Fragen mit *¿Puedes …?*.
- *ser*/*estar* beim Adjektiv (50) braucht viele bekannte Adjektive und beide Verben sicher und kommt deshalb zuletzt.

Die Progression ist ein Startstand. Die Freischaltung selbst ist adaptiv (SG-48, in Anlehnung an doc-8): Die nächste Einheit kommt erst, wenn die vorige sitzt und genug passende Wörter bekannt sind. Die Reihenfolge darf deshalb von der Nummer abweichen, solange die Voraussetzungen erfüllt sind.

---

## G5 – Auswertung des Startpakets und Basis-Einheiten

**Methode:** Ein einmaliges Skript (nicht im Repo) hat allen 415 Beispielsätzen der 299 angereicherten Einträge des Startpakets die Einheiten zugeordnet, die sie voraussetzen. Grundlage waren reguläre Ausdrücke und eine Liste der vorkommenden Verben mit ihrer Konjugationsklasse und ihren Unregelmäßigkeiten. Alle Treffer wurden von Hand nachgeprüft und korrigiert. Die Zahlen sind belastbare Näherungswerte, keine vollständige grammatische Analyse.

**Einschränkung:** Seit SG-47 stehen Verben im Lückensatz nur im Präsens oder Infinitiv. Die eigenen Daten zeigen deshalb gut, welche Einheiten des Präsens häufig sind, sagen aber wenig über die Reihenfolge der Vergangenheitsformen. Die begründet G4 mit Referenzinventar und Lernziel.

**Basis-Einheiten:** 42 der 50 Einheiten kommen in den Sätzen des Startpakets vor. Sie sind die Basis-Einheiten. Anteil der Sätze, die die Einheit voraussetzen:

| Einheit | Sätze | Anteil |
|---|---|---|
| `es.satz.aussage` | 415 | 100 % |
| `es.praes.er-ir` | 182 | 44 % |
| `es.nomen.genus-artikel` | 181 | 44 % |
| `es.praes.ar` | 141 | 34 % |
| `es.det.possessiv` | 95 | 23 % |
| `es.adj.kongruenz` | 68 | 16 % |
| `es.nomen.plural` | 64 | 15 % |
| `es.verb.ser` | 61 | 15 % |
| `es.praes.stamm-ie` | 49 | 12 % |
| `es.det.mengen` | 46 | 11 % |
| `es.praes.yo-unreg` | 45 | 11 % |
| `es.neg.no` | 42 | 10 % |
| `es.det.demonstrativ` | 37 | 9 % |
| `es.frage.janein` | 33 | 8 % |
| `es.frage.wort` | 32 | 8 % |
| `es.praes.stamm-ue` | 27 | 7 % |
| `es.verb.modal-inf` | 24 | 6 % |
| `es.verb.gustar` | 20 | 5 % |
| `es.pron.direkt` | 19 | 5 % |
| `es.verb.ir` | 18 | 4 % |
| `es.verb.estar` | 14 | 3 % |
| `es.pron.indirekt` | 13 | 3 % |
| `es.verb.reflexiv` | 11 | 3 % |
| `es.pron.praep`, `es.verb.hay`, `es.neg.doppelt`, `es.praep.a-personal`, `es.verb.tener-que` | je 7 | je 2 % |
| `es.praes.stamm-i`, `es.satz.inhalt` | je 6 | je 1 % |
| `es.futur.ir-a`, `es.perf.regular`, `es.satz.vergleich` | je 4 | je 1 % |
| `es.satz.relativ`, `es.satz.kausal-temporal` | je 3 | unter 1 % |
| `es.pron.stellung` | 2 | unter 1 % |
| `es.indef.regular`, `es.indef.unreg`, `es.satz.si-praes`, `es.imperativ.tu`, `es.pron.usted`, `es.verb.estar-gerundio` | je 1 | unter 1 % |

Ein Satz setzt im Mittel etwa 4 Einheiten voraus (1 bis 8).

**Sätze über das Präsens hinaus:** 7 Sätze setzen Perfecto (4), Indefinido (2) oder Imperativ (1) voraus, obwohl ihr Zielwort kein Verb ist. SG-47 hat nur Verb-Lückensätze eingeschränkt. Weil alle Einheiten neu eingeführt werden (Entscheidung vom 17.12.2026), bleiben diese Sätze gesperrt, bis die Einheit freigeschaltet ist.

**Einheiten ohne Sätze im Startpaket:** `es.pron.se-lo`, `es.perf.partizip-unreg`, `es.indef.perf-kontrast`, `es.impf`, `es.impf.kontrast`, `es.imperativ.usted`, `es.imperativ.pron`, `es.verb.ser-estar-adj`. Auch die meisten anderen A2-Einheiten haben nur 1 bis 4 Sätze. Für Übungen in A2 reichen die Sätze aus der Anreicherung je Wort also nicht (G7).

**Abdeckung entlang der Progression:** Ein Satz ist erst nutzbar, wenn alle Einheiten, die er voraussetzt, freigeschaltet sind. Anteil der Sätze des Startpakets, die nach den ersten n Einheiten der Progression nutzbar sind:

| freigeschaltet | 5 | 10 | 15 | 20 | 25 | 31 | 33 (Ende A1) | 40 | 50 |
|---|---|---|---|---|---|---|---|---|---|
| nutzbare Sätze | 9 % | 29 % | 47 % | 71 % | 81 % | 92 % | 93 % | 99 % | 100 % |

Am Anfang gibt es also nur wenige Sätze für Übungen mit Satzbezug (Kaltstart, G7).

---

## G6 – Folgen für andere Tasks

- **SG-48 (Lerneinheiten):** übernimmt Katalog und IDs, legt Einführung, Leiter, Freischaltung und Lernstand je Einheit fest und schreibt dieses Dokument fort.
- **Neue Formatversion des Lexikons (doc-7 F7):** jeder Satz bekommt die IDs der Einheiten, die er voraussetzt. Die Liste der Einheiten liefert das Sprachmodul bzw. die Lexikon-DB.
- **SG-34 (weitere Pakete):** reichert erst mit der neuen Formatversion an, wie in SG-48 entschieden.
- **SG-41 (KI-Inhalte):** erzeugte Sätze dürfen nur freigeschaltete Einheiten voraussetzen und werden mit ihnen gekennzeichnet.

---

## G7 – Offene Fragen für SG-48

1. **Kaltstart:** Nach 10 Einheiten sind erst 29 % der Sätze nutzbar (G5). Wie überbrückt die App den Anfang? Möglich sind z. B. eine schnelle Folge der ersten Einheiten oder Übungen ohne Satz auf den unteren Leiterstufen.
2. **Feste Wendungen:** Setzen Einträge wie *me llamo*, *tengo … años* oder *¿qué tal?* ihre Einheiten voraus oder gelten sie als Vokabel ohne Einheit? Das betrifft auch Uhrzeit, Wetter und Ausrufe (G3).
3. **Sätze je Einheit:** Die Anreicherung erzeugt Sätze je Wort. Für Einheiten mit wenigen oder keinen Sätzen (G5) braucht es eigene Sätze je Einheit, z. B. 15 bis 20 aus häufigen Wörtern, erzeugt im Werkzeug unter `tools/` wie die Einführungskarten.
4. **Automatische Gegenprüfung:** Welche Einheiten lassen sich an einem Satz maschinell erkennen (Zeitform, Verneinung, Fragezeichen, Pronomen), damit die Kennzeichnung geprüft werden kann? Die Auswertung in G5 zeigt, dass einfache Regeln für viele Einheiten reichen, für Pronomen und Nebensätze aber eine Prüfung von Hand nötig war.
