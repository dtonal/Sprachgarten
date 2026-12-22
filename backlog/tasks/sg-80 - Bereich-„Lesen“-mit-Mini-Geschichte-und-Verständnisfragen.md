---
id: SG-80
title: Bereich „Lesen“ mit Mini-Geschichte und Verständnisfragen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-21T19:18:16Z'
updated_date: '2026-12-22T12:10:54Z'
labels:
  - ki
  - ui
milestone: m-2
dependencies:
  - SG-78
documentation:
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
priority: high
type: feature
ordinal: 69000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Umsetzung von doc-12 I3, I8.3 und I11.2 (SG-41): Ein eigener Bereich „Lesen“ außerhalb der Sitzung erzeugt auf Wunsch eine Mini-Geschichte aus dem eigenen Wortschatz, mit Antippen zum Nachschlagen, Übersetzung je Satz, Vorlesen und Verständnisfragen. Die Geschichte ändert keinen Lernstand.

Umfang:
- Einstieg über den Startbildschirm; „Neue Geschichte“ mit Wartehinweis und Abbrechen, ein automatischer Neuversuch bei durchgefallener Prüfung (I3.1); deaktiviert mit Grund ohne Key, ohne Netz oder bei Tageslimit (I9).
- Zielwörter nach I3.2 (core.session), Eingabedaten nach I5, Prüfung nach I7 aus SG-77.
- Antippen: Angaben aus dem Lexikon, sonst aus dem Glossar mit Hinweis „Erklärung von der KI“; Übersetzung je Satz; Vorlesen über core.audio (I3.3).
- Verständnisfragen: 2–3 Auswahlfragen, ohne Wirkung auf Lernstand (I3.4).
- Archiv der letzten 20 Geschichten in der Inhalts-DB, offline lesbar (I3.5); „Geschichte melden“ (I8.3).
- Lesedaten in der Lerner-DB (I11.2), echte Migration.
- Texte nur über strings.xml; CHANGELOG.md ergänzen.

UI-Änderung: im Emulator mit dem Fake prüfen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 „Lesen“ erzeugt auf Wunsch eine geprüfte Geschichte nach doc-12 I3.1/I3.2 und ist ohne Key, Netz oder bei Tageslimit mit Grund deaktiviert
- [ ] #2 Antippen, Übersetzung je Satz und Vorlesen funktionieren nach I3.3; Angaben aus dem Lexikon haben Vorrang vor dem Glossar
- [ ] #3 Verständnisfragen werden angezeigt und ausgewertet, ohne Lernstand und FSRS zu ändern (I3.4)
- [ ] #4 Die letzten 20 Geschichten bleiben offline lesbar; gemeldete verschwinden (I3.5, I8.3)
- [ ] #5 Lesedaten stehen in der Lerner-DB (I11.2, echte Migration); die Oberfläche ist im Emulator mit dem Fake geprüft
- [ ] #6 „Lesen“ schaltet sich nach doc-12 I3.6 frei und zeigt vorher den Fortschritt ohne Anfrage; bis 300 bekannte Wörter sind Geschichten kürzer (I3.2)
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [ ] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [ ] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Vorläufig, wird nach Code-Recherche im Branch präzisiert:
1. lang.api: Liste der Einheiten für die Freischaltung (I3.6), lang.es liefert die vier Präsens-Einheiten.
2. core.session: Zielwörter der Geschichte (I3.2), Freischaltung und Länge (I3.6), Werte in StoryRules.
3. core.ai: Anfrage für Geschichten (Arbeitsanweisung und Schema als Asset, neue aiPromptVersion-Ordner falls nötig), Fake liefert prüfbare Geschichten.
4. core.learner: Prüfung der Geschichte aus SG-77 anbinden (I7.3, I7.5).
5. core.data: Archiv der letzten 20 Geschichten in content.db; Lesedaten, Meldungen und Freischaltungszeitpunkt in der Lerner-DB mit echter Migration.
6. core.ui: Bereich Lesen mit Startkarte, Neue Geschichte (Warten, Abbrechen, ein Neuversuch), Antippen, Übersetzung je Satz, Vorlesen, Verständnisfragen, Archiv, Melden; Deaktivierung mit Grund (I9).
7. Tests, CHANGELOG, Emulator-Prüfung mit dem Fake.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-21 aus SG-41: Freischaltung von „Lesen“ nach doc-12 I3.6 (ab 150 bekannten Wörtern und den Präsens-Einheiten aus dem Sprachmodul, einmalig in der Lerner-DB gespeichert; vorher Fortschrittsanzeige ohne Anfrage) und kürzere Geschichten bis 300 bekannte Wörter (I3.2) gehören zum Umfang.
<!-- SECTION:NOTES:END -->
