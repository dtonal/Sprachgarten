---
id: SG-98
title: Auto-Merge zum Normalfall machen, nur eine Sperrliste bleibt beim Entwickler
status: Done
assignee:
  - '@claude'
created_date: '2026-12-23T10:21:12Z'
updated_date: '2026-12-23T10:23:24Z'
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
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Auto-Merge ist jetzt der Normalfall. Jeder PR bekommt das Label low-risk und wird nach grünem CI und bestandenem Claude-Review automatisch gemergt, außer er berührt die Sperrliste in doc-5 K12: Regeln und Agenten, .github/, Datenbanken mit dauerhaften Daten, Signierung und Auslieferung, Manifest, Gradle-Wrapper und Lizenz. Hinweise im Review blockieren den Auto-Merge nicht mehr. gh pr merge --auto --squash ist ohne Rückfrage freigegeben.
<!-- SECTION:FINAL_SUMMARY:END -->
