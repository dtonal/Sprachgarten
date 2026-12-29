---
id: SG-122
title: Vokabelsuche findet Wörter über die deutsche Bedeutung auch ohne Artikel
status: To Do
assignee: []
created_date: '2026-12-29T06:19:34Z'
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
- [ ] #1 Die Suche nach „Haus“ findet „casa“ (Bedeutung „das Haus“), ebenso Teileingaben wie „Hau“
- [ ] #2 Die Suche mit Artikel („das Haus“) findet den Eintrag weiterhin
- [ ] #3 Der deutsche Artikel (der, die, das) wird nur am Anfang einer Bedeutung ignoriert, spanische Grundformen und Artikel bleiben unverändert durchsuchbar
- [ ] #4 Treffer ohne Artikel werden nicht schlechter einsortiert als vergleichbare Treffer mit Artikel
- [ ] #5 Unit-Tests decken Suche mit und ohne Artikel, Groß-/Kleinschreibung und Teileingabe ab
- [ ] #6 Im Emulator geprüft (Screenshot unter captures/), CHANGELOG.md ergänzt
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
