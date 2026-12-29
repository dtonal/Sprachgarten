---
id: SG-114
title: Lesetext an die KI senden, Antwort prüfen und im Archiv ablegen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-28T10:23:35Z'
updated_date: '2026-12-28T13:23:17Z'
labels:
  - ki
  - daten
milestone: m-2
dependencies:
  - SG-112
  - SG-113
documentation:
  - >-
    backlog/docs/konzept/doc-15 -
    Sprachgarten-–-Regeln-für-das-Lesen-von-Texten-aus-Fotos.md
  - backlog/docs/konzept/doc-13 - Sprachgarten-–-Regeln-für-Übungen-aus-Fotos.md
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
priority: medium
type: feature
ordinal: 110000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Anfrage, Prüfung und Ablage für den Modus „Text lesen“ ohne UI (doc-15 T2, T7, T8, T10): neue Anfrageart TEXT_READING mit Bild oder Text, Zeitgrenze 90 s und Ausgabegrenze, Arbeitsanweisung und Schema als Asset im aktuellen Ordner, Fake, Service mit Neuversuch und Anfrageprotokoll, Tabelle in content.db mit Obergrenze und Löschen, Aufbereitung des Bilds mit 2048 Pixeln, Herkunft text der Lexikon-Wünsche samt Exportschema.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 AiRequestKind TEXT_READING sendet Bild oder Text mit eigener Zeitgrenze und Ausgabegrenze aus doc-15 T11; Key und Tageslimit laufen über den AiService
- [x] #2 Arbeitsanweisung text-reading.md, text-reading.es.md und text-reading.schema.json liegen im aktuellen Asset-Ordner und verlangen die Platzhalter aus T6.2
- [x] #3 Der Fake liefert einen festen Beispiel-Lesetext und mit eigenen Keys nothing_found, unsuitable und eine abgeschnittene Antwort
- [x] #4 Der Service prüft nach T3, macht einen automatischen Neuversuch nach T7 und schreibt das Anfrageprotokoll mit den Zählwerten aus T9.1
- [x] #5 Lesetexte liegen in einer neuen Tabelle der Inhalts-DB mit Obergrenze 20, Reihenfolge nach letztem Öffnen und Löschen (T8)
- [x] #6 Das Bild wird mit höchstens 2048 Pixeln und ohne Metadaten aufbereitet und nach der Verarbeitung gelöscht (T2.1, T6.3)
- [x] #7 Lexikon-Wünsche kennen die Herkunft text; das Exportschema erlaubt sie bei formatVersion 1, Tests der App und der Werkzeuge sind angepasst (T10)
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. core.ai: AiRequestKind TEXT_READING, Anfrage mit Bild oder Text, Zeitgrenze 90 s, Ausgabegrenze 8000, Konfiguration ReadingLimits (T11)
2. Assets text-reading.md, text-reading.es.md, text-reading.schema.json im aktuellen Prompt-Ordner
3. FakeAiClient: Beispiel-Lesetext, Keys für nothing_found, unsuitable, abgeschnittene Antwort
4. Service in core.data: Anfrage über AiService, Prüfung mit SG-112-Logik, ein automatischer Neuversuch, Anfrageprotokoll mit Zählwerten (SG-113)
5. content.db: Tabelle für Lesetexte, Obergrenze 20, Reihenfolge nach letztem Öffnen, Löschen; neue DB-Version
6. Bildaufbereitung mit 2048 Pixeln, Löschen nach Verarbeitung
7. Lexikon-Wünsche: Herkunft text, Exportschema und Werkzeug-Tests
8. Tests, Build, Lint, Review
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung (SG-114):
- core.ai: AiRequestKind.TEXT_READING; ClaudeSettings.readingRequestTimeout 90 s, in di aus ReadingRules.readingRequestTimeoutSeconds; AiPrompts.textReading mit TextReadingContent (Image oder Text) und TextReadingInput (Grenzen aus T2.3, freigeschaltete Einheiten, keine bekannten Wörter), maxOutputTokens = readingMaxOutputTokens (8000).
- Assets text-reading.md, text-reading.es.md, text-reading.schema.json neu im aktuellen Ordner v3 (nach Rebase auf SG-117, das v3 angelegt hat; zuerst lagen sie in v2, die CI schlug deshalb fehl). Bestehende Texte bleiben unverändert, daher keine neue PROMPT_VERSION. Die Anweisung verlangt alle Platzhalter aus ReadingPlaceholders.ALL (Test).
- FakeAiClient: SAMPLE_TEXT_READING (Schild vor einem Café, Wörter des Testlexikons, Platzhalter [Name], zwei Erklärungen, Glossar-Wort barra), Keys fake-reading-nothing, fake-reading-unsuitable und fake-reading-truncated (truncated = true). Die abgeschnittene Antwort im Sinne von T7 deckt der vorhandene Key fake-cut-off ab (INVALID_RESPONSE, automatischer Neuversuch).
- TextReadingService (core.data.content): block, texts, prepareImage (PhotoStore mit readingMaxImageEdgePx 2048), sendImage, sendText (Vorab-Ersetzung erneut, Grenze 3000 Zeichen nach der Ersetzung, TooLong ohne Senden), open (erneute Prüfung ohne gemeldete Erklärungen, kaputte Einträge fliegen raus), delete, discardImage. Ein automatischer Neuversuch nach readingAutoRetries; Anfrageprotokoll mit AiReadingRequestDetails aus SG-113. Das Bild wird nach einem endgültigen Ergebnis gelöscht und bleibt bei Failed, InvalidAnswer und Blocked für Vorschau bzw. Nochmal versuchen (keepsInput), wie im PhotoViewModel. Läuft wie die Foto-Lektion NonCancellable zu Ende.
- content.db Version 6 mit Tabelle reading_text (RoomReadingTextArchiveRepository): Obergrenze readingArchiveSize je Sprache, Reihenfolge nach letztem Öffnen bzw. Entstehung, Löschen; dazu Vormerkungen und Funde (ReadingTakeovers), eigene Wörter je Form, gemeldete Sätze und Erklärungen für SG-115. Gespeichert wird die Antwort als Ganzes wie bei der Foto-Lektion, damit Satz- und Glossar-Nummern zum Anfrageprotokoll passen.
- PhotoPreparer und PhotoStore.prepare nehmen eine Kantenlänge, Standard bleibt 1568 (PhotoImageSettings.PHOTO_MAX_EDGE_PX).
- AiRequestLog lehnt Lese-Details bei anderen Arten ab (wie bei Foto-Details); dafür Testdaten im AiRequestLogRepositoryTest und LearnerDatabaseMigrationTest auf TEXT_READING gesetzt. Kein Schema- oder Migrationseingriff.
- WishOrigin.TEXT; Exportschema erlaubt photo und text bei formatVersion 1; Fixture mit einem Wunsch je Herkunft, App-Test und Schema-Tests angepasst. Die Werkzeuge lesen origin nicht und behandeln beide gleich.
- Ohne UI: Aktionen, Antippen, Lesedaten und Melden verdrahtet SG-115.

DoD #4 entfällt: keine UI-Änderung, die Oberfläche folgt mit SG-115.
Prüfungen: assembleDebug, testDebugUnitTest, spotlessCheck, lint grün; Lexikon-Werkzeuge 220 Tests OK.

### Review SG-114 (Projektmanager, 2026-12-28)

Geprüft: Branch sg-114-lesetext-anfrage, Stand 32a9531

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
| K12 PR-Beschreibung und Label | entfällt (noch kein PR), Hinweis zum Label |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- keine

Hinweise:
- K12: Kein Label `low-risk` setzen. Die Sperrliste in doc-5 K12 nennt `core/data/learner/AiRequestLog.kt` ausdrücklich; der Diff ändert diese Datei (Z. 402-404, neue require-Prüfung im Repository). Das ist kein Schema- und kein Migrationseingriff, berührt aber eine gelistete Datei, also merged der Entwickler. `LearnerDatabaseMigrationTest.kt` (nur Testdaten, Z. 172) und `content.db` Version 6 (Cache ohne Backup, nicht in der Sperrliste) wären für sich unkritisch. Gespeicherte Altdaten sind nicht betroffen: Vor SG-114 schrieb kein Code Lese-Details ins Anfrageprotokoll, und `kind` liegt als Enum-Name in der Spalte, der neue Wert TEXT_READING braucht keine Migration.
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain`: BUILD SUCCESSFUL. Eigener Lauf `python -m unittest discover -s tools/lexicon` scheitert hier nur an `ModuleNotFoundError: No module named jsonschema` (System-Python ohne requirements.txt), nicht am Diff. Grundlage dafür ist der in den Notizen genannte grüne Lauf in einer venv (220 Tests); die CI prüft die Werkzeug-Tests beim PR erneut.
- K13: Bedeutung des Index in `ReadingNoteRef` ist mehrdeutig. Der KDoc (TextReadingArchive.kt Z. 19) sagt „position among the notes shown“, `open()` filtert aber über den Index unter den geprüften Erklärungen vor dem Ausblenden (TextReadingService.kt Z. 259). Szenario für SG-115: Satz mit Erklärungen [A, B], A wird gemeldet und ausgeblendet; meldet die UI danach B mit seinem sichtbaren Index 0, wird erneut (Satz, 0) gespeichert und B bleibt sichtbar. KDoc präzisieren (Index unter den geprüften Erklärungen), damit SG-115 den richtigen Index übergibt.
- K13: `markOwnWord`, `markSentenceReported` und `markNoteReported` lesen den Eintrag und schreiben die ganze JSON-Menge zurück, ohne Transaktion (TextReadingArchive.kt Z. 270, 278, 286). Zwei schnell nacheinander gestartete Meldungen in parallelen Coroutines können eine Änderung verlieren. Ohne Aufrufer in diesem Task kein konkretes Szenario; in SG-115 entweder seriell aufrufen oder als `@Transaction` im DAO lösen.
- K13: `open()` löscht einen Lesetext, der die Prüfung nicht mehr besteht (TextReadingService.kt Z. 245). Wird später eine Grenze in `ReadingRules` verschärft (z. B. `readingMaxSentences`), verschwinden betroffene Texte still beim Öffnen. Das entspricht dem Vorgehen der Foto-Lektion (PhotoLessonService.kt Z. 336) und dem Cache-Charakter von content.db, sollte bei einer Regeländerung aber bewusst sein.
- K13: Der Test `the archive keeps only the latest texts` (TextReadingServiceTest.kt Z. 518-527) prüft nur den In-Memory-Doppelgänger, nicht Produktionscode; die echte Obergrenze deckt ReadingTextArchiveRepositoryTest ab. Der Test ist verzichtbar.
- K13: `pastedReplacements` zählt alle `[E-Mail]`/`[Telefon]` im bereinigten Text (TextReadingService.kt Z. 225), also auch solche, die schon wörtlich im Ausgangstext standen. Für das Protokoll vernachlässigbar, im Kommentar so beabsichtigt.

REVIEW-ERGEBNIS: BESTANDEN

### Review SG-114 (Projektmanager, 2026-12-28)

Geprüft: Branch sg-114-lesetext-anfrage, Stand 7e29ed1 (nach Rebase auf main 811818f; erneute Prüfung, ersetzt das Review zu 32a9531)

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
| K12 PR-Beschreibung und Label | Hinweis |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- keine

Hinweise:
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` auf 7e29ed1: BUILD SUCCESSFUL. `AiPrompts.PROMPT_VERSION` ist 3 (GapSentencePrompts.kt Z. 389), die drei Assets liegen in `app/src/main/assets/ai/v3/` neben den v3-Dateien aus SG-117; damit ist die Ursache des roten CI-Checks („Missing asset … of prompt version 3“) behoben. AiPromptsTest liest das Schema über `v${AiPrompts.PROMPT_VERSION}` (AiPromptsTest.kt Z. 305) und erkennt einen solchen Fehler künftig. Werkzeug-Tests (`tools/lexicon`) seit dem letzten Review unverändert; die CI prüft sie beim PR.
- K12: Der lokale Branch ist noch nicht gepusht: PR #124 steht auf 9d3ec2c, `git status` meldet 8 bzw. 2 abweichende Commits gegenüber origin. Nach dem (Force-)Push laufen CI und Claude-Review neu.
- K12: Die PR-Beschreibung nennt unter „Änderungen“ noch „im Asset-Ordner v2“; nach dem Verschieben auf v3 anpassen (`gh pr view 124 --json body`).
- K12: Label `low-risk` bleibt zu Recht weg: Der Diff ändert `core/data/learner/AiRequestLog.kt` (Z. 402-404, neue require-Prüfung), die Datei steht auf der Sperrliste. Merge durch den Entwickler.
- K13: Der Code-Diff ist gegenüber dem zuvor geprüften Stand 32a9531 unverändert (gleiche Dateien und Zeilenzahlen in `git diff --stat`, der letzte Commit 7e29ed1 verschiebt nur die drei Assets ohne Inhaltsänderung und passt die Task-Datei an). Die Verzahnung mit SG-117 ist sauber: SG-117 führt keine neue `AiRequestKind` ein, die erschöpfenden `when` in `ClaudeSettings.timeoutFor` und `FakeAiClient.sampleContent` (FakeAiClient.kt Z. 122-130) decken TEXT_READING ab, die Fake-Reihenfolge der Status-Keys (Z. 55-61) bleibt eindeutig. Die Hinweise aus dem vorigen Review gelten weiter: Index in `ReadingNoteRef` mehrdeutig dokumentiert (TextReadingArchive.kt Z. 19 gegen TextReadingService.kt Z. 259), Markierungen im Archiv ohne Transaktion (TextReadingArchive.kt Z. 270, 278, 286), stilles Löschen bei verschärften Regeln in `open()` (TextReadingService.kt Z. 245), Test der Obergrenze nur gegen den In-Memory-Doppelgänger (TextReadingServiceTest.kt Z. 518-527), Zählung von `pastedReplacements` (TextReadingService.kt Z. 225).

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Anfrage, Prüfung und Ablage für den Modus „Text lesen“ ohne UI: neue Anfrageart TEXT_READING mit Bild oder Text, 90 s Zeitgrenze und 8000 Tokens Ausgabe; Arbeitsanweisung und Schema als Asset in v3; Fake mit Beispiel-Lesetext und Keys für nothing_found, unsuitable und abgeschnittenen Text; TextReadingService mit Prüfung nach T3, einem automatischen Neuversuch, Anfrageprotokoll nach T9.1, Bildaufbereitung mit 2048 Pixeln und Löschen des Bilds; Archiv reading_text in content.db (Version 6) mit Obergrenze 20, Reihenfolge nach letztem Öffnen und Löschen; Lexikon-Wünsche mit Herkunft text samt Exportschema und Tests.
<!-- SECTION:FINAL_SUMMARY:END -->
