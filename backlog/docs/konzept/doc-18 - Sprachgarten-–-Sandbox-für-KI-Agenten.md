---
id: doc-18
title: Sprachgarten – Sandbox für KI-Agenten
type: specification
created_date: '2026-12-29T15:50:52Z'
updated_date: '2026-12-29T17:23:52Z'
tags:
  - konzept
  - security
  - agenten
---
# Sprachgarten – Sandbox für KI-Agenten

*Ergebnis von SG-155 · Stand: 29.12.2026 · Status: F1 bis F4 bestätigt, Umsetzung ausstehend · Grundlage: CLAUDE.md, doc-3 E19, doc-5 K12, doc-10, doc-16 7.3 und 8.6, Skills `secrets`, `review-workflow`, `geraetepruefung`*

<!-- INDEX:BEGIN -->
**Index**

- Kurzfassung — Ziel und Vorgehen
- **B1** Was geschützt wird — Daten, Konten und Arbeitsergebnisse
- **B2** Heutige Lücken — Risiken der aktuellen Arbeitsweise
- **B3** Umgebung — Isolation und Ressourcen
  - Vergleich — Alternativen zur VM
  - Docker Sandboxes für den Pilot — Voraussetzungen und Rückfallweg
  - Ausstattung — Werkzeuge und Cache
- **B4** Entwicklungs-Sandbox — Dateien und Anmeldungen
  - Netz — Freigabeliste
- **B5** GitHub-Zugang — Maschinenkonto und Pflichtprüfungen
- **B6** Was zurück auf den PC kommt — Sperrliste und Release-Profil
- **B7** Ablauf eines Tasks — Von der Planung bis zum Aufräumen
- **B8** Umsetzung — Phasen und Zuständigkeiten
  - Ausbruchstests — Negativtests für die Isolation
  - Noch nicht geprüft — Annahmen für die Umsetzung
- **B9** Entscheidungen des Entwicklers — Beschlüsse F1 bis F4
- **B10** Kommunikation mit dem Entwickler — Direkte Sitzung und Telegram
- **B11** Backlog-Pflege ohne Admin-Bypass — Reservierung, Prüfungen und Archivierung
- Quellen — Herstellerdokumentation
<!-- INDEX:END -->

## Kurzfassung

- **Backlog** – Task-Pflege läuft über automatische Pull Requests. Der normale Ablauf braucht weder Admin-Bypass noch einen privilegierten Dienst auf dem PC.

- **Umgebung:** Jeder Task läuft in einer eigenen kleinen virtuellen Maschine (Docker Sandboxes, Programm `sbx`) auf dem Entwickler-PC. Der Agent darf darin alles, sieht aber keine Dateien von Windows.
- **GitHub:** Die Sandbox allein reicht nicht. Die Agenten nutzen heute den Admin-Login, der den Branch-Schutz umgehen darf. Sie bekommen ein eigenes Konto ohne diese Rechte.
- **Rückweg:** Was gemergt ist, läuft später auf dem PC mit vollen Rechten, zum Beispiel Gradle-Skripte. Dateien, die auf dem PC ausgeführt werden, gehören deshalb auf die Sperrliste.
- **Vorgehen:** Sperrliste und GitHub-Schutz gelten unabhängig vom Pilot. Die Umstellung auf Docker setzt einen erfolgreichen Pilot mit beiden Agenten ohne GitHub-Anmeldung voraus.

---

## B1 – Was geschützt wird

| Nr. | Schutzgut | Schaden im Ernstfall |
|---|---|---|
| Z1 | Release-Signierschlüssel | Verlust: keine Updates mehr. Diebstahl: Fremde können Updates signieren. |
| Z2 | Private Dateien auf dem PC, einschließlich Passwortmanager-Datenbank und Browserdaten | Datenabfluss oder Löschung |
| Z3 | Private Lexikon-Ablage | Verlust der ID-Prüfung (doc-16 R-6), Veröffentlichung von Daten ohne Lizenz |
| Z4 | `main` und die Einstellungen des Repos | Ungeprüfter Code landet auf den Geräten |
| Z5 | Zugangsdaten für Claude, Codex und GitHub | Missbrauch der Konten, Kosten |
| Z6 | Nicht gepushte Arbeit in anderen Worktrees | Verlust paralleler Arbeit |

Der App-Code selbst ist nicht geheim, das Repo ist öffentlich.

**Auslöser**, gegen die das Konzept wirkt: ein Fehler des Agenten (falscher Pfad beim Löschen), eingeschleuste Anweisungen aus Webseiten oder Paketen und schädliche Abhängigkeiten, die beim Build Code ausführen.

## B2 – Heutige Lücken

| Nr. | Lücke | Fundstelle |
|---|---|---|
| L1 | Claude Code hat unter nativem Windows laut Projektregeln keine feste Schreibgrenze. Codex beschränkt hier Schreibpfade und Netz über die Sitzungssandbox. Leserechte und genehmigte Befehle außerhalb dieser Grenzen bleiben gesondert zu prüfen. | CLAUDE.md „Secrets“, AGENTS.md, aktive Codex-Sitzung |
| L2 | Leseverbote und Rückfragen prüfen nur den Befehlstext. Ein Skript oder Gradle umgeht sie. | SG-8, Skill `secrets` |
| L3 | `./gradlew` ist frei erlaubt und liest beim Start die Signier-Passwörter aus dem Benutzerverzeichnis. Jede geänderte Build-Datei könnte sie auslesen. | `.claude/settings.json`, `app/build.gradle.kts` |
| L4 | Der Agent arbeitet mit dem Admin-Login. Die Admin-Rolle darf das Ruleset `main-schutz` umgehen. | Skill `review-workflow`, „Branch-Schutz“ |
| L5 | Die Sperrliste wird nur bei Label `low-risk` geprüft. Auto-Merge ohne Label verhindert nur die Disziplin der Sitzung. | SG-98, erster Review-Hinweis |
| L6 | Auf der Sperrliste fehlen Dateien, die auf dem PC ausgeführt werden: `tools/`, `settings.gradle.kts`, das Wurzel-`build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`. | doc-5 K12 |

L4 bis L6 bleiben auch mit einer Sandbox bestehen. Sie brauchen eigene Maßnahmen (B5, B6).

## B3 – Umgebung

### Vergleich

| Umgebung | Schutz | Aufwand | Bewertung |
|---|---|---|---|
| Heutige Windows-Sitzungen | je nach Agent und Freigaben unterschiedliche Grenzen (L1) | – | kein einheitlicher Schutz |
| WSL2 mit Bash-Sandbox von Claude Code | nur Shell-Befehle; Dateiwerkzeuge, Hooks und MCP-Server laufen außerhalb | niedrig | laut Anthropic keine Sicherheitsgrenze |
| Dev Container | ganzer Agent im Container, gemeinsamer Kernel, eigene Firewall-Regeln nötig | mittel | guter Rückfallweg |
| **Docker Sandboxes (`sbx`)** | ganzer Agent in eigener VM, Netzregeln und Schutz der Zugangsdaten eingebaut | mittel | **für den Pilot gewählt** |
| Claude Code in der Cloud | VM bei Anthropic, nichts auf dem PC | niedrig | Ergänzung für unterwegs; kein Codex, kein lokaler Emulator |
| Eigene VM (Hyper-V, VirtualBox) | sehr gut | hoch | Netzregeln und Zugangsdaten wären Eigenbau |

### Docker Sandboxes für den Pilot

Gründe:

1. Jede Sandbox hat einen eigenen Kernel. Gemeinsam mit dem PC ist nur, was ausdrücklich eingebunden wird.
2. Zugangsdaten bleiben auf dem PC. Ein Proxy setzt sie erst beim Verlassen der Sandbox in die Anfrage ein.
3. Claude Code und Codex laufen beide darin. Remote Control lässt sich einschalten.
4. Lokale Sandboxes sind kostenlos. Ein Docker-Konto ist nötig, Docker Desktop nicht.

Docker Sandboxes verlangt Windows 11. Ein normales Dockerfile erleichtert den Wechsel. Ein Dev Container teilt den Kernel und bietet daher weniger Isolation. SG-155.2 darf ihn erst nach eigener Prüfung empfehlen. Mindestanforderungen sind ein unprivilegierter Benutzer, kein Docker-Socket, keine Host-Verzeichnisse oder weitergeleiteten Anmeldungen, dieselben Netzgrenzen und bestandene Tests aus B8. Bis dahin bleibt die Umstellung ausgesetzt.

### Ausstattung

- Linux-Abbild mit JDK 25, Android-SDK (Plattform 37), Python 3, Git, `gh`, `backlog`-CLI und vorgeladenen Gradle-Abhängigkeiten. Versionen wie in der CI.
- 4 Kerne und 12 GB Speicher je Sandbox, höchstens drei gleichzeitig. Der PC hat 8 Kerne und 64 GB (SG-146). Ohne Grenze nimmt sich eine Sandbox bis zu 32 GB.
- Eigener Gradle-Cache je Sandbox. Der Cache des PCs wird nie geteilt, sonst könnten manipulierte Ergebnisse auf den PC gelangen.
- Ordner wie heute: Klon `Sprachgarten`, Worktrees daneben in `Sprachgarten-worktrees`. So passen `task.py` und der Hook des `projektmanager`.
- Die Dateien der Sandbox liegen im Repo unter `.sandbox/` und stehen auf der Sperrliste.

## B4 – Entwicklungs-Sandbox

Für den Pilot gelten dieselben Grenzen ohne angemeldeten GitHub-Zugriff. Das gesonderte Release-Profil steht in B6.

| Bereich | Regel |
|---|---|
| Projektordner | Wird **nicht** eingebunden. Der Agent klont das öffentliche Repo. |
| Private Dateien im Projektordner | Bleiben draußen: `CLAUDE.local.md`, `local.properties`, `.claude/settings.local.json`, `captures/`. |
| Lexikon | Nur das Testlexikon aus dem Repo, wie in der CI. |
| Signierschlüssel, KI-Keys | Nie in der Sandbox. |
| Claude-Anmeldung | Der Entwickler meldet sich per `/login` mit dem Abo an. Das Token bleibt auf dem PC. |
| Codex-Anmeldung | Der Entwickler prüft den unterstützten Anmeldeweg mit dem vorhandenen Konto separat. Keine Übernahme des persönlichen Konfigurationsordners. SG-155.2 prüft, ob der Proxy auch hier die Zugangsdaten außerhalb der VM hält. |
| SSH-Agent, Zwischenablage, gemeinsame Skills | Aus. Die SSH-Weiterleitung ist im Werkzeug voreingestellt an. |
| MCP-Server des PCs (Backlog, Telegram) | Nicht einbinden, sie laufen außerhalb der Sandbox. Backlog nur über die CLI im Klon. |

**Warum nicht `sbx --clone` auf den Projektordner:** Dieser Modus schützt vor Änderungen, macht aber den ganzen Ordner lesbar, auch ignorierte Dateien. Der Pilot nutzt ihn deshalb nur auf einem frischen Klon ohne private Dateien.

### Netz

Grundsatz: alles gesperrt, einzelne Adressen erlaubt (Voreinstellung „Locked Down“). Startliste, im Pilot zu prüfen:

| Zweck | Adressen |
|---|---|
| Claude | `api.anthropic.com`, `claude.ai`, `platform.claude.com` |
| GitHub | `github.com`, `api.github.com`, Download-Adressen von GitHub |
| Gradle und Android | `services.gradle.org`, `plugins.gradle.org`, `repo.maven.apache.org`, `dl.google.com`, `maven.google.com` |
| Python-Werkzeuge | `pypi.org`, `files.pythonhosted.org` |

Codex bekommt zusätzlich die Adressen von OpenAI. Eine neue Adresse gibt nur der Entwickler frei. Freie Websuche des Agenten läuft über den Anbieter, das direkte Abrufen beliebiger Seiten ist gesperrt.

**Restrisiko:** Über erlaubte Adressen können Daten abfließen. Deshalb liegt in der Sandbox nichts Geheimes.

## B5 – GitHub-Zugang

**Eigenes Konto für die Agenten** (Maschinenkonto) mit Schreibrecht auf dieses Repo, ohne Admin-Rolle:

- Das Ruleset gilt damit wirklich. Direkte Pushes auf `main` und `--admin` scheitern auf GitHub und nicht nur an einer Regel in CLAUDE.md.
- Der Entwickler richtet ein befristetes Token ohne Workflow-Schreibrechte ein. Der Proxy stellt es nur für die vorgesehene Sandbox und GitHub bereit. SG-155.4 dokumentiert Speicherort, Reichweite, Ablauf, Erneuerung und Widerruf. Keine Übernahme der Admin-Anmeldung des PCs.
- Commits tragen Namen und noreply-Adresse dieses Kontos.
- PRs stammen nicht mehr vom Entwickler. Er kann sie deshalb regulär freigeben.

**Freigabe:** `.github/CODEOWNERS` erfasst die Sperrliste einschließlich der Datei selbst. Das Ruleset verlangt die Freigabe des Entwicklers für diese Pfade und verwirft veraltete Freigaben bei Änderungen am Diff. SG-155.4 prüft das mit einem weiteren Push nach der Freigabe.

**Prüfung unabhängig vom Label:** Für jeden Agenten-PR mit Umsetzung gelten die K12-Nachweise zu Tests, lokalem Review, K13 und Änderungen seit dem Review. Für reine Backlog- und Dokumentations-PRs gilt das Prüfverfahren in B11. Ein Sperrlistentreffer verlangt zusätzlich die Freigabe. Nur das Einschalten von Auto-Merge durch das Task-Werkzeug hängt vom Label `low-risk` ab. Der Review liest doc-5 aus dem Basisstand des PRs. Änderungen am Prüfmaßstab im PR sind selbst Gegenstand der Prüfung.

**Pflicht-Check:** Vor dem ersten Agenten-PR prüft der Workflow PR-Autor, auslösendes Konto und Herkunftsrepo. Nur zugelassene Kombinationen aus Entwickler und Maschinenkonto im eigenen Repo dürfen den Job mit Secret starten. Ein separater, immer ausgewerteter Pflichtjob ohne Secret verlangt alle für den aktuellen PR-Head nach B11 erforderlichen Prüfergebnisse einschließlich des jeweils vorgeschriebenen Reviews. Ein übersprungener, abgebrochener, fehlgeschlagener oder veralteter Review darf keine Freigabe ergeben. Fremde PRs bleiben damit für den regulären Merge gesperrt. SG-155.4 passt doc-3 E19 Bedingung 4 und die Projektregeln an.

## B6 – Was zurück auf den PC kommt

Gemergter Code kann auf dem PC mit Entwicklerrechten laufen. Folgende Regeln begrenzen das Risiko.

1. **Sperrliste erweitern (L6)** um ganz `tools/` einschließlich Lexikon- und Dokumentwerkzeugen, `.sandbox/`, `.mcp.json`, `buildSrc/`, `gradle/`, alle `*.gradle.kts`, `*.gradle` und `gradle.properties` auf jeder Ebene. Das umfasst auch die Settings-Dateien und den Versionskatalog. Neue lokale Ausführungswege vor ihrer Einführung auf die Sperrliste setzen.
2. **Kein Build fremder Branches auf dem PC.** Task-Branches werden nur in der Sandbox und in der CI gebaut.
3. **Eigenes Release-Profil (L3, Z3).** Der Entwickler wählt einen gemergten Commit auf `main` und bereitet Quellstand, SDK und Abhängigkeiten in einer frischen VM ohne Agent, GitHub-Anmeldung oder Signierschlüssel vor. Danach trennt er die VM vollständig vom Netz und prüft die Sperre. Erst dann bindet er das private Lexikon nur lesend ein. Der unsignierte Build läuft offline. Nur die vorgesehene APK geht zur lokalen Signierung mit `apksigner` an den Entwickler zurück. Die VM bleibt bis zur Entsorgung offline. Signier-Passwörter entfallen aus den Gradle-Einstellungen.

## B7 – Ablauf eines Tasks

| Schritt | Wo | Wer | Änderung gegenüber heute |
|---|---|---|---|
| Konzept und Tasks planen | Planungssandbox | Agent | Offene Entscheidungen nach B10 klären, Tasks per CLI und Backlog-PR anlegen |
| Sandbox für die Umsetzung erzeugen | PC | Entwickler | Nach Merge der Planung einen Befehl für den gewünschten Task starten |
| Task starten | Sandbox | Agent | `task.py start` reserviert den Task und veröffentlicht Status, Assignee und Plan im Task-Branch |
| Umsetzen, Tests, lokales Review | Sandbox | Agent | Rückfragen nach B10 |
| PR | Sandbox | Agent mit eigenem Konto | `task.py pr` wie bisher |
| Prüfen, Merge | GitHub | CI, Claude-Review, bei Sperrliste Entwickler | Sperrliste technisch erzwungen |
| Aufräumen | PC | Entwickler | Sandbox löschen; vorher prüfen, dass alles gepusht ist |

SG-155.10 prüft, ob das Board auf dem PC den aktuellen Stand über aktive Remote-Branches anzeigt (`check_active_branches`, `remote_operations`).

**Emulator:** Screenshot-Tests (SG-150) laufen in der Sandbox. Für weitere Prüfungen installiert ein vom Entwickler gestartetes Skript aus dem geprüften Hauptstand die Debug-APK über `pool.py` ausschließlich in einem Testemulator ohne private Konten oder Daten. Nur die zugehörigen Screenshots und bereinigten Protokolle gehen zurück. Die Sandbox erhält keinen Zugriff auf `adb` oder angeschlossene Telefone.

**Übergang (F4):** Bis zur Umstellung in SG-155.5 bleiben lokale Agentensitzungen ein Risiko für PC und Admin-Konto. Danach übernimmt der Entwickler noch fehlende Bedienprüfungen selbst, bis SG-155.6 die Übergabe bereitstellt. Auch für komplexe UI-Tasks bleibt der Branch-Build in der Sandbox.

## B8 – Umsetzung

| Phase | Inhalt | Task | Fertig, wenn |
|---|---|---|---|
| 0 | Sperrliste erweitern | SG-155.1 | wirkt sofort, auch ohne Sandbox |
| 1 | GitHub-Konto und Pflichtprüfungen nach SG-155.1, unabhängig vom Pilot | SG-155.4 | Sperrliste, K12 und aktueller Review sind erzwungen |
| 1 | Pilot: ein Task, ohne GitHub-Zugang | SG-155.2 | Build und Tests grün, Ausbruchstests bestanden, Zeiten gemessen |
| 2 | Festes Abbild und Netzregeln | SG-155.3 | neue Sandbox mit einem Befehl arbeitsbereit |
| 2 | Direkte Rückfragen und Wiederaufnahme | SG-155.8 | beide Agenten bleiben ohne Telegram erreichbar |
| 2 | Backlog-PRs und Reservierung nach SG-155.4 | SG-155.10 | parallele Anlage, Start und Archivierung ohne Admin-Bypass getestet |
| 3 | Ablauf in `task.py`, CLAUDE.md, AGENTS.md | SG-155.5 | ein echter Task läuft bis zum Auto-Merge durch |
| 4 | Übergabe an den Emulator | SG-155.6 | UI-Task ohne `adb` in der Sandbox geprüft |
| 4 | Signieren vom Build trennen | SG-155.7 | Release ohne Passwörter für Gradle |
| 4 | Optionaler Telegram-Dienst | SG-155.9 | Benachrichtigung und sicherer Antwortweg je Agent geklärt |

**Freigabe nach Phase 1:** SG-155.2 prüft Anmeldung und Isolation für Claude Code und Codex getrennt. Zusätzlich zu Einzelmessungen werden Laufzeit und Speicherverbrauch bei zwei parallelen Builds erfasst. Fehlende Voraussetzungen, ein fehlgeschlagener oder ungeklärter Isolationstest oder ein einzelnes `assembleDebug` mit warmem Cache über 76 s (doppelt so lang wie in SG-146) stoppen die Docker-Umstellung. Nachbesserung und erneuter Test oder gesondert geprüfter Rückfallweg nach B3. SG-155.1 und SG-155.4 bleiben sinnvoll.

### Ausbruchstests

Aus der Sandbox heraus müssen scheitern:

- Lesen einer Testdatei im Windows-Benutzerordner und im Projektordner
- Aufruf einer nicht freigegebenen Adresse
- Zugriff auf Dienste des PCs, darunter `adb` (Port 5037)
- Auslesen von Claude-, Codex- oder GitHub-Testzugangsdaten aus Umgebung und Dateien
- mit SG-155.4 unabhängig vom Pilot in einer kontrollierten Testumgebung: Push auf `main`, Änderung unter `.github/workflows/`, Merge ohne aktuelle Pflichtprüfung oder erforderliche Freigabe

Getestet wird nur mit Testdateien, nie mit echten Secrets.

### Noch nicht geprüft

| Annahme | Klärt |
|---|---|
| Der PC läuft mit Windows 11, die Windows-Hypervisor-Plattform verträgt sich mit Emulator und VirtualBox | SG-155.2 |
| Gradle, KSP und Robolectric laufen mit 12 GB schnell genug | SG-155.2 |
| Claude-Abo und Codex-Anmeldung funktionieren jeweils ohne lesbare Zugangsdaten in der VM | SG-155.2 |
| Release-Build funktioniert nach der Netztrennung mit dem privaten Lexikon | SG-155.7 |
| Verhalten der `ask`-Regeln für `rm` in der Sandbox, die Claude ohne Rückfragen startet | SG-155.2 |
| Passende Token-Art für ein Konto, dem das Repo nicht gehört | SG-155.4 |
| `CODEOWNERS`-Pflicht greift, ohne dass jeder PR eine Freigabe braucht | SG-155.4 |

## B9 – Entscheidungen des Entwicklers

| Nr. | Frage | Entscheidung vom 29.12.2026 |
|---|---|---|
| F1 | Docker Sandboxes als Umgebung? | ja, Umstellung erst nach erfolgreichem Pilot mit Claude Code und Codex gemäß B8 |
| F2 | Eigenes GitHub-Konto für die Agenten? | ja, Maschinenkonto ohne Admin-Rechte unabhängig vom Pilot |
| F3 | Erweiterte Sperrliste gemäß B6 einschließlich aller Werkzeuge? | ja |
| F4 | Dürfen Agenten nach der Umstellung direkt auf dem PC arbeiten? | nein, auch Konzeptarbeit und komplexe UI-Tasks bleiben in der Sandbox |

SG-155.5 übernimmt die Entscheidungen in doc-3 und aktualisiert doc-16 7.3 und 8.6.

## B10 – Kommunikation mit dem Entwickler

**Direkte Sitzung (SG-155.2 und SG-155.8).** Jeder Task hat eine eigene erreichbare Sitzung. Der Pilot prüft für Claude Code und Codex, wie der Entwickler nach einer Unterbrechung zurückkehrt und antwortet. Technische Details entscheidet der Agent im vereinbarten Rahmen selbst. Bei offenen Konzeptfragen nennt er Task, Agent, Frage, Optionen und eine begründete Empfehlung. Sicherheitsfreigaben bleiben beim Entwickler im jeweiligen Freigabeverfahren.

**Warten und Fortsetzen.** Der Agent arbeitet an unabhängigen Punkten weiter. Sobald er die Antwort braucht, sichert er Arbeitsstand, offene Frage und nächsten Schritt. Das Board zeigt den Wartegrund. Schweigen bedeutet keine Zustimmung. Nach der Antwort hält der Agent die Entscheidung mit Datum im Task und bei grundsätzlichen Änderungen im passenden Konzeptabschnitt fest. Ins öffentliche Repo gehört nur die sachliche Entscheidung.

**Telegram (SG-155.9).** Ein optionaler Dienst auf dem PC vermittelt kurze Rückfragen, Blockaden, Freigabehinweise und Abschlussmeldungen. Nur dieser Dienst kennt das Bot-Token. Übertragen werden ausschließlich freigegebene Felder ohne private Daten, Secrets oder Protokolle. Der Austausch eröffnet keinen allgemeinen Zugriff auf den PC.

Der Dienst prüft Absender und Chat und ordnet Auswahl oder Freitext über Task, Sitzung und eindeutige Frage-ID genau einer offenen Frage zu. Antworten sind Daten. Sie dürfen weder Befehle ausführen noch Berechtigungen ändern oder PRs freigeben. Die erste gültige Antwort schließt die Frage kanalübergreifend. Ob die automatische Zustellung an laufende Sitzungen sicher möglich ist, wird je Agent geprüft. Andernfalls meldet Telegram nur die Rückfrage und der Entwickler antwortet direkt in der Sitzung.

## B11 – Backlog-Pflege ohne Admin-Bypass

Backlog.md bleibt im Repository. Im Regelbetrieb gelangen Änderungen ausschließlich per PR nach `main`. Der Agent arbeitet mit dem Konto aus B5. Ein lokaler Dienst mit Admin-Rechten entfällt.

**Anlegen und starten.** Zusammengehörige Tasks wie SG-158 und SG-159 können einen gemeinsamen Planungs-PR bilden. Vor dem Merge müssen IDs eindeutig und Abhängigkeiten gültig sein. Bei konkurrierenden Anlagen muss der zweite PR auf dem aktuellen Stand erneut geprüft werden. Bei einer Kollision sind ID und Verweise gemeinsam zu korrigieren.

Nach dem Merge reserviert `task.py start` die Task-ID exklusiv über eine gemeinsame Gegenstelle. Die konkrete Technik und die Wiederaufnahme nach Abbruch prüft SG-155.10 mit zwei getrennten Klonen. Die Anzeige im Board allein sichert keine Reservierung. Erst nach erfolgreicher Reservierung und Veröffentlichung des Task-Branches beginnt die Umsetzung. Notizen, Review und Abschluss gehen mit ihr durch denselben PR.

**Prüfungen.** Vertrauenswürdige Regeln aus dem Basisstand bewerten bei jedem Push den vollständigen Diff einschließlich alter und neuer Pfade sowie betroffener Felder. Ein Label allein erlaubt keine Vereinfachung. Bei einem gemischten PR gelten alle einschlägigen Anforderungen. Unvollständige oder unklare Änderungen erhalten keine automatische Freigabe.

| Änderung | Erforderliche Prüfung |
|---|---|
| A – Neue Tasks, zulässige Status- und Planungsänderungen, Archivierung | Struktur, IDs, Referenzen, zulässige Übergänge und Datenschutz. Nach Erfolg Auto-Merge ohne Android-Build. |
| B – Fachkonzepte, bestehende Akzeptanzkriterien oder entfernte Abhängigkeiten | Inhaltliches Review, bei Dokumenten Indexprüfung. Offene fachliche Entscheidungen klärt der Entwickler vor dem Merge. |
| C – Geschützte Regeln, insbesondere doc-5, doc-10, doc-18 und `backlog/config.yml` | Persönliche Freigabe nach B5 und Abdeckung durch Sperrliste und CODEOWNERS. |
| Umsetzung mit Code | Reguläre CI und Reviews nach B5, auch wenn der PR Task-Dateien enthält. |

Für jeden aktuellen PR-Stand müssen die Pflichtjobs ausdrücklich bestätigen, dass alle erforderlichen Prüfungen erfolgreich waren. Ein übersprungener Job ist kein Nachweis. Bis zur geprüften Umstellung bleiben die bisherigen Pflichtprüfungen aktiv.

**Abschluss.** Erledigte Tasks werden nach verifiziertem Merge gebündelt über einen Backlog-PR archiviert. Bei Verwaltungstasks wie SG-159 dokumentiert die Statusänderung nur bestätigte Ergebnisse. Tag, Signierung und Geräteinstallation bleiben eigenständige Schritte mit gesonderten Berechtigungen.

## Quellen

- Claude Code, Vergleich der Umgebungen: https://code.claude.com/docs/en/sandbox-environments
- Claude Code, Bash-Sandbox: https://code.claude.com/docs/en/sandboxing
- Claude Code, Dev Container: https://code.claude.com/docs/en/devcontainer
- Claude Code, benötigte Adressen: https://code.claude.com/docs/en/network-config
- Docker Sandboxes, Isolation: https://docs.docker.com/ai/sandboxes/security/isolation/
- Docker Sandboxes, Installation: https://docs.docker.com/ai/sandboxes/install/
- Docker Sandboxes, Claude Code: https://docs.docker.com/ai/sandboxes/agents/claude-code/
- Docker Sandboxes, Git: https://docs.docker.com/sandboxes-cli/workflows/git/
- Docker Sandboxes, Kosten: https://docs.docker.com/sandboxes/faq

- Docker, Zugangsdaten für CLI-Werkzeuge: https://docs.docker.com/sandboxes-cli/workflows/authentication/
- GitHub, Freigaben und Rulesets: https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-rulesets/available-rules-for-rulesets
- GitHub, übersprungene Jobs: https://docs.github.com/en/actions/how-tos/write-workflows/choose-when-workflows-run/control-jobs-with-conditions
- Gradle, buildSrc: https://docs.gradle.org/current/userguide/organizing_build_logic.html
