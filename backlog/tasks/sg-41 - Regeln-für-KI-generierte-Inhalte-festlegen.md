---
id: SG-41
title: Regeln für KI-generierte Inhalte festlegen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-05T19:39:43Z'
updated_date: '2026-12-21T19:56:44Z'
labels:
  - konzept
  - ki
  - lernlogik
milestone: m-2
dependencies:
  - SG-48
documentation:
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
priority: high
type: spike
ordinal: 47000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Key-Feature des Ausbaus nach dem MVP: Die App nutzt KI-generierte Inhalte, die zum aktuellen Lernstand passen und vor bzw. zu Beginn einer Sitzung erzeugt werden (Entscheidung des Entwicklers vom 05.12.2026, doc-2 Abschnitt 5). Das Muster dafür steht schon in doc-4 R14: Das LLM erzeugt die Übung zusammen mit den akzeptierten Antworten, die App speichert beides lokal und bewertet offline nach denselben Regeln (R6). Ohne Netz greift sie auf die Übungen aus dem Lexikon zurück.

Offene Fragen aus der Planung (05.12.2026), im Spike zu diskutieren:
- Inhaltsarten für den Anfang, z. B. Mini-Geschichten aus dem eigenen Wortschatz mit Antippen zum Nachschlagen, Lückensätze mit neuen Kontexten, kurze Dialoge.
- Zeitpunkt der Erzeugung: Erst beim Sitzungsstart bedeutet Wartezeit. Alternative: die nächste Sitzung im Hintergrund vorbereiten (nach Sitzungsende oder beim Öffnen der App), sodass die Inhalte zu Beginn bereitliegen und trotzdem zum aktuellen Lernstand passen.
- Offline-Garantie: KI-Inhalte ergänzen das Training, ersetzen die Lexikon-Übungen nie; das Training bleibt ohne Netz vollständig (CLAUDE.md).
- Qualität ohne zweite Prüfrunde: automatische Prüfung in der App (Zielwort enthalten, übrige Wörter bekannt, Schema gültig) und eine Möglichkeit, einen Inhalt zu melden.
- Einbau in Sitzungsplanung und Zeitbudget (doc-8) und Wirkung auf Lernstand und FSRS (doc-4).
- Was davon im Antwortprotokoll landet, damit sich die Regeln später nachjustieren lassen.

Anbindung, Anbieter, Kosten und Schlüsselverwaltung klärt SG-40 (E16); beide können parallel laufen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Die Inhaltsarten für den ersten Ausbau sind ausgewählt und je Art beschrieben (Ablauf, Eingabe, Bewertung)
- [x] #2 Festgelegt ist, wann Inhalte erzeugt werden (beim Sitzungsstart oder vorab im Hintergrund) und wie lange sie gültig bleiben
- [x] #3 Festgelegt ist, welche Daten aus Lexikon und Lernstand in die Erzeugung eingehen und welches Ausgabeformat das LLM liefert
- [x] #4 Die automatische Prüfung erzeugter Inhalte in der App und die Meldemöglichkeit für fehlerhafte Inhalte sind festgelegt
- [x] #5 Rückfall ohne Netz, bei Fehlern oder bei Zeitüberschreitung ist festgelegt; das Training bleibt offline vollständig nutzbar
- [x] #6 Einbau in Sitzungsplanung, Zeitbudget, Lernstand und Antwortprotokoll ist mit doc-4 und doc-8 abgestimmt
- [x] #7 Die Regeln stehen in einem neuen Konzeptdokument; die Umsetzungs-Tasks sind im Meilenstein m-2 angelegt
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
1. Ist-Stand sammeln: doc-2 (5, 8), doc-3 E16/E18, doc-4 R6/R12/R14, doc-8, doc-11 G6/G11/G12/G14; Code in core.session, core.learner und Lexikon-DB kurz sichten (was ein Erzeugungsauftrag an Daten bekommen kann).
2. Offene Fragen mit dem Entwickler entscheiden: Inhaltsarten, Zeitpunkt und Gültigkeit, Eingabedaten und Ausgabeformat, Prüfung in der App (auch: G12-Gegenprüfung zur Laufzeit im Sprachmodul?) und Melden, Rückfall, Einbau in Sitzung/Zeitbudget/Lernstand/FSRS, Antwortprotokoll.
3. Neues Konzeptdokument mit den Regeln schreiben; Verweise in doc-2, doc-3, doc-4, doc-8 und doc-11 nachziehen.
4. Umsetzungs-Tasks im Meilenstein m-2 auf main anlegen, Abhängigkeiten zu SG-74 und SG-53 setzen.
5. Abschluss, Review durch projektmanager, PR.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-17 (Entscheidung des Entwicklers): Abhängigkeit zu SG-48 ergänzt. KI-Inhalte aus dem eigenen Wortschatz dürfen nur Formen verwenden, die der Lernende schon kann. Dafür braucht es die Lerneinheiten für Konjugation aus SG-48; die Regeln für die Inhalte bauen darauf auf.

2026-12-18 (aus SG-54): Erzeugte Inhalte dürfen nur freigeschaltete Grammatik-Einheiten voraussetzen und werden mit deren IDs gekennzeichnet (doc-11 G6; Modell der Lerneinheiten in SG-48).

2026-12-18 (aus SG-48): Modell der Lerneinheiten in doc-11 G8-G18. Für KI-Inhalte gilt die Sichtbarkeitsregel (G11.2): erzeugte Sätze dürfen nur freigeschaltete Einheiten voraussetzen und tragen die Kennzeichnung units. Offen für SG-41: ob die Gegenprüfung der Kennzeichnung (G12, heute im Werkzeug unter tools/) für Inhalte zur Laufzeit auch im Sprachmodul der App laufen muss.

2026-12-21 Entscheidungen des Entwicklers (Abfrage in der Sitzung), festgehalten in doc-12:
- Inhaltsarten im ersten Ausbau: Mini-Geschichte, Verständnisfragen, KI-Lückensätze; Dialoge später (I1, I15).
- Die Mini-Geschichte steht in einem eigenen Bereich „Lesen“ außerhalb der Sitzung und entsteht nur auf Wunsch, nicht vorbereitet (I3.1). Die letzten 20 Geschichten bleiben erhalten (I3.5).
- Nur KI-Lückensätze ändern Lernstand und FSRS; Geschichte, Antippen und Fragen nur ins Protokoll (I1, I10).
- Lückensätze vorab im Hintergrund, die Sitzung wartet nie (I4.1); geprüfte Sätze bleiben als Satzvorrat (I2.4).
- Wortprüfung: Lückensatz streng, Geschichte mindestens 95 % bekannt, höchstens 3 Glossar-Wörter (I7.3).
- Grammatik zur Laufzeit: Formabgleich im Kern statt Übertragung von G12 (I7.3); beantwortet die offene Frage aus doc-11 G6.
- Melden verwirft den Inhalt und nimmt die Bewertung zurück, nur auf der Ergebnisanzeige direkt nach der Antwort (I8.1, I8.2).
- Ablage in einer dritten Room-DB als Zwischenspeicher (Inhalts-DB, nicht im Backup); Protokolle und Meldungen in der Lerner-DB (I11, I12). CLAUDE.md und doc-3 E5/E6/E7/E9 werden mit der Umsetzung angepasst (SG-78), wie bei E16.

Von mir als Startwerte gesetzt, ohne eigene Abfrage: Zahlen in I13 (z. B. 3 Anfragen im Hintergrund pro Tag, 10 Lerngegenstände mit je 2 Sätzen pro Anfrage, 6 KI-Sätze je Lerngegenstand, 400 Lemmata in der Anfrage), Lückenstufen (I2.1, Satzbau ausgenommen), Endstufe und Freischaltung bleiben beim Lexikon (I2.3), Eingabedaten (I5), Ausgabeformat (I6), Rückfall-Tabelle (I9), Protokollfelder (I11).

Umsetzungs-Tasks auf main angelegt (m-2): SG-77 Prüfung im Kern, SG-78 Inhalts-DB und Hintergrund-Erzeugung, SG-79 KI-Lückensätze mit Melden und Zurücknahme, SG-80 Bereich „Lesen“.
Verweise nachgezogen in doc-2 (5, 8), doc-3 E16, doc-4 R12/R14, doc-8 (Einleitung, S10), doc-11 G6/G11.1/G12.

DoD: #1–#4 entfallen, der Task ändert nur Dokumente und Backlog (kein Code, keine Oberfläche). #6 geprüft: keine Namen, Pfade oder Secrets im Diff.

### Review SG-41 (Projektmanager, 2026-12-21)

Geprüft: Branch sg-41-ki-inhalte-regeln, Stand e0346d3

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | entfällt |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | Hinweis |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt (noch kein PR) |
| K13 Code-Qualität und Korrektheit (nur lokal) | entfällt |

Blockierend:
- keine

Hinweise:
- K7: Die dritte Datenbank (doc-12 I12) widerspricht dem Wortlaut von doc-3 E7 („Zwei getrennte Room-Datenbanken“, Zeile 110), E9 und CLAUDE.md (Architekturregeln, „Zwei Room-Datenbanken“). Die Anpassung ist bewusst auf SG-78 vertagt (doc-12 I12 letzter Punkt, Notizen, SG-78 AC #6 auf main), deshalb nicht blockierend. Bis dahin beschreibt doc-3 einen Stand, den doc-12 schon überholt; ein Vorwärtsverweis in E7 auf doc-12 I12 wäre ein Satz. Der Entwickler entscheidet, ob die Vertagung wie bei E16 so bleibt.
- K7: doc-12 I2.3 und I7.4 ändern Regeln, die in doc-4 und doc-11 an ihrer eigenen Stelle unverändert stehen: doc-4 R2 „Stufe 4 ohne sichtbaren Satz“ (Zeile 52) und R8.1 (Zeile 187) gehen direkt zur Ersatzübung, doc-12 schiebt den KI-Satz davor; doc-4 R8.2 (Zeile 194) nennt als akzeptierte Antworten nur die „im Lexikon“ angegebenen weiteren Formen; doc-11 G11.4 (Zeile 404) und G9.2 (Zeile 292) entsprechend. doc-4 verweist nur in Kopfzeile, R12 und R14 auf doc-12, doc-11 nur in G6, G11.1 und G12. Kein Widerspruch im Sinne von B, weil doc-12 als Ergänzung gekennzeichnet und doc-4 im Branch angepasst ist, aber wer R2 oder R8 liest, sieht die neue Reihenfolge nicht. Vorschlag: je ein Halbsatz mit Verweis auf doc-12 I2.3 bzw. I7.4 in R2, R8.1, R8.2 und G11.4.
- K7: doc-12 I10 sagt „Sitzungsplanung unverändert, sessionRulesVersion bleibt“, nimmt aber zurückgenommene Antworten aus Trefferquote (doc-8 S4.1) und Zusammenfassung (S6) heraus. Das ändert die Eingangsgröße des Reglers; doc-8 S9 (Zeile 195) verlangt eine Erhöhung von sessionRulesVersion bei jeder Änderung. Außerdem steht die Ausnahme nur im neuen Einleitungsabsatz von doc-8, nicht in der Liste „Auswertbar ist jede Antwort außer“ in S4.1 (Zeilen 74 bis 78). Zu entscheiden: steigt sessionRulesVersion mit SG-79, und wird S4.1 ergänzt?
- K7: doc-3 E16 „Welche Daten an den Dienst gehen“ (Zeile 274) nennt spanische Lemmata und Formen, Lernstufen oder grobe Angaben zum Lernstand, Kennungen der Einheiten und die Arbeitsanweisung. doc-12 I5 sendet zusätzlich deutsche Hauptbedeutungen, Namen und Kurzregeln der Einheiten, vorhandene Sätze und die Titel der letzten Geschichten. Für den Datenschutz unkritisch (nur Lexikon-, Katalog- und erzeugte Inhalte, keine Lerner-DB), aber E16 und doc-12 I5 sind nicht deckungsgleich; ein Verweis in E16 auf doc-12 I5 als maßgebliche Liste würde das klären.
- K7: Kleinere Ungenauigkeiten in doc-12: I3.1 nennt „Übliche Dauer: 6–10 Sekunden (doc-3 E16)“, E16 hat 5,7 bzw. 6,4 s gemessen, die 10 s stehen dort nicht. I16 sagt „Alle bauen auf SG-74 auf“, nennt SG-77 aber im selben Abschnitt „ohne SG-74 umsetzbar“ (SG-77 auf main hängt nur von SG-41 ab). I2.3 beschreibt die Auswahl als zufällig und „nicht denselben Satz wie zuletzt“; für Einheiten gilt nach doc-11 G9.4 aber der Vorrang zuletzt falsch beantworteter Gegenstände und „nicht zweimal in einer Sitzung“. doc-2 Abschnitt 8 (Zeile 106) behält in der datierten Entscheidung „vor bzw. zu Beginn einer Sitzung erzeugt“, was für Geschichten nicht mehr gilt (Abschnitt 5 und die Folgen sind angepasst).
- K9: Die zwölf in der Sitzung abgefragten Entscheidungen (Inhaltsarten, eigener Bereich „Lesen“, nur Lückensätze ändern Lernstand und FSRS, vorab und nie warten, Wortprüfung, Formabgleich im Kern, Melden mit Verwerfen und Zurücknahme, Satzvorrat behalten, Melden nur auf dem Ergebnis, Geschichte nur auf Wunsch, letzte 20 behalten, dritte DB als Zwischenspeicher) sind in den Notizen und in doc-12 richtig wiedergegeben. Offen ist nur die Zuordnung „höchstens 3 Glossar-Wörter“ (Notizen, Punkt Wortprüfung; doc-12 I3.2, I7.3): Die festgehaltene Antwort lautet „Satz streng, Geschichte 95 %“ ohne Obergrenze. Stand die 3 nicht im Text der Option, gehört sie unter „Von mir als Startwerte gesetzt“. Plan-Schritt 4 nannte Abhängigkeiten zu SG-53; die Notizen sagen nicht, warum keine gesetzt wurden (SG-53 hängt schon von SG-41 ab, also unkritisch).

REVIEW-ERGEBNIS: BESTANDEN

Nach dem Review (21.12.2026): K7-Hinweise behoben (Vorwärtsverweise in doc-3 E7/E16, doc-4 R2/R8.1/R8.2, doc-11 G9.2/G11.4, doc-8 S4.1, doc-2 Abschnitt 8; doc-12 I2.3, I3.1, I10 mit sessionRulesVersion ab SG-79, I16). K9: Die Obergrenze von 3 Glossar-Wörtern stand im Text der gewählten Option („höchstens 3 andere“) und stammt damit vom Entwickler. Keine Abhängigkeit an SG-53 gesetzt, weil SG-53 schon von SG-41 abhängt.

2026-12-21 Entscheidung des Entwicklers nach Rückfrage: „Lesen“ schaltet sich erst ab 150 bekannten Wörtern und freigeschalteten Einheiten es.satz.aussage, es.nomen.genus-artikel, es.praes.ar, es.verb.ser frei; vorher nur Fortschrittsanzeige ohne Anfrage. Bis 300 bekannte Wörter 4–6 Sätze je Geschichte (doc-12 I3.6, I3.2, I13). SG-80 auf main ergänzt.

### Review SG-41 (Projektmanager, 2026-12-21)

Geprüft: Branch sg-41-ki-inhalte-regeln, Stand 32bb282 (zweites Review nach e0346d3)

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | entfällt |
| K5 Tests für Fachlogik | entfällt |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | Hinweis |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | Hinweis |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt (noch kein PR) |
| K13 Code-Qualität und Korrektheit (nur lokal) | entfällt |

Belege zu den ok-Punkten:
- Hinweise des ersten Reviews behoben (git diff e0346d3..32bb282): doc-3 E7 mit Vorwärtsverweis auf doc-12 I12 und SG-78, E16 nennt doc-12 I5 als maßgebliche Liste; doc-4 R2, R8.1, R8.2 und doc-11 G9.2, G11.4 verweisen auf doc-12 I2.3 bzw. I7.4; doc-8 S4.1 führt zurückgenommene Antworten in der Liste der nicht auswertbaren; doc-12 I10 erhöht sessionRulesVersion mit SG-79 (doc-8 S9); I3.1 Dauer an die Probe in E16 angeglichen; I16 nimmt SG-77 aus; I2.3 trennt Wörter (doc-4 R8.1) und Einheiten (doc-11 G9.4); doc-2 Abschnitt 8 ergänzt. K9: Herkunft der 3 Glossar-Wörter und fehlende SG-53-Abhängigkeit in der Notiz „Nach dem Review“ erklärt.
- I3.6 passt zu doc-11: Die vier Einheiten sind Nr. 1 bis 4 der Progression (doc-11 Zeilen 76 bis 79), es.verb.ser und es.praes.ar sind Grundvorrat (G10.3); G5 und die Anlaufphase in G13.3 existieren wie zitiert. Zu doc-8: bei newWordsPer10Min 5 bis 10 (S4.2) und 10 Minuten täglich sind 150 Einträge in drei bis vier Wochen plausibel, „kenne ich schon“ beschleunigt eher. Zu I7.3: „bekannt“ ist in I3.6 wie in den Begriffen definiert (im Training oder sitzt). Zu I3.1 und I9: der Satz „Vor der Freischaltung zeigt Lesen nur den Fortschritt“ ergänzt I3.1, im Rückfall ist nichts zu ändern. I13 enthält alle neuen Namen (storyMinKnownWords, storyShortMaxKnownWords, storyShortMinSentences, storyShortMaxSentences) mit Verweis. Die sprachspezifische Liste über lang.api hält die Abhängigkeitsregel ein (K6).
- SG-80 auf main (646def7) hat AC #6 und eine Notiz zu I3.6; der Commit liegt nur auf main, nicht im Branch (K8). Diff enthält nur backlog/docs/konzept und die Task-Datei; keine Namen, Pfade oder Secrets (git diff -G auf Benutzerpfade und Adressen ohne Treffer).

Blockierend:
- keine

Hinweise:
- K7: I3.6 widerspricht dem Wortlaut von I12 und I11 in doc-12 selbst. I3.6 (Zeile 109): „Die Freischaltung ist einmalig und wird in der Lerner-DB gespeichert“. I12 (Zeile 337): „Die Lerner-DB bekommt nur Protokolle und Meldungen (I11)“, I11 (Zeile 316): „Alles in der Lerner-DB, nur angehängt“. Ein dauerhafter Zustand „Lesen freigeschaltet“ ist weder Protokoll noch Meldung. Für SG-80 (Lerner-DB-Migration) sollte eindeutig sein, ob ein eigener Zustand gespeichert wird oder die Freischaltung aus einem Protokolleintrag folgt; ein Halbsatz in I12 (oder I11) genügt. Kleinere Unschärfen im selben Zug: (a) Grenze bei genau 300 Wörtern: I3.2 „weniger als 300“, I3.6 „Bis 300“, der Name storyShortMaxKnownWords legt eher „einschließlich“ nahe; (b) die neue Begründung von I3.6 (Zeile 112) steht direkt vor der alten Begründung zu I3.1 (Zeile 114, „Eine Geschichte auf Wunsch …“), die dadurch unter I3.6 gerutscht ist und wie dessen zweite Begründung wirkt; (c) I14 nennt bei lang.api nicht die Liste der Einheiten für die Freischaltung von „Lesen“.
- K9: Die Final Summary erwähnt die Freischaltung von „Lesen“ (I3.6) und die kürzeren Geschichten nicht; die Notizen tun es. Reine Information ohne Entscheidungsbedarf.

Zu K12 (low-risk): Nach den Pfaden wäre der PR zulässig (nur backlog/docs/konzept und backlog/tasks, weder backlog/config.yml noch doc-5, kein Code, keine Tests betroffen), und dieses Review bewertet K13. Solange der K7-Hinweis oben offen ist, darf der PR das Label nach doc-5 K12 nicht bekommen (Hinweis unter K7). Wird er behoben und bestätigt ein weiteres Review ohne K2/K7/K8-Hinweis, kann der PR low-risk sein.

REVIEW-ERGEBNIS: BESTANDEN

Nach dem zweiten Review: K7 behoben (Freischaltungszeitpunkt von „Lesen“ in I11 und I12 genannt, Grenze bei 300 als storyFullMinKnownWords eindeutig, Begründung zu I3.1–I3.5 benannt, I14 um die Einheitenliste ergänzt); K9: Abschlusszusammenfassung um I3.6 ergänzt.

### Review SG-41 (Projektmanager, 2026-12-21)

Geprüft: Branch sg-41-ki-inhalte-regeln, Stand 59b3378 (drittes Review nach 32bb282)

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
| K9 Task-Dokumentation | Hinweis |
| K10 Folge-Tasks | Hinweis |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt (noch kein PR) |
| K13 Code-Qualität und Korrektheit (nur lokal) | entfällt |

Belege zu den ok-Punkten:
- Hinweise des zweiten Reviews behoben (git diff 32bb282..59b3378, nur doc-12 und die Task-Datei): I11 (Zeile 316) nennt den Zeitpunkt der Freischaltung von „Lesen“ als einzigen Zustand außerhalb der Protokolle, I12 (Zeile 337) nimmt ihn in die Liste der Lerner-DB auf; damit passt I3.6 (Zeile 109) zu I11 und I12. (a) Grenze bei 300: I3.2 „weniger als 300“, I3.6 jetzt „Unter 300“ (Zeile 110), I13 `storyFullMinKnownWords` 300 „ab hier 6 bis 10 Sätze“; der alte Name kommt in doc-12 nicht mehr vor (Grep ohne Treffer außer in den älteren Review-Notizen). (b) Zweite Begründung heißt „Begründung zum Bereich Lesen (I3.1–I3.5)“ (Zeile 114). (c) I14 nennt bei lang.api die Einheitenliste für die Freischaltung. K9: Final Summary um I3.6 ergänzt.
- Branch enthält nur die drei SG-41-Commits (git log main..HEAD); Diff gegen main nur backlog/docs/konzept (doc-2, doc-3, doc-4, doc-8, doc-11, doc-12) und die Task-Datei. Status Done, Assignee, Plan, Notizen, Final Summary vorhanden; DoD #1–#4 in den Notizen als entfällt begründet. Kein Programmcode, daher K4, K5, K13 entfällt. Keine Namen, Pfade oder Secrets im neuen Diff.

Blockierend:
- keine

Hinweise:
- K9: Zwei Kurzfassungen nennen den neuen Zustand in der Lerner-DB nicht: I14 Zeile `core.data` („Protokolle und Meldungen in der Lerner-DB (I11)“, doc-12 Zeile 382) und der letzte Punkt der Final Summary („Protokolle und Meldungen in der Lerner-DB“). Kein Widerspruch, weil beide nicht „nur“ sagen und I11/I12 maßgeblich sind. Reine Information ohne Entscheidungsbedarf.
- K10: SG-80 AC #6 auf main (646def7) sagt „bis 300 bekannte Wörter sind Geschichten kürzer“, doc-12 jetzt „unter 300“. Die AC verweist auf I3.2 als Quelle, die Grenze ist dort eindeutig; der Wortlaut lässt sich beim Start von SG-80 angleichen. Liegt außerhalb dieses Diffs, reine Information.

Zu K12 (low-risk): Der PR kann nach doc-5 K12 low-risk sein. Pfade: nur backlog/docs/konzept und backlog/tasks, weder backlog/config.yml noch doc-5. Kein Code unter app/ oder tools/, keine Tests gelöscht oder gelockert. Dieses Review bewertet K13 (entfällt), ist BESTANDEN, nennt keinen Hinweis unter K2, K7 oder K8 und keinen mit Entscheidungsbedarf. Bedingung: Nach diesem Stand (59b3378) kommt nur noch der Commit mit diesem Review in der Task-Datei dazu, keine Änderung unter app, tools oder .claude und keine Datei außerhalb der erlaubten Pfade.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Regeln für KI-generierte Inhalte in neuem doc-12 festgelegt (Entscheidungen des Entwicklers vom 21.12.2026):
- Erster Ausbau: KI-Lückensätze in der Sitzung (weitere Satzquelle auf den Lückenstufen von Wörtern und Einheiten, bewertet offline nach doc-4/doc-11) und Mini-Geschichten mit Antippen, Übersetzung, Vorlesen und Verständnisfragen in einem eigenen Bereich „Lesen“ ohne Wirkung auf den Lernstand.
- Lückensätze entstehen vorab im Hintergrund und bleiben als Satzvorrat; Geschichten entstehen auf Wunsch, die letzten 20 bleiben erhalten.
- „Lesen“ schaltet sich ab 150 bekannten Wörtern und den Einheiten für einfache Sätze im Präsens frei; unter 300 bekannten Wörtern sind Geschichten kürzer (I3.6).
- Prüfung in der App durch einen sprachunabhängigen Formabgleich gegen die Formtabellen der Lexikon-DB (beantwortet doc-11 G6), Lückensatz streng, Geschichte mit 95 % bekannten Wörtern.
- Melden auf der Ergebnisanzeige nimmt die Bewertung zurück; Rückfall auf das Lexikon bei jedem Fehler, das Training bleibt offline vollständig.
- Ablage in einer dritten DB als Zwischenspeicher, Protokolle und Meldungen in der Lerner-DB.
- Verweise in doc-2, doc-3, doc-4, doc-8, doc-11 nachgezogen; Umsetzung in SG-77 bis SG-80 (m-2).
<!-- SECTION:FINAL_SUMMARY:END -->
