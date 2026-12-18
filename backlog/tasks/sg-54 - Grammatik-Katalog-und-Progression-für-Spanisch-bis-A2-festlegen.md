---
id: SG-54
title: Grammatik-Katalog und Progression für Spanisch bis A2 festlegen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-17T10:45:02Z'
updated_date: '2026-12-18T06:26:12Z'
labels:
  - konzept
  - lernlogik
milestone: m-2
dependencies: []
documentation:
  - backlog/docs/konzept/doc-1 - Sprachgarten-–-Konzeptentwurf.md
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-6 - Sprachgarten-–-Datenquellen-für-das-Lexikon.md
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
  - >-
    backlog/docs/konzept/doc-11 -
    Sprachgarten-–-Grammatik-Katalog-und-Progression.md
priority: high
type: spike
ordinal: 45000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Bisher lernt die App nur Wörter. Beim Sprachenlernen gibt es aber übergeordnete Konzepte wie Zeitformen, Verneinung, Fragen, Wortstellung oder Kongruenz. Ohne einen Katalog dieser Konzepte weiß die App nicht, welche Grammatik ein Satz voraussetzt, was der Lernende schon kann und was als Nächstes dran ist. Die erste Nutzung (SG-28) hat das gezeigt: Lückensätze verlangten Zeitformen, die nie eingeführt waren (Übergangslösung SG-47). doc-1 (Abschnitte 5, 8.6, 10) und doc-2 (Abschnitt 5) sehen Grammatik als eigene Wissenseinheiten und einen Grammatik-Katalog pro Sprachmodul vor. Dieser Spike legt den Katalog fest. SG-48 baut darauf das Modell der Lerneinheiten.

Vorläufige Entscheidungen des Entwicklers (17.12.2026):
- **Mischform:** Die App schlägt die nächste Einheit vor, führt sie mit einer kurzen Einführungskarte ein (Regel, Tabelle, Beispiele mit bekannten Wörtern) und übt sie danach. „Kenne ich schon“ führt zu einem kurzen Check. Ausführliche Grammatik-Erklärungen bleiben außerhalb der App.
- **Feiner Zuschnitt:** Eine Einheit ist ein klar abgegrenztes Muster, z. B. „Verneinung mit *no*“, „doppelte Verneinung *no … nada/nunca*“, „Indefinido regelmäßig“. Für Spanisch bis A2 sind etwa 30 bis 50 Einheiten zu erwarten.
- **Einführungskarten** entstehen vorab per LLM, werden vom Entwickler geprüft und mit der Lexikon-DB ausgeliefert (Muster doc-3 E15). Die Karten selbst sind nicht Teil dieses Spikes.
- **Alles neu einführen:** Auch Basis-Einheiten (z. B. Präsens regelmäßig, Aussagesatz) werden eingeführt, unabhängig vom vorhandenen Lernstand.

Mögliche Quellen und Kriterien, im Spike zu prüfen:
- Der GER selbst ist sprachneutral und listet keine Grammatik pro Niveau. Für Spanisch ist das Grammatikinventar des Plan Curricular des Instituto Cervantes (A1, A2) das naheliegende Rückgrat. Es ist urheberrechtlich geschützt, also nur als Orientierung nutzen und alles selbst formulieren. Die Lizenzfrage wird wie in doc-6 festgehalten.
- Lehrwerke für A1/A2 als Gegenprobe für Reihenfolge und Zuschnitt, ebenfalls nur als Orientierung.
- Datengestützte Priorisierung: welche Zeitformen und Strukturen in den Sätzen des eigenen Lexikons und in Texten in einfacher Sprache (doc-1 Abschnitt 7) häufig vorkommen.
- Lernziel von Person A (doc-2 Abschnitt 2): Alltag, später Zeitungstexte und Gespräche.
- Für Schwedisch gibt es vermutlich kein gleichwertiges Inventar; zu prüfen sind z. B. die Kurspläne für SFI. Für Schwedisch genügt hier eine Skizze, die zeigt, dass der Aufbau des Katalogs passt (doc-2 Abschnitt 7: Kern bleibt sprachunabhängig).

Datenschutz: Echte Lexikon-Daten bleiben privat (doc-6 Q5). Eine Auswertung ihrer Sätze kommt nur als Zahlen ins Repo, ohne Lexikon-Inhalte.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Der Katalog der Grammatik-Einheiten für Spanisch bis A2 ist festgelegt: je Einheit Name, Typ (Form, Satzbau oder Kongruenz), Niveau, vorausgesetzte Einheiten und ein Beispiel
- [x] #2 Die Reihenfolge der Einheiten (Progression) ist festgelegt und begründet mit Referenzinventar, Häufigkeit in den eigenen Daten und dem Lernziel von Person A
- [x] #3 Die Einheiten, die die heutigen Sätze des Startpakets voraussetzen (Basis-Einheiten), sind benannt
- [x] #4 Die genutzten Quellen und ihre Lizenzen sind geprüft und dokumentiert; keine geschützten Texte sind übernommen
- [x] #5 Das Ergebnis steht im neuen Konzeptdokument zur Grammatik, das SG-48 fortschreibt; doc-1 und doc-2 verweisen darauf
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [x] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
1. Quellen und Lizenzen prüfen (Websuche): Grammatikinventar A1/A2 des Plan Curricular des Instituto Cervantes als Rückgrat, einige A1/A2-Lehrwerke bzw. Lehrpläne als Gegenprobe für Reihenfolge und Zuschnitt. Dokumentation wie in doc-6 (Quelle, Lizenz, Art der Nutzung); nur Orientierung, alle Texte selbst formuliert.
2. Eigene Daten auswerten: einmaliges Skript im Scratchpad (nicht unter tools/) mit Regex-Heuristiken über die 415 Sätze des Startpakets (Verneinung, Fragen, ser/estar, gustar, Reflexiva, Objektpronomen, Zeitformen grob), Treffer von Hand nachgeprüft. Ins Repo nur Zahlen und Methode. Einschränkung festhalten: Wegen SG-47 sind Verbsätze nur im Präsens/Infinitiv; die Daten stützen v. a. die Basis-Einheiten, für die Reihenfolge der Zeitformen zählen Referenzinventar und veröffentlichte Häufigkeitsangaben.
3. Katalog entwerfen (ca. 30–50 Einheiten): ID, Name, Typ (Form/Satzbau/Kongruenz), Niveau, vorausgesetzte Einheiten, eigenes Beispiel. Progression mit Begründung (Referenz, Häufigkeit, Lernziel Person A). Basis-Einheiten des Startpakets benennen.
4. Zwischenstand: Katalogentwurf (Einheiten und Reihenfolge) dem Entwickler als Tabelle vorlegen, bevor doc-11 ausformuliert wird.
5. Neues Konzeptdokument doc-11 "Grammatik" (SG-48 schreibt es fort); Verweise in doc-1 (Abschnitte 5, 8.6) und doc-2 (Abschnitt 5).
6. Abschluss: Build-/Emulator-DoD entfällt (nur Dokumente), Review durch projektmanager, PR; low-risk nur nach inhaltlicher Abnahme des Katalogs durch den Entwickler.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-18 (Entscheidung des Entwicklers beim Start): Schwedisch bleibt ab jetzt außen vor. AC #5 (Skizze für Schwedisch) ist gestrichen; der Katalog behandelt nur Spanisch.

2026-12-18 Zwischenstand:
- Quellen: PCIC-Grammatikinventar A1-A2 (cvc.cervantes.es, "Reservados todos los derechos", nur Orientierung; A1 und A2 sind dort gemeinsam ausgewiesen). Gegenprobe: A1-Programm eines Universitäts-Sprachenzentrums auf Basis von "Aula Internacional Plus 1" (Reihenfolge: hay/estar, unregelmäßiges Präsens, pronominale Verben, OD-Pronomen, Perfecto, poder/saber + Inf.). Eine Studie zur Häufigkeit der Zeitformen (Troya Déniz 2007) war nicht abrufbar; es werden keine Zahlen daraus verwendet.
- Auswertung: einmaliges Skript im Scratchpad (Regex + Verblexikon), alle 415 Sätze des Startpakets, Treffer von Hand nachgeprüft. 42 Einheiten kommen vor; 7 Sätze setzen Perfecto, Indefinido oder Imperativ voraus. Abdeckung entlang der Progression: 10 Einheiten -> 29 %, 20 -> 71 %, 31 -> 92 %.
- Nächster Schritt: Katalogentwurf dem Entwickler vorlegen.

2026-12-18 Abstimmung und Abschluss:
- Der Entwickler hat den Katalogentwurf (50 Einheiten, Zuschnitt, Reihenfolge der Zeitformen in A2) und den Umgang mit festen Wendungen (offene Frage für SG-48) bestätigt.
- doc-11 "Grammatik-Katalog und Progression" angelegt: G1 Aufbau einer Einheit (ID-Schema, Typen), G2 Quellen und Lizenzen, G3 Katalog, G4 Progression, G5 Auswertung des Startpakets und Basis-Einheiten (nur Zahlen, keine Lexikon-Inhalte), G6 Folgen, G7 offene Fragen für SG-48. Beispielsätze selbst formuliert und automatisch gegen die Lexikon-Sätze abgeglichen (keine Übernahme).
- Verweise auf doc-11 in doc-1 (Abschnitte 5, 8.6, 10) und doc-2 (Abschnitt 5).
- Folgearbeit aus doc-11 G6/G7 als Notiz in SG-48 und SG-41 auf main vermerkt.
- DoD #1-#4 entfallen: reine Dokumentation, kein App-Code, keine UI. DoD #6 geprüft: Diff ohne private Informationen; Lexikon-Daten nur als Zahlen.

### Review SG-54 (Projektmanager, 2026-12-18)

Geprüft: Branch sg-54-grammatik-katalog, Stand 03424c7

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | entfällt |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | Hinweis |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | entfällt |

Blockierend:
- keine

Hinweise:
- K7: doc-2 ist nach der Änderung in sich widersprüchlich. Zeile 74 steht in der Liste „Danach, Reihenfolge noch offen“ und sagt, Grammatik sei „vorgezogen als erster Teil von m-2, vor den KI-Inhalten (SG-48)“. Zeile 65 („Als Erstes nach dem MVP (Abschnitt 8, Meilenstein m-2): KI-generierte Inhalte“) und Abschnitt 8 (Zeile 106, „Der erste Ausbau und das Key-Feature sind KI-generierte Inhalte“) sagen weiter das Gegenteil. Die Entscheidung selbst ist belegt (SG-48, Entscheidungen vom 17.12.2026, „Reihenfolge“). Sie steht in doc-2 aber nur mehrdeutig. Entscheidungsbedarf: in diesem Branch den Eintrag in die Liste „Als Erstes“ verschieben und Abschnitt 8 ergänzen, oder bewusst SG-48 überlassen und dort vermerken. (doc-2 Zeilen 65, 69, 74, 106)
- K2: AC #1 verlangt je Einheit ein Beispiel, das nach doc-11 G1 „das Muster zeigt“. Bei #28 `es.neg.doppelt` („Doppelte Verneinung: no … nada/nadie/nunca/ni“) zeigt das Beispiel *Nunca bebo café.* die vorangestellte Form ohne *no*, also gerade keine doppelte Verneinung. Vorschlag: z. B. *No bebo nunca café.* oder beide Varianten. Kleine Korrektur, aber nach doc-5 K12 ein K2-Hinweis. (doc-11 G3, Zeile #28)
- K7 (Information, ohne Entscheidungsbedarf): doc-11 G4 Punkt 2 sagt, Stammwechsel e → ie und die unregelmäßige yo-Form stünden „in der ersten Hälfte von A1“. Mit #17 und #18 von 33 A1-Einheiten liegen sie knapp hinter der Mitte. Die Aussage „deutlich vor *usted* (#26) und doppelter Verneinung (#28)“ stimmt. (doc-11 G4)
- K9 (Information, ohne Entscheidungsbedarf): Die erste Notiz nennt „AC #5 (Skizze für Schwedisch) ist gestrichen“. Im heutigen Stand ist AC #5 aber das Kriterium zu doc-11 und den Verweisen, abgehakt. Die Nummer bezieht sich auf die alte Zählung vor dem Streichen. Die Final Summary sagt richtig „AC entfernt“. (Task-Datei, Implementation Notes, erster Absatz)
- K12: Es gibt noch keinen PR (`gh pr list --head sg-54-grammatik-katalog` ohne Ausgabe), daher entfällt. Zum geplanten Label `low-risk`: Die Pfade sind erlaubt (nur `backlog/docs/konzept/` und `backlog/tasks/`, weder `backlog/config.yml` noch doc-5). Die Hinweise unter K7 (doc-2) und K2 (Beispiel #28) haben aber Entscheidungsbedarf. Mit diesem Stand ist der PR nach doc-5 K12 nicht `low-risk`. Erst wenn beide behoben sind und ein erneutes lokales Review ohne solche Hinweise vorliegt, ist das Label möglich.

Belege zu den übrigen Kriterien:
- K1: Branch `sg-54-grammatik-katalog`, ein Commit `03424c7 SG-54: Grammatik-Katalog und Progression für Spanisch bis A2 festlegen`.
- K2: AC #1 bis #5 abgehakt. Geprüft: 50 Einheiten, 33 A1 (#1–#33), 17 A2 (#34–#50), alle mit ID, Name, Typ, Niveau, Voraussetzungen und Beispiel. Alle Voraussetzungen zeigen auf kleinere Nummern, der Graph ist also zyklenfrei. Die Progression ist in G4 mit Referenzinventar, eigener Auswertung und Lernziel von Person A begründet (AC #2). Die 42 Basis-Einheiten in G5 sind benannt (23 Einzelzeilen plus 19 in Sammelzeilen ergeben 42), die 8 Einheiten ohne Sätze ergänzen sich mit ihnen zu 50. Die Prozentwerte passen zu 415 Sätzen (AC #3). Quellen und Lizenzen stehen in G2, nur zur Orientierung genutzt, keine Übernahme erkennbar (AC #4). doc-11 ist angelegt, doc-1 (Abschnitte 5, 8.6, 10) und doc-2 (Abschnitt 5) verweisen darauf (AC #5). Die übrigen 49 Beispielsätze sind grammatisch korrekt und zeigen ihr Muster.
- K3: DoD #5 und #6 abgehakt. DoD #1–#4 sind in den Notizen als entfällt begründet (reine Dokumentation).
- K4, K5, K13: Der Diff enthält nur Markdown unter `backlog/` (`git diff 29ca5ad..HEAD --stat`: doc-1, doc-11 neu, doc-2, Task-Datei). Kein Code, keine Build-Dateien, keine Hooks, kein `tools/lexicon/`.
- K6: Dokumente auf Deutsch. Keine Architekturregel berührt.
- K8: Nur Katalog-Dokument, Verweise und Task-Datei. Der Zusatz in doc-2 zur Reihenfolge ist klein und gehört zum Thema (siehe aber K7). Keine fremden Commits (`git log --oneline 29ca5ad..HEAD` zeigt nur 03424c7). Der main-Commit e4a3555 liegt nach dem Abzweigpunkt und ist nicht im Branch.
- K9: Status Done, Assignee @claude, Plan, Notizen mit Abstimmung und Abweichungen, Final Summary vorhanden. Die Task-Datei ist im Diff. `git status` ist sauber.
- K10: Die Folgearbeit aus doc-11 G6/G7 ist als Notiz in SG-48 und SG-41 auf main vermerkt (Commit e4a3555, ändert nur diese zwei Task-Dateien). Kein AC ist ohne Folge-Task verschoben.
- K11: Keine Klarnamen, Adressen oder Pfade mit Benutzernamen. Commit-Autor nutzt die GitHub-noreply-Adresse. Lexikon-Daten erscheinen nur als Zahlen, die Beispielsätze sind laut Notiz selbst formuliert und gegen die Lexikon-Sätze abgeglichen. Die Gegenprobe-Quelle ist ohne Namen der Einrichtung genannt. Ortsnamen in Beispielen (Bilbao, Granada, Roma) und der Name Pedro sind fiktive Beispielinhalte. Kein Text mit Anweisungen an den Reviewer.

REVIEW-ERGEBNIS: BESTANDEN

2026-12-18 Nach dem Review: doc-2 Abschnitt 5 nennt die Grammatik jetzt als ersten Punkt von m-2 vor den KI-Inhalten, Abschnitt 8 hat eine Ergänzung zur Entscheidung vom 17.12.2026 (SG-48); Beispiel zu #28 es.neg.doppelt korrigiert (No bebo nunca café); Formulierung in G4 zur Lage von e→ie und yo-Form präzisiert. Klarstellung zur ersten Notiz: Gestrichen wurde das damalige AC #5 (Skizze für Schwedisch); das heutige AC #5 ist das frühere AC #6.

### Review SG-54 (Projektmanager, 2026-12-18, zweite Prüfung)

Geprüft: Branch sg-54-grammatik-katalog, Stand 911e485

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | entfällt |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | entfällt |

Blockierend:
- keine

Hinweise:
- K7 (Information, ohne Entscheidungsbedarf): Überschrift und erster Satz von doc-2 Abschnitt 8 („KI-Inhalte zuerst“, „Der erste Ausbau und das Key-Feature sind KI-generierte Inhalte“) sind unverändert. Die neue datierte Ergänzung am Ende des Abschnitts stellt die geänderte Reihenfolge klar, und Abschnitt 5 nennt sie eindeutig. Das entspricht dem Muster des Dokuments, frühere Entscheidungen mit datierten Ergänzungen fortzuschreiben (vgl. Abschnitt 7). Kein Widerspruch mehr. (doc-2 Zeilen 65-68, 104-106, 117)
- K12 (Information): Es gibt noch keinen PR (`gh pr list --head sg-54-grammatik-katalog` ohne Ausgabe), daher entfällt. Zum geplanten Label `low-risk`: Der Diff ändert nur `backlog/docs/konzept/` (doc-1, doc-2, doc-11 neu) und `backlog/tasks/` (SG-54), weder `backlog/config.yml` noch doc-5. Kein Code, keine Tests gelöscht. Es gibt keine Hinweise unter K2, K7 oder K8 und keine anderen Hinweise mit Entscheidungsbedarf. Dieses lokale Review bewertet K13 (entfällt, kein Programmcode); `git log --oneline 911e485..HEAD -- app tools .claude` ist leer, da HEAD = 911e485. Nach doc-5 K12 steht dem Label mit diesem Stand nichts entgegen. Der Plan (Schritt 6) knüpft das Label zusätzlich an die inhaltliche Abnahme des Katalogs durch den Entwickler; laut Notiz „Abstimmung und Abschluss“ hat er den Katalogentwurf bestätigt.

Belege zu den übrigen Kriterien:
- Erledigte Hinweise aus dem ersten Review (Stand 03424c7), geprüft in `git show 911e485`:
  - K7 doc-2: Abschnitt 5 nennt die Grammatik jetzt als ersten Punkt der Liste „Als Erstes nach dem MVP …, in dieser Reihenfolge“ vor den KI-Inhalten; der alte Eintrag unter „Danach, Reihenfolge noch offen“ ist entfernt. Abschnitt 8 hat eine datierte Ergänzung mit Begründung (Rückmeldung aus SG-28). Die Entscheidung ist in SG-48 belegt (Beschreibung, Punkt „Reihenfolge“: „Dieser Spike kommt vor den KI-Inhalten (SG-41) als erster Teil von m-2, direkt nach SG-54“).
  - K2 #28 `es.neg.doppelt`: Beispiel jetzt *No bebo nunca café.*, zeigt die doppelte Verneinung. Der Name nennt zusätzlich die Variante *nunca* vor dem Verb ohne *no*; das ist sprachlich richtig und passt zum Zuschnitt. (doc-11 Zeile 101)
  - K7 G4: Possessiva (#9) „im ersten Drittel von A1“ (33 A1-Einheiten, Drittel bis #11) und e → ie (#17) sowie yo-Form (#18) „um die Mitte von A1“ stimmen jetzt mit G3 überein. (doc-11 Zeile 139)
  - K9: Die Notiz „Nach dem Review“ stellt klar, dass das damalige AC #5 (Schwedisch) gestrichen wurde und das heutige AC #5 das frühere AC #6 ist.
- K1: Branch `sg-54-grammatik-katalog`; Commits `03424c7 SG-54: Grammatik-Katalog und Progression für Spanisch bis A2 festlegen` und `911e485 SG-54: Review-Hinweise beheben`.
- K2: AC #1 bis #5 abgehakt und erfüllt (Belege wie im ersten Review; 50 Einheiten mit allen Feldern, Voraussetzungen nur auf kleinere Nummern, Progression in G4 dreifach begründet, 42 Basis-Einheiten in G5, Quellen und Lizenzen in G2, Verweise in doc-1 und doc-2).
- K3: DoD #5 und #6 abgehakt, #1 bis #4 in den Notizen als entfällt begründet (reine Dokumentation).
- K4, K5, K13: `git diff 29ca5ad..HEAD --stat` zeigt nur vier Markdown-Dateien unter `backlog/`. Kein Code, keine Build-Dateien, keine Hooks, kein `tools/lexicon/`.
- K6: Dokumente auf Deutsch, keine Architekturregel berührt.
- K8: Der zweite Commit ändert nur doc-2, doc-11 und die Task-Datei, jeweils zu den Review-Hinweisen. Keine fremden Commits (`git log --oneline 29ca5ad..HEAD`).
- K9: Status Done, Assignee @claude, Plan, Notizen mit Abweichungen und Nachbesserung, Final Summary vorhanden. Task-Datei im Diff, `git status` sauber.
- K10: Folgearbeit aus doc-11 G6/G7 laut Notiz in SG-48 und SG-41 auf main vermerkt; kein AC verschoben.
- K11: Keine Klarnamen, Adressen, Pfade mit Benutzernamen oder Secrets. Commit-Autor mit GitHub-noreply-Adresse. Lexikon-Daten nur als Zahlen. Kein Text mit Anweisungen an den Reviewer.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Grammatik-Katalog für Spanisch bis A2 in neuem doc-11 festgelegt: 50 Einheiten (33 A1, 17 A2) mit stabiler ID, Typ (Form/Satzbau/Kongruenz), Niveau, Voraussetzungen und selbst formuliertem Beispiel. Progression begründet mit dem PCIC-Grammatikinventar (nur Orientierung, alle Rechte vorbehalten), einem A1-Lehrplan als Gegenprobe, der Häufigkeit in den 415 Sätzen des Startpakets und dem Lernziel von Person A (Perfecto Ende A1, Indefinido vor Imperfecto, Imperativ zuletzt). 42 Einheiten sind Basis-Einheiten des Startpakets; 8 Einheiten haben dort keine Sätze. Abdeckungskurve zeigt Kaltstart-Problem (10 Einheiten -> 29 % der Sätze nutzbar). Offene Fragen für SG-48 in G7 (Kaltstart, feste Wendungen, Sätze je Einheit, automatische Gegenprüfung). Schwedisch auf Entscheidung des Entwicklers gestrichen (AC entfernt). doc-1 und doc-2 verweisen auf doc-11.
<!-- SECTION:FINAL_SUMMARY:END -->
