---
name: ki-funktionen
description: Einzelheiten der KI-Funktionen der Sprachgarten-App in core.ai und core.data.content (ClaudeAiClient, AiService, Tageslimit, FakeAiClient und Fehler-Keys, Hintergrund-Erzeugung der Lückensätze, versionierte Arbeitsanweisungen). Laden, bevor Code unter core.ai, core.data.content, di/AiClientModule oder die Assets unter app/src/main/assets/ai/ geändert werden.
---

# KI-Funktionen der App (doc-3 E16, doc-12)

- Die App ruft die Claude-API direkt auf (`ClaudeAiClient`, offizielles Anthropic-Java-SDK, Modell und effort in `ClaudeSettings`). Kein Backend.
- Jede Anfrage geht über `AiService`, der Key, Tageslimit (20 je Lerntag, `AiLimits`) und abgelehnten Key prüft.
- Den Key gibt der Entwickler auf dem Gerät ein; die App speichert ihn mit dem Android Keystore verschlüsselt und nicht im Backup (Skill `secrets`, Abschnitt 4).
- Der Debug-Build bindet immer `FakeAiClient`, nur der Release-Build den echten Client (`di/AiClientModule` je Build-Typ). Unit-Tests, Emulator und CI nutzen nur den Fake oder `MockWebServer`, nie die echte API. Keys wie `fake-401` oder `fake-offline` lösen im Fake die Fehlerfälle aus (`FakeAiClient.FAILURE_KEYS`).
- Ohne Netz, ohne Key oder bei Fehlern läuft das Training vollständig mit dem Lexikon (doc-12 I9).
- KI-Lückensätze entstehen nur im Hintergrund (doc-12 I4.1): `GapSentenceGenerator` in `core.data.content`, gestartet per WorkManager mit Netz-Bedingung bei App-Start und Sitzungsende (`AiContentTrigger`).
- Die Arbeitsanweisungen liegen versioniert als Asset unter `app/src/main/assets/ai/v<aiPromptVersion>/`; jede Textänderung bekommt einen neuen Ordner und eine höhere `AiPrompts.PROMPT_VERSION`.
- Die Inhalts-DB `content.db` (doc-12 I12) ist ein Zwischenspeicher für KI-Inhalte (Satzvorrat, Archiv der Geschichten): nicht im Backup, bei Schemaänderung wird sie verworfen und neu angelegt, sie verweist nur über stabile IDs auf Lexikon und Lerner-DB.
