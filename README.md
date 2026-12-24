# Twilight60

デスクトップとノートで同じ45個のMODを使うためのMinecraft Java用パックです。ワールド、プレイヤー情報、ランチャーの設定は含みません。

**Minecraft 1.21.1 ／ NeoForge 21.1.268 ／ Java 21 ／ Trail Dogs 1.1.0**

任意の追加パッチとして [Twilight60 Headshots 1.0.0](Headshots/README.md) を公開しています。Point Blankのヘッドショットが散弾で10倍、ほかの銃で5倍になります。下の45個の導入と照合が済んでから、両方のPCに差分を入れてください。

## ノートに入れる

1. [Twilight60-2.8.0-CurseForge.zip](https://github.com/riku8085-code/Twilight60/releases/download/v2.8.0/Twilight60-2.8.0-CurseForge.zip) を保存します。GitHubの Source code は開発用です。
2. ZIPを解凍せずに、CurseForgeのMinecraftでインポートを開き、ZIPファイルを選択します。[CurseForgeの手順](https://support.curseforge.com/support/solutions/articles/9000198501-exporting-and-importing-modpacks)
3. 新しいプロファイルのフォルダーを開きます。**Twilight60-Check.html** をEdgeかChromeで開いて、そのプロファイルの `mods` を選びます。[配布ページ](https://github.com/riku8085-code/Twilight60/releases/tag/v2.8.0)にも照合ページがあります。両方のPCで45個すべての一致を確認します。

CurseForgeから取得するファイルはMOD 37個とBSL 1個です。ZIPには専用MODと移植版計8個、軽量設定、建築サンプルを含みます。初回の取り込みにはインターネット接続が必要です。ノートの初期設定はメモリ目安5120 MB、60fps上限、描画6チャンク、シェーダーオフです。

## 一括破壊の使い方

起動時は両方オフです。キーを1回押してオンにし、同じキーをもう1回押すとオフに戻ります。ノートで音量などが変わる場合は、Fnを押しながら操作してください。

| キー | MOD | オンのときの操作 |
| --- | --- | --- |
| F6 | [CutAllSMP](https://www.curseforge.com/minecraft/mc-mods/ikkatsuhakai-axe/files/9759902) | 斧で原木を切ると、つながった原木をまとめて伐採 |
| F7 | [MineAllSMP](https://www.curseforge.com/minecraft/mc-mods/break-all-of-the-same-block-and-more/files/9759883) | ツルハシで鉱石などを掘ると、つながった同種の対象ブロックをまとめて採掘 |

建築物の原木や黒曜石、安山岩なども対象です。拠点の修繕前にはオフを確認してください。建築メニューのMは従来どおり使えます。

## 既存の構成を更新する

v2.7.0からの変更は、Ore Excavationを外し、上記2つのMODとその設定を追加したことです。古いプロファイルを残したまま、新しいZIPを別プロファイルにインポートできます。既存の環境を直接更新する場合は次の手順です。

1. ゲームを終了し、ワールドの控えを取ります。`OreExcavation-NeoForge-1.21.1-1.16.40.jar` を `mods` の外へ移します。
2. 上のリンクのNeoForge版2個を `mods` に入れます。どちらも作者のベータ版です。MineAllSMPはファイル名が2.6.6、ゲーム内表示が2.6.7です。配布番号9759883を選んでください。
3. ZIPの `overrides/config` にある `cutallsmp-common.toml` と `mineallsmp-common.toml` をプロファイルの `config` にコピーします。新しい照合ページで確認します。マルチではホストと参加者の両方を揃えます。

照合ページはJARの中身をSHA-256で比較します。ファイル名を変えてあっても一致判定ができます。異なる版は不足と追加分に分けて表示します。通信や自動更新は行いません。ゲーム本体とNeoForgeの版は別に確認してください。

## 犬の追加要素

[犬種ごとの出現場所・能力・操作](TrailDogs/犬種と出現場所.txt) を参照してください。成犬の見た目は実寸モデルの1.25倍です。旧版のシュナウザーはミニとして引き継ぎます。棒を持って飼い犬を右クリックし、スタイルのスキン一覧から Trail Dogs を探すと7種類を選べます。

## 開発

JDK 21、Python 3.10以降、Node.js、指定版のNeoForgeが入ったMinecraftフォルダーを使います。`--mods` は Doggy Talents Next 1.19.0 の入ったフォルダーです。

```powershell
python TrailDogs/build.py --mc "<librariesとversionsがあるフォルダー>" --jdk "<JDK21>" --mods "<modsフォルダー>"
python build_pack.py
```

`TrailDogs/out` に犬MOD、`dist` に配布用ファイルができます。リリース時は `pack/files.lock.json` のSHA-256と照合します。ファイルを意図的に更新したときは、内容と新しいハッシュを確認してから記録を更新します。`--qa` で生成される動作確認用MODをプレイ環境に入れないでください。

モデルは `TrailDogs/art`、犬種と描画の処理は `TrailDogs/src` にあります。StorageBox移植版のクレジットは [変更記録](pack/StorageBox-NOTICE.txt) と [ライセンス](pack/StorageBox-LICENSE.txt) にあります。
