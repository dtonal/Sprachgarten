---
id: SG-111
title: 'Gärtner-Modus: Mit Samen aus gefestigten Wörtern den eigenen Garten gestalten'
status: To Do
assignee: []
created_date: '2026-12-28T10:16:40Z'
labels: []
milestone: m-3
dependencies:
  - SG-109
references:
  - https://claude.ai/artifact/9dW6jrqvshcXZJJimMp16T
documentation:
  - backlog/docs/konzept/doc-14 - Sprachgarten-–-Spielkonzept-La-Finca.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
  - backlog/docs/konzept/doc-9 - Sprachgarten-–-Gestaltungskonzept.md
priority: medium
type: feature
ordinal: 107000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Stufe 1 aus doc-14 („Spiel La Finca“). Die Gartenansicht aus SG-109 bebildert den Wortschatz nur. Im Gärtner-Modus wird der Lernerfolg zum ersten Mal nutzbar: Für Wörter, die sitzen, gibt es Samen. Mit ihnen gestaltet man den eigenen Cottage-Garten mit zusätzlichen Pflanzen und Dingen.

Der Task klärt mit wenig Aufwand, ob das Ausgeben im Alltag wirklich motiviert, bevor eine begehbare Finca gebaut wird (Stufe 2). Der Entwickler hat am 28.12.2026 entschieden, dass das Spiel erlaubt ist. doc-2 und doc-9 sind angepasst.

Regeln aus doc-14, die hier gelten:
- Samen entstehen nur aus Wörtern, die sitzen (Zustand nach doc-4). Antworten allein bringen nichts.
- Ausgeben senkt nie den Lernstand. Zurückfallen kostet keine Samen, nichts geht verloren.
- Keine Tages-Streaks, Ranglisten oder Strafen.
- Alles ist mit Claude Code umsetzbar (doc-14, Abschnitt 7). Gegenstände und Grafik liegen als Code oder Textdaten vor, ohne grafische Werkzeuge.

Der Bonus für fällige Wiederholungen aus doc-14, Abschnitt 3 gehört nicht dazu. Er kommt frühestens nach den ersten Wochen Nutzung.

Der Spielstand muss dauerhaft gespeichert werden. Der Task entscheidet den Speicherort und hält ihn in doc-3 fest. Berührt der Task Schema, Migrationen oder Backup der Lerner-DB oder von `personal.db`, steht er auf der Sperrliste (doc-5 K12). Der PR bekommt dann kein Label `low-risk`, der Entwickler merged selbst.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Jedes Wort bringt beim ersten Erreichen von „sitzt“ (doc-4) einen Samen; erreicht es den Zustand nach einem Zurückfallen erneut, gibt es keinen weiteren; per Unit-Test geprüft
- [ ] #2 Beim ersten Start mit dem Gärtner-Modus erhält jedes Wort, das bereits sitzt, einmalig seinen Samen als Startguthaben
- [ ] #3 Zurückfallen eines Wortes und Ausgeben von Samen ändern weder Lernstand noch Bewertung und ziehen nie Samen ab; per Unit-Test geprüft
- [ ] #4 In der Gartenansicht lässt sich ein Gärtner-Modus öffnen, der Kontostand und einen Katalog von mindestens acht Gegenständen im Cottage-Stil mit Preis zeigt (z. B. Sonnenblumen, Gemüsebeet, Vogelhaus, Bank, Laterne)
- [ ] #5 Gegenstände lassen sich auf freie Stellen setzen, verschieben und wieder entfernen; Entfernen erstattet den Preis voll zurück
- [ ] #6 Platzierte Gegenstände überdecken keine Pflanzen und Meilensteine aus SG-109, deren feste Plätze unverändert bleiben
- [ ] #7 Einige Gegenstände werden erst ab einer Zahl gefestigter Wörter freigeschaltet; gesperrte zeigen, ab wann sie verfügbar sind
- [ ] #8 Samenkonto, verdiente Samen je Wort-ID und platzierte Gegenstände bleiben über Neustart und App-Update erhalten und liegen im Backup; gespeichert werden nur IDs und Zahlen, keine Wortinhalte
- [ ] #9 Speicherort und Schemaänderungen des Spielstands sind in doc-3 als Entscheidung festgehalten und erfolgen mit echter Migration, nie destruktiv; Migration per Test geprüft
- [ ] #10 Die Spiellogik (Samen, Kontostand, Katalog, Freischaltung, Platzierung) liegt in reinem Kotlin ohne Android-Abhängigkeit, ist mit JVM-Tests abgedeckt und hält die Abhängigkeitsregeln des ArchitectureTest ein
- [ ] #11 Platzieren, Verschieben und Entfernen gehen auch ohne Ziehgeste; Bildschirmleser nennen Kontostand, Gegenstände und Preise
- [ ] #12 Der Gärtner-Modus funktioniert offline und in Hell- und Dunkelmodus
- [ ] #13 doc-14 ist mit den getroffenen Entscheidungen zu Ökonomie und Speicherort aktualisiert
- [ ] #14 Kontostand, Katalog, Platzieren und Entfernen im Emulator geprüft und per Screenshot belegt
- [ ] #15 CHANGELOG.md unter „Noch nicht ausgeliefert“ ergänzt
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
