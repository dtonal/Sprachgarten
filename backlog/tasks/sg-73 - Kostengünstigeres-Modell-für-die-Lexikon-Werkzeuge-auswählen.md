---
id: SG-73
title: Kostengünstigeres Modell für die Lexikon-Werkzeuge auswählen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-21T15:47:25Z'
updated_date: '2026-12-27T17:18:23Z'
labels:
  - lexikon
dependencies: []
references:
  - tools/lexicon/lexicon_tools/batch.py
  - tools/lexicon/units_batch.py
  - tools/lexicon/enrich_batch.py
priority: medium
type: spike
ordinal: 62000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die Lexikon-Werkzeuge (enrich_batch.py für die Anreicherung, units_batch.py für Karten und Sätze je Einheit) nutzen fest Claude Opus 5.5 mit effort high (`MODEL` in tools/lexicon/lexicon_tools/batch.py), auch für die zweite Prüfrunde. SG-60 hat damit für 50 Einheiten etwa 15,30 USD gekostet, davon ein großer Teil Nachdenken, das als Ausgabe berechnet wird. Für die Aufgaben (kurze A1/A2-Sätze, Übersetzungen, Prüfung nach einer festen Checkliste) ist das wahrscheinlich überdimensioniert, und mit Schwedisch und weiteren Wortpaketen kommen mehr Läufe.

Zu klären:
- Welche Modelle und Einstellungen in Frage kommen: Claude Sonnet 5.5 und Haiku 5.5, niedrigerer effort, getrennte Modelle für Herstellung und Prüfrunde, Arbeit im Claude-Code-Abo statt über die API für kleine Läufe. Andere Anbieter nur, wenn sie deutlich günstiger sind und zu doc-3 E15 (ein Key nur für die Lexikon-Aufbereitung, nur der Entwickler führt API-Befehle aus) und zum Datenschutz passen.
- Wie sich die Qualität vergleichen lässt: dieselbe Stichprobe (z. B. 5 Einheiten aus SG-60 und 20 Wörter der Anreicherung) mit den Kandidaten erzeugen und nach den vorhandenen automatischen Prüfungen (unitmake.check_item, Gegenprüfung P11, Prüfung der Anreicherung) und einer kurzen Durchsicht bewerten. Die Ergebnisse von SG-60 dienen als Vergleich.
- Was es kostet: Kosten je Einheit bzw. je Wort aus den Batch-Ergebnissen (Ein- und Ausgabe-Tokens getrennt protokollieren).

Ergebnis ist eine Entscheidung des Entwicklers (Modell und effort je Werkzeug und Schritt), festgehalten in doc-3 E15, und die Umsetzung als Einstellung in den Werkzeugen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die Werkzeuge protokollieren Ein- und Ausgabe-Tokens und Kosten je Einheit bzw. je Paket; Modell und effort sind je Werkzeug und Schritt (Herstellung, Prüfrunde) einstellbar, mit Unit-Tests
- [ ] #2 Mindestens zwei günstigere Varianten (z. B. Sonnet 5.5 und Haiku 5.5 oder niedrigerer effort) sind an derselben Stichprobe gegen die Ergebnisse von SG-60 verglichen: Prüffehler, Befunde der Durchsicht, Kosten; Ergebnis in den Task-Notizen
- [ ] #3 Der Entwickler hat Modell und effort je Werkzeug und Schritt entschieden; doc-3 E15 und die README der Lexikon-Werkzeuge sind angepasst
- [ ] #4 Die API-Befehle (submit, collect) führt weiter nur der Entwickler aus; der Vergleich verursacht höchstens etwa 3 USD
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
1. Einstellungen: Modell und effort je Werkzeug und Schritt (Anreicherung: enrich, review, label; Einheiten: make, review) statt fest MODEL/EFFORT in batch.py; Preise je Modell (Opus 5.5, Sonnet 5.5, Haiku 5.5) für die Kostenschätzung; Modell und effort stehen in Batch-Protokoll und notes.md.
2. Protokoll: Ein- und Ausgabe-Tokens (inkl. Cache) und geschätzte Kosten je Einheit bzw. je Paket im Batch-Protokoll; status zeigt Summen je Schritt und Modell.
3. Unit-Tests für Einstellungen, Preise und Protokoll (Fake-Client, keine API).
4. Vergleich (Entwickler führt submit/collect aus, höchstens ca. 3 USD): Schwerpunkt Wortschatz, da die Erweiterung fast nur dort anfällt. Stichprobe: die nächsten 2 Pakete nach Rang (100 Wörter) und 2-3 Einheiten aus SG-60, in getrenntem Arbeitsverzeichnis ohne Übernahme ins Lexikon. Varianten: A Opus 5.5 medium, B Sonnet 5.5 medium, C Haiku 5.5 medium, Prüfrunde jeweils Opus 5.5 medium. Bewertung: automatische Prüfungen (enrich check, unitmake.check_item, P11), Korrekturen der Prüfrunde, Durchsicht mit Blick auf Grammatik-Kennzeichnungen, Kosten je Wort bzw. Einheit; Vergleich mit SG-60 und SG-10.7.
5. Ergebnis in den Notizen, Entscheidung des Entwicklers je Werkzeug und Schritt, doc-3 E15 und tools/lexicon/README.md anpassen, Standardwerte setzen.
Andere Anbieter geprüft und verworfen (nicht deutlich günstiger, Aufwand für zweites SDK und Secret); Prüfrunde durch ein Modell eines anderen Anbieters als mögliche spätere Option.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-27 Vorklärung mit dem Entwickler:
- Andere Anbieter (OpenAI, Google Gemini, Mistral, DeepSeek) nach Preisvergleichsseiten Dritter geprüft und verworfen: im Batch-Betrieb nicht deutlich günstiger als die Claude-Modelle (GPT-6 Luna gleich teuer wie Haiku 5.5, Mittelklasse höchstens etwa 25 % billiger als Sonnet), dafür zweites SDK, eigenes Batch-Format und ein fünftes Secret (CLAUDE.md, Sperrliste). DeepSeek zusätzlich wegen Verarbeitung in China ausgeschlossen. Eine Prüfrunde durch ein Modell eines anderen Anbieters bleibt als mögliche spätere Option für die Qualität, nicht für die Kosten.
- Schwerpunkt Wortschatz: Die 50 Einheiten sind fertig (SG-60, 15,30 USD), neue kommen erst mit Schwedisch oder einer Stufe über A2. Offen sind 1864 rohe Einträge, nach SG-10.7 etwa 0,40 USD je Paket mit 50 Einträgen (Anreicherung 0,27, Prüfrunde 0,13), also rund 15 USD mit Opus 5.5 high. Stichprobe daher 2 Pakete Wortschatz (100 Einträge) und 3 Einheiten.
- Seit SG-60 gibt es Claude Opus 5.6 und Sonnet 5.6 zum Preis der 5.5er; für unsere Batch-Anfragen ändert sich nur die Modell-ID (Opus 5.6 verlangt 30 Tage Datenaufbewahrung, der Standard). Entscheidung des Entwicklers: Vergleich mit A Opus 5.6 medium, B Sonnet 5.6 medium, C Haiku 5.5 medium; Prüfrunde jeweils Opus 5.6 medium. Maßstab bleiben SG-60 und SG-10.7 (Opus 5.5 high).
- Preise aus der offiziellen Preisseite (27.12.2026) in batch.PRICES; Haiku 5.5 kostet bei Prompts über 100.000 Tokens das Fünffache. Prompts der Werkzeuge haben etwa 87.000 bis 90.000 Zeichen, also deutlich weniger.

Umsetzung AC #1: batch.SETTINGS mit Modell und effort je Werkzeug und Schritt (Standard vorerst unverändert Opus 5.5 high), Optionen --model und --effort bei submit in enrich_batch.py und units_batch.py. Das Batch-Protokoll (batches.json) hält Modell, effort und je Paket bzw. Einheit die Tokens (Eingabe, Cache lesen und schreiben, Ausgabe) mit geschätzten Kosten; status zeigt je Batch eine Zeile mit Summen und Kosten je Anfrage. notes.md nennt das Modell auch für die Prüfrunde. Tests in test_batch.py und test_unitmake.py.

Vergleich vorbereitet in ../Sprachgarten-lexikon/vergleich-sg73/{a-opus,b-sonnet,c-haiku} (Kopien von lexicon, grammar, units, enrichment mit leerem Batch-Protokoll): je Paket 7 und 8 (Rang 276-358) vorbereitet, Einheiten es.praes.ar, es.pron.stellung (in SG-60 am Ausgabelimit gescheitert) und es.satz.relativ (in SG-60 von Hand korrigiert). Die Kopien werden nach der Auswertung vor der nächsten Sicherung gelöscht, weil backup.py den ganzen Ordner außer backups/ sichert.
<!-- SECTION:NOTES:END -->
