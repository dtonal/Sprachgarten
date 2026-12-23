---
id: SG-100
title: Version 1.4 auf das Gerät von Person A bringen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-23T12:31:53Z'
updated_date: '2026-12-23T12:50:47Z'
labels:
  - release
milestone: m-2
dependencies:
  - SG-99
priority: high
type: chore
ordinal: 94000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Auf dem Gerät von Person A läuft Version 1.3 (Build 4, Tag v1.3, Lexikon Version 5). Seitdem sind auf main spürbare Änderungen gemergt, die CHANGELOG.md unter „Noch nicht ausgeliefert“ listet, darunter „Was ist neu?“ nach Updates (SG-52.1, SG-52.2), Wörter pausieren und sperren (SG-75), Verbesserungen am Satzpuzzle (SG-65.1), „Auch richtig“ bei gleicher Bedeutung (SG-23.1), Lexikon-Wünsche mit Export (SG-94) und der KI-Schnellmodus für eigene Wörter (SG-86.1). Ausgeliefert wird erst, wenn SG-99 (getrennte KI-Tageslimits) gemergt ist.

Auslieferung nach doc-10. Sie erhält Lernstand und Daten auf dem Gerät: Update ohne Deinstallation, derselbe Release-Schlüssel (doc-10 D5). Ob ein neues Lexikon nötig ist, klärt die Prüfliste (D2).

Den PR merged der Entwickler, weil er app/build.gradle.kts ändert (doc-10 A1). Die Schritte nach dem Merge (Release-APK vom gemergten main, Tag v1.4, private Ablage in Sprachgarten-releases, Installation auf dem Gerät) folgen wie bei 1.3 (SG-91) in einem eigenen Task.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Prüfliste doc-10 A4 (D1 bis D5) ist auf alle Änderungen seit v1.3 angewendet, das Ergebnis jedes Punkts steht in den Task-Notizen
- [ ] #2 In den Notizen ist festgehalten, welche Lexikon-Version die APK enthält und dass ihre Prüfung der Eintrags-IDs bestanden ist
- [ ] #3 versionCode ist 5 und versionName 1.4 in app/build.gradle.kts
- [ ] #4 CHANGELOG.md hat den Abschnitt „1.4 (Build 5) – <Datum>“ mit den bisher nicht ausgelieferten Einträgen und darüber einen leeren Abschnitt „Noch nicht ausgeliefert“
- [ ] #5 Im Emulator ist die Release-APK als Update über Version 1.3 installiert: Lernstand bleibt erhalten, „Über die App“ zeigt 1.4 und die erwartete Lexikon-Version, „Was ist neu?“ zeigt den Abschnitt 1.4 ohne Task-Nummern, eine Sitzung läuft durch
- [ ] #6 Signatur mit apksigner verify geprüft; aapt dump permissions zeigt dieselben Berechtigungen wie in doc-10 A5 Schritt 6, keine, nach der Android fragt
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
1. Worktree sg-100-release-1-4 anlegen, local.properties mitkopieren
2. Prüfliste doc-10 A4 (D1–D5) seit v1.3 anwenden, Ergebnisse in die Notizen
3. Lexikon: prüfen, ob seit Version 5 ein neuer Bau nötig ist (private Ablage, lexicon_info)
4. versionCode 5, versionName 1.4 in app/build.gradle.kts
5. CHANGELOG.md: Abschnitt 1.4 (Build 5) mit Datum, darüber leerer Abschnitt
6. Release-APK bauen, im Emulator als Update über sprachgarten-1.3.apk installieren: Lernstand, Über die App, Was ist neu?, Sitzung; apksigner verify, aapt dump permissions
7. Build, Tests, spotlessCheck, lint; Task abschließen, Review projektmanager, PR (kein low-risk)
8. Nach dem Merge: SG-101 (Tag v1.4, Ablage, Installation)
<!-- SECTION:PLAN:END -->
