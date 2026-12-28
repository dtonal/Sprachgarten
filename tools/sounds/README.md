# Trainingsklänge

`make_training_sounds.py` erzeugt die fünf Klänge des Trainings (SG-108) unter `app/src/main/assets/training/`. Jeder Klang wird aus Sinus-Teiltönen berechnet, es gibt kein Fremdmaterial und damit keine Lizenzfragen. Das Skript braucht nur die Python-Standardbibliothek und erzeugt die Dateien bei jedem Lauf byteweise gleich.

```
python tools/sounds/make_training_sounds.py                 # schreibt die Assets
python tools/sounds/make_training_sounds.py --out <ordner>  # zum Probehören an anderer Stelle
```

| Datei | Anlass | Klang |
|---|---|---|
| `sprout.wav` | richtige Antwort | zwei helle Glockentöne aufwärts (E6, H6) |
| `glow.wav` | fast richtig | sanfter, gleichbleibender Ton (A5) |
| `shake.wav` | falsche Antwort | weicher tiefer Ton, leicht sinkend (A3) |
| `bloom.wav` | fünfte richtige Antwort in Folge | gebrochener C-Dur-Dreiklang mit Oktave |
| `finish.wav` | regulärer Abschluss | kurze Melodie (G5 C6 E6 D6), endet auf C-Dur |

Format: WAV, Mono, 16 bit, 44,1 kHz, jeweils unter 1,4 Sekunden. Die APK speichert WAVs unkomprimiert; das braucht `SoundPool`, um sie per Dateideskriptor zu öffnen. `TrainingSounds` gibt die Klänge erst frei, wenn alle fünf Dateien dekodiert sind; `TrainingSoundsAssetTest` prüft das auf dem Gerät.

Klang ändern: Werte im Skript anpassen, neu erzeugen, im Emulator oder auf dem Gerät anhören und Skript und WAVs zusammen committen.
