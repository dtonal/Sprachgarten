---
id: SG-95
title: 'Foto-Lektion in der App: aufnehmen, Ergebnis prüfen, vormerken und üben'
status: Done
assignee:
  - '@claude'
created_date: '2026-12-23T09:12:28Z'
updated_date: '2026-12-28T09:14:48Z'
labels:
  - ki
  - lernlogik
milestone: m-2
dependencies:
  - SG-92
  - SG-93
  - SG-94
documentation:
  - backlog/docs/konzept/doc-13 - Sprachgarten-–-Regeln-für-Übungen-aus-Fotos.md
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
priority: medium
type: feature
ordinal: 89000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Person A soll im Alltag auf Spanisch Erlebtes direkt zum Lernstoff machen: ein Foto von Plakat, Speisekarte oder Marktstand, daraus eine kurze Lektion (Idee und Entscheidungen des Entwicklers, doc-13). Die Lektion liegt außerhalb der Sitzung und ändert keinen Lernstand; gefundene neue Wörter kommen über die Warteliste (doc-3 E20, doc-8 S4.3) dauerhaft ins Training, fehlende in die Sammelliste. Baut auf der Bild-Anfrage (SG-92), der Prüfung und Planung im Kern (SG-93) und der Sammelliste (SG-94) auf.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Der Bereich „Foto“ auf dem Startbildschirm bietet Aufnahme über die Kamera-App des Systems und Auswahl über die Fotoauswahl von Android, ohne Kamera- oder Speicherberechtigung, mit einmaligem Hinweis, Vorschau und „Senden“ (doc-13 P1, P9.3)
- [x] #2 Ohne Key, ohne Netz oder bei erreichtem Tageslimit sind Aufnahme und Auswahl deaktiviert mit Grund; Fehler, Neuversuch und Abbrechen folgen doc-13 P8
- [x] #3 Das Foto wird nach doc-13 P9.2 gelöscht, auch übrig gebliebene Dateien beim App-Start; eine Kamera-Aufnahme landet nicht in der Galerie
- [x] #4 Die Ergebnisanzeige gruppiert die Wörter nach doc-13 P1 Schritt 6; Vormerken, Sammeln, Abwählen und „Als eigenes Wort übernehmen“ wirken nach P3.3, P4 und P5, pausierte und gesperrte Wörter werden nicht reaktiviert
- [x] #5 Die Foto-Lektion läuft nach doc-13 P7 mit Vorlesen und Melden; Texte vom Foto sind mit Übersetzung und Antippen lesbar (P6.2)
- [x] #6 Lektionen liegen in der Inhalts-DB, die letzten `photoLessonArchiveSize` lassen sich offline erneut üben und werden beim Öffnen neu zugeordnet (P3.2, P11)
- [x] #7 Anfrageprotokoll und Protokoll der Lektionen folgen doc-13 P10.3 und P10.4 mit echter Migration der Lerner-DB, ohne Text vom Foto; Antwortprotokoll des Trainings, `rulesVersion` und Sitzungsplanung bleiben unverändert
- [x] #8 Arbeitsanweisung und Schema der Foto-Lektion liegen als Asset nach CLAUDE.md; doc-13 nennt in einem Umsetzungsabschnitt, was der Text offenlässt, CLAUDE.md wird angepasst, falls nötig
- [x] #9 Im Emulator mit dem Fake geprüft (Aufnahme oder Auswahl, Ergebnis, Übung, Archiv, deaktivierter Zustand); CHANGELOG.md ist ergänzt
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

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Hinweis aus SG-94 (Entscheidung des Entwicklers vom 23.12.2026): Beim Sammeln eines Worts (LexiconWishRepository.add) als Beispiel den geprüften Satz der Lektion zu diesem Wort übergeben, falls es einen gibt, nicht den Text vom Foto. Nur Sätze mit markierter Zielstelle [[…]] übernimmt das vorbefüllte Formular für eigene Wörter (WordDraft.fromWish, doc-13 P5.5); Text vom Foto soll nach P5.4 ohnehin kein Beispielsatz werden. Außerdem mit SG-95: Zurücknehmen eines Funds beim Melden (P5.2) und Transaktion in LexiconWishRepository.wishes prüfen, sobald add parallel laufen kann.

Aufteilung (27.12.2026): SG-95 ist zu groß für einen PR und läuft in fünf Unteraufgaben, in dieser Reihenfolge: SG-95.1 Protokolle in der Lerner-DB (Migration, Sperrliste, Merge durch den Entwickler) → SG-95.2 Anfrage, Prüfung und Ablage in content.db samt Arbeitsanweisung → SG-95.3 Bereich „Foto“ mit Aufnahme, Auswahl, Senden, Fehlern und Löschen des Fotos → SG-95.4 Ergebnisanzeige, Vormerken, Sammeln, eigenes Wort, Liste der Lektionen → SG-95.5 Üben, Melden, CHANGELOG. Zuordnung der AC: #1–#3 → 95.3, #4 → 95.4, #5 → 95.4 (P6.2) und 95.5 (P7), #6 → 95.2 und 95.4, #7 → 95.1, #8 → 95.2, #9 → 95.3 bis 95.5. SG-95 wird mit dem Abschluss von SG-95.5 Done. Die Hinweise aus SG-94 stehen in SG-95.4 und SG-95.5.

Umgesetzt in den Unteraufgaben SG-95.1 bis SG-95.5 (je eigener PR mit Build, Tests, Spotless, Lint, Emulator-Prüfung und Review). Mit SG-95.5 ist die Foto-Lektion vollständig: aufnehmen oder auswählen, Ergebnis prüfen, vormerken und sammeln, üben und melden, Archiv auch offline.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Foto-Lektionen in der App (doc-13): Aufnahme über die Kamera-App oder Auswahl aus der Galerie, Auswertung über die KI mit Prüfung und Zuordnung offline, Ergebnis mit Vormerken, Sammeln und eigenem Wort, Übung mit Erkennen, Abrufen und Lückensatz, Melden, Archiv der letzten Lektionen auch ohne Netz, Protokolle ohne Text vom Foto. Umgesetzt in SG-95.1 bis SG-95.5.
<!-- SECTION:FINAL_SUMMARY:END -->
