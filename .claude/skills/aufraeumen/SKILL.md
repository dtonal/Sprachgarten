---
name: aufraeumen
description: Aufräumen nach dem Merge eines Sprachgarten-Task-PRs (Branch löschen mit task.py cleanup, verwaiste Worktrees mit task.py stale, Sonderfälle unter Windows). Laden beim Warten auf den Merge, wenn ein PR gemergt ist oder ein Worktree-Ordner sich nicht löschen lässt.
---

# Aufräumen nach dem Merge (SG-67, SG-147, SG-152)

Den Branch räumt der Agent auf, den Worktree-Ordner der Entwickler per Hand, wann es ihm passt, auch gesammelt für mehrere Tasks. Der Agent löscht keine Worktree-Ordner und ruft `git worktree remove` nicht auf. Ein Worktree, der noch liegt, stört nicht: Der nächste Task zweigt von `main` in einem eigenen Worktree ab.

## Auf den Merge warten

Bei einem `low-risk`-PR wartet die Sitzung im Hintergrund auf den Merge, z. B. mit `gh pr checks <nr> --watch --required` und danach `gh pr view <nr> --json state`. Ist der PR `MERGED`, räumt dieselbe Sitzung den Branch auf. Bleibt ein Check rot, behebt sie die Befunde im Branch und pusht; Auto-Merge bleibt aktiv.

## Branch aufräumen (Agent)

Aus dem Worktree oder dem Hauptordner:

```
python tools/task/task.py cleanup <nr>
```

Der Befehl prüft, dass der PR des Branches `MERGED` ist und der Hauptordner auf `main` steht, verweigert bei nicht committeten Änderungen im Worktree (dann den Entwickler fragen), löst den Branch per `switch --detach` vom Worktree, löscht ihn mit `branch -D` (Git erkennt squash-gemergte Branches nicht als gemergt) und aktualisiert `main` mit `pull --ff-only` und `fetch --prune`. Der Ordner bleibt mit demselben Stand liegen.

Zum Schluss lagert er erledigte Tasks nach `backlog/archive/tasks/` aus und pusht nur diese Dateien auf `main` (`task.py archive`, SG-152; Auswahl und Ablauf in `tools/task/README.md`). Meldet er, dass das Auslagern übersprungen wurde, später `python tools/task/task.py archive` ausführen.

## Worktree-Ordner aufräumen (Entwickler)

`python tools/task/task.py stale` listet Worktrees, deren Branch gelöst, gemergt oder deren Ordner verschwunden ist, und gibt die Befehle zum Entfernen aus, ohne selbst zu löschen. Der Entwickler führt sie im Hauptordner aus einem Terminal aus, das nicht im Worktree steht:

```
git worktree remove ../Sprachgarten-worktrees/<branch>
```

## Sonderfälle unter Windows

- Lässt sich der Ordner nicht löschen („Device or resource busy“, „Permission denied“), hält ihn ein Prozess als Arbeitsverzeichnis offen: eine Claude-Code-Sitzung, die noch im Worktree läuft, ein Gradle- oder Kotlin-Daemon (`./gradlew --stop`) oder der adb-Server (`adb kill-server`). Daemons und adb-Server nur beenden, wenn keine andere Sitzung sie gerade braucht.
- Meldet Git „Filename too long“, sind Pfade im `build`-Ordner zu lang, kein Prozess ist schuld. Git hat den Worktree dann meist schon abgemeldet (`git worktree list`), der Rest geht in PowerShell mit dem Präfix für lange Pfade, danach `git worktree prune`:
  ```
  Remove-Item -LiteralPath "\\?\D:\workspace\android\Sprachgarten-worktrees\<branch>" -Recurse -Force
  ```
