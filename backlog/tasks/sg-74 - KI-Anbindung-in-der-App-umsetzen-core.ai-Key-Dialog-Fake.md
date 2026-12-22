---
id: SG-74
title: KI-Anbindung in der App umsetzen (core.ai, Key-Dialog, Fake)
status: Done
assignee:
  - '@claude'
created_date: '2026-12-21T18:20:54Z'
updated_date: '2026-12-22T07:11:49Z'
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
- [x] #1 core.ai hat eine Schnittstelle mit echter Implementierung und Fake; Unit-Tests, Emulator und CI nutzen nur den Fake oder einen nachgebauten Server, nie die echte API
- [x] #2 Der Key wird auf dem Gerät eingegeben, verschlüsselt mit dem Android Keystore gespeichert, nie angezeigt und nicht gesichert; ohne oder mit abgelehntem Key läuft die App ohne KI-Inhalte weiter
- [x] #3 Ein Tageslimit für KI-Anfragen je Gerät greift, mit Rückfall auf die Übungen aus dem Lexikon; das Training funktioniert ohne Netz vollständig
- [x] #4 Die App hat die Internet-Berechtigung; CLAUDE.md ist in den Architekturregeln und im Abschnitt Secrets an doc-3 E16 angepasst
- [ ] #5 Der Entwickler hat den Workspace mit Limits angelegt und auf den Geräten je einen Key eingegeben; eine erste echte Anfrage auf dem Gerät ist gelungen
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [x] #1 `./gradlew assembleDebug` baut fehlerfrei
- [x] #2 `./gradlew testDebugUnitTest` ist grün, neue Fachlogik ist mit Unit-Tests abgedeckt
- [x] #3 `./gradlew spotlessCheck` und `./gradlew lint` laufen ohne Fehler
- [x] #4 UI-Änderungen sind im Emulator geprüft (Screenshot als Nachweis, nicht im Repo)
- [ ] #5 Akzeptanzkriterien abgehakt, Task-Notizen und Abschlusszusammenfassung aktualisiert
- [x] #6 Keine privaten Informationen oder Secrets im Diff (öffentliches Repo)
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

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung (22.12.2026):

- core.ai: AiClient (Anfrage mit Art, Arbeitsanweisung, Eingabe, optionalem JSON-Schema; Ergebnis Text mit Modell, effort, Tokens, Dauer oder AiError nach doc-12 I9), AiService (Key-Zustand, Tageslimit, 401 markiert den Key als abgelehnt; jede gesendete Anfrage zählt, auch fehlgeschlagene), AiRequestQuota (20 je Lerntag mit dayStartHour aus doc-8), ClaudeSettings (claude-sonnet-5-5, effort low, 30 s), ClaudeAiClient, FakeAiClient.
- ClaudeAiClient nutzt das offizielle Anthropic-Java-SDK (3.26.0) mit maxRetries 0 (doc-12 I9: kein sofortiger Neuversuch) und strukturierter Ausgabe über output_config.format, wenn die Anfrage ein Schema hat. Fehler: 401 KEY_REJECTED, 429 RATE_LIMITED, übrige HTTP-Fehler SERVICE_ERROR, Zeitüberschreitung TIMEOUT, sonstige Ein-/Ausgabefehler NO_NETWORK, abgeschnittene, verweigerte oder leere Antwort INVALID_RESPONSE. Das SDK sendet den Key als „Authorization: Bearer“ (Absicht im SDK, StaticAuthHeaders); der Test prüft beide Header-Formen.
- Entscheidung des Entwicklers: Das SDK vergrößert die APK deutlich (Debug 34 auf 97 MB, Release 73 MB; R8 ist aus). Abgewogen gegen eigenen HTTP-Code und gegen SDK mit R8; gewählt wurde das SDK. Steht in doc-3 E16.
- Server-seitige Fallbacks bei Verweigerung (Beta-Parameter fallbacks) sind nicht eingebaut: Sie brauchen den Beta-Endpunkt; eine Verweigerung gilt als INVALID_RESPONSE und fällt wie jeder Fehler auf das Lexikon zurück.
- FakeAiClient: feste, gültige Beispielinhalte nach doc-12 I6 (Lückensätze, Geschichte, Verbindungstest); Fehlerfälle über Test-Keys (fake-401, fake-offline, fake-timeout, fake-429, fake-500, fake-cut-off, fake-invalid-json), damit sie auch im Emulator prüfbar sind; Inhalte für Tests per Lambda austauschbar, empfangene Anfragen abrufbar (für SG-78 bis SG-80).
- Key-Ablage (core.data.ai): AES-GCM mit Schlüssel aus dem Android Keystore (AndroidKeystoreCipher), verschlüsselter Key in der Preferences-Datei ai_api_key, Zählung in ai_quota. Beide liegen nicht im Backup, weil die Regeln nur die Lerner-DB aufnehmen (AiBackupRulesTest). Leerzeichen und Umbrüche vom Kopieren werden entfernt (SG-14.1). Lässt sich der Key nicht mehr entschlüsseln, gilt er als fehlend.
- di: AiModule (Key-Ablage, Cipher, Quota, Einstellungen); AiClientModule je Build-Typ unter src/debug (immer Fake, 1 s simulierte Dauer) und src/release (ClaudeAiClient).
- UI: Startbildschirm „KI-Funktionen“ führt zum Einstellungsbildschirm: Zustand (gesetzt, fehlt, abgelehnt), „Heute x von 20 KI-Anfragen genutzt“, Key verdeckt eingeben oder einfügen (Speichern auch über die Fertig-Taste), Key entfernen mit Rückfrage, „Verbindung testen“ (kurze Anfrage ohne Lernerdaten, zählt zum Tageslimit; auf den Geräten die erste echte Anfrage). Die Eingabe liegt nicht im gespeicherten Instanz-Zustand.
- Manifest: Internet-Berechtigung. CLAUDE.md (Architekturregeln, vier Secrets mit Abschnitt zu den App-Keys), doc-3 E16 (Umsetzung), doc-5 K6 und doc-10 (Berechtigungsprüfung, Key-Eingabe nach der ersten Auslieferung) angepasst. CHANGELOG ergänzt.

Tests: AiRequestQuotaTest, AiServiceTest, FakeAiClientTest, ClaudeAiClientTest (MockWebServer 4.12, passend zur OkHttp-Version des SDK), EncryptedApiKeyStoreTest (Robolectric mit Ersatz-Cipher), AiBackupRulesTest, AiSettingsViewModelTest; Instrumented AndroidKeystoreCipherTest auf dem Emulator (3/3 grün). Gesamt 539 Unit-Tests grün, assembleDebug und assembleRelease bauen, spotlessCheck und lint ohne Fehler.

Emulator (Debug-Build, nur Fake, kein echter Key): Startbildschirm mit „KI-Funktionen“, Zustand ohne Key, verdeckte Eingabe, Key gesetzt, Test erfolgreich, Test-Key fake-401 führt zu „abgelehnt“ und weitere Tests senden nichts mehr (Zähler bleibt), fake-offline zeigt „keine Verbindung“, Entfernen mit Rückfrage, Training im Flugmodus läuft. Screenshots unter captures/sg-74/ (nicht im Repo).

Beobachtung ohne Bezug zu SG-74: Das echte Lexikon in der privaten Ablage (app-assets) hat noch Schema 3, die App erwartet 4 (seit SG-59); ein Build mit sprachgarten.lexiconAssets stürzt beim Start ab. Für die Emulator-Prüfung wurde deshalb mit dem Testlexikon gebaut. Vor der nächsten Auslieferung baut der Entwickler das echte Lexikon nach doc-10 neu. Die alten App-Daten auf dem Emulator (Version 1.0) wurden mit Zustimmung des Entwicklers gelöscht.

AC #5 bleibt offen: Workspace mit Limits anlegen, je Gerät einen Key eingeben und die erste echte Anfrage („Verbindung testen“) macht der Entwickler nach der Auslieferung der nächsten Release-APK (doc-10). Claude Code hat dafür keinen Zugriff und soll keinen haben (doc-3 E16).

DoD #6: Diff ohne private Informationen oder Secrets; es kommen nur Test-Keys wie sk-ant-test und fake-401 vor.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
KI-Anbindung nach doc-3 E16: core.ai mit AiClient, AiService (Key, Tageslimit 20 je Lerntag, 401), ClaudeAiClient über das offizielle Anthropic-Java-SDK (Sonnet 5.5, effort low, 30 s, ohne Neuversuche) und FakeAiClient mit Beispielinhalten nach doc-12 I6 und Fehlerfällen über Test-Keys. Der Key wird auf dem Gerät unter „KI-Funktionen“ eingegeben, mit dem Android Keystore verschlüsselt gespeichert, nie angezeigt und nicht gesichert; die Seite zeigt Zustand und Anfragen des Tages und testet die Verbindung. Debug-Build immer mit Fake, Release mit der Claude-API. Internet-Berechtigung im Manifest, Training bleibt offline. CLAUDE.md, doc-3 E16, doc-5 K6, doc-10 und CHANGELOG angepasst. Die APK wird durch das SDK deutlich größer (Entscheidung des Entwicklers). Offen ist AC #5: Workspace, Keys auf den Geräten und erste echte Anfrage durch den Entwickler nach der nächsten Auslieferung.
<!-- SECTION:FINAL_SUMMARY:END -->
