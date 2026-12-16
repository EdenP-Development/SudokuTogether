"""Offline APK/AAB inventory; archive sizes are not runtime memory measurements."""
import argparse
import hashlib
import json
import re
from pathlib import Path
from zipfile import ZipFile

def inventory(path):
    with ZipFile(path) as archive:
        entries = [e for e in archive.infolist() if not e.is_dir()]
        if len({e.filename for e in entries}) != len(entries):
            raise ValueError("Duplicate archive entries")
        if archive.testzip() is not None:
            raise ValueError("Corrupt archive")
        groups = {}
        largest = []
        for e in entries:
            name = e.filename
            if re.fullmatch(r"(?:[^/]+/dex/)?classes(?:[0-9]+)?\.dex", name):
                kind = "dex"
            elif name.endswith((".png", ".webp", ".jpg", ".jpeg")):
                kind = "image"
            elif name.endswith((".m4a", ".ogg", ".wav", ".mp3")):
                kind = "audio"
            elif name.endswith((".ttf", ".otf")):
                kind = "font"
            elif name.endswith(".so"):
                kind = "native"
            else:
                kind = "other"
            g = groups.setdefault(kind, dict(entries=0, raw_bytes=0, compressed_bytes=0))
            g["entries"] += 1
            g["raw_bytes"] += e.file_size
            g["compressed_bytes"] += e.compress_size
            largest.append(dict(name=name, category=kind, raw_bytes=e.file_size, compressed_bytes=e.compress_size))
        if "dex" not in groups:
            raise ValueError("No DEX entries found")
    return dict(filename=path.name, archive_bytes=path.stat().st_size,
                sha256=hashlib.sha256(path.read_bytes()).hexdigest(),
                groups=groups, largest=sorted(largest, key=lambda x: x["raw_bytes"], reverse=True)[:25])

if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("archive", type=Path)
    parser.add_argument("--output", required=True, type=Path)
    args = parser.parse_args()
    report = inventory(args.archive)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(report, indent=2) + "\n")
    print(json.dumps(report["groups"], indent=2))
