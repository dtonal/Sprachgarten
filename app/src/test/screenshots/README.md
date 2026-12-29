# Referenzbilder der Screenshot-Tests (SG-150)

Die Tests `*ScreenshotTest` unter `app/src/test/java` rendern Compose-Screens mit Robolectric
(native Grafik) und Roborazzi auf der JVM und vergleichen sie mit den Bildern in diesem Ordner.
Je Screen ein Unterordner, je Zustand ein Bild in hellem und dunklem Erscheinungsbild:
`<screen>/<zustand>_<light|dark>.png`. Gerät: Telefon 411 × 891 dp, xhdpi, Deutsch
(`Screenshots.DEVICE`).

```
./gradlew testDebugUnitTest                                   # vergleicht, eine Abweichung lässt den Lauf fehlschlagen
./gradlew recordRoborazziDebug                                # schreibt alle Referenzbilder neu
./gradlew recordRoborazziDebug --tests "*AiSettingsScreenshotTest"   # nur die eines Screens
```

- `roborazzi.test.verify=true` in `gradle.properties` macht den Vergleich zum Standard von
  `testDebugUnitTest`; `recordRoborazziDebug` nimmt stattdessen auf.
- Schlägt ein Vergleich fehl, liegen Vergleichsbilder (Referenz, neu, Unterschied) unter
  `app/build/outputs/roborazzi/` als `<zustand>_<light|dark>_compare.png`.
- Nach dem Aufnehmen die geänderten Bilder ansehen und nur gewollte Änderungen committen.
- Verglichen wird mit der Voreinstellung von Roborazzi: Kein Pixel darf sich ändern, kleine
  Farbabstände (Kantenglättung) sind erlaubt. So sind die Bilder unter Windows und in der CI unter
  Linux gleich.
- Inhalte nur aus dem Testlexikon oder erfundene Werte, keine privaten Daten (öffentliches Repo).
  Datumswerte auf 12 Uhr UTC legen, damit der Tag in jeder Zeitzone gleich ist.
- Keine laufenden Animationen (z. B. Fortschrittsanzeigen) aufnehmen, sie machen die Bilder
  unbeständig.
