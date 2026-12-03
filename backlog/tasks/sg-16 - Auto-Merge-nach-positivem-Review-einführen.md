---
id: SG-16
title: Auto-Merge nach positivem Review einführen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T09:47:19Z'
updated_date: '2026-12-03T14:35:03Z'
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
- [x] #1 Mindestens fünf PRs wurden mit Claude-Review manuell gemergt und die Review-Qualität bewertet
- [x] #2 Auto-Merge ist im Repo aktiviert
- [x] #3 Regel, welche PRs automatisch gemergt werden (Label low-risk), steht in der CLAUDE.md
- [x] #4 Label low-risk existiert im Repo
- [x] #5 doc-5 enthält das Kriterium für low-risk-PRs (Label passt zu den geänderten Pfaden, Hinweise mit Entscheidungsbedarf blockieren)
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

2026-12-03 Umsetzung:
- AC #1: Fünf PRs mit Claude-Review manuell gemergt: #13, #15, #17, #18, #19 (alle BESTANDEN, CI grün), dazu Test-PRs #12 (BLOCKIERT, zu Recht) und #14 (BESTANDEN). Bewertung, vom Entwickler bestätigt: Befunde belegt und sachlich, #12 fand echte Lücken, #17 nannte offen, was es nicht prüfen konnte. Schwächen: wiederkehrender K3-Hinweis bei alten Tasks ohne DoD-Punkte; mehrere Hinweise überlassen dem Entwickler eine Entscheidung beim Merge, die es bei Auto-Merge nicht gibt. Daraus folgt die neue Regel in doc-5 K12.
- AC #2: `gh api -X PATCH repos/{owner}/{repo} -F allow_auto_merge=true` ergab allow_auto_merge=true, allow_squash_merge=true, allow_merge_commit=false, allow_rebase_merge=false. Ruleset unverändert.
- AC #4: `gh label create low-risk` angelegt (Beschreibung: Darf nach grünem CI und Claude-Review automatisch gemergt werden).
- AC #5, Abweichung vom Plan: kein neues Kriterium K13, sondern K12 erweitert („PR-Beschreibung und Label“). Grund: Der Prompt in claude-review.yml nennt fest K1–K12, und eine Änderung an claude-review.yml geht nur per Bypass ohne Review. Der Projektmanager-Agent zählt ebenfalls K1–K12 und braucht deshalb keine Änderung.
- Sicherheitsgrund für die Pfadregel: Der Review-Workflow liest doc-5 aus dem PR-Branch. Ein PR, der doc-5 ändert, könnte seine eigenen Regeln lockern; er ist deshalb nie low-risk.
- Labels lösen keinen Review aus (Trigger ohne labeled). Deshalb wird das Label beim Erstellen des PRs gesetzt (CLAUDE.md).
- `.claude/settings.json` gibt `gh pr merge` nicht frei (geprüft), der Befehl fragt also jedes Mal nach (Entscheidung b). Keine Änderung nötig.
- Zusatz: Abschnitt „Auto-Merge“ in `.github/pull_request_template.md`, damit die low-risk-Einstufung im PR begründet wird.
- Ursprüngliches AC #4 (Test mit echtem low-risk-PR) ist mit dem Start nach SG-16.1 verschoben. Offen für SG-16.1: ob Auto-Merge bei einem Admin mit Bypass-Recht wirklich auf grüne Checks wartet.
- Dieser PR ist nicht low-risk (CLAUDE.md, doc-5, .github/), Merge durch den Entwickler.

DoD: #1–#4 entfallen, der Diff ändert nur Markdown-Dokumente, die PR-Vorlage und die Task-Datei, keinen Code und keine UI. #6: Diff auf private Daten geprüft, keine gefunden.

### Review SG-16 (Projektmanager, 2026-12-03)

Geprüft: Branch `sg-16-auto-merge`, Stand 25d6d19

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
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

Blockierend:
- keine

Hinweise:
- K2: AC #2 (Auto-Merge aktiv) und AC #4 (Label `low-risk` existiert) sind nur über die Notizen mit Befehl belegt. Mit den lesenden Befehlen des Reviewers (kein `gh api`, kein `gh label list`) ließ sich die Repo-Einstellung nicht unabhängig prüfen. AC #1, #3 und #5 sind durch Notizen bzw. Diff (CLAUDE.md Grundregeln, doc-5 K12) erfüllt.
- K7: doc-5 K12, erlaubte Pfade: „`README.md` und weitere `*.md` unter `tools/`“ ist mehrdeutig. Im Repo gibt es kein `README.md` im Wurzelordner, nur `tools/lexicon/README.md`; gemeint ist vermutlich das künftige Wurzel-README (SG-31). Zudem ist `*.md` unter `tools/` schon von „`tools/` außer `requirements*.txt`“ abgedeckt. Klarer wäre „`README.md` im Wurzelordner“.
- K7: CLAUDE.md fasst die Pfadregel als „getesteten App-Code unter `app/src/` (ohne `AndroidManifest.xml`)“ zusammen, doc-5 K12 erlaubt nur `app/src/main/`, `app/src/test/` und `app/src/androidTest/`. Andere Source-Sets (z. B. `app/src/debug/`) wären nach CLAUDE.md erlaubt, nach doc-5 blockiert. Maßgeblich ist doc-5; die Kurzfassung sollte dazu passen.
- K7: CLAUDE.md Grundregeln: „Ein später gesetztes Label wirkt deshalb erst mit dem nächsten Push.“ Nicht ausdrücklich geregelt ist, dass `gh pr merge --auto` bei nachträglich gesetztem Label erst nach diesem Push aufgerufen werden darf. Sonst merged GitHub auf Basis eines Reviews, das die `low-risk`-Regeln aus K12 nicht angewendet hat, weil der vorhandene Claude-Review-Check schon grün ist. Ein Satz dazu würde die Lücke schließen.

REVIEW-ERGEBNIS: BESTANDEN

Nach dem Review behoben (2026-12-03): K7-Hinweise umgesetzt. doc-5 K12 erlaubt jetzt eindeutig README.md im Wurzelordner (Dokumente unter tools/ deckt die tools-Regel ab). Die Kurzfassung in CLAUDE.md nennt dieselben App-Pfade wie doc-5 (app/src/main/, app/src/test/, app/src/androidTest/). CLAUDE.md regelt, dass bei nachträglich gesetztem Label gh pr merge --auto erst nach dem nächsten Push und erneut bestandenem Review aufgerufen wird. K2-Hinweis: Repo-Einstellung und Label sind mit den gh-api-Ausgaben in den Notizen belegt; der Reviewer kann sie mit seinen lesenden Befehlen nicht abrufen.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Auto-Merge im Repo aktiviert und Label low-risk angelegt. CLAUDE.md regelt, welche PRs low-risk sind (Backlog/Dokumente, getesteter App- und Tool-Code; nie Workflow-, Build-, Claude- oder Review-Regeln), dass Claude Code das Label beim Erstellen setzt, gh pr merge --auto --squash mit Rückfrage aufruft, auf den Merge wartet und danach aufräumt. doc-5 K12 prüft bei low-risk die Pfade und Tests und blockiert Hinweise mit Entscheidungsbedarf. Die PR-Vorlage fragt die Einstufung ab. Der Praxistest folgt in SG-16.1.
<!-- SECTION:FINAL_SUMMARY:END -->
