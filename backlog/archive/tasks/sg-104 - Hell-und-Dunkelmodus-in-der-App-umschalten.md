---
id: SG-104
title: Hell- und Dunkelmodus in der App umschalten
status: Done
assignee:
  - '@claude'
created_date: '2026-12-27T18:53:36Z'
updated_date: '2026-12-27T19:11:27Z'
labels: []
dependencies: []
references:
  - >-
    backlog/tasks/sg-42 -
    Bestehende-Bildschirme-im-Stil-eines-Sprachgartens-gestalten.md
priority: medium
type: feature
ordinal: 99000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Die App folgt bisher nur der Systemeinstellung des Geräts. Steht das Gerät auf dunkel, erscheint auch die App mit dunklem Hintergrund, und eine eigene Einstellung dafür gibt es nicht. Beim Lernen strengt der dunkle Hintergrund die Augen an. Man soll in der App selbst zwischen hellem und dunklem Erscheinungsbild wählen können, unabhängig davon, wie das restliche Gerät eingestellt ist.

Kontext: Das Farbschema mit heller und dunkler Variante stammt aus SG-42 (Gestaltung im Stil eines Sprachgartens). Beide Varianten gibt es also schon, es fehlt nur die Wahl in der App.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 In der App lässt sich das Erscheinungsbild zwischen „System“, „Hell“ und „Dunkel“ wählen
- [x] #2 „System“ ist voreingestellt und verhält sich wie bisher (folgt der Geräteeinstellung)
- [x] #3 Bei „Hell“ oder „Dunkel“ zeigt die App dieses Erscheinungsbild unabhängig von der Geräteeinstellung
- [x] #4 Die Wahl wirkt sofort ohne Neustart der App und bleibt nach einem Neustart erhalten
- [x] #5 Alle Bildschirme sind in beiden Modi gut lesbar (Kontrast von Text, Kacheln und Bedienelementen im Emulator geprüft, Screenshots beider Modi als Nachweis)
- [x] #6 Die gespeicherte Wahl wird mit Unit-Tests geprüft (Voreinstellung, Speichern, Wiederherstellen)
- [x] #7 CHANGELOG.md ist unter „Noch nicht ausgeliefert“ ergänzt
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [x] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. core.model: enum ThemeMode (SYSTEM, LIGHT, DARK) mit Zuordnung zu dunkel/hell (reine Logik, Unit-Test).
2. core.data.app: ThemePreferences (SharedPreferences 'appearance', nicht im Backup) mit StateFlow; Speichern/Wiederherstellen über eine kleine Store-Schnittstelle, Unit-Tests mit Fake-Speicher.
3. AppearanceViewModel (Hilt) mit StateFlow; MainActivity reicht den Modus an SprachgartenTheme; Systemleisten passend zum gewählten Modus.
4. Startbildschirm: Eintrag 'Erscheinungsbild' mit Auswahldialog System/Hell/Dunkel; Texte in strings.xml.
5. Emulator: beide Modi auf allen Bildschirmen prüfen, Screenshots unter captures/sg-104/.
6. CHANGELOG ergänzen, Review, PR.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- ThemeMode (core.model) mit System/Hell/Dunkel; isDark(systemDark) und fromStored (unbekannt/leer -> System).
- ThemeModeRepository (core.data.app) liest die Wahl beim Anlegen synchron, damit schon das erste Bild stimmt; Speicherung über ThemeModeStore, umgesetzt mit SharedPreferences 'appearance'. Nicht im Backup: die Backup-Regeln schließen nur learner.db und personal.db ein, deshalb keine Änderung daran.
- AppearanceViewModel; MainActivity reicht den Modus an SprachgartenTheme und stellt die Systemleisten (Statusleiste, Navigationsleiste) passend zum gewählten Modus ein, sonst wären die Symbole bei Hell auf dunklem Gerät unsichtbar.
- Startbildschirm: Eintrag 'Erscheinungsbild: <Wahl>' zwischen KI-Funktionen und Lizenzen, Dialog mit Radiobuttons; die Wahl wirkt sofort, der Dialog bleibt zum Vergleichen offen.
- Grenze: Der Splash-Screen beim Kaltstart folgt weiter dem Gerät (Fenster-Theme aus values-night), danach zeigt die App sofort die gewählte Variante.

Prüfung:
- assembleDebug, testDebugUnitTest, spotlessCheck, lint grün (Gradle mit --no-daemon, weil der geteilte Daemon einen KSP-Fehler 'Could not initialize class PluginEnabler' hatte).
- Unit-Tests: ThemeModeTest (Zuordnung, Voreinstellung, Rückfall), ThemeModeRepositoryTest (Voreinstellung, Speichern, Wiederherstellen nach Neustart, unbekannter Wert).
- Emulator (Pixel_8_API_35): System bei hellem Gerät, Dunkel bei hellem Gerät, Hell bei dunklem Gerät; Wahl sofort wirksam und nach force-stop erhalten. Alle Bildschirme (Start, Meine Wörter, Vokabeln suchen, Grammatik, Lesen, KI-Funktionen, Lizenzen, Training) in Hell und Dunkel gut lesbar, Statusleisten-Symbole passend. Screenshots unter captures/sg-104/ (21 Bilder, nicht im Repo).

### Review SG-104 (Projektmanager, 2026-12-27)

Geprüft: Branch sg-104-hell-dunkelmodus, Stand fafb675

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- keine

Hinweise:
- K2: AC #3 gilt erst ab dem ersten Compose-Bild. Der Splash-Screen beim Kaltstart folgt weiter dem Gerät (Fenster-Theme aus values-night). Die Grenze ist in den Implementation Notes genannt und für den Zweck gleichwertig. Der Entwickler entscheidet, ob das so bleibt.
- K13: `MainActivity.kt` Z. 68-72 nutzt `DisposableEffect(darkTheme)` mit leerem `onDispose {}` nur für einen Nebeneffekt. `LaunchedEffect(darkTheme)` oder `SideEffect` drückt das direkter aus. Funktional korrekt: Der Effekt läuft beim ersten Bild und bei jedem Wechsel von `darkTheme`, `enableEdgeToEdge` wird also wie bisher vor dem ersten Zeichnen gesetzt.
- K13: `ThemeModeRepository` liest beim Anlegen synchron aus SharedPreferences (`ThemeModeRepository.kt` Z. 53). Das passiert beim ersten Zugriff auf `appearanceViewModel.mode` in `setContent`, also auf dem Main-Thread. Das ist bewusst so, damit das erste Bild stimmt (KDoc und Notes), die Datei ist winzig, und andere Stores im Projekt machen es genauso (`WordAssistPreferences`, `PreferencesAiQuotaStore`). Ein konkretes Fehlerszenario gibt es nicht, deshalb nur Hinweis.

Belege:
- K1: Branch `sg-104-hell-dunkelmodus`, einziger Commit `fafb675 SG-104: Hell- und Dunkelmodus in der App umschalten` ab Basis 6617b97 (Backlog-Start).
- K2: AC #1 `AppearanceChoice.kt` (Dialog mit allen `ThemeMode.entries`), AC #2 `ThemeMode.DEFAULT = SYSTEM` und `fromStored(null)`, AC #3 `ThemeMode.isDark` an `SprachgartenTheme(darkTheme = ...)` und Systemleisten, AC #4 StateFlow im Singleton-Repository und SharedPreferences, im Emulator mit force-stop geprüft (Notes), AC #5 Emulator-Nachweis mit 21 Screenshots unter captures/sg-104/ (Notes), AC #6 `ThemeModeRepositoryTest`, `ThemeModeTest`, AC #7 `CHANGELOG.md` unter „Noch nicht ausgeliefert“.
- K3: alle sechs DoD-Punkte abgehakt und in den Notes belegt.
- K4: eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` auf fafb675: BUILD SUCCESSFUL, mit dem geteilten Daemon ohne KSP-Fehler.
- K5: `ThemeMode` in `core.model` ist durch `ThemeModeTest` abgedeckt (Zuordnung, Voreinstellung, unbekannter Wert, Rundlauf aller Namen).
- K6: `core.model.ThemeMode` ohne Android-Importe; kein Import aus `lang.es`/`lang.sv`; alle UI-Texte in `strings.xml` (sieben neue Einträge); keine neuen Abhängigkeiten oder Versionen; Backup-Regeln unverändert, die neue Datei `appearance` ist nicht eingeschlossen (`backup_rules.xml`, `data_extraction_rules.xml` schließen nur learner.db und personal.db ein).
- K8: Diff enthält nur Theme-Wahl, Tests, CHANGELOG und die Task-Datei.
- K9: Status Done, Assignee @claude, Plan, Notes mit Grenze (Splash-Screen) und Final Summary vorhanden, Task-Datei im Commit.
- K11: keine Namen, Pfade mit Benutzernamen oder Secrets im Diff und in der Commit-Nachricht.
- K12: noch kein PR. Der Diff berührt nichts von der Sperrliste (kein Manifest, keine Lerner-DB, keine Backup-Regeln, kein `.claude/`, kein `.github/`), das Label `low-risk` ist also zulässig.
- K13: Gelesen wurden `MainActivity.kt`, `ThemeModeRepository.kt`, `ThemeMode.kt`, `AppearanceChoice.kt`, `AppearanceViewModel.kt`, `AppearanceModule.kt`, die Änderung in `StartScreen.kt` und die Tests. Logik (`isDark`, `fromStored` mit Rückfall auf SYSTEM), Speichern über `edit { }` (apply) und der Dialogzustand über `rememberSaveable` sind korrekt. Kein Bildschirm fragt `isSystemInDarkTheme` an `SprachgartenTheme` vorbei ab (einzige Stelle `Theme.kt` Z. 117 als Vorgabewert).

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die App lässt sich auf dem Startbildschirm unter 'Erscheinungsbild' auf System, Hell oder Dunkel stellen. System ist voreingestellt und folgt wie bisher dem Gerät. Die Wahl liegt in SharedPreferences (nicht im Backup), wirkt sofort über SprachgartenTheme und die Systemleisten und bleibt nach einem Neustart erhalten. Unit-Tests für Zuordnung, Voreinstellung, Speichern und Wiederherstellen; im Emulator alle Bildschirme in beiden Modi geprüft. CHANGELOG ergänzt.
<!-- SECTION:FINAL_SUMMARY:END -->
