---
id: doc-4
title: Sprachgarten – Regeln für Übungsleiter und Wiederholung
type: specification
created_date: '2026-12-02T18:52:24Z'
tags:
  - konzept
  - lernlogik
---
# Sprachgarten – Regeln für Übungsleiter und Wiederholung

*Ergebnis von SG-11 · Grundlage: doc-1 (8.1), doc-2 (#4–#6), doc-3 (E10–E12) · Status: entschieden als Startstand (02.12.2026), wird nach den ersten Wochen Nutzung nachjustiert; ergänzt um die Grammatik-Einheiten aus doc-11 (SG-48, 18.12.2026) und um KI-Lückensätze aus doc-12 (SG-41, 21.12.2026), um Pausieren und Sperren (SG-75, 23.12.2026), um die Übernahme aus AnkiDroid (SG-81, 28.12.2026)*

<!-- INDEX:BEGIN -->
**Index** (Abschnitte mit Kurzinhalt; bei Widerspruch gilt der Abschnitt; geprüft von `tools/docs/check_index.py`)

- **R1** Ergebnis einer Antwort — fünf Ergebnisklassen: richtig, fast richtig, falsch, anderes passendes Wort, kenne ich schon
- **R2** Auf- und Abstieg auf der Übungsleiter — eine Stufe hoch oder runter; Endstufe 3 oder 4, Verben, eigene Wörter, Stufe 2 ohne Ton
  - **R2.1** Übernahme aus AnkiDroid (SG-81, doc-3 E21) — Stufe und FSRS-Stand aus Erkenn- und Abrufkarte, Status „im Training“, kein Protokoll
- **R3** Abbildung auf die FSRS-Bewertung — Good, Hard, Again, Easy je Ergebnis; Antwortzeit zählt nicht; Erstkontakt ohne Einführung
- **R4** „kenne ich schon“ — nur Stufe 1 beim ersten Kontakt: direkt Stufe 3 mit Easy
- **R5** Status — unbekannt, im Training, sitzt (Endstufe und Stabilität ≥ 21 Tage), ignoriert reserviert
  - **R5.1** Pausieren und Sperren (SG-75) — Markierung neben dem Status, nur im Vokabeltraining, Lernstand bleibt unverändert
- **R6** Bewertung getippter Antworten (Stufe 3 und 4) — Normalisierung, Prüfreihenfolge, Toleranz, Aufteilung Kern/Sprachmodul
  - **R6.1** Normalisierung (immer, gilt als „richtig“) — NFC, Leerzeichen, Groß/klein, Satzzeichen, Regeln des Sprachmoduls
  - **R6.2** Reihenfolge der Prüfung — akzeptiert, anderes passendes Wort, anderer Eintrag (falsch), Toleranz, sonst falsch
  - **R6.3** Toleranz: „fast richtig“ — Kategorien DIACRITIC, TYPO, ARTICLE_*, LEMMA_INSTEAD_OF_FORM, OTHER_FORM_OF_WORD
  - **R6.4** Aufteilung zwischen Kern und Sprachmodul — Kern vergleicht; Locale, Akzentfaltung, Artikel liefert `lang.api`
- **R7** Stufe 3: Abrufen — deutsche Bedeutung zeigen, Lemma tippen
  - **R7.1** Aufgabe — Hauptbedeutung mit Hinweis; Lemma und Alternativen sind richtig
  - **R7.2** Artikel bei Nomen — Artikel ist Pflicht, fehlt er oder ist falsch: fast richtig
  - **R7.3** Mehrere richtige Zielwörter (Synonyme) — Synonyme und passende Einträge zählen als „anderes passendes Wort“
- **R8** Stufe 4: Im Kontext (Lückensatz) — Lückensatz mit Übersetzung, getippt wird die Form im Satz
  - **R8.1** Aufgabe — Grundform als Hinweis, brauchbare und sichtbare Sätze, Vorlesen erst nach der Antwort
  - **R8.2** Eingabe und Bewertung — markierte und weitere Formen richtig; Lemma oder andere Form fast richtig
- **R9** Stufe 1 und 2: Antwortoptionen (Ablenker) — drei Ablenker: eindeutig falsch, gleiche Wortart, ähnlich aussehend, ähnlicher Rang
- **R10** Feste Wendungen — eigene Einträge auf derselben Leiter, Besonderheiten je Stufe
- **R11** Konfiguration — alle Schwellwerte mit Startwert in `core.learner`, `rulesVersion` 5
- **R12** Antwortprotokoll als Grundlage zum Nachjustieren — Felder je Antwort und typische Auswertungen
- **R13** Anforderungen an das Lexikon-Format (an SG-10.2) — neun Pflichten an Austauschformat und Aufbereitung
- **R14** Bewusst nicht im MVP, Muster für später — kein LLM als Prüfer zur Laufzeit, Einspruch und Gutschrift später
<!-- INDEX:END -->

Dieses Dokument legt fest, was nach einer einzelnen Antwort mit einem Lexikon-Eintrag passiert und wie die Übungen der Stufen 1–4 bewertet werden. Umgesetzt wird es in SG-23 (`core.learner`), die sprachspezifischen Teile in SG-19 (`lang.api`). Die Zusammenstellung ganzer Sitzungen (Zeitbudget, Mischung, Wiederholung innerhalb einer Sitzung, Dosierung) regelt SG-18 in doc-8 „Regeln für Sitzungsplanung und Dosierung“.

Alle Zahlen sind Startwerte. Sie stehen als benannte Konfiguration in R11 und lassen sich ohne Änderung der Logik anpassen.

**Grammatik-Einheiten:** Neben den Lexikon-Einträgen gibt es Grammatik-Einheiten als eigene Lerngegenstände mit eigener Leiter, eigenem FSRS-Stand und eigener Bewertung. Sie stehen in doc-11 (G8–G18). Dieses Dokument regelt weiter die Wortleiter; wo sich durch die Einheiten etwas ändert, verweist es auf doc-11. Grundsatz: Jede Antwort ändert genau einen Lernstand, den des geübten Gegenstands (doc-11 G14.1).

---

## R1 – Ergebnis einer Antwort

Jede Antwort wird automatisch (doc-3 E12) in genau eine Ergebnisklasse eingeordnet:

| Ergebnisklasse | Wann | Beispiel |
|---|---|---|
| **richtig** | Auswahl korrekt bzw. Eingabe stimmt nach Normalisierung (R6) überein | `la casa` |
| **fast richtig** | Eingabe weicht nur in tolerierten Punkten ab (R6.3) | `la cása`, `casa`, `el casa`; `trabjar` für *trabajar* |
| **falsch** | alles andere, auch keine Eingabe | `el perro` |
| **anderes passendes Wort** | Stufe 3: Eingabe ist ein anderer Eintrag mit passender Bedeutung (R7.3) | `el auto` statt `el coche` |
| **kenne ich schon** | Stufe 1, nur beim ersten Kontakt mit einem Eintrag (R4) | – |

Bei „fast richtig“ wird zusätzlich festgehalten, welche Abweichungen vorlagen (Kategorien in R6.3), damit sich die Toleranz später anhand des Antwortprotokolls nachjustieren lässt. Ab `rulesVersion` 3 können auch falsche Antworten eine Kategorie haben, z. B. die Verwechslung zweier Formen in einer Grammatik-Einheit (doc-11 G14).

Nach jeder Antwort zeigt die App das Ergebnis. Bei „fast richtig“, „falsch“ und „anderes passendes Wort“ zeigt sie die gesuchte Lösung (Darstellung in SG-26).

**Gegenüberstellung nach einer Verwechslung (SG-126, doc-17 D3):** Ist eine Antwort „falsch“ und gehört sie zu einem anderen Eintrag, nennt die Rückmeldung diesen Eintrag neben der Lösung:

- **Stufe 1 und 2:** die gewählte deutsche Bedeutung mit dem spanischen Wort, zu dem sie gehört, z. B. „Du hast „aber“ gewählt, das ist pero.“ und darunter „Lösung: el perro – der Hund“.
- **Stufe 3** (auch als Ersatz für Stufe 4): Ist die Eingabe Lemma oder Alternative eines anderen Eintrags (R6.2 Schritt 3), nennt sie dessen Hauptbedeutung, z. B. „pero heißt „aber““. Trifft die Eingabe mehrere Einträge, stehen alle da, häufigere zuerst.
- Beide Wörter lassen sich in der Rückmeldung einzeln anhören, nur auf Knopfdruck; mit „Ohne Ton“ spielt nichts automatisch (R2).

Die Gegenüberstellung erklärt nur. Ergebnis, Leiter (R2), FSRS-Bewertung (R3) und Antwortprotokoll (R12) bleiben unverändert. Der Lückensatz der Stufe 4 bekommt sie nicht.

## R2 – Auf- und Abstieg auf der Übungsleiter

| Ergebnis | Stufe |
|---|---|
| richtig | eine Stufe hoch, höchstens bis zur Endstufe |
| fast richtig | eine Stufe hoch, höchstens bis zur Endstufe |
| falsch | eine Stufe runter, mindestens Stufe 1 |
| anderes passendes Wort | unverändert |
| kenne ich schon | direkt auf Stufe 3 |

**Eigene spanische Wörter (SG-85, doc-3 E20):** Ab dem ersten Kontakt gelten dieselben Übungen, Bewertungen und FSRS-Regeln. Für Stufen 1 bis 3 genügen die Pflichtfelder. Ablenkantworten kommen aus dem aktiven Lexikon, gleichbedeutende Treffer sind ausgeschlossen. Fehlende Formen werden weder geraten noch als Alternativen gewertet. Eigene Formen dienen der Suche und begründen keine Grammatikfreigabe.

Für Stufe 4 zählen nur bestätigte Sätze mit Übersetzung, eindeutiger Zielmarkierung und gültigen Einheiten nach doc-7 F6 und R8.1. Die lokale Prüfung nach doc-12 I7 (SG-77) darf an der Zielstelle zusätzlich die bestätigte eigene Grundform zulassen. Alle übrigen Formen müssen im ausgelieferten Lexikon prüfbar sein. Unprüfbare Sätze bleiben aus den Übungen ausgeschlossen. Bis die Prüfung verfügbar ist, endet die Leiter bei Stufe 3. Nach Änderungen erneut prüfen und die Endstufe ohne Zurücksetzen des Lernstands neu bestimmen.

**Endstufe:** Ein Eintrag hat die Endstufe 4, wenn er mindestens einen brauchbaren Beispielsatz für den Lückensatz hat (R8.1). Sonst ist seine Endstufe 3. Das betrifft vor allem feste Wendungen, die selbst schon ein ganzer Satz sind (R10).

**Verben (ab `rulesVersion` 3, doc-11 G11.4):** Die Wortleiter eines Verbs endet bei Stufe 3. Endstufe 4 hat ein Verb nur, wenn es einen brauchbaren Satz hat, dessen markierte Form der Infinitiv ist. Den Lückensatz mit konjugierter Form übt die Grammatik-Einheit der Form. Ein Verb mit gespeicherter Stufe 4 rechnet mit der wirksamen Stufe 3 (doc-11 G16.3).

**Stufe 4 ohne sichtbaren Satz (ab `rulesVersion` 3):** Die App zeigt nur Sätze, deren Grammatik-Einheiten freigeschaltet sind (doc-11 G11.2). Ist keiner der brauchbaren Sätze eines Eintrags auf Stufe 4 sichtbar, zeigt sie die Übung aus Stufe 3 und bewertet sie wie Stufe 4, wie bei der Hörübung ohne Ton unten. Die Endstufe ändert sich dadurch nicht. Mit den KI-Lückensätzen nimmt die App vorher einen sichtbaren KI-Satz, falls einer da ist (doc-12 I2.3).

**Stufe 2 ohne Sprachausgabe:** In zwei Fällen wird statt der Hörübung die Übung aus Stufe 1 gezeigt. Bewertet wird sie wie Stufe 2, der Eintrag bleibt also nicht hängen.

1. Für die Sprache ist keine Stimme verfügbar.
2. Der Lernende hat „Ohne Ton“ eingeschaltet, weil er gerade nicht hören kann, z. B. unterwegs ohne Kopfhörer (SG-51). Der Schalter steht auf dem Startbildschirm und während der Sitzung oben im Training. Mit „Ohne Ton“ spielt die App nichts automatisch ab, auch nicht den Satz in Stufe 4 nach der Antwort (R8.1); „Vorlesen“ auf Knopfdruck bleibt möglich. Wird der Schalter während einer Hörübung eingeschaltet, erscheint das Wort sofort, und die Übung zählt als ohne Ton. Wird er wieder ausgeschaltet, bleibt eine schon gezeigte Übung, wie sie ist; die folgenden sind wieder Hörübungen.

Die Einstellung „Ohne Ton“ wird nicht gespeichert. Nicht hören zu können ist vorübergehend, deshalb gilt sie bis zum nächsten Start der App; danach ist der Ton wieder an. So kann niemand die Hörübungen dauerhaft vergessen. Im Antwortprotokoll zählt der Grund, aus dem die Übung zuerst gezeigt wurde (R12): Gelten beim Zeigen beide Fälle zugleich, ist das „Ohne Ton“. Wurde das Wort schon wegen fehlender Stimme gezeigt, bleibt es bei diesem Grund, auch wenn danach „Ohne Ton“ eingeschaltet wird.

**Begründung:** Ein Schritt pro Antwort ist einfach nachvollziehbar und hält jedes Wort in der Zone „fast schon gekonnt“. Ein Fehler wirft nur eine Stufe zurück, nicht an den Anfang, weil das Wort auf den unteren Stufen schon einmal gekonnt wurde. „Fast richtig“ zählt für die Leiter wie richtig: Das Wort selbst ist abgerufen, an der Schreibweise wird über den kürzeren FSRS-Abstand (R3) weitergeübt (Entscheidung des Entwicklers).

### R2.1 Übernahme aus AnkiDroid (SG-81, doc-3 E21)

Ein aus AnkiDroid übernommenes Wort bekommt seinen Lernstand ohne Antwort. Grundlage sind die beiden Karten einer Notiz vom Typ „Einfach (und umgekehrte Richtung)“:

- **Erkennkarte:** Spanisch auf der Vorderseite, entspricht den Stufen 1 und 2.
- **Abrufkarte:** Deutsch auf der Vorderseite, entspricht den Stufen 3 und 4.

Welche Karte welche ist, folgt aus der erkannten Seite (doc-3 E21): Steht Spanisch im ersten Feld, ist die erste Karte (`ord` 0) die Erkennkarte, sonst die Abrufkarte. Als **gelernt** gilt eine Karte im Zustand Wiederholung oder Wiederlernen (`type` 2 oder 3).

| Stand in Anki | Stufe | FSRS-Stand von |
|---|---|---|
| Abrufkarte gelernt, Intervall ≥ 21 Tage (`ankiRecallMinIntervalDays`) | 3 | Abrufkarte |
| Abrufkarte gelernt, Intervall kürzer | 2 | Abrufkarte |
| nur die Erkennkarte gelernt | 2 | Erkennkarte |
| keine Karte gelernt (neu oder in den Lernschritten) | kein Lernstand, das Wort wird vorgemerkt (doc-8 S4.5) | – |

- **FSRS-Stand:** Liefert Anki `fsrs_stability` und `fsrs_difficulty`, übernimmt die App beide. Sonst schätzt sie den Stand aus den SM-2-Werten: Die Stabilität ergibt sich aus dem Intervall, die Schwierigkeit aus dem Ease-Faktor (`sm2_factor`) und den Fehlern (`lapses`), nach der Umrechnung in der FSRS-Referenzimplementierung (fsrs-rs, `memory_state_from_sm2`, SG-81.2). Mit Ease `e = sm2_factor / 1000` (fehlt der Wert, 2,5), Intervall `I` in Tagen, angenommener Behaltensquote `r = 0,9` von SM-2 sowie `decay` und den Gewichten `w` aus `FsrsParameters`:
  - Stabilität `S = max(I, S_min) · factor / (r^(1/decay) − 1)` mit `factor = 0,9^(1/decay) − 1`; bei `r = 0,9` ist das genau das Intervall.
  - Schwierigkeit `D = 11 − (e − 1) / (exp(w8) · S^(−w9) · (exp((1 − r) · w10) − 1))`, begrenzt auf 1 bis 10.
  - Fehler (`lapses`) gehen nicht gesondert ein: Jeder Fehler hat in SM-2 den Ease-Faktor schon gesenkt, sie stehen nur in der Tabelle der Zuordnungen.
  - Festgelegt in `FsrsScheduler.memoryStateFromSm2`, geprüft in `FsrsSm2ConversionTest`.

  Letzte Wiederholung ist `last_review_time_secs`; daraus berechnet `core.srs` die Fälligkeit. Fehlt der Zeitpunkt, ist das Wort ab der Übernahme fällig.
- **Status:** immer „im Training“, auch wenn Stufe und Stabilität schon für „sitzt“ reichen würden. „Sitzt“ kann ein übernommenes Wort erst nach der ersten Antwort im Sprachgarten erreichen (R5). Die Selbsteinschätzung in Anki ersetzt keine getippte Antwort.
- **Kein Antwortprotokoll:** Die Übernahme ist keine Antwort. Sie steht nicht im Antwortprotokoll (R12) und zählt nicht für die Trefferquote (doc-8 S4.1). Die übernommenen Werte stehen für spätere Auswertungen in der Tabelle der Zuordnungen (doc-3 E21).
- **Vorhandener Lernstand gewinnt:** Hat das Wort im Sprachgarten schon einen Lernstand, bleiben Stufe, FSRS-Stand, Status sowie Pause und Sperre (R5.1) unverändert. Die App legt nur die Zuordnung an und setzt die Karten in Anki aus. Treffen zwei Notizen denselben Eintrag, gilt das ebenso für die später angelegte Notiz.
- Die Endstufe bestimmt sich wie bei jedem Eintrag. Weil sie mindestens 3 ist, passt jede Stufe aus der Tabelle.

**Begründung:** Die beiden Kartenrichtungen trennen Erkennen und Abrufen so, wie es die Leiter tut. Deshalb lässt sich die Stufe ablesen statt raten. Stufe 3 bekommt nur ein Wort, dessen Abrufkarte schon länger sitzt; die Schwelle hat denselben Wert wie die Stabilität für „sitzt“ (`masteredMinStabilityDays`), misst aber das Intervall in Anki und ist deshalb ein eigener Wert. Der FSRS-Stand kommt von der schwereren Richtung, damit die Fälligkeit nicht zu spät liegt. Wer sich in Anki überschätzt, fällt bei der ersten Tipp-Übung nach R2 um eine Stufe zurück, wie nach „kenne ich schon“ (R4) (Entscheidung des Entwicklers vom 28.12.2026).

## R3 – Abbildung auf die FSRS-Bewertung

| Ergebnis | FSRS-Bewertung |
|---|---|
| richtig | Good |
| fast richtig | Hard |
| falsch | Again |
| kenne ich schon | Easy |
| anderes passendes Wort | keine Bewertung, FSRS-Stand bleibt unverändert |

- Die Bewertung hängt nur vom Ergebnis ab, nicht von der Stufe. Es gibt einen FSRS-Stand pro Eintrag (doc-3 E11).
- Easy entsteht im MVP nur über „kenne ich schon“.
- **Antwortzeit fließt nicht ein.** Auf dem Handy wird man oft unterbrochen, die Zeit sagt dann wenig über das Wissen aus. Sie wird aber im Antwortprotokoll gespeichert (R12), damit nach der ersten Nutzungsphase geprüft werden kann, ob z. B. sehr schnelle richtige Antworten als Easy zählen sollten.
- Bei „anderes passendes Wort“ bleibt der Eintrag fällig. Er kommt in derselben Sitzung einmal noch einmal (doc-8 S5.3).
- Die Wiederholung falscher Einträge in derselben Sitzung regelt doc-8 S5; eigene FSRS-Lernschritte innerhalb eines Tages gibt es nicht zusätzlich (doc-8 S5.5). Jede Antwort, auch eine Wiederholung in derselben Sitzung, wird nach R2 und R3 verarbeitet.

**Hinweis zum ersten Kontakt:** Ein neuer Eintrag beginnt direkt mit der Übung aus Stufe 1, ohne vorherige Einführung. Wer die Bedeutung nicht kennt, rät; bei falscher Wahl zeigt die App die Lösung, und das ist die eigentliche Einführung. Ein zufällig richtig geratener Eintrag (Wahrscheinlichkeit 1:4) steigt auf Stufe 2. Das ist vertretbar, weil er dort und spätestens auf Stufe 3 erneut geprüft wird. Zeigt das Antwortprotokoll, dass das zu viele Fehlstarts erzeugt, wird eine Einführungskarte ergänzt.

## R4 – „kenne ich schon“

- Nur in Stufe 1 und nur beim **ersten Kontakt** mit einem Eintrag (Status „unbekannt“). Später, z. B. nach einem Abstieg auf Stufe 1, wird die Option nicht angeboten.
- Wirkung: Stufe 3, FSRS-Bewertung **Easy**, Status „im Training“.
- Keine Prüfung in derselben Sitzung. Der Eintrag kommt mit dem Abstand, den FSRS für Easy vorsieht, als Tipp-Übung wieder. War die Angabe falsch, fällt er dort nach R2 auf Stufe 2 zurück.

**Begründung:** Häufige Wörter wie *hola* oder *tack* kennen auch Anfänger. Sie sollen keine Zeit kosten. Ein Fehlklick korrigiert sich bei der nächsten Wiederholung von selbst (Entscheidung des Entwicklers).

## R5 – Status

| Status | Kriterium |
|---|---|
| **unbekannt** | Für den Eintrag gibt es noch keinen Lernstand (nie beantwortet). |
| **im Training** | Lernstand vorhanden, Kriterium für „sitzt“ nicht erfüllt. |
| **sitzt** | Stufe = Endstufe **und** FSRS-Stabilität ≥ 21 Tage (`masteredMinStabilityDays`). |
| **ignoriert** | Im MVP wird kein Eintrag automatisch ignoriert und es gibt keine Bedienung dafür. Der Status bleibt für später reserviert; ignorierte Einträge werden nie eingeplant. Pausieren und Sperren durch den Lernenden nutzen ihn nicht, sondern eine eigene Markierung (R5.1). |

- Der Status wird nach jeder Antwort neu berechnet und gespeichert (für die Fortschrittsanzeige, SG-27).
- „sitzt“ ist nicht endgültig: Nach einer falschen Antwort sinken Stufe und Stabilität, der Eintrag ist wieder „im Training“.
- Ein Eintrag, der „sitzt“, wird weiter nach FSRS wiederholt.

### R5.1 Pausieren und Sperren (SG-75)

Der Lernende kann ein Wort aus dem Vokabeltraining nehmen, wenn es ihm zu schwer ist oder nicht passt:

| Markierung | Wirkung | Ende |
|---|---|---|
| **pausiert** | Das Wort wird nicht eingeplant. | von selbst nach der gewählten Dauer: 1 Woche, 1 Monat oder 3 Monate (`pauseDurationsDays`, doc-8 S9); vorher durch Zurückholen |
| **gesperrt** | Das Wort wird nicht eingeplant. | nur durch Zurückholen |

- **Markierung, kein Status:** Pause und Sperre stehen neben dem Status aus R5. Status, Stufe und FSRS-Stand bleiben unverändert, auch der Status „ignoriert“ bleibt reserviert. So lässt sich auch ein Wort ohne Lernstand sperren, etwa beim ersten Kontakt. Gespeichert wird die Markierung nur in der Lerner-DB über die Eintrags-ID, mit Art, Beginn und bei einer Pause dem Ende (doc-3 E7).
- **Ende einer Pause:** Beginn des Lerntags (doc-8, Begriffe) so viele Tage nach dem aktuellen Lerntag, wie gewählt wurde. Ein Wort kommt so für einen ganzen Lerntag zurück und nicht mitten in einer Sitzung.
- **Bedienung:** Im Training öffnet ein Menü an der Übung die Wahl „1 Woche/1 Monat/3 Monate pausieren“ oder „Wort sperren“, vor und nach der Antwort. Eine schon gegebene Antwort bleibt gespeichert und zählt nach R2 und R3, eine noch offene Übung entfällt ohne Bewertung. Unter „Meine Wörter“ zeigen die Filter „Pausiert“ und „Gesperrt“ die markierten Wörter mit dem Tag der Rückkehr; „Zurückholen“ hebt die Markierung sofort auf. Ein Wort lässt sich jederzeit neu pausieren oder sperren; die neue Markierung ersetzt die alte.
- **Rückkehr:** Weder Pause noch Sperre noch Zurückholen ändern Stufe, FSRS-Stand oder Status. War das Wort in der Zwischenzeit fällig, ist es danach überfällig und kommt wegen seiner niedrigen Abrufwahrscheinlichkeit früh dran (doc-8 S2.1). Eine falsche Antwort senkt die Stufe wie sonst (R2). Ein Wort, das vor seinem ersten Kontakt gesperrt wurde, ist danach wieder ein unbekannter Eintrag.
- **Nur das Vokabeltraining:** Die Markierung wirkt auf Wiederholungen, Vorziehen, neue Wörter und Vormerkungen (doc-8 S2.3) und auf die KI-Lückensätze, die nur für das Training entstehen (doc-12 I4.2). Geschichten in „Lesen“, die Grammatik-Einheiten und ihre Sätze dürfen das Wort weiter enthalten; als bekanntes Wort zählt es dort wie bisher. Die Zähler auf dem Startbildschirm zählen es weiter nach seinem Status.

**Begründung:** Manche Wörter passen gerade nicht, etwa weil sie für den Stand zu schwer sind oder im Alltag nicht vorkommen. Sie sollen das Training nicht verstopfen, aber auch nicht verloren gehen. Weil Pause und Sperre den Lernstand nicht anfassen, lassen sie sich ohne Folgen zurücknehmen; FSRS behandelt die Rückkehr wie eine lange Pause des Lernenden (Entscheidung des Entwicklers).

## R6 – Bewertung getippter Antworten (Stufe 3 und 4)

### R6.1 Normalisierung (immer, gilt als „richtig“)

Erwartete und eingegebene Antwort werden vor dem Vergleich gleich behandelt:

1. Unicode-Normalform NFC, Leerzeichen am Rand entfernen, mehrere Leerzeichen zu einem zusammenfassen.
2. Groß- und Kleinschreibung ignorieren (Kleinschreibung nach Sprach-Locale).
3. Satzzeichen ignorieren: `. , ; : ! ? ¡ ¿ " '` sowie Gedankenstriche. Bindestriche innerhalb eines Worts bleiben.
4. Sprachspezifische Regeln aus dem Sprachmodul (R6.4), z. B. optionales *att* vor schwedischen Verben.

Abweichungen, die nach der Normalisierung verschwinden, sind keine Fehler: Für *¿qué tal?* ist `Qué tal` richtig, `que tal` dagegen wegen des fehlenden Akzents fast richtig.

### R6.2 Reihenfolge der Prüfung

1. Stimmt die Eingabe mit einer **akzeptierten Antwort** des Eintrags überein (Lemma bzw. Lückenform, erlaubte Alternativen, R7/R8), ist sie **richtig**.
2. Stufe 3: Stimmt sie mit Lemma oder Alternative eines **Synonym-Eintrags** oder eines anderen **passenden Eintrags** überein (R7.3), ist sie **anderes passendes Wort**.
3. Stimmt sie mit dem Lemma oder einer Alternative eines **anderen Eintrags** derselben Sprache überein, ist sie **falsch**, auch wenn sie nur einen Buchstaben abweicht (z. B. *pero* statt *perro*). So wird ein echtes anderes Wort nie als Tippfehler durchgewunken.
4. Liegt sie innerhalb der **Toleranz** (R6.3), ist sie **fast richtig**.
5. Sonst ist sie **falsch**.

### R6.3 Toleranz: „fast richtig“

Die Eingabe ist fast richtig, wenn sie sich von einer akzeptierten Antwort nur durch eine oder mehrere der folgenden Abweichungen unterscheidet. Alle Kategorien werden protokolliert.

| Kategorie | Regel | Beispiel |
|---|---|---|
| `DIACRITIC` | Unterschied verschwindet nach der Akzentfaltung des Sprachmoduls (R6.4) | `cafe` für *café*, `ano` für *año*, `far` für *får* |
| `TYPO` | Damerau-Levenshtein-Abstand nach Akzentfaltung höchstens: 0 bei bis zu 4 Zeichen, 1 bei 5–8 Zeichen, 2 ab 9 Zeichen (Länge der erwarteten Antwort ohne Artikel) | `trabjar` für *trabajar* |
| `ARTICLE_MISSING` | Nomen ohne Artikel eingegeben (Stufe 3, R7.2) | `casa` für *la casa* |
| `ARTICLE_WRONG` | Nomen mit falschem Artikel (Stufe 3, R7.2) | `el casa`, `en hus` |
| `LEMMA_INSTEAD_OF_FORM` | Stufe 4: Grundform statt der gebeugten Form im Satz (R8.2) | `hablar` für *hablé* |
| `OTHER_FORM_OF_WORD` | Stufe 4, ab `rulesVersion` 3: eine andere Form desselben Worts aus seiner Formtabelle (doc-11 G14.4) | `casa` für *casas* |

Kategorien dürfen zusammentreffen (z. B. `casa` ohne Akzent und ohne Artikel); das Ergebnis bleibt „fast richtig“. Der Tippfehler-Abstand wird erst nach der Akzentfaltung gemessen, ein fehlender Akzent zählt also nicht zusätzlich als Tippfehler.

### R6.4 Aufteilung zwischen Kern und Sprachmodul

Der Kern (`core.learner`) kennt keine Sprache. Er führt den Ablauf aus R6.2 und R6.3 aus, berechnet den Abstand und vergleicht. Folgendes liefert das Sprachmodul über `lang.api` (Umsetzung in SG-19):

| Aufgabe | Spanisch | Schwedisch |
|---|---|---|
| Locale für Kleinschreibung | `es-ES` | `sv-SE` |
| Akzentfaltung (fast richtig, nicht richtig) | á é í ó ú ü → a e i o u u, ñ → n | å ä → a, ö → o, é → e |
| Artikel zu Genus, für Anzeige und Prüfung | m: *el*, *un*; f: *la*, *una* (Ausnahmen wie *el agua* aus dem Lexikon) | utrum: *en*; neutrum: *ett* |
| Artikel am Anfang der Eingabe erkennen und abtrennen | *el, la, los, las, un, una, unos, unas* | *en, ett* |
| sprachspezifische Normalisierung | – | optionales *att* vor Verben wird entfernt |
| Anzeigeform und Text für die Sprachausgabe | Nomen mit bestimmtem Artikel: *la casa* | Nomen mit unbestimmtem Artikel: *ett hus* |

Akzente gelten bewusst nicht als „richtig“: Im Spanischen unterscheiden sie Wörter (*sí/si*, *tú/tu*), im Schwedischen sind å, ä, ö eigene Buchstaben. Sie sollen aber auch nicht das ganze Wort als falsch werten.

## R7 – Stufe 3: Abrufen

### R7.1 Aufgabe

Die App zeigt die deutsche Hauptbedeutung (bei Nomen mit deutschem Artikel) und, falls vorhanden, den Hinweis zur Abgrenzung aus dem Lexikon oder vom eigenen Wort (z. B. „schnell (Adverb)“). Gesucht ist das Lemma in der Zielsprache. Akzeptierte Antworten sind das Lemma und die im Lexikon erlaubten Alternativen (andere Schreibweisen, z. B. *vídeo/video*); beide gelten als richtig.

### R7.2 Artikel bei Nomen

- Bei Nomen ist der **Artikel Pflicht**. Die Aufgabe weist darauf hin („mit Artikel“).
- Richtig ist jeder vom Sprachmodul für das Genus akzeptierte Artikel (spanisch bestimmt oder unbestimmt, schwedisch *en/ett*). Ausnahmen und Nomen mit zwei Genera nennt das Lexikon ausdrücklich.
- Fehlender oder falscher Artikel → fast richtig (`ARTICLE_MISSING`, `ARTICLE_WRONG`).

**Begründung:** Das Genus soll nebenbei mitgelernt werden (doc-1 8.6, doc-2 #2) und ist ohne Pflicht schnell vergessen (Entscheidung des Entwicklers).

### R7.3 Mehrere richtige Zielwörter (Synonyme)

Zu einer deutschen Bedeutung kann es mehrere passende Wörter geben (*das Auto*: *el coche*, *el auto*). Regeln:

1. **Vermeiden:** Die Hauptbedeutung plus Hinweis soll innerhalb einer Sprache eindeutig sein. Haben zwei Einträge dieselbe deutsche Hauptbedeutung, braucht mindestens einer einen Hinweis. Das prüft die Lexikon-Aufbereitung automatisch (SG-10.4).
2. **Erkennen:** Das Lexikon führt zu jedem Eintrag die IDs seiner Synonym-Einträge (Einträge mit überschneidender Bedeutung).
3. **Passend ohne Synonym-Verweis** (ab `rulesVersion` 5, SG-23.1): Eigene Wörter haben keine Synonym-Einträge, und das Lexikon führt Überschneidungen in Nebenbedeutungen nicht als Synonyme (*tener* und *haber* bei „haben“). Ein anderer Eintrag, aus dem Lexikon oder eigen, passt deshalb auch, wenn er die gefragte deutsche Hauptbedeutung unter seinen Bedeutungen führt und die Hinweise die beiden nicht unterscheiden. Unterscheidend sind sie nur, wenn beide Einträge einen Hinweis haben und die Hinweise verschieden sind (Vergleich ohne Groß- und Kleinschreibung): Bei „haben (Besitz)“ für *tener* bleibt *haber* („Hilfsverb“) falsch. Fehlt einer der Hinweise oder sind sie gleich, bleibt die Aufgabe mehrdeutig. Einträge ohne die gefragte Bedeutung bleiben falsch (R6.2 Schritt 3), Lückensätze legen das Wort weiter fest (R8.2).
4. **Bewerten:** Tippt der Lernende Lemma oder Alternative eines Synonym-Eintrags oder eines passenden Eintrags nach Punkt 3, ist das **anderes passendes Wort**: keine Änderung an Stufe und FSRS-Stand, Anzeige „Auch richtig, gesucht war: *el coche*“. Darunter erklärt die App das gesuchte Wort mit allen Bedeutungen und dem Hinweis, z. B. „tener – haben, besitzen (Besitz)“. Der getippte Eintrag wird im MVP nicht gutgeschrieben.

**Begründung:** Ein richtiges Wort als falsch zu werten, wäre entmutigend und würde die Wiederholungsplanung verfälschen. Es als richtig für den gesuchten Eintrag zu werten, wäre aber auch falsch, weil das gesuchte Wort nicht abgerufen wurde.

## R8 – Stufe 4: Im Kontext (Lückensatz)

### R8.1 Aufgabe

- Die App zeigt einen Beispielsatz in der Zielsprache, in dem die markierte Stelle des Zielworts durch eine Lücke ersetzt ist, darunter die deutsche Übersetzung des ganzen Satzes. Die Übersetzung ist der Hinweis auf das Wort.
- **Grundform als Hinweis** (ab `rulesVersion` 2): Hinter der Lücke steht die Grundform des Eintrags in Klammern, z. B. *Ayer ___ (hablar) con mi madre.* Das gilt immer, wenn die markierte Form von der Grundform abweicht, also auch bei Nomen im Plural, Adjektivendungen und Wendungen (*tengo ganas de* zu *tener ganas de*). Gleicht eine akzeptierte Antwort der Lücke (markierte Form oder weitere passende Form, R8.2) nach der Normalisierung (R6.1) dem Lemma oder einer Alternative, entfällt der Hinweis, weil er sonst die Lösung verrät. Der Hinweis wird nicht vorgelesen; nach der Antwort zeigt die App den Satz wie bisher mit der eingesetzten Form.
- Die Lücke umfasst genau die im Lexikon markierte Stelle. Bei Nomen ist das nur das Nomen; ein Artikel im Satz bleibt sichtbar.
- Der Satz wird erst **nach** der Antwort vorgelesen, weil das Audio sonst die Lösung verrät.
- Hat ein Eintrag mehrere Sätze, wird zufällig gewählt, aber nicht derselbe Satz wie beim letzten Mal in dieser Sitzung.
- **Brauchbar** ist ein Satz, wenn er eine deutsche Übersetzung hat und die markierte Stelle kürzer als der ganze Satz ist.
- **Sichtbar** (ab `rulesVersion` 3) muss er außerdem sein: Alle Grammatik-Einheiten, die er voraussetzt, sind freigeschaltet (doc-11 G11.2). Gewählt wird nur unter sichtbaren Sätzen; gibt es keinen, gilt die Ersatzübung aus R2. KI-Lückensätze aus dem Satzvorrat sind weitere Sätze des Eintrags und folgen denselben Regeln (doc-12 I2).

**Begründung zur Grundform als Hinweis:** Verben werden auf den Stufen 1–3 nur in der Grundform gelernt. Ohne Hinweis musste der Lernende in Stufe 4 das Wort abrufen und zugleich eine Konjugation bilden, die die App nie eingeführt hat; das wirkte in der ersten Nutzung (SG-28) wie Raten. Mit dem Hinweis wird aus „abrufen und raten“ „Form im Kontext bilden“ (doc-1 8.6). Das Abrufen des Worts prüft weiterhin Stufe 3. Die Bewertung bleibt unverändert (R8.2): Eine andere falsche Form desselben Verbs zählt als falsch. Das war eine Übergangslösung (SG-46). SG-48 hat entschieden (doc-11): Der Lückensatz mit konjugierter Form gehört zur Grammatik-Einheit, die Wortleiter der Verben endet bei Stufe 3 (R2), und der Hinweis mit der Grundform gilt auch im Lückensatz der Einheiten (doc-11 G9.1).

### R8.2 Eingabe und Bewertung

- Getippt wird die **Form, die im Satz steht** (z. B. *hablé* in „Ayer ___ con mi madre.“), nicht das Lemma und keine Auswahl (Entscheidung des Entwicklers).
- Akzeptierte Antworten sind die markierte Form und die im Lexikon zur Lücke angegebenen weiteren passenden Formen (z. B. wenn mehrere Zeitformen grammatisch und inhaltlich passen). Bei KI-Lückensätzen sind es die vom LLM gelieferten weiteren Formen, die die Prüfung zugelassen hat (doc-12 I7.4).
- Toleranz wie R6. Tippt der Lernende das Lemma und unterscheidet es sich von der Form, ist die Antwort fast richtig (`LEMMA_INSTEAD_OF_FORM`).
- Ab `rulesVersion` 3: Tippt er eine andere Form desselben Worts aus dessen Formtabelle, ist die Antwort ebenfalls fast richtig (`OTHER_FORM_OF_WORD`, doc-11 G14.4). Das Wort ist abgerufen, die Form prüft die Grammatik-Einheit.
- Synonym-Prüfung (R6.2 Schritt 2) entfällt; der Satz legt das Wort fest.

**Begründung:** Die Form im Satz zu tippen übt Konjugation und Beugung im Kontext (doc-1 8.6, zentral fürs Spanische). Das Lexikon muss dafür nur die Form an der markierten Stelle kennen, die nach SG-10.2 AC #4 ohnehin markiert wird, keine vollständigen Konjugationstabellen.

## R9 – Stufe 1 und 2: Antwortoptionen (Ablenker)

Angezeigt werden vier deutsche Bedeutungen: die Hauptbedeutung des Eintrags und drei Ablenker in zufälliger Reihenfolge. Die Ablenker sollen ähnlich, aber eindeutig falsch sein (doc-1 8.1).

**Ausschlussregeln (eindeutig falsch):** Ein Kandidat kommt nur infrage, wenn er

- ein anderer, nicht veralteter Eintrag derselben Sprache ist,
- nicht als Synonym des Eintrags geführt wird,
- keine seiner deutschen Bedeutungen mit einer Bedeutung des Eintrags übereinstimmt,
- eine Hauptbedeutung hat, die sich von allen anderen angezeigten Optionen unterscheidet.

**Ähnlichkeit:** Unter den übrigen Kandidaten

1. bevorzugt die App Einträge **derselben Art und Wortart** (Nomen zu Nomen, Verb zu Verb, Wendung zu Wendung),
2. nimmt bis zu einen **ähnlich aussehenden** Eintrag: Lemma nach Akzentfaltung mit Damerau-Levenshtein-Abstand ≤ 2 (z. B. *pero/perro*, *tak/tack*). Er übt gerade die Verwechslungen, die beim Lesen und Hören passieren.
3. füllt den Rest zufällig aus Einträgen mit ähnlichem **Häufigkeitsrang** auf (± 200 Ränge um den Eintrag).

**Rückfall bei zu wenig Kandidaten:** Das Rangfenster wird schrittweise verdoppelt. Reicht das nicht, entfällt zuerst die Bedingung „gleiche Wortart“, dann „gleiche Art“ (Wort/Wendung). Die Ausschlussregeln gelten immer.

Stufe 2 nutzt dieselben Regeln; dort ist der ähnlich aussehende Ablenker meist auch ähnlich klingend.

Die Ablenker werden bei jeder Übung neu gewählt, damit man sich nicht die Position oder die Kombination merkt.

## R10 – Feste Wendungen

Feste Wendungen (*¿qué tal?*, *tener ganas de*, *hur mår du?*, *det gör inget*) sind eigene Einträge (doc-1 6) und durchlaufen dieselbe Leiter mit denselben Regeln für Leiter, FSRS und Status:

| Stufe | Besonderheit |
|---|---|
| 1, 2 | Wendung sehen und hören bzw. nur hören, deutsche Bedeutung wählen. Ablenker bevorzugt aus anderen Wendungen (R9). |
| 3 | Deutsche Bedeutung sehen, ganze Wendung in der Grundform tippen (*tener ganas de*). Satzzeichen werden ignoriert (R6.1), die Tippfehler-Toleranz bezieht sich auf die ganze Wendung. Kein Artikel-Check. |
| 4 | Nur wenn ein brauchbarer Satz existiert (R8.1). Die Lücke umfasst die ganze markierte Wendung in ihrer Form im Satz (*tengo ganas de*). Grundform statt Form im Satz ist `LEMMA_INSTEAD_OF_FORM`. |

Wendungen, die selbst ein ganzer Satz sind (*¿qué tal?*, *det gör inget*), haben keinen brauchbaren Lückensatz. Ihre Endstufe ist 3 (R2), „sitzt“ gilt also ab Stufe 3 mit ausreichender Stabilität.

Wörter, die in einer Wendung vorkommen, sind unabhängige Einträge. Eine Antwort zur Wendung ändert ihren Lernstand nicht.

## R11 – Konfiguration

Alle Schwellwerte liegen an **einer** Stelle als benannte Konfiguration in `core.learner` (z. B. eine Kotlin-`data class` mit diesen Startwerten). Die Logik liest nur diese Namen, sodass ein Nachjustieren keine Änderung der Logik erfordert. Ein Wert `rulesVersion` wird bei jeder Änderung erhöht und im Antwortprotokoll mitgeschrieben.

| Name | Startwert | Regel |
|---|---|---|
| `rulesVersion` | 5 | R11, R12 (2: Grundform als Hinweis im Lückensatz, R8.1; 3: Grammatik-Einheiten, Endstufe der Verben und Kategorien bei „falsch“, doc-11, SG-61, 4 für KI-Sätze und Rücknahmen, SG-79; 5: passende Einträge ohne Synonym-Verweis im Abruf, R7.3, SG-23.1) |
| `minStage` | 1 | R2 |
| `maxStage` | 4 | R2 |
| `stepsUpOnCorrect` | 1 | R2 |
| `stepsUpOnNearMiss` | 1 | R2 |
| `stepsDownOnWrong` | 1 | R2 |
| `knownAlreadyStage` | 3 | R4 |
| `ratingCorrect` | Good | R3 |
| `ratingNearMiss` | Hard | R3 |
| `ratingWrong` | Again | R3 |
| `ratingKnownAlready` | Easy | R3, R4 |
| `masteredMinStabilityDays` | 21 | R5 |
| `typoShortMaxLength` | 4 | R6.3 (bis dahin kein Tippfehler erlaubt) |
| `typoMediumMaxLength` | 8 | R6.3 |
| `typoMaxDistanceMedium` | 1 | R6.3 |
| `typoMaxDistanceLong` | 2 | R6.3 |
| `diacriticIsNearMiss` | true | R6.3 (false = Akzentfehler zählen als falsch) |
| `articleRequired` | true | R7.2 |
| `lemmaInsteadOfFormIsNearMiss` | true | R8.2 |
| `distractorCount` | 3 | R9 |
| `distractorRankWindow` | 200 | R9 |
| `distractorLookalikeMax` | 1 | R9 |
| `distractorLookalikeMaxDistance` | 2 | R9 |
| `ankiRecallMinIntervalDays` | 21 | R2.1 (Intervall der Abrufkarte für Stufe 3) |
| `ankiImportRulesVersion` | 1 | R2.1, doc-3 E21 (wird mit jeder Zuordnung gespeichert) |

Sprachspezifische Tabellen (Akzentfaltung, Artikel) sind keine Schwellwerte, sondern Teil der Sprachmodule (R6.4).

Die Werte für Leiter und Bewertung der Grammatik-Einheiten stehen in doc-11 G17 und liegen seit SG-61 in derselben Konfiguration (`LadderRules`): `unitFinalStage` 3 und `unitFinalStageContrast` 2, `unitRatingKnownAlready`, `unitRatingCheckFailed`, `lemmaInsteadOfFormInUnitIsNearMiss`, `otherFormOfWordIsNearMiss`, `verbFinalStageWithoutInfinitiveSentence`.

## R12 – Antwortprotokoll als Grundlage zum Nachjustieren

Damit die Regeln nach den ersten Wochen anhand echter Daten angepasst werden können, schreibt jede Antwort einen Eintrag ins Antwortprotokoll der Lerner-DB (Umsetzung SG-21). Benötigt werden:

- Zeitpunkt, Eintrags-ID, Stufe der Übung (bei Stufe 4 auch welcher Satz)
- rohe Eingabe bzw. gewählte Option
- Ergebnisklasse und bei „fast richtig“ die Kategorien (R6.3)
- Antwortzeit in Millisekunden
- FSRS-Bewertung, Stufe vorher und nachher, Stabilität nachher
- `rulesVersion`
- bei Stufe 2, wie die Übung gezeigt wurde: gehört, ohne Stimme oder mit „Ohne Ton“ (R2, ab SG-51; bei älteren Antworten leer)
- ab `rulesVersion` 3: Lerngegenstand (Eintrag oder Grammatik-Einheit), Übungsart, Herkunft des Satzes, erwartete und gewählte Zelle bei Formfehlern (doc-11 G14.5)
- ab `rulesVersion` 4 (SG-79): KI-Lückensatz als Herkunft des Satzes mit ID von Inhalt und Anfrage; eine zurückgenommene Bewertung steht als Meldung mit Verweis auf die Antwort daneben, das Protokoll bleibt nur angehängt (doc-12 I8.1, I11.1)

Typische Auswertungen: Anteil „fast richtig“ je Kategorie, Fehlerquote je Stufe, Fehlerquote in Stufe 2 mit und ohne Ton, Fehlstarts nach „kenne ich schon“ (R4), Zusammenhang zwischen Antwortzeit und späterem Behalten (R3).

## R13 – Anforderungen an das Lexikon-Format (an SG-10.2)

Aus diesen Regeln folgen für das Austauschformat (SG-10.2) und die Aufbereitung (SG-10.4):

1. **Art des Eintrags:** Wort oder feste Wendung; bei Wörtern die Wortart (R9, R10).
2. **Deutsche Bedeutungen als Liste:** die erste ist die Hauptbedeutung (Optionstext in Stufe 1/2, Aufgabe in Stufe 3), alle zusammen dienen der Überschneidungsprüfung für Ablenker (R7.1, R9). Bei Nomen mit deutschem Artikel.
3. **Hinweis zur Abgrenzung** (optional), Pflicht, wenn die Hauptbedeutung innerhalb der Sprache nicht eindeutig ist; automatisch geprüft in SG-10.4 (R7.3).
4. **Erlaubte Alternativen** zum Lemma: weitere Schreibweisen, die als richtig gelten (R7.1).
5. **Synonym-Einträge:** Liste von Eintrags-IDs mit überschneidender Bedeutung; kann die Aufbereitung aus den Bedeutungen ableiten (R7.3).
6. **Genus und Artikel bei Nomen:** Genus als Feld; der Artikel ist ausdrücklich angebbar für Ausnahmen (*el agua*) und Nomen mit mehreren möglichen Artikeln (*el/la estudiante*) (R7.2).
7. **Beispielsätze:** deutsche Übersetzung je Satz, markierte Stelle des Zielworts bzw. der ganzen Wendung samt Form (bereits SG-10.2 AC #4) und optional **weitere passende Formen** je Lücke (R8.2).
8. **Häufigkeitsrang** auch für Wendungen, weil er die Ablenker-Auswahl steuert (R9).
9. **Hinweise für die Aufbereitung (SG-10.4):** Beispielsätze möglichst einfach und so, dass die Lücke aus der deutschen Übersetzung eindeutig folgt; weitere passende Formen dort angeben, wo mehrere Formen passen. Die Prüfregeln für 3. und 5. gehören zu den automatischen Plausibilitätsprüfungen.

## R14 – Bewusst nicht im MVP, Muster für später

- **LLM als Prüfer zur Laufzeit:** Im MVP nicht, weil Training immer offline funktionieren muss (doc-3 E18), die App keinen Key hat (E15), jede Antwort Wartezeit bekäme und eine schwankende Bewertung die FSRS-Planung verfälscht. Stattdessen liefert das LLM bei der Aufbereitung einmalig erlaubte Alternativen, Synonyme und weitere passende Formen, gegen die offline geprüft wird.
- **Muster nach dem MVP, sobald Übungen zur Laufzeit erzeugt werden** (z. B. neue Lückensätze aus dem eigenen Wortschatz, Mini-Geschichten): Bei der Vorbereitung erzeugt das LLM über `core.ai` (E16) die Übung zusammen mit den akzeptierten Antworten. Die App speichert beides lokal und bewertet offline nach denselben Regeln (R6). Ohne Netz greift sie auf die Übungen aus dem Lexikon zurück. Ausgearbeitet in doc-12 (SG-41): KI-Lückensätze als weitere Sätze auf Stufe 4 und den Lückenstufen der Einheiten, Prüfung in der App, Melden mit Zurücknahme der Bewertung.
- **Einspruch bei Grenzfällen:** Ein „Doch richtig“-Knopf oder eine nachträgliche Prüfung durch das LLM, wenn eine Antwort als falsch gewertet wurde. Erst sinnvoll mit `core.ai`.
- **Antwortzeit** als Easy-Signal (R3), **Einführungskarte** für neue Einträge (R3), **Gutschrift** für getippte Synonyme (R7.3): Entscheidung nach Auswertung des Antwortprotokolls. Grammatik-Einheiten haben eine Einführungskarte (doc-11 G10); für Wörter bleibt es beim Erstkontakt ohne Karte.
