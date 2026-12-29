---
id: doc-2
title: Sprachgarten – Vision & MVP
type: specification
created_date: '2026-12-01T18:52:05Z'
updated_date: '2026-12-29T10:30:00Z'
tags:
  - konzept
  - mvp
---
# Sprachgarten – Vision & MVP

*Stand: 01.12.2026, MVP-Umfang geändert am 03.12.2026 (Abschnitt 7), Lexikon-Umfang am 04.12.2026, Ausbau nach dem MVP am 05.12.2026 (Abschnitte 5 und 8), Regeln für KI-Inhalte am 21.12.2026 (Abschnitt 5), didaktischer Ausbau am 29.12.2026 (Abschnitt 5) · Ergebnis von SG-1 · Grundlage: doc-1 (Konzeptentwurf) · Status: entschieden*

---

## 1. Vision

Sprachgarten ist eine KI-gestützte Android-App zum Sprachenlernen, die sich laufend an den tatsächlichen Wissensstand anpasst. Vokabeltraining, Lesen, Hören, Sprechen und Gespräche speisen langfristig ein gemeinsames Lernermodell. Der Lernende muss nichts selbst pflegen: Die App entscheidet, was als Nächstes dran ist.

**Problem, das die App löst:** Übliche Apps arbeiten mit starren Lektionen und Wortlisten, die nicht wissen, was man schon kann. Eigene Vokabelkarten zu pflegen kostet Zeit. Sprachgarten nimmt dem Lernenden die Kuratierung ab und hält jede Übung in der Zone „fast schon gekonnt“.

## 2. Zielgruppe und Lernziele

| Person | Sprache | Ausgangsniveau | Ziel |
|---|---|---|---|
| Person A | Spanisch | nahezu Anfänger | alltagstauglicher Grundwortschatz, später Zeitungstexte lesen und Gespräche führen |
| Person B | Schwedisch | nahezu Anfängerin | alltagstauglicher Grundwortschatz, später Zeitungstexte lesen und Gespräche führen |

- Das MVP richtet sich zuerst an Person A (Spanisch). Schwedisch für Person B folgt später, nach dem Ausbau der App (Abschnitte 7 und 8).
- Werkzeug für den Eigengebrauch, kein marktreifes Produkt.
- Jede Person nutzt die App auf ihrem eigenen Android-Handy.

## 3. MVP: Funktionen

Die erste Version ist ein **adaptives Vokabeltraining für Spanisch**. Schwedisch folgt nach dem MVP (Abschnitt 7).

1. **Spanisch zuerst, weitere Sprachen vorbereitet.** Der Kern ist sprachunabhängig, Spanisch und Schwedisch sind je ein Sprachmodul. Ausgeliefert und geprüft wird im MVP nur Spanisch.
2. **Lexikon pro Sprache:** Grundwortschatz nach Häufigkeit mit Wortart, Genus (*el/la*, *en/ett*), Übersetzung, Beispielsätzen und festen Wendungen.
3. **Lexikon wird vorab aufbereitet** (Häufigkeitsliste plus einmalige LLM-Anreicherung) und mit der App ausgeliefert. Das MVP braucht **zur Laufzeit kein LLM und kein Backend**.
4. **Lernermodell pro Lemma:** Status (*unbekannt → im Training → sitzt*), Stufe auf der Übungsleiter, Wiederholungsdaten.
5. **Spaced Repetition** (z. B. FSRS).
6. **Übungsleiter Stufen 1–4:**
   1. Erkennen: Wort sehen und hören, Bedeutung aus vier Optionen wählen; Option „kenne ich schon“ stuft ein Wort direkt höher ein
   2. Hörverstehen: nur Audio, Bedeutung wählen
   3. Abrufen: Deutsch sehen, Zielwort tippen
   4. Im Kontext: Lückensatz
7. **Audio per Text-to-Speech** für Wörter und Beispielsätze.
8. **Automatische Wortauswahl:** Neue Wörter kommen nach Häufigkeit ins Training, im MVP ohne manuelle Pflege. Nach dem MVP lassen sich spanische Wörter optional vorziehen und fehlende ergänzen (doc-3 E20). Kein Einstufungstest; Start bei den häufigsten Wörtern.
9. **Adaptive Dosierung:** Die Zahl neuer Wörter pro Sitzung richtet sich nach der aktuellen Trefferquote. Gemessen wird sie über die letzten auswertbaren Antworten, nicht über eine feste Zahl von Sitzungen (Regeln in doc-8 S4).
10. **Sitzung nach Zeitbudget:** Der Lernende wählt eine Dauer (z. B. 10/20 Minuten). Die App mischt fällige Wiederholungen und neue Wörter.
11. **Fortschrittsanzeige:** einfache Übersicht, wie viele Wörter im Training sind und wie viele sitzen.
12. **Ein Profil pro Gerät**, alle Lerndaten lokal.

## 4. Nicht-Ziele der ersten Version

- **Keine Konten, kein Cloud-Sync:** Daten bleiben auf dem Gerät.
- **Kein Play Store:** Installation per APK auf den eigenen Geräten.
- **Keine weiteren Sprachen und kein iOS:** nur Spanisch, nur Android. Schwedisch folgt später (Abschnitt 8).
- **Keine Gamification mit Druck:** keine Tages-Streaks, Ranglisten oder Strafen. Ein Spiel ohne Druck ist seit 28.12.2026 erlaubt (Entscheidung des Entwicklers, doc-14).
- **Kein Sprechen:** Antworten werden getippt, keine Spracherkennung.

## 5. Nach dem MVP (geplant)

Als Erstes nach dem MVP (Abschnitt 8, Meilenstein m-2), in dieser Reihenfolge:

- Grammatik als eigene Wissenseinheiten, beginnend mit der Konjugation (seit 17.12.2026 vorgezogen, SG-54 und SG-48). Katalog und Progression für Spanisch bis A2: doc-11.
- KI-generierte Inhalte, die zum Lernstand passen: Lückensätze, die vorab im Hintergrund entstehen und in der Sitzung die Sätze aus dem Lexikon ergänzen, und Mini-Geschichten aus dem eigenen Wortschatz mit Antippen zum Nachschlagen und Verständnisfragen in einem eigenen Bereich „Lesen“. Anbindung und Anbieter sind in SG-40 entschieden (doc-3 E16: Claude-API direkt aus der App, Key je Gerät, Sonnet 5.5), die Regeln für die Inhalte in SG-41 (doc-12).

Danach, Reihenfolge noch offen:

- Echte Artikel über die Textquellen-Pipeline (braucht ein Backend)
- Gespräche und Mini-Rollenspiele mit dem LLM
- Übungsleiter Stufe 5 (frei benutzen), Sprechen per Spracherkennung, Diktat, Minimalpaare. Seit 29.12.2026 im Meilenstein m-4 „Didaktischer Ausbau“ nach doc-17: Hörverstehen auf Satzebene (Diktat, Satz hören, Hörgeschichte, Minimalpaare), Nachsprechen ohne Spracherkennung, Wortverbindungen und bessere Rückmeldung; Spracherkennung und Stufe 5 bleiben danach (doc-17 D10).
- Interessenprofil und themenbasierte Wortauswahl
- Spiel „La Finca“ nach doc-14 (entschieden am 28.12.2026): Gartenansicht (SG-109), Gärtner-Modus, begehbare Finca, später Welt und Abenteuer. Die Engine-Frage klärt der Spike SG-110. Tages-Streaks bleiben ausgeschlossen.
- Schwedisch für Person B: Startpaket des Lexikons aufbereiten (doc-6 Q4), Stimme prüfen, Sprachwahl in der App (SG-33). Kommt erst, wenn die App für Spanisch ausgebaut ist (Abschnitt 8).

## 6. Folgen für andere Tasks

- **SG-2 (Architektur):** Für das MVP genügt eine rein lokale App (z. B. Room als Datenbank). Ein Backend wird erst mit Textpipeline oder Gesprächen nötig, sollte aber in der Architektur vorgesehen sein.
- **SG-3 (API-Keys):** Zur Laufzeit wird im MVP kein KI-Key gebraucht. Ein Key wird nur für die einmalige Lexikon-Aufbereitung benötigt, und die läuft außerhalb der App (seit 03.12.2026 über die Batch-API, doc-3 E15).

## 7. Änderung am 03.12.2026: MVP nur mit Spanisch

**Entscheidung des Entwicklers (in SG-10.4):** Das MVP enthält nur Spanisch für Person A. Schwedisch für Person B folgt nach dem MVP (seit 05.12.2026 erst nach dem Ausbau der App, Abschnitt 8).

**Begründung:** Die Lexikon-Anreicherung läuft über die kostenpflichtige Claude-API (doc-3 E15). Mit nur einer Sprache halbieren sich die Kosten der Anreicherung, und auch die übrigen sprachbezogenen Prüfungen (Stimme, Emulator-Durchläufe, Inbetriebnahme) fallen nur einmal an. Spanisch kommt zuerst, weil Person A damit lernt und die Probe für Spanisch schon geprüft ist.

**Was bleibt:**

- Die Architektur bleibt mehrsprachig: Kern, Sprachschnittstelle und das Sprachmodul Schwedisch (SG-19) bleiben im Code und in den Tests. Neue Kernfunktionen dürfen nichts Spanisch-Spezifisches voraussetzen.
- Die schwedische Rohliste (SG-10.3), die Kuration und das schon angereicherte erste Paket (50 Einträge) bleiben in der privaten Ablage erhalten.
- Das Testlexikon für CI und Tests (SG-10.5) darf weiter beide Sprachen enthalten, damit der Kern sprachunabhängig geprüft bleibt.

**Was sich im MVP ändert:**

- Lexikon: Nur das spanische Lexikon wird angereichert und geprüft (SG-10, SG-10.7), und zwar zunächst nur das Startpaket mit den ca. 300 häufigsten Wörtern. Weitere Pakete folgen, wenn das MVP sich bewährt hat und die Wörter knapp werden (Entscheidung vom 04.12.2026, doc-6 Q4).
- Sprachausgabe: Nur die Stimme für `es-ES` wird auf dem Gerät von Person A geprüft (SG-17, SG-24).
- App: Das MVP startet ohne Sprachwahl direkt mit Spanisch. Die Sprachwahl kommt mit Schwedisch (SG-27).
- Inbetriebnahme: nur auf dem Gerät von Person A (SG-28).
- Alle Folgearbeiten für Schwedisch sammelt ein eigener Task nach dem MVP.

## 8. Änderung am 05.12.2026: Ausbau vor Schwedisch, KI-Inhalte zuerst

**Entscheidung des Entwicklers:** Nach dem MVP wird zuerst die App für Spanisch ausgebaut, Schwedisch kommt erst deutlich später. Der erste Ausbau und das Key-Feature sind KI-generierte Inhalte, die zum Lernstand passen und vor bzw. zu Beginn einer Sitzung erzeugt werden (Meilenstein m-2). Seit SG-41 (21.12.2026, doc-12): Lückensätze entstehen vorab im Hintergrund, Geschichten auf Wunsch im Bereich „Lesen“.

**Begründung:** Die App soll erst für eine Sprache richtig gut werden, bevor eine zweite dazukommt. KI-Inhalte aus dem eigenen Wortschatz machen den Unterschied zu üblichen Vokabel-Apps aus und führen zum Ziel, Texte zu lesen (Abschnitt 2).

**Folgen:**

- Mit dem ersten KI-Feature stand die vertagte Entscheidung doc-3 E16 an (Anbindung, Anbieter, Schlüsselverwaltung): entschieden am 21.12.2026 in SG-40, umgesetzt mit SG-74. Die Regeln für die Inhalte (Arten, Zeitpunkt, Prüfung, Rückfall ohne Netz) stehen seit dem 21.12.2026 in doc-12 (SG-41), aufbauend auf dem Muster aus doc-4 R14.
- Das Training bleibt ohne Netz vollständig nutzbar. KI-Inhalte ergänzen die Übungen aus dem Lexikon, sie ersetzen sie nicht.
- Für das MVP selbst ändert sich nichts: weiterhin ohne Internet-Berechtigung und ohne KI zur Laufzeit.
- Die Architektur bleibt mehrsprachig (Abschnitt 7). SG-33 (Schwedisch) bleibt im Backlog, mit niedriger Priorität.

**Ergänzung am 17.12.2026 (Entscheidung des Entwicklers in SG-48):** Vor den KI-Inhalten kommt als erster Teil von m-2 die Grammatik als eigene Wissenseinheiten. KI-Inhalte aus dem eigenen Wortschatz brauchen auch das Wissen, welche Grammatik der Lernende schon kann; sonst verlangen sie Formen, die nie eingeführt wurden (Rückmeldung aus SG-28). Die KI-Inhalte bleiben das Key-Feature des Ausbaus. Katalog und Progression: doc-11.

**Ergänzung am 23.12.2026 (SG-53):** Übungen aus Fotos stehen in doc-13. Person A fotografiert eine spanische Alltagssituation, die App stellt per KI eine kurze Lektion außerhalb der Sitzung zusammen. Gefundene neue Wörter kommen über die Vormerkungen ins Training, fehlende werden für die nächste Lexikon-Erweiterung gesammelt.

**Ergänzung am 28.12.2026 (SG-97):** Echte spanische Texte lesen steht in doc-15. Person A fotografiert einen Text, macht einen Screenshot oder teilt bzw. fügt Text ein; die App zeigt ihn als zweiten Modus „Text lesen“ im Bereich „Foto“ satzweise mit Übersetzung, kurzen Erklärungen, Antippen und Vorlesen. Wörter daraus wählt Person A einzeln für Vormerkung, Sammelliste oder eigene Wörter. Verstehen und Wörter sammeln sind gleichwertige Ziele.
