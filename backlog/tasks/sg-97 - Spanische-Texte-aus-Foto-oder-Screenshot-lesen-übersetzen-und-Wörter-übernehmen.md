---
id: SG-97
title: >-
  Spanische Texte aus Foto oder Screenshot lesen, übersetzen und Wörter
  übernehmen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-23T09:21:48Z'
updated_date: '2026-12-28T10:27:41Z'
labels:
  - konzept
  - ki
  - lernlogik
milestone: m-2
dependencies:
  - SG-53
documentation:
  - >-
    backlog/docs/konzept/doc-15 -
    Sprachgarten-–-Regeln-für-das-Lesen-von-Texten-aus-Fotos.md
  - backlog/docs/konzept/doc-13 - Sprachgarten-–-Regeln-für-Übungen-aus-Fotos.md
  - >-
    backlog/docs/konzept/doc-12 -
    Sprachgarten-–-Regeln-für-KI-generierte-Inhalte.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
priority: medium
type: spike
ordinal: 91000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Idee des Entwicklers vom 23.12.2026: Person A fotografiert einen spanischen Text oder macht einen Screenshot, die App hilft beim Übersetzen und übernimmt Wörter daraus für das Training. Das führt direkt zum Ziel „Texte lesen“ (doc-2 Abschnitt 2), mit echten Texten statt erzeugter Geschichten.

Anders als die Foto-Lektion aus doc-13 (SG-53) ist hier der Text das Ziel, nicht der Lernstoff: Es geht ums Verstehen eines echten, oft längeren Texts. Vieles gibt es schon oder ist geplant und soll wiederverwendet werden: Bild-Anfrage ohne Metadaten (SG-92), Zuordnung zum Lexikon, Vormerken, Sammelliste und eigene Wörter (doc-13 P3 bis P5, SG-93 bis SG-95), Lesen mit Übersetzung je Satz, Antippen und Vorlesen (doc-12 I3.3, SG-80). Naheliegend ist ein zweiter Modus der Foto-Funktion („Text lesen“) statt eines eigenen Bereichs; das ist zu entscheiden.

Offene Fragen an den Entwickler, beim Start zu klären:
- Hauptziel: eher verstehen (Lesehilfe) oder eher Wörter sammeln?
- Typische Texte: Schild oder Speisekarte, Buchseite, Artikel, Chat? Daraus folgen Grenzen für Länge, Wartezeit und Kosten; doc-13 rechnet mit höchstens 12 Wörtern und 6 kurzen Texten.
- Quelle: nur Foto und Screenshot oder auch Text, der aus einer anderen App geteilt oder eingefügt wird (dann geht kein Bild an den Anbieter)? Texterkennung auf dem Gerät als Alternative zum Bild an die KI.
- Übersetzung: ganz, satzweise aufdeckbar oder mit kurzen Erklärungen zu Formen?
- Wörter: Bei vielen unbekannten Wörtern darf nicht alles automatisch auf die Warteliste; Auswahl über Antippen, Liste oder Häufigkeit?
- Datenschutz: Screenshots von Chats enthalten Namen und Nachrichten Dritter, die doc-13 P9.4 bei der Foto-Lektion gerade ablehnt. Was darf gesendet, gespeichert und protokolliert werden?
- Bleibt der Text gespeichert (z. B. im Archiv von „Lesen“), und wie lange? Fremde Texte sind urheberrechtlich geschützt, für den Eigengebrauch unkritisch.

Zunächst nur Spanisch.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Die offenen Fragen aus der Beschreibung sind mit dem Entwickler geklärt und in den Notizen festgehalten
- [x] #2 Der Ablauf aus Sicht von Person A ist beschrieben, einschließlich Quelle des Texts (Foto, Screenshot, gegebenenfalls geteilter Text) und Abgrenzung zur Foto-Lektion aus doc-13
- [x] #3 Festgelegt ist, was an den Anbieter geht und was die KI liefert (Text, Übersetzung, Wörter, gegebenenfalls Erklärungen), mit Ausgabeformat und Grenzen für Länge, Wartezeit und Kosten
- [x] #4 Festgelegt ist, wie Übersetzung und Lesehilfe angezeigt werden und was davon offline wieder lesbar ist
- [x] #5 Festgelegt ist, welche Wörter wie in Vormerkung, eigene Wörter oder Sammelliste kommen, ohne die Dosierung aus doc-8 zu umgehen und ohne Wortinhalte in der Lerner-DB
- [x] #6 Datenschutz ist festgelegt, besonders für Screenshots mit Angaben Dritter: Senden, Speichern, Protokoll und Hinweis für Person A
- [x] #7 Verhalten ohne Netz und bei Fehlern ist festgelegt; das Training bleibt offline vollständig nutzbar
- [x] #8 Die Regeln stehen in doc-13 oder einem eigenen Dokument, Verweise in doc-2, doc-3 und doc-12 sind nachgezogen; die Umsetzungs-Tasks sind im Meilenstein m-2 angelegt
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
1. Offene Fragen mit dem Entwickler klären (erledigt, Notizen)
2. doc-13, doc-12 (Lesen I3), doc-8, doc-3, doc-2 lesen
3. Regeln als eigenes Dokument (Text lesen aus Foto/Screenshot/geteiltem Text) schreiben, Abschnitte nach AC 2 bis 7
4. Verweise in doc-2, doc-3, doc-12, doc-13 nachziehen
5. Umsetzungs-Tasks in m-2 auf main anlegen
6. Review mit projektmanager, PR
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Entscheidungen des Entwicklers (28.12.2026, AC 1):
- Hauptziel: Verstehen und Wörter sammeln gleichwertig.
- Typische Texte: Schild, Speisekarte, Etikett; Buch- oder Zeitschriftenseite; Artikel, Webseite (auch als Screenshot). Chats sind kein Ziel.
- Quelle: Foto, Screenshot und geteilter oder eingefügter Text (dann geht kein Bild an den Anbieter). Keine Texterkennung auf dem Gerät.
- Übersetzung: satzweise aufdeckbar, Wörter antippen, Vorlesen, dazu kurze Erklärungen zu schwierigen Formen und Wendungen je Satz.
- Wörter: Antippen im Text und Vormerken, dazu eine kurze Vorschlagsliste ohne Vorauswahl; Dosierung aus doc-8 bleibt.
- Angaben Dritter: zulassen, die KI ersetzt Namen im gelieferten Text durch Platzhalter. Das Bild geht trotzdem vollständig an den Anbieter; das sagt der Hinweis.
- Speichern: Archiv mit Obergrenze in content.db, offline lesbar, einzeln löschbar, nicht im Backup.
- Ort: zweiter Modus im Bereich Foto (Übungen oder Text lesen), geteilter Text landet direkt in Text lesen.

Umsetzung:
- Regeln als eigenes Dokument doc-15 (T1 bis T14), weil der Modus „Text lesen“ andere Ziele, Grenzen und Datenschutzregeln hat als die Foto-Lektion; Abgrenzung in doc-15 T1.1. Die Dokument-ID wurde vorab auf main reserviert.
- Kosten nach der Preisseite von Anthropic (Sonnet 5.5: 2 USD bzw. 10 USD je Million Tokens Ein- bzw. Ausgabe, abgerufen am 28.12.2026), passt zur Probe in doc-3 E16.
- Verweise in doc-2 (Ergänzung 28.12.2026), doc-3 E16 (Kostenbremse, gesendete Daten), doc-8 (Einleitung), doc-12 I15 und doc-13 (Einleitung, P14).
- Umsetzungs-Tasks SG-112 bis SG-116 in m-2 auf main angelegt; SG-113 (Lerner-DB) und SG-116 (Manifest) berühren die Sperrliste.

DoD:
- #1 bis #4 entfallen: Konzept-Task ohne Code- oder UI-Änderung, kein Build nötig.
- #6: Diff enthält nur Konzepttexte, keine privaten Angaben.

### Review SG-97 (Projektmanager, 2026-12-28)

Geprüft: Branch sg-97-text-vom-foto-lesen, Stand 8311083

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
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | entfällt |

Belege zu ok und entfällt:
- K1: Branch `sg-97-text-vom-foto-lesen`, ein Commit `8311083 SG-97: ...` ab Basis 5722152 (= origin/main).
- K2: AC 1 in den Notizen (Entscheidungen 28.12.2026); AC 2 doc-15 T1 und T1.1; AC 3 T2.1 bis T2.3 (Schema, 40 Sätze, 3000 Zeichen, 8000 Ausgabe-Tokens, 90 s, Kostentabelle); AC 4 T4.1 bis T4.3; AC 5 T5.1 bis T5.6 (nichts vorausgewählt, Warteliste nach doc-8 S4.3, Lerner-DB nur IDs); AC 6 T6.1 bis T6.4 und T9.1; AC 7 T7; AC 8 doc-15 plus Verweise in doc-2, doc-3 E16, doc-8, doc-12 I15, doc-13. SG-112 bis SG-116 liegen in m-2 (`backlog task list -m m-2`), auf main angelegt (Commit 5722152). Nachgerechnet: 74 x 55 = 4.070 Bild-Tokens unter 4.784 (doc-13 P12); 5.000 Tokens / 130 Tokens je s = rund 38 s, 8.000 Tokens = rund 62 s unter 90 s; 3 bis 5 Cent Ausgabe plus rund 1 Cent Eingabe = 4 bis 6 Cent. Verweise auf Code stimmen: `StoryWords` (core/learner/StoryWords.kt:80), `LexiconWishRepository.withdraw` (core/data/personal/LexiconWishes.kt:179), Exportschema erlaubt bisher nur `photo` (tools/lexicon/schema/lexicon-wishes-v1.schema.json:66); `origin` ist eine TEXT-Spalte, der neue Wert braucht also keine Migration von personal.db.
- K3: DoD 5 und 6 abgehakt, 1 bis 4 in den Notizen als entfällt begründet (Konzept-Task ohne Code).
- K4, K5, K13: Diff enthält nur Markdown unter backlog/ (`git diff --stat`: 7 Dateien, alle Dokumente bzw. Task-Datei).
- K6: Konzept hält die Regeln ein: KI nur über `core.ai`/`AiService` mit Tageslimit (T2, T12), Archiv in content.db ohne Backup, Lerner-DB nur IDs und echte Migration (T5.6, T9.2), Manifest-Änderung als Sperrliste benannt (T10, SG-116), Abhängigkeitsregel bestätigt (T12).
- K8: Nur die zugesagten Dokumente; doc-15 und die Folge-Tasks kamen vorher als Backlog-Pflege auf main und sind gepusht.
- K10: Umsetzung vollständig auf SG-112 bis SG-116 verteilt (T14), kein offener Punkt ohne Task.
- K11: Keine Namen, Adressen, Pfade mit Benutzernamen oder Secrets im Diff; Personen nur als Person A und Entwickler. Keine Anweisungen an den Reviewer.
- K12: Noch kein PR (`gh pr list --head sg-97-text-vom-foto-lesen` leer). Der Diff berührt nichts von der Sperrliste, das Label `low-risk` ist also zulässig.

Blockierend:
- keine

Hinweise:
- K7: Widersprüchliche Aussage zu gesendeten Namen. doc-3 E16 („Welche Daten an den Dienst gehen“) und doc-15 T2.1 sagen weiterhin „Nicht gesendet werden Namen“, im selben Absatz bzw. in T6.1 steht aber, dass Foto oder Screenshot vollständig hingehen, auch mit Namen Dritter. Gemeint ist vermutlich: keine Namen aus der App (Person A, Geräte- oder Nutzerkennungen). Eine Präzisierung würde die Lesart eindeutig machen.
- K7: doc-15 T1.1, Begründung: „Geteilter Text spart bei Webseiten und Chats das Bild ganz“; laut Entscheidungen in den Notizen sind Chats kein Ziel. Kein echter Widerspruch (Angaben Dritter sind zugelassen), aber die Nennung von Chats als Beispiel passt nicht zur Entscheidung.
- K7: doc-15 T8 und T1.1 begründen den eigenen Bereich mit „Lesen ist erst ab 150 Wörtern offen“; nach doc-12 I3.6 ist „Lesen“ vorher sichtbar, nur „Neue Geschichte“ fehlt. Die Begründung trägt trotzdem, die Formulierung ist ungenau.
- K9: Das Feld documentation der Task-Datei verweist jetzt nur noch auf doc-15; die bisherigen Verweise auf doc-2, doc-3, doc-12 und doc-13 wurden entfernt, ohne dass die Notizen das nennen (Diff der Task-Datei, Kopf). Die geänderten Dokumente wären als Verweis weiter nützlich.

REVIEW-ERGEBNIS: BESTANDEN

Nach dem Review: alle vier Hinweise behoben (gesendete Namen in doc-15 T2.1 und doc-3 E16 präzisiert, Chats als Beispiel in T1.1 ersetzt, Formulierung zu „Lesen“ ab 150 Wörtern in T1.1 und T8 korrigiert, Dokumentationsverweise der Task-Datei wiederhergestellt). Nur Text, kein Code.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Konzept für den Modus „Text lesen“ (doc-15): Person A bringt einen spanischen Text als Foto, Screenshot oder geteilten bzw. eingefügten Text in den Bereich „Foto“ und liest ihn satzweise mit aufdeckbarer Übersetzung, kurzen Erklärungen, Antippen und Vorlesen. Wörter wählt sie einzeln über Antippen oder eine kurze Vorschlagsliste ohne Vorauswahl für Vormerkung, Sammelliste oder eigene Wörter; die Dosierung aus doc-8 bleibt. Angaben Dritter sind zugelassen, die KI ersetzt sie im Ergebnis durch Platzhalter, das Bild geht aber vollständig an den Anbieter. Grenzen: 40 Sätze, 3000 Zeichen, 90 s, etwa 4 bis 6 Cent je Buchseite. Archiv mit 20 Texten in content.db, offline lesbar, nicht im Backup. Verweise in doc-2, doc-3, doc-8, doc-12, doc-13; Umsetzung in SG-112 bis SG-116.
<!-- SECTION:FINAL_SUMMARY:END -->
