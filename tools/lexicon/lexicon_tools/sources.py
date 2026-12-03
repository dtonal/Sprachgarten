"""Source files of the raw lists (doc-6): where they come from and what they must contain.

The checksums pin the exact files the raw lists were built from. If a provider publishes
a new version, the build stops; update the checksum only after checking the licence
again and reviewing the changed list.
"""

from __future__ import annotations

import hashlib
from dataclasses import dataclass
from pathlib import Path


@dataclass(frozen=True)
class Source:
    language: str
    name: str
    file_name: str
    url: str
    page: str
    license: str
    citation: str
    sha256: str


SOURCES = {
    "es": Source(
        language="es",
        name="ELELex",
        file_name="ELELex.tsv",
        url="https://cental.uclouvain.be/cefrlex/static/resources/es/ELELex.tsv",
        page="https://cental.uclouvain.be/cefrlex/elelex/download/",
        license="CC BY-NC-SA 4.0",
        citation="ELELex, CEFRLex project, CENTAL, UCLouvain (T. François, B. De Cock)",
        sha256="87a28dc6d3c5c2344883698f7bc77e259bd42212446ac2b52761a3fc8f5f26cf",
    ),
    "sv": Source(
        language="sv",
        name="Kelly list (Swedish)",
        file_name="kelly.xml",
        url="https://svn.spraakbanken.gu.se/sb-arkiv/pub/lexikon/kelly/kelly.xml",
        page="https://spraakbanken.gu.se/en/resources/kelly",
        license="CC BY-SA 3.0 (download table: CC BY 4.0)",
        citation=(
            "Volodina, E. & Johansson Kokkinakis, S. (2012): Introducing the Swedish Kelly-list, "
            "a new lexical e-resource for Swedish. LREC 2012. DOI 10.23695/6act-rs25"
        ),
        sha256="80495f31a6695a7819cacfa318059fe85b52953b6fbc7d3bfb74fd4be24e7cdb",
    ),
}


def sha256_of(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for chunk in iter(lambda: handle.read(1 << 16), b""):
            digest.update(chunk)
    return digest.hexdigest()


def source_entry(source: Source) -> dict[str, str]:
    """The `sources` item of the exchange format for this source (doc-7 F1)."""
    return {
        "name": source.name,
        "license": source.license,
        "url": source.page,
        "citation": source.citation,
    }
