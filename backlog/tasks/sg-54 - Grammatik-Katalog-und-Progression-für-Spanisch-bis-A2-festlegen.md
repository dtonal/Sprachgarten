---
id: SG-54
title: Grammatik-Katalog und Progression für Spanisch bis A2 festlegen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-17T10:45:02Z'
updated_date: '2026-12-18T06:22:06Z'
labels:
  - konzept
  - lernlogik
milestone: m-2
dependencies: []
documentation:
  - backlog/docs/konzept/doc-1 - Sprachgarten-–-Konzeptentwurf.md
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-6 - Sprachgarten-–-Datenquellen-für-das-Lexikon.md
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
priority: high
type: spike
ordinal: 45000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Bisher lernt die App nur Wörter. Beim Sprachenlernen gibt es aber übergeordnete Konzepte wie Zeitformen, Verneinung, Fragen, Wortstellung oder Kongruenz. Ohne einen Katalog dieser Konzepte weiß die App nicht, welche Grammatik ein Satz voraussetzt, was der Lernende schon kann und was als Nächstes dran ist. Die erste Nutzung (SG-28) hat das gezeigt: Lückensätze verlangten Zeitformen, die nie eingeführt waren (Übergangslösung SG-47). doc-1 (Abschnitte 5, 8.6, 10) und doc-2 (Abschnitt 5) sehen Grammatik als eigene Wissenseinheiten und einen Grammatik-Katalog pro Sprachmodul vor. Dieser Spike legt den Katalog fest. SG-48 baut darauf das Modell der Lerneinheiten.

Vorläufige Entscheidungen des Entwicklers (17.12.2026):
- **Mischform:** Die App schlägt die nächste Einheit vor, führt sie mit einer kurzen Einführungskarte ein (Regel, Tabelle, Beispiele mit bekannten Wörtern) und übt sie danach. „Kenne ich schon“ führt zu einem kurzen Check. Ausführliche Grammatik-Erklärungen bleiben außerhalb der App.
- **Feiner Zuschnitt:** Eine Einheit ist ein klar abgegrenztes Muster, z. B. „Verneinung mit *no*“, „doppelte Verneinung *no … nada/nunca*“, „Indefinido regelmäßig“. Für Spanisch bis A2 sind etwa 30 bis 50 Einheiten zu erwarten.
- **Einführungskarten** entstehen vorab per LLM, werden vom Entwickler geprüft und mit der Lexikon-DB ausgeliefert (Muster doc-3 E15). Die Karten selbst sind nicht Teil dieses Spikes.
- **Alles neu einführen:** Auch Basis-Einheiten (z. B. Präsens regelmäßig, Aussagesatz) werden eingeführt, unabhängig vom vorhandenen Lernstand.

Mögliche Quellen und Kriterien, im Spike zu prüfen:
- Der GER selbst ist sprachneutral und listet keine Grammatik pro Niveau. Für Spanisch ist das Grammatikinventar des Plan Curricular des Instituto Cervantes (A1, A2) das naheliegende Rückgrat. Es ist urheberrechtlich geschützt, also nur als Orientierung nutzen und alles selbst formulieren. Die Lizenzfrage wird wie in doc-6 festgehalten.
- Lehrwerke für A1/A2 als Gegenprobe für Reihenfolge und Zuschnitt, ebenfalls nur als Orientierung.
- Datengestützte Priorisierung: welche Zeitformen und Strukturen in den Sätzen des eigenen Lexikons und in Texten in einfacher Sprache (doc-1 Abschnitt 7) häufig vorkommen.
- Lernziel von Person A (doc-2 Abschnitt 2): Alltag, später Zeitungstexte und Gespräche.
- Für Schwedisch gibt es vermutlich kein gleichwertiges Inventar; zu prüfen sind z. B. die Kurspläne für SFI. Für Schwedisch genügt hier eine Skizze, die zeigt, dass der Aufbau des Katalogs passt (doc-2 Abschnitt 7: Kern bleibt sprachunabhängig).

Datenschutz: Echte Lexikon-Daten bleiben privat (doc-6 Q5). Eine Auswertung ihrer Sätze kommt nur als Zahlen ins Repo, ohne Lexikon-Inhalte.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Der Katalog der Grammatik-Einheiten für Spanisch bis A2 ist festgelegt: je Einheit Name, Typ (Form, Satzbau oder Kongruenz), Niveau, vorausgesetzte Einheiten und ein Beispiel
- [x] #2 Die Reihenfolge der Einheiten (Progression) ist festgelegt und begründet mit Referenzinventar, Häufigkeit in den eigenen Daten und dem Lernziel von Person A
- [x] #3 Die Einheiten, die die heutigen Sätze des Startpakets voraussetzen (Basis-Einheiten), sind benannt
- [x] #4 Die genutzten Quellen und ihre Lizenzen sind geprüft und dokumentiert; keine geschützten Texte sind übernommen
- [x] #5 Das Ergebnis steht im neuen Konzeptdokument zur Grammatik, das SG-48 fortschreibt; doc-1 und doc-2 verweisen darauf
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
1. Quellen und Lizenzen prüfen (Websuche): Grammatikinventar A1/A2 des Plan Curricular des Instituto Cervantes als Rückgrat, einige A1/A2-Lehrwerke bzw. Lehrpläne als Gegenprobe für Reihenfolge und Zuschnitt. Dokumentation wie in doc-6 (Quelle, Lizenz, Art der Nutzung); nur Orientierung, alle Texte selbst formuliert.
2. Eigene Daten auswerten: einmaliges Skript im Scratchpad (nicht unter tools/) mit Regex-Heuristiken über die 415 Sätze des Startpakets (Verneinung, Fragen, ser/estar, gustar, Reflexiva, Objektpronomen, Zeitformen grob), Treffer von Hand nachgeprüft. Ins Repo nur Zahlen und Methode. Einschränkung festhalten: Wegen SG-47 sind Verbsätze nur im Präsens/Infinitiv; die Daten stützen v. a. die Basis-Einheiten, für die Reihenfolge der Zeitformen zählen Referenzinventar und veröffentlichte Häufigkeitsangaben.
3. Katalog entwerfen (ca. 30–50 Einheiten): ID, Name, Typ (Form/Satzbau/Kongruenz), Niveau, vorausgesetzte Einheiten, eigenes Beispiel. Progression mit Begründung (Referenz, Häufigkeit, Lernziel Person A). Basis-Einheiten des Startpakets benennen.
4. Zwischenstand: Katalogentwurf (Einheiten und Reihenfolge) dem Entwickler als Tabelle vorlegen, bevor doc-11 ausformuliert wird.
5. Neues Konzeptdokument doc-11 "Grammatik" (SG-48 schreibt es fort); Verweise in doc-1 (Abschnitte 5, 8.6) und doc-2 (Abschnitt 5).
6. Abschluss: Build-/Emulator-DoD entfällt (nur Dokumente), Review durch projektmanager, PR; low-risk nur nach inhaltlicher Abnahme des Katalogs durch den Entwickler.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-18 (Entscheidung des Entwicklers beim Start): Schwedisch bleibt ab jetzt außen vor. AC #5 (Skizze für Schwedisch) ist gestrichen; der Katalog behandelt nur Spanisch.

2026-12-18 Zwischenstand:
- Quellen: PCIC-Grammatikinventar A1-A2 (cvc.cervantes.es, "Reservados todos los derechos", nur Orientierung; A1 und A2 sind dort gemeinsam ausgewiesen). Gegenprobe: A1-Programm eines Universitäts-Sprachenzentrums auf Basis von "Aula Internacional Plus 1" (Reihenfolge: hay/estar, unregelmäßiges Präsens, pronominale Verben, OD-Pronomen, Perfecto, poder/saber + Inf.). Eine Studie zur Häufigkeit der Zeitformen (Troya Déniz 2007) war nicht abrufbar; es werden keine Zahlen daraus verwendet.
- Auswertung: einmaliges Skript im Scratchpad (Regex + Verblexikon), alle 415 Sätze des Startpakets, Treffer von Hand nachgeprüft. 42 Einheiten kommen vor; 7 Sätze setzen Perfecto, Indefinido oder Imperativ voraus. Abdeckung entlang der Progression: 10 Einheiten -> 29 %, 20 -> 71 %, 31 -> 92 %.
- Nächster Schritt: Katalogentwurf dem Entwickler vorlegen.

2026-12-18 Abstimmung und Abschluss:
- Der Entwickler hat den Katalogentwurf (50 Einheiten, Zuschnitt, Reihenfolge der Zeitformen in A2) und den Umgang mit festen Wendungen (offene Frage für SG-48) bestätigt.
- doc-11 "Grammatik-Katalog und Progression" angelegt: G1 Aufbau einer Einheit (ID-Schema, Typen), G2 Quellen und Lizenzen, G3 Katalog, G4 Progression, G5 Auswertung des Startpakets und Basis-Einheiten (nur Zahlen, keine Lexikon-Inhalte), G6 Folgen, G7 offene Fragen für SG-48. Beispielsätze selbst formuliert und automatisch gegen die Lexikon-Sätze abgeglichen (keine Übernahme).
- Verweise auf doc-11 in doc-1 (Abschnitte 5, 8.6, 10) und doc-2 (Abschnitt 5).
- Folgearbeit aus doc-11 G6/G7 als Notiz in SG-48 und SG-41 auf main vermerkt.
- DoD #1-#4 entfallen: reine Dokumentation, kein App-Code, keine UI. DoD #6 geprüft: Diff ohne private Informationen; Lexikon-Daten nur als Zahlen.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Grammatik-Katalog für Spanisch bis A2 in neuem doc-11 festgelegt: 50 Einheiten (33 A1, 17 A2) mit stabiler ID, Typ (Form/Satzbau/Kongruenz), Niveau, Voraussetzungen und selbst formuliertem Beispiel. Progression begründet mit dem PCIC-Grammatikinventar (nur Orientierung, alle Rechte vorbehalten), einem A1-Lehrplan als Gegenprobe, der Häufigkeit in den 415 Sätzen des Startpakets und dem Lernziel von Person A (Perfecto Ende A1, Indefinido vor Imperfecto, Imperativ zuletzt). 42 Einheiten sind Basis-Einheiten des Startpakets; 8 Einheiten haben dort keine Sätze. Abdeckungskurve zeigt Kaltstart-Problem (10 Einheiten -> 29 % der Sätze nutzbar). Offene Fragen für SG-48 in G7 (Kaltstart, feste Wendungen, Sätze je Einheit, automatische Gegenprüfung). Schwedisch auf Entscheidung des Entwicklers gestrichen (AC entfernt). doc-1 und doc-2 verweisen auf doc-11.
<!-- SECTION:FINAL_SUMMARY:END -->
