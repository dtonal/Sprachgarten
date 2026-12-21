---
id: SG-40
title: Anbindung von KI-Diensten in der App entscheiden (E16)
status: Done
assignee:
  - '@claude'
created_date: '2026-12-05T19:39:26Z'
updated_date: '2026-12-21T18:26:12Z'
labels:
  - konzept
  - ki
milestone: m-2
dependencies: []
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: high
type: spike
ordinal: 46000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Der erste Ausbau nach dem MVP sind KI-generierte Inhalte, die zum Lernstand passen und vor bzw. zu Beginn einer Sitzung erzeugt werden (Entscheidung des Entwicklers vom 05.12.2026, doc-2 Abschnitt 5). Damit braucht die App erstmals Netz und Zugang zu einem KI-Dienst. doc-3 E16 hat diese Entscheidung bewusst bis hierher vertagt und nennt drei Wege: API-Key direkt in der App, schlanker Weiterleitungsdienst, eigenes Backend.

Vorüberlegung aus der Planung (05.12.2026), im Spike zu diskutieren:
- Ein Key in der App landet in jedem Build unter app/build/ im Projektordner und wäre damit für Claude Code lesbar (Konflikt mit CLAUDE.md, Abschnitt Secrets). Er ließe sich außerdem aus der APK auslesen; bei Geräteverlust müsste er widerrufen und die APK neu verteilt werden.
- Ein Weiterleitungsdienst hält den Key außerhalb von App und Projektordner, die App bekommt nur ein schwaches Geräte-Token, und der Dienst kann ein Limit pro Tag und Gerät setzen. Vorläufige Empfehlung, noch nicht entschieden.

Die Regeln für die Inhalte selbst (Inhaltsarten, Zeitpunkt, Validierung, Rückfall) klärt SG-41. Beide beeinflussen sich (z. B. Kosten pro Sitzung) und können parallel laufen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Der Weg zum KI-Dienst ist entschieden (Key in der App, Weiterleitungsdienst oder Backend), mit Begründung und Abwägung der Secret-Regeln aus der CLAUDE.md
- [x] #2 Anbieter und Modell sind gewählt; die Kosten pro Sitzung sind mit einer kleinen Probe geschätzt und eine Kostenbremse ist festgelegt (Ausgabenlimit, ggf. Limit pro Tag und Gerät)
- [x] #3 Schlüsselverwaltung ist festgelegt: wo der Key liegt, wer ihn anlegt und widerruft, was bei Geräteverlust passiert; Claude Code bekommt keinen Zugriff auf den Key
- [x] #4 Festgelegt ist, welche Daten die App an den Dienst sendet (z. B. nur Wörter und Lernstufen, keine persönlichen Daten), passend zu doc-3 E19
- [x] #5 Festgelegt ist, wie App-Code, Emulator-Prüfung und CI ohne echten Key auskommen (Fake hinter core.ai)
- [x] #6 Das Ergebnis steht in doc-3 E16; die Folgen für die CLAUDE.md (Secrets, Internet-Berechtigung) sind dort eingetragen oder als Folge-Task erfasst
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
1. Ausgangslage sammeln: doc-2 Abschnitt 5/8, doc-3 E15/E16/E19, SG-41, SG-53 (Foto braucht Bildeingabe), Secret-Regeln der CLAUDE.md.
2. Die drei Wege (Key in der App, Weiterleitungsdienst, Backend) mit Kosten, Betrieb, Sicherheit und Secret-Regeln abwägen; Kandidaten für einen Weiterleitungsdienst (Hosting, Gratis-Kontingent, Limits) recherchieren.
3. Anbieter und Modell wählen (Bildeingabe für SG-53, Preis, Qualität für A1/A2-Texte); Kosten pro Sitzung mit einer kleinen Probe schätzen (API-Aufruf nur durch den Entwickler), Kostenbremse festlegen.
4. Schlüsselverwaltung und Geräte-Token, Vorgehen bei Geräteverlust; Claude Code ohne Zugriff auf den Key.
5. Festlegen, welche Daten an den Dienst gehen (doc-3 E19), und wie App, Emulator und CI ohne echten Key auskommen (Fake hinter core.ai).
6. Ergebnis in doc-3 E16, Folgen für CLAUDE.md (Secrets, Internet-Berechtigung) eintragen oder als Folge-Task anlegen; Entscheidungen jeweils durch den Entwickler.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
21.12.2026, Entscheidungen des Entwicklers (Abfrage mit Empfehlung): Weg 1b (Key je Gerät, auf dem Gerät eingegeben, nie in APK, Projektordner oder CI), Modell Claude Sonnet 5.5, Monatslimit 10 USD in einem eigenen Workspace. Recherche: Claude-Doku (Workspaces mit Monats- und Ratenlimit, Keys mit Ablauf und Deaktivieren, Haiku/Sonnet-Preise und Bildeingabe), Cloudflare Workers (Gratis 100.000 Anfragen am Tag) und Cloud Run (2 Mio. Anfragen im Monat) als Kandidaten für Weg 2.
Probe (vom Entwickler mit dem Lexikon-Key ausgeführt, Skript im Scratchpad, nicht im Repo): eine Mini-Geschichte aus einer A1-Wortliste, synchrone API, 676 Tokens Eingabe. Sonnet 5.5 low: 738 Ausgabe-Tokens, 0,0087 USD, 5,7 s, zusammenhängend und natürlich. Sonnet 5.5 medium: 961, 0,0110 USD, 6,4 s, am besten, nutzte aber ein nicht freigeschaltetes Objektpronomen. Haiku 5.5 medium: 3.644, 0,0019 USD, 15 s, hölzern, JSON im Codeblock, Glossar mit bekannten Wörtern. Gesamt 0,0216 USD. Folgerung: Sonnet 5.5 mit effort low als Standard, etwa 0,30–0,60 USD im Monat bei täglichem Üben.
Ergebnis in doc-3 E16 (neu gefasst, ursprüngliche Fassung am Ende erhalten), Verweise in doc-3 (Kopf, E15, E19 Bedingung 3, Paketübersicht, Liste Bewusst vertagt), doc-2 Abschnitt 5 und CLAUDE.md (Secrets, Verweis auf E16 und SG-74) angepasst. Folge-Task SG-74 (Umsetzung: core.ai mit echter Implementierung und Fake, Key-Dialog mit Keystore, Tageslimit, Internet-Berechtigung, CLAUDE.md-Regeln, Einrichtung des Workspace) auf main angelegt.
DoD: assembleDebug, testDebugUnitTest, spotlessCheck, lint grün (keine Code-Änderung). DoD #4 entfällt: keine UI-Änderung. Keine privaten Daten oder Secrets im Diff.

### Review SG-40 (Projektmanager, 2026-12-21)

Geprüft: Branch sg-40-ki-anbindung, Stand 11e5753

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
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | entfällt |

Blockierend:
- keine

Hinweise:
- K7: doc-2 Abschnitt 8, Folgen, Z. 112 spricht weiter von der „vertagten Entscheidung doc-3 E16“, die mit SG-40 ansteht. Abschnitt 5 (Z. 68) ist angepasst, Abschnitt 8 nicht; ein kurzer Zusatz („entschieden in SG-40“) würde den Widerspruch innerhalb von doc-2 auflösen.
- K7: doc-3 E13 Z. 193 sagt „Wie der Cloud-Dienst angebunden wird, folgt E16“. Die neue E16 behandelt nur KI, keine Cloud-Sprachausgabe; CLAUDE.md Z. 217 verweist für TTS-Keys dagegen auf E13/E18. Ob Cloud-TTS dem Weg 1b folgt oder eigens entschieden wird, ist damit mehrdeutig. Der Entwickler entscheidet, ob E13 jetzt angeglichen wird.

Belege und Einordnung:
- K1: Branch sg-40-ki-anbindung, ein Commit 11e5753 „SG-40: Anbindung von KI-Diensten in der App entscheiden (E16)“.
- K2: AC #1 bis #6 abgehakt und in doc-3 E16 belegt: Abwägung der Wege 1a/1b/2/3 mit Secret-Regeln (Tabelle), Anbieter, Modell, Probe mit Kosten und Kostenbremse (Workspace 10 USD, Ratenlimit, Tageslimit 20), Schlüsselverwaltung inkl. Geräteverlust und kein Zugriff für Claude Code, gesendete Daten passend zu E19, Fake hinter core.ai und MockWebServer, Folgen für CLAUDE.md als SG-74. Die Probe hat der Entwickler ausgeführt (Notizen), die Entscheidungen sind als seine vermerkt.
- K3: DoD #1 bis #3, #5, #6 abgehakt; #4 in den Notizen als „entfällt“ begründet (keine UI-Änderung).
- K4/K5/K13: Diff enthält nur CLAUDE.md, doc-2, doc-3 und die Task-Datei, keinen Code und keine Build-Dateien.
- K6: CLAUDE.md behält die MVP-Regeln (keine Internet-Berechtigung, kein KI-Key) bis SG-74; E16 hält Anbieter hinter core.ai und die Bindung in di.
- K8: Alle Änderungen gehören zu E16 und ihren Verweisen. Basis 658cc7b ist ein gepushter main-Commit, keine fremden Commits im Branch.
- K9: Status Done, Assignee @claude, Plan, Notizen mit Entscheidungen und Probe, Final Summary vorhanden; Task-Datei Teil des Diffs; git status sauber.
- K10: Folge-Task SG-74 liegt auf main (4c2d98e „Backlog: SG-74 anlegen“).
- K11: Keine Namen, Pfade mit Benutzernamen, Keys oder Secrets im Diff und in der Commit-Nachricht; Personen nur als Rollen („Gerät Person A“). Das Probe-Skript ist nicht im Repo, die Notizen nennen keinen Pfad dazu.
- K12: Noch kein PR (gh pr list --head sg-40-ki-anbindung ohne Ergebnis). Wegen der Änderung an CLAUDE.md wäre ein PR ohnehin nie low-risk.

REVIEW-ERGEBNIS: BESTANDEN

Hinweise des Reviews (K7) umgesetzt, nur Dokumente: doc-2 Abschnitt 8 nennt E16 als entschieden (SG-40, Umsetzung SG-74); doc-3 E13 stellt klar, dass E16 nur KI regelt und die Anbindung von Cloud-TTS mit dem Umstieg entschieden wird (passend zur CLAUDE.md).
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Anbindung von KI-Diensten in der App entschieden (doc-3 E16).

- Weg: Die App ruft die Claude-API direkt auf, mit einem eigenen Key je Gerät, den der Entwickler auf dem Gerät eingibt und den die App mit dem Android Keystore verschlüsselt speichert. Kein Key in APK, Projektordner oder CI; kein Weiterleitungsdienst, Umstieg hinter core.ai bleibt möglich.
- Modell: Claude Sonnet 5.5 mit effort low; Probe mit einer Mini-Geschichte: knapp 1 Cent und etwa 6 s je Geschichte, Haiku 5.5 qualitativ unzureichend.
- Kostenbremse: eigener Workspace mit Monatslimit 10 USD und Ratenlimit, Tageslimit je Gerät in der App (Startwert 20).
- Schlüsselverwaltung, gesendete Daten (nur Lexikon-Wörter, Lernstand grob, Einheiten; Fotos ohne Metadaten) und Fake hinter core.ai für Tests, Emulator und CI festgelegt.
- Verweise in doc-2, doc-3 und CLAUDE.md angepasst; Umsetzung als SG-74 angelegt.
<!-- SECTION:FINAL_SUMMARY:END -->
