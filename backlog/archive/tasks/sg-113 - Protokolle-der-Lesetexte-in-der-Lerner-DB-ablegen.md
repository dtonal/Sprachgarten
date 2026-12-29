---
id: SG-113
title: Protokolle der Lesetexte in der Lerner-DB ablegen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-28T10:23:03Z'
updated_date: '2026-12-28T12:23:55Z'
labels:
  - ki
  - lernlogik
  - daten
milestone: m-2
dependencies:
  - SG-97
documentation:
  - >-
    backlog/docs/konzept/doc-15 -
    Sprachgarten-–-Regeln-für-das-Lesen-von-Texten-aus-Fotos.md
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
priority: medium
type: feature
ordinal: 109000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Lerner-DB-Migration für den Modus „Text lesen“ (doc-15 T9): Zählwerte der Anfragen (T9.1), Lesedaten mit Öffnungen, angetippten Wörtern ohne Form und Aktionen (T9.2), neue Arten der Meldungen (T9.3). Nur neue Tabellen, echte Migration mit Migrationstest, keine Wortinhalte. Berührt die Sperrliste (Schema der Lerner-DB), den PR merged der Entwickler.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Die Lerner-DB bekommt mit einer echten Migration die Tabellen für Anfrage-Zählwerte, Öffnungen, angetippte Wörter und Aktionen nach doc-15 T9.1 und T9.2, geprüft durch einen Migrationstest
- [x] #2 Angetippte Wörter und Aktionen stehen nur mit Eintrags-ID, Glossar-Nummer oder ohne Angabe in der Lerner-DB, ohne Form und ohne Text
- [x] #3 ai_report kennt die Meldungsarten für Satz und Lesetext (T9.3)
- [x] #4 Repositories zum Schreiben und Lesen der Protokolle sind getestet
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Bestehende Lerner-DB (Schema, Migrationen, ai_request/ai_report, Story-Lesedaten) ansehen
2. Neue Entities: Zählwerte je Anfrage (T9.1), Öffnungen, angetippte Wörter, Aktionen (T9.2); neue ReportKinds für Satz und Lesetext (T9.3)
3. Migration N->N+1 mit exportiertem Schema und Migrationstest
4. Repository zum Schreiben/Lesen der Protokolle mit Tests
5. Build, Tests, spotless, lint; Task abschließen, Review, PR (ohne low-risk)
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- Lerner-DB Version 11 mit Migration10To11, nur neue Tabellen: ai_reading_request und ai_reading_rejection (Zählwerte T9.1 am Anfrageprotokoll, wie die Foto-Details), text_reading (Öffnungen), text_reading_tap (Eintrags-ID oder Glossar-Nummer oder beides leer = ohne Angabe), text_reading_action (Art aus ReadingWordAction, Herkunft Vorschlagsliste). Schema 11 exportiert.
- AiRequestRecord.reading mit AiReadingRequestDetails (Quelle, Status, truncated, gelieferte und angenommene Sätze/Erklärungen/Glossar-Wörter, Platzhalter, Zeichen und Vorab-Ersetzungen bei eingefügtem Text, Ablehnungen nach T3 ohne Text). Neues Enum ReadingSource (IMAGE, TEXT) in core.learner.
- TextReadingLogRepository (Room) für Öffnungen, Antippen und Aktionen, gebunden in di/LearnerDatabaseModule.
- AiReportKind READING_SENTENCE und READING_TEXT (T9.3); als Name gespeichert, keine Schemaänderung nötig.
- Tests: TextReadingLogRepositoryTest (inkl. Prüfung, dass die Tabellen keine Spalten für Text, Form oder Bedeutung haben), neue Fälle in AiRequestLogRepositoryTest und ReadingLogRepositoryTest, Migrationstest 10 -> 11 mit Altdaten.

Bewusst offen für die Folge-Tasks:
- AiRequestKind.TEXT_READING legt SG-114 an (braucht eigene Zeitgrenze in AiSettings und den Fake). Das Protokoll speichert die Lese-Details deshalb für jede Anfrageart; SG-114 kann ein require auf TEXT_READING ergänzen wie bei den Foto-Details.
- Die neuen Meldungsgründe „Text falsch gelesen“ und „Erklärung falsch“ (T9.3) kommen mit der Melden-UI in SG-115: AiReportReason wird im ReadingScreen erschöpfend auf Texte abgebildet, ein neuer Wert braucht dort Strings. Gründe sind als Name gespeichert, also ohne Migration.

DoD #4 entfällt: keine UI-Änderung. CHANGELOG entfällt: auf dem Gerät nichts spürbar. Sperrliste berührt (Schema der Lerner-DB): PR ohne low-risk, Merge durch den Entwickler.

### Review SG-113 (Projektmanager, 2026-12-28)

Geprüft: Branch sg-113-lesetext-protokolle, Stand 3870877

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

Belege:
- K1: Branch `sg-113-lesetext-protokolle`, ein Commit `3870877 SG-113: Protokolle der Lesetexte in der Lerner-DB ablegen` ab Basis f3965b6 (Backlog-Start).
- K2: AC1 `Migration10To11` in `LearnerDatabase.kt` (nur CREATE TABLE/INDEX), VERSION 11, Schema `app/schemas/.../11.json`, Migrationstest `version 10 keeps its photo log and takes the reading data of reading texts afterwards` mit Altdaten aus Version 10. AC2 `TextReadingTapEntity`/`TextReadingActionEntity` nur mit `entry_id`, `glossary_number` (beide leer = ohne Angabe), Test `the reading data have no column for text, form or meaning`. AC3 `AiReportKind.READING_SENTENCE`, `READING_TEXT` in `ReadingLog.kt`, Test in `ReadingLogRepositoryTest`. AC4 `TextReadingLogRepositoryTest` (4 Fälle plus Spaltenprüfung), drei neue Fälle in `AiRequestLogRepositoryTest`.
- K3: DoD 1-3, 5, 6 abgehakt, DoD 4 in den Notizen als entfällt begründet (keine UI), CHANGELOG begründet entfallen.
- K4: eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` mit BUILD SUCCESSFUL (Exit 0). Keine Hook- oder Tool-Dateien geändert.
- K6: Neue Typen in `core.learner` (`ReadingSource`) ohne Android-Abhängigkeit, Repositories in `core.data.learner`, Bindung in `di/LearnerDatabaseModule.kt`; keine Imports aus `lang.es`/`lang.sv`, keine UI-Texte, keine Versionsangaben. Lerner-DB nur per echter Migration, der Test `no production code allows a destructive migration` bleibt bestehen.
- K7: Spalten entsprechen doc-15 T9.1 (Quelle, Status, truncated, gelieferte/angenommene Sätze, Erklärungen, Glossar-Wörter, Platzhalter, Zeichen und Vorab-Ersetzungen bei Text, Ablehnungen ohne Text) und T9.2 (Öffnung, Antippen ohne Form, Aktion mit Art und Herkunft Vorschlagsliste). Aufbau wie `story_reading` (doc-12 I11.2).
- K8: Diff enthält nur Schema, Repositories, DI-Bindung, Tests und Task-Datei.
- K9: Status Done, Assignee @claude, Plan, Notizen mit bewussten Entscheidungen und Final Summary vorhanden; Task-Datei im Commit.
- K10: TEXT_READING ist SG-114 AC1, die neuen Meldungsgründe deckt SG-115 AC7 (Melden nach T9.3) ab; beides in den Notizen genannt.
- K11: Keine Namen, Pfade, Secrets oder Fremddaten im Diff; Testdaten sind erfunden. Kein an den Reviewer gerichteter Text.
- K12: Noch kein PR (`gh pr list --head sg-113-lesetext-protokolle` leer). Der Diff berührt die Sperrliste (`LearnerDatabase.kt`, `di/LearnerDatabaseModule.kt`, Entities unter `core/data/learner/`, `app/schemas/...LearnerDatabase/`): kein Label `low-risk`, Merge durch den Entwickler, wie in den Notizen vermerkt.
- K13: Alle geänderten Dateien gelesen. Schreiben der Detailzeilen läuft in der bestehenden `@Transaction` von `AiRequestLogDao.insert`; das neue `require(photo == null || reading == null)` verhindert doppelte Detailzeilen und ist getestet. Abbildung `ReadingWordTarget` auf Spalten und zurück ist eindeutig (Entry vor Glossary vor None). Alle DAO-Methoden sind `suspend`, kein Main-Thread-Zugriff. Room prüft im Migrationstest das migrierte Schema gegen Version 11.

Blockierend:
- keine

Hinweise:
- K13: `AiRequestRecord.rejections` (Tabelle `ai_rejection`, Feld `AiRejectionRecord.text`) nimmt für eine Anfrage mit `reading`-Details weiterhin Text an. doc-15 T9.1 verlangt die Ablehnungsgründe ohne Text; das Repository erzwingt das nicht (`AiRequestLog.kt`, `RoomAiRequestLogRepository.record`). SG-114 sollte Ablehnungen von Lesetexten nur über `AiReadingRequestDetails.rejections` schreiben oder ein `require` ergänzen.
- K13: Die Spaltenprüfung in `TextReadingLogRepositoryTest` lässt `ai_reading_rejection` aus. Die Tabelle hat heute keine Textspalte, die Prüfung würde aber eine spätere schützen.
- K13: Lese-Details werden für jede `AiRequestKind` angenommen (in den Notizen begründet, bis SG-114 TEXT_READING anlegt); das `require` auf die Art sollte dort nicht vergessen werden.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Lerner-DB Version 11 (echte Migration, nur neue Tabellen) für die Protokolle von „Text lesen“ nach doc-15 T9: Zählwerte und Ablehnungen der Anfragen am Anfrageprotokoll, Öffnungen, angetippte Wörter und Aktionen nur mit Eintrags-ID, Glossar-Nummer oder ohne Angabe, dazu die Meldungsarten READING_SENTENCE und READING_TEXT. TextReadingLogRepository und die Erweiterung des AiRequestLogRepository sind mit Robolectric-Tests und einem Migrationstest 10 -> 11 abgedeckt.
<!-- SECTION:FINAL_SUMMARY:END -->
