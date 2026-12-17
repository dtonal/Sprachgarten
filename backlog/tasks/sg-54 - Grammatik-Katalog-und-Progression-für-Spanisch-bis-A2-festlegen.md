---
id: SG-54
title: Grammatik-Katalog und Progression für Spanisch bis A2 festlegen
status: To Do
assignee: []
created_date: '2026-12-17T10:45:02Z'
labels:
  - konzept
  - lernlogik
milestone: m-2
dependencies: []
documentation:
  - backlog/docs/konzept/doc-1 - Sprachgarten-–-Konzeptentwurf.md
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - backlog/docs/konzept/doc-6 - Sprachgarten-–-Datenquellen-für-das-Lexikon.md
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
priority: high
type: spike
ordinal: 45000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Bisher lernt die App nur Wörter. Beim Sprachenlernen gibt es aber übergeordnete Konzepte wie Zeitformen, Verneinung, Fragen, Wortstellung oder Kongruenz. Ohne einen Katalog dieser Konzepte weiß die App nicht, welche Grammatik ein Satz voraussetzt, was der Lernende schon kann und was als Nächstes dran ist. Die erste Nutzung (SG-28) hat das gezeigt: Lückensätze verlangten Zeitformen, die nie eingeführt waren (Übergangslösung SG-47). doc-1 (Abschnitte 5, 8.6, 10) und doc-2 (Abschnitt 5) sehen Grammatik als eigene Wissenseinheiten und einen Grammatik-Katalog pro Sprachmodul vor. Dieser Spike legt den Katalog fest. SG-48 baut darauf das Modell der Lerneinheiten.

Vorläufige Entscheidungen des Entwicklers (17.12.2026):
- **Mischform:** Die App schlägt die nächste Einheit vor, führt sie mit einer kurzen Einführungskarte ein (Regel, Tabelle, Beispiele mit bekannten Wörtern) und übt sie danach. „Kenne ich schon“ führt zu einem kurzen Check. Ausführliche Grammatik-Erklärungen bleiben außerhalb der App.
- **Feiner Zuschnitt:** Eine Einheit ist ein klar abgegrenztes Muster, z. B. „Verneinung mit *no*“, „doppelte Verneinung *no … nada/nunca*“, „Indefinido regelmäßig“. Für Spanisch bis A2 sind etwa 30 bis 50 Einheiten zu erwarten.
- **Einführungskarten** entstehen vorab per LLM, werden vom Entwickler geprüft und mit der Lexikon-DB ausgeliefert (Muster doc-3 E15). Die Karten selbst sind nicht Teil dieses Spikes.
- **Alles neu einführen:** Auch Basis-Einheiten (z. B. Präsens regelmäßig, Aussagesatz) werden eingeführt, unabhängig vom vorhandenen Lernstand.

Mögliche Quellen und Kriterien, im Spike zu prüfen:
- Der GER selbst ist sprachneutral und listet keine Grammatik pro Niveau. Für Spanisch ist das Grammatikinventar des Plan Curricular des Instituto Cervantes (A1, A2) das naheliegende Rückgrat. Es ist urheberrechtlich geschützt, also nur als Orientierung nutzen und alles selbst formulieren. Die Lizenzfrage wird wie in doc-6 festgehalten.
- Lehrwerke für A1/A2 als Gegenprobe für Reihenfolge und Zuschnitt, ebenfalls nur als Orientierung.
- Datengestützte Priorisierung: welche Zeitformen und Strukturen in den Sätzen des eigenen Lexikons und in Texten in einfacher Sprache (doc-1 Abschnitt 7) häufig vorkommen.
- Lernziel von Person A (doc-2 Abschnitt 2): Alltag, später Zeitungstexte und Gespräche.
- Für Schwedisch gibt es vermutlich kein gleichwertiges Inventar; zu prüfen sind z. B. die Kurspläne für SFI. Für Schwedisch genügt hier eine Skizze, die zeigt, dass der Aufbau des Katalogs passt (doc-2 Abschnitt 7: Kern bleibt sprachunabhängig).

Datenschutz: Echte Lexikon-Daten bleiben privat (doc-6 Q5). Eine Auswertung ihrer Sätze kommt nur als Zahlen ins Repo, ohne Lexikon-Inhalte.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Der Katalog der Grammatik-Einheiten für Spanisch bis A2 ist festgelegt: je Einheit Name, Typ (Form, Satzbau oder Kongruenz), Niveau, vorausgesetzte Einheiten und ein Beispiel
- [ ] #2 Die Reihenfolge der Einheiten (Progression) ist festgelegt und begründet mit Referenzinventar, Häufigkeit in den eigenen Daten und dem Lernziel von Person A
- [ ] #3 Die Einheiten, die die heutigen Sätze des Startpakets voraussetzen (Basis-Einheiten), sind benannt
- [ ] #4 Die genutzten Quellen und ihre Lizenzen sind geprüft und dokumentiert; keine geschützten Texte sind übernommen
- [ ] #5 Eine Skizze mit einigen A1-Einheiten für Schwedisch (u. a. Verbzweitstellung, Verneinung mit inte, en/ett) zeigt, dass der Aufbau des Katalogs passt
- [ ] #6 Das Ergebnis steht im neuen Konzeptdokument zur Grammatik, das SG-48 fortschreibt; doc-1 und doc-2 verweisen darauf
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
