---
id: SG-58
title: Formtabellen und Gegenprüfung der Kennzeichnung im Lexikon-Werkzeug
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-18T07:03:48Z'
updated_date: '2026-12-18T09:54:12Z'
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
- [ ] #1 Formtabellen für Verben (ar, er, ir mit den Mustern des Katalogs), Nomen und Adjektive werden erzeugt und mit Unit-Tests abgedeckt
- [ ] #2 P12 aus doc-7 F10 wird geprüft: jede Abweichung ist durch ein Muster erklärt
- [ ] #3 Die Gegenprüfung meldet Fehler für strenge und Warnungen für übrige Einheiten nach doc-11 G12.2 und ist mit Unit-Tests abgedeckt
- [ ] #4 Vor dem Download ist die Lizenz der gewählten Aufbereitung der Jehle-Datenbank anhand ihrer Lizenzdatei bestätigt und die Quelle in doc-6 eingetragen
- [ ] #5 Der Abgleich mit der Jehle-Datenbank (P13) meldet Abweichungen als Warnung; Ablage und Sicherung stehen in tools/lexicon/README.md
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [ ] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [ ] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Formen (lexicon_tools/forms_es.py): Formtabellen aus inflection nach Regeln des Spanischen. Verben ar/er/ir (Präsens, Indefinido, Imperfecto, Partizip, Perfecto aus haber + Partizip, Gerundium, Imperativ tú/vosotros/usted/ustedes), reflexive Verben auf -se, Nomen (Plural), Adjektive und Begleiter (Genus, Numerus). Muster mit festen Namen, Einheiten je Zelle, Rechtschreibregeln (c/qu, g/gu, z/c, y zwischen Vokalen, Akzente).
2. P12: jede Abweichung in forms durch ein Muster erklärt, jedes Muster zeigt sich in einer Form.
3. Gegenprüfung (lexicon_tools/unitcheck_es.py, P11 nach doc-11 G12): Zerlegung, feste Wendungen ausnehmen, Formen aus Tabellen (auch raw-Einträge und feste Hilfsverben nur für die Erkennung), Signalwörter, Begleiter. Streng = Fehler, Hinweis = Warnung; Voraussetzungen gelabelter Einheiten gelten als erfüllt (G11.1). Wörter ohne Formtabelle machen "nicht erkannt" bei Form-Einheiten zur Warnung (Entscheidung des Entwicklers, 18.12.2026).
4. Einbindung: build_db.py erzeugt die Tabellen aus inflection statt es.forms.json zu lesen, prüft P12 und P11 und bricht bei Fehlern ab (Entscheidung des Entwicklers). Neues Skript check_units.py mit vollständigem Bericht und Jehle-Abgleich.
5. Jehle: Lizenz anhand license.txt bestätigen, Quelle in doc-6, Datei per fetch_sources.py in die private Ablage, Abgleich P13 als Warnung, README (Ablage, Sicherung).
6. Testlexikon anpassen (inflection, Kennzeichnung), es.forms.json entfernen, Asset neu bauen; doc-7 F10 und doc-11 nachziehen; Unit-Tests.
<!-- SECTION:PLAN:END -->
