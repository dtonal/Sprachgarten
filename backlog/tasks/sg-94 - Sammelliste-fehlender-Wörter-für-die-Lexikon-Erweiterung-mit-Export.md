---
id: SG-94
title: Sammelliste fehlender Wörter für die Lexikon-Erweiterung mit Export
status: Done
assignee:
  - '@claude'
created_date: '2026-12-23T09:12:12Z'
updated_date: '2026-12-23T12:23:46Z'
labels:
  - ki
  - lexikon
milestone: m-2
dependencies:
  - SG-53
documentation:
  - backlog/docs/konzept/doc-13 - Sprachgarten-–-Regeln-für-Übungen-aus-Fotos.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: medium
type: feature
ordinal: 88000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Wörter von Fotos, die nicht im Lexikon stehen, sollen nicht verloren gehen: Sie werden gesammelt, damit sie mit der nächsten Lexikon-Erweiterung (SG-34) ins Lexikon kommen (Entscheidung des Entwicklers, doc-13 P5). Die Liste stammt von Person A, muss Lexikon-Updates und das Verwerfen der Inhalts-DB überstehen und gehört deshalb in `personal.db` (doc-3 E20), nicht in die Lerner-DB. Ohne Backend gelangt sie per Teilen-Menü als Datei zum Entwickler. Die Foto-Lektion (eigener Task) füllt die Liste; dieser Task stellt Ablage, Ansicht und Export bereit.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Lexikon-Wünsche liegen nach doc-13 P5.1 in `personal.db` mit echter, getesteter Migration; Dubletten erhöhen die Zahl der Funde
- [x] #2 Wünsche, die das aktuelle Lexikon als aktiven Eintrag gleicher Grundform und Wortart enthält, verschwinden aus Liste und Export (P5.1); ein übernommenes eigenes Wort bleibt unberührt
- [x] #3 Unter „Meine Wörter“ zeigt „Lexikon-Wünsche“ die Liste; ein Wunsch lässt sich löschen oder als eigenes Wort übernehmen (vorbefülltes Formular aus E20, doc-13 P4.3)
- [x] #4 „Lexikon-Wünsche exportieren“ schreibt eine JSON-Datei nach doc-13 P5.3 und öffnet das Teilen-Menü; die App lädt nichts selbst hoch, der Export löscht keine Wünsche
- [x] #5 Der Hinweis zu eigenen Texten im Backup (E20) nennt auch die Lexikon-Wünsche
- [x] #6 Schema der Exportdatei liegt im Repository, damit das Werkzeug für die Rohliste es prüfen kann
- [x] #7 Im Emulator geprüft; doc-3 E20 nennt die Sammelliste in der Umsetzung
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
1. personal.db: Tabelle lexicon_wishes mit Migration (Schema-Export, Migrationstest)
2. Kern: Normalisierung/Dubletten, Erledigt-Abgleich gegen aktives Lexikon, Exportformat (JSON, formatVersion) mit Unit-Tests
3. Repository: addFinding (Dublette erhöht Funde), list (räumt Erledigte ab), delete, export (setzt lastExportedAt)
4. UI: 'Lexikon-Wünsche' unter 'Meine Wörter' mit Löschen, Als eigenes Wort übernehmen (vorbefülltes Formular), Export per Teilen-Menü (FileProvider)
5. Backup-Hinweis E20 nennt Lexikon-Wünsche; JSON-Schema der Exportdatei im Repo
6. doc-3 E20 Umsetzung ergänzen, CHANGELOG, Emulator-Prüfung
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- Fachlogik in core.learner/LexiconWishes.kt: WishKey (doc-4 R6.1 Schritte 1-3), LexiconWish.counted (Dubletten), settledBy (Abgleich mit aktivem Lexikon), LexiconWishExport (JSON, formatVersion 1).
- personal.db Version 2: Tabelle lexicon_wish mit Unique-Index (language, lemma_key, pos), PersonalMigration1To2, exportiertes Schema 2.json, PersonalDatabaseMigrationTest nach Vorbild der Lerner-DB. Backup-Regeln unverändert (personal.db war schon drin).
- LexiconWishRepository: add, wishes (löscht Erledigte), delete, link (eigenes Wort), export (setzt lastExportedAt erst nach dem Schreiben).
- UI: Meine Wörter -> oben rechts Lexikon-Wünsche (LexiconWishesScreen/-ViewModel); Als eigenes Wort übernehmen öffnet das E20-Formular vorbefüllt (WordDraft.fromWish, SearchViewModel.takeOver); Export schreibt in cache/exports und teilt über FileProvider (neu im Manifest, res/xml/file_paths.xml).
- Schema tools/lexicon/schema/lexicon-wishes-v1.schema.json; Fixture tools/lexicon/tests/fixtures/lexicon-wishes-v1.json wird von LexiconWishesTest (Golden-Vergleich) und test_wishes_schema.py (Schema) geprüft.
- Offene Punkte aus dem Konzept in doc-13 P5.5 festgehalten, doc-3 E20 um die Umsetzung ergänzt, CLAUDE.md (personal.db) und tools/lexicon/README.md angepasst.
- Bestehender Test VocabularyRepositoryTest.privateSchemaIsVersioned prüft jetzt PersonalDatabase.VERSION statt fest 1 (gleich streng).
- Zurücknehmen eines Funds beim Melden (P5.2) kommt mit SG-95, weil es erst dort Lektionen gibt.

Prüfung:
- assembleDebug, testDebugUnitTest, spotlessCheck, lint grün; Hook-Tests (.claude, .codex) und Lexikon-Tests grün (jsonschema in einer venv im Scratchpad).
- Emulator (Pixel_8_API_35): personal.db auf Version 2, Testwünsche per sqlite3 angelegt; casa (im Lexikon) verschwand beim Öffnen, Formular vorbefüllt (Nomen, feminin, la, Bedeutung, markiertes Beispiel), Speichern verknüpft den Wunsch, Export öffnet das Teilen-Menü mit lexikon-wuensche-<Zeit>.json, Liste bleibt erhalten und zeigt das Exportdatum, Löschen entfernt nur den Wunsch. Screenshots in captures/sg-94/.

Sperrliste (doc-5 K12): Schema/Migration von personal.db, AndroidManifest.xml und CLAUDE.md -> kein low-risk, Merge durch den Entwickler.

### Review SG-94 (Projektmanager, 2026-12-23)

Geprüft: sg-94-lexikon-wuensche, Stand 501120f

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | Hinweis |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- keine

Hinweise:
- K2/K7: AC #3 und doc-13 P4.3 nennen den Satz der Lektion als Beispiel im vorbefüllten Formular; übernommen wird er nur, wenn die Zielstelle mit [[…]] markiert ist (WordDraft.fromWish). Die Abweichung ist in doc-13 P5.5 mit E20 begründet; der Entwickler entscheidet, ob das so bleiben soll oder SG-95 markierte Sätze liefern muss.
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` -> BUILD SUCCESSFUL (Tasks aus dem Cache des vorigen Laufs). Die Lexikon-Tests liefen beim Reviewer nicht: Das System-Python hat kein jsonschema (ModuleNotFoundError in fast allen Tests, unabhängig von diesem Diff), der Aufruf mit dem Python der venv wird vom Bash-Wächter blockiert. Die Implementation Notes melden sie grün; die CI führt sie aus und ist vor dem Merge abzuwarten, insbesondere tools/lexicon/tests/test_wishes_schema.py.
- K12: Noch kein PR (gh pr list --head sg-94-lexikon-wuensche ohne Ausgabe). Der Diff berührt die Sperrliste (PersonalDatabase.kt, app/schemas/…PersonalDatabase/2.json, AndroidManifest.xml, CLAUDE.md), also kein Label low-risk; Merge durch den Entwickler, wie in den Notizen vermerkt.
- K13: LexiconWishesScreen.kt:87 verlässt den Scaffold-Inhalt, solange state.wishes null ist; die Fehlermeldung (Zeile 106) steht erst danach. Schlägt das erste Laden fehl (z. B. Fehler beim Öffnen von personal.db), bleibt der Bildschirm leer ohne „Das hat nicht geklappt“.
- K13: WishExportFiles.write löscht vor jedem Export alle Dateien in cache/exports. Exportiert Person A zweimal kurz hintereinander, kann die vorige Datei verschwinden, während die Ziel-App des Teilen-Menüs sie noch liest. Geringes Risiko, nur ein Hinweis.
- K13: Lesbarkeit in SearchViewModel.kt: `wishId` ist mitten in der Klasse deklariert (Zeile 140), und Zeile 205 castet `(result as SaveResult.Existing)` im else-Zweig; ein when über result wäre ohne Cast klarer. LexiconWishRepository.wishes löscht erledigte Wünsche ohne Transaktion zusammen mit dem Lesen; mit SG-95 (paralleles add) prüfen.

REVIEW-ERGEBNIS: BESTANDEN

Nach dem Review (Hinweise K13) umgesetzt:
- LexiconWishesScreen zeigt bei fehlgeschlagenem ersten Laden die Fehlermeldung statt eines leeren Bildschirms; der Leertext erscheint nur nach erfolgreichem Laden.
- SearchViewModel: wishId bei den übrigen Feldern deklariert, when über SaveResult statt Cast.
- Nicht geändert: Löschen alter Exportdateien (geringes Risiko, ein Export ersetzt den vorigen bewusst) und fehlende Transaktion in wishes() (mit SG-95 prüfen, wenn add parallel laufen kann).
- Erneut geprüft: assembleDebug, testDebugUnitTest, spotlessCheck, lint grün; Liste im Emulator unverändert (captures/sg-94/09-nach-review.png).

### Review SG-94 (Projektmanager, 2026-12-23)

Geprüft: sg-94-lexikon-wuensche, Stand 726fda2

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | Hinweis |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- keine

Hinweise:
- K2/K7: Unverändert seit dem Review zu 501120f: Das vorbefüllte Formular übernimmt das Beispiel der Lektion nur, wenn die Zielstelle mit [[…]] markiert ist (WordDraft.fromWish). Die Abweichung von AC #3 und doc-13 P4.3 ist in doc-13 P5.5 mit E20 begründet; der Entwickler entscheidet, ob SG-95 markierte Sätze liefern soll.
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` -> BUILD SUCCESSFUL (Tasks bis auf lint aus dem Cache, Stand 726fda2). `python -m unittest discover -s tools/lexicon` scheitert beim Reviewer weiter an fehlendem jsonschema im System-Python (ModuleNotFoundError, unabhängig vom Diff); die Notizen melden die Tests in einer venv grün. CI vor dem Merge abwarten, insbesondere tools/lexicon/tests/test_wishes_schema.py. Hook-Tests entfallen (kein Diff unter .claude/hooks oder .codex/hooks).
- K12: Noch kein PR (gh pr list --head sg-94-lexikon-wuensche ohne Ausgabe). Der Diff berührt die Sperrliste (PersonalDatabase.kt, app/schemas/…PersonalDatabase/2.json, AndroidManifest.xml, CLAUDE.md): kein Label low-risk, Merge durch den Entwickler, wie in den Notizen vermerkt.
- K13: Die Nacharbeit aus 726fda2 ist korrekt: LexiconWishesScreen.kt:88 zeigt bei fehlgeschlagenem ersten Laden Erklärung und Fehlermeldung, der Leertext erscheint nur mit geladener Liste (Zeile 109); SearchViewModel.kt:205-211 nutzt ein erschöpfendes when statt Cast, der Zweig NeedsHint ist dort unerreichbar und liefert harmlos null. Lesbarkeit: Der Ausdruck `state.wishes ?: emptyList<LexiconWish>().takeIf { state.message != null } ?: return@Scaffold` ist schwer zu lesen; ein if mit frühem Rücksprung wäre klarer. Beim erneuten Laden nach einem Fehler setzt change() message auf null, der Bildschirm ist dann bis zum Ergebnis kurz leer (kein Fehler).
- K13: Offen und in den Notizen begründet: WishExportFiles.write löscht vor jedem Export alle Dateien in cache/exports (kurz hintereinander geteilte Datei kann verschwinden, geringes Risiko); LexiconWishRepository.wishes liest und löscht ohne Transaktion, mit SG-95 prüfen, wenn add parallel laufen kann.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Lexikon-Wünsche aus Fotos liegen in personal.db (Version 2, echte getestete Migration). Dubletten zählen als ein Wunsch, Wünsche, die das Lexikon enthält, verschwinden. Unter Meine Wörter zeigt Lexikon-Wünsche die Liste mit Löschen, Als eigenes Wort übernehmen (vorbefülltes E20-Formular, Wunsch verweist danach auf das eigene Wort) und Export als JSON über das Teilen-Menü. Das Schema der Exportdatei liegt unter tools/lexicon/schema/, eine gemeinsame Beispieldatei hält App und Schema im Gleichschritt. Gefüllt wird die Liste mit SG-95.
<!-- SECTION:FINAL_SUMMARY:END -->
