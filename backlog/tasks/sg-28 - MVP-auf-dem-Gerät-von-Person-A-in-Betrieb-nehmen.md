---
id: SG-28
title: MVP auf dem Gerät von Person A in Betrieb nehmen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-02T18:38:09Z'
updated_date: '2026-12-06T13:15:48Z'
labels:
  - release
milestone: m-1
dependencies:
  - SG-10
  - SG-26
  - SG-27
  - SG-32
  - SG-42
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: high
type: task
ordinal: 29000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Das MVP ist erst erreicht, wenn Person A auf dem eigenen Gerät damit lernt. Das MVP enthält nur Spanisch (doc-2 Abschnitt 7); das Gerät von Person B folgt mit Schwedisch (SG-33). Die App wird ohne Play Store als signierte Release-APK von Hand installiert (doc-2, SG-3). Die APK enthält das Lexikon und wird deshalb nirgends veröffentlicht, weder als GitHub-Release noch als Actions-Artefakt (doc-3 E19).

Zwei Zusagen aus der Architektur lassen sich erst mit echten Geräten belegen: Der Lernfortschritt übersteht ein App-Update, auch mit einer neuen Lexikon-Version (E7), und die App funktioniert vollständig offline (E18). Die Rückmeldungen der ersten Nutzung sind die Grundlage, um die Regeln aus SG-11 und SG-18 nachzujustieren.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Eine signierte Release-APK mit dem echten Lexikon (SG-10) ist lokal gebaut und nicht veröffentlicht
- [ ] #2 Die APK ist auf dem Gerät von Person A installiert, und eine vollständige Sitzung wurde ohne Netzverbindung durchlaufen
- [ ] #3 Ein Update über die installierte App mit geänderter Lexikon-Version ist getestet: Der Lernstand bleibt erhalten
- [ ] #4 Das Manifest der Release-APK enthält keine Internet-Berechtigung
- [ ] #5 Die Rückmeldungen von Person A nach der ersten Nutzungswoche sind als Folge-Tasks erfasst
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
1. Release-APK (versionCode 1) mit echtem Lexikon bauen, Signatur mit apksigner und Berechtigungen mit aapt prüfen
2. Update-Test im Emulator: Lernstand anlegen, APK mit versionCode 2 und neuer Lexikon-Version darüber installieren, Lernstand prüfen
3. APK v1 per adb auf das Gerät von Person A installieren, vollständige Sitzung im Flugmodus durchlaufen
4. Update auf dem Gerät mit APK v2 wiederholen
5. Nach der ersten Nutzungswoche Rückmeldungen als Folge-Tasks auf main anlegen, Task abschließen
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-03 (Projekt-Review nach Abschluss m-0): Abhängigkeit zu SG-32 ergänzt. Die Lizenzen der Lexikon-Quellen verlangen eine Quellenangabe, sobald die APK auf die Geräte kommt (doc-6 Q5).

2026-12-03 (aus SG-10.4, doc-2 Abschnitt 7): Das MVP enthält nur Spanisch, Schwedisch folgt nach dem MVP mit SG-33. Task darauf angepasst.

2026-12-05: Abhängigkeit zu SG-42 ergänzt. Die App soll schon bei der Inbetriebnahme im Garten-Stil gestaltet sein.
<!-- SECTION:NOTES:END -->
