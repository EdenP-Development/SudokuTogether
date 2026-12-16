import tempfile
import unittest
from pathlib import Path
from zipfile import ZipFile, ZIP_DEFLATED
from package_footprint import inventory

class PackageFootprintTest(unittest.TestCase):
    def test_apk_and_aab(self):
        for dex in ("classes.dex", "base/dex/classes2.dex"):
            with tempfile.TemporaryDirectory() as root:
                path = Path(root) / "test.zip"
                with ZipFile(path, "w", compression=ZIP_DEFLATED) as z:
                    z.writestr(dex, b"x" * 100)
                    z.writestr("res/image.png", b"y" * 50)
                    z.writestr("assets/track.m4a", b"z" * 25)
                report = inventory(path)
                self.assertEqual(report["groups"]["dex"]["raw_bytes"], 100)
                self.assertEqual(report["groups"]["image"]["raw_bytes"], 50)
                self.assertEqual(report["groups"]["audio"]["raw_bytes"], 25)
                self.assertEqual(report["archive_bytes"], path.stat().st_size)
                self.assertEqual(len(report["sha256"]), 64)
    def test_no_dex_rejected(self):
        with tempfile.TemporaryDirectory() as root:
            path = Path(root) / "test.zip"
            with ZipFile(path, "w") as z:
                z.writestr("assets/readme", "test")
            with self.assertRaises(ValueError):
                inventory(path)

if __name__ == "__main__":
    unittest.main()
