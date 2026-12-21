---
id: SG-60
title: Einführungskarten und Sätze je Einheit für Spanisch herstellen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-18T07:04:24Z'
updated_date: '2026-12-21T15:27:57Z'
labels:
  - lexikon
  - daten
  - ki
milestone: m-2
dependencies:
  - SG-58
  - SG-66
documentation:
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
priority: high
type: task
ordinal: 45900
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Nach doc-11 G10.3: Werkzeug und Arbeitsanweisung für Einführungskarten (Regel, Tabelle, Beispiele) und 15 bis 20 Sätze je Einheit mit Kennzeichnung und je nach Leiter Gegenform, falschen Varianten oder weiteren Reihenfolgen. Batch über die Claude-API (submit und collect nur durch den Entwickler), zweite Prüfrunde, automatische Prüfung, Prüfung der Karten durch den Entwickler, Stand reviewed. Ergebnis ist die Grammatik-Datei in der privaten Ablage.

Vor der Herstellung (Entscheidung des Entwicklers vom 18.12.2026, aus SG-66): Verstöße gegen doc-11 G10.3 (nicht erlaubte Einheiten, weniger als 5 Grundsätze) sind nur bei Einheiten mit Karte im Stand reviewed Fehler, bei draft Warnungen. Sonst bricht der Bau des echten Lexikons ab, solange eine Einheit unfertig ist, obwohl draft-Einheiten nach P15 gar nicht in die App kommen. check_units.py listet die Warnungen weiter vollständig. Umsetzung in check_document (tools/lexicon/lexicon_tools/es_unitcheck.py) mit Tests, doc-11 G10.3 und doc-7 P11 anpassen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Arbeitsanweisung und Werkzeug liegen unter tools/lexicon/, die automatische Prüfung nach doc-11 G10.3 Punkt 4 ist mit Unit-Tests abgedeckt
- [x] #2 Für alle 50 Einheiten gibt es eine Karte und mindestens 15 Sätze, davon mindestens 5 nur mit der Einheit, ihren Voraussetzungen und dem Grundvorrat (doc-11 G10.3); die Gegenprüfung meldet keine Fehler
- [x] #3 Alle Karten und Sätze sind durchgesehen (vom Entwickler oder in seinem Auftrag von Claude Code, doc-11 G10.3 Punkt 6), der Entwickler hat die Freigabe entschieden und die Karten stehen auf reviewed; Befunde stehen in den Task-Notizen
- [x] #4 Die private Sicherung ist aktualisiert
- [x] #5 Verstöße gegen doc-11 G10.3 sind nur bei Einheiten mit Karte reviewed Fehler, bei draft Warnungen; mit Unit-Tests abgedeckt, doc-11 G10.3 und doc-7 P11 angepasst
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Schwere nach Kartenstand (AC #5): check_document in es_unitcheck.py meldet Verstöße gegen doc-11 G10.3 (nicht erlaubte Einheiten, zu wenige Grundsätze) bei Karten im Stand reviewed als Fehler, bei draft als Warnung; check_units.py listet weiter alle. Unit-Tests, doc-11 G10.3 und doc-7 P11 anpassen.
2. Arbeitsanweisung für Karten und Sätze je Einheit unter tools/lexicon/ (nach dem Muster von enrichment/anweisung.md und pruefung.md): Eingabe je Einheit aus Katalog, Voraussetzungen, Grundvorrat und Wortliste des Startpakets.
3. Werkzeug für Pakete, Batch (submit/collect nur durch den Entwickler, dry-run durch Claude), zweite Prüfrunde und Übernahme in die Grammatik-Datei der privaten Ablage.
4. Automatische Prüfung nach doc-11 G10.3 Punkt 4 (Länge, Markierung und Ablenker, Wortschatz, Kennzeichnung) mit Unit-Tests (AC #1).
5. Erzeugung für alle 50 Einheiten, Gegenprüfung ohne Fehler (AC #2); Prüfung der Karten und Stichprobe durch den Entwickler, Stand reviewed (AC #3).
6. Private Sicherung aktualisieren (AC #4), Abschluss nach DoD, Review durch den projektmanager, PR.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Schritt 1 (AC #5): check_document in es_unitcheck.py meldet Verstöße gegen doc-11 G10.3 (nicht erlaubte Einheiten in Sätzen je Einheit und Kartenbeispielen, weniger als 5 Grundsätze) nur bei Karte reviewed als Fehler, bei draft als Warnung. Fehler der Kennzeichnung (G12) bleiben auch bei draft Fehler. Tests: Fehler bei reviewed, Warnungen bei draft, Kennzeichnungsfehler in draft-Sätzen bleiben Fehler. doc-11 G10.3 (Schwere mit Begründung) und G12 (Umsetzung) sowie doc-7 Feld sentences und P11 angepasst. Lexikon-Tests: 175 grün (in einer venv mit tools/lexicon/requirements.txt; im System-Python fehlt jsonschema).

Schritt 2 bis 4 (AC #1): Arbeitsanweisungen tools/lexicon/units/anweisung.md (Herstellung) und pruefung.md (zweite Prüfrunde), Funktionswörter units/funktionswoerter.es.txt. Werkzeug units_batch.py (prepare, submit, collect, check, merge, status) mit lexicon_tools/unitmake.py: Eingabe je Einheit, Anfragen, Übernahme der Prüfkorrekturen, automatische Prüfung nach doc-11 G10.3 Punkt 4, Merge in grammar/es.json als draft. es_unitcheck.check_unit_item herausgelöst, damit die automatische Prüfung G10.3 auch bei draft streng prüfen kann. Festlegungen des Entwicklers vom 21.12.2026 (eine Anfrage je Einheit, markierte Form aus den Formtabellen, 18 Sätze mit 7 Grundsätzen, 2 falsche Varianten, Längen) in doc-11 G10.3 unter Umsetzung (SG-60). Befund beim Bau: In den Formtabellen gehört zu es.verb.estar-gerundio nur die Zelle ger und zu es.nomen.genus-artikel die Singularform des Nomens; die Anweisung markiert deshalb das Gerundium allein bzw. den Artikel (Hinweis für SG-64: Ablenker für den Artikel kommen nicht aus einer Formtabelle). README-Abschnitt Karten und Sätze je Einheit. Tests: 20 neue in tests/test_unitmake.py, Lexikon-Tests 195 grün. prepare für alle 50 Einheiten und submit --kind make --dry-run in der privaten Ablage gelaufen (50 Anfragen, System-Prompt rund 77.000 Zeichen).

Probelauf 21.12.2026 (4 Einheiten, eine je Leiter: es.praes.ar, es.adj.kongruenz, es.neg.no, es.indef.perf-kontrast; 0,73 USD geschätzt): Inhalte gut (Regeln verständlich, Sätze natürlich, Verteilung nach Anweisung, ehrliche Berichte). Fehler nur durch español als Sprachname (Gegenprüfung wertet es als Adjektiv/Nomen ohne Artikel), 4 Stellen von Hand ersetzt. Nachgezogen: Anweisung verbietet Sprachnamen ohne Artikel; Carlos aus den Namen gestrichen (Gegenprüfung liest car + los als Infinitiv mit Pronomen), in den Probe-Ergebnissen durch Pablo ersetzt; automatische Prüfung blendet Lücken-Warnungen aus, die nur Namen und Orte der Liste betreffen, und die Warnung zur Kontrast-Einheit selbst (keine eigene Erkennung, doc-11 G12). Danach: 0 Fehler, 2 Warnungen (a vor Ortsnamen als möglicher a-personal-Hinweis). Für die zweite Prüfrunde offen: Regel zu Adjektiven auf Konsonant bei español/española (es.adj.kongruenz).

Hauptlauf 21.12.2026: Herstellung 46 Einheiten (9,33 USD geschätzt), 4 davon am Ausgabelimit gescheitert (es.praep.a-personal, es.pron.stellung, es.satz.inhalt, es.satz.kausal-temporal: 32.000 Tokens fast ganz für das Nachdenken), Prüfrunde 46 Einheiten (3,64 USD), bisher 13,70 USD. Nach der Prüfrunde 22 Fehler in 8 Einheiten, davon die meisten Fehlalarme. Entscheidung des Entwicklers: Variante a, in den Sätzen einer Einheit ist das eigene Muster in einer festen Wendung (tener que, hay que) nur eine Warnung (doc-11 G11.3). Gegenprüfung ergänzt: Infinitive mit drei Buchstaben über die Verb-Lemmata, no vor hay sicher, no vor fester Wendung möglich. Von Hand korrigiert (vermerkt in den notes.md der Einheiten): es.imperativ.usted (stamm-ie ergänzt), es.satz.relativ (mi amigo), es.verb.hay (hay un coche), es.verb.ir (al: Kartenbeispiel ersetzt, Artikel-Einheit ergänzt), es.verb.ser-estar-adj (Kartenbeispiel sola statt abierto). Automatische Prüfung: Kontrast bei ser/estar aus zwei Verben erlaubt, a vor Orten der Liste ausgeblendet; UNIT_MAX_TOKENS 64000. Danach alle 46 Einheiten 0 Fehler, 149 Warnungen (vor allem Hinweis-Einheiten, Imperative mit Pronomen, Zustandsadjektive außerhalb des Startpakets für es.verb.ser-estar-adj).

Nachlauf 21.12.2026: die 4 am Ausgabelimit gescheiterten Einheiten mit UNIT_MAX_TOKENS 64000 neu hergestellt (1,26 USD) und geprüft (0,34 USD, 3 Korrekturen), 0 Fehler. Alle 50 Einheiten per merge in grammar/es.json übernommen, alle Karten draft. check_units.py über das ganze Lexikon: 0 Fehler. Gesamtkosten geschätzt 15,30 USD. Sicherung sprachgarten-lexikon-2026-12-21.zip (SHA-256 549669d7…) in Drive hochgeladen, Größe geprüft. Offen: Durchsicht der Karten durch den Entwickler (AC #3), danach erneute Sicherung.

Durchsicht aller 50 Karten und aller Sätze (ca. 900) durch Claude Code im Auftrag des Entwicklers, 21.12.2026: Spanisch, deutsche Übersetzungen, Regeln, Tabellen, falsche Varianten, Kennzeichnung. Befunde, alle behoben und in den notes.md der Einheiten vermerkt: es.det.possessiv ohne vuestro/vuestra (Regel und Tabelle ergänzt); es.satz.si-praes Kartenbeispiel 2 unidiomatisch (Esperamos si …, ersetzt); es.imperativ.usted Sätze 2 und 7 mit vayan/estén, die die Regel nicht erklärt (ersetzt); es.verb.estar-gerundio Satz 10 diciendo (ersetzt); wörtliche Wiederholungen von Kartenbeispielen in es.frage.janein (Satz 0) und es.verb.estar-gerundio (Sätze 0, 1) ersetzt. Bekannte Lücke der Gegenprüfung: sé (saber) und hace (hacer) haben keine Formtabelle; es.satz.inhalt Satz 10 und es.satz.si-praes Satz 9 bleiben deshalb ohne es.praes.yo-unreg bzw. es.praes.er-ir. Kleinigkeit ohne Änderung: die Regel von es.imperativ.pron erklärt die Akzente nur für tú, die usted-Sätze 16–18 zeigen sie trotzdem richtig. Sonst keine sprachlichen Fehler gefunden. Danach check aller Einheiten und check_units.py über das ganze Lexikon: 0 Fehler. Hinweis: Herstellung, Prüfrunde und Durchsicht stammen von Claude-Modellen; eine unabhängige menschliche Prüfung ist das nicht.

Freigabe 21.12.2026: Der Entwickler hat entschieden, alle 50 Karten nach der Durchsicht durch Claude Code freizugeben; Claude Code hat sie in grammar/es.json auf reviewed gesetzt. doc-11 G10.3 Punkt 6 und AC #3 entsprechend angepasst. check_units.py danach (strenge Regeln für reviewed): 0 Fehler.

Sicherung sprachgarten-lexikon-2026-12-21-2.zip (SHA-256 92eb887a…) mit den freigegebenen Karten in Drive hochgeladen, Größe geprüft. DoD: assembleDebug, testDebugUnitTest, spotlessCheck und lint grün, Lexikon-Tests 201 OK. DoD #4 entfällt: keine Änderung an der App-Oberfläche; die Karten kommen erst mit dem nächsten Bau des echten Lexikons (Auslieferung nach doc-10) aufs Gerät, CHANGELOG-Eintrag dafür ergänzt. Keine privaten Daten im Diff (Lexikon-Inhalte bleiben in der privaten Ablage).

### Review SG-60 (Projektmanager, 2026-12-21)

Geprüft: Branch sg-60-einfuehrungskarten-saetze, Stand 0287158

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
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
- K4: Der Diff ändert keine Dateien unter `app/`, `gradle/` oder Build-Dateien; die Gradle-Prüfungen sind nach doc-5 nicht verlangt (die Notizen nennen sie trotzdem grün). Er ändert `tools/lexicon/`. Ein eigener Lauf von `python -m unittest discover -s tools/lexicon` war nicht aussagekräftig: Im System-Python fehlt `jsonschema`, die Tests brechen mit `ModuleNotFoundError: No module named jsonschema` ab (Umgebung, nicht Code). Der Aufruf über die venv mit allen Abhängigkeiten wird vom Bash-Wächter des Projektmanagers blockiert. Grundlage bleibt die Notiz „Lexikon-Tests 201 OK“; vor dem Merge den CI-Job (Tests der Lexikon-Werkzeuge) im PR prüfen.
- K10: Die Notizen nennen eine bekannte Lücke der Gegenprüfung ohne Task-Verweis: `sé` (saber) und `hace` (hacer) haben keine Formtabelle, daher bleiben es.satz.inhalt Satz 10 und es.satz.si-praes Satz 9 ohne es.praes.yo-unreg bzw. es.praes.er-ir (Implementation Notes, Abschnitt Durchsicht). Folge-Task auf `main` anlegen oder im PR unter „Hinweise für das Review“ nennen.
- K13: `check_unit_item` (tools/lexicon/lexicon_tools/es_unitcheck.py, Ausnahme für die eigene Einheit) stuft den Fehler „<eigene Einheit> is labelled, but not recognised“ schon dann zur Warnung herab, wenn der Satz irgendeine feste Wendung des Lexikons enthält (`in_fixed_phrase`), nicht erst, wenn das Muster der Einheit in dieser Wendung steht, wie Kommentar und doc-11 G11.3 sagen. Ein falsch gekennzeichneter Satz mit einer fremden Wendung (z. B. me llamo) fiele so nur als Warnung auf. Die Warnung bleibt im Bericht sichtbar; Kommentar präzisieren oder Prüfung enger fassen.
- K13: `_handle_review` (tools/lexicon/units_batch.py) übernimmt Korrekturen, wenn danach nicht mehr Prüffehler bleiben als vorher. `check_item` bricht bei Schemafehlern früh ab und liefert nur diese; hat eine Einheit vorher mehrere Fehler und führt eine Korrektur einen Schemafehler ein (z. B. Satz ohne `translation`), kann die Zahl sinken und die schemaverletzende Fassung überschreibt `output.json`. `merge` blockiert sie danach, und die ursprüngliche Antwort liegt noch in `make.response.md`; kein Datenverlust in der Grammatik-Datei, aber ein Vergleich nur über die Anzahl ist schwach.
- K13: Kleinigkeiten: `from pathlib import Path` in tools/lexicon/lexicon_tools/unitmake.py Zeile 15 ist unbenutzt; `_handle_review` baut über `check_item` den Lexikon-Index je Einheit dreimal neu (Performance bei 50 Einheiten unkritisch).

REVIEW-ERGEBNIS: BESTANDEN

Folge-Task zu den Hinweisen des Reviews (K10, K13): SG-72 (Formtabellen für saber/hacer, Ausnahme für feste Wendungen enger fassen, Übernahme der Prüfrunden-Korrekturen absichern). Code nach dem Review nicht mehr geändert.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Einführungskarten und Sätze für alle 50 spanischen Grammatik-Einheiten hergestellt, geprüft und freigegeben.

- Werkzeug units_batch.py mit lexicon_tools/unitmake.py: Eingabe je Einheit, Batch-Anfragen für Herstellung und zweite Prüfrunde (submit/collect nur durch den Entwickler), automatische Prüfung nach doc-11 G10.3 Punkt 4, Übernahme in die Grammatik-Datei; Arbeitsanweisungen units/anweisung.md und units/pruefung.md, Funktionswörter-Liste; 21 Unit-Tests.
- Gegenprüfung P11: Verstöße gegen G10.3 bei reviewed Fehler, bei draft Warnung; eigenes Muster in fester Wendung nur Warnung; Lücken geschlossen (kurze Infinitive, no hay, no vor fester Wendung).
- Hauptlauf über die Message Batches API, insgesamt etwa 15,30 USD; vier Einheiten mit höherem Ausgabelimit (64.000) nachgeholt.
- Durchsicht aller Karten und Sätze durch Claude Code im Auftrag des Entwicklers, Befunde behoben; Freigabe durch den Entwickler, alle 50 Karten reviewed; check_units.py 0 Fehler. doc-11 G10.3 Punkt 6 und AC #3 um die übertragene Durchsicht ergänzt.
- doc-7 und doc-11 angepasst, README um den Ablauf ergänzt, private Sicherung aktualisiert.
<!-- SECTION:FINAL_SUMMARY:END -->
