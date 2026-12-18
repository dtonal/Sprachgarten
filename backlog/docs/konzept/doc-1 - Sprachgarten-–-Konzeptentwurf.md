---
id: doc-1
title: Sprachgarten – Konzeptentwurf
type: specification
created_date: '2026-12-01T18:47:29Z'
updated_date: '2026-12-02T18:38:50Z'
tags:
  - konzept
---
# Sprachgarten – Konzeptentwurf

*KI-gestützte Sprachlern-App · Stand: 01.12.2026 · Version 0.1*

**Verknüpfte Tasks:** SG-1 (Vision & MVP-Umfang), SG-2 (Architektur-Grundentscheidungen), SG-3 (Secrets) · **MVP-Entscheidung:** doc-2 · **Architektur:** doc-3

---

## 1. Vision

Eine Sprachlern-App, die sich laufend an den tatsächlichen Wissensstand des Lernenden anpasst. Lesen, Vokabeltraining, Hören, Sprechen und fiktive Gespräche greifen ineinander und speisen ein gemeinsames Lernermodell.

Der Lernende muss nichts selbst kuratieren: Die App entscheidet, was als Nächstes dran ist. Der Lernende lernt nur.

## 2. Rahmen

| | |
|---|---|
| **Nutzer** | Person A (Spanisch) und Person B (Schwedisch) |
| **Ausgangsniveau** | beide nahezu Anfänger |
| **Anspruch** | Werkzeug für den Eigengebrauch, kein marktreifes Produkt |
| **Plattform** | Android |

## 3. Grundprinzipien

1. **Ein Lernermodell für alles.** Jede Aktivität ist gleichzeitig Übung *und* Messung. Alle Modi lesen aus dem Modell und schreiben in das Modell zurück.
2. **Keine manuelle Pflege.** Wörter kommen automatisch ins Training, aus Häufigkeit, Interessen und impliziten Signalen. Manuelles Hinzufügen gibt es höchstens als versteckte Option.
3. **Verständlicher Input (i+1).** Texte und Übungssätze bestehen fast nur aus bekannten Wörtern plus wenigen neuen (Ziel: 95–98 % Abdeckung).
4. **Echte Sprache, wo möglich.** Öffentliche Texte wie Nachrichten und einfache Sprache sind die Basis. Generierte Texte füllen Lücken, vor allem am Anfang.
5. **Hören und Sprechen von Beginn an.** Sie sind fester Bestandteil, kein Extra. Das ist besonders wichtig fürs Schwedische (Aussprache weicht stark vom Schriftbild ab).
6. **Sprachunabhängiger Kern.** Sprachspezifisches steckt in austauschbaren Modulen.

## 4. Lernkreislauf

```
        ┌──────────────┐
        │   Lexikon    │  (Häufigkeit, Niveau, Themen)
        └──────┬───────┘
               ▼
   ┌───────────────────────┐
   │      Lernermodell     │◄──────────────┐
   │ (pro Person/Sprache)  │               │
   └───────────┬───────────┘               │ Signale
               ▼                           │
   Vokabeltraining ──► Lesen/Hören ──► Gespräch/Schreiben
     (neue Wörter)     (Festigung)        (aktive Nutzung)
```

- Neue Wörter kommen ins Training (zuerst nach Häufigkeit, später auch aus Texten und Gesprächen).
- Texte enthalten gezielt Wörter, die „fast sitzen“, und festigen sie.
- Gespräche fordern die aktive Nutzung, Fehler werden zu kleinen Übungen.
- Das Modell wird nach jeder Aktivität aktualisiert, der nächste Inhalt ist entsprechend angepasst.

## 5. Lernermodell

Pro Person und Sprache werden geführt:

- **Wortwissen pro Lemma** (nicht pro Wortform: *gick* → *gå*, *hablé* → *hablar*)
  - Status: *unbekannt → im Training → sitzt* sowie *ignoriert*
  - Stufe auf der Übungsleiter (siehe 8.1)
  - Wiederholungsdaten (Spaced Repetition, z. B. FSRS)
  - Unterscheidung rezeptiv (verstehen) / produktiv (benutzen)
- **Grammatikwissen** als eigene Einheiten, z. B. spanische Zeitformen, *en/ett*, Verbzweitstellung. Katalog und Progression für Spanisch bis A2: doc-11.
- **Interessenprofil:** Gewichtung von Themen-Tags, abgeleitet aus dem Verhalten
- **Leistungsdaten:** Trefferquote, Tempo, Tagesform (steuert die Dosierung neuer Inhalte)

### Implizite Signale

| Aktivität | Signal | Bedeutung |
|---|---|---|
| Lesen | Wort angetippt | vermutlich unbekannt |
| Lesen | Absatz flüssig gelesen, Fragen richtig | enthaltene Wörter wahrscheinlich bekannt |
| Gespräch | Wort korrekt verwendet | aktiv beherrscht |
| Gespräch | Wort umschrieben / auf Deutsch eingeworfen | Kandidat fürs Training |
| Texte | Artikel geöffnet und zu Ende gelesen | Interesse am Thema |

### Kaltstart

Ein kurzer Einstufungstest mit häufigen Wörtern sowie optional einige Startinteressen.

## 6. Lexikon (allgemeiner Wortschatz)

Pro Sprache eine Wortdatenbank, unabhängig von Texten:

- Lemma, Wortart, Genus
- Häufigkeitsrang
- Niveaustufe (A1, A2, …)
- Themen-Tags (Essen, Wandern, Garten, Behörden, …)
- Beispielsätze mit Übersetzung
- **Feste Wendungen** als eigene Einträge (*¿qué tal?*, *tener ganas de*, *hur mår du?*, *det gör inget*)

**Mögliche Datenquellen** (noch zu prüfen):

- Häufigkeitslisten aus Untertitel-Korpora (OpenSubtitles)
- Schwedisch: Kelly-Liste (mit CEFR-Einstufung)
- Spanisch: Plan Curricular des Instituto Cervantes
- Beispielsätze: Tatoeba, Lücken per LLM
- Tags und Übersetzungen: einmalig per LLM erzeugen, stichprobenartig prüfen

### Wege ins Training

1. **Nach Häufigkeit:** das nächste häufige, unbekannte Wort (Standard am Anfang)
2. **Nach Thema:** z. B. passend zu den Interessen
3. **Aus Texten und Gesprächen:** über die impliziten Signale
4. *(optional, versteckt)* manuell

## 7. Textquellen-Pipeline

Läuft als nächtlicher Job im Backend, damit morgens frische, analysierte Texte bereitliegen.

1. **Sammeln:** RSS-Feeds, Wikipedia, gemeinfreie Literatur
2. **Extrahieren:** reinen Artikeltext gewinnen (z. B. `trafilatura`)
3. **Analysieren:** lemmatisieren (spaCy/Stanza), Abdeckung pro Person berechnen
4. **Auswählen:** Text in der Zielzone (95–98 %) und mit passendem Thema vorschlagen
5. **Anreichern (LLM):** unbekannte Wörter erklären, Sätze vereinfachen, Verständnisfragen erzeugen, Gesprächsanlässe ableiten

**Quellenideen** (noch zu prüfen):

| | Einfache Sprache | Normale Nachrichten |
|---|---|---|
| Schwedisch | 8 Sidor, Klartext (Sveriges Radio) | SVT Nyheter |
| Spanisch | Practica Español (EFE) | RTVE, BBC Mundo |

**Hinweise:** Paywalls meiden, öffentlich-rechtliche Quellen bevorzugen. Gespeicherte Artikel sind nur für den Eigengebrauch.

**Am Anfang:** generierte Mini-Geschichten aus dem aktuellen Wortschatz, bis echte Texte verständlich werden.

## 8. Übungsarten

● = von Anfang an sinnvoll · ○ = später

### 8.1 Wortschatz: die Übungsleiter

Jedes Wort klettert schrittweise:

1. ● **Erkennen:** Wort sehen und hören, Bedeutung aus vier Optionen wählen
2. ● **Hörverstehen:** nur Audio, Bedeutung wählen
3. ● **Abrufen:** Deutsch sehen, Zielwort tippen oder sprechen
4. ● **Im Kontext:** Lückensatz (echter Satz)
5. ○ **Frei benutzen:** eigenen Satz bilden, das LLM bewertet

- Antwortoptionen sind ähnliche Wörter, keine offensichtlich falschen.
- Übungssätze bestehen nur aus bekannten Wörtern plus dem einen neuen.

### 8.2 Lesen

- ● Antippen zum Nachschlagen (Erklärung im Kontext)
- ● Generierte Mini-Geschichten
- ● Verständnisfragen (anfangs auch auf Deutsch)
- ○ Echte Artikel (erst einfache Sprache, dann normale Zeitung)

### 8.3 Hören

- ● Diktat (hören, nachtippen)
- ● Minimalpaare (z. B. schwedisch *tak/tack*, Wortmelodien)
- ● Vorlesen per TTS, anfangs verlangsamt
- ○ Shadowing (hören und direkt nachsprechen)

### 8.4 Sprechen

- ● Aussprachecheck per Spracherkennung
- ● Mini-Rollenspiele (Café, Weg fragen, sich vorstellen)
- ○ Freie Gespräche (über gelesene Artikel, den eigenen Tag)

### 8.5 Schreiben

- ● Satzpuzzle (gut für die schwedische Wortstellung)
- ● Kurze Übersetzungen aus dem Deutschen
- ○ Tagebuch mit Korrektur; Fehler fließen ins Lernermodell

### 8.6 Grammatik (immer im Kontext)

- ● Konjugation im Satz (zentral fürs Spanische)
- ● Genus nebenbei mitgeprüft (*el/la*, *en/ett*)
- ○ Umformen („Mach daraus Vergangenheit“, „Sag das höflicher“)

Welche Grammatik-Einheiten es gibt und in welcher Reihenfolge sie drankommen, legt doc-11 fest (SG-54).

## 9. Sitzungsplanung

Der Lernende gibt nur ein Zeitbudget an (z. B. 20 Minuten). Die App stellt die Sitzung zusammen:

1. fällige Wiederholungen
2. neue Wörter, adaptiv dosiert (bei schwacher Leistung weniger)
3. kurzer Text, der die neuen Wörter enthält
4. kurzes Gespräch, in dem sie wieder vorkommen

## 10. Architektur (Skizze)

**Sprachunabhängiger Kern:**

- Lernermodell und Spaced Repetition
- Textauswahl nach Abdeckung
- Sitzungsplaner
- LLM-Anbindung (Generierung, Bewertung, Gespräche)
- TTS / Spracherkennung

**Sprachmodul (pro Sprache):**

- Lemmatisierer
- Lexikon
- Quellenliste
- Grammatik-Katalog (für Spanisch: doc-11)
- Besonderheiten (z. B. Zerlegung von Komposita im Schwedischen: *sjukhus* = *sjuk* + *hus*)

**Kosten und Latenz:** Vokabeltraining und Fortschrittslogik laufen lokal und deterministisch. Das LLM kommt nur dort zum Einsatz, wo es echten Mehrwert bringt (Gespräche, Bewertung freier Antworten, Anreicherung, Generierung).

## 11. Ideen für später

- Zum selben Nachrichtenereignis je einen Artikel auf Spanisch und Schwedisch, danach gemeinsamer Austausch auf Deutsch
- Weitere Sprachen über zusätzliche Sprachmodule

## 12. Offene Fragen

*Stand 02.12.2026: Alle Fragen aus dem Entwurf sind entschieden oder einem Task zugeordnet.*

- **Backend: selbst gehostet oder Cloud? Welches LLM, welche TTS/Spracherkennung?** → MVP ohne Backend und ohne LLM zur Laufzeit, System-TTS, keine Spracherkennung (doc-2, doc-3 E13). Backend und KI-Anbieter nach dem MVP bewusst vertagt (doc-3 E16).
- **Spanisch: Spanien oder Lateinamerika als Standardvariante?** → Spanien, `es-ES` (doc-3 E14).
- **Wie genau wird eine einzelne Übung bewertet (exakt, tolerant, LLM)?** → automatisch aus der Antwort, ohne Selbsteinschätzung (doc-3 E12); regelbasiert und offline, Regeln in doc-4 (SG-11). Ein LLM als Prüfer zur Laufzeit ist bewusst erst nach dem MVP vorgesehen (doc-4 R14).
- **Welche Gewichtung zwischen den Übungsarten im Sitzungsplaner?** → Im MVP gibt es nur die Übungsleiter (doc-2); Mischung aus Wiederholungen und neuen Wörtern siehe doc-8 (SG-18).
- **Datenquellen für Lexikon und Texte: Lizenzen und Verfügbarkeit prüfen** → Lexikon in SG-10.1 (unter den Bedingungen von doc-3 E19); Textquellen erst nach dem MVP.

## 13. MVP

Entschieden in SG-1, siehe **doc-2 „Sprachgarten – Vision & MVP“**: adaptives Vokabeltraining für Spanisch und Schwedisch, rein lokal, ohne LLM zur Laufzeit.
