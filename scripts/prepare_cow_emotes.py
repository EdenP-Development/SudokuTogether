"""Verify Cow V1 archive against pre-transfer receipt; stage approved runtime art."""
import hashlib, io, json, zipfile
from pathlib import Path
from PIL import Image
ROOT = Path(__file__).resolve().parents[1]
transfer = ROOT / "design/emotes/cow/v1/transfer"
parts = [transfer / f"part-{i:02d}.bin" for i in range(1, 16)]
assert set(transfer.iterdir()) == set(parts)
assert all(p.stat().st_size == 225000 for p in parts[:-1])
assert parts[-1].stat().st_size == 146121
raw = b"".join(p.read_bytes() for p in parts)
assert len(raw) == 3296121
assert hashlib.sha256(raw).hexdigest() == "70eafe93b29d1165d8ac2c6d8d8b6658190d1419e33e3ac2bfbd5665b9ff3a19"
ids = "happy approve disapprove appreciation thinking celebration oops greeting confused applause break ready".split()
with zipfile.ZipFile(io.BytesIO(raw)) as z:
    expected = {"README.txt", "manifest.json"} | {f"masters/{i}.png" for i in ids} | {f"runtime/gm_emote_cow_{i}.webp" for i in ids}
    assert len(z.infolist()) == len(expected) and set(z.namelist()) == expected
    assert sum(e.file_size for e in z.infolist()) <= 4000000
    assert z.testzip() is None
    manifest = json.loads(z.read("manifest.json"))
    assert manifest["pack"] == "cow_v1" and manifest["portrait"] == "farm_cow"
    items = manifest["items"]
    assert len(items) == 12 and {x["id"] for x in items} == set(ids)
    for item in items:
        i = item["id"]
        for key, size, fmt, name in [("master",512,"PNG",f"masters/{i}.png"),("runtime",192,"WEBP",f"runtime/gm_emote_cow_{i}.webp")]:
            assert item[key] == name
            data = z.read(name)
            assert hashlib.sha256(data).hexdigest() == item[key+"_sha256"]
            with Image.open(io.BytesIO(data)) as im:
                assert im.format == fmt and im.mode == "RGBA" and im.size == (size,size)
                a = im.getchannel("A")
                b = a.getbbox()
                assert b and b[0]>0 and b[1]>0 and b[2]<size and b[3]<size
                assert a.getextrema() == (0,255)
print("Cow V1 archive and all 24 images independently verified.")
