---
id: SG-147
title: >-
  Task-Ablauf (Start, PR, Aufräumen) als ein Werkzeug mit wenigen Freigaben
  ausführen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-29T10:43:40Z'
updated_date: '2026-12-29T11:26:44Z'
labels: []
milestone: m-5
dependencies: []
priority: high
type: enhancement
ordinal: 150000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Start, Worktree-Anlage, PR mit Label und Auto-Merge sowie das Aufräumen nach dem Merge bestehen heute aus 10 bis 15 Einzelbefehlen. CLAUDE.md beschreibt sie als Text, und jede Sitzung baut sie neu zusammen. Das kostet viele Tool-Aufrufe und Tokens, löst Rückfragen bei Berechtigungen aus und ist fehleranfällig. Belege dafür sind die Warnung vor ungepushten Commits auf `main` und eine Freigabe in `settings.local.json`, die nur für einen einzigen Branch gilt (`branch -D`). Die Entscheidung über `low-risk` nach der Sperrliste in doc-5 K12 wird außerdem jedes Mal von Hand getroffen. Ein gemeinsames Werkzeug für Claude Code und Codex macht diese Schritte reproduzierbar und braucht nur eine Freigabe.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Ein Befehl startet einen Task: prüft, dass `main` synchron mit origin ist (bricht bei ahead und behind zugleich ab), setzt Status, Assignee und Plan, committet nur die eigene Task-Datei, pusht, legt Branch und Worktree nach Namenskonvention an und kopiert `local.properties` und `CLAUDE.local.md`
- [x] #2 Ein Befehl erstellt den PR: pusht den Branch, erstellt den PR mit Beschreibung nach `.github/pull_request_template.md` aus einer Datei außerhalb des Repos, setzt `low-risk` nur, wenn der Diff keine Datei der Sperrliste aus doc-5 K12 berührt, und schaltet nur dann `--auto --squash` ein
- [x] #3 Ein Befehl räumt nach dem Merge auf: prüft den PR-Status MERGED, verweigert bei nicht committeten Änderungen im Worktree, löst den Branch per `switch --detach`, löscht ihn und aktualisiert `main`; Worktree-Ordner werden nie gelöscht
- [x] #4 Ein Befehl listet Worktrees, deren Branch gemergt oder gelöscht ist, und gibt dem Entwickler die Befehle zum Entfernen aus, ohne selbst zu löschen
- [x] #5 Das Werkzeug ruft nie `gh pr merge --admin` auf und pusht nie Umsetzungscommits direkt auf `main`
- [x] #6 Die Sperrlisten-Prüfung und die Abbruchfälle sind mit Unit-Tests abgedeckt, die in der CI laufen
- [x] #7 Die nötigen Freigaben sind in `.claude/settings.json` und für Codex unter `.codex/` eingetragen; die Freigabe für einzelne Branches aus `settings.local.json` wird nicht mehr gebraucht
- [x] #8 CLAUDE.md und AGENTS.md verweisen im Ablauf auf das Werkzeug statt auf die Einzelbefehle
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
1. tools/task/task.py mit Unterbefehlen start, pr, cleanup, stale (Python, nur stdlib).
2. Sperrliste aus doc-5 K12 als Funktion über geänderte Pfade und Diff-Inhalt (Entities, Version/Signierung in app/build.gradle.kts).
3. Abbruchfälle (main abgewichen, ungepushte Commits, nicht committete Änderungen, PR nicht MERGED) mit Unit-Tests, Git/gh über injizierbaren Runner.
4. CI-Schritt für die Tests, Freigaben in .claude/settings.json und .codex/rules, settings.local.json bereinigen.
5. CLAUDE.md und AGENTS.md auf das Werkzeug umstellen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- Werkzeug tools/task/task.py (nur Standardbibliothek) mit start, pr, cleanup, stale. Externe Befehle laufen über einen austauschbaren Runner; die Tests (tools/task/test_task.py, 35 Fälle) ersetzen git, gh und backlog durch Regeln über die Befehlszeile.
- Sperrliste K12 als blocked_reasons(): feste Pfade und Präfixe aus doc-5, Entities der Lerner-DB und von personal.db am Inhalt erkannt (@Entity, @Database, @DatabaseView, @TypeConverter, @Fts4, Migration in alter oder neuer Fassung), app/build.gradle.kts nur bei geänderten Zeilen zu signingConfig, versionCode, versionName, SPRACHGARTEN_. Gegenprobe an echten PRs: #139 (CLAUDE.md) ohne Label, #138 und #137 low-risk, wie tatsächlich vergeben.
- Die Backlog-CLI wird unter Windows über node und cli.js aufgerufen, nicht über backlog.cmd, damit cmd.exe Plantexte mit Anführungszeichen und Umbrüchen nicht zerlegt.
- Beim Ahead-Fall pusht start nur, wenn alle ungepushten Commits auf main ausschließlich backlog/ ändern; sonst Abbruch.
- pr schreibt die Entscheidung in die Zeile low-risk: der Beschreibung (Kopie im Temp-Verzeichnis), die Vorlage bleibt unverändert. Die übrigen low-risk-Bedingungen (Tests, lokales Review) prüft das Werkzeug nicht, sie bleiben beim Review.
- Freigaben: .claude/settings.json (Bash und PowerShell), .codex/rules/task.rules (prefix_rule nur für die vier Unterbefehle, geprüft mit codex execpolicy check). Die lokale Freigabe für branch -D sg-114-lesetext-anfrage ist aus der settings.local.json des Hauptordners entfernt (nicht versioniert).
- CI-Schritt Task tool tests; Guard-Test von Codex um Aufrufe des Werkzeugs ergänzt.
- stale gegen das echte Repo ausgeführt: 42 Worktrees gelistet, einer mit nicht committeten Änderungen markiert (sg-81.1).
- DoD #4 entfällt: keine UI-Änderung.
- low-risk: nein, der PR berührt CLAUDE.md, AGENTS.md, .claude/, .codex/ und .github/ (Sperrliste K12); der Entwickler merged.

### Review SG-147 (Projektmanager, 2026-12-29)

Geprüft: Branch sg-147-task-werkzeug, Stand 8c63c84

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok (AC2 siehe K13) |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | Hinweis |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | blockiert |

Blockierend:
- K13: Die Sperrlisten-Prüfung für `app/build.gradle.kts` erkennt Änderungen im Block `signingConfigs` nur, wenn die geänderte Zeile selbst `signingConfig`, `versionCode`, `versionName` oder `SPRACHGARTEN_` enthält (`RELEASE_MARKERS`, tools/task/task.py:62, `touches_release` Zeile 139-143). Szenario: Ein Branch ändert in app/build.gradle.kts:61-64 z. B. `keyAlias = releaseKeyAlias` zu `keyAlias = "x"` oder `storeFile = file(releaseStoreFile!!)` zu einem festen Pfad, oder die Bedingung `hasReleaseSigning`. Die Diff-Zeilen enthalten keinen Marker, `blocked_reasons` liefert `[]`, `task.py pr` setzt `low-risk` und schaltet `--auto --squash` ein. doc-5 K12 nennt aber ausdrücklich „Änderungen an `signingConfigs`“ als Sperrliste, AC2 verlangt `low-risk` nur ohne Treffer. Der Test `test_build_file_only_blocked_for_release_lines` (test_task.py:145) deckt nur Zeilen mit Marker ab. Abhilfe z. B.: Marker um `storeFile|storePassword|keyAlias|keyPassword|hasReleaseSigning|releaseStore|releaseKey` erweitern oder Hunks innerhalb des Blocks `signingConfigs { … }` erkennen, im Zweifel blockieren; Test für eine Zeile im Block ergänzen.

Hinweise:
- K4: Der Diff ändert keine Dateien unter app/, gradle/, *.gradle.kts oder .editorconfig; der Gradle-Lauf entfällt nach K4, laut Auftrag lief er trotzdem mit Exit 0. Eigener Lauf `python -B -m unittest discover -s .codex/hooks`: 5 Tests OK. `python -B -m unittest discover -s tools/task` blockiert der Bash-Wächter des Projektmanagers; Grundlage dafür ist der Lauf der umsetzenden Sitzung (35 OK) und der neue CI-Schritt „Task tool tests“ (.github/workflows/ci.yml).
- K7: CLAUDE.md, Abschnitt Secrets, sagt weiterhin „`git push` und destruktive Befehle fragen weiter nach“. Über die neue Freigabe `Bash(python tools/task/task.py:*)` laufen `git push origin main:main` (start) und `git branch -D` (cleanup) ohne Rückfrage. Das ist der Zweck von AC7, der Satz sollte es aber nennen, damit die Regel nicht widersprüchlich wirkt.
- K10: Der Wächter `.claude/hooks/projektmanager_bash_guard.py` erlaubt die neuen Tests unter tools/task nicht; dafür gibt es keinen Folge-Task.
- K13: `start` prüft ungepushte main-Commits mit `git diff --name-only -z origin/main main` mit Umbenennungserkennung (task.py:243). Eine Umbenennung von app/… nach backlog/… zeigt nur den neuen Pfad und würde gepusht. `changed_paths` nutzt bereits `--no-renames` (Zeile 290); dasselbe hier wäre konsistent.
- K13: `cleanup` ruft für einen Worktree, dessen Ordner fehlt (prunable), `git status` mit nicht vorhandenem cwd auf (task.py:435-436). `subprocess.run` wirft dann FileNotFoundError bzw. NotADirectoryError statt TaskError, die CLI endet mit Traceback statt „Abbruch:“. Der Zustand bleibt unverändert, weil das vor `branch -D` passiert. Dasselbe gilt für ein fehlendes gh oder node im PATH (Runner.run, Zeile 73).
- K13: `cleanup` akzeptiert irgendeinen MERGED-PR mit diesem Branchnamen und vergleicht den lokalen Branch-Stand nicht mit dem gemergten Kopf (`headRefOid`, task.py:421-426). Commits nach dem Merge gehen nicht sofort verloren (der Worktree bleibt losgelöst auf demselben Commit), wären aber nach dem Entfernen des Ordners nur noch im Reflog.
- K13: Bei vorhandenem PR pusht `pr` zuerst und warnt erst danach, wenn das Label `low-risk` nicht mehr zur Sperrliste passt (task.py:345-352). Bei aktivem Auto-Merge hält dann nur noch der Claude-Review (K12) den Merge auf. Vor dem Push abbrechen oder `--disable-auto` setzen wäre sicherer.
- K13: `front_matter` ist ein minimaler YAML-Leser (task.py:177-202). Verdoppelte einfache Anführungszeichen in einem Titel in Hochkommas (YAML-Escape) bleiben im PR-Titel verdoppelt. Selten, nur kosmetisch.
- Geprüft und ohne Befund: kein `--admin` im Code, Pushes aus `pr` nur nach `refs/heads/sg-…` (Branch per Regex geprüft, main ausgeschlossen), keine Löschung von Worktree-Ordnern (`stale` gibt nur Befehle aus), `start` committet per Pfadangabe nur die eigene Task-Datei und bricht bei ahead und behind zugleich vor jeder Änderung ab.

REVIEW-ERGEBNIS: BLOCKIERT

Nachbesserung nach Review (BLOCKIERT, Stand 8c63c84):
- K13 blockierend behoben: app/build.gradle.kts wird nicht mehr zeilenweise, sondern über release_sections() geprüft. Verglichen werden alte und neue Fassung der Blöcke signingConfigs und buildTypes, der Anweisung val hasReleaseSigning und aller Zeilen mit Version, Signierung oder Keystore-Feldern (Leerraum normalisiert). Gegenprobe an den letzten 12 Commits auf der Datei: alle 6 Auslieferungen blockiert, die 6 übrigen nicht. buildTypes ist bewusst mit drin (im Zweifel blockieren).
- Hinweise umgesetzt: --no-renames bei der Ahead-Prüfung; fehlender Worktree-Ordner und nicht ausführbare Programme brechen geordnet ab; cleanup verlangt, dass der lokale Branch auf dem headRefOid des gemergten PRs steht; bei einem bestehenden PR mit low-risk und Sperrlisten-Treffer werden vor dem Push --disable-auto und das Entfernen des Labels ausgeführt; YAML-Escape in einfach zitierten Titeln.
- K7: CLAUDE.md nennt im Abschnitt Secrets die Pushes und branch -D über die Werkzeug-Freigabe.
- K10: Der Bash-Wächter des projektmanager erlaubt jetzt python -B -m unittest discover -s tools/task (mit Test), die Agentenbeschreibung nennt den Lauf.
- tools/task: 40 Tests OK, .claude/hooks OK.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Neues Werkzeug tools/task/task.py führt Task-Start (Sync-Prüfung, Status, Commit nur der Task-Datei, Push, Branch und Worktree), PR (Push, Titel aus Task, low-risk und Auto-Merge nur ohne Treffer der K12-Sperrliste), Aufräumen nach dem Merge (MERGED-Prüfung, detach, branch -D, main aktualisieren) und eine Liste veralteter Worktrees mit Entfernungsbefehlen als je einen Befehl aus. Nie --admin, keine Umsetzungscommits auf main, keine Löschung von Worktree-Ordnern. 35 Unit-Tests in der CI, Freigaben für Claude Code und Codex, CLAUDE.md und AGENTS.md verweisen auf das Werkzeug.
<!-- SECTION:FINAL_SUMMARY:END -->
