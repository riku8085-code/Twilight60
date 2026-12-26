# Twilight60

**[v2.11.0 差分ZIPをダウンロード](https://github.com/riku8085-code/Twilight60/releases/download/v2.11.0/Twilight60-2.10.0-to-2.11.0-TrailDogs.zip)**　Minecraft Java 1.21.1 ／ NeoForge 21.1.268 ／ Java 21

Trail Dogs 1.2.0 で、7犬種・8スキンにまばたき、耳の動き、首かしげ、走った後の息遣いを追加しました。飼い主が近くで骨を持つと反応します。ジャイアント・シュナウザーは黒とグレーから選べます。体格と能力値は従来どおりです。

| 今の環境 | 更新方法 |
| --- | --- |
| IC2入りの v2.10.0（54個版） | 下の手順で犬MODを1個交換 |
| v2.9.0（53個版） | [IC2とCuriosの差分](https://github.com/riku8085-code/Twilight60/releases/tag/v2.10.0) で54個にしてから犬MODを交換 |
| 新しいプロファイル | [v2.10.0の新規用ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.10.0/Twilight60-54-CurseForge.zip) をCurseForgeにインポートしてから犬MODを交換 |
| すでに Trail Dogs 1.2.0 を導入済み | [照合ページ](https://github.com/riku8085-code/Twilight60/releases/download/v2.11.0/Twilight60-Check.html) で **54 / 54** なら作業不要 |

## v2.10.0 から更新する

1. ゲームを終了してプロファイルとワールドをバックアップします。[差分ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.11.0/Twilight60-2.10.0-to-2.11.0-TrailDogs.zip) はプロファイルの外で展開してください。
2. プレイ用の `mods` から `trail-dogs-1.1.0-neoforge-1.21.1.jar` を外に退避します。
3. 展開した `mods` 内の **`trail-dogs-1.2.0-neoforge-1.21.1.jar` だけ** をプレイ用の `mods` にコピーします。残り53個と設定はそのまま使えます。
4. 同封の `Twilight60-Check.html` をEdgeかChromeで開き、プレイ用の `mods` を選びます。マルチプレイではホストと参加者の双方で **54 / 54** を確認します。

## 53個版から v2.10.0 に更新する

1. ゲームを終了し、プロファイルとワールドをバックアップします。[53→54個の差分ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.10.0/Twilight60-53-to-54-IC2.zip) をプロファイルの外にある空のフォルダーに展開します。
2. Windowsで [Get-Mods.cmd](updates/2.10.0/Get-Mods.cmd) を実行します。CurseForgeから2個のJARを取得し、[SHA-256](updates/2.10.0/changes.json) が一致したときだけ展開先に `mods` を作ります。手動で取得する場合は [Curios 9.5.1](https://www.curseforge.com/minecraft/mc-mods/curios/files/6529130) と [IC2 Nostalgia 21.1.0-local.37](https://www.curseforge.com/minecraft/mc-mods/industrial-craft-2-nostalgia/files/9365653) を使います。
3. 遊ぶプロファイルの `mods` から **`curios-neoforge-9.4.2+1.21.1.jar` を外に退避**し、取得した2個のJARを入れます。ほかの52個と設定はそのまま使えます。
4. ZIP内の `Twilight60-Check.html` をEdgeかChromeで開き、遊ぶプロファイルの `mods` を選択します。両方のPCで **54 / 54** を確認します。IC2入りで保存したワールドは以前の構成で開かないでください。

## IC2で鉱石を増やす

JEIで `@ic2` を検索します。石炭を入れた Generator（発電機）の隣に Macerator（粉砕機）を置きます。鉄・金・銅の原石を1個入れると粉砕鉱石が2個できます。両方を普通のかまどで焼くと、インゴットが2個手に入ります。材料とレシピはZIP内の「IC2の始め方.txt」にあります。

## 新しく v2.10.0 を入れる

1. [Twilight60-54-CurseForge.zip](https://github.com/riku8085-code/Twilight60/releases/download/v2.10.0/Twilight60-54-CurseForge.zip) を保存します。GitHubの「Source code」は開発用です。
2. ZIPを解凍せずに、CurseForgeのMinecraftでインポートを開き、保存したZIPを選択します。[CurseForgeの手順](https://support.curseforge.com/support/solutions/articles/9000198501-exporting-and-importing-modpacks)
3. インポート後に新しいプロファイルのフォルダーを開きます。[Twilight60-Check.html](https://github.com/riku8085-code/Twilight60/releases/download/v2.10.0/Twilight60-Check.html) で **54 / 54** を確認します。

新規用ZIPには16個のMODを同梱し、CurseForgeから38個のMODとBSLを取得します。初回の取り込みにはインターネット接続が必要です。メモリ割当の目安は5120 MBです。初期設定は60fps上限、描画6チャンク、シェーダーオフです。

どちらの方法でも、最後に上の「v2.10.0 から更新する」を実行します。

## 旧版と照合方法

v2.8.0の45個版を更新する場合は、[v2.9.0の手順](https://github.com/riku8085-code/Twilight60/releases/tag/v2.9.0) で53個に揃えてから、IC2、Trail Dogs の順に差分を適用してください。旧版を残して54個版を別のプロファイルにインポートする方法もあります。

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

[犬種ごとの出現場所・能力・操作](TrailDogs/犬種と出現場所.txt) を参照してください。成犬の見た目は実寸モデルの1.25倍です。旧版のシュナウザーはミニとして引き継ぎます。棒を持って飼い犬を右クリックし、スタイルのスキン一覧から Trail Dogs を探すと7犬種・8スキンを選べます。

## 開発

犬MODと差分ZIPをビルドします。v2.10.0の新規用ZIPをリポジトリのルートに置いてください。旧45個版の `build_pack.py` を使う場合は [v2.8.0のソース](https://github.com/riku8085-code/Twilight60/tree/v2.8.0) を参照してください。

JDK 21、Python 3.10以降、Node.js、指定版のNeoForgeが入ったMinecraftフォルダーを使います。`--mods` は Doggy Talents Next 1.19.0 の入ったフォルダーです。

```powershell
python TrailDogs/build.py --mc "<librariesとversionsがあるフォルダー>" --jdk "<JDK21>" --mods "<modsフォルダー>"
python updates/2.11.0/pack.py Twilight60-54-CurseForge.zip
```

`TrailDogs/out` に犬MOD、`dist/2.11.0` に差分ZIP、照合ページ、チェックサムができます。[変更情報](updates/2.11.0/changes.json) に記録したSHA-256と照合します。`--qa` で生成される動作確認用MODをプレイ環境に入れないでください。

モデルは `TrailDogs/art`、犬種と描画の処理は `TrailDogs/src` にあります。StorageBox移植版のクレジットは [変更記録](pack/StorageBox-NOTICE.txt) と [ライセンス](pack/StorageBox-LICENSE.txt) にあります。
