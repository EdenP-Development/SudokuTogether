"""Verify Octopus V1 archive against pre-transfer receipt; stage approved runtime art."""
import hashlib, io, json, zipfile
from pathlib import Path
from PIL import Image
ROOT = Path(__file__).resolve().parents[1]
raw = (ROOT / "design/emotes/octopus/v1/octopus-v1-assets.zip").read_bytes()
assert len(raw) == 1926089
assert hashlib.sha256(raw).hexdigest() == "29113f8de88de5bff50b31eec042e08195d1fc9983057521e31bb3b865c9354c"
ids = "happy approve disapprove appreciation thinking celebration oops greeting confused applause break ready".split()
with zipfile.ZipFile(io.BytesIO(raw)) as z:
    expected = {"README.txt", "manifest.json"} | {f"masters/{i}.png" for i in ids} | {f"runtime/gm_emote_octopus_{i}.webp" for i in ids}
    assert len(z.infolist()) == len(expected) and set(z.namelist()) == expected
    assert sum(e.file_size for e in z.infolist()) <= 4000000
    assert z.testzip() is None
    manifest = json.loads(z.read("manifest.json"))
    assert manifest["pack"] == "octopus_v1" and manifest["portrait"] == "ocean_octopus"
    items = manifest["items"]
    assert len(items) == 12 and {x["id"] for x in items} == set(ids)
    for item in items:
        i = item["id"]
        for key, size, fmt, name in [("master",512,"PNG",f"masters/{i}.png"),("runtime",192,"WEBP",f"runtime/gm_emote_octopus_{i}.webp")]:
            assert item[key] == name
            data = z.read(name)
            assert hashlib.sha256(data).hexdigest() == item[key+"_sha256"]
            with Image.open(io.BytesIO(data)) as im:
                assert im.format == fmt and im.mode == "RGBA" and im.size == (size,size)
                a = im.getchannel("A")
                b = a.getbbox()
                assert b and b[0]>0 and b[1]>0 and b[2]<size and b[3]<size
                assert a.getextrema() == (0,255)
print("Octopus V1 archive and all 24 images independently verified.")
