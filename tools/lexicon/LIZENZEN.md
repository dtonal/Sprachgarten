# Lizenzen der Lexikon-Daten

Diese Datei liegt im privaten Lexikon-Ordner und in jeder Sicherung neben den Daten (SG-10.6).
`backup.py` kopiert sie aus `tools/lexicon/LIZENZEN.md` im Repository. Quelle ist doc-6
(Q1, Q2, Q5, Q6) im Sprachgarten-Repository.

Die Daten sind privat abgelegt (doc-6 Q5). Weitergegeben werden sie nur an Person A, Person B
und den Entwickler. Die Sicherung ist nicht öffentlich und nicht per Link freigegeben.

## Quellen

| Quelle | Sprache | Datei | Lizenz | Weitergabe im öffentlichen Repo |
|---|---|---|---|---|
| ELELex (CEFRLex, CENTAL, UCLouvain) | Spanisch | `sources/ELELex.tsv` | CC BY-NC-SA 4.0 | ja, nicht kommerziell, Quellenangabe, abgeleitetes Lexikon unter CC BY-NC-SA 4.0 |
| Kelly-Liste (Språkbanken Text) | Schwedisch | `sources/kelly.xml` | CC BY-SA 3.0 (Downloadtabelle: CC BY 4.0, Beschreibungstext zusätzlich LGPL 3.0) | ja, Quellenangabe, bei CC BY-SA 3.0 Weitergabe unter gleicher Lizenz |
| LLM-Ausgaben (SG-10.4) | beide | `lexicon/*.json` | keine Einschränkung | ja |
| Jehle-Verbdatenbank (Fred Jehle, zusammengestellt von B. Ghidinelli) | Spanisch | `sources/jehle_verb_database.csv` | CC BY-NC-SA 3.0 | nicht vorgesehen; nur zur Prüfung der Verbformen im Werkzeug (SG-58), Daten gehen nicht in die App |

Bei der Kelly-Liste nennen die Downloadtabelle (CC BY 4.0) und der Beschreibungstext der Seite
(CC BY-SA 3.0, LGPL 3.0) verschiedene Lizenzen. Vorsichtshalber gilt CC BY-SA 3.0.

Die Rohlisten unter `lexicon/` sind aus diesen Quellen abgeleitet. Für sie gelten die Lizenzen
der jeweiligen Quelle: `es.json` unter CC BY-NC-SA 4.0, `sv.json` unter CC BY-SA 3.0.

## Quellenangaben

- ELELex: ELELex, CEFRLex project, CENTAL, UCLouvain (T. François, B. De Cock).
  <https://cental.uclouvain.be/cefrlex/elelex/download/>
- Kelly-Liste: Volodina, E. & Johansson Kokkinakis, S. (2012): *Introducing the Swedish
  Kelly-list, a new lexical e-resource for Swedish.* LREC 2012. DOI 10.23695/6act-rs25.
  <https://spraakbanken.gu.se/en/resources/kelly>
- Jehle-Verbdatenbank: Fred Jehle's Conjugated Spanish Verb Database, compiled by Brian Ghidinelli.
  <https://github.com/ghidinelli/fred-jehle-spanish-verbs>

Prüfsummen, Download-Adressen und Zitate der Quelldateien stehen zusätzlich in `sources/QUELLEN.md`.
