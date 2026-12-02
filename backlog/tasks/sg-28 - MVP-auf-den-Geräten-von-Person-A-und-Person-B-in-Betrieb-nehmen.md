---
id: SG-28
title: MVP auf den Geräten von Person A und Person B in Betrieb nehmen
status: To Do
assignee: []
created_date: '2026-12-02T18:38:09Z'
labels:
  - release
milestone: m-1
dependencies:
  - SG-10
  - SG-26
  - SG-27
documentation:
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
priority: high
type: task
ordinal: 29000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Das MVP ist erst erreicht, wenn beide Personen auf ihren eigenen Geräten damit lernen. Die App wird ohne Play Store als signierte Release-APK von Hand installiert (doc-2, SG-3). Die APK enthält das Lexikon und wird deshalb nirgends veröffentlicht, weder als GitHub-Release noch als Actions-Artefakt (doc-3 E19).

Zwei Zusagen aus der Architektur lassen sich erst mit echten Geräten belegen: Der Lernfortschritt übersteht ein App-Update, auch mit einer neuen Lexikon-Version (E7), und die App funktioniert vollständig offline (E18). Die Rückmeldungen der ersten Nutzung sind die Grundlage, um die Regeln aus SG-11 und SG-18 nachzujustieren.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Eine signierte Release-APK mit dem echten Lexikon (SG-10) ist lokal gebaut und nicht veröffentlicht
- [ ] #2 Die APK ist auf beiden Geräten installiert, und je Person wurde eine vollständige Sitzung ohne Netzverbindung durchlaufen
- [ ] #3 Ein Update über die installierte App mit geänderter Lexikon-Version ist getestet: Der Lernstand bleibt erhalten
- [ ] #4 Das Manifest der Release-APK enthält keine Internet-Berechtigung
- [ ] #5 Die Rückmeldungen von Person A und Person B nach der ersten Nutzungswoche sind als Folge-Tasks erfasst
<!-- AC:END -->
