---
id: SG-64
title: >-
  Einführungskarte, Check und Übungen der Form- und Kongruenz-Einheiten in der
  Oberfläche
status: Done
assignee:
  - '@codex'
created_date: '2026-12-18T07:04:40Z'
updated_date: '2026-12-21T18:41:16Z'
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
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Einführungskarten mit Vorlesefunktion, Vorwissenscheck und Übungen für Form, Kontrast und Kongruenz sind im Training integriert. Der Lernstand bleibt je Einheit getrennt. Regeln sind aus der Übung, dem Feedback und über die Grammatikübersicht erreichbar. Die Zusammenfassung zeigt neue und bereits bekannte Einheiten sowie Übungsbedarf.
<!-- SECTION:FINAL_SUMMARY:END -->
