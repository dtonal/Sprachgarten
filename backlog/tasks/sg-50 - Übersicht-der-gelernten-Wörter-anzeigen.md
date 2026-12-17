---
id: SG-50
title: Übersicht der gelernten Wörter anzeigen
status: To Do
assignee: []
created_date: '2026-12-17T06:37:46Z'
labels:
  - ui
  - rueckmeldung
milestone: m-1
dependencies: []
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
  - backlog/docs/konzept/doc-9 - Sprachgarten-–-Gestaltungskonzept.md
priority: medium
type: feature
ordinal: 29800
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Rückmeldung von Person A nach der ersten Nutzungswoche (SG-28, 17.12.2026): Die Fortschrittsanzeige (SG-27, doc-2 #11) zeigt nur Zahlen, wie viele Wörter im Training sind und wie viele sitzen. Welche Wörter das sind, sieht man nicht. Eine Übersicht der schon bekannten Wörter macht den eigenen Wortschatz sichtbar und hilft beim Nachschlagen.

Rahmen: Die Übersicht ist nur zum Ansehen; sie ändert keinen Lernstand und bietet kein manuelles Pflegen von Wörtern (doc-2: die App kuratiert, nicht der Lernende). Gezeigt werden Einträge mit Lernstand (Status „im Training“ und „sitzt“, doc-4 R5); Lexikon-Inhalte kommen aus der Lexikon-DB, der Lernstand aus der Lerner-DB, verbunden nur über die Eintrags-ID (doc-3 E7). Gestaltung im Garten-Stil nach doc-9.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Vom Startbildschirm aus erreicht der Lernende eine Liste aller Wörter und Wendungen mit Lernstand, jeweils mit Anzeigeform (z. B. mit Artikel) und deutscher Hauptbedeutung
- [ ] #2 Die Liste zeigt je Eintrag den Status (im Training oder sitzt) und lässt sich danach filtern oder gruppieren
- [ ] #3 Einträge ohne Lernstand, veraltete Einträge und Einträge, deren ID im Lexikon fehlt, erscheinen nicht
- [ ] #4 Die Übersicht ändert keinen Lernstand
- [ ] #5 Die Liste bleibt auch mit mehreren hundert Einträgen flüssig bedienbar
- [ ] #6 ViewModel und Zusammenführung von Lexikon und Lernstand sind mit Unit-Tests abgedeckt, UI-Texte stehen in strings.xml
- [ ] #7 Im Emulator geprüft: leere Liste und Liste mit Wörtern in beiden Status, mit Screenshot-Nachweis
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
