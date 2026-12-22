---
id: SG-74
title: KI-Anbindung in der App umsetzen (core.ai, Key-Dialog, Fake)
status: Done
assignee:
  - '@claude'
created_date: '2026-12-21T18:20:54Z'
updated_date: '2026-12-22T07:24:16Z'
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

### Review SG-74 (Projektmanager, 2026-12-22)

Geprüft: Branch sg-74-ki-anbindung, Stand 6b673c0

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | blockiert |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | blockiert |

Blockierend:
- K10: AC #5 (Workspace mit Limits, Key je Gerät, erste echte Anfrage) ist auf die Zeit nach der nächsten Auslieferung verschoben, es gibt aber keinen Folge-Task. `git show origin/main:backlog/tasks` listet keinen Task dafür, `backlog search Auslieferung` ebenso nicht; der neue Schritt in doc-10 ist eine Anleitung, kein Task. Abhilfe: Folge-Task auf `main` anlegen (wie SG-17 für die Prüfung auf dem Gerät) und in den Notizen darauf verweisen.
- K13 (Main-Thread): Jede KI-Anfrage schreibt synchron auf die Platte im Main-Thread. Ablauf: „Verbindung testen“ -> `AiSettingsViewModel.testConnection` startet in `viewModelScope` (Dispatchers.Main.immediate) -> `AiService.send` (core/ai/AiService.kt:48) -> `AiRequestQuota.tryAcquire` -> `PreferencesAiQuotaStore.save` mit `edit(commit = true)` (core/data/ai/PreferencesAiQuotaStore.kt:29). Ein Dispatcher-Wechsel fehlt auf dem ganzen Weg; nur die Key-Ablage wechselt auf IO. Dasselbe gilt für alle späteren Aufrufer aus SG-78 bis SG-80. Lesend kommen `usedToday()` in `refreshStatus()` und `currentStatus()` im Konstruktor von `AiService` sowie `storedState()` im Konstruktor von `EncryptedApiKeyStore` hinzu (erstes Laden der Preferences beim Injizieren). Abhilfe z. B. `withContext(Dispatchers.IO)` um Quota-Zugriffe in `AiService` oder eine suspendierende `AiQuotaStore`-Schnittstelle.
- K13 (Race): Ein neu gespeicherter Key kann als abgelehnt markiert werden, ohne je gesendet worden zu sein. Ablauf: Key A ist gesetzt, „Verbindung testen“ läuft (Fake 1 s, echte API bis 30 s); das Eingabefeld bleibt dabei aktiv (AiSettingsScreen.kt:234 und 245 prüfen nur `saving`); Key B wird gespeichert (`EncryptedApiKeyStore.save` setzt `rejected=false`); danach antwortet die Anfrage mit Key A mit 401 -> `AiService.send` ruft `keyStore.markRejected()` (AiService.kt:50), das nur prüft, ob irgendein Key liegt (EncryptedApiKeyStore.kt:71) -> Key B steht auf REJECTED, `send` verweigert jede Anfrage, bis B erneut eingegeben wird. Abhilfe z. B. nur markieren, wenn der gesendete Key noch der gespeicherte ist, oder Eingabe während des Tests sperren.

Hinweise:
- K2: AC #5 und damit DoD #5 sind nicht abgehakt; die Notizen begründen das (Einrichtung durch den Entwickler nach der Auslieferung, Claude Code ohne Zugriff nach doc-3 E16). Der Entwickler entscheidet, ob der Task so als Done gemergt wird; der fehlende Folge-Task steht oben unter K10.
- K13: Fehler der Keystore-Ablage an der Systemgrenze sind nur teilweise abgefangen. `EncryptedApiKeyStore.save` fängt nichts; eine Exception aus `AndroidKeystoreCipher.encrypt` (z. B. `KeyStoreException` oder `ProviderException`) läuft durch `changeKey` (AiSettingsViewModel.kt:96, nur try/finally) in `viewModelScope` und beendet die App. `read()` fängt `GeneralSecurityException` und `IllegalArgumentException`, aber keine `ProviderException` (RuntimeException), und löscht bei jedem Entschlüsselungsfehler den Key, auch bei einem vorübergehenden Keystore-Fehler. Ohne belegtes Szenario auf den Zielgeräten nur Hinweis.
- K13: Der Test `ClaudeAiClientTest.sentKey` nimmt den Key aus `x-api-key` oder aus `Authorization: Bearer`; laut Notizen sendet das SDK mit `apiKey()` die Bearer-Form. Ob die echte API einen Workspace-Key in dieser Form annimmt, zeigt erst die erste echte Anfrage (AC #5). Der Folge-Task sollte das ausdrücklich prüfen.
- K13: `ClaudeAiClient.clientFor` schließt beim Keywechsel den alten SDK-Client, während eine Anfrage mit dem alten Key noch laufen kann (ClaudeAiClient.kt:111). Folge wäre ein Ein-/Ausgabefehler dieser einen Anfrage (NO_NETWORK), der zum Tageslimit zählt; geringe Auswirkung.

Ausgeführt: `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` -> BUILD SUCCESSFUL (Exit 0). Hook- und Lexikon-Tests entfallen (keine Änderung unter `.claude/hooks/`, `.codex/hooks/`, `tools/lexicon/`). Kein PR vorhanden (`gh pr list --head sg-74-ki-anbindung` leer). Emulator-Nachweise liegen unter captures/sg-74/ (11 Screenshots). Die APK-Vergrößerung durch das SDK ist eine dokumentierte Entscheidung des Entwicklers (Notizen, doc-3 E16) und kein Befund. Der Abhängigkeitszuwachs erscheint über das AboutLibraries-Plugin automatisch in den Lizenzangaben.

REVIEW-ERGEBNIS: BLOCKIERT

Behebung der Review-Befunde (22.12.2026):

- K10: Folge-Task SG-82 auf main angelegt (Workspace mit Limits, Key je Gerät, erste echte Anfrage, Prüfung der Bearer-Form des Keys). AC #5 dieses Tasks wird dort erledigt.
- K13 Main-Thread: AiService liest und schreibt Key-Ablage und Tageszählung nur noch auf einem IO-Dispatcher (im Konstruktor übergeben, in di Dispatchers.IO). Der Status ist null, bis refreshStatus() oder eine Anfrage ihn zählt; die Einstellungen rufen refresh() beim Öffnen. EncryptedApiKeyStore liest seinen Zustand erst beim ersten Zugriff, nicht im Konstruktor.
- K13 Race: markRejected(key) markiert nur, wenn der gespeicherte Key noch der gesendete ist. Zusätzlich sind Eingabe, Speichern und Entfernen gesperrt, solange der Test läuft. Tests: AiServiceTest (Key während einer Anfrage gewechselt), EncryptedApiKeyStoreTest (anderer Key), AiSettingsViewModelTest (Sperre).
- Hinweis Keystore-Fehler: save() meldet Fehler als KeyStorageException, die Einstellungen zeigen „Der Key ließ sich nicht speichern“. read() verwirft den Key nur bei dauerhaften Fehlern (GeneralSecurityException, ungültiges Base64); eine ProviderException lässt ihn liegen. Tests dazu.
- Hinweis Keywechsel in ClaudeAiClient (alter Client wird geschlossen, während eine Anfrage laufen könnte): nicht geändert, weil die Folge höchstens ein NO_NETWORK ist und ein Wechsel nur über die Einstellungen kommt, die während des Tests gesperrt sind.

Danach: 546 Unit-Tests grün, assembleDebug, spotlessCheck und lint ohne Fehler; Einstellungen im Emulator erneut geprüft (Debug-Build mit Testlexikon, nur Fake).

### Review SG-74 (Projektmanager, 2026-12-22)

Geprüft: Branch sg-74-ki-anbindung, Stand 2a3b072 (zweite Prüfung nach dem Review zu 6b673c0)

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
| K3 Definition of Done | ok |
| K4 Build, Tests, Stil | ok |
| K5 Tests für Fachlogik | ok |
| K6 Architekturregeln | ok |
| K7 Konsistenz mit Konzept-Dokumenten | ok |
| K8 Kein Scope Creep | ok |
| K9 Task-Dokumentation | ok |
| K10 Folge-Tasks | ok |
| K11 Datenschutz, Secrets, Sicherheit | ok |
| K12 PR-Beschreibung und Label | entfällt |
| K13 Code-Qualität und Korrektheit (nur lokal) | Hinweis |

Blockierend:
keine

Behobene Befunde aus dem ersten Review:
- K10: Folge-Task SG-82 liegt auf origin/main (Commit fa1cdd2 „Backlog: SG-82 anlegen“), hängt von SG-74 ab und übernimmt AC #5 samt Prüfung der Bearer-Form des Keys (dort AC #3). Die Notizen verweisen darauf (Abschnitt „Behebung der Review-Befunde“).
- K13 Main-Thread: `AiService` liest Key-Zustand, Key und Tageszählung in `send` und `refreshStatus` nur noch in `withContext(ioDispatcher)` (core/ai/AiService.kt), di übergibt `Dispatchers.IO` (di/AiModule.kt, `aiService`). Der Konstruktor liest nichts mehr, `status` startet mit null und wird beim Öffnen der Einstellungen über `LaunchedEffect` -> `refresh()` gezählt (MainActivity.kt:97). `EncryptedApiKeyStore` liest seinen Zustand per `lazy` erst beim ersten Zugriff (EncryptedApiKeyStore.kt:37), `save`, `clear`, `markRejected` und `read` wechseln auf IO. `AiRequestQuota` ist `@Synchronized`, daher entsteht durch den Wechsel auf IO keine neue Race bei gleichzeitigen Anfragen.
- K13 Race: `markRejected(key)` markiert nur, wenn der entschlüsselte gespeicherte Key dem gesendeten entspricht (EncryptedApiKeyStore.kt:69-76); `AiService.send` übergibt den gesendeten Key. Zusätzlich sperrt `keyLocked` Eingabe, Speichern, Entfernen und Test während eines laufenden Tests in ViewModel und Screen. Abgedeckt durch `AiServiceTest` („a key saved while a request runs is not marked by its 401“), `EncryptedApiKeyStoreTest` („marking another key than the stored one changes nothing“) und `AiSettingsViewModelTest` („while the test runs the key cannot change“).
- K13 Hinweis Keystore-Fehler: `save` meldet Fehler als `KeyStorageException`, das ViewModel fängt sie und zeigt `ai_key_save_failed` (Text in strings.xml); `read` verwirft den Key bei `ProviderException` nicht mehr. Tests vorhanden.

Hinweise:
- K2: AC #5 und DoD #5 sind weiterhin nicht abgehakt; begründet in den Notizen und jetzt mit Folge-Task SG-82. Der Entwickler entscheidet, ob der Task so als Done gemergt wird (Entscheidungsbedarf im Sinne von K12).
- K13: Schlägt die Entschlüsselung in `send` nur vorübergehend fehl (`ProviderException`, `decryptStored` liefert null), meldet `send` `NO_KEY`, obwohl der Zustand SET bleibt; der Verbindungstest zeigt dann „kein Key“ statt eines Fehlers. Folge nur eine irreführende Meldung, nichts wird gezählt oder gelöscht (AiService.kt, Zweig `key == null -> null to AiError.NO_KEY`).
- K13: Der Hinweis aus dem ersten Review zu `ClaudeAiClient.clientFor` (alter SDK-Client wird beim Keywechsel geschlossen) bleibt bewusst unverändert; die Begründung in den Notizen ist nachvollziehbar, weil der Keywechsel während eines Tests jetzt gesperrt ist. Für spätere Aufrufer aus SG-78 bis SG-80, die im Hintergrund senden, gilt die Sperre nicht; Folge wäre höchstens ein gezähltes `NO_NETWORK`.

Ausgeführt: `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` -> BUILD SUCCESSFUL (Exit 0; Aufgaben für denselben Stand waren aus dem Lauf der umsetzenden Sitzung aktuell). Hook- und Lexikon-Tests entfallen (keine Änderung unter `.claude/hooks/`, `.codex/hooks/`, `tools/lexicon/`). `git status` sauber. Kein PR vorhanden (`gh pr list --head sg-74-ki-anbindung` leer). Der Branch enthält nur die beiden SG-74-Commits ab 319940c. Die übrigen Bewertungen (K1, K3, K5 bis K9, K11) aus dem ersten Review gelten unverändert; der Fix-Commit ändert nur Code und Tests in core.ai, core.data.ai, core.ui.ai, di, einen String und die Task-Datei.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
KI-Anbindung nach doc-3 E16: core.ai mit AiClient, AiService (Key, Tageslimit 20 je Lerntag, 401), ClaudeAiClient über das offizielle Anthropic-Java-SDK (Sonnet 5.5, effort low, 30 s, ohne Neuversuche) und FakeAiClient mit Beispielinhalten nach doc-12 I6 und Fehlerfällen über Test-Keys. Der Key wird auf dem Gerät unter „KI-Funktionen“ eingegeben, mit dem Android Keystore verschlüsselt gespeichert, nie angezeigt und nicht gesichert; die Seite zeigt Zustand und Anfragen des Tages und testet die Verbindung. Debug-Build immer mit Fake, Release mit der Claude-API. Internet-Berechtigung im Manifest, Training bleibt offline. CLAUDE.md, doc-3 E16, doc-5 K6, doc-10 und CHANGELOG angepasst. Die APK wird durch das SDK deutlich größer (Entscheidung des Entwicklers). Offen ist AC #5: Workspace, Keys auf den Geräten und erste echte Anfrage durch den Entwickler nach der nächsten Auslieferung.
<!-- SECTION:FINAL_SUMMARY:END -->
