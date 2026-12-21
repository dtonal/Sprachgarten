---
id: SG-40
title: Anbindung von KI-Diensten in der App entscheiden (E16)
status: Done
assignee:
  - '@claude'
created_date: '2026-12-05T19:39:26Z'
updated_date: '2026-12-21T18:24:12Z'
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
