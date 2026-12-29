---
id: doc-8
title: Sprachgarten – Regeln für Sitzungsplanung und Dosierung
type: specification
created_date: '2026-12-03T16:00:00Z'
tags:
  - konzept
  - lernlogik
---
# Sprachgarten – Regeln für Sitzungsplanung und Dosierung

*Ergebnis von SG-18 · Grundlage: doc-1 (9), doc-2 (#8–#10), doc-3 (E10–E12), doc-4 · Status: entschieden als Startstand (03.12.2026), wird nach den ersten Wochen Nutzung nachjustiert; ergänzt um die Grammatik-Einheiten aus doc-11 (SG-48, 18.12.2026); KI-Inhalte aus doc-12 ändern die Regeln nicht (SG-41, 21.12.2026); ergänzt um pausierte und gesperrte Wörter (SG-75, 23.12.2026) und um die Übernahme aus AnkiDroid (SG-81, 28.12.2026)*

<!-- INDEX:BEGIN -->
**Index** (Abschnitte mit Kurzinhalt; bei Widerspruch gilt der Abschnitt; geprüft von `tools/docs/check_index.py`; Begriffe wie „Lerntag“ stehen vor S1)

- **S1** Zeitbudget und Länge der Sitzung — 5 bis 30 Minuten, Plan mit Schätzdauern und 15 % Reserve, Ende nach echter aktiver Zeit
- **S2** Zusammensetzung und Reihenfolge — was eingeplant wird und wie es gemischt wird
  - **S2.1** Was eingeplant wird — fällige Wiederholungen nach Abrufwahrscheinlichkeit, neue Einheit, neue Wörter
  - **S2.2** Mischung — neue Wörter in die ersten zwei Drittel, mindestens 3 Übungen Abstand je Eintrag
  - **S2.3** Pausierte und gesperrte Wörter (SG-75) — gelten beim Planen als nicht vorhanden, wirken sofort, Lücken rücken nach
- **S3** Mehr fällige Wiederholungen als Budget (Überlast) — Rest bleibt fällig; ab 80 % Wiederholungen keine neuen Wörter
- **S4** Dosierung neuer Wörter — Trefferquote steuert einen Regler, daraus die Zahl neuer Wörter
  - **S4.1** Eingangsgröße: Trefferquote — letzte 100 auswertbare Antworten, Ausnahmen, fast richtig zählt als Treffer
  - **S4.2** Regler — neue Wörter pro 10 Minuten, Start 5, ±1 nach Quote, Grenzen 0 bis 10
  - **S4.3** Zahl neuer Wörter in einer Sitzung — Minimum aus Regler, Tageslimit 20, Platz und Vorrat; Vormerkungen zuerst
  - **S4.4** „kenne ich schon“ — zählt nicht als neues Wort, Platz wird nachgefüllt, höchstens 15-mal je Sitzung
  - **S4.5** Übernahme aus AnkiDroid (SG-81, doc-3 E21) — übernommene Wörter sind keine neuen, Fälligkeit auf 20 je Lerntag verteilt
- **S5** Ein Eintrag kommt in derselben Sitzung noch einmal — Wiederholung nach 3 bis 5 anderen Übungen eingefügt
  - **S5.1** Nach „falsch“ — höchstens 2 Wiederholungen je Eintrag und Sitzung
  - **S5.2** Neue Wörter — bis zu 3 Kontakte in der ersten Sitzung
  - **S5.3** Nach „anderes passendes Wort“ — einmal auf derselben Stufe
  - **S5.4** Nach „richtig“ und „fast richtig“ — keine weitere Wiederholung außer bei neuen Wörtern
  - **S5.5** Zusammenspiel mit FSRS (an SG-22) — jede Antwort geht an FSRS, keine eigenen Lernschritte
- **S6** Ende und Abbruch einer Sitzung — sofort speichern, Ende nach Zeit, Nutzer oder 10 Minuten Hintergrund; Zusammenfassung
- **S7** Budget übrig, aber nichts mehr geplant — liegengebliebene fällige, dann vorziehen, dann „Fertig für heute“
- **S8** Sitzungsdaten zum Nachjustieren (an SG-21) — Daten je Sitzung und je Antwort samt Anlass
- **S9** Konfiguration — alle Schwellwerte in `core.session`, `sessionRulesVersion` 5
- **S10** Bewusst nicht im MVP — Lastvorschau, Fortsetzen, weitere Bausteine, Tagesform
<!-- INDEX:END -->

Dieses Dokument legt fest, wie aus einem Zeitbudget eine Sitzung wird: welche Einträge in welcher Reihenfolge drankommen, wie viele neue Wörter dazukommen und was bei Fehlern, Überlast und Abbruch passiert. Umgesetzt wird es in SG-25 (`core.session`). Was nach einer einzelnen Antwort mit einem Eintrag passiert (Leiterstufe, FSRS-Bewertung, Status), regelt doc-4. Jede Antwort in einer Sitzung, auch eine Wiederholung in derselben Sitzung, wird nach doc-4 R2 und R3 verarbeitet.

Grundprinzip aus doc-1: Der Lernende wählt nur die Dauer, die App entscheidet, was dran ist. Alle Zahlen sind Startwerte. Sie stehen als benannte Konfiguration in S9 und lassen sich ohne Änderung der Logik anpassen.

**Grammatik-Einheiten:** Neben Einträgen plant die Sitzung Grammatik-Einheiten ein (doc-11). Fällige Einheiten zählen als fällige Wiederholungen und folgen den Regeln dieses Dokuments; wann eine neue Einheit dazukommt und wie sie eingebaut wird, regelt doc-11 G13. Wo dieses Dokument von Einträgen spricht, gilt es für Einheiten entsprechend, außer es ist ausdrücklich anders gesagt.

**KI-Inhalte:** KI-Lückensätze sind nur eine weitere Quelle für Sätze einer Übung und ändern Auswahl, Reihenfolge, Dosierung und Zeitschätzung nicht. Mini-Geschichten liegen im Bereich „Lesen“ außerhalb der Sitzung und brauchen kein Budget. Eine zurückgenommene Bewertung (doc-12 I8.1) zählt nicht für Trefferquote (S4.1) und Zusammenfassung (S6). Einzelheiten in doc-12 I10.

**Foto-Lektionen:** Sie liegen wie „Lesen“ außerhalb der Sitzung, brauchen kein Budget und ändern keinen Lernstand. Neue Wörter aus einem Foto kommen nur über die Vormerkungen (S4.3) in die Sitzung und folgen damit der Dosierung. Einzelheiten in doc-13 P10. Für Lesetexte aus Fotos, Screenshots und geteiltem Text gilt dasselbe; dort merkt Person A Wörter einzeln vor (doc-15 T5, T9.4).

**Begriffe:**

- **Übung:** eine Aufgabe zu einem Eintrag auf seiner aktuellen Leiterstufe (doc-4).
- **Fällig:** FSRS-Fälligkeitszeitpunkt ist erreicht (Zeitpunkt ≤ jetzt).
- **Neues Wort:** Eintrag mit Status „unbekannt“ (doc-4 R5). Gemeint sind Wörter und feste Wendungen.
- **Abrufwahrscheinlichkeit:** die von FSRS für den aktuellen Zeitpunkt berechnete Wahrscheinlichkeit, den Eintrag noch zu können (retrievability).
- **Lerntag:** Kalendertag in Ortszeit, der um 04:00 Uhr beginnt (`dayStartHour`). Eine Sitzung kurz nach Mitternacht zählt so noch zum Vortag.

---

## S1 – Zeitbudget und Länge der Sitzung

- Beim Start wählt der Lernende eine Dauer: **5, 10, 20 oder 30 Minuten** (`sessionBudgetsMinutes`).
- Die App **plant** die Sitzung vorab mit geschätzten Dauern je Übung, Feedback eingeschlossen:
  - Stufe 1 und 2: 8 Sekunden (`estimatedSecondsChoice`)
  - Stufe 3 und 4: 15 Sekunden (`estimatedSecondsTyping`)
- Ein Anteil von 15 % des Budgets bleibt in der Planung frei für Wiederholungen in derselben Sitzung (S5) (`plannedReserveShare`).
- **Beendet** wird die Sitzung nach der echten Uhr: Ist die aktive Zeit abgelaufen, beginnt keine neue Übung mehr. Die laufende Übung wird noch beantwortet, ihr Ergebnis gezeigt.
- **Aktive Zeit** zählt nur, solange die App im Vordergrund ist. Zeit im Hintergrund zählt nicht (Abbruch nach langer Pause: S6).
- Ist die geplante Liste leer, bevor die Zeit abgelaufen ist, greift S7.

**Begründung:** Der Vorab-Plan wird gebraucht, um die Zahl neuer Wörter (S4) und die Auswahl fälliger Wiederholungen (S3) zu bemessen. Die echte Uhr sorgt dafür, dass die Sitzung so lange dauert, wie der Lernende gewählt hat, auch wenn die Schätzwerte noch nicht stimmen. Die Schätzwerte werden nach den ersten Wochen anhand der Antwortzeiten im Antwortprotokoll (doc-4 R12) geeicht (Entscheidung des Entwicklers).

## S2 – Zusammensetzung und Reihenfolge

### S2.1 Was eingeplant wird

1. **Fällige Wiederholungen** von Einträgen und Grammatik-Einheiten zusammen, sortiert nach Abrufwahrscheinlichkeit aufsteigend (größtes Vergessensrisiko zuerst). Wie viele, regelt S3.
2. **Eine neue Grammatik-Einheit**, wenn die Bedingungen aus doc-11 G13.3 erfüllt sind, in der Anlaufphase bis zu zwei. Ihre Einführungskarte steht nach den ersten Übungen (doc-11 G13.4).
3. **Neue Wörter** nach S4.3, ohne Vormerkungen wie bisher nach Häufigkeitsrang (doc-2 #8). Wie viele, regelt S4.

Einträge mit Status „ignoriert“ (doc-4 R5) und im Lexikon als veraltet markierte Einträge werden nie als neue Wörter eingeplant; ignorierte auch nie als Wiederholung. Jeder Eintrag erscheint mit der Übung seiner aktuellen Leiterstufe.

Pausierte und gesperrte Wörter (doc-4 R5.1) werden ebenfalls nicht eingeplant, solange die Markierung gilt: weder als fällige Wiederholung noch als neues Wort noch zum Vorziehen (S2.3).

### S2.2 Mischung

- Die neuen Wörter werden **gleichmäßig in die ersten zwei Drittel** der geplanten Liste eingestreut (`newWordsSpreadShare`), die Wiederholungen füllen die Plätze dazwischen und das letzte Drittel.
- **Derselbe Eintrag kommt nie zweimal direkt hintereinander.** Zwischen zwei Übungen desselben Eintrags liegen mindestens 3 andere Übungen (`relearnGapMin`), soweit genug andere Übungen in der Sitzung sind. Ist die Liste zu kurz dafür, kommt der Eintrag so spät wie möglich wieder.

**Begründung:** Ein neues Wort braucht in der ersten Sitzung mehrere Kontakte mit Abstand (S5.2). Am Ende der Sitzung fehlt dafür die Zeit, deshalb kommen neue Wörter nicht nach allen Wiederholungen (abweichend von der Reihenfolge in doc-1 9), sondern eingestreut. Die Wiederholungen mit dem größten Vergessensrisiko stehen vorn, damit sie auch bei einem frühen Abbruch drankommen (Entscheidung des Entwicklers).

### S2.3 Pausierte und gesperrte Wörter (SG-75)

- **Beim Planen** gelten Wörter mit gültiger Pause oder Sperre als nicht vorhanden: Sie fehlen unter den fälligen Wiederholungen (S3), beim Vorziehen (S7) und unter den neuen Wörtern samt Vormerkungen (S4.3). Ein gesperrtes unbekanntes Wort ist eine **Lücke, die nachrückt**: An seiner Stelle kommt das nächste unbekannte Wort nach Häufigkeit bzw. die nächste Vormerkung. Die Vormerkung eines gesperrten Worts bleibt bestehen und greift nach dem Zurückholen wieder.
- **Während einer Sitzung** wirkt die Markierung sofort: Die offene Übung des Worts entfällt ohne Bewertung, ausstehende Wiederholungen nach S5 und Vorziehen entfallen. Wird ein neues Wort bei seinem ersten Kontakt vor der Antwort pausiert oder gesperrt, hat es noch keinen Platz verbraucht; wie nach „kenne ich schon“ (S4.4) rückt das nächste unbekannte Wort aus der Reserve nach. Nach einer Antwort oder bei einem späteren Kontakt rückt nichts nach; das Wort zählt dann schon als neues Wort des Tages.
- Die Grammatik-Planung (doc-11 G13) zählt ein pausiertes oder gesperrtes Wort weiter als bekannt.
- Trefferquote (S4.1), Regler (S4.2) und Sitzungsdaten (S8) ändern sich nicht. Eine entfallene Übung ist keine Antwort und steht nicht im Antwortprotokoll.

**Begründung:** Der Lernende nimmt ein Wort bewusst heraus; es soll ab sofort nicht mehr erscheinen. Dass ein gesperrtes neues Wort keinen Platz kostet, hält die Zahl wirklich neuer Wörter wie bei „kenne ich schon“ stabil (Entscheidung des Entwicklers).

## S3 – Mehr fällige Wiederholungen als Budget (Überlast)

- Eingeplant werden fällige Wiederholungen in der Reihenfolge aus S2.1, bis die geschätzte Dauer das Budget abzüglich der Reserve (S1) füllt. Der Rest bleibt fällig und kommt in einer späteren Sitzung, wieder nach Abrufwahrscheinlichkeit sortiert. Bleibt in dieser Sitzung trotzdem Zeit übrig, weil die Übungen schneller gingen als geschätzt, kommt er zuerst dran (S7). Es gibt keine Strafe und keine Anzeige eines „Rückstands“.
- **Neue Wörter entfallen**, wenn die fälligen Wiederholungen mindestens 80 % des Budgets füllen würden (`newWordsBlockedDueShare`). Sonst bekommen neue Wörter höchstens den Platz, der nach den Wiederholungen bleibt.

**Begründung:** Nach einer Pause von mehreren Tagen ist es wichtiger, das schon Gelernte zu halten, als neue Wörter aufzunehmen, die die Last weiter erhöhen. Die Sortierung nach Abrufwahrscheinlichkeit rettet zuerst, was am ehesten verloren geht. Die Nutzung wird voraussichtlich unregelmäßig sein, die Regel wird also oft greifen. Ob 80 % passen, wird anhand der Sitzungsdaten (S8) nach den ersten Wochen geprüft (Entscheidung des Entwicklers).

## S4 – Dosierung neuer Wörter

### S4.1 Eingangsgröße: Trefferquote

- Die Trefferquote wird über die **letzten 100 auswertbaren Antworten** berechnet (`accuracyWindowAnswers`), über Sitzungsgrenzen hinweg.
- **Auswertbar** ist jede Antwort außer:
  - dem Erstkontakt mit einem Eintrag (Stufe 1 bei Status „unbekannt“; dort wird oft geraten, doc-4 R3),
  - „kenne ich schon“,
  - „anderes passendes Wort“,
  - Antworten im Check einer Grammatik-Einheit nach „kenne ich schon“ (doc-11 G10.2),
  - Antworten auf KI-Lückensätze, deren Bewertung nach einer Meldung zurückgenommen wurde (doc-12 I8.1).
  Der zweite und dritte Kontakt mit einem neuen Wort in derselben Sitzung (S5.2) ist auswertbar. Er zeigt gerade, ob die neuen Wörter zu viele werden.
- **Treffer** sind „richtig“ und „fast richtig“, Fehler ist „falsch“.

**Begründung:** Ein festes Fenster aus Antworten ist ruhiger als „die letzten N Sitzungen“, weil Sitzungen unterschiedlich lang sind. „Fast richtig“ zählt wie auf der Leiter (doc-4 R2) als Treffer: Das Wort wurde abgerufen (Entscheidung des Entwicklers).

### S4.2 Regler

Der Lerner hat einen gespeicherten Wert **neue Wörter pro 10 Minuten** (`newWordsPer10Min`), Startwert **5** für die erste Sitzung (`newWordsPer10MinStart`). Beim Planen einer Sitzung wird er einmal angepasst:

| Trefferquote | Änderung |
|---|---|
| ≥ 90 % (`accuracyRaiseThreshold`) | +1 |
| 80 % bis unter 90 % | unverändert |
| < 80 % (`accuracyLowerThreshold`) | −1 |

- Grenzen: mindestens **0** (`newWordsPer10MinMin`), höchstens **10** (`newWordsPer10MinMax`).
- Angepasst wird nur, wenn es mindestens 20 auswertbare Antworten gibt (`accuracyMinAnswers`) **und** seit der letzten Anpassung mindestens 20 neue auswertbare Antworten dazugekommen sind (`minAnswersBetweenAdjustments`). Sonst bleibt der Wert. So schwankt der Regler am Anfang nicht nach wenigen Antworten, und mehrere Sitzungen kurz hintereinander verstellen ihn nicht mehrfach anhand derselben Daten. Als Anpassung zählt jede Auswertung, die diese Bedingungen erfüllt, auch wenn der Wert im Zielband unverändert bleibt.
- Der Wert wird in der Lerner-DB gespeichert (SG-21).

**Begründung:** Ein Regler mit Gedächtnis ändert die Menge in kleinen Schritten und bleibt stehen, solange die Quote im Zielband von 80–90 % liegt, also in der Zone „fast schon gekonnt“ (doc-2 1). Eine direkte Formel von der Quote auf die Menge würde bei jeder schwankenden Quote springen (Entscheidung des Entwicklers).

### S4.3 Zahl neuer Wörter in einer Sitzung

Die Zahl neuer Wörter einer Sitzung ist das Minimum aus:

1. `newWordsPer10Min` × Budget in Minuten ÷ 10, kaufmännisch gerundet (bei 5 Minuten und Wert 5: 3),
2. dem restlichen **Tageslimit**: höchstens **20** neue Wörter pro Lerntag (`maxNewWordsPerDay`), über alle Sitzungen des Tages,
3. dem Platz, den S3 nach den Wiederholungen und einer neuen Grammatik-Einheit lässt (geschätzte Dauer eines neuen Worts: alle Kontakte aus S5.2, also 8 + 8 + 15 Sekunden; Dauer einer neuen Einheit: doc-11 G13.4),
4. der Zahl noch unbekannter Einträge im Lexikon.

Als neues Wort des Tages zählt jeder Eintrag, der seinen Erstkontakt hatte, außer er wurde mit „kenne ich schon“ beantwortet.

**Vormerkungen für Spanisch nach dem MVP (SG-85, doc-3 E20):** Bei der nächsten Planung zuerst vorgemerkte neue Wörter beider Quellen in Reihenfolge der Vormerkung auswählen, dann weitere neue Lexikonwörter nach Häufigkeit. Eigene Wörter ohne Vormerkung und ohne Lernstand bleiben außerhalb der automatischen Auswahl. Fällige Übungen, Mischung, Überlastregel, Zeitbudget, Regler und Tageslimit bleiben unverändert. Sind etwa noch zwei Plätze für neue Wörter frei, warten von drei Vormerkungen die jüngste und alle weiteren neuen Wörter.

Bloßes Planen verbraucht keinen Platz. Mit der ersten gespeicherten Antwort die Vormerkung in derselben Lerner-Transaktion entfernen. Bei Abbruch behalten unbeantwortete Wörter ihren Platz in der Warteliste. Eine Vormerkung lässt sich bis dahin zurücknehmen. Nicht verfügbare und gesperrte Einträge überspringen, pro ID nur einmal auswählen. Danach gelten die normalen Wiederholungsregeln einschließlich S5.

### S4.4 „kenne ich schon“

- Ein mit „kenne ich schon“ beantwortetes neues Wort **zählt nicht** gegen die Zahl neuer Wörter der Sitzung und nicht gegen das Tageslimit. Sein Platz wird sofort mit dem nächsten unbekannten Eintrag nach S4.3 gefüllt.
- Das geht höchstens **15-mal pro Sitzung** (`maxKnownAlreadyPerSession`). Danach wird ein Platz nicht mehr nachgefüllt.
- Wie bisher kommt ein solcher Eintrag nicht noch einmal in derselben Sitzung (doc-4 R4).

**Begründung:** Gerade am Anfang kennen Anfänger viele der häufigsten Wörter (*hola*, *tack*). Sie sollen keinen Platz für wirklich neue Wörter kosten. Die Obergrenze verhindert, dass eine Sitzung nur aus Durchklicken besteht (Entscheidung des Entwicklers).

### S4.5 Übernahme aus AnkiDroid (SG-81, doc-3 E21)

- **Wörter mit übernommenem Lernstand** (doc-4 R2.1) sind keine neuen Wörter. Sie zählen weder gegen die Zahl neuer Wörter einer Sitzung noch gegen das Tageslimit und ändern den Regler nicht. Sobald sie fällig sind, kommen sie wie jede Wiederholung dran (S2.1, S3).
- **Verteilen beim ersten großen Abholen:** Sind nach einem Abholen mehr als 20 übernommene Wörter fällig (`ankiImportDuePerDay`), bleiben die 20 mit der niedrigsten Abrufwahrscheinlichkeit fällig. Die übrigen verschiebt die App auf die folgenden Lerntage, je Lerntag höchstens 20 in derselben Reihenfolge. Verschoben wird nur die Fälligkeit, der übrige FSRS-Stand bleibt. Wörter, die erst später fällig werden, verschiebt sie nicht.
- **Neue Anki-Karten** (keine Karte gelernt) werden vorgemerkt: Sie kommen ans Ende der Warteliste aus S4.3, in der Reihenfolge, in der sie in Anki angelegt wurden. Danach gelten Dosierung, Tageslimit und Vormerkregeln aus S4.3 unverändert. Ein eigenes Wort aus der Prüfliste wird wie in SG-84 standardmäßig vorgemerkt.
- Pausierte und gesperrte Wörter bleiben es auch nach einer Übernahme (S2.3).

**Begründung:** Ein einmal gelerntes Wort braucht keinen Platz für neue Wörter. Beim ersten Abholen eines großen Stapels können aber Hunderte Wörter auf einmal fällig sein. Ohne Verteilung würde die Überlast-Regel (S3) neue Wörter tagelang sperren. Die Verteilung rettet zuerst, was am ehesten vergessen wird, und hält den Tag überschaubar (Entscheidung des Entwicklers vom 28.12.2026).

## S5 – Ein Eintrag kommt in derselben Sitzung noch einmal

Eine Wiederholung in derselben Sitzung wird nicht vorab geplant, sondern nach der Antwort in die laufende Liste eingefügt: nach 3 bis 5 anderen Übungen (`relearnGapMin`, `relearnGapMax`; zufällig in diesem Bereich, damit die Position nichts verrät). Sie zeigt die Übung der dann aktuellen Stufe.

### S5.1 Nach „falsch“

- Ein falsch beantworteter Eintrag kommt noch einmal, auf der neuen, niedrigeren Stufe (doc-4 R2).
- Höchstens **2 Wiederholungen nach „falsch“ pro Eintrag und Sitzung** (`maxRepeatsAfterWrong`). Ist er danach noch immer falsch, kommt er laut FSRS (Again) in einer späteren Sitzung.
- Eine richtige oder fast richtige Antwort auf die Wiederholung beendet die Wiederholungen für diesen Eintrag in dieser Sitzung; neue Wörter folgen S5.2.

### S5.2 Neue Wörter

- Ein neues Wort bekommt in seiner ersten Sitzung **bis zu 3 Kontakte** (`maxContactsNewWord`), Wiederholungen nach „falsch“ eingeschlossen. Bei richtigen Antworten steigt es so von Stufe 1 über 2 auf 3.
- Nach jedem Kontakt, der nicht der letzte ist, wird der nächste nach S5 eingefügt, gleich ob die Antwort richtig, fast richtig oder falsch war.
- Ausnahme: „kenne ich schon“ beendet die Kontakte (S4.4).

### S5.3 Nach „anderes passendes Wort“

- Der Eintrag kommt **einmal** auf derselben Stufe noch einmal (`maxRepeatsAfterSynonym`). Der Lernende hat gerade gesehen, welches Wort gesucht war, und kann es jetzt abrufen.

### S5.4 Nach „richtig“ und „fast richtig“

- Keine weitere Wiederholung in dieser Sitzung, außer bei neuen Wörtern (S5.2).

### S5.5 Zusammenspiel mit FSRS (an SG-22)

Jede Antwort, auch die zweite oder dritte zum selben Eintrag am selben Tag, geht als normale Bewertung an FSRS (doc-4 R3). Die FSRS-Umsetzung in SG-22 muss deshalb Wiederholungen am selben Tag verarbeiten können (ab FSRS-5 über die Kurzzeit-Stabilität). **Eigene Lernschritte (learning steps) innerhalb eines Tages gibt es nicht zusätzlich**: Die Wiederholung in derselben Sitzung übernimmt diese Rolle, gesteuert von diesem Dokument, nicht von FSRS.

**Begründung:** Ein Fehler, der sofort korrigiert und kurz darauf noch einmal abgefragt wird, bleibt besser hängen, als wenn er erst Tage später wiederkommt. Die Obergrenzen verhindern, dass ein einzelnes schwieriges Wort die Sitzung verstopft. Drei Kontakte in der ersten Sitzung bringen ein neues Wort bis zum aktiven Abrufen (Stufe 3), bevor FSRS übernimmt (Entscheidung des Entwicklers).

## S6 – Ende und Abbruch einer Sitzung

- **Jede Antwort wird sofort gespeichert**: Lernstand, FSRS-Stand und Antwortprotokoll (SG-21, SG-23). Bereits gegebene Antworten gehen bei einem Abbruch nie verloren.
- Eine Sitzung endet,
  - wenn die aktive Zeit abgelaufen ist (S1) oder es nichts mehr zu üben gibt (S7) – regulär,
  - wenn der Lernende sie beendet,
  - wenn die App länger als **10 Minuten** im Hintergrund ist (`backgroundTimeoutMinutes`) oder vom System beendet wurde.
- Noch ausstehende Wiederholungen derselben Sitzung (S5) und nicht mehr erreichte geplante Übungen **entfallen**. Ein Eintrag mit „Again“ ist laut FSRS ohnehin bald wieder fällig, ein noch nicht gezeigtes neues Wort bleibt „unbekannt“.
- Eine beendete Sitzung wird **nicht fortgesetzt**. Die nächste Sitzung wird mit dem dann aktuellen Stand neu geplant.
- Alle Antworten einer abgebrochenen Sitzung zählen für Trefferquote (S4.1) und Tageslimit (S4.3) wie in einer regulären Sitzung.
- **Zusammenfassung am Ende** (SG-49): Nach dem Ende einer Sitzung zeigt die App, was in ihr passiert ist, bevor sie zum Startbildschirm zurückkehrt. Das gilt für das reguläre Ende und für einen Abbruch, sobald mindestens eine Antwort gegeben wurde. Ein Abbruch ohne Antwort kehrt direkt zum Startbildschirm zurück. „Fertig für heute“ (S7) wird immer angezeigt, auch ohne Antwort. Die Zusammenfassung nennt:
  - die Zahl der geübten Wörter (verschiedene Einträge mit mindestens einer Antwort),
  - **neu gesät**: Wörter, die in der Sitzung ihren ersten Kontakt hatten (S5.2), ohne „Kenne ich schon“,
  - **sitzt jetzt**: Wörter, die vor ihrer ersten Antwort der Sitzung nicht „sitzt“ waren und nach ihrer letzten „sitzt“ sind (doc-4 R5),
  - **braucht noch Übung**: Wörter mit mindestens einer falschen Antwort in der Sitzung, auch wenn sie danach richtig beantwortet wurden,
  - **schon gekannt**: Wörter, die mit „Kenne ich schon“ beantwortet wurden (doc-4 R4).
  - Grammatik-Einheiten in eigenen Zeilen: neu eingeführt, schon gekannt (bestandener Check) und braucht noch Übung (doc-11 G13.4).

  Jedes Wort steht mit der Form aus den Übungen und seiner deutschen Hauptbedeutung da, in der Reihenfolge der ersten Antwort. Ein Wort kann in mehreren Gruppen stehen, z. B. ein neues Wort, das falsch beantwortet wurde. Leere Gruppen entfallen. Es gibt keine Punkte, Serien, Rekorde oder Vergleiche mit früheren Sitzungen (doc-2, Nicht-Ziele).

**Begründung:** Auf dem Handy wird man oft unterbrochen. Sofortiges Speichern macht einen Abbruch folgenlos, und ein Neuplanen statt Fortsetzen hält die Logik einfach, weil sich die Fälligkeiten in der Zwischenzeit ändern (Entscheidung des Entwicklers). Die Zusammenfassung macht den Ertrag einer einzelnen Sitzung sichtbar (Rückmeldung von Person A, SG-49). Sie nennt nur Wörter und ihre Bedeutung, damit man sie noch einmal ansehen kann, und belohnt nichts.

## S7 – Budget übrig, aber nichts mehr geplant

Ist die geplante Liste samt ausstehender Wiederholungen (S5) leer und die aktive Zeit noch nicht abgelaufen:

1. Zuerst kommen fällige Wiederholungen, die wegen Überlast (S3) nicht eingeplant waren, mit der niedrigsten Abrufwahrscheinlichkeit zuerst. Sie behalten den Anlass „fällige Wiederholung“ (S8).
2. Danach **zieht die App Einträge vor**, die noch nicht fällig sind: Einträge im Status „im Training“ oder „sitzt“ mit der niedrigsten Abrufwahrscheinlichkeit zuerst. Ausgenommen sind Einträge, die am selben Lerntag schon beantwortet wurden.
3. Gibt es auch die nicht mehr, endet die Sitzung mit dem Hinweis „Fertig für heute“.

Weitere neue Wörter kommen in dieser Phase nicht dazu; ihre Zahl ist mit S4.3 für die Sitzung festgelegt. Vorgezogene Wiederholungen werden normal nach doc-4 bewertet; FSRS berücksichtigt den kürzeren Abstand selbst.

**Begründung:** Wer sich Zeit genommen hat, soll sie nutzen können. Liegengebliebene fällige Einträge sind dringender als nicht fällige. Vorgezogen wird, was am ehesten verloren geht. Einträge vom selben Tag auszunehmen verhindert, dass dieselben Wörter mehrmals am Tag drankommen (Entscheidung des Entwicklers).

## S8 – Sitzungsdaten zum Nachjustieren (an SG-21)

Damit sich diese Regeln wie die aus doc-4 anhand echter Daten anpassen lassen, speichert die Lerner-DB zusätzlich zum Antwortprotokoll (doc-4 R12):

- **pro Sitzung:** Start, Ende, gewähltes Budget, aktive Zeit, Grund des Endes (regulär, vom Lernenden beendet, Zeitüberschreitung im Hintergrund), Zahl der eingeplanten fälligen Wiederholungen und der dabei nicht eingeplanten fälligen Einträge, Zahl neuer Wörter, Wert von `newWordsPer10Min` vor und nach der Anpassung, `sessionRulesVersion`
- **pro Antwort** zusätzlich zu doc-4 R12: Sitzungs-ID und **Anlass** der Übung: fällige Wiederholung, neues Wort (mit Nummer des Kontakts), Wiederholung nach „falsch“, Wiederholung nach „anderes passendes Wort“, vorgezogen (S7); mit den Grammatik-Einheiten zusätzlich neue Einheit (mit Nummer des Kontakts) und Check (doc-11 G14.5)
- **pro Sitzung** mit den Grammatik-Einheiten zusätzlich: Zahl der neuen Einheiten, der Checks und der bestandenen Checks (doc-11 G13.4)

Typische Auswertungen: geschätzte gegen tatsächliche Dauer je Stufe (S1), wie oft und wie stark die Überlast-Regel greift (S3), Verlauf von Trefferquote und `newWordsPer10Min` (S4), Erfolg beim zweiten und dritten Kontakt neuer Wörter (S5.2), Anteil abgebrochener Sitzungen (S6).

## S9 – Konfiguration

Alle Schwellwerte liegen an **einer** Stelle als benannte Konfiguration in `core.session` (z. B. eine Kotlin-`data class` mit diesen Startwerten), getrennt von der Konfiguration aus doc-4 R11 in `core.learner`. Die Logik liest nur diese Namen. Ein Wert `sessionRulesVersion` wird bei jeder Änderung erhöht und mit jeder Sitzung gespeichert (S8).

| Name | Startwert | Regel |
|---|---|---|
| `sessionRulesVersion` | 5 | S8, S9 (2 für Grammatik, 3 für die Rücknahme gemeldeter KI-Sätze, SG-79, 4 für pausierte und gesperrte Wörter, SG-75, 5 für 30 Minuten, SG-118) |
| `sessionBudgetsMinutes` | 5, 10, 20, 30 | S1 |
| `estimatedSecondsChoice` | 8 | S1 (Stufe 1 und 2) |
| `estimatedSecondsTyping` | 15 | S1 (Stufe 3 und 4) |
| `plannedReserveShare` | 0,15 | S1 |
| `dayStartHour` | 4 | Begriffe, S4.3, S7 |
| `newWordsSpreadShare` | 0,67 | S2.2 |
| `newWordsBlockedDueShare` | 0,8 | S3 |
| `accuracyWindowAnswers` | 100 | S4.1 |
| `accuracyMinAnswers` | 20 | S4.2 |
| `minAnswersBetweenAdjustments` | 20 | S4.2 |
| `nearMissCountsAsHit` | true | S4.1 |
| `accuracyRaiseThreshold` | 0,90 | S4.2 |
| `accuracyLowerThreshold` | 0,80 | S4.2 |
| `newWordsPer10MinStart` | 5 | S4.2 |
| `newWordsPer10MinMin` | 0 | S4.2 |
| `newWordsPer10MinMax` | 10 | S4.2 |
| `newWordsAdjustStep` | 1 | S4.2 |
| `maxNewWordsPerDay` | 20 | S4.3 |
| `maxKnownAlreadyPerSession` | 15 | S4.4 |
| `ankiImportDuePerDay` | 20 | S4.5 (übernommene Wörter, die je Lerntag fällig werden) |
| `relearnGapMin` | 3 | S2.2, S5 |
| `relearnGapMax` | 5 | S5 |
| `maxRepeatsAfterWrong` | 2 | S5.1 |
| `maxContactsNewWord` | 3 | S4.3, S5.2 |
| `maxRepeatsAfterSynonym` | 1 | S5.3 |
| `backgroundTimeoutMinutes` | 10 | S6 |
| `pauseDurationsDays` | 7, 30, 90 | S2.3, doc-4 R5.1 (wählbare Dauer einer Pause) |

Die Werte für Freischaltung und Planung der Grammatik-Einheiten stehen in doc-11 G17 und kommen in dieselbe Konfiguration; `sessionRulesVersion` steigt mit ihrer Umsetzung.

## S10 – Bewusst nicht im MVP

- **Vorschau der künftigen Wiederholungslast:** Neue Wörter könnten zusätzlich begrenzt werden, wenn FSRS für die nächsten Tage mehr Wiederholungen vorhersagt, als ins übliche Budget passen. Erst sinnvoll, wenn die Sitzungsdaten (S8) zeigen, dass Tageslimit und Überlast-Regel nicht reichen.
- **Fortsetzen einer abgebrochenen Sitzung** (S6).
- **Weitere Bausteine aus doc-1 9** (kurzer Text mit den neuen Wörtern, kurzes Gespräch): nach dem MVP (doc-2 5). Mini-Geschichten kommen mit doc-12 in einen eigenen Bereich „Lesen“, nicht in die Sitzung.
- **Tagesform** (Tempo, Tageszeit) als Eingangsgröße der Dosierung (doc-1 5): Entscheidung nach Auswertung der Sitzungsdaten.
