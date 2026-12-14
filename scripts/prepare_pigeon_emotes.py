"""Verify the exact approved Little Coo archive, then optionally stage runtime resources."""
import argparse
import hashlib
import io
import json
import zipfile
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
ARCHIVE = ROOT / "design/emotes/pigeon/v1/Little-Coo-V1-assets.zip"
SHA = "fbc232dfe7645c870b8729cf91eff7e85488aa54c2f1b69e0ed3f9f1d5195249"
EXPRESSIONS = "happy approve disapprove appreciation thinking celebration oops greeting confused applause break ready".split()
GIFTS = "gift_pigeon_friend gift_pigeon_emblem gift_soft_feather gift_cozy_heart".split()

def verify(path):
    raw = path.read_bytes()
    assert len(raw) == 3273493 and hashlib.sha256(raw).hexdigest() == SHA
    runtime = {i: f"runtime/gm_emote_pigeon_{i}.webp" for i in EXPRESSIONS}
    runtime.update({i: f"runtime/{i}.webp" for i in GIFTS})
    expected = {"README.txt", "manifest.json"} | {f"masters/{i}.png" for i in runtime} | set(runtime.values())
    with zipfile.ZipFile(io.BytesIO(raw)) as z:
        assert len(z.infolist()) == len(expected) and set(z.namelist()) == expected
        assert sum(e.file_size for e in z.infolist()) <= 8000000
        assert z.testzip() is None
        m = json.loads(z.read("manifest.json"))
        assert m["pack"] == "pigeon_v1" and m["portrait"] == "gift_pigeon_friend"
        assert len(m["items"]) == 16 and {x["id"] for x in m["items"]} == set(runtime)
        for item in m["items"]:
            i = item["id"]
            for key, size, fmt, name in (
                ("master", 512, "PNG", f"masters/{i}.png"),
                ("runtime", 192, "WEBP", runtime[i]),
            ):
                assert item[key] == name
                data = z.read(name)
                assert hashlib.sha256(data).hexdigest() == item[key + "_sha256"]
                with Image.open(io.BytesIO(data)) as im:
                    assert im.format == fmt and im.mode == "RGBA" and im.size == (size, size)
                    alpha = im.getchannel("A")
                    box = alpha.getbbox()
                    assert box and box[0] > 0 and box[1] > 0 and box[2] < size and box[3] < size
                    assert alpha.getextrema() == (0, 255)
        return {Path(n).name: z.read(n) for n in runtime.values()}

if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--archive", type=Path, default=ARCHIVE)
    parser.add_argument("--stage", action="store_true")
    args = parser.parse_args()
    assets = verify(args.archive)
    if args.stage:
        target = ROOT / "app/src/main/res/drawable-nodpi"
        for name, data in assets.items():
            dest = target / name
            if dest.exists() and dest.read_bytes() != data:
                raise ValueError(f"Refusing to overwrite different artwork: {dest}")
        target.mkdir(parents=True, exist_ok=True)
        for name, data in assets.items():
            (target / name).write_bytes(data)
    print("Verified Little Coo V1 archive and all 32 images.")
