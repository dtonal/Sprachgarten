---
id: SG-50
title: Übersicht der gelernten Wörter anzeigen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-17T06:37:46Z'
updated_date: '2026-12-17T09:17:48Z'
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
- [x] #1 Vom Startbildschirm aus erreicht der Lernende eine Liste aller Wörter und Wendungen mit Lernstand, jeweils mit Anzeigeform (z. B. mit Artikel) und deutscher Hauptbedeutung
- [x] #2 Die Liste zeigt je Eintrag den Status (im Training oder sitzt) und lässt sich danach filtern oder gruppieren
- [x] #3 Einträge ohne Lernstand, veraltete Einträge und Einträge, deren ID im Lexikon fehlt, erscheinen nicht
- [x] #4 Die Übersicht ändert keinen Lernstand
- [x] #5 Die Liste bleibt auch mit mehreren hundert Einträgen flüssig bedienbar
- [x] #6 ViewModel und Zusammenführung von Lexikon und Lernstand sind mit Unit-Tests abgedeckt, UI-Texte stehen in strings.xml
- [x] #7 Im Emulator geprüft: leere Liste und Liste mit Wörtern in beiden Status, mit Screenshot-Nachweis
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
1. core.session: WordOverview (Use-Case) führt Lernstand (Lerner-DB) und aktive Lexikon-Einträge der Sprache über die Eintrags-ID zusammen; nur IN_TRAINING und MASTERED, fehlende/veraltete IDs fallen weg; Anzeigeform über LanguageModule.displayForm, deutsche Hauptbedeutung; alphabetisch sortiert (Collator der Sprache).
2. core.ui.words: WordsViewModel (StateFlow, Filter Alle/Im Training/Sitzt mit Anzahl) und WordsScreen (LazyColumn, Filter-Chips, Garten-Symbole Sprout/Blossom je Status, leerer Zustand) im Stil von doc-9.
3. Startbildschirm: Fortschrittskarte bekommt einen Knopf „Meine Wörter“; MainActivity zeigt den Screen per Flag mit Zurück-Navigation.
4. Unit-Tests für WordOverview und WordsViewModel; Texte in strings.xml; CHANGELOG ergänzen.
5. Build, Tests, spotlessCheck, lint; im Emulator leere Liste und Liste mit beiden Status prüfen (Screenshots).
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- core.session.WordOverview führt Lernstand (allProgress) und aktive Einträge der Sprache (entriesByRank, wie ProgressOverview) über die Eintrags-ID zusammen. Nur IN_TRAINING und MASTERED; unbekannte, ignorierte, veraltete und im Lexikon fehlende IDs sowie andere Sprachen fallen weg. Anzeigeform über LanguageModule.displayForm, deutsche Hauptbedeutung.
- Sortierung alphabetisch nach Lemma mit dem Collator der Sprache, nicht nach Anzeigeform (sonst stünden alle Nomen unter el/la). Führende Satzzeichen zählen nicht (¿qué tal? unter q); das fiel erst im Emulator auf.
- core.ui.words: WordsViewModel (Filter Alle/Im Training/Sitzt mit Anzahl, refresh bei jedem Öffnen, damit neue Sitzungen enthalten sind) und WordsScreen (LazyColumn mit Keys für flüssiges Scrollen bei mehreren hundert Einträgen, Spross/Blüte nach doc-9 nur dekorativ, Status zusätzlich als Text, leerer Zustand). Keine Aktionen an den Einträgen.
- Startbildschirm: Knopf „Meine Wörter ansehen“ in der Karte „Dein Garten“; MainActivity navigiert per Flag, Zurück per Pfeil und Systemgeste.
- Tests: WordOverviewTest (5) und WordsViewModelTest (6), u. a. dass kein Lernstand geändert und nichts geloggt wird.

Emulator (Pixel_8_API_35): Liste mit 81 Wörtern (79 im Training, 2 sitzen), Filter Sitzt, Scrollen und Zurück geprüft. Für die leere Liste wurden die App-Daten per run-as gesichert, mit pm clear geleert und danach wiederhergestellt (Prüfsummen der Lerner-DB identisch). Screenshots liegen nur lokal.
Hinweis: Eine andere Sitzung nutzte den Emulator parallel (Debug-Übungen); zwei Taps dieser Prüfung landeten dort, bevor das auffiel.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Neue Übersicht „Meine Wörter“, vom Startbildschirm aus erreichbar: alle Wörter und Wendungen mit Lernstand, mit Anzeigeform, deutscher Hauptbedeutung und Status, alphabetisch und nach Status filterbar. Reine Leseansicht; Lexikon und Lernstand nur über die Eintrags-ID verbunden. WordOverview (core.session), WordsViewModel und WordsScreen (core.ui.words), Unit-Tests für beide, Strings in strings.xml, CHANGELOG ergänzt. Build, Unit-Tests, spotlessCheck und lint grün; im Emulator leere Liste und Liste mit beiden Status geprüft.
<!-- SECTION:FINAL_SUMMARY:END -->
