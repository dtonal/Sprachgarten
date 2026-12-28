---
id: SG-115
title: >-
  Modus „Text lesen“ im Bereich Foto: lesen, aufdecken, antippen und Wörter
  übernehmen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-28T10:23:44Z'
updated_date: '2026-12-28T18:08:10Z'
labels:
  - ki
  - ui
  - lernlogik
milestone: m-2
dependencies:
  - SG-114
documentation:
  - >-
    backlog/docs/konzept/doc-15 -
    Sprachgarten-–-Regeln-für-das-Lesen-von-Texten-aus-Fotos.md
  - backlog/docs/konzept/doc-13 - Sprachgarten-–-Regeln-für-Übungen-aus-Fotos.md
priority: medium
type: feature
ordinal: 111000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Oberfläche des Modus „Text lesen“ (doc-15 T1, T4, T5, T6.4, T7, T8, T9.3): Umschalter im Bereich Foto, Hinweis beim ersten Mal, Foto, Galerie und Text einfügen, Vorschau mit „Text lesen“, Warten, Leseansicht mit satzweiser Übersetzung, „Alle Übersetzungen zeigen“, Erklärungen, Antippen mit Aktionen, Vorschläge, Vorlesen, Melden, Liste mit Löschen. Ändert CHANGELOG.md.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Der Bereich Foto hat die Modi Übungen und Text lesen; der zuletzt gewählte bleibt in den Geräteeinstellungen (T1)
- [x] #2 Der Hinweis aus T6.4 erscheint vor dem ersten Lesetext, getrennt vom Hinweis der Foto-Lektion
- [x] #3 Text einfügen zeigt Zeichenzahl und Vorab-Ersetzungen und sperrt das Senden über 3000 Zeichen
- [x] #4 Die Leseansicht zeigt Übersetzungen satzweise und gesamt aufdeckbar, Erklärungen, Platzhalter, Antippen nach T4.2 und Vorlesen; ein gespeicherter Lesetext ist offline vollständig lesbar (T4.3)
- [x] #5 Vormerken, Sammeln, Als eigenes Wort übernehmen und Zurücknehmen wirken nach T5 aus Karte und Vorschlagsliste
- [x] #6 Sperren und Fehler verhalten sich nach T7; die Liste der Lesetexte bleibt ohne Netz nutzbar
- [x] #7 Melden nach T9.3 und Löschen nach T8 funktionieren; Lesedaten werden nach T9.2 geschrieben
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
1. Bestand sichten: Foto-Bereich (core.ui.photo), TextReadingService/Archiv (SG-114), Fachlogik (SG-112), Protokolle (SG-113).
2. Geräteeinstellungen: zuletzt gewählter Modus und Hinweis bestätigt.
3. ViewModel für Text lesen: Quellen, Textfeld mit Vorab-Ersetzung und Zeichengrenze, Vorschau, Warten, Fehler nach T7, Liste mit Löschen.
4. Leseansicht: satzweise und gesamt aufdeckbar, Erklärungen, Platzhalter, Antippen mit Karte, Vorschläge, Vorlesen, Melden, Lesedaten.
5. Strings, CHANGELOG, Unit-Tests für ViewModels, Emulator-Prüfung mit Screenshots.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Umsetzung

- Geräteeinstellungen `TextReadingPreferences` (SharedPreferences `text_reading`, nicht im Backup): zuletzt gewählter Modus und bestätigter Hinweis T6.4, getrennt vom Hinweis der Foto-Lektionen.
- `TextReadingViewModel` und `TextReadingScreen`: Moduswahl „Übungen | Text lesen“ oben im Foto-Bereich, drei Quellen (Kamera, Galerie, Text einfügen), Sperrhinweise nach T7, Vorschau, Warten, Fehler mit „Nochmal“, Liste der Lesetexte mit Löschen.
- Textfeld: Zeichenzähler, Zahl der Ersetzungen, Sperre über 3000 Zeichen. Ersetzt wird, sobald ein Wort abgeschlossen ist (Leerzeichen danach); das gerade getippte Wort bleibt, damit eine Adresse nicht halb ersetzt wird. „Text lesen“ ersetzt den Rest zuerst sichtbar und sendet erst beim nächsten Tippen, so geht nie etwas ungesehen hinaus.
- `TextReaderService` (core.data.content) bündelt die Leseansicht: Seite mit Wortzuordnung (Lexikon und eigene Wörter), Vorschlägen und Wortzuständen, Aktionen nach T5 samt Protokoll T9.2, eigenes Wort (Formular der Suche, Rückmeldung mit ID), Melden T9.3, Löschen T8.
- `TextReaderViewModel` und `TextReaderScreen`: Absätze, Übersetzung je Satz und für alle, Erklärungen mit Hervorhebung der Stelle, Platzhalter grau und nicht antippbar, Wortkarte unten, Vorlesen ohne Platzhalter, Vorschläge „Neu für dich“ und „Nicht im Lexikon“, Lesedaten (Öffnen, aufgedeckte Sätze, alle aufgedeckt, Vorlesen, Ende erreicht, aktive Zeit).
- `ReadingDisplay` (core.learner): Wendung im Satz finden, Platzhalter fürs Vorlesen entfernen, Beispielsatz für Funde markieren.
- Meldegründe `TEXT_MISREAD` und `NOTE_WRONG` neu in `AiReportReason` (per Name gespeichert, keine Schemaänderung).

## Entscheidungen

- „Erklärung falsch“ beim Melden eines Satzes nimmt alle Erklärungen dieses Satzes weg; der Satz bleibt mit Marke „Gemeldet“.
- „Text melden“ legt eine Meldung mit der ganzen Antwort an; der Text bleibt im Archiv, Person A kann ihn selbst löschen.
- Die Zwischenablage wird nur beim Tippen auf „Text einfügen“ gelesen.
- Löschen in der Liste wirkt sofort (T8). In der Leseansicht fragt die App einmal nach, weil dort der Knopf am Textende steht und ein Fehltipp sonst den gerade gelesenen Text samt Ansicht schließt.
- Teilen aus anderen Apps bleibt bei SG-116 (Manifest).

## Prüfung

- `assembleDebug`, `testDebugUnitTest` (1136 Tests, 0 Fehler), `spotlessCheck`, `lint` grün.
- Neue Tests: `TextReaderServiceTest` (8), `ReadingDisplayTest` (5), `TextReadingViewModelTest` (14), `TextReaderViewModelTest` (9).
- Emulator (Pixel_8_API_35, Debug-Build mit Fake-Client, Platzhalter-Key), Screenshots 01 bis 20 in `captures/sg-115/`: Moduswahl und gemerkter Modus nach Neustart, Hinweis vor dem ersten Text, Textfeld mit Zähler und Ersetzungen, Ersetzen vor dem Senden, Warten, Leseansicht mit Erklärungen und grauem Platzhalter, Übersetzung und Wortkarte, Vormerken mit Warteliste und Zurücknehmen, Glossar-Wort sammeln, Vorschlagsliste, eigenes Wort aus der Vorschlagsliste mit Rückkehr in die Leseansicht, Melden eines Satzes, Liste und Lesen ohne Netz mit Sperrhinweis, Löschen.
- Die Grenze von 3000 Zeichen ist per Unit-Test geprüft, nicht im Emulator (Eingabe per adb zu langsam).
- Beobachtung: Bei hoher Last meldete der Emulator eine ANR „No response to onStartJob“ des WorkManager-Jobs beim App-Start; das betrifft nicht den neuen Code.

### Review SG-115 (Projektmanager, 2026-12-28)

Geprüft: Branch sg-115-text-lesen-ui, Stand 13fd4bc

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | Hinweis |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt (noch kein PR), siehe Hinweis zum Label |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- keine

Hinweise:
- K12: Der Diff berührt die Sperrliste. `app/src/main/java/de/dtonal/sprachgarten/core/data/learner/ReadingLog.kt` ist in doc-5 K12 unter „Dauerhafte Daten auf den Geräten“ ausdrücklich genannt; der Branch ergänzt dort `AiReportReason.TEXT_MISREAD`, `NOTE_WRONG` und `READING` (ReadingLog.kt Z. 54-69). Inhaltlich ist das harmlos (neue Enum-Werte am Ende, Spalte `reason` speichert per Name, keine Schemaänderung, kein Umbenennen), formal schließt es das Label `low-risk` aus: Mit Label wäre der PR blockiert. Der PR geht ohne `low-risk` an den Entwickler zum Merge.
- K2/K7: doc-15 T8 (Z. 282) sagt „Löschen in der Liste oder in der Leseansicht entfernt den Lesetext sofort“. Die Leseansicht fragt vorher nach (`TextReaderScreen.kt` `DeleteDialog`, `TextReaderViewModel.startDelete`). Die Abweichung ist in den Notizen begründet (Fehltipp am Textende), doc-15 T8 ist aber nicht angepasst. „sofort“ ist mehrdeutig (ohne Rückfrage oder ohne Verzögerung); der Entwickler entscheidet, ob doc-15 nachgezogen oder die Rückfrage entfernt wird.
- K13: Vorab-Ersetzung beim Tippen (`TextReadingViewModel.editText`, Z. 286-298) ersetzt alles bis zum letzten Leerraum. Bei einer Telefonnummer in Gruppen greift das zu früh: Tippt Person A „0049 171 1234 5678 “, ist nach „0049 171 1234 “ der Präfix schon eine Nummer mit 11 Ziffern (>= `MIN_PHONE_DIGITS` 9) und wird zu `[Telefon]`; die letzte Gruppe „5678“ bleibt danach als eigene Zahl stehen und geht so mit hinaus. Das widerspricht der Notiz „damit eine Adresse nicht halb ersetzt wird“; der Rest ist klein, aber ein Fragment der Nummer. Beim Einfügen aus der Zwischenablage (`pasted`) und beim Senden der ganzen Zeichenkette tritt das nicht auf.
- K13: Das Textfeld nutzt die String-Variante von `OutlinedTextField` (`TextReadingScreen.kt` Z. 348-350). Ersetzt das ViewModel beim Tippen Text durch einen kürzeren Platzhalter, kann der Cursor an eine unerwartete Stelle springen (vermutet, nicht belegt).
- K13: `TextReaderViewModel.act` (Z. 211-228) rechnet mit dem Stand von `open.page` beim Start und schreibt danach `result.page` zurück. Läuft gleichzeitig `ownWordSaved` oder `report` mit `reader.reload`, kann deren neuere Seite überschrieben werden (z. B. Marke „Gemeldet“ erst nach erneutem Öffnen sichtbar). Vermutet, kein belegter Ablauf; Daten in der DB stimmen in beiden Fällen.
- K13 (Performance): `TextReaderActions` und `TextReadingActions` werden in `MainActivity.kt` bei jeder Recomposition neu gebaut, während die Aktionen der Foto-Lektion mit `remember` entstehen; das löst unnötige Recompositions der beiden Screens aus.
- K6: `TextReaderScreen.kt` Z. 184 setzt die Zeile aus zwei String-Ressourcen mit hartem Trenner `" · "` im Code zusammen; besser als eine Ressource mit Platzhaltern.
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` auf 13fd4bc: BUILD SUCCESSFUL (Aufgaben up-to-date aus dem Lauf der Sitzung auf demselben Stand). Hook- und Lexikon-Tests entfallen (keine Änderungen unter `.claude/hooks/`, `.codex/hooks/`, `tools/lexicon/`). Arbeitsbaum sauber.

Geprüft ohne Befund: K1 (Branch, Commit `SG-115: …`, eine Task-ID); K3 alle DoD-Punkte abgehakt, Emulator-Nachweis mit Screenshots 01-20 in den Notizen, 3000-Zeichen-Grenze per Unit-Test begründet; K5 `ReadingDisplay` (core.learner, ohne Android-Imports) mit `ReadingDisplayTest`, dazu `TextReaderServiceTest`, beide ViewModel-Tests; bestehende Test-Doubles aus `TextReadingServiceTest` nur nach `StoryTestDoubles.kt` verschoben, kein Test gelöscht oder gelockert; K6 keine Imports von `lang.es`/`lang.sv` in `core`-Hauptcode, KI nur über `TextReadingService`/`core.ai`, Vorlesen über `core.audio`, UI-Texte sonst in `strings.xml`; K8 Änderungen an `WordDraft.fromFinding`, `PhotoScreen`-Header und `ReadingScreen.reasonText` gehören direkt zum Task; K9 Status Done, Assignee, Plan, Notizen mit Entscheidungen, Final Summary, Task-Datei im Diff; K10 Teilen aus anderen Apps liegt als SG-116 vor, keine TODO/FIXME; K11 Testdaten nur mit `example.com` und erfundenen Nummern, keine Pfade, Namen oder Secrets; K13 `TextReaderService.act` (`entryId!!` nur nach `ReadingTakeovers.apply`, das RESERVE nur für Entry-Ziele zulässt), `NonCancellable` für Schreibzugriffe, Lebenszyklus von Bild und Kamera-Ziel in `leave`/`onCleared`, Abbrechen über `shownRequest`, aktive Lesezeit über `onForeground`/`onBackground`.

REVIEW-ERGEBNIS: BESTANDEN

Nach dem Review (Hinweis K13 Telefonnummer): Beim Tippen hält die App jetzt Zahlengruppen am Textende zurück, bis ein Wort ohne Ziffern folgt. Eine in Gruppen getippte Nummer wird so als Ganzes zu [Telefon], ohne dass ein Rest mitgeht; Test `a phone number typed in groups is replaced whole, without a rest`. Danach alle Prüfungen grün (1137 Tests, spotlessCheck, lint, assembleDebug). Label: kein low-risk, weil ReadingLog.kt auf der Sperrliste aus doc-5 K12 steht (neue Enum-Werte, keine Schemaänderung); den Merge macht der Entwickler. Offen für den Entwickler: doc-15 T8 sagt „sofort“, die Leseansicht fragt vor dem Löschen einmal nach.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Der Foto-Bereich hat jetzt die Modi „Übungen“ und „Text lesen“ (doc-15 T1, T4, T5, T6.4, T7, T8, T9.3). Person A schickt ein Foto, ein Galeriebild oder einen eingefügten Text (Zähler, Ersetzungen, Grenze 3000 Zeichen) und liest das Ergebnis Satz für Satz mit aufdeckbarer Übersetzung, Erklärungen, Vorlesen und antippbaren Wörtern. Vormerken, Sammeln, eigenes Wort und Zurücknehmen gehen aus der Wortkarte und der Vorschlagsliste. Melden und Löschen folgen T9.3 und T8, Lesedaten werden nach T9.2 geschrieben. Gelesene Texte bleiben offline nutzbar. Tests und Emulator-Prüfung siehe Notizen.
<!-- SECTION:FINAL_SUMMARY:END -->
