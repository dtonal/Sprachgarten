---
id: SG-53
title: Aus einem Foto per KI passende Übungen zusammenstellen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-17T08:54:41Z'
updated_date: '2026-12-23T08:57:56Z'
labels:
  - konzept
  - ki
  - lernlogik
milestone: m-2
dependencies:
  - SG-40
  - SG-41
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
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
- [ ] #1 Der Ablauf aus Sicht von Person A ist beschrieben: Foto aufnehmen oder aus der Galerie wählen, Ergebnis prüfen, Übungen machen
- [ ] #2 Festgelegt ist, was die KI aus dem Foto liefert (Wörter mit Grundform, Sätze aus vorhandenem Text, Übungen mit akzeptierten Antworten) und in welchem Ausgabeformat
- [ ] #3 Festgelegt ist, wie gelieferte Wörter dem Lexikon zugeordnet werden und wie gefundene Einträge dauerhaft in Lernstand und Wiederholung kommen
- [ ] #4 Festgelegt ist, wie Wörter ohne Lexikon-Eintrag einmalig geübt werden, ohne dass Lexikon-Inhalte in der Lerner-DB landen
- [ ] #5 Festgelegt ist, wo Wörter ohne Lexikon-Eintrag gesammelt werden und wie sie in die nächste Lexikon-Erweiterung (SG-34) gelangen
- [ ] #6 Festgelegt ist, wie Fotos mit wenig oder ohne Text behandelt werden (z. B. Marktstand) und wie mit Formen umgegangen wird, die Person A noch nicht gelernt hat (SG-48)
- [ ] #7 Verhalten ohne Netz und bei Fehlern ist festgelegt (z. B. Foto aufnehmen und später verarbeiten); das übrige Training bleibt offline vollständig nutzbar
- [ ] #8 Datenschutz ist festgelegt: welche Daten das Foto an den Anbieter überträgt, ob und wie lange Fotos auf dem Gerät bleiben und welchen Hinweis Person A sieht
- [ ] #9 Einbau in Sitzungsplanung und Zeitbudget (doc-8) und in das Antwortprotokoll ist mit den Regeln aus SG-41 abgestimmt
- [ ] #10 Die Regeln stehen im Konzeptdokument aus SG-41 oder in einem eigenen; die Umsetzungs-Tasks sind im Meilenstein m-2 angelegt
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
1. Konzept in eigenem Dokument doc-13 (Regeln für Übungen aus Fotos) ausarbeiten, aufbauend auf doc-12 (I5-I12): Ablauf, Ausgabeformat, Zuordnung zum Lexikon, Wörter ohne Eintrag, Fotos ohne Text, ungelernte Formen, Rückfall, Datenschutz, Einbau in Sitzung und Protokolle.
2. Offene Grundsatzfragen mit dem Entwickler klären (Abfrage in der Sitzung), Ergebnis in den Notizen festhalten.
3. Verweise in doc-12 (I15), doc-3 (E16), doc-8 und doc-2 nachziehen.
4. Umsetzungs-Tasks im Meilenstein m-2 auf main anlegen und im Dokument nennen.
5. DoD prüfen (Code-Punkte entfallen, nur Dokumente), Review durch projektmanager, PR.
<!-- SECTION:PLAN:END -->
