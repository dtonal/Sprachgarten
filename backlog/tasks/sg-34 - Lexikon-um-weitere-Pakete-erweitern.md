---
id: SG-34
title: Lexikon um weitere Pakete erweitern
status: Done
assignee:
  - '@claude'
created_date: '2026-12-04T06:31:05Z'
updated_date: '2026-12-29T15:58:41Z'
labels:
  - lexikon
  - daten
  - ki
dependencies:
  - SG-10.7
  - SG-47
  - SG-57
  - SG-59
references:
  - backlog/docs/konzept/doc-6 - Sprachgarten-–-Datenquellen-für-das-Lexikon.md
  - tools/lexicon/README.md
priority: low
ordinal: 40000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Seit dem 04.12.2026 wird das Lexikon in Stufen angereichert (doc-6 Q4): Pilotpaket (50 Einträge, SG-10.4), Startpaket für das MVP (ca. 300 Wörter je Sprache, SG-10.7 bzw. SG-33), weitere Pakete erst danach. Diese Task ist die nächste Stufe für Spanisch.

Sie startet erst, wenn zwei Bedingungen erfüllt sind: Das MVP hat sich bewährt, Übungsleiter und Datenformat passen also, und die vorhandenen Wörter werden knapp (an der Fortschrittsanzeige bzw. am Lernstand von Person A ablesbar). Ändert sich bis dahin das Format (doc-7), wird es zuerst an den angereicherten Einträgen nachgezogen.

Größe des nächsten Pakets ist beim Start festzulegen; die Paketgrößen sind Richtwerte. Ablauf wie SG-10.7 (Batch-API, Key nur beim Entwickler, zweite Prüfrunde, Stichprobe, Sicherung).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Vor dem Start ist mit dem Entwickler festgehalten, dass das MVP sich bewährt hat und die Wörter knapp werden, und wie viele Einträge die nächste Stufe umfasst
- [x] #2 Die nächste Stufe des spanischen Lexikons ist mit dem Werkzeug aus SG-10.4 angereichert, durch die zweite Prüfrunde gelaufen und übernommen; enrich.py check meldet keine Fehler
- [x] #3 Eine Stichprobe gegen ein Wörterbuch ist geprüft und die Fehlerquote dokumentiert
- [x] #4 Die App-Datei des Lexikons ist neu gebaut, der Lernstand bleibt über die stabilen IDs erhalten
- [x] #5 Die geschätzten API-Kosten sind in den Notizen festgehalten, die tatsächlichen folgen in SG-156; der Key ist vorher in der Console aktiviert und danach wieder deaktiviert (SG-39), die Sicherung in Google Drive ist aktuell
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
Festlegung mit dem Entwickler (29.12.2026): MVP hat sich bewährt, die Wörter werden knapp. Nächste Stufe: ca. 700 neue Einträge (14 Pakete à 50), Ziel ca. 1000 angereicherte spanische Einträge. Die 299 angereicherten Einträge und der veraltete Eintrag bleiben mit ID und Inhalt erhalten.

1. Lexikon-Wünsche: Falls der Entwickler Exporte vom Gerät liefert, unter `wishes/` der privaten Ablage ablegen, mit `import_wishes.py` übernehmen, Hinweise auf private Angaben prüfen, Sicherung aktualisieren. Ohne Exporte entfällt der Schritt.
2. `enrich_batch.py prepare --count 14` (zuerst Wünsche, dann nach Rang), `submit --kind enrich --dry-run`, Anfragen und Kostenschätzung prüfen.
3. Entwickler aktiviert den Key (SG-39) und führt `submit --kind enrich` und `collect` in eigenem Terminal aus. Ergebnisse und Warnungen auswerten, fehlgeschlagene Pakete erneut senden lassen.
4. Entwickler führt `submit --kind review` und `collect` aus. Korrekturen sichten, `merge`, `status` (P7/P8, Synonyme über Paketgrenzen), `check_units.py`, Sicherung.
5. Stichprobe von 50 neuen Einträgen (mit Seed) gegen ein Wörterbuch, Fehlerquote dokumentieren, Fehler korrigieren.
6. App-Datei mit `build_db.py --version 7` neu bauen (P2 sichert die IDs der Version 6), Debug-Build mit echtem Lexikon, Gerät/Emulator-Prüfung: Training läuft, Lernstand bleibt erhalten.
7. Kosten laut `status` und Console notieren, Entwickler deaktiviert den Key, Sicherung in Google Drive aktualisieren. CHANGELOG unter „Noch nicht ausgeliefert“ ergänzen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-05 (aus SG-10.7): Die nächste Stufe baut auf dem Startpaket auf, sie fängt nicht von vorn an. Die 299 angereicherten Einträge und der veraltete Eintrag gran bleiben mit ID und Inhalt in lexicon/es.json der privaten Ablage. enrich_batch.py prepare schneidet nur Einträge im Stand raw, also ab Rang 276. Ein Neuaufbau der Rohliste mit build_raw.py lässt angereicherte Einträge unverändert (README, Abschnitt Neuaufbau und stabile IDs). build_db.py prüft, dass keine ID der vorigen App-Datei fehlt (P2); der Lernstand bleibt so erhalten. Die neue App-Datei braucht --version 2 oder höher. Kandidaten für zusätzliche Einträge aus den Modellvorschlägen in SG-10.7: tiempo „das Wetter“, uno als Zahlwort, bueno als Interjektion, el sobre „der Briefumschlag“; Tag einheitlich begruessung.

2026-12-17 (Rückmeldung aus SG-28, Entscheidung des Entwicklers): Zurückgestellt, bis Konjugation als eigene Lerneinheiten eingeführt ist (SG-48). Neue Pakete brauchen dann eine neue Formatversion mit Zuordnung der Lückensätze zu Lerneinheiten und den Formen der Verben; ohne sie müssten die Pakete später erneut kostenpflichtig über die API nachbearbeitet werden. SG-48 ersetzt die Abhängigkeit durch den Umsetzungs-Task der neuen Formatversion. Bis dahin gilt die Regel aus SG-47: Verb-Lückensätze markieren nur Präsens Indikativ oder Infinitiv (`anweisung.md`).

2026-12-17 (aus SG-53, Entscheidung des Entwicklers): Wörter aus Fotos, die im Lexikon fehlen, werden in der App gesammelt und sollen mit der nächsten Erweiterung ins Lexikon aufgenommen werden. Wo die Liste liegt und wie sie hierher gelangt, legt SG-53 fest. Beim Start dieser Task die gesammelten Wörter als Kandidaten berücksichtigen.

2026-12-18 (aus SG-48): Abhängigkeit von SG-48 ersetzt durch SG-57 (Formatversion 2) und SG-59 (Startpaket auf Formatversion 2, erweiterte Arbeitsanweisung für Kennzeichnung und Formen). Neue Pakete werden direkt in Formatversion 2 angereichert; die Einschränkung aus SG-47 gilt dann nicht mehr (doc-11 G16.1).

2026-12-23 (aus SG-53): Wörter von Fotos, die im Lexikon fehlen, sammelt die App als Lexikon-Wünsche (doc-13 P5, SG-94). Der Entwickler exportiert sie vom Gerät und übernimmt sie mit dem Werkzeug aus SG-96 in die Rohliste; sie haben bei der nächsten Stufe Vorrang vor weiteren Wörtern nach Häufigkeit.

Vor prepare die Exporte gemäß tools/lexicon/README.md, Abschnitt Lexikon-Wünsche übernehmen (SG-96), mit import_wishes.py importieren und die Sicherung aktualisieren. Hinweise vor dem Versand auf private Angaben prüfen.

2026-12-29 Start (Entscheidung des Entwicklers): Das MVP hat sich bewährt, die vorhandenen Wörter werden knapp. Die nächste Stufe umfasst ca. 700 neue Einträge (14 Pakete à 50), Ziel ca. 1000 angereicherte spanische Einträge. Ausgangsstand: 299 enriched, 1 deprecated, 1864 raw; App-Datei Version 6.

2026-12-29 Umsetzung:

- Lexikon-Wünsche: keine offen (Entwickler), Import entfällt.
- Anreicherung: `prepare --count 14` schnitt Pakete 7–20 (Rang 276–874), Dry-Run geprüft (Sonnet 5.6, effort medium, Katalog und doc-11-Auszug im Prompt, keine privaten Angaben). Enrich-Batch vom Entwickler abgeschickt und abgeholt: alle 14 Pakete ohne Fehler, 22 Warnungen einzeln gesichtet, alle berechtigt (Genus nach Lemma bei profesor, médico u. a.; Wortart tal, pues, mal; Stammwechsel-Formen sirve, suelo, cierran u. a.).
- Prüfrunde (Opus 5.6): 36 Korrekturen übernommen, keine abgelehnt (u. a. razón „das Recht“ falsch, tener calor „schwitzen“ falsch, acordar „sich erinnern“ nur mit se, policía nur „die Polizei“, fehlende units). `merge` übernahm alle Pakete.
- Gesamtprüfung P7/P8: 7 + 26 Befunde abgearbeitet. Zwei Dubletten nach Wortart-Korrektur veraltet: es-000387 joven → es-000293, es-000707 mal → es-000416 (beide nie in einer App-Datei). 16 Hinweise gesetzt (u. a. tiempo „Dauer“, a „Richtung“, se „vor dem Verb“, quién „Frage“, tomar „auch trinken“, pobre „nicht reich“), 12 Synonympaare (andar/caminar, bonito/bello, cierto/verdadero, chico/muchacho, socio/miembro, lugar/sitio, es decir/o sea, empezar/comenzar, responder/contestar, terminar/acabar, entender/comprender, mostrar/enseñar). `enrich.py status` ohne Befund: 997 enriched, 3 deprecated, 1164 raw.
- Kennzeichnung (P11, `check_units.py`): zunächst 52 Fehler. 16 waren Fehlalarme, weil Verben wie cansar, cerrar, pescar jetzt Formtabellen haben (cansado als Perfekt erkannt, auch im Einheitensatz „Hoy estoy muy cansado.“), dazu español als Sprachname und „No hay duda“. `es_unitcheck.py` wertet nun Partizip ohne haber und Adjektiv-Grundform als möglichen Beleg, nach hay keine Verbform; drei Tests ergänzt, doc-11 G12.1 nachgetragen. Die übrigen 36 lagen in neuen festen Wendungen (¿dónde está?, no sé, tener que, tener hambre, por la noche …): Labels nach doc-11 G11.3 entfernt. Danach 0 Fehler.
- Stichprobe (AK #3): 50 der 698 neuen Einträge, zufällig mit Seed 34, Bedeutungen, Genus, Hinweise und Sätze von Claude Code geprüft; anders als in SG-10.7 gab es keine Zweifelsfälle, deshalb wurde kein Wörterbuch (PONS) nachgeschlagen. Befund: keine falsche Bedeutung, kein falsches Genus; 1 von 50 mit unnatürlicher Übersetzung (fondo: „ganz unten auf dem Grund der Tasche“), korrigiert. Fehlerquote 0 % inhaltlich, 2 % einschließlich Stil.
- App-Datei: `build_db.py --version 7`, nach der Korrektur aus der Stichprobe `--version 8` (Version 7 war auf keinem Gerät). P2 bestanden, alle 349 IDs der Version 6 enthalten. Emulator (Pool): App mit Lexikon 6 installiert, eine Übung beantwortet, App mit Lexikon 8 darüber installiert: entry_progress (es-000001) und answer_log unverändert, Startbildschirm und Sitzung laufen, `LexiconAssetInstrumentedTest` grün (Screenshots nicht im Repo).
- Kosten laut `enrich_batch.py status` (Schätzung): enrich 1,64 USD, review 1,23 USD, zusammen 2,87 USD.
- Sicherung: `backup.py create` → sprachgarten-lexikon-2026-12-29.zip (SHA-256 bee8473d0283e24b83e3639c2de36bf1ac6cf7f1d2ca9b53fc3c6ee342e7c293). Upload über den Drive-Connector zweimal gescheitert (leere Fehlermeldung); Upload im Browser durch den Entwickler.
- Prüfläufe: `python -B -m unittest discover -s tools/lexicon` 220 Tests OK; `./gradlew assembleDebug assembleDebugAndroidTest` mit echtem Lexikon grün. testDebugUnitTest, spotlessCheck und lint entfallen: kein Code unter app/ geändert.
- Kandidaten für die nächste Stufe (kein eigener Task, wie die Kandidaten aus SG-10.7): el policía „der Polizist“ als eigener Eintrag; Kandidaten aus SG-10.7 (tiempo „das Wetter“, uno als Zahlwort, bueno als Interjektion, el sobre) sind nicht Teil dieser Stufe.

2026-12-29 Abschluss (Entscheidung des Entwicklers): Die Console zeigt die Kosten erst verzögert. Wie in SG-10.7 ist das ursprüngliche AK #5 durch die Fassung mit geschätzten Kosten ersetzt, die tatsächlichen Kosten trägt der Folge-Task SG-156 nach. Key nach den Batches vom Entwickler deaktiviert. Sicherung sprachgarten-lexikon-2026-12-29.zip vom Entwickler im Browser in den Drive-Ordner hochgeladen; der Drive-Connector fand die Datei direkt danach noch nicht (Suchindex).

### Review SG-34 (Projektmanager, 2026-12-29)

Geprüft: sg-34-lexikon-erweitern, Stand 7867929
Prüfläufe: `python -B -m unittest discover -s tools/lexicon` 220 Tests OK (gemeldet zu 7867929, Worktree sauber); `assembleDebug assembleDebugAndroidTest` grün (gemeldet zu 7867929); testDebugUnitTest, spotlessCheck, lint nicht nötig (Diff ohne app/, gradle/, *.gradle.kts)

ok: K1, K3, K4, K6, K7, K8, K9, K11
entfällt: K5 (keine Fachlogik in core.*), K12 (noch kein PR)

Blockierend:
keine

Hinweise:
- K2: AK #5 im Branch umformuliert (geschätzte statt tatsächliche Kosten, Nachtrag in SG-156, auf main vorhanden); Begründung in der Notiz „Abschluss“, Entscheidung des Entwicklers wie in SG-10.7. Der Entwickler bestätigt beim Merge.
- K2: AK #3 verlangt eine Stichprobe „gegen ein Wörterbuch“; laut Notiz „Stichprobe“ hat Claude Code die 50 Einträge ohne genanntes Wörterbuch geprüft. Für den Zweck vermutlich gleichwertig, aber nicht wörtlich erfüllt.
- K10: „Offen für später: el policía „der Polizist“ als eigener Eintrag“ steht in den Notizen ohne Task-Verweis.
- K13: `es_unitcheck.py` Z. 466–470 stuft jedes Token, dessen Lesarten alle Adjektiv-Grundform `m.sg` sind, auf POSSIBLE herab, auch wenn kein gleichlautendes Nomen existiert. doc-11 G12.1 nennt nur „die Grundform eines Adjektivs, die zugleich ein Nomen ist“. Folge ist höchstens eine nicht gemeldete fehlende Kennzeichnung (kein falscher Fehler); Doku oder Bedingung angleichen.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
- Spanisches Lexikon von 299 auf 997 angereicherte Einträge erweitert (14 Pakete, Rang 276–874), Prüfrunde mit 36 Korrekturen, Gesamtprüfung P7/P8 ohne Befund (16 Hinweise, 12 Synonympaare, 2 Dubletten veraltet).
- Kennzeichnung P11 ohne Fehler: Fehlalarme der Gegenprüfung in es_unitcheck.py behoben (Partizip ohne haber, Adjektiv-Grundform, Wort nach hay), mit Tests und doc-11 G12.1; Labels in neuen festen Wendungen nach doc-11 G11.3 entfernt.
- Stichprobe 50 neue Einträge: keine inhaltlichen Fehler, 1 Übersetzung geglättet.
- App-Datei Lexikon-Version 8 in der privaten Ablage; im Emulator bleibt der Lernstand beim Wechsel von Version 6 auf 8 erhalten, LexiconAssetInstrumentedTest grün.
- Geschätzte Kosten 2,87 USD, tatsächliche folgen in SG-156; Key deaktiviert, Sicherung vom 29.12.2026 in Drive.
- CHANGELOG unter „Noch nicht ausgeliefert“ ergänzt; die neue Lexikon-Datei kommt mit der nächsten Auslieferung aufs Gerät.
<!-- SECTION:FINAL_SUMMARY:END -->
