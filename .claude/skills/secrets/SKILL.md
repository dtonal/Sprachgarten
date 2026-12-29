---
name: secrets
description: Die vier Secrets von Sprachgarten im Einzelnen (Release-Signierschlüssel, OAuth-Token des Claude-Reviews, API-Key der Lexikon-Anreicherung, API-Keys der App) mit Ablage, Wartung und Verhalten bei Ablauf oder Leck. Laden, wenn ein Task Signierung, Release-Build, den Claude-Review-Token, KI-Keys oder deren Erneuerung berührt.
---

# Secrets im Einzelnen

Die Grundregeln stehen in `CLAUDE.md`, Abschnitt „Secrets“: Secrets liegen nie im Projektordner, nur der Entwickler legt sie ab, der Agent erzeugt, liest, kopiert, verschiebt oder gibt keine aus.

## Zusatzschutz durch Freigaben

`.claude/settings.json` verbietet zusätzlich das Lesen typischer Secret-Dateien (Signierordner, `~/.gradle/gradle.properties`, `*.jks`, `*.keystore`, `*.kdbx`, `.env`). Das ist nur ein Zusatzschutz: Shell-Befehle können ihn umgehen. Dieselbe Datei gibt Gradle-Wrapper, Git-Lesebefehle, `git add`, `git commit` und das Task-Werkzeug `tools/task/task.py` (SG-147) ohne Rückfrage frei, für den `projektmanager` (SG-35) außerdem die lesenden `gh pr`-Befehle, die Hook- und Lexikon-Tests und `backlog task edit … --append-notes`, für den Auto-Merge (SG-98) `gh pr merge * --auto --squash`; `git push` und destruktive Befehle fragen weiter nach. Ausnahme ist das Task-Werkzeug: Über seine Freigabe laufen der Push des Start-Commits auf `main`, der Push des Task-Branches und `git branch -D` nach dem Merge ohne Rückfrage, jeweils nur nach den geprüften Vorbedingungen. Persönliche Zusatzfreigaben gehören in `.claude/settings.local.json`.

## 1. Release-Signierschlüssel

- Keystore: `%USERPROFILE%\.android-signing\sprachgarten-release.jks`
- Pfad und Passwörter: `%USERPROFILE%\.gradle\gradle.properties` mit `SPRACHGARTEN_STORE_FILE`, `SPRACHGARTEN_STORE_PASSWORD`, `SPRACHGARTEN_KEY_ALIAS`, `SPRACHGARTEN_KEY_PASSWORD`. `app/build.gradle.kts` liest nur diese Namen.
- Fehlen die Einträge, bleibt der Release-Build unsigniert; Debug-Build und Tests laufen ohne Secrets.
- Sicherung: Keystore und Passwörter liegen zusätzlich in einer Passwortmanager-Datenbank, die regelmäßig auf einen getrennten Datenträger kopiert wird. Geht der Schlüssel verloren, lassen sich keine Updates mehr über die installierte App installieren.

## 2. OAuth-Token des Claude-Abos für den Claude-Review-Workflow

- Repo-Secret `CLAUDE_CODE_OAUTH_TOKEN` auf GitHub, erzeugt mit `claude setup-token` und vom Entwickler per Hand hinterlegt. Lokal liegt es nirgends.
- Nur `.github/workflows/claude-review.yml` nutzt es. Weitere Workflows mit Secrets müssen genauso auf den Repo-Besitzer beschränkt sein.
- Läuft das Token ab oder wird es widerrufen, schlägt der Review-Job fehl; dann neu erzeugen und das Secret ersetzen.
- Das Token ist eine Zeile. Das Terminal bricht es bei `claude setup-token` nur optisch um; ein mitkopierter Umbruch landet im Secret, und Claude bricht im Job ohne sichtbare Fehlermeldung ab (SG-14.1). Vor `gh secret set` die Umbrüche entfernen, z. B. in PowerShell mit `(Get-Clipboard -Raw) -replace '\s','' | Set-Clipboard`.

## 3. API-Key der Lexikon-Anreicherung (doc-3 E15)

Regeln im Skill `lexikon`, Abschnitt „Anreicherung über die Claude-API“: Nur der Entwickler führt `enrich_batch.py submit` und `collect` aus, in einem eigenen Terminal mit `ANTHROPIC_API_KEY` nur für diese Sitzung.

## 4. API-Keys der App für die KI-Funktionen (doc-3 E16, SG-74)

- Eigener Workspace „Sprachgarten App“ in der Claude-Console mit Monatslimit 10 USD und Ratenlimit, getrennt vom Workspace der Lexikon-Anreicherung. Je Gerät ein eigener Key, benannt nach dem Gerät (z. B. „Gerät Person A“), ohne Ablaufdatum.
- Der Entwickler gibt den Key auf dem Gerät unter „KI-Funktionen“ ein, per Hand oder durch Einfügen. Er liegt nie in der APK, im Projektordner, in einer Umgebungsvariable, in der CI oder in einem Build.
- Der Agent bekommt keinen Zugriff: Er erzeugt, liest oder gibt keine Keys ein, auch nicht per `adb` auf dem Gerät oder im Emulator. Im Emulator wird kein echter Key verwendet; der Debug-Build ruft ohnehin nur den Fake.
- Bei Verdacht auf ein Leck oder bei Geräteverlust deaktiviert der Entwickler den Key dieses Geräts in der Console; das andere Gerät läuft weiter. Nach Neuinstallation oder Gerätewechsel bekommt das Gerät einen neuen Key.

## Später

Keys für Cloud-Sprachausgabe werden mit dem Umstieg entschieden (E13/E18).
