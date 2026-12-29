---
id: SG-122
title: Vokabelsuche findet Wörter über die deutsche Bedeutung auch ohne Artikel
status: Done
assignee:
  - '@claude'
created_date: '2026-12-29T06:19:34Z'
updated_date: '2026-12-29T07:04:29Z'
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
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die Vokabelsuche findet Wörter jetzt auch über die deutsche Bedeutung ohne Artikel. Bedeutungen haben in SearchTerm eine zweite Vergleichsvariante ohne führendes der/die/das; ein ganzer Treffer darauf zählt wie ein ganzer Treffer mit Artikel, sodass „Haus“ „casa“ vor Präfix-Treffern wie „das Haustier“ findet. Angezeigt wird weiter die gespeicherte Bedeutung mit Artikel; spanische Texte sind unverändert. Drei neue Unit-Tests in VocabularySearchTest, im Emulator geprüft, CHANGELOG ergänzt.
<!-- SECTION:FINAL_SUMMARY:END -->
