---
id: SG-47
title: >-
  Verb-Lückensätze des spanischen Startpakets auf Präsens und Infinitiv
  beschränken
status: Done
assignee:
  - '@claude'
created_date: '2026-12-17T06:27:24Z'
updated_date: '2026-12-17T09:19:46Z'
labels:
  - lexikon
  - lernlogik
milestone: m-1
dependencies: []
documentation:
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
  - >-
    backlog/docs/konzept/doc-7 -
    Sprachgarten-–-Austauschformat-für-Lexikon-Daten.md
  - tools/lexicon/enrichment/anweisung.md
  - tools/lexicon/README.md
priority: high
type: task
ordinal: 29600
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Rückmeldung aus der ersten Nutzung (SG-28): Der Lückensatz (Stufe 4, doc-4 R8) verlangt Konjugationen, die die App nie eingeführt hat. Eine Auswertung des Startpakets (17.12.2026) ergab für die 153 Verb-Lückensätze: rund 105 im Präsens, 15 im Infinitiv, 18 Partizipien im Perfekt (*he [[comido]]*), 12 im Indefinido (*hablé*, *vino*, *murió*), je ein Konditional (*debería*) und ein Imperativ (*siéntate*). Für einen Anfänger ist das Präsens die erste Zeitform; Perfekt, Indefinido und weitere sollen erst kommen, wenn die App sie als eigene Lerneinheiten einführt (Spike zur Konjugation, m-2).

Entscheidung des Entwicklers (17.12.2026): Die Verb-Lückensätze des Startpakets werden bereinigt, sodass die markierte Form nur Präsens Indikativ oder Infinitiv ist. Das gilt auch für Wendungen mit Verb (*tener que*). Weitere passende Formen (`otherForms`) in anderen Zeiten dürfen als akzeptierte Antworten bleiben, weil sie nicht verlangt werden.

Rahmen:
- Die Bereinigung erledigt Claude Code ohne API-Zugriff, wie beim Probepaket (doc-3 E15). Es entstehen keine API-Kosten.
- Die echten Lexikon-Daten liegen privat in `../Sprachgarten-lexikon/` (doc-6 Q5) und kommen nicht ins Repo. Ins Repo kommen nur die Regel in der Arbeitsanweisung und die Doku.
- Eintrags-IDs bleiben, geänderte Sätze ändern das Lernziel nicht (doc-7 F4 Regel 2). Der Lernstand bleibt erhalten.
- SG-28 testet das Update mit neuer Lexikon-Version; die bereinigte Version kann dafür dienen.
- Unabhängig davon zeigt SG-46 die Grundform als Hinweis im Lückensatz.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Im spanischen Lexikon der privaten Ablage ist jede markierte Verbform in Lückensätzen von Verben und Wendungen mit Verb Präsens Indikativ oder Infinitiv
- [x] #2 Ersetzte Sätze erfüllen die Satzregeln der Arbeitsanweisung (kurz, einfach, Lücke eindeutig aus der Übersetzung, es-ES), und jedes Verb hat weiterhin mindestens einen brauchbaren Lückensatz
- [x] #3 Eintrags-IDs sind unverändert, `enrich.py check` meldet keine Fehler, Warnungen sind einzeln angesehen
- [x] #4 Die Lexikon-Datei für die App ist mit erhöhter Lexikon-Version neu gebaut, und die Sicherung in Google Drive ist aktualisiert (SG-10.6)
- [x] #5 `tools/lexicon/enrichment/anweisung.md` schreibt für künftige Pakete vor, dass Verb-Lückensätze nur Präsens Indikativ oder Infinitiv markieren, bis Konjugation als eigene Lerneinheiten eingeführt ist
- [x] #6 Die Liste der geänderten Einträge (nur IDs und Zeitform vorher, keine Lexikon-Inhalte) steht in den Task-Notizen
- [x] #7 Die App mit dem neuen Lexikon ist im Emulator gestartet und zeigt einen bereinigten Lückensatz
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
1. Verb-Lückensätze in lexicon/es.json der privaten Ablage auswerten: markierte Formen außerhalb von Präsens Indikativ und Infinitiv finden (auch präsensgleiche Formen mit Vergangenheitskontext wie 'Ayer visitamos').
2. Betroffene Sätze ersetzen, nur das Feld examples, in es.json und gleich in den Paketdateien package-NNN.output.json (kein erneutes merge, weil es.json nach dem Merge Hinweise und Synonyme bekommen hat).
3. enrich.py check für alle Pakete, Warnungen einzeln ansehen; Schema- und Regelprüfung von es.json.
4. Lexikon-Datei mit erhöhter Version bauen, App im Emulator mit bereinigtem Lückensatz prüfen.
5. Sicherung erzeugen und nach Google Drive hochladen.
6. Regel in tools/lexicon/enrichment/anweisung.md ergänzen (ggf. pruefung.md), Liste der geänderten IDs mit Zeitform in die Notizen.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung (ohne API-Zugriff, keine Kosten):
- Auswertung lexicon/es.json der privaten Ablage: 153 Lückensätze von Verben und Wendungen. 32 markierte Formen waren weder Präsens Indikativ noch Infinitiv: 18 Partizipien, 12 Indefinido (davon zwei mit präsensgleicher Form und Vergangenheitsbezug im Satz), 1 Konditional, 1 Imperativ. Betroffen waren 28 Einträge.
- Alle 32 Sätze ersetzt, keiner gestrichen; jedes Verb hat weiterhin so viele Sätze wie vorher (mindestens einen). Geändert ist nur das Feld examples, in es.json und gleich in den Paketdateien package-NNN.output.json. Kein erneutes enrich.py merge, weil es.json nach dem Merge Hinweise und Synonyme bekommen hat, die ein Merge überschreiben würde.
- Wendungen mit Verb (tener que, hay que, me llamo) markierten schon Präsensformen, unverändert.
- haber: Der Satz mit markiertem Hilfsverb im Perfekt bleibt. Die markierte Form ist Präsens Indikativ von haber und zeigt die Hauptbedeutung (Hilfsverb); die Auswertung im Task zählte nur die Partizipien. In anweisung.md als erlaubt festgehalten.
- Zwei neue Sätze haben otherForms in anderen Zeiten (Konditional, Futur), wie im Task erlaubt.
- Prüfung: enrich.py check für alle sechs Pakete ok, keine Fehler. Neue Warnungen nur für Formen mit Stammwechsel (irregular form?), alle richtig; übrige Warnungen bestanden schon vorher. validate.check über es.json ohne Fehler. Vergleich mit dem Stand vorher: gleiche IDs in gleicher Reihenfolge, nur examples geändert.
- Lexikon-Datei mit build_db.py --version 3 gebaut (vorher 2), P2 gegen die vorige Datei bestanden. es: 299 Einträge, sv: 50.
- Sicherung: backup.py create, Archiv sprachgarten-lexikon-2026-12-17.zip nach Google Drive hochgeladen, gleiche Größe, nur für den Besitzer freigegeben.
- Regel in tools/lexicon/enrichment/anweisung.md als Satzregel 5 (folgende Regeln neu nummeriert, keine Verweise auf die Nummern), Hinweis zum Perfekt im Abschnitt Spanisch angepasst; Prüfpunkt in pruefung.md ergänzt.
- Die Beispieldateien tools/lexicon/examples/es.example.json und sv.example.json gehören zum Prompt der Batch-Anreicherung und zeigten selbst Vergangenheitsformen; je ein Satz durch einen im Präsens ersetzt. Testlexikon und App-Tests nutzen bewusst gebeugte Formen als Testdaten und bleiben unverändert.
- CHANGELOG.md unter Noch nicht ausgeliefert ergänzt.
- Aufgefallen, nicht im Umfang: Das schwedische Probepaket (sv package-001) markiert ebenfalls Vergangenheitsformen; Vorschlag für einen Folge-Task.

Prüfung: Tests der Lexikon-Werkzeuge (77) grün, assembleDebug, testDebugUnitTest, spotlessCheck und lint fehlerfrei. Emulator (Pixel_8_API_35, echtes Lexikon Version 3, Debug-Modus aus SG-44): Stufe 4 für perder zeigt den neuen Satz mit Lücke und Grundform, die Antwort im Präsens wird als richtig gewertet; Stufe 4 für morir zeigt den neuen Satz. Screenshots außerhalb des Repos.

Geänderte Einträge (ID, Satz, Zeitform vorher):

| ID | Satz | Zeitform vorher |
|---|---|---|
| es-000045 | 2 | indefinido |
| es-000046 | 1 | participio |
| es-000064 | 2 | participio |
| es-000065 | 2 | indefinido |
| es-000088 | 2 | participio |
| es-000098 | 2 | participio |
| es-000100 | 2 | participio |
| es-000103 | 1 | participio |
| es-000117 | 2 | indefinido |
| es-000123 | 1 | condicional |
| es-000126 | 2 | indefinido |
| es-000145 | 1 | participio |
| es-000172 | 2 | participio |
| es-000177 | 2 | imperativo |
| es-000200 | 2 | participio |
| es-000204 | 1 | indefinido |
| es-000204 | 2 | participio |
| es-000215 | 2 | participio |
| es-000219 | 1 | participio |
| es-000223 | 1 | participio |
| es-000223 | 2 | participio |
| es-000230 | 2 | participio |
| es-000246 | 1 | indefinido |
| es-000246 | 2 | indefinido |
| es-000249 | 1 | participio |
| es-000249 | 2 | participio |
| es-000250 | 2 | participio |
| es-000261 | 1 | indefinido |
| es-000267 | 2 | indefinido |
| es-000270 | 2 | indefinido |
| es-000273 | 1 | indefinido |
| es-000288 | 1 | indefinido |

### Review SG-47 (Projektmanager, 2026-12-17)

Geprüft: Branch sg-47-verb-lueckensaetze-praesens, Stand 8e90bd5

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | Hinweis |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt (noch kein PR; nicht low-risk, siehe Hinweise) |
| K13 Code-Qualität und Korrektheit (nur lokal) | entfällt |

Blockierend:
- keine

Hinweise:
- K4: Der Diff enthält keinen Programmcode und keine Build-Dateien (nur Markdown, CHANGELOG und die Beispiel-JSON unter tools/lexicon/examples). Die Beispieldateien prüft test_raw_list.ValidateTest.test_examples_are_valid. Eigener Lauf `python -m unittest discover -s tools/lexicon` scheiterte nur an der Umgebung (ModuleNotFoundError: jsonschema im System-Python); der Aufruf über die venv mit jsonschema blockiert der Bash-Wächter des Projektmanagers. Grundlage sind daher die Notizen (77 Tests grün) und später die CI im PR. Reiner Informations-Hinweis.
- K10: Die Notizen nennen offene Arbeit ohne Task-Verweis: „Das schwedische Probepaket (sv package-001) markiert ebenfalls Vergangenheitsformen; Vorschlag für einen Folge-Task.“ Folge-Task auf main anlegen oder im PR unter „Hinweise für das Review“ nennen.
- K12 (low-risk): Der PR kann nicht low-risk sein. Der Diff ändert `CHANGELOG.md` im Wurzelordner; erlaubt sind nach doc-5 K12 nur backlog/ (ohne config.yml und doc-5), `README.md` im Wurzelordner, app/src/main/ (ohne Manifest), app/src/test/, app/src/androidTest/ und tools/ (ohne requirements*.txt). Mit Label würde der Claude-Review blockieren. Die übrigen Dateien (Task-Datei, tools/lexicon/enrichment/*.md, tools/lexicon/examples/*.json) lägen in erlaubten Pfaden.

Belege und Prüfungen:
- K1: Branch sg-47-verb-lueckensaetze-praesens, ein Commit 8e90bd5 „SG-47: …“, keine fremden Commits (git log main..HEAD). Arbeitsbaum sauber (git status).
- K2: AC1 lesend in der privaten Ablage geprüft: alle markierten Formen in Lückensätzen von Einträgen mit pos verb und von Wendungen mit Verb (me llamo, tener que, hay que) in lexicon/es.json sind Präsens Indikativ oder Infinitiv; kein Partizip, Indefinido, Konditional oder Imperativ mehr. „Hoy [[he]] comido“ (haber, Präsens) ist in den Notizen begründet und in anweisung.md ausdrücklich erlaubt. AC2: Stichproben der ersetzten Sätze (z. B. es-000204, es-000223, es-000246, es-000249) kurz, einfach, es-ES, Übersetzung führt zur Form; jedes Verb hat weiterhin mindestens einen Satz. Die neuen Sätze stehen gleich in es.json und den Paketdateien (Stichprobe: gleiche Anzahl Treffer in es.json und package-001/005/006.output.json). AC4: app-assets/lexicon/lexicon.db vorhanden; Version 3 und Drive-Sicherung laut Notizen. AC5: anweisung.md Satzregel 5 und Ergänzung im Abschnitt Spanisch, Verweis auf den existierenden SG-48. AC6: Tabelle mit 32 Zeilen (ID, Satz, Zeitform), passt zu 32 Sätzen in 28 Einträgen. AC7: Emulator-Nachweis in den Notizen.
- K3: Alle DoD-Punkte abgehakt, Emulator-Prüfung beschrieben.
- K6: Keine App-Änderung; Doku auf Deutsch, Beispielsätze in Zielsprache.
- K7: Die Regel schränkt nur die Daten ein. doc-4 R8 (getippt wird die Form im Satz, otherForms akzeptiert) bleibt gültig; die Beispiele mit hablé in doc-4 sind Illustration der Regel und kein Widerspruch.
- K8: Beispieldateien, pruefung.md und CHANGELOG gehören direkt zur Regel und sind in den Notizen genannt.
- K9: Status Done, Assignee, Plan, Notizen mit Abweichungen (haber, kein erneutes merge), Final Summary vorhanden; Task-Datei im Diff.
- K11: Keine Namen, Pfade mit Benutzernamen oder Secrets im Diff und in der Commit-Nachricht. Die neuen Beispielsätze sind eigene Sätze ohne Fremddaten.
- K13: Kein Programmcode im Diff.

REVIEW-ERGEBNIS: BESTANDEN

Entscheidung des Entwicklers (17.12.2026): Die Sätze mit haber bleiben, die Stichprobe der neuen Sätze ist in Ordnung. Für das schwedische Probepaket gibt es keinen Folge-Task, weil Schwedisch in der App vollständig ausgeblendet ist.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die markierten Verbformen in den Lückensätzen des spanischen Startpakets sind jetzt nur Präsens Indikativ oder Infinitiv. 32 Sätze in 28 Einträgen ersetzt (Partizipien, Indefinido, Konditional, Imperativ), IDs unverändert, enrich.py check ohne Fehler. Lexikon-Datei Version 3 gebaut, Sicherung in Drive aktualisiert. Die Arbeitsanweisung (Satzregel 5), die Prüfanweisung und die Beispieldateien im Prompt schreiben die Regel für künftige Pakete vor. Im Emulator geprüft.
<!-- SECTION:FINAL_SUMMARY:END -->
