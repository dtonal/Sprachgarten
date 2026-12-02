---
id: SG-7
title: Tests, Lint und Definition of Done einrichten
status: Done
assignee:
  - '@claude'
created_date: '2026-12-01T18:43:09Z'
updated_date: '2026-12-02T18:51:34Z'
labels:
  - setup
  - qualitaet
milestone: m-0
dependencies:
  - SG-5
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: high
type: task
ordinal: 7000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Unit-Test-Setup und Lint/Formatter (z. B. ktlint oder detekt) einrichten, damit Claude Code selbst prüfen kann, ob eine Aufgabe fertig ist. Die Abhängigkeitsregel zwischen Kern und Sprachmodulen (doc-3 E5) wird automatisch geprüft. Projektweite Definition of Done in Backlog.md hinterlegen (z. B. Tests grün, Lint sauber, Task-Notizen aktualisiert, UI-Änderungen im Emulator geprüft).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 `./gradlew testDebugUnitTest` läuft grün; das Test-Setup für die Fachlogik in core (JVM-Tests, ggf. Coroutines-Test) ist eingerichtet
- [x] #2 Lint/Formatter ist eingerichtet und per Gradle-Befehl ausführbar
- [x] #3 Projektweite Definition of Done ist in Backlog.md hinterlegt, inkl. Emulator-Nachweis bei UI-Änderungen (CLAUDE.md)
- [x] #4 Die Abhängigkeitsregel aus doc-3 E5 (core kennt nur lang.api, nur di kennt lang.es/lang.sv) wird automatisch geprüft (z. B. Architektur-Test) und ein Verstoß lässt den Testlauf fehlschlagen
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Test-Setup (AC #1): JUnit 4 bleibt, kotlinx-coroutines-test als testImplementation, Template-Test ExampleUnitTest ersetzen. Befehl: ./gradlew testDebugUnitTest.
2. Formatter/Lint (AC #2): Spotless 8.12 mit ktlint 1.8 und den Compose-Regeln (io.nlopez.compose.rules) für Kotlin und *.gradle.kts. .editorconfig im Root. Befehle: ./gradlew spotlessCheck (prüft), ./gradlew spotlessApply (formatiert). Bestehender Code wird einmal formatiert. Android Lint bleibt zusätzlich.
3. Architektur-Test (AC #4): Konsist 0.18.1 als testImplementation, Test ArchitectureTest in app/src/test prüft die Imports gegen doc-3 E5 (core -> nicht lang.es/sv; lang.es/sv -> nur lang.api, core.model und eigenes Package; lang.es/sv nur aus di importiert). Quellcode-basiert, damit von Hilt/KSP erzeugter Code nicht stört. Verstoß mit Testdatei gegenprüfen, nicht committen.
4. Definition of Done (AC #3): definition_of_done in backlog/config.yml (Build, Tests, spotlessCheck, lint, Emulator-Nachweis bei UI, Task-Notizen/AC). CLAUDE.md: Befehle und DoD-Verweis ergänzen.
5. Prüfen: assembleDebug, testDebugUnitTest, spotlessCheck, lint.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-02 (Projekt-Review): AC #1 auf den Testbefehl aus der CLAUDE.md umgestellt (vorher `./gradlew test`, durch den Template-Test schon erfüllt). AC #4 ergänzt: doc-3 E5 weist die automatische Prüfung der Abhängigkeitsregel dieser Task zu.

- Entscheidung (mit dem Entwickler abgestimmt): Spotless 8.12 + ktlint 1.8 (ktlint_official, Compose-Regeln io.nlopez.compose.rules 0.6.10) statt detekt; Konsist 0.18.1 statt ArchUnit, weil quellcodebasiert und damit unabhängig von Hilt/KSP-generiertem Code.
- Bestehender Code einmal mit spotlessApply formatiert (nur Formatierung, Wildcard-Import im Instrumented-Test aufgelöst).
- ArchitectureTest gegengeprüft: temporäre Dateien mit Verstößen (core.session -> lang.es, lang.sv -> core.session, Wildcard-Import lang.es.* im Root-Package) ließen 3 von 4 Tests fehlschlagen; Dateien danach entfernt. Ein Wächter-Test stellt sicher, dass Konsist überhaupt Quellen findet.
- Grenze: Referenzen per voll qualifiziertem Namen ohne Import erkennt der Test nicht (in CLAUDE.md vermerkt).
- DoD-Defaults gelten nur für neu angelegte Tasks; bestehende Tasks behalten ihre leere DoD-Liste.
- Emulator: App nach Umformatierung installiert und gestartet, Startbildschirm unverändert.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Test-, Lint- und DoD-Grundlage eingerichtet:
- Tests: JUnit 4 plus kotlinx-coroutines-test 1.11; Template-Unit-Test durch ArchitectureTest ersetzt. `./gradlew testDebugUnitTest` grün (4 Tests).
- Formatter/Stil: Spotless mit ktlint und Compose-Regeln für alle *.kt und *.gradle.kts, Regeln in `.editorconfig`. `./gradlew spotlessCheck` prüft, `./gradlew spotlessApply` korrigiert. Android Lint bleibt zusätzlich.
- Abhängigkeitsregel doc-3 E5: Konsist-Test prüft Imports (core nicht -> lang.es/sv; lang.es/sv nur -> lang.api, core.model, eigenes Package; nur di -> lang.es/sv). Verstoß per Probe-Dateien nachgewiesen.
- Definition of Done als `definition_of_done` in backlog/config.yml (Build, Tests, spotlessCheck + lint, Emulator-Nachweis bei UI, AC/Notizen, keine privaten Daten).
- CLAUDE.md: neue Befehle, DoD-Verweis, Architektur-Test und Stilkonventionen.
Geprüft: assembleDebug, testDebugUnitTest, spotlessCheck, lint grün; App im Emulator gestartet.
<!-- SECTION:FINAL_SUMMARY:END -->
