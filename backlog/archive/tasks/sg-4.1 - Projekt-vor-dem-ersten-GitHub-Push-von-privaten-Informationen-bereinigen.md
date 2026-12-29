---
id: SG-4.1
title: Projekt vor dem ersten GitHub-Push von privaten Informationen bereinigen
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T06:53:32Z'
updated_date: '2026-12-02T17:03:32Z'
labels:
  - setup
  - security
milestone: m-0
dependencies:
  - SG-6
modified_files:
  - CLAUDE.md
  - backlog/docs/konzept/doc-1 - Sprachgarten-–-Konzeptentwurf.md
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - backlog/tasks (SG-1, -2, -3, -5, -8, -10, -10.1, -10.4, -11, -16, -4.1)
parent_task_id: SG-4
priority: medium
type: chore
ordinal: 16000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Das Projekt soll mit SG-4 auf GitHub gesichert werden. Vorher muss sichergestellt sein, dass keine privaten Informationen in den Dateien oder in der Git-Historie stehen. Was einmal gepusht wurde, lässt sich praktisch nicht mehr zuverlässig zurückholen. Deshalb wird vor dem ersten Push geprüft und bereinigt.

Vorgabe des Entwicklers: Die Klarnamen der beiden Nutzer (Person A: Spanisch, zugleich Entwickler; Person B: Schwedisch) sollen nirgends im Repository auftauchen. Sie standen vorher mehrfach in Backlog-Tasks und Konzeptdokumenten und werden durch „Person A“ und „Person B“ ersetzt; wo es um die Rolle geht (z. B. Secrets in SG-3), steht „der Entwickler“.

Zu prüfen ist der gesamte Projektordner einschließlich backlog/ (Tasks, Dokumente, Konfiguration), CLAUDE.md, README, Code, Kommentare, Testdaten und Gradle-Dateien, außerdem die Git-Historie. Dazu gehören frühere Commits, Commit-Nachrichten sowie Name und E-Mail-Adresse des Autors in den Commit-Metadaten.

Neben den Namen gelten als privat: E-Mail-Adressen, Wohnort und Adressen, Arbeitgeber, Benutzernamen in absoluten Pfaden, Secrets und Passwörter (vgl. SG-3) sowie persönliche Hintergründe in Konzepttexten, die für die App nicht nötig sind.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Eine Suche über alle Dateien im Projektordner (inkl. backlog/) findet die Klarnamen von Person A und Person B nicht mehr, Groß-/Kleinschreibung egal
- [x] #2 Eine Suche über die gesamte Git-Historie (Inhalte, Commit-Nachrichten, Autor- und Committer-Metadaten) findet weder die Klarnamen noch private E-Mail-Adressen
- [x] #3 Git ist für dieses Repo so konfiguriert, dass künftige Commits einen neutralen Autornamen und die GitHub-noreply-Adresse verwenden
- [x] #4 Die übrigen Kategorien privater Informationen aus der Beschreibung sind geprüft; Funde sind entfernt oder neutralisiert, oder der Entwickler hat sie ausdrücklich freigegeben
- [x] #5 Bereinigte Backlog-Inhalte sind über die Backlog-MCP-Tools geändert, nicht per Hand in den Markdown-Dateien
- [x] #6 In CLAUDE.md (SG-6) steht die Regel, dass keine Klarnamen oder anderen privaten Informationen in Projektdateien, Backlog oder Commits geschrieben werden
- [x] #7 Das Ergebnis der Prüfung (was gefunden und wie bereinigt wurde, ohne die privaten Daten zu wiederholen) steht in den Implementation Notes; der erste Push in SG-4 erfolgt erst danach
<!-- AC:END -->

## Implementation Plan

<!-- SECTION:PLAN:BEGIN -->
Entscheidungen des Entwicklers (2026-12-02):
- Historie mit git filter-repo umschreiben (Commits bleiben einzeln erhalten).
- Klarnamen werden durch „Person A“ (Spanisch, Entwickler) und „Person B“ (Schwedisch) ersetzt.
- Git-Autor bleibt „dtonal“, E-Mail wird die GitHub-noreply-Adresse (repo-lokal gesetzt).
- Handle „dtonal“ im Package-Namen bleibt (freigegeben).
- Sicherungsdetails in SG-3 werden auf den generischen Stand von CLAUDE.md neutralisiert.
- Begründung zur Spanisch-Variante in doc-3 bleibt, neutral formuliert.

Schritte:
1. Branch sg-4-1-private-daten-bereinigen.
2. Alle betroffenen Tasks (SG-1, -2, -3, -5, -8, -10, -10.1, -10.4, -11, -16, -4.1) und Dokumente (doc-1, -2, -3) über die MCP-Tools neutralisieren.
3. Suche über den Projektordner (case-insensitive) muss leer sein.
4. git config (lokal) user.name/user.email setzen.
5. CLAUDE.md-Datenschutzregel prüfen (AC #6).
6. Commit SG-4.1.
7. git-filter-repo installieren, Historie mit --replace-text (Namen) und --mailmap (Autor/Committer) umschreiben.
8. Historie durchsuchen: Inhalte, Commit-Nachrichten, Autor/Committer-Metadaten; außerdem Reflog/alte Objekte entfernen (filter-repo erledigt das, danach prüfen).
9. Implementation Notes ohne private Daten schreiben.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-02: Bestandsaufnahme (ohne die Daten selbst zu wiederholen):
- Klarnamen beider Nutzer: 82 Treffer in 14 Dateien, ausschließlich unter backlog/ (Tasks SG-1, -2, -3, -5, -8, -10, -10.1, -10.4, -11, -16, -4.1; Dokumente doc-1, -2, -3). Keine Treffer in Code, Gradle-Dateien, CLAUDE.md oder Commit-Nachrichten.
- Git-Historie: alle 4 Commits enthielten die Namen im Inhalt; Autor und Committer aller Commits trugen eine private E-Mail-Adresse. Kein Remote, keine Tags, kein Stash.
- E-Mail-Adressen, Wohnort, Arbeitgeber, Secrets in Dateien: keine Funde. Absolute Pfade nur als %USERPROFILE% bzw. ~.
- Persönliche Details: konkrete Sicherungsorganisation des Signierschlüssels in SG-3/SG-8 (Produktname des Passwortmanagers, Datenträger, Aufbewahrungsort des Master-Passworts).
- Handle „dtonal“ im Package-Namen de.dtonal.sprachgarten und als Git-Autorname.

Entscheidungen des Entwicklers: Namen → „Person A“ (Spanisch, Entwickler) / „Person B“ (Schwedisch), in Rollenkontexten „der Entwickler“; Handle „dtonal“ bleibt (freigegeben); Sicherungsdetails werden neutralisiert; Begründung zur es-ES-Wahl in doc-3 bleibt neutral formuliert; Historie per git filter-repo.

Bereinigung:
- Alle Tasks und doc-1/-2/-3 über task_edit bzw. document_update geändert (keine Handbearbeitung). Diffs der Dokumente geprüft: nur die betroffenen Zeilen und updated_date geändert.
- SG-3/SG-8: Sicherung nur noch generisch beschrieben (Passwortmanager-Datenbank, Kopie auf getrenntem Datenträger, Offline-Sicherung des Master-Passworts).
- CLAUDE.md: Datenschutzregel um die Rollenbezeichnungen Person A / Person B ergänzt (Regel selbst bestand seit SG-3).
- Repo-lokale Git-Konfiguration: user.name dtonal, user.email = GitHub-noreply-Adresse (aus der öffentlichen Account-ID abgeleitet). Die globale Konfiguration bleibt unverändert.
- Historie: git-filter-repo (pip --user) mit --replace-text und --replace-message (Namen, Sicherungsdetails) sowie --mailmap (private Adresse → noreply). Alle 5 Commits einzeln erhalten, neue Hashes; main und Task-Branch umgeschrieben.

Nachweise:
- git grep (case-insensitive) über den Projektordner inkl. untracked und ignorierter Dateien (ohne build/.gradle): keine Treffer für Namen, private E-Mail, Passwortmanager-Produktnamen.
- Alle Commits: git grep pro Commit ohne Treffer; alle Objekte im Repo (git cat-file --batch-all-objects) ohne Treffer; Autor/Committer/Nachrichten ohne Treffer; keine refs/original, Reflog und Stash leer.
- Ersetzungen auf Teilwort-Artefakte geprüft: keine.

Damit kann der erste Push in SG-4 erfolgen.
<!-- SECTION:NOTES:END -->

## Comments

<!-- COMMENTS:BEGIN -->
created: 2026-12-02T06:55:29Z

---

2026-12-02: Abhängigkeit auf SG-6 ergänzt, weil AC #6 die CLAUDE.md aus SG-6 braucht.

---
<!-- COMMENTS:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Projekt und Git-Historie vor dem ersten GitHub-Push von privaten Informationen bereinigt.

- Klarnamen in 11 Tasks und 3 Konzeptdokumenten über die Backlog-MCP-Tools durch „Person A“/„Person B“ bzw. „der Entwickler“ ersetzt.
- Sicherungsdetails des Signierschlüssels (SG-3, SG-8) auf eine generische Beschreibung reduziert.
- CLAUDE.md: Datenschutzregel nennt jetzt die Rollenbezeichnungen.
- Git: repo-lokal Autor „dtonal“ mit GitHub-noreply-Adresse; Historie mit git filter-repo umgeschrieben (Inhalte, Nachrichten, Autor/Committer), alle Commits einzeln erhalten.

Verifikation: Suchen über Projektordner, jeden Commit, alle Git-Objekte und die Commit-Metadaten ohne Treffer; Reflog leer, keine Backup-Refs.

Hinweise: Die globale Git-Konfiguration des Entwicklers enthält weiterhin die private Adresse; in anderen Repos gilt sie weiter. Auf GitHub sollten „Keep my email addresses private“ und „Block command line pushes that expose my email“ aktiviert werden. Commit-Hashes haben sich geändert.
<!-- SECTION:FINAL_SUMMARY:END -->
