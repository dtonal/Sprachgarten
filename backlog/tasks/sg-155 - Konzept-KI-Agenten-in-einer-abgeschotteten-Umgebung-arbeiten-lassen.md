---
id: SG-155
title: 'Konzept: KI-Agenten in einer abgeschotteten Umgebung arbeiten lassen'
status: In Progress
assignee:
  - '@claude'
created_date: '2026-12-29T15:49:44Z'
updated_date: '2026-12-29T16:53:37Z'
labels:
  - konzept
  - security
milestone: m-5
dependencies: []
documentation:
  - backlog/docs/konzept/doc-18 - Sprachgarten-–-Sandbox-für-KI-Agenten.md
priority: high
type: docs
ordinal: 151000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Claude Code und Codex laufen heute direkt unter Windows mit den Rechten des Entwicklers. Die vorhandenen Schutzregeln (Leseverbote, Rückfragen beim Löschen, Hooks) prüfen nur Befehlstexte und sind keine technische Grenze (SG-8, SG-36). Außerdem arbeiten die Agenten mit dem Admin-Login des Entwicklers auf GitHub, der den Branch-Schutz umgehen darf. Je selbstständiger die Agenten arbeiten, desto mehr hängt an ihrer Disziplin. Das Konzept legt fest, welche Umgebung die Agenten bekommen, was sie darin dürfen und wie Ergebnisse kontrolliert herauskommen.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Schutzziele und heutige Lücken sind mit Fundstellen beschrieben
- [ ] #2 Mögliche Umgebungen sind verglichen, eine ist mit Begründung und Rückfallweg empfohlen
- [ ] #3 Zugriffe der Agenten auf Dateien, Netz, Secrets und GitHub sind festgelegt
- [ ] #4 Der Weg eines Tasks vom Start bis zum Merge ist für die neue Umgebung beschrieben, einschließlich Emulator und Auslieferung
- [ ] #5 Ungeprüfte Annahmen sind als solche gekennzeichnet und einem Umsetzungs-Task zugeordnet
- [x] #6 Der Entwickler hat die offenen Entscheidungen im Dokument bestätigt oder geändert
- [x] #7 Die Entscheidungen F1 bis F4 in doc-18 B9 sind einzeln dokumentiert, einschließlich der Grenze für lokale Agentensitzungen.
<!-- AC:END -->

## Definition of Done
<!-- DOD:BEGIN -->
- [ ] #1 Keine privaten Informationen oder Secrets im Dokument (öffentliches Repo)
<!-- DOD:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-29: Entwurf als doc-18 angelegt, Umsetzungs-Tasks SG-155.1 bis SG-155.7 abgeleitet. Offen: Bestätigung der Entscheidungen F1 bis F3 (doc-18 B9) durch den Entwickler.

Review-Nachtrag zu doc-18 B2 bis B9. Die Bestätigung umfasst jetzt F1 bis F4. SG-155.4 kann nach SG-155.1 unabhängig vom Pilot laufen. Der heutige Review prüft K12-Zusatzregeln nur mit Label und liest doc-5 aus dem PR-Branch. SG-155.4 stellt beides um.

Am 29.12.2026 hat der Entwickler doc-18 B9 bestätigt. F1 erlaubt die Umstellung auf Docker Sandboxes nach erfolgreichem Pilot mit beiden Agenten. F2 legt das Maschinenkonto ohne Admin-Rechte unabhängig vom Pilot fest. F3 erweitert die Sperrliste gemäß B6. F4 schließt nach der Umstellung lokale Agentensitzungen auch für Konzeptarbeit und UI-Prüfungen aus.
<!-- SECTION:NOTES:END -->
