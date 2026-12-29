---
id: doc-12
title: Sprachgarten – Regeln für KI-generierte Inhalte
type: specification
created_date: '2026-12-21T12:00:00Z'
tags:
  - konzept
  - ki
  - lernlogik
---
# Sprachgarten – Regeln für KI-generierte Inhalte

*Ergebnis von SG-41 · Grundlage: doc-1 (3, 8.1, 9), doc-2 (5, 8), doc-3 (E16, E18), doc-4 (R6, R8, R12, R14), doc-8, doc-11 (G6, G9, G11, G12, G14) · Status: entschieden als Startstand (21.12.2026, Entscheidungen des Entwicklers), wird nach den ersten Wochen Nutzung nachjustiert*

<!-- INDEX:BEGIN -->
**Index** (Abschnitte mit Kurzinhalt; bei Widerspruch gilt der Abschnitt; geprüft von `tools/docs/check_index.py`)

- **I1** Inhaltsarten im ersten Ausbau — KI-Lückensatz in der Sitzung, Mini-Geschichte unter „Lesen“, Wirkung auf den Lernstand
- **I2** KI-Lückensätze — weitere Sätze für Lückenstufen von Wörtern und Einheiten
  - **I2.1** Wofür — Wortleiter Stufe 4 (Verben nur mit Infinitiv) und Lückenstufen der Einheiten
  - **I2.2** Ablauf und Bewertung — wie ein Satz aus dem Lexikon, Bewertung nach doc-4 und doc-11
  - **I2.3** Auswahl in der Übung — gleichberechtigt unter allen sichtbaren Sätzen, KI-Satz vor Ersatzübung
  - **I2.4** Satzvorrat — geprüfte Sätze bleiben, höchstens 6 je Lerngegenstand
- **I3** Mini-Geschichte im Bereich „Lesen“ — Geschichte auf Wunsch, nur mit bekanntem Wortschatz
  - **I3.1** Ablauf — „Neue Geschichte“ startet eine Anfrage, keine Vorbereitung im Hintergrund
  - **I3.2** Aufbau — 6 bis 10 Sätze (anfangs 4 bis 6), Titel, Zielwörter, Glossar
  - **I3.3** Antippen, Übersetzung, Vorlesen — Grundform, Bedeutung und Zelle beim Antippen, Übersetzung je Satz
  - **I3.4** Verständnisfragen — 2 bis 3 Fragen mit 4 Optionen, ohne Lernstand
  - **I3.5** Archiv — letzte 20 Geschichten offline lesbar
  - **I3.6** Ab wann es Geschichten gibt — Freischaltung von „Lesen“ nach Wortschatz und Grammatik
  - **I3.7** Umsetzung (SG-80) — Klassen in `core.session`, `core.learner`, `core.data.content`
  - **I3.8** Erst hören (SG-127) — Geschichte verdeckt Satz für Satz hören, langsamer, aufdecken
- **I4** Zeitpunkt der Erzeugung und Haltbarkeit — wann Inhalte entstehen und wie lange sie bleiben
  - **I4.1** Lückensätze: vorab im Hintergrund, nie warten — nach Sitzungsende und App-Start, nur mit Netz und Key
  - **I4.2** Welche Lerngegenstände Sätze bekommen — bald fällige auf Lückenstufen, ohne pausierte und gesperrte
  - **I4.3** Haltbarkeit — Satzvorrat bleibt, Prüfung vor jeder Anzeige, keine Neuinstallation überlebt
  - **I4.4** Umsetzung (SG-78) — `GapSentenceGenerator`, Kandidaten, Auslöser, Grenzen
- **I5** Daten für die Erzeugung — genaue Liste, was in eine Anfrage geht
- **I6** Ausgabeformat — JSON nach Schema mit `formatVersion`, Markierung `[[…]]`, Einheiten
- **I7** Automatische Prüfung — jeder Inhalt wird vor dem Speichern geprüft, nur durchgefallene Teile entfallen
  - **I7.1** Schema — gültiges JSON, bekannte Version, Pflichtfelder, angefragte Zielgegenstände
  - **I7.2** Zerlegung — Sprachmodul zerlegt in Wörter; Zahlen und Namen zählen nicht
  - **I7.3** Formabgleich: Wörter und Grammatik — jedes Wort gegen das Lexikon; Lückensatz alles bekannt, Geschichte ≥ 95 %
  - **I7.4** Zielform und akzeptierte Antworten (Lückensätze) — markierte Form passt zum Ziel, weitere Formen geprüft
  - **I7.5** Zielwörter (Geschichte) — Mindestzahl der Zielwörter in bekannter Form
  - **I7.6** Erneute Prüfung vor jeder Anzeige — mit aktuellem Lexikon und Lernstand, durchgefallene Sätze entfallen
  - **I7.7** Umsetzung (SG-77) — `AiContentChecker`, `FormIndex`, `FormMatcher`, Gründe
- **I8** Melden und Zurücknehmen — Meldungen von Sätzen und Geschichten
  - **I8.1** Lückensatz melden — nur direkt nach der Antwort; Bewertung wird zurückgenommen, Satz entfernt
  - **I8.2** Warum nur direkt nach der Antwort — sonst müssten Folgeantworten nachgerechnet werden
  - **I8.3** Geschichte melden — Geschichte verschwindet aus dem Archiv
  - **I8.4** Meldungen auswerten — vollständiger Inhalt in der Lerner-DB für den Entwickler
- **I9** Rückfall — Verhalten ohne Key, ohne Netz, bei Limit, Fehlern und ungültiger Antwort
- **I10** Einbau in Sitzung, Zeitbudget und Lernstand — ändert Planung nicht; zurückgenommene Antworten zählen nicht
- **I11** Antwortprotokoll und Daten zum Nachjustieren — alles nur angehängt in der Lerner-DB
  - **I11.1** Antworten und Meldungen — Satzquelle `AI_SENTENCE`, Inhalts- und Anfrage-ID, Meldungen mit Inhalt
  - **I11.2** Lesedaten — Lesezeit, Übersetzungen, Vorlesen, Erst hören und angetippte Wörter je Geschichte
  - **I11.3** Anfrageprotokoll — je Anfrage Art, Anlass, Modell, Versionen, Tokens, Dauer, Ergebnis, Gründe
- **I12** Ablage: Inhalts-DB — `content.db` als verwerfbarer Zwischenspeicher ohne Backup
- **I13** Konfiguration — Startwerte für Prüfung, Auswahl und Erzeugung
- **I14** Aufteilung — Aufgaben von `core.ai`, `core.learner`, `core.session`, `core.data`, Sprachmodul
- **I15** Bewusst nicht im ersten Ausbau — Dialoge, KI-Sätze für Satzbau und weitere spätere Punkte
- **I16** Umsetzungs-Tasks (Meilenstein m-2) — SG-77 bis SG-80
<!-- INDEX:END -->

Die App erzeugt nach dem MVP Inhalte per KI, die zum Lernstand passen (doc-2 Abschnitt 8). Dieses Dokument legt fest, welche Inhalte das im ersten Ausbau sind, wann sie entstehen, was in die Erzeugung eingeht, wie die App sie prüft, was bei Fehlern passiert und wie sie in Sitzung, Lernstand und Antwortprotokoll eingehen. Wie die App den Dienst anspricht (Claude-API direkt, Key je Gerät, Sonnet 5.5, Tageslimit), regelt doc-3 E16; umgesetzt wird es in SG-74.

Grundsatz aus doc-4 R14: Das LLM erzeugt eine Übung zusammen mit den akzeptierten Antworten. Die App prüft und speichert beides und bewertet offline nach denselben Regeln wie die Übungen aus dem Lexikon. **KI-Inhalte ergänzen das Training, sie ersetzen es nie.** Ohne Netz, ohne Key oder bei Fehlern läuft das Training vollständig mit dem Lexikon (I9).

Wie in doc-4, doc-8 und doc-11 sind alle Zahlen Startwerte. Sie stehen als benannte Konfiguration in I13.

**Begriffe:**

- **KI-Inhalt:** ein vom LLM erzeugter und von der App geprüfter Inhalt, im ersten Ausbau ein KI-Lückensatz oder eine Mini-Geschichte.
- **Anfrage:** ein Aufruf des Dienstes über `core.ai`. Eine Anfrage kann mehrere Inhalte liefern (I4.1).
- **Bekannt** (in diesem Dokument): ein Eintrag mit Status „im Training“ oder „sitzt“ (doc-4 R5). Eine Form eines bekannten Eintrags zählt nur, wenn alle Einheiten ihrer Zelle freigeschaltet sind (I7.3).
- **Lückenstufe:** eine Stufe, deren Übung ein Lückensatz zum Tippen oder Auswählen einer Form im Satz ist: Stufe 4 der Wortleiter (doc-4 R8), Stufe 3 der Leitern Form und Kongruenz, Stufe 1 und 2 der Leiter Kontrast (doc-11 G9.1).

---

## I1 – Inhaltsarten im ersten Ausbau

| Art | Wo | Wirkung auf Lernstand | Regeln |
|---|---|---|---|
| **KI-Lückensatz** | in der Sitzung, als weiterer Satz eines Worts oder einer Einheit auf einer Lückenstufe | ja, wie jede Übung des Lerngegenstands (doc-11 G14.1) | I2 |
| **Mini-Geschichte** mit Antippen, Übersetzung und Vorlesen | eigener Bereich „Lesen“ außerhalb der Sitzung | nein, nur Lesedaten (I11.2) | I3 |
| **Verständnisfragen** zur Geschichte | im Bereich „Lesen“ nach der Geschichte | nein, nur Lesedaten | I3.4 |

Kurze Dialoge kommen später (I15).

**Begründung:** Die Lückensätze bringen Abwechslung genau dort, wo das Lexikon wenige Sätze hat, und üben Wort und Form in neuen Zusammenhängen (doc-1 8.1). Die Geschichte führt zum Ziel „Texte lesen“ (doc-2 Abschnitt 2) und bildet den Einstieg der Textarbeit aus doc-1 Abschnitt 7 („Am Anfang: generierte Mini-Geschichten“). Nur die Lückensätze ändern den Lernstand, weil nur sie genau einen Lerngegenstand eindeutig prüfen (doc-11 G14.1). Eine Verständnisfrage prüft den Text als Ganzes, ein angetipptes Wort kann auch Neugier sein. Beides wird aber protokolliert, damit sich später entscheiden lässt, ob es als Signal taugt (Entscheidungen des Entwicklers).

## I2 – KI-Lückensätze

### I2.1 Wofür

- **Wortleiter Stufe 4:** Nomen, Adjektive, Adverbien und Wendungen. Für Verben nur Sätze, deren markierte Form der Infinitiv ist (doc-11 G11.4). Verben mit Endstufe 3 bekommen keine KI-Sätze der Wortleiter.
- **Einheiten:** Lückenstufen der Leitern Form, Kongruenz und Kontrast. Die markierte Form ist eine Zelle der Einheit (doc-11 G9.2); bei Kontrast liefert der Satz zusätzlich die Gegenform. Satzbau-Einheiten bekommen im ersten Ausbau keine KI-Sätze, weil falsche Varianten schwer automatisch zu prüfen sind (I15).

### I2.2 Ablauf und Bewertung

- Ein KI-Lückensatz sieht aus und verhält sich wie ein Satz aus dem Lexikon bzw. ein Satz je Einheit: Lücke, deutsche Übersetzung, Grundform als Hinweis (doc-4 R8.1, doc-11 G9.1), Vorlesen erst nach der Antwort.
- Bewertet wird nach denselben Regeln: Wortleiter nach doc-4 R6 und R8.2 mit doc-11 G14.4, Einheiten nach doc-11 G14.2 und G14.3. Akzeptierte Antworten sind die markierte Form und die weiteren passenden Formen, die die Prüfung zugelassen hat (I7.4).
- Nach der Antwort zeigt die Ergebnisanzeige zusätzlich einen unauffälligen Hinweis „Satz von der KI“ und den Knopf „Satz melden“ (I8).

### I2.3 Auswahl in der Übung

- KI-Sätze sind gleichberechtigte Sätze ihres Lerngegenstands. Die App wählt nach den bestehenden Regeln unter allen sichtbaren Sätzen aus Lexikon und Satzvorrat: bei Wörtern zufällig, nicht derselbe Satz wie zuletzt in der Sitzung (doc-4 R8.1), bei Einheiten mit Vorrang für zuletzt falsch beantwortete Gegenstände und nicht zweimal in einer Sitzung (doc-11 G9.4).
- **Ersatzübung:** Steht ein Eintrag auf Stufe 4, aber keiner seiner Lexikon-Sätze ist sichtbar (doc-4 R2, doc-11 G11.4), nimmt die App einen sichtbaren KI-Satz, bevor sie auf die Übung aus Stufe 3 ausweicht. Für die Lückenstufen der Einheiten gilt das entsprechend (doc-11 G9.2).
- **Endstufe und Stoff bleiben beim Lexikon:** Ob ein Eintrag Endstufe 4 hat (doc-4 R2) und ob eine Einheit genug Stoff zum Freischalten hat (doc-11 G13.2), hängt nur am Lexikon. KI-Sätze zählen dafür nicht. So bleiben „sitzt“ und Freischaltung offline und unabhängig davon, ob gerade ein Satzvorrat da ist.

### I2.4 Satzvorrat

- Geprüfte KI-Sätze bleiben dauerhaft als Satzvorrat ihres Lerngegenstands (Entscheidung des Entwicklers), bis sie gemeldet werden oder eine erneute Prüfung sie verwirft (I7.6).
- Je Lerngegenstand höchstens 6 KI-Sätze (`aiSentencesMaxPerItem`). Neue werden nur erzeugt, wo der Vorrat dünn ist (I4.2).

## I3 – Mini-Geschichte im Bereich „Lesen“

### I3.1 Ablauf

1. Person A öffnet „Lesen“ über den Startbildschirm. Dort stehen „Neue Geschichte“ und die Liste der zuletzt gelesenen Geschichten (I3.5).
2. „Neue Geschichte“ startet eine Anfrage (Entscheidung des Entwicklers: nur auf Wunsch, keine Vorbereitung im Hintergrund). Die App zeigt einen Wartehinweis, das Warten lässt sich abbrechen; die Anfrage läuft dann zu Ende und landet im Archiv (Entscheidung des Entwicklers, I3.7). Übliche Dauer: etwa 6 Sekunden (Probe in doc-3 E16), bei längeren Geschichten etwas mehr.
3. Besteht die Geschichte die Prüfung (I7), erscheint sie. Fällt sie durch, versucht die App es einmal automatisch neu (`storyAutoRetries`); fällt auch der zweite Versuch durch, meldet sie „Gerade keine passende Geschichte“ mit „Nochmal versuchen“.
4. Person A liest. Unter der Geschichte stehen die Verständnisfragen (I3.4).

Ohne Key, ohne Netz oder bei erreichtem Tageslimit ist „Neue Geschichte“ deaktiviert, mit kurzem Grund (I9). Die gelesenen Geschichten bleiben lesbar. Vor der Freischaltung (I3.6) zeigt „Lesen“ nur den Fortschritt dorthin.

### I3.2 Aufbau

- 6 bis 10 Sätze (`storyMinSentences`, `storyMaxSentences`), solange der Lernende weniger als 300 bekannte Wörter hat 4 bis 6 Sätze (`storyFullMinKnownWords`, `storyShortMinSentences`, `storyShortMaxSentences`), ein kurzer Titel, Thema aus dem Alltag. Das LLM wählt das Thema selbst; die Titel der letzten 5 Geschichten gehen mit, damit es sich nicht wiederholt.
- Die Geschichte enthält gezielt **Zielwörter**: 5 bekannte Einträge, die „fast sitzen“ (`storyTargetWords`), mindestens 3 davon müssen vorkommen (`storyMinTargetWordsUsed`). Auswahl: Einträge im Status „im Training“ ab Stufe 2 mit der niedrigsten Abrufwahrscheinlichkeit (doc-8 Begriffe), ohne Einträge, die schon Zielwort einer der letzten 3 Geschichten waren.
- Mindestens 95 % der Wörter sind bekannt, höchstens 3 verschiedene Wörter sind es nicht, und jedes davon steht im Glossar (I7.3).

### I3.3 Antippen, Übersetzung, Vorlesen

- **Antippen eines Worts** zeigt Grundform, deutsche Hauptbedeutung und bei gebeugten Formen die Zelle (*hablar · yo · Indefinido*, Anzeige durch das Sprachmodul, doc-11 G18.1). Die Angaben kommen aus dem Lexikon, wenn das Wort dort steht, sonst aus den eigenen Wörtern im Training oder mit Status „sitzt“ (doc-3 E20, dann mit dem Hinweis „Eigenes Wort“), sonst aus dem Glossar der Geschichte, dann mit dem Hinweis „Erklärung von der KI“.
- **Übersetzung:** Antippen eines Satzes (oder ein Knopf am Satz) blendet seine deutsche Übersetzung ein und wieder aus.
- **Vorlesen:** ganze Geschichte oder einzelner Satz per Sprachausgabe (`core.audio`, doc-3 E13). „Ohne Ton“ (doc-4 R2) verhindert nur automatisches Abspielen; in „Lesen“ spielt von selbst nur der erste Satz von „Erst hören“ (I3.8).

### I3.4 Verständnisfragen

- 2 bis 3 Fragen auf Deutsch (`storyMinQuestions`, `storyMaxQuestions`), je 4 Optionen auf Deutsch, genau eine richtig. Gefragt wird nach dem Inhalt (wer, was, wo, warum), nicht nach einzelnen Vokabeln.
- Nach der Wahl zeigt die App richtig oder falsch und die richtige Option. Kein „fast richtig“, keine Wirkung auf Lernstand und FSRS, keine Wiederholung.
- Die Fragen sind freiwillig. Wer die Geschichte ohne Fragen schließt, hat sie trotzdem gelesen.

### I3.5 Archiv

- Die letzten 20 gelesenen Geschichten bleiben zum erneuten Lesen erhalten, auch ohne Netz (`storyArchiveSize`). Ältere werden gelöscht, gemeldete sofort (I8.3).
- Eine Geschichte gilt als gelesen, sobald sie angezeigt wurde. Beim erneuten Lesen werden die Fragen wieder angeboten.
- Das Archiv wird nicht erneut geprüft, weil Geschichten den Lernstand nicht ändern. Nach einem Lexikon-Update kann ein angetipptes Wort aber andere Angaben zeigen als beim ersten Lesen.

### I3.6 Ab wann es Geschichten gibt

Am Anfang kennt der Lernende zu wenig Wörter und Grammatik für eine Geschichte mit 95 % bekannten Wörtern (I7.3); fast jede Anfrage würde verworfen. „Lesen“ schaltet sich deshalb erst frei, wenn beides erfüllt ist (Entscheidung des Entwicklers vom 21.12.2026):

1. mindestens **150 bekannte Wörter** (`storyMinKnownWords`), also Einträge im Status „im Training“ oder „sitzt“,
2. die **Einheiten für einfache Sätze im Präsens** sind freigeschaltet, für Spanisch `es.satz.aussage`, `es.nomen.genus-artikel`, `es.praes.ar` und `es.verb.ser`. Die Liste ist sprachspezifisch und kommt aus dem Sprachmodul über `lang.api`; der Kern prüft nur, ob die Einheiten freigeschaltet sind. Eine Sprache ohne Einheiten im Lexikon hat nur Bedingung 1.

- Vorher ist „Lesen“ auf dem Startbildschirm sichtbar, aber ohne „Neue Geschichte“. Es zeigt den Fortschritt, z. B. „Geschichten ab 150 Wörtern – du kennst 87“, und welche Grammatik noch fehlt. Es gibt keine Punkte und keinen Druck (doc-2, Nicht-Ziele). Es wird keine Anfrage gestellt.
- Die Freischaltung ist einmalig und wird in der Lerner-DB gespeichert: Sinkt die Zahl bekannter Wörter später unter die Schwelle (z. B. nach einem Lexikon-Update durch veraltete Einträge), bleibt „Lesen“ offen. Die Prüfung (I7) sorgt weiter dafür, dass nur passende Geschichten erscheinen.
- Unter 300 bekannten Wörtern sind die Geschichten kürzer (I3.2).

**Begründung:** Gut die Hälfte eines kurzen Texts sind Funktionswörter (*el, la, de, y, en, que*), die als häufigste Wörter zuerst gelernt werden. Die einfachsten Stufen von Lektüren für Lernende kommen mit etwa 150 bis 300 Grundwörtern aus. Ohne Präsens, Artikel und *ser* ist keine Geschichte möglich (doc-11 G5). Bei täglich 10 Minuten ist die Schwelle nach etwa drei bis vier Wochen erreicht; die Einheiten kommen in der Anlaufphase früher (doc-11 G13.3). Die Zahlen sind Schätzungen: Ob 150 passt, zeigt die Annahmequote der ersten Geschichten im Anfrageprotokoll (I11.3). Werden viele Geschichten verworfen oder wirken sie hölzern, steigt die Schwelle.

**Begründung zum Bereich „Lesen“ (I3.1–I3.5):** Eine Geschichte auf Wunsch kostet nur Geld, wenn sie gelesen wird, und passt beim Öffnen genau zum aktuellen Lernstand. Die Wartezeit ist in einem freiwilligen Lesebereich vertretbar. Außerhalb der Sitzung bleibt doc-8 unverändert, und das Zeitbudget gehört weiter ganz dem Training (Entscheidungen des Entwicklers).

### I3.7 Umsetzung (SG-80)

Die Planung liegt in `core.session` (`ReadingUnlock`, `StoryTargetWords`, Werte in `StoryRules`), das Antippen in `core.learner` (`StoryWords`), Anfrage, Prüfung, Archiv und Meldung in `core.data.content` (`StoryService`, `StoryArchiveRepository`), die Lesedaten in der Lerner-DB (`ReadingLogRepository`, Version 7) und die Oberfläche in `core.ui.reading`. Was der Text oben offenlässt, ist so umgesetzt:

- **Arbeitsanweisung:** `story.md`, `story.es.md` und `story.schema.json` liegen neben den Dateien der Lückensätze in `ai/v1/`. Die Texte der Lückensätze sind unverändert, deshalb bleibt `aiPromptVersion` 1; Art der Anfrage und Version zusammen bezeichnen die Arbeitsanweisung im Anfrageprotokoll eindeutig.
- **Freischaltung (I3.6):** Von den Einheiten des Sprachmoduls (`LanguageModule.readingUnlockUnits`) zählen nur die, die das Lexikon hat. Bekannt sind Einträge des Lexikons und eigene Wörter im Training oder mit Status „sitzt“ (SG-89). Eigene Wörter zählen für die Schwelle, im bekannten Wortschatz der Anfrage (I5), bei der Prüfung (I7.3) und beim Antippen, werden aber nie Zielwörter (I3.2).
- **Zielwörter (I3.2):** Gibt es weniger als `storyTargetWords` passende Einträge, gehen weniger mit; verlangt werden dann `storyMinTargetWordsUsed` oder alle. Die angefragten Zielwörter stehen mit der Geschichte im Archiv. Die „letzten 3 Geschichten“ sind die zuletzt erzeugten; eine alte Geschichte erneut zu lesen, sperrt ihre Zielwörter nicht wieder.
- **Neuversuch und Fehler (I3.1, I9):** Fällt die Prüfung durch oder passt die Antwort nicht ins Schema (auch eine abgeschnittene Antwort), folgt ein Neuversuch mit dem Anlass „automatischer Neuversuch“. Kein Netz, Zeitüberschreitung, 429 und Serverfehler beenden die Anfrage ohne Neuversuch mit „Nochmal versuchen“. Ob Netz da ist, fragt „Lesen“ beim Öffnen und bei Rückkehr in die App das System. „Abbrechen“ beendet nur das Warten (Entscheidung des Entwicklers): Die Anfrage ist bezahlt und zählt zum Tageslimit, deshalb läuft sie zu Ende, steht im Anfrageprotokoll und landet bei bestandener Prüfung im Archiv, ohne sich zu öffnen. Wer währenddessen erneut „Neue Geschichte“ wählt, wartet wieder auf dieselbe Anfrage. Ist beim Eintreffen schon eine Geschichte aus dem Archiv offen, bleibt sie offen, und die neue liegt oben im Archiv.
- **Archiv (I3.5):** Reihenfolge nach dem letzten Lesen; erneutes Öffnen holt eine Geschichte nach oben. Gespeichert ist die geprüfte Geschichte im Format von I6 samt den Einheiten, die die Prüfung ergänzt hat.
- **Antippen (I3.3):** Die Wörter entstehen mit dem Formabgleich aus I7.3 und dem aktuellen Lexikon, eine Form aus mehreren Wörtern (*he hablado*) ist ein Wort. Unter mehreren Lesarten zeigt die App zuerst bekannte, unter diesen zuerst Einträge des Lexikons vor eigenen Wörtern, dann Zielwörter, dann den häufigsten Eintrag, mit allen passenden Zellen. Ein eigenes Wort, das der Lernende kennt, steht damit vor einem unbekannten Lexikon-Eintrag derselben Form (SG-89). Eigennamen und Zahlen sind nicht antippbar.
- **Lesedaten (I11.2):** Eine Öffnung wird beim Anzeigen angelegt und bei jeder Änderung, beim Schließen und beim Wechsel in den Hintergrund nachgetragen. Aktive Lesezeit ist Zeit im Vordergrund. „Bis zum Ende gescrollt“ gilt auch, wenn die Geschichte ganz auf den Bildschirm passt. Die Antwortzeit einer Frage läuft ab dem Anzeigen der Geschichte bzw. ab der vorigen Antwort.
- **Meldungen (I8.3, I11.1):** Tabelle `ai_report` mit Art, IDs von Inhalt und Anfrage, Inhalt als JSON und optionalem Grund; SG-79 nutzt sie für Lückensätze mit Zielgegenstand und Antwort-ID mit.

### I3.8 Erst hören (SG-127)

Hörverstehen von zusammenhängendem Text (doc-17 D5.1) nach der Abfolge „erst hören, dann lesen“: Wer zuerst ohne Schriftbild zuhört, muss die Wörter im Redefluss erkennen. Danach liest er den Text und sieht, was er verstanden hat. Wie „Lesen“ ändert das keinen Lernstand (I1).

- **Einstieg:** „Erst hören“ steht an jeder Geschichte im Archiv und oben in der offenen Geschichte, neben „Ganze Geschichte vorlesen“. Aus dem Archiv öffnet die Geschichte gleich verdeckt. Eine neue Geschichte erscheint wie bisher lesbar (I3.1); wer sie erst hören will, wählt dort „Erst hören“.
- **Hören:** Der Text ist verdeckt, die App zeigt nur „Satz n von m“. Beim Start spielt sie den ersten Satz. „Zurück“ und „Weiter“ springen zum vorigen und nächsten Satz und spielen ihn sofort, „Nochmal“ wiederholt ihn. Weiter geht es nur auf Wunsch, nichts läuft von selbst durch.
- **Langsamer:** Ein Schalter spricht die folgenden Sätze langsamer (`SpeechRate.SLOW`, 0,7-fache Geschwindigkeit der Stimme). Er gilt nur beim Hören; nach dem Aufdecken liest die App in normalem Tempo vor.
- **Aufdecken:** „Text aufdecken“ ist jederzeit möglich, danach gilt die normale Leseansicht mit Antippen, Übersetzung und Vorlesen (I3.3). Wer will, kann erneut „Erst hören“ wählen.
- **Fragen:** Die Verständnisfragen (I3.4) stehen schon unter der Höransicht und lassen sich vor dem Aufdecken beantworten; die Antwort bleibt nach dem Aufdecken stehen.
- **Ohne Stimme:** Kann keine Stimme sprechen (`SpeechAvailability.canSpeak`), bietet die App „Erst hören“ nicht an. Die Liste sagt kurz: „„Erst hören“ gibt es nur mit einer Stimme für Spanisch.“ In der offenen Geschichte erklärt der übliche Hinweis zur Sprachausgabe den Grund.
- **Ohne Ton (doc-4 R2):** verhindert nur, dass der erste Satz beim Start von selbst spielt. Die Knöpfe spielen weiter, weil der Lernende sie selbst antippt.
- **Lesedaten (I11.2):** Die Öffnung hält fest, ob „Erst hören“ gewählt wurde, und beim ersten Aufdecken, nach wie vielen verschiedenen gehörten Sätzen. Übersprungene Sätze zählen nicht. Ein Satz, der beim Hören spielt, zählt nicht als Vorlese-Aufruf.
- **Umsetzung:** Der Zustand des Hörens ist `ListeningProgress` in `core.learner`, das Tempo ein Parameter von `SpeechOutput.speak` in `core.audio`, die Oberfläche `ListeningPanel` in `core.ui.reading`, die „Text lesen“ mitnutzt (doc-15 T4.4). Die Lerner-DB hat dafür ab Version 13 zwei Spalten in `story_reading`.

## I4 – Zeitpunkt der Erzeugung und Haltbarkeit

### I4.1 Lückensätze: vorab im Hintergrund, nie warten

- Lückensätze werden **vorab im Hintergrund** erzeugt (Entscheidung des Entwicklers): nach jedem Sitzungsende und beim Öffnen der App, wenn am selben Lerntag noch keine Erzeugung gelungen ist. Die Erzeugung läuft nur mit Netz und nur, wenn ein Key gesetzt ist (Android-WorkManager mit Netz-Bedingung oder Gleichwertiges).
- Eine Anfrage erzeugt Sätze für bis zu 10 Lerngegenstände (`aiSentenceItemsPerRequest`) mit je 2 Sätzen (`aiSentencesPerItemPerRequest`). Je Anlass höchstens eine Anfrage, am Tag höchstens 3 Anfragen im Hintergrund (`aiMaxBackgroundRequestsPerDay`). Die Hintergrundanfragen zählen zu den 20 Anfragen für Lerninhalte einschließlich Geschichten, Foto-Lektionen und Verbindungstests (doc-3 E16).
- **Die Sitzung wartet nie** auf eine Anfrage. Sie nimmt nur, was schon geprüft im Satzvorrat liegt. Eine Anfrage, die während einer Sitzung fertig wird, ergänzt den Vorrat für die folgenden Übungen.

### I4.2 Welche Lerngegenstände Sätze bekommen

Kandidaten sind Lerngegenstände, die in den nächsten 2 Lerntagen fällig werden (`aiSentenceLookaheadDays`) und deren nächste Übung auf einer Lückenstufe liegt oder nach einer richtigen Antwort dort läge, also Einträge auf Stufe 3 oder 4 mit Endstufe 4 und Einheiten eine Stufe unter oder auf ihrer Lückenstufe. Dazu kommt die zuletzt freigeschaltete Einheit.

Pausierte und gesperrte Wörter (doc-4 R5.1, SG-75) sind keine Kandidaten, weil das Training sie nicht zeigt.

Davon bekommen Sätze nur solche mit dünnem Vorrat: weniger als 3 sichtbare Sätze aus Lexikon und Satzvorrat zusammen (`aiSentencePoolMin`) und noch Platz bis `aiSentencesMaxPerItem`. Reihenfolge: zuerst die mit dem kleinsten Vorrat, dann die früher fälligen.

### I4.3 Haltbarkeit

- **Lückensätze** bleiben im Satzvorrat (I2.4) und werden vor jeder Anzeige erneut geprüft (I7.6).
- **Geschichten** entstehen beim Öffnen und kommen ins Archiv (I3.5).
- Inhalte überleben keine Neuinstallation und keinen Gerätewechsel (I12). Der Satzvorrat füllt sich danach von selbst wieder.

### I4.4 Umsetzung (SG-78)

Die Erzeugung liegt in `core.data.content` (`GapSentenceGenerator`), die Auswahl der Kandidaten in `core.session` (`GapSentenceCandidates`, Werte in `AiGenerationRules`). Was der Text oben offenlässt, ist so umgesetzt:

- **Auslöser:** App-Start und Sitzungsende melden sich über `AiContentTrigger`. WorkManager startet die Erzeugung nur mit Netz und hält höchstens einen wartenden Lauf; ein weiterer Anlass in der Zwischenzeit fügt nichts hinzu.
- **Grenzen:** Gezählt werden die Lückensatz-Anfragen des Lerntags aus dem Anfrageprotokoll mit Anlass App-Start oder Sitzungsende, gelungene wie fehlgeschlagene. Beim App-Start entfällt die Erzeugung, wenn am selben Lerntag schon eine gelungen ist. Ohne Key oder mit abgelehntem Key wird nichts geladen und nichts gesendet.
- **Fällig in den nächsten 2 Lerntagen:** fällig bis zum Ende des Lerntags, der 2 Lerntage nach dem heutigen liegt, Überfälliges eingeschlossen.
- **Lückenstufe einer Einheit:** Stufe 3 bei Form und Kongruenz (Kandidat ab Stufe 2), jede Stufe bei Kontrast, keine bei Satzbau (doc-11 G9.1). Die zuletzt freigeschaltete Einheit zählt nur, wenn ihre Leiter eine Lücke hat; ist sie eine Satzbau-Einheit, kommt keine Einheit dazu.
- **Sichtbare Sätze:** bei Einträgen die sichtbaren Lückensätze der Wortleiter (doc-11 G11.2), bei Einheiten ihre eigenen Sätze mit Markierung, die in ihren Übungen sichtbar sind, jeweils plus Satzvorrat. Je Gegenstand nimmt eine Anfrage höchstens `aiSentencesPerItemPerRequest` geprüfte Sätze an und nur so viele, wie bis `aiSentencesMaxPerItem` Platz ist. Überzählige stehen mit dem Grund `NO_ROOM` im Anfrageprotokoll.
- **Zielgegenstand Einheit (I5):** Mitgesendet werden die Formen von höchstens 12 bekannten Wörtern ab Stufe 2 in den Zellen der Einheit. Bei Kontrast-Einheiten sind es die freigeschalteten Zellen, die eine Voraussetzung der Einheit oder deren Voraussetzung brauchen.
- **Klasse „Hinweis“ (I5):** Das Sprachmodul nennt die strengen Einheiten (`LanguageModule.isStrictUnit`, wie im Prüfwerkzeug, doc-11 G12.2). Kontrast-Einheiten gelten immer als „Hinweis“.
- **Fake:** Im Debug-Build baut der Fake die Lückensätze aus der Anfrage, damit der Satzvorrat im Emulator gefüllt wird (kein gutes Spanisch, aber prüfbar).

## I5 – Daten für die Erzeugung

In eine Anfrage geht nur, was für die Erzeugung nötig ist (doc-3 E16, „Welche Daten an den Dienst gehen“):

| Daten | Lückensätze | Geschichte |
|---|---|---|
| Arbeitsanweisung mit Format (I6) und Regeln | ja | ja |
| **Zielgegenstände:** Eintrags-ID, Lemma, Wortart, Genus, deutsche Hauptbedeutung; bei Einheiten Einheiten-ID, Name, Kurzregel der Karte und die Formen bekannter Wörter in den Zellen der Einheit | ja | Zielwörter (I3.2) |
| **Bekannter Wortschatz:** Lemmata bekannter Einträge, höchstens 400 (`aiMaxVocabularyWords`), Zielgegenstände immer, sonst die mit dem besten Häufigkeitsrang | ja | ja |
| **Freigeschaltete Einheiten:** IDs und Namen, bei Einheiten der Klasse „Hinweis“ (doc-11 G12.2) zusätzlich die Kurzregel, weil dort die Prüfung schwächer ist | ja | ja |
| vorhandene Sätze des Zielgegenstands, damit keine Dubletten entstehen | ja | – |
| Titel der letzten 5 Geschichten | – | ja |

Nicht gesendet werden Lernstufen einzelner Einträge, FSRS-Daten, Antworten, Namen oder Geräte- und Nutzerkennungen. Für Lückensätze gelten die Tabellenfelder auch für eigene spanische Wörter im Training oder mit Status „sitzt“ (SG-88, doc-3 E20). Die App sendet sie bei eingerichtetem Key automatisch. Als Ziel kommen Eintrags-ID, Grundform, Wortart, Genus, deutsche Hauptbedeutung und sichtbare Beispielsätze infrage. Für Einheiten kommen passende Formen infrage. Hinweise und weitere Bedeutungen bleiben lokal. Im Wortschatz folgen eigene Wörter ohne Häufigkeitsrang nach den rangierten Einträgen, Zielwörter haben weiter Vorrang. Geschichten erhalten eigene Wörter im Training oder mit Status „sitzt“ nur als Lemma im bekannten Wortschatz, nicht als Zielwörter (Entscheidung des Entwicklers, SG-89, doc-3 E20); auch hier sendet die App sie bei eingerichtetem Key automatisch.

Die Endstufe eigener Wörter richtet sich weiter nach doc-4 R2. Erst beim Prüfen der erzeugten Lückensätze und Geschichten nach I7.3 zählen auch eigene Wörter mit ihren Alternativen und freigeschalteten Formen.

Die Arbeitsanweisungen liegen versioniert in der App (Asset), nicht im Code verstreut. Ihre Version (`aiPromptVersion`) wird mit jeder Anfrage protokolliert (I11.3). Version 2 (SG-105) ändert nur die Arbeitsanweisung der Eingabehilfe für eigene Wörter (doc-3 E20); die Texte der Lückensätze und Geschichten sind unverändert übernommen, `aiFormatVersion` bleibt für sie 1. Sprachspezifisches (Beispiele, Hinweise zur Sprache) kommt aus dem Sprachmodul oder dem Asset der Sprache, damit der Kern sprachunabhängig bleibt (doc-2 Abschnitt 7).

## I6 – Ausgabeformat

Das LLM antwortet mit JSON nach einem festen Schema. Die Anfrage verlangt strukturierte Ausgabe nach diesem Schema, wenn die API das anbietet. Jede Antwort trägt `formatVersion` (`aiFormatVersion`, Start 1). Sätze markieren die Lücke wie im Lexikon mit `[[…]]` (doc-7 F6).

**Lückensätze:**

```json
{
  "formatVersion": 1,
  "items": [
    {
      "target": { "kind": "entry", "id": "es-casa" },
      "sentences": [
        {
          "text": "Mi [[casa]] es pequeña.",
          "translation": "Mein Haus ist klein.",
          "otherForms": [],
          "units": ["es.satz.aussage", "es.det.possessiv"]
        }
      ]
    },
    {
      "target": { "kind": "unit", "id": "es.indef.regular" },
      "sentences": [
        {
          "text": "Ayer [[hablé]] con Ana.",
          "translation": "Gestern habe ich mit Ana gesprochen.",
          "otherForms": [],
          "contrastForm": null,
          "units": ["es.satz.aussage", "es.indef.regular"]
        }
      ]
    }
  ]
}
```

**Geschichte:**

```json
{
  "formatVersion": 1,
  "title": "Im Café",
  "sentences": [
    { "text": "Ana entra en un café.", "translation": "Ana geht in ein Café." }
  ],
  "units": ["es.satz.aussage", "es.nomen.genus-artikel"],
  "names": ["Ana"],
  "glossary": [
    { "form": "camarero", "lemma": "camarero", "meaning": "der Kellner" }
  ],
  "questions": [
    {
      "question": "Wo ist Ana?",
      "options": ["im Café", "zu Hause", "im Bus", "im Park"],
      "correct": 0
    }
  ]
}
```

Die Beispiele zeigen das Format, keine echten IDs. Das genaue Schema legt die Umsetzung fest und testet es mit dem Fake aus SG-74.

Festgelegt mit SG-77: Ein Lückensatz darf wie die Geschichte eine Liste `names` mit Eigennamen tragen (optional, sonst leer), damit *Ana* im Satz nicht als unbekanntes Wort zählt (I7.2). `otherForms`, `names` und `glossary` dürfen fehlen; `units` ist Pflicht.

Umgesetzt mit SG-78: Das JSON-Schema der Lückensätze liegt als Asset `ai/v1/gap-sentences.schema.json` neben der Arbeitsanweisung. Für die strukturierte Ausgabe der API sind dort alle Felder Pflicht, damit kein Wert verloren geht; `names` und `otherForms` dürfen leer sein, `contrastForm` darf `null` sein. Die Prüfung (I7.1) nimmt fehlende optionale Felder weiterhin an.

## I7 – Automatische Prüfung

Jeder Inhalt wird geprüft, bevor er gespeichert wird. Fällt ein Teil durch, wird nur dieser Teil verworfen: ein einzelner Satz bzw. die ganze Geschichte. Der Grund kommt ins Anfrageprotokoll (I11.3). Die Prüfung ist Fachlogik ohne Android-Abhängigkeit und wird mit JVM-Unit-Tests abgedeckt.

### I7.1 Schema

- JSON gültig, `formatVersion` bekannt, Pflichtfelder vorhanden und nicht leer, Längen in den Grenzen (I3.2, I3.4). Eine Antwort, die als Ganzes nicht passt, wird komplett verworfen.
- Der Zielgegenstand ist einer der angefragten, die Eintrags- bzw. Einheiten-ID steht im Lexikon und ist nicht veraltet.
- Jeder Lückensatz hat genau eine Markierung (doc-7 F6), die kürzer ist als der Satz, und eine Übersetzung.
- Jede Verständnisfrage hat 4 verschiedene Optionen und einen gültigen Index `correct`.

### I7.2 Zerlegung

Das Sprachmodul zerlegt den Text in Wörter (wie für die Kacheln des Satzpuzzles, doc-11 G18.1): Satzzeichen ab, Großschreibung am Satzanfang ignoriert, Normalisierung nach doc-4 R6.1. Zahlen in Ziffern und die Eigennamen aus `names` zählen nicht als Wörter. Ein Eigenname, der zugleich Lemma oder Form eines Eintrags ist, zählt als Wort.

### I7.3 Formabgleich: Wörter und Grammatik

Statt die Gegenprüfung des Werkzeugs (doc-11 G12) nach Kotlin zu übertragen, gleicht der Kern jedes Wort mit dem Lexikon ab (Entscheidung des Entwicklers; beantwortet die offene Frage aus doc-11 G6). Er braucht dafür nur Daten, die die Lexikon-DB schon hat: Lemmata, Alternativen, Formtabellen mit Einheiten je Zelle und die Formen fester Wendungen.

1. **Wendungen zuerst:** Folgen Wörter einer bekannten festen Wendung in einer Form, die das Lexikon für sie kennt (Lemma oder markierte Form ihrer Beispielsätze), zählen sie zusammen als ein bekanntes Wort, ohne Einheiten (doc-11 G11.3).
2. **Längste Form:** Sonst sucht der Abgleich die längste Folge von Wörtern, die einer Form aus einer Formtabelle entspricht (*he hablado*, *me ducho*), dann einzelne Formen, Lemmata und Alternativen.
3. **Bekannt** ist ein Wort, wenn mindestens eine seiner Lesarten zu einem bekannten Eintrag gehört und alle Einheiten der Zelle freigeschaltet sind. Ein Lemma ohne Formtabelle oder eine Alternative gilt ohne Einheiten. Hat ein Wort mehrere Lesarten (*hablamos* als Präsens oder Indefinido), genügt eine passende.
4. **Nicht bekannt** ist ein Wort, wenn es im Lexikon fehlt, zu einem unbekannten Eintrag gehört oder nur in Zellen mit nicht freigeschalteten Einheiten vorkommt.
5. **Einheitenliste:** Alle Einheiten in `units` müssen freigeschaltet sein (Sichtbarkeitsregel doc-11 G11.2, `SentenceVisibility`), und die Liste darf nicht leer sein. Gespeichert wird `units` vereinigt mit den Einheiten der eindeutig erkannten Zellen, damit die spätere Sichtbarkeitsprüfung auch Einheiten kennt, die das LLM vergessen hat.

**Schwellen:**

| Inhalt | Regel |
|---|---|
| Lückensatz | Alle Wörter außer der markierten Stelle sind bekannt. Kein Glossar. |
| Geschichte | Mindestens 95 % der Wörter sind bekannt (`storyMinKnownShare`), höchstens 3 verschiedene Wörter nicht (`storyMaxUnknownWords`). Jedes nicht bekannte Wort steht im Glossar mit Lemma und Bedeutung. Steht es im Lexikon und kommt nur in Zellen mit gesperrten Einheiten vor, wird die Geschichte verworfen: Das Glossar erklärt Wörter, keine Grammatik. |

**Was der Formabgleich nicht leistet:** Muster ohne eigene Form, vor allem Pronomen, Nebensätze, Satzstellung und *ser/estar* (die Klasse „Hinweis“ aus doc-11 G12.2), erkennt er nicht sicher. Dafür stehen die Kurzregeln in der Anfrage (I5), die Einheitenliste des LLM (Punkt 5) und das Melden (I8). Die Probe in doc-3 E16 zeigt genau diesen Fall (Objektpronomen); das Melden-Protokoll zeigt, ob das in der Praxis reicht.

**Begründung:** Eine zweite Gegenprüfung in Kotlin müsste mit dem Werkzeug synchron bleiben und wäre sprachspezifisch. Der Formabgleich ist sprachunabhängig, nutzt fertige Lexikon-Daten und prüft streng genau das, was am häufigsten schiefgeht: Formen aus nicht freigeschalteten Einheiten und unbekannte Wörter (Entscheidung des Entwicklers).

### I7.4 Zielform und akzeptierte Antworten (Lückensätze)

- **Wortleiter:** Die markierte Form ist Lemma, Alternative oder eine Form aus der Formtabelle des Zieleintrags mit freigeschalteten Einheiten; bei Verben nur Infinitiv (I2.1).
- **Einheit:** Die markierte Form ist eine Zelle der Einheit eines Worts ab Stufe 2 (`unitKnownWordMinStage`, doc-11 G13.2), deren übrige Einheiten freigeschaltet sind (doc-11 G9.3).
- **Weitere passende Formen** (`otherForms`) werden nur übernommen, wenn sie Formen desselben Eintrags sind (Formtabelle, Lemma oder Alternative). Andere werden gestrichen, der Satz bleibt. So kann das LLM keine falsche Antwort als richtig einschleusen.
- **Gegenform** (Kontrast) hat einen anderen Text als die markierte Form und ist eine andere Zelle desselben Worts aus einer freigeschalteten Einheit oder dieselbe Zelle eines anderen Worts ab Stufe 2, sonst wird der Satz verworfen. Ein anderes Wort gilt nur, wenn die beiden Wörter zu verschiedenen Voraussetzungen der Kontrast-Einheit gehören (*es* von *ser* gegen *está* von *estar*; Entscheidung des Entwicklers vom 22.12.2026, SG-78).
- Der Satz unterscheidet sich nach Normalisierung von allen Sätzen desselben Lerngegenstands.

### I7.5 Zielwörter (Geschichte)

Mindestens `storyMinTargetWordsUsed` der Zielwörter kommen in einer bekannten Form vor (I3.2).

### I7.6 Erneute Prüfung vor jeder Anzeige

Vor jeder Anzeige prüft die App einen KI-Satz erneut nach I7.3 und I7.4 mit dem dann aktuellen Lexikon und Lernstand. Der Abgleich ist schnell genug für die Übung. Fällt der Satz durch, weil das Lexikon sich geändert hat (Eintrag oder Einheit fehlt, Form oder Zelle anders), wird er gelöscht. Ist nur ein Wort nicht mehr bekannt, bleibt er im Vorrat und wird nur jetzt übersprungen. Geschichten im Archiv werden nicht erneut geprüft (I3.5).

### I7.7 Umsetzung (SG-77)

Die Prüfung liegt in `core.learner` (`AiContentChecker`, `FormIndex`, `FormMatcher`, Werte in `AiContentRules`, Gründe in `AiRejectReason`). Was der Text oben offenlässt, ist so umgesetzt:

- **Wendungen:** Nur bekannte Wendungen zählen in Schritt 1 als ein Wort. Die Wörter einer unbekannten Wendung werden einzeln abgeglichen.
- **Eindeutig erkannte Zelle:** Ergänzt werden die Einheiten, die alle passenden Lesarten eines Worts gemeinsam haben. Bei *hablamos* mit Präsens und Indefinido freigeschaltet kommt also keine Einheit dazu.
- **Gesperrt oder unbekannt:** Ein Wort gilt als gesperrt, wenn alle seine Lesarten Zellen mit gesperrten Einheiten sind. Hat es auch eine Lesart ohne gesperrte Einheiten, die nur zu einem unbekannten Eintrag gehört, gilt es als unbekannt und kann im Glossar einer Geschichte stehen.
- **Kontrast:** Kontrast-Einheiten haben keine eigenen Zellen (doc-11 G9.1). Die markierte Form ist dort eine freigeschaltete Zelle eines Worts ab Stufe 2, die Gegenform eine andere freigeschaltete Zelle desselben Worts oder dieselbe freigeschaltete Zelle eines anderen Worts ab Stufe 2 (SG-78). Für das andere Wort zählt, welche Voraussetzungen der Kontrast-Einheit seine Zellen brauchen: Die beiden Mengen dürfen nicht leer sein und keine Einheit teilen. Bei `es.verb.ser-estar-adj` braucht *ser* `es.verb.ser` und *estar* `es.verb.estar`, also gilt *está* als Gegenform zu *es*, auch *estaba* zu *era*. Beim Zeitkontrast `es.indef.perf-kontrast` brauchen *desayunar* und *hablar* dieselbe Voraussetzung, also ist *hablé* keine Gegenform zu *desayuné*. Die Ziel-Einheit kommt immer in die gespeicherte Einheitenliste.
- **Weitere passende Formen bei Einheiten:** Bei Form- und Kongruenz-Einheiten zählen in `otherForms` nur Zellen desselben Worts, die zur Ziel-Einheit gehören (Entscheidung des Entwicklers vom 22.12.2026). So gilt beim Ziel Indefinido *hablo* nicht als richtig. Bei Kontrast und auf der Wortleiter bleibt es bei jeder Form desselben Eintrags; die Gegenform zählt nie als richtig.
- **Zielwörter:** Werden weniger als `storyMinTargetWordsUsed` Zielwörter angefragt, müssen alle vorkommen.
- **Ablehnungsgründe:** `SCHEMA`, `UNKNOWN_TARGET`, `UNKNOWN_UNIT`, `LOCKED_UNIT`, `UNKNOWN_WORD`, `TOO_MANY_UNKNOWN_WORDS`, `GLOSSARY_MISSING`, `TARGET_FORM`, `CONTRAST_FORM`, `DUPLICATE`, `TARGET_WORDS_MISSING`; dazu `NO_ROOM` für geprüfte Sätze über die Zahl je Gegenstand hinaus (SG-78, I4.4), keine Prüfung von I7. Ein Lückensatz bekommt einen Grund (den ersten, der zutrifft), eine Geschichte alle zutreffenden.
- **Löschen oder überspringen (I7.6):** Gelöscht wird, wenn das Lexikon entscheidet: Zielgegenstand oder Einheit fehlt, ein Wort fehlt im Lexikon, die markierte Form oder die Gegenform passt nicht mehr, ein Wort steht nur noch in gesperrten Zellen (freigeschaltete Einheiten bleiben freigeschaltet, also hat sich die Zelle geändert) oder der Satz steht jetzt als Dublette im Lexikon. Übersprungen wird, wenn der Lernstand entscheidet: ein Wort gehört zu einem Eintrag, der nicht mehr bekannt ist, das Wort einer Einheit liegt unter Stufe 2 oder eine Einheit der Liste ist nicht freigeschaltet.

## I8 – Melden und Zurücknehmen

### I8.1 Lückensatz melden

- „Satz melden“ steht **nur auf der Ergebnisanzeige direkt nach der Antwort** zu einem KI-Satz (Entscheidung des Entwicklers). Optional wählt Person A einen Grund: „Spanisch falsch“, „Übersetzung falsch“, „Lösung falsch“, „unbekannte Grammatik“, „Sonstiges“.
- Die App **nimmt die Bewertung zurück** (Entscheidung des Entwicklers): Sie stellt den Lernstand des Lerngegenstands von vor der Antwort wieder her (Stufe, FSRS-Stand, Status und bei Einheiten „angekommen am“, doc-11 G8) und streicht eine dadurch eingeplante Wiederholung in der Sitzung (doc-8 S5). Den Stand von vorher hält die App dafür bis zur nächsten Übung im Speicher. Wird die App auf der Ergebnisanzeige beendet, ist die Zurücknahme nicht mehr möglich.
- Die Antwort bleibt im Antwortprotokoll, das nur angehängt wird. Die Meldung verweist auf sie (I11.1). Zurückgenommene Antworten zählen nicht für Trefferquote (doc-8 S4.1), Zusammenfassung (doc-8 S6), Anpassung des Reglers und die spätere Optimierung der FSRS-Parameter (doc-3 E10).
- Der Satz wird aus dem Satzvorrat gelöscht und nie wieder gezeigt.
- Die Sitzung geht mit der nächsten geplanten Übung weiter. Der Lerngegenstand bekommt in dieser Sitzung keinen Ersatz.

### I8.2 Warum nur direkt nach der Antwort

Nur bis zur nächsten Übung ist sicher, dass keine weitere Antwort zum selben Lerngegenstand auf dem Stand aufbaut. Spätere Meldungen bräuchten ein Nachrechnen aller folgenden Antworten (Entscheidung des Entwicklers).

### I8.3 Geschichte melden

„Geschichte melden“ steht in der Geschichte, mit denselben Gründen. Die Geschichte verschwindet aus dem Archiv. Es gibt nichts zurückzunehmen.

### I8.4 Meldungen auswerten

Meldungen liegen in der Lerner-DB mit dem vollständigen Inhalt als Text (I11.1), weil der Satzvorrat sie nicht mehr enthält. Sie gehen mit dem Backup (doc-3 E9) und dienen dem Entwickler zum Verbessern der Arbeitsanweisung und der Prüfregeln. Eine Ansicht dafür in der App ist nicht Teil des ersten Ausbaus.

## I9 – Rückfall

| Lage | Lückensätze | Geschichte |
|---|---|---|
| kein Key oder Key abgelehnt (401) | keine Erzeugung; vorhandener Satzvorrat wird weiter genutzt | „Neue Geschichte“ deaktiviert mit Hinweis |
| kein Netz | Erzeugung wartet auf Netz (Hintergrund) | deaktiviert mit Hinweis |
| Zeitüberschreitung (30 s, `aiRequestTimeoutSeconds`), Serverfehler, Ratenlimit (429) | Anfrage verworfen, nächster Anlass versucht es neu, kein sofortiger Neuversuch | Hinweis mit „Nochmal versuchen“ |
| ungültiges JSON oder Schema | Anfrage verworfen | wie Prüfung durchgefallen (I3.1) |
| Tageslimit erreicht (doc-3 E16) | keine weitere Erzeugung an diesem Lerntag | deaktiviert mit Hinweis |
| Satz fällt bei der Prüfung durch | nur dieser Satz entfällt | – |

- **Das Training ist davon nie betroffen.** Gibt es keinen KI-Satz, wählt die App unter den Lexikon-Sätzen bzw. nimmt die Ersatzübung (doc-4 R2, doc-11 G9.2) wie heute.
- Fehler erscheinen nicht als Meldung im Training. Nur der Zustand des Keys (gesetzt, fehlt, abgelehnt) steht in den Einstellungen (doc-3 E16).
- Jede gesendete Anfrage zählt gegen das jeweilige Tageslimit, auch eine fehlgeschlagene.

## I10 – Einbau in Sitzung, Zeitbudget und Lernstand

- **Sitzungsplanung (doc-8):** KI-Sätze sind eine weitere Quelle für Sätze auf Lückenstufen und ändern weder Auswahl noch Reihenfolge noch Dosierung. Geändert wird nur die Trefferquote (doc-8 S4.1): zurückgenommene Antworten zählen nicht. Deshalb steigt `sessionRulesVersion` mit SG-79 (doc-8 S9).
- **Zeitbudget (doc-8 S1):** Ein KI-Lückensatz hat die geschätzte Dauer jeder Tipp- bzw. Auswahlübung. Die Geschichte liegt außerhalb der Sitzung und braucht kein Budget.
- **Lernstand und FSRS (doc-4, doc-11 G14.1):** Eine Antwort auf einen KI-Satz wirkt genau wie eine Antwort auf einen Satz aus dem Lexikon bzw. einen Satz je Einheit, außer sie wird zurückgenommen (I8.1). Geschichte, Antippen und Verständnisfragen ändern keinen Lernstand.
- **Trefferquote (doc-8 S4.1):** Antworten auf KI-Sätze sind auswertbar wie andere, zurückgenommene nicht.
- **Zusammenfassung (doc-8 S6):** keine eigene Zeile für KI-Sätze. Zurückgenommene Antworten zählen nicht.
- **`rulesVersion`** (doc-4 R11) steigt mit der Umsetzung auf 4, weil das Antwortprotokoll eine neue Satzquelle und die Zurücknahme kennt.

## I11 – Antwortprotokoll und Daten zum Nachjustieren

Alles in der Lerner-DB, nur angehängt, mit echter Migration. Einziger Zustand außerhalb der Protokolle ist der Zeitpunkt, zu dem „Lesen“ freigeschaltet wurde (I3.6).

### I11.1 Antworten und Meldungen

- **Antwortprotokoll** (doc-4 R12, doc-11 G14.5) zusätzlich: neue Satzquelle `AI_SENTENCE` (doc-11 G14.5: Herkunft des Satzes), die ID des KI-Inhalts und die ID der Anfrage, aus der er stammt.
- **Meldungen:** Zeitpunkt, Art (Satz oder Geschichte), ID des Inhalts und der Anfrage, vollständiger Inhalt als JSON, Lerngegenstand, Grund (optional), bei zurückgenommener Bewertung die ID der Antwort.

### I11.2 Lesedaten

Je geöffneter Geschichte: ID der Geschichte und der Anfrage, Zeitpunkt, aktive Lesezeit, ob bis zum Ende gescrollt, Zahl der eingeblendeten Übersetzungen und der Vorlese-Aufrufe, ob erst gehört wurde und nach wie vielen gehörten Sätzen aufgedeckt (I3.8). Je angetipptem Wort: Form, Eintrags-ID (falls im Lexikon oder ein eigenes Wort, SG-89) und ob es ein Zielwort oder ein Glossar-Wort war. Je beantworteter Verständnisfrage: Index, gewählte Option, richtig oder falsch, Antwortzeit.

### I11.3 Anfrageprotokoll

Je Anfrage: Zeitpunkt, Art (Lückensätze, Geschichte), Anlass (Sitzungsende, App-Start, auf Wunsch, automatischer Neuversuch), Modell und effort, `aiPromptVersion`, `aiFormatVersion`, Tokens ein und aus, Dauer, Ergebnis (gelungen, kein Netz, Zeitüberschreitung, 401, 429, Serverfehler, ungültiges Format), Zahl der gelieferten und der angenommenen Inhalte und die Gründe der Ablehnungen nach I7 (z. B. `SCHEMA`, `UNKNOWN_WORD`, `LOCKED_UNIT`, `TARGET_FORM`, `TARGET_WORDS_MISSING`, `DUPLICATE`).

Umsetzung (SG-78): Tabellen `ai_request` und `ai_rejection` der Lerner-DB (Version 6). Protokolliert werden nur Anfragen, die gesendet wurden; ohne Key oder mit erreichtem Tageslimit gibt es keinen Eintrag. Je abgelehntem Lückensatz stehen Grund, Zielgegenstand und Satztext im Protokoll, damit die Arbeitsanweisung nachjustiert werden kann. Eine Antwort, die als Ganzes nicht ins Schema passt, hat das Ergebnis „ungültiges Format“. Sätze mit dem Grund `NO_ROOM` sind geprüft und nur überzählig; für die Annahmequote der Arbeitsanweisung werden sie herausgerechnet.

Die Eingabehilfe für eigene Wörter (SG-86, doc-3 E20) protokolliert ihre Anfragen als eigene Art mit dem Anlass „auf Wunsch“. Gezählt werden die gelieferten und übernehmbaren Felder, die Ablehnungsgründe stehen ohne Text im Protokoll, weil die Lerner-DB keine Wortinhalte enthält. Dazu kommen die Gründe `FIELD_MISMATCH` (Feld passt nicht zur Wortart, zur Anfrage oder zu den Pflichtangaben) und `WRONG_LANGUAGE` (spanisches Feld nicht spanisch, deutsches nicht deutsch).

Typische Auswertungen: Annahmequote je Art und Ablehnungsgrund (taugt die Arbeitsanweisung?), Meldungen je Grund (taugt der Formabgleich?), Fehlerquote auf KI-Sätzen gegen Lexikon-Sätze bei gleicher Stufe, angetippte Zielwörter gegen ihre spätere Fehlerquote (taugt Antippen als Signal?), Kosten je Monat aus den Tokens.

## I12 – Ablage: Inhalts-DB

- Satzvorrat und Archiv der Geschichten liegen in einer **eigenen Room-Datenbank**, der Inhalts-DB (Entscheidung des Entwicklers). Umgesetzt mit SG-78 als `content.db`; durch `personal.db` (SG-83) ist sie die vierte Datenbank der App. Sie ist ein Zwischenspeicher: nicht im Backup (doc-3 E9), bei Schemaänderungen darf sie verworfen und neu angelegt werden. Ihre Inhalte werden dann neu erzeugt.
- Verbunden ist sie mit Lexikon und Lerner-DB nur über stabile IDs (Eintrags-IDs, Einheiten-IDs, IDs der Inhalte und Anfragen). Sie speichert keine Lexikon-Inhalte außer dem erzeugten Text selbst.
- Die Lerner-DB bekommt nur Protokolle, Meldungen und den Zeitpunkt der Freischaltung von „Lesen“ (I11, I3.6), keine Inhalte zum Anzeigen. Ihre Regeln bleiben: nur echte Migrationen, keine Lexikon-Inhalte.
- CLAUDE.md und doc-3 (E5, E6, E7, E9) werden mit der Umsetzung angepasst, nicht vorher (wie bei E16).

**Begründung:** Der Satzvorrat ist wertvoll, aber jederzeit ersetzbar. Als Zwischenspeicher braucht er keine Migrationen und belastet die Lerner-DB nicht, deren Daten unersetzlich sind. Was zum Nachjustieren gebraucht wird, steht trotzdem gesichert in der Lerner-DB (Entscheidung des Entwicklers).

## I13 – Konfiguration

Die Werte liegen als benannte Konfiguration vor: Prüfung und Auswahl in `core.learner`, Erzeugung in der Schicht, die die Anfragen plant (I14). Modell und effort sind Einstellungen der Implementierung hinter `core.ai` (doc-3 E16).

| Name | Startwert | Regel |
|---|---|---|
| `aiFormatVersion` | 1 | I6 |
| `aiPromptVersion` | 1 | I5, I11.3 |
| `aiRequestTimeoutSeconds` | 30 | I9 |
| `aiMaxBackgroundRequestsPerDay` | 3 | I4.1 |
| `aiSentenceItemsPerRequest` | 10 | I4.1 |
| `aiSentencesPerItemPerRequest` | 2 | I4.1 |
| `aiSentenceLookaheadDays` | 2 | I4.2 |
| `aiSentencePoolMin` | 3 | I4.2 |
| `aiSentencesMaxPerItem` | 6 | I2.4, I4.2 |
| `aiMaxVocabularyWords` | 400 | I5 |
| `storyMinKnownWords` | 150 | I3.6 |
| `storyMinSentences` | 6 | I3.2 |
| `storyMaxSentences` | 10 | I3.2 |
| `storyFullMinKnownWords` | 300 | I3.2, I3.6 (ab hier 6 bis 10 Sätze) |
| `storyShortMinSentences` | 4 | I3.2 |
| `storyShortMaxSentences` | 6 | I3.2 |
| `storyTargetWords` | 5 | I3.2 |
| `storyMinTargetWordsUsed` | 3 | I3.2, I7.5 |
| `storyMinKnownShare` | 0,95 | I7.3 |
| `storyMaxUnknownWords` | 3 | I7.3 |
| `storyMinQuestions` | 2 | I3.4 |
| `storyMaxQuestions` | 3 | I3.4 |
| `storyAutoRetries` | 1 | I3.1 |
| `storyArchiveSize` | 20 | I3.5 |

Je Gerät und Lerntag gelten 20 Anfragen für Lerninhalte und Verbindungstests sowie unabhängig davon 100 für eigene Wortvorschläge einschließlich Schnellmodus (doc-3 E16, SG-99).

## I14 – Aufteilung

| Teil | Aufgabe |
|---|---|
| `core.ai` | Schnittstelle und Implementierungen (SG-74): Anfrage für Lückensätze bzw. Geschichte aus fachlichen Eingaben, Antwort als geparstes Ergebnis oder Fehler. Arbeitsanweisungen und Schema. |
| `core.learner` | Prüfung nach I7 (Formabgleich, Schwellen, Zielform), Auswahl der Sätze mit Satzvorrat (I2.3), Zurücknahme einer Bewertung (I8.1). JVM-Unit-Tests. |
| `core.session` | Auswahl der Kandidaten für Lückensätze (I4.2), Zielwörter der Geschichte (I3.2), Streichen der Wiederholung bei Zurücknahme. |
| `core.data` | Inhalts-DB (I12), Protokolle und Meldungen in der Lerner-DB (I11), Hintergrund-Erzeugung. |
| `core.ui` | Bereich „Lesen“, Hinweis und „Satz melden“ in der Ergebnisanzeige. |
| `lang.api`, `lang.es` | Zerlegung in Wörter (vorhanden für das Satzpuzzle), Anzeige der Zellen, sprachspezifische Teile der Arbeitsanweisung, Liste der Einheiten für die Freischaltung von „Lesen“ (I3.6). |

Die Abhängigkeitsregel bleibt (CLAUDE.md): `core` kennt nur `lang.api`.

## I15 – Bewusst nicht im ersten Ausbau

- **Kurze Dialoge** (I1): nach den ersten Wochen mit Geschichten, mit denselben Prüfregeln.
- **KI-Sätze für Satzbau-Einheiten** (Satzauswahl, Satzpuzzle mit falschen Kacheln): falsche Varianten lassen sich mit dem Formabgleich nicht sicher als falsch prüfen.
- **KI-Sätze als Stoff für die Freischaltung** (doc-11 G13.2) und für die Endstufe (doc-4 R2): erst wenn die Meldungen zeigen, dass die Qualität reicht.
- **Antippen als Signal für den Lernstand:** Entscheidung nach Auswertung der Lesedaten (I11.2).
- **Vorbereitete Geschichte im Hintergrund:** nur, wenn die Wartezeit in „Lesen“ stört.
- **Melden von Lexikon-Sätzen** und **Einspruch** „Doch richtig“ (doc-4 R14): eigene Tasks, falls gewünscht.
- **Ansicht der Meldungen in der App** (I8.4).
- **Foto als Quelle** (SG-53): geregelt in doc-13. Die Foto-Lektion liegt wie „Lesen“ außerhalb der Sitzung, nutzt Formabgleich, Satzprüfung, Melden, Anfrageprotokoll und Inhalts-DB aus diesem Dokument und ändert keinen Lernstand.
- **Echte Texte lesen** (SG-97): geregelt in doc-15. Lesetexte aus Foto, Screenshot oder geteiltem Text nutzen Antippen und Vorlesen wie in I3.3, die Inhalts-DB (I12), Anfrageprotokoll, Lesedaten und Melden aus diesem Dokument, liegen außerhalb der Sitzung und ändern keinen Lernstand.

## I16 – Umsetzungs-Tasks (Meilenstein m-2)

Angelegt mit SG-41, Reihenfolge nach Abhängigkeit. SG-78 bis SG-80 bauen auf SG-74 (Anbindung) auf, SG-77 nicht:

1. **SG-77** Prüfung KI-generierter Inhalte im Kern: Formabgleich, Schwellen, Zielform und akzeptierte Antworten, Schema (I7). Reine Fachlogik mit Unit-Tests, ohne SG-74 umsetzbar.
2. **SG-78** Inhalts-DB, Arbeitsanweisungen und Hintergrund-Erzeugung der Lückensätze (I4, I5, I6, I9, I11.3, I12), mit Anpassung von CLAUDE.md und doc-3.
3. **SG-79** KI-Lückensätze in den Übungen, Melden mit Zurücknahme der Bewertung, Antwortprotokoll mit `rulesVersion` 4 (I2, I8.1, I10, I11.1).
4. **SG-80** Bereich „Lesen“ mit Mini-Geschichte, Antippen, Übersetzung, Vorlesen, Verständnisfragen, Archiv und Melden (I3, I8.3, I11.2).
