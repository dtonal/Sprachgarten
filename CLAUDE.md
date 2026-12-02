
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

Android-App zum Vokabellernen (Spanisch `es-ES`, Schwedisch `sv-SE`) für den Eigengebrauch, Installation per APK. Vision und MVP: doc-2, Architektur mit Begründungen: doc-3 (beide unter `backlog/docs/konzept/`, bei Bedarf lesen).

## Befehle

```
./gradlew assembleDebug          # Build
./gradlew testDebugUnitTest      # Unit-Tests (JVM)
./gradlew lint                   # Android Lint
```

Im Emulator prüfen (AVD `Pixel_8_API_35`, passt zu minSdk 35):

```
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -W -n de.dtonal.sprachgarten/.MainActivity
adb exec-out screencap -p > screen.png   # Screenshot als Nachweis, nicht ins Repo
```

UI-Änderungen gelten erst als fertig, wenn sie im Emulator gelaufen sind, nicht schon nach grünem Build.

## Architekturregeln

- Ein Gradle-Modul `:app`, Basis-Package `de.dtonal.sprachgarten`.
- MVVM mit unidirektionalem Datenfluss: Compose-Screens beobachten `StateFlow` aus ViewModels, Logik in Use-Cases/Services, Datenzugriff in Repositories. DI mit Hilt.
- Package-Struktur: `core.{model,learner,srs,session,data,audio,ai,ui}`, `lang.{api,es,sv}`, `di`.
- Abhängigkeitsregel:
  - `core` kennt nur `lang.api`, niemals `lang.es` oder `lang.sv`.
  - `lang.es` und `lang.sv` nutzen nur `lang.api` und `core.model`.
  - Nur `di` kennt die konkreten Sprachmodule.
- Fachlogik (`core.model`, `core.learner`, `core.srs`, `core.session`) bleibt frei von Android- und UI-Abhängigkeiten und wird mit JVM-Unit-Tests getestet.
- Zwei Room-Datenbanken: Lexikon-DB (schreibgeschützt, aus Asset, wird bei Updates komplett ersetzt) und Lerner-DB (nur echte Migrationen, nie destruktiv). Verbunden ausschließlich über stabile Eintrags-IDs; die Lerner-DB speichert keine Lexikon-Inhalte.
- Training und Fortschritt funktionieren immer offline. Im MVP keine Internet-Berechtigung, kein Backend, kein KI-API-Key.
- Sprachausgabe nur über die Schnittstelle in `core.audio`, KI-Funktionen nur über `core.ai`. Der Rest der App kennt keinen Anbieter.
- Python-Werkzeuge für die Lexikon-Aufbereitung liegen unter `tools/`.

## Konventionen

- Code, Bezeichner und Kommentare auf Englisch. Backlog, Dokumente und diese Datei auf Deutsch.
- UI-Texte nur über `strings.xml`, nie hart im Code.
- Versionen und Abhängigkeiten nur über `gradle/libs.versions.toml`.

## Git

- Pro Task ein Branch: `sg-<nr>-<kurztitel>`, z. B. `sg-6-claude-md`.
- Commit-Nachricht: `SG-<nr>: <Titel>`, Details als Aufzählung im Body.
- Die aktualisierte Task-Datei aus `backlog/` wird mit der Umsetzung zusammen committet.
- Der genaue PR-Ablauf folgt mit SG-12.

## Datenschutz

Das Repository ist **öffentlich** auf GitHub (doc-3 E19). Alles, was committet wird, ist für jeden lesbar, auch rückwirkend über die Git-Historie. Keine Klarnamen, E-Mail-Adressen, Wohnorte, Arbeitgeber, Benutzernamen in absoluten Pfaden oder Secrets in Projektdateien, Backlog-Einträge oder Commit-Nachrichten schreiben. Personen nur über Rollen bezeichnen: „der Entwickler“, die beiden Nutzer als „Person A“ (Spanisch) und „Person B“ (Schwedisch).

Weitere Regeln aus dem öffentlichen Repo:

- Lexikon- und andere Fremddaten nur committen, wenn ihre Lizenz die Weitergabe erlaubt, mit Quellen- und Lizenzangabe. Sonst bleiben sie in `.gitignore` und privat abgelegt (SG-10.1).
- Keine APK als GitHub-Release oder Actions-Artefakt veröffentlichen.
- Workflows, die Secrets nutzen (z. B. die Claude-Code-Action), reagieren nur auf den Repo-Besitzer. Kein `pull_request_target` mit Checkout von fremdem Code.

## Secrets

- Secrets liegen nie im Projektordner, auch nicht in ignorierten Dateien. Claude Code kann alles im Projektordner lesen.
- Secrets legt nur der Entwickler per Hand ab. Claude Code erzeugt, liest, kopiert oder verschiebt keine Secrets und gibt keine Werte aus.
- Einziges Secret im MVP ist der Release-Signierschlüssel:
  - Keystore: `%USERPROFILE%\.android-signing\sprachgarten-release.jks`
  - Pfad und Passwörter: `%USERPROFILE%\.gradle\gradle.properties` mit `SPRACHGARTEN_STORE_FILE`, `SPRACHGARTEN_STORE_PASSWORD`, `SPRACHGARTEN_KEY_ALIAS`, `SPRACHGARTEN_KEY_PASSWORD`. `app/build.gradle.kts` liest nur diese Namen.
  - Fehlen die Einträge, bleibt der Release-Build unsigniert; Debug-Build und Tests laufen ohne Secrets.
- Sicherung: Keystore und Passwörter liegen zusätzlich in einer Passwortmanager-Datenbank, die regelmäßig auf einen getrennten Datenträger kopiert wird. Geht der Schlüssel verloren, lassen sich keine Updates mehr über die installierte App installieren.
- Die Verwaltung von Keys für KI und Cloud-Sprachausgabe nach dem MVP wird mit E16 in doc-3 entschieden.

## Stolperfallen

- AGP 9 bringt Kotlin mit: kein `org.jetbrains.kotlin.android`-Plugin hinzufügen.
- Annotation-Processing (Hilt, später Room) über KSP, nicht kapt. KSP-Versionen hängen nicht mehr an der Kotlin-Version.
- Die Gradle-Daemon-JVM ist in `gradle/gradle-daemon-jvm.properties` festgelegt und wird über die Toolchain geladen.
