---
id: SG-133
title: Wörter in der Zusammenfassung am Sitzungsende lassen sich nachschauen
status: To Do
assignee: []
created_date: '2026-12-29T10:23:20Z'
updated_date: '2026-12-29T12:35:50Z'
labels:
  - ui
milestone: m-4
dependencies: []
documentation:
  - backlog/docs/konzept/doc-17 - Sprachgarten-–-Didaktischer-Ausbau.md
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
priority: medium
type: enhancement
ordinal: 136000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-17 D8.2. Am Sitzungsende nennt die Zusammenfassung die Wörter der Sitzung mit Form und deutscher Hauptbedeutung (doc-8 S6, SG-49). Vor allem die Gruppe „Braucht noch Übung“ lädt zum zweiten Blick ein. Bisher gibt es dort aber nicht mehr als die Bedeutung. Ein kurzer Blick auf Beispielsatz und Aussprache direkt nach der Sitzung festigt das Gelernte, ohne dass eine neue Übung nötig ist.

Lernstand und Bewertung ändern sich nicht. Die Zusammenfassung belohnt weiter nichts (doc-8 S6).

**Abschnitte:** doc-17 D8.2; doc-8 S6; doc-11 G10.1, G11.2
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Jedes Wort und jede Grammatik-Einheit in der Zusammenfassung lässt sich antippen
- [ ] #2 Ein angetipptes Wort zeigt alle Bedeutungen, einen sichtbaren Beispielsatz mit Übersetzung (doc-11 G11.2) und lässt Wort und Satz vorlesen
- [ ] #3 Eine angetippte Einheit öffnet ihre Einführungskarte (doc-11 G10.1)
- [ ] #4 Nach dem Schließen kehrt die App zur Zusammenfassung zurück; Lernstand, FSRS und Antwortprotokoll bleiben unverändert
- [ ] #5 doc-8 S6 beschreibt das Nachschauen
- [ ] #6 Im Emulator geprüft und per Screenshot belegt
- [ ] #7 CHANGELOG.md unter „Noch nicht ausgeliefert“ ergänzt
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
