---
id: SG-86
title: Eigene Vokabeln auf Wunsch per KI vervollständigen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-22T07:34:28Z'
updated_date: '2026-12-22T17:02:11Z'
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

### Review SG-86 (Projektmanager, 2026-12-22)

Geprüft: Branch sg-86-ki-vokabelhilfe, Stand 4992f08

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Belege:
- K1: Branch sg-86-ki-vokabelhilfe, ein Commit `4992f08 SG-86: Eigene Vokabeln auf Wunsch per KI vervollständigen` ab Abzweigpunkt 3d4bfbb.
- K2: AC1 Vorschau mit Anbieter, Grundform und abwählbarer Wortart/Bedeutung, Senden erst über `WordAssist.send` (WordAssist.kt, WordEditor.kt `AiPreview`, Screenshot captures/sg-86/03-vorschau.png). AC2 `WordSuggestionChecker` mit Satzprüfung über `PersonalExampleCheck`, feldweise Übernahme `WordDraft.accept`; Tests WordSuggestionCheckerTest (9), WordDraftTest (5), WordSuggestionServiceTest (5, FakeAiClient). AC3 `ask` ohne Lemma/Key öffnet keine Vorschau, `suggest` sendet offline nichts, `cancel`/Fehler ändern `draft` nicht; WordAssistTest (7), Screenshots 02, 11, 12.
- K3: alle sechs DoD-Punkte abgehakt, Emulator-Nachweis captures/sg-86/01 bis 12 (09 fehlt in der Nummerierung, ohne Belang).
- K4: eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` -> BUILD SUCCESSFUL. Hook- und Lexikon-Tests entfallen (keine Änderung unter .claude/hooks, .codex/hooks, tools/lexicon).
- K5: neue Logik in core.learner (WordSuggestion.kt, ausgelagerte `PersonalExampleCheck`) und core.model (`validNounArticle`, `hasGermanArticle`) ist durch WordSuggestionCheckerTest und die bestehenden PersonalWord-/Trainingstests abgedeckt.
- K6: core.learner ohne Android-Imports; KI nur über `AiService`/`AiClient` in core.ai, Anbieter nur als Enum `AiProvider`; alle neuen UI-Texte in strings.xml; keine Versionsangaben, keine DB-Schemaänderung; Debug nutzt den Fake.
- K7: doc-3 E20 und doc-12 I11 im Branch um Umsetzungsnotizen ergänzt; Abweichung (Einheiten der Sätze aus dem Formabgleich statt von der KI) dort begründet. `aiPromptVersion` bleibt 1, bestehende Texte in ai/v1 unverändert, nur neue Dateien.
- K8: Auslagerung von `validNounArticle`, `hasGermanArticle`, `validCell` und `PersonalExampleCheck` dient der Wiederverwendung im Checker und ist in den Notizen genannt.
- K9: Status Done, Assignee @claude, Plan, Notizen und Final Summary vorhanden, Task-Datei im Diff. Kein nicht committeter Stand (`git status` sauber).
- K11: keine Namen, Pfade mit Benutzernamen oder Secrets; Test-Keys nur als Platzhalter (`sk-ant-test`, `fake-offline`) in den Notizen erwähnt, nicht im Code.

Blockierend:
- keine

Hinweise:
- K13: `WordSuggestionChecker.check` zählt die Wortart immer als geliefertes Feld (`delivered = 1 + ...`, WordSuggestion.kt Z. 126), bei vorgegebener und gleicher Wortart wird sie aber weder angenommen noch abgelehnt (Z. 131-134). Im Protokoll gilt dann delivered = accepted + Ablehnungen + 1; die Annahmequote der Eingabehilfe fällt dadurch etwas niedriger aus. Reine Information, kein falsches Verhalten für den Nutzer.
- K13: Eine Bedeutung, die gleich der Grundform ist, wird als `WRONG_LANGUAGE` verworfen (WordSuggestion.kt Z. 165), z. B. ein Adjektiv „normal“ -> „normal“. Bei Nomen greift das wegen des deutschen Artikels nicht. Bewusste Vereinfachung, keine Entscheidung nötig.
- K12 (für den späteren PR): Der Diff ändert `CHANGELOG.md` im Wurzelordner; diese Datei steht nicht in der Liste der für `low-risk` erlaubten Pfade (doc-5 K12). Der PR ist damit nicht `low-risk`.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Eigene spanische Wörter lassen sich auf Wunsch per KI vervollständigen: Vorschau mit Anbieter und Datenfeldern, Senden erst nach Bestätigung, lokale Prüfung aller Felder einschließlich Satzprüfung nach doc-4 R2, Übernahme Feld für Feld, Speichern wie bisher. Ohne Key, offline, bei Fehlern oder Abbruch bleibt das Formular unverändert.
<!-- SECTION:FINAL_SUMMARY:END -->
