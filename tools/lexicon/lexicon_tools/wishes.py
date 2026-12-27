"""Private photo wishes (doc-13 P5). Keep metadata out of app-facing entry fields."""

import json
import re
import unicodedata
from datetime import datetime

from . import validate

MARKER = "Wunsch (SG-96): "
PUNCTUATION = re.compile(r"""[.,;:!?¡¿"'„“”‚‘’«»–—]""")


def normalize(text):
    """Same identity as WishKey in the app, including accents."""
    text = unicodedata.normalize("NFC", text)
    return " ".join(PUNCTUATION.sub(" ", text).split()).lower()


def sentence_key(text):
    return normalize(text.replace("[[", "").replace("]]", ""))


def hints(document):
    _, marker, data = document.get("note", "").partition(MARKER)
    return json.loads(data) if marker else {}


def set_hints(document, metadata):
    prefix = document.get("note", "").partition(MARKER)[0].rstrip()
    document["note"] = (prefix + " " + MARKER + json.dumps(metadata, ensure_ascii=False)).strip()


def instant(value):
    return datetime.fromisoformat(value.removesuffix("Z"))


def read_exports(paths):
    language = None
    records = []
    for path in paths:
        try:
            export = json.loads(path.read_text(encoding="utf-8"))
            # Normalize decoded strings too, including escaped combining characters.
            export = json.loads(unicodedata.normalize("NFC", json.dumps(export, ensure_ascii=False)))
            errors = validate.schema_errors(export, validate.WISHES_SCHEMA)
            if errors:
                raise ValueError(errors[0])
            if language and language != export["language"]:
                raise ValueError("use separate imports for es and sv")
            language = export["language"]
            instant(export["exportedAt"])
            for wish in export["wishes"]:
                wish["lemma"] = normalize(wish["lemma"])
                if not wish["lemma"]:
                    raise ValueError("empty lemma after normalization")
                if instant(wish["firstSeen"]) > instant(wish["lastSeen"]):
                    raise ValueError("firstSeen after lastSeen")
                records.append(wish)
        except ValueError as exc:
            raise ValueError(f"{path.name}: {exc}") from exc

    merged = {}
    for wish in sorted(records, key=lambda w: instant(w["firstSeen"])):
        key = wish["lemma"], wish["pos"]
        if key not in merged:
            merged[key] = wish
            continue
        first = merged[key]
        first["finds"] += wish["finds"]
        first["lastSeen"] = max(first["lastSeen"], wish["lastSeen"], key=instant)
        first["example"] = first["example"] or wish["example"]
    return language, merged


def append_wishes(document, merged):
    entries = document["entries"]
    known = {(normalize(e["lemma"]), e["pos"]) for e in entries if e.get("lemma") and e.get("pos")}
    number = max((int(e["id"].split("-")[1]) for e in entries), default=0)
    rank = max((e.get("rank", 0) for e in entries), default=0)
    metadata = hints(document)
    skipped = []
    for key, wish in sorted(merged.items()):
        if key in known:
            skipped.append(key)
            continue
        number += 1
        rank += 1
        entry_id = f"{document['language']}-{number:06d}"
        entry = {"id": entry_id, "status": "raw", "kind": "word",
                 "lemma": wish["lemma"], "pos": wish["pos"], "rank": rank}
        if wish["gender"]:
            entry["gender"] = [wish["gender"]]
        entries.append(entry)
        metadata[entry_id] = {k: wish[k] for k in ("finds", "firstSeen", "lastSeen", "meaning", "example")}
    if len(skipped) < len(merged):
        set_hints(document, metadata)
    return skipped
