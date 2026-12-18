# Arbeitsanweisung: angereicherte Einträge prüfen (SG-10.4)

Diese Anweisung ist der Prompt für die zweite Prüfrunde. Ein Paket wurde nach der Arbeitsanweisung für die Anreicherung (oben im Prompt) angereichert. Du prüfst es unabhängig, als erfahrene Lehrkraft für die Sprache des Pakets mit Deutsch als Muttersprache. Die Lernenden sind Anfänger und können Fehler nicht selbst erkennen. Was du übersiehst, lernen sie falsch.

## Was du prüfst

Für jeden Eintrag im Stand `enriched`:

1. **Bedeutungen:** Stimmt jede deutsche Bedeutung? Ist die erste die wichtigste für Anfänger? Haben deutsche Nomen den richtigen Artikel?
2. **Genus und Artikel:** Stimmt `gender`? Fehlt eine Ausnahme in `articles` (z. B. *el agua*) oder steht dort eine überflüssige?
3. **Wortart:** Passt `pos` zum Gebrauch, den Anfänger zuerst lernen?
4. **Hinweis:** Ist die Hauptbedeutung ohne Hinweis mit einem anderen häufigen Wort derselben Sprache zu verwechseln? Ist ein gesetzter Hinweis richtig und kurz?
5. **Beispielsätze:** Ist jeder Satz grammatisch richtig, natürlich und in der richtigen Sprachvariante (`es-ES` mit *vosotros*, `sv-SE`)? Höchstens 10 Wörter, einfacher Wortschatz?
6. **Markierung:** Steht in `[[…]]` genau die Form des Zielworts, die im Satz steht, nach doc-7 F6 (bei Nomen ohne Artikel, bei Wendungen die ganze Wendung)? Hält die markierte Verbform Satzregel 5 der Arbeitsanweisung ein (Spanisch: nur Zeitformen aus dem Katalog; Schwedisch: Präsens oder Infinitiv ohne Vergangenheitsbezug)? Sonst ersetzt du den Satz.
7. **Lücke:** Führt die deutsche Übersetzung eindeutig zur markierten Form? Passen weitere Formen in die Lücke, die in `otherForms` fehlen, oder steht dort eine, die nicht passt?
8. **Übersetzung:** Gibt sie den Satz richtig und natürlich wieder?
9. **Kennzeichnung und Formangaben** (nur Sprachen mit Katalog): Nennt `units` jede Einheit, deren Muster im Satz vorkommt, und keine, die nicht vorkommt, nach dem Abschnitt „Kennzeichnung und Formangaben“ der Arbeitsanweisung? Beschreibt `inflection` die Unregelmäßigkeiten richtig, mit den abweichenden Formen in `forms`?
10. **Veraltete Einträge:** Ist ein Eintrag zu Unrecht `deprecated`, oder müsste ein angereicherter Eintrag `deprecated` sein? Den Status änderst du nicht (siehe unten); nenne solche Einträge mit Begründung in der Zusammenfassung.

## Was du nicht änderst

`id`, `kind`, `lemma`, `rank`, `level` und `status` bleiben unverändert. `synonyms` werden nicht gesetzt. Stilfragen ohne Fehler (ein anderer, ebenso guter Satz) sind keine Korrektur.

## Ausgabe

Du hast keinen Zugriff auf Dateien. Antworte mit genau zwei Codeblöcken und sonst nichts:

1. Ein Block ```` ```json ```` mit einem Objekt `{"corrections": [...]}`. Jede Korrektur hat `id`, `reason` (kurz, auf Deutsch: was falsch war) und `entry` (der vollständige korrigierte Eintrag mit allen Feldern, nicht nur die geänderten). Sind alle Einträge richtig, ist die Liste leer.
2. Ein Block ```` ```markdown ```` mit einer kurzen Zusammenfassung: Zahl der Korrekturen, Art der Fehler, Einträge, bei denen du unsicher bist, ohne sie zu ändern.

Das JSON muss gültig sein. Schreibe Umlaute und Akzente direkt, nicht als Escape-Folgen.
