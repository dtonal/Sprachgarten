# Sprachgarten

Android-App zum Vokabellernen (Spanisch `es-ES`, Schwedisch `sv-SE`) für den Eigengebrauch, Installation per APK. Das MVP enthält nur Spanisch. Vision und MVP: doc-2, Architektur mit Begründungen: doc-3 (`backlog/docs/konzept/`, bei Bedarf lesen).

## Bei Bedarf laden

Skills unter `.claude/skills/<name>/SKILL.md` (Codex liest sie per Pfad):

- `geraetepruefung`: vor jeder Prüfung im Emulator (Pool, Screenshots, Instrumentierung).
- `aufraeumen`: beim Warten auf den Merge, danach oder wenn ein Worktree-Ordner sich nicht löschen lässt.
- `auslieferung`: bei einem Auslieferungs-Task oder jeder Änderung an `versionCode`/`versionName` (doc-10).
- `lexikon`: bei Arbeit an `tools/lexicon`, am Lexikon-Asset, am Schema der Lexikon-DB oder an der Anreicherung.
- `ki-funktionen`: bei Änderungen an `core.ai`, `core.data.content`, `di/AiClientModule` oder `assets/ai/`.
- `secrets`: bei Signierung, Release-Build, Review-Token, KI-Keys oder deren Wartung.
- `review-workflow`: bei rotem Check, nachträglicher Label-Änderung, Änderungen unter `.github/` oder am Ruleset.

Backlog.md: Die Übersicht (`backlog://workflow/overview` bzw. `get_backlog_instructions`) nur laden, wenn Tasks angelegt, aufgeteilt oder archiviert werden oder unklar ist, ob Arbeit ein Task wird; dann auch den passenden Leitfaden (`task-creation` usw.). Für Start, Umsetzung und Abschluss gilt der Ablauf unten.

## Befehle

```
./gradlew assembleDebug          # Build
./gradlew testDebugUnitTest      # Unit-Tests (JVM), inkl. Architektur-Test
./gradlew spotlessCheck          # Formatierung/Stil prüfen (ktlint + Compose-Regeln)
./gradlew spotlessApply          # Formatierung automatisch korrigieren
./gradlew lint                   # Android Lint
./gradlew recordRoborazziDebug   # Referenzbilder der Screenshot-Tests neu aufnehmen
python -B -m unittest discover -s tools/task      # Task-Werkzeug
python -B -m unittest discover -s tools/docs      # Index der Konzeptdokumente
python -m unittest discover -s .claude/hooks      # Hook projektmanager
python -B -m unittest discover -s .codex/hooks    # Hook Codex
```

- UI-Änderungen sind erst fertig, wenn sie nachgewiesen sind, nicht schon nach grünem Build:
  - Screenshot-Test (SG-150) reicht für Layout, Texte und Zustände eines einzelnen Screens in hell und dunkel, wenn der Screen nur aus übergebenem Zustand rendert. `testDebugUnitTest` vergleicht mit `app/src/test/screenshots/` (Hilfe `Screenshots.captureScreen` in `core.ui`, Einzelheiten im README dort); nach `recordRoborazziDebug` die geänderten Bilder ansehen.
  - Emulator (Skill `geraetepruefung`, nur über `tools/emulator/pool.py`) bleibt nötig für Abläufe über mehrere Screens, Audio und Sprachausgabe, Kamera und Fotos, Hintergrundarbeit, Anbindung an andere Apps, Berechtigungen, Tastatur und Eingabe, Animationen sowie alles, was an der echten Datenbank oder an Geräteeinstellungen hängt.
- Projektweite Definition of Done: `definition_of_done` in `backlog/config.yml`; vor dem Abschluss eines Tasks alle Punkte prüfen.
- Ändert ein Task auf dem Gerät etwas spürbar, ergänzt er `CHANGELOG.md` unter „Noch nicht ausgeliefert“. Nur der Task einer Auslieferung erhöht die Version.
- CI (`.github/workflows/ci.yml`) führt dieselben Prüfungen aus; Status mit `gh pr checks`. Sie nutzt keine Secrets und lädt keine APK hoch.

## Architekturregeln

- Ein Gradle-Modul `:app`, Basis-Package `de.dtonal.sprachgarten`.
- MVVM mit unidirektionalem Datenfluss: Compose-Screens beobachten `StateFlow` aus ViewModels, Logik in Use-Cases/Services, Datenzugriff in Repositories. DI mit Hilt.
- Packages: `core.{model,learner,srs,session,data,audio,ai,ui}`, `lang.{api,es,sv}`, `di`.
- Abhängigkeitsregel: `core` kennt nur `lang.api`, nie `lang.es` oder `lang.sv`. `lang.es` und `lang.sv` nutzen nur `lang.api` und `core.model`. Nur `di` kennt die konkreten Sprachmodule. `ArchitectureTest` (Konsist, prüft Imports) lässt `testDebugUnitTest` bei Verstoß fehlschlagen; Sprachmodule nie per voll qualifiziertem Namen ohne Import referenzieren, das erkennt der Test nicht.
- Fachlogik (`core.model`, `core.learner`, `core.srs`, `core.session`) bleibt frei von Android- und UI-Abhängigkeiten und wird mit JVM-Unit-Tests getestet.
- Vier Room-Datenbanken (doc-3 E7, E9, E20): Die schreibgeschützte Lexikon-DB wird bei Updates aus dem Asset ersetzt. `personal.db` hält eigene spanische Vokabeln mit stabiler UUIDv4 und die Lexikon-Wünsche aus Fotos (doc-13 P5). Die Lerner-DB speichert zu Wörtern nur IDs, nie Wortinhalte (Vormerkungen mit Reihenfolge, pausierte und gesperrte Wörter, doc-4 R5.1), dazu KI-Protokoll, Lesedaten, Meldungen und die Freischaltung von „Lesen“. Lerner-DB und `personal.db` nur mit echten Migrationen ändern, nie destruktiv, beide samt WAL sichern. `content.db` (doc-12 I12) ist ein verwerfbarer Zwischenspeicher für KI-Inhalte ohne Backup.
- Training und Fortschritt funktionieren immer offline. Internet-Berechtigung nur für die KI-Funktionen (doc-3 E16, SG-74), kein Backend; ohne Netz, ohne Key oder bei Fehlern läuft das Training vollständig mit dem Lexikon (doc-12 I9).
- Sprachausgabe nur über `core.audio`, KI nur über `core.ai` und `AiService`; der Rest der App kennt keinen Anbieter. Debug-Build, Unit-Tests, Emulator und CI nutzen nie die echte API (Skill `ki-funktionen`).
- Lexikon-Asset aus `tools/lexicon/build_db.py`, ins Repo nur das Testlexikon; ändert sich das Room-Schema der Lexikon-DB, Tool und Testlexikon im selben PR anpassen (Skill `lexikon`).
- Review-Subagent `projektmanager` unter `.claude/agents/`, sein Bash-Wächter unter `.claude/hooks/`. Codex arbeitet nach denselben Regeln: Einstieg `AGENTS.md`, Konfiguration, Reviewer und Hook unter `.codex/` (SG-69).

## Konventionen

- Code, Bezeichner und Kommentare auf Englisch. Backlog, Dokumente und diese Datei auf Deutsch.
- Tasks, Notizen und Reviews verweisen auf Abschnitte (`doc-12 I4.1`, `doc-16 8.2`), nicht auf ganze Dokumente; das gilt auch für neue Tasks. Konzeptdokumente über 20 KB beginnen mit einem Index der Abschnitte: erst dort nachsehen, dann nur den Abschnitt lesen. Neue oder umbenannte Überschriften im Index nachtragen (`tools/docs/check_index.py`).
- UI-Texte nur über `strings.xml`. Versionen und Abhängigkeiten nur über `gradle/libs.versions.toml`.
- Kotlin-Stil: ktlint (`ktlint_official`) mit Compose-Regeln, konfiguriert in `.editorconfig`. Unit-Tests mit JUnit 4, Coroutines mit `kotlinx-coroutines-test`.

## Arbeitsablauf pro Task

Ein Task = ein Branch = ein Worktree = ein Squash-Merge-PR.

- Branch `sg-<nr>-<kurztitel>` (klein, Bindestriche, ohne Umlaute), Worktree `../Sprachgarten-worktrees/<branch>`, nie im Projektordner.
- Der Hauptordner bleibt auf `main`. Dort nur Backlog-Pflege ohne Umsetzung committen und sofort pushen; dabei nur die eigenen Dateien stagen (`git add <datei>`, nie `git add backlog/` oder `-A`) und vorher Status und Assignee erneut prüfen. Neue Tasks, auch Folge-Tasks, immer im Hauptordner auf `main` anlegen.
- Commit-Nachricht `SG-<nr>: <Titel>`, Details als Aufzählung im Body; die Task-Datei wird mit der Umsetzung committet.
- Start, PR und Aufräumen nur über `tools/task/task.py` (Verhalten im Einzelnen: `tools/task/README.md`; bricht bei verletzter Vorbedingung ab, ruft nie `--admin` auf, löscht keine Worktree-Ordner):
  1. **Start** im Hauptordner: `python tools/task/task.py start <nr> <kurztitel> --plan-file <datei>` (Codex: `--agent codex`; Plan als UTF-8-Datei im Scratchpad). Setzt Status, Assignee und Plan auf `main`, pusht, legt Branch und Worktree an. Bricht es ab, weil `main` ahead und behind ist, den Entwickler fragen. Abgebrochene Tasks auf `main` wieder auf To Do setzen.
  2. **Umsetzen** direkt im Worktree (Hauptordner nicht anfassen, neue Sitzung nur für neu angelegte Subagenten); Build, Tests, Lint, UI im Emulator.
  3. **Abschließen** im Branch: Akzeptanzkriterien und DoD abhaken oder in den Notizen als „entfällt“ begründen, Abschlusszusammenfassung, Status Done. Committen, dann den Subagenten `projektmanager` mit Task-Nummer, absolutem Worktree-Pfad und den eigenen Prüfläufen samt Kurz-Hash aufrufen (er wiederholt sie dann nicht); er prüft nach doc-5 und hängt das Review an die Notizen. Bei „BLOCKIERT“ beheben, committen und eine Folgerunde mit „Folgerunde seit <Review-Hash>“ anstoßen, danach `python tools/task/task.py compact-reviews`; das Review mit der Task-Datei committen.
  4. **PR** im Worktree, alles committet: `python tools/task/task.py pr --body-file <datei>` (Beschreibung nach `.github/pull_request_template.md`, Datei im Scratchpad). Pusht, prüft die Sperrliste aus doc-5 K12 und setzt nur ohne Treffer `low-risk` mit `--auto --squash`.
  5. **Merge**: bei `low-risk` automatisch nach grünem CI und bestandenem Claude-Review, sonst durch den Entwickler. Änderungswünsche und rote Checks im selben Branch beheben; bei `low-risk` im Hintergrund auf den Merge warten (Skill `aufraeumen`).
  6. **Aufräumen** nach dem Merge: `python tools/task/task.py cleanup <nr>` (Skill `aufraeumen`); lagert danach erledigte Tasks nach `backlog/archive/tasks/` aus (`backlog task view` liest sie weiter). Worktree-Ordner räumt nur der Entwickler auf.
- `low-risk` ist der Normalfall. PRs, die die Sperrliste aus doc-5 K12 berühren (u. a. Regeln und Agenten, `.github/`, Schema und Migrationen, Signierung und Version), merged der Entwickler. Weitere Bedingungen und Label-Sonderfälle: Skill `review-workflow`.
- Nie direkt mergen, kein `gh pr merge --admin`, keine direkten Pushes auf `main` außer Backlog-Pflege, keine Änderung am Ruleset `main-schutz` ohne Auftrag.
- Backlog im Worktree: Der Backlog-MCP-Server schreibt in den Hauptordner. Im Worktree Tasks nur mit der `backlog`-CLI aus dem Worktree-Ordner lesen und ändern (`backlog task view <nr> --plain`, `backlog task edit <nr> …`).
- Parallel: Claude Code (`@claude`) und Codex (`@codex`) tragen sich als Assignee ein. Fremde Tasks in In Progress nur nach Übergabe durch den Entwickler übernehmen; der Abgebende notiert Zwischenstand, offene Punkte und Tests. Tasks, die dieselben zentralen Dateien ändern (z. B. `gradle/libs.versions.toml`, diese Datei), möglichst nicht parallel; bei Konflikt den späteren Branch auf `main` rebasen.

## Datenschutz

Das Repository ist **öffentlich** (doc-3 E19); alles Committete ist für jeden lesbar, auch über die Git-Historie. Keine Klarnamen, E-Mail-Adressen, Wohnorte, Arbeitgeber, Benutzernamen in absoluten Pfaden oder Secrets in Projektdateien, Backlog-Einträgen oder Commit-Nachrichten. Personen nur als Rollen: „der Entwickler“, „Person A“ (Spanisch), „Person B“ (Schwedisch).

- Fremddaten nur mit Lizenz, die die Weitergabe erlaubt, und mit Quellen- und Lizenzangabe; sonst privat und in `.gitignore` (SG-10.1).
- Keine APK als GitHub-Release oder Actions-Artefakt veröffentlichen.
- Workflows mit Secrets reagieren nur auf den Repo-Besitzer. Kein `pull_request_target` mit Checkout von fremdem Code.

## Secrets

- Secrets liegen nie im Projektordner, auch nicht in ignorierten Dateien. Nur der Entwickler legt sie per Hand ab. Agenten erzeugen, lesen, kopieren oder verschieben keine Secrets, geben keine Werte aus und geben keine Keys ein (auch nicht per `adb`).
- Vier Secrets: Release-Signierschlüssel (außerhalb des Projekts, `app/build.gradle.kts` liest nur die Namen `SPRACHGARTEN_*`), OAuth-Token des Claude-Reviews (nur Repo-Secret), API-Key der Lexikon-Anreicherung (`submit`/`collect` führt nur der Entwickler aus), API-Keys der App (nur auf dem Gerät). Einzelheiten und Wartung: Skill `secrets`.
- Löschen nur nach Rückfrage (SG-36): `ask`-Regeln in `.claude/settings.json` lassen `rm`, `rmdir`, `git clean`, `git worktree remove` (Bash und PowerShell, auch ohne `--force`) und `Remove-Item` samt Aliasen immer bestätigen, auch im Auto-Modus und in Ketten; headless (`claude -p`) werden sie abgelehnt. Sie prüfen nur den Befehlstext: nie über Skripte, `bash -c` oder `/bin/rm` löschen, nur ausgeschriebene Pfade ohne Variablen, Ziel vorher ansehen. Unter nativem Windows gibt es keine Sandbox als Schreibgrenze.

## Stolperfallen

- AGP 9 bringt Kotlin mit: kein `org.jetbrains.kotlin.android`-Plugin hinzufügen.
- Annotation-Processing (Hilt, Room) über KSP, nicht kapt. KSP-Versionen hängen nicht an der Kotlin-Version.
- Die Gradle-Daemon-JVM steht in `gradle/gradle-daemon-jvm.properties`. Daemon und Build-Cache sind geteilt; der erste Build in einem neuen Worktree dauert länger.
- `gradlew` muss in Git ausführbar bleiben (`git update-index --chmod=+x gradlew`), sonst scheitert die CI auf Linux.
- In Windows PowerShell 5.1 gelten typografische Anführungszeichen („ “) als Stringgrenzen: `backlog`-Aufrufe mit deutschem Text über die Bash oder mit Text aus einer Datei ausführen.
