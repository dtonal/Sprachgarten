---
id: SG-73
title: Kostengünstigeres Modell für die Lexikon-Werkzeuge auswählen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-21T15:47:25Z'
updated_date: '2026-12-27T18:37:17Z'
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
- [x] #1 Die Werkzeuge protokollieren Ein- und Ausgabe-Tokens und Kosten je Einheit bzw. je Paket; Modell und effort sind je Werkzeug und Schritt (Herstellung, Prüfrunde) einstellbar, mit Unit-Tests
- [x] #2 Mindestens zwei günstigere Varianten (z. B. Sonnet 5.5 und Haiku 5.5 oder niedrigerer effort) sind an derselben Stichprobe gegen die Ergebnisse von SG-60 verglichen: Prüffehler, Befunde der Durchsicht, Kosten; Ergebnis in den Task-Notizen
- [x] #3 Der Entwickler hat Modell und effort je Werkzeug und Schritt entschieden; doc-3 E15 und die README der Lexikon-Werkzeuge sind angepasst
- [x] #4 Die API-Befehle (submit, collect) führt weiter nur der Entwickler aus; der Vergleich verursacht höchstens etwa 3 USD
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [x] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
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

2026-12-27 Vergleich (submit und collect hat der Entwickler ausgeführt, Kosten laut Protokoll 2,78 USD):

Anreicherung, Pakete 7 und 8 (100 Einträge, Rang 276-358), Prüfrunde jeweils Opus 5.6 medium:
- A Opus 5.6 medium: 0,30 USD je Paket + Prüfrunde 0,11 = 0,41 USD (0,8 Cent je Eintrag); Ausgabe 21.500-24.600 Tokens je Paket. Prüfrunde 0 Korrekturen. enrich.py check 0 Fehler, 4+4 Warnungen; check_units.py nach Übernahme in die Kopie 1 Fehler (P12 joven: Form f.sg fehlt). Bericht gründlich, erkennt gracia als Fehllemmatisierung von gracias (deprecated).
- B Sonnet 5.6 medium: 0,15 USD je Paket + Prüfrunde 0,07 = 0,22 USD (0,4 Cent je Eintrag); Ausgabe 22.400-23.200 Tokens. Prüfrunde 4 Korrekturen (Adjektiv als Adverb übersetzt, Genus-Regel bei policía, unnatürlicher Satz mit celebrar, fehlende Kennzeichnung es.satz.relativ). enrich.py check 0 Fehler, 3+4 Warnungen; check_units.py 4 Fehler P11 (Kennzeichnung nicht erkannt, z. B. como in „por eso como“, weil comer noch roh ist; vermutlich größtenteils Fehlalarme, vor einer Übernahme von Hand ansehen). gracia als „der Witz“ angereichert, joven ohne Formangabe.
- C Haiku 5.5 medium: keine Antwort, beide Pakete stop_reason max_tokens, auch nach Anheben des Limits auf 64.000 (nur Nachdenken), zusammen 0,06 USD.
- A und B: Hauptbedeutung oder Genus weichen in 14 von 100 Einträgen ab, meist nur die Reihenfolge der Synonyme; Warnungen zu Genus und Wortart fast gleich.
- Vergleich SG-10.7 (Opus 5.5 high): 0,40 USD je Paket. Opus 5.6 medium spart also nichts.

Einheiten es.praes.ar, es.pron.stellung, es.satz.relativ (Prüfrunde Opus 5.6 medium):
- A Opus 5.6: 0,14 USD je Einheit + Prüfrunde 0,09 = 0,23 USD; 5 Korrekturen; danach 1 Fehler (es.satz.relativ: amigo ohne Artikel, wie in SG-60 von Hand behoben), 17 Warnungen.
- B Sonnet 5.6: 0,07 + 0,06 = 0,14 USD; 11 Korrekturen, fast nur fehlende richtige Wortstellungen (altOrders), eine fehlende -ndo-Erklärung, zwei Übersetzungen; danach 0 Fehler, 12 Warnungen.
- C Haiku 5.5: 0,01 + 0,11 = 0,12 USD; 36 Korrekturen, darunter eine sachlich falsche Regel (für Orte donde) und Satzpuzzles, bei denen die falschen Kacheln einen richtigen Satz ergaben; danach 0 Fehler, 35 Warnungen. Ausgabe 36.000-37.000 Tokens je Einheit.
- Vergleich SG-60 (Opus 5.5 high): 0,29 USD je Einheit.

Hochrechnung restlicher Grundwortschatz (1864 Einträge, ca. 38 Pakete): Opus 5.6 allein etwa 15,60 USD, Sonnet 5.6 mit Opus-Prüfrunde etwa 8,40 USD.

Entscheidung des Entwicklers (27.12.2026), wie empfohlen: Anreicherung und Nachanreicherung Sonnet 5.6 medium, Prüfrunde der Anreicherung Opus 5.6 medium, Einheiten Herstellung und Prüfrunde Opus 5.6 medium, Haiku nicht verwenden. Umgesetzt in batch.SETTINGS, festgehalten in doc-3 E15 (Abschnitt Modellwahl) und tools/lexicon/README.md. Die Nachanreicherung (label) wurde nicht verglichen; sie ist der Herstellung ähnlich und für neue Pakete kaum noch nötig, weil neue Pakete gleich mit Kennzeichnung angereichert werden.

Weitere Änderung: Ausgabelimit der Anreicherung von 32.000 auf 64.000 Tokens (batch.MAX_TOKENS), weil Opus 5.6 schon bis 25.000 brauchte; bezahlt wird nur, was anfällt.

Nebenbei: check_units.py lief zur Kontrolle einmal über das echte Lexikon (0 Fehler) und schrieb dabei lexicon/es.units-report.txt der privaten Ablage neu, Daten unverändert. Die Vergleichskopien unter ../Sprachgarten-lexikon/vergleich-sg73/ löscht der Entwickler vor der nächsten Sicherung (backup.py nimmt sonst den Ordner mit). Python-Abhängigkeiten liefen für Tests und Vergleich aus einer venv nach tools/lexicon/README.md.

DoD #1-#3: assembleDebug, testDebugUnitTest, spotlessCheck und lint grün (mit --no-daemon, der gemeinsame Daemon meldete einen KSP-Fehler beim Laden einer Klasse, ohne Bezug zur Änderung); Lexikon-Tests 214 grün. DoD #4 entfällt: keine UI-Änderung. CHANGELOG entfällt: auf dem Gerät ändert sich nichts.

### Review SG-73 (Projektmanager, 2026-12-27)

Geprüft: Branch sg-73-modellwahl-lexikon, Stand 10d2df7

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | Hinweis |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Belege zu den ok-Punkten:
- K1: Branch sg-73-modellwahl-lexikon, drei Commits im Format `SG-73: <Titel>` (git log e8c8574..HEAD).
- K2: AC #1 batch.SETTINGS, batch.setting, --model/--effort in enrich_batch.py und units_batch.py, batch.log_usage schreibt Tokens und Kosten je Paket bzw. Einheit in batches.json, batch.summary in status; Tests in test_batch.py (test_setting, test_estimate_cost*, test_usage_log_and_summary, test_model_and_effort_per_batch, test_unknown_model_is_refused) und test_unitmake.py (test_model_effort_and_usage_per_unit). AC #3 doc-3 E15 Abschnitt Modellwahl und tools/lexicon/README.md stimmen mit SETTINGS überein. AC #4 Summe der Kostenschätzungen laut Notizen 2,78 USD; die Einzelwerte je Paket und Einheit in den Notizen passen rechnerisch zu den Batch-Summen.
- K3: alle DoD-Punkte abgehakt, DoD #4 und CHANGELOG in den Notizen als entfällt begründet.
- K6: nur tools/ und Dokumente, Key bleibt beim Entwickler (doc-3 E15), keine Versionsangaben außerhalb von libs.versions.toml berührt.
- K7: doc-3 E15 im Branch angepasst, Kopfzeile ergänzt, Begründung aus dem Vergleich nachvollziehbar.
- K8: Ausgabelimit 64.000 gehört zum Vergleich und ist in den Notizen begründet.
- K9: Status Done, Assignee @claude, Plan, Notizen mit Abweichungen (5.6er statt 5.5er Modelle), Final Summary; Task-Datei im Diff.
- K11: keine Klarnamen, Pfade mit Benutzernamen oder Secrets im Diff und in den Commit-Nachrichten (Autor nur GitHub-noreply).
- K12: noch kein PR (gh pr list --head sg-73-modellwahl-lexikon leer). Der Diff berührt die Sperrliste nicht (nur tools/lexicon, doc-3, Task-Datei), Tests für die geänderte Logik liegen im Diff; low-risk ist damit möglich.

Blockierend:
- keine

Hinweise:
- K2: AC #2 verlangt zwei günstigere Varianten gegen die Ergebnisse von SG-60. Für die Anreicherung lieferte nur Sonnet 5.6 ein Ergebnis (Haiku 5.5 beide Pakete stop_reason max_tokens, Opus 5.6 medium kostet mit 0,41 USD je Paket nicht weniger als SG-10.7 mit 0,40 USD). Die Pakete 7 und 8 sind neu, ein Qualitätsvergleich mit Opus 5.5 high an denselben Einträgen gibt es dort nicht; Maßstab war Variante A. Für die Einheiten sind beide günstigeren Varianten verglichen. Für den Zweck (Entscheidung) gleichwertig und in den Notizen offen beschrieben; der Entwickler hat entschieden.
- K4: Eigener Lauf der Lexikon-Tests nicht möglich: Mit dem System-Python scheitern die Tests an `ModuleNotFoundError: No module named jsonschema` (Umgebung, nicht der Code), der Aufruf über die venv wird vom Bash-Wächter blockiert. Grundlage sind die Notizen (214 Tests grün) und die CI des PRs, die die Lexikon-Tests als Pflicht-Check ausführt. Gradle-Prüfungen entfallen nach doc-5 K4 (keine Dateien unter app/, gradle/ oder *.gradle.kts im Diff); laut Notizen trotzdem grün mit --no-daemon.
- K13: `batch.estimate_cost` wirft KeyError, wenn batches.json ein Modell enthält, das später aus PRICES entfernt wird; `status` (über batch.summary nur bei fehlender usage geschützt) und `collect` eines offenen Batches brechen dann ab. Heute nicht erreichbar, weil --model nur Werte aus MODELS zulässt; beim Entfernen alter Preise beachten (tools/lexicon/lexicon_tools/batch.py, estimate_cost und log_usage).
- K13: `batch.summary` meldet bei einem neuen Batch, dessen Anfragen alle errored oder expired sind, ebenfalls „(no tokens logged)“, als wäre es ein Batch vor SG-73 (batch.py, summary). Nur Anzeige.
- K13: Der Kommentar zu MAX_TOKENS nennt 128000 als Grenze aller Modelle; für Haiku 5.5 im Diff nicht belegt (batch.py, Kommentar über MAX_TOKENS). Ansonsten geprüft und ohne Befund: Kosten mit Batch-Rabatt 0,5 entsprechen den alten BATCH_PRICES für Opus 5.5, Haiku-Aufschlag zählt Eingabe und beide Cache-Anteile und greift erst über 100.000 Tokens, cache_write passt zum 5-Minuten-Cache (`cache_control` ephemeral ohne ttl), alte Batches ohne model fallen auf LEGACY_MODEL zurück, auch beim Abholen eines vor SG-73 abgeschickten Batches; Tokens werden auch bei stop_reason max_tokens protokolliert.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Modell und effort der Lexikon-Werkzeuge sind je Werkzeug und Schritt einstellbar, und die Wahl ist nach einem Vergleich entschieden.

- batch.SETTINGS legt Modell und effort je Schritt fest, submit --model/--effort weicht für einen Batch ab; batch.PRICES enthält die Preise für Opus 5.6/5.5, Sonnet 5.6/5.5 und Haiku 5.5 (Aufschlag über 100.000 Tokens).
- batches.json protokolliert Modell, effort, Tokens und geschätzte Kosten je Paket bzw. Einheit; status zeigt sie je Batch, notes.md nennt das Modell auch für die Prüfrunde. Ausgabelimit der Anreicherung 64.000 Tokens.
- Vergleich an 2 Paketen (100 Einträge) und 3 Einheiten für 2,78 USD: Sonnet 5.6 mit Opus-Prüfrunde halbiert die Kosten der Anreicherung (0,22 statt 0,41 USD je Paket) bei weitgehend gleichen Bedeutungen; die Prüfrunde fängt Sonnets Fehler. Haiku 5.5 scheidet aus (keine Antwort bei der Anreicherung, sachliche Fehler bei den Einheiten). Andere Anbieter verworfen.
- Entscheidung des Entwicklers: Anreicherung und Nachanreicherung Sonnet 5.6 medium, Prüfrunde Opus 5.6 medium, Einheiten Opus 5.6 medium. Festgehalten in doc-3 E15 und tools/lexicon/README.md.
- Tests: 214 Lexikon-Tests grün, Gradle-Prüfungen grün.
<!-- SECTION:FINAL_SUMMARY:END -->
