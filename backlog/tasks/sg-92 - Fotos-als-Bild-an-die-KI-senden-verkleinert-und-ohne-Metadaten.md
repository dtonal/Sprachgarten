---
id: SG-92
title: Fotos als Bild an die KI senden, verkleinert und ohne Metadaten
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-23T09:11:41Z'
updated_date: '2026-12-23T09:49:05Z'
labels:
  - ki
milestone: m-2
dependencies:
  - SG-53
documentation:
  - backlog/docs/konzept/doc-13 - Sprachgarten-–-Regeln-für-Übungen-aus-Fotos.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: medium
type: feature
ordinal: 86000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Für die Foto-Lektion (doc-13, SG-53) muss die App ein Foto an die Claude-API schicken. Heute kennt `core.ai` nur Text-Anfragen (doc-3 E16, SG-74). Das Foto verlässt das Gerät, deshalb muss es vorher verkleinert und von Metadaten wie Ort, Zeit und Gerät befreit werden (doc-3 E16, doc-13 P9.1). Grundlage für die Foto-Lektion (P2.1, P8, P12, P13).
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Eine Anfrage über `AiService` kann ein Bild mitschicken; der echte Client sendet es als Bild der Nachricht, getestet mit MockWebServer, nie gegen die echte API
- [ ] #2 Es gibt die Anfrageart Foto-Lektion mit eigener Zeitgrenze (`photoRequestTimeoutSeconds`, doc-13 P12); Key, Tageslimit und Fehlerarten gelten wie bei anderen Anfragen
- [ ] #3 Der Fake liefert für die Foto-Lektion eine feste, gültige Beispielantwort im Format aus doc-13 P2.3 und die Fehlerfälle über die bekannten Fehler-Keys
- [ ] #4 Ein Foto wird vor dem Senden nach seiner Ausrichtung gedreht, auf höchstens `photoMaxImageEdgePx` an der langen Seite verkleinert und neu als JPEG kodiert; ein Test prüft, dass das Ergebnis keine EXIF- oder XMP-Daten enthält
- [ ] #5 doc-3 E16 nennt die Bild-Anfrage in der Umsetzung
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
1. core.ai: AiImage (Bytes und Medientyp) als optionales Feld in AiRequest, neue Anfrageart PHOTO_LESSON.
2. ClaudeSettings: eigene Zeitgrenze photoRequestTimeout (45 s, doc-13 P12); ClaudeAiClient wählt die Zeitgrenze je Anfrage (RequestOptions) und sendet das Bild als Base64-Bild-Block vor dem Text der Nachricht. Tests mit MockWebServer.
3. FakeAiClient: feste, gültige Beispiel-Lektion nach doc-13 P2.3; Fehler-Keys gelten unverändert. Tests.
4. core.data.photo: PhotoPreparer dekodiert per ImageDecoder (dreht nach EXIF-Ausrichtung, verkleinert auf photoMaxImageEdgePx, sRGB) und kodiert neu als JPEG (photoJpegQuality); danach entfernt ein reiner JPEG-Filter alle APPn-Segmente außer JFIF sowie Kommentare. Werte in PhotoImageSettings.
5. Tests: JVM-Tests für Zielgröße und JPEG-Filter, Robolectric- oder Instrumented-Test, dass ein Foto mit EXIF, XMP und Ausrichtung gedreht, verkleinert und ohne Metadaten herauskommt.
6. doc-3 E16 um die Bild-Anfrage in der Umsetzung ergänzen. Arbeitsanweisung und Schema bleiben bei SG-95.
<!-- SECTION:PLAN:END -->
