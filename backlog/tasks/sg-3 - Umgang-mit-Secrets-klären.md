---
id: SG-3
title: Umgang mit Secrets klären
status: To Do
assignee: []
created_date: '2026-12-01T18:42:51Z'
updated_date: '2026-12-02T05:57:41Z'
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
priority: high
type: task
ordinal: 3000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Secrets dürfen nicht nur nicht ins Repository, sie dürfen gar nicht erst im Projektordner liegen. Claude Code arbeitet direkt in diesem Ordner und kann alles lesen, was dort liegt. Gelesene Inhalte landen im Gesprächsverlauf, könnten versehentlich in Ausgaben oder Logs auftauchen oder über manipulierte Inhalte abfließen. Ein .gitignore-Eintrag schützt davor nicht.

Im MVP gibt es laut doc-3 keinen KI-API-Key (E15, E18). Das einzige echte Secret ist der Signierschlüssel für die APK samt Passwörtern. Geht er verloren, lassen sich keine Updates mehr installieren; die App müsste neu installiert werden. Wie Keys für KI und Cloud-Sprachausgabe nach dem MVP verwaltet werden, wird mit E16 entschieden.

Person A legt Secrets immer selbst per Hand ab. Claude Code erzeugt, liest oder verschiebt keine Secrets.

Festgelegter Ablageort (2026-12-02, mit Person A):
- Keystore-Datei: %USERPROFILE%\.android-signing\sprachgarten-release.jks
- Passwörter und Pfad: %USERPROFILE%\.gradle\gradle.properties mit den Einträgen SPRACHGARTEN_STORE_FILE, SPRACHGARTEN_STORE_PASSWORD, SPRACHGARTEN_KEY_ALIAS, SPRACHGARTEN_KEY_PASSWORD. Gradle liest sie beim Bauen; im Projekt stehen nur die Namen.
- Gebaut wird nur auf dem Windows-Rechner des Entwicklers. Das Benutzerverzeichnis wird nicht in eine Cloud synchronisiert.
- Eigener Release-Schlüssel statt Debug-Schlüssel, damit Updates auch nach einem Rechnerwechsel installierbar bleiben.
- local.properties enthält nur den SDK-Pfad und ist kein Secret.

Als Zusatzschutz sollen Leseverbote in den Claude-Code-Berechtigungen dienen (SG-8): ~/.android-signing/**, ~/.gradle/gradle.properties, *.jks, *.keystore. Sie sind keine harte Garantie; der eigentliche Schutz ist die Ablage außerhalb des Projektordners.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Der Ablageort für Secrets außerhalb des Projektordners ist mit Person A festgelegt und dokumentiert
- [ ] #2 Der Build liest Signierschlüssel und Passwörter von diesem Ort, ohne dass Secrets im Projektordner liegen
- [ ] #3 Die Regeln „Secrets liegen nie im Projektordner“ und „Secrets legt nur Person A per Hand ab, Claude Code erzeugt oder liest sie nicht“ sind dort dokumentiert, wo Claude Code sie liest (z. B. CLAUDE.md aus SG-6)
- [ ] #4 Die Sicherung des Signierschlüssels (z. B. Kopie an einem zweiten Ort) ist beschrieben
- [ ] #5 .gitignore enthält zusätzlich typische Secret-Dateien (z. B. *.jks, *.keystore, .env) als Absicherung gegen Versehen
- [ ] #6 Dokumentiert ist: Die Verwaltung von KI- und TTS-Keys nach dem MVP wird mit E16 in doc-3 entschieden
<!-- AC:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
Bezug zum Konzeptentwurf doc-1: Die skizzierte Textquellen-Pipeline (Abschnitt 7) braucht ohnehin ein Backend. Damit liegt nahe, LLM-Aufrufe ebenfalls darüber laufen zu lassen, sodass der Key nicht in der APK liegt. Noch keine Entscheidung.

2026-12-01 (aus SG-2, doc-3 E13/E15): Im MVP gibt es keinen KI-API-Key – weder in der App noch in den Tools, weil die Lexikon-Anreicherung direkt über Claude Code läuft. Nach dem MVP sollen LLM- und Cloud-TTS-Aufrufe über ein eigenes Backend laufen, damit kein Key in der APK liegt.

2026-12-01 (aus SG-2, doc-3 E16): Die Frage Backend/Proxy wird nicht jetzt entschieden, sondern erst, wenn nach dem MVP die erste KI-Funktion ansteht. Mögliche Wege (Key in der App mit Ausgabenlimit, schlanker Weiterleitungsdienst, eigenes Backend) stehen in doc-3. Im MVP betrifft SG-3 damit nur die Grundhygiene. Beschreibung und AC #3 sollten vor Bearbeitung mit Person A daran angepasst werden.

2026-12-02: Mit Person A an doc-3 angepasst: Im MVP kein KI-Key, Backend/Proxy-Frage nach E16 vertagt. Task deckt nur noch Grundhygiene ab; alte AC zu Key-Einbindung und Backend/Proxy-Decision ersetzt.

2026-12-02: Mit Person A umgebaut: Regel ist jetzt „Secrets liegen nie im Projektordner“ (nicht nur „nie im Repo“), weil Claude Code alles im Projektordner lesen kann. Signierschlüssel als einziges MVP-Secret aufgenommen. Person A legt Secrets selbst per Hand ab; Ort wird noch festgelegt. Leseverbote als Zusatzschutz in SG-8 vermerkt. Titel von „Umgang mit API-Keys und Secrets klären“ in „Umgang mit Secrets klären“ geändert.

2026-12-02: Abhängigkeiten auf SG-5 und SG-6 ergänzt. AC #2 braucht das Gradle-Projekt aus SG-5, AC #3 braucht die CLAUDE.md aus SG-6. Die Entscheidung zum Ablageort (AC #1) wird vorgezogen, damit SG-5 die Signier-Konfiguration gleich passend anlegen kann.

2026-12-02: Ablageort mit Person A festgelegt (siehe Beschreibung). die Art der Sicherung (AC #4) ist noch offen.

2026-12-02: Sicherung (AC #4) mit Person A entschieden: Keystore-Datei (als Anhang) und alle Passwörter liegen in einer Passwortmanager-Datenbank, die regelmäßig auf einen getrennten Datenträger kopiert wird. Für das Master-Passwort gibt es eine zusätzliche Offline-Sicherung. Person A richtet Passwortmanager selbst ein und legt die Einträge per Hand an. Offen bis zum Abschluss: die Sicherung in der Projektdoku (z. B. CLAUDE.md/README aus SG-6) beschreiben, ohne Pfade zur Datenbank oder Passwörter zu nennen.
<!-- SECTION:NOTES:END -->
