---
name: review-workflow
description: Interna von CI, Claude-Review-Workflow, Auto-Merge mit Label low-risk und Branch-Schutz main-schutz in Sprachgarten. Laden, wenn ein Check rot ist, ein Label nachträglich geändert wird, .github/ oder das Ruleset berührt wird oder unklar ist, warum ein PR nicht gemergt wird.
---

# CI, Claude-Review, Auto-Merge und Branch-Schutz

## CI

`.github/workflows/ci.yml` führt bei jedem PR und Push auf `main` dieselben Prüfungen aus wie lokal (Build, Unit-Tests, `spotlessCheck`, `lint`, Hook-Tests, Tests des Task-Werkzeugs und der Lexikon-Werkzeuge). Status eines PRs mit `gh pr checks` abfragen. Der Workflow nutzt keine Secrets und lädt keine APK hoch; das soll so bleiben. `gradlew` muss in Git ausführbar bleiben (`git update-index --chmod=+x gradlew`), sonst scheitert die CI auf Linux.

## Claude-Review

- `.github/workflows/claude-review.yml` prüft jeden PR nach doc-5 im dort festgelegten Umfang (Abschnitt „Umfang des PR-Reviews auf GitHub“: K1, K9, K11, K12, Sichtprüfung K2/K3), postet das Review als PR-Review und schlägt fehl, wenn das Ergebnis nicht `BESTANDEN` ist.
- Er läuft nur für PRs, die der Repo-Besitzer aus einem Branch dieses Repos anlegt und aktualisiert, und hat keine Kommentar-Trigger (doc-3 E19, Bedingung 4). Er wartet seit SG-149 nicht mehr auf die CI und läuft parallel zu ihr; „Build, Tests, Lint“ ist selbst Pflicht-Check.
- Das lokale Review mit dem `projektmanager` bleibt die Vorprüfung und ist die einzige Prüfung von Code-Qualität und Korrektheit (doc-5 K13); der Claude-Review weist K13 als „entfällt“ aus.
- Die Action läuft über die Claude-GitHub-App nur, wenn `claude-review.yml` im PR identisch mit `main` ist. Ein PR, der diese Datei ändert, bekommt deshalb kein Review und einen roten Check; der Entwickler prüft die Änderung selbst und merged bewusst trotzdem per Bypass.
- Token des Workflows: Skill `secrets`, Abschnitt 2.

## Auto-Merge mit `low-risk` (SG-16, SG-98)

- Jeder PR bekommt das Label `low-risk`, außer er berührt die Sperrliste aus doc-5 K12. Diese PRs merged der Entwickler.
- Weitere Bedingungen: Geänderte Logik ist getestet, kein Test wird gelöscht oder gelockert, und das lokale Review mit bewertetem K13 steht in den Task-Notizen, ohne dass danach noch ein Commit Code ändert. Hinweise im Review blockieren nicht, auch nicht solche mit Entscheidungsbedarf; sie bleiben in den Notizen stehen.
- Das Label setzt `task.py pr` beim Erstellen des PRs und schaltet `gh pr merge <nr> --auto --squash` ein. Der Befehl ist in `.claude/settings.json` freigegeben und wird nur mit Label `low-risk` aufgerufen.
- Der Claude-Review startet nicht neu, wenn ein Label nachträglich dazukommt. Kommt das Label erst später dazu, wird `gh pr merge --auto` erst nach dem nächsten Push aufgerufen, wenn der Claude-Review mit Label erneut bestanden hat; sonst merged GitHub mit einem Review ohne die `low-risk`-Regeln.
- Wird das Label entfernt, auch `gh pr merge <nr> --disable-auto` ausführen.
- Meldet `task.py pr` bei einem bestehenden PR, dass das Label nicht mehr zur Sperrliste passt, das Label nach diesen Regeln von Hand anpassen.
- Ist ein Check rot, merged GitHub nicht. Die Sitzung behebt die Befunde im Branch und pusht; Auto-Merge bleibt aktiv und greift beim nächsten grünen Durchlauf.

## Branch-Schutz (SG-15)

- Das Ruleset `main-schutz` verlangt für `main` einen PR mit Squash-Merge und die grünen Pflicht-Checks `Build, Tests, Lint` und `Claude Review` (beide aus GitHub Actions), sperrt Force-Pushes und das Löschen von `main`. Ein PR muss vor dem Merge nicht auf dem neuesten `main` stehen.
- Die Rolle Repository-Admin darf die Regeln umgehen (Bypass). Den Bypass nutzen nur zwei Fälle: Backlog-Pflege ohne Umsetzung als direkter Push auf `main` und PRs, die `claude-review.yml` ändern.
- Der Agent arbeitet mit dem Admin-Login des Entwicklers, hält sich aber selbst an die Regeln: kein `gh pr merge --admin`, keine anderen direkten Pushes auf `main`, keine Änderung am Ruleset ohne Auftrag.
- Läuft der Claude-Review-Job wegen seiner Bedingung nicht (z. B. ein PR aus einem fremden Fork), meldet GitHub den Check als übersprungen und damit als erfüllt; CI bleibt Pflicht, und gemergt wird nur durch den Entwickler.
