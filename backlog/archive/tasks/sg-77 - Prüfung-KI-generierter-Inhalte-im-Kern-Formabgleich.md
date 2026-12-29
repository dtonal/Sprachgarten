---
id: SG-77
title: Prüfung KI-generierter Inhalte im Kern (Formabgleich)
status: Done
assignee:
  - '@claude'
created_date: '2026-12-21T19:17:37Z'
updated_date: '2026-12-22T08:48:38Z'
labels:
  - ki
  - lernlogik
milestone: m-2
dependencies:
  - SG-41
documentation:
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
priority: high
type: feature
ordinal: 66000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Umsetzung von doc-12 I7 (SG-41): Die App prüft jeden KI-Inhalt, bevor sie ihn speichert, und jeden KI-Lückensatz erneut vor der Anzeige. Statt die Gegenprüfung des Werkzeugs (doc-11 G12) nach Kotlin zu übertragen, gleicht der Kern jedes Wort mit dem Lexikon ab (Formabgleich).

Umfang:
- Schemaprüfung der Antworten für Lückensätze und Geschichten (I6, I7.1) als fachliches Modell, unabhängig vom HTTP-Teil aus SG-74.
- Zerlegung in Wörter über das Sprachmodul (vorhanden für das Satzpuzzle), Eigennamen und Zahlen ausgenommen (I7.2).
- Formabgleich nach I7.3: feste Wendungen zuerst, längste Form, mehrere Lesarten, bekannte Einträge, freigeschaltete Einheiten (SentenceVisibility); Ergänzung der Einheitenliste um erkannte Zellen.
- Schwellen: Lückensatz streng, Geschichte mindestens 95 % bekannt, höchstens 3 unbekannte Wörter mit Glossar (I7.3); Zielwörter der Geschichte (I7.5).
- Zielform, weitere passende Formen und Gegenform der Lückensätze (I7.4), Dubletten.
- Erneute Prüfung vor der Anzeige mit Unterscheidung „löschen“ und „nur jetzt überspringen“ (I7.6).
- Ablehnungsgründe als Aufzählung für das Anfrageprotokoll (I11.3); Werte aus I13 als benannte Konfiguration in core.learner.

Reine Fachlogik ohne Android-Abhängigkeit, ohne SG-74 umsetzbar.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Die Schemaprüfung für Lückensätze und Geschichten nach doc-12 I6/I7.1 ist umgesetzt und getestet
- [x] #2 Der Formabgleich nach I7.3 erkennt Wendungen, Formen aus mehreren Wörtern und mehrere Lesarten und prüft bekannte Einträge und freigeschaltete Einheiten
- [x] #3 Die Schwellen für Lückensätze und Geschichten, Zielform, weitere passende Formen, Gegenform und Zielwörter sind nach I7.3–I7.5 geprüft
- [x] #4 Die erneute Prüfung vor der Anzeige unterscheidet löschen und überspringen (I7.6)
- [x] #5 Ablehnungsgründe und Konfigurationswerte aus I13 liegen benannt in core.learner; die Logik ist mit JVM-Unit-Tests abgedeckt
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
1. Abhängigkeit kotlinx-serialization-json (nur JsonElement, ohne Plugin) über libs.versions.toml.
2. core.learner: AiContentRules (Werte aus I13 für Prüfung), AiRejectReason (Gründe für I11.3).
3. lang.api: Zerlegung in Wörter (words) auf Basis der Satzpuzzle-Kacheln; Zahlen und Eigennamen nimmt der Kern aus (I7.2).
4. core.learner: Formindex aus Lexikon und Formtabellen (Wendungen, mehrteilige Formen, Lemmata, Alternativen) und Formabgleich nach I7.3 mit Lesarten, bekannten Einträgen und freigeschalteten Einheiten (SentenceVisibility); Einheitenliste ergänzt um eindeutig erkannte Zellen.
5. Schemaprüfung (I6, I7.1) für Lückensätze und Geschichte: JSON in Rohmodell, Prüfung zu geprüften Inhalten oder Ablehnungsgründen.
6. Lückensätze: Schwelle streng, Zielform (Wortleiter, Einheit), weitere passende Formen, Gegenform, Dubletten (I7.4).
7. Geschichte: 95 %, höchstens 3 unbekannte Wörter mit Glossar, gesperrte Zellen verwerfen, Zielwörter (I7.3, I7.5).
8. Erneute Prüfung vor der Anzeige mit Ergebnis anzeigen, überspringen, löschen (I7.6).
9. JVM-Unit-Tests für alle Regeln; Build, Tests, spotless, lint.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung:
- JSON-Parser: kotlinx-serialization-json 1.9.0 (Entscheidung des Entwicklers vom 22.12.2026), nur der JsonElement-Baum, ohne Compiler-Plugin. 1.9.x ist die Linie, die mit Kotlin 2.2 gebaut ist. Apache 2.0, AboutLibraries erfasst sie.
- core.learner: AiContentRules (Prüfwerte aus I13, die Werte für die Planung der Anfragen folgen mit SG-78), AiRejectReason, AiContentSchema (I6, I7.1), FormIndex und FormMatcher (I7.2, I7.3), AiContentChecker (Lückensätze, Geschichte, erneute Prüfung I7.6), AiLearnerState (bekannte Einträge, Wörter ab unitKnownWordMinStage, freigeschaltete Einheiten; die Stufe kommt vom Aufrufer aus SessionRules).
- lang.api: LanguageModule.words() auf Basis der Satzpuzzle-Kacheln; SentenceVisibility.areUnlocked() für Zellen (leere Menge erlaubt).
- Was doc-12 offenlässt, steht jetzt in doc-12 I7.7 und I6 (names auch in Lückensätzen, Kontrast ohne eigene Zellen, unbekannte Wendungen, Löschen gegen Überspringen).
- Für SG-78: Die Arbeitsanweisung und das JSON-Schema müssen names für Lückensätze kennen. Der Prüfer wird je Lexikon-Stand (FormIndex) und Lernstand gebaut; FormIndex braucht alle Einträge und Formtabellen der Sprache.

Hinweis mit Entscheidungsbedarf:
- I7.4 verlangt für Kontrast eine Gegenform desselben Worts. Die Kontrast-Einheit es.verb.ser-estar-adj stellt aber zwei Wörter gegenüber (es/está). KI-Sätze dieser Einheit fallen damit immer mit CONTRAST_FORM durch. Das Training ist nicht betroffen (I9). Ob die Regel für ser/estar gelockert wird, entscheidet der Entwickler (z. B. mit SG-78).

DoD 4 entfällt: keine UI-Änderung, reine Fachlogik.

Prüfungen: assembleDebug, testDebugUnitTest (45 neue Tests in FormMatchingTest, AiGapSentenceCheckTest, AiStoryCheckTest, AiRecheckTest, AiLearnerStateTest, dazu SentenceVisibilityTest und SpanishLanguageModuleTest), spotlessCheck und lint grün. Lint meldet nur Versionshinweise wie bei den übrigen Abhängigkeiten.

### Review SG-77 (Projektmanager, 2026-12-22)

Geprüft: Branch sg-77-ki-pruefung-formabgleich, Stand 99cce6d

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | blockiert |

Blockierend:
- K13: Auf der Kontrastleiter kann die Gegenform zugleich als richtige Antwort durchgehen. `evaluate` prüft die Gegenform mit `isContrastForm`, filtert `otherForms` danach aber nur mit `fittingOtherForms(draft.otherForms, formKey, targetEntries)`. Dort wird nur die markierte Form ausgeschlossen, die Gegenform nicht. Szenario mit den Testdaten (PERF freigeschaltet): Ziel `es.indef.perf-kontrast`, Text `Ayer [[desayuné]] en casa.`, `contrastForm` `he desayunado`, `otherForms` `["he desayunado"]`. Der Satz wird angenommen, `contrastForm` ist `he desayunado`, und `acceptedForms` ist `[desayuné, he desayunado]`. Damit ist dieselbe Form laut KDoc zugleich „the wrong counterpart of the marked form“ (`GapSentenceDraft.contrastForm`) und eine Antwort, die als richtig zählt (`CheckedGapSentence.acceptedForms`), und in der Kontrastübung wären beide Optionen richtig. Das widerspricht dem eigenen Kommentar und dem Zweck von I7.4 („So kann das LLM keine falsche Antwort als richtig einschleusen“). Gerade bei Indefinido/Perfekt ist das realistisch, weil ein LLM beide Zeiten oft für passend hält. Behebung z. B.: bei gesetzter Gegenform Formen mit deren normalisiertem Schlüssel aus `otherForms` streichen (oder den Satz mit `CONTRAST_FORM` verwerfen), dazu ein Test in `AiGapSentenceCheckTest`. (AiContentChecker.kt Z. 224-244, 252-261; AiContent.kt Z. 25, 54-56)

Hinweise:
- K7: Der in den Notizen genannte Punkt mit Entscheidungsbedarf bleibt offen. I7.4 verlangt die Gegenform „desselben Worts“, die Kontrast-Einheit `es.verb.ser-estar-adj` stellt aber zwei Wörter gegenüber. KI-Sätze dieser Einheit fallen deshalb immer mit `CONTRAST_FORM` durch (`isContrastForm` verlangt `it.entryId in targetEntries`, AiContentChecker.kt Z. 264-274). Die Umsetzung folgt dem Text von doc-12, die Regel passt aber nicht zum Katalog. Das entscheidet der Entwickler.
- K7: I7.4 lässt in `otherForms` jede Form desselben Eintrags zu, auch Zellen anderer Einheiten. Bei Einheiten-Zielen zählt dann eine Form aus einer anderen Zeit als richtig, z. B. `hablo` bei Ziel `es.indef.ar` im gespeicherten Satz `Ayer [[hablé]] con el sol.` (AiRecheckTest.kt Z. 26-33, 51) oder `hablé` bei Ziel `es.praes.ar` (AiGapSentenceCheckTest.kt Z. 225-236). Das ist doc-konform, schwächt aber die Einheitenübung. Ob `otherForms` bei Einheiten-Zielen auf Zellen der Ziel-Einheit beschränkt werden, entscheidet der Entwickler.
- K10: Die Entscheidung zu ser/estar verweist nur vage auf SG-78 („z. B. mit SG-78“). Ein Folge-Task oder ein Eintrag in SG-78 fehlt, damit der Punkt nicht verloren geht. (Task-Notizen, Abschnitt „Hinweis mit Entscheidungsbedarf“)
- K13: `FormIndex.formsOf` durchsucht für Wendungen bei jedem Aufruf alle Wendungsschlüssel (`phrases.filterValues { … }`, FormMatching.kt Z. 105-109). Das ist bei einem Lexikon mit wenigen hundert Wendungen unkritisch, ein Index je Eintrag wie `formsByEntry` wäre aber einfacher. Nur Performance, kein Entscheidungsbedarf.
- K13: `phrasesFor` und `readingsFor` geben die internen `MutableSet`s des Index zurück (FormMatching.kt Z. 96-99). Ein Aufrufer könnte sie per Cast ändern. Nur Robustheit, kein Entscheidungsbedarf.

Belege:
- K4: eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree auf 99cce6d: BUILD SUCCESSFUL, Exit-Code 0.
- K5: 45 neue Tests (FormMatchingTest, AiGapSentenceCheckTest, AiStoryCheckTest, AiRecheckTest, AiLearnerStateTest) plus SentenceVisibilityTest und SpanishLanguageModuleTest. Sie decken Schema, Wendungen, längste Form, Lesarten, Namen, Zahlen, Schwellen, Glossar, Zielwörter, Kontrast und Löschen/Überspringen ab.
- K6: `core.learner` importiert nur `core.model`, `lang.api` und `kotlinx.serialization.json` (keine Android-Abhängigkeit). Die Version steht nur in `gradle/libs.versions.toml`. Die Testdaten importieren `lang.es` nur im Testcode, wie bestehende Tests.
- K8: `LanguageModule.words` und `SentenceVisibility.areUnlocked` sind direkt für die Prüfung nötig. Die doc-12-Ergänzungen (I6, I7.7) dokumentieren die Umsetzung.
- K11: kotlinx-serialization-json steht unter Apache 2.0. Diff und Commit enthalten keine privaten Angaben und keine Secrets.
- K12: Zum Branch gibt es noch keinen PR (`gh pr list --head sg-77-ki-pruefung-formabgleich --state all` ohne Ausgabe).

REVIEW-ERGEBNIS: BLOCKIERT

Nach Review 1 (BLOCKIERT):
- Behoben: Die Gegenform wird aus otherForms gestrichen und zählt nie als richtig (fittingOtherForms); Test 'the contrast form never counts as a further fitting form'.
- Behoben (K13 ohne Entscheidungsbedarf): FormIndex.formsOf nutzt für Wendungen eine vorab gebaute Zuordnung; phrasesFor, readingsFor und formsOf geben Kopien zurück.
- Kontrast ser/estar: entschieden durch den Entwickler am 22.12.2026, die Regel wird gelockert. Umsetzung mit SG-78 (Akzeptanzkriterium dort ergänzt, auf main gepusht); SG-77 bleibt beim Wortlaut von I7.4.
- Offen für den Entwickler: otherForms bei Einheiten-Zielen folgt I7.4 (jede Form desselben Eintrags). Ob sie auf Zellen der Ziel-Einheit beschränkt werden, ist nicht entschieden; bis dahin doc-konform.
- Prüfungen erneut: assembleDebug, testDebugUnitTest, spotlessCheck, lint grün.

### Review SG-77 (Projektmanager, 2026-12-22)

Geprüft: Branch sg-77-ki-pruefung-formabgleich, Stand 8457157

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | Hinweis |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | ok |

Blockierend:
- keine

Hinweise:
- K7: Weiter offen mit Entscheidungsbedarf: I7.4 lässt in `otherForms` jede Form desselben Eintrags zu, auch Zellen anderer Einheiten. Bei Einheiten-Zielen zählt damit eine Form aus einer anderen Zeit als richtig (z. B. `hablo` bei Ziel `es.indef.ar`). Doc-konform, schwächt aber die Einheitenübung. Die Notizen nennen den Punkt ausdrücklich als offen für den Entwickler (Abschnitt „Nach Review 1“). Wegen dieses Hinweises kommt `low-risk` nach K12 nicht in Frage.
- K7: Kontrast ser/estar bleibt im Branch beim Wortlaut von I7.4 (KI-Sätze für `es.verb.ser-estar-adj` fallen mit `CONTRAST_FORM` durch). Der Entwickler hat die Lockerung entschieden, sie ist als AC #7 in SG-78 auf `main` festgehalten (Commit 5980397). Kein Entscheidungsbedarf mehr, nur zur Information.
- K9: Die Final Summary nennt „Offen: Kontrast ser/estar … fällt nach I7.4 immer durch“ ohne Verweis auf SG-78, wo die Lockerung jetzt steht. Ein Verweis würde den Stand klarer machen. Kein Entscheidungsbedarf.

Belege:
- K2/K13 (Befund aus Review 1 behoben): `fittingOtherForms` schließt jetzt neben der markierten Form auch die normalisierte Gegenform aus (`excluded = setOfNotNull(formKey, contrastForm?.let(index::normalize))`, AiContentChecker.kt Z. 255-266). Normalisierung von Gegenform, `otherForms` und `formKey` erfolgt einheitlich über `index.normalize`. Das Szenario aus Review 1 ist mit dem neuen Test `the contrast form never counts as a further fitting form` abgedeckt, inklusive Groß-/Kleinschreibung (`He desayunado`) und einer weiterhin erlaubten Form (`desayuno`), AiGapSentenceCheckTest.kt Z. 255-267.
- K13: `FormIndex.formsOf` liest für Wendungen jetzt aus `formsByEntry`, das im `init` für jede Wendungsform mit demselben Schlüssel befüllt wird wie `phrases` (FormMatching.kt Z. 56-60). Das Ergebnis ist identisch zur früheren Suche über `phrases.filterValues`, Wörter und Wendungen kollidieren nicht, weil Wendungen `add` nicht aufrufen. `phrasesFor`, `readingsFor` und `formsOf` geben Kopien zurück (Z. 98-107). Die übrigen Funktionen sind seit Review 1 unverändert; dort keine weiteren Befunde zu Logik, Fehlerfällen oder Lebenszyklus (reine, zustandslose Fachlogik ohne Nebenläufigkeit).
- K4: eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree auf 8457157 (Arbeitsbaum sauber): BUILD SUCCESSFUL. Die Aufgaben waren UP-TO-DATE aus dem vorigen Lauf auf demselben Stand, `lintDebug` lief neu.
- K5: 46 neue Tests (45 aus Review 1 plus der Gegenform-Test).
- K8: Der Fix-Commit ändert nur AiContentChecker.kt, FormMatching.kt, AiGapSentenceCheckTest.kt und die Task-Datei. `main` ist seit dem Abzweig (47ce39c) weitergelaufen, der Branch enthält aber nur die beiden SG-77-Commits (`git log --oneline main..HEAD`).
- K10: Die Entscheidung zu ser/estar und die Liste `names` für Lückensätze stehen als AC #7 und #8 in SG-78 auf `main` (Commit 5980397). Damit ist der Hinweis aus Review 1 erledigt.
- K11: Der Fix-Commit enthält keine privaten Angaben oder Secrets.
- K12: noch kein PR zum Branch.

REVIEW-ERGEBNIS: BESTANDEN

Nach Review 2 (BESTANDEN), Entscheidung des Entwicklers vom 22.12.2026: Bei Form- und Kongruenz-Einheiten zählen in otherForms nur Zellen desselben Worts, die zur Ziel-Einheit gehören (fittingOtherForms). Kontrast und Wortleiter bleiben bei jeder Form desselben Eintrags. Tests: 'for a unit only cells of that unit count as further fitting forms', angepasst 'further fitting forms are kept only if they are forms of the same entry' (jetzt Wortleiter) und AiRecheckTest (hablamos statt hablo). doc-12 I7.7 ergänzt. Prüfungen erneut grün; erneutes Review nötig, weil sich Code geändert hat.

### Review SG-77 (Projektmanager, 2026-12-22)

Geprüft: Branch sg-77-ki-pruefung-formabgleich (PR #79), Stand 0747a5e

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | Hinweis |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
- keine

Hinweise:
- K12: Die PR-Beschreibung von #79 ist nach 0747a5e veraltet. Unter „Hinweise für das Review“ steht noch „Offen: Sollen `otherForms` bei Einheiten-Zielen auf Zellen der Ziel-Einheit beschränkt werden? Derzeit doc-konform jede Form desselben Eintrags.“, unter „Prüfung“ stehen 46 statt jetzt 47 neue Tests, und der Satz zum lokalen Review nennt nur den zweiten Durchlauf. Außerdem ist 0747a5e noch nicht gepusht (`git status`: ahead 1, PR-Head 26245e4). Nach dem Push die Beschreibung anpassen. Kein Label `low-risk`, das ist wegen `app/build.gradle.kts`, `gradle/libs.versions.toml` und der neuen Abhängigkeit richtig (K12-Regel). Kein Entscheidungsbedarf.
- K13: Die KDoc von `CheckedGapSentence.sentence` sagt weiter „[GapSentenceDraft.otherForms] only with forms of the same entry“ (AiContent.kt Z. 42-43). Bei Form- und Kongruenz-Einheiten gilt jetzt die engere Regel aus `fittingOtherForms` (nur Zellen der Ziel-Einheit). Ein Halbsatz dort würde Kommentar und Code angleichen. Nur Lesbarkeit, kein Entscheidungsbedarf.
- K7: Nur zur Information, wie in Review 2: Kontrast ser/estar bleibt im Branch beim Wortlaut von I7.4, die Lockerung steht als AC in SG-78. Die neue Festlegung zu `otherForms` steht in doc-12 I7.7 (Z. 278) und verengt I7.4 (Z. 258, „nur übernommen, wenn …“) ohne Widerspruch. Kein Entscheidungsbedarf mehr; der offene Punkt aus Review 2 ist durch die Entscheidung des Entwicklers erledigt.

Belege:
- K13 (Änderung seit Review 2, `fittingOtherForms`, AiContentChecker.kt Z. 257-279): Für `unit != null` und Leiter ungleich CONTRAST sammelt der Code die Zellen der Formtabellen von `targetEntries`, deren `units` die Ziel-Einheit enthalten; sonst wie bisher `index.formsOf`. SYNTAX erreicht die Funktion nicht, weil `unitReadings` dort vorher mit TARGET_FORM abbricht (Z. 325). Wortleiter (`unit == null`) und Kontrast bleiben unverändert, die Gegenform und die markierte Form sind weiter ausgeschlossen (Z. 275). Die Normalisierung ist einheitlich: Zellen und `otherForms` laufen beide über `index.normalize` (ohne Wortart), damit ist der Vergleich im neuen Zweig sogar konsistenter als über die Schlüssel von `formsOf`. `index.formTables` enthält nur aktive Einträge (FormMatching.kt Z. 38), ein fehlender Eintrag ergibt über `.orEmpty()` eine leere Menge statt eines Absturzes. Szenarien nachvollzogen: Ziel Präsens -ar, `[[hablo]]`, `otherForms` `hablé, habla, hablar, rojo, Habla` ergibt `[habla]` (Indefinido, Infinitiv und fremdes Wort gestrichen, Dublette nach Normalisierung entfernt). Ziel Indefinido, gespeicherter Satz mit `hablamos` (Zelle in Präsens und Indefinido) bleibt in der erneuten Prüfung erhalten; fehlt die Zelle im Lexikon, wird sie gestrichen und der Satz angezeigt. Keine Nebenläufigkeit, kein Zustand, keine Ressourcen.
- K5: neuer Test `for a unit only cells of that unit count as further fitting forms`; der bisherige Test prüft jetzt die Wortleiter (`rojo`, `Rojo`, `roja`, `pequeña`, `rosa`), AiRecheckTest nutzt `hablamos` statt `hablo` (AiGapSentenceCheckTest.kt Z. 224-249, AiRecheckTest.kt Z. 31, 51, 56). Kein bestehender Test gelöscht; die alte Erwartung `hablé` bei Präsens ist durch die Entscheidung bewusst umgekehrt.
- K4: eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` im Worktree auf 0747a5e (Arbeitsbaum sauber): BUILD SUCCESSFUL, Exit-Code 0. `testDebugUnitTest` und `spotlessCheck` waren UP-TO-DATE, also mit identischen Eingaben bereits grün gelaufen; `lintDebug` lief neu.
- K8: 0747a5e ändert nur AiContentChecker.kt, zwei Testdateien, doc-12 I7.7 und die Task-Datei. `git log --oneline main..HEAD` zeigt nur die vier SG-77-Commits.
- K9: Notizen („Nach Review 2“) und Final Summary nennen die Entscheidung und die angepassten Tests; Status Done, Plan vorhanden.
- K11: 0747a5e enthält keine privaten Angaben oder Secrets; Autor mit GitHub-noreply-Adresse.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die Prüfung KI-generierter Inhalte nach doc-12 I7 liegt als reine Fachlogik in core.learner. Schemaprüfung der Antworten für Lückensätze und Geschichten (JSON mit kotlinx-serialization), Zerlegung in Wörter über das Sprachmodul ohne Zahlen und Eigennamen, Formabgleich mit festen Wendungen, längster Form, mehreren Lesarten, bekannten Einträgen und freigeschalteten Einheiten, Ergänzung der Einheitenliste um eindeutig erkannte Zellen. Lückensätze werden streng geprüft, mit Zielform für Wortleiter und Einheiten, gefilterten weiteren Formen, Gegenform bei Kontrast und Dubletten. Geschichten brauchen 95 % bekannte Wörter, höchstens 3 unbekannte mit Glossar und genug Zielwörter. Die erneute Prüfung vor der Anzeige unterscheidet löschen (Lexikon geändert) und überspringen (Lernstand). Prüfwerte aus I13 in AiContentRules, Ablehnungsgründe in AiRejectReason; Umsetzungsdetails in doc-12 I7.7. Kontrast ser/estar mit zwei Wörtern fällt nach I7.4 noch durch; die Lockerung hat der Entwickler entschieden, sie folgt mit SG-78. Weitere passende Formen bei Form- und Kongruenz-Einheiten nur aus Zellen der Ziel-Einheit (Entscheidung des Entwicklers).
<!-- SECTION:FINAL_SUMMARY:END -->
