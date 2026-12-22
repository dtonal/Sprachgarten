---
id: SG-90
title: Version 1.3 auf das Gerät von Person A bringen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-22T17:36:28Z'
updated_date: '2026-12-22T17:36:56Z'
labels:
  - release
milestone: m-2
dependencies: []
priority: high
type: chore
ordinal: 79000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Auf dem Gerät von Person A läuft Version 1.2 (Build 3, Tag v1.2). Seitdem sind auf main viele spürbare Änderungen gemergt, die CHANGELOG.md unter „Noch nicht ausgeliefert“ listet, darunter die KI-Anbindung (SG-74), Lückensätze und Lesen mit KI (SG-78, SG-79, SG-80), eigene Vokabeln (SG-76, SG-83 bis SG-86, SG-89), Grammatik und Satzbau (SG-59 bis SG-65). Ausgeliefert wird das Lexikon Version 5 (Schema 4), gebaut in SG-87.

Auslieferung nach doc-10. Sie erhält Lernstand und Daten auf dem Gerät: Update ohne Deinstallation, derselbe Release-Schlüssel (doc-10 D5). Erste Auslieferung mit Internet-Berechtigung für die KI-Funktionen (doc-3 E16). Danach richtet der Entwickler den KI-Key auf dem Gerät ein (SG-82).

Den PR merged der Entwickler, weil er app/build.gradle.kts ändert (doc-10 A1). Die Schritte nach dem Merge (Tag, Ablage, Installation) folgen in einem eigenen Task.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Prüfliste doc-10 A4 (D1 bis D5) ist auf alle Änderungen seit v1.2 angewendet, das Ergebnis jedes Punkts steht in den Task-Notizen
- [ ] #2 In den Notizen ist festgehalten, welche Lexikon-Version die APK enthält und dass ihre Prüfung der Eintrags-IDs bestanden ist
- [ ] #3 versionCode ist 4 und versionName 1.3 in app/build.gradle.kts
- [ ] #4 CHANGELOG.md hat den Abschnitt „1.3 (Build 4) – <Datum>“ mit den bisher nicht ausgelieferten Einträgen und darüber einen leeren Abschnitt „Noch nicht ausgeliefert“
- [ ] #5 Im Emulator ist die Release-APK als Update über Version 1.2 installiert: Lernstand bleibt erhalten, „Über die App“ zeigt 1.3 und die erwartete Lexikon-Version, eine Sitzung läuft durch
- [ ] #6 Signatur mit apksigner verify geprüft; als einzige Berechtigung der App die Internet-Berechtigung (aapt dump permissions)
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
1. Worktree sg-90-release-1-3 anlegen, local.properties mitkopieren
2. Prüfliste doc-10 A4 (D1–D5) seit v1.2 anwenden, Ergebnisse in die Notizen
3. Lexikon: Version 5 aus SG-87 prüfen (Schema 4, lexicon_info), kein neuer Bau
4. versionCode 4, versionName 1.3 in app/build.gradle.kts
5. CHANGELOG.md: Abschnitt 1.3 (Build 4) mit Datum, darüber leerer Abschnitt
6. Release-APK bauen, im Emulator als Update über sprachgarten-1.2.apk installieren, Lernstand, Über die App, Sitzung prüfen; apksigner verify, aapt dump permissions
7. Build, Tests, spotlessCheck, lint; Task abschließen, Review projektmanager, PR (kein low-risk)
8. Nach dem Merge: SG-91 (Tag v1.3, Ablage, Installation), danach SG-82 (Key auf dem Gerät)
<!-- SECTION:PLAN:END -->
