# Twilight60

**[v2.10.0 をダウンロード](https://github.com/riku8085-code/Twilight60/releases/tag/v2.10.0)　Minecraft Java 1.21.1 ／ NeoForge 21.1.268 ／ Java 21**

デスクトップとノートで同じ54個のMODを使えるMinecraft Java用パックです。ワールド、個人の地図、アカウント情報、ランチャー設定は含みません。

| 今の環境 | ダウンロード |
| --- | --- |
| v2.9.0 の53個版を更新 | [53 → 54 差分ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.10.0/Twilight60-53-to-54-IC2.zip) を空のフォルダーに展開 |
| 新しく遊ぶ、または今の構成が不明 | [54個版 CurseForge ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.10.0/Twilight60-54-CurseForge.zip) を解凍せずにインポート |
| IC2入りの54個版を導入済み | [照合ページ](https://github.com/riku8085-code/Twilight60/releases/download/v2.10.0/Twilight60-Check.html) で **54 / 54** なら更新完了 |

## 53個版から更新する

1. ゲームを終了し、プロファイルとワールドをバックアップします。差分ZIPをプロファイルの外にある空のフォルダーに展開します。
2. Windowsで [Get-Mods.cmd](updates/2.10.0/Get-Mods.cmd) を実行します。CurseForgeから2個のJARを取得し、[SHA-256](updates/2.10.0/changes.json) が一致したときだけ展開先に `mods` を作ります。手動で取得する場合は [Curios 9.5.1](https://www.curseforge.com/minecraft/mc-mods/curios/files/6529130) と [IC2 Nostalgia 21.1.0-local.37](https://www.curseforge.com/minecraft/mc-mods/industrial-craft-2-nostalgia/files/9365653) を使います。
3. 遊ぶプロファイルの `mods` から **`curios-neoforge-9.4.2+1.21.1.jar` を外に退避**し、取得した2個のJARを入れます。ほかの52個と設定はそのまま使えます。
4. ZIP内の `Twilight60-Check.html` をEdgeかChromeで開き、遊ぶプロファイルの `mods` を選択します。両方のPCで **54 / 54** を確認します。IC2入りで保存したワールドは以前の構成で開かないでください。

## IC2で鉱石を増やす

JEIで `@ic2` を検索します。石炭を入れた Generator（発電機）の隣に Macerator（粉砕機）を置きます。鉄・金・銅の原石を1個入れると粉砕鉱石が2個できます。両方を普通のかまどで焼くと、インゴットが2個手に入ります。材料とレシピはZIP内の「IC2の始め方.txt」にあります。

## 新しく入れる

1. [Twilight60-54-CurseForge.zip](https://github.com/riku8085-code/Twilight60/releases/download/v2.10.0/Twilight60-54-CurseForge.zip) を保存します。GitHubの「Source code」は開発用です。
2. ZIPを解凍せずに、CurseForgeのMinecraftでインポートを開き、保存したZIPを選択します。[CurseForgeの手順](https://support.curseforge.com/support/solutions/articles/9000198501-exporting-and-importing-modpacks)
3. インポート後に新しいプロファイルのフォルダーを開きます。[Twilight60-Check.html](https://github.com/riku8085-code/Twilight60/releases/download/v2.10.0/Twilight60-Check.html) で **54 / 54** を確認します。

新規用ZIPには16個のMODを同梱し、CurseForgeから38個のMODとBSLを取得します。初回の取り込みにはインターネット接続が必要です。メモリ割当の目安は5120 MBです。初期設定は60fps上限、描画6チャンク、シェーダーオフです。

## 旧版と照合方法

v2.8.0の45個版を更新する場合は、[v2.9.0の手順](https://github.com/riku8085-code/Twilight60/releases/tag/v2.9.0) で53個に揃えてから、上の差分を適用してください。旧版を残して54個版を別のプロファイルにインポートする方法もあります。

照合ページはJARの中身をSHA-256で比較します。ファイル名を変えていても照合できます。通信や自動更新は行いません。MinecraftとNeoForgeのバージョンはCurseForgeで確認してください。設定9件の照合値は配布ファイルの `Twilight60-Sync.json` にあります。

## v2.9.0の追加要素

- [TeamChocoQuest](https://github.com/TeamChocoQuest/ChocolateQuestRepoured) のChocolate Quest Repoured開発版を使った非公式の構成です。CQR Restored 0.9.0で旧版の装備や構造物を一部復元し、Accessoriesとowo-libを追加しました。詳しくは同梱の「ちょこクエ復元の遊び方.md」をご覧ください。
- The Undergarden、Moss Gate、Caminusで洞窟探索や電気かまどを楽しめます。
- [Twilight60 Headshots 1.0.0](Headshots/README.md) を同梱しています。ヘッドショットは散弾10倍、ほかの即着弾の銃5倍です。胴の倍率は1倍です。火薬鉱石と腐った肉のどちらからも火薬を作れます。

## 一括破壊の使い方

起動時は両方オフです。キーを1回押してオンにし、同じキーをもう1回押すとオフに戻ります。ノートで音量などが変わる場合は、Fnを押しながら操作してください。

| キー | MOD | オンのときの操作 |
| --- | --- | --- |
| F6 | [CutAllSMP](https://www.curseforge.com/minecraft/mc-mods/ikkatsuhakai-axe/files/9759902) | 斧で原木を切ると、つながった原木をまとめて伐採 |
| F7 | [MineAllSMP](https://www.curseforge.com/minecraft/mc-mods/break-all-of-the-same-block-and-more/files/9759883) | ツルハシで鉱石などを掘ると、つながった同種の対象ブロックをまとめて採掘 |

建築物の原木や黒曜石も対象です。花崗岩、閃緑岩、安山岩と各磨き版は一括採掘から除外しています。拠点の修繕前にはオフを確認してください。建築メニューのMは従来どおり使えます。

## 犬の追加要素

[犬種ごとの出現場所・能力・操作](TrailDogs/犬種と出現場所.txt) を参照してください。成犬の見た目は実寸モデルの1.25倍です。旧版のシュナウザーはミニとして引き継ぎます。棒を持って飼い犬を右クリックし、スタイルのスキン一覧から Trail Dogs を探すと7種類を選べます。

## 開発

以下の手順では犬MODと、ベースとなるv2.8.0の45個版をビルドします。v2.10.0の54個版を遊ぶ場合は上の配布ZIPを使ってください。

JDK 21、Python 3.10以降、Node.js、指定版のNeoForgeが入ったMinecraftフォルダーを使います。`--mods` は Doggy Talents Next 1.19.0 の入ったフォルダーです。

```powershell
python TrailDogs/build.py --mc "<librariesとversionsがあるフォルダー>" --jdk "<JDK21>" --mods "<modsフォルダー>"
python build_pack.py
```

`TrailDogs/out` に犬MOD、`dist` に配布用ファイルができます。リリース時は `pack/files.lock.json` のSHA-256と照合します。ファイルを意図的に更新したときは、内容と新しいハッシュを確認してから記録を更新します。`--qa` で生成される動作確認用MODをプレイ環境に入れないでください。

モデルは `TrailDogs/art`、犬種と描画の処理は `TrailDogs/src` にあります。StorageBox移植版のクレジットは [変更記録](pack/StorageBox-NOTICE.txt) と [ライセンス](pack/StorageBox-LICENSE.txt) にあります。
