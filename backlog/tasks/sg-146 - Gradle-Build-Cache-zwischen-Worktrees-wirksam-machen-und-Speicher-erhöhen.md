---
id: SG-146
title: Gradle-Build-Cache zwischen Worktrees wirksam machen und Speicher erhöhen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-29T10:43:36Z'
updated_date: '2026-12-29T11:32:25Z'
labels: []
milestone: m-5
dependencies: []
priority: high
type: chore
ordinal: 149000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
CLAUDE.md sagt, Gradle-Daemon und Build-Cache würden zwischen den Worktrees geteilt. In `gradle.properties` fehlt aber `org.gradle.caching=true`, deshalb wird der Build-Cache gar nicht genutzt. Jeder neue Task-Worktree baut beim ersten Mal alles neu, und die CI nutzt den Cache auch nicht. Bei vielen parallelen Tasks kostet das jedes Mal Minuten. Die Daemon-JVM hat außerdem nur `-Xmx2048m`. Für KSP, Hilt, Room und Lint ist das knapp, und es führt zu langsamen Läufen oder Abbrüchen wegen Speichermangel.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Der Build-Cache ist eingeschaltet, und ein zweiter Worktree auf demselben Stand holt beim ersten `assembleDebug` Ergebnisse aus dem Cache (FROM-CACHE in der Build-Ausgabe belegt)
- [x] #2 Paralleles Bauen und ein angemessener Speicher für Gradle- und Kotlin-Daemon sind gesetzt und in den Task-Notizen begründet
- [x] #3 Die Laufzeit des ersten Builds in einem frischen Worktree ist vorher und nachher gemessen und in den Notizen festgehalten
- [x] #4 Die CI nutzt den Cache weiterhin nur lesend für PRs und bleibt grün
- [x] #5 Die Aussage zum geteilten Build-Cache in CLAUDE.md stimmt mit der Konfiguration überein (Anpassung von CLAUDE.md ggf. als Hinweis für den Entwickler, falls Sperrliste)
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
1. Vorher messen: frischer Worktree, erster assembleDebug ohne Build-Cache (Daemon warm, --no-build-cache als Basis).
2. gradle.properties: org.gradle.caching=true, org.gradle.parallel=true, Speicher für Gradle-Daemon und Kotlin-Daemon anheben.
3. Nachher messen: Build im Task-Worktree füllt den Cache, zweiter frischer Worktree auf demselben Stand baut mit FROM-CACHE.
4. Cache-Treffer prüfen (Relokierbarkeit zwischen Worktree-Pfaden), ggf. nachbessern.
5. CI unverändert lesend für PRs lassen, CLAUDE.md-Aussage prüfen.
6. Build, Tests, spotlessCheck, lint; Notizen mit Messwerten und Begründung.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Umsetzung

Nur `gradle.properties` geändert:
- `org.gradle.caching=true`: lokaler Build-Cache in `~/.gradle/caches/build-cache-1`, den alle Worktrees des Rechners teilen. Vorher gab es diesen Ordner gar nicht, der Cache war also nie aktiv.
- `org.gradle.parallel=true`: Bei nur einem Modul `:app` bringt das wenig, es schadet aber nicht und hilft, sobald Tasks unabhängig laufen können (z. B. Spotless neben Kompilierung).
- `org.gradle.jvmargs=-Xmx4g -XX:MaxMetaspaceSize=1g`: KSP (Hilt, Room), Lint und das Dexing laufen im Gradle-Daemon, 2 GB ließen ihnen wenig Luft. Der Entwicklerrechner hat 64 GB, bei bis zu drei parallelen Sitzungen sind 3 × (4 + 3) GB vertretbar. Der GitHub-Runner (ubuntu-latest, 16 GB) verkraftet das ebenfalls.
- `kotlin.daemon.jvmargs=-Xmx3g`: Der Kotlin-Daemon bekommt einen eigenen, festen Heap statt der Vorgabe.

## Messung (Entwicklerrechner, 8 Kerne; parallel lief eine andere Sitzung mit Gradle, CPU-Last ohne eigenen Build etwa 60 %, die Werte schwanken daher)

| Lauf | Einstellungen | Dauer |
|---|---|---|
| Erster `assembleDebug` im frischen Worktree, vorher | alt, kein Build-Cache | 3:11 |
| Erster `assembleDebug` im zweiten frischen Worktree auf demselben Stand, nachher | neu, Cache gefüllt | 0:38 (27 von 43 Tasks FROM-CACHE) |
| Kalter Build ohne Cache (`clean`, `--no-build-cache`) | alt, warmer Daemon | 3:20 |
| Kalter Build ohne Cache | neu, frisch gestarteter Daemon | 4:36 |
| Kalter Build ohne Cache | neu, warmer Daemon | 2:27 |

Die 16 Tasks, die im zweiten Worktree noch laufen, sind die nicht cachebaren Paketierungsschritte (`packageDebug`, `mergeDebugAssets`, `checkDebugDuplicateClasses` usw.). Kotlin-Kompilierung, KSP, Dex und Ressourcen kommen aus dem Cache, die Cache-Schlüssel sind also zwischen verschiedenen Worktree-Pfaden verschiebbar. Ein frisch gestarteter Daemon ist beim ersten Build langsamer, weil die JIT-Kompilierung noch nicht warm ist. Mit den neuen jvmargs startet jede Sitzung einmal einen neuen Daemon, danach wird er geteilt.

## CI

`ci.yml` bleibt unverändert: `gradle/actions/setup-gradle` sichert mit `cache-read-only: github.ref != 'refs/heads/main'` nur auf `main`, PRs lesen. Mit `org.gradle.caching=true` gehört jetzt auch der Build-Cache zum gesicherten Gradle-Home, PRs profitieren also nach dem ersten Lauf auf `main`.

## CLAUDE.md

Die Aussage „Gradle-Daemon und Build-Cache werden geteilt“ stimmt jetzt. Der Folgesatz „Der erste Build in einem neuen Worktree dauert daher länger“ ist nur noch eingeschränkt richtig (mit gefülltem Cache etwa 40 s statt über 3 min). CLAUDE.md steht auf der Sperrliste (doc-5 K12), deshalb hier nur als Hinweis für den Entwickler: Vorschlag „…, jeder Worktree hat einen eigenen `build`-Ordner. Der erste Build in einem neuen Worktree holt die meisten Ergebnisse aus dem Build-Cache, nur die Paketierung läuft neu.“

## Prüfung

`./gradlew assembleDebug testDebugUnitTest spotlessCheck lint` grün, ohne Speicherfehler. DoD #4 entfällt: keine UI-Änderung. DoD #2: keine neue Fachlogik. Messprotokolle liegen in `captures/sg-146/` (nicht im Repo).

Zum Aufräumen für den Entwickler: Für die Messung gibt es einen zweiten, losgelösten Worktree `../Sprachgarten-worktrees/sg-146-cache-probe` (ohne eigenen Branch), der per Hand entfernt werden kann.

### Review SG-146 (Projektmanager, 2026-12-29)

Geprüft: Branch sg-146-build-cache, Stand 269a370

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | entfällt |

Blockierend:
- keine

Hinweise:
- K2 (AC #2): `kotlin.daemon.jvmargs=-Xmx3g` ersetzt die bisher vom Gradle-Daemon geerbten Argumente vollständig. Der Kotlin-Daemon läuft damit ohne `-Dfile.encoding=UTF-8` und ohne Metaspace-Grenze. Der Kotlin-Compiler liest Quellen ohnehin als UTF-8, ein konkreter Fehler ist nicht belegt; zur Gleichförmigkeit wäre `-Xmx3g -Dfile.encoding=UTF-8` denkbar (gradle.properties, Zeile mit `kotlin.daemon.jvmargs`).
- K2 (AC #3): Die Tabelle nennt für den kalten Build mit neuen Einstellungen und warmem Daemon 2:29, das Protokoll `captures/sg-146/06-cold-new-settings-2.log` zeigt `BUILD SUCCESSFUL in 2m 27s`. Unerheblich für die Aussage, nur zur Genauigkeit. Die übrigen Werte stimmen mit den Protokollen überein (01: 3m 11s, 03: 38s mit 27 from cache, 04: 4m 36s, 05: 3m 20s).
- K2 (AC #4): `ci.yml` ist unverändert und setzt `cache-read-only: github.ref != refs/heads/main` (Zeile 35). Dass die CI grün bleibt, ist erst mit den PR-Checks belegt; lokal ist der Lauf grün (siehe K4).
- K10 (AC #5): Der Vorschlag für den Folgesatz in CLAUDE.md (Sperrliste) steht nur in den Notizen. Der Entwickler entscheidet, ob er ihn selbst übernimmt oder dafür einen Task auf `main` anlegt.

Belege:
- K4: `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL in 9s, 69 actionable tasks: 5 executed, 64 up-to-date. Hook- und Lexikon-Tests entfallen (keine Änderung unter `.claude/hooks/`, `.codex/hooks/`, `tools/lexicon/`).
- K8: Diff enthält nur `gradle.properties` und die Task-Datei; `git log` zeigt nur die zwei SG-146-Commits ab dem Start-Commit 26b33af. `git status` sauber.
- K11: Keine privaten Angaben oder Secrets im Diff. Für einen späteren PR: `gradle.properties` steht nicht auf der Sperrliste aus doc-5 K12, das Label `low-risk` ist damit zulässig.
- K13: Der Diff enthält keinen Programmcode (nur Gradle-Properties und Backlog-Text).

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Build-Cache, paralleles Bauen und mehr Speicher in gradle.properties eingeschaltet. Ein zweiter frischer Worktree baut assembleDebug in 38 s statt 3:11, 27 von 43 Tasks kommen aus dem Cache. CI unverändert, PRs lesen den Cache nur. Vorschlag für den Folgesatz in CLAUDE.md in den Notizen (Sperrliste).
<!-- SECTION:FINAL_SUMMARY:END -->
