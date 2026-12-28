---
id: SG-117
title: Eigene Wörter auf Deutsch eingeben und per KI ins Spanische übersetzen
status: Done
assignee:
  - '@codex'
created_date: '2026-12-28T12:30:34Z'
updated_date: '2026-12-28T12:54:45Z'
labels: []
dependencies: []
type: enhancement
ordinal: 113000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Wer nur das deutsche Wort kennt, muss die spanische Übersetzung bisher vor dem manuellen Hinzufügen selbst nachschlagen. Die KI-Ergänzung soll deshalb auch mit einer deutschen Eingabe starten können.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Im Formular für eigene Wörter lässt sich die KI-Ergänzung allein mit dem deutschen Wort starten. Die Eingaberichtung ist erkennbar.
- [x] #2 Bei der Eingabe Haus schlägt die KI beispielsweise casa vor und ergänzt die üblichen Wortangaben. Nach dem Speichern steht casa auf der spanischen und Haus auf der deutschen Seite.
- [x] #3 Bei unterschiedlichen Bedeutungen wie Bank als Sitzmöbel oder Geldinstitut kann der Nutzer die Bedeutung auswählen. Auch im Schnellmodus wird keine ungeklärte Bedeutung automatisch gespeichert.
- [x] #4 Bei einer fehlgeschlagenen KI-Anfrage bleibt die Eingabe zur manuellen Ergänzung erhalten.
- [x] #5 Spanische Eingaben funktionieren weiterhin wie bisher. Tests mit Fake-Antworten decken beide Richtungen ab.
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
Bei leerer Grundform die deutsche Hauptbedeutung nach einmaliger Bestätigung pro Anfrage senden. Eigenes Antwortschema in Prompt v3 mit spanischer Grundform pro Lesart, Prüfung über WordSuggestionChecker. In WordAssist vor Übernahme die Lesart klären, manuelle Feldübernahme und Schnellmodus trennen. Fake, JVM-Tests, Emulator, Projektprüfungen, E20 und Änderungsverlauf.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Die bisherigen Freigaben beziehen sich auf spanische Grundformen. Daher eigene Vorschau pro deutscher Anfrage ohne Zusatzfelder. Prompt v3 mit separaten Einträgen je Lesart. Fehlerhafte Einträge verwerfen die Übersetzungsantwort, damit keine vermeintlich eindeutige Lesart übrig bleibt. Debug mit Testlexikon, assembleDebug, testDebugUnitTest, spotlessCheck, lint (0 Fehler, 21 Warnungen), Hook-Tests (5 und 7), 219 Lexikontests mit jsonschema und UTF-8 erfolgreich. Emulator mit fehlendem Key und QuickModeUiTest mit Fake für banco, agua, Bank und Haus bestanden. Nachweise unter captures/sg-117/03-deutsch.png bis 07-haus.png. Keine echte API verwendet.

### Review SG-117 (Projektmanager, 2026-12-28)

Geprüft: sg-117-deutsch, Stand c7c21c0

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok – ein Commit ab 5f23278 für SG-117 |
| K2 Akzeptanzkriterien erfüllt | ok – alle fünf abgehakt, beide Richtungen und Fehlerfälle mit Fake geprüft |
| K3 Definition of Done | ok – alle sechs Punkte abgehakt, Emulatorbilder 03 bis 07 vorhanden |
| K4 Build, Tests, Stil | ok – assembleDebug, testDebugUnitTest, spotlessCheck und lint laut Prüflauf erfolgreich, 0 Fehler und 21 Warnungen |
| K5 Tests für Fachlogik | ok – WordAssistTest prüft auch den Checker mit ungültiger Grundform und mehrdeutiger Antwort |
| K6 Architekturregeln | ok – Anfrage über core.ai, Prüflogik in core.learner, UI-Texte in Ressourcen |
| K7 Konsistenz mit Konzept-Dokumenten | ok – doc-3 E20 für Einzelfreigabe ergänzt |
| K8 Kein Scope Creep | ok – die übrigen Prompt-Dateien in v3 entsprechen v2 |
| K9 Task-Dokumentation | ok – Done, @codex, Plan, Notizen und Zusammenfassung vorhanden |
| K10 Folge-Tasks | entfällt |
| K11 Datenschutz, Secrets, Sicherheit | ok – nur bestätigte deutsche Eingabe als Wortfeld, keine privaten Angaben im Diff |
| K12 PR-Beschreibung und Label | entfällt – vor PR, keine Sperrlistentreffer, low-risk erst nach bestandenem Review |
| K13 Code-Qualität und Korrektheit (nur lokal) | blockiert |

Blockierend:
- K13: Nach einer Schnellmodus-Anfrage für „Bank“ bleibt während der Auswahl die manuelle Schaltfläche „Deutsch → Spanisch übersetzen“ verfügbar. Öffnet der Nutzer diese zweite Vorschau und bricht sie ab, setzt `askGerman` bereits `quickTranslation` auf `false`. `dismiss` lässt die bisherige Auswahl stehen. Die Wahl von „die Sitzbank“ behandelt `takeTranslation` jetzt als manuelle Antwort. Damit bleibt „Bank“ als Hauptbedeutung stehen und die vollständige Schnellmodus-Antwort gelangt nicht zur Speicherprüfung. Die abgebrochene Vorschau hat den Modus der vorigen Antwort geändert (`WordEditor.kt` 280–288, `WordAssist.kt` 175, 199, 248 und 360–369). Den Modus an die tatsächlich gesendete Anfrage bzw. deren Auswahl binden oder den zweiten Abruf während der Auswahl sperren. Den Ablauf mit einem Regressionstest absichern.

Hinweise:
- K13: Der Aktivierungstext `v_quick_info` spricht weiterhin ausschließlich von der spanischen Grundform. Ein kurzer Hinweis auf die separate Einzelfreigabe bei deutscher Eingabe würde den Ablauf verständlicher machen (`strings.xml` 254).

REVIEW-ERGEBNIS: BLOCKIERT

K13 behoben. Während der Auswahl ist ein zweiter Abruf im Formular und in WordAssist gesperrt. Regressionstest für die Auswahl nach versuchtem zweitem Abruf ergänzt. Schnellmodus-Hinweis nennt die separate Freigabe. assembleDebug, testDebugUnitTest, spotlessCheck, lint, assembleDebugAndroidTest und QuickModeUiTest erneut erfolgreich.

### Review SG-117 (Projektmanager, 2026-12-28)

Geprüft: sg-117-deutsch, Stand 3fbc209

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok – zwei Commits für SG-117 ab 5f23278 |
| K2 Akzeptanzkriterien erfüllt | ok – alle fünf Kriterien abgehakt, beide Richtungen, Bedeutungsauswahl und Fehlerfälle belegt |
| K3 Definition of Done | ok – alle sechs Punkte abgehakt, Emulatorbilder 03 bis 07 vorhanden |
| K4 Build, Tests, Stil | ok – assembleDebug, testDebugUnitTest, spotlessCheck, lint, assembleDebugAndroidTest und QuickModeUiTest erfolgreich, Lint mit 0 Fehlern und 21 Warnungen |
| K5 Tests für Fachlogik | ok – WordAssistTest mit 23 erfolgreichen Tests einschließlich Übersetzungsprüfung und Regressionstest |
| K6 Architekturregeln | ok – Anfrage über core.ai, Prüflogik in core.learner, UI-Texte in Ressourcen |
| K7 Konsistenz mit Konzept-Dokumenten | ok – doc-3 E20 für Einzelfreigabe und Übernahme ergänzt |
| K8 Kein Scope Creep | ok – ausschließlich Aufgabenbezug und erforderliche Prompt-Versionierung |
| K9 Task-Dokumentation | ok – Done, @codex, Plan, Notizen, Korrektur und Zusammenfassung vorhanden |
| K10 Folge-Tasks | entfällt |
| K11 Datenschutz, Secrets, Sicherheit | ok – deutsche Eingabe nur nach separater Bestätigung, keine privaten Angaben oder Secrets im Diff |
| K12 PR-Beschreibung und Label | entfällt – vor PR, keine Sperrlistentreffer, Tests erweitert, low-risk nach Ablage dieses Reviews zulässig |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok – zweiter Abruf während der Auswahl in WordEditor und WordAssist gesperrt, Regressionstest bestätigt die richtige Speicherung, Freigabehinweis korrigiert |

Blockierend:

keine

Hinweise:

keine

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die KI ergänzt eigene Wörter jetzt auch ausgehend von der deutschen Hauptbedeutung. Vor der Übernahme lassen sich verschiedene Bedeutungen auswählen. Die bisherige spanische Eingabe bleibt verfügbar. E20 und Änderungsverlauf ergänzt.
<!-- SECTION:FINAL_SUMMARY:END -->
