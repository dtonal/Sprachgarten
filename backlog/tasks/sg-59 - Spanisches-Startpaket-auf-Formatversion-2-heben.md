---
id: SG-59
title: Spanisches Startpaket auf Formatversion 2 heben
status: Done
assignee:
  - '@claude'
created_date: '2026-12-18T07:03:52Z'
updated_date: '2026-12-18T16:28:56Z'
labels:
  - lexikon
  - daten
  - ki
milestone: m-2
dependencies:
  - SG-58
documentation:
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
  - >-
    backlog/docs/konzept/doc-7 -
    Sprachgarten-–-Austauschformat-für-Lexikon-Daten.md
priority: high
type: task
ordinal: 45800
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die angereicherten Einträge des Startpakets bekommen Kennzeichnung (units je Beispielsatz) und Formangaben (inflection) nach doc-7 F10 und doc-11 G16.1. Arbeitsanweisung der Anreicherung erweitern, Nachanreicherung per Batch (submit und collect führt nur der Entwickler aus), Gegenprüfung und Abgleich aus dem Werkzeug, Übernahme, Sicherung. IDs, Bedeutungen und Sätze bleiben unverändert. Die Einschränkung aus SG-47 entfällt für künftige Sätze. Die erweiterte Arbeitsanweisung gilt danach auch für SG-34.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Die Arbeitsanweisung verlangt Kennzeichnung und Formangaben nach doc-7 F10 und behandelt feste Wendungen als Chunk (doc-11 G11.3)
- [x] #2 Alle angereicherten Einträge des Startpakets haben Formatversion 2, die Gegenprüfung meldet keine Fehler, Warnungen sind gesichtet
- [x] #3 Die Abdeckung entlang der Progression ist mit der neuen Kennzeichnung neu berechnet und in doc-11 G5 nachgetragen (nur Zahlen)
- [x] #4 Die private Sicherung ist aktualisiert (tools/lexicon/README.md, Abschnitt Sicherung)
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [x] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Private Ablage heben: upgrade_format.py auf es.json und sv.json (legt <sprache>.v1.json daneben), Sicherung.
2. Arbeitsanweisung (AC1): neuer Abschnitt Kennzeichnung und Formangaben in enrichment/anweisung.md nach doc-7 F10 und doc-11 G11 (units je Satz mit Basis-Einheit, Muster in festen Wendungen zählen nicht, G11.3), inflection mit paradigm/patterns/forms nach der Musterliste aus es_forms; Satzregel 5 (SG-47) für neue Sätze aufheben, pruefung.md entsprechend. Katalog es.catalog.json kommt in den Prompt.
3. Neue Batch-Art "label" (Nachanreicherung) in enrich_batch.py und lexicon_tools/batch.py: prepare-label schneidet die enriched-Einträge des Lexikons in Pakete (label-NNN.input.json, eigener Namensraum neben package-NNN). Das Modell antwortet nur mit id, inflection und units je Satz (in Satzreihenfolge); das Werkzeug setzt sie in die Einträge ein, so bleiben IDs, Bedeutungen und Sätze per Konstruktion unverändert. collect prüft: alle IDs genau einmal, Satzzahl passt, Schema v2, P10, P12 (Formtabellen) und P11-Fehler über das Lexikon mit eingesetzten Ergebnissen; Fehler lassen das Paket offen, Warnungen für die Sichtung. merge übernimmt geprüfte Pakete in lexicon/es.json. Unit-Tests ohne Netz wie test_batch.py.
4. Dry-Run vorbereiten (submit --kind label --dry-run), Befehle für den Entwickler: submit und collect (API-Key nur im eigenen Terminal).
5. Ergebnisse prüfen, Fehler beheben (Nachlauf oder Handkorrektur), merge, check_units.py: keine Fehler, Warnungen und P13 (Jehle) sichten (AC2).
6. Abdeckung (AC3): Auswertung je Einheit und entlang der Progression aus der Kennzeichnung (Funktion im Werkzeug, getestet), Zahlen in doc-11 G5 nachtragen.
7. Echtes Lexikon mit build_db.py --version <n+1> bauen, App mit echtem Lexikon im Emulator starten, LexiconAssetInstrumentedTest; README (Nachanreicherung, Hinweis zum Übergang entfernen), Sicherung (AC4).
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-18 Zwischenstand:
- Private Ablage mit upgrade_format.py auf Formatversion 2 gehoben (es.v1.json, sv.v1.json daneben): 415 Sätze ohne units, 190 Einträge ohne inflection.
- Werkzeug: Batch-Art label (prepare/submit/collect/check/merge) mit lexicon_tools/label.py. Das Modell liefert nur id, inflection und units je Satz; das Werkzeug setzt sie ein, IDs, Bedeutungen und Sätze bleiben per Konstruktion unverändert, merge prüft das erneut. Fehler (Schema, P10, P11, P12) blockieren den Merge, Behebung von Hand in label-NNN.output.json.
- Prompt für Spanisch um Katalog und doc-11 G1, G3, G11, G12 ergänzt (gilt auch für enrich/review, damit SG-34 gleich in v2 anreichert).
- Arbeitsanweisung: Abschnitt Kennzeichnung und Formangaben; Satzregel 5 (SG-47) für Spanisch aufgehoben, Präsens/Infinitiv bevorzugt, möglichst ein Infinitiv-Satz je Verb (doc-11 G11.4). Schwedisch unverändert.
- Abdeckung (doc-11 G5) im Bericht von check_units.py (lexicon_tools/coverage.py).
- 6 Label-Pakete vorbereitet (288 Einträge, 415 Sätze), Dry-Run geschrieben. Wartet auf submit/collect durch den Entwickler.
- Beobachtung: hay que und tener que stehen im Lexikon als feste Wendungen; nach G11.3 zählt ihr Muster nicht, die Gegenprüfung nimmt sie aus. Die Katalog-Einheit es.verb.tener-que wird dadurch in Lexikon-Sätzen nie gekennzeichnet. Dem Entwickler gemeldet.

2026-12-18 Nachanreicherung und Abschluss:
- Batch label (6 Pakete) vom Entwickler abgeschickt und abgeholt, geschätzte Kosten 1,44 USD. Alle Antworten passten zur Struktur.
- Erste Prüfung: 63 Fehler. Ursachen:
  1. Werkzeugfehler: Das Modell bekam nur die angereicherten festen Wendungen, die Gegenprüfung nimmt aber alle nicht veralteten aus (auch raw: no sé, por la noche, nos vemos, todos los días ...). label.phrases angeglichen (mit Test); 36 Kennzeichnungen innerhalb fester Wendungen entfernt.
  2. Lücken des Modells, von Hand ergänzt: al (genus-artikel), vacaciones (plural), Tienes que (stamm-ie, tener-que), haber imp.3sg/3pl haya/hayan mit imp-unreg, dar imp.3pl den.
  3. 21 Fehlalarme bei mehrdeutigen Wörtern. Entscheidung des Entwicklers: Prüfung schärfen. es_unitcheck: Formen, die nur für raw-Einträge aus den Regeln abgeleitet sind (cansado, pescado, tarde von tardar), und Wörter, die zugleich ein Eintrag ohne Formtabelle sind (mucho als Adverb, gracias, solo), zählen nur als möglich. Test ergänzt, doc-11 G12 nachgetragen. español/alemán ohne Artikel als es.nomen.genus-artikel gekennzeichnet.
- Sichtung der Warnungen: 7 weitere Korrekturen (nomen.plural in todos los días, verb.reflexiv in nos vemos raus; adj.kongruenz bei caro/barato rein); überflüssige forms bei ver (dabei praes-unreg und indef-unreg entfernt) und dar entfernt. Übrige 106 P11-Warnungen gesichtet: 64 Wörter ohne Formtabelle (raw), Rest Hinweis-Einheiten, bei denen die Kennzeichnung des Modells stimmt (z. B. voy a Madrid ist kein persönliches a). Formwarnung zu dar imp.3pl den bleibt, die Form ist nötig.
- check_units.py: P12 0, P11-Fehler 0, P13 0 Abweichungen bei 78 Verben; nicht in der Jehle-Datenbank: haber, cambiar, existir, von Hand geprüft (richtig, bei haber imp.2sg ha statt des kaum gebrauchten he; keine Einheit übt es).
- Abdeckung in doc-11 G5 neu (nur Zahlen, G4 zitierte Werte angepasst, ein Satz zur Herkunft): 42 von 50 Einheiten, im Mittel 3,6 Einheiten je Satz.
- Echtes Lexikon Version 4 gebaut (Room-Schema 3, 2730 Formzellen). App mit echtem Lexikon im Emulator: Start und Sitzung laufen (captures/sg-59/01-03), connectedDebugAndroidTest grün.
- Sicherung: sprachgarten-lexikon-2026-12-18-2.zip in Drive, Größe gleich, nur Besitzer.
- Offen, nicht Teil dieses Tasks: hay que und tener que sind feste Wendungen, die Einheit es.verb.tener-que wird dadurch nur bei Formen außerhalb der bekannten Wendungsformen gekennzeichnet (1 Satz). Dem Entwickler gemeldet.
- DoD 1-3: assembleDebug, testDebugUnitTest, spotlessCheck, lint grün (kein App-Code geändert). DoD 4: keine UI-Änderung; Start mit echtem Lexikon im Emulator geprüft. DoD 6: Diff ohne private Daten, Lexikon-Inhalte nur in der privaten Ablage.

### Review SG-59 (Projektmanager, 2026-12-18)

Geprüft: Branch sg-59-startpaket-formatversion-2, Stand 4c5e10f

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | Hinweis |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- keine

Hinweise:
- K2: AC3 verlangt in doc-11 G5 „nur Zahlen“. Zusätzlich steht ein Satz zur Herkunft der Zahlen im Absatz „Methode“, und die in G4 Punkt 2 zitierten Anteile sind angepasst. Beides ist in den Notizen genannt und für den Zweck gleichwertig. Der Absatz „Methode“ beschreibt nun zuerst das alte einmalige Skript und danach die Kennzeichnung als Quelle; das liest sich widersprüchlich (doc-11 Zeile 157). AC2 und AC4 betreffen die private Ablage und sind nur über die Notizen belegt (P12 0, P11-Fehler 0, P13 0, Sicherung vom 18.12.2026).
- K4: Der Diff ändert keine Dateien unter app/, gradle/, *.gradle.kts oder .editorconfig, Gradle-Prüfungen entfallen. Er ändert tools/lexicon/. Eigener Lauf `python -m unittest discover -s tools/lexicon`: die Fehler im Lauf sind ModuleNotFoundError für jsonschema im System-Python; der Aufruf mit dem venv-Python (D:/workspace/android/Sprachgarten-venv/Scripts/python.exe) wird vom Bash-Wächter des Projektmanagers blockiert. Die Notizen nennen keinen Lauf der Lexikon-Tests. Vor dem Merge das Ergebnis der Lexikon-Tests in der CI (gh pr checks) abwarten und in der PR-Beschreibung unter „Prüfung“ nennen.
- K10: Offener Punkt „hay que und tener que sind feste Wendungen, es.verb.tener-que wird dadurch fast nie gekennzeichnet“ steht in den Notizen nur als „Dem Entwickler gemeldet“, ohne Task-Verweis. Der Entwickler entscheidet, ob dafür ein Folge-Task auf main angelegt wird.
- K13 (Lesbarkeit): tools/lexicon/check_units.py Docstring Zeile 13 bis 15: der neue Punkt zur Abdeckung steht vor dem Satz „The database is …“, der zum Jehle-Abgleich gehört; der Satz bezieht sich jetzt scheinbar auf die Abdeckung. tools/lexicon/enrich_batch.py in cmd_status: `cost =sum(` ohne Leerzeichen nach dem Gleichheitszeichen.
- K13 (Logik geprüft, ohne Befund): label.apply_answer prüft IDs, Doppelte, Satzzahl und Typen und verwirft das Ergebnis bei Fehlern; check_result vergleicht ohne units und inflection mit dem Lexikon, sodass IDs, Bedeutungen und Sätze unverändert bleiben müssen; cmd_merge_label schreibt label-log.tsv direkt nach jeder Übernahme, sodass label_state und _labelled_others für das nächste Paket stimmen; label_numbers schneidet die Nummer aus label-NNN korrekt aus. Die Schärfung in es_unitcheck (abgeleitete Formen und plain_words nur als mögliche Fundstelle) schwächt die Prüfung bewusst, z. B. fehlt bei „mucho dinero“ ohne es.det.mengen kein Fehler mehr; das ist die in der Sitzung getroffene und in doc-11 G12 dokumentierte Entscheidung des Entwicklers, Test in test_es_unitcheck.py. coverage.py: Einheiten ausserhalb des Katalogs machen einen Satz nie nutzbar, leere Daten sind abgefangen; Tests in test_coverage.py.

REVIEW-ERGEBNIS: BESTANDEN

Nach dem Review: Hinweise K13 behoben (Docstring-Reihenfolge in check_units.py, Leerzeichen in enrich_batch.py) und Absatz Methode in doc-11 G5 klarer formuliert. Lexikon-Tests lokal mit venv-Python: python -m unittest discover -s tools/lexicon, 173 Tests OK; Hook-Tests 7 OK. K10: Folge-Task zu hay que/tener que entscheidet der Entwickler.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Spanisches Startpaket auf Formatversion 2 gehoben: alle 415 Sätze der 299 angereicherten Einträge gekennzeichnet (units), 201 Einträge mit Formangaben (inflection). Neue Batch-Art label in enrich_batch.py (Modell liefert nur units und inflection, IDs, Bedeutungen und Sätze bleiben per Konstruktion unverändert), Arbeitsanweisung um Kennzeichnung und Formangaben erweitert (gilt auch für SG-34), Gegenprüfung für mehrdeutige Wörter geschärft, Abdeckung im Bericht von check_units.py und in doc-11 G5. Echtes Lexikon Version 4 gebaut und im Emulator geprüft, Sicherung in Drive.
<!-- SECTION:FINAL_SUMMARY:END -->
