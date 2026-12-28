---
id: doc-9
title: Sprachgarten – Gestaltungskonzept
type: specification
created_date: '2026-12-06T07:08:29Z'
updated_date: '2026-12-28T10:30:00Z'
tags:
  - konzept
  - ui
---
# Sprachgarten – Gestaltungskonzept

*Stand: 06.12.2026 · Ergebnis von SG-42 · Grundlage: doc-2 (Vision & MVP, Nicht-Ziele) · Status: entschieden*

---

## 1. Leitidee

Der Name verspricht ein Bild: Wortschatz, der wächst und gepflegt wird. Die App sieht deshalb aus wie ein ruhiger Garten auf Papier: warme Erdtöne, Moosgrün, Sprossen und Blüten. Die Gestaltung lädt zum täglichen Lernen ein, ohne Druck. Tages-Streaks, Ranglisten und Strafen bleiben ausgeschlossen (doc-2, Nicht-Ziele). Im Fortschrittsbeet und in der Gartenansicht (SG-109) zeigen die Gartenbilder nur, was die App ohnehin als Zahl zeigt.

Seit 28.12.2026 darf die App ein Spiel enthalten (Entscheidung des Entwicklers, doc-14 „La Finca“). Erlaubt sind:

- Samen als Spielwährung, nur aus Wörtern, die sitzen
- Freischaltungen nach Wortschatz und Grammatikstufe
- eine begehbare Spielwelt

Auch das Spiel bleibt ruhig: Nichts welkt, nichts geht verloren, und es gibt keine Vergleiche zwischen Personen. Den Grafikstil des Spiels legt die erste Spielstufe fest. Die Skizze zeigt Pixelart, die übrige App bleibt beim Garten auf Papier.

Für den Praxistest im Training gilt eine begrenzte Ausnahme (SG-107). Bei einer richtigen Antwort sprießen zwei Blätter. Bei der fünften richtigen Antwort in Folge öffnet sich eine Blüte. Die Serie endet mit der Lektion, bleibt ungespeichert und ändert weder Bewertung noch Fortschritt. Bei fast richtigen Antworten leuchtet die Rückmeldung auf, bei falschen wackelt sie kurz. Zum regulären Abschluss fallen Blütenblätter. Alle Animationen lassen sich abschalten.

## 2. Farbpalette

Eine feste Palette in `ui/theme/Color.kt`, für hell und dunkel. Die dynamischen Farben des Hintergrundbilds (Material You) sind abgeschaltet: Die App soll auf jedem Gerät gleich aussehen, und die Kontraste sind nur für diese Palette geprüft.

| Rolle | Bedeutung | Hell | Dunkel |
|---|---|---|---|
| primary | Moos, Hauptaktionen | `#3B6B34` | `#A6D394` |
| primaryContainer | „Richtig“, gewählte Antwort | `#CDE8BE` | `#2A5021` |
| secondary / -Container | Erde, Auswahl der Dauer, Sonderzeichen | `#6E5A3E` / `#F1E0C3` | `#D9C3A0` / `#554327` |
| tertiary / -Container | Sonne, „Fast richtig“ | `#7A5900` / `#FFE08F` | `#EFC048` / `#5B4300` |
| error / -Container | Ton, „Falsch“, Hinweise | `#A1371F` / `#FFDAD2` | `#FFB4A6` / `#812614` |
| background / surface | Papier | `#FBF8EF` | `#13160F` |
| surfaceContainer | Karten | `#EFEDE0` | `#1F221B` |

Zusätzlich gibt es Gartenfarben für die Bilder (`GardenColors` in `ui/theme/Theme.kt`): Blatt, junges Blatt, Erde, Blüte, Blütenherz.

**Kontrast (WCAG AA):** Alle Textpaare erreichen mindestens 4,5:1, nachgerechnet mit der WCAG-Formel für relative Leuchtdichte. Kleinste Werte: hell primary auf surfaceContainer 5,35:1, dunkel onPrimaryContainer auf primaryContainer 7,17:1. `outline` dient nur als Rahmenfarbe und braucht 3:1 (hell 4,25:1, dunkel 5,75:1). Deaktivierte Antwortknöpfe nach der Auswertung sind nach WCAG ausgenommen.

## 3. Typografie

- Überschriften (display, headline, titleLarge): die Serifenschrift des Systems (Noto Serif), wie die Beschriftung in einem Herbarium.
- Fließtext, Knöpfe und kleinere Titel: die serifenlose Systemschrift, für gute Lesbarkeit.
- Beide Schriften liefert Android mit. Die App bündelt keine Schrift und lädt keine nach. Es gibt deshalb keine fremde Schrift, die in „Quellen und Lizenzen“ genannt werden müsste.

## 4. Formen

- Weich gerundete Ecken wie Kiesel (`Shapes` in `ui/theme/Shape.kt`: 8 bis 36 dp).
- **Blattform** (`LeafShape`): zwei breite und zwei schmale Ecken diagonal gegenüber. Sie gilt für die Fortschrittskarte, die Aufgabenkarte im Training und die Rückmeldung.
- Hauptknöpfe in voller Breite mit mindestens 52 bis 56 dp Höhe.

## 5. Bildsprache

Alle Bilder sind eigene Zeichnungen, im Code gezeichnet (`core/ui/garden/GardenArt.kt`). Sie folgen der Palette und sind rein dekorativ: Screenreader überspringen sie, die Inhalte stehen immer auch als Text da.

- **Spross:** Wörter im Training. Steht auch als Kopfbild auf dem Startbildschirm und bei „Sitzung wird geplant“.
- **Blüte:** Wörter, die sitzen. Steht auch bei „Sitzung beendet“.
- **Zusammenfassung einer Sitzung** (doc-8 S6, SG-49): Die Gruppen stehen auf Blattkarten. „Neu gesät“ trägt den Spross auf Erdgrund, „Sitzt jetzt“ die Blüte auf Moosgrund, „Braucht noch Übung“ steht auf Sonnengrund statt in Tonrot, weil ein Fehler hier kein Urteil ist, „Schon gekannt“ auf Papiergrund.
- **Beet:** Fortschritt auf dem Startbildschirm (Abschnitt 6).

## 6. Fortschritt als Beet

Die Karte „Dein Garten“ zeigt dieselben zwei Zahlen wie vorher („Wörter im Training“, „Wörter, die sitzen“), jeweils mit Spross oder Blüte. Darüber steht ein Beet mit höchstens 12 Pflanzen (`bedPlants` in `core/ui/garden/BedPlants.kt`, mit Unit-Tests):

- Bis 12 Wörter bekommt jedes Wort eine Pflanze.
- Bei mehr Wörtern zeigt das Beet den Anteil beider Arten, gerundet. Jede Art mit mindestens einem Wort behält mindestens eine Pflanze.
- Ohne Wörter bleibt das Beet leere Erde.

Das Beet hat keinen eigenen Zustand und belohnt nichts. Es ist nur ein Bild der beiden Zahlen.

## 7. App-Icon

Adaptives Icon (`res/drawable/ic_launcher_*.xml`): ein Spross mit zwei Blättern auf einem Erdhügel vor einer blassen Sonnenscheibe auf Papiergrund, innerhalb der Schutzzone. Die Monochrom-Ebene für themenbasierte Icons (Android 13+) zeigt denselben Spross. Fenster- und Splash-Hintergrund nutzen die Papierfarbe (hell und dunkel), damit beim Start nichts weiß aufblitzt.
