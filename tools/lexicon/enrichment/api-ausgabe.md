# Ausgabe bei der Anreicherung über die API

Dieser Teil ergänzt die Arbeitsanweisung, wenn ein Paket über die Claude-API angereichert wird (`enrich_batch.py`, doc-3 E15). Du hast keinen Zugriff auf Dateien und kannst keine Befehle ausführen. Die Abschnitte der Arbeitsanweisung zu Dateinamen, zum Bericht als Datei und zur Prüfung mit `enrich.py` erledigt das Skript für dich.

Die Nachricht enthält ein Paket als JSON-Dokument im Austauschformat. Antworte mit genau zwei Codeblöcken und sonst nichts:

1. Ein Block ```` ```json ```` mit dem vollständigen angereicherten Paket: dasselbe Dokument mit `formatVersion`, `language`, `variant`, `note` und allen Einträgen in derselben Reihenfolge, jeder im Stand `enriched` oder `deprecated`.
2. Ein Block ```` ```markdown ```` mit dem Bericht nach der Arbeitsanweisung (Abschnitt „Bericht“). Gibt es nichts zu berichten, schreibe „Keine Besonderheiten.“

Das JSON muss gültig sein: doppelte Anführungszeichen, keine Kommentare, kein Komma nach dem letzten Element. Schreibe Umlaute und Akzente direkt, nicht als Escape-Folgen.
