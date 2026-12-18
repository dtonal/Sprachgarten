---
id: SG-48
title: Grammatik als eigene Lerneinheiten festlegen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-17T06:27:48Z'
updated_date: '2026-12-18T06:38:41Z'
labels:
  - konzept
  - lernlogik
  - lexikon
milestone: m-2
dependencies:
  - SG-54
documentation:
  - backlog/docs/konzept/doc-1 - Sprachgarten-–-Konzeptentwurf.md
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
  - >-
    backlog/docs/konzept/doc-7 -
    Sprachgarten-–-Austauschformat-für-Lexikon-Daten.md
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
priority: high
type: spike
ordinal: 45500
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Rückmeldung aus der ersten Nutzung (SG-28): Die App lernt Verben pro Lemma in der Grundform (doc-1 Abschnitt 5), prüft im Lückensatz (Stufe 4, doc-4 R8) aber die konjugierte Form, ohne die Konjugation je einzuführen. Eine falsche Form zählt als „falsch“ für das Wort: Das Verb fällt eine Stufe zurück und bekommt FSRS „Again“, obwohl das Wort bekannt ist und nur die Form fehlt. Damit misst das Lernermodell Wortwissen und Formwissen vermischt. SG-46 (Grundform als Hinweis) und SG-47 (Sätze nur im Präsens und Infinitiv) sind die Übergangslösung im MVP.

Erweiterung am 17.12.2026: Das Problem betrifft nicht nur die Konjugation, sondern alle übergeordneten Konzepte wie Zeitformen, Verneinung, Fragen, Wortstellung und Kongruenz. Der Spike legt deshalb ein allgemeines Modell der Grammatik-Einheiten fest; die Konjugation bleibt die erste und wichtigste Gruppe. Welche Einheiten es gibt, in welcher Reihenfolge und welchen Typs (Form, Satzbau, Kongruenz), liefert SG-54 (Grammatik-Katalog und Progression).

Entscheidungen des Entwicklers (17.12.2026):
- **Wort und Form sind zwei Lernziele** mit getrennten Lernständen. Grammatik als eigene Wissenseinheiten (doc-1 Abschnitt 5, doc-2 Abschnitt 5) wird vorgezogen, beginnend mit der Konjugation.
- **Die Leiter des Worts endet bei Verben bei Stufe 3** (ggf. mit einem Lückensatz, dessen Form der Infinitiv ist). Der Lückensatz mit konjugierter Form gehört zur Lerneinheit der Konjugation und nutzt nur Verben, die der Lernende schon kennt.
- **Reihenfolge:** Dieser Spike kommt vor den KI-Inhalten (SG-41) als erster Teil von m-2, direkt nach SG-54. KI-Inhalte aus dem eigenen Wortschatz brauchen auch das Wissen, welche Grammatik der Lernende schon kann, sonst entsteht dasselbe Problem neu.
- **Weitere Lexikon-Pakete (SG-34) warten** auf das neue Format, damit sie nicht ohne die nötigen Angaben angereichert und später erneut kostenpflichtig über die API nachbearbeitet werden müssen.
- **Mischform beim Freischalten:** Die App schlägt die nächste Einheit vor, führt sie mit einer kurzen Einführungskarte ein (Regel, Tabelle, Beispiele mit bekannten Wörtern) und übt sie danach. „Kenne ich schon“ führt zu einem kurzen Check statt einer reinen Selbstauskunft. Ausführliche Grammatik-Erklärungen bleiben außerhalb der App.
- **Feiner Zuschnitt** der Einheiten (ein klar abgegrenztes Muster je Einheit, Details in SG-54).
- **Einführungskarten** entstehen vorab per LLM im Werkzeug unter `tools/`, werden vom Entwickler geprüft und mit der Lexikon-DB ausgeliefert (Muster doc-3 E15). Zur Laufzeit ist kein Netz nötig.
- **Alles neu einführen:** Auch Basis-Einheiten (z. B. Präsens regelmäßig, Aussagesatz) werden eingeführt, unabhängig vom vorhandenen Lernstand. Folge: Bis eine Einheit freigeschaltet ist, dürfen keine Sätze erscheinen, die sie voraussetzen, auch keine Lückensätze mit Präsensform für Verben, die schon auf Stufe 4 stehen.

Grundprinzip, im Spike auszuarbeiten: Jeder Satz (Lexikon, später KI-Inhalte nach SG-41) ist mit den Einheiten gekennzeichnet, die er voraussetzt. Die App zeigt nur Sätze, deren Einheiten freigeschaltet sind, analog zu „nur bekannte Wörter plus ein neues“ (doc-1 Abschnitt 8.1). Die Kennzeichnung soll sich automatisch gegenprüfen lassen (z. B. Zeitform und Modus, Verneinung, Fragezeichen), damit Prüfungen wie in SG-47 kein Handbetrieb bleiben.

Skizze aus dem ursprünglichen Vorschlag für die Konjugation, im Spike zu prüfen und zu entscheiden:
- Einheiten nach Zeitform und Muster, z. B. „Präsens -ar regelmäßig“, „Präsens -er/-ir“, „Stammwechsel e→ie, o→ue“, „Unregelmäßige yo-Form“, „ser/estar/tener/ir“, „ir a + Infinitiv“, „Perfekt“, „Indefinido regelmäßig“ (endgültig in SG-54).
- Eigene Leiter je Einheit: Einführungskarte, Form erkennen (Auswahl), Form bilden (*hablar* · nosotros → ___), Form im Satz (Lücke mit Grundform als Hinweis). Eigener FSRS-Stand je Einheit. Für Einheiten vom Typ Satzbau (z. B. Verneinung, Fragen, Wortstellung) eignen sich eher Satzpuzzle und Umformen (doc-1 Abschnitte 8.5, 8.6), für Kongruenz das Mitprüfen im Satz.
- Freischaltung neuer Einheiten adaptiv wie die Dosierung neuer Wörter (doc-8): erst wenn die vorige Einheit sitzt und genug passende Wörter bekannt sind.
- Daten (neue Formatversion, doc-7 F7): Zuordnung jedes Satzes zu den Einheiten, die er voraussetzt, Formen jedes Verbs, Einführungskarten. Dann erkennt die App eine falsche Form desselben Verbs (*hablo* statt *hablé*) als Formfehler und protokolliert die Verwechslung.
- Herkunft der Formen: regelmäßige nach Regeln im Sprachmodul, unregelmäßige aus der Anreicherung oder einer frei lizenzierten Quelle (Lizenz prüfen, doc-6).
- Der Kern bleibt sprachunabhängig (doc-2 Abschnitt 7): Er kennt nur „Einheit mit Einführung und Leiter“, die Einheiten liefern Lexikon und Sprachmodul. Schwedisch (Präsens auf -r, Präteritum, Verbzweitstellung, *inte*, *en/ett*) muss in dasselbe Modell passen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Das Modell der Grammatik-Einheiten ist festgelegt: Lernstand, Leiter mit Übungsarten je Typ (Form, Satzbau, Kongruenz) und Bewertung, und es passt zum Katalog aus SG-54
- [ ] #2 Einführungskarte und „kenne ich schon“ mit kurzem Check sind festgelegt, inklusive Herstellung der Karten per LLM vorab und ihrer Prüfung durch den Entwickler
- [ ] #3 Die Kennzeichnung der Sätze mit den vorausgesetzten Einheiten und die Regel, welche Sätze die App zeigen darf, sind festgelegt, inklusive einer automatischen Gegenprüfung der Kennzeichnung
- [ ] #4 Die Regeln für das Freischalten neuer Einheiten und ihren Einbau in Sitzungsplanung und Zeitbudget sind mit doc-8 abgestimmt
- [ ] #5 Die Bewertung im Lückensatz ist festgelegt: welche Antwort welchen Lernstand (Wort oder Einheit) ändert, und welche neuen Fehlerkategorien das Antwortprotokoll führt
- [ ] #6 Die Änderungen am Austauschformat (neue Formatversion: Einheiten je Satz, Verbformen, Einführungskarten) und die Herkunft der Verbformen sind festgelegt, inklusive Lizenzprüfung einer möglichen Fremdquelle
- [ ] #7 Der Übergang nach „alles neu einführen“ ist festgelegt, insbesondere für Verben auf Stufe 4, ohne destruktive Migration der Lerner-DB
- [ ] #8 Die Regeln stehen im neuen Konzeptdokument zur Grammatik (gemeinsam mit SG-54); doc-4, doc-7 und doc-8 verweisen darauf und sind angepasst
- [ ] #9 Die Umsetzungs-Tasks sind im Meilenstein m-2 angelegt, und SG-34 hängt vom Task für die neue Formatversion ab statt von diesem Spike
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
1. Bestand prüfen: doc-4, doc-7, doc-8, doc-11, Lerner-DB-Schema und Leiterlogik im Code (Übergang ohne destruktive Migration).
2. Lizenz einer Fremdquelle für Verbformen prüfen (Jehle-Datenbank u. a.) und Herkunft der Formen festlegen.
3. Entwurf des Modells mit Optionen: Leiter je Typ, Lernstand, Einführungskarte und Check, Kennzeichnung der Sätze mit Gegenprüfung, Freischaltung und Dosierung, Bewertung im Lückensatz, Formatversion 2, Übergang; offene Fragen aus doc-11 G7 (Kaltstart, feste Wendungen, Sätze je Einheit).
4. Zwischenstand: Grundsatzentscheidungen dem Entwickler vorlegen, bevor die Dokumente geschrieben werden.
5. doc-11 fortschreiben (Modell der Lerneinheiten), doc-4, doc-7 und doc-8 anpassen und verweisen lassen.
6. Umsetzungs-Tasks in m-2 auf main anlegen; SG-34 hängt vom Task für die Formatversion 2 ab.
7. Abschluss: Build-DoD entfällt (nur Dokumente), Review durch projektmanager, PR.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-18 (aus SG-54): Katalog und Progression für Spanisch bis A2 stehen in doc-11 (50 Einheiten mit IDs, Typ, Niveau, Voraussetzungen). SG-48 übernimmt Katalog und IDs und schreibt doc-11 fort. Offene Fragen für SG-48 in doc-11 G7: Kaltstart (nach 10 Einheiten erst 29 % der Sätze des Startpakets nutzbar), Umgang mit festen Wendungen, eigene Sätze je Einheit für Einheiten ohne oder mit wenigen Sätzen (8 Einheiten haben im Startpaket keine), automatische Gegenprüfung der Kennzeichnung. Schwedisch bleibt außen vor (Entscheidung des Entwicklers vom 18.12.2026).
<!-- SECTION:NOTES:END -->
