---
id: SG-58
title: Formtabellen und Gegenprüfung der Kennzeichnung im Lexikon-Werkzeug
status: Done
assignee:
  - '@claude'
created_date: '2026-12-18T07:03:48Z'
updated_date: '2026-12-18T10:43:32Z'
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
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Das Lexikon-Werkzeug erzeugt die spanischen Formtabellen jetzt selbst aus `inflection` (Verben, Nomen, Adjektive, Begleiter) und prüft P12. Die Gegenprüfung der Kennzeichnung (P11, doc-11 G12) meldet Fehler bei strengen und Warnungen bei Hinweis-Einheiten; das Bautool bricht bei Fehlern ab, `check_units.py` schreibt den vollen Bericht mit dem Abgleich gegen die Jehle-Verbdatenbank (P13) in die private Ablage. Lizenz der Jehle-Datenbank bestätigt und in doc-6 Q6 eingetragen, die Datei liegt nur privat. `es.forms.json` entfällt, Testlexikon-Asset Version 3, doc-7, doc-11 und README nachgezogen. Folge: Widerspruch in doc-11 G10.3 (erlaubte Einheiten früher Sätze) zu SG-60.
<!-- SECTION:FINAL_SUMMARY:END -->
