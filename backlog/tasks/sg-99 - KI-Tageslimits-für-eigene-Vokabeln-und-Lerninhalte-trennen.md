---
id: SG-99
title: KI-Tageslimits für eigene Vokabeln und Lerninhalte trennen
status: Done
assignee:
  - '@codex'
created_date: '2026-12-23T12:28:37Z'
updated_date: '2026-12-23T12:42:13Z'
labels:
  - ki
dependencies: []
type: enhancement
ordinal: 93000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Wer viele eigene Wörter per KI ergänzt, verbraucht bislang das gemeinsame Tageslimit von 20 Anfragen. Beide Bereiche sollen unabhängig nutzbar bleiben. Das externe Monatslimit von 10 USD bleibt unverändert. Bezug zu SG-74, SG-86.1 und SG-95.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Je Gerät und Lerntag stehen 100 KI-Anfragen für eigene Wortvorschläge einschließlich Schnellmodus zur Verfügung.
- [x] #2 Geschichten, Übungen und Foto-Lektionen teilen sich weiterhin 20 Anfragen je Gerät und Lerntag. Für Lückensätze im Hintergrund gelten innerhalb dieser 20 weiterhin höchstens drei Anfragen.
- [x] #3 Ein ausgeschöpftes Kontingent sperrt nur den betroffenen Bereich. Manuelle Eingabe und Übernahme aus dem Lexikon bleiben ohne KI möglich.
- [x] #4 Auch fehlgeschlagene gesendete Anfragen zählen im jeweiligen Bereich. Beide Zähler überstehen einen App-Neustart und beginnen am nächsten Lerntag bei null.
- [x] #5 Verbrauchsanzeigen und Hinweise nennen das jeweils zutreffende Kontingent. Die Regeln in doc-3 E16, doc-12 und doc-13 sind konsistent aktualisiert.
- [x] #6 Automatisierte Tests belegen beide Grenzwerte, die gegenseitige Unabhängigkeit, Fehlerfälle und den Lerntagswechsel.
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
Anfrageart im AiService auswerten, zwei Zähler gemeinsam speichern, Anzeigen und Konzepte anpassen, Grenzen und Tageswechsel testen, Build und Emulator prüfen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Bestehender Tagesverbrauch bleibt beim Update bei Lerninhalten, da bisher nur die Summe gespeichert war. Verbindungstests zählen dort weiter mit. Neuer Wortzähler startet bei null. Kein Schemawechsel. 862 JVM-Tests erfolgreich, assembleDebug, spotlessCheck und lint erfolgreich. Testlexikon und Fake im Emulator, beide Zähler unter KI-Funktionen sichtbar (captures/sg-99/01-ki-limits.png). Beim ersten Start unter Build-Last einmal ANR, nach Warten bedienbar, erneuter Kaltstart erfolgreich. Keine echten Anfragen.

### Review SG-99 (Projektmanager, 2026-12-23)

Geprüft: sg-99-ki-limits, Stand b610f6c

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok – Branch, Commit und Task stimmen überein |
| K2 Akzeptanzkriterien erfüllt | ok – alle sechs belegt durch AiRequestQuota, AiService, PreferencesAiQuotaStore, UI, Konzepte und Tests |
| K3 Definition of Done | ok – sechs Punkte abgehakt, Emulatornachweis unter captures/sg-99/01-ki-limits.png vorhanden |
| K4 Build, Tests, Stil | ok – lokaler Lauf mit assembleDebug, testDebugUnitTest (862 erfolgreich), spotlessCheck und lint laut Prüfnachweis und Buildprotokoll erfolgreich |
| K5 Tests für Fachlogik | entfällt – keine Änderung in core.model, core.learner, core.srs oder core.session. Tests für core.ai liegen vor |
| K6 Architekturregeln | ok – Prüfung zentral in core.ai, Preferences auf dem IO-Dispatcher, UI-Texte in strings.xml |
| K7 Konsistenz mit Konzept-Dokumenten | ok – doc-3 E16, doc-12 und doc-13 stimmen mit der Aufteilung überein |
| K8 Kein Scope Creep | ok – ab Merge-Basis 15928e7 nur der SG-99-Commit |
| K9 Task-Dokumentation | ok – Done, @codex, Plan, Notizen zum bisherigen Verbrauch und Abschluss vorhanden |
| K10 Folge-Tasks | entfällt – keine verschobenen Kriterien |
| K11 Datenschutz, Secrets, Sicherheit | ok – Diff und Commit ohne private Angaben oder Zugangsdaten, Tests verwenden den Fake |
| K12 PR-Beschreibung und Label | entfällt – vor PR-Erstellung. Für low-risk keine Sperrlistentreffer, Tests ergänzt und keine Prüfungen gelockert |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok – synchronisierte Prüfung und Fortschreibung pro Anfrageart, gemeinsamer Lerntag, beide Zähler in einem Schreibvorgang. AiServiceTest prüft beide Sperrrichtungen, Fehler, Neuinitialisierung und Tageswechsel |

Blockierend:
keine

Hinweise:
keine

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Eigene Wortvorschläge einschließlich Schnellmodus haben 100 Anfragen pro Lerntag unabhängig von 20 für Lerninhalte, Fotos und Verbindungstests. Beide Zähler werden gemeinsam gespeichert und angezeigt. Tests prüfen Fehler, Grenzen, Neustart und Tageswechsel.
<!-- SECTION:FINAL_SUMMARY:END -->
