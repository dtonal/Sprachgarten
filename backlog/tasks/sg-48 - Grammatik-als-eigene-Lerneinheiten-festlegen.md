---
id: SG-48
title: Grammatik als eigene Lerneinheiten festlegen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-17T06:27:48Z'
updated_date: '2026-12-18T07:07:56Z'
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
- [x] #1 Das Modell der Grammatik-Einheiten ist festgelegt: Lernstand, Leiter mit Übungsarten je Typ (Form, Satzbau, Kongruenz) und Bewertung, und es passt zum Katalog aus SG-54
- [x] #2 Einführungskarte und „kenne ich schon“ mit kurzem Check sind festgelegt, inklusive Herstellung der Karten per LLM vorab und ihrer Prüfung durch den Entwickler
- [x] #3 Die Kennzeichnung der Sätze mit den vorausgesetzten Einheiten und die Regel, welche Sätze die App zeigen darf, sind festgelegt, inklusive einer automatischen Gegenprüfung der Kennzeichnung
- [x] #4 Die Regeln für das Freischalten neuer Einheiten und ihren Einbau in Sitzungsplanung und Zeitbudget sind mit doc-8 abgestimmt
- [x] #5 Die Bewertung im Lückensatz ist festgelegt: welche Antwort welchen Lernstand (Wort oder Einheit) ändert, und welche neuen Fehlerkategorien das Antwortprotokoll führt
- [x] #6 Die Änderungen am Austauschformat (neue Formatversion: Einheiten je Satz, Verbformen, Einführungskarten) und die Herkunft der Verbformen sind festgelegt, inklusive Lizenzprüfung einer möglichen Fremdquelle
- [x] #7 Der Übergang nach „alles neu einführen“ ist festgelegt, insbesondere für Verben auf Stufe 4, ohne destruktive Migration der Lerner-DB
- [x] #8 Die Regeln stehen im neuen Konzeptdokument zur Grammatik (gemeinsam mit SG-54); doc-4, doc-7 und doc-8 verweisen darauf und sind angepasst
- [x] #9 Die Umsetzungs-Tasks sind im Meilenstein m-2 angelegt, und SG-34 hängt vom Task für die neue Formatversion ab statt von diesem Spike
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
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

2026-12-18 Zwischenstand und Entscheidungen des Entwicklers:
- Lizenzprüfung Fremdquelle für Verbformen: Die Verbdatenbank von Fred Jehle (ca. 600 vollständig konjugierte Verben, mehrere Aufbereitungen auf GitHub/npm) steht laut Paketangaben und Datensatz-Spiegel unter CC BY-NC-SA 3.0, also unter denselben Bedingungen wie ELELex. verbecc (Code LGPL-3.0) leitet seine spanischen Daten aus mlconjug ab; deren Datenlizenz ist ungeklärt, daher verworfen.
- Kaltstart: beides, eigene Sätze je Einheit (per LLM im Werkzeug, vom Entwickler geprüft) und schnellere Freischaltung in einer Anlaufphase; ein bestandener Check nach "kenne ich schon" zählt nicht gegen das Limit.
- Feste Wendungen: als Chunk, also Vokabel ohne Einheit; ein Satz setzt für die Wendung selbst keine Einheit voraus.
- Herkunft der Formen: regelmäßige nach Regeln im Werkzeug, unregelmäßige aus der LLM-Anreicherung, Abgleich mit der Jehle-Datenbank nur als Prüfung im Werkzeug (privat, nicht in App und Repo).
- Bewertung: Jede Antwort ändert genau einen Lernstand, den des geübten Gegenstands. Eine andere Form desselben Verbs im Lückensatz einer Einheit ist ein Formfehler mit protokollierter Verwechslung.

2026-12-18 Umsetzung:
- doc-11 fortgeschrieben (Teil 2, G8-G18): Lernstand je Einheit mit "angekommen" statt "sitzt" als Bedingung für neue Einheiten, Leitern je Typ (Form, Kontrast, Satzbau, Kongruenz) mit Übungsstoff, Einführungskarte und Check, Herstellung von Karten und Sätzen je Einheit, Kennzeichnung und Sichtbarkeitsregel, feste Wendungen als Chunk, Wortleiter der Verben bis Stufe 3 mit Ersatzübung, Gegenprüfung (streng/Hinweis), Freischaltung mit Anlaufphase und Einbau in die Sitzung, Bewertung und neue Kategorien, Daten im Lexikon und Herkunft der Formen samt Lizenzprüfung, Übergang ohne destruktive Migration (wirksame Stufe), Konfiguration, Aufteilung Kern/Sprachmodul/Werkzeug. G6/G7 aktualisiert (offene Fragen beantwortet), G1 (stabile IDs ab jetzt) und G4 angepasst.
- Eigene Ergänzung über die vier Entscheidungen hinaus, zur Prüfung durch den Entwickler: Kontrast-Einheiten (perf-kontrast, impf.kontrast, ser-estar-adj) mit kürzerer Leiter (Endstufe 2), weil sie keine eigenen Formen haben.
- doc-4 (Endstufe der Verben, Ersatzübung, Sichtbarkeit, OTHER_FORM_OF_WORD, rulesVersion 3, Protokoll), doc-7 (neuer Abschnitt F10 Formatversion 2 mit Katalog- und Grammatik-Datei und Prüfregeln P10-P15), doc-8 (Einheiten in Planung, Trefferquote, Zusammenfassung, Sitzungsdaten, Konfiguration) und doc-3 E11 (Ergänzung) verweisen auf doc-11.
- Umsetzungs-Tasks SG-57 bis SG-65 in m-2 auf main angelegt (Commit auf main); SG-34 hängt jetzt von SG-57 und SG-59 statt von SG-48 ab; Notizen in SG-34 und SG-41.
- DoD #1-#4 entfallen: reine Dokumentation, kein App-Code, keine UI. DoD #6 geprüft: keine privaten Informationen, keine Lexikon-Inhalte (Beispiele selbst formuliert).

### Review SG-48 (Projektmanager, 2026-12-18)

Geprüft: Branch sg-48-grammatik-einheiten, Stand 9d2b56d

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | entfällt |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | Hinweis |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | entfällt |

Blockierend:
- keine

Hinweise:
- K7: Endstufe der Verben uneinheitlich formuliert. doc-4 R2 (Absatz „Verben (ab rulesVersion 3)“) verlangt für Endstufe 4 einen „brauchbaren“ Satz mit Infinitiv, doc-11 G11.4 (Zeile 380) einen „sichtbaren“. Hängt die Endstufe an der Sichtbarkeit, ändert sie sich mit jeder Freischaltung; das widerspricht G11.4 Punkt 3 („Die Endstufe ändert sich dadurch nicht“) und der wirksamen Stufe in G16.3. Vermutlich ist „brauchbar“ gemeint; vor SG-62 vereinheitlichen.
- K7: Gegenprüfung mit möglichem Fehlalarm. G12.1 Punkt 3 erkennt Artikel aus festen Listen (el, la, los, las ...), und `es.nomen.genus-artikel` sowie `es.nomen.plural` sind in G12.2 streng (Bau bricht ab). la/los/las sind aber auch direkte Objektpronomen (G3 Nr. 29, Beispiel „Lo compro mañana“). Ein Satz wie „La compro mañana.“ ohne Artikel-Kennzeichnung würde als Fehler gewertet. Die Begründung in G12.2 nennt die Mehrdeutigkeit von lo, regelt sie für die strengen Artikel-Einheiten aber nicht. Für SG-58 klären.
- K7: Stoff für Kongruenz-Einheiten. G9.2 nennt für Kongruenz Stufe 2 „Formtabellen bekannter Wörter“, G13.2 verlangt bekannte Wörter (unitMinKnownWords) aber nur für die Leiter „Form“. Eine Kongruenz-Einheit könnte so ohne bekannte Wörter freigeschaltet werden und auf Stufe 2 keinen Stoff haben (dann greift nur die Ersatzregel aus G9.2).
- K7: Status „ignoriert“ bei Einheiten offen. G8 übernimmt die Status aus doc-4 R5 einschließlich „ignoriert“, regelt aber nicht, wie eine Einheit ignoriert wird und ob eine ignorierte, nie angekommene Einheit ihre Nachfolger (G13.1 Bedingung 2) dauerhaft sperrt.
- K8: Eigene Ergänzung über die Entscheidungen des Entwicklers hinaus: Kontrast-Einheiten mit Endstufe 2 und eigener Leiter „Kontrast“ (doc-11 G9.1, G17 unitFinalStage, doc-7 F10 Feld ladder). In den Notizen offen als „zur Prüfung durch den Entwickler“ genannt; der Entwickler sollte sie beim Merge bewusst abnehmen.
- K10: Umsetzungs-Tasks SG-57 bis SG-65 und die Notizen in SG-34 und SG-41 liegen korrekt auf main (Commit 814d125, lokal geprüft mit git log main), nicht im Branch. Ob 814d125 schon gepusht ist, war mit den zulässigen Befehlen nicht prüfbar; nur Information.
- K7 (Kleinigkeit): doc-8 S4.1, die neue Aufzählung „Antworten im Check ...“ folgt auf einen Punkt mit abschließendem Satzpunkt, die übrigen Unterpunkte enden mit Komma.

REVIEW-ERGEBNIS: BESTANDEN

2026-12-18 Nach dem Review: K7-Hinweise behoben: Endstufe der Verben hängt an einem brauchbaren (nicht sichtbaren) Infinitiv-Satz (doc-11 G11.4, jetzt gleich mit doc-4 R2); la/los/las vor einer Verbform zählen in der Gegenprüfung nicht als Artikel (G12.1); Stoff-Bedingung mit bekannten Wörtern gilt auch für Kongruenz (G13.2); Status ignoriert für Einheiten reserviert ohne Bedienung (G8); Zeichensetzung in doc-8 S4.1. Offen zur Abnahme durch den Entwickler: Kontrast-Leiter (K8). Task-Commit 814d125 auf main ist gepusht.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Modell der Grammatik-Einheiten in doc-11 (Teil 2, G8-G18) festgelegt: eigener Lernstand je Einheit (Stufe, FSRS, Status, angekommen), Leitern je Typ mit Erkennen/Bilden/Im Satz bzw. Satzauswahl und Satzpuzzle, Einführungskarte mit Check bei 'kenne ich schon' (Easy nur nach bestandenem Check), Karten und 15-20 Sätze je Einheit per LLM im Werkzeug mit Prüfung durch den Entwickler, Kennzeichnung jedes Satzes mit units und Sichtbarkeitsregel, feste Wendungen als Chunk, Gegenprüfung im Werkzeug (streng/Hinweis), Freischaltung nach Progression mit Anlaufphase (bis 10 Einheiten) und Tageslimit, Grundsatz 'eine Antwort ändert genau einen Lernstand' mit FORM_CONFUSION u. a., Formatversion 2 (doc-7 F10), Formen nach Regeln plus LLM mit Abgleich gegen die Jehle-Datenbank (CC BY-NC-SA 3.0, nur private Prüfung), Übergang über wirksame Stufe ohne Umschreiben der Lerner-DB. doc-3, doc-4, doc-7 und doc-8 angepasst. Umsetzungs-Tasks SG-57 bis SG-65 in m-2; SG-34 hängt von SG-57 und SG-59 ab.
<!-- SECTION:FINAL_SUMMARY:END -->
