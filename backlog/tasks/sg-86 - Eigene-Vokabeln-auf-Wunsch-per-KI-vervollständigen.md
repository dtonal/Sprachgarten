---
id: SG-86
title: Eigene Vokabeln auf Wunsch per KI vervollständigen
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-22T07:34:28Z'
updated_date: '2026-12-22T16:19:43Z'
labels: []
dependencies:
  - SG-84
  - SG-74
  - SG-77
priority: medium
type: feature
ordinal: 75000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Vorschläge im Eingabeformular über core.ai anbieten. Manuelle Eingabe bleibt unabhängig nutzbar. Grundlage ist SG-76, doc-3 E20. Nur Spanisch.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Datenvorschau und ausdrückliche Freigabe je Anfrage sind umgesetzt
- [ ] #2 Antwortprüfung und feldweise Übernahme einschließlich Satzprüfung sind mit Fake getestet
- [ ] #3 Abbruch, fehlender Key und Netzfehler erhalten die Eingaben, keine automatische Übertragung privater Wörter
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
1. core.ai: Anfrageart WORD_SUGGESTION, Arbeitsanweisung und Schema als Asset in ai/v1 (bestehende Texte unverändert, wie bei story.md), Eingabe nur Grundform, optional Wortart und deutsche Bedeutung; Fake liefert passende Vorschläge.
2. core.learner: reine Prüfung der Antwort (Schema, Sprache der Felder, Formzellen je Wortart, Pflichtangaben bei Nomen, Satzprüfung nach doc-4 R2 gegen das ausgelieferte Lexikon: Zielstelle = Grundform, übrige Wörter im Lexikon, Einheiten im Katalog). Unit-Tests.
3. Service in core.data: Anfrage über AiService nur nach Freigabe, Protokoll ohne Wortinhalte, keine automatische Wiederholung; Fehler als Ergebnis.
4. UI: Formularzustand ins SearchViewModel heben (WordDraft), Knopf KI-Vorschlag mit Datenvorschau (Anbieter, Felder abwählbar, Hinweis auf Kosten und private Angaben), Warten mit Abbrechen, Vorschläge einzeln übernehmen, Speichern wie bisher. Fehler lassen das Formular unverändert.
5. Tests mit Fake (Übernahme, Abbruch, ohne Key, Netzfehler), Emulator-Prüfung, CHANGELOG, doc-3 E20 Umsetzungsnotiz.
<!-- SECTION:PLAN:END -->
