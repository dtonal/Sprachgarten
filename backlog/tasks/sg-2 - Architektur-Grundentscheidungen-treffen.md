---
id: SG-2
title: Architektur-Grundentscheidungen treffen
status: Done
assignee: []
created_date: '2026-12-01T18:42:50Z'
updated_date: '2026-12-02T14:32:43Z'
labels:
  - konzept
milestone: m-0
dependencies:
  - SG-1
documentation:
  - backlog/docs/konzept/doc-1 - Sprachgarten-–-Konzeptentwurf.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: high
type: spike
ordinal: 2000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Grundlegende technische Entscheidungen festhalten: UI (Jetpack Compose), Architekturmuster, lokale Datenbank (z. B. Room), Offline-Fähigkeit, welches LLM bzw. welcher KI-Anbieter, Backend ja/nein. Jede Entscheidung im Format "Wir nehmen X, weil Y" im Backlog-Dokument doc-3 (Architektur-Entscheidungen) dokumentieren. Hinweis: Der Backlog-MCP-Server bietet keine Werkzeuge für Decisions, deshalb wird ein Dokument genutzt.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Tech-Stack festgelegt (Sprache, UI, Datenhaltung)
- [x] #2 KI-Anbieter und Anbindungsweg für das MVP entschieden; für die Zeit nach dem MVP bewusst vertagt, mit festgelegten Schnittstellen in der App
- [x] #3 Offline-Anforderungen geklärt
- [x] #4 Entscheidungen im Format „Wir nehmen X, weil Y“ im Backlog-Dokument doc-3 (Architektur-Entscheidungen) dokumentiert und mit dieser Task verknüpft
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Entscheidungen wurden mit Person A Punkt für Punkt getroffen und in doc-3 (Architektur-Entscheidungen) im Format „Wir nehmen X, weil Y“ festgehalten.

Entscheidungsblöcke (alle erledigt):
1. Sprache, UI, Architekturmuster, DI, minSdk, Modulstruktur – E1–E5
2. Datenhaltung – E6–E9 (SG-10.2 um stabile IDs ergänzt)
3. Spaced Repetition – E10–E12 (Regeln ausgelagert nach SG-11)
4. Audio und Sprachvariante – E13, E14
5. KI-Anbieter und Anbindungsweg – E15 (MVP), E16 (danach vertagt)
6. Tools-Sprache und Repo-Struktur – E17
7. Offline-Anforderungen – E18
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Input aus Konzeptentwurf doc-1 (Abschnitte 7 und 10): sprachunabhängiger Kern plus Sprachmodule (Lemmatisierer, Lexikon, Quellenliste, Grammatik-Katalog); Vokabeltraining und Fortschrittslogik lokal und deterministisch, LLM nur für Gespräche, Bewertung freier Antworten, Anreicherung und Generierung. Die Textquellen-Pipeline (RSS, Extraktion, Lemmatisierung mit spaCy/Stanza) ist als nächtlicher Backend-Job skizziert, spricht also für ein Backend. Noch keine Entscheidungen getroffen.

2026-12-01: Block 1 entschieden und in doc-3 dokumentiert: Kotlin + Jetpack Compose/Material 3, MVVM mit StateFlow, Hilt, minSdk 35 (Android 15), ein Gradle-Modul mit Package-Grenze core / lang.api / lang.es / lang.sv / di. Die automatische Prüfung der Abhängigkeitsregel gehört zu SG-7.

2026-12-01: Mit Person A vereinbart: Entscheidungen werden in doc-3 statt als Backlog-Decisions dokumentiert (MCP-Server hat keine Decision-Werkzeuge). AC #4 und Beschreibung entsprechend angepasst. SG-10.2 um stabile Eintrags-IDs ergänzt.

2026-12-01: Block 2 (Datenhaltung) entschieden und in doc-3 als E6–E9 dokumentiert: Room; getrennte Lexikon-DB (schreibgeschützt, versioniert, wird bei Update ersetzt) und Lerner-DB (echte Migrationen), verbunden nur über stabile Eintrags-IDs; Lexikon als fertige SQLite-Datei per createFromAsset, erzeugt vom Aufbereitungsskript aus dem JSON-Format, Room-Schema-Export als Vertrag; Auto Backup nur für Lerner-DB, Export erst nach dem MVP.

2026-12-01: Block 3 (Spaced Repetition) entschieden und in doc-3 als E10–E12 dokumentiert: FSRS selbst implementiert in core.srs (Standardparameter, Testfälle aus Referenzimplementierung); ein FSRS-Stand plus Leiterstufe plus Status pro Eintrag, keine Trennung rezeptiv/produktiv im MVP; automatische Bewertung ohne Selbsteinschätzung. Die genauen Leiter- und Bewertungsregeln wurden mit Zustimmung von Person A in die neue Task SG-11 ausgelagert.

2026-12-01: Audio entschieden (doc-3, E13): System-TTS im MVP hinter Schnittstelle in core.audio, späterer Umstieg auf vorab per Cloud-Dienst erzeugte Audiodateien möglich. Stimmen vor dem Bau auf beiden Geräten testen. Person A wünscht: immer nur eine Frage auf einmal.

2026-12-01: Sprachvariante entschieden (doc-3, E14): Spanisch aus Spanien (es-ES), Schwedisch Standard (sv-SE). Hinweis in SG-10 ergänzt. Block 4 damit erledigt.

2026-12-01: E13 angepasst auf Wunsch von Person A: Zielbild nach dem MVP ist Cloud-TTS zur Laufzeit über das eigene Backend (nicht vorab erzeugte Dateien); ohne Netz Rückfall auf System-TTS.

2026-12-01: E15 entschieden: Lexikon-Anreicherung im MVP durch Claude direkt über Claude Code, ohne eigenen API-Key. Prompts, Paketaufteilung und Prüfregeln kommen ins Repo, damit die Aufbereitung wiederholbar bleibt. Hinweise in SG-3 und SG-10.4 ergänzt.

2026-12-01: SG-10.4 an E15 angepasst (Beschreibung und AC #6: Claude Code statt API-Key). Person A: Claude Code reicht fürs MVP, sofern umsetzbar. Rückfall bei Nichtmachbarkeit: Wechsel auf die API nach Rücksprache, Key-Regeln aus SG-3. In doc-3 E15 ergänzt.

2026-12-01: E16 entschieden: Backend und KI-Anbieter nach dem MVP werden bewusst erst entschieden, wenn die erste KI-Funktion ansteht. Jetzt festgelegt: KI und Cloud-TTS hinter Schnittstellen (core.ai, core.audio). Drei mögliche Wege in doc-3 dokumentiert. E13 entsprechend angepasst (Anbindung folgt E16). Blöcke 5 und 6 (Backend-Teil) damit erledigt; offen: Tools-Sprache/Repo-Struktur, Offline-Bestätigung. Hinweis für Abschluss: AC #2 ist fürs MVP entschieden, für danach bewusst vertagt – mit Person A klären, ob das so als erfüllt gilt.

2026-12-01: E17 entschieden: Aufbereitungs-Tools in Python, im selben Repository unter tools/ neben app/ und backlog/. Offen bleibt nur noch die Bestätigung der Offline-Anforderungen.

2026-12-01: E18 entschieden: MVP vollständig offline; nach dem MVP bleiben Training und Fortschritt immer offline, KI-Funktionen dürfen Netz voraussetzen. Offline-Verhalten der Sprachausgabe nach Umstieg auf Cloud-TTS ist auf Wunsch von Person A bewusst offen (E13-Folgerung entsprechend angepasst). Alle Entscheidungsblöcke durchlaufen, doc-3 auf Status „entschieden“ gesetzt.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Alle Architektur-Grundentscheidungen für Sprachgarten sind getroffen und in doc-3 „Sprachgarten – Architektur-Entscheidungen“ (E1–E18) dokumentiert.

Kernpunkte:
- Stack: Kotlin, Jetpack Compose/Material 3, MVVM mit StateFlow, Hilt, minSdk 35; ein Gradle-Modul mit Package-Grenze core / lang.api / lang.es / lang.sv / di.
- Daten: Room; getrennte Lexikon-DB (schreibgeschützt, als fertige SQLite-Datei ausgeliefert) und Lerner-DB, verbunden über stabile Eintrags-IDs; Auto Backup für Lernerdaten.
- Lernlogik: FSRS selbst implementiert; ein Wiederholungsstand plus Leiterstufe pro Eintrag; automatische Bewertung.
- Audio: System-TTS im MVP, später Cloud-TTS zur Laufzeit hinter Schnittstelle core.audio.
- Sprachen: Spanisch aus Spanien (es-ES), Standardschwedisch (sv-SE).
- KI: Lexikon-Anreicherung im MVP über Claude Code ohne API-Key; Backend und KI-Anbieter nach dem MVP bewusst vertagt, Kapselung in core.ai.
- Tools: Python unter tools/ im selben Repository.
- Offline: MVP komplett offline; Training und Fortschritt bleiben immer offline.

Folgeänderungen: SG-10.2 um stabile IDs (AC #8) ergänzt; SG-10.4 auf Claude Code umgestellt; Hinweise in SG-3 und SG-10; neue Task SG-11 für Leiter- und Wiederholungsregeln.

Bewusst vertagt: Backend/KI-Anbieter nach dem MVP (E16), Offline-Verhalten der Sprachausgabe nach Cloud-Umstieg (E18), Leiterregeln (SG-11).

Offene Folgepunkte: SG-3 sollte vor Bearbeitung an E16 angepasst werden (Beschreibung und AC #3 gehen noch von Backend/Proxy aus). Vor dem Bau System-Stimmen es-ES/sv-SE auf beiden Geräten testen.
<!-- SECTION:FINAL_SUMMARY:END -->
