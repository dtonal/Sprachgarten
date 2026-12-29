---
id: doc-13
title: Sprachgarten – Regeln für Übungen aus Fotos
type: specification
created_date: '2026-12-23T09:08:36Z'
tags:
  - konzept
  - ki
  - lernlogik
---
# Sprachgarten – Regeln für Übungen aus Fotos

*Ergebnis von SG-53 · Grundlage: doc-3 (E7, E9, E16, E20), doc-4 (R5, R6, R7, R9, R14), doc-8 (S4.3), doc-11 (G11.2, G13, G18.1), doc-12 (I3, I5–I12) · Status: entschieden als Startstand (23.12.2026, Entscheidungen des Entwicklers), wird nach den ersten Wochen Nutzung nachjustiert*

<!-- INDEX:BEGIN -->
**Index** (Abschnitte mit Kurzinhalt; bei Widerspruch gilt der Abschnitt; geprüft von `tools/docs/check_index.py`)

- **P1** Ablauf aus Sicht von Person A — Bereich „Foto“: aufnehmen oder wählen, senden, Liste prüfen, Lektion üben
- **P2** Anfrage und Ausgabeformat — Inhalt der Anfrage und der Antwort
  - **P2.1** Was in die Anfrage geht — Arbeitsanweisung, verkleinertes Foto, bekannter Wortschatz, freigeschaltete Einheiten
  - **P2.2** Was die KI liefert — Szene, bis zu 12 Wörter, Texte vom Foto, Sätze
  - **P2.3** Ausgabeformat — JSON nach Schema mit `formatVersion`, Status `ok`, `nothing_found` oder `unsuitable`
- **P3** Zuordnung zum Lexikon und Weg in den Lernzyklus — Prüfung, eigene Zuordnung, Vormerken
  - **P3.1** Prüfung der Antwort — Schema, Wörter, Sätze offline vor jeder Anzeige
  - **P3.2** Zuordnung — App ordnet selbst zu: Form vor Grundform, Lexikon und eigene Wörter
  - **P3.3** Vormerken statt Lernstand — Lektion ändert keinen Lernstand, gefundene Wörter auf die Warteliste
- **P4** Wörter ohne Lexikon-Eintrag — üben, sammeln oder als eigenes Wort übernehmen
  - **P4.1** Einmalig üben — Angaben der KI nur in der Lektion, kein Lernstand
  - **P4.2** Sammeln — Häkchen „Für das Lexikon sammeln“ legt einen Lexikon-Wunsch an
  - **P4.3** Als eigenes Wort übernehmen — Formular aus SG-84 vorbefüllt, Regeln aus doc-3 E20
- **P5** Sammelliste und Weg in die Lexikon-Erweiterung — Lexikon-Wünsche bis in die Rohliste
  - **P5.1** Ablage — Wünsche in `personal.db`, Lerner-DB bleibt ohne Wortinhalte
  - **P5.2** Ansicht — „Lexikon-Wünsche“ unter „Meine Wörter“: löschen, übernehmen, exportieren
  - **P5.3** Export — JSON-Datei über das Teilen-Menü, die App lädt nichts hoch
  - **P5.4** Übernahme in die Rohliste (SG-34) — Datei in der privaten Ablage, Werkzeug prüft und führt zusammen
  - **P5.5** Umsetzung (SG-94) — Normalisierung, Dubletten, Abgleich mit dem Lexikon
- **P6** Fotos ohne Text und Formen, die Person A noch nicht gelernt hat — Umgang mit Bildern und unbekannter Grammatik
  - **P6.1** Fotos mit wenig oder ohne Text — Dinge in der Grundform benennen, Herkunft `image`
  - **P6.2** Texte vom Foto: lesen, nicht bewerten — Übersetzung, Vorlesen und Antippen ohne Bewertung
  - **P6.3** Bewertete Sätze nur mit bekannter Grammatik — Prüfung wie KI-Lückensätze, Wörter der Lektion gelten als bekannt
  - **P6.4** Grammatik-Einheiten — Fotos schalten keine Einheiten frei und üben keine
- **P7** Die Foto-Lektion — Übungen, Reihenfolge, Abbruch, Melden
  - **P7.1** Übungen je Wort — Erkennen, Abrufen, Satz; Ablenker aus der Lektion
  - **P7.2** Reihenfolge — erst alle Erkennen-Übungen, dann gemischt mit Abstand
  - **P7.3** Abbrechen und wiederholen — jederzeit beenden, beim nächsten Öffnen von vorn
  - **P7.4** Melden — Gründe wie bei KI-Lückensätzen, nichts zurückzunehmen
- **P8** Ohne Netz und bei Fehlern — Verhalten ohne Key, ohne Netz, bei Limit und Fehlern
- **P9** Datenschutz — was gesendet wird, was bleibt, Hinweis, Arbeitsanweisung
  - **P9.1** Was an den Anbieter geht — nur das bestätigte Foto, verkleinert und ohne Metadaten
  - **P9.2** Was auf dem Gerät bleibt — Foto wird nach der Verarbeitung gelöscht
  - **P9.3** Hinweis für Person A — Text des einmaligen Hinweises vor dem ersten Foto
  - **P9.4** Arbeitsanweisung — keine Personen beschreiben, keine personenbezogenen Angaben, sonst `unsuitable`
- **P10** Einbau in Sitzung, Zeitbudget und Protokolle — außerhalb der Sitzung, Kontingent und Protokolle
  - **P10.1** Sitzungsplanung und Zeitbudget (doc-8) — kein Budget, zählt nicht für Trefferquote, Regler und Tageslimit
  - **P10.2** Abgleich mit doc-12 — gemeinsames Kontingent von 20 Anfragen je Lerntag
  - **P10.3** Anfrageprotokoll (doc-12 I11.3) — neue Art „Foto-Lektion“ mit Zahlen je Herkunft
  - **P10.4** Protokoll der Lektionen — je Lektion und Wort nur IDs und Entscheidungen, keine Wortinhalte
- **P11** Ablage — Foto im Cache, Lektionen in `content.db` (letzte 20), Wünsche in `personal.db`
- **P12** Konfiguration — Startwerte wie Bildgröße 1568 px, 12 Wörter, Zeitgrenze 45 s
- **P13** Aufteilung — Aufgaben von `core.ai`, `core.learner`, `core.session`, `core.data`, `core.ui`
- **P14** Bewusst nicht im ersten Ausbau — Fotos später verarbeiten, Foto behalten und weitere verworfene Punkte
- **P15** Umsetzungs-Tasks (Meilenstein m-2) — SG-92 bis SG-96
<!-- INDEX:END -->

Person A soll im Alltag auf Spanisch Erlebtes direkt zum Lernstoff machen: Sie fotografiert ein Plakat, eine Speisekarte oder einen Marktstand, und die App stellt per KI eine kurze Lektion daraus zusammen. Dieses Dokument regelt, was dabei anders ist als bei den KI-Inhalten aus doc-12: Die Eingabe kommt von außen, sie ist ein Bild statt des eigenen Wortschatzes, sie enthält unbekannte Wörter und Formen, und Person A löst sie selbst aus, nicht der Sitzungsplaner.

Was doc-12 regelt, gilt weiter, soweit hier nichts anderes steht: Grundsatz aus doc-4 R14 (die KI liefert Übungen mit akzeptierten Antworten, die App prüft und bewertet offline), Anbindung über `core.ai` und `AiService` mit Key und Tageslimit (doc-3 E16), Formabgleich (I7.3), Anfrageprotokoll (I11.3), Inhalts-DB als Zwischenspeicher (I12). **Fotos ergänzen das Training, sie ersetzen es nie.** Ohne Netz, ohne Key oder bei Fehlern läuft das Training unverändert.

Zunächst nur Spanisch. Alle Zahlen sind Startwerte und stehen als benannte Konfiguration in P12.

**Text lesen (SG-97):** Der Bereich „Foto“ bekommt einen zweiten Modus „Text lesen“ für echte Texte aus Foto, Screenshot oder geteiltem Text, mit Übersetzung, Erklärungen und einzeln gewählten Wörtern. Er nutzt Aufnahme, Aufbereitung des Bilds (P9.1), Sperren (P8), Vormerkungen (P3.3), eigene Wörter (P4.3) und Sammelliste (P5) aus diesem Dokument; seine Regeln und die Abgrenzung zur Foto-Lektion stehen in doc-15 (T1.1).

**Begriffe:**

- **Foto-Lektion:** die Wörter, Texte und Sätze, die die App aus einer Antwort der KI zu einem Foto geprüft übernommen hat, samt ihrer Übungen. Sie liegt außerhalb der Sitzung.
- **Foto-Wort:** ein Wort, das die KI auf dem Foto gefunden hat, als Text (*tomates* auf einem Schild) oder als Gegenstand im Bild (eine Tomate ohne Schild).
- **Gefunden:** Ein Foto-Wort entspricht einem aktiven Eintrag des Lexikons oder einem eigenen Wort (doc-3 E20). **Nicht gefunden:** weder noch.
- **Bekannt:** wie in doc-12 ein Eintrag mit Status „im Training“ oder „sitzt“ (doc-4 R5).
- **Lexikon-Wunsch:** ein nicht gefundenes Foto-Wort in der Sammelliste für die nächste Lexikon-Erweiterung (P5).

---

## P1 – Ablauf aus Sicht von Person A

1. **Einstieg:** Auf dem Startbildschirm steht neben „Lesen“ der Bereich **„Foto“**. Er zeigt „Foto aufnehmen“, „Aus der Galerie“ und die Liste der letzten Foto-Lektionen (P11). Eine Schwelle wie bei „Lesen“ (doc-12 I3.6) gibt es nicht: Die Lektion übt gerade neue Wörter und setzt keinen Wortschatz voraus.
2. **Hinweis beim ersten Mal:** Vor dem ersten Foto zeigt die App einmal den Datenschutzhinweis (P9.3) und wartet auf „Verstanden“.
3. **Aufnehmen oder wählen:** „Foto aufnehmen“ öffnet die Kamera-App des Systems, die direkt in eine Datei im Cache-Verzeichnis der App schreibt; das Foto landet nicht in der Galerie. „Aus der Galerie“ öffnet die Fotoauswahl von Android. Beides geht ohne Kamera- oder Speicherberechtigung der App.
4. **Vorschau und Senden:** Die App zeigt das Foto mit „Senden“ und „Anderes Foto“ und darunter in einer Zeile, dass das Foto an Anthropic (Claude) geht. Erst „Senden“ startet die Anfrage (P2), wie bei der Eingabehilfe für eigene Wörter (doc-3 E20) nur auf ausdrückliche Bestätigung.
5. **Warten:** Wartehinweis wie bei „Neue Geschichte“, übliche Dauer etwa 10 bis 20 Sekunden. „Abbrechen“ beendet nur das Warten; die Anfrage läuft zu Ende, eine bestandene Lektion landet ungeöffnet in der Liste (wie doc-12 I3.7). Danach wird das Foto gelöscht (P9.2).
6. **Ergebnis prüfen:** Die App zeigt, was sie übernommen hat, gruppiert:
   - **Neu für dich:** gefundene Wörter ohne Lernstand. Jedes ist zum Training vorgemerkt (Häkchen, abwählbar; P3.3).
   - **Kennst du schon:** gefundene Wörter im Training oder mit Status „sitzt“; nur zur Information.
   - **Nicht im Lexikon:** nicht gefundene Wörter mit der Bedeutung von der KI und dem Hinweis „Erklärung von der KI“. Sie kommen in die Sammelliste (Häkchen „Für das Lexikon sammeln“, abwählbar) und haben den Knopf „Als eigenes Wort übernehmen“ (P4.3).
   - **Texte auf dem Foto:** spanischer Text vom Foto mit deutscher Übersetzung, falls vorhanden.
   
   Jedes Wort lässt sich ganz abwählen („Nicht üben“), etwa wenn die KI etwas falsch erkannt hat. Unter der Liste stehen „Übungen starten“ und „Später üben“. Beide übernehmen Vormerkungen und Sammelliste mit dem aktuellen Stand der Häkchen; „Später üben“ legt die Lektion nur in die Liste.
7. **Üben:** Die Foto-Lektion läuft wie eine kurze Sitzung ohne Zeitbudget (P7). Am Ende steht eine Zeile wie „8 Wörter geübt · 5 zum Training vorgemerkt · 2 fürs Lexikon gesammelt“. Keine Punkte.
8. **Später:** Eine Lektion aus der Liste lässt sich jederzeit erneut üben, auch ohne Netz.

Ohne Key, ohne Netz oder bei erreichtem Tageslimit sind „Foto aufnehmen“ und „Aus der Galerie“ deaktiviert, mit kurzem Grund (P8). Die Liste der Lektionen bleibt nutzbar.

**Begründung:** Ein eigener Bereich wie „Lesen“ hält die Sitzung und ihr Zeitbudget unverändert (doc-8) und passt zum Auslösen durch Person A. Die Prüfung des Ergebnisses vor dem Üben fängt Erkennungsfehler ab, bevor sie in Warteliste oder Sammelliste landen. Ein Foto nur mit Netz zu verarbeiten, hält den Ablauf einfach: kein Foto, das tagelang auf dem Gerät wartet, keine Hintergrundverarbeitung mit Benachrichtigung (Entscheidung des Entwicklers).

**Umsetzung (SG-95.3):** Der Bereich „Foto“ ist ein eigener Bildschirm, erreichbar vom Startbildschirm neben „Lesen“ (`PhotoViewModel`, `PhotoScreen` in `core.ui.photo`). Die Kamera-App bekommt über den vorhandenen FileProvider eine leere Datei in `cache/photos/capture/` (`res/xml/file_paths.xml`, kein Eingriff ins Manifest); die Fotoauswahl ist `PickVisualMedia` mit „nur Bilder“. Die verkleinerte Kopie liegt in `cache/photos/prepared/` (`PhotoFolder`, `PhotoStore`); die Originalaufnahme löscht die App direkt nach dem Verkleinern, auch wenn sie sich nicht lesen ließ. Beim App-Start leert `SprachgartenApplication` den Ordner. Der Hinweis aus P9.3 erscheint beim ersten Tippen auf „Foto aufnehmen“ oder „Aus der Galerie“; „Nicht jetzt“ öffnet nichts, und der Hinweis kommt beim nächsten Mal wieder. Der Zustand liegt in den Einstellungen des Geräts (`PhotoNotice`), die das Backup nicht enthält. Die Sperre aus P8 fragt der Bereich beim Öffnen, bei Rückkehr in die App und nach jeder Anfrage ab. „Abbrechen“ und das Verlassen des Bereichs während einer Anfrage beenden nur das Warten; das Foto löscht die App, wenn die Anfrage fertig ist. Bis zur Ergebnisanzeige (SG-95.4) nennt der Bereich nach dem Senden nur die Szene der gespeicherten Lektion. Wird der Prozess beendet, während die Kamera-App offen ist, gibt es nach der Rückkehr keine Vorschau; das Aufräumen beim Start entfernt dann die Aufnahme.

**Umsetzung (SG-95.4):** Nach dem Senden öffnet sich das Ergebnis der neuen Lektion; unter den Knöpfen zum Fotografieren steht die Liste des Archivs, zuletzt geöffnet zuerst, auch ohne Netz (`PhotoLessonsViewModel`, `PhotoReviewScreen`, `PhotoLessonList`). Die Regeln der Häkchen liegen frei von Android in `PhotoLessonReview` (`core.learner`): Die Gruppe richtet sich nach dem Eintrag, der gerade gilt, bei einem mehrdeutigen Wort nach der gewählten Lesart; ohne Wahl steht es mit seinen Lesarten unter „Neu für dich“ und wird nicht geübt. Ein vorgemerktes Wort zeigt „Schon vorgemerkt, der Platz bleibt“ statt eines Häkchens. Beim Öffnen gleicht `PhotoLessonService.open` die Lektion neu ab und lädt Lernstand, Pausen und Sperren, die Vormerkungen und die letzte Übernahme (P7.3). Eine Lektion, die die Prüfung mit dem aktuellen Stand nicht mehr besteht, entfernt die App aus dem Archiv und sagt das in der Liste. Erst „Später üben“ oder „Übungen starten“ übernimmt die Auswahl (`take`): Auswahl und abgewählte Wörter in die Lektion, Vormerkungen in Lektionsreihenfolge hinter die vorhandenen, Funde mit dem geprüften Satz der Lektion als Beispiel in die Sammelliste, Entscheidungen ins Protokoll (P10.4). Schließen ohne einen der beiden Knöpfe übernimmt nichts. „Als eigenes Wort übernehmen“ öffnet das Formular für eigene Wörter, vorbefüllt mit Grundform, Wortart, Genus, Bedeutung und dem Satz der Lektion, ohne Anfrage an die KI (`WordDraft.fromFinding`). Nach dem Speichern verweist die Lektion auf die ID des eigenen Worts (Spalte `own_words` im Archiv, `content.db` Version 4), auch wenn die Grundform im Formular geändert wurde. Ein Wunsch desselben Worts verweist auf das eigene Wort, auch wenn er erst mit der Übernahme dazukommt. Das Wort bleibt sammelbar (P4.2). Die Texte vom Foto zerlegt `StoryWords` wie bei Geschichten; für Wörter ohne Fund gelten Grundform und Bedeutung aus der Lektion („Erklärung von der KI“).

**Umsetzung (SG-95.5):** „Übungen starten“ übernimmt die Auswahl und öffnet die Übung (`PhotoPracticeViewModel`, `PhotoPracticeScreen`). Aufgaben und Bewertung baut `PhotoLessonSession` in `core.session` aus `PhotoLessonPractice` und `PhotoLessonRun`, ohne Lernstand. Geübt werden die Wörter der Lektion ohne abgewählte und gemeldete. Nach jeder Antwort liest die App das Wort, beim Satz den ganzen Satz vor, außer der Ton ist aus. Jede Antwort geht nur in `photo_lesson_answer` (P10.4), mit der Eintrags-ID nur bei Wörtern aus Lexikon oder eigenen Wörtern. Die Zeile am Ende zählt die geübten Wörter dieser Übung sowie die vorgemerkten und gesammelten Wörter der letzten Übernahme ohne gemeldete. „Melden“ steht nach der Antwort. „Wort falsch erkannt“ und jede Meldung zu einer Übung ohne Satz nehmen das Wort samt Satz heraus; jeder andere Grund bei einer Satz-Übung nimmt nur den Satz heraus. Gemeldete Wörter und Sätze merkt sich die Lektion im Archiv (`content.db` Version 5), ebenso, welche Wörter sie selbst vorgemerkt hat. Zurückgenommen wird nur eine solche Vormerkung, und nur, solange das Wort keinen Lernstand hat; ein schon vorher vorgemerktes Wort bleibt vorgemerkt. Den Fund nimmt die App zurück, wenn die letzte Übernahme das Wort gesammelt hat: Die Zahl der Funde sinkt, ein Wunsch mit nur diesem Fund wird gelöscht (`LexiconWishRepository.withdraw`). Ein eigenes Wort, das aus der Lektion übernommen wurde, bleibt. Eine Lektion ohne verbliebene Wörter löscht die App. Die Meldungen liegen in `ai_report` mit den Arten `PHOTO_WORD`, `PHOTO_SENTENCE` und `PHOTO_LESSON`. Wort und Satz stehen als JSON darin, bei „Lektion melden“ die ganze geprüfte Antwort, nie das Foto. Der Grund „Wort falsch erkannt“ kommt nur bei Foto-Lektionen zur Wahl.

## P2 – Anfrage und Ausgabeformat

### P2.1 Was in die Anfrage geht

| Daten | Inhalt |
|---|---|
| Arbeitsanweisung | `photo-lesson.md` und `photo-lesson.es.md` mit Schema `photo-lesson.schema.json` im Asset-Ordner der Arbeitsanweisungen (CLAUDE.md, doc-12 I5) |
| Foto | ein Bild, neu kodiert als JPEG, lange Seite höchstens 1568 Pixel (`photoMaxImageEdgePx`), ohne Metadaten (P9.1) |
| Freigeschaltete Einheiten | IDs und Namen, bei Einheiten der Klasse „Hinweis“ mit Kurzregel (wie doc-12 I5), damit die Sätze (P2.2) nur bekannte Grammatik nutzen |
| Bekannter Wortschatz | Lemmata bekannter Einträge wie in doc-12 I5, höchstens `aiMaxVocabularyWords`, damit die Sätze außer dem Foto-Wort nur bekannte Wörter nutzen |

Nicht gesendet werden Lernstufen, FSRS-Daten, Antworten, die Sammelliste, Namen und Geräte- oder Nutzerkennungen. Eigene Wörter gehen wie bei Geschichten nur als Lemma im bekannten Wortschatz mit (doc-3 E20, doc-12 I5).

**Begründung zum Foto statt erkanntem Text:** Oft gibt es auf dem Foto keinen Text, nur einen Moment wie Obst und Gemüse an einem Marktstand. Die KI muss also Dinge im Bild benennen können; eine Texterkennung auf dem Gerät reicht dafür nicht (Entscheidung des Entwicklers vom 17.12.2026).

### P2.2 Was die KI liefert

- **Szene:** ein kurzer deutscher Satz, was das Foto zeigt („Obst- und Gemüsestand auf einem Markt“). Er dient als Titel der Lektion.
- **Wörter:** bis zu 12 (`photoMaxWords`). Je Wort die Form auf dem Foto (bei Gegenständen im Bild leer), Grundform, Wortart, bei Nomen Genus, deutsche Hauptbedeutung mit Artikel, weitere richtige spanische Schreibweisen (`alternatives`) und die Herkunft `text` oder `image`. Vorrang haben nützliche Alltagswörter: Nomen, Adjektive, häufige Verben. Keine Eigennamen, Marken, Zahlen und Preise.
- **Texte:** bis zu 6 spanische Texte vom Foto (`photoMaxTexts`), wörtlich, mit deutscher Übersetzung. Text in anderen Sprachen bleibt weg.
- **Sätze:** bis zu 8 kurze spanische Lückensätze (`photoMaxSentences`), höchstens einer je Foto-Wort, mit der Lücke auf dem Foto-Wort, Übersetzung, weiteren passenden Formen und Einheitenliste wie in doc-12 I6. Ein Satz darf wörtlich ein Text vom Foto sein (`fromPhoto`) oder die Szene beschreiben.
- **Status:** `ok`, `nothing_found` (nichts Spanisches zu lesen und nichts Brauchbares zu benennen) oder `unsuitable` (das Foto zeigt vor allem Personen, Ausweise, Bildschirme oder private Dokumente, P9.4).

### P2.3 Ausgabeformat

JSON nach festem Schema mit strukturierter Ausgabe, `formatVersion` wie doc-12 I6:

```json
{
  "formatVersion": 1,
  "status": "ok",
  "scene": "Obst- und Gemüsestand auf einem Markt",
  "words": [
    {
      "form": "tomates",
      "lemma": "tomate",
      "pos": "noun",
      "gender": "m",
      "meaning": "die Tomate",
      "alternatives": [],
      "source": "text"
    },
    {
      "form": "",
      "lemma": "pimiento",
      "pos": "noun",
      "gender": "m",
      "meaning": "die Paprika",
      "alternatives": [],
      "source": "image"
    }
  ],
  "texts": [
    { "text": "Tomates frescos 2 € el kilo", "translation": "Frische Tomaten 2 € das Kilo" }
  ],
  "sentences": [
    {
      "target": "tomate",
      "text": "En el mercado hay [[tomates]].",
      "translation": "Auf dem Markt gibt es Tomaten.",
      "otherForms": [],
      "units": ["es.satz.aussage", "es.verb.hay", "es.nomen.plural"],
      "names": [],
      "fromPhoto": false
    }
  ]
}
```

Die Beispiele zeigen das Format, keine echten Einheiten-IDs. Das genaue Schema legt die Umsetzung fest; wie in doc-12 I6 sind für die strukturierte Ausgabe alle Felder Pflicht, Listen dürfen leer sein.

## P3 – Zuordnung zum Lexikon und Weg in den Lernzyklus

### P3.1 Prüfung der Antwort

Die App prüft die Antwort offline, bevor sie etwas zeigt oder speichert:

- **Schema** wie doc-12 I7.1: JSON gültig, `formatVersion` bekannt, Pflichtfelder, Grenzen aus P2.2. Eine Antwort, die als Ganzes nicht passt, wird verworfen (P8). Bei `nothing_found` und `unsuitable` zeigt die App den Grund und speichert keine Lektion.
- **Wörter:** Grundform nicht leer, Wortart aus der Liste des Sprachmoduls, Genus nur bei Nomen, Bedeutung nicht leer, keine Dublette nach Normalisierung (doc-4 R6.1). Ein Wort, das durchfällt, entfällt einzeln.
- **Texte:** nicht leer, mit Übersetzung. Sie werden nicht weiter geprüft, weil sie nur gelesen und nicht bewertet werden (P6.2).
- **Sätze:** nach P6.3. Ein Satz, der durchfällt, entfällt einzeln.

Die Gründe kommen ins Anfrageprotokoll (P10.3).

### P3.2 Zuordnung

Die App ordnet jedes Foto-Wort selbst zu und verlässt sich nicht auf die Angaben der KI:

1. **Form vor Grundform:** Hat das Wort eine Form vom Foto, sucht der Formabgleich aus doc-12 I7.3 die Lesarten dieser Form in Lexikon und eigenen Wörtern (Formtabellen, Lemmata, Alternativen, Wendungen). Passt eine Lesart zur Wortart der KI, gilt sie. Sonst, und bei Gegenständen im Bild, sucht die App die Grundform unter den Lemmata und Alternativen.
2. **Mehrere Einträge:** Passen mehrere Einträge gleicher Wortart (Homographe), entscheidet die deutsche Bedeutung nach normalisiertem Vergleich mit Haupt- und weiteren Bedeutungen. Bleibt es mehrdeutig, zeigt das Ergebnis alle Lesarten, und Person A wählt eine oder keine, wie bei der Suche (doc-3 E20). Ohne Wahl gilt das Wort für Vormerken und Sammeln als abgewählt.
3. **Eigenes Wort vor neuem Lexikon-Eintrag:** Wie in E20 hat ein schon gelerntes oder vorgemerktes eigenes Wort gleicher Wortart und Bedeutung Vorrang.
4. **Veraltete Einträge** gelten als nicht gefunden.

Gespeichert wird in der Lektion je Wort die ID des gefundenen Eintrags (Lexikon oder `personal:es:…`) oder keine. Beim erneuten Öffnen einer Lektion ordnet die App die Wörter mit dem dann aktuellen Lexikon neu zu, damit ein inzwischen ergänzter Eintrag gefunden wird.

### P3.3 Vormerken statt Lernstand

- **Die Foto-Lektion ändert keinen Lernstand** (Entscheidung des Entwicklers): keine Stufe, kein FSRS-Stand, kein Status, kein Erstkontakt. Wie in „Lesen“ entstehen nur Protokolle (P10).
- **Gefundene Wörter ohne Lernstand** kommen auf die Warteliste der Vormerkungen (doc-3 E20, doc-8 S4.3), wenn ihr Häkchen beim Übernehmen gesetzt ist. Reihenfolge: in der Reihenfolge der Lektion hinter die vorhandenen Vormerkungen. Ab dann gelten die normalen Regeln: Die Sitzung plant sie als neue Wörter ein, so viele die Dosierung erlaubt, ihr Erstkontakt folgt doc-8 S5.2, danach Wiederholung nach FSRS. Ist ein Wort schon vorgemerkt, bleibt sein Platz.
- **Bekannte Wörter** behalten ihren Stand; die Lektion ändert ihre Fälligkeit nicht.
- **Pausierte, gesperrte und ignorierte Wörter** werden nicht still reaktiviert (doc-3 E20, doc-4 R5.1). Das Ergebnis zeigt die Markierung, das Häkchen ist aus, Zurückholen geht wie gewohnt unter „Meine Wörter“. Geübt werden sie in der Lektion trotzdem, wenn Person A sie nicht abwählt, weil die Lektion nicht zum Vokabeltraining zählt.
- Vormerkungen lassen sich wie bisher unter „Meine Wörter“ zurücknehmen. In der Lerner-DB stehen dafür nur ID und Reihenfolge (E20).

**Begründung:** Über die Warteliste kommen die Wörter des Fotos dauerhaft in den normalen Lernzyklus, ohne die Dosierung neuer Wörter (doc-8 S4) zu umgehen. Ein Marktbesuch mit drei Fotos würde sonst bis zu 36 neue Wörter auf einmal ins Training bringen. Dass die Lektion den Lernstand nicht ändert, hält FSRS frei von Übungen, die direkt nach dem Ansehen des Fotos und ohne Abstand stattfinden (Entscheidung des Entwicklers).

## P4 – Wörter ohne Lexikon-Eintrag

### P4.1 Einmalig üben

- Nicht gefundene Wörter werden in der Foto-Lektion geübt wie gefundene (P7). Grundform, Bedeutung, Genus und akzeptierte Antworten (Grundform und `alternatives`) kommen von der KI und stehen nur in der Lektion in der Inhalts-DB (P11).
- Sie bekommen **keinen Lernstand** und keine Vormerkung. Die Lerner-DB enthält von ihnen nichts: Die Protokolle (P10) verweisen auf sie nur über die ID der Lektion und die Nummer des Worts darin.
- In Übung und Ergebnis steht „Erklärung von der KI“ (wie doc-12 I3.3).

### P4.2 Sammeln

Ist das Häkchen „Für das Lexikon sammeln“ beim Übernehmen gesetzt, kommt das Wort in die Sammelliste (P5). Das gilt auch, wenn Person A es zusätzlich als eigenes Wort übernimmt: Das eigene Wort lässt sich sofort lernen, der Lexikon-Wunsch sorgt dafür, dass das Wort mit vollständigen Formtabellen und Sätzen ins Lexikon kommt.

### P4.3 Als eigenes Wort übernehmen

„Als eigenes Wort übernehmen“ öffnet das Eingabeformular für eigene Wörter (doc-3 E20, SG-84) vorbefüllt mit Grundform, Wortart, Genus, Artikel und Bedeutung von der KI, dazu der Satz der Lektion zu diesem Wort als Beispielsatz, falls es einen gibt. Es gelten die Regeln aus E20: Person A bestätigt die Felder, die Prüfung vor dem Speichern läuft, Speichern merkt das Wort standardmäßig vor, ein vorhandener gleicher Eintrag wird angeboten statt kopiert. Es geht keine weitere Anfrage an die KI. Nach dem Speichern verweist die Lektion auf die neue ID; das Wort gilt dort ab dann als gefunden.

**Begründung:** Seit E20 gibt es eigene Wörter mit dauerhafter ID. Für ein Wort, das Person A sofort lernen will, wäre das Warten auf die nächste Lexikon-Erweiterung unnötig lang. Die fachliche Bestätigung bleibt bei Person A, wie bei jeder eigenen Vokabel (Entscheidung des Entwicklers).

## P5 – Sammelliste und Weg in die Lexikon-Erweiterung

### P5.1 Ablage

- Die Sammelliste liegt in `personal.db` (doc-3 E20), weil sie wie eigene Wörter von Person A stammt, Updates des Lexikons und das Verwerfen der Inhalts-DB überstehen muss und mit dem Backup gesichert wird (E9). Die Lerner-DB bleibt frei von Wortinhalten.
- Je Lexikon-Wunsch: eigene UUID, Sprache, Grundform, Wortart, Genus, deutsche Bedeutung, ein Beispiel (spanischer Text oder Satz der Lektion mit Übersetzung, optional), Herkunft `photo`, erstes und letztes Auftreten, Zahl der Funde, Zeitpunkt des letzten Exports und optional die ID des eigenen Worts (P4.3).
- **Dubletten:** Gleiche Grundform und Wortart nach Normalisierung (doc-4 R6.1) sind ein Wunsch; ein weiterer Fund erhöht die Zahl und aktualisiert das letzte Auftreten. Eine abweichende Bedeutung wird nicht überschrieben.
- **Erledigt:** Steht ein Wunsch nach einem Lexikon-Update als aktiver Eintrag gleicher Grundform und Wortart im Lexikon, löscht die App ihn beim nächsten Öffnen der Liste bzw. vor dem Export. Ein schon übernommenes eigenes Wort bleibt unberührt (E20: kein automatisches Zusammenführen).

### P5.2 Ansicht

Unter „Meine Wörter“ zeigt „Lexikon-Wünsche“ die Liste mit Grundform, Bedeutung, Zahl der Funde und Datum. Person A kann einen Wunsch löschen, als eigenes Wort übernehmen (P4.3) oder die Liste exportieren. Melden eines Worts in einer Lektion (P7.4) nimmt auch seinen Fund aus der Sammelliste zurück.

### P5.3 Export

- „Lexikon-Wünsche exportieren“ schreibt eine JSON-Datei und öffnet das Teilen-Menü von Android (Entscheidung des Entwicklers). Die App lädt nichts selbst hoch.
- Inhalt: `formatVersion`, Sprache, Zeitpunkt des Exports; je Wunsch Grundform, Wortart, Genus, Bedeutung, Beispiel mit Übersetzung, Zahl der Funde, erstes und letztes Auftreten. Keine IDs von Lernstand oder Gerät, keine Fotos.
- Der Export ändert die Liste nicht, er setzt nur den Zeitpunkt des letzten Exports. Gelöscht wird ein Wunsch erst, wenn das Lexikon ihn enthält (P5.1).

### P5.4 Übernahme in die Rohliste (SG-34)

- Der Entwickler legt die Datei in der privaten Ablage `../Sprachgarten-lexikon/` ab, nie im Repository (CLAUDE.md, Datenschutz; doc-6 Q5).
- Ein Werkzeug unter `tools/lexicon/` prüft die Datei gegen ihr Schema, normalisiert, führt mehrere Exporte zusammen (Zahl der Funde addiert), überspringt Wünsche, die die Rohliste schon als Lemma gleicher Wortart enthält, und übernimmt die übrigen als neue Einträge im Stand `raw` mit Herkunft „Wunsch“ und stabiler ID nach den Regeln der Rohliste (tools/lexicon/README.md, Neuaufbau und stabile IDs). Danach durchlaufen sie die normale Anreicherung mit Prüfrunde (SG-34); Bedeutung und Beispiel vom Gerät gehen dabei nur als Hinweis mit, die Anreicherung erzeugt eigene Sätze.
- Texte vom Foto werden nicht als Beispielsätze ins Lexikon übernommen: Sie können geschützte Texte Dritter sein (Werbung, Speisekarten), und das Lexikon braucht Sätze mit geprüfter Kennzeichnung (doc-11 G11.2).
- Wünsche bekommen bei der nächsten Erweiterung Vorrang vor weiteren Wörtern nach Häufigkeit. Die Größe des Pakets bleibt Entscheidung beim Start von SG-34.

**Begründung:** Ohne Backend ist das Teilen-Menü der einfachste Weg vom Gerät zum Entwickler, und die Datei bleibt unter seiner Kontrolle. Das Werkzeug erspart das Abtippen und hält die Regeln der Rohliste ein (Entscheidung des Entwicklers).

### P5.5 Umsetzung (SG-94)

Was der Text oben offenlässt, ist so umgesetzt:

- **Normalisierung:** Für Dubletten und den Abgleich mit dem Lexikon gelten die Schritte 1 bis 3 aus doc-4 R6.1 (NFC, Leerzeichen, Groß- und Kleinschreibung, Satzzeichen). Akzente bleiben, „si“ und „sí“ sind verschieden. Sprachspezifische Regeln (R6.4) gelten nur für Antworten, nicht für Grundformen.
- **Weiterer Fund:** Bedeutung und Genus des ersten Funds bleiben. Ein Beispiel kommt nur dazu, wenn der Wunsch noch keins hat. Erstes und letztes Auftreten richten sich nach dem frühesten und spätesten Fund.
- **Als eigenes Wort übernehmen:** Das Formular übernimmt Grundform, Wortart, Genus mit dem üblichen Artikel (el, la) und Bedeutung. Das Beispiel kommt nur mit, wenn seine Zielstelle markiert ist (`[[…]]`), weil jedes Beispiel eines eigenen Worts eine Zielstelle braucht (E20); Text vom Foto hat keine. Nach dem Speichern, auch wenn die App einen vorhandenen gleichen eigenen Eintrag anbietet, verweist der Wunsch auf dieses eigene Wort und zeigt „Als eigenes Wort übernommen“. Er bleibt in der Liste und im Export (P4.2).
- **Export:** Die Datei heißt `lexikon-wuensche-<JJJJMMTT-hhmm>.json` und liegt im Cache der App; ein neuer Export ersetzt den vorigen. Die Wünsche stehen nach Zahl der Funde, dann nach Grundform. Zeiten sind UTC nach ISO 8601. Der Zeitpunkt des letzten Exports wird erst gesetzt, wenn die Datei geschrieben ist; die Liste zeigt ihn als „Zuletzt exportiert am …“.
- **Schema:** `tools/lexicon/schema/lexicon-wishes-v1.schema.json`. Die Ausgabe der App ist als Beispieldatei unter `tools/lexicon/tests/fixtures/` hinterlegt; ein Unit-Test der App vergleicht ihre Ausgabe mit dieser Datei, ein Test der Werkzeuge prüft sie gegen das Schema.
- **Füllen der Liste:** Die Foto-Lektion (SG-95) ruft `LexiconWishRepository.add` auf, das Zurücknehmen eines Funds beim Melden (P5.2) kommt mit ihr.

## P6 – Fotos ohne Text und Formen, die Person A noch nicht gelernt hat

### P6.1 Fotos mit wenig oder ohne Text

- Die Arbeitsanweisung verlangt, sichtbare Dinge in der Grundform zu benennen (Nomen im Singular mit Genus, Adjektive wie Farben in der Grundform), mit Herkunft `image`. Das genügt für die Wortübungen (P7.1), die nur mit Grundformen arbeiten.
- Die Sätze beschreiben dann die Szene in einfachen Sätzen aus freigeschalteten Einheiten (P2.1, P6.3). `texts` bleibt leer.
- Ohne Text und ohne brauchbare Dinge antwortet die KI mit `nothing_found` (P2.2).
- Eine Lektion ohne Texte ist eine vollwertige Lektion; der Abschnitt „Texte auf dem Foto“ entfällt.

### P6.2 Texte vom Foto: lesen, nicht bewerten

Texte vom Foto zeigen echte Sprache mit beliebiger Grammatik. Die App zeigt sie mit Übersetzung zum Ein- und Ausblenden und Vorlesen (`core.audio`), wie die Sätze einer Geschichte (doc-12 I3.3). Antippen eines Worts zeigt Grundform, Bedeutung und bei gebeugten Formen die Zelle (*fresco · m · Plural*, Anzeige durch das Sprachmodul, doc-11 G18.1), aus Lexikon, eigenen Wörtern oder den Wörtern der Lektion. Ein Text wird nie bewertet. Deshalb dürfen Texte Formen enthalten, deren Einheiten nicht freigeschaltet sind.

### P6.3 Bewertete Sätze nur mit bekannter Grammatik

Die Sätze aus P2.2 werden nach doc-12 I7.3 und I7.4 geprüft wie KI-Lückensätze auf der Wortleiter (I2.1), mit zwei Abweichungen:

- **Wörter der Lektion gelten im Satz als bekannt**, weil sie in derselben Lektion vorher geübt werden (P7.2). Alle übrigen Wörter außer der Lücke müssen bekannt sein.
- **Zielform:** Die Lücke liegt auf dem Foto-Wort des Satzes. Bei gefundenen Wörtern gilt I7.4 (Lemma, Alternative oder Form aus einer Zelle mit freigeschalteten Einheiten, bei Verben nur Infinitiv). Bei nicht gefundenen Wörtern ist nur die Grundform oder eine ihrer `alternatives` als Lücke erlaubt, weil die App keine Formtabelle hat, um eine gebeugte Form zu prüfen.

Alle Einheiten in `units` müssen freigeschaltet sein, wie überall (doc-11 G11.2). Ein Satz mit `fromPhoto` wird genauso geprüft; ein Text vom Foto mit gesperrten Formen bleibt so Lesestoff (P6.2) und wird keine Übung.

### P6.4 Grammatik-Einheiten

Fotos schalten keine Einheiten frei und üben keine (doc-11 G13 unverändert). Eine Form auf dem Foto, deren Einheit gesperrt ist, sieht Person A beim Antippen mit ihrer Zelle; das ist ein Vorgeschmack, keine Übung.

**Begründung:** Der Alltag hält sich nicht an die Progression. Lesen und Antippen dürfen deshalb alles zeigen, bewertet wird aber nur, was Person A nach doc-11 schon kann. So bleibt die Regel aus SG-48 gewahrt, ohne echte Texte wegzuwerfen.

## P7 – Die Foto-Lektion

### P7.1 Übungen je Wort

Je geübtem Wort (gefunden oder nicht, nicht abgewählt):

1. **Erkennen:** Spanische Grundform, Auswahl der deutschen Bedeutung aus 4 Optionen (wie Stufe 1, doc-4 R9). Ablenker sind zuerst Bedeutungen anderer Wörter der Lektion gleicher Wortart, dann anderer Wortart, dann Bedeutungen aus dem Lexikon nach R9.
2. **Abrufen:** Deutsche Bedeutung, spanische Grundform tippen (wie Stufe 3, doc-4 R7), bei Nomen mit Artikel nach R7.2, wenn das Genus bekannt ist.
3. **Im Satz:** ein Lückensatz nach P6.3, wenn es für das Wort einen gibt (wie Stufe 4, doc-4 R8), mit Übersetzung und Grundform als Hinweis.

Akzeptierte Antworten: bei gefundenen Wörtern aus Lexikon bzw. eigenem Wort (Lemma, Alternativen, `otherForms` nach I7.4), bei nicht gefundenen Grundform und `alternatives` von der KI. Bewertet wird offline nach doc-4 R6 (Normalisierung, „fast richtig“). Vorlesen nach der Antwort wie im Training.

### P7.2 Reihenfolge

- Zuerst die Erkennen-Übungen aller Wörter in der Reihenfolge der Lektion, dann Abrufen und Sätze gemischt, wobei zwischen zwei Übungen desselben Worts mindestens 3 andere liegen, soweit möglich (wie `relearnGapMin`, doc-8 S2.2). Ein Satz kommt nach dem Abrufen seines Worts.
- Ein falsch beantwortetes Wort kommt am Ende einmal mit derselben Übungsart wieder (`photoRetryWrongOnce`), nicht öfter.
- Eine Lektion mit 12 Wörtern und 8 Sätzen dauert nach den Schätzwerten aus doc-8 S1 etwa 5 bis 6 Minuten.

### P7.3 Abbrechen und wiederholen

Die Lektion lässt sich jederzeit beenden. Beim nächsten Öffnen beginnt sie von vorn; ein Fortschritt innerhalb einer Lektion wird nicht gespeichert. Abgewählte Wörter bleiben abgewählt; Vormerken und Sammeln lassen sich in der Liste der Lektion nachholen, solange die Lektion im Archiv liegt.

### P7.4 Melden

- In der Ergebnisanzeige einer Übung steht wie bei KI-Lückensätzen „Melden“ (doc-12 I8) mit den Gründen „Wort falsch erkannt“, „Spanisch falsch“, „Übersetzung falsch“, „Lösung falsch“, „Sonstiges“. Es gibt nichts zurückzunehmen, weil die Lektion keinen Lernstand ändert.
- Ein gemeldetes Wort verschwindet samt Satz aus der Lektion. Sein Fund wird aus der Sammelliste genommen (ein Wunsch mit nur diesem Fund wird gelöscht). Eine Vormerkung aus dieser Lektion wird entfernt, wenn das Wort noch keinen Lernstand hat. Ein gemeldeter Satz verschwindet allein.
- „Lektion melden“ in der Liste löscht die ganze Lektion, mit denselben Folgen für ihre Wörter.
- Meldungen liegen wie in doc-12 I8.4 mit dem Inhalt als JSON in der Lerner-DB (`ai_report`), ohne Foto.

## P8 – Ohne Netz und bei Fehlern

| Lage | Verhalten |
|---|---|
| kein Key oder Key abgelehnt (401) | „Foto aufnehmen“ und „Aus der Galerie“ deaktiviert mit Hinweis |
| kein Netz | deaktiviert mit Hinweis (Entscheidung des Entwicklers); wie bei „Lesen“ fragt der Bereich beim Öffnen und bei Rückkehr in die App das System |
| Tageslimit erreicht (doc-3 E16) | deaktiviert mit Hinweis |
| Netz fällt während der Anfrage weg, Zeitüberschreitung (`photoRequestTimeoutSeconds`), 429, Serverfehler | Hinweis mit „Nochmal versuchen“, das Foto bleibt dafür erhalten, bis Person A neu sendet oder den Bildschirm verlässt |
| ungültiges JSON oder Schema | ein automatischer Neuversuch (`photoAutoRetries`), danach Hinweis mit „Nochmal versuchen“ |
| `nothing_found`, `unsuitable` | Hinweis „Auf dem Foto habe ich nichts zum Üben gefunden“ bzw. „Dieses Foto werte ich nicht aus“ mit kurzem Grund (P9.4), kein Neuversuch |
| alle Wörter fallen bei der Prüfung durch | wie `nothing_found` |

- Es gibt keine Warteschlange für Fotos und keine Verarbeitung im Hintergrund (Entscheidung des Entwicklers). Ein Foto ohne Netz macht Person A später mit der Kamera-App des Systems und wählt es dann aus der Galerie.
- Jede gesendete Anfrage zählt gegen das Tageslimit, auch eine fehlgeschlagene und der automatische Neuversuch (doc-12 I9).
- **Das Training ist davon nie betroffen.** Foto-Lektionen im Archiv lassen sich ohne Netz üben, weil Bewertung und Zuordnung offline laufen.

## P9 – Datenschutz

### P9.1 Was an den Anbieter geht

- Nur das Foto, das Person A selbst ausgewählt und mit „Senden“ bestätigt hat, zusammen mit den Daten aus P2.1.
- Vor dem Senden dekodiert die App das Bild, dreht es nach der Ausrichtung aus den Metadaten, verkleinert es (P2.1) und kodiert es neu als JPEG. Dabei fallen alle Metadaten weg (EXIF und XMP mit Ort, Zeit und Gerät), wie in doc-3 E16 verlangt. Ein Test prüft, dass das gesendete Bild keine Metadaten-Segmente enthält.
- Für die gesendeten Daten gelten die kommerziellen Aufbewahrungsregeln von Anthropic für die API (doc-3 E16).

### P9.2 Was auf dem Gerät bleibt

- **Das Foto wird nach der Verarbeitung gelöscht** (Entscheidung des Entwicklers): nach einer Lektion, nach einem endgültigen Fehler, beim Verlassen des Bildschirms und bei „Anderes Foto“. Bis dahin liegt nur die verkleinerte Kopie im Cache-Verzeichnis der App, nicht im Backup. Die Originalaufnahme der Kamera liegt ebenfalls im Cache-Verzeichnis und wird direkt nach dem Verkleinern gelöscht; von einem Foto aus der Galerie entsteht nur die verkleinerte Kopie. Beim App-Start löscht die App übrig gebliebene Dateien, etwa nach einem Absturz.
- Eine Aufnahme mit der Kamera landet nicht in der Galerie (P1). Ein Foto aus der Galerie bleibt dort unverändert; die App liest es nur.
- Die Lektion bleibt als Text in der Inhalts-DB (P11), ohne Foto. Die Lerner-DB enthält kein Foto und keinen Text vom Foto, außer im Inhalt einer Meldung (P7.4).
- Die Sammelliste in `personal.db` geht mit dem Backup (E9). Darauf weist der Hinweis aus E20 zu eigenen Texten im Backup schon hin; er wird um die Lexikon-Wünsche ergänzt.

### P9.3 Hinweis für Person A

Vor dem ersten Foto, einmal je Gerät, mit „Verstanden“:

> Das Foto geht zur Auswertung an Anthropic (Claude). Ort und Gerätedaten entfernt die App vorher. Fotografiere keine Menschen, Ausweise, Kennzeichen oder privaten Unterlagen. Nach der Auswertung löscht die App das Foto; die Lektion bleibt als Text. Jede Auswertung zählt zum Tageslimit für Lerninhalte.

Dazu die Zeile auf der Vorschau (P1, Schritt 4). Der Zustand „Hinweis bestätigt“ liegt in den Einstellungen des Geräts, nicht im Backup; nach einer Neuinstallation erscheint der Hinweis wieder.

### P9.4 Arbeitsanweisung

Die KI beschreibt keine Personen, benennt keine Körpermerkmale und liest keine personenbezogenen Angaben aus (Namen, Telefonnummern, Adressen, Kennzeichen). Zeigt das Foto vor allem Personen, Ausweise, Bildschirme oder private Dokumente, antwortet sie mit `unsuitable`. Eigennamen und Marken auf Schildern werden keine Wörter (P2.2).

## P10 – Einbau in Sitzung, Zeitbudget und Protokolle

### P10.1 Sitzungsplanung und Zeitbudget (doc-8)

- Die Foto-Lektion liegt außerhalb der Sitzung und braucht kein Budget, wie „Lesen“ (doc-12 I10).
- Ihre Antworten zählen nicht für Trefferquote (S4.1), Regler (S4.2), Zusammenfassung (S6), Tageslimit neuer Wörter (S4.3) und Sitzungsdaten (S8).
- Die Sitzung sieht nur die Vormerkungen, die nach S4.3 wirken: zuerst vorgemerkte Wörter in ihrer Reihenfolge, so viele die Dosierung erlaubt. doc-8 ändert sich dadurch nicht.

### P10.2 Abgleich mit doc-12

- Foto-Lektionen teilen sich je Gerät und Lerntag 20 Anfragen mit Geschichten, Übungen und Verbindungstests. Davon dürfen höchstens 3 auf Lückensätze im Hintergrund entfallen. Die 100 Anfragen für eigene Wortvorschläge einschließlich Schnellmodus sind unabhängig davon (SG-99).
- Formabgleich, Satzprüfung und Melden folgen doc-12 I7 und I8 mit den Abweichungen aus P6.3 und P7.4.
- `rulesVersion` (doc-4 R11) und `sessionRulesVersion` (doc-8 S9) bleiben, weil weder Antwortprotokoll noch Sitzungsplanung sich ändern.

### P10.3 Anfrageprotokoll (doc-12 I11.3)

Neue Art „Foto-Lektion“ mit dem Anlass „auf Wunsch“ bzw. „automatischer Neuversuch“, mit den üblichen Feldern (Modell, effort, Versionen, Tokens, Dauer, Ergebnis). Dazu die Zahl der gelieferten Wörter, Texte und Sätze, je Herkunft `text`/`image`, der gefundenen Wörter aus Lexikon und eigenen Wörtern, der nicht gefundenen und der angenommenen Sätze, der Status aus P2.2 und die Ablehnungsgründe nach doc-12 I7 ohne Text. Die Lerner-DB bekommt keinen Text vom Foto, weil er private Angaben enthalten kann.

### P10.4 Protokoll der Lektionen

In der Lerner-DB, nur angehängt, mit echter Migration, ohne Wortinhalte:

- **Je übernommener Lektion:** ID der Lektion und der Anfrage, Zeitpunkt, je Wort die Nummer in der Lektion, die gefundene Eintrags-ID (falls vorhanden) und die Entscheidung von Person A (vorgemerkt, schon bekannt, abgewählt, gesammelt, als eigenes Wort übernommen).
- **Je Antwort in einer Lektion:** ID der Lektion, Nummer des Worts, Eintrags-ID (falls vorhanden), Übungsart (Erkennen, Abrufen, Satz), Ergebnis nach doc-4 R1, Antwortzeit, Zeitpunkt. Diese Antworten stehen nicht im Antwortprotokoll des Trainings (doc-4 R12), damit sie die spätere Optimierung der FSRS-Parameter (doc-3 E10) nicht verfälschen.

**Umsetzung (SG-95.1):** Lerner-DB Version 10, nur neue Tabellen. `ai_photo_request` ergänzt eine Foto-Anfrage in `ai_request` um Status und Zählwerte aus P10.3, `ai_photo_rejection` hält die einzeln verworfenen Wörter, Texte und Sätze mit Position und Grund, ohne Text. Eine Übernahme steht in `photo_lesson_take`, die Entscheidungen je Wort in `photo_lesson_word`. Weil ein Wort zugleich gesammelt und als eigenes Wort übernommen werden kann (P4.2), sind die Entscheidungen einzelne Merkmale (geübt, vorgemerkt, schon bekannt, gesammelt, eigenes Wort), kein einzelner Wert; „abgewählt“ ist „nicht geübt“. Holt Person A Vormerken oder Sammeln in der Liste nach (P7.3), kommt eine weitere Übernahme dazu, die letzte einer Lektion gilt. Die Antworten stehen in `photo_lesson_answer`.

Typische Auswertungen: Wie viele Foto-Wörter sind gefunden, wie viele werden vorgemerkt und wie viele sitzen später (Eintrags-ID gegen Lernstand)? Wie oft wird „Wort falsch erkannt“ gemeldet? Wie viele Wünsche kommen je Woche zusammen?

## P11 – Ablage

| Was | Wo | Haltbarkeit |
|---|---|---|
| Foto | Cache-Verzeichnis der App | bis zum Ende der Verarbeitung (P9.2) |
| Foto-Lektion (geprüfte Antwort im Format von P2.3, Zuordnung, Auswahl von Person A) | Inhalts-DB `content.db` (doc-12 I12) | die letzten 20 Lektionen (`photoLessonArchiveSize`); geht bei einer Schemaänderung der Inhalts-DB verloren |
| Vormerkungen | Lerner-DB, Warteliste aus E20 (nur IDs) | dauerhaft |
| Lexikon-Wünsche | `personal.db` (P5.1) | bis das Lexikon sie enthält oder Person A sie löscht |
| Protokolle, Meldungen | Lerner-DB (P10.3, P10.4, P7.4) | dauerhaft, im Backup |
| Hinweis bestätigt | Einstellungen des Geräts | nicht im Backup |

Geht eine Lektion mit der Inhalts-DB verloren, bleiben Vormerkungen, Wünsche und eigene Wörter erhalten; nur das erneute Üben dieser Lektion entfällt. Reihenfolge der Liste: zuletzt geöffnet zuerst, wie das Archiv der Geschichten (doc-12 I3.7).

**Umsetzung (SG-95.2):** `PhotoLessonService` in `core.data.content` verbindet Anfrage, Prüfung und Ablage ohne UI; die Oberfläche ruft ihn ab SG-95.3 auf.

- **Arbeitsanweisung:** `photo-lesson.md`, `photo-lesson.es.md` und `photo-lesson.schema.json` liegen neben den übrigen Dateien in `ai/v1/`. Wie bei Geschichten und Wortvorschlägen kamen nur Dateien dazu, die vorhandenen Texte sind unverändert, deshalb blieb `aiPromptVersion` 1. Seit SG-105 liegen sie unverändert auch in `ai/v2/` (geänderte Eingabehilfe für eigene Wörter, doc-3 E20). Die Anfrage enthält außer dem Foto nur Sprache, die Grenzen aus P2.2, den bekannten Wortschatz (bekannte Lexikon-Einträge nach Rang, dann bekannte eigene Wörter, höchstens `aiMaxVocabularyWords`) und die freigeschalteten Einheiten wie bei Geschichten.
- **Ergebnis:** Lektion fertig, gesperrt (kein Key, Key abgelehnt, kein Netz, Tageslimit), `nothing_found`, `unsuitable`, alle Wörter durchgefallen, ungültige Antwort nach dem Neuversuch und Fehler des Dienstes (kein Netz, Zeitüberschreitung, 429, Serverfehler). Eine Antwort ohne verwertbaren Text (abgeschnitten, verweigert) zählt wie ungültiges JSON und bekommt den Neuversuch. Bei abgelehntem Key gibt es keinen.
- **Abbrechen:** Die Anfrage läuft ohne Abbruch durch den Aufrufer zu Ende (`NonCancellable`), auch wenn der Bildschirm geschlossen wird; Protokoll und Lektion entstehen also immer. Eine neue Lektion liegt ungeöffnet im Archiv, bis die Oberfläche sie öffnet.
- **Ablage:** Tabelle `photo_lesson` in `content.db` (Version 3), mit Szene als Titel, der Antwort als Text im Format von P2.3, den Wahlen bei mehrdeutigen Wörtern und den abgewählten Wörtern (P7.3), beides nach Nummer des Worts. Die Zuordnung selbst wird nicht gespeichert: Beim Öffnen prüft und ordnet die App die gespeicherte Antwort mit dem aktuellen Lexikon und den eigenen Wörtern neu zu (P3.2); so bleiben die Nummern der Wörter stabil. Eigene Wörter sind alle auffindbar; Vorrang (P3.2 Punkt 3) haben die mit Lernstand oder Vormerkung. Reihenfolge nach letztem Öffnen, eine nie geöffnete Lektion nach ihrer Entstehung; ältere als `photoLessonArchiveSize` fallen beim Speichern weg.
- **Anfrageprotokoll:** Je gesendeter Anfrage ein Eintrag, auch beim Neuversuch. `delivered` zählt die gelieferten Wörter, `accepted` die übernommenen. Die Herkunft `text`/`image` und `fromPhoto` werden in der Antwort gezählt, auch bei Wörtern und Sätzen, die die Prüfung nicht bestehen. Ohne lesbare Antwort fehlt der Status.
- **Fake:** Er liefert die feste Beispiel-Lektion; die Keys `fake-photo-nothing` und `fake-photo-unsuitable` liefern bei einer Foto-Anfrage `nothing_found` bzw. `unsuitable`, die übrigen Fehler-Keys wirken wie bei allen Anfragen.

## P12 – Konfiguration

| Name | Startwert | Regel |
|---|---|---|
| `photoMaxImageEdgePx` | 1568 | P2.1, P9.1 |
| `photoJpegQuality` | 85 | P9.1 |
| `photoMaxWords` | 12 | P2.2 |
| `photoMaxTexts` | 6 | P2.2 |
| `photoMaxSentences` | 8 | P2.2 |
| `photoRequestTimeoutSeconds` | 45 | P8 |
| `photoAutoRetries` | 1 | P8 |
| `photoRetryWrongOnce` | ja | P7.2 |
| `photoLessonArchiveSize` | 20 | P11 |

Sonnet 5.5 verarbeitet Bilder bis 2.576 Pixel an der langen Seite (bis 4.784 Bild-Tokens); ein Bild kostet ⌈Breite/28⌉ × ⌈Höhe/28⌉ Bild-Tokens (Vision-Doku von Anthropic). Ein Foto im Format 4:3 mit 1568 × 1176 Pixeln kostet damit etwa 2.350 Bild-Tokens statt bis zu 4.784, also deutlich unter 1 Cent; die genauen Kosten zeigt das Anfrageprotokoll (Tokens, doc-12 I11.3). 1568 Pixel reichen für Schilder und Speisekarten aus normalem Abstand (doc-3 E16). Liest die KI kleinen Text oft schlecht (Meldungen „Wort falsch erkannt“), steigt der Wert bis 2576. Die Metadaten wertet die API zwar nicht aus, die App entfernt sie trotzdem, weil sie das Gerät nicht verlassen sollen. Die Zeitgrenze liegt über den 30 s aus doc-12 I13, weil Bild und längere Antwort mehr Zeit brauchen. Ob das reicht, zeigt die Dauer im Anfrageprotokoll.

## P13 – Aufteilung

| Teil | Aufgabe |
|---|---|
| `core.ai` | Bilder in `AiRequest` (Daten und Medientyp), im echten Client als Bild-Block der Nachricht, im Fake mit fester Beispiel-Lektion; neue Anfrageart; Zeitgrenze je Anfrage. Arbeitsanweisung und Schema als Asset. |
| `core.learner` | Prüfung der Antwort (P3.1), Zuordnung zum Lexikon (P3.2), Satzprüfung mit den Abweichungen aus P6.3 auf Basis von `AiContentChecker`, akzeptierte Antworten und Bewertung (P7.1). JVM-Unit-Tests. |
| `core.session` | Übungsfolge der Lektion (P7.2), Werte in `PhotoLessonRules`. JVM-Unit-Tests. |
| `core.data` | Lektionen in der Inhalts-DB, Lexikon-Wünsche in `personal.db` mit Migration, Protokolle in der Lerner-DB mit Migration, Vormerken über die vorhandene Warteliste, Aufbereitung des Bilds (P9.1), Export (P5.3). |
| `core.ui` | Bereich „Foto“: Hinweis, Aufnahme und Auswahl, Vorschau, Warten, Ergebnis, Übungen, Liste der Lektionen, „Lexikon-Wünsche“ unter „Meine Wörter“. |
| `lang.api`, `lang.es` | Sprachspezifische Teile der Arbeitsanweisung, Wortarten, Zerlegung und Anzeige der Zellen (vorhanden). |
| `tools/lexicon` | Übernahme exportierter Wünsche in die Rohliste (P5.4). |

Die Abhängigkeitsregel bleibt (CLAUDE.md): `core` kennt nur `lang.api`.

## P14 – Bewusst nicht im ersten Ausbau

- **Fotos ohne Netz aufheben und später verarbeiten:** verworfen zugunsten des einfachen Ablaufs (P8, Entscheidung des Entwicklers). Wieder prüfen, wenn Person A oft ohne Netz fotografiert.
- **Foto in der Lektion behalten:** verworfen (P9.2, Entscheidung des Entwicklers).
- **Lernstand aus der Foto-Lektion:** verworfen (P3.3); Wiederaufnahme nur nach Auswertung des Lektionsprotokolls.
- **Ausschnitt wählen, mehrere Fotos zu einer Lektion:** erst, wenn Fotos mit zu viel Inhalt häufig sind.
- **Grammatik-Einheiten aus Fotos** vormerken oder üben (P6.4).
- **Längere Texte vom Foto verstehen:** geregelt im Modus „Text lesen“ (doc-15); die Foto-Lektion bleibt bei höchstens 6 kurzen Texten.
- **Texte vom Foto als Satzvorrat** für das Training (doc-12 I2.4) oder als Beispielsätze des Lexikons (P5.4).
- **Automatische Übermittlung der Sammelliste** an den Entwickler (P5.3): bräuchte ein Backend (doc-3 E16).
- **Schwedisch:** folgt mit dem Ausbau für Schwedisch.

## P15 – Umsetzungs-Tasks (Meilenstein m-2)

Angelegt mit SG-53, Reihenfolge nach Abhängigkeit. SG-92, SG-93 und SG-94 sind unabhängig voneinander umsetzbar:

1. **SG-92** Fotos als Bild an die KI senden, verkleinert und ohne Metadaten (P2.1, P9.1, P12; `core.ai`, Aufbereitung des Bilds).
2. **SG-93** Antwort zu einem Foto im Kern prüfen, dem Lexikon zuordnen und als Lektion planen (P3.1, P3.2, P6.3, P7.1, P7.2). Reine Fachlogik mit Unit-Tests.
3. **SG-94** Sammelliste fehlender Wörter für die Lexikon-Erweiterung mit Export (P5.1–P5.3, `personal.db`).
4. **SG-95** Foto-Lektion in der App: aufnehmen, Ergebnis prüfen, vormerken und üben (P1, P3.3, P4, P6.2, P7, P8, P9.2, P9.3, P10, P11). Braucht SG-92 bis SG-94.
5. **SG-96** Exportierte Lexikon-Wünsche mit einem Werkzeug in die Rohliste übernehmen (P5.4). Braucht SG-94; genutzt bei SG-34.
