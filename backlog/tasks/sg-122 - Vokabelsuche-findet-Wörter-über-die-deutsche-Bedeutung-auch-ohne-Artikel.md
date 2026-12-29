---
id: SG-122
title: Vokabelsuche findet Wörter über die deutsche Bedeutung auch ohne Artikel
status: Done
assignee:
  - '@claude'
created_date: '2026-12-29T06:19:34Z'
updated_date: '2026-12-29T07:06:02Z'
labels: []
dependencies: []
priority: high
type: bug
ordinal: 121000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Rückmeldung aus der Nutzung (Person A): Die Suche nach „casa“ findet den Eintrag, die Suche nach „Haus“ findet ihn nicht. Ursache: Deutsche Bedeutungen von Substantiven stehen im Lexikon und bei eigenen Wörtern mit Artikel („das Haus“, „das Zuhause“), die Suche vergleicht aber nur exakt oder über den Wortanfang. „Haus“ ist kein Anfang von „das Haus“. Wer auf Deutsch sucht, tippt in der Regel kein Artikel ein und hält das Wort dann für fehlend; das führt auch zu unnötigen KI-Anfragen und doppelten eigenen Wörtern (siehe Folge-Task zur Prüfung vor der KI-Anfrage).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Die Suche nach „Haus“ findet „casa“ (Bedeutung „das Haus“), ebenso Teileingaben wie „Hau“
- [x] #2 Die Suche mit Artikel („das Haus“) findet den Eintrag weiterhin
- [x] #3 Der deutsche Artikel (der, die, das) wird nur am Anfang einer Bedeutung ignoriert, spanische Grundformen und Artikel bleiben unverändert durchsuchbar
- [x] #4 Treffer ohne Artikel werden nicht schlechter einsortiert als vergleichbare Treffer mit Artikel
- [x] #5 Unit-Tests decken Suche mit und ohne Artikel, Groß-/Kleinschreibung und Teileingabe ab
- [x] #6 Im Emulator geprüft (Screenshot unter captures/), CHANGELOG.md ergänzt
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
1. `core/model/VocabularySearch.kt`: Bedeutungen bekommen neben dem vollständigen Vergleichsschlüssel eine zweite Variante ohne führenden deutschen Artikel (`der`, `die`, `das` gefolgt von Leerzeichen und weiterem Text). Spanische Grundform, Artikel-Varianten, Alternativen und Formen bleiben unverändert. Der angezeigte Treffertext bleibt die gespeicherte Bedeutung („das Haus“).
2. Rangfolge: Ein ganzer Treffer auf die Variante ohne Artikel zählt wie ein ganzer Treffer mit Artikel (Rang 0 bzw. 1 bei Akzentfaltung), ein Anfangstreffer wie ein Anfangstreffer (Rang 2 bzw. 3). So landet „Haus“ → „das Haus“ nicht hinter Präfix-Treffern.
3. Unit-Tests in `VocabularySearchTest`: „Haus“, „haus“, „Hau“, „das Haus“, „DAS hau“ finden „casa“; „Haus“ als ganzer Treffer vor einem Präfix-Treffer wie „das Haustier“; Artikel nur bei Bedeutungen und nur am Anfang ignoriert (Bedeutung „das“ allein bleibt, spanische Grundform „la casa“/„casa“ wie bisher); „die“ allein findet nicht jedes feminine Wort als ganzer Treffer.
4. Emulator: Suche nach „Haus“ zeigt „casa“, Screenshot unter `captures/sg-122/`.
5. CHANGELOG.md unter „Noch nicht ausgeliefert“.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung: Bedeutungen sind in SearchTerm mit dem Merker german angelegt und haben eine zweite Vergleichsvariante ohne führenden Artikel (Regex ^(der|die|das) gefolgt von Nicht-Leerzeichen). Rang ist das Minimum über beide Varianten, daher zählt „Haus“ zu „das Haus“ als ganzer Treffer (Rang 0) und steht vor Präfix-Treffern wie „das Haustier“. Angezeigt wird weiter die gespeicherte Bedeutung mit Artikel. Spanische Texte (Grundform, Artikel-Varianten, Alternativen, Formen) bekommen keine Variante. Die Akzentfaltung ist unverändert (nur á é í ó ú).

Prüfung: assembleDebug, testDebugUnitTest (inkl. drei neuer Tests in VocabularySearchTest), spotlessCheck und lint grün.

Emulator (Pixel_8_API_35, Debug-Build mit echtem Lexikon): „Haus“ und „Hau“ zeigen „casa“ mit „Treffer für „das Haus““ (captures/sg-122/02-suche-haus.png, 03-suche-hau.png). Vorher lag im Emulator der Release-Build 1.5 aus SG-119; er wurde nach Freigabe durch den Entwickler deinstalliert.

### Review SG-122 (Projektmanager, 2026-12-29)

Geprüft: Branch sg-122-suche-ohne-artikel, Stand 8a499b5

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
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- keine

Hinweise:
- K13: Der Artikel wird bei jeder deutschen Bedeutung entfernt, die mit der/die/das und einem Leerzeichen beginnt, also auch bei Wendungen wie „das heißt“ oder „der Meinung sein“. Eine Suche nach „heißt“ zählt dann als ganzer Treffer (Rang 0) auf „das heißt“. Das ist ein Grenzfall ohne falsches Ergebnis (der Treffer ist sachlich passend), nur eventuell zu hoch einsortiert (VocabularySearch.kt:43, :59).
- K13: `distinctBy { it.text }` behält bei gleichem Text den spanischen Eintrag ohne Variante ohne Artikel. Das betrifft nur den theoretischen Fall, dass eine Bedeutung wörtlich gleich einer Grundform, Form oder Alternative ist und mit der/die/das beginnt; praktisch ohne Folgen (VocabularySearch.kt:16-19).
- K13: Logik, Rangfolge (Minimum über beide Varianten, Abbruch bei Rang 0) und Leereingabe geprüft und ohne Befund. Der Index wird in VocabularyIndex einmal aufgebaut, die zusätzliche Regex läuft nicht je Tastendruck über das Lexikon.

Prüfung: `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL. `git status` sauber, noch kein PR (K12 entfällt). Die Sperrliste wird nicht berührt (Diff: CHANGELOG.md, VocabularySearch.kt, VocabularySearchTest.kt, Task-Datei), damit ist `low-risk` zulässig.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die Vokabelsuche findet Wörter jetzt auch über die deutsche Bedeutung ohne Artikel. Bedeutungen haben in SearchTerm eine zweite Vergleichsvariante ohne führendes der/die/das; ein ganzer Treffer darauf zählt wie ein ganzer Treffer mit Artikel, sodass „Haus“ „casa“ vor Präfix-Treffern wie „das Haustier“ findet. Angezeigt wird weiter die gespeicherte Bedeutung mit Artikel; spanische Texte sind unverändert. Drei neue Unit-Tests in VocabularySearchTest, im Emulator geprüft, CHANGELOG ergänzt.
<!-- SECTION:FINAL_SUMMARY:END -->
