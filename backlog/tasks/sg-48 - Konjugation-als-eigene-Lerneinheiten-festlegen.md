---
id: SG-48
title: Konjugation als eigene Lerneinheiten festlegen
status: To Do
assignee: []
created_date: '2026-12-17T06:27:48Z'
updated_date: '2026-12-17T06:27:59Z'
labels:
  - konzept
  - lernlogik
  - lexikon
milestone: m-2
dependencies: []
documentation:
  - backlog/docs/konzept/doc-1 - Sprachgarten-–-Konzeptentwurf.md
  - backlog/docs/konzept/doc-2 - Sprachgarten-–-Vision-MVP.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
  - >-
    backlog/docs/konzept/doc-7 -
    Sprachgarten-–-Austauschformat-für-Lexikon-Daten.md
  - >-
    backlog/docs/konzept/doc-8 -
    Sprachgarten-–-Regeln-für-Sitzungsplanung-und-Dosierung.md
priority: high
type: spike
ordinal: 45500
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Rückmeldung aus der ersten Nutzung (SG-28): Die App lernt Verben pro Lemma in der Grundform (doc-1 Abschnitt 5), prüft im Lückensatz (Stufe 4, doc-4 R8) aber die konjugierte Form, ohne die Konjugation je einzuführen. Eine falsche Form zählt als „falsch“ für das Wort: Das Verb fällt eine Stufe zurück und bekommt FSRS „Again“, obwohl das Wort bekannt ist und nur die Form fehlt. Damit misst das Lernermodell Wortwissen und Formwissen vermischt. SG-46 (Grundform als Hinweis) und SG-47 (Sätze nur im Präsens und Infinitiv) sind die Übergangslösung im MVP.

Entscheidungen des Entwicklers (17.12.2026):
- **Wort und Form sind zwei Lernziele** mit getrennten Lernständen. Grammatik als eigene Wissenseinheiten (doc-1 Abschnitt 5, doc-2 Abschnitt 5) wird vorgezogen, beginnend mit der Konjugation.
- **Die Leiter des Worts endet bei Verben bei Stufe 3** (ggf. mit einem Lückensatz, dessen Form der Infinitiv ist). Der Lückensatz mit konjugierter Form gehört zur Lerneinheit der Konjugation und nutzt nur Verben, die der Lernende schon kennt.
- **Reihenfolge:** Dieser Spike kommt vor den KI-Inhalten (SG-41) als erster Teil von m-2. KI-Inhalte aus dem eigenen Wortschatz brauchen auch das Wissen, welche Formen der Lernende schon kann, sonst entsteht dasselbe Problem neu.
- **Weitere Lexikon-Pakete (SG-34) warten** auf das neue Format, damit sie nicht ohne die nötigen Angaben angereichert und später erneut kostenpflichtig über die API nachbearbeitet werden müssen.

Skizze aus dem Vorschlag, im Spike zu prüfen und zu entscheiden:
- Einheiten nach Zeitform und Muster, z. B. „Präsens -ar regelmäßig“, „Präsens -er/-ir“, „Stammwechsel e→ie, o→ue“, „Unregelmäßige yo-Form“, „ser/estar/tener/ir“, „ir a + Infinitiv“, „Perfekt“, „Indefinido regelmäßig“. Progression angelehnt an A1/A2.
- Eigene Leiter je Einheit: Einführungskarte (Regel und Tabelle an einem bekannten Verb), Form erkennen (Auswahl), Form bilden (*hablar* · nosotros → ___), Form im Satz (Lücke mit Grundform als Hinweis). Eigener FSRS-Stand je Einheit.
- Freischaltung neuer Einheiten adaptiv wie die Dosierung neuer Wörter (doc-8): erst wenn die vorige Einheit sitzt und genug passende Verben bekannt sind.
- Daten (neue Formatversion, doc-7 F7): Zuordnung jedes Lückensatzes zu seiner Einheit, Formen jedes Verbs. Dann erkennt die App eine falsche Form desselben Verbs (*hablo* statt *hablé*) als Formfehler und protokolliert die Verwechslung.
- Herkunft der Formen: regelmäßige nach Regeln im Sprachmodul, unregelmäßige aus der Anreicherung oder einer frei lizenzierten Quelle (Lizenz prüfen, doc-6).
- Der Kern bleibt sprachunabhängig (doc-2 Abschnitt 7): Er kennt nur „Einheit mit Leiter“, die Einheiten liefern Lexikon und Sprachmodul. Schwedisch (Präsens auf -r, Präteritum) muss in dasselbe Modell passen.
- Übergang für vorhandenen Lernstand: Verben, die schon auf Stufe 4 stehen oder „sitzen“.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [ ] #1 Das Modell der Lerneinheiten für Konjugation ist festgelegt: Zuschnitt der Einheiten, Lernstand, Leiter mit Übungsarten je Stufe und Bewertung
- [ ] #2 Die erste Progression für Spanisch (Einheiten und Reihenfolge) ist festgelegt, und es ist gezeigt, dass Schwedisch in dasselbe Modell passt
- [ ] #3 Die Regeln für das Freischalten neuer Einheiten und ihren Einbau in Sitzungsplanung und Zeitbudget sind mit doc-8 abgestimmt
- [ ] #4 Die Bewertung im Lückensatz ist festgelegt: welche Antwort welchen Lernstand (Wort oder Einheit) ändert, und welche neuen Fehlerkategorien das Antwortprotokoll führt
- [ ] #5 Die Änderungen am Austauschformat (neue Formatversion) und die Herkunft der Verbformen sind festgelegt, inklusive Lizenzprüfung einer möglichen Fremdquelle
- [ ] #6 Der Übergang für vorhandenen Lernstand von Verben auf Stufe 4 ist festgelegt, ohne destruktive Migration der Lerner-DB
- [ ] #7 Die Regeln stehen in einem neuen Konzeptdokument; doc-4, doc-7 und doc-8 verweisen darauf und sind angepasst
- [ ] #8 Die Umsetzungs-Tasks sind im Meilenstein m-2 angelegt, und SG-34 hängt vom Task für die neue Formatversion ab statt von diesem Spike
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
