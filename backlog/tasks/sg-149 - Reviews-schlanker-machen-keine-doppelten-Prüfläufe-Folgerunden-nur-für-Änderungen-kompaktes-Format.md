---
id: SG-149
title: >-
  Reviews schlanker machen: keine doppelten Prüfläufe, Folgerunden nur für
  Änderungen, kompaktes Format
status: To Do
assignee: []
created_date: '2026-12-29T10:44:11Z'
updated_date: '2026-12-29T10:45:02Z'
labels: []
milestone: m-5
dependencies:
  - SG-148
priority: medium
type: chore
ordinal: 152000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Jeder Task wird bis zu dreimal geprüft. Der lokale `projektmanager` führt alle Gradle-Prüfungen noch einmal aus, obwohl die Sitzung sie gerade ausgeführt hat und die CI sie ohnehin ausführt. Eine Folgerunde nach BLOCKIERT prüft den ganzen Branch neu, nicht nur die Korrektur. Der Claude-Review in der CI bewertet K1–K12 noch einmal. Er dauert etwa 7 Minuten, startet erst nach der CI und liest doc-5 (rund 20 KB) und CLAUDE.md jedes Mal neu. Jedes Review wird vollständig an die Task-Datei angehängt. Die größten Task-Dateien sind dadurch 22–25 KB groß, SG-80 enthält drei vollständige Reviews. Diese Dateien lesen der Agent, der `projektmanager` und der Claude-Review jeweils komplett. Das kostet Tokens, Abo-Kontingent und Wartezeit, ohne die Prüfung zu verbessern. K13 (Code-Qualität) bleibt die gründliche lokale Prüfung.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Der lokale Review übernimmt für K4 die in der Sitzung gemeldeten Prüfergebnisse zum genannten HEAD und führt Gradle nur noch aus, wenn keine Ergebnisse vorliegen oder der Stand abweicht
- [ ] #2 Eine Folgerunde nach BLOCKIERT prüft nur den Diff seit dem letzten Review-Hash und die vorher blockierten oder betroffenen Kriterien; das ist in doc-5 und der Anleitung des `projektmanager` beschrieben
- [ ] #3 Das Ausgabeformat in doc-5 fasst Kriterien mit ok in einer Zeile zusammen und führt nur Hinweise, Blocker und „entfällt“ mit Begründung einzeln auf
- [ ] #4 In der Task-Datei steht nur das letzte Review vollständig; frühere Runden sind auf je eine Zeile mit Ergebnis, Befunden und Hash der Korrektur gekürzt
- [ ] #5 Der Umfang des Claude-Reviews in der CI ist neu festgelegt und begründet (z. B. Sperrliste und Label, Datenschutz im endgültigen Diff, Abgleich mit dem lokalen Review-Hash), und der Workflow bleibt ein verlässlicher Pflicht-Check, der bei fehlendem Ergebnis rot wird
- [ ] #6 Die Sicherheitsgrenzen bleiben unverändert: Bash-Wächter des `projektmanager`, Beschränkung des Workflows auf den Repo-Besitzer, keine Schreibrechte für Claude im Workflow
- [ ] #7 Laufzeit und Umfang eines Reviews vorher und nachher sind an einem Beispiel-PR in den Notizen festgehalten
- [ ] #8 Die Hook-Tests sind an geänderte Befehle angepasst und grün
- [ ] #9 Ändert der Task `claude-review.yml`, ist in den Notizen und im PR festgehalten, dass der Claude-Review für diesen PR technisch rot bleibt und der Entwickler die Workflow-Änderung selbst prüft und per Bypass merged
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
