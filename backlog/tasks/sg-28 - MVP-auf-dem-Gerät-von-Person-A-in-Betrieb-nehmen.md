---
id: SG-28
title: MVP auf dem Gerät von Person A in Betrieb nehmen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T18:38:09Z'
updated_date: '2026-12-17T06:42:16Z'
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
- [x] #1 Eine signierte Release-APK mit dem echten Lexikon (SG-10) ist lokal gebaut und nicht veröffentlicht
- [x] #2 Die APK ist auf dem Gerät von Person A installiert, und eine vollständige Sitzung wurde ohne Netzverbindung durchlaufen
- [x] #3 Ein Update über die installierte App mit geänderter Lexikon-Version ist getestet: Der Lernstand bleibt erhalten
- [x] #4 Das Manifest der Release-APK enthält keine Internet-Berechtigung
- [x] #5 Die Rückmeldungen von Person A nach der ersten Nutzungswoche sind als Folge-Tasks erfasst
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

2026-12-06 Inbetriebnahme:
- Release-APK v1 (versionCode 1) lokal mit `assembleRelease` und dem echten Lexikon (Lexikon-Version 1, 349 Einträge) gebaut. `apksigner verify` bestätigt die Signatur. Die APK liegt nur lokal und ist nicht veröffentlicht.
- `aapt dump permissions`: Die Release-APK fordert keine Internet-Berechtigung an, nur die von AndroidX erzeugte interne `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. Auf dem Gerät listet `dumpsys package` keine angeforderten Berechtigungen.
- APK v1 per adb auf dem Gerät von Person A installiert. Im Flugmodus eine vollständige Sitzung durchlaufen, danach 3 Wörter im Training.
- Update-Test: Lexikon mit `build_db.py --version 2` neu gebaut (gleicher Inhalt, neue Version), `versionCode` 2 / `versionName` 1.1, APK v2 per `adb install -r` über die installierte App installiert. Danach weiterhin 3 Wörter im Training, der Lernstand bleibt also erhalten. Der Emulator-Vorabtest entfiel, getestet wurde direkt auf dem Gerät.
- `versionCode` 2 bleibt im Repo, weil diese Version auf dem Gerät läuft. Jede weitere APK für die Geräte braucht einen höheren `versionCode`.
- Lexikon-Sicherung nach dem Neubau aktualisiert (Archiv vom 2026-12-06, in Drive nur für den Besitzer freigegeben).
- Offen: AK 5, Rückmeldungen von Person A nach der ersten Nutzungswoche.

2026-12-17 Rückmeldungen nach der ersten Nutzungswoche (AK 5), als Folge-Tasks auf main erfasst:
- Verben: Der Lückensatz verlangt Konjugationen, die die App nie eingeführt hat. Folge-Tasks SG-46 (Grundform als Hinweis im Lückensatz), SG-47 (Verb-Lückensätze des Startpakets auf Präsens und Infinitiv beschränken), SG-48 (Spike: Konjugation als eigene Lerneinheiten, m-2, vor SG-41). SG-34 und SG-41 hängen jetzt von SG-48 ab.
- Zusammenfassung am Ende der Sitzung: SG-49.
- Übersicht der schon bekannten Wörter: SG-50.
- Hörübungen überspringen, wenn man gerade nicht hören kann: SG-51.
- Sonst keine negativen Auffälligkeiten.
- Das Antwortprotokoll auf dem Gerät wurde nicht ausgewertet: Die Release-APK ist nicht debuggable, und die App hat keinen Export. Ein Export wurde nicht als Folge-Task angelegt, weil der Entwickler ihn nicht verlangt hat.

DoD 4 entfällt: Der Task ändert keine UI, nur versionCode und versionName in app/build.gradle.kts.
Prüfungen nach dem Rebase auf main (17.12.2026): assembleDebug, testDebugUnitTest, spotlessCheck und lint fehlerfrei.

### Review SG-28 (Projektmanager, 2026-12-17)

Geprüft: Branch sg-28-inbetriebnahme, Stand 5854585

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | entfällt |

Belege:
- K1: Branch `sg-28-inbetriebnahme`, Commits `ae3adc9` und `5854585` mit Titel `SG-28: MVP auf dem Gerät von Person A in Betrieb nehmen`.
- K2: Alle fünf AK abgehakt, Nachweise in den Notizen vom 2026-12-06 (assembleRelease, apksigner verify, aapt dump permissions, Offline-Sitzung im Flugmodus, Update mit versionCode 2 und Lexikon-Version 2, Lernstand erhalten) und vom 2026-12-17 (Rückmeldungen als SG-46 bis SG-51). Die Abweichung vom Plan (Emulator-Vorabtest entfiel, Update direkt auf dem Gerät getestet) ist begründet und für AK 3 gleichwertig.
- K3: Alle DoD-Punkte abgehakt; DoD 4 zusätzlich als entfällt begründet (keine UI-Änderung). Keine neue Fachlogik.
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` auf 5854585: BUILD SUCCESSFUL.
- K6: Einzige Code-Änderung `app/build.gradle.kts` Zeilen 52-53 (versionCode 2, versionName 1.1); keine Abhängigkeiten oder Versionen von Bibliotheken, Manifest unverändert.
- K7: Update-Test belegt doc-3 E7, Offline-Sitzung E18, keine Veröffentlichung der APK E19.
- K8: Diff enthält nur `app/build.gradle.kts` und die Task-Datei; Merge-Basis 8d776de ist der aktuelle Stand von main, keine fremden Commits.
- K9: Status Done, Assignee @claude, Plan, Notizen und Final Summary vorhanden, Task-Datei im Diff.
- K10: SG-46 bis SG-51 liegen auf main (`git log main`: 4af8301, 8d776de). Der nicht angelegte Export des Antwortprotokolls ist in den Notizen begründet.
- K11: Keine Namen, Pfade mit Benutzernamen, Secrets oder Signierdateien im Diff; Personen nur als Person A bzw. der Entwickler.
- K12: Noch kein PR (`gh pr list --head sg-28-inbetriebnahme` leer). Wegen `app/build.gradle.kts` wäre der PR ohnehin nicht `low-risk`.
- K13: Kein Programmcode geändert, nur zwei Konstanten im Build-Skript.

Blockierend:
keine

Hinweise:
keine

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Das MVP läuft auf dem Gerät von Person A.

- Signierte Release-APK mit dem echten spanischen Lexikon lokal gebaut, nicht veröffentlicht; keine Internet-Berechtigung im Manifest.
- Installation per adb, eine vollständige Sitzung im Flugmodus durchlaufen.
- Update auf versionCode 2 mit Lexikon-Version 2 über die installierte App: Lernstand blieb erhalten (doc-3 E7).
- versionCode 2 / versionName 1.1 bleiben im Repo, weil diese Version auf dem Gerät läuft.
- Rückmeldungen der ersten Nutzungswoche als Folge-Tasks SG-46 bis SG-51 erfasst.
<!-- SECTION:FINAL_SUMMARY:END -->
