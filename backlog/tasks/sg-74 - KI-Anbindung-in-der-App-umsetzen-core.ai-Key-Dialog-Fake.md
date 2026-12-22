---
id: SG-74
title: KI-Anbindung in der App umsetzen (core.ai, Key-Dialog, Fake)
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-21T18:20:54Z'
updated_date: '2026-12-22T05:41:39Z'
labels:
  - ki
milestone: m-2
dependencies:
  - SG-40
  - SG-41
priority: high
type: feature
ordinal: 63000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Umsetzung der Entscheidung aus SG-40 (doc-3 E16): Die App ruft die Claude-API direkt auf (Sonnet 5.5, effort low), mit einem eigenen Key je Gerät, den der Entwickler auf dem Gerät eingibt. Der Key steckt nie in APK, Projektordner oder CI.

Umfang:
- Schnittstelle in core.ai; echte Implementierung (HTTP an die Claude-API, Modell und effort als Einstellung) und ein Fake mit festen Beispielinhalten und Fehlerfällen; Auswahl über die Hilt-Bindung in di.
- Einstellungsdialog für den Key: Eingabe oder Einfügen, verschlüsselte Ablage mit Android Keystore, Anzeige nur des Zustands (gesetzt, fehlt, abgelehnt), Ausschluss vom Android-Backup.
- Tageslimit für KI-Anfragen je Gerät (Startwert 20), Rückfall auf die Lexikon-Übungen bei Limit, fehlendem Netz, Zeitüberschreitung oder 401 (Regeln aus SG-41).
- Internet-Berechtigung im Manifest; Training bleibt offline vollständig.
- CLAUDE.md anpassen: Architekturregeln (Internet-Berechtigung, KI nur über core.ai mit Key auf dem Gerät) und Abschnitt Secrets (viertes Secret: Keys der App, eigener Workspace mit Limit, ein Key je Gerät, Claude Code ohne Zugriff, kein echter Key im Emulator).
- Einrichtung durch den Entwickler: Workspace „Sprachgarten App“ mit Monatslimit 10 USD und Ratenlimit, je Gerät ein Key.

Welche Inhalte erzeugt werden und wie die App sie prüft, legt SG-41 fest; dieser Task baut die Anbindung, auf der die Inhalte laufen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 core.ai hat eine Schnittstelle mit echter Implementierung und Fake; Unit-Tests, Emulator und CI nutzen nur den Fake oder einen nachgebauten Server, nie die echte API
- [ ] #2 Der Key wird auf dem Gerät eingegeben, verschlüsselt mit dem Android Keystore gespeichert, nie angezeigt und nicht gesichert; ohne oder mit abgelehntem Key läuft die App ohne KI-Inhalte weiter
- [ ] #3 Ein Tageslimit für KI-Anfragen je Gerät greift, mit Rückfall auf die Übungen aus dem Lexikon; das Training funktioniert ohne Netz vollständig
- [ ] #4 Die App hat die Internet-Berechtigung; CLAUDE.md ist in den Architekturregeln und im Abschnitt Secrets an doc-3 E16 angepasst
- [ ] #5 Der Entwickler hat den Workspace mit Limits angelegt und auf den Geräten je einen Key eingegeben; eine erste echte Anfrage auf dem Gerät ist gelungen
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
1. core.ai: Schnittstelle AiClient (Anfrage mit Art, Anweisung, Text, optionalem JSON-Schema; Ergebnis Text mit Tokens und Dauer oder Fehlerart). Echte Implementierung ClaudeAiClient mit dem offiziellen Anthropic-Java-SDK (Sonnet 5.5, effort low, 30 s Zeitlimit, keine automatischen Neuversuche nach doc-12 I9). FakeAiClient mit festen Beispielinhalten nach doc-12 I6 und Fehlerfällen (kein Netz, Zeitüberschreitung, 401, 429, Serverfehler, ungültiges JSON), im Emulator über Test-Keys auswählbar.
2. AiService in core.ai: prüft Key-Zustand und Tageslimit, ruft den Client, zählt jede Anfrage, setzt den Key bei 401 auf abgelehnt. Tageslimit 20 je Lerntag (AiRequestQuota, reine Logik mit Unit-Tests).
3. Key-Ablage: AES-GCM-Schlüssel im Android Keystore, verschlüsselter Key in eigenen SharedPreferences, die die Backup-Regeln nicht aufnehmen (Test). Zustand gesetzt, fehlt, abgelehnt.
4. Einstellungsbildschirm „KI“ vom Startbildschirm: Zustand, Anfragen heute, Key eingeben/einfügen (verdeckt), entfernen, Verbindung testen (für die erste echte Anfrage auf dem Gerät).
5. di: Debug-Build bindet den Fake, Release-Build den echten Client. Internet-Berechtigung im Manifest.
6. Tests: Unit-Tests für Quota, Service, Fake, Key-Ablage (Robolectric mit Ersatz-Cipher), ClaudeAiClient gegen MockWebServer; Instrumented-Test für den Keystore-Cipher. Emulator-Prüfung nur mit Fake.
7. CLAUDE.md (Architekturregeln, Secrets: viertes Secret) und doc-3 E16 (Umsetzung) anpassen, CHANGELOG ergänzen.
8. AC #5 (Workspace, Keys auf den Geräten, erste echte Anfrage) erledigt der Entwickler nach der Auslieferung.
<!-- SECTION:PLAN:END -->
