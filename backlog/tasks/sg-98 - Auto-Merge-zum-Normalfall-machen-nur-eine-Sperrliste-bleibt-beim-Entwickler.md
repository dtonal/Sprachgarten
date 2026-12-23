---
id: SG-98
title: Auto-Merge zum Normalfall machen, nur eine Sperrliste bleibt beim Entwickler
status: Done
assignee:
  - '@claude'
created_date: '2026-12-23T10:21:12Z'
updated_date: '2026-12-23T10:25:21Z'
labels:
  - chore
dependencies: []
priority: medium
ordinal: 92000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Der Entwickler merged PRs praktisch ohne eigenes Review. Auto-Merge (SG-16) soll deshalb der Normalfall werden: Jeder PR mit grünem CI und bestandenem Claude-Review wird automatisch gemergt, außer er berührt eine kurze Sperrliste (Workflows, Agenten-Konfiguration und Hooks, Migrationen der dauerhaften Datenbanken, Signierung, Manifest, Auslieferungen). Hinweise im Review blockieren den Auto-Merge nicht mehr.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 doc-5 K12 definiert low-risk über eine Sperrliste statt über erlaubte Pfade; Hinweise mit Entscheidungsbedarf blockieren nicht mehr
- [x] #2 CLAUDE.md und AGENTS.md beschreiben die neue Regel; das Label wird bei jedem PR außerhalb der Sperrliste gesetzt
- [x] #3 gh pr merge --auto --squash ist in .claude/settings.json ohne Rückfrage freigegeben, gh pr merge --admin bleibt verboten
- [x] #4 PR-Vorlage, doc-10 und die Projektmanager-Subagenten widersprechen der neuen Regel nicht
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. doc-5 K12 neu fassen: Sperrliste, Test-Regel, keine gelöschten Tests, lokales Review bleibt Pflicht, Hinweise blockieren nicht
2. CLAUDE.md Grundregeln und Ablauf, AGENTS.md anpassen
3. .claude/settings.json: gh pr merge --auto --squash freigeben
4. PR-Vorlage, doc-10, Projektmanager-Subagenten prüfen und angleichen
5. Hook-Tests laufen lassen, Review, PR (nicht low-risk, Entwickler merged)
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- doc-5 K12: low-risk über eine Sperrliste statt über erlaubte Pfade. Gesperrt bleiben Regeln und Agenten (CLAUDE.md, AGENTS.md, .claude/, .codex/, backlog/config.yml, doc-5), .github/, Schema, Migrationen und Backup-Regeln von Lerner-DB und personal.db, Signierung und Version in app/build.gradle.kts, AndroidManifest.xml, Gradle-Wrapper, LICENSE und NOTICE. Die Regel zu Hinweisen mit Entscheidungsbedarf entfällt. Pflicht bleiben Tests für geänderte Logik, keine gelockerten Tests und das lokale Review mit K13.
- CLAUDE.md, AGENTS.md, PR-Vorlage (Vorgabe jetzt low-risk: ja) und doc-10 angeglichen.
- .claude/settings.json gibt gh pr merge * --auto --squash frei; das deny für --admin hat Vorrang.
- claude-review.yml und das Ruleset main-schutz bleiben unverändert, der Workflow liest die Kriterien aus doc-5.
- Die Projektmanager-Subagenten verweisen nur auf doc-5 und brauchen keine Änderung.
- Dieser PR berührt selbst die Sperrliste und ist nicht low-risk, der Entwickler merged ihn.

DoD:
- #1 bis #3 entfallen: kein Programmcode geändert, nur Dokumente und Konfiguration; die CI baut und prüft trotzdem.
- #4 entfällt: keine UI-Änderung.
- Hook-Tests: python -m unittest discover -s .claude/hooks und python -B -m unittest discover -s .codex/hooks sind grün.
- CHANGELOG entfällt: auf dem Gerät ändert sich nichts.

### Review SG-98 (Projektmanager, 2026-12-23)

Geprüft: sg-98-auto-merge-sperrliste, Stand 9e6380b

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | entfällt |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | entfällt |

Blockierend:
- keine

Hinweise:
- K7: Mit der Freigabe von `gh pr merge * --auto --squash` in `.claude/settings.json` (Zeile 27) entfällt die Rückfrage, die bisher der einzige menschliche Halt vor Auto-Merge war. Ruft eine Sitzung den Befehl versehentlich für einen PR ohne Label auf (z. B. einer, der `LearnerDatabase.kt` ändert), merged GitHub ihn nach grünem CI und bestandenem Claude-Review trotzdem: Ohne Label gelten die Zusatzregeln aus K12 nicht, die Sperrliste wird also nicht geprüft. Die Regel „nur mit Label low-risk“ (CLAUDE.md Zeile 116) hängt damit allein an der Disziplin der Sitzung. Vom Entwickler mit AC #3 so gewollt; ein Schutz auf GitHub-Seite (z. B. Review blockiert Sperrlisten-PRs mit aktivem Auto-Merge) wäre ein möglicher Folge-Task.
- K7: Die Prüfung auf Code-Commits nach dem lokalen Review in doc-5 K12 (Zeile 166) läuft nur über `-- app tools`. Seit SG-98 sind auch `gradle/libs.versions.toml`, das Wurzel-`build.gradle.kts`, `settings.gradle.kts` und `.editorconfig` low-risk-fähig; ein Commit daran nach dem lokalen Review würde nicht erkannt. Erwägen, den Pfadfilter um `gradle *.gradle.kts` zu erweitern.
- K7: Die Sperrliste nennt für die Lerner-DB nur `LearnerDatabase.kt`, `di/LearnerDatabaseModule.kt` und die Schema-Ordner. Das Schema hängt aber auch an den Entity-Klassen in eigenen Dateien (`core/data/learner/LearnerEntities.kt`, `Reservation.kt`, `ReadingLog.kt`, `AiRequestLog.kt`, `EntryHolds.kt`). Eine Schemaänderung dort zieht praktisch immer eine neue Schema-JSON nach sich und trifft so die Liste, sicherer wäre aber eine ausdrückliche Nennung der Entity-Dateien oder des Ordners `core/data/learner/` mit Entities.
- K7: AGENTS.md (Zeile 44) fasst die Sperrliste nur als „Agentenanweisungen, Hooks oder Konfiguration“ zusammen. „Konfiguration“ ist weiter als doc-5 K12, wo `.editorconfig`, übrige Gradle-Dateien und `libs.versions.toml` ausdrücklich erlaubt sind; Datenbank-Migrationen, Signierung, Manifest und Lizenz fehlen in der Kurzform ganz. Kein Widerspruch, weil auf doc-5 K12 verwiesen wird, aber ein Codex-Agent liest die Kurzform zuerst. CLAUDE.md (Zeile 113) und PR-Vorlage sind mit doc-5 K12 deckungsgleich.
- K7: doc-5 Zeile 153 sagt „Jeder PR bekommt das Label, solange er nichts von der Sperrliste berührt“; die weiteren Bedingungen (Tests, lokales Review) folgen erst danach als B-Punkte. CLAUDE.md nennt sie als „Weitere Bedingungen“. Inhaltlich gleich, die Formulierung in doc-5 ist nur etwas absoluter.

Weitere Prüfung: Kein weiterer Abschnitt in doc-5 setzt die alte Regel voraus (Grep nach `low-risk` und `Entscheidungsbedarf`: K12, K13-Einleitung, Ergebnis, Anleitung Schritt 5 und Ausblick sind angepasst; die Bemerkung zu Entscheidungsbedarf unter K13 ist entfernt). doc-10 A1, die PR-Vorlage und `.codex/agents/projektmanager.toml` (verweist nur auf doc-5) passen. Die Pfade der Sperrliste existieren (`app/schemas/de.dtonal.sprachgarten.core.data.learner.LearnerDatabase/`, `…personal.PersonalDatabase/`, `app/src/main/res/xml/backup_rules.xml`, `data_extraction_rules.xml`; `PersonalDatabase` wird in `di/LearnerDatabaseModule.kt` bereitgestellt). Das deny für `gh pr merge * --admin*` hat Vorrang vor dem neuen allow. Hook-Tests selbst ausgeführt: `python -m unittest discover -s .claude/hooks` 7 Tests OK, `python -B -m unittest discover -s .codex/hooks` 5 Tests OK. K4 entfällt, weil weder Code- noch Build-Dateien noch Hooks geändert sind. K12 entfällt, noch kein PR; der PR berührt die Sperrliste und ist richtig als nicht low-risk geplant. Arbeitsverzeichnis sauber, ein Commit.

REVIEW-ERGEBNIS: BESTANDEN

Nach dem Review: Hinweise 2 bis 5 umgesetzt (Pfadfilter in K12 um gradle, *.gradle.kts und .editorconfig erweitert, Entities der Lerner-DB ausdrücklich auf der Sperrliste, AGENTS.md-Kurzform an die Sperrliste angeglichen, Satz zum Label in K12 auf die übrigen Bedingungen bezogen). Nur Dokumente, kein Code. Hinweis 1 (Auto-Merge ohne Label nur durch Disziplin der Sitzung verhindert) bleibt bewusst offen, siehe PR.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Auto-Merge ist jetzt der Normalfall. Jeder PR bekommt das Label low-risk und wird nach grünem CI und bestandenem Claude-Review automatisch gemergt, außer er berührt die Sperrliste in doc-5 K12: Regeln und Agenten, .github/, Datenbanken mit dauerhaften Daten, Signierung und Auslieferung, Manifest, Gradle-Wrapper und Lizenz. Hinweise im Review blockieren den Auto-Merge nicht mehr. gh pr merge --auto --squash ist ohne Rückfrage freigegeben.
<!-- SECTION:FINAL_SUMMARY:END -->
