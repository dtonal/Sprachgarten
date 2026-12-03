---
id: doc-2
title: Sprachgarten – Vision & MVP
type: specification
created_date: '2026-12-01T18:52:05Z'
updated_date: '2026-12-02T17:00:17Z'
tags:
  - konzept
  - mvp
---
# Sprachgarten – Vision & MVP

*Stand: 01.12.2026 · Ergebnis von SG-1 · Grundlage: doc-1 (Konzeptentwurf) · Status: entschieden*

---

## 1. Vision

Sprachgarten ist eine KI-gestützte Android-App zum Sprachenlernen, die sich laufend an den tatsächlichen Wissensstand anpasst. Vokabeltraining, Lesen, Hören, Sprechen und Gespräche speisen langfristig ein gemeinsames Lernermodell. Der Lernende muss nichts selbst pflegen: Die App entscheidet, was als Nächstes dran ist.

**Problem, das die App löst:** Übliche Apps arbeiten mit starren Lektionen und Wortlisten, die nicht wissen, was man schon kann. Eigene Vokabelkarten zu pflegen kostet Zeit. Sprachgarten nimmt dem Lernenden die Kuratierung ab und hält jede Übung in der Zone „fast schon gekonnt“.

## 2. Zielgruppe und Lernziele

| Person | Sprache | Ausgangsniveau | Ziel |
|---|---|---|---|
| Person A | Spanisch | nahezu Anfänger | alltagstauglicher Grundwortschatz, später Zeitungstexte lesen und Gespräche führen |
| Person B | Schwedisch | nahezu Anfängerin | alltagstauglicher Grundwortschatz, später Zeitungstexte lesen und Gespräche führen |

- Werkzeug für den Eigengebrauch, kein marktreifes Produkt.
- Jede Person nutzt die App auf ihrem eigenen Android-Handy.

## 3. MVP: Funktionen

Die erste Version ist ein **adaptives Vokabeltraining für Spanisch und Schwedisch**.

1. **Beide Sprachen von Anfang an.** Der Kern ist sprachunabhängig, Spanisch und Schwedisch sind je ein Sprachmodul.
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
8. **Automatische Wortauswahl:** Neue Wörter kommen nach Häufigkeit ins Training, keine manuelle Pflege. Kein Einstufungstest; Start bei den häufigsten Wörtern.
9. **Adaptive Dosierung:** Die Zahl neuer Wörter pro Sitzung richtet sich nach der aktuellen Trefferquote. Gemessen wird sie über die letzten auswertbaren Antworten, nicht über eine feste Zahl von Sitzungen (Regeln in doc-8 S4).
10. **Sitzung nach Zeitbudget:** Der Lernende wählt eine Dauer (z. B. 10/20 Minuten). Die App mischt fällige Wiederholungen und neue Wörter.
11. **Fortschrittsanzeige:** einfache Übersicht, wie viele Wörter im Training sind und wie viele sitzen.
12. **Ein Profil pro Gerät**, alle Lerndaten lokal.

## 4. Nicht-Ziele der ersten Version

- **Keine Konten, kein Cloud-Sync:** Daten bleiben auf dem Gerät.
- **Kein Play Store:** Installation per APK auf den eigenen Geräten.
- **Keine weiteren Sprachen und kein iOS:** nur Spanisch und Schwedisch, nur Android.
- **Keine Gamification:** keine Streaks, Punkte oder Ranglisten (für später vorgesehen).
- **Kein Sprechen:** Antworten werden getippt, keine Spracherkennung.

## 5. Nach dem MVP (geplant)

Reihenfolge noch offen:

- Lesen: generierte Mini-Geschichten aus dem eigenen Wortschatz, Antippen zum Nachschlagen
- Echte Artikel über die Textquellen-Pipeline (braucht ein Backend)
- Gespräche und Mini-Rollenspiele mit dem LLM
- Übungsleiter Stufe 5 (frei benutzen), Sprechen per Spracherkennung, Diktat, Minimalpaare
- Grammatik als eigene Wissenseinheiten
- Interessenprofil und themenbasierte Wortauswahl
- Gamification (z. B. Tages-Streak)

## 6. Folgen für andere Tasks

- **SG-2 (Architektur):** Für das MVP genügt eine rein lokale App (z. B. Room als Datenbank). Ein Backend wird erst mit Textpipeline oder Gesprächen nötig, sollte aber in der Architektur vorgesehen sein.
- **SG-3 (API-Keys):** Zur Laufzeit wird im MVP kein KI-Key gebraucht. Ein Key wird nur für die einmalige Lexikon-Aufbereitung benötigt, und die läuft außerhalb der App.
