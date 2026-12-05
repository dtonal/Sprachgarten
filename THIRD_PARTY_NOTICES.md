# Fremde Inhalte und Lexikon-Daten

Der eigene Inhalt dieses Repositorys (Code, Dokumente, Backlog, selbst erstellte Testdaten) steht unter der Apache License 2.0, siehe [LICENSE](LICENSE) und [NOTICE](NOTICE). Die folgenden Inhalte fallen **nicht** unter diese Lizenz. Für sie gelten die Lizenzen ihrer Urheber.

## Lexikon-Daten

Die App nutzt Häufigkeitslisten aus zwei Fremdquellen. Weder die Quelldaten noch die daraus abgeleiteten Lexika liegen in diesem Repository; sie werden privat abgelegt (doc-6, doc-3 E19). Für sie gilt die Lizenz der jeweiligen Quelle, nicht die Apache License.

| Quelle | Sprache | Lizenz |
|---|---|---|
| Kelly-Liste, Språkbanken Text, Universität Göteborg | Schwedisch | CC BY 4.0 laut Downloadtabelle, CC BY-SA 3.0 laut Beschreibung der Seite |
| ELELex, CEFRLex-Projekt, CENTAL, UCLouvain | Spanisch | CC BY-NC-SA 4.0 |

Quellenangaben:

- Volodina, E. & Johansson Kokkinakis, S. (2012): *Introducing the Swedish Kelly-list, a new lexical e-resource for Swedish.* LREC 2012. DOI [10.23695/6act-rs25](https://doi.org/10.23695/6act-rs25). Quelle: <https://spraakbanken.gu.se/en/resources/kelly>
- ELELex, CEFRLex-Projekt, CENTAL, UCLouvain (T. François, B. De Cock). Quelle: <https://cental.uclouvain.be/cefrlex/elelex/download/>

Die Testdateien unter `tools/lexicon/tests/fixtures/` haben das Dateiformat dieser Quellen, enthalten aber selbst erstellte Werte und keine Daten aus den Quellen. Die Kurationslisten unter `tools/lexicon/curation/` sind ebenfalls selbst erstellt.

## Weitere fremde Dateien

| Datei | Herkunft | Lizenz |
|---|---|---|
| `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar` | Gradle Wrapper, Gradle Inc. | Apache License 2.0 |
| `app/src/main/res/mipmap-*/ic_launcher*`, `app/src/main/res/drawable/ic_launcher_*.xml` | Standard-Icon der Android-Studio-Projektvorlage | Apache License 2.0 |
| `app/src/main/res/drawable/ic_arrow_back.xml` | Icon „arrow_back“ aus Material Symbols, Google | Apache License 2.0 |

## Portierter Code: py-fsrs

Die FSRS-Wiederholungsplanung unter `app/src/main/java/de/dtonal/sprachgarten/core/srs/` ist eine Kotlin-Portierung von py-fsrs, die Tests unter `app/src/test/java/de/dtonal/sprachgarten/core/srs/FsrsSchedulerReferenceTest.kt` sind aus dessen Testfällen übertragen. Diese Dateien tragen einen Herkunftshinweis im Kopf. Für die übernommenen Teile gilt zusätzlich die MIT-Lizenz der Vorlage:

- Quelle: <https://github.com/open-spaced-repetition/py-fsrs>, Version v6.3.4 (Commit `cb8b14e`), umgesetzte Algorithmus-Version FSRS-6
- Lizenz: MIT
- In der App: unter „Quellen und Lizenzen“ als eigener Eintrag aus `app/aboutlibraries/` (SG-32). Bei einer neuen Vorlage-Version dort Version und Lizenztext anpassen.

```
MIT License

Copyright (c) 2022 Open Spaced Repetition

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
