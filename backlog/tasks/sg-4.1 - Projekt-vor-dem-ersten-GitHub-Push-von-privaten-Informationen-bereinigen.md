---
id: SG-4.1
title: Projekt vor dem ersten GitHub-Push von privaten Informationen bereinigen
status: To Do
assignee: []
created_date: '2026-12-02T06:53:32Z'
updated_date: '2026-12-02T06:55:29Z'
labels:
  - setup
  - security
milestone: m-0
dependencies:
  - SG-6
parent_task_id: SG-4
priority: medium
type: chore
ordinal: 16000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Das Projekt soll mit SG-4 auf GitHub gesichert werden. Vorher muss sichergestellt sein, dass keine privaten Informationen in den Dateien oder in der Git-Historie stehen. Was einmal gepusht wurde, lässt sich praktisch nicht mehr zuverlässig zurückholen. Deshalb wird vor dem ersten Push geprüft und bereinigt.

Vorgabe des Entwicklers: Die Klarnamen des Entwicklers und seiner Partnerin (für die die schwedische Sprachrichtung gedacht ist) sollen nirgends im Repository auftauchen. Bekannt ist, dass der Vorname des Entwicklers bereits mehrfach in den Backlog-Dateien steht, z. B. in SG-3 („Person A legt Secrets …“). Die Namen werden durch neutrale Rollenbezeichnungen ersetzt (z. B. „der Entwickler“, „die Nutzerin“). Die Namen der beiden stehen absichtlich nur in diesem einen Satz, damit danach gesucht werden kann: Person A, Person B. Nach der Bereinigung wird auch dieser Satz neutralisiert.

Zu prüfen ist der gesamte Projektordner einschließlich backlog/ (Tasks, Dokumente, Konfiguration), CLAUDE.md, README, Code, Kommentare, Testdaten und Gradle-Dateien, außerdem die Git-Historie. Dazu gehören frühere Commits, Commit-Nachrichten sowie Name und E-Mail-Adresse des Autors in den Commit-Metadaten.

Neben den Namen gelten als privat: E-Mail-Adressen, Wohnort und Adressen, Arbeitgeber, Benutzernamen in absoluten Pfaden, Secrets und Passwörter (vgl. SG-3) sowie persönliche Hintergründe in Konzepttexten, die für die App nicht nötig sind.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Eine Suche über alle Dateien im Projektordner (inkl. backlog/) findet die Klarnamen des Entwicklers und seiner Partnerin nicht mehr, Groß-/Kleinschreibung egal
- [ ] #2 Eine Suche über die gesamte Git-Historie (Inhalte, Commit-Nachrichten, Autor- und Committer-Metadaten) findet weder die Klarnamen noch private E-Mail-Adressen
- [ ] #3 Git ist für dieses Repo so konfiguriert, dass künftige Commits einen neutralen Autornamen und die GitHub-noreply-Adresse verwenden
- [ ] #4 Die übrigen Kategorien privater Informationen aus der Beschreibung sind geprüft; Funde sind entfernt oder neutralisiert, oder der Entwickler hat sie ausdrücklich freigegeben
- [ ] #5 Bereinigte Backlog-Inhalte sind über die Backlog-MCP-Tools geändert, nicht per Hand in den Markdown-Dateien
- [ ] #6 In CLAUDE.md (SG-6) steht die Regel, dass keine Klarnamen oder anderen privaten Informationen in Projektdateien, Backlog oder Commits geschrieben werden
- [ ] #7 Das Ergebnis der Prüfung (was gefunden und wie bereinigt wurde, ohne die privaten Daten zu wiederholen) steht in den Implementation Notes; der erste Push in SG-4 erfolgt erst danach
<!-- AC:END -->

## Comments

<!-- COMMENTS:BEGIN -->
created: 2026-12-02T06:55:29Z

---

2026-12-02: Abhängigkeit auf SG-6 ergänzt, weil AC #6 die CLAUDE.md aus SG-6 braucht.

---
<!-- COMMENTS:END -->
