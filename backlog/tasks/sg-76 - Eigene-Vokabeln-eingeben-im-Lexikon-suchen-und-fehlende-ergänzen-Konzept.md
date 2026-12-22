---
id: SG-76
title: 'Eigene Vokabeln eingeben: im Lexikon suchen und fehlende ergänzen (Konzept)'
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-21T18:37:41Z'
updated_date: '2026-12-22T07:17:55Z'
labels: []
dependencies: []
priority: medium
type: spike
ordinal: 65000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Wunsch des Entwicklers: Als Nutzer möchte ich Vokabeln von Hand eingeben, sehen, ob sie schon im Lexikon sind, und sie ergänzen, wenn nicht. Das passt z. B. beim Arbeiten mit einem Arbeitsbuch.

Warum zuerst ein Konzept: Der Wunsch berührt mehrere Grundentscheidungen.
- doc-2 Punkt 8 und doc-3 setzen auf automatische Wortauswahl ohne manuelle Pflege. Eigene Vokabeln wären eine bewusste Ergänzung dazu.
- Die Lexikon-DB ist schreibgeschützt und wird bei Updates komplett ersetzt; die Lerner-DB speichert keine Lexikon-Inhalte, nur Eintrags-IDs (CLAUDE.md, doc-3). Eigene Einträge brauchen also einen eigenen Ort und eigene stabile IDs, die ein Lexikon-Update überstehen.
- Ein Eintrag braucht mehr als Wort und Bedeutung (Wortart, Genus, Formen, Beispielsätze, Kennzeichnung für Grammatik-Einheiten, doc-7). Wer liefert das: Eingabe von Hand, die KI-Anbindung aus SG-74 auf dem Gerät oder das Lexikon-Werkzeug beim nächsten Build?

Zu entscheiden:
- Suche: wie Eingaben gegen das Lexikon gesucht werden (Grundform und gebeugte Formen, Akzente, Deutsch nach Spanisch), und was bei einem Treffer passiert (z. B. Wort sofort ins Training holen, auch wenn es nach Häufigkeit erst später käme).
- Ablage eigener Einträge (z. B. eigene Tabelle in der Lerner-DB als Ausnahme von der Regel, eigene dritte DB oder Übernahme ins private Lexikon beim nächsten Build mit späterem Abgleich der IDs) und wie sie Backup und Lexikon-Updates überstehen.
- Welche Felder Pflicht sind, wie sie entstehen und wie sie geprüft werden; welche Übungsstufen für eigene Einträge möglich sind, wenn Formen oder Sätze fehlen.
- Einordnung in Sitzungsplanung und Dosierung (doc-8): zählen eigene Wörter zu den neuen Wörtern pro Tag oder kommen sie zusätzlich.

Nur Spanisch.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Entschieden ist, wie die Suche im Lexikon funktioniert und was bei einem Treffer passiert
- [ ] #2 Entschieden ist, wo eigene Einträge liegen, welche stabilen IDs sie bekommen und wie sie Lexikon-Updates und Backup überstehen; die Abweichung von doc-2 Punkt 8 und den DB-Regeln aus doc-3 ist begründet
- [ ] #3 Entschieden ist, welche Felder ein eigener Eintrag braucht, wer sie liefert (Hand, KI aus SG-74 oder Lexikon-Werkzeug) und welche Übungen damit möglich sind
- [ ] #4 Entschieden ist, wie eigene Wörter in Sitzungsplanung und Dosierung (doc-8) eingehen
- [ ] #5 Das Ergebnis steht in den Konzept-Dokumenten (doc-3, ggf. doc-4/doc-8); die Umsetzung ist als Folge-Task(s) angelegt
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
Bestehende Regeln und Datenmodell prüfen, Suche, Ablage, Übungen und Dosierung abstimmen, Entscheidungen dokumentieren und freigegebene Folgeaufgaben anlegen.
<!-- SECTION:PLAN:END -->
