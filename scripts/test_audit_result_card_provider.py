import unittest
from audit_result_card_provider import resource_entry, validate

PKG = "com.playereden.gridmates.sudoku.beta"
RID = "0x7f080010"
MANIFEST = f'''<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="{PKG}">
<application><provider android:name="com.playereden.sudokutogether.ResultCardFileProvider"
android:authorities="{PKG}.resultcards" android:exported="false" android:grantUriPermissions="true">
<meta-data android:name="android.support.FILE_PROVIDER_PATHS" android:resource="@{RID}"/>
</provider></application></manifest>'''
PATHS = '<paths><cache-path name="result_cards" path="result_cards/" /></paths>'
DUMP = f"resource {RID} {PKG}:xml/result_card_paths\n  () (file) res/xml/result_card_paths.xml\n"


class ProviderAudit(unittest.TestCase):
    def test_valid(self):
        for ref in ("@" + RID, "@ref/" + RID, "@xml/result_card_paths", "@" + PKG + ":xml/result_card_paths"):
            validate(MANIFEST.replace("@" + RID, ref), PATHS, PKG, RID)

    def test_resource(self):
        self.assertEqual(resource_entry(DUMP), (RID, "res/xml/result_card_paths.xml"))
        for bad in ("", DUMP + DUMP, DUMP + "  (land) (file) res/xml/other.xml\n"):
            with self.subTest(bad=bad), self.assertRaises(ValueError):
                resource_entry(bad)

    def test_manifest_rejections(self):
        for bad in (
            MANIFEST.replace('exported="false"', 'exported="true"'),
            MANIFEST.replace('android:exported="false"', ''),
            MANIFEST.replace('grantUriPermissions="true"', 'grantUriPermissions="false"'),
            MANIFEST.replace(".resultcards", ".installer"),
            MANIFEST.replace("@" + RID, "@0x7f080011"),
            MANIFEST.replace("</provider>", '<grant-uri-permission android:pathPrefix="/" /></provider>'),
            MANIFEST.replace("</application>", '<provider android:name="androidx.core.content.FileProvider" /></application>'),
            MANIFEST.replace("</application>", f'<provider android:name="other.Provider" android:authorities="{PKG}.resultcards" /></application>'),
            MANIFEST.replace(PKG, "other.package"),
        ):
            with self.subTest(bad=bad), self.assertRaises(ValueError):
                validate(bad, PATHS, PKG, RID)

    def test_path_rejections(self):
        for bad in (
            PATHS.replace('path="result_cards/"', 'path="."'),
            PATHS.replace('path="result_cards/"', 'path="../"'),
            PATHS.replace("cache-path", "files-path"),
            PATHS.replace("cache-path", "external-cache-path"),
            PATHS.replace("</paths>", '<root-path name="root" path="." /></paths>'),
            "<paths/>",
        ):
            with self.subTest(bad=bad), self.assertRaises(ValueError):
                validate(MANIFEST, bad, PKG, RID)


if __name__ == "__main__":
    unittest.main()
