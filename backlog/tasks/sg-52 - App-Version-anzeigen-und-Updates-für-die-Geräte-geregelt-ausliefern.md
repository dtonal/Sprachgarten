---
id: SG-52
title: App-Version anzeigen und Updates für die Geräte geregelt ausliefern
status: Done
assignee:
  - '@claude'
created_date: '2026-12-17T08:10:28Z'
updated_date: '2026-12-17T08:23:39Z'
labels:
  - release
  - ui
  - daten
milestone: m-1
dependencies: []
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: medium
type: enhancement
ordinal: 51000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Rückfrage des Entwicklers nach SG-46: Auf den Geräten ist nicht erkennbar, welche App-Version läuft und was sich seit der letzten geändert hat. versionCode 2 / versionName 1.1 wurden einmal in SG-28 von Hand gesetzt; seitdem hat kein Task sie erhöht, die App zeigt keine Version an und es gibt keinen Änderungsverlauf.

Ziel: Jede APK, die auf ein Gerät geht, hat eine eindeutige, sichtbare Version und einen kurzen Eintrag, was sich geändert hat. Vor jeder Auslieferung wird geprüft, ob die Änderung mit dem vorhandenen Datenstand auf dem Gerät verträglich ist oder ob etwas migriert werden muss.

Zu prüfen ist dabei mindestens:
- Lerner-DB: Schemaänderung nur mit echter Room-Migration und Migrationstest (doc-3, nie destruktiv).
- Lexikon: Wird die Lexikon-DB ersetzt, bleiben alle Eintrags-IDs mit Lernstand gültig oder sind als veraltet mit Nachfolger geführt (deprecated_entry); sonst verwaister Lernstand.
- Lernregeln: Ändert eine neue rulesVersion die Bedeutung gespeicherter Werte (z. B. Endstufe oder maxStage für Verben nach SG-48), wird festgelegt, wie vorhandener Lernstand behandelt wird.
- Sonstige gespeicherte Einstellungen, falls vorhanden.

Wo die Version angezeigt wird (z. B. Startbildschirm oder Quellen und Lizenzen) und ob der Änderungsverlauf in der App, als CHANGELOG.md oder beides geführt wird, entscheidet der Task.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Die App zeigt App-Version (versionName und versionCode) und Lexikon-Version an; die Texte stehen in strings.xml
- [x] #2 Es gibt einen Änderungsverlauf je ausgelieferter Version, in dem auf dem Gerät spürbare Änderungen verständlich beschrieben sind
- [x] #3 Ein dokumentierter Ablauf für eine neue Geräte-APK legt fest: versionCode und versionName erhöhen, Änderungsverlauf ergänzen, Release-Build signiert bauen und installieren
- [x] #4 Der Ablauf enthält eine Prüfliste zur Verträglichkeit mit dem Datenstand: Schema der Lerner-DB mit Migration und Migrationstest, Stabilität der Eintrags-IDs bei neuem Lexikon, Auswirkung einer neuen rulesVersion auf gespeicherten Lernstand
- [x] #5 Die Prüfliste ist einmal auf die Änderungen seit versionCode 2 angewendet und das Ergebnis in den Notizen festgehalten
- [x] #6 Eine automatische Prüfung (Test oder Build-Schritt) schlägt fehl, wenn eine Eintrags-ID des bisherigen Lexikons im neuen weder vorkommt noch als veraltet geführt ist, oder es ist begründet, warum sie entfällt
- [x] #7 Im Emulator ist die Versionsanzeige geprüft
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
1. Versionsanzeige: Abschnitt 'Über die App' oben im Bildschirm Quellen und Lizenzen (versionName, versionCode, Lexikon-Version), Texte in strings.xml, Version über PackageManager in core.data
2. Änderungsverlauf als CHANGELOG.md im Repo, Einträge für 1.0, 1.1 und 1.2 in verständlicher Sprache
3. Ablauf für eine neue Geräte-APK mit Prüfliste zur Datenverträglichkeit als Dokument unter backlog/docs/workflow/, Verweis in CLAUDE.md
4. Automatische ID-Prüfung: Regel P2 in build_db.py prüft gegen die vorige Lexikon-Datei; zusätzlich Option, gegen die ausgelieferte Lexikon-Datei zu prüfen, mit Tests
5. versionCode 3 / versionName 1.2, Prüfliste auf Änderungen seit versionCode 2 anwenden, Ergebnis in Notizen
6. Build, Tests, Lint, Emulator
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-17 Umsetzung:
- Entscheidung Anzeige: Die Version steht oben im bisherigen Bildschirm „Quellen und Lizenzen“, der jetzt „Über die App“ heißt; der Knopf auf dem Startbildschirm heißt „Version, Quellen und Lizenzen“. Angezeigt werden „App: Version <versionName> (Build <versionCode>)“ und „Wortschatz: Version <n>“. Die App-Version liest `PackageAppVersionRepository` (core.data.app) über den PackageManager, kein BuildConfig nötig.
- Entscheidung Änderungsverlauf: nur `CHANGELOG.md` im Wurzelordner, nicht zusätzlich in der App. Die App zeigt die Version, der Entwickler sagt Person A bzw. Person B anhand des Abschnitts, was neu ist. Eine Liste in der App müsste parallel zu CHANGELOG.md in strings.xml gepflegt werden. Abschnitte für 1.0 und 1.1 nachgetragen, dazu „Noch nicht ausgeliefert“ mit SG-46 und SG-52.
- Entscheidung Version: Dieser Task erhöht `versionCode`/`versionName` nicht. Nur der Task einer Auslieferung erhöht sie (doc-10 A1), damit im Repo nie eine Version steht, die auf keinem Gerät läuft. Die nächste Auslieferung (1.2, Build 3) ist ein eigener Task.
- Ablauf und Prüfliste: doc-10 (backlog/docs/workflow) mit Versionsregeln (A2), Änderungsverlauf (A3), Prüfliste D1 bis D5 (A4) und Ablauf (A5); Verweis in CLAUDE.md.
- AK 6: Die automatische Prüfung gab es schon als Regel P2 in build_db.py (Bau bricht ab, wenn eine ID der vorigen Lexikon-Datei fehlt oder eine veraltete wieder aktiv wird). Dabei eine Lücke gefunden und geschlossen: Ein Eintrag, der in der vorigen App-Datei aktiv war und jetzt `raw` ist, galt als vorhanden, fiele aber aus der App. P2 meldet das jetzt als Fehler, mit Test in test_database.py. doc-7 F8 und tools/lexicon/README.md angepasst. Das echte Lexikon (Version 2, 350 IDs, 1 veraltet) besteht die verschärfte Prüfung (nur geprüft, nichts geschrieben).
- Eine Prüfung gegen eine eigens abgelegte ausgelieferte Lexikon-Datei entfällt: P2 prüft jeden Bau gegen den vorigen an derselben Stelle, so gilt die Regel über alle Versionen hinweg. doc-10 D2 verlangt, die vorige Datei nie von Hand zu löschen bzw. sie aus der Sicherung zurückzuholen.

2026-12-17 Prüfliste doc-10 A4 auf die Änderungen seit versionCode 2 (9abb2e8) angewendet (AK 5). Änderungen: SG-46 und SG-52.
- D1 Lerner-DB: keine Änderung unter app/schemas (Lerner-DB weiter Version 1), kein Code unter core/data außer der neuen Versionsabfrage. Keine Migration nötig.
- D2 Lexikon: kein neues Lexikon, die private Datei ist weiter Version 2 vom 06.12.2026. Lexikon-Schema unverändert. Entfällt für diese Auslieferung.
- D3 Lernregeln: rulesVersion 1 → 2 durch SG-46 (Grundform als Hinweis im Lückensatz, doc-4 R8.1). Es ändert sich nur die Anzeige vor der Antwort; Stufen, FSRS-Werte und Bewertung bleiben gleich, gespeicherter Lernstand behält seine Bedeutung. Das Antwortprotokoll trennt alte und neue Antworten über rulesVersion. core/srs unverändert. Keine Behandlung des Lernstands nötig.
- D4 Sonstige Daten: keine SharedPreferences oder DataStore, die Sitzungsdauer wird nicht gespeichert. Sicherungsregeln unverändert.
- D5 Signatur: unverändert derselbe Release-Schlüssel; Update per adb install -r.
- Ergebnis: Die nächste Auslieferung (1.2, Build 3) ist mit dem Datenstand auf dem Gerät von Person A verträglich.

Prüfungen: assembleDebug, testDebugUnitTest, spotlessCheck, lint fehlerfrei; Lexikon-Tests (77) grün mit der venv aus tools/lexicon/README.md. Emulator (Pixel_8_API_35, Debug-APK mit echtem Lexikon): Startbildschirm zeigt „Version, Quellen und Lizenzen“, „Über die App“ zeigt „App: Version 1.1 (Build 2)“ und „Wortschatz: Version 2“, Screenshots lokal im Scratchpad.

### Review SG-52 (Projektmanager, 2026-12-17)

Geprüft: Branch sg-52-app-version, Stand cb7a426

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | Hinweis |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- keine

Hinweise:
- K4: `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL. Die Lexikon-Tests (`python -m unittest discover -s tools/lexicon`) konnte der Reviewer nicht aussagekräftig ausführen: Der erlaubte System-Python hat kein jsonschema (ModuleNotFoundError in validate.py:29), der Aufruf über die venv wird vom Bash-Wächter blockiert. Grundlage für tools/ sind damit nur die Notiz der Umsetzung (77 Tests grün mit venv) und später der CI-Check des PRs; vor dem Merge `gh pr checks` ansehen.
- K10: Die Notizen nennen die nächste Auslieferung (1.2, Build 3) als eigenen Task, im Branch-Stand findet `backlog search Auslieferung` aber keinen solchen Task. Kein Teil eines Akzeptanzkriteriums, daher nur Hinweis; bei Bedarf auf main anlegen.
- K13: PackageAppVersionRepository.appVersion() (core/data/app/AppVersion.kt:29) ist nicht suspend und ruft getPackageInfo im viewModelScope auf dem Main-Thread auf (LicensesViewModel.kt, init). Das ist ein kurzer Binder-Aufruf, kein Datenbank- oder Dateizugriff, also kein Befund nach K13-B; Performance-Hinweis ohne Entscheidungsbedarf. Außerdem ist getPackageInfo(String, Int) seit API 33 veraltet; bei minSdk 35 wäre die Variante mit PackageInfoFlags.of(0) möglich. Die Erweiterung von P2 in tools/lexicon/lexicon_tools/database.py:213 ist korrekt: previous.ids enthält nur Einträge der vorigen App-Datei (aktiv oder veraltet), raw-Einträge der vorigen Datei sind dort nicht enthalten und lösen den Fehler daher nicht aus; der neue Test in test_database.py:244 deckt den Fall ab.

Anmerkungen ohne Befund: Plan-Schritt 5 (versionCode 3) ist bewusst nicht umgesetzt und in den Notizen begründet (doc-10 A1). doc-7 F8 P2 ist im selben Branch angepasst und im Status-Kopf vermerkt. Der in doc-10 A4 genannte Commit 9abb2e8 ist der Merge von SG-28. Die PR-Einstufung (nicht low-risk wegen CLAUDE.md und CHANGELOG.md) ist nach doc-5 K12 richtig.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die App zeigt im Bildschirm „Über die App“ (vorher „Quellen und Lizenzen“) die App-Version mit versionName und versionCode sowie die Lexikon-Version. CHANGELOG.md führt den Änderungsverlauf je ausgelieferter Version, mit 1.0, 1.1 und den noch nicht ausgelieferten Änderungen. doc-10 legt den Ablauf einer Auslieferung fest: Versionsregeln, Änderungsverlauf, Prüfliste D1 bis D5 zur Verträglichkeit mit dem Datenstand, Release-Build, Update-Test, Tag und Installation. Die Regel P2 im Lexikon-Bau erkennt jetzt auch Einträge, die von enriched auf raw zurückfallen. Die Prüfliste ist auf SG-46 angewendet: verträglich, keine Migration nötig. Die Version selbst erhöht erst der Task der nächsten Auslieferung.
<!-- SECTION:FINAL_SUMMARY:END -->
