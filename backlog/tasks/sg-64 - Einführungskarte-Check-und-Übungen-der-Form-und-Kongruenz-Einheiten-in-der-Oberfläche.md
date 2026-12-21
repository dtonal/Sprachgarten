---
id: SG-64
title: >-
  Einführungskarte, Check und Übungen der Form- und Kongruenz-Einheiten in der
  Oberfläche
status: Done
assignee:
  - '@codex'
created_date: '2026-12-18T07:04:40Z'
updated_date: '2026-12-21T18:47:15Z'
labels:
  - lernlogik
  - ui
milestone: m-2
dependencies:
  - SG-63
  - SG-60
documentation:
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
priority: high
type: feature
ordinal: 46300
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Oberfläche nach doc-11 G9 und G10 für die Leitern Form, Kontrast und Kongruenz: Einführungskarte mit Verstanden, üben und Kenne ich schon, Check, Auswahl einer Form, Form tippen, Lücke im Satz mit Grundform als Hinweis, Regel ansehen, Übersicht der freigeschalteten Einheiten, Anzeige der Zellen über das Sprachmodul. Texte über strings.xml.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Einführungskarte und Check funktionieren nach doc-11 G10.1 und G10.2
- [x] #2 Die Übungen der Leitern Form, Kontrast und Kongruenz funktionieren nach doc-11 G9.1, die Zellen zeigt das Sprachmodul an
- [x] #3 Die Karte lässt sich nach der Freischaltung wieder öffnen (Übung, nach falscher Antwort, Übersicht)
- [x] #4 Im Emulator mit dem echten Lexikon geprüft, Screenshots als Nachweis; CHANGELOG ergänzt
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
1. TrainingSession und UnitAnswerRecorder für Form, Kontrast und Kongruenz an die Trainingsansicht und Zusammenfassung anbinden. Satzbau bleibt SG-65. 2. Einführungskarte, beide Einstiege und Check nach G10 umsetzen und Freischaltungen über onIntroduction melden. 3. Formauswahl, Tippen und Satzlücken nach G9 mit Zellanzeigen des Sprachmoduls und Texten aus strings.xml ergänzen. Regel aus Übung, Fehleransicht und Übersicht erneut öffnen. 4. Übergänge und Worttraining mit Tests absichern, Gradle-Prüfungen ausführen, im Emulator mit echtem Lexikon prüfen, Screenshots unter captures/sg-64 sichern und CHANGELOG ergänzen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
SG-64 verbindet die drei unterstützten Leitern mit der gemeinsamen Sitzung und dem Antwortprotokoll. Satzbau folgt in SG-65. Der Planer berücksichtigt den ganzen Katalog für die Sichtbarkeit, bietet aber nur unterstützte Leitern an. Bei frischem Lernstand setzt der Einstieg für die ersten spanischen Verben die Satzbau-Basiseinheit voraus. Die Vorbedingungen aus SG-63 bleiben erhalten. Bei den Kontrastformen zweier Verben zeigt die Lücke beide Grundformen in stabiler Reihenfolge. Die lokale private Asset-Datei enthielt noch keine Einheiten. Aus den freigegebenen privaten Quelldaten wurde mit dem Lexikon-Werkzeug eine separate Testkopie mit 50 Einheiten gebaut. Prüfung auf Pixel_8_API_35 mit eigener Debug-Paketkennung und isoliertem Testlernstand. Mit freigeschaltetem Aussagesatz und bekannten Wörtern wurden die Karte, alle drei Check-Stufen für ser, reguläre Einführung, Fehler und Regel bei estar, Sitzungsabschluss und Übersicht geprüft. Das Protokoll enthält drei Check-Antworten und den ersten Kontakt für estar. Mit vorbereitetem Fortschritt wurden zusätzlich Kongruenz und Zeitkontrast jeweils als Auswahl und Eingabe geprüft. Lokale Screenshots in captures/sg-64, insbesondere 02 bis 16, 17 bis 22 und 24 bis 25. Die private Ablage blieb unverändert.

assembleDebug, testDebugUnitTest (493 Tests), spotlessCheck und lint erfolgreich, 12 Lint-Warnungen außerhalb des Diffs. Beide Hook-Suiten (5 und 7 Tests) und 201 Lexikon-Tests erfolgreich. Die Prüfung deckt auch die abgebrochene Kenntnisprüfung, fehlenden Stoff und die Trennung von Wort- und Einheitenfortschritt ab. Kein low-risk wegen CHANGELOG.md.

### Review SG-64 (Projektmanager, 2026-12-21)

Geprüft: sg-64-grammatik-ui, Stand d5add84

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | blockiert |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | Hinweis |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | blockiert |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | blockiert |

Blockierend:
- K2, K7, K13: `UnitExercises.kt` setzt `lemmaHint` standardmäßig auf das Lemma und bei eigenen Sätzen erneut auf `form.entry?.lemma`. `GrammarScreen.kt` zeigt den Hinweis bei jeder getippten Satzlücke. Bei „Juan es un chico muy [[alto]].“ mit dem Lemma „alto“ steht die Lösung im Hinweis. Das verletzt AC 2 und doc-11 G9.1 in Verbindung mit doc-4 R8.1. Die normalisierten akzeptierten Formen einschließlich weiterer Lösungen müssen gegen Lemma und Alternativen geprüft werden. Dafür die bestehende Regel `ExerciseRules.gapHint` gemeinsam nutzen oder verallgemeinern.
- K2, K13: `UnitExercises.select` ordnet einer markierten Form über `forms.firstOrNull` die erste textgleiche Zelle zu. Bei genusgleichen Adjektiven kann dadurch die falsche Zelle in die Wortgruppe und das Antwortprotokoll gelangen. Beim vom Hauptagenten gemeldeten Emulatorfall „madre es muy _____“ mit „joven“ erscheint „männlich“. `GrammarScreen.kt` zeigt `state.cell` bei jeder Wortgruppe an. Für mehrdeutige Zuordnungen die Zelle verlässlich bestimmen oder auf eine eindeutige Aufgabe ausweichen. Eine willkürliche Zelle darf auch im Antwortprotokoll nicht als gesichert gelten.

Hinweise:
- K5: `UnitExercisesTest.kt` deckt Kongruenz, Kontrast, Sichtbarkeit und Rückfall auf niedrigere Stufen ab. Regressionstests für genusgleiche Formen und verräterische Grundformhinweise einschließlich weiterer akzeptierter Formen ergänzen.
- K4: Der vorgelegte Lauf in `build/verified.log` ist erfolgreich. 493 JVM-Tests, Spotless und Lint sind grün, die zwölf Lint-Warnungen betreffen unveränderte Dateien. Die Emulatorprüfung mit echtem Lexikon und vorbereitetem Lernstand ist unter `captures/sg-64` belegt.
- K8, K10, K12: Der einzige Commit seit `658cc7b` gehört zu SG-64. Der Einstieg über die Satzbau-Basiseinheit bleibt wie dokumentiert bei SG-65. Noch kein PR. `CHANGELOG.md` schließt das Label `low-risk` aus.

REVIEW-ERGEBNIS: BLOCKIERT

Nachbesserung zum ersten Review. Die gemeinsame Regel aus R8.1 prüft die normalisierten Lösungen einschließlich weiterer Formen gegen Lemma und Alternativen. Bei einer verräterischen Wortgruppe dient die deutsche Bedeutung als Hilfe. Gleichlautende Kongruenzformen erhalten bei mehrdeutiger Zuordnung keine Zellangabe. Zwei Regressionstests ergänzt. Erneut auf Pixel 8 API 35 mit echtem Lexikon geprüft (27-joven und 28-joven-antwort). Der Hinweis lautet jung, die Antwort joven zählt als richtig und expected_cell bleibt im Protokoll leer. Alle vier Gradle-Prüfungen erfolgreich (495 JVM-Tests, keine Fehler, 12 bestehende Lint-Warnungen).

### Review SG-64 (Projektmanager, 2026-12-21)

Geprüft: sg-64-grammatik-ui, Stand 43c3e09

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
| K13 Code-Qualität und Korrektheit (nur lokal) | ok |

Blockierend:

keine

Hinweise:
- K2, K5, K7, K13: Beide Blocker des ersten Reviews sind behoben. Die gemeinsame Funktion `LexiconEntry.gapHint` prüft normalisierte akzeptierte Antworten einschließlich Alternativen. `UnitExercises.select` fasst gleichlautende Kongruenzformen zusammen und lässt die erwartete Zelle bei Mehrdeutigkeit leer. Die Wortgruppe erhält bei einem verräterischen Hinweis die deutsche Bedeutung. Beide Fälle sind in `UnitExercisesTest.kt` mit Regressionstests abgesichert.
- K3, K4: `build/review.log` belegt den erfolgreichen Gradle-Lauf mit Build, JVM-Tests, Spotless und Lint. 495 JVM-Tests sind grün. Die zwölf bestehenden Lint-Warnungen betreffen unveränderte Dateien. Die erneute Emulatorprüfung mit echtem Lexikon ist unter `captures/sg-64/27-joven.png` und `28-joven-antwort.png` dokumentiert. Laut Prüfprotokoll zählt „joven“ als richtig und `expected_cell` bleibt leer.
- K8, K10, K11, K12: Beide Commits seit `658cc7b` gehören zu SG-64. Der Worktree ist sauber. Satzbau bleibt bei SG-65. Der Diff enthält keine privaten Lexikondaten oder Screenshots. Noch kein PR. `CHANGELOG.md` schließt das Label `low-risk` aus.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Einführungskarten mit Vorlesefunktion, Vorwissenscheck und Übungen für Form, Kontrast und Kongruenz sind im Training integriert. Der Lernstand bleibt je Einheit getrennt. Regeln sind aus der Übung, dem Feedback und über die Grammatikübersicht erreichbar. Die Zusammenfassung zeigt neue und bereits bekannte Einheiten sowie Übungsbedarf.
<!-- SECTION:FINAL_SUMMARY:END -->
