---
id: SG-109
title: >-
  Gartenansicht neben dem Startscreen zeigt den Wortschatz als wachsenden
  Cottage-Garten
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-28T09:32:57Z'
updated_date: '2026-12-28T11:33:20Z'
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
- [ ] #1 Vom Startscreen gelangt man per seitlichem Wischen in die Gartenansicht und auf demselben Weg zurück; das Scrollen des Startscreens bleibt unbeeinträchtigt und die Ansicht ist zusätzlich ohne Wischgeste erreichbar
- [ ] #2 Die Zerlegung der gelernten Wörter in große Bäume (200), Obstbäume (50), Büsche (20) und Blumen sowie eine Knospe je Wort im Training ist mit Unit-Tests abgedeckt, einschließlich 0 Wörtern und der Stufengrenzen 19/20, 49/50 und 199/200
- [ ] #3 Art und Platz jeder Pflanze bleiben über erneutes Öffnen und App-Neustarts gleich, solange sich ihre Stufe nicht ändert; per Unit-Test geprüft
- [ ] #4 Büsche, Obstbäume und große Bäume erscheinen in mehreren Arten mit unterschiedlicher Form im Cottage-Stil
- [ ] #5 Die Meilensteine bei 100, 250, 400, 600 und 1000 Wörtern erscheinen ab ihrer Wortzahl dauerhaft im Garten
- [ ] #6 Beim Öffnen wachsen seit dem letzten Besuch neu hinzugekommene Pflanzen sichtbar heraus; der gespeicherte Vergleichsstand enthält nur Zahlen, keine Wortinhalte
- [ ] #7 Tageszeit und Jahreszeit folgen der Geräteuhr und verändern Himmel, Licht, Blüte, Früchte und Laub
- [ ] #8 Schmetterlinge und Bienen erscheinen nur, wenn heute trainiert wurde; kein Element reagiert auf eine Serie von Trainingstagen und nichts welkt
- [ ] #9 Die Ansicht zeigt beide Zahlen, die Zusammensetzung und das nächste Ziel als Text; Bildschirmleser überspringen die Grafik
- [ ] #10 Mit abgeschalteten Gartenanimationen oder der Systemeinstellung für reduzierte Bewegung steht der Garten ohne Bewegung fertig da
- [ ] #11 Die Ansicht funktioniert offline, in Hell- und Dunkelmodus, und bleibt auch bei 1500 gelernten und 100 Wörtern im Training flüssig
- [ ] #12 doc-9 beschreibt die Gartenansicht mit Stufen, Meilensteinen und der Abgrenzung zu Streaks
- [ ] #13 Gartenansicht mit wenigen, mittleren und vielen Wörtern sowie bei Nacht im Emulator geprüft und per Screenshot belegt
- [ ] #14 CHANGELOG.md unter „Noch nicht ausgeliefert“ ergänzt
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
Wird nach Recherche im Branch detailliert.
<!-- SECTION:PLAN:END -->
