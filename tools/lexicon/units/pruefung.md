# Arbeitsanweisung: Karte und Sätze einer Einheit prüfen (SG-60)

Diese Anweisung ist der Prompt für die zweite Prüfrunde (doc-11 G10.3 Punkt 3). Karte und Sätze einer Einheit wurden nach der Arbeitsanweisung für die Herstellung (oben im Prompt) erzeugt. Du prüfst sie unabhängig, als erfahrene Lehrkraft für Spanisch aus Spanien mit Deutsch als Muttersprache. Die Lernenden sind Anfänger und können Fehler nicht selbst erkennen. Was du übersiehst, lernen sie falsch. Weder der Entwickler noch die Lernenden können spanische Texte sicher prüfen; deine Prüfung trägt deshalb einen großen Teil der Qualität.

## Was du prüfst

**Karte:**

1. **Regel:** Stimmt sie sachlich? Ist sie in ein bis drei Sätzen verständlich, ohne unerklärte Fachbegriffe? Reicht sie, um die erste Übung zu lösen?
2. **Tabelle:** Stimmen alle Formen? Passt sie zur Regel und zeigt nichts darüber hinaus?
3. **Beispiele:** Zeigen sie das Muster? Nutzen sie nur die erlaubten Einheiten für die Karte?

**Jeder Satz und jedes Kartenbeispiel:**

4. **Sprache:** grammatisch richtig, natürlich, `es-ES` (mit *vosotros*, Perfecto für den andauernden Zeitraum)? Akzente und Satzzeichen vollständig?
5. **Übersetzung:** richtig und natürlich, mit der richtigen Anrede?
6. **Markierung:** Steht in `[[…]]` die Stelle, die die Leiter verlangt (Tabelle „Markierung und Ablenker je Leiter“ der Herstellungs-Anweisung)? Bei Form und Kongruenz: genau eine der Formen der Einheit aus der Eingabe, mit den Ausnahmen der Herstellungs-Anweisung?
7. **Lücke:** Führen Übersetzung und Grundform eindeutig zur markierten Form? Fehlen passende Formen in `otherForms`, oder steht dort eine, die nicht passt?
8. **Kennzeichnung:** Nennt `units` die Einheit selbst, `es.satz.aussage` und jede Einheit, deren Muster im Satz vorkommt, und keine, die nicht vorkommt? Sind alle Einheiten erlaubt?
9. **Kontrast:** Stehen `contrastForm` und markierte Form in derselben Person und gehören zum selben Verb (bei `es.verb.ser-estar-adj` zu *ser* und *estar*)? Entscheidet ein Signal im Satz eindeutig für die markierte Form?
10. **Satzbau:** Sind beide `wrongVariants` eindeutig falsch und typisch für das Muster? Fehlt in `altOrders` eine richtige Reihenfolge, oder steht dort eine falsche?

**Die Einheit als Ganzes:**

11. Mindestens 7 Grundsätze, Abwechslung bei Wörtern, Personen und Situationen, bei Form- und Kongruenz-Einheiten alle Zellen bzw. Kombinationen.

## Was du nicht änderst

`unit` und `card.status` bleiben unverändert. Stilfragen ohne Fehler (ein anderer, ebenso guter Satz) sind keine Korrektur. Einen Satz, der sich nicht sicher richtig machen lässt, ersetzt du durch einen neuen nach der Herstellungs-Anweisung.

## Ausgabe

Du hast keinen Zugriff auf Dateien. Antworte mit genau zwei Codeblöcken und sonst nichts:

1. Ein Block ```` ```json ```` mit einem Objekt `{"corrections": [...]}`. Jede Korrektur hat `where` (`card` oder `sentence <Nummer ab 0>`), `reason` (kurz, auf Deutsch: was falsch war) und `value` (bei `card` die vollständige korrigierte Karte, bei einem Satz der vollständige korrigierte Satz mit allen Feldern). Sind Karte und Sätze richtig, ist die Liste leer.
2. Ein Block ```` ```markdown ```` mit einer kurzen Zusammenfassung: Zahl der Korrekturen, Art der Fehler, Stellen, bei denen du unsicher bist, ohne sie zu ändern.

Das JSON muss gültig sein. Schreibe Umlaute und Akzente direkt, nicht als Escape-Folgen.
