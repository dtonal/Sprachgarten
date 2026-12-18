---
id: SG-62
title: Sichtbarkeit der Sätze nach Grammatik-Einheiten und Wortleiter anpassen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-18T07:04:32Z'
updated_date: '2026-12-18T16:37:48Z'
labels:
  - lernlogik
milestone: m-2
dependencies:
  - SG-61
documentation:
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
priority: high
type: feature
ordinal: 46100
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Nach doc-11 G11.2 und G11.4: Die App zeigt nur Sätze, deren Einheiten freigeschaltet sind. Lückensatz der Wortleiter nur aus sichtbaren Sätzen, Ersatzübung aus Stufe 3 bewertet wie Stufe 4, wenn kein Satz sichtbar ist. Verben enden auf der Wortleiter bei Stufe 3 außer mit Infinitiv-Satz. Bewertung OTHER_FORM_OF_WORD im Lückensatz der Wortleiter (G14.4).

Grundvorrat (SG-66, doc-11 G10.3, G11.2): In den Übungen und im Check einer Einheit gilt für ihre eigenen Sätze je Einheit auch der Grundvorrat (es.verb.ser, es.praes.ar) als freigeschaltet. Für andere Sätze gilt die Ausnahme nicht. Der Grundvorrat steht bisher nur im Katalog des Werkzeugs (Feld coreUnits), nicht in der Lexikon-DB. Zu entscheiden ist, wie die App ihn erfährt, z. B. über eine Spalte oder Tabelle in der Lexikon-DB (Schema-Änderung, Bautool und Testlexikon im selben PR) oder über das Sprachmodul.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Die Sichtbarkeitsregel ist zentral umgesetzt und mit Unit-Tests abgedeckt (auch unbekannte Einheiten-IDs)
- [ ] #2 Ersatzübung und Endstufe der Verben sind umgesetzt und getestet; im Emulator geprüft
- [ ] #3 Nach einem Update mit dem neuen Lexikon ist ohne freigeschaltete Einheit kein Satz sichtbar, Wörter auf Stufe 4 bekommen die Ersatzübung
- [ ] #4 Die Ausnahme für den Grundvorrat (doc-11 G11.2) ist umgesetzt und getestet; die App bekommt den Grundvorrat aus dem Katalog (coreUnits), nicht hart im Kern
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
1. Grundvorrat in die Lexikon-DB: Spalte `core` in `grammar_unit` (aus `coreUnits` des Katalogs), Schemaversion der Lexikon-DB erhöhen, `build_db.py` und Testlexikon im selben PR anpassen; `GrammarUnit.core` im Modell. So kommt der Grundvorrat aus dem Katalog, nicht hart aus Kern oder Sprachmodul.
2. Zentrale Sichtbarkeitsregel in `core.learner` (`SentenceVisibility`): Satz sichtbar, wenn alle Einheiten seiner Liste freigeschaltet und bekannt sind; leere Liste nur für Sprachen ohne Katalog sichtbar. Ausnahmen als Parameter: geprüfte Einheit im Check, Grundvorrat nur für eigene Sätze der geübten Einheit. Unit-Tests inkl. unbekannter Einheiten-IDs.
3. Wortleiter: `ExerciseRules` wählt Lückensätze nur aus sichtbaren Sätzen. Stufe 4 ohne sichtbaren Satz: Ersatzübung aus Stufe 3 (Recall), bewertet und protokolliert als Stufe 4; Endstufe bleibt unverändert. Endstufe der Verben (Stufe 3 außer mit Infinitiv-Satz) prüfen und testen.
4. Lückensatz: Formtabelle des Worts an `gradeGap` übergeben, damit `OTHER_FORM_OF_WORD` (G14.4) in der App greift.
5. Verdrahtung in Training: freigeschaltete Einheiten aus der Lerner-DB und Formtabellen laden, an `ExerciseBuilder` geben.
6. Prüfen: Build, Unit-Tests, spotless, lint; im Emulator mit dem Testlexikon: ohne freigeschaltete Einheit kein Satz, Wort auf Stufe 4 bekommt die Ersatzübung. CHANGELOG ergänzen.
<!-- SECTION:PLAN:END -->
