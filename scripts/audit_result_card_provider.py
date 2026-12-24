"""Audit the compiled result-card provider, not just its source manifest."""
import argparse
import pathlib
import re
import subprocess
import xml.etree.ElementTree as ET

ANDROID = "{http://schemas.android.com/apk/res/android}"
PROVIDER = "com.playereden.sudokutogether.ResultCardFileProvider"
RESOURCE = "xml/result_card_paths"


def require(condition, message):
    if not condition:
        raise ValueError(message)


def resource_entry(dump):
    matches = []
    current = None
    for line in dump.splitlines():
        header = re.match(r"\s*resource\s+(0x[0-9a-fA-F]+)\s+(\S+)", line)
        if header:
            current = None
            if header[2].split(":")[-1] == RESOURCE:
                current = (header[1].lower(), [])
                matches.append(current)
        elif current:
            file = re.search(r"\(file\)\s+(\S+)", line)
            if file:
                current[1].append(file[1])
    require(len(matches) == 1, "Expected exactly one result-card XML resource")
    ident, files = matches[0]
    require(len(files) == 1 and files[0].startswith("res/") and files[0].endswith(".xml"),
            "Expected exactly one packaged result-card XML configuration")
    return ident, files[0]


def validate(manifest, paths, package, resource_id):
    root = ET.fromstring(manifest)
    require(root.tag == "manifest" and root.get("package") == package, "Wrong package")
    providers = root.findall("./application/provider")
    authority = package + ".resultcards"
    def name(node):
        value = node.get(ANDROID + "name", "")
        return package + value if value.startswith(".") else value
    require(not any(name(p) == "androidx.core.content.FileProvider" for p in providers),
            "Retired installer provider is still present")
    matches = [p for p in providers if name(p) == PROVIDER]
    require(len(matches) == 1, "Expected exactly one result-card provider")
    provider = matches[0]
    require(provider.get(ANDROID + "authorities") == authority, "Incorrect result-card authority")
    require(sum(authority in p.get(ANDROID + "authorities", "").split(";") for p in providers) == 1,
            "Duplicate result-card authority")
    require(provider.get(ANDROID + "exported") == "false", "Provider must not be exported")
    require(provider.get(ANDROID + "grantUriPermissions") == "true", "Temporary URI grants required")
    require(set(provider.attrib) <= {ANDROID + k for k in (
        "name", "authorities", "exported", "grantUriPermissions")}, "Unexpected provider attributes")
    require(len(provider) == 1 and provider[0].tag == "meta-data", "Unexpected provider children")
    metadata = provider[0]
    require(metadata.get(ANDROID + "name") == "android.support.FILE_PROVIDER_PATHS",
            "Incorrect provider metadata")
    ref = metadata.get(ANDROID + "resource", "").lower()
    require(ref in {"@" + resource_id.lower(), "@ref/" + resource_id.lower(), "@xml/result_card_paths",
                    "@" + package.lower() + ":xml/result_card_paths"},
            "Provider references the wrong paths resource: " + ref)
    require(set(metadata.attrib) == {ANDROID + "name", ANDROID + "resource"} and len(metadata) == 0,
            "Unexpected paths metadata")
    path_root = ET.fromstring(paths)
    require(path_root.tag == "paths" and not path_root.attrib and len(path_root) == 1,
            "Expected exactly one path root")
    path = path_root[0]
    require(path.tag == "cache-path" and path.attrib == {"name": "result_cards", "path": "result_cards/"}
            and len(path) == 0, "Result cards must be confined to the dedicated cache subdirectory")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--apk", required=True)
    parser.add_argument("--apkanalyzer", required=True)
    parser.add_argument("--resources", type=pathlib.Path, required=True)
    parser.add_argument("--output", type=pathlib.Path, required=True)
    parser.add_argument("--package", required=True)
    args = parser.parse_args()
    resource_id, path = resource_entry(args.resources.read_text())
    def decode(*command):
        return subprocess.check_output([args.apkanalyzer, *command, args.apk], text=True)
    manifest = decode("manifest", "print")
    paths = decode("resources", "xml", "--file", "/" + path)
    args.output.mkdir(parents=True, exist_ok=True)
    (args.output / "result-card-manifest.xml").write_text(manifest)
    (args.output / "result-card-paths.xml").write_text(paths)
    validate(manifest, paths, args.package, resource_id)
    receipt = f"{PROVIDER}\n{args.package}.resultcards\n{resource_id} {path}\nNon-exported; temporary grants; only cache/result_cards/\n"
    (args.output / "result-card-provider.txt").write_text(receipt)
    print(receipt, end="")


if __name__ == "__main__":
    main()
