# Twilight60 Headshots 1.0.0

[差分ZIPをダウンロード](https://github.com/riku8085-code/Twilight60/releases/download/headshots-v1.0.0/Twilight60-Headshots-1.0.0.zip) · [導入手順](INSTALL.txt)

Minecraft Java 1.21.1、NeoForge 21.1.268、Point Blank 1.11.1向けの追加MODと設定です。標準のヘッドショット倍率は `config/pointblank-common.toml` の `headshotDamageModifier = 5.0` で指定します。追加MODはPoint Blankが頭への命中と判定したときだけ、現在の射撃モードの弾種と散弾数を見て12ゲージ散弾の倍率を10倍にします。

| 射撃モード | 頭 | 胴 |
| --- | ---: | ---: |
| M590、M870、SPAS-12、M1014、AA-12、Citori CXS、HS12 | 10倍 | 1倍 |
| 取り付け式M870の散弾 | 10倍 | 1倍 |
| ライフル、ハンドガンなどの通常射撃 | 5倍 | 1倍 |

散弾は命中した粒ごとに判定されます。防具や距離による補正があるため、最終的なHPの減り方はこの表の比率と異なることがあります。爆発物の威力、弾薬レシピ、敵の難易度は変更しません。

## 動作確認

新しいデモワールドで、変更前と変更後の銃57丁について、射撃モードの切り替えを含む105件を比較しました。5m先のゾンビに対し、Point Blankの命中処理に胴・頭・胴の順で座標を渡し、防具による軽減前のダメージを記録しました。胴の値はすべて変更前と一致しました。G41で通常射撃から取り付け式M870に切り替え、通常射撃に戻すと、倍率は5倍、10倍、5倍の順に変わりました。実際の照準操作、拡散の分布、PvPや2台同時のマルチプレイは未確認です。

## ローカルでビルドする

Python 3.10以降とJDK 21以降を使用します。通常のMinecraftランチャーでNeoForge 21.1.268を導入済みの環境を用意します。`--minecraft` には `libraries` と `versions` があるディレクトリ、`--mods` にはPoint Blank 1.11.1とGeckoLib 4.8.3が入っているフォルダーを指定します。必要なJARは手元にあるものだけを読み込みます。

```powershell
python build.py --minecraft "$env:APPDATA/.minecraft" --mods "C:/Games/Twilight60/mods"
```

成果物は `out/twilight-headshots-1.0.0-mc1.21.1.jar` です。Point Blank本体は含みません。
