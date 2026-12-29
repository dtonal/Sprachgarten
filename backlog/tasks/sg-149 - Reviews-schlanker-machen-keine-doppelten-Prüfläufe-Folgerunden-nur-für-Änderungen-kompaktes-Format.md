---
id: SG-149
title: >-
  Reviews schlanker machen: keine doppelten Prüfläufe, Folgerunden nur für
  Änderungen, kompaktes Format
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-29T10:44:11Z'
updated_date: '2026-12-29T12:22:49Z'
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
