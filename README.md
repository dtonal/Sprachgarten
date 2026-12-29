# Sprachgarten

Android-App zum Vokabellernen für Spanisch (`es-ES`) und Schwedisch (`sv-SE`). Die erste Version enthält nur Spanisch, Schwedisch folgt danach. Sie entsteht für den Eigengebrauch von zwei Personen und funktioniert offline: Training und Lernfortschritt brauchen kein Internet, keinen Server und kein Konto.

## Stand

Das Projekt ist in einer frühen Phase. Vorhanden sind:

- das Grundgerüst der App (Kotlin, Jetpack Compose, Hilt, ein Gradle-Modul) mit Architektur-Test,
- Build, Tests, Stil- und Lint-Prüfung in der CI,
- Werkzeuge zur Aufbereitung der Lexikon-Daten unter `tools/lexicon/`.

Die Lernfunktionen selbst sind noch im Aufbau. Was zum ersten nutzbaren Stand gehört, steht in der Vision und im MVP (doc-2).

## Bauen und testen

Voraussetzungen:

- Android SDK (die App braucht mindestens Android 15, API 35),
- ein JDK zum Starten von Gradle; die JVM für den Gradle-Daemon lädt Gradle selbst über die Toolchain (`gradle/gradle-daemon-jvm.properties`),
- für die Lexikon-Werkzeuge Python 3 mit den Paketen aus `tools/lexicon/requirements.txt`.

Den Pfad zum Android SDK erwartet Gradle in `local.properties` (`sdk.dir=…`) oder in der Umgebungsvariable `ANDROID_HOME`.

```
./gradlew assembleDebug          # Debug-APK bauen
./gradlew testDebugUnitTest      # Unit-Tests (JVM), inkl. Architektur-Test
./gradlew spotlessCheck          # Formatierung und Stil prüfen (ktlint)
./gradlew lint                   # Android Lint
python -m unittest discover -s tools/lexicon   # Tests der Lexikon-Werkzeuge
```

## Verteilung und Beiträge

- Es gibt keine veröffentlichte APK, weder als GitHub-Release noch als Download aus der CI und auch nicht in einem App-Store. Die App wird nur selbst gebaut und direkt installiert.
- Das Repository ist öffentlich, damit man die Arbeit nachvollziehen kann. Es ist nicht für Beiträge von außen gedacht.

## Dokumentation

Konzept und Planung liegen im Backlog ([Backlog.md](https://github.com/MrLesk/Backlog.md)):

- [Vision und MVP (doc-2)](backlog/docs/konzept/doc-2%20-%20Sprachgarten-–-Vision-MVP.md)
- [Architektur-Entscheidungen (doc-3)](backlog/docs/konzept/doc-3%20-%20Sprachgarten-–-Architektur-Entscheidungen.md)
- [Architekturdokumentation nach arc42 (doc-16)](backlog/docs/konzept/doc-16%20-%20Sprachgarten-–-Architekturdokumentation-arc42.md): Kontext, Bausteine, Laufzeit, Verteilung, Qualität und Risiken im Überblick
- weitere Konzepte unter [`backlog/docs/konzept/`](backlog/docs/konzept/), z. B. Lernregeln (doc-4), Datenquellen (doc-6) und Austauschformat (doc-7) für das Lexikon
- Arbeitsablauf und Review-Kriterien unter [`backlog/docs/workflow/`](backlog/docs/workflow/), offene Aufgaben unter [`backlog/tasks/`](backlog/tasks/), erledigte unter [`backlog/archive/tasks/`](backlog/archive/tasks/)

`CLAUDE.md` enthält die Arbeitsanweisungen für Claude Code, mit dem das Projekt entwickelt wird.

## Lizenz

Der eigene Inhalt dieses Repositorys (Code, Dokumente, Backlog, selbst erstellte Testdaten) steht unter der Apache License 2.0, siehe [LICENSE](LICENSE) und [NOTICE](NOTICE). Fremde Inhalte fallen nicht darunter, vor allem nicht die Lexikon-Daten, die eigene Lizenzen haben und nicht im Repository liegen. Sie sind in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) aufgeführt.
