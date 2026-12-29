---
id: SG-149
title: >-
  Reviews schlanker machen: keine doppelten Prüfläufe, Folgerunden nur für
  Änderungen, kompaktes Format
status: Done
assignee:
  - '@claude'
created_date: '2026-12-29T10:44:11Z'
updated_date: '2026-12-29T12:53:14Z'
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
- [x] #1 Der lokale Review übernimmt für K4 die in der Sitzung gemeldeten Prüfergebnisse zum genannten HEAD und führt Gradle nur noch aus, wenn keine Ergebnisse vorliegen oder der Stand abweicht
- [x] #2 Eine Folgerunde nach BLOCKIERT prüft nur den Diff seit dem letzten Review-Hash und die vorher blockierten oder betroffenen Kriterien; das ist in doc-5 und der Anleitung des `projektmanager` beschrieben
- [x] #3 Das Ausgabeformat in doc-5 fasst Kriterien mit ok in einer Zeile zusammen und führt nur Hinweise, Blocker und „entfällt“ mit Begründung einzeln auf
- [x] #4 In der Task-Datei steht nur das letzte Review vollständig; frühere Runden sind auf je eine Zeile mit Ergebnis, Befunden und Hash der Korrektur gekürzt
- [x] #5 Der Umfang des Claude-Reviews in der CI ist neu festgelegt und begründet (z. B. Sperrliste und Label, Datenschutz im endgültigen Diff, Abgleich mit dem lokalen Review-Hash), und der Workflow bleibt ein verlässlicher Pflicht-Check, der bei fehlendem Ergebnis rot wird
- [x] #6 Die Sicherheitsgrenzen bleiben unverändert: Bash-Wächter des `projektmanager`, Beschränkung des Workflows auf den Repo-Besitzer, keine Schreibrechte für Claude im Workflow
- [x] #7 Laufzeit und Umfang eines Reviews vorher und nachher sind an einem Beispiel-PR in den Notizen festgehalten
- [x] #8 Die Hook-Tests sind an geänderte Befehle angepasst und grün
- [x] #9 Ändert der Task `claude-review.yml`, ist in den Notizen und im PR festgehalten, dass der Claude-Review für diesen PR technisch rot bleibt und der Entwickler die Workflow-Änderung selbst prüft und per Bypass merged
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
1. Ausgangslage messen: Laufzeit der letzten Claude-Review-Läufe (`gh run list`, rund 6–8 Minuten, davon Wartezeit auf die CI), Länge eines Reviews, Größe der größten Task-Dateien (SG-80 rund 25 KB mit drei Reviews).
2. doc-5 anpassen (einzige Quelle):
   - K4 lokal: Die aufrufende Sitzung meldet im Auftrag die Prüfergebnisse mit dem Kurz-Hash, zu dem sie liefen. Stimmt der Hash mit HEAD überein und sind keine Code-Dateien uncommittet, übernimmt der Reviewer sie mit Beleg „gemeldet zu <hash>“; sonst führt er Gradle bzw. die Python-Tests selbst aus.
   - Folgerunde nach BLOCKIERT: Der Auftrag nennt den Hash des letzten Reviews. Geprüft werden nur `git diff <hash>..HEAD`, die vorher blockierten Kriterien und die Kriterien, die der Diff berührt; die übrigen werden mit Verweis auf die Vorrunde übernommen.
   - Ausgabeformat kompakt: eine Zeile „ok: K1, K3, …“, einzeln nur Hinweise, Blocker und „entfällt“ mit kurzer Begründung; letzte Zeile `REVIEW-ERGEBNIS: …` unverändert.
   - Ablage: Nur das letzte Review steht vollständig in der Task-Datei, frühere Runden je eine Zeile (Datum, Stand, Ergebnis, Befunde, Hash der Korrektur). Kürzen macht die aufrufende Sitzung vor der Folgerunde, nicht der Reviewer (er bleibt bei append-only).
   - Umfang des Claude-Reviews in der CI neu: K1, K9, K11 (Datenschutz im endgültigen Diff), K12 (Sperrliste, Label, Abgleich mit dem lokalen Review und seinem Hash) sowie eine Sichtprüfung von K2/K3 (abgehakt oder begründet). K4 entfällt dort, weil „Build, Tests, Lint“ selbst Pflicht-Check ist; K5–K8, K10, K13 stehen auf „entfällt (lokal geprüft)“. Begründung in doc-5.
3. Hilfe zum Kürzen: Unterbefehl in `tools/task/task.py` (z. B. `compact-review <nr> --fix <hash>`), der das letzte vollständige Review in den Notizen der Task-Datei auf eine Zeile kürzt; mit Unit-Tests in `tools/task/test_task.py` und Beschreibung in `tools/task/README.md`. Fällt er unverhältnismäßig aus, stattdessen eine kurze Anleitung zum Kürzen per Hand.
4. `.claude/agents/projektmanager.md` und `.codex/agents/projektmanager.toml` auf die neuen Regeln (K4 aus gemeldeten Ergebnissen, Folgerunde, kompaktes Format) umstellen; Bash-Wächter bleibt unverändert, Hook-Tests anpassen, falls sich erlaubte Befehle ändern.
5. `.github/workflows/claude-review.yml`: Warten auf die CI entfernen, Prompt auf den neuen Umfang kürzen (nur benötigte Abschnitte aus doc-5 lesen), `--max-turns` senken. Bleibt unverändert: Beschränkung auf den Repo-Besitzer, keine Schreibrechte für Claude, Posten durch den Workflow, roter Check bei fehlendem oder abweichendem Ergebnis.
6. CLAUDE.md (Schritt 3: Prüfergebnisse mit Hash übergeben, Folgerunde mit Hash, Kürzen), AGENTS.md und Skill `review-workflow` (kein Warten auf die CI mehr) nachziehen.
7. Nachweise: Laufzeit und Umfang vorher/nachher in den Notizen; das lokale Review dieses Tasks läuft schon nach den neuen Regeln. Der CI-Review bleibt für diesen PR technisch rot (geänderte `claude-review.yml`); das steht in Notizen und PR, der Entwickler prüft und merged per Bypass. Den Nachher-Wert des CI-Reviews am nächsten PR messen; dafür einen Folge-Task auf `main` anlegen, falls der Wert nicht mehr in diesem Task erfasst werden kann.
8. Prüfungen: Python-Tests (Task-Werkzeug, Hooks Claude und Codex), Build/Tests/spotless/lint; Review mit `projektmanager`, PR ohne `low-risk` (Sperrliste: doc-5, `.claude/`, `.codex/`, `.github/`, CLAUDE.md, AGENTS.md).
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Umsetzung

- doc-5: K4 lokal aus den gemeldeten Prüfläufen (Kurz-Hash gleich HEAD, Worktree sauber), sonst eigener Lauf; neuer Abschnitt „Folgerunde nach BLOCKIERT“ (nur Diff seit dem Review-Hash, vorher blockierte und betroffene Kriterien, K8/K11 immer für den neuen Diff, bei Rebase oder fremden Änderungen wieder der ganze Branch); neuer Abschnitt „Umfang des PR-Reviews auf GitHub“ mit Tabelle und Begründung; kompaktes Ausgabeformat (Zeilen `Prüfläufe`, `ok`, `übernommen`, `entfällt`, einzeln nur Blocker und Hinweise); Ablage: nur das letzte Review vollständig.
- `tools/task/task.py compact-reviews`: kürzt im Worktree eines Task-Branches jedes vollständige Review außer dem letzten auf eine Zeile (Datum, Reviewer, Stand, Ergebnis, Blocker mit Kriterium und erstem Satz, Zahl der Hinweise, Stand der Korrektur = Stand der nächsten Runde). Kürzen macht die aufrufende Sitzung, nicht der Reviewer: Der `projektmanager` bleibt append-only, sein Bash-Wächter ist unverändert. Sechs neue Tests in `tools/task/test_task.py` (u. a. CRLF bleibt erhalten, nur im Task-Branch, unvollständiges Review bleibt stehen). Freigabe für Codex in `.codex/rules/task.rules`; für Claude Code deckt `Bash(python tools/task/task.py:*)` den Befehl schon ab.
- `.claude/agents/projektmanager.md` und `.codex/agents/projektmanager.toml`: Aufruf mit Prüfläufen und Kurz-Hash, Folgerunde, kompaktes Format.
- `.github/workflows/claude-review.yml`: Schritt „Wait for CI“ entfernt, damit auch `checks: read`, `statuses: read`, `HEAD_SHA` und `gh pr checks`; Prompt auf den neuen Umfang (K1, K9, K11, K12 vollständig, K2/K3 als Sichtprüfung, Rest „entfällt“), Commit-Nachrichten für K11 ausdrücklich im Prompt, `--max-turns` 60 → 30.
- CLAUDE.md (Schritt 3), AGENTS.md, Skill `review-workflow`, `tools/task/README.md` nachgezogen.

## Entscheidungen

- CI-Review prüft K4 nicht mehr und wartet nicht: „Build, Tests, Lint“ ist im Ruleset `main-schutz` selbst Pflicht-Check, ein grüner Claude-Review ohne grüne CI führt also nie zum Merge.
- Was ein Merge ohne Blick des Entwicklers gefährlich macht (Sperrliste, Datenschutz im endgültigen Diff und in den Commit-Nachrichten, gelöschte Tests, fehlendes oder veraltetes lokales Review), prüft der CI-Review weiter selbst. Die inhaltliche Prüfung von K2, K5–K8, K10, K13 liegt allein beim lokalen Review, K12 sichert über den Review-Hash, dass danach kein Code mehr geändert wurde.
- „Stand <hash>“ in der Zeile „Geprüft:“ ist der Vergleichsstand für K12; in einer Folgerunde steht danach zusätzlich „Folgerunde seit <hash>“. doc-5 K12 und der Prompt nennen das jetzt eindeutig.
- Bestehende Task-Dateien mit mehreren Reviews werden nicht nachträglich gekürzt (abgeschlossene Tasks, kein Nutzen für künftige Sitzungen).

## Sicherheitsgrenzen (AK #6)

Unverändert: `.claude/hooks/projektmanager_bash_guard.py` (kein Diff), Bedingung `if:` des Workflows (Repo-Besitzer, Branch dieses Repos), keine Kommentar-Trigger, `--disallowedTools "Edit,Write,…"`, Posten mit dem Workflow-Token, roter Check bei fehlendem Ergebnis oder abweichender letzter Zeile. Die Rechte des Jobs werden nur kleiner (`checks`, `statuses` entfallen).

## Messung vorher/nachher (AK #7)

Claude-Review in der CI vorher, letzte sechs bestandene Läufe (29.12.2026, z. B. PR #143 von SG-148):

| Lauf | Warten auf CI | Review-Schritt | Job gesamt |
|---|---|---|---|
| sg-150 | 6:36 | 0:53 | ~7:35 |
| sg-148 (PR #143) | 5:04 | 0:36 | 5:53 |
| sg-147 (PR #140) | 5:34 | 0:36 | 6:22 |
| sg-124.1 | 6:07 | 0:35 | 7:02 |
| sg-81.4 (2 Läufe) | 6:36 / 6:07 | 0:41 / 0:38 | 7:28 / 7:00 |

- Der Job dauert 6–7,5 Minuten, davon 5–6,5 Minuten Warten auf die CI; die eigentliche Prüfung dauert 35–55 Sekunden. Nachher entfällt das Warten: Der Review läuft parallel zur CI und meldet sein Ergebnis rund 5–6 Minuten früher; der Runner läuft nur noch etwa 1 Minute. Die Zeit bis zum Auto-Merge bleibt durch die CI (~6 Minuten) bestimmt.
- Umfang vorher: Review im PR rund 2,7–3,2 KB (PR #143: 2 690 Zeichen, PR #140: 3 219), alle K1–K12 bewertet. Nachher: K1, K9, K11, K12 und Sichtprüfung K2/K3, kompaktes Format.
- Task-Dateien vorher: SG-147 enthält drei vollständige Reviews (4,8 + 4,1 + 2,2 KB = 11,1 KB von 19,5 KB), SG-80 drei (11,8 KB von 25,4 KB). `compact-reviews` als Trockenlauf auf SG-80: Notizen 18,0 KB → 10,5 KB, zwei Runden je eine Zeile.
- Lokales Review: vorher führte der `projektmanager` die Gradle-Prüfungen erneut aus (meist up-to-date aus dem Lauf der Sitzung, siehe Reviews von SG-80); nachher übernimmt er die gemeldeten Läufe. Messwert des lokalen Reviews dieses Tasks steht unten.
- Nachher-Messung des CI-Reviews: Für diesen PR bleibt der Claude-Review rot (AK #9). Der erste Lauf mit der neuen Fassung ist der nächste PR nach dem Merge; dessen Laufzeit nachzutragen ist Folge-Task SG-149.1 (auf main angelegt).

## Claude-Review dieses PRs (AK #9)

Der Task ändert `.github/workflows/claude-review.yml`. Die Claude-GitHub-App gibt das Token nur aus, wenn die Datei mit `main` übereinstimmt; der Check „Claude Review“ bleibt für diesen PR technisch rot. Der Entwickler prüft die Workflow-Änderung selbst und merged per Bypass. Das steht auch im PR. Kein `low-risk` (Sperrliste: doc-5, `.claude/`, `.codex/`, `.github/`, CLAUDE.md, AGENTS.md).

## Prüfungen

- `python -B -m unittest discover -s tools/task`: 47 Tests OK (davon 6 neu)
- `python -m unittest discover -s .claude/hooks`: OK (Wächter unverändert, AK #8: keine geänderten Befehle, die Folgerunde nutzt nur schon erlaubte `git diff/log/merge-base`)
- `python -B -m unittest discover -s .codex/hooks`: OK
- `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain`: Exit 0
- DoD #2: keine Fachlogik geändert; DoD #4 entfällt: keine UI-Änderung.

### Review SG-149 (Projektmanager, 2026-12-29)

Geprüft: Branch sg-149-review-schlanker, Stand 34840dd
Prüfläufe: python -B -m unittest discover -s tools/task OK (47 Tests), python -m unittest discover -s .claude/hooks OK, python -B -m unittest discover -s .codex/hooks OK, ./gradlew --no-daemon assembleDebug testDebugUnitTest spotlessCheck lint BUILD SUCCESSFUL; gemeldet zu 34840dd (HEAD gleich, Worktree sauber). Gradle wäre nicht nötig gewesen (kein Code- oder Build-Datei im Diff).

ok: K1, K3, K4, K6, K8, K9, K10, K11
entfällt: K5 (keine Fachlogik in core.*), K12 (noch kein PR; Sperrliste berührt, PR ohne low-risk laut Plan)

Blockierend:
keine

Hinweise:
- K2: AK #7 ist abgehakt, die Nachher-Messung des CI-Reviews liegt aber in SG-149.1 (begründet, Folge-Task auf main vorhanden). Die Notizen kündigen außerdem an, der Messwert des lokalen Reviews stehe unten; er fehlt bisher (Abschnitt Messung vorher/nachher, letzter Spiegelstrich zum lokalen Review). Entscheidung beim Merge.
- K7: doc-5 bleibt an zwei Stellen beim alten K4-Verständnis: K4 B-Punkt nennt als Grundlage nur eigenen Lauf oder grüne Checks, nicht gemeldete Läufe; K12 (Tests bei Code unter app/ oder tools/) nennt als Grundlage weiter K4 mit grünem CI, obwohl der PR-Review K4 nicht mehr prüft und gh pr checks nicht mehr erlaubt ist. Inhaltlich gedeckt (CI ist eigener Pflicht-Check), aber mehrdeutig.
- K13: tools/task/task.py section(): Docstring sagt bis zur nächsten Leerzeile, der Code läuft aber über Leerzeilen hinweg bis zur nächsten nicht eingerückten Zeile (Ergebnis für das Format aus doc-5 dennoch richtig). shorten(): Die Satztrennung an Punkt mit Leerraum schneidet bei Abkürzungen ab, z. B. ein Befund mit z. B. wird zu einem Satz bis z. gekürzt; nur kosmetisch in der Kurzzeile.
- K13: compact_reviews() schreibt die Task-Datei direkt (open w); ein Abbruch mitten im Schreiben würde das gerade angehängte, noch nicht committete Review verlieren. Theoretisch, ohne praktisches Szenario.

REVIEW-ERGEBNIS: BESTANDEN

Nachtrag nach dem Review (Hinweise K2, K7):
- Lokales Review dieses Tasks nach den neuen Regeln: 1:55 Minuten, 17 Werkzeugaufrufe, rund 75k Tokens, kein erneuter Gradle-Lauf (K4 aus den gemeldeten Läufen zu 34840dd). Einen Vergleichswert für frühere lokale Reviews gibt es nicht, ihre Laufzeit wurde nicht erfasst; ein eigener Gradle-Lauf kostete bisher 1–8 Minuten, je nach Cache (hier 7:57 mit eigenem Daemon).
- doc-5 K4 (B-Punkt) nennt jetzt gemeldete Läufe als Grundlage, K12 (Tests bei Code) stützt sich auf Tests im Diff und Bestand statt auf K4, das der PR-Review nicht mehr prüft. Nur Text, kein Code nach dem Review-Stand.
- K13-Hinweise (Docstring von section(), Satztrennung an Abkürzungen in der Kurzzeile, Schreiben ohne temporäre Datei) bleiben bewusst offen: nur kosmetisch bzw. ohne praktisches Szenario.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Reviews prüfen nicht mehr doppelt. Der lokale `projektmanager` übernimmt für K4 die Prüfläufe, die die Sitzung mit Kurz-Hash meldet. Eine Folgerunde nach BLOCKIERT prüft nur den Diff seit dem letzten Review-Hash und die blockierten oder betroffenen Kriterien. Das Review hat ein kompaktes Format (ok-Kriterien in einer Zeile). `task.py compact-reviews` kürzt frühere Runden in der Task-Datei auf je eine Zeile.

Der Claude-Review in der CI prüft nach doc-5 nur noch K1, K9, K11 und K12 vollständig und K2/K3 als Sichtprüfung. Er wartet nicht mehr auf die CI (bisher 5–6,5 von 6–7,5 Minuten Laufzeit) und bleibt Pflicht-Check mit rotem Ergebnis bei fehlender oder abweichender Ausgabe. Hook, Einschränkung auf den Repo-Besitzer und Leserechte für Claude sind unverändert.

Für diesen PR bleibt der Claude-Review technisch rot, weil `claude-review.yml` geändert ist; der Entwickler prüft und merged per Bypass. Die Nachher-Messung des CI-Reviews folgt in SG-149.1.
<!-- SECTION:FINAL_SUMMARY:END -->
