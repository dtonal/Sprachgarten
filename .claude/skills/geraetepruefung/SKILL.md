---
name: geraetepruefung
description: Geräteprüfung im Emulator für Sprachgarten (Emulator-Pool, APK installieren, Screenshots, Instrumentierungstests). Laden, bevor eine UI-Änderung im Emulator geprüft oder ein Instrumentierungstest ausgeführt wird.
---

# Geräteprüfung im Emulator

UI-Änderungen gelten erst als fertig, wenn sie nachgewiesen sind, nicht schon nach grünem Build. Zustände eines einzelnen Screens weist ein Screenshot-Test nach (SG-150, CLAUDE.md unter „Befehle“). Der Emulator ist nötig für Abläufe über mehrere Screens (Navigation, Zurück, Zustand nach Neustart), Audio und Sprachausgabe, Kamera und Fotos, Hintergrundarbeit (WorkManager, Benachrichtigungen), Anbindung an andere Apps (Teilen, AnkiDroid, Dateiauswahl), Berechtigungen, Tastatur und Eingabe, Animationen sowie alles, was an der echten Datenbank oder an Geräteeinstellungen hängt.

## Ablauf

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

## Instrumentierung

Vorher `./gradlew assembleDebug assembleDebugAndroidTest` ausführen, beide APKs im reservierten Prozess mit adb installieren und
`adb -s $env:ANDROID_SERIAL shell am instrument -w de.dtonal.sprachgarten.test/androidx.test.runner.AndroidJUnitRunner`
auswerten. Kein geräteübergreifendes `connectedDebugAndroidTest` im Parallelbetrieb.

## Screenshots

Screenshots kommen in den Worktree des Tasks unter `captures/sg-<nr>/`, nummeriert und mit sprechendem Namen, nie ins Temp-Verzeichnis: Dateien außerhalb der Arbeitsordner lösen bei jedem Lesen eine Rückfrage aus. `/captures` steht in `.gitignore`, die Bilder landen also nicht im Repo.

## Emulator-Pool

- Alle Sitzungen teilen zwei Plätze unabhängig vom Agenten. Nur über `tools/emulator/pool.py` reservieren, nach der Prüfung sofort per Prozessende freigeben.
- Die Ports 5560 und 5562 sind dem Pool vorbehalten. Der Prozess hält exklusiv den zugehörigen lokalen Sperrport 25560 bzw. 25562.
- Voraussetzungen: Windows mit adb im PATH (`<Android-SDK>/platform-tools`) und SDK-Systemabbild `system-images;android-35;google_apis;x86_64`.
- Eigene Profile unter `%LOCALAPPDATA%/Sprachgarten/avd` starten fensterlos und verwerfen Änderungen beim Beenden.
- Jede Sitzung startet in rund 10 s aus dem sauberen Snapshot `golden` des Profils (SG-124.1, je Profil etwa 2,4 GB), danach stellt der Pool die Uhr des Geräts auf die Host-Zeit. Fehlt der Snapshot oder haben sich Emulator, Systemabbild oder Profil geändert, legt der Pool ihn mit einem einmaligen Kaltstart von etwa zwei bis drei Minuten neu an; scheitert das, läuft die Sitzung mit einem Kaltstart weiter.
- Ändert sich die Art, wie der Snapshot entsteht, `SNAPSHOT_FORMAT` in `pool.py` erhöhen.
- Tests des Pools: `python -B -m unittest discover -s tools/emulator`.
