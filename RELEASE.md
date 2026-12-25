## Twilight60 v2.10.0　IC2追加・MOD 54個

**Minecraft Java 1.21.1 ／ NeoForge 21.1.268 ／ Java 21**

| 今の環境 | ファイル |
| --- | --- |
| v2.9.0 の53個版 | [53 → 54 差分ZIP（Windows取得ツール・手動リンク付き）](https://github.com/riku8085-code/Twilight60/releases/download/v2.10.0/Twilight60-53-to-54-IC2.zip) |
| 新しいプロファイル | [54個版の新規インポート用ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.10.0/Twilight60-54-CurseForge.zip) を解凍せずCurseForgeにインポート |
| すでにIC2入り | [54個版の照合ページ](https://github.com/riku8085-code/Twilight60/releases/download/v2.10.0/Twilight60-Check.html) で一致すれば更新不要 |

### 53個版からの手順

1. ゲームを終了し、プロファイルとワールドをバックアップします。差分ZIPはプロファイルの外にある空のフォルダーに展開してください。
2. Windowsで `Get-Mods.cmd` を実行します。CurseForgeから2個のJARを取得し、SHA-256が一致したら展開先の `mods` に保存します。手動の場合は [Curios 9.5.1](https://www.curseforge.com/minecraft/mc-mods/curios/files/6529130) と [Industrial Craft 2: Nostalgia 21.1.0-local.37](https://www.curseforge.com/minecraft/mc-mods/industrial-craft-2-nostalgia/files/9365653) を取得します。
3. 遊ぶプロファイルの `mods` から **`curios-neoforge-9.4.2+1.21.1.jar` を外に退避**し、取得した2個を入れます。残りの52個と設定はそのまま使えます。
4. 同封の `Twilight60-Check.html` で、両方のPCの `mods` が **54 / 54** になることを確認します。IC2入りで保存したワールドは旧構成で開かないでください。

### IC2の使い方

非公式移植版のIC2を追加しました。発電機に石炭を入れ、隣の粉砕機に鉄・金・銅の原石を入れます。粉砕鉱石を普通のかまどで焼くと、原石1個からインゴットが2個できます。レシピはZIP内の「IC2の始め方.txt」にあります。

別ワールドで粉砕・精錬と再起動後の保存を確認しました。新規用と差分用から再構成したMOD 54個と設定・建物データ9件を照合済みです。ノート実機でのインポートと2台での同時プレイは未確認です。

[ファイルのSHA-256一覧](https://github.com/riku8085-code/Twilight60/releases/download/v2.10.0/SHA256SUMS.txt) · [取得ツールの内容](https://github.com/riku8085-code/Twilight60/blob/v2.10.0/updates/2.10.0/Get-Mods.cmd) · [前の53個版](https://github.com/riku8085-code/Twilight60/releases/tag/v2.9.0)
