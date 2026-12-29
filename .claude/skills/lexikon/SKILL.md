---
name: lexikon
description: Lexikon-Werkzeuge von Sprachgarten unter tools/lexicon (private Ablage, build_db.py, Testlexikon, Anreicherung über die Claude-API, Sicherung in Google Drive). Laden, bevor Lexikon-Daten, das Lexikon-Asset, das Room-Schema der Lexikon-DB oder die Anreicherung bearbeitet werden.
---

# Lexikon-Werkzeuge

Vollständiger Ablauf: `tools/lexicon/README.md`. Diese Datei fasst die Regeln zusammen, die dabei immer gelten.

## Werkzeuge und Daten

- Python-Werkzeuge für die Lexikon-Aufbereitung liegen unter `tools/`. Tests: `python -m unittest discover -s tools/lexicon`, braucht `tools/lexicon/requirements.txt`.
- Quelldaten und erzeugte Listen liegen privat außerhalb des Repos in `../Sprachgarten-lexikon/` (doc-6 Q5).
- Nach jeder Änderung daran wird die Sicherung in Google Drive aktualisiert, Ablauf in `tools/lexicon/README.md`, Abschnitt „Sicherung“ (SG-10.6).
- Lexikon- und andere Fremddaten nur committen, wenn ihre Lizenz die Weitergabe erlaubt, mit Quellen- und Lizenzangabe. Sonst bleiben sie in `.gitignore` und privat abgelegt (SG-10.1).

## Lexikon-Asset bauen

Die App bekommt das Lexikon als SQLite-Asset `lexicon/lexicon.db` (doc-3 E8), gebaut von `tools/lexicon/build_db.py` (SG-10.5):

```
python tools/lexicon/build_db.py --test-lexicon --version <n>                       # Testlexikon -> app/testlexicon-assets/ (im Repo)
python tools/lexicon/build_db.py --data-dir ../Sprachgarten-lexikon --version <n>   # echtes Lexikon -> private Ablage
```

- Ins Repo kommt nur die Datei aus dem Testlexikon.
- Das echte Lexikon nimmt der Build, wenn `sprachgarten.lexiconAssets` in `local.properties` auf den Ordner `app-assets` der privaten Ablage zeigt (absoluter Pfad).
- Ändert sich das Room-Schema der Lexikon-DB, wird das Tool im selben PR angepasst und das Testlexikon neu gebaut.

## Anreicherung über die Claude-API (drittes Secret, doc-3 E15)

- Der Agent bekommt keinen Zugriff auf den API-Key: Eine Umgebungsvariable oder ein `ant auth login`-Profil wäre für den Agenten lesbar, weil er mit den Rechten des Entwicklers arbeitet.
- Deshalb führt nur der Entwickler die beiden Befehle mit API-Zugriff aus (`enrich_batch.py submit` und `collect`), in einem eigenen Terminal außerhalb von Claude Code bzw. Codex. Dort setzt er `ANTHROPIC_API_KEY` nur für diese Terminal-Sitzung, nie dauerhaft als Benutzer-Umgebungsvariable, nie als `ant auth login`-Profil, nie in einer Datei im Projektordner, nie in der CI und nie über das `!`-Präfix in einer Claude-Code-Sitzung.
- Der Agent erledigt alles ohne API-Zugriff: Pakete vorbereiten, `submit --dry-run`, Ergebnisse prüfen, übernehmen und sichern. Er nennt dem Entwickler die nötigen Befehle, führt `submit` und `collect` aber nicht selbst aus.
- In der Anthropic-Console begrenzt ein Ausgabenlimit die Kosten. Der Key dient nur diesem Zweck. Wird er nicht mehr gebraucht oder ist er möglicherweise offengelegt, widerruft ihn der Entwickler dort.
