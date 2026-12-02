---
id: SG-11
title: Regeln für Übungsleiter und Wiederholung festlegen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-01T19:19:37Z'
updated_date: '2026-12-02T18:55:43Z'
labels:
  - konzept
  - lernlogik
milestone: m-1
dependencies:
  - SG-2
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-1 - Sprachgarten-–-Konzeptentwurf.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
priority: high
type: spike
ordinal: 15000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
In SG-2 ist nur das Datenmodell festgelegt (doc-3): Jeder Lexikon-Eintrag hat pro Lerner einen FSRS-Wiederholungsstand und eine Stufe auf der Übungsleiter (Stufen 1–4 aus doc-2). FSRS bestimmt, wann ein Eintrag wieder dran ist, die Stufe bestimmt, welche Übung kommt. Bewertet wird automatisch aus der Antwort, ohne Selbsteinschätzung.

Offen sind die didaktischen Regeln, die beides verbinden. Sie sind bewusst aus der Architektur herausgelöst, weil sie nach den ersten Wochen echter Nutzung durch Person A und Person B nachjustiert werden sollen.

Startvorschlag aus der Diskussion zu SG-2 (noch nicht entschieden):
- richtig: eine Stufe hoch (max. Stufe 4), FSRS-Bewertung „Good“
- falsch: eine Stufe runter, FSRS-Bewertung „Again“
- „kenne ich schon“ in Stufe 1: direkt auf Stufe 3
- „sitzt“ = Stufe 4 und FSRS-Stabilität über einer Schwelle (z. B. 21 Tage)
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Regeln für Auf- und Abstieg auf der Übungsleiter sind für richtige und falsche Antworten festgelegt
- [x] #2 Abbildung einer Antwort auf die FSRS-Bewertung (Again/Hard/Good/Easy) ist festgelegt, inkl. ob die Antwortzeit einfließt
- [x] #3 Wirkung von „kenne ich schon“ auf Stufe und FSRS-Stand ist festgelegt
- [x] #4 Kriterien für die Status „im Training“ und „sitzt“ sind festgelegt
- [x] #5 Verhalten bei vertippten, aber fast richtigen Antworten in Stufe 3 ist festgelegt
- [x] #6 Alle Schwellwerte sind als Konfiguration benannt, damit sie ohne Codeänderung der Logik angepasst werden können
- [x] #7 Regeln sind als Backlog-Dokument gespeichert und mit dieser Task verknüpft
- [x] #8 Festgelegt ist, wie die Antwortoptionen (Ablenker) in Stufe 1 und 2 ausgewählt werden: ähnlich, aber eindeutig falsch (doc-1 8.1)
- [x] #9 Festgelegt ist für Stufe 3, wie mit mehreren richtigen Zielwörtern zu einer deutschen Bedeutung (Synonyme) umgegangen wird
- [x] #10 Festgelegt ist, wie Akzente und Sonderzeichen (á, ñ, å, ä, ö), Groß-/Kleinschreibung und Artikel beim Tippen bewertet werden; sprachspezifische Teile sind als Aufgabe des Sprachmoduls (lang.api) benannt
- [x] #11 Festgelegt ist für Stufe 4, ob die gebeugte Form oder das Lemma eingegeben wird und ob getippt oder ausgewählt wird
- [x] #12 Festgelegt ist, wie feste Wendungen die Stufen 1–4 durchlaufen
- [x] #13 Anforderungen an das Lexikon-Format, die aus diesen Regeln folgen (z. B. Synonyme, erlaubte Alternativen), sind an SG-10.2 übergeben
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Didaktische Kernentscheidungen mit dem Entwickler klären (kenne ich schon, fast richtig, Stufe 4, Artikel)
2. Regeldokument doc-4 unter backlog/docs/konzept schreiben (Leiter, FSRS-Abbildung, Status, Antwortbewertung, Ablenker, Synonyme, feste Wendungen, Konfiguration)
3. Anforderungen an das Lexikon-Format an SG-10.2 übergeben, Sprachmodul-Aufgaben an SG-19
4. doc-3 E12 und Vertagt-Liste auf doc-4 verweisen lassen
5. Task mit doc-4 verknüpfen, ACs abhaken, PR
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-02 (Projekt-Review): AC #8–#13 ergänzt. Die Regeln für die einzelnen Übungen (Ablenker, Synonyme, Tipp-Toleranz, Lückensatz, feste Wendungen) waren bisher in keinem Task verortet und beeinflussen das Lexikon-Format (SG-10.2). Die Zusammenstellung ganzer Sitzungen (Zeitbudget, Dosierung) steht in SG-18. Grundlage zum Nachjustieren ist das Antwortprotokoll der Lerner-DB.

2026-12-02: Kernentscheidungen mit dem Entwickler geklärt: „kenne ich schon“ → Stufe 3 + Easy ohne Sofortprüfung; „fast richtig“ zählt für die Leiter wie richtig, FSRS Hard; Stufe 4 = gebeugte Form tippen; Artikel in Stufe 3 Pflicht. Diskutiert und für das MVP verworfen: LLM als Prüfer zur Laufzeit (offline, kein Key, Wartezeit, schwankende Bewertung). Das LLM liefert stattdessen bei der Aufbereitung Alternativen und weitere passende Formen; für zur Laufzeit erzeugte Übungen nach dem MVP ist das Muster in doc-4 R14 beschrieben.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Regeln für Übungsleiter und Wiederholung in doc-4 festgelegt:
- Ergebnisklassen: richtig, fast richtig, falsch, anderes passendes Wort, kenne ich schon (R1)
- Auf-/Abstieg um je eine Stufe, Endstufe 3 oder 4 je nach brauchbarem Lückensatz (R2)
- FSRS-Abbildung Good/Hard/Again/Easy, Antwortzeit wird nur protokolliert (R3)
- „kenne ich schon“: Stufe 3 + Easy (R4); „sitzt“ = Endstufe und Stabilität ≥ 21 Tage (R5)
- Tipp-Toleranz (Akzente, Tippfehler nach Länge, Artikel, Grundform statt Form) mit Aufteilung Kern/Sprachmodul (R6)
- Synonyme in Stufe 3 (R7), Lückensatz mit gebeugter Form (R8), Ablenker (R9), feste Wendungen (R10)
- Konfigurationsnamen mit Startwerten (R11), Antwortprotokoll zum Nachjustieren (R12)
- Format-Anforderungen an SG-10.2 (R13) und Sprachmodul-Aufgaben an SG-19 übergeben; doc-1 und doc-3 verweisen auf doc-4
<!-- SECTION:FINAL_SUMMARY:END -->
