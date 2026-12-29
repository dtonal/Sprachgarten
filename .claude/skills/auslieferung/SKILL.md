---
name: auslieferung
description: Auslieferung einer neuen Sprachgarten-APK auf die Geräte nach doc-10 (Version, CHANGELOG, Prüfliste zum Datenstand, Release-Build). Laden, wenn ein Auslieferungs-Task bearbeitet oder versionCode/versionName geändert werden soll.
---

# Auslieferung einer neuen App-Version

Maßgeblich ist doc-10: `backlog/docs/workflow/doc-10 - Sprachgarten-–-Auslieferung-einer-neuen-App-Version.md`. Vor der Arbeit vollständig lesen; es enthält die Prüfliste zur Verträglichkeit mit dem Datenstand (Lerner-DB, Eintrags-IDs, `rulesVersion`) und die Schritte bis zur Installation.

Kurz:

- Nur der Task einer Auslieferung erhöht `versionCode` und `versionName` in `app/build.gradle.kts`. Der PR ist deshalb nie `low-risk` (doc-5 K12); der Entwickler merged ihn.
- `CHANGELOG.md` ist das Protokoll dessen, was auf den Geräten angekommen ist; der Abschnitt der neuen Version entsteht nach doc-10 A3. Andere Tasks ergänzen nur „Noch nicht ausgeliefert“.
- Der Release-Build braucht den Signierschlüssel; ihn legt nur der Entwickler ab, der Agent liest ihn nicht (Skill `secrets`). Fehlen die Einträge, bleibt der Release-Build unsigniert.
- Die APK nie als GitHub-Release oder Actions-Artefakt veröffentlichen; sie wird privat außerhalb des Repos abgelegt.
