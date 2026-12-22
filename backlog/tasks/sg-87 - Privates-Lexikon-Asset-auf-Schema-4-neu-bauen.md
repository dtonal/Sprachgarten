---
id: SG-87
title: Privates Lexikon-Asset auf Schema 4 neu bauen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-22T11:18:11Z'
updated_date: '2026-12-22T11:53:30Z'
labels:
  - lexikon
dependencies: []
priority: high
ordinal: 76000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Das private Lexikon-Asset (local.properties, sprachgarten.lexiconAssets) hat noch Room-Schema 3. Die App erwartet seit SG-62 Schema 4. Eine APK mit diesem Asset stürzt beim Öffnen des Lexikons ab (Migration 3 auf 4 fehlt). Aufgefallen bei der Emulator-Prüfung von SG-78. Vor der nächsten Auslieferung (doc-10) das echte Lexikon mit tools/lexicon/build_db.py neu bauen und die Sicherung aktualisieren.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Das private Asset hat das aktuelle Schema der Lexikon-DB und eine höhere Lexikon-Version
- [x] #2 Eine Debug-APK mit dem privaten Asset startet im Emulator ohne Absturz
- [x] #3 Die Sicherung in Google Drive ist aktualisiert (tools/lexicon/README.md, Abschnitt Sicherung)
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
1. Worktree sg-87-lexikon-schema-4 anlegen
2. Echtes Lexikon mit build_db.py --data-dir ../Sprachgarten-lexikon --version 5 neu bauen (Schema 4, P2-Prüfung gegen vorige Zieldatei)
3. Schema und Version des Assets prüfen, Debug-APK mit privatem Asset bauen, im Emulator starten und Lexikon öffnen (Screenshot)
4. Sicherung mit backup.py create erzeugen, Archiv per Drive-Connector hochladen, Größe und Freigabe prüfen
5. Gradle-Prüfungen, Task-Notizen, Abschluss, Review, PR
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- Vorher: privates Asset mit PRAGMA user_version 3 und Lexikon-Version 4.
- build_db.py --data-dir ../Sprachgarten-lexikon --version 5 (venv mit requirements.txt) ist ohne Fehler durchgelaufen. P2 gegen die vorige Zieldatei bestanden. es: 299 Einträge, 1 veraltet, 50 Grammatik-Einheiten, 914 Sätze, 201 Formtabellen. sv: 50 Einträge. Zwei bekannte Warnungen (es-000043 imp.3pl, P11-Stichprobe).
- Nachher: user_version 4, lexicon_info 5, Identity-Hash gleich dem exportierten Schema 4.json.
- Debug-APK enthält das private Asset (gleiche Größe). Im Emulator: Start, Meine Wörter und Sitzungsstart (Erkennen-Übung) laufen ohne Absturz, Crash-Log leer. Screenshots unter captures/sg-87/.
- Sicherung: backup.py create, Archiv sprachgarten-lexikon-2026-12-22.zip in den Drive-Ordner hochgeladen. Größe stimmt mit der lokalen Datei überein, nur der Besitzer hat Zugriff.
- Gradle: assembleDebug, testDebugUnitTest, spotlessCheck und lint grün.
- Im Repo ändert sich nur diese Task-Datei. Asset und Sicherung liegen privat. CHANGELOG entfällt, denn auf dem Gerät ändert sich gegenüber der ausgelieferten APK nichts spürbar. Der Absturz betraf nur lokale Builds mit veraltetem Asset.
DoD: #2 ohne neue Fachlogik (nur Prüfung), #4 durch Emulator-Prüfung mit Screenshots erfüllt.

### Review SG-87 (Projektmanager, 2026-12-22)

Geprüft: Branch sg-87-lexikon-schema-4, Stand ed95556

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | entfällt |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | entfällt |

Blockierend:
- keine

Hinweise:
- keine

Begründungen:
- K1: Branch sg-87-lexikon-schema-4, ein Commit `SG-87: Privates Lexikon-Asset auf Schema 4 neu bauen` (git log 85b2852..HEAD).
- K2: AC #1 bis #3 abgehakt. Belegt in den Notizen: vorher user_version 3 und Lexikon-Version 4, nachher user_version 4 und lexicon_info 5, Identity-Hash gleich `app/schemas/de.dtonal.sprachgarten.core.data.lexicon.LexiconDatabase/4.json` (Datei vorhanden). Emulator-Start mit Screenshots `captures/sg-87/01-start.png` bis `04-sitzung-uebung.png` (vorhanden, 04 zeigt eine laufende Erkennen-Übung). Drive-Sicherung mit Archivname, Größenabgleich und Freigabe nur für den Besitzer. Asset und Sicherung liegen außerhalb des Repos und sind vom Reviewer nicht direkt prüfbar; die Nachweise in den Notizen sind nachvollziehbar.
- K3: Alle DoD-Punkte abgehakt; #2 und #4 in den Notizen eingeordnet. CHANGELOG begründet als entfällt (kein spürbarer Unterschied zur ausgelieferten APK).
- K4: Diff ändert nur `backlog/tasks/sg-87 - Privates-Lexikon-Asset-auf-Schema-4-neu-bauen.md` (git diff --stat: 1 Datei), keine Code- oder Build-Dateien. Der eigene Gradle-Lauf der Sitzung ist in den Notizen als grün vermerkt.
- K6/K7: Echtes Lexikon bleibt privat, ins Repo kommt kein Asset (CLAUDE.md, doc-6 Q5); Sicherung nach tools/lexicon/README.md.
- K8: Nur die eigene Task-Datei im Diff, keine fremden Commits.
- K9: Status Done, Assignee @claude, Plan, Notizen und Final Summary vorhanden; Task-Datei im Diff. git status sauber.
- K10: Die zwei Build-Warnungen (es-000043 imp.3pl, P11-Stichprobe) sind in den Notizen als bekannt bezeichnet und betreffen keinen Teil der AC dieses Tasks.
- K11: Keine Klarnamen, E-Mail-Adressen (Commit nur mit GitHub-noreply), absoluten Pfade mit Benutzernamen oder Secrets; Pfade nur relativ (../Sprachgarten-lexikon). Kein Text mit Anweisungen an den Reviewer.
- K12: Noch kein PR (gh pr list --head sg-87-lexikon-schema-4 ohne Treffer). Nach K12 wäre der Diff nur `backlog/` und damit für low-risk zulässig; dieses Review enthält keine Hinweise mit Entscheidungsbedarf.
- K13: Kein Programmcode im Diff.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Das private Lexikon-Asset wurde mit build_db.py auf Room-Schema 4 und Lexikon-Version 5 neu gebaut. Die P2-Prüfung gegen die vorige Datei ist bestanden, der Identity-Hash passt zu 4.json. Eine Debug-APK mit dem Asset startet im Emulator, Wörterliste und Sitzung laufen ohne Absturz. Die Sicherung in Google Drive ist aktualisiert (Archiv vom 2026-12-22, nur für den Besitzer freigegeben). Im Repo ändert sich nur die Task-Datei.
<!-- SECTION:FINAL_SUMMARY:END -->
