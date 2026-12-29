---
id: SG-138
title: Neue Wörter aus demselben engen Wortfeld nicht gleichzeitig einführen
status: To Do
assignee: []
created_date: '2026-12-29T10:24:53Z'
updated_date: '2026-12-29T12:35:56Z'
labels:
  - lernlogik
milestone: m-4
dependencies:
  - SG-134
documentation:
  - backlog/docs/konzept/doc-17 - Sprachgarten-–-Didaktischer-Ausbau.md
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
  - backlog/docs/konzept/doc-14 - Sprachgarten-–-Spielkonzept-La-Finca.md
priority: medium
type: enhancement
ordinal: 141000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-17 D7.5 und D1.2 Punkt 6. Werden neue Wörter aus einem engen Bedeutungsfeld gleichzeitig gelernt, stören sie sich gegenseitig. Beispiele sind alle Farben, alle Wochentage oder *tenedor/cuchillo/cuchara*. Die Forschung dazu (Tinkham 1993, Waring 1997) zeigt, dass so mehr verwechselt und schlechter behalten wird. Lose Themen wie „auf dem Markt“ helfen dagegen.

Die Reihenfolge nach Häufigkeit vermeidet solche Häufungen meist von selbst. Sie entstehen aber, wenn mehrere Vormerkungen gemeinsam ins Training kommen, etwa aus einer Foto-Lektion (doc-13) oder einem Lesetext (doc-15). Auch ein künftiges Sammelbuch nach Wortfeldern (doc-14 Abschnitt 2) kann sie erzeugen.

Die Sitzungsplanung soll deshalb aus einem engen Wortfeld nur wenige neue Wörter je Sitzung einführen. doc-17 schlägt als Startwert zwei vor. Die übrigen rücken in spätere Sitzungen, ohne dass die Gesamtzahl neuer Wörter sinkt (doc-8 S4.3).

Braucht SG-134. Dieser Task liefert das Wortfeld je Eintrag.

**Abschnitte:** doc-17 D7.5; doc-8 S4.3, S9; doc-14 Abschnitt 2
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Eine Sitzung führt aus einem engen Wortfeld höchstens so viele neue Wörter ein wie konfiguriert (Startwert 2, benannte Konfiguration in doc-8 S9); Vormerkungen eingeschlossen
- [ ] #2 Zurückgestellte Wörter behalten ihren Platz in der Reihenfolge und kommen in einer späteren Sitzung; an ihrer Stelle rückt das nächste passende Wort nach, die Zahl neuer Wörter nach doc-8 S4.3 bleibt gleich
- [ ] #3 Wörter ohne Wortfeld sind nicht begrenzt; Wiederholungen sind nicht betroffen
- [ ] #4 Per Unit-Test geprüft, auch mit vielen Vormerkungen aus demselben Wortfeld
- [ ] #5 doc-8 S4.3 und doc-17 D7.5 beschreiben die Regel; doc-14 nennt sie für das Sammelbuch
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
