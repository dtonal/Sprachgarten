---
id: SG-108
title: Fünf eigene Trainingsklänge erstellen und offline einbinden
status: Done
assignee:
  - '@claude'
created_date: '2026-12-28T06:38:24Z'
updated_date: '2026-12-28T13:11:25Z'
labels: []
dependencies: []
ordinal: 104000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Separat durch den Entwickler bearbeitbarer Audioanteil aus SG-107. Die Klänge können unabhängig erstellt werden. Für die Integration stellt SG-107 TrainingSounds, die Ereignisse und den Schalter bereit. Ablage unter app/src/main/assets/training/. Die früher erzeugten Clips liegen nicht im Repository. Nur eigenes oder zur Veröffentlichung freigegebenes Material verwenden.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 sprout.wav enthält für richtige Antworten einen hellen aufsteigenden Glockenklang.
- [x] #2 glow.wav enthält für fast richtige Antworten einen sanften neutralen Ton.
- [x] #3 shake.wav enthält für falsche Antworten einen weichen tiefen Ton.
- [x] #4 bloom.wav enthält für die fünfte richtige Antwort in Folge einen harmonischen Dreiklang.
- [x] #5 finish.wav enthält zum regulären Abschluss eine kurze eigene Erfolgsmelodie.
- [x] #6 Alle fünf WAVs sind in der APK offline hörbar und unabhängig von Animationen abschaltbar. Ohne Ton schaltet sie stumm.
- [x] #7 Die Klänge überdecken keine Sprachausgabe und verzögern das Weiterlernen nicht.
- [x] #8 Die fünf Situationen, beide Schalter und die Sprachausgabe sind im Emulator geprüft und die Ergebnisse dokumentiert.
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
1. Fünf WAVs (Mono, 16 bit, 44,1 kHz, kurz) mit einem eigenen Python-Skript aus Sinus-Partialtönen synthetisieren, kein Fremdmaterial.
2. Skript unter tools/sounds/ ablegen, Ausgabe nach app/src/main/assets/training/.
3. Prüfen, dass TrainingSounds alle fünf dekodiert und der Klangschalter erscheint.
4. Emulator: fünf Situationen, Klangschalter, Ohne Ton und Sprachausgabe prüfen und dokumentieren.
5. Projektprüfungen, CHANGELOG, Review, PR.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung: Die fünf WAVs (Mono, 16 bit, 44,1 kHz, 0,42 bis 1,35 s) berechnet tools/sounds/make_training_sounds.py aus Sinus-Teiltönen, nur mit der Python-Standardbibliothek und ohne Fremdmaterial. Die Ausgabe ist deterministisch, Ablauf und Klangbeschreibung in tools/sounds/README.md. Die APK speichert die WAVs unkomprimiert, wie SoundPool.openFd es braucht.

Fehlerbehebung in TrainingSounds: Im Emulator verlor die App bei 3 von 5 Kaltstarts den Klangsatz. SoundPool meldet die Dekodierung über den Main-Looper. Beim Kaltstart kamen alle fünf Meldungen erst 4 bis 5 s nach dem Laden, die Decoder waren schon nach etwa 1,5 s fertig. Der Timeout von 5 s verwarf dann den fertigen Pool, und der Prozess blieb stumm. Der Timeout beträgt jetzt 30 s (LOAD_TIMEOUT_MILLIS), danach 6 von 6 Kaltstarts mit Klangsatz. play() gibt zurück, ob sofort ein Stream startete; die Aufrufer ignorieren den Wert, der Gerätetest nutzt ihn.

Emulator (Pixel_8_API_35, captures/sg-108): Der Schalter Trainingsklänge erscheint nur mit vollständigem Klangsatz (02). Richtig, fünfmal richtig in Folge, falsch und regulärer Abschluss starten je einen SoundPool-Stream der App (dumpsys audio, 04 bis 08). Fast richtig erscheint per Akzentfehler (13). In diesem Lauf trat der Kaltstartfehler auf, deshalb belegt TrainingSoundsAssetTest glow.wav auf dem Gerät. Trainingsklänge aus: kein Klang, Animation läuft (09, 10). Ohne Ton: kein Klang (11, 12). Vorzeitiges Beenden löst keine Erfolgsmelodie aus.

TrainingSoundsAssetTest (4 Tests, grün im Emulator): alle fünf Dateien vorhanden, unkomprimiert und dekodiert; jeder der fünf Klänge startet; Ohne Ton und der Klangschalter machen stumm, der Animationsschalter nicht; während der Sprachausgabe startet kein Klang.

Grenze: Im Emulator ist keine spanische Stimme installiert, die echte Sprachausgabe war deshalb nicht hörbar. Den Vorrang der Sprache belegen TrainingSoundsTest (CueQueue) und der Gerätetest. Die Klänge selbst hat niemand angehört; Probehören auf dem Gerät durch den Entwickler steht aus.

Prüfungen: assembleDebug, testDebugUnitTest, spotlessCheck, lint und connectedDebugAndroidTest grün. ClaudeAiClientTest lief einmal unter Emulatorlast in den Timeout von 1 min und war bei der Wiederholung grün; der Test hängt nicht mit dieser Änderung zusammen. Keine privaten Informationen oder Secrets im Diff.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Fünf eigene, aus Sinus-Teiltönen berechnete Trainingsklänge liegen offline in der APK. Ein Kaltstartfehler in TrainingSounds ist behoben: Der Timeout verwarf den Klangsatz, wenn der Main-Looper die Lademeldungen verzögerte. Ein Gerätetest prüft Dateien, Wiedergabe, beide Schalter und den Vorrang der Sprache. Probehören auf dem Gerät durch den Entwickler steht aus, die echte Sprachausgabe war im Emulator ohne spanische Stimme nicht hörbar.
<!-- SECTION:FINAL_SUMMARY:END -->
