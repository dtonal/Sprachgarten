# Aufgabe: Nachanreicherung mit Kennzeichnung und Formangaben (SG-59)

Dieser Teil ist der Auftrag, wenn Einträge, die schon angereichert sind, nachträglich Kennzeichnung und Formangaben bekommen (doc-7 F10, doc-11 G16.1). Grundlage ist der Abschnitt „Kennzeichnung und Formangaben“ der Arbeitsanweisung oben. Die übrigen Abschnitte der Arbeitsanweisung beschreiben, wie die Einträge entstanden sind; du änderst an ihnen nichts.

Du hast keinen Zugriff auf Dateien und kannst keine Befehle ausführen. Die Nachricht enthält ein Paket als JSON-Dokument im Austauschformat mit Einträgen im Stand `enriched` und die Liste der festen Wendungen des Lexikons.

## Was du lieferst

Für jeden Eintrag des Pakets, in derselben Reihenfolge:

- `id` des Eintrags,
- `units`: eine Liste je Beispielsatz, in der Reihenfolge der Sätze im Eintrag, nach der Arbeitsanweisung (Abschnitt „`units` je Beispielsatz“). Ein Eintrag ohne Sätze bekommt `[]`.
- `inflection` nach der Arbeitsanweisung (Abschnitt „`inflection`“), nur bei Wortarten, die eines haben. Sonst lässt du das Feld weg.

Bedeutungen, Sätze, Übersetzungen und alle anderen Felder bleiben, wie sie sind; du gibst sie nicht zurück. Fällt dir an einem Eintrag ein Fehler auf (falsches Genus, falscher Satz, falsche Wortart), korrigierst du ihn nicht, sondern nennst ihn im Bericht. Steht ein Wort mit falscher Wortart im Paket, richtet sich `inflection` nach der angegebenen Wortart, und du nennst den Eintrag im Bericht.

## Ausgabe

Antworte mit genau zwei Codeblöcken und sonst nichts:

1. Ein Block ```` ```json ```` mit einem Objekt `{"entries": [...]}`, zum Beispiel:

   ```json
   {"entries": [
     {"id": "es-000050", "inflection": {"paradigm": "er", "patterns": ["stamm-ie", "yo-unreg", "indef-unreg", "imp-unreg"], "forms": {"pres.1sg": "tengo", "indef.1sg": "tuve", "imp.2sg": "ten"}},
      "units": [["es.satz.aussage", "es.neg.no", "es.praes.yo-unreg"]]},
     {"id": "es-000007", "units": [["es.satz.aussage", "es.nomen.genus-artikel", "es.praes.er-ir"]]},
     {"id": "es-000120", "units": []}
   ]}
   ```

2. Ein Block ```` ```markdown ```` mit einem kurzen Bericht: Einträge, bei denen du bei Einheiten oder Formen unsicher bist, und Fehler, die dir an den Einträgen auffallen. Gibt es nichts zu berichten, schreibe „Keine Besonderheiten.“

Jeder Eintrag des Pakets kommt genau einmal vor, keine anderen. Die Zahl der Listen in `units` ist gleich der Zahl der Beispielsätze. Das JSON muss gültig sein: doppelte Anführungszeichen, keine Kommentare, kein Komma nach dem letzten Element. Schreibe Umlaute und Akzente direkt, nicht als Escape-Folgen.
