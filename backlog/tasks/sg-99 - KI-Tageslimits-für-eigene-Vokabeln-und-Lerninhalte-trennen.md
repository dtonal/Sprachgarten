---
id: SG-99
title: KI-Tageslimits für eigene Vokabeln und Lerninhalte trennen
status: In Progress
assignee:
  - '@codex'
created_date: '2026-12-23T12:28:37Z'
updated_date: '2026-12-23T12:31:02Z'
labels:
  - ki
dependencies: []
type: enhancement
ordinal: 93000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Wer viele eigene Wörter per KI ergänzt, verbraucht bislang das gemeinsame Tageslimit von 20 Anfragen. Beide Bereiche sollen unabhängig nutzbar bleiben. Das externe Monatslimit von 10 USD bleibt unverändert. Bezug zu SG-74, SG-86.1 und SG-95.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Je Gerät und Lerntag stehen 100 KI-Anfragen für eigene Wortvorschläge einschließlich Schnellmodus zur Verfügung.
- [ ] #2 Geschichten, Übungen und Foto-Lektionen teilen sich weiterhin 20 Anfragen je Gerät und Lerntag. Für Lückensätze im Hintergrund gelten innerhalb dieser 20 weiterhin höchstens drei Anfragen.
- [ ] #3 Ein ausgeschöpftes Kontingent sperrt nur den betroffenen Bereich. Manuelle Eingabe und Übernahme aus dem Lexikon bleiben ohne KI möglich.
- [ ] #4 Auch fehlgeschlagene gesendete Anfragen zählen im jeweiligen Bereich. Beide Zähler überstehen einen App-Neustart und beginnen am nächsten Lerntag bei null.
- [ ] #5 Verbrauchsanzeigen und Hinweise nennen das jeweils zutreffende Kontingent. Die Regeln in doc-3 E16, doc-12 und doc-13 sind konsistent aktualisiert.
- [ ] #6 Automatisierte Tests belegen beide Grenzwerte, die gegenseitige Unabhängigkeit, Fehlerfälle und den Lerntagswechsel.
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 `./gradlew assembleDebug` baut fehlerfrei
- [ ] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [ ] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [ ] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [ ] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [ ] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
<!-- DOD:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Anfrageart im AiService auswerten, zwei Zähler gemeinsam speichern, Anzeigen und Konzepte anpassen, Grenzen und Tageswechsel testen, Build und Emulator prüfen.
<!-- SECTION:PLAN:END -->
