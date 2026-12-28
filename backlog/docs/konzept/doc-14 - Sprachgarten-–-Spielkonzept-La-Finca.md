---
id: doc-14
title: Sprachgarten – Spielkonzept La Finca
type: specification
created_date: '2026-12-28T09:58:21Z'
updated_date: '2026-12-28T10:30:00Z'
tags:
  - konzept
  - spiel
  - motivation
---
# Sprachgarten – Spielkonzept La Finca

*Ergebnis eines Ideengesprächs mit dem Entwickler am 28.12.2026.*
*Grundlage:*
- *doc-2, Abschnitt 4: Gamification ist für später vorgesehen*
- *doc-3: Architektur*
- *doc-4: Zustand „sitzt“*
- *doc-8: Tagesdosis*
- *doc-9: Gestaltung*
- *doc-11: Grammatikstufen*
- *doc-12: KI-Inhalte*
- *SG-109: Gartenansicht*

*Status: Entwurf. Die Richtung ist entschieden (28.12.2026): Das Spiel ist erlaubt, doc-2 und doc-9 sind angepasst. Die übrigen Punkte in Abschnitt 9 sind offen.*

Der Lernerfolg soll langfristig motivieren, auch nach Monaten. Die Idee dafür ist ein kleines eigenständiges Spiel in der App. Es ist ein 2D-Farming-RPG in Pixelart und Draufsicht, das Genre ist als „Cozy Game“ bekannt. Der Spieler geht als Gärtner durch seine Finca, pflanzt und baut. Nebenbei erlebt er kleine Abenteuer. Den Treibstoff liefert der Lernerfolg aus dem Training.

Welt, Figuren und Grafik sind eigene Entwürfe. Bekannte Spiele des Genres dienen nur als Orientierung für Stimmung und Spielablauf, nichts davon wird übernommen.

Zunächst nur Spanisch, also für Person A.

## 1. Leitidee: Die Welt spricht deine Wörter

Das Spiel ist kein Belohnungssystem, das neben dem Lernen herläuft. Es ist ein Ort, an dem das Gelernte sichtbar und nutzbar wird:

- **Beschriftete Welt:** Jedes Ding trägt sein spanisches Wort, etwa „la casa“, „el árbol“ oder „la fuente“, sobald das Wort im Training sitzt. Unbekannte Dinge zeigen „¿ … ?“.
- **Dialoge im eigenen Wortschatz:** Bewohner sprechen nur mit Wörtern und Grammatik, die der Lerner kennt. Anfangs sind es zwei Wörter, nach Monaten ganze Gespräche. Einzelne unbekannte Wörter sind markiert und übersetzt, der ganze Satz lässt sich übersetzen.
- **Verstehen als Fortschritt:** Man merkt jeden Tag, dass man mehr versteht. Das ist der eigentliche Motivator. Pflanzen und Gebäude sind die sichtbare Spur davon.

Damit wirkt das Spiel gegen eine bekannte Gefahr: Eine äußere Belohnung kann die eigene Lust am Lernen verdrängen.

## 2. Spielablauf

- **Die Finca:** Ein verwilderter Garten neben einem kleinen spanischen Dorf. Der Gärtner läuft in Draufsicht über eine Kachelkarte.
- **Pflanzen:** Samen kommen auf Beete. Pflanzen wachsen über Nacht in Stufen, etwa Tomate, Sonnenblume oder Zitronenbaum. Ernten ergibt Zutaten für Aufträge.
- **Bauen:** Verfallene Orte werden repariert oder neu gebaut, zum Beispiel wird aus dem Ziehbrunnen ein Brunnen mit Azulejos. Jedes Gebäude öffnet etwas Neues.
- **Bewohner und Aufträge:** Kleine Aufträge sind zugleich Lesetexte, etwa „Necesito tres tomates.“ Eine Freundschaft wächst mit der Zeit, Bewohner erzählen dann mehr und schenken seltene Samen.
- **Gebiete nach Grammatikstufe:** Neue Gebiete öffnen sich mit den Grammatikstufen aus doc-11. Ein Beispiel: Das alte Tor zur Klosterruine öffnet sich erst mit der Vergangenheit, dahinter warten Geschichten von früher.
- **Jahreslauf:** Tag und Nacht, Jahreszeiten, Feste wie Fiesta, Weinlese und Markt, jedes mit eigenem Wortschatz.
- **Sammelbuch:** Pflanzen und Dinge sind Wortfeldern zugeordnet. Ein Wortfeld, das sitzt, schaltet die passenden Samen oder Möbel frei.

## 3. Ökonomie: Samen nur aus gefestigtem Wissen

- **Samen entstehen nur aus Wörtern, die sitzen,** also aus dem Übergang in den Zustand „sitzt“ nach doc-4. Antworten allein bringen keine Samen. So lohnt sich schnelles Durchklicken leichter Wörter nicht.
- **Kleiner Bonus für fällige Wiederholungen:** Er ist durch die Tagesdosis aus doc-8 gedeckelt. Mehr Training als vorgesehen bringt keinen Bonus.
- **Ausgeben senkt nie den Lernstand:** Man gibt Samen aus, nicht Wörter.
- **Zurückfallen kostet keine Samen:** Fällt ein Wort aus „sitzt“ zurück, wird nichts abgezogen und nichts geht kaputt.
- **Besondere Samen** gibt es bei Meilensteinen und für ganze Wortfelder.

## 4. Sprache in der Welt

- **Lexikon und Lernstand sind die Quelle:** Ob ein Wort als bekannt gilt, entscheidet der Lernstand. Die Wörter selbst kommen aus Lexikon und `personal.db`.
- **Dialoge und Aufträge** entstehen über `core.ai` nach den Regeln aus doc-12 und sind auf den bekannten Wortschatz und die erreichte Grammatikstufe begrenzt.
- **Offline läuft das Spiel mit einem festen Vorrat** an Texten weiter, wie das Training ohne Netz.
- **Das Spiel prüft nicht.** Bewertet wird weiter nur im Training. Das Spiel darf zum Lesen und Wiedererkennen einladen, ändert aber den Lernstand nicht.

## 5. Motivation ohne Druck

- Nichts welkt und nichts geht verloren. Fällige Wiederholungen sind wie Beete, die gegossen werden wollen, und warten ohne Strafe.
- Es gibt keine Tages-Streaks, Punkte für Ranglisten oder Vergleiche zwischen Personen. Das gilt weiter wie in doc-2 und doc-9.
- Das Lernen bleibt der Kern: Ohne Training gibt es keinen Fortschritt im Spiel, das Spiel ersetzt das Training nie.

## 6. Technik

- **Spiellogik in reinem Kotlin, ohne Engine und ohne Android:** Weltzustand, Ökonomie, Aufträge, Freischaltungen und Wachstum werden mit JVM-Unit-Tests geprüft. Der Name des Packages ist offen, etwa `core.game`.
- **Austauschbarer Renderer:** Die Grafik zeichnet nur den Zustand der Spiellogik.
  - Stufe 1 zeichnet mit Compose-Canvas, so wie die Gartenansicht aus SG-109.
  - Stufe 2 nutzt eventuell libGDX (Apache 2.0, einbettbar als View oder Fragment, Kacheln aus dem Kartenformat von Tiled). Darüber entscheidet ein Spike.
- **Godot ist verworfen:** eigene Sprache und eigener Editor, eigener Build, zweite Codebasis, deutlich größere APK, umständlicher Datenaustausch mit der App. Dazu kommt Abschnitt 7.
- **Zugriff nur über Schnittstellen:** Lernstand, Lexikon und KI sind wie bei `core.audio` und `core.ai` nur über Schnittstellen erreichbar. Die Abhängigkeitsregeln aus CLAUDE.md gelten weiter.
- **Spielstand dauerhaft speichern:** Er braucht einen eigenen Speicherort mit echten Migrationen und gehört ins Backup. Das wird in doc-3 als Architekturentscheidung festgehalten.
- **Offline:** Das Spiel braucht kein Netz, außer optional für neue KI-Texte.

## 7. Umsetzbarkeit mit Claude Code

Vorgabe des Entwicklers: Alles soll sich später mit Claude Code umsetzen lassen. Daraus folgt:

- **Alles liegt als Text im Repo:** Code in Kotlin, Karten als Textdateien (Tiled als TMX oder JSON, oder ein eigenes Kartenformat), Dialoge und Aufträge als versionierte Assets.
- **Kein Werkzeug ist Pflicht, das sich nur per Maus bedienen lässt.** Ein grafischer Editor darf helfen, aber jede Änderung muss auch ohne ihn möglich sein.
- **Pixelart als Daten oder per Skript:** Sprites lassen sich als Zeichenraster im Code beschreiben, wie in der Skizze, oder per Skript in PNG-Dateien umwandeln. Fremde Grafiken nur mit Lizenz, die die Weitergabe erlaubt, am besten CC0, mit Quellenangabe (CLAUDE.md, Datenschutz).
- **Prüfen ohne Menschenhand:** Die Spiellogik prüfen Unit-Tests, die Darstellung Screenshots im Emulator nach dem üblichen Ablauf. Build und Tests laufen über Gradle und in der CI.

## 8. Stufenplan

Alle Stufen laufen im Meilenstein m-3 „Spiel La Finca“.

0. **SG-109:** Gartenansicht neben dem Startscreen, der Cottage-Garten als wachsendes Bild.
1. **Gärtner-Modus:** Im Garten aus SG-109 platziert man mit verdienten Samen selbst Pflanzen und Dinge. Er klärt günstig, ob das Ausgeben im Alltag motiviert.
2. **Begehbare Finca mit Compose-Canvas:** Gärtner, Beete, Brunnen, eine erste Bewohnerin mit Dialogen im eigenen Wortschatz, Spielstand.
3. **Spike libGDX:** parallel zu Stufe 1 oder 2. Danach entscheidet der Entwickler, ob ab hier eine Engine zeichnet.
4. **Welt und Abenteuer:** Dorf, Gebiete je Grammatikstufe, Feste, Sammelbuch.

## 9. Offene Entscheidungen

- **Kursänderung, entschieden am 28.12.2026:** Das Spiel ist ab sofort erlaubt (Option A). doc-2, Abschnitte 4 und 5, und doc-9, Abschnitt 1, sind angepasst. Tages-Streaks, Ranglisten und Strafen bleiben ausgeschlossen.
- **Verhältnis zu SG-109:** Wird die Gartenansicht später zur Finca, oder bleiben es zwei Ansichten?
- **Speicherort und Backup des Spielstands:** Lerner-DB, eigene Datenbank oder `personal.db`?
- **Spielzeit:** Braucht das Spiel eine sanfte Grenze, damit es das Lernen nicht verdrängt?
- **Engine:** Compose-Canvas allein oder später libGDX, nach dem Ergebnis des Spikes.
- **Grafik:** selbst erzeugt, CC0-Paket oder gemischt?

## Referenzen

Diese Skizzen sind nur für den Entwickler einsehbar:

- Gartenansicht: https://claude.ai/artifact/9dW6jrqvshcXZJJimMp16T
- Begehbare Finca: https://claude.ai/artifact/VupQcHSAdsktrCGHCmPELS
