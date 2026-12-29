---
id: SG-137
title: Sätze nachsprechen, aufnehmen und mit der Vorlage vergleichen
status: To Do
assignee: []
created_date: '2026-12-29T10:24:18Z'
updated_date: '2026-12-29T12:35:55Z'
labels:
  - audio
  - ui
  - security
milestone: m-4
dependencies:
  - SG-128
documentation:
  - backlog/docs/konzept/doc-17 - Sprachgarten-–-Didaktischer-Ausbau.md
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - backlog/docs/workflow/doc-5 - Sprachgarten-–-Review-Kriterien-für-Tasks.md
priority: medium
type: feature
ordinal: 140000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
doc-17 D6. Sprechen fehlt in der App ganz; im MVP war es ein bewusstes Nicht-Ziel (doc-2 Abschnitt 4). Für das Ziel „Gespräche führen“ braucht es eigenes Sprechen. Der kleinste Schritt dahin ist Nachsprechen (Shadowing):
1. Die App liest einen Satz vor.
2. Der Lernende spricht ihn nach und nimmt sich dabei auf.
3. Die App spielt Vorlage und Aufnahme nacheinander ab.

Das schult Rhythmus, Betonung und Aussprache. Es braucht keine Spracherkennung und keine Bewertung.

Angeboten wird es an Sätzen in „Lesen“ und „Text lesen“ und in der Rückmeldung der Lückensätze. Die Aufnahme ist flüchtig: Sie bleibt nur auf dem Gerät und geht nie an einen Anbieter.

Die Mikrofonberechtigung ändert `AndroidManifest.xml`. Der PR steht damit auf der Sperrliste (doc-5 K12), bekommt kein Label `low-risk`, und der Entwickler merged selbst.

Braucht SG-128. Dieser Task liefert die Regeln für Mikrofon, Aufnahmen und Datenschutz.

**Abschnitte:** doc-17 D6; doc-2 Abschnitt 4 und 5; doc-3 E13, E19; doc-5 K12
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 An Sätzen in „Lesen“, „Text lesen“ und in der Rückmeldung der Lückensätze lässt sich „Nachsprechen“ starten: Vorlage hören, aufnehmen, Vorlage und Aufnahme nacheinander abspielen, beliebig wiederholen
- [ ] #2 Die Mikrofonberechtigung wird erst bei der ersten Nutzung erfragt; bei Ablehnung bleibt die App voll nutzbar und „Nachsprechen“ zeigt, wie man die Berechtigung erteilt
- [ ] #3 Aufnahmen liegen nur im Arbeitsspeicher oder im Cache der App, werden spätestens beim Verlassen des Satzes gelöscht, sind nicht im Backup und gehen nie an einen Anbieter
- [ ] #4 Es gibt keine Bewertung und keinen Lernstand; protokolliert wird nur, wie oft nachgesprochen wurde, ohne Audio
- [ ] #5 Die Regeln aus SG-128 sind umgesetzt; doc-3 hält Berechtigung und Umgang mit Aufnahmen als Entscheidung fest
- [ ] #6 doc-2 Abschnitt 4 und 5 sind angepasst: Nachsprechen ist erlaubt, Spracherkennung bleibt später
- [ ] #7 Im Emulator mit Audioeingabe geprüft und per Screenshot belegt, auch der Fall einer abgelehnten Berechtigung
- [ ] #8 CHANGELOG.md unter „Noch nicht ausgeliefert“ ergänzt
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
