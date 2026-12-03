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
