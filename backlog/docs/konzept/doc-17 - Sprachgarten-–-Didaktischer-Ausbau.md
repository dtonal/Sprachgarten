---
id: doc-17
title: Sprachgarten – Didaktischer Ausbau
type: specification
created_date: '2026-12-29T10:20:27Z'
tags:
  - konzept
  - didaktik
  - lernlogik
---
# Sprachgarten – Didaktischer Ausbau

*Stand: 29.12.2026 · Grundlage: doc-2, doc-4, doc-8, doc-11, doc-12, doc-13, doc-14, doc-15 · Meilenstein m-4 „Didaktischer Ausbau“ · Status: Vorschlag, im Auftrag des Entwicklers vom 29.12.2026 als Meilenstein m-4 angelegt; die Einzelregeln legen die Tasks fest*

Dieses Dokument betrachtet die App aus Sicht der Sprachdidaktik. Es hält fest, was trägt, wo Lücken sind und welche Übungsformen sie schließen. Jeder Vorschlag hat einen Task im Meilenstein m-4 (D9). Wo ein Vorschlag eine Regel aus doc-4, doc-8 oder doc-11 ändert, legt der Task die Regel dort fest; dieses Dokument nennt Ziel, Begründung und Empfehlung.

---

## D1 – Befund

### D1.1 Was trägt

- **Verteiltes Lernen und aktiver Abruf:** FSRS, Wiederholung nach 3 bis 5 anderen Übungen (doc-8 S5) und die Leiter Erkennen, Hören, Abrufen, Kontext (doc-4 R2) folgen dem Forschungsstand.
- **Genus als Pflicht** ab Stufe 3 (doc-4 R7.2): Das Genus wird nebenbei mitgelernt.
- **Akzente zählen:** *si* statt *sí* ist falsch, weil es ein anderes Wort ist (doc-4 R6.2 Schritt 3). In den Grammatik-Einheiten ist *hablo* statt *habló* eine Formverwechslung, kein Tippfehler (doc-11 G14).
- **Grammatik** mit Einführungskarte, „Kenne ich schon“ mit Check und Sätzen, die nur freigeschaltete Grammatik voraussetzen (doc-11 G10, G11).
- **Lesen** mit 95 % bekannten Wörtern (doc-12 I3): Ab dieser Abdeckung liest man ohne ständiges Nachschlagen. Echte Texte aus Fotos (doc-15) verbinden das Lernen mit dem Alltag.
- **Kein Druck:** keine Streaks, Ranglisten oder Strafen (doc-2 Abschnitt 4).

### D1.2 Lücken

1. **Hörverstehen auf Satzebene fehlt.** Gehört wird nur auf Stufe 2, und dort ein einzelnes Wort. Ab Stufe 3 kommt ein Wort nur noch als Tipp-Übung. Für das Ziel „Gespräche führen“ (doc-2 Abschnitt 2) muss man Wörter im Redefluss erkennen; das übt die App nicht.
2. **Der Erstkontakt ist Raten.** Ein neues Wort beginnt mit vier Optionen ohne Einführung (doc-4 R3). Wer falsch rät, hat sich zuerst eine falsche Bedeutung vorgestellt; bei Anfängern hält sich das. doc-4 R14 sieht vor, das anhand des Antwortprotokolls zu entscheiden.
3. **Die Rückmeldung nach Fehlern ist knapp.** Nach einer falschen Wahl zeigt die App die Lösung, aber nicht, was gewählt wurde. Der ähnlich aussehende Ablenker (doc-4 R9, *pero/perro*) entfaltet seinen Nutzen erst, wenn die Verwechslung sichtbar wird.
4. **Wörter stehen allein.** Stufe 1 bis 3 üben Wortgleichungen „Deutsch = Spanisch“. Gesprochene Sprache besteht zu einem großen Teil aus festen Verbindungen (*tomar una decisión*, *hacer la cama*, *poner la mesa*). Feste Wendungen gibt es als Einträge (doc-4 R10), Kollokationen nicht.
5. **Sprechen fehlt.** Bewusst im MVP (doc-2 Abschnitt 4). Ohne eigenes Sprechen bleiben Aussprache und Abruf im Gespräch langsam.
6. **Enge Wortfelder stören sich.** Neue Wörter aus einem engen Bedeutungsfeld gleichzeitig zu lernen (alle Farben, alle Wochentage, *tenedor/cuchillo/cuchara*) erschwert das Lernen durch gegenseitige Störung (Tinkham 1993, Waring 1997). Lose Themen („auf dem Markt“) helfen dagegen. Die Häufigkeitsreihenfolge vermeidet das meist; Vormerkungen aus einer Foto-Lektion (doc-13) und ein Sammelbuch nach Wortfeldern (doc-14 Abschnitt 2) können es wieder erzeugen.

## D2 – Grundsätze für neue Übungen

- **Offline und ohne Wartezeit:** wie das Training (doc-3 E16, doc-12 I9). KI darf Stoff vorab liefern, nie zur Laufzeit bewerten (doc-4 R14).
- **Bewerten nur, was sicher prüfbar ist:** Eine Übung ändert einen Lernstand nur, wenn sie genau einen Lerngegenstand eindeutig prüft (doc-11 G14.1). Sonst läuft sie ohne Lernstand wie „Lesen“ und wird protokolliert, damit sich später entscheiden lässt, ob sie als Signal taugt.
- **Nur Bekanntes voraussetzen:** Sätze in Übungen setzen nur freigeschaltete Grammatik voraus (doc-11 G11.2).
- **Kein Druck:** keine Punkte, Serien oder Zeitlimits.
- **Der Kern bleibt sprachunabhängig:** Sprachspezifisches (Zahlwörter, Minimalpaare) liefert das Sprachmodul über `lang.api`.

## D3 – Rückmeldung nach Fehlern

Nach einer falschen Wahl stellt die App gegenüber, was gewählt und was gesucht war: „Du hast *aber* gewählt, das ist *pero*. Gesucht war *perro* – Hund.“ Beide Wörter lassen sich anhören. In den Auswahlübungen der Grammatik-Einheiten nennt sie die Zelle der gewählten Form (*hablo: hablar · yo · Präsens*); das Antwortprotokoll speichert sie schon (doc-11 G14.3). Tippt der Lernende auf Stufe 3 ein anderes Wort des Lexikons, nennt sie dessen Bedeutung.

**Begründung:** Kontrastive Rückmeldung macht die Verwechslung bewusst und damit korrigierbar. Die Daten sind vorhanden, Bewertung und Leiter ändern sich nicht.

## D4 – Erstkontakt neuer Wörter

Zuerst wird das Antwortprotokoll ausgewertet (doc-4 R14): Wie oft ist die erste Antwort falsch, wie oft fällt ein richtig geratenes Wort beim nächsten Kontakt durch, wie oft kehrt dieselbe Verwechslung wieder. Sind Fehlstarts häufig, beginnt ein neues Wort mit einer kurzen Einführung: Wort, Audio, Hauptbedeutung, ein Beispielsatz mit Übersetzung, „Weiter“ und „Kenne ich schon“. Die erste Übung folgt nach einigen anderen Übungen, damit sie nicht nur das gerade Gesehene wiederholt.

**Empfehlung:** Hat das neue Wort einen bekannten Verwandten in der Wortfamilie (*trabajar* → *el trabajador*), ersetzt dieser Hinweis die Einführung (D7.2). Das Erschließen ist lernwirksamer als das bloße Zeigen.

## D5 – Hören

### D5.1 Hörgeschichte

Geschichten (doc-12 I3) und Lesetexte (doc-15) lassen sich erst nur hören, dann lesen. Der Text ist verdeckt, die App liest Satz für Satz vor, der Lernende kann zurück, weiter und langsamer hören und den Text jederzeit aufdecken. Kein Lernstand, wie „Lesen“.

### D5.2 Satz hören, Übersetzung wählen

Nur das Audio eines Satzes, dazu drei deutsche Übersetzungen, genau eine richtig. Die Ablenker sind Übersetzungen anderer Sätze, bevorzugt mit ähnlichen Wörtern.

### D5.3 Diktat

Einen Satz hören und nachtippen. Bewertet wird Wort für Wort mit der Normalisierung aus doc-4 R6.1, die Rückmeldung markiert die falschen Wörter. Übt die Zuordnung von Laut und Schrift (stummes *h*, *ll/y*, *c/z/s*, *b/v*) und das Erkennen von Wortgrenzen im Redefluss.

### D5.4 Minimalpaare und Betonung

„Was hast du gehört?“ zwischen zwei bis drei Wörtern, die sich nur in einem Laut oder in der Betonung unterscheiden: *pero/perro*, *caro/carro*, *papa/papá*, *término/termino/terminó*, *hablo/habló*. Paare liefern ähnlich aussehende Einträge (doc-4 R9) und die Formtabellen (doc-11 G15). *b/v* klingen im Spanischen gleich und sind kein Minimalpaar. Voraussetzung: Die Sprachausgabe betont die Formen hörbar verschieden; das prüft der Task auf dem Gerät.

### D5.5 Offene Fragen: Einbau, Bewertung, Lernstand

Bevor D5.2 bis D5.4 und D6 umgesetzt werden, entscheidet SG-128:

1. **Ort:** in der Sitzung (Zeitbudget, Mischung nach doc-8) oder als eigener Bereich. **Empfehlung:** in der Sitzung, als Übung für Einträge, die schon auf Stufe 3 oder höher stehen. Nur dort wird regelmäßig geübt; ein eigener Bereich wird erfahrungsgemäß selten geöffnet.
2. **Lerngegenstand und Lernstand:** Ein Satz enthält mehrere Wörter. **Empfehlung:** Der Satz gehört zu genau einem fälligen Eintrag (wie der Lückensatz) und zählt für dessen Lernstand nur, wenn das Zielwort richtig ist; Fehler in den übrigen Wörtern zeigt die Rückmeldung, ohne zu bewerten. Alternative: zunächst ohne Lernstand, nur protokollieren.
3. **Getrennter Stand für Hören:** doc-3 E11 sieht einen FSRS-Stand je Eintrag vor und eine Trennung von Verstehen und Sprechen erst mit Stufe 5. Zu entscheiden ist, ob Hörübungen den bestehenden Stand ändern oder ob ein eigener Hörstand nötig ist.
4. **Bewertung des Diktats:** welche Abweichungen „fast richtig“ sind (Akzente, Tippfehler nach doc-4 R6.3) und wie mit Satzzeichen und Zahlen umzugehen ist.
5. **Dosierung:** Schätzdauer je Übung für doc-8 S1, Anteil der Hörübungen je Sitzung, Verhalten bei „Ohne Ton“ (doc-4 R2).
6. **Satzauswahl:** nur sichtbare Sätze (doc-11 G11.2), nur mit bekannten Wörtern, Höchstlänge.
7. **Sprechen (D6):** Mikrofonberechtigung, Umgang mit Aufnahmen, Datenschutz.

## D6 – Sprechen: Nachsprechen

Ein Satz wird vorgelesen, der Lernende spricht ihn nach und nimmt sich auf; dann spielt die App Vorlage und eigene Aufnahme nacheinander ab (Shadowing). Keine Bewertung und kein Lernstand, keine Spracherkennung. Die Aufnahme bleibt flüchtig auf dem Gerät und geht nie an einen Anbieter. Angeboten an Sätzen in „Lesen“ und in der Rückmeldung der Lückensätze.

**Begründung:** Nachsprechen schult Rhythmus, Betonung und Aussprache und ist der kleinste Schritt zum eigenen Sprechen. Spracherkennung (doc-2 Abschnitt 5) bleibt ein späterer Schritt. Die Mikrofonberechtigung ändert `AndroidManifest.xml`; der PR steht damit auf der Sperrliste (doc-5 K12).

## D7 – Wortverbindungen und Wortschatztiefe

Die Vorschläge D7.1 bis D7.6 brauchen neue Angaben im Lexikon. Sie entstehen in einer Anreicherung nach dem Muster aus doc-3 E15, am besten zusammen mit dem nächsten Lexikon-Paket (SG-34), damit jeder Eintrag nur einmal angereichert wird.

### D7.1 Kollokationen

Zu Nomen und Verben ihre typischen Verbindungen (*tomar una decisión*, *hacer la cama*, *poner la mesa*, *tener prisa*). Übung: „Welches Verb passt?“ ___ *una decisión* → Auswahl aus vier Verben, später getippt. Auf welcher Stufe die Übung steht und für welchen Eintrag sie zählt, legt der Task in doc-4 fest. **Empfehlung:** als Variante der Stufe 4 für Verben, deren Leiter heute bei Stufe 3 endet (doc-4 R2), gewertet für das Verb.

### D7.2 Wortfamilien und Wortbildung

Verwandte Einträge (*trabajar – el trabajo – el trabajador*) und regelmäßige Entsprechungen zum Deutschen (*-tät* → *-dad*, *-tion* → *-ción*). Angezeigt in den Wortdetails und beim Antippen in „Lesen“; als Hinweis beim Erstkontakt (D4).

### D7.3 Falsche Freunde

Einträge, die ein ähnlich klingendes deutsches Wort mit anderer Bedeutung haben: *el gimnasio* (Fitnessstudio, nicht Gymnasium), *el bufete* (Kanzlei, nicht Büfett), *constipado* (erkältet, nicht verstopft). Die deutsche Scheinbedeutung ist der beste Ablenker auf Stufe 1 und ein Hinweis in der Rückmeldung.

### D7.4 Kontext auf Stufe 3

Hat ein Eintrag eine mehrdeutige deutsche Hauptbedeutung, zeigt Stufe 3 zusätzlich eine typische Verbindung auf Deutsch als Hinweis (*treffen – eine Entscheidung ~*), ergänzend zum Hinweis zur Abgrenzung (doc-4 R7.1).

### D7.5 Wortfelder

Jeder Eintrag bekommt höchstens ein enges Wortfeld aus einer festen Liste (Farben, Wochentage, Monate, Besteck, Körperteile, Verwandtschaft …). Die Sitzungsplanung führt aus einem engen Wortfeld höchstens zwei neue Wörter je Sitzung ein (D1.2 Punkt 6). doc-14 kann die Liste für das Sammelbuch nutzen, freigeschaltet wird dort aber nach Wörtern, die sitzen, nicht nach gleichzeitig eingeführten.

### D7.6 Reaktionen im Gespräch

Zu festen Wendungen ihre üblichen Reaktionen (*¡Muchas gracias!* → *De nada*; *¿Qué tal?* → *Bien, ¿y tú?*; *Lo siento* → *No pasa nada*). Übung: passende Reaktion aus drei wählen. Vorstufe zu den Dialogen aus doc-12 I15.

## D8 – Weitere Übungen und Verbesserungen

### D8.1 Zahlen, Uhrzeit, Datum

Eigener Bereich außerhalb der Sitzung, ohne Lernstand, mit Stufen: 0–20, bis 100, bis 1000, große Zahlen, Uhrzeit, Datum, Preise. Zwei Richtungen: Zahl hören und als Ziffern tippen, Ziffern sehen und auf Spanisch tippen. Die Aufgaben erzeugt das Sprachmodul, unbegrenzt und ohne Lexikon. Zahlen sind beim Hören besonders schwer und im Alltag ständig nötig (Preise, Uhrzeiten, Telefonnummern).

### D8.2 Zusammenfassung zum Nachschauen

Die Wörter in der Zusammenfassung am Sitzungsende (doc-8 S6), vor allem unter „Braucht noch Übung“, lassen sich antippen: Bedeutungen, Beispielsatz mit Übersetzung, Vorlesen. Ein zweiter Blick direkt nach der Sitzung festigt das Gelernte.

### D8.3 Erst raten, dann aufdecken

Beim Antippen eines Worts in „Lesen“ und „Text lesen“ fragt die App auf Wunsch zuerst „Was könnte es heißen?“ und deckt erst beim zweiten Tippen auf. Übt das Erschließen aus dem Kontext, die wichtigste Strategie beim Lesen echter Texte. Ohne Eingabe und ohne Bewertung.

### D8.4 Satzpuzzle für Wörter

Aus Kacheln einen Satz mit dem Zielwort bauen, die deutsche Übersetzung ist vorgegeben (wie doc-11 G9.1). Ein sanfter Schritt zu Stufe 5 „frei benutzen“ (doc-2 Abschnitt 5). Stufe und Wirkung legt der Task in doc-4 fest.

## D9 – Reihenfolge und Tasks

Die Reihenfolge folgt dem Nutzen im Verhältnis zum Aufwand und den Abhängigkeiten. Sie ist im Backlog über die Priorität und die Reihenfolge (`ordinal`) der Tasks abgebildet. Priorität High: großer Nutzen mit vorhandenen Daten oder Voraussetzung für weitere Tasks. Medium: großer Nutzen, aber neue Daten oder Berechtigungen nötig. Low: Verfeinerungen.

| Rang | Task | Inhalt | Abschnitt | Priorität | braucht |
|---|---|---|---|---|---|
| 1 | SG-126 | Gegenüberstellung nach Fehlern | D3 | High | – |
| 2 | SG-127 | Hörgeschichte | D5.1 | High | – |
| 3 | SG-128 | Regeln für Hör- und Sprechübungen | D5.5 | High | – |
| 4 | SG-129 | Satz hören, Übersetzung wählen | D5.2 | High | SG-128 |
| 5 | SG-130 | Diktat | D5.3 | High | SG-128 |
| 6 | SG-131 | Fehlstarts beim Erstkontakt auswerten | D4 | Medium | – |
| 7 | SG-132 | Zahlen, Uhrzeit, Datum | D8.1 | Medium | – |
| 8 | SG-133 | Zusammenfassung zum Nachschauen | D8.2 | Medium | – |
| 9 | SG-134 | Lexikon-Anreicherung für D7 | D7 | Medium | – |
| 10 | SG-135 | Kollokationen | D7.1 | Medium | SG-134 |
| 11 | SG-136 | Minimalpaare und Betonung | D5.4 | Medium | SG-128 |
| 12 | SG-137 | Nachsprechen | D6 | Medium | SG-128 |
| 13 | SG-138 | Enge Wortfelder entzerren | D7.5 | Medium | SG-134 |
| 14 | SG-139 | Einführung beim Erstkontakt | D4 | Medium | SG-131 |
| 15 | SG-140 | Erst raten, dann aufdecken | D8.3 | Low | – |
| 16 | SG-141 | Falsche Freunde | D7.3 | Low | SG-134 |
| 17 | SG-142 | Kontext auf Stufe 3 | D7.4 | Low | SG-134 |
| 18 | SG-143 | Wortfamilien und Wortbildung | D7.2 | Low | SG-134 |
| 19 | SG-144 | Reaktionen im Gespräch | D7.6 | Low | SG-134 |
| 20 | SG-145 | Satzpuzzle für Wörter | D8.4 | Low | – |

## D10 – Bewusst nicht in m-4

- **Spracherkennung und Bewertung der Aussprache:** erst nach Erfahrungen mit dem Nachsprechen (D6).
- **Freie Produktion mit KI-Bewertung** (Stufe 5, Gespräche): braucht eine Bewertung zur Laufzeit, die doc-4 R14 ausschließt.
- **Antwortzeit als Signal** (doc-4 R3): bleibt bei der Auswertung des Antwortprotokolls.
- **Schwedisch:** folgt mit SG-33.

## D11 – Folgen für andere Dokumente

- **doc-2 Abschnitt 5:** verweist auf dieses Dokument und m-4.
- **doc-4, doc-8, doc-11, doc-12, doc-15:** Die Tasks aus D9 ändern dort die Regeln, die sie betreffen.
- **doc-3 E11:** Ein getrennter Hörstand (D5.5 Punkt 3) wäre eine neue Entscheidung dort.
- **doc-14:** Das Sammelbuch kann die Wortfelder aus D7.5 nutzen.
