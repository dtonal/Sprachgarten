---
id: SG-53
title: Aus einem Foto per KI passende Übungen zusammenstellen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-17T08:54:41Z'
updated_date: '2026-12-23T09:13:47Z'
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
