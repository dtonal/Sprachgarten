---
id: SG-109
title: >-
  Gartenansicht neben dem Startscreen zeigt den Wortschatz als wachsenden
  Cottage-Garten
status: Done
assignee:
  - '@claude'
created_date: '2026-12-28T09:32:57Z'
updated_date: '2026-12-28T12:21:37Z'
labels: []
milestone: m-3
dependencies: []
references:
  - https://claude.ai/artifact/9dW6jrqvshcXZJJimMp16T
documentation:
  - backlog/docs/konzept/doc-9 - Sprachgarten-–-Gestaltungskonzept.md
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-14 - Sprachgarten-–-Spielkonzept-La-Finca.md
priority: medium
type: feature
ordinal: 105000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Das Beet auf dem Startscreen zeigt heute höchstens 12 Pflanzen. Mit wachsendem Wortschatz sieht man dort nicht mehr, wie viel schon gewachsen ist. Der Entwickler wünscht sich eine zweite Ansicht: Vom Startscreen wischt man seitlich in einen großen Garten. Dort wirkt der gesamte Wortschatz wie ein lebendig wachsender Garten. Der Startscreen bleibt unverändert der Einstieg.

Es geht nur um Mengen. Eine Pflanze steht nicht für ein bestimmtes Wort, und die Ansicht zeigt keine Wortinhalte.

Entscheidungen des Entwicklers nach einer interaktiven HTML-Skizze (Referenz, nur für den Entwickler einsehbar):
- **Stil:** Cottage-Garten. Rasen, Obstwiese, Rosen, ab 1000 Wörtern eine Steinmauer mit Efeu. Die ebenfalls skizzierten Stile „Mediterraner Huerto“ und „Parzellen“ gehören nicht dazu.
- **Wörter im Training:** Jedes Wort ist eine geschlossene Knospe.
- **Gelernte Wörter:** Sie werden zerlegt wie Münzen, die großen Pflanzen zuerst.
  - 200 Wörter = ein großer Baum
  - 50 = ein Obstbaum
  - 20 = ein Busch
  - Rest = je eine offene Blume
  - Beispiel: 137 Wörter ergeben 2 Obstbäume, 1 Busch und 17 Blumen.
- **Viel Artenvielfalt:** Jede Pflanze bekommt zufällig eine Art mit eigener Form, nicht nur eigener Farbe. Dazu kommen leichte Unterschiede in Größe und Ausrichtung.
  - Büsche: Rose, Hortensie, Pfingstrose, Johannisbeere, Buchskugel, Flieder, Lavendel
  - Obstbäume: Apfel, Quitte, Birne, Mirabelle, Kirsche, Pflaume
  - Große Bäume: Eiche, Kastanie, Blutbuche, Linde, Birke, Trauerweide, Tanne
- **Feste Plätze:** Art und Platz jeder Pflanze stehen fest. Beim nächsten Öffnen steht sie am selben Ort, Neues kommt dazu. Nur beim Umschlag einer Stufe wachsen kleinere Pflanzen zur größeren zusammen.
- **Meilensteine:** Bei Wortzahlen kommen einmalig Orte dazu: Teich mit Frosch (100), Rosenbogen mit Bank (250), Steinbrunnen (400), Gewächshaus (600), Steinmauer mit Efeu (1000).
- **„Seit deinem letzten Besuch“:** Beim Öffnen wachsen neue Pflanzen sichtbar heraus, mit kurzem Hinweis auf das Neue.
- **Tageszeit und Jahreszeit:** Beide folgen der Uhr des Geräts.
  - Tageszeit: Morgen, Tag, Abend, Nacht mit Sternen und Glühwürmchen.
  - Frühling: Obstbäume blühen.
  - Sommer: Früchte.
  - Herbst: Laub je Art verfärbt, Nadelbäume und Buchs bleiben grün.
- **Leben ohne Wertung:** Wurde heute trainiert, fliegen Schmetterlinge und Bienen. Selten zeigt sich ein Gast, etwa ein Igel oder ab der Mauer eine Katze.
- **Kein Welken:** Nichts welkt und nichts wird bestraft.
- **Zahlen bleiben sichtbar:** Die Ansicht zeigt die Zahlen „Wörter, die sitzen“ und „Wörter im Training“, die Zusammensetzung (z. B. „2 Obstbäume · 1 Busch · 17 Blumen · 24 Knospen“) und das nächste Ziel mit verbleibender Wortzahl.

Abgrenzung nach doc-9, Abschnitt 1: Tages-Streaks bleiben ausgeschlossen (doc-2, Nicht-Ziele). Ein Element, das auf eine Serie von Trainingstagen reagiert, gehört deshalb nicht dazu. Die Skizze hatte dafür einen Vogel im Baum. Die neue Ansicht und ihre Grenzen werden in doc-9 beschrieben.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Vom Startscreen gelangt man per seitlichem Wischen in die Gartenansicht und auf demselben Weg zurück; das Scrollen des Startscreens bleibt unbeeinträchtigt und die Ansicht ist zusätzlich ohne Wischgeste erreichbar
- [x] #2 Die Zerlegung der gelernten Wörter in große Bäume (200), Obstbäume (50), Büsche (20) und Blumen sowie eine Knospe je Wort im Training ist mit Unit-Tests abgedeckt, einschließlich 0 Wörtern und der Stufengrenzen 19/20, 49/50 und 199/200
- [x] #3 Art und Platz jeder Pflanze bleiben über erneutes Öffnen und App-Neustarts gleich, solange sich ihre Stufe nicht ändert; per Unit-Test geprüft
- [x] #4 Büsche, Obstbäume und große Bäume erscheinen in mehreren Arten mit unterschiedlicher Form im Cottage-Stil
- [x] #5 Die Meilensteine bei 100, 250, 400, 600 und 1000 Wörtern erscheinen ab ihrer Wortzahl dauerhaft im Garten
- [x] #6 Beim Öffnen wachsen seit dem letzten Besuch neu hinzugekommene Pflanzen sichtbar heraus; der gespeicherte Vergleichsstand enthält nur Zahlen, keine Wortinhalte
- [x] #7 Tageszeit und Jahreszeit folgen der Geräteuhr und verändern Himmel, Licht, Blüte, Früchte und Laub
- [x] #8 Schmetterlinge und Bienen erscheinen nur, wenn heute trainiert wurde; kein Element reagiert auf eine Serie von Trainingstagen und nichts welkt
- [x] #9 Die Ansicht zeigt beide Zahlen, die Zusammensetzung und das nächste Ziel als Text; Bildschirmleser überspringen die Grafik
- [x] #10 Mit abgeschalteten Gartenanimationen oder der Systemeinstellung für reduzierte Bewegung steht der Garten ohne Bewegung fertig da
- [x] #11 Die Ansicht funktioniert offline, in Hell- und Dunkelmodus, und bleibt auch bei 1500 gelernten und 100 Wörtern im Training flüssig
- [x] #12 doc-9 beschreibt die Gartenansicht mit Stufen, Meilensteinen und der Abgrenzung zu Streaks
- [x] #13 Gartenansicht mit wenigen, mittleren und vielen Wörtern sowie bei Nacht im Emulator geprüft und per Screenshot belegt
- [x] #14 CHANGELOG.md unter „Noch nicht ausgeliefert“ ergänzt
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
1. Fachlogik rein in Kotlin unter `core/ui/garden/` (wie `BedPlants`, JVM-Tests):
   - `GardenPlan.kt`: `gardenCounts(mastered, inTraining)` zerlegt wie Münzen (200/50/20/1, Knospe je Wort im Training); `Milestone` (100, 250, 400, 600, 1000) mit `reached` und `nextGoal`.
   - Arten als Enums mit Form und immergrün-Flag (Büsche 7, Obstbäume 6, große Bäume 7).
   - `gardenPlants(seed, counts)`: Pflanze i einer Stufe hängt nur von (Seed, Stufe, i) ab. Jede Stufe hat ein festes Raster in ihrer Tiefenzone, per Seed gemischt; Plätze der Meilensteine sind immer ausgespart, auch vor dem Erreichen. Art, Größe (±12 %) und Spiegelung per Hash. Blumen und Knospen teilen sich die Wiese (Blumen von vorn, Knospen von hinten im gemischten Raster).
   - `GardenMoment`: Tageszeit (Morgen 5–10, Tag 10–17, Abend 17–21, Nacht) und Jahreszeit aus der Geräteuhr; Gast des Tages selten (Hash aus Seed und Datum), Katze erst ab der Mauer.
   - `newSince(last, current)`: neu gewachsene Pflanzen und Meilensteine gegenüber dem letzten Besuch.
2. `core/data/app/GardenVisitRepository` (SharedPreferences): einmal erzeugter Seed und die Zahlen des letzten Besuchs, keine Wortinhalte. Robolectric-Test für Neustart.
3. `GardenViewModel` (Hilt): `ProgressOverview`, `AnswerLogRepository.since(Beginn des Lerntags)` für „heute trainiert“, `Clock`, Besuchsstand; `open()` beim Zeigen der Seite.
4. UI: `HorizontalPager` mit Startscreen und Gartenseite in `MainActivity` (Pager-Zustand außerhalb des `when`), Knopf „Zum Garten“ in der Karte „Dein Garten“, Zurück-Knopf und Zurück-Geste im Garten. `GardenScreen.kt` mit Textkarte (beide Zahlen, Zusammensetzung per plurals, nächstes Ziel, Hinweis „Seit deinem letzten Besuch“) und `GardenScene` (Canvas, Grafik ohne Semantik): Himmel nach Tageszeit, Sterne und Glühwürmchen nachts, Rasen, Pflanzen nach Tiefe sortiert, Meilensteine, Jahreszeit (Blüte, Früchte, Laub je Art), Schmetterlinge und Bienen nur bei Training heute, Wachstumsanimation. Bewegung nur bei `effects.animations` und Systemanimationen an (`ValueAnimator.areAnimatorsEnabled()`), sonst statisches Bild. Bewegte Tiere in einer eigenen Ebene, damit der Garten nicht jedes Bild neu gezeichnet wird.
5. Unit-Tests: Stufengrenzen 0, 19/20, 49/50, 199/200, Beispiel 137; Stabilität der Plätze und Arten; Meilensteine; Tageszeit/Jahreszeit; Gast; newSince; Repository über Neustart.
6. doc-9 Abschnitt „Gartenansicht“, CHANGELOG, Emulator-Screenshots (wenige, mittlere, viele Wörter, Nacht; Testdaten per Debug-Datenbank im Emulator).
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung (SG-109):
- Fachlogik ohne Android in `core/ui/garden/GardenPlan.kt` (Stufen, Arten, Meilensteine, feste Plätze per Startwert und Raster je Stufe) und `GardenMoment.kt` (Tageszeit, Jahreszeit, Gast, Neues seit dem letzten Besuch, `gardenView`). Startwert und Zahlen des letzten Besuchs in `core/data/app/GardenVisitRepository.kt` (SharedPreferences `garden`, nur Zahlen, nicht im Backup).
- `GardenViewModel` lädt den Garten schon beim Start der Activity vor; `open()` beim Einrasten der Seite zählt neu und speichert den Besuch. Neue Pflanzen bleiben bis dahin unsichtbar und wachsen dann heraus.
- `HorizontalPager` mit Start und Garten in `MainActivity`, Knopf „Zum Garten“ in der Karte „Dein Garten“, Zurück-Knopf und Zurück-Geste im Garten. Zeichnung in `GardenScene.kt`, Tiere in eigener Ebene.

Entscheidungen im Rahmen des Tasks:
- Tageszeiten: Morgen 5–9 Uhr, Tag 10–16, Abend 17–20, Nacht ab 21 Uhr. Winter (Dez–Feb): Reif auf dem Rasen, keine Blüte und keine Früchte, Laub bleibt, damit nichts welk aussieht.
- Gast an etwa einem von sechs Tagen per Hash aus Startwert und Datum, unabhängig vom Training; Katze erst ab der Mauer.
- Schmetterlinge und Bienen fliegen an einem Lerntag mit mindestens einer Antwort (`AnswerLogRepository.since(Lerntagsbeginn)`), nachts nicht; nachts Glühwürmchen.
- Nächstes Ziel ist der nächste Meilenstein nach Wörtern, die sitzen (wie in der Skizze); danach „Alle Orte sind da. Der Garten wächst weiter.“
- Reduzierte Bewegung: Schalter „Gartenanimationen“ oder `ValueAnimator.areAnimatorsEnabled()` (Systemeinstellung „Animationen entfernen“).

Prüfung im Emulator (Pixel_8_API_35, Screenshots in captures/sg-109/, nicht im Repo):
- Testdaten: eigene Wörter in personal.db plus Lernstand in learner.db per Skript eingespielt; vorher gesicherte Datenbanken danach zurückgespielt, Zeitzone und Dunkelmodus zurückgesetzt.
- 01 Start mit „Zum Garten“, 03 wenige (12/8), 04 mittel (437/24), 05 viele (1500/100), 06/07 Nacht (Zeitzone Pacific/Auckland) mit Sternen, Glühwürmchen, Igel, 09 Dunkelmodus, 11 heute trainiert (Schmetterlinge, Bienen), 12 Startscreen weiter vertikal scrollbar.
- Wischen hin und zurück, Zurück-Geste, „Zurück zum Start“ und „Zum Garten“ geprüft. Bewegung aus (Schalter und Systemeinstellung): zwei Screenshots im Abstand von 1,5 s bytegleich; mit Bewegung verschieden. 1500/100 Wörter liefen ohne sichtbares Ruckeln.
- Gleich nach dem Kaltstart greift das Wischen gelegentlich nicht (App noch beim Starten); danach in vier von vier Versuchen zuverlässig.

DoD: assembleDebug, testDebugUnitTest (inkl. ArchitectureTest), spotlessCheck und lint grün; keine Lint-Befunde in den geänderten Dateien. Keine privaten Daten im Diff.

### Review SG-109 (Projektmanager, 2026-12-28)

Geprüft: Branch sg-109-gartenansicht, Stand 8831428

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Belege:
- K1: Branch `sg-109-gartenansicht`, ein Commit `8831428 SG-109: ...` auf Basis `9de62bf` (Backlog: SG-109 starten).
- K2: AC #2 durch `GardenPlanTest` (0, 19/20, 49/50, 199/200, 137); AC #3 durch `GardenPlanTest` (Plätze bleiben beim Zuwachs und beim Stufenumschlag) und `GardenVisitRepositoryTest` (Startwert über Neustart); AC #4 sieben/sechs/sieben Arten mit 5/3/4 Formen (`GardenPlan.kt`); AC #5 `Milestone.reached`, `MILESTONE_AREAS` frei gehalten; AC #6 `GardenVisitRepository` speichert nur `last_mastered`, `last_in_training` und `seed` (Test prüft Schlüssel); AC #8 `Creatures` nur bei `trainedToday`, kein Element nutzt eine Tagesserie; AC #9 `clearAndSetSemantics {}` um die Grafik, Text in `GardenFacts`; AC #10 `motion = animations && ValueAnimator.areAnimatorsEnabled()`; AC #12 doc-9 Abschnitt 7; AC #13 Screenshots laut Notizen in `captures/sg-109/`; AC #14 CHANGELOG ergänzt.
- K3: alle DoD-Punkte abgehakt, Emulator-Nachweis in den Notizen.
- K4: eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` -> BUILD SUCCESSFUL in 3m 10s. Keine Hook- oder Tool-Dateien geändert.
- K5: Logik liegt in `core.ui.garden` (wie `BedPlants`), ist trotzdem mit JVM-Tests abgedeckt.
- K6: keine Imports aus `lang.es`/`lang.sv`; alle UI-Texte in `strings.xml` (inkl. plurals); keine neuen Abhängigkeiten; keine Änderung an Lerner-DB, `personal.db` oder Backup-Regeln; SharedPreferences `garden` liegen nach `backup_rules.xml`/`data_extraction_rules.xml` (nur Includes für die beiden DBs) nicht im Backup, wie in doc-9 beschrieben.
- K8: nur Gartenansicht, Einstieg in StartScreen, doc-9, CHANGELOG und Task-Datei.
- K9: Status Done, Assignee, Plan, Notizen mit Entscheidungen, Final Summary; Task-Datei im Diff. Arbeitsbaum sauber.
- K11: keine Namen, Pfade mit Benutzernamen oder Secrets im Diff und in der Commit-Nachricht.
- K12: noch kein PR. Für das geplante Label `low-risk`: Der Diff berührt nichts von der Sperrliste (MainActivity, StartScreen, `core/ui/garden/`, `core/data/app/GardenVisitRepository.kt`, strings.xml, doc-9, CHANGELOG, Task-Datei), neue Logik ist getestet, kein Test gelöscht oder gelockert.

Blockierend:
- keine

Hinweise:
- K13: Möglicher Wettlauf beim ersten Start um den Startwert. `GardenViewModel.open()` bricht `preload` ab, ein schon laufender `withContext(Dispatchers.IO)`-Block in `GardenVisitRepository.seed()` (Zeilen 36-42) läuft aber weiter. Wischt man bei der allerersten Nutzung genau dann in den Garten, prüfen beide Aufrufe `contains(SEED)` vor dem Schreiben, beide erzeugen einen eigenen Wert, der zuletzt geschriebene gewinnt. Die erste Ansicht kann dann mit einem anderen Startwert gezeichnet sein als dem gespeicherten, und der Garten steht beim nächsten Öffnen einmalig anders. Sehr enges Zeitfenster, deshalb nur Hinweis; Abhilfe z. B. ein `Mutex` oder `synchronized` um das Erzeugen.
- K13: In `GardenPlan.kt` `plant()` (Zeilen 241-246) fällt eine Pflanze, deren Platz mit Zittern in einen Meilenstein-Bereich fällt, auf die Zellmitte zurück, ohne den halben Versatz der zweiten Runde. Bei mehr Knospen und Blumen als freien Wiesenzellen (rund über 120 zusammen) kann eine Pflanze der zweiten Runde dann genau auf einer der ersten Runde stehen. Nur ein Darstellungsdetail.
- K13: Lesbarkeit: ktlint hat einige Ausdrücke unglücklich umbrochen, z. B. `if (pages.settledPage ==\n GARDEN_PAGE\n)` in `MainActivity.kt`, `if (leaf % 3 ==\n 0\n)` und `if (width >\n 0f\n)` in `GardenScene.kt` (Zeilen 309-315, 387-389) sowie das `filterIndexed` in Zeilen 612-616; ein Zwischenwert macht sie lesbarer. Die nackte Anweisung `gardenViewModel.state` in `onCreate` zum Erzeugen des ViewModels ist kommentiert, aber ungewöhnlich.
- K13: Tageszeit, Jahreszeit und „heute trainiert“ werden nur bei `open()` bestimmt; bleibt die Ansicht über eine Tageszeitgrenze offen, wechselt der Himmel erst beim nächsten Öffnen. Für den Zweck vertretbar.
- K7: doc-9 Abschnitt 1 (Zeile 19, nicht im Diff) sagt, die Gartenbilder zeigen nur, was die App ohnehin als Zahl zeigt. Schmetterlinge/Bienen (heute trainiert) und die Gäste haben keine Zahl daneben. Der Task hat sie ausdrücklich entschieden; der Satz in Abschnitt 1 könnte bei Gelegenheit angepasst werden.
- K10: Die Notizen nennen, dass das Wischen gleich nach dem Kaltstart gelegentlich nicht greift. Dafür gibt es keinen Folge-Task und keinen Hinweis, ob das beobachtet werden soll.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Neue Gartenansicht neben dem Startscreen (per Wischen oder „Zum Garten“): Der Wortschatz wächst als Cottage-Garten mit Knospen, Blumen, Büschen (20), Obstbäumen (50) und großen Bäumen (200) in je mehreren Arten mit eigener Form, festen Plätzen pro Installation, Meilensteinen bei 100/250/400/600/1000, Wachstum seit dem letzten Besuch, Tages- und Jahreszeit nach Geräteuhr, Schmetterlingen und Bienen nur an Tagen mit Training und seltenen Gästen. Die Zahlen, die Zusammensetzung und das nächste Ziel stehen als Text darunter; ohne Animationen steht der Garten still. Fachlogik mit Unit-Tests, doc-9 Abschnitt 7 und CHANGELOG ergänzt, im Emulator mit wenigen, mittleren, vielen Wörtern, nachts und dunkel geprüft.
<!-- SECTION:FINAL_SUMMARY:END -->
