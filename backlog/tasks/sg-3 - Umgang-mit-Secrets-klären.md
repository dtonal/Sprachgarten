---
id: SG-3
title: Umgang mit Secrets klären
status: Done
assignee:
  - '@claude'
created_date: '2026-12-01T18:42:51Z'
updated_date: '2026-12-02T14:33:18Z'
labels:
  - konzept
  - security
milestone: m-0
dependencies:
  - SG-5
  - SG-6
documentation:
  - backlog/docs/konzept/doc-1 - Sprachgarten-–-Konzeptentwurf.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
modified_files:
  - app/build.gradle.kts
  - .gitignore
  - CLAUDE.md
priority: high
type: task
ordinal: 3000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Secrets dürfen nicht nur nicht ins Repository, sie dürfen gar nicht erst im Projektordner liegen. Claude Code arbeitet direkt in diesem Ordner und kann alles lesen, was dort liegt. Gelesene Inhalte landen im Gesprächsverlauf, könnten versehentlich in Ausgaben oder Logs auftauchen oder über manipulierte Inhalte abfließen. Ein .gitignore-Eintrag schützt davor nicht.

Im MVP gibt es laut doc-3 keinen KI-API-Key (E15, E18). Das einzige echte Secret ist der Signierschlüssel für die APK samt Passwörtern. Geht er verloren, lassen sich keine Updates mehr installieren; die App müsste neu installiert werden. Wie Keys für KI und Cloud-Sprachausgabe nach dem MVP verwaltet werden, wird mit E16 entschieden.

Der Entwickler legt Secrets immer selbst per Hand ab. Claude Code erzeugt, liest oder verschiebt keine Secrets.

Festgelegter Ablageort (2026-12-02, mit dem Entwickler):
- Keystore-Datei: %USERPROFILE%\.android-signing\sprachgarten-release.jks
- Passwörter und Pfad: %USERPROFILE%\.gradle\gradle.properties mit den Einträgen SPRACHGARTEN_STORE_FILE, SPRACHGARTEN_STORE_PASSWORD, SPRACHGARTEN_KEY_ALIAS, SPRACHGARTEN_KEY_PASSWORD. Gradle liest sie beim Bauen; im Projekt stehen nur die Namen.
- Gebaut wird nur auf dem Windows-Rechner des Entwicklers. Das Benutzerverzeichnis wird nicht in eine Cloud synchronisiert.
- Eigener Release-Schlüssel statt Debug-Schlüssel, damit Updates auch nach einem Rechnerwechsel installierbar bleiben.
- local.properties enthält nur den SDK-Pfad und ist kein Secret.

Als Zusatzschutz sollen Leseverbote in den Claude-Code-Berechtigungen dienen (SG-8): ~/.android-signing/**, ~/.gradle/gradle.properties, *.jks, *.keystore. Sie sind keine harte Garantie; der eigentliche Schutz ist die Ablage außerhalb des Projektordners.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Der Ablageort für Secrets außerhalb des Projektordners ist mit dem Entwickler festgelegt und dokumentiert
- [x] #2 Der Build liest Signierschlüssel und Passwörter von diesem Ort, ohne dass Secrets im Projektordner liegen
- [x] #3 Die Regeln „Secrets liegen nie im Projektordner“ und „Secrets legt nur der Entwickler per Hand ab, Claude Code erzeugt oder liest sie nicht“ sind dort dokumentiert, wo Claude Code sie liest (z. B. CLAUDE.md aus SG-6)
- [x] #4 Die Sicherung des Signierschlüssels (z. B. Kopie an einem zweiten Ort) ist beschrieben
- [x] #5 .gitignore enthält zusätzlich typische Secret-Dateien (z. B. *.jks, *.keystore, .env) als Absicherung gegen Versehen
- [x] #6 Dokumentiert ist: Die Verwaltung von KI- und TTS-Keys nach dem MVP wird mit E16 in doc-3 entschieden
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Stand vorher: app/build.gradle.kts hat noch keine signingConfig; .gitignore enthält keine Secret-Muster; CLAUDE.md hat einen Abschnitt Datenschutz, aber keine Secret-Regeln.

1. Branch sg-3-secrets.
2. app/build.gradle.kts: signingConfig "release" aus den Gradle-Properties SPRACHGARTEN_STORE_FILE, SPRACHGARTEN_STORE_PASSWORD, SPRACHGARTEN_KEY_ALIAS, SPRACHGARTEN_KEY_PASSWORD (gelesen über providers.gradleProperty, liegen in ~/.gradle/gradle.properties). Nur wenn alle vier gesetzt sind, wird sie dem Release-Build zugewiesen. Fehlen sie, bleibt der Release-Build unsigniert und Debug-Build/Tests laufen weiter (wichtig für CI in SG-9, die keine Secrets bekommt). Kein Wert und kein Pfad im Projekt.
3. .gitignore: *.jks, *.keystore, *.p12, *.pem, *.kdbx, .env, .env.* als Absicherung.
4. CLAUDE.md: Abschnitt „Secrets“ mit den Regeln (nie im Projektordner, nur der Entwickler legt sie per Hand ab, Claude Code erzeugt/liest/verschiebt keine), Namen der vier Properties und Ablageort ohne Benutzername (%USERPROFILE%), Sicherung über Passwortmanager-Datenbank mit Kopie auf getrenntem Datenträger (ohne konkrete Pfade), Hinweis auf E16 in doc-3 für KI-/TTS-Keys nach dem MVP.
5. Prüfung: assembleDebug und testDebugUnitTest grün ohne Properties; assembleRelease ohne Properties erzeugt unsignierte APK. Mit Properties (Keystore legt der Entwickler selbst an) erzeugt assembleRelease eine signierte APK; Nachweis über apksigner verify (prüft nur das öffentliche Zertifikat, liest keine Secrets). 
6. In Task-Texten keine Klarnamen neu einführen (Bereinigung folgt in SG-4.1).
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Bezug zum Konzeptentwurf doc-1: Die skizzierte Textquellen-Pipeline (Abschnitt 7) braucht ohnehin ein Backend. Damit liegt nahe, LLM-Aufrufe ebenfalls darüber laufen zu lassen, sodass der Key nicht in der APK liegt. Noch keine Entscheidung.

2026-12-01 (aus SG-2, doc-3 E13/E15): Im MVP gibt es keinen KI-API-Key – weder in der App noch in den Tools, weil die Lexikon-Anreicherung direkt über Claude Code läuft. Nach dem MVP sollen LLM- und Cloud-TTS-Aufrufe über ein eigenes Backend laufen, damit kein Key in der APK liegt.

2026-12-01 (aus SG-2, doc-3 E16): Die Frage Backend/Proxy wird nicht jetzt entschieden, sondern erst, wenn nach dem MVP die erste KI-Funktion ansteht. Mögliche Wege (Key in der App mit Ausgabenlimit, schlanker Weiterleitungsdienst, eigenes Backend) stehen in doc-3. Im MVP betrifft SG-3 damit nur die Grundhygiene. Beschreibung und AC #3 sollten vor Bearbeitung mit dem Entwickler daran angepasst werden.

2026-12-02: Mit dem Entwickler an doc-3 angepasst: Im MVP kein KI-Key, Backend/Proxy-Frage nach E16 vertagt. Task deckt nur noch Grundhygiene ab; alte AC zu Key-Einbindung und Backend/Proxy-Decision ersetzt.

2026-12-02: Mit dem Entwickler umgebaut: Regel ist jetzt „Secrets liegen nie im Projektordner“ (nicht nur „nie im Repo“), weil Claude Code alles im Projektordner lesen kann. Signierschlüssel als einziges MVP-Secret aufgenommen. Der Entwickler legt Secrets selbst per Hand ab; Ort wird noch festgelegt. Leseverbote als Zusatzschutz in SG-8 vermerkt. Titel von „Umgang mit API-Keys und Secrets klären“ in „Umgang mit Secrets klären“ geändert.

2026-12-02: Abhängigkeiten auf SG-5 und SG-6 ergänzt. AC #2 braucht das Gradle-Projekt aus SG-5, AC #3 braucht die CLAUDE.md aus SG-6. Die Entscheidung zum Ablageort (AC #1) wird vorgezogen, damit SG-5 die Signier-Konfiguration gleich passend anlegen kann.

2026-12-02: Ablageort mit dem Entwickler festgelegt (siehe Beschreibung). Die Art der Sicherung (AC #4) ist noch offen.

2026-12-02: Sicherung (AC #4) mit dem Entwickler entschieden: Keystore-Datei und alle Passwörter liegen in einer Passwortmanager-Datenbank, die regelmäßig auf einen getrennten Datenträger kopiert wird. Für das Master-Passwort gibt es eine zusätzliche Offline-Sicherung. Der Entwickler richtet den Passwortmanager selbst ein und legt die Einträge per Hand an. Offen bis zum Abschluss: die Sicherung in der Projektdoku (z. B. CLAUDE.md/README aus SG-6) beschreiben, ohne Pfade zur Datenbank oder Passwörter zu nennen.

2026-12-02: Schritte 1–4 umgesetzt: signingConfig in app/build.gradle.kts (nur aktiv, wenn alle vier SPRACHGARTEN_*-Properties gesetzt sind), Secret-Muster in .gitignore, Abschnitt „Secrets“ in CLAUDE.md. Geprüft ohne Properties: assembleDebug, testDebugUnitTest und assembleRelease grün, Release erzeugt app-release-unsigned.apk. Offen: Der Entwickler legt Keystore, gradle.properties und Passwortmanager-Eintrag per Hand an; danach Nachweis für AC #2 mit assembleRelease und apksigner verify.

2026-12-02: Der Entwickler hat Keystore, ~/.gradle/gradle.properties und den Passwortmanager-Eintrag mit Keystore-Anhang per Hand angelegt und die Datenbank gesichert. Nachweis AC #2: assembleRelease erzeugt app-release.apk; apksigner verify meldet „Verifies“, v2-Signatur, ein Signer, DN CN=Sprachgarten, RSA 4096. Im Projektordner liegen keine .jks/.keystore/.p12/.env-Dateien und keine Secret-Werte. Claude Code hat nur die Existenz der Dateien geprüft, nicht ihren Inhalt.
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Secrets-Grundhygiene für den MVP umgesetzt.

- app/build.gradle.kts: signingConfig „release“ aus den Gradle-Properties SPRACHGARTEN_STORE_FILE/_STORE_PASSWORD/_KEY_ALIAS/_KEY_PASSWORD (in ~/.gradle/gradle.properties). Ohne diese Properties bleibt der Release-Build unsigniert, Debug-Build und Tests laufen ohne Secrets (Voraussetzung für CI in SG-9).
- .gitignore: *.jks, *.keystore, *.p12, *.pem, *.kdbx, .env, .env.* als Absicherung gegen Versehen.
- CLAUDE.md: Abschnitt „Secrets“ mit Regeln (nie im Projektordner, nur der Entwickler legt sie ab, Claude Code liest/erzeugt keine), Ablageort, Sicherung über Passwortmanager plus getrennten Datenträger, Verweis auf E16 für KI-/TTS-Keys nach dem MVP.

Prüfung: assembleDebug, testDebugUnitTest und assembleRelease ohne Properties grün (unsignierte APK). Mit Properties signierte app-release.apk, apksigner verify erfolgreich (v2, CN=Sprachgarten, RSA 4096).

Folgearbeiten: Leseverbote für Secret-Pfade in SG-8; Klarnamen in Beschreibung und AC dieses Tasks werden in SG-4.1 neutralisiert.
<!-- SECTION:FINAL_SUMMARY:END -->
