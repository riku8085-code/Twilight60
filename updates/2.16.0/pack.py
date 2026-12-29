"""Build v2.16.0 from the published 58-mod delta and two verified add-ons."""
import argparse
import hashlib
import json
import re
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[1]
BASE = "51768bab7b075b10b2e6cf90aa4ab089b57cfd15d95a417a6d20ee0ad516205e"
CHECK = "Twilight60-Check.html"
SYNC = "Twilight60-Sync.json"
DELTA = "Twilight60-2.15.0-to-2.16.0.zip"


def sha(data):
    return hashlib.sha256(data).hexdigest()


def check(ok, message):
    if not ok:
        raise ValueError(message)


def json_bytes(data):
    return (json.dumps(data, indent=2, ensure_ascii=False) + "\n").encode()


def build(previous_zip, addons):
    check(sha(previous_zip.read_bytes()) == BASE, "Use the original v2.15.0 update")
    with ZipFile(previous_zip) as old:
        baseline = json.loads(old.read(SYNC))
        page = old.read(CHECK).decode()
    pattern = r"const expected=(\{[^\n]+\});"
    old_table = re.search(pattern, page)[1]
    mods = dict(baseline["modsSHA256"])
    check(len(mods) == 58 and baseline["version"] == "2.15.0" and mods == json.loads(old_table), "Bad base")
    changes = json.loads((HERE / "changes.json").read_bytes())
    check(changes["from"] == "2.15.0" and changes["to"] == "2.16.0", "Wrong update version")
    removed = changes["remove"]["file"]
    check(mods.pop(removed) == changes["remove"]["sha256"], "Unexpected previous CQR")
    cmd = (HERE / "Get-Mods.cmd").read_text("ascii")
    files = {}
    added = []
    updated = {}
    for item in changes["install"]:
        name = item["file"]
        digest = item["sha256"]
        check(re.fullmatch(r"[a-zA-Z0-9_+.-]+\.jar", name) and name not in mods, "Bad name " + name)
        check(name in cmd and digest in cmd, "Downloader mismatch " + name)
        if item.get("bundled"):
            data = (addons / name).read_bytes()
            check(sha(data) == digest, "Wrong add-on " + name)
            files["mods/" + name] = data
        else:
            check(item["download"].replace("%", "%%") in cmd, "Downloader URL mismatch")
        mods[name] = digest
        if name.startswith("twilightcqr-"):
            updated[removed] = name
        else:
            added.append(name)
    check(len(mods) == 61 and len(files) == 2 and len(added) == 3 and len(updated) == 1, "Unexpected delta")
    mods = dict(sorted(mods.items()))
    current = dict(baseline, version="2.16.0", base="v2.15.0", total=len(mods),
                   added=added, updated=updated, modsSHA256=mods)
    page = page.replace(old_table, json.dumps(mods, ensure_ascii=False))
    page = page.replace("v2.15.0", "v2.16.0").replace("58個", "61個").replace("0 / 58", "0 / 61")
    page = page.replace("CQR Restored 0.9.0", "CQR Restored 1.0.0").replace(
        "<span>Twilight Rail 1.0.0</span>", "<span>Twilight Rail 1.0.0</span>"
        "<span>Immersive Aircraft 1.8.0</span><span>Man of Many Planes 0.2.3</span>"
        "<span>Twilight Flight 1.2.0</span>")
    check(json.loads(re.search(pattern, page)[1]) == mods and "全61個" in page and removed not in page, "Bad checker")
    files[CHECK] = page.encode()
    files[SYNC] = json_bytes(current)
    files["changes.json"] = json_bytes(changes)
    files["Get-Mods.cmd"] = cmd.replace("\n", "\r\n").encode("ascii")
    for name in ("更新手順.txt", "飛行機の使い方.txt", "ちょこクエ復元の遊び方.md", "CREDITS.txt", "CQR-LICENSE-1.12.2.md"):
        data = (HERE / name).read_text("utf-8-sig")
        files[name] = data.replace("\n", "\r\n").encode("utf-8-sig") if name.endswith(".txt") else data.encode()
    out = REPO / "dist" / "2.16.0"
    out.mkdir(parents=True, exist_ok=True)
    with ZipFile(out / DELTA, "w") as archive:
        for name, data in files.items():
            archive.writestr(ZipInfo(name, (2026, 12, 30, 0, 0, 0)), data, compress_type=ZIP_DEFLATED)
    with ZipFile(out / DELTA) as archive:
        check(archive.testzip() is None and all(archive.read(k) == b for k, b in files.items()), "ZIP check failed")
    (out / CHECK).write_bytes(files[CHECK])
    sums = "".join(f"{sha((out / name).read_bytes())}  {name}\n" for name in (DELTA, CHECK))
    (out / "SHA256SUMS.txt").write_bytes(sums.encode())
    print(sums, end="")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("previous_zip", type=Path)
    parser.add_argument("addons", type=Path, help="Directory containing both tested Twilight add-ons")
    args = parser.parse_args()
    build(args.previous_zip, args.addons)
