---
id: SG-55
title: Version 1.2 auf das Gerät von Person A bringen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-17T12:50:44Z'
updated_date: '2026-12-17T12:52:00Z'
labels:
  - release
milestone: m-1
dependencies: []
documentation:
  - >-
    backlog/docs/workflow/doc-10 -
    Sprachgarten-–-Auslieferung-einer-neuen-App-Version.md
  - CHANGELOG.md
priority: medium
type: chore
ordinal: 53000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Auf dem Gerät von Person A läuft noch Version 1.1 (Build 2, Merge von SG-28, Commit 9abb2e8). Seitdem sind auf `main` mehrere spürbare Änderungen gemergt, die nur mit einer neuen APK bei Person A ankommen. `CHANGELOG.md` listet sie unter „Noch nicht ausgeliefert“, darunter SG-46, SG-47 (Wortschatz Version 3), SG-49, SG-50, SG-51, SG-52 und SG-38.

Dies ist die erste Auslieferung nach dem Ablauf aus doc-10 (SG-52). Es gibt noch kein Tag `v1.1`, deshalb ist der Ausgangspunkt der Prüfliste der Commit 9abb2e8 (doc-10 A4). Die Auslieferung muss Lernstand und Daten auf dem Gerät erhalten: Das Update wird ohne Deinstallation über die vorhandene App installiert und ist mit demselben Release-Schlüssel signiert (doc-10 D5).

Den PR merged der Entwickler, weil er `app/build.gradle.kts` ändert und deshalb nie `low-risk` ist (doc-10 A1).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Prüfliste doc-10 A4 (D1 bis D5) ist auf alle Änderungen seit 9abb2e8 angewendet, das Ergebnis jedes Punkts steht in den Task-Notizen
- [ ] #2 Wird ein neues Lexikon ausgeliefert, ist es mit höherer Version gebaut, die Prüfung der Eintrags-IDs ist bestanden und die Sicherung aktualisiert; sonst ist in den Notizen festgehalten, welche Lexikon-Version die APK enthält
- [ ] #3 versionCode ist 3 und versionName 1.2 in app/build.gradle.kts
- [ ] #4 CHANGELOG.md hat den Abschnitt „1.2 (Build 3) – <Datum>“ mit den bisher nicht ausgelieferten Einträgen und darüber einen leeren Abschnitt „Noch nicht ausgeliefert“
- [ ] #5 Im Emulator ist die Release-APK als Update über Version 1.1 installiert: Lernstand bleibt erhalten, „Über die App“ zeigt 1.2 und die erwartete Lexikon-Version, eine Sitzung läuft durch
- [ ] #6 Signatur mit apksigner verify geprüft und keine Internet-Berechtigung in der APK (aapt dump permissions)
- [ ] #7 Nach dem Merge: Release-APK vom gemergten Stand gebaut, Tag v1.2 auf den Merge-Commit gesetzt und gepusht, APK privat außerhalb des Repos abgelegt
- [ ] #8 Auf dem Gerät von Person A per adb install -r ohne Deinstallation installiert; „Über die App“ zeigt Version und Lexikon-Version wie in CHANGELOG.md, und der Lernstand ist erhalten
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
1. Worktree sg-55-release-1-2 anlegen, local.properties mitkopieren
2. Prüfliste doc-10 A4 (D1–D5) seit 9abb2e8 anwenden, Ergebnisse in die Notizen
3. Lexikon: prüfen, welche Version aktuell in der privaten Ablage liegt (SG-47 = Version 3), ob neu gebaut werden muss
4. versionCode 3, versionName 1.2 in app/build.gradle.kts
5. CHANGELOG.md: Abschnitt 1.2 (Build 3) mit Datum, darüber leerer Abschnitt
6. Release-APK bauen, im Emulator als Update über 1.1 installieren, Lernstand, Über die App und Sitzung prüfen; apksigner verify, aapt dump permissions
7. Build, Tests, spotlessCheck, lint; Task abschließen, Review projektmanager, PR (kein low-risk)
8. Nach dem Merge: Release-APK vom main bauen, Tag v1.2, APK privat ablegen, Installation auf dem Gerät von Person A
<!-- SECTION:PLAN:END -->
