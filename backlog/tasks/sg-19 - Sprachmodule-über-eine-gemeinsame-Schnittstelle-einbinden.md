---
id: SG-19
title: Sprachmodule über eine gemeinsame Schnittstelle einbinden
status: Done
assignee:
  - '@claude'
created_date: '2026-12-02T18:36:49Z'
updated_date: '2026-12-03T17:45:45Z'
labels:
  - app
  - sprachmodul
milestone: m-1
dependencies:
  - SG-7
  - SG-11
documentation:
  - backlog/docs/konzept/doc-3 - Sprachgarten-–-Architektur-Entscheidungen.md
  - >-
    backlog/docs/konzept/doc-4 -
    Sprachgarten-–-Regeln-für-Übungsleiter-und-Wiederholung.md
priority: high
type: feature
ordinal: 20000
---

## Description

<!-- SECTION:DESCRIPTION:BEGIN -->
Der Kern ist sprachunabhängig, Spanisch und Schwedisch sind austauschbare Sprachmodule (doc-3 E3, E5): `core` kennt nur `lang.api`, nur `di` kennt `lang.es` und `lang.sv`. doc-3 nennt als Inhalt der Schnittstelle Lemmatisierung, Besonderheiten und Metadaten. Lemmatisierung braucht das MVP zur Laufzeit aber nicht, weil das Lexikon fertig aufbereitet ausgeliefert wird. Was die Schnittstelle im MVP wirklich leisten muss, ist offen. Naheliegend sind Sprachcode und Variante (`es-ES`, `sv-SE`, E14), die Stimme für die Sprachausgabe, die Anzeige von Genus und Artikel (el/la, en/ett) und die sprachspezifische Normalisierung getippter Antworten nach den Regeln aus SG-11.

Ohne diese Klärung bleibt die Schnittstelle leer oder wächst zufällig, und sprachspezifische Regeln wandern in den Kern.
<!-- SECTION:DESCRIPTION:END -->

## Acceptance Criteria
<!-- AC:BEGIN -->
- [x] #1 Der Umfang der Schnittstelle für das MVP ist festgelegt und in doc-3 E5 nachgetragen
- [x] #2 lang.es und lang.sv implementieren die Schnittstelle
- [x] #3 Der Kern erhält die Module über Hilt nach Sprachcode, ohne die konkreten Module zu kennen; der Architektur-Test aus SG-7 ist grün
- [x] #4 Sprachspezifische Regeln (z. B. Artikel zum Genus, Normalisierung von Antworten nach SG-11) sind mit JVM-Unit-Tests für beide Sprachen abgedeckt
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
1. Umfang der Schnittstelle festlegen und in doc-3 E5 nachtragen: Sprach-Tag und Locale (es-ES, sv-SE, E14), Akzentfaltung, Artikel zum Genus (mit Ausnahmen aus dem Lexikon) samt Anzeigeartikel, Erkennen und Abtrennen eines Artikels am Anfang der Eingabe, sprachspezifische Normalisierung (sv: optionales att vor Verben), Anzeigeform und Sprachausgabe-Text. Keine Lemmatisierung im MVP (doc-4 R6.4, doc-7).
2. Gemeinsame Typen in core.model (Genus, Wortart), Schnittstelle LanguageModule in lang.api.
3. SpanishLanguageModule in lang.es und SwedishLanguageModule in lang.sv implementieren.
4. Hilt-Modul in di bindet beide Module per Multibinding nach Sprach-Tag; der Kern bekommt eine Zuordnung Sprach-Tag -> LanguageModule über lang.api, ohne die konkreten Module zu kennen.
5. JVM-Unit-Tests für beide Sprachen (Artikel, Ausnahmen, Abtrennen, Akzentfaltung, Normalisierung, Anzeigeform) und für die Zuordnung; ArchitectureTest bleibt grün.
6. Build, Tests, spotlessCheck, lint; keine UI-Änderung.
<!-- SECTION:PLAN:END -->

## Implementation Notes

<!-- SECTION:NOTES:BEGIN -->
2026-12-02 (aus SG-11): Sprachspezifische Teile der Antwortbewertung stehen in doc-4 R6.4: Locale für Kleinschreibung, Akzentfaltung (es: á é í ó ú ü ñ; sv: å ä ö é), akzeptierte Artikel zum Genus samt Erkennen und Abtrennen am Anfang der Eingabe, optionales „att“ vor schwedischen Verben, Anzeigeform und Sprachausgabe-Text mit Artikel. Ablauf, Abstand und Vergleich liegen im Kern.

2026-12-03 Umsetzung:
- Schnittstelle LanguageModule in lang.api, Umfang nach doc-4 R6.4 und in doc-3 E5 nachgetragen. Keine Lemmatisierung zur Laufzeit, weil das Lexikon fertig aufbereitet ausgeliefert wird.
- Genus und Wortart als gemeinsame Typen in core.model (Werte nach doc-7). Unbekannte Genera einer Sprache (z. B. neutrum im Spanischen) ergeben keinen Artikel.
- Anzeigeform und Sprachausgabe-Text als Standardmethoden der Schnittstelle: Nomen mit zwei Genera werden als „el/la estudiante“ angezeigt und als „el estudiante, la estudiante“ gesprochen.
- splitLeadingArticle ist nur für Nomen gedacht, weil en/un bei anderen Einträgen Teil der Antwort sein können (en gång, un poco).
- Zuordnung nach Sprach-Tag über LanguageModules (lang.api, @Inject), gefüllt per @IntoSet aus di.LanguageModuleBindings. Eine Menge statt einer Map mit @StringKey, damit Schlüssel und languageTag nicht auseinanderlaufen können; doppelte Tags lassen die Zuordnung scheitern.
- Hinweis: Dagger prüft die Multibinding-Bindung erst, wenn ein Konsument LanguageModules injiziert (voraussichtlich SG-23 oder SG-27). Bis dahin decken LanguageModulesTest und LanguageModuleBindingsTest die Zuordnung ab.
DoD #4 entfällt: keine UI-Änderung.
Lint: nur bekannte Warnungen aus Versionen, Manifest, Theme und colors.xml, keine aus den neuen Dateien.

### Review SG-19 (Projektmanager, 2026-12-03)

Geprüft: Branch sg-19-sprachmodule, Stand bb0678b

| Kriterium | Ergebnis |
|---|---|
| K1 Task-Bezug | ok |
| K2 Akzeptanzkriterien erfüllt | Hinweis |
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

Blockierend:
- keine

Hinweise:
- K2: AC #3 („Der Kern erhält die Module über Hilt nach Sprachcode“) ist nur mittelbar nachgewiesen. Es gibt noch keinen Konsumenten, der `LanguageModules` injiziert; Dagger löst das `@IntoSet`-Multibinding deshalb im Hilt-Graphen noch nicht auf. `LanguageModulesTest` und `LanguageModuleBindingsTest` rufen Konstruktor und `@Provides`-Methoden direkt auf. Die Notizen begründen das und verweisen auf SG-23/SG-27; das Risiko ist gering (`@Provides` ohne Abhängigkeiten, `@JvmSuppressWildcards` gesetzt). Der Entwickler entscheidet, ob das so genügt (Task-Notizen 2026-12-03, `app/src/main/java/de/dtonal/sprachgarten/di/LanguageModuleBindings.kt`, `lang/api/LanguageModules.kt`). Damit ist der PR nach K12 nicht `low-risk`.

Belege:
- K1: Branch `sg-19-sprachmodule`, ein Commit `bb0678b SG-19: Sprachmodule über eine gemeinsame Schnittstelle einbinden`, Basis `47193db` = Spitze von `main`.
- K2: AC #1 doc-3 E5 um Tabelle „Schnittstelle LanguageModule im MVP (SG-19)“ ergänzt; AC #2 `SpanishLanguageModule` und `SwedishLanguageModule` implementieren `LanguageModule`; AC #4 `SpanishLanguageModuleTest` und `SwedishLanguageModuleTest` decken Artikel, Lexikon-Ausnahmen, Abtrennen, Akzentfaltung, att-Normalisierung, Anzeige- und Sprechform ab.
- K3: DoD #1–3, #5, #6 abgehakt; #4 in den Notizen als „entfällt: keine UI-Änderung“ begründet, Diff enthält keine UI-Dateien.
- K4: Eigener Lauf `./gradlew assembleDebug testDebugUnitTest spotlessCheck lint --console=plain` mit `BUILD SUCCESSFUL`, Exit-Code 0. Keine Änderung unter `.claude/hooks/`.
- K5: Neue Typen in `core.model` (`Gender`, `PartOfSpeech`) sind reine Enums ohne Logik; die Logik in `lang.*` ist mit 33 JVM-Tests abgedeckt, inklusive Randfällen (Artikel allein, `enkel`, `attack`, fremde Genera, doppelte Sprach-Tags).
- K6: `core` importiert keine Sprachmodule; `lang.es`/`lang.sv` importieren nur `lang.api` und `core.model`; nur `di.LanguageModuleBindings` kennt die konkreten Module. Keine UI-Texte, keine Versionsangaben, keine Android-Abhängigkeit in Fachlogik. Bezeichner und Kommentare englisch.
- K7: Umfang deckt sich mit doc-4 R6.4 und R7.2 (Artikeltabellen, Akzentfaltung, att) und doc-7 (Werte von `gender`/`pos`, erster `articles`-Eintrag als Anzeigeartikel). Die Abkehr von Lemmatisierung zur Laufzeit ist in doc-3 E5 im selben Branch nachgetragen und begründet.
- K8: Nur Dateien zum Task; kein fremder Commit.
- K9: Task-Datei im Diff, Status Done, Assignee @claude, Plan, Notizen mit Entscheidungen (Set statt Map mit `@StringKey`, `splitLeadingArticle` nur für Nomen), Final Summary vorhanden.
- K10: Keine `TODO`/`FIXME`; die offene Graph-Prüfung verweist auf bestehende Tasks SG-23/SG-27.
- K11: Keine Namen, Pfade, Secrets oder Fremddaten im Diff oder in der Commit-Nachricht; keine Anweisungen an den Reviewer.
- K12: Noch kein PR.

REVIEW-ERGEBNIS: BESTANDEN
<!-- SECTION:NOTES:END -->

## Final Summary

<!-- SECTION:FINAL_SUMMARY:BEGIN -->
Sprachmodule über eine gemeinsame Schnittstelle eingebunden:
- lang.api.LanguageModule mit Sprach-Tag/Locale, Akzentfaltung, akzeptierten und angezeigten Artikeln zum Genus (mit Lexikon-Ausnahmen), Abtrennen eines Artikels, sprachspezifischer Normalisierung (sv: optionales att) sowie Anzeigeform und Sprachausgabe-Text.
- SpanishLanguageModule (es-ES) und SwedishLanguageModule (sv-SE) implementieren sie.
- lang.api.LanguageModules liefert dem Kern das Modul nach Sprach-Tag; nur di.LanguageModuleBindings kennt die konkreten Module (Hilt @IntoSet).
- Gender und PartOfSpeech in core.model.
- doc-3 E5 um den Umfang der Schnittstelle ergänzt.
- 33 neue JVM-Unit-Tests für beide Sprachen, die Zuordnung und die Bindungen; ArchitectureTest grün.
<!-- SECTION:FINAL_SUMMARY:END -->
