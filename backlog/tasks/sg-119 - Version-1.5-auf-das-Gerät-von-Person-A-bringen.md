---
id: SG-119
title: Version 1.5 auf das Gerät von Person A bringen
status: To Do
assignee: []
created_date: '2026-12-28T18:49:06Z'
labels:
  - release
milestone: m-2
dependencies:
  - SG-81.1
  - SG-81.2
  - SG-81.3
priority: high
type: chore
ordinal: 118000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Auf dem Gerät von Person A läuft Version 1.4 (Build 5, Tag v1.4, Lexikon Version 6). Seitdem sind auf main spürbare Änderungen gemergt, die CHANGELOG.md unter „Noch nicht ausgeliefert“ listet, darunter Foto-Lektionen (SG-95.3 bis SG-95.5), der Modus „Text lesen“ (SG-115), der Garten (SG-109), Gartenanimationen und Trainingsklänge (SG-107, SG-108), eigene Wörter auf Deutsch (SG-117), Sitzungen mit 30 Minuten (SG-118) und die Übernahme aus AnkiDroid (SG-81.1 bis SG-81.3). Ausgeliefert wird erst, wenn SG-81.1, SG-81.2 und SG-81.3 gemergt sind.

Auslieferung nach doc-10. Sie erhält Lernstand und Daten auf dem Gerät: Update ohne Deinstallation, derselbe Release-Schlüssel (doc-10 D5). Ob ein neues Lexikon nötig ist, klärt die Prüfliste (D2). Besonders zu prüfen: Mit SG-95.2 verwirft die App einmal die Inhalts-DB (content.db, gewollt nach doc-12 I12); die Anbindung an AnkiDroid (SG-81.1) bringt voraussichtlich eine neue Berechtigung, die Liste aus doc-10 A5 Schritt 6 ändert sich dann und wird nachgezogen.

Den PR merged der Entwickler, weil er app/build.gradle.kts ändert (doc-10 A1). Die Schritte nach dem Merge (Release-APK vom gemergten main, Tag v1.5, private Ablage in Sprachgarten-releases, Installation auf dem Gerät) folgen in einem eigenen Task.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Prüfliste doc-10 A4 (D1 bis D5) ist auf alle Änderungen seit v1.4 angewendet, das Ergebnis jedes Punkts steht in den Task-Notizen
- [ ] #2 In den Notizen ist festgehalten, welche Lexikon-Version die APK enthält und dass ihre Prüfung der Eintrags-IDs bestanden ist
- [ ] #3 versionCode ist 6 und versionName 1.5 in app/build.gradle.kts
- [ ] #4 CHANGELOG.md hat den Abschnitt „1.5 (Build 6) – <Datum>“ mit den bisher nicht ausgelieferten Einträgen und darüber einen leeren Abschnitt „Noch nicht ausgeliefert“
- [ ] #5 Im Emulator ist die Release-APK als Update über Version 1.4 installiert: Lernstand bleibt erhalten, „Über die App“ zeigt 1.5 und die erwartete Lexikon-Version, „Was ist neu?“ zeigt den Abschnitt 1.5 ohne Task-Nummern, eine Sitzung läuft durch
- [ ] #6 Signatur mit apksigner verify geprüft; aapt dump permissions entspricht doc-10 A5 Schritt 6, neue Berechtigungen sind dort mit Begründung nachgetragen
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
