---
id: SG-58
title: Formtabellen und Gegenprüfung der Kennzeichnung im Lexikon-Werkzeug
status: Done
assignee:
  - '@claude'
created_date: '2026-12-18T07:03:48Z'
updated_date: '2026-12-18T10:50:37Z'
labels:
  - lexikon
  - lernlogik
milestone: m-2
dependencies:
  - SG-57
documentation:
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
  - backlog/docs/konzept/doc-6 - Sprachgarten-–-Datenquellen-für-das-Lexikon.md
priority: high
type: feature
ordinal: 45700
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Werkzeug unter tools/lexicon/ nach doc-11 G12 und G15.2: Formtabellen aus inflection erzeugen (regelmäßige Formen nach Regeln des Spanischen, Perfecto aus haber + Partizip, Zellen nach doc-11 G15.1), Einheiten je Zelle zuordnen, Kennzeichnung der Sätze gegenprüfen (streng und Hinweis nach doc-11 G12.2, feste Wendungen ausgenommen nach G11.3) und die Verbformen mit der Jehle-Verbdatenbank abgleichen. Die Datenbank liegt nur in der privaten Ablage und geht weder in die App noch ins Repo.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Formtabellen für Verben (ar, er, ir mit den Mustern des Katalogs), Nomen und Adjektive werden erzeugt und mit Unit-Tests abgedeckt
- [x] #2 P12 aus doc-7 F10 wird geprüft: jede Abweichung ist durch ein Muster erklärt
- [x] #3 Die Gegenprüfung meldet Fehler für strenge und Warnungen für übrige Einheiten nach doc-11 G12.2 und ist mit Unit-Tests abgedeckt
- [x] #4 Vor dem Download ist die Lizenz der gewählten Aufbereitung der Jehle-Datenbank anhand ihrer Lizenzdatei bestätigt und die Quelle in doc-6 eingetragen
- [x] #5 Der Abgleich mit der Jehle-Datenbank (P13) meldet Abweichungen als Warnung; Ablage und Sicherung stehen in tools/lexicon/README.md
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
1. Formen (lexicon_tools/es_forms.py): Formtabellen aus inflection nach Regeln des Spanischen. Verben ar/er/ir (Präsens, Indefinido, Imperfecto, Partizip, Perfecto aus haber + Partizip, Gerundium, Imperativ tú/vosotros/usted/ustedes), reflexive Verben auf -se, Nomen (Plural), Adjektive und Begleiter (Genus, Numerus). Muster mit festen Namen, Einheiten je Zelle, Rechtschreibregeln (c/qu, g/gu, z/c, y zwischen Vokalen, Akzente).
2. P12: jede Abweichung in forms durch ein Muster erklärt, jedes Muster zeigt sich in einer Form.
3. Gegenprüfung (lexicon_tools/es_unitcheck.py, P11 nach doc-11 G12): Zerlegung, feste Wendungen ausnehmen, Formen aus Tabellen (auch raw-Einträge und feste Hilfsverben nur für die Erkennung), Signalwörter, Begleiter. Streng = Fehler, Hinweis = Warnung; Voraussetzungen gelabelter Einheiten gelten als erfüllt (G11.1). Wörter ohne Formtabelle machen "nicht erkannt" bei Form-Einheiten zur Warnung (Entscheidung des Entwicklers, 18.12.2026).
4. Einbindung: build_db.py erzeugt die Tabellen aus inflection statt es.forms.json zu lesen, prüft P12 und P11 und bricht bei Fehlern ab (Entscheidung des Entwicklers). Neues Skript check_units.py mit vollständigem Bericht und Jehle-Abgleich.
5. Jehle: Lizenz anhand license.txt bestätigen, Quelle in doc-6, Datei per fetch_sources.py in die private Ablage, Abgleich P13 als Warnung, README (Ablage, Sicherung).
6. Testlexikon anpassen (inflection, Kennzeichnung), es.forms.json entfernen, Asset neu bauen; doc-7 F10 und doc-11 nachziehen; Unit-Tests.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- Formen: `lexicon_tools/es_forms.py` erzeugt die Tabellen aus `inflection` (Verben ar/er/ir mit Rechtschreibregeln, Perfecto aus haber + Partizip, reflexive Verben, Nomen, Adjektive, Begleiter mit eigener Einheit). Muster mit festen Namen, Liste in `tools/lexicon/README.md`; neu gegenüber doc-11 ist `akzent-iu` (envío, actúo).
- P12 in `generate()`: unbekanntes Muster, unerklärte Form, Muster ohne Wirkung, Form aus mehreren Wörtern, nicht ableitbarer usted-Imperativ. Eine Form gleich der Regel ist nur eine Warnung.
- P11: `lexicon_tools/es_unitcheck.py` nach doc-11 G12. Mehrdeutige Fundstellen zählen als möglich und geben bei strengen Einheiten keinen Fehler. Voraussetzungen gekennzeichneter Einheiten gelten als gekennzeichnet (G11.1). Raw-Einträge (regelmäßig abgeleitet) und eingebaute Verben nur zur Erkennung. Wörter ohne Formtabelle machen „gekennzeichnet, aber nicht erkannt“ bei strengen Form-Einheiten zur Warnung (Entscheidung des Entwicklers).
- Einbindung (Entscheidung des Entwicklers): `build_db.py` erzeugt die Tabellen selbst, `es.forms.json` entfällt; P12- und P11-Fehler brechen den Bau ab, P11-Warnungen nur als Anzahl. `check_units.py` schreibt den vollen Bericht mit P13 nach `lexicon/<sprache>.units-report.txt` in der privaten Ablage.
- Jehle (AC #4): Aufbereitung ghidinelli/fred-jehle-spanish-verbs, Lizenz CC BY-NC-SA 3.0 vor dem Download anhand `license.txt` bestätigt, Quelle in doc-6 Q6 und `LIZENZEN.md`. Datei per `fetch_sources.py` (feste Commit-Adresse, SHA-256) nur in der privaten Ablage. Sicherung `sprachgarten-lexikon-2026-12-18.zip` in Drive (Größe geprüft, nur Besitzer).
- Stresstest der Regeln gegen alle 637 Verben der Datenbank: 621 lassen sich mit Mustern und Formen genau nachbilden; Rest sind Eigenheiten der Datenbank (z. B. fehlendes Pronomen in indef.2pl reflexiver Verben). Dabei behoben: y-Einschub bei -uar, Einheit von imp.2sg bei imp-unreg (ten), zwei angehängte Pronomen (comprármelo).
- Testlexikon: ser/estar mit vollständigen Formangaben, ein Beispiel um es.nomen.plural ergänzt, Asset auf Version 3 neu gebaut; `TestLexiconAssetTest` prüft die erzeugten Tabellen (auch perf.3sg).
- Doku: doc-6 Q6, doc-7 F10 (Tabellen erzeugt statt gelesen, Prüfstellen P11 bis P13), doc-11 G12.2 und G15.2 (Umsetzungsentscheidungen), README.

Offen / Folge:
- Widerspruch in doc-11 G10.3: Sätze je Einheit sollen nur die Einheit, Voraussetzungen und frühere Einheiten nutzen; für frühe Einheiten (es.satz.aussage, Nr. 1) nicht erfüllbar. Das Werkzeug meldet es vorerst als Warnung; Klärung als Folge-Task zu SG-60.
- Kontrast-Einheiten und es.verb.ser-estar-adj haben keine eigene Erkennung im Einzelsatz (Hinweis-Einheiten).
- Das Testlexikon gibt 86 P11-Warnungen (Stichprobe von Hand), 0 Fehler.

Prüfungen:
- `python -m unittest discover -s tools/lexicon`: 146 Tests grün.
- `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint`: BUILD SUCCESSFUL.
- DoD #4 entfällt: keine UI-Änderung (nur Werkzeug, Testlexikon-Asset und Unit-Test).

### Review SG-58 (Projektmanager, 2026-12-18)

Geprüft: Branch sg-58-formtabellen-gegenpruefung, Stand 8e53e62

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
| K13 Code-Qualität und Korrektheit (nur lokal) | blockiert |

Blockierend:
- K13: Absturz der Gegenprüfung bei Imperativ mit angehängtem Pronomen eines Verbs mit Stammwechsel (`tools/lexicon/lexicon_tools/es_unitcheck.py` Zeile 563 und Zeile 665). `_pronouns` legt die Einheiten der Imperativ-Lesarten mit `group=len(sets) > 1` an. Hat das Wort genau eine Lesart, deren Zelle zwei Einheiten trägt, entsteht ein Evidence-Eintrag mit zwei Einheiten und `group=False`; `check_sentence` entpackt ihn mit `(unit,) = evidence.units` und wirft `ValueError: too many values to unpack`. Zwei Einheiten tragen nach `es_forms._verb_units` (Zeilen 467-469) alle Imperativ-Zellen mit Stammwechsel, z. B. imp.2sg von pensar (stamm-ie) = piensa mit [es.imperativ.tu, es.praes.stamm-ie], ebenso die eingebauten Verben poder (puede, pueda) und querer (quiere). Szenario: Ein angereichertes pensar oder cerrar mit Muster stamm-ie und ein Satz wie „¡Piénsalo bien!“ oder „Ciérrala.“ (typisch für es.imperativ.pron, also für SG-60) → `_imperative_with_pronoun` findet piensa bzw. cierra → `build_db.py` und `check_units.py` brechen mit Traceback ab statt mit einer P11-Meldung. Kein Test deckt Imperativ plus Pronomen ab (test_es_unitcheck.py prüft nur `strip_enclitics(\"dámelo\")`). Behebung z. B. `group=True` bei mehr als einer Einheit bzw. die Einheiten einzeln anlegen wie in `_form_evidence`, dazu ein Test.

Hinweise:
- K4: `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` eigener Lauf: BUILD SUCCESSFUL. Die Lexikon-Tests konnte der Reviewer nicht selbst ausführen: `python -m unittest discover -s tools/lexicon` scheitert mit der System-Python an `ModuleNotFoundError: No module named jsonschema`, den Aufruf über die venv-Python blockiert der Bash-Wächter. Grundlage ist die Notiz der Umsetzung (146 Tests grün); die CI führt sie beim PR aus.
- K10: Die Klärung des Widerspruchs in doc-11 G10.3 ist in den Notizen als „Folge-Task zu SG-60“ genannt und in doc-11 G12.2 auf SG-60 verwiesen, SG-60 selbst erwähnt den Punkt aber nicht und ein eigener Task existiert nicht (`backlog search G10.3`). Auf main SG-60 ergänzen oder einen Task anlegen.
- K13: `grammar.check` ruft `check_labels` (Zeile 280-288) auch auf, wenn `check_grammar` die Grammatik-Datei am Schema abgelehnt hat. Fehlt dort z. B. `units` an einem Satz oder `examples` an einer Karte, wirft `es_unitcheck.check_document` (Zeilen 729, 736) einen KeyError, und die Schema-Fehlermeldung geht im Traceback unter. Geschrieben wird in beiden Fällen nichts; nur die Diagnose leidet. Vorschlag: P11 nur für Sprachen mit gültiger Grammatik-Datei laufen lassen.
- K13: Bei `adj-unreg` mit unvollständigen `forms` (z. B. nur f.sg „esta“ für „este“) bildet `_gender_forms` die übrigen Zellen nach der Regel (m.pl „estes“), ohne dass P12 oder P13 das bemerken (`es_forms.py` Zeilen 241-250, 574-584). Bei Begleitern gibt es keinen Abgleich mit einer Fremdquelle; eine Prüfung, dass `adj-unreg` alle abweichenden Zellen nennt, würde das abfangen.
- K13: Kleinigkeit: `check_units.py` Zeile 45 ist ein f-String ohne Platzhalter.

REVIEW-ERGEBNIS: BLOCKIERT

Behebung der Befunde aus dem Review (BLOCKIERT):
- K13 Absturz: Evidence mit mehreren Einheiten ohne group wird jetzt je Einheit angelegt (SentenceCheck.add); Imperativ mit angehängtem Pronomen und Stammwechsel (piénsalo) stürzt nicht mehr ab und gilt als aufgelöstes Wort. Test test_imperative_with_pronoun_and_stem_change.
- K13 Hinweis: P11 läuft nur bei gültiger Grammatik-Datei (grammar.check, check_units.py); Test test_an_invalid_grammar_file_gives_its_errors_without_p11.
- K13 Hinweis: adj-unreg verlangt alle Formen außer m.sg (P12), weil kein Abgleich die Begleiter prüft; Test in test_es_forms.
- K13 Kleinigkeit: f-String ohne Platzhalter in check_units.py entfernt.
- K10: Folge-Task SG-66 (Regel für erlaubte Einheiten, doc-11 G10.3) auf main angelegt, SG-60 hängt davon ab.
- Lexikon-Tests: 148 grün.

### Review SG-58 (Projektmanager, 2026-12-18)

Geprüft: Branch sg-58-formtabellen-gegenpruefung, Stand eb71d3e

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
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok |

Blockierend:
- keine

Hinweise:
- K4: Seit dem letzten Review (8e53e62) ändert nur eb71d3e Dateien, und zwar nur unter `tools/lexicon/` und `backlog/` (`git log --oneline 8e53e62..HEAD -- app gradle .claude .github` ist leer). Der eigene Gradle-Lauf auf 8e53e62 (`assembleDebug testDebugUnitTest spotlessCheck lint`: BUILD SUCCESSFUL) gilt damit weiter. Die Lexikon-Tests konnte der Reviewer wieder nicht selbst ausführen: `python -m unittest discover -s tools/lexicon` scheitert mit der System-Python an `ModuleNotFoundError: No module named jsonschema`, die venv-Python lässt der Bash-Wächter nicht zu. Grundlage ist die Notiz der Umsetzung (148 Tests grün); die CI führt sie beim PR aus.

Zur Behebung (zur Nachvollziehbarkeit, keine Befunde):
- K13 Absturz behoben: `SentenceCheck.add` legt ohne `group` jetzt je Einheit einen eigenen Evidence-Eintrag an (`es_unitcheck.py` Zeilen 407-412), damit hat jeder Eintrag mit `group=False` genau eine Einheit und das Entpacken in `check_sentence` (Zeile 672) kann nicht mehr scheitern; alle Aufrufer von `add` geprüft (Grep `self.add(`). `_pronouns` (Zeilen 564-570) und `_form_evidence` (Zeilen 438-441) nutzen dieselbe Unterscheidung nach Anzahl der Lesarten. Test `test_imperative_with_pronoun_and_stem_change` deckt piénsalo mit pensar (stamm-ie) ab, auch den Fall ohne Kennzeichnung: strenge Einheiten nur als möglich, also kein Fehler, nur die Warnung zu es.imperativ.pron. `_resolved` zählt Imperativ mit Pronomen jetzt als erkanntes Wort (Zeile 402), das vermeidet eine falsche Lücke „words without form table“.
- K13 Hinweis behoben: P11 läuft nur bei gültiger Grammatik-Datei (`grammar.py` `invalid_grammars`, `check_units.py` Zeilen 46-49), mit Test `test_an_invalid_grammar_file_gives_its_errors_without_p11`.
- K13 Hinweis behoben: `adj-unreg` verlangt alle Zellen außer m.sg als P12-Fehler (`es_forms.py` Zeilen 581-584), mit Test; kein Eintrag in den JSON-Dateien des Repos nutzt `adj-unreg`, das Testlexikon ist davon nicht betroffen.
- K13 Kleinigkeit behoben: f-String ohne Platzhalter in `check_units.py` entfernt.
- K10: Folge-Task SG-66 ist auf main angelegt (Commit d216076, ändert auch SG-60), doc-11 G12.2 verweist darauf.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Das Lexikon-Werkzeug erzeugt die spanischen Formtabellen jetzt selbst aus `inflection` (Verben, Nomen, Adjektive, Begleiter) und prüft P12. Die Gegenprüfung der Kennzeichnung (P11, doc-11 G12) meldet Fehler bei strengen und Warnungen bei Hinweis-Einheiten; das Bautool bricht bei Fehlern ab, `check_units.py` schreibt den vollen Bericht mit dem Abgleich gegen die Jehle-Verbdatenbank (P13) in die private Ablage. Lizenz der Jehle-Datenbank bestätigt und in doc-6 Q6 eingetragen, die Datei liegt nur privat. `es.forms.json` entfällt, Testlexikon-Asset Version 3, doc-7, doc-11 und README nachgezogen. Folge: Widerspruch in doc-11 G10.3 (erlaubte Einheiten früher Sätze) zu SG-60.
<!-- SECTION:FINAL_SUMMARY:END -->
