---
id: SG-112
title: Lesetexte im Kern prüfen, Wörter zuordnen und Vorschläge bilden
status: Done
assignee:
  - '@claude'
created_date: '2026-12-28T10:22:53Z'
updated_date: '2026-12-28T11:56:30Z'
labels:
  - ki
  - lernlogik
milestone: m-2
dependencies:
  - SG-97
documentation:
  - >-
    backlog/docs/konzept/doc-15 -
    Sprachgarten-–-Regeln-für-das-Lesen-von-Texten-aus-Fotos.md
  - backlog/docs/konzept/doc-13 - Sprachgarten-–-Regeln-für-Übungen-aus-Fotos.md
priority: medium
type: feature
ordinal: 108000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Fachlogik für den Modus „Text lesen“ (doc-15, SG-97), ohne Android und ohne Anfrage an die KI. Prüfung der Antwort nach T3, Vorab-Ersetzung von E-Mail-Adressen und Telefonnummern im eingefügten Text (T6.2), Stand und Aktionen je Wort (T5.2), Zurücknehmen (T5.4) und Vorschläge „Wörter aus diesem Text“ (T5.5). Werte aus T11 als benannte Konfiguration. Zunächst nur Spanisch.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Die Prüfung nach doc-15 T3 verwirft eine ungültige Antwort als Ganzes und einzelne Sätze, Erklärungen und Glossar-Wörter einzeln, mit Gründen ohne Text
- [x] #2 Die Vorab-Ersetzung ersetzt E-Mail-Adressen und Telefonnummern durch Platzhalter und meldet die Zahl der Ersetzungen (T6.2)
- [x] #3 Stand und mögliche Aktionen je Wort folgen der Tabelle in T5.2, auch für pausierte, gesperrte, ignorierte und schon vorgemerkte Wörter
- [x] #4 Zurücknehmen entfernt nur Vormerkungen und Funde, die der Lesetext selbst angelegt hat, und Vormerkungen nur ohne Lernstand (T5.4)
- [x] #5 Die Vorschläge liefern höchstens 8 Lexikon-Einträge nach Häufigkeitsrang und 5 nicht gefundene Glossar-Wörter in Textreihenfolge, ohne Vorauswahl (T5.5)
- [x] #6 Die Logik liegt in core.learner und ist mit JVM-Unit-Tests abgedeckt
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
1. Bestehende Fachlogik der Foto-Lektion (PhotoLessonChecker, PhotoLessonReview, LexiconWishes, StoryWords, TextNormalizer) als Vorbild lesen.
2. ReadingText-Modell und ReadingRules (T11) in core.learner anlegen.
3. ReadingTextChecker (T3): Schema, Sätze, Erklärungen, Glossar einzeln verwerfen, Gründe ohne Text.
4. PastedTextScrubber (T6.2): E-Mail und Telefon durch Platzhalter ersetzen, Zahl melden.
5. ReadingWordActions (T5.2) und Zurücknehmen (T5.4).
6. ReadingSuggestions (T5.5).
7. JVM-Unit-Tests, Build, spotless, lint, Review, PR.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
## Umsetzung

- `ReadingText.kt`: Modell des geprüften Lesetexts (Absätze, Sätze mit fortlaufender Nummer über alle Absätze, Erklärungen, Glossar mit Nummer), `ReadingRules` mit allen Werten aus T11, `ReadingPlaceholders` (feste Liste aus T6.2), Ergebnis- und Ablehnungstypen ohne Text.
- `AiContentSchema.readingText`: Schemaprüfung nach T3 neben der Foto-Lektion. Als Ganzes ungültig: kein JSON, falsche `formatVersion`, fehlendes Pflichtfeld, Absatz ohne Satzliste, mehr als 40 Sätze, mehr als 2 Erklärungen an einem Satz, mehr als 30 Glossar-Wörter. Alles Weitere einzeln.
- `ReadingTextChecker`: Sätze, Erklärungen und Glossar-Wörter einzeln; Stelle bzw. Form muss als ganze Wörter nach R6.1 Schritt 1 bis 3 im Satz bzw. in einem angenommenen Satz vorkommen. Bleibt kein Satz: `NO_SENTENCES` (Anzeige wie `nothing_found`).
- Neuer Ablehnungsgrund `AiRejectReason.NOT_IN_TEXT` (nur angehängt, kein Schemawechsel; die Lerner-DB speichert den Namen).
- `PastedTextScrubber` (T6.2): E-Mail-Adressen und Telefonnummern (ab 9 Ziffern, Trennzeichen Leerzeichen, Bindestrich, Schrägstrich, `+` und Vorwahl in Klammern) werden zu `[E-Mail]` bzw. `[Telefon]`, mit Zählung. Punkte und Kommas beenden eine Zahl, damit Preise, Daten und Uhrzeiten bleiben. Längere Ziffernfolgen werden ebenfalls ersetzt (zwei Nummern hintereinander, Konto- oder Kartennummern).
- `ReadingWords`: Zuordnung je Satz über `StoryWords` (Lexikon, dann eigene Wörter), danach Glossar; ein Glossar-Wort, dessen Grundform ein Eintrag derselben Wortart ist, gilt als gefunden. Platzhalter sind nicht antippbar. Vorschläge nach T5.5.
- `ReadingTakeovers`: Karte je Wort nach der Tabelle in T5.2 und `apply` für die Aktionen; Zurücknehmen nur für Vormerkungen und Funde dieses Lesetexts, Vormerkungen nur ohne Lernstand und solange sie auf der Warteliste stehen (T5.4).
- `StoryWords.entryInfo` intern herausgelöst, damit `ReadingWords` die Angaben eines Eintrags genauso baut.

## Entscheidungen zur Prüfung

- **Eigennamen (T4.2):** Das Antwortformat aus T2.3 hat keine Namensliste. `ReadingWords` behandelt deshalb ein Wort, das nirgends zu finden ist und mit Großbuchstaben beginnt, aber nicht am Satzanfang steht, als Eigennamen und macht es nicht antippbar. Ein Name am Satzanfang bleibt antippbar und zeigt „Keine Angabe“. Falls SG-114 dem Schema eine Namensliste gibt, lässt sich die Regel ersetzen.
- **Vorschläge:** Schon vorgemerkte Wörter stehen nicht in „Neu für dich“, auch nicht die, die dieser Lesetext vorgemerkt hat. Die Liste wird beim Öffnen berechnet; ein Wort, das aus der Liste vorgemerkt wird, bleibt bis zum nächsten Öffnen darin (Sache der UI in SG-115).
- **Nicht im Lexikon:** zuerst die Glossar-Wörter, wie sie im Text angetippt werden können, in Textreihenfolge; danach solche aus mehreren Wörtern, die kein einzelnes Wort abdeckt, in Glossar-Reihenfolge.
- Herkunft `text` der Lexikon-Wünsche (`WishOrigin`) bleibt bei SG-114, weil sie mit dem Exportschema zusammengehört (T10, T14).

## DoD

- DoD #4 entfällt: keine UI-Änderung, reine Fachlogik in `core.learner`.
- Kein Eintrag in `CHANGELOG.md`: auf dem Gerät ändert sich nichts.
- Geprüft: `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint` grün (38 neue Tests in `ReadingTextCheckTest`, `PastedTextScrubberTest`, `ReadingWordsTest`, `ReadingTakeoversTest`).

### Review SG-112 (Projektmanager, 2026-12-28)

Geprüft: Branch sg-112-lesetexte-fachlogik, Stand f8ce46d

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | Hinweis |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | ok (noch kein PR; Label low-risk zulässig) |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- keine

Hinweise:
- K13: Namensregel für Lesetexte. Ein Wort, das nirgends zu finden ist und groß geschrieben nicht am Satzanfang steht, wird nicht antippbar (`ReadingWords.kt` Zeile 254). Auf Speisekarten und Schildern sind Nomen oft groß geschrieben, z. B. „Entrantes: Pulpo, Zamburiñas“: „Zamburiñas“ ist dann nicht antippbar, und „Als eigenes Wort übernehmen“ (T4.2, T5.3) fehlt für genau die Wörter, die Person A am ehesten übernehmen will. Die Regel ist in den Notizen als Entscheidung begründet und soll mit einer Namensliste in SG-114 ersetzbar sein; Entscheidung des Entwicklers, ob SG-114 das aufgreift.
- K13: Glossar-Dubletten nach Grundform. Liefert die KI zwei Formen derselben Grundform (z. B. „come“ und „comen“ zu „comer“), verwirft `ReadingTextChecker.kt` Zeile 97 die zweite als DUPLICATE. `ReadingWords.assign` kennt dann nur die erste Form (`glossaryByForm`), die zweite zeigt „Keine Angabe“, obwohl die KI sie erklärt hat. Das folgt wörtlich doc-15 T3 mit Verweis auf doc-13 P3.1; für Lesetexte wäre eine Dublette nach Form statt nach Grundform eine Überlegung, ebenso ein Hinweis in der Arbeitsanweisung (SG-114).
- K13: Vorab-Ersetzung. Der Schrägstrich gilt im Telefonmuster als Trenner (`PastedTextScrubber.kt` Zeilen 34 bis 38). Datumsbereiche wie „01/02/2025-03/02/2025“ (16 Ziffern) oder „el 28/12/2026 15 personas“ (10 Ziffern) werden deshalb zu `[Telefon]`, obwohl der KDoc sagt, Daten bleiben. Kein Datenverlust, Person A sieht die Ersetzung im Feld vor dem Senden (T6.2); ggf. KDoc präzisieren (nur Daten mit Punkt) oder Schrägstrich-Daten ausnehmen.
- K5: Zum vorigen Punkt fehlt ein Testfall mit Schrägstrich-Datum; `PastedTextScrubberTest` prüft nur Daten mit Punkt.

Belege: `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree: BUILD SUCCESSFUL. Diff (ein Commit f8ce46d) berührt nur `core/learner` (main und test) und die Task-Datei, nichts von der Sperrliste aus K12; `AiRejectReason.NOT_IN_TEXT` liegt in `core/learner/AiContentRules.kt`, nur angehängt, Room speichert den Namen, kein Schemawechsel. Keine Tests gelöscht oder gelockert. Keine Imports aus `lang.es`/`lang.sv` im Hauptcode, keine UI-Texte, keine Android-Abhängigkeiten. DoD #4 ist in den Notizen als entfällt begründet. Verweise auf SG-114 betreffen einen bestehenden Task.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Fachlogik für den Modus „Text lesen“ (doc-15) in core.learner, ohne Android und ohne KI-Anfrage: Prüfung der Antwort nach T3 mit einzelnen Ablehnungen ohne Text (ReadingTextChecker, AiContentSchema.readingText, neuer Grund NOT_IN_TEXT), Vorab-Ersetzung von E-Mail-Adressen und Telefonnummern mit Zählung (PastedTextScrubber, T6.2), Zuordnung der Wörter zu Lexikon, eigenen Wörtern und Glossar (ReadingWords), Karte und Aktionen je Wort nach T5.2 mit Zurücknehmen nach T5.4 (ReadingTakeovers) und Vorschläge nach T5.5. Alle Werte aus T11 in ReadingRules. 38 neue JVM-Unit-Tests.
<!-- SECTION:FINAL_SUMMARY:END -->
