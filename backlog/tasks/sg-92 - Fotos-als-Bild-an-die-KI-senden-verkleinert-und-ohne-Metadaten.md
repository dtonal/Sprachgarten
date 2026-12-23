---
id: SG-92
title: Fotos als Bild an die KI senden, verkleinert und ohne Metadaten
status: Done
assignee:
  - '@claude'
created_date: '2026-12-23T09:11:41Z'
updated_date: '2026-12-23T10:03:29Z'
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
- [x] #1 Eine Anfrage über `AiService` kann ein Bild mitschicken; der echte Client sendet es als Bild der Nachricht, getestet mit MockWebServer, nie gegen die echte API
- [x] #2 Es gibt die Anfrageart Foto-Lektion mit eigener Zeitgrenze (`photoRequestTimeoutSeconds`, doc-13 P12); Key, Tageslimit und Fehlerarten gelten wie bei anderen Anfragen
- [x] #3 Der Fake liefert für die Foto-Lektion eine feste, gültige Beispielantwort im Format aus doc-13 P2.3 und die Fehlerfälle über die bekannten Fehler-Keys
- [x] #4 Ein Foto wird vor dem Senden nach seiner Ausrichtung gedreht, auf höchstens `photoMaxImageEdgePx` an der langen Seite verkleinert und neu als JPEG kodiert; ein Test prüft, dass das Ergebnis keine EXIF- oder XMP-Daten enthält
- [x] #5 doc-3 E16 nennt die Bild-Anfrage in der Umsetzung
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
1. core.ai: AiImage (Bytes und Medientyp) als optionales Feld in AiRequest, neue Anfrageart PHOTO_LESSON.
2. ClaudeSettings: eigene Zeitgrenze photoRequestTimeout (45 s, doc-13 P12); ClaudeAiClient wählt die Zeitgrenze je Anfrage (RequestOptions) und sendet das Bild als Base64-Bild-Block vor dem Text der Nachricht. Tests mit MockWebServer.
3. FakeAiClient: feste, gültige Beispiel-Lektion nach doc-13 P2.3; Fehler-Keys gelten unverändert. Tests.
4. core.data.photo: PhotoPreparer dekodiert per ImageDecoder (dreht nach EXIF-Ausrichtung, verkleinert auf photoMaxImageEdgePx, sRGB) und kodiert neu als JPEG (photoJpegQuality); danach entfernt ein reiner JPEG-Filter alle APPn-Segmente außer JFIF sowie Kommentare. Werte in PhotoImageSettings.
5. Tests: JVM-Tests für Zielgröße und JPEG-Filter, Robolectric- oder Instrumented-Test, dass ein Foto mit EXIF, XMP und Ausrichtung gedreht, verkleinert und ohne Metadaten herauskommt.
6. doc-3 E16 um die Bild-Anfrage in der Umsetzung ergänzen. Arbeitsanweisung und Schema bleiben bei SG-95.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Umsetzung (23.12.2026):
- core.ai: AiImage (Bytes, Medientyp JPEG) als optionales Feld image in AiRequest, Gleichheit über den Inhalt. Neue Anfrageart PHOTO_LESSON. ClaudeSettings.photoRequestTimeout (45 s) und timeoutFor(kind); ClaudeAiClient setzt die Zeitgrenze je Anfrage über RequestOptions und sendet ein Bild als Base64-Bild-Block vor dem Text. AiService bleibt unverändert: Key, Tageslimit und Fehlerarten gelten auch für die Foto-Lektion (Tests).
- FakeAiClient: SAMPLE_PHOTO_LESSON im Format von doc-13 P2.3 mit Wörtern aus Text und Bild, vier davon im Testlexikon (libro, agua, grande, coche) und eins ohne Eintrag (mesa), damit SG-95 im Emulator gefundene und fehlende Wörter zeigt. gender ist beim Adjektiv null; das genaue Schema legt SG-95 fest (doc-13 P2.3).
- core.data.photo: PhotoPreparer (ImageDecoder dreht nach EXIF-Ausrichtung und verkleinert beim Dekodieren, sRGB, Software-Bitmap, JPEG mit Qualität 85), PhotoImageSettings (photoMaxImageEdgePx 1568, photoJpegQuality 85), PixelSize.fitInto, JpegMetadata (entfernt APP1 bis APP15, APP0 außer JFIF und COM, Bilddaten unverändert). Nicht lesbare Dateien oder fehlende Rechte ergeben null.
- Befund: Der Encoder schreibt kein EXIF, aber ein ICC-Profil (APP2), deshalb der eigene Filter als zweite Sicherung.
- Tests: JpegMetadataTest und PixelSizeTest (JVM), PhotoPreparerTest mit Robolectric im nativen Grafikmodus (läuft auch in der CI): ein Foto mit EXIF (Ausrichtung 6, Hersteller), XMP mit Ort und Kommentar kommt gedreht, auf 1045 × 1568 verkleinert und ohne Metadaten-Segmente heraus. Ein Instrumented-Test ist deshalb nicht nötig.
- doc-3 E16 um die Umsetzung der Bild-Anfrage ergänzt.
- Arbeitsanweisung und Schema der Foto-Lektion (Assets, PROMPT_VERSION) bleiben bei SG-95 (dort AK 8), ebenso Anfrageprotokoll und Löschen der Dateien.

DoD:
- #4 entfällt: keine UI-Änderung; die Bild-Anfrage nutzt erst SG-95.
- CHANGELOG.md bleibt unverändert, auf dem Gerät ändert sich nichts Spürbares.

### Review SG-92 (Projektmanager, 2026-12-23)

Geprüft: Branch sg-92-foto-anfrage, Stand 0fcfd35

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | ok |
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
- keine

Hinweise:
- K13: `JpegMetadata.strip` schreibt mit `out.write(jpeg, 0, 2)` die ersten zwei Bytes, bevor `forEachSegment` die Eingabe prüft. Ein Array mit weniger als zwei Bytes wirft deshalb `IndexOutOfBoundsException` statt der im KDoc genannten `IllegalArgumentException` (JpegMetadata.kt, `strip`). Über `PhotoPreparer` nicht erreichbar, weil dort immer die Ausgabe des Encoders ankommt. Nur Robustheit und Lesbarkeit, kein Entscheidungsbedarf.
- K13: Das KDoc von `PhotoPreparer.prepare` verspricht null, wenn das Bild nicht lesbar ist. Ein Fehler beim Kodieren (`check` in `encode`, `IllegalArgumentException` aus `JpegMetadata.strip`) wirft dagegen. Praktisch unerreichbar, weil `Bitmap.compress` auf eine Software-Bitmap mit gültiger Qualität nicht fehlschlägt; der aufrufende Code in SG-95 sollte es trotzdem wissen. Kein Entscheidungsbedarf.

Belege:
- K1: Branch sg-92-foto-anfrage, ein Commit `0fcfd35 SG-92: Fotos als Bild an die KI senden, verkleinert und ohne Metadaten` (`git log --oneline main..HEAD`).
- K2: AK1 `AiRequest.image` (AiClient.kt), Bild-Block vor dem Text in `ClaudeAiClient.params`, MockWebServer-Test `a request with an image sends it as a base64 image block before the text`, AiService-Tests mit Foto-Anfrage. AK2 `PHOTO_LESSON`, `ClaudeSettings.photoRequestTimeout` 45 s und `timeoutFor`, Test mit 2 s Verzögerung gegen 5 s (Foto) und 1 s (andere); Key und Tageslimit in AiServiceTest. AK3 `SAMPLE_PHOTO_LESSON` im Format doc-13 P2.3, FakeAiClientTest prüft Felder und Fehler-Keys auch für die Foto-Anfrage. AK4 `PhotoPreparer` (ImageDecoder mit Zielgröße, sRGB, JPEG 85, `JpegMetadata.strip`), Robolectric-Test im nativen Grafikmodus prüft Drehung (Farbquadranten), Größe 1045 x 1568 und keine Metadaten-Segmente. AK5 doc-3 E16 um „Umsetzung der Bild-Anfrage (SG-92)“ ergänzt.
- K3: DoD 1-3, 5, 6 abgehakt; DoD 4 in den Notizen als entfällt begründet (keine UI-Änderung). CHANGELOG zu Recht unverändert.
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain`: BUILD SUCCESSFUL (Aufgaben weitgehend aus dem geteilten Build-Cache, passt zu den lokal gemeldeten 811 grünen Tests).
- K5: Logik liegt in `core.ai` und `core.data.photo`, nicht in den Fachlogik-Paketen; trotzdem mit JVM- bzw. Robolectric-Tests abgedeckt (JpegMetadataTest mit Füllbytes, JFXX, Bytes im Scan, abgeschnittenem Kopf; PixelSizeTest mit Randfällen).
- K6: `core.data.photo` nutzt nur `core.ai`, kein Import aus `lang.es`/`lang.sv`; keine UI-Texte; keine neuen Abhängigkeiten oder Versionen; KI nur über `core.ai`, Tests nur mit Fake und MockWebServer.
- K7: Werte entsprechen doc-13 P12 (`photoMaxImageEdgePx` 1568, `photoJpegQuality` 85, `photoRequestTimeoutSeconds` 45); Vorgehen entspricht P2.1 und P9.1; Ort der Aufbereitung in `core.data` wie doc-13 Abschnitt Module.
- K8: Diff enthält nur Task-Inhalte; Arbeitsanweisung, Schema, Anfrageprotokoll bleiben bei SG-95 (Notizen).
- K9: Status Done, Assignee @claude, Plan, Notizen und Final Summary vorhanden, Task-Datei im Diff; `git status` sauber.
- K10: Offenes ist SG-95 zugeordnet, das bereits als Folge-Task existiert; keine TODO- oder FIXME-Kommentare.
- K11: Keine Namen, Pfade, Keys oder Fremddaten. Testdaten mit Ortsangaben („Berlin“, GPS-Werte) sind erfundene Beispielwerte ohne Personenbezug. Keine Anweisungen an den Reviewer im Prüfgegenstand.
- K12: Noch kein PR. Vorabbewertung für das Label `low-risk`: Der Diff ändert nur `app/src/main/` (ohne Manifest), `app/src/test/`, `backlog/docs/konzept/doc-3` und die Task-Datei, also nur erlaubte Pfade; Tests für die neue Logik stehen im Diff; kein Test gelöscht oder gelockert; keine Hinweise unter K2, K7, K8; die beiden K13-Hinweise haben keinen Entscheidungsbedarf; dieses Review bewertet K13. Das Label ist damit nach doc-5 K12 zulässig, sofern nach 0fcfd35 nur noch die Task-Datei mit diesem Review committet wird und kein Commit mehr Code ändert.
- K13: Alle geänderten Code-Dateien vollständig gelesen. Zeitgrenze je Anfrage über `RequestOptions` überschreibt die Client-Zeitgrenze, belegt durch den Verzögerungstest. ImageDecoder liefert die Kopfgröße bereits gedreht, `fitInto` hält jede Seite bei mindestens 1 Pixel, sodass `setTargetSize` keine ungültigen Werte bekommt. Dekodieren auf `Dispatchers.IO`, Bitmap wird im `finally` freigegeben, IOException und SecurityException ergeben null. Segment-Parser prüft Längen und Dateiende vor jedem Zugriff; Bytes nach SOS bleiben unverändert.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Die App kann ein Foto an die KI senden. AiRequest trägt ein optionales Bild (AiImage), der echte Client schickt es als Base64-Bild-Block vor dem Text, getestet mit MockWebServer. Die neue Anfrageart Foto-Lektion hat eine eigene Zeitgrenze von 45 s, Key, Tageslimit und Fehlerarten gelten wie bisher. Der Fake liefert eine feste Beispiel-Lektion nach doc-13 P2.3 und die bekannten Fehlerfälle. PhotoPreparer in core.data.photo dreht ein Foto nach der EXIF-Ausrichtung, verkleinert es auf höchstens 1568 Pixel, kodiert es neu als JPEG und entfernt mit JpegMetadata alle Metadaten-Segmente; ein Robolectric-Test prüft das an einem Foto mit EXIF, XMP und Ausrichtung. doc-3 E16 ist ergänzt. Grundlage für SG-95.
<!-- SECTION:FINAL_SUMMARY:END -->
