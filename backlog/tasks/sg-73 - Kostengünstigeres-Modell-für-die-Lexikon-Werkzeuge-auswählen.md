---
id: SG-73
title: Kostengünstigeres Modell für die Lexikon-Werkzeuge auswählen
status: To Do
assignee: []
created_date: '2026-12-21T15:47:25Z'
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
