---
id: SG-16
title: Auto-Merge nach positivem Review einführen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-02T09:47:19Z'
updated_date: '2026-12-03T14:30:56Z'
labels:
  - workflow
milestone: m-0
dependencies:
  - SG-15
priority: low
type: chore
ordinal: 9700
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Später, wenn sich die Claude-Reviews als zuverlässig erwiesen haben: Auto-Merge im Repo aktivieren und Claude Code anweisen, PRs mit gh pr merge --auto zu erstellen. Zunächst nur für PRs mit dem Label low-risk; der Rest wird weiter manuell gemergt. Bis dahin merged der Entwickler selbst nach kurzem Blick auf die Review-Zusammenfassung.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Mindestens fünf PRs wurden mit Claude-Review manuell gemergt und die Review-Qualität bewertet
- [ ] #2 Auto-Merge ist im Repo aktiviert
- [ ] #3 Regel, welche PRs automatisch gemergt werden (Label low-risk), steht in der CLAUDE.md
- [ ] #4 Label low-risk existiert im Repo
- [ ] #5 doc-5 enthält das Kriterium für low-risk-PRs (Label passt zu den geänderten Pfaden, Hinweise mit Entscheidungsbedarf blockieren)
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
Entscheidungen des Entwicklers (03.12.2026):
- AC #1: Review-Qualität der PRs #13, #15, #17, #18, #19 reicht (plus Test-PRs #12 BLOCKIERT, #14 BESTANDEN). Schwäche: Hinweise mit „Der Entwickler entscheidet beim Merge“ hätten bei Auto-Merge niemanden, der entscheidet.
- low-risk: Backlog und Konzept-Dokumente sowie getesteter App- und Tool-Code. Nie low-risk: doc-5, CLAUDE.md, .claude/, .github/, gradle/, *.gradle.kts, Build- und Lint-Konfiguration.
- Durchsetzung über doc-5: Bei einem low-risk-PR prüft der Review, ob das Label zu den geänderten Pfaden passt, und jeder Hinweis, der eine Entscheidung des Entwicklers verlangt, blockiert. Das Label wird beim Erstellen des PRs gesetzt, weil labeled keinen Review auslöst.
- Claude Code setzt das Label nach der Regel und ruft gh pr merge --auto --squash auf; der Befehl wird nicht freigegeben, Claude Code fragt jedes Mal nach.
- Die Sitzung, die auf den Merge wartet, räumt Worktree und Branch danach auf.
- AC #4 (Test mit echtem low-risk-PR) wandert in den Folge-Task SG-16.1, weil der PR von SG-16 selbst nicht low-risk ist.

Schritte:
1. Label low-risk anlegen, allow_auto_merge im Repo aktivieren (gh api), Ergebnis in den Notizen belegen.
2. doc-5: neues Kriterium für low-risk-PRs (Pfadregel, Hinweise mit Entscheidungsbedarf blockieren), Ausblick-Abschnitt aktualisieren.
3. CLAUDE.md: Regel für Auto-Merge (welche PRs, wer setzt Label, Ablauf mit --auto, Warten und Aufräumen), „Das gilt bis SG-16“ ersetzen; prüfen, dass .claude/settings.json gh pr merge nicht freigibt.
4. Projektmanager-Agent (.claude/agents/) an das neue Kriterium anpassen, falls er Kriterien selbst aufzählt.
5. Prüfen, abschließen, Review mit projektmanager, PR ohne low-risk-Label, Merge durch den Entwickler.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-02 (aus SG-4): Auto-Merge ist verfügbar, weil das Repo öffentlich ist (doc-3 E19). `allow_auto_merge` wurde testweise erfolgreich gesetzt und danach wieder deaktiviert; das Aktivieren bleibt Teil dieser Task (AC #2).
<!-- SECTION:NOTES:END -->
