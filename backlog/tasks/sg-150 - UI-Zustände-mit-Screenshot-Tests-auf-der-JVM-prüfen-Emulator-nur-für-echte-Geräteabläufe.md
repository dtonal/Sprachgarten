---
id: SG-150
title: >-
  UI-Zustände mit Screenshot-Tests auf der JVM prüfen, Emulator nur für echte
  Geräteabläufe
status: Done
assignee:
  - '@claude'
created_date: '2026-12-29T10:44:40Z'
updated_date: '2026-12-29T12:22:06Z'
labels: []
milestone: m-5
dependencies:
  - SG-146
priority: medium
type: enhancement
ordinal: 153000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Heute gilt jede UI-Änderung erst als fertig, wenn sie im Emulator gelaufen ist. Dafür reserviert die Sitzung einen der beiden Plätze im Pool, installiert die APK, steuert die App per adb und legt Screenshots von Hand an. Das ist der langsamste Schritt eines UI-Tasks. Parallele Sitzungen warten dabei aufeinander, und die Prüfung lässt sich nicht wiederholen. Layout, Zustände und Texte einzelner Screens lassen sich auch mit Compose-Screenshot-Tests auf der JVM prüfen (Robolectric ist schon eingebunden). Die Bilder kann der Agent direkt lesen, und unbeabsichtigte Änderungen fallen in den Unit-Tests auf. Der Emulator bleibt für das, was nur auf einem Gerät prüfbar ist.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Compose-Screens lassen sich in den JVM-Unit-Tests als Screenshot rendern und gegen eine Referenz vergleichen; eine Abweichung lässt `testDebugUnitTest` fehlschlagen
- [x] #2 Referenzbilder werden mit einem dokumentierten Befehl erzeugt oder aktualisiert
- [x] #3 Mindestens zwei bestehende Screens mit mehreren Zuständen (z. B. leer, gefüllt, Fehler) sind beispielhaft abgedeckt, einschließlich hellem und dunklem Erscheinungsbild
- [x] #4 Die Tests laufen stabil in der CI unter Linux und lokal unter Windows mit identischem Ergebnis
- [x] #5 Die erzeugten Bilder enthalten keine privaten Daten und nur Inhalte aus dem Testlexikon
- [x] #6 Die Definition of Done in `backlog/config.yml` und CLAUDE.md legen fest, wann Screenshot-Tests als Nachweis reichen und wann der Emulator weiter nötig ist (mindestens: Abläufe über mehrere Screens, Audio, Kamera, Hintergrundarbeit, Anbindung an andere Apps)
- [x] #7 Die Laufzeit von `testDebugUnitTest` steigt um höchstens einen in den Notizen begründeten Betrag
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Roborazzi (Gradle-Plugin + roborazzi, roborazzi-compose, roborazzi-junit-rule, compose-ui-test-junit4 für JVM) über libs.versions.toml einbinden, Robolectric mit GraphicsMode NATIVE.
2. Gemeinsame Test-Hilfe: festes Gerät (qualifiers), Theme hell/dunkel, feste Locale de, Referenzbilder unter app/src/test/screenshots/.
3. roborazzi.test.verify=true als Standard, damit testDebugUnitTest bei Abweichung fehlschlägt; Aufnahme per ./gradlew recordRoborazziDebug.
4. Beispiele: AiSettingsScreen (kein Key, Key gesetzt + Test ok, Key abgelehnt) und LexiconWishesScreen (leer, gefüllt, Fehler), je hell und dunkel; Inhalte nur aus Testlexikon bzw. fiktiv.
5. Toleranz für Linux/Windows bestimmen: lokal aufnehmen, in der CI verifizieren.
6. Laufzeit testDebugUnitTest vorher/nachher messen.
7. DoD in backlog/config.yml und CLAUDE.md: wann Screenshot-Tests reichen, wann Emulator nötig ist.
8. Build, Tests, spotlessCheck, lint; Review projektmanager; PR ohne low-risk (Sperrliste: CLAUDE.md, backlog/config.yml).
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung (SG-150):
- Werkzeug: Roborazzi 1.84.0 (Gradle-Plugin, roborazzi, roborazzi-compose, roborazzi-junit-rule) auf dem vorhandenen Robolectric 4.18.1 mit `@GraphicsMode(NATIVE)`, dazu compose-ui-test-junit4 für die JVM-Tests. Paparazzi schied aus: nicht voll mit Gradle 9 verträglich und zweite Render-Umgebung neben Robolectric.
- Hilfe `core.ui.Screenshots`: festes Gerät `de-w411dp-h891dp-port-xhdpi`, `Appearance` LIGHT/DARK, `captureScreen(screen, state, appearance)` rendert in `SprachgartenTheme` und vergleicht mit `app/src/test/screenshots/<screen>/<state>_<light|dark>.png`.
- `roborazzi.test.verify=true` in `gradle.properties`: `testDebugUnitTest` vergleicht und schlägt bei Abweichung fehl. Geprüft durch absichtliche Änderung (3× → 4× gefunden): 2 Tests rot; `recordRoborazziDebug` nimmt trotz des Verify-Standards auf und überschreibt die Referenz.
- Vergleich mit Roborazzi-Voreinstellung (keine Pixeländerung, kleine Farbabstände erlaubt). Ein erster Versuch mit `changeThreshold = 0.01` ließ die geänderte Ziffer durch und wurde verworfen.
- Beispiele: AI-Einstellungen (kein Key, Key funktioniert, Key abgelehnt + Limit erreicht) und Lexikon-Wünsche (leer, gefüllt, Laden fehlgeschlagen), je hell und dunkel, 12 Bilder, zusammen rund 900 KB.
- Inhalte: Wörter aus dem Testlexikon (el coche, el agua), Datum 12 Uhr UTC, keine privaten Daten, keine Keys.
- Doku: Abschnitt in CLAUDE.md (Befehl, Abgrenzung Screenshot-Test/Emulator), DoD in `backlog/config.yml`, Beispiel in doc-5 (B-Befund) angepasst, `app/src/test/screenshots/README.md`.
- Laufzeit `testDebugUnitTest --rerun` (Daemon warm, lokal Windows): vorher 57 s, nachher 66 s, also +9 s (+16 %). Die 12 Tests brauchen zusammen 8,6 s, davon 7,1 s die erste Klasse für das einmalige Laden der nativen Grafik und der Compose-Umgebung; jeder weitere Screen kostet etwa 0,25 s je Bild. Begründung: einmaliger Grundbetrag, danach billig; ersetzt für Einzel-Screens die Emulator-Prüfung (Minuten).
- Abhängigkeit SG-146 (Build-Cache) ist noch In Progress; für diese Umsetzung nicht nötig. Beide ändern `gradle.properties` an verschiedenen Stellen, beim späteren Merge ggf. rebasen.
- Sperrliste: CLAUDE.md, `backlog/config.yml`, doc-5 → kein `low-risk`, der Entwickler merged.
- DoD 4 (Emulator) entfällt: Die App-UI ändert sich nicht, nur Tests und Doku.

### Review SG-150 (Projektmanager, 2026-12-29)

Geprüft: Branch sg-150-screenshot-tests (PR #142), Stand d5b1c7c

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | blockiert |
| K3 Definition of Done | blockiert |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | blockiert |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | ok |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- K2: AC #4 (stabil in der CI unter Linux und lokal unter Windows mit identischem Ergebnis) ist nicht abgehakt, und die Implementation Notes begründen das nicht; nur die PR-Beschreibung nennt den ausstehenden Linux-Nachweis. Zum Prüfzeitpunkt steht `Build, Tests, Lint` von PR #142 auf pending (`gh pr checks 142`), der Nachweis fehlt also noch. Behebung: grüne CI abwarten, AC #4 abhaken und das Ergebnis (Run, identisch ohne Neuaufnahme) in den Notizen festhalten.
- K3: DoD #5 (Akzeptanzkriterien abgehakt, Abschlusszusammenfassung aktualisiert) ist nicht abgehakt und folgt direkt aus AC #4. DoD #4 (Emulator) ist in den Notizen als entfällt begründet und plausibel (keine Änderung unter app/src/main, nur Tests und Doku).
- K9: Status ist In Progress statt Done (Task-Datei, Frontmatter `status: In Progress`). Laut Auftrag bewusst bis zur grünen CI zurückgehalten; nach doc-5 trotzdem blockierend. Nach dem Nachtrag ist ein erneutes Review nötig, das danach nur noch Backlog-Änderungen sieht.

Hinweise:
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL; `testDebugUnitTest` war UP-TO-DATE, also mit identischen Eingaben schon grün gelaufen. Die Ausgabe meldet `Configuration debugCompileClasspath was resolved during configuration time` (Performance-Warnung von Gradle); ob sie mit dem Roborazzi-Plugin neu hinzukommt, habe ich nicht gegen main verglichen.
- K13: `Screenshots.captureScreen` (app/src/test/java/de/dtonal/sprachgarten/core/ui/Screenshots.kt, Zeile 40) nutzt den relativen Pfad `src/test/screenshots/...`. Das stimmt nur, solange das Arbeitsverzeichnis des Tests der Modulordner `app/` ist (Gradle-Standard). Ein Testlauf mit anderem Arbeitsverzeichnis (z. B. IDE-Konfiguration auf Projektwurzel) findet die Referenz nicht bzw. schreibt sie an den falschen Ort. Kein Fehler im dokumentierten Ablauf, eventuell im README erwähnen.
- K13: README app/src/test/screenshots/README.md formuliert „Kein Pixel darf sich ändern, kleine Farbabstände (Kantenglättung) sind erlaubt“; das liest sich widersprüchlich. Gemeint ist: kein Pixel über einem kleinen Farbabstand. Nur Wortlaut.
- K13: Das Qualifier-Präfix `de` in `Screenshots.DEVICE` ist wirkungslos, solange die Standard-Strings in `values/strings.xml` ohnehin deutsch sind; harmlos, aber der Kommentar suggeriert eine Wirkung.
- K10: Die Vorlage `.github/pull_request_template.md` nennt weiter nur den Emulator als UI-Nachweis. Im PR unter „Hinweise für das Review“ genannt (damit K10 erfüllt), ein Folge-Task auf main wäre für die spätere Angleichung sinnvoll.

Geprüft ohne Befund: Abhängigkeiten nur über libs.versions.toml (Roborazzi 1.84.0, Plugin per alias); keine Imports aus lang.es/lang.sv; Testinhalte (el coche, el agua) stehen in tools/lexicon/testlexicon/es.json; drei Referenzbilder angesehen (lexicon_wishes/load_failed_light, lexicon_wishes/filled_dark, ai_settings/key_rejected_light): keine privaten Daten, kein Key-Wert; Roborazzi ist nur testImplementation und landet nicht in der APK, daher kein Eintrag in den Lizenzhinweisen nötig; kein Test gelöscht oder gelockert; PR ohne Label `low-risk`, korrekt wegen Sperrliste (CLAUDE.md, backlog/config.yml, doc-5); Arbeitsbaum sauber.

REVIEW-ERGEBNIS: BLOCKIERT

Nachtrag nach dem Review:
- AC #4 belegt: CI-Run 52516955301 (PR #142, Stand d5b1c7c, ubuntu-latest) hat die 12 unter Windows aufgenommenen Referenzbilder im Verify-Modus (roborazzi.test.verify=true) ohne Neuaufnahme verglichen, Build, Tests, Lint grün. Lokal unter Windows auf demselben Stand ebenfalls grün.
- Review-Hinweise umgesetzt: README-Wortlaut zum Farbabstand präzisiert, Hinweis auf relative Pfade (Arbeitsverzeichnis app/) ergänzt, Kommentar zum Qualifier de korrigiert (legt die Locale unabhängig vom Host fest).
- Folge zur PR-Vorlage (.github/pull_request_template.md nennt nur den Emulator): als Hinweis für den Entwickler im PR genannt.

### Review SG-150 (Projektmanager, 2026-12-29)

Geprüft: Branch sg-150-screenshot-tests (PR #142), Stand 81e0a0b

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | Hinweis |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok |

Blockierend:
- keine

Hinweise:
- K12: Die PR-Beschreibung von #142 zeigt AC #4 weiter als offen („Linux-Nachweis über diesen PR“), die Task-Datei hakt es jetzt ab (gh pr view 142 --json body). Beim nächsten Push die Beschreibung angleichen und den CI-Run nennen. Der rote Check `Claude Review` (Run 52516955248) gehört zum Stand d5b1c7c mit damals offenem Task und muss nach dem Push neu laufen.
- K10: Weiterhin kein Folge-Task auf main für die Angleichung von `.github/pull_request_template.md` (nennt nur den Emulator als UI-Nachweis); `backlog search pull_request_template` findet keinen offenen Task. Im PR unter „Hinweise für das Review“ genannt, damit nicht blockierend.
- K4: Gradle meldet weiter `Configuration debugCompileClasspath/debugRuntimeClasspath was resolved during configuration time` (Performance-Warnung, kein Fehler).

Geprüft ohne Befund: Seit d5b1c7c ändert 81e0a0b nur einen KDoc-Kommentar in app/src/test/java/de/dtonal/sprachgarten/core/ui/Screenshots.kt (Zeile 24), app/src/test/screenshots/README.md (Wortlaut Farbabstand, Hinweis auf Arbeitsverzeichnis app/) und die Task-Datei; die drei K13-Hinweise des letzten Reviews sind damit umgesetzt, keine Logik geändert. AC #4 belegt durch `gh pr checks 142`: `Build, Tests, Lint` pass (Run 52516955301, Stand d5b1c7c), Referenzbilder unverändert seit d5b1c7c. Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` auf 81e0a0b: BUILD SUCCESSFUL, testDebugUnitTest und lint neu ausgeführt. Status Done, AC #1-#7 und DoD #1-#3, #5, #6 abgehakt, DoD #4 in den Notizen als entfällt begründet, Final Summary vorhanden. PR ohne Label `low-risk`, korrekt wegen Sperrliste (CLAUDE.md, backlog/config.yml, doc-5). Arbeitsbaum sauber, ein Commit noch nicht gepusht.

REVIEW-ERGEBNIS: BESTANDEN

Merge von main (SG-147, SG-148): Konflikt in CLAUDE.md aufgelöst. SG-148 hat CLAUDE.md gestrafft und die Emulator-Abläufe in den Skill geraetepruefung verschoben; die SG-150-Abgrenzung steht jetzt knapp unter „Befehle“ in CLAUDE.md und ausführlich im Skill .claude/skills/geraetepruefung/SKILL.md. Keine Code-Änderung.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Compose-Screens werden jetzt in testDebugUnitTest mit Robolectric (native Grafik) und Roborazzi gerendert und mit Referenzbildern unter app/src/test/screenshots/ verglichen; eine Abweichung lässt den Lauf fehlschlagen, ./gradlew recordRoborazziDebug nimmt neu auf. Beispielhaft abgedeckt: AI-Einstellungen und Lexikon-Wünsche mit je drei Zuständen in hell und dunkel (12 Bilder, Inhalte aus dem Testlexikon). CLAUDE.md, DoD in backlog/config.yml und doc-5 grenzen ab, wann Screenshot-Tests als Nachweis reichen und wann der Emulator nötig bleibt. Laufzeit von testDebugUnitTest +9 s (57 s -> 66 s), überwiegend einmaliger Start der nativen Grafik.
<!-- SECTION:FINAL_SUMMARY:END -->
