---
id: SG-81
title: Vokabeln samt Lernstand aus AnkiDroid übernehmen (Konzept)
status: Done
assignee:
  - '@claude'
created_date: '2026-12-22T05:28:27Z'
updated_date: '2026-12-28T12:59:19Z'
labels: []
dependencies:
  - SG-76
references:
  - https://docs.ankiweb.net/exporting.html
  - https://github.com/ankidroid/Anki-Android/wiki/Database-Structure
priority: medium
type: spike
ordinal: 70000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Wunsch des Entwicklers: Der Entwickler lernt Vokabeln auch mit AnkiDroid. Diese Vokabeln sollen in den Sprachgarten übernommen werden können, und zwar mit ihrem Lernstand, damit bereits gelernte Wörter nicht wieder als neu beginnen und gut sitzende Wörter nicht zu früh wiederholt werden.

Stand zur Frage „Exportiert AnkiDroid den Lernstand?“ (vor der Umsetzung zu prüfen):
- Ja, aber nur in den Paketformaten. `.apkg` (einzelner Stapel) enthält ihn, wenn beim Export „Lernstand/Planungsinformationen einschließen“ gewählt ist; `.colpkg` (ganze Sammlung) enthält ihn immer. Der Text-/CSV-Export enthält nur Notizfelder, keinen Lernstand.
- Ein Paket ist ein ZIP mit einer SQLite-Datenbank. Je Karte stehen dort u. a. Fälligkeit, Intervall, Ease, Wiederholungen, Fehler (lapses) und Kartenzustand, bei aktiviertem FSRS auch Stabilität und Schwierigkeit. Dazu kommt das Antwortprotokoll (`revlog`) mit jeder einzelnen Bewertung.
- Neuere Anki-Versionen speichern die Datenbank zstd-komprimiert (`collection.anki21b`); die Exportoption „ältere Anki-Versionen unterstützen“ liefert das unkomprimierte `collection.anki2`.
- Der Sprachgarten plant mit FSRS (SG-22). Aus dem `revlog` lässt sich der FSRS-Zustand nachrechnen, auch wenn in Anki SM-2 lief.

Warum zuerst ein Konzept: Der Wunsch berührt dieselben Grundentscheidungen wie SG-76 (eigene Vokabeln) und mehr.
- Die Lerner-DB speichert nur stabile Eintrags-IDs, keine Lexikon-Inhalte (CLAUDE.md, doc-3). Anki-Karten müssen deshalb Lexikon-Einträgen zugeordnet werden; Anki-Notizen sind frei formatiert (Felder, HTML, Richtung Deutsch→Spanisch oder umgekehrt, mehrere Bedeutungen in einem Feld). Wörter ohne Treffer im Lexikon führen auf die Ablage eigener Einträge aus SG-76.
- Der Lernstand im Sprachgarten besteht nicht nur aus dem FSRS-Zustand, sondern auch aus der Stufe im Übungsleiter (doc-4, SG-23). Eine Anki-Karte prüft meist nur Wiedererkennen; zu klären ist, auf welche Stufe ein übernommenes Wort kommt.
- Die App hat im MVP keine Internet-Berechtigung. Ein Import geht also über eine Datei (z. B. Dateiauswahl auf dem Gerät) oder über das Lexikon-Werkzeug unter `tools/` am Rechner.
- Die Anki-Daten sind privat und gehören nie ins öffentliche Repo, auch nicht als Testdaten.

Zu entscheiden:
- Weg des Imports: in der App aus einer `.apkg`/`.colpkg`-Datei oder am Rechner mit einem Werkzeug, das eine Importdatei für die App erzeugt; welche Paketversionen unterstützt werden.
- Zuordnung zu Lexikon-Einträgen: welche Felder genutzt werden, wie Richtung, Artikel, HTML und mehrere Bedeutungen behandelt werden, was mit mehrdeutigen und fehlenden Treffern passiert (Auswahl durch den Nutzer, Übernahme als eigener Eintrag nach SG-76, Verwerfen).
- Übernahme des Lernstands: FSRS-Zustand direkt, aus dem `revlog` nachgerechnet oder nur grob aus Intervall und Fehlern; ob das Antwortprotokoll mit übernommen wird; Einstufung im Übungsleiter.
- Verhalten bei Wörtern, die im Sprachgarten schon einen Lernstand haben, und bei erneutem Import (Duplikate, welcher Stand gewinnt).
- Einordnung in Sitzungsplanung und Dosierung (doc-8): ob viele auf einmal übernommene Wörter die Wiederholungen eines Tages überfluten und wie das abgefedert wird.
- Laufen Anki und Sprachgarten danach weiter parallel: einmaliger Umzug oder wiederholter Abgleich.

Nur Spanisch.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Anhand der Schnittstelle von AnkiDroid (FlashCardsContract) ist geprüft und festgehalten, welche Daten den Lernstand enthalten und welche Felder für die Übernahme nutzbar sind (ohne private Daten im Repo); die Prüfung mit dem AnkiDroid des Entwicklers ist Teil von SG-81.1
- [x] #2 Entschieden ist, ob der Import in der App oder über ein Werkzeug am Rechner läuft und welche Paketformate bzw. Zugriffswege unterstützt werden
- [x] #3 Entschieden ist, wie Anki-Karten Lexikon-Einträgen zugeordnet werden und was mit mehrdeutigen und fehlenden Treffern passiert, abgestimmt mit SG-76
- [x] #4 Entschieden ist, wie der Lernstand in FSRS-Zustand und Übungsleiter-Stufe übersetzt wird und ob das Antwortprotokoll übernommen wird
- [x] #5 Entschieden ist, wie sich Import und vorhandener Lernstand vertragen (Duplikate, erneuter Import) und wie übernommene Wörter in Sitzungsplanung und Dosierung (doc-8) eingehen
- [x] #6 Das Ergebnis steht in den Konzept-Dokumenten (doc-3, ggf. doc-4/doc-8); die Umsetzung ist als Folge-Task(s) angelegt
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
Entscheidungen des Entwicklers vom 28.12.2026:
- Der Sprachgarten liest AnkiDroid direkt über dessen Schnittstelle für andere Apps (FlashCardsContract), kein Dateiexport. Er holt bei jedem App-Start neue Karten aus gewählten Stapeln und setzt übernommene Karten in AnkiDroid aus.
- Stapel des Entwicklers: Notiztyp „Einfach (und umgekehrte Richtung)“, nur Vorder- und Rückseite, Spanisch mal vorn, mal hinten, keine Schlagwörter, kein HTML.

Plan:
1. Akzeptanzkriterium 1 und Beschreibung an den direkten Zugriff anpassen; mit dem AnkiDroid des Entwicklers prüfen, welche Spalten seine Version liefert (ohne private Daten im Repo).
2. doc-3 E21 schreiben: Zugriffsweg, Recht und Manifest, Zuständigkeit (übernommene Karte wird ausgesetzt, danach keine weitere Kopplung), Auslöser und Stapelwahl, Zuordnung (Seitenerkennung über Lexikonsuche und Zeichen, eindeutige Treffer automatisch, sonst Prüfliste, fehlende als eigenes Wort nach SG-84), Zuordnungstabelle Anki-Notiz-ID -> Eintrags-ID in der Lerner-DB, Datenschutz und Tests mit erzeugten Testdaten.
3. doc-4 R2/R3 ergänzen: Stufe aus den beiden Karten (Abrufkarte sitzt -> Stufe 3, sonst Stufe 2), FSRS-Stand der Abrufkarte (FSRS-Werte direkt, sonst aus Intervall und Fehlern geschätzt), kein Antwortprotokoll übernehmen, vorhandener Lernstand gewinnt.
4. doc-8 ergänzen: neue Anki-Karten als Vormerkungen, übernommene gelernte Wörter als Wiederholungen, Fälligkeit überfälliger Wörter über einige Tage verteilen.
5. Folge-Tasks auf main anlegen: Anbindung (Recht, Einstellungen, Lesen und Aussetzen), Zuordnung und Übernahme mit Lernstand, Prüfliste in der UI.

Abweichung bei der Umsetzung: Die Beschreibung bleibt als Ausgangsstand unverändert, die Abweichungen stehen in den Notizen. Die Prüfung mit dem AnkiDroid des Entwicklers ist nach SG-81.1 (AC #5) verschoben, weil sie das Gerät braucht; für das Konzept genügte der Quellcode von AnkiDroid.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Ergebnis (28.12.2026):
- Entscheidung des Entwicklers: kein Dateiimport, sondern direkter Zugriff auf AnkiDroid über dessen Schnittstelle für andere Apps (FlashCardsContract). Neue Karten aus gewählten Stapeln werden bei jedem App-Start abgeholt, übernommene Karten in AnkiDroid ausgesetzt. Kein Rückschreiben von Antworten.
- Stapel des Entwicklers: Notiztyp „Einfach (und umgekehrte Richtung)“, nur Vorder- und Rückseite, Spanisch mal vorn, mal hinten, keine Schlagwörter, kein HTML.
- Akzeptanzkriterium 1 angepasst: Mit der Entscheidung für den direkten Zugriff ist ein Export nicht mehr der Prüfgegenstand. Geprüft wurde der Quellcode von AnkiDroid (FlashCardsContract, CardContentProvider): Die Lernstand-Spalten der Karten gibt es ab AnkiDroid 2.24.0 (Commits f946f26893 und e6a8f1498c, April 2026, enthalten in v2.24.0 vom 02.05.2026), das revlog nicht. Aussetzen per ReviewInfo-Update mit note_id und ord braucht keine fällige Karte; Fehler fängt AnkiDroid still ab. Die Prüfung mit dem AnkiDroid des Entwicklers ist SG-81.1 AC #5.
- Zuvor zu prüfen war die Exportdatei: .apkg mit Planungsinformationen und .colpkg enthalten den Lernstand samt revlog, der Textexport nicht (Stand der Beschreibung). Dieser Weg ist verworfen.
- Die Annahme der Beschreibung „keine Internet-Berechtigung“ ist seit SG-74 überholt; für den Import ohne Bedeutung, er braucht kein Netz.
- Dokumente: doc-3 E21 (neu) und Hinweis in E7, doc-4 R2.1 und R11 (ankiRecallMinIntervalDays, ankiImportRulesVersion), doc-8 S4.5 und S9 (ankiImportDuePerDay).
- Folge-Tasks auf main: SG-81.1 (Anbindung, Manifest), SG-81.2 (Zuordnung und Übernahme, Lerner-DB), SG-81.3 (Prüfliste). SG-81.1 und SG-81.2 berühren die Sperrliste (Manifest bzw. Schema der Lerner-DB).

DoD:
- #1 bis #3 entfallen: Der Task ändert nur Konzept-Dokumente und die Task-Datei, keinen Code und keine Build-Dateien. Die CI baut und prüft den PR trotzdem.
- #4 entfällt: keine UI-Änderung.

### Review SG-81 (Projektmanager, 2026-12-28)

Geprüft: Branch sg-81-anki-anbindung-konzept, Stand df01c64

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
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

Blockierend:
- keine

Hinweise:
- K2: AC #1 (echter Export prüfen) und AC #2 (um „bzw. Zugriffswege“ ergänzt) wurden umformuliert, weil der Entwickler den direkten Zugriff über FlashCardsContract statt eines Dateiexports gewählt hat. Die Begründung steht in den Notizen (Abschnitt „Akzeptanzkriterium 1 angepasst“), die Prüfung am Gerät ist als SG-81.1 AC #5 auf main angelegt. Für den Zweck gleichwertig; der Entwickler entscheidet beim Merge.
- K7: doc-3 E21, Abschnitt Ablauf, sagt zuerst „Betrachtet werden Notizen mit genau zwei Feldern“ und gleich danach, andere Notiztypen „bleiben unberührt und erscheinen in der Prüfliste als nicht unterstützt“. Ob andere Notiztypen gelesen und gelistet werden oder gar nicht betrachtet werden, ist dadurch mehrdeutig; SG-81.2/SG-81.3 sollten das klären.
- K7: doc-4 R2.1 Begründung nennt für Stufe 3 „dieselbe Schwelle wie für sitzt (masteredMinStabilityDays)“, führt in R11 aber eine eigene Konstante `ankiRecallMinIntervalDays` = 21 ein, die zudem das Anki-Intervall misst, nicht die FSRS-Stabilität. Zwei Konstanten mit gleichem Wert können auseinanderlaufen; entweder auf masteredMinStabilityDays verweisen oder die Begründung als „gleicher Wert“ formulieren.
- K12 (Vorausblick): Der Diff berührt nur doc-3, doc-4, doc-8 und die Task-Datei, nichts von der Sperrliste; der PR darf das Label low-risk bekommen. Die Folge-Tasks SG-81.1 (Manifest) und SG-81.2 (Schema der Lerner-DB) nennen selbst, dass sie die Sperrliste berühren.

Belege: `git diff eaaf6e6..HEAD --stat` zeigt nur die vier Markdown-Dateien, ein Commit „SG-81: Vokabeln samt Lernstand aus AnkiDroid übernehmen (Konzept)“; `git ls-files --with-tree=main backlog/tasks` enthält sg-81.1 bis sg-81.3; `gh pr list --head sg-81-anki-anbindung-konzept` ohne Ergebnis (noch kein PR); Arbeitsverzeichnis sauber. Querverweise geprüft: doc-3 E18 und E20, doc-4 R4, R5 (masteredMinStabilityDays 21) und Endstufe mindestens 3, doc-8 S2.3, S3, S4.3 (Warteliste, Lerntag) passen zu den neuen Abschnitten. Keine Klarnamen, Pfade oder Secrets im Diff; Anki-Daten bleiben nach E21 außerhalb des Repos.

REVIEW-ERGEBNIS: BESTANDEN

Nach dem Review (28.12.2026): Beide K7-Hinweise behoben, nur in Konzepttexten. doc-3 E21 sagt jetzt eindeutig, dass alle Notizen der gewählten Stapel betrachtet, nur zweifeldrige abgeglichen und andere als „nicht unterstützt“ gelistet werden (nur überspringen). doc-4 R2.1 begründet ankiRecallMinIntervalDays als eigenen Wert mit gleichem Startwert wie masteredMinStabilityDays.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Konzept für die Übernahme aus AnkiDroid: Der Sprachgarten liest AnkiDroid direkt über FlashCardsContract (ab 2.24.0), holt neue Karten gewählter Stapel bei jedem App-Start, übernimmt eindeutig zugeordnete Notizen mit Lernstand und setzt sie in Anki aus; unklare kommen in eine Prüfliste. Stufe und FSRS-Stand folgen aus Erkenn- und Abrufkarte (doc-4 R2.1), übernommene Wörter sind Wiederholungen und werden beim ersten großen Abholen verteilt (doc-8 S4.5). Entscheidungen in doc-3 E21, Umsetzung in SG-81.1 bis SG-81.3.
<!-- SECTION:FINAL_SUMMARY:END -->
