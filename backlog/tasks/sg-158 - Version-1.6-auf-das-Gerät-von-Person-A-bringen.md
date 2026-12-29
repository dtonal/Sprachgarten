---
id: SG-158
title: Version 1.6 auf das Gerät von Person A bringen
status: To Do
assignee: []
created_date: '2026-12-29T17:13:29Z'
labels:
  - release
milestone: m-4
dependencies:
  - SG-154
priority: high
type: chore
ordinal: 163000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Auf dem Gerät von Person A läuft Version 1.5 (Build 6, Tag v1.5, Lexikon Version 6). Seitdem sind auf main spürbare Änderungen gemergt, die CHANGELOG.md unter „Noch nicht ausgeliefert“ listet: „Erst hören“ für Geschichten und Lesetexte (SG-127), das auf 997 Einträge erweiterte Lexikon (SG-34, Lexikon-Version 8), die Gegenüberstellung nach falscher Wahl (SG-126), die Rückmeldung zur Übernahme aus AnkiDroid (SG-81.4), Trainingsklänge über die Medienlautstärke (SG-108.1), die Grammatik-Übersicht (SG-123), die Suche über die deutsche Bedeutung ohne Artikel (SG-122) und die Kacheln auf dem Startbildschirm (SG-121). Ausgeliefert wird erst, wenn SG-154 gemergt ist: Die Umwandlung der Lexikon-Einträge auf dem Main-Thread führte im Emulator zu ANRs beim Start, mit gut dreimal so vielen Einträgen wie bisher wäre das auf dem Gerät spürbar.

Auslieferung nach doc-10. Sie erhält Lernstand und Daten auf dem Gerät: Update ohne Deinstallation, derselbe Release-Schlüssel (doc-10 D5). Besonders zu prüfen ist D2: Es ist die erste Auslieferung eines neuen Lexikons seit Version 6. Laut SG-34 liegt Version 8 in der privaten Ablage, die P2-Prüfung gegen Version 6 ist bestanden (Version 7 war auf keinem Gerät); die APK muss das echte Lexikon 8 enthalten, nicht das Testlexikon (`sprachgarten.lexiconAssets` in `local.properties`, doc-10 D2). Einige bekannte Wörter haben neue unterscheidende Hinweise (SG-34); das ändert keine IDs, wird aber bei D2 notiert.

Den PR merged der Entwickler, weil er app/build.gradle.kts ändert (doc-10 A1). Die Schritte nach dem Merge (Release-APK vom gemergten main, Tag v1.6, private Ablage, Installation auf dem Gerät) folgen in einem eigenen Task.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Prüfliste doc-10 A4 (D1 bis D5) ist auf alle Änderungen seit v1.5 angewendet, das Ergebnis jedes Punkts steht in den Task-Notizen
- [ ] #2 In den Notizen ist festgehalten, dass die APK Lexikon-Version 8 enthält, die Prüfung der Eintrags-IDs gegen Version 6 bestanden ist und wie viele Einträge veraltet sind
- [ ] #3 versionCode ist 7 und versionName 1.6 in app/build.gradle.kts
- [ ] #4 CHANGELOG.md hat den Abschnitt „1.6 (Build 7) – <Datum>“ mit den bisher nicht ausgelieferten Einträgen, das neue Lexikon mit Version und Zahl der Wörter erwähnt, und darüber einen leeren Abschnitt „Noch nicht ausgeliefert“
- [ ] #5 Im Emulator ist die Release-APK als Update über Version 1.5 installiert: Lernstand bleibt erhalten, „Über die App“ zeigt 1.6 und Wortschatz-Version 8, „Neu in Version …“ und „Was ist neu?“ zeigen den Abschnitt 1.6 ohne Task-Nummern, die App startet ohne ANR, eine Sitzung läuft durch
- [ ] #6 Signatur mit apksigner verify geprüft; aapt dump permissions entspricht doc-10 A5 Schritt 6, neue Berechtigungen sind dort mit Begründung nachgetragen
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind nachgewiesen: Zustände einzelner Screens per Screenshot-Test (Referenzbilder angesehen); Abläufe über mehrere Screens, Audio, Kamera, Hintergrundarbeit und Anbindung an andere Apps im Emulator (Screenshot als Nachweis, nicht im Repo; Abgrenzung in CLAUDE.md)
- [ ] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [ ] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->
