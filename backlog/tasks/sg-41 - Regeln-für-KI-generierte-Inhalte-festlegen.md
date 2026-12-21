---
id: SG-41
title: Regeln für KI-generierte Inhalte festlegen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-05T19:39:43Z'
updated_date: '2026-12-21T18:55:43Z'
labels:
  - konzept
  - ki
  - lernlogik
milestone: m-2
dependencies:
  - SG-48
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
priority: high
type: spike
ordinal: 47000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Key-Feature des Ausbaus nach dem MVP: Die App nutzt KI-generierte Inhalte, die zum aktuellen Lernstand passen und vor bzw. zu Beginn einer Sitzung erzeugt werden (Entscheidung des Entwicklers vom 05.12.2026, doc-2 Abschnitt 5). Das Muster dafür steht schon in doc-4 R14: Das LLM erzeugt die Übung zusammen mit den akzeptierten Antworten, die App speichert beides lokal und bewertet offline nach denselben Regeln (R6). Ohne Netz greift sie auf die Übungen aus dem Lexikon zurück.

Offene Fragen aus der Planung (05.12.2026), im Spike zu diskutieren:
- Inhaltsarten für den Anfang, z. B. Mini-Geschichten aus dem eigenen Wortschatz mit Antippen zum Nachschlagen, Lückensätze mit neuen Kontexten, kurze Dialoge.
- Zeitpunkt der Erzeugung: Erst beim Sitzungsstart bedeutet Wartezeit. Alternative: die nächste Sitzung im Hintergrund vorbereiten (nach Sitzungsende oder beim Öffnen der App), sodass die Inhalte zu Beginn bereitliegen und trotzdem zum aktuellen Lernstand passen.
- Offline-Garantie: KI-Inhalte ergänzen das Training, ersetzen die Lexikon-Übungen nie; das Training bleibt ohne Netz vollständig (CLAUDE.md).
- Qualität ohne zweite Prüfrunde: automatische Prüfung in der App (Zielwort enthalten, übrige Wörter bekannt, Schema gültig) und eine Möglichkeit, einen Inhalt zu melden.
- Einbau in Sitzungsplanung und Zeitbudget (doc-8) und Wirkung auf Lernstand und FSRS (doc-4).
- Was davon im Antwortprotokoll landet, damit sich die Regeln später nachjustieren lassen.

Anbindung, Anbieter, Kosten und Schlüsselverwaltung klärt SG-40 (E16); beide können parallel laufen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die Inhaltsarten für den ersten Ausbau sind ausgewählt und je Art beschrieben (Ablauf, Eingabe, Bewertung)
- [ ] #2 Festgelegt ist, wann Inhalte erzeugt werden (beim Sitzungsstart oder vorab im Hintergrund) und wie lange sie gültig bleiben
- [ ] #3 Festgelegt ist, welche Daten aus Lexikon und Lernstand in die Erzeugung eingehen und welches Ausgabeformat das LLM liefert
- [ ] #4 Die automatische Prüfung erzeugter Inhalte in der App und die Meldemöglichkeit für fehlerhafte Inhalte sind festgelegt
- [ ] #5 Rückfall ohne Netz, bei Fehlern oder bei Zeitüberschreitung ist festgelegt; das Training bleibt offline vollständig nutzbar
- [ ] #6 Einbau in Sitzungsplanung, Zeitbudget, Lernstand und Antwortprotokoll ist mit doc-4 und doc-8 abgestimmt
- [ ] #7 Die Regeln stehen in einem neuen Konzeptdokument; die Umsetzungs-Tasks sind im Meilenstein m-2 angelegt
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
1. Ist-Stand sammeln: doc-2 (5, 8), doc-3 E16/E18, doc-4 R6/R12/R14, doc-8, doc-11 G6/G11/G12/G14; Code in core.session, core.learner und Lexikon-DB kurz sichten (was ein Erzeugungsauftrag an Daten bekommen kann).
2. Offene Fragen mit dem Entwickler entscheiden: Inhaltsarten, Zeitpunkt und Gültigkeit, Eingabedaten und Ausgabeformat, Prüfung in der App (auch: G12-Gegenprüfung zur Laufzeit im Sprachmodul?) und Melden, Rückfall, Einbau in Sitzung/Zeitbudget/Lernstand/FSRS, Antwortprotokoll.
3. Neues Konzeptdokument mit den Regeln schreiben; Verweise in doc-2, doc-3, doc-4, doc-8 und doc-11 nachziehen.
4. Umsetzungs-Tasks im Meilenstein m-2 auf main anlegen, Abhängigkeiten zu SG-74 und SG-53 setzen.
5. Abschluss, Review durch projektmanager, PR.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-17 (Entscheidung des Entwicklers): Abhängigkeit zu SG-48 ergänzt. KI-Inhalte aus dem eigenen Wortschatz dürfen nur Formen verwenden, die der Lernende schon kann. Dafür braucht es die Lerneinheiten für Konjugation aus SG-48; die Regeln für die Inhalte bauen darauf auf.

2026-12-18 (aus SG-54): Erzeugte Inhalte dürfen nur freigeschaltete Grammatik-Einheiten voraussetzen und werden mit deren IDs gekennzeichnet (doc-11 G6; Modell der Lerneinheiten in SG-48).

2026-12-18 (aus SG-48): Modell der Lerneinheiten in doc-11 G8-G18. Für KI-Inhalte gilt die Sichtbarkeitsregel (G11.2): erzeugte Sätze dürfen nur freigeschaltete Einheiten voraussetzen und tragen die Kennzeichnung units. Offen für SG-41: ob die Gegenprüfung der Kennzeichnung (G12, heute im Werkzeug unter tools/) für Inhalte zur Laufzeit auch im Sprachmodul der App laufen muss.
<!-- SECTION:NOTES:END -->
