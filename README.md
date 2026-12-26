# Twilight60

**v2.13.0 ／ Warp Pipes 1.0.0**

**[54個 → 55個の差分ZIPをダウンロード](https://github.com/riku8085-code/Twilight60/releases/download/v2.13.0/Twilight60-2.12.0-to-2.13.0-WarpPipes.zip)**　[55個版の照合ページ](https://github.com/riku8085-code/Twilight60/releases/download/v2.13.0/Twilight60-Check.html)　[SHA-256一覧](https://github.com/riku8085-code/Twilight60/releases/download/v2.13.0/SHA256SUMS.txt)

Minecraft Java 1.21.1 ／ NeoForge 21.1.268 ／ Java 21 ／ MOD 55個

## v2.12.0 から更新する

1. ゲームを終了し、プロファイルとワールドをバックアップします。差分ZIPはプロファイルの外で展開します。
2. 展開先の `mods` にある **`warp-pipes-1.0.0-neoforge-1.21.1.jar` だけ**をプレイ用の `mods` に追加します。BuildCraftを含む既存の54個と設定はそのまま使います。
3. 同封の `Twilight60-Check.html` をEdgeかChromeで開き、プレイ用の `mods` を選びます。ホストと参加者の全員に **「全55個のMODが一致しました」** と表示されれば完了です。すでに一致するPCでは作業不要です。

v2.10.0 と v2.11.0 は、先に [Trail Dogs 1.6.1 の差分](https://github.com/riku8085-code/Twilight60/releases/tag/v2.12.0) を適用してください。新規の場合は [v2.10.0 新規用ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.10.0/Twilight60-54-CurseForge.zip) をCurseForgeにインポートし、Trail Dogs、Warp Pipes の順に更新します。

## クアーリーと拠点をつなぐ

JEIで `@warppipes` と検索できます。1回のクラフトで同じ種類が2本できるので、空の手でそれぞれを右クリックし、同じ周波数で「送信」と「受信」に設定します。

| 用途 | 送信側 | 受信側 |
| --- | --- | --- |
| 採掘物を倉庫へ | クアーリー → 金輸送パイプ → 輸送ワープパイプ | 輸送ワープパイプ → チェスト |
| 拠点から送電 | 石エンジン → MJワープパイプ | MJワープパイプ → クアーリー |

同じディメンションで、同じ種類・周波数の端点がつながります。周波数は0〜9999で、プレイヤー間で共有します。複数の受信先に分配でき、接続中の端点はチャンクを維持します。

MJ送信側は最大 **10,000 MJ** を蓄えられます。「蓄電する」で送電を止め、「送信を再開」で放電します。ブロックを壊すと内部のMJは失われます。輸送先が満杯になると送信側の9スロットで荷物を保留します。

[レシピ・接続例・蓄電と切断の手順](WarpPipes/ワープパイプの使い方.txt)

## Trail Dogs 1.6.1 の12犬種

- 柴犬、ボルゾイ、ビーグル、ボーダーコリー、シベリアンハスキーが仲間入り。12犬種が合計25のバイオームに分かれて出現します。体格を犬種別に調整し、ハスキーは3色とも丸い目にしました。
- 各犬種に3つの毛色があります。野生では通常色85%、準レア14%、レア1%です。レア犬はJadeに「（レア）」と表示され、最大HP＋6、攻撃＋1、防御＋1の補正が付きます。
- 1匹ごとに犬種固有の特性3種類から1つと、性格5種類から1つが決まります。性格によって行動と能力値が変わり、お座りや笛の指示が優先されます。
- 12犬種は野生で仲間にするか、繁殖で迎えます。犬種と毛色は固定です。普通の狼から育てた犬は従来どおりで、12犬種への着せ替えはできません。

**紙を持って右クリック**すると、仲間になる前でも性格や特性の効果が分かります。紙は消費しません。

[出現場所・仲間にする方法・繁殖](TrailDogs/犬種と出現場所.txt)　[性格と全36特性の効果](TrailDogs/12犬種の特性.md)

## v2.11.0 または v2.10.0 から v2.12.0 に更新する

1. ゲームを終了し、プロファイルとワールドをバックアップします。[差分ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.12.0/Twilight60-2.11.0-to-2.12.0-TrailDogs.zip) をプロファイルの外で展開します。
2. 遊ぶプロファイルの `mods` から、古い `trail-dogs-*.jar` を外へ移して保管します。v2.11.0 は 1.2.0、v2.10.0 は 1.1.0 が対象です。
3. 展開した `mods` から **`trail-dogs-1.6.1-neoforge-1.21.1.jar` だけ**を入れます。ほかの53個と設定はそのままです。v2.10.0 からも直接更新できます。
4. 同封の `Twilight60-Check.html` をEdgeかChromeで開き、遊ぶプロファイルの `mods` を選びます。ホストと参加者の両方で **「全54個のMODが一致しました」** と表示されたら完了です。ここで54個になったら、ページ冒頭の手順で Warp Pipes を追加します。

新規の場合は [v2.10.0 新規用ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.10.0/Twilight60-54-CurseForge.zip) をCurseForgeにインポートし、上の手順で更新します。v2.9.0 の53個版は先に [IC2とCuriosの差分](https://github.com/riku8085-code/Twilight60/releases/tag/v2.10.0) を適用してください。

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

続けて v2.12.0 の Trail Dogs と v2.13.0 の Warp Pipes を順に適用します。

## 旧版と照合方法

v2.8.0の45個版を更新する場合は、[v2.9.0の手順](https://github.com/riku8085-code/Twilight60/releases/tag/v2.9.0) で53個に揃えてから、IC2、Trail Dogs、Warp Pipes の順に差分を適用してください。旧版を残して54個版を別のプロファイルにインポートする方法もあります。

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

## 開発

### Warp Pipes と55個版の差分

[公開版 v2.12.0 の差分ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.12.0/Twilight60-2.11.0-to-2.12.0-TrailDogs.zip) をリポジトリのルートに置きます。Windows、JDK 25.0.4（`--release 21`）、Python 3.10、NeoForge 21.1.268 と BuildCraft Community Edition 8.0.35 でビルドしました。

```powershell
python WarpPipes/build.py --mc "<librariesとversionsがあるフォルダー>" --jdk "<JDK25>" --mods "<modsフォルダー>"
python updates/2.13.0/pack.py Twilight60-2.11.0-to-2.12.0-TrailDogs.zip
```

`WarpPipes/art.py` がモデル、レシピ、言語ファイルを生成します。ビルドしたJARは `WarpPipes/out` に出力されます。配布用スクリプトは [更新情報](updates/2.13.0/changes.json) のSHA-256を照合し、`dist/2.13.0` に差分ZIP、照合ページ、チェックサムを作ります。検証用の `warpprobe.jar` はプレイ環境に入れないでください。

### Trail Dogs と v2.12.0 の差分

犬MODと差分ZIPをビルドします。[v2.11.0 の差分ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.11.0/Twilight60-2.10.0-to-2.11.0-TrailDogs.zip)をリポジトリのルートに置いてください。旧45個版の `build_pack.py` を使う場合は [v2.8.0のソース](https://github.com/riku8085-code/Twilight60/tree/v2.8.0) を参照してください。

リリースは Windows、JDK 25.0.4（`--release 21`）、Python 3.10、Node.js でビルドしました。プレイ時は Java 21 を使用します。`--mc` には指定版のNeoForgeを導入したMinecraftフォルダー、`--mods` には Doggy Talents Next 1.19.0 と Jade 15.10.5 のあるフォルダーを指定します。検証用の `--qa` では Dog Moods 1.0.0 も必要です。

```powershell
python TrailDogs/build.py --mc "<librariesとversionsがあるフォルダー>" --jdk "<JDK25>" --mods "<modsフォルダー>"
python updates/2.12.0/pack.py Twilight60-2.10.0-to-2.11.0-TrailDogs.zip
```

`TrailDogs/out` に犬MOD、`dist/2.12.0` に差分ZIP、照合ページ、チェックサムができます。[変更情報](updates/2.12.0/changes.json) に記録したSHA-256と照合します。`--qa` で生成される動作確認用MODをプレイ環境に入れないでください。

モデルは `TrailDogs/art`、犬種と描画の処理は `TrailDogs/src` にあります。StorageBox移植版のクレジットは [変更記録](pack/StorageBox-NOTICE.txt) と [ライセンス](pack/StorageBox-LICENSE.txt) にあります。
