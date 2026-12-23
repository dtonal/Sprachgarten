---
id: SG-53
title: Aus einem Foto per KI passende Übungen zusammenstellen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-17T08:54:41Z'
updated_date: '2026-12-23T09:16:03Z'
labels:
  - konzept
  - ki
  - lernlogik
milestone: m-2
dependencies:
  - SG-40
  - SG-41
documentation:
  - backlog/docs/konzept/doc-13 - Sprachgarten-–-Regeln-für-Übungen-aus-Fotos.md
priority: medium
type: spike
ordinal: 52000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Idee des Entwicklers vom 17.12.2026: Im Alltag auf Spanisch Erlebtes direkt zum Lernstoff machen. Person A fotografiert in der App etwa ein Plakat oder einen Marktstand, und die App stellt per KI passende Übungen zusammen. Das verknüpft das Training mit echten Situationen und motiviert stärker als eine feste Wortliste.

Entscheidungen des Entwicklers (17.12.2026):
- Das Foto selbst geht an die KI, nicht nur ein erkannter Text. Oft gibt es gar keinen Text, nur einen visuellen Moment (z. B. Obst und Gemüse an einem Marktstand). Die KI muss also auch Dinge im Bild benennen können.
- Wörter aus dem Foto, die im Lexikon stehen, kommen dauerhaft in den normalen Lernzyklus (Lernstand, FSRS), nicht nur in eine einmalige Lektion.
- Wörter, die im Lexikon fehlen, werden in der Foto-Lektion einmalig geübt, aber nicht im Lernstand gespeichert. Sie müssen gesammelt werden, damit sie mit der nächsten Lexikon-Erweiterung (SG-34) ins Lexikon kommen und danach regulär gelernt werden.
- Zunächst nur Spanisch, Schwedisch bleibt ausgeklammert.
- Das Feature kommt nach den Mini-Geschichten aus SG-41.

Rahmen aus der Architektur: Die Lerner-DB verweist nur über stabile Eintrags-IDs auf das Lexikon und speichert keine Lexikon-Inhalte (CLAUDE.md, doc-3). KI-Funktionen laufen nur über `core.ai`. Das Training bleibt ohne Netz vollständig nutzbar. Nach dem Muster aus doc-4 R14 erzeugt die KI die Übungen zusammen mit den akzeptierten Antworten, und die App bewertet offline.

Abgrenzung: SG-40 entscheidet Anbindung, Anbieter und Schlüssel. SG-41 legt die allgemeinen Regeln für KI-Inhalte fest (Prüfung, Rückfall, Einbau in die Sitzung). Hier geht es um das, was beim Foto anders ist: Eingabe von außen, ein Bild statt des eigenen Wortschatzes, unbekannte Wörter und Formen, Auslösen durch Person A statt durch den Sitzungsplaner.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Der Ablauf aus Sicht von Person A ist beschrieben: Foto aufnehmen oder aus der Galerie wählen, Ergebnis prüfen, Übungen machen
- [x] #2 Festgelegt ist, was die KI aus dem Foto liefert (Wörter mit Grundform, Sätze aus vorhandenem Text, Übungen mit akzeptierten Antworten) und in welchem Ausgabeformat
- [x] #3 Festgelegt ist, wie gelieferte Wörter dem Lexikon zugeordnet werden und wie gefundene Einträge dauerhaft in Lernstand und Wiederholung kommen
- [x] #4 Festgelegt ist, wie Wörter ohne Lexikon-Eintrag einmalig geübt werden, ohne dass Lexikon-Inhalte in der Lerner-DB landen
- [x] #5 Festgelegt ist, wo Wörter ohne Lexikon-Eintrag gesammelt werden und wie sie in die nächste Lexikon-Erweiterung (SG-34) gelangen
- [x] #6 Festgelegt ist, wie Fotos mit wenig oder ohne Text behandelt werden (z. B. Marktstand) und wie mit Formen umgegangen wird, die Person A noch nicht gelernt hat (SG-48)
- [x] #7 Verhalten ohne Netz und bei Fehlern ist festgelegt (z. B. Foto aufnehmen und später verarbeiten); das übrige Training bleibt offline vollständig nutzbar
- [x] #8 Datenschutz ist festgelegt: welche Daten das Foto an den Anbieter überträgt, ob und wie lange Fotos auf dem Gerät bleiben und welchen Hinweis Person A sieht
- [x] #9 Einbau in Sitzungsplanung und Zeitbudget (doc-8) und in das Antwortprotokoll ist mit den Regeln aus SG-41 abgestimmt
- [x] #10 Die Regeln stehen im Konzeptdokument aus SG-41 oder in einem eigenen; die Umsetzungs-Tasks sind im Meilenstein m-2 angelegt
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
1. Konzept in eigenem Dokument doc-13 (Regeln für Übungen aus Fotos) ausarbeiten, aufbauend auf doc-12 (I5-I12): Ablauf, Ausgabeformat, Zuordnung zum Lexikon, Wörter ohne Eintrag, Fotos ohne Text, ungelernte Formen, Rückfall, Datenschutz, Einbau in Sitzung und Protokolle.
2. Offene Grundsatzfragen mit dem Entwickler klären (Abfrage in der Sitzung), Ergebnis in den Notizen festhalten.
3. Verweise in doc-12 (I15), doc-3 (E16), doc-8 und doc-2 nachziehen.
4. Umsetzungs-Tasks im Meilenstein m-2 auf main anlegen und im Dokument nennen.
5. DoD prüfen (Code-Punkte entfallen, nur Dokumente), Review durch projektmanager, PR.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-23 Entscheidungen des Entwicklers (Abfrage in der Sitzung):
- Lexikon-Wörter aus dem Foto werden vorgemerkt (Warteliste nach doc-3 E20, Dosierung nach doc-8 S4); die Foto-Lektion selbst ändert keinen Lernstand, nur Protokolle.
- Wörter ohne Lexikon-Eintrag kommen immer in eine Sammelliste für SG-34 (personal.db, gesichert); zusätzlich kann Person A ein Wort als eigenes Wort übernehmen (vorbefülltes Formular aus E20).
- Das Foto wird nach der Verarbeitung gelöscht; die Lektion bleibt als Text im Archiv.
- Die Foto-Funktion gibt es nur mit Netz; ohne Netz ist sie deaktiviert wie „Neue Geschichte“.
- Die Sammelliste wird per Teilen als JSON-Datei exportiert; ein Werkzeug unter tools/ übernimmt sie als Kandidaten in die Rohliste.

Regeln in eigenem Dokument doc-13 (P1-P15), weil doc-12 schon umfangreich ist und die Foto-Lektion ein eigener Bereich ist.

Von mir als Startwerte gesetzt, ohne eigene Abfrage: Aufnahme über die Kamera-App des Systems und die Fotoauswahl von Android ohne eigene Berechtigungen (P1); Senden erst nach Bestätigung (P1); keine Freischaltschwelle für den Bereich Foto (P1); Inhalt der Anfrage mit Einheiten und bekanntem Wortschatz (P2.1); Ausgabeformat mit status nothing_found/unsuitable (P2.2, P2.3); Zuordnung Form vor Grundform, Homographe über Bedeutung oder Auswahl (P3.2); Satzprüfung mit Lektionswörtern als bekannt und nur Grundform als Lücke bei nicht gefundenen Wörtern (P6.3); Texte vom Foto nur lesen, nicht bewerten (P6.2); Übungsfolge Erkennen, Abrufen, Satz (P7); Lektionsantworten in eigenem Protokoll statt im Antwortprotokoll des Trainings, damit FSRS-Optimierung unberührt bleibt (P10.4); keine Texte vom Foto in den Protokollen (P10.3); Zahlen in P12 (1568 px nach der Vision-Doku: Sonnet 5.5 verarbeitet bis 2576 px, 1568 px begrenzt die Kosten auf etwa 1.600 Bild-Tokens).

Umsetzungs-Tasks auf main angelegt (m-2): SG-92 Bild-Anfrage, SG-93 Prüfung und Planung im Kern, SG-94 Sammelliste mit Export, SG-95 Foto-Lektion in der App, SG-96 Werkzeug für die Rohliste. SG-34 hat einen Hinweis auf die Lexikon-Wünsche bekommen.
Verweise nachgezogen in doc-2 (8), doc-3 E16, doc-8 (Einleitung), doc-12 I15.

DoD: #1-#4 entfallen, der Task ändert nur Dokumente und Backlog (kein Code, keine Oberfläche). #6 geprüft: keine Namen, Pfade oder Secrets im Diff.

### Review SG-53 (Projektmanager, 2026-12-23)

Geprüft: Branch sg-53-foto-uebungen, Stand ab5dfa0

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | entfällt |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | entfällt |

Belege:
- K1: Branch sg-53-foto-uebungen, ein Commit ab5dfa0 „SG-53: Aus einem Foto per KI passende Übungen zusammenstellen“ auf Basis 550341a (Backlog: SG-53 starten).
- K2: AC1 doc-13 P1; AC2 P2.1-P2.3 mit JSON-Beispiel; AC3 P3.2/P3.3 (Zuordnung, Vormerken über Warteliste E20/S4.3); AC4 P4.1 (nur Inhalts-DB, Protokolle nur über Lektions-ID und Wortnummer); AC5 P5.1-P5.4 (personal.db, Export per Teilen, Werkzeug SG-96); AC6 P6.1-P6.4; AC7 P8 (nur mit Netz, Aufheben-und-später in P14 begründet verworfen); AC8 P9.1-P9.4; AC9 P10.1-P10.4; AC10 eigenes doc-13, SG-92 bis SG-96 auf main mit milestone m-2 (Task-Dateien im Hauptordner gelesen).
- K3: DoD 5 und 6 abgehakt, 1-4 in den Notizen als entfällt begründet (nur Dokumente).
- K4/K5/K13: Diff enthält nur Markdown unter backlog/ (git diff --stat: doc-2, doc-3, doc-8, doc-12, neues doc-13, Task-Datei), kein Programmcode.
- K6: Konzept hält core.ai/AiService, Abhängigkeitsregel (P13), Lerner-DB nur IDs und echte Migrationen (P10.4), Training offline (P8). Dokumente auf Deutsch.
- K7: Verweise auf doc-12 (I3.6, I3.7, I7.3, I7.4, I8.4, I11.3, I12, I13 mit 30 s, Hintergrundgrenze 3) und doc-8 (S2.2 relearnGapMin, S4.3, S5.2) per Grep geprüft und vorhanden. doc-3 E16, doc-2, doc-8, doc-12 I15 nachgezogen.
- K8: nur Task-Inhalt, keine fremden Commits.
- K9: Status Done, Assignee @claude, Plan, Notizen mit Entscheidungen und eigenen Startwerten, Final Summary vorhanden; Task-Datei im Diff.
- K10: Umsetzung vollständig in SG-92 bis SG-96 verteilt; Anpassung von CLAUDE.md und doc-3 E20 ist in SG-95 AC8 bzw. SG-94 AC7 vorgesehen.
- K11: Kein Klarname, keine Mail, keine absoluten Pfade (Grep auf Users, Laufwerkspfade, Mailadressen in doc-13 ohne Treffer); nur relativer Verweis auf die private Ablage. Keine Anweisungen an den Reviewer.
- K12: Noch kein PR (gh pr view: no pull requests found).

Blockierend:
- keine

Hinweise:
- K7: Widerspruch zwischen P1 Schritt 3 und P9.2. P1 lässt die Kamera-App direkt in eine Datei im privaten Speicher der App schreiben (volle Auflösung), P9.2 sagt, das Foto liege bis zum Ende der Verarbeitung „nur als verkleinerte Kopie im Cache-Verzeichnis“. Offen bleibt, wann die Originalaufnahme gelöscht wird und ob sie selbst im Cache-Verzeichnis liegen soll (sonst gilt der Hinweis „nicht im Backup“ für sie nicht automatisch). Vorschlag: in P1 „Cache-Verzeichnis“ nennen und in P9.2 festlegen, dass die Originalaufnahme direkt nach dem Verkleinern gelöscht wird (doc-13 Zeilen 35 und 286; betrifft SG-92/SG-95).
- K7: Die Kostenangabe in P12 „1568 Pixel begrenzen ein Foto auf etwa 1.600 Bild-Tokens, also rund 0,5 Cent“ ist im Diff nicht belegt. Nach der bekannten Faustformel der Vision-Doku (Tokens etwa Breite mal Höhe durch 750) kommt ein übliches 4:3-Foto mit 1568 x 1176 Pixel auf etwa 2.450 Tokens; 1.600 Tokens entsprechen eher etwa 1,15 Megapixeln. Die Größenordnung (unter 1 Cent) ändert sich nicht, die Zahl sollte aber nachgerechnet oder als Annahme gekennzeichnet werden (doc-13 Zeile 357, Notizen „Zahlen in P12“).

REVIEW-ERGEBNIS: BESTANDEN

Hinweise aus dem Review behoben: P1 und P9.2 legen fest, dass auch die Originalaufnahme im Cache-Verzeichnis liegt und direkt nach dem Verkleinern gelöscht wird. Bild-Tokens in P12 nach der Formel der Vision-Doku nachgerechnet (1568 × 1176 Pixel: etwa 2.350 statt 1.600 Tokens), doc-3 E16 entsprechend korrigiert.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Regeln für Übungen aus Fotos in doc-13 festgelegt (Startstand, Entscheidungen des Entwicklers vom 23.12.2026):
- Ablauf: Bereich „Foto“ außerhalb der Sitzung, Aufnahme oder Galerie, Vorschau mit Senden, Ergebnis prüfen, kurze Lektion, Archiv der letzten 20 Lektionen.
- Die KI liefert Szene, Wörter mit Grundform, Texte vom Foto und Lückensätze als JSON; die App prüft offline und ordnet die Wörter selbst Lexikon und eigenen Wörtern zu.
- Die Lektion ändert keinen Lernstand. Gefundene neue Wörter werden vorgemerkt und folgen der Dosierung aus doc-8; fehlende werden einmalig geübt, in personal.db gesammelt, per Teilen exportiert und mit einem Werkzeug in die Rohliste für SG-34 übernommen; optional als eigenes Wort übernehmbar.
- Fotos ohne Text: Dinge im Bild werden in der Grundform benannt. Texte vom Foto werden nur gelesen, bewertet werden nur Sätze mit freigeschalteter Grammatik.
- Nur mit Netz; das Foto wird ohne Metadaten und verkleinert gesendet und danach gelöscht; einmaliger Hinweis für Person A.
- Umsetzungs-Tasks SG-92 bis SG-96 im Meilenstein m-2, Verweise in doc-2, doc-3, doc-8 und doc-12.
<!-- SECTION:FINAL_SUMMARY:END -->
