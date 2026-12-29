---
id: SG-17
title: System-Stimme für Spanisch auf dem Gerät von Person A prüfen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T18:36:05Z'
updated_date: '2026-12-05T16:36:34Z'
labels:
  - audio
  - konzept
milestone: m-1
dependencies: []
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
priority: high
type: spike
ordinal: 16000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Das MVP spricht Wörter und Beispielsätze mit der eingebauten Android-Sprachausgabe (doc-3 E13), offline und ohne Kosten. Ob die Stimmen für `es-ES` und `sv-SE` (E14) auf den beiden Zielgeräten verfügbar, offline nutzbar und gut genug zum Lernen sind, ist ungeprüft. Laut E13 soll das vor dem Bau geschehen. Für Schwedisch ist es besonders wichtig, weil die Aussprache stark vom Schriftbild abweicht und Stufe 2 der Übungsleiter (Hörverstehen) nur über Audio läuft.

Person A nutzt das Spanische, Person B das Schwedische (Android 15, je ein eigenes Gerät). Die Qualität der jeweiligen Stimme beurteilt die Person, die mit ihr lernt. Der Emulator ersetzt diese Prüfung nicht.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Auf dem Gerät von Person A ist eine Stimme für es-ES installiert und funktioniert ohne Netzverbindung
- [x] #2 Eine Probeliste aus häufigen Wörtern, festen Wendungen und kurzen Sätzen wurde angehört; Person A hat die Verständlichkeit beurteilt
- [x] #3 Ergebnis ist in den Task-Notizen festgehalten: TTS-Engine, Stimme, Offline-Fähigkeit, Beurteilung, auffällige Fehlaussprachen
- [x] #4 Ist die Stimme unbrauchbar, ist eine Alternative benannt (z. B. andere TTS-Engine) und die Folge für doc-3 E13 mit dem Entwickler entschieden
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Probeliste es-ES zusammenstellen (häufige Wörter mit typischen Ausspracheproblemen, feste Wendungen, kurze Sätze) und mit Prüfanleitung in den Notizen ablegen.
2. Prüfanleitung für das Gerät von Person A: TTS-Engine und es-ES-Stimme prüfen bzw. installieren, im Flugmodus über die Bedienungshilfe Vorlesen (Select to Speak) mit der Systemstimme anhören. Optional per adb Engine und Standard-Locale auslesen.
3. Entwickler/Person A führen die Prüfung durch; Ergebnis (Engine, Stimme, Offline, Beurteilung, Fehlaussprachen) in den Notizen festhalten.
4. Bei unbrauchbarer Stimme Alternative benennen und Folge für doc-3 E13 mit dem Entwickler entscheiden.
5. Kein App-Code: Build-/Test-DoD-Punkte entfallen mit Begründung.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-03 (aus SG-10.4, doc-2 Abschnitt 7): Das MVP enthält nur Spanisch, Schwedisch folgt nach dem MVP mit SG-33. Task darauf angepasst. Die Prüfung der sv-SE-Stimme auf dem Gerät von Person B gehört zu SG-33.

## Prüfvorbereitung (2026-12-05)

### Probeliste es-ES

Die Liste deckt die für es-ES typischen Stolperstellen ab: ceceo (c/z), r/rr, ll, ñ, j/g vor e/i, gu/gü, stummes h, Betonung mit und ohne Akzent, Diphthonge/Hiate, Fragen und Ausrufe, *vosotros*-Formen, Uhrzeit und Zahlen.

- Wörter: el coche, el ordenador, la ciudad, gracias, cerveza, zapato, el perro, pero, caro / carro, llamar, la calle, el año, mañana, jueves, la gente, el agua, guerra, pingüino, hoy, ahora, la tienda, el miércoles, la habitación, el hijo, vosotros, el examen, el aeropuerto
- Feste Wendungen: ¿Qué tal?, ¿Cuánto cuesta?, por favor, de nada, tener ganas de, echar de menos, a lo mejor, ¡Que aproveche!
- Kurze Sätze: Me llamo Ana y vivo en Madrid. / ¿Dónde está la estación de tren? / Quiero un café con leche, por favor. / Mañana vamos a la playa. / ¿Vosotros habláis inglés? / El niño come una manzana. / Hace mucho calor en verano. / No sé si él viene o no. / Son las tres y media. / Llegué ayer a las 10:30.

Worauf achten: Wird c/z als [θ] gesprochen (europäisch) oder als [s] (lateinamerikanisch)? Klingen pero/perro und caro/carro verschieden? Liegt die Betonung richtig (miércoles, habitación)? Steigt die Stimme bei Fragen? Wird 10:30 sinnvoll gelesen?

### Prüfanleitung für das Gerät von Person A

1. Einstellungen > System > Sprachen > Sprachausgabe (Text-in-Sprache): bevorzugte Engine notieren (z. B. Sprachdienste von Google, Samsung TTS).
2. Bei der Engine unter Einstellungen > Sprachdaten installieren: „Spanisch (Spanien)“ herunterladen, nicht nur Spanisch (USA/Mexiko). Bei mehreren Stimmen die gewählte notieren.
3. Flugmodus einschalten, WLAN aus.
4. Probeliste in eine Notiz-App kopieren und mit der Bedienungshilfe „Vorlesen“ (Select to Speak) abspielen. Die Bedienungshilfe nutzt die System-TTS, also dieselbe Stimme wie später die App. Hinweis: Vorlesen nimmt die Systemsprache; ist das Gerät auf Deutsch, in den TTS-Einstellungen die Sprache auf Spanisch (Spanien) stellen oder die Notiz-App mit Spanisch-Markierung nutzen. Alternativ in den TTS-Einstellungen bei „Spanisch (Spanien)“ über „Beispiel anhören“ prüfen, ob die Stimme offline überhaupt spricht.
5. Person A beurteilt: verständlich und natürlich genug zum Lernen? Auffällige Fehlaussprachen mit Nummer aus der Liste notieren.
6. Optional per USB-Debugging: `adb shell settings get secure tts_default_synth` und `adb shell settings get secure tts_default_locale` liefern Engine und Standardsprache.

## Ergebnis der Prüfung (2026-12-05)

- Gerät: Gerät von Person A (Android 15)
- TTS-Engine: „Spracherkennung und Synthese von Google“ (bevorzugtes Modul)
- Stimme: Spanisch, Variante Spanien (es-ES); c/z wird europäisch als [θ] gesprochen
- Offline: Probeliste im Flugmodus ohne WLAN vollständig vorgelesen
- Beurteilung durch Person A: gut verständlich, brauchbar zum Lernen
- Zahlen und Uhrzeit werden spanisch gelesen
- Auffällige Fehlaussprachen: keine
- Abgespielt über die Bedienungshilfe „Vorlesen“, die dieselbe System-TTS nutzt wie später die App

Folge: doc-3 E13 bleibt unverändert, das MVP nutzt System-TTS mit der Google-Engine. Für SG-24 relevant: Die App sollte beim Start prüfen, ob die Sprache es-ES verfügbar ist (`isLanguageAvailable`), und sonst auf die Installation der Sprachdaten hinweisen.

## DoD
- #1 bis #4 entfallen: Spike ohne Code- oder UI-Änderung, nur die Task-Datei ändert sich.
- AK #4 entfällt: Die Stimme ist brauchbar, eine Alternative ist nicht nötig.

### Review SG-17 (Projektmanager, 2026-12-05)

Geprüft: Branch sg-17-tts-stimme-spanisch, Stand 4d6ce70

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | entfällt |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | entfällt |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |

Blockierend:
- keine

Hinweise:
- keine

Belege:
- K1: Branch `sg-17-tts-stimme-spanisch`, Commits d2d1a95 und 4d6ce70 im Format `SG-17: <Titel>`; `git log` ab Abzweigpunkt 82d64ce enthält nur diese beiden Commits.
- K2: AK #1 bis #3 durch Abschnitt „Ergebnis der Prüfung (2026-12-05)“ belegt (Engine, Stimme es-ES mit [θ], Flugmodus ohne WLAN, Beurteilung durch Person A, keine Fehlaussprachen); Probeliste mit 27 Wörtern, 8 Wendungen, 10 Sätzen in den Notizen, Zahlen in der Final Summary stimmen. AK #4 ist bedingt und trifft nicht zu (Stimme brauchbar), in den Notizen unter „DoD“ begründet.
- K3: DoD #5 und #6 abgehakt, #1 bis #4 in den Notizen als „entfällt“ begründet (Spike ohne Code- oder UI-Änderung).
- K4 bis K6: `git diff 82d64ce..HEAD --stat` zeigt nur die Task-Datei unter `backlog/tasks/`, keine Code-, Build-, Hook- oder Tool-Dateien.
- K7: doc-3 E13 (Folgerung: Stimmen vor dem Bau anhören) wird für es-ES erfüllt; sv-SE ist laut Notiz vom 2026-12-03 nach doc-2 Abschnitt 7 zu SG-33 verschoben. E13 bleibt unverändert, E14 (es-ES) ist eingehalten.
- K8: Diff enthält nur die Task-Datei von SG-17.
- K9: Status Done, Assignee @claude, Plan, Notizen und Final Summary vorhanden, Task-Datei ist Teil des Diffs; `git status` sauber.
- K10: Der Hinweis für SG-24 (Verfügbarkeit von es-ES prüfen, sonst Hinweis) ist durch SG-24 AK #4 bereits abgedeckt; keine offenen Punkte ohne Task.
- K11: Keine Klarnamen, Pfade oder Secrets; Personen nur als Person A; „Ana“ und „Madrid“ sind Beispielinhalte der Probeliste.
- K12: Zum Branch existiert noch kein PR (`gh pr list --head sg-17-tts-stimme-spanisch` leer).

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die System-Sprachausgabe für Spanisch auf dem Gerät von Person A ist geprüft und brauchbar. Engine: Spracherkennung und Synthese von Google, Stimme Spanisch (Spanien, es-ES), funktioniert im Flugmodus. Person A hat eine Probeliste aus 27 Wörtern, 8 Wendungen und 10 Sätzen angehört und als gut verständlich beurteilt; Fehlaussprachen sind nicht aufgefallen. doc-3 E13 bleibt unverändert. Probeliste und Prüfanleitung stehen in den Notizen und dienen SG-33 als Vorlage für sv-SE.
<!-- SECTION:FINAL_SUMMARY:END -->
