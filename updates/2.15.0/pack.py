"""Package the 56 to 58 update using the signed-off v2.14.0 delta and Twilight Rail build."""
import hashlib
import json
import re
import sys
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZipFile, ZipInfo

here = Path(__file__).resolve().parent
repo = here.parents[1]
rail = repo / "TwilightRail"
checker = "Twilight60-Check.html"
sync = "Twilight60-Sync.json"
delta = "Twilight60-2.14.0-to-2.15.0.zip"
base_hash = "f92d2e049e00680b38c894c5f2d662528da36a20a21ae49f5bb851396a734f85"


def sha(data):
    return hashlib.sha256(data).hexdigest()


def encode(obj):
    return (json.dumps(obj, ensure_ascii=False, indent=2) + "\n").encode()


def build(source):
    if sha(source.read_bytes()) != base_hash:
        raise ValueError("Expected the original Twilight60-2.13.0-to-2.14.0.zip")
    with ZipFile(source) as z:
        previous = json.loads(z.read(sync))
        page = z.read(checker).decode()
    changes = json.loads((here / "changes.json").read_bytes())
    mods = previous["modsSHA256"].copy()
    expected = re.search(r"const expected=(\{[^\n]+\});", page)[1]
    if (previous["version"] != changes["from"] or len(mods) != 56
            or json.loads(expected) != mods or changes["remove"]):
        raise ValueError("The baseline must match all 56 mods of v2.14.0")
    downloader = (here / "Get-Mods.cmd").read_text("ascii")
    files = {}
    for item in changes["install"]:
        name, digest = item["file"], item["sha256"]
        if name in mods or name not in downloader or digest not in downloader:
            raise ValueError(f"Duplicate file or unmatched downloader entry for {name}")
        if item.get("bundled"):
            data = (rail / "out" / name).read_bytes()
            if sha(data) != digest:
                raise ValueError(f"Unexpected build for {name}")
            files["mods/" + name] = data
        elif item["download"] not in downloader:
            raise ValueError("Unexpected upstream URL")
        mods[name] = digest
    if len(mods) != 58 or len(files) != 1:
        raise ValueError("Expected one bundled and one downloaded JAR")
    mods = dict(sorted(mods.items()))
    current = dict(previous, version=changes["to"], base="v" + changes["from"], total=len(mods),
                   added=[item["file"] for item in changes["install"]], updated={}, modsSHA256=mods)
    page = page.replace(expected, json.dumps(mods, ensure_ascii=False))
    page = page.replace("v2.14.0", "v2.15.0").replace("56個", "58個").replace("0 / 56", "0 / 58")
    page = page.replace("<span>Front Drops 1.0.0</span>",
                        "<span>Front Drops 1.0.0</span><span>Create 6.0.10</span><span>Twilight Rail 1.0.0</span>")
    files[checker] = page.encode()
    files[sync] = encode(current)
    files["changes.json"] = encode(changes)
    files["Get-Mods.cmd"] = downloader.replace("\n", "\r\n").encode("ascii")
    for path in (here / "更新手順.txt", rail / "鉄道の作り方.txt"):
        files[path.name] = path.read_text("utf-8-sig").replace("\n", "\r\n").encode("utf-8-sig")
    files["鉄道レシピ.md"] = (rail / "README.md").read_text("utf-8").encode()
    out = repo / "dist" / changes["to"]
    out.mkdir(parents=True, exist_ok=True)
    with ZipFile(out / delta, "w") as z:
        for name, data in files.items():
            z.writestr(ZipInfo(name, (2026, 12, 28, 0, 0, 0)), data, compress_type=ZIP_DEFLATED)
    with ZipFile(out / delta) as z:
        if z.testzip() is not None or any(z.read(k) != v for k,v in files.items()):
            raise ValueError("ZIP verification failed")
    (out / checker).write_bytes(files[checker])
    sums = "".join(f"{sha((out / name).read_bytes())}  {name}\n" for name in (delta, checker))
    (out / "SHA256SUMS.txt").write_bytes(sums.encode())
    print(sums, end="")


if __name__ == "__main__":
    if len(sys.argv) != 2:
        raise SystemExit("Usage: python updates/2.15.0/pack.py Twilight60-2.13.0-to-2.14.0.zip")
    build(Path(sys.argv[1]))
