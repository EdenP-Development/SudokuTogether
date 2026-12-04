"""Collect version-specific published POM and source notice evidence; never infer clearance."""
import csv
import hashlib
import io
import json
import pathlib
import re
import sys
import urllib.error
import urllib.request
import xml.etree.ElementTree as ET
import zipfile
from concurrent.futures import ThreadPoolExecutor

root = pathlib.Path(sys.argv[1])
out = root / "upstream-license-evidence"
out.mkdir(exist_ok=True)
with (root / "release-license-evidence/inventory.tsv").open() as f:
    coords = sorted({row["coordinate"] for row in csv.DictReader(f, delimiter="\t")})

def fetch(url):
    try:
        with urllib.request.urlopen(url, timeout=30) as response:
            data = response.read(40 * 1024 * 1024 + 1)
            if len(data) > 40 * 1024 * 1024:
                return None, "oversize"
            return data, "ok"
    except (OSError, ValueError) as exc:
        return None, str(exc)

def collect(coordinate):
    group, artifact, version = coordinate.split(":")
    assert all(re.fullmatch(r"[A-Za-z0-9_.-]+", part) for part in (group, artifact, version))
    repo = "https://dl.google.com/dl/android/maven2/" if group.startswith("androidx.") else "https://repo.maven.apache.org/maven2/"
    stem = repo + group.replace(".", "/") + "/" + artifact + "/" + version + "/" + artifact + "-" + version
    dest = out / coordinate.replace(":", "_")
    dest.mkdir(exist_ok=True)
    result = {"coordinate": coordinate, "pom_url": stem + ".pom", "sources_url": stem + "-sources.jar"}
    pom, result["pom_status"] = fetch(result["pom_url"])
    if pom is not None:
        (dest / "published.pom").write_bytes(pom)
        result["pom_sha256"] = hashlib.sha256(pom).hexdigest()
        try:
            xml = ET.fromstring(pom)
            for elem in xml.iter():
                elem.tag = elem.tag.rsplit("}", 1)[-1]
            result["licenses"] = [{"name": item.findtext("name"), "url": item.findtext("url")} for item in xml.findall("./licenses/license")]
            result["scm"] = xml.findtext("./scm/url")
            result["parent"] = [xml.findtext("./parent/" + key) for key in ("groupId", "artifactId", "version")]
        except ET.ParseError:
            result["pom_status"] = "invalid XML"
    data, result["sources_status"] = fetch(result["sources_url"])
    result["notices"] = []
    if data is not None:
        result["sources_sha256"] = hashlib.sha256(data).hexdigest()
        try:
            with zipfile.ZipFile(io.BytesIO(data)) as archive:
                for entry in archive.infolist():
                    name = pathlib.PurePosixPath(entry.filename).name.upper()
                    if not entry.is_dir() and entry.file_size <= 2 * 1024 * 1024 and (name.startswith(("LICENSE", "NOTICE", "COPYRIGHT", "COPYING")) or name in {"AL2.0", "LGPL2.1"}):
                        raw = archive.read(entry)
                        filename = hashlib.sha256(entry.filename.encode()).hexdigest()[:20] + ".txt"
                        (dest / filename).write_bytes(raw)
                        result["notices"].append({"entry": entry.filename, "file": filename, "sha256": hashlib.sha256(raw).hexdigest()})
        except (zipfile.BadZipFile, OSError) as exc:
            result["sources_status"] = str(exc)
    return result

with ThreadPoolExecutor(max_workers=6) as pool:
    rows = list(pool.map(collect, coords))
(out / "index.json").write_text(json.dumps(rows, indent=2) + "\n")
print(f"Reviewed {len(rows)} exact coordinates; POM retrieval successes: {sum(r['pom_status']=='ok' for r in rows)}; source retrieval successes: {sum(r['sources_status']=='ok' for r in rows)}")
print("Evidence only. Missing documents and inherited POM licensing require manual review.")
