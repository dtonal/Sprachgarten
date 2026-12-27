---
id: SG-104
title: Hell- und Dunkelmodus in der App umschalten
status: Done
assignee:
  - '@claude'
created_date: '2026-12-27T18:53:36Z'
updated_date: '2026-12-27T19:09:37Z'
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
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die App lässt sich auf dem Startbildschirm unter 'Erscheinungsbild' auf System, Hell oder Dunkel stellen. System ist voreingestellt und folgt wie bisher dem Gerät. Die Wahl liegt in SharedPreferences (nicht im Backup), wirkt sofort über SprachgartenTheme und die Systemleisten und bleibt nach einem Neustart erhalten. Unit-Tests für Zuordnung, Voreinstellung, Speichern und Wiederherstellen; im Emulator alle Bildschirme in beiden Modi geprüft. CHANGELOG ergänzt.
<!-- SECTION:FINAL_SUMMARY:END -->
