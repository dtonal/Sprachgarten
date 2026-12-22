---
id: SG-86
title: Eigene Vokabeln auf Wunsch per KI vervollständigen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-22T07:34:28Z'
updated_date: '2026-12-22T17:00:13Z'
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
- [x] #1 Datenvorschau und ausdrückliche Freigabe je Anfrage sind umgesetzt
- [x] #2 Antwortprüfung und feldweise Übernahme einschließlich Satzprüfung sind mit Fake getestet
- [x] #3 Abbruch, fehlender Key und Netzfehler erhalten die Eingaben, keine automatische Übertragung privater Wörter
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
1. core.ai: Anfrageart WORD_SUGGESTION, Arbeitsanweisung und Schema als Asset in ai/v1 (bestehende Texte unverändert, wie bei story.md), Eingabe nur Grundform, optional Wortart und deutsche Bedeutung; Fake liefert passende Vorschläge.
2. core.learner: reine Prüfung der Antwort (Schema, Sprache der Felder, Formzellen je Wortart, Pflichtangaben bei Nomen, Satzprüfung nach doc-4 R2 gegen das ausgelieferte Lexikon: Zielstelle = Grundform, übrige Wörter im Lexikon, Einheiten im Katalog). Unit-Tests.
3. Service in core.data: Anfrage über AiService nur nach Freigabe, Protokoll ohne Wortinhalte, keine automatische Wiederholung; Fehler als Ergebnis.
4. UI: Formularzustand ins SearchViewModel heben (WordDraft), Knopf KI-Vorschlag mit Datenvorschau (Anbieter, Felder abwählbar, Hinweis auf Kosten und private Angaben), Warten mit Abbrechen, Vorschläge einzeln übernehmen, Speichern wie bisher. Fehler lassen das Formular unverändert.
5. Tests mit Fake (Übernahme, Abbruch, ohne Key, Netzfehler), Emulator-Prüfung, CHANGELOG, doc-3 E20 Umsetzungsnotiz.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung: Anfrageart WORD_SUGGESTION mit word-suggestion.md, .es.md und Schema in ai/v1 (übrige Texte unverändert, aiPromptVersion bleibt 1). WordSuggestionChecker (core.learner) prüft Schema, Sprache, Formzellen je Wortart, Genus/Artikel, deutsche Artikel, Dubletten und Sätze nach doc-4 R2 über PersonalExampleCheck, den trainingEntry jetzt mitbenutzt. Einheiten der Sätze aus dem Formabgleich, nicht von der KI, weil die Anfrage keinen Katalog enthält. WordSuggestionService (core.data.personal) sendet nur nach Bestätigung, offline nichts, keine Wiederholung, Protokoll ohne Wortinhalte; neue Gründe FIELD_MISMATCH und WRONG_LANGUAGE. AiProvider an AiClient, damit die Vorschau den Anbieter nennt (Debug: Fake). Formular als WordDraft im ViewModel, KI-Ablauf in WordAssist; Vorschau mit abwählbarer Wortart und Bedeutung, Warten mit Abbrechen, Vorschläge einzeln übernehmen.
Tests: WordSuggestionCheckerTest, WordDraftTest, WordAssistTest (Vorschau, Abwahl, ohne Lemma/Key, Fehler, Abbruch, Übernahme), WordSuggestionServiceTest (FakeAiClient: gesendete Felder, Protokoll, offline/ohne Key nichts gesendet und gezählt, Fehler ohne Wiederholung), AiPromptsTest.
Prüfungen: assembleDebug, testDebugUnitTest (742), spotlessCheck und lint grün; Hook- und Lexikon-Tests entfallen (keine Änderung dort).
Emulator (Debug-Build mit Fake, Testlexikon, lokale App-ID .sg86, nicht committet; nur Test-Keys sk-ant-test und fake-offline): captures/sg-86/01 bis 12 – ohne Key Hinweis ohne Vorschau, Vorschau mit Anbieter und abwählbaren Feldern, Warten, Vorschläge (Satz mit unbekanntem Wort ausgefiltert), einzelne Übernahme, Speichern mit Vormerkung, Abbruch und fake-offline lassen das Formular unverändert. Danach Text für Netzfehler präzisiert (kein „nichts gesendet“, da der Fehler auch nach dem Senden kommen kann).
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Eigene spanische Wörter lassen sich auf Wunsch per KI vervollständigen: Vorschau mit Anbieter und Datenfeldern, Senden erst nach Bestätigung, lokale Prüfung aller Felder einschließlich Satzprüfung nach doc-4 R2, Übernahme Feld für Feld, Speichern wie bisher. Ohne Key, offline, bei Fehlern oder Abbruch bleibt das Formular unverändert.
<!-- SECTION:FINAL_SUMMARY:END -->
