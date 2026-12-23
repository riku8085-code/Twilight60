# Twilight60

デスクトップとノートで同じ44個のMODを使うためのMinecraft Java用パックです。ワールド、プレイヤー情報、ランチャーの設定は含みません。

**Minecraft 1.21.1 ／ NeoForge 21.1.268 ／ Java 21 ／ Trail Dogs 1.1.0**

## ノートに入れる

1. [v2.7.0の配布ページ](https://github.com/riku8085-code/Twilight60/releases/tag/v2.7.0)の Assets から **Twilight60-2.7.0-CurseForge.zip** を保存します。GitHubの Source code は開発用です。
2. ZIPを解凍せずに、CurseForgeのMinecraftでインポートを開き、ZIPファイルを選択します。[CurseForgeの手順](https://support.curseforge.com/support/solutions/articles/9000198501-exporting-and-importing-modpacks)
3. 新しいプロファイルのフォルダーを開きます。**Twilight60-Check.html** をEdgeかChromeで開いて、そのプロファイルの `mods` を選びます。照合ページは配布ページにもあります。44個すべて一致したら両方のPCで同じMODを使えます。

CurseForgeから取得するファイルはMOD 36個とBSL 1個です。ZIPには専用MODと移植版計8個、軽量設定、建築サンプルを含みます。初回の取り込みにはインターネット接続が必要です。ノートの初期設定はメモリ目安5120 MB、60fps上限、描画6チャンク、シェーダーオフです。

## 既存の構成を更新する

ほかの43個が同じ場合は、ゲームを終了し、既存の `trail-dogs-*.jar` を `mods` の外に退避してから、配布ページの `trail-dogs-1.1.0-neoforge-1.21.1.jar` を1つ入れます。新規インポートには同梱済みです。既存ワールドは更新前に控えを取ってください。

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
