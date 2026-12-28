---
id: SG-97
title: >-
  Spanische Texte aus Foto oder Screenshot lesen, übersetzen und Wörter
  übernehmen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-23T09:21:48Z'
updated_date: '2026-12-28T10:15:49Z'
labels:
  - konzept
  - ki
  - lernlogik
milestone: m-2
dependencies:
  - SG-53
documentation:
  - backlog/docs/konzept/doc-13 - Sprachgarten-–-Regeln-für-Übungen-aus-Fotos.md
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
priority: medium
type: spike
ordinal: 91000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Idee des Entwicklers vom 23.12.2026: Person A fotografiert einen spanischen Text oder macht einen Screenshot, die App hilft beim Übersetzen und übernimmt Wörter daraus für das Training. Das führt direkt zum Ziel „Texte lesen“ (doc-2 Abschnitt 2), mit echten Texten statt erzeugter Geschichten.

Anders als die Foto-Lektion aus doc-13 (SG-53) ist hier der Text das Ziel, nicht der Lernstoff: Es geht ums Verstehen eines echten, oft längeren Texts. Vieles gibt es schon oder ist geplant und soll wiederverwendet werden: Bild-Anfrage ohne Metadaten (SG-92), Zuordnung zum Lexikon, Vormerken, Sammelliste und eigene Wörter (doc-13 P3 bis P5, SG-93 bis SG-95), Lesen mit Übersetzung je Satz, Antippen und Vorlesen (doc-12 I3.3, SG-80). Naheliegend ist ein zweiter Modus der Foto-Funktion („Text lesen“) statt eines eigenen Bereichs; das ist zu entscheiden.

Offene Fragen an den Entwickler, beim Start zu klären:
- Hauptziel: eher verstehen (Lesehilfe) oder eher Wörter sammeln?
- Typische Texte: Schild oder Speisekarte, Buchseite, Artikel, Chat? Daraus folgen Grenzen für Länge, Wartezeit und Kosten; doc-13 rechnet mit höchstens 12 Wörtern und 6 kurzen Texten.
- Quelle: nur Foto und Screenshot oder auch Text, der aus einer anderen App geteilt oder eingefügt wird (dann geht kein Bild an den Anbieter)? Texterkennung auf dem Gerät als Alternative zum Bild an die KI.
- Übersetzung: ganz, satzweise aufdeckbar oder mit kurzen Erklärungen zu Formen?
- Wörter: Bei vielen unbekannten Wörtern darf nicht alles automatisch auf die Warteliste; Auswahl über Antippen, Liste oder Häufigkeit?
- Datenschutz: Screenshots von Chats enthalten Namen und Nachrichten Dritter, die doc-13 P9.4 bei der Foto-Lektion gerade ablehnt. Was darf gesendet, gespeichert und protokolliert werden?
- Bleibt der Text gespeichert (z. B. im Archiv von „Lesen“), und wie lange? Fremde Texte sind urheberrechtlich geschützt, für den Eigengebrauch unkritisch.

Zunächst nur Spanisch.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die offenen Fragen aus der Beschreibung sind mit dem Entwickler geklärt und in den Notizen festgehalten
- [ ] #2 Der Ablauf aus Sicht von Person A ist beschrieben, einschließlich Quelle des Texts (Foto, Screenshot, gegebenenfalls geteilter Text) und Abgrenzung zur Foto-Lektion aus doc-13
- [ ] #3 Festgelegt ist, was an den Anbieter geht und was die KI liefert (Text, Übersetzung, Wörter, gegebenenfalls Erklärungen), mit Ausgabeformat und Grenzen für Länge, Wartezeit und Kosten
- [ ] #4 Festgelegt ist, wie Übersetzung und Lesehilfe angezeigt werden und was davon offline wieder lesbar ist
- [ ] #5 Festgelegt ist, welche Wörter wie in Vormerkung, eigene Wörter oder Sammelliste kommen, ohne die Dosierung aus doc-8 zu umgehen und ohne Wortinhalte in der Lerner-DB
- [ ] #6 Datenschutz ist festgelegt, besonders für Screenshots mit Angaben Dritter: Senden, Speichern, Protokoll und Hinweis für Person A
- [ ] #7 Verhalten ohne Netz und bei Fehlern ist festgelegt; das Training bleibt offline vollständig nutzbar
- [ ] #8 Die Regeln stehen in doc-13 oder einem eigenen Dokument, Verweise in doc-2, doc-3 und doc-12 sind nachgezogen; die Umsetzungs-Tasks sind im Meilenstein m-2 angelegt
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
1. Offene Fragen mit dem Entwickler klären (erledigt, Notizen)
2. doc-13, doc-12 (Lesen I3), doc-8, doc-3, doc-2 lesen
3. Regeln als eigenes Dokument (Text lesen aus Foto/Screenshot/geteiltem Text) schreiben, Abschnitte nach AC 2 bis 7
4. Verweise in doc-2, doc-3, doc-12, doc-13 nachziehen
5. Umsetzungs-Tasks in m-2 auf main anlegen
6. Review mit projektmanager, PR
<!-- SECTION:PLAN:END -->
