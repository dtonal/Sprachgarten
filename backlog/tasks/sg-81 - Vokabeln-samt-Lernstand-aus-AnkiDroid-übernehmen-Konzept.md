---
id: SG-81
title: Vokabeln samt Lernstand aus AnkiDroid übernehmen (Konzept)
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-22T05:28:27Z'
updated_date: '2026-12-28T12:51:14Z'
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
- [ ] #1 Mit einem echten Export von AnkiDroid ist geprüft und festgehalten, welche Formate den Lernstand enthalten und welche Felder für die Übernahme nutzbar sind (ohne private Daten im Repo)
- [ ] #2 Entschieden ist, ob der Import in der App oder über ein Werkzeug am Rechner läuft und welche Paketformate unterstützt werden
- [ ] #3 Entschieden ist, wie Anki-Karten Lexikon-Einträgen zugeordnet werden und was mit mehrdeutigen und fehlenden Treffern passiert, abgestimmt mit SG-76
- [ ] #4 Entschieden ist, wie der Lernstand in FSRS-Zustand und Übungsleiter-Stufe übersetzt wird und ob das Antwortprotokoll übernommen wird
- [ ] #5 Entschieden ist, wie sich Import und vorhandener Lernstand vertragen (Duplikate, erneuter Import) und wie übernommene Wörter in Sitzungsplanung und Dosierung (doc-8) eingehen
- [ ] #6 Das Ergebnis steht in den Konzept-Dokumenten (doc-3, ggf. doc-4/doc-8); die Umsetzung ist als Folge-Task(s) angelegt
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
Entscheidungen des Entwicklers vom 28.12.2026:
- Der Sprachgarten liest AnkiDroid direkt über dessen Schnittstelle für andere Apps (FlashCardsContract), kein Dateiexport. Er holt bei jedem App-Start neue Karten aus gewählten Stapeln und setzt übernommene Karten in AnkiDroid aus.
- Stapel des Entwicklers: Notiztyp „Einfach (und umgekehrte Richtung)“, nur Vorder- und Rückseite, Spanisch mal vorn, mal hinten, keine Schlagwörter, kein HTML.

Plan:
1. Akzeptanzkriterium 1 und Beschreibung an den direkten Zugriff anpassen; mit dem AnkiDroid des Entwicklers prüfen, welche Spalten seine Version liefert (ohne private Daten im Repo).
2. doc-3 E21 schreiben: Zugriffsweg, Recht und Manifest, Zuständigkeit (übernommene Karte wird ausgesetzt, danach keine weitere Kopplung), Auslöser und Stapelwahl, Zuordnung (Seitenerkennung über Lexikonsuche und Zeichen, eindeutige Treffer automatisch, sonst Prüfliste, fehlende als eigenes Wort nach SG-84), Zuordnungstabelle Anki-Notiz-ID -> Eintrags-ID in der Lerner-DB, Datenschutz und Tests mit erzeugten Testdaten.
3. doc-4 R2/R3 ergänzen: Stufe aus den beiden Karten (Abrufkarte sitzt -> Stufe 3, sonst Stufe 2), FSRS-Stand der Abrufkarte (FSRS-Werte direkt, sonst aus Intervall und Fehlern geschätzt), kein Antwortprotokoll übernehmen, vorhandener Lernstand gewinnt.
4. doc-8 ergänzen: neue Anki-Karten als Vormerkungen, übernommene gelernte Wörter als Wiederholungen, Fälligkeit überfälliger Wörter über einige Tage verteilen.
5. Folge-Tasks auf main anlegen: Anbindung (Recht, Einstellungen, Lesen und Aussetzen), Zuordnung und Übernahme mit Lernstand, Prüfliste in der UI.
<!-- SECTION:PLAN:END -->
