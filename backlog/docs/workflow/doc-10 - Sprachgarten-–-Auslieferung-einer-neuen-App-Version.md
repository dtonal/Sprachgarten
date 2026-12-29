---
id: doc-10
title: Sprachgarten – Auslieferung einer neuen App-Version
type: guide
created_date: '2026-12-17T12:00:00Z'
tags:
  - workflow
  - release
---
# Sprachgarten – Auslieferung einer neuen App-Version

*Ergebnis von SG-52 · Grundlage: doc-3 E7 (Lexikon und Lernerdaten), E9 (Sicherung), E19 (öffentliches Repo), doc-4 R11/R12 (`rulesVersion`), doc-7 F4/F8 (stabile IDs, Regel P2), SG-28 (erste Inbetriebnahme) · Status: Startstand (17.12.2026)*

Dieses Dokument legt fest, wie eine neue APK auf die Geräte kommt: welche Version sie bekommt, was im Änderungsverlauf steht und was vorher geprüft wird, damit Lernstand und Daten auf dem Gerät erhalten bleiben.

---

## A1 – Wann ausgeliefert wird

- Jede APK, die auf ein Gerät von Person A oder Person B geht, ist eine **Auslieferung**. Builds für den Emulator sind keine.
- Eine Auslieferung ist ein eigener Task, z. B. „Version 1.2 auf die Geräte bringen“, mit Branch `sg-<nr>-release-1-2` (Arbeitsablauf aus CLAUDE.md). Nur dieser Task erhöht die Version. Bis dahin bleibt im Repo die Version stehen, die auf den Geräten läuft.
- Der PR einer Auslieferung ändert `versionCode` und `versionName` in `app/build.gradle.kts` und ist deshalb nie `low-risk` (Sperrliste in doc-5 K12); der Entwickler merged ihn.

## A2 – Versionen

| Was | Wo | Regel |
|---|---|---|
| `versionCode` | `app/build.gradle.kts` | bei jeder Auslieferung um 1 erhöhen, nie wiederverwenden. Android installiert ein Update nur mit höherem `versionCode` über die vorhandene App. |
| `versionName` | `app/build.gradle.kts` | bei jeder Auslieferung erhöhen: `1.<n>` für neue Funktionen und Korrekturen. Die erste Stelle wird erst bei einem großen Einschnitt erhöht (z. B. Schwedisch, doc-2 Abschnitt 7). |
| Lexikon-Version | `build_db.py --version <n>` | nur erhöhen, wenn das Lexikon neu gebaut wird (doc-3 E7). Eine Auslieferung ohne neues Lexikon behält die Lexikon-Version. |

Die App zeigt alle drei im Bildschirm „Über die App“ (vom Startbildschirm über „Version, Quellen und Lizenzen“).

## A3 – Änderungsverlauf

- Der Änderungsverlauf steht in `CHANGELOG.md` im Wurzelordner. Er ist das Protokoll, was auf den Geräten angekommen ist. Der Build übernimmt die Datei als Asset. „Was ist neu?“ unter „Über die App“ zeigt offline die datierten Abschnitte ohne Task-Nummern. Überschriften wie `## 1.3 (Build 4) – 22.12.2026` und je Änderung eine Zeile mit `- ` verwenden.
- Jeder Task, der auf dem Gerät etwas spürbar ändert, ergänzt eine Zeile unter „Noch nicht ausgeliefert“: in einfachen Worten aus Sicht der Nutzer, mit Task-Nummer.
- Bei der Auslieferung wird „Noch nicht ausgeliefert“ zum Abschnitt `<versionName> (Build <versionCode>) – <Datum>`, darüber ein neuer, leerer Abschnitt „Noch nicht ausgeliefert“. Ein neues Lexikon wird mit seiner Version und der Zahl der Wörter erwähnt.

## A4 – Prüfliste: Verträglichkeit mit dem Datenstand

Vor jeder Auslieferung werden alle Änderungen seit der letzten Auslieferung geprüft. Die letzte Auslieferung ist der Commit mit dem Tag `v<versionName>` (A5, Schritt 8); vor dem ersten Tag ist es der Merge von SG-28, `9abb2e8` (`versionCode` 2). Die Änderungen zeigt:

```
git log --oneline v<letzte>..HEAD
git diff --stat v<letzte>..HEAD
```

Das Ergebnis jedes Punkts kommt in die Notizen des Auslieferungs-Tasks.

**D1 – Schema der Lerner-DB.** Hat sich das Schema geändert?
```
git diff --stat v<letzte>..HEAD -- app/schemas/de.dtonal.sprachgarten.core.data.learner.LearnerDatabase
```
- Neue Schema-Datei: Es gibt eine Migration von jeder älteren Version in `LearnerDatabase.MIGRATIONS`, und `LearnerDatabaseMigrationTest` deckt sie ab (er prüft, dass jede exportierte Version die aktuelle erreicht). Nie `fallbackToDestructiveMigration` (doc-3 E7).
- Geänderte Datei einer schon ausgelieferten Version: Fehler. Eine ausgelieferte Schema-Version wird nie mehr geändert, sondern eine neue angelegt.
- Ändert eine Migration die Bedeutung von Werten, gilt zusätzlich D3.

**D2 – Lexikon.** Wird ein neues Lexikon ausgeliefert?
- Die Eintrags-IDs prüft `build_db.py` automatisch (Regel P2, doc-7 F8): Jede ID der vorigen Lexikon-Datei muss im neuen Lexikon aktiv oder als veraltet geführt sein, eine veraltete darf nicht wieder aktiv werden. Bei einem Verstoß schreibt das Tool nichts. Damit die Prüfung greift, wird das Lexikon immer an derselben Stelle neu gebaut (`app-assets/` der privaten Ablage) und die vorige Datei nie von Hand gelöscht. Ist sie doch verloren, wird sie aus der Sicherung (`tools/lexicon/README.md`, „Sicherung“) zurückgeholt, bevor gebaut wird.
- Der Bau meldet, wie viele Einträge veraltet sind. Veraltete Einträge ohne Nachfolger (`replacedBy`) verlieren ihren Lernstand für das Training. Er bleibt in der Lerner-DB, wird aber übersprungen. Das wird bewusst entschieden und notiert.
- Hat sich das Schema der Lexikon-DB geändert (`app/schemas/de.dtonal.sprachgarten.core.data.lexicon.LexiconDatabase`), ist das Tool im selben PR angepasst (CLAUDE.md). Eine Migration braucht die Lexikon-DB nicht: Sie wird bei jedem Update komplett ersetzt (`LexiconInstaller`).
- Das echte Lexikon kommt nur in den Build, wenn `sprachgarten.lexiconAssets` in `local.properties` gesetzt ist. Sonst enthält die APK das Testlexikon. Die Lexikon-Version in der App zeigt, welches drin ist.

**D3 – Lernregeln.** Hat sich `rulesVersion` geändert (`LadderRules`, doc-4 R11), oder haben sich die FSRS-Parameter geändert (`core.srs`)?
```
git diff v<letzte>..HEAD -- app/src/main/java/de/dtonal/sprachgarten/core/learner/LadderRules.kt app/src/main/java/de/dtonal/sprachgarten/core/srs
```
Für jeden geänderten Wert wird entschieden, ob gespeicherte Werte ihre Bedeutung behalten:
- Kein Einfluss auf gespeicherte Werte (z. B. eine neue Anzeige, eine andere Toleranz beim Bewerten): nur notieren. Das Antwortprotokoll trennt alte und neue Antworten über `rulesVersion` (doc-4 R12).
- Gespeicherte Werte passen nicht mehr (z. B. `maxStage` kleiner als eine gespeicherte Stufe, eine neue Endstufe für Verben nach SG-48, andere Bedeutung einer Stufe): Es wird festgelegt, wie vorhandener Lernstand behandelt wird. Das geschieht in der App beim Lesen (z. B. Stufe auf das neue Maximum begrenzen) oder als Migration der Lerner-DB nach D1, mit Test. Ohne Festlegung wird nicht ausgeliefert.

**D4 – Sonstige gespeicherte Daten.** Speichert die App neu etwas außerhalb der Lerner-DB?
```
git diff v<letzte>..HEAD -- app/src/main | grep -E "^\+.*(SharedPreferences|DataStore|filesDir|getDatabasePath)"
```
- Stand 29.12.2026 (1.6): Die App speichert die Lerner-DB (`learner.db`) und `personal.db` (beide im Backup), die Lexikon-DB mit ihrer Markierungsdatei, die Inhalts-DB `content.db` (Zwischenspeicher, nicht im Backup, doc-12 I12), den verschlüsselten KI-Key und Einstellungen in SharedPreferences (unter anderem `ai_quota`, `update_notice`, `word_assist`, `appearance`, `photo`, `text_reading`, `training_effects`, `garden`, `anki`, seit 1.6 `anki_import`; alle mit Standardwert, nicht im Backup). Fotos liegen nur vorübergehend im Cache.
- Kommt etwas Neues dazu, muss es zu einer älteren Version passen (Standardwert, wenn es fehlt) und in den Sicherungsregeln (`res/xml/data_extraction_rules.xml`, `backup_rules.xml`, doc-3 E9) bewusst ein- oder ausgeschlossen sein.

**D5 – Installation über die vorhandene App.** Die APK ist mit demselben Release-Schlüssel signiert wie die installierte (CLAUDE.md, Secrets). Mit einem anderen Schlüssel lässt sich kein Update installieren; die App müsste deinstalliert werden, und das löscht den Lernstand. Deinstallieren ist deshalb nie Teil einer Auslieferung.

## A5 – Ablauf

1. **Task anlegen und starten** (CLAUDE.md, Arbeitsablauf), Worktree anlegen und `local.properties` mitkopieren.
2. **Prüfliste A4** auf alle Änderungen seit der letzten Auslieferung anwenden und das Ergebnis in die Notizen schreiben.
3. **Lexikon** (nur wenn es neu ist): mit höherer `--version` bauen (`tools/lexicon/README.md`), Sicherung aktualisieren.
4. **Version erhöhen:** `versionCode` und `versionName` in `app/build.gradle.kts` nach A2.
5. **Änderungsverlauf:** Abschnitt nach A3 in `CHANGELOG.md`.
6. **Vorab im Emulator:** Release-APK bauen und als Update über die zuletzt ausgelieferte APK installieren:
   ```
   ./gradlew assembleRelease
   adb install -r <zuletzt ausgelieferte APK>          # nur falls der Emulator sie nicht schon hat; eine Sitzung durchlaufen
   adb install -r app/build/outputs/apk/release/app-release.apk
   ```
   Die App nach dem Update offline starten. Auch beim ersten Update von einer Version ohne Hinweis muss „Neu in Version …“ nur die Neuerungen der installierten Version zeigen. Mit „Verstanden“ schließen, die App beenden und neu starten. Der Hinweis bleibt aus. Bei einer Neuinstallation erscheint er ebenfalls nicht. Die lokale Build-Nummer in den SharedPreferences bleibt vom Backup ausgeschlossen (SG-52.2).

   Unter „Über die App“ → „Was ist neu?“ prüfen, dass die neue Version oben aufgeklappt ist und Datum sowie Änderungen mit dem ausgelieferten Abschnitt übereinstimmen. Ältere Versionen einzeln öffnen und schließen. Unveröffentlichte Änderungen und Task-Nummern dürfen nicht erscheinen.

   Danach: Der Lernstand der Sitzung ist noch da, „Über die App“ zeigt die neue Version und die erwartete Lexikon-Version, eine Sitzung läuft durch. Zusätzlich `apksigner verify` (Signatur) und `aapt dump permissions` (Internet-Berechtigung für die KI-Funktionen, doc-3 E16, dazu die normalen Berechtigungen, die WorkManager mitbringt: `WAKE_LOCK`, `ACCESS_NETWORK_STATE`, `RECEIVE_BOOT_COMPLETED`, `FOREGROUND_SERVICE`, SG-78, und die app-eigene `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` von AndroidX; seit 1.5 zusätzlich `com.ichi2.anki.permission.READ_WRITE_DATABASE` für die Übernahme aus AnkiDroid, doc-3 E21, SG-81.1, die einzige, nach der Android fragt, und das erst, wenn die Anbindung unter „AnkiDroid“ eingeschaltet wird; bis SG-74 gar keine) wie in SG-28. Nach der ersten Auslieferung mit SG-74 gibt der Entwickler auf jedem Gerät unter „KI-Funktionen“ den Key dieses Geräts ein und prüft ihn mit „Verbindung testen“; ein Key bleibt bei Updates erhalten. Build, Tests, `spotlessCheck` und `lint` wie bei jedem Task.
7. **Task abschließen, Review, PR**, Merge durch den Entwickler.
8. **Nach dem Merge** im Hauptordner auf dem aktuellen `main`:
   - Release-APK erneut bauen, damit die ausgelieferte Datei genau dem gemergten Stand entspricht.
   - Tag setzen: `git tag v<versionName> <Merge-Commit>` und `git push origin v<versionName>`. Das Tag ist der Ausgangspunkt der nächsten Prüfliste.
   - Die APK mit `versionName` im Dateinamen privat außerhalb des Repos ablegen. Der nächste Update-Test (Schritt 6) braucht sie. Sie wird nicht veröffentlicht, auch nicht als GitHub-Release (CLAUDE.md, Datenschutz).
9. **Auf das Gerät:** `adb install -r <APK>`, nie vorher deinstallieren (D5). Auf dem Gerät „Über die App“ öffnen und Version und Lexikon-Version mit `CHANGELOG.md` vergleichen. Der Entwickler sagt Person A bzw. Person B, was neu ist (Abschnitt aus `CHANGELOG.md`).
