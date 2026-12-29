
<!-- BACKLOG.MD MCP GUIDELINES START -->
<!-- backlog.md-instructions-version: 1.57.4 -->

<CRITICAL_INSTRUCTION>

## BACKLOG WORKFLOW INSTRUCTIONS

This project uses Backlog.md MCP for all task and project management activities.

**CRITICAL GUIDANCE**

- If your client supports MCP resources, read `backlog://workflow/overview` to understand when and how to use Backlog for this project.
- If your client only supports tools or the above request fails, call `backlog.get_backlog_instructions()` to load the tool-oriented overview. Use the `instruction` selector when you need `task-creation`, `task-execution`, or `task-finalization`.

- **First time working here?** Read the overview resource IMMEDIATELY to learn the workflow
- **Already familiar?** You should have the overview cached ("## Backlog.md Overview (MCP)")
- **When to read it**: BEFORE creating tasks, or when you're unsure whether to track work

These guides cover:
- Decision framework for when to create tasks
- Search-first workflow to avoid duplicates
- Links to detailed guides for task creation, execution, and finalization
- MCP tools reference

You MUST read the overview resource to understand the complete workflow. The information is NOT summarized here.

</CRITICAL_INSTRUCTION>

<!-- BACKLOG.MD MCP GUIDELINES END -->

# Sprachgarten

Android-App zum Vokabellernen (Spanisch `es-ES`, Schwedisch `sv-SE`) für den Eigengebrauch. Das MVP enthält nur Spanisch, Schwedisch folgt danach (doc-2 Abschnitt 7). Installation per APK. Vision und MVP: doc-2, Architektur mit Begründungen: doc-3 (beide unter `backlog/docs/konzept/`, bei Bedarf lesen).

## Befehle

```
./gradlew assembleDebug          # Build
./gradlew testDebugUnitTest      # Unit-Tests (JVM), inkl. Architektur-Test
./gradlew spotlessCheck          # Formatierung/Stil prüfen (ktlint + Compose-Regeln)
./gradlew spotlessApply          # Formatierung automatisch korrigieren
./gradlew lint                   # Android Lint
```

Für die gesamte Geräteprüfung genau einen Prozess im Task-Worktree starten.
Bei zwei belegten Geräten den Aufruf weiterlaufen lassen und warten.
Für interaktive Prüfungen eine persistente Konsole mit stdin verwenden.

```
python tools/emulator/pool.py powershell.exe -NoProfile -NoLogo
# In dieser Konsole (Bash alternativ mit pool.py bash, dort $ANDROID_SERIAL)
adb -s $env:ANDROID_SERIAL install -r app/build/outputs/apk/debug/app-debug.apk
adb -s $env:ANDROID_SERIAL shell am start -W -n de.dtonal.sprachgarten/.MainActivity
mkdir -p captures/sg-<nr>
python -c "import subprocess; open('captures/sg-<nr>/01-<was>.png','wb').write(subprocess.check_output(['adb','exec-out','screencap','-p']))"
exit
```

Ohne persistente Konsole den vollständigen Ablauf als Skript über
`python tools/emulator/pool.py python <prüfskript.py>` ausführen. Alle
Kindprozesse erben `ANDROID_SERIAL`. Keine Hintergrundprozesse zurücklassen.
Für Instrumentierung vorher `./gradlew assembleDebug assembleDebugAndroidTest`
ausführen, beide APKs im reservierten Prozess mit adb installieren und
`adb -s $env:ANDROID_SERIAL shell am instrument -w de.dtonal.sprachgarten.test/androidx.test.runner.AndroidJUnitRunner`
auswerten. Kein geräteübergreifendes `connectedDebugAndroidTest` im Parallelbetrieb.

Screenshots kommen in den Worktree des Tasks unter `captures/sg-<nr>/`, nummeriert und mit sprechendem Namen, nie ins Temp-Verzeichnis: Dateien außerhalb der Arbeitsordner lösen bei jedem Lesen eine Rückfrage aus. `/captures` steht in `.gitignore`, die Bilder landen also nicht im Repo.

UI-Änderungen gelten erst als fertig, wenn sie im Emulator gelaufen sind, nicht schon nach grünem Build.

Auslieferung einer neuen APK auf die Geräte: doc-10 (`backlog/docs/workflow/`), mit Prüfliste zur Verträglichkeit mit dem Datenstand (Lerner-DB, Eintrags-IDs, `rulesVersion`). Nur der Task einer Auslieferung erhöht `versionCode` und `versionName`. Ändert ein Task auf dem Gerät etwas spürbar, ergänzt er `CHANGELOG.md` unter „Noch nicht ausgeliefert“.

Projektweite Definition of Done: `definition_of_done` in `backlog/config.yml`. Backlog.md übernimmt sie in jeden neuen Task. Vor dem Abschluss eines Tasks alle Punkte prüfen.

CI: `.github/workflows/ci.yml` führt bei jedem PR und Push auf `main` dieselben Prüfungen aus (Build, Unit-Tests, `spotlessCheck`, `lint`, Hook-Tests, Tests des Task-Werkzeugs und der Lexikon-Werkzeuge). Den Status eines PRs mit `gh pr checks` abfragen. Der Workflow nutzt keine Secrets und lädt keine APK hoch; das soll so bleiben (Datenschutz unten). `gradlew` muss in Git ausführbar bleiben (`git update-index --chmod=+x gradlew`), sonst scheitert die CI auf Linux.

Claude-Review: `.github/workflows/claude-review.yml` prüft jeden PR nach doc-5, postet das Review als PR-Review und schlägt fehl, wenn das Ergebnis nicht `BESTANDEN` ist. Er läuft nur für PRs, die der Repo-Besitzer aus einem Branch dieses Repos anlegt und aktualisiert, und hat keine Kommentar-Trigger (doc-3 E19, Bedingung 4). Er wartet auf den CI-Check desselben Commits. Das lokale Review mit dem `projektmanager` bleibt die Vorprüfung und ist die einzige Prüfung von Code-Qualität und Korrektheit (doc-5 K13); der Claude-Review weist K13 als „entfällt“ aus. Die Action läuft über die Claude-GitHub-App nur, wenn `claude-review.yml` im PR identisch mit `main` ist. Ein PR, der diese Datei ändert, bekommt deshalb kein Review und einen roten Check; der Entwickler prüft die Änderung selbst und merged bewusst trotzdem per Bypass (Branch-Schutz unten).

## Architekturregeln

- Ein Gradle-Modul `:app`, Basis-Package `de.dtonal.sprachgarten`.
- MVVM mit unidirektionalem Datenfluss: Compose-Screens beobachten `StateFlow` aus ViewModels, Logik in Use-Cases/Services, Datenzugriff in Repositories. DI mit Hilt.
- Package-Struktur: `core.{model,learner,srs,session,data,audio,ai,ui}`, `lang.{api,es,sv}`, `di`.
- Abhängigkeitsregel:
  - `core` kennt nur `lang.api`, niemals `lang.es` oder `lang.sv`.
  - `lang.es` und `lang.sv` nutzen nur `lang.api` und `core.model`.
  - Nur `di` kennt die konkreten Sprachmodule.
  - Geprüft durch `ArchitectureTest` (Konsist, prüft Imports im Quellcode); ein Verstoß lässt `testDebugUnitTest` fehlschlagen. Sprachmodule nicht per voll qualifiziertem Namen ohne Import referenzieren, das erkennt der Test nicht.
- Fachlogik (`core.model`, `core.learner`, `core.srs`, `core.session`) bleibt frei von Android- und UI-Abhängigkeiten und wird mit JVM-Unit-Tests getestet.
- Vier Room-Datenbanken (doc-3 E7, E9, E20). Die schreibgeschützte Lexikon-DB wird bei Updates aus dem Asset ersetzt. Eigene spanische Vokabeln liegen in `personal.db` mit stabiler UUIDv4, ebenso die Lexikon-Wünsche aus Fotos (doc-13 P5). Die Lerner-DB enthält für Vormerkungen nur IDs und Reihenfolge, keine Wortinhalte, dazu das Anfrageprotokoll der KI-Funktionen, die Lesedaten und Meldungen von KI-Inhalten, die Freischaltung von „Lesen“ und pausierte oder gesperrte Wörter (nur IDs, doc-4 R5.1). Beide dauerhaften Datenbanken nur mit echten Migrationen ändern, nie destruktiv. Beide samt WAL sichern. Die Inhalts-DB `content.db` (doc-12 I12) ist ein Zwischenspeicher für KI-Inhalte (Satzvorrat, Archiv der Geschichten): nicht im Backup, bei Schemaänderung wird sie verworfen und neu angelegt, sie verweist nur über stabile IDs auf Lexikon und Lerner-DB.
- Training und Fortschritt funktionieren immer offline. Die App hat die Internet-Berechtigung nur für die KI-Funktionen (doc-3 E16, SG-74); kein Backend. Ohne Netz, ohne Key oder bei Fehlern läuft das Training vollständig mit dem Lexikon (doc-12 I9).
- Sprachausgabe nur über die Schnittstelle in `core.audio`, KI-Funktionen nur über `core.ai`. Der Rest der App kennt keinen Anbieter.
- KI über `core.ai` (doc-3 E16): Die App ruft die Claude-API direkt auf (`ClaudeAiClient`, offizielles Anthropic-Java-SDK, Modell und effort in `ClaudeSettings`). Jede Anfrage geht über `AiService`, der Key, Tageslimit (20 je Lerntag, `AiLimits`) und abgelehnten Key prüft. Den Key gibt der Entwickler auf dem Gerät ein; die App speichert ihn mit dem Android Keystore verschlüsselt und nicht im Backup. Der Debug-Build bindet immer `FakeAiClient`, nur der Release-Build den echten Client (`di/AiClientModule` je Build-Typ). Unit-Tests, Emulator und CI nutzen nur den Fake oder `MockWebServer`, nie die echte API. Keys wie `fake-401` oder `fake-offline` lösen im Fake die Fehlerfälle aus (`FakeAiClient.FAILURE_KEYS`).
- KI-Lückensätze entstehen nur im Hintergrund (doc-12 I4.1): `GapSentenceGenerator` in `core.data.content`, gestartet per WorkManager mit Netz-Bedingung bei App-Start und Sitzungsende (`AiContentTrigger`). Die Arbeitsanweisungen liegen versioniert als Asset unter `app/src/main/assets/ai/v<aiPromptVersion>/`; jede Textänderung bekommt einen neuen Ordner und eine höhere `AiPrompts.PROMPT_VERSION`.
- Python-Werkzeuge für die Lexikon-Aufbereitung liegen unter `tools/` (Tests: `python -m unittest discover -s tools/lexicon`, braucht `tools/lexicon/requirements.txt`). Quelldaten und erzeugte Listen liegen privat außerhalb des Repos in `../Sprachgarten-lexikon/` (doc-6 Q5). Nach jeder Änderung daran wird die Sicherung in Google Drive aktualisiert, Ablauf in `tools/lexicon/README.md`, Abschnitt „Sicherung“ (SG-10.6).
- Die App bekommt das Lexikon als SQLite-Asset `lexicon/lexicon.db` (doc-3 E8), gebaut von `tools/lexicon/build_db.py` (SG-10.5, Ablauf in `tools/lexicon/README.md`):
  ```
  python tools/lexicon/build_db.py --test-lexicon --version <n>                       # Testlexikon -> app/testlexicon-assets/ (im Repo)
  python tools/lexicon/build_db.py --data-dir ../Sprachgarten-lexikon --version <n>   # echtes Lexikon -> private Ablage
  ```
  Ins Repo kommt nur die Datei aus dem Testlexikon. Das echte Lexikon nimmt der Build, wenn `sprachgarten.lexiconAssets` in `local.properties` auf den Ordner `app-assets` der privaten Ablage zeigt (absoluter Pfad). Ändert sich das Room-Schema der Lexikon-DB, wird das Tool im selben PR angepasst und das Testlexikon neu gebaut.
- Der Review-Subagent `projektmanager` liegt unter `.claude/agents/`, sein Bash-Wächter unter `.claude/hooks/` (Tests: `python -m unittest discover -s .claude/hooks`).
- Codex arbeitet im selben Projekt nach denselben Regeln. Seine Einstiegsdatei ist `AGENTS.md`, die auf diese Datei verweist; Konfiguration, Review-Subagent und Schutz-Hook liegen unter `.codex/` (Tests: `python -B -m unittest discover -s .codex/hooks`, SG-69). Beide Hook-Tests laufen auch in der CI.

## Konventionen

- Code, Bezeichner und Kommentare auf Englisch. Backlog, Dokumente und diese Datei auf Deutsch.
- UI-Texte nur über `strings.xml`, nie hart im Code.
- Versionen und Abhängigkeiten nur über `gradle/libs.versions.toml`.
- Kotlin-Stil: ktlint (`ktlint_official`) mit Compose-Regeln, konfiguriert in `.editorconfig`. Unit-Tests mit JUnit 4, Coroutines mit `kotlinx-coroutines-test`.

## Arbeitsablauf pro Task

Jeder Task läuft auf einem eigenen Branch in einem eigenen Git-Worktree und endet mit einem PR. So kann der Entwickler mehrere Tasks parallel in getrennten Claude-Code-Sitzungen bearbeiten lassen.

### Grundregeln

- Branch: `sg-<nr>-<kurztitel>`, Kurztitel in Kleinbuchstaben mit Bindestrichen, ohne Umlaute. Beispiele: `sg-7-tests-lint`, `sg-10.1-lexikon-quellen`.
- Worktree: Geschwisterordner außerhalb des Projekts, `../Sprachgarten-worktrees/<branch>`. Nie im Projektordner, sonst sehen Gradle, Android Studio und Backlog.md die Dateien doppelt.
- Der Hauptordner bleibt immer auf `main`. Dort wird nur Backlog-Pflege ohne Umsetzung (Tasks anlegen, planen, starten) direkt committet und sofort gepusht. Ein ungepushter Commit auf `main` landet sonst im nächsten abgezweigten Task-Branch und mit dessen Squash-Merge unter falschem Titel auf GitHub.
- Commit-Nachricht: `SG-<nr>: <Titel>`, Details als Aufzählung im Body. Die aktualisierte Task-Datei aus `backlog/` wird mit der Umsetzung zusammen committet.
- Gemergt wird nur per Squash-Merge. Merge = Task Done. Claude Code merged nie direkt. Ein PR mit Label `low-risk` wird nach grünem CI und bestandenem Claude-Review von GitHub automatisch gemergt (Auto-Merge, SG-16, SG-98; Regeln unten); das ist der Normalfall. Ein PR ohne Label wird nur durch den Entwickler gemergt.
- Auto-Merge mit `low-risk` (SG-16, gelockert mit SG-98): Auto-Merge ist der Normalfall.
  - Jeder PR bekommt das Label `low-risk`, außer er berührt die Sperrliste aus doc-5 K12. Kurz: Regeln und Agenten (`CLAUDE.md`, `AGENTS.md`, `.claude/`, `.codex/`, `backlog/config.yml`, doc-5), alles unter `.github/`, Schema, Migrationen und Backup-Regeln der Lerner-DB und von `personal.db`, Signierung und Version in `app/build.gradle.kts` (also jede Auslieferung), `AndroidManifest.xml`, Gradle-Wrapper sowie `LICENSE` und `NOTICE`. Diese PRs merged der Entwickler.
  - Weitere Bedingungen: Geänderte Logik ist getestet, kein Test wird gelöscht oder gelockert, und das lokale Review mit bewertetem K13 steht in den Task-Notizen, ohne dass danach noch ein Commit Code ändert. Hinweise im Review blockieren nicht, auch nicht solche mit Entscheidungsbedarf; sie bleiben in den Notizen stehen.
  - Das Label wird beim Erstellen des PRs gesetzt; das übernimmt `task.py pr` (Ablauf, Schritt 5). Der Claude-Review startet nicht neu, wenn ein Label nachträglich dazukommt. Kommt das Label erst später dazu, wird `gh pr merge --auto` erst nach dem nächsten Push aufgerufen, wenn der Claude-Review mit Label erneut bestanden hat; sonst merged GitHub mit einem Review ohne die `low-risk`-Regeln.
  - Danach `gh pr merge <nr> --auto --squash`; der Befehl ist in `.claude/settings.json` freigegeben und wird nur mit Label `low-risk` aufgerufen. Wird das Label entfernt, auch `gh pr merge <nr> --disable-auto` ausführen.
  - Ist ein Check rot, merged GitHub nicht. Die Sitzung behebt die Befunde im Branch und pusht; Auto-Merge bleibt aktiv und greift beim nächsten grünen Durchlauf.
- Branch-Schutz (SG-15): Das Ruleset `main-schutz` auf GitHub verlangt für `main` einen PR mit Squash-Merge und die grünen Pflicht-Checks `Build, Tests, Lint` und `Claude Review` (beide aus GitHub Actions), sperrt Force-Pushes und das Löschen von `main`. Ein PR muss vor dem Merge nicht auf dem neuesten `main` stehen. Die Rolle Repository-Admin darf die Regeln umgehen (Bypass). Den Bypass nutzen nur zwei Fälle: Backlog-Pflege ohne Umsetzung als direkter Push auf `main` und PRs, die `claude-review.yml` ändern. Claude Code arbeitet mit dem Admin-Login des Entwicklers, hält sich aber selbst an die Regeln: kein `gh pr merge --admin`, keine anderen direkten Pushes auf `main`, keine Änderung am Ruleset ohne Auftrag. Läuft der Claude-Review-Job wegen seiner Bedingung nicht (z. B. ein PR aus einem fremden Fork), meldet GitHub den Check als übersprungen und damit als erfüllt; CI bleibt Pflicht, und gemergt wird nur durch den Entwickler.

### Ablauf

Das Werkzeug `tools/task/task.py` (SG-147, nur Python-Standardbibliothek) führt Start, PR und Aufräumen als je einen Befehl aus und bricht bei jeder verletzten Vorbedingung ab, bevor es etwas ändert. Es ist in `.claude/settings.json` und `.codex/rules/task.rules` freigegeben, ruft nie `gh pr merge --admin` auf, pusht auf `main` nur den Start-Commit der Task-Datei und löscht keine Worktree-Ordner. Tests: `python -B -m unittest discover -s tools/task`.

1. **Task starten und Worktree anlegen** (im Hauptordner auf `main`):
   ```
   python tools/task/task.py start <nr> <kurztitel> --plan-file <datei>   # Codex: --agent codex
   ```
   Der Befehl holt origin, bricht ab, wenn `main` zugleich ahead und behind ist (dann den Entwickler fragen) oder ungepushte Commits außerhalb von `backlog/` hat, pusht vorhandene Backlog-Commits und zieht fehlende nach. Er verweigert einen Task, der Done ist oder In Progress bei einem anderen Agenten. Dann setzt er Status, Assignee und Plan (Plan als UTF-8-Datei im Scratchpad, ohne `--plan-file` bleibt der Plan unverändert), committet nur die eigene Task-Datei als `Backlog: SG-<nr> starten`, pusht, legt Branch `sg-<nr>-<kurztitel>` und Worktree `../Sprachgarten-worktrees/<branch>` an und kopiert `local.properties` und `CLAUDE.local.md`. Der Start wird auf `main` committet, damit Backlog-Board und GitHub sofort zeigen, dass der Task in Arbeit ist. Der Task-Branch zweigt erst danach ab, deshalb gibt es beim Squash-Merge keinen Konflikt in der Task-Datei. Wird ein Task abgebrochen, ihn auf `main` wieder auf To Do setzen.
2. **Im Worktree weiterarbeiten**: Die Sitzung, die den Worktree angelegt hat, arbeitet direkt darin weiter: Befehle im Worktree-Ordner ausführen, Dateien über ihre Pfade im Worktree ändern, den Hauptordner nicht anfassen. Eine neue Sitzung im Worktree-Ordner ist nur nötig, wenn Claude Code Dateien des Branches beim Start laden muss (z. B. einen im Branch neu angelegten Subagenten unter `.claude/agents/`).
3. **Umsetzen und prüfen**: Build, Tests, Lint; UI-Änderungen zusätzlich im Emulator.
4. **Task abschließen** (im Branch): Akzeptanzkriterien abhaken, DoD-Punkte abhaken oder in den Notizen als „entfällt“ begründen, Abschlusszusammenfassung schreiben, Status Done. So landet der fertige Task mit dem Merge auf `main`.
   Danach committen und den Subagenten `projektmanager` mit der Task-Nummer und dem absoluten Pfad des Worktrees aufrufen; er führt seine Befehle mit `cd <worktree> && ` im Worktree aus (SG-35). Er prüft den Branch nach doc-5 (Review-Kriterien und Anleitung, `backlog/docs/workflow/`) und hängt das Review an die Notizen des Tasks. Bei „BLOCKIERT“ die Befunde beheben und erneut prüfen lassen; das Review mit der Task-Datei committen.
5. **Push und PR** (im Worktree, alles committet):
   ```
   python tools/task/task.py pr --body-file <datei>
   ```
   Die Beschreibung folgt `.github/pull_request_template.md` und liegt als Datei im Scratchpad, nicht im Repo (sonst bricht der Befehl ab). Der Befehl pusht den Branch, prüft den Diff gegen die Sperrliste aus doc-5 K12 (Entities der Lerner-DB und von `personal.db` erkennt er an Room-Annotationen, `app/build.gradle.kts` nur bei Zeilen zu Signierung und Version), schreibt die Entscheidung in die Zeile `low-risk:` der Beschreibung und erstellt den PR mit dem Titel aus der Task-Datei. Nur ohne Treffer setzt er `low-risk` und schaltet `--auto --squash` ein. Gibt es den PR schon, pusht er nur und meldet, wenn das Label nicht mehr zur Sperrliste passt (Label dann nach den Grundregeln von Hand anpassen). Die übrigen `low-risk`-Bedingungen (Tests, lokales Review) prüft das Werkzeug nicht.
6. **Merge**: automatisch bei `low-risk`, sonst durch den Entwickler (Squash). Änderungswünsche werden im selben Branch umgesetzt.
   Bei einem `low-risk`-PR wartet die Sitzung im Hintergrund auf den Merge, z. B. mit `gh pr checks <nr> --watch --required` und danach `gh pr view <nr> --json state`. Ist der PR `MERGED`, räumt dieselbe Sitzung den Branch auf (Schritt 7). Bleibt ein Check rot, behebt sie die Befunde (Grundregeln).
7. **Aufräumen** nach dem Merge (SG-67): Den Branch räumt Claude Code auf, den Worktree-Ordner der Entwickler per Hand, wann es ihm passt, auch gesammelt für mehrere Tasks. Claude Code löscht keine Worktree-Ordner und ruft `git worktree remove` nicht auf. Ein Worktree, der noch liegt, stört nicht: Der nächste Task zweigt von `main` in einem eigenen Worktree ab.
   Branch aufräumen (Claude Code, aus dem Worktree oder dem Hauptordner):
   ```
   python tools/task/task.py cleanup <nr>
   ```
   Der Befehl prüft, dass der PR des Branches `MERGED` ist und der Hauptordner auf `main` steht, verweigert bei nicht committeten Änderungen im Worktree (dann den Entwickler fragen), löst den Branch per `switch --detach` vom Worktree, löscht ihn mit `branch -D` (Git erkennt squash-gemergte Branches nicht als gemergt) und aktualisiert `main` mit `pull --ff-only` und `fetch --prune`. Der Ordner bleibt mit demselben Stand liegen.
   Worktree-Ordner aufräumen (Entwickler): `python tools/task/task.py stale` listet Worktrees, deren Branch gelöst, gemergt oder deren Ordner verschwunden ist, und gibt die Befehle zum Entfernen aus, ohne selbst zu löschen. Der Entwickler führt sie im Hauptordner aus einem Terminal aus, das nicht im Worktree steht:
   ```
   git worktree remove ../Sprachgarten-worktrees/<branch>
   ```
   Lässt sich der Ordner nicht löschen, hält ihn ein Prozess als Arbeitsverzeichnis offen: eine Claude-Code-Sitzung, die noch im Worktree läuft, ein Gradle- oder Kotlin-Daemon (`./gradlew --stop`) oder der adb-Server (`adb kill-server`). Meldet Git „Filename too long“, sind Pfade im `build`-Ordner zu lang; Git hat den Worktree dann meist schon abgemeldet (`git worktree list`), der Rest geht in PowerShell mit dem Präfix für lange Pfade, danach `git worktree prune`:
   ```
   Remove-Item -LiteralPath "\\?\D:\workspace\android\Sprachgarten-worktrees\<branch>" -Recurse -Force
   ```

### Backlog im Worktree

- Der Backlog-MCP-Server ist an den Hauptordner gebunden. Seine Schreibzugriffe landen dort auf `main`, nicht im Task-Branch.
- Status, Assignee und Plan sind schon beim Start auf `main` gesetzt (Schritt 1). Alles Weitere (Plan-Anpassungen, Notizen, Akzeptanzkriterien, Abschluss) bleibt im Branch: Im Worktree Tasks mit der `backlog`-CLI aus dem Worktree-Ordner lesen und ändern, z. B.:
  ```
  backlog task view <nr> --plain
  backlog task edit <nr> --plan "..."
  backlog task edit <nr> --append-notes "..."
  backlog task edit <nr> --check-ac 1 --check-ac 2
  backlog task edit <nr> --final-summary "..." -s Done
  ```
- Neue Tasks (auch Folge-Tasks, die bei der Arbeit auffallen) im Hauptordner auf `main` anlegen, damit Task-IDs nicht in zwei Branches doppelt vergeben werden.

### Parallel arbeiten

- Alle Sitzungen teilen zwei Plätze unabhängig vom Agenten. Nur über `tools/emulator/pool.py` reservieren, nach der Prüfung sofort per Prozessende freigeben. Die Ports 5560 und 5562 sind dem Pool vorbehalten. Der Prozess hält exklusiv den zugehörigen lokalen Sperrport 25560 bzw. 25562. Windows mit adb im PATH und SDK-Systemabbild `system-images;android-35;google_apis;x86_64` vorausgesetzt. Eigene Profile unter `%LOCALAPPDATA%/Sprachgarten/avd` starten fensterlos und verwerfen Änderungen beim Beenden. Jede Sitzung startet in rund 10 s aus dem sauberen Snapshot `golden` des Profils (SG-124.1, je Profil etwa 2,4 GB), danach stellt der Pool die Uhr des Geräts auf die Host-Zeit. Fehlt der Snapshot oder haben sich Emulator, Systemabbild oder Profil geändert, legt der Pool ihn mit einem einmaligen Kaltstart von etwa zwei bis drei Minuten neu an; scheitert das, läuft die Sitzung mit einem Kaltstart weiter. Ändert sich die Art, wie der Snapshot entsteht, `SNAPSHOT_FORMAT` in `pool.py` erhöhen. Tests mit `python -B -m unittest discover -s tools/emulator`.
- Tasks, die dieselben zentralen Dateien ändern (z. B. `gradle/libs.versions.toml`, `CLAUDE.md`), möglichst nicht parallel bearbeiten. Kommt es doch zum Konflikt, den späteren Branch vor dem Merge auf `main` rebasen.
- Gradle-Daemon und Build-Cache werden geteilt, jeder Worktree hat einen eigenen `build`-Ordner. Der erste Build in einem neuen Worktree dauert daher länger.
- Claude Code und Codex arbeiten parallel. Jeder Agent trägt sich beim Start als Assignee ein (`@claude` bzw. `@codex`). Einen Task, der In Progress ist und einem anderen Agenten gehört, übernimmt ein Agent nur nach Übergabe durch den Entwickler; der abgebende Agent hält Zwischenstand, offene Punkte und Tests vorher in den Task-Notizen fest.
- Auf `main` stagt jeder Agent nur seine eigenen Dateien (`git add <datei>`, nie `git add backlog/` oder `git add -A`): Eine parallele Sitzung kann dort gerade Task-Dateien anlegen oder ändern. Vor dem Commit Status und Assignee erneut prüfen.

## Datenschutz

Das Repository ist **öffentlich** auf GitHub (doc-3 E19). Alles, was committet wird, ist für jeden lesbar, auch rückwirkend über die Git-Historie. Keine Klarnamen, E-Mail-Adressen, Wohnorte, Arbeitgeber, Benutzernamen in absoluten Pfaden oder Secrets in Projektdateien, Backlog-Einträge oder Commit-Nachrichten schreiben. Personen nur über Rollen bezeichnen: „der Entwickler“, die beiden Nutzer als „Person A“ (Spanisch) und „Person B“ (Schwedisch).

Weitere Regeln aus dem öffentlichen Repo:

- Lexikon- und andere Fremddaten nur committen, wenn ihre Lizenz die Weitergabe erlaubt, mit Quellen- und Lizenzangabe. Sonst bleiben sie in `.gitignore` und privat abgelegt (SG-10.1).
- Keine APK als GitHub-Release oder Actions-Artefakt veröffentlichen.
- Workflows, die Secrets nutzen (z. B. die Claude-Code-Action), reagieren nur auf den Repo-Besitzer. Kein `pull_request_target` mit Checkout von fremdem Code.

## Secrets

- Secrets liegen nie im Projektordner, auch nicht in ignorierten Dateien. Claude Code kann alles im Projektordner lesen.
- Secrets legt nur der Entwickler per Hand ab. Claude Code erzeugt, liest, kopiert oder verschiebt keine Secrets und gibt keine Werte aus.
- `.claude/settings.json` verbietet zusätzlich das Lesen typischer Secret-Dateien (Signierordner, `~/.gradle/gradle.properties`, `*.jks`, `*.keystore`, `*.kdbx`, `.env`). Das ist nur ein Zusatzschutz: Shell-Befehle können ihn umgehen. Dieselbe Datei gibt Gradle-Wrapper, Git-Lesebefehle, `git add`, `git commit` und das Task-Werkzeug `tools/task/task.py` (SG-147) ohne Rückfrage frei, für den `projektmanager` (SG-35) außerdem die lesenden `gh pr`-Befehle, die Hook- und Lexikon-Tests und `backlog task edit … --append-notes`, für den Auto-Merge (SG-98) `gh pr merge * --auto --squash`; `git push` und destruktive Befehle fragen weiter nach. Ausnahme ist das Task-Werkzeug: Über seine Freigabe laufen der Push des Start-Commits auf `main`, der Push des Task-Branches und `git branch -D` nach dem Merge ohne Rückfrage, jeweils nur nach den geprüften Vorbedingungen (Ablauf). `gh pr merge --admin` (Bypass des Branch-Schutzes) ist verboten. Persönliche Zusatzfreigaben gehören in `.claude/settings.local.json`.
- Es gibt vier Secrets. Das erste ist der Release-Signierschlüssel:
  - Keystore: `%USERPROFILE%\.android-signing\sprachgarten-release.jks`
  - Pfad und Passwörter: `%USERPROFILE%\.gradle\gradle.properties` mit `SPRACHGARTEN_STORE_FILE`, `SPRACHGARTEN_STORE_PASSWORD`, `SPRACHGARTEN_KEY_ALIAS`, `SPRACHGARTEN_KEY_PASSWORD`. `app/build.gradle.kts` liest nur diese Namen.
  - Fehlen die Einträge, bleibt der Release-Build unsigniert; Debug-Build und Tests laufen ohne Secrets.
- Das zweite ist das OAuth-Token des Claude-Abos für den Claude-Review-Workflow:
  - Repo-Secret `CLAUDE_CODE_OAUTH_TOKEN` auf GitHub, erzeugt mit `claude setup-token` und vom Entwickler per Hand hinterlegt. Lokal liegt es nirgends.
  - Nur `.github/workflows/claude-review.yml` nutzt es. Weitere Workflows mit Secrets müssen genauso auf den Repo-Besitzer beschränkt sein.
  - Läuft das Token ab oder wird es widerrufen, schlägt der Review-Job fehl; dann neu erzeugen und das Secret ersetzen.
  - Das Token ist eine Zeile. Das Terminal bricht es bei `claude setup-token` nur optisch um; ein mitkopierter Umbruch landet im Secret, und Claude bricht im Job ohne sichtbare Fehlermeldung ab (SG-14.1). Vor `gh secret set` die Umbrüche entfernen, z. B. in PowerShell mit `(Get-Clipboard -Raw) -replace '\s','' | Set-Clipboard`.
- Das dritte ist der API-Key für die Claude-API, nur für die Lexikon-Anreicherung (doc-3 E15):
  - Claude Code bekommt keinen Zugriff auf den Key: Eine Umgebungsvariable oder ein `ant auth login`-Profil wäre für Claude Code lesbar, weil es mit den Rechten des Entwicklers arbeitet. Deshalb führt nur der Entwickler die beiden Befehle mit API-Zugriff aus (`enrich_batch.py submit` und `collect`), in einem eigenen Terminal außerhalb von Claude Code. Dort setzt er `ANTHROPIC_API_KEY` nur für diese Terminal-Sitzung, nie dauerhaft als Benutzer-Umgebungsvariable, nie als `ant auth login`-Profil, nie in einer Datei im Projektordner, nie in der CI und nie über das `!`-Präfix in einer Claude-Code-Sitzung.
  - Claude Code erledigt alles ohne API-Zugriff: Pakete vorbereiten, `submit --dry-run`, Ergebnisse prüfen, übernehmen und sichern. Es nennt dem Entwickler die nötigen Befehle, führt `submit` und `collect` aber nicht selbst aus.
  - In der Anthropic-Console begrenzt ein Ausgabenlimit die Kosten. Der Key dient nur diesem Zweck. Wird er nicht mehr gebraucht oder ist er möglicherweise offengelegt, widerruft ihn der Entwickler dort.
- Sicherung: Keystore und Passwörter liegen zusätzlich in einer Passwortmanager-Datenbank, die regelmäßig auf einen getrennten Datenträger kopiert wird. Geht der Schlüssel verloren, lassen sich keine Updates mehr über die installierte App installieren.
- Das vierte sind die API-Keys der App für die KI-Funktionen (doc-3 E16, SG-74):
  - Eigener Workspace „Sprachgarten App“ in der Claude-Console mit Monatslimit 10 USD und Ratenlimit, getrennt vom Workspace der Lexikon-Anreicherung. Je Gerät ein eigener Key, benannt nach dem Gerät (z. B. „Gerät Person A“), ohne Ablaufdatum.
  - Der Entwickler gibt den Key auf dem Gerät unter „KI-Funktionen“ ein, per Hand oder durch Einfügen. Er liegt nie in der APK, im Projektordner, in einer Umgebungsvariable, in der CI oder in einem Build.
  - Claude Code bekommt keinen Zugriff: Es erzeugt, liest oder gibt keine Keys ein, auch nicht per `adb` auf dem Gerät oder im Emulator. Im Emulator wird kein echter Key verwendet; der Debug-Build ruft ohnehin nur den Fake.
  - Bei Verdacht auf ein Leck oder bei Geräteverlust deaktiviert der Entwickler den Key dieses Geräts in der Console; das andere Gerät läuft weiter. Nach Neuinstallation oder Gerätewechsel bekommt das Gerät einen neuen Key.
- Keys für Cloud-Sprachausgabe werden mit dem Umstieg entschieden (E13/E18).
- Löschen nur nach Rückfrage (SG-36): `ask`-Regeln in `.claude/settings.json` lassen `rm`, `rmdir`, `git clean` und `git worktree remove` (Bash und PowerShell, auch ohne `--force`) sowie `Remove-Item` mit seinen Aliasen (PowerShell) immer den Entwickler bestätigen, auch im Auto-Modus und in verketteten Befehlen. In einem headless Lauf (`claude -p`) werden sie abgelehnt. Grenzen: Die Regeln prüfen nur den Befehlstext; Löschen über Skripte (z. B. Python), `bash -c` oder `/bin/rm` erkennen sie nicht. Eine Sandbox als echte Schreibgrenze gibt es unter nativem Windows nicht (nur macOS, Linux, WSL2). Claude Code nutzt in Löschbefehlen deshalb nur ausgeschriebene Pfade ohne Variablen und sieht sich das Ziel vorher an.

## Stolperfallen

- AGP 9 bringt Kotlin mit: kein `org.jetbrains.kotlin.android`-Plugin hinzufügen.
- Annotation-Processing (Hilt, später Room) über KSP, nicht kapt. KSP-Versionen hängen nicht mehr an der Kotlin-Version.
- Die Gradle-Daemon-JVM ist in `gradle/gradle-daemon-jvm.properties` festgelegt und wird über die Toolchain geladen.
- Lässt sich ein Worktree-Ordner nicht löschen („Device or resource busy“, „Permission denied“), hält ihn noch ein Prozess als Arbeitsverzeichnis offen: meist der adb-Server, ein Gradle- oder Kotlin-Daemon oder eine Claude-Code-Sitzung, die noch im Worktree läuft. Den Ordner räumt der Entwickler per Hand auf (Schritt 7); Daemons und adb-Server nur beenden, wenn keine andere Sitzung sie gerade braucht.
- „Filename too long“ beim Löschen eines Worktrees kommt von zu langen Pfaden im `build`-Ordner, nicht von einem Prozess (Schritt 7).
- `adb` muss im PATH liegen (`<Android-SDK>/platform-tools`), sonst funktionieren die Emulator-Befehle oben nicht.
- In Windows PowerShell 5.1 gelten typografische Anführungszeichen („ “) als Stringgrenzen. `backlog`-Aufrufe mit deutschem Text deshalb über die Bash oder mit Text aus einer Datei ausführen, sonst wird das Argument zerlegt.
