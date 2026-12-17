---
id: SG-50
title: Übersicht der gelernten Wörter anzeigen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-17T06:37:46Z'
updated_date: '2026-12-17T09:22:55Z'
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

### Review SG-50 (Projektmanager, 2026-12-17)

Geprüft: Branch sg-50-wortuebersicht, Stand 0851ed1

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- keine

Hinweise:
- K13: Nach einem Prozess-Neustart bleibt „Meine Wörter“ leer. `showWords` ist in MainActivity.kt per `rememberSaveable` gespeichert und übersteht den Prozess-Tod, die Liste lädt aber nur `onShowWords` über `wordsViewModel.refresh()` (MainActivity.kt, Zweig `onShowWords`). Szenario: Übersicht geöffnet, App in den Hintergrund, Android beendet den Prozess, Rückkehr. Die Activity zeigt wieder WordsScreen, das neue WordsViewModel hat `words == null`, und WordsScreen.kt Z. 79-81 zeigt dann nur die Titelleiste ohne Inhalt, bis der Lernende zurück und erneut hineingeht. Kein Absturz und kein Datenverlust, deshalb Hinweis. Abhilfe z. B. Laden auch im `init` des ViewModels oder per `LaunchedEffect` beim Anzeigen des Screens. Entscheidungsbedarf im Sinne von K12.
- K13 (Information, ohne Entscheidungsbedarf): `refresh()` startet bei jedem Öffnen eine neue Coroutine, ohne eine laufende abzubrechen. Bei sehr schnellem Zurück und erneutem Öffnen könnte ein älteres Ergebnis ein neueres überschreiben; da dazwischen keine Sitzung laufen kann, sind beide Stände praktisch gleich (WordsViewModel.kt Z. 67-72).
- K3 (Information): Die Emulator-Prüfung lief laut Notizen parallel zu einer anderen Sitzung auf demselben Emulator; zwei Taps landeten dort. Die beschriebenen Prüfungen (leere Liste über gesicherte und wiederhergestellte App-Daten, Liste mit 81 Wörtern in beiden Status, Filter, Scrollen, Zurück) decken AC #7 und DoD #4 trotzdem ab.

Belege zu den übrigen Kriterien:
- K1: Branch `sg-50-wortuebersicht`, ein Commit `0851ed1 SG-50: Übersicht der gelernten Wörter anzeigen` ab Abzweig d6e6996 (Backlog: SG-50 starten).
- K2: AC #1 Knopf in ProgressCard (StartScreen.kt) und WordsScreen mit `displayForm` und `mainMeaning` (WordOverview.kt Z. 60-66); #2 FilterChips Alle/Im Training/Sitzt mit Anzahl; #3 Filter auf IN_TRAINING/MASTERED und auf `entriesByRank` (aktive Einträge der Sprache), Test `leaves out unknown, ignored, deprecated and missing entries and other languages`; #4 nur lesende Aufrufe, Tests `does not change the learning progress` und `viewing changes no learning progress`; #5 LazyColumn mit Keys; #6 WordOverviewTest (5) und WordsViewModelTest (6), alle Texte in strings.xml; #7 Emulator-Nachweis in den Notizen.
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL. Keine Hook- oder Lexikon-Tool-Änderungen.
- K5: WordOverview liegt in `core.session` und ist mit JVM-Tests abgedeckt, inkl. Sortierung mit Akzent und führendem Satzzeichen, leerem Lernstand und fremder Sprache.
- K6: `core` importiert nur `lang.api` (WordOverview.kt, WordsViewModel.kt); `lang.es`/`lang.sv` nur in Tests, wie in bestehenden Tests. Keine harten UI-Texte, keine neuen Abhängigkeiten, keine Berechtigungen, keine Schemaänderung. Lexikon und Lernstand nur über die Eintrags-ID verbunden (doc-3 E7).
- K7: Reine Leseansicht ohne Pflege von Wörtern (doc-2), Status nach doc-4 R5, Spross/Blüte nur dekorativ mit Status als Text (doc-9).
- K8: Diff enthält nur Übersicht, Einstieg auf dem Startbildschirm, Tests, Strings, CHANGELOG und Task-Datei.
- K9: Status Done, Assignee @claude, Plan, Notizen mit Entscheidungen (Sortierung nach Lemma, Satzzeichen) und Final Summary vorhanden; Task-Datei im Diff; Arbeitsbaum sauber.
- K10: Keine TODO/FIXME, keine verschobenen Teile.
- K11: Keine Namen, Pfade, Secrets oder Fremddaten in Diff und Commit-Nachricht.
- K12: Noch kein PR (`gh pr list --head sg-50-wortuebersicht` leer). Zum Label: Alle Dateien liegen in erlaubten Pfaden (`app/src/main/` ohne Manifest, `app/src/test/`, `backlog/`), Logik ist getestet, keine Tests gelockert. `CHANGELOG.md` steht allerdings nicht in der Liste der erlaubten Pfade aus doc-5 K12 (erlaubt ist im Wurzelordner nur `README.md`); damit und wegen des K13-Hinweises mit Entscheidungsbedarf darf der PR in diesem Stand kein `low-risk` bekommen.

REVIEW-ERGEBNIS: BESTANDEN

Nach dem Review behoben (K13-Hinweise):
- Die Liste lädt jetzt per LaunchedEffect, sobald WordsScreen angezeigt wird, statt im Klick-Handler. So ist sie auch nach einem Prozess-Neustart gefüllt. Im Emulator geprüft: Übersicht offen, Home, am kill, App neu gestartet -> Liste mit 81 Einträgen erscheint.
- refresh() bricht einen noch laufenden Ladevorgang ab, damit ein älteres Ergebnis kein neueres überschreibt.

### Review SG-50 (Projektmanager, 2026-12-17)

Geprüft: Branch sg-50-wortuebersicht, Stand 60cf6dc

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- keine

Hinweise:
- K13 (Information, ohne Entscheidungsbedarf): Der Abbruch eines laufenden Ladevorgangs in `WordsViewModel.refresh()` (WordsViewModel.kt Z. 73-80) ist durch keinen Unit-Test abgedeckt; WordsViewModelTest prüft nur nacheinander abgeschlossene Ladevorgänge (Test `refreshing includes the sessions since and keeps the filter`). Die Logik ist einfach und liegt in `core.ui`, nicht in der Fachlogik (K5).
- K3 (Information, aus dem vorigen Review): Die erste Emulator-Prüfung lief parallel zu einer anderen Sitzung auf demselben Emulator. Die beschriebenen Prüfungen decken AC #7 und DoD #4 trotzdem ab; der Fall nach Prozess-Neustart ist laut Notizen zusätzlich geprüft (Übersicht offen, Home, `am kill`, Neustart, Liste mit 81 Einträgen).

Neubewertung K13 (Stand 0851ed1 -> 60cf6dc):
- Hinweis Prozess-Neustart behoben: Der Ladeaufruf steht jetzt als `LaunchedEffect(Unit) { wordsViewModel.refresh() }` im Zweig `showWords` (MainActivity.kt Z. 81-92), der Klick-Handler setzt nur noch das Flag (Z. 102). Da der Zweig beim Verlassen aus der Komposition fällt, startet der Effekt bei jedem Öffnen neu; nach einem Prozess-Neustart stellt `rememberSaveable` das Flag wieder her und der Effekt lädt die Liste. Bei einer Konfigurationsänderung lädt er erneut, das bestehende ViewModel zeigt solange die alte Liste; unschädlich.
- Hinweis Überholen behoben: `loading?.cancel()` vor dem neuen `launch` (WordsViewModel.kt Z. 74-79). `refresh()` wird nur vom Main-Thread aufgerufen, `loading` braucht daher keine Synchronisierung. Der Job läuft in `viewModelScope` und endet mit dem ViewModel.
- Keine neuen Fehler, keine Lebenszyklus- oder Nebenläufigkeitsprobleme gefunden. Der vermutete Fehler aus dem vorigen Review ist damit erledigt; K13 enthält keinen Hinweis mit Entscheidungsbedarf mehr.

Belege zu den übrigen Kriterien:
- K1: Commits `0851ed1 SG-50: Übersicht der gelernten Wörter anzeigen` und `60cf6dc SG-50: Liste auch nach Prozess-Neustart laden` ab Abzweig d6e6996.
- K2, K5, K6, K7, K10, K11: unverändert ok wie im Review zu 0851ed1; 60cf6dc ändert nur MainActivity.kt, WordsViewModel.kt und die Task-Datei (`git diff --stat 0851ed1..HEAD`), ohne neue Texte, Imports aus Sprachmodulen, Abhängigkeiten oder private Angaben.
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree auf 60cf6dc: BUILD SUCCESSFUL (Aufgaben aus dem Cache des identischen Stands, Arbeitsbaum sauber). Keine Hook- oder Lexikon-Tool-Änderungen.
- K8: Der neue Commit behebt nur die Review-Hinweise.
- K9: Status Done, Assignee, Plan, Final Summary vorhanden; die Notizen nennen die Korrekturen nach dem Review und den Emulator-Nachweis; Task-Datei im Diff; `git status` sauber.
- K12: Noch kein PR (`gh pr list --head sg-50-wortuebersicht` leer). Zum Label: `CHANGELOG.md` liegt außerhalb der erlaubten Pfade aus doc-5 K12, der PR darf daher kein `low-risk` bekommen.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Neue Übersicht „Meine Wörter“, vom Startbildschirm aus erreichbar: alle Wörter und Wendungen mit Lernstand, mit Anzeigeform, deutscher Hauptbedeutung und Status, alphabetisch und nach Status filterbar. Reine Leseansicht; Lexikon und Lernstand nur über die Eintrags-ID verbunden. WordOverview (core.session), WordsViewModel und WordsScreen (core.ui.words), Unit-Tests für beide, Strings in strings.xml, CHANGELOG ergänzt. Build, Unit-Tests, spotlessCheck und lint grün; im Emulator leere Liste und Liste mit beiden Status geprüft.
<!-- SECTION:FINAL_SUMMARY:END -->
