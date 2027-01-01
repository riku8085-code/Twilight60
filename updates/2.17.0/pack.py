"""Package Twilight Flight 1.3.0 as the one-jar update to the published 61-mod profile."""
import argparse
import hashlib
import json
import re
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

HERE = Path(__file__).resolve().parent
OUT = HERE.parents[1] / "dist" / "2.17.0"
BASE = "a73aaee00712e61609f6cc7e453253c13232c18af075e76835672ffc0e2f04f2"
SYNC = "Twilight60-Sync.json"
CHECK = "Twilight60-Check.html"
ZIP = "Twilight60-2.16.2-to-2.17.0.zip"
GUIDES = ("更新手順.txt", "飛行機の使い方.txt")


def sha(b):
    return hashlib.sha256(b).hexdigest()


def require(ok, message):
    if not ok:
        raise ValueError(message)


def encode(data):
    return (json.dumps(data, ensure_ascii=False, indent=2) + "\n").encode()


def build(previous_zip, addons):
    require(sha(previous_zip.read_bytes()) == BASE, "Use the original v2.16.2 delta ZIP")
    with ZipFile(previous_zip) as old:
        baseline = json.loads(old.read(SYNC))
        page = old.read(CHECK).decode()
    match = re.search(r"const expected=(\{[^\n]+\});", page)
    mods = dict(baseline["modsSHA256"])
    require(baseline["version"] == "2.16.2" and len(mods) == 61 and len(baseline["configSHA256"]) == 9,
            "Wrong profile")
    require(match and json.loads(match[1]) == mods, "Original checker mismatch")
    changes = json.loads((HERE / "changes.json").read_bytes())
    require(changes["from"] == "2.16.2" and changes["to"] == "2.17.0", "Wrong delta")
    prior = changes["remove"]
    item, = changes["install"]
    before, after = prior["file"], item["file"]
    require(before == "twilight-flight-1.2.0-neoforge-1.21.1.jar" and mods.pop(before) == prior["sha256"], "Base JAR mismatch")
    require(after == "twilight-flight-1.3.0-neoforge-1.21.1.jar" and item["bundled"] and after not in mods, "Wrong add-on")
    jar = (addons / after).read_bytes()
    require(sha(jar) == item["sha256"], "Use the tested Twilight Flight 1.3.0 JAR")
    mods[after] = sha(jar)
    mods = dict(sorted(mods.items()))
    updated = dict(baseline, version="2.17.0", base="v2.16.2", total=len(mods),
                   added=[], updated={before: after}, modsSHA256=mods)
    page = page.replace(match[1], json.dumps(mods, ensure_ascii=False)).replace("v2.16.2", "v2.17.0")
    page = page.replace("Twilight Flight 1.2.0", "Twilight Flight 1.3.0")
    require("v2.17.0" in page and "Twilight Flight 1.3.0" in page and "CQR Restored 1.2.0" in page
            and before not in page
            and "全61個" in page and json.loads(re.search(match.re, page)[1]) == mods, "Checker mismatch")
    files = {"mods/" + after: jar, CHECK: page.encode(), SYNC: encode(updated), "changes.json": encode(changes)}
    for filename in GUIDES:
        text = (HERE / filename).read_text(encoding="utf-8-sig")
        files[filename] = text.replace("\n", "\r\n").encode("utf-8-sig") if filename.endswith(".txt") else text.encode()
    OUT.mkdir(parents=True, exist_ok=True)
    with ZipFile(OUT / ZIP, "w") as archive:
        for name, data in files.items():
            archive.writestr(ZipInfo(name, (2027, 1, 1, 0, 0, 0)), data, compress_type=ZIP_DEFLATED)
    with ZipFile(OUT / ZIP) as archive:
        require(list(files) == archive.namelist() and archive.testzip() is None and
                all(archive.read(k) == b for k, b in files.items()), "ZIP failed verification")
    (OUT / CHECK).write_bytes(files[CHECK])
    sums = "".join(f"{sha((OUT / name).read_bytes())}  {name}\n" for name in (ZIP, CHECK))
    (OUT / "SHA256SUMS.txt").write_bytes(sums.encode())
    print(sums, end="")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("previous_zip", type=Path, help="Published 2.16.1 to 2.16.2 ZIP")
    parser.add_argument("addons", type=Path, help="Directory containing the verified Twilight Flight 1.3.0 JAR")
    args = parser.parse_args()
    build(args.previous_zip, args.addons)
