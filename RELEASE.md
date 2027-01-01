# Twilight60 v2.17.0 ／ サボイア S.21 飛行艇と一人称の計器

**[v2.16.2 → v2.17.0 更新ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.17.0/Twilight60-2.16.2-to-2.17.0.zip)**　[MOD照合ページ](https://github.com/riku8085-code/Twilight60/releases/download/v2.17.0/Twilight60-Check.html)　[SHA-256一覧](https://github.com/riku8085-code/Twilight60/releases/download/v2.17.0/SHA256SUMS.txt)

Minecraft Java 1.21.1 ／ NeoForge 21.1.268 ／ Java 21 ／ MOD 61個

**v2.16.2 からの変更は Twilight Flight の1個だけです。** サボイア S.21 飛行艇を追加し、エコノミー機と緋色の複葉機を含む3機に一人称の計器と滑空時の加速を実装しました。

![水辺のサボイア S.21 飛行艇](https://raw.githubusercontent.com/riku8085-code/Twilight60/v2.17.0/updates/2.17.0/images/savoia-s21.png)

## 61個版を更新する

1. ゲームとサーバーを終了し、プロファイルとセーブをバックアップします。更新ZIPをゲームフォルダーの外に展開します。
2. プレイ用の `mods` から `twilight-flight-1.2.0-neoforge-1.21.1.jar` を別の場所に移します。
3. 展開した `mods` の **`twilight-flight-1.3.0-neoforge-1.21.1.jar`** をプレイ用の `mods` にコピーします。他の60個と設定はそのまま使います。
4. 同梱の `Twilight60-Check.html` をEdgeかChromeで開き、プレイ用の `mods` を選びます。ホストと参加者の両方で「全61個のMODが一致しました」と出れば完了です。

すでに61個が一致するPCは交換不要です。以前の版からは [v2.16.0](https://github.com/riku8085-code/Twilight60/releases/tag/v2.16.0) → [v2.16.1](https://github.com/riku8085-code/Twilight60/releases/tag/v2.16.1) → [v2.16.2](https://github.com/riku8085-code/Twilight60/releases/tag/v2.16.2) のうち必要な更新を先に適用します。旧版に戻す際は、セーブとMODをセットで更新前の状態に戻してください。

## サボイア S.21 を作る

| 作業台 | 左 | 中央 | 右 |
| --- | --- | --- | --- |
| 上段 | 赤色の染料 | プロペラ | 赤色の染料 |
| 中段 | 帆 | エンジン | 帆 |
| 下段 | 船体 | オークのボート | 船体 |

JEIで `@twilightflight` と検索し、機体にカーソルを合わせて **R** でも確認できます。後席には犬1匹かプレイヤー1人を乗せられます。荷室は27枠、機首の銃は装飾です。

## 離水と滑空

広い水面に機体を置き、空手でスニーク＋右クリックして給油します。犬を乗せる場合は、岸から骨を持って機体を右クリックしてから搭乗します。

**Space** で水上を加速し、離水速度に達したら **S** で機首を上げます。**左Shift** で出力を絞り、**W** で機首を下げると滑空中に加速します。着水直前に **S** で軽く引き起こして降下を緩めます。

![一人称の速度計、高度計、姿勢計と方位、昇降計、出力計](https://raw.githubusercontent.com/riku8085-code/Twilight60/v2.17.0/updates/2.17.0/images/savoia-glide.png)

[操縦・給油・犬の乗せ方](https://github.com/riku8085-code/Twilight60/blob/v2.17.0/updates/2.17.0/%E9%A3%9B%E8%A1%8C%E6%A9%9F%E3%81%AE%E4%BD%BF%E3%81%84%E6%96%B9.txt)　[差分一覧](https://github.com/riku8085-code/Twilight60/blob/v2.17.0/updates/2.17.0/changes.json)

61個構成の別ワールドで、離着水、犬と荷物の保存、旧版からの引き継ぎを確認しました。テストでは操縦入力を自動化し、シェーダーを無効にしています。PC2台での通信と60fps維持は未検証です。

---

# Twilight60 v2.16.2 ／ ちょこクエ復元 1.2.0

**[61個版の更新ZIPをダウンロード](https://github.com/riku8085-code/Twilight60/releases/download/v2.16.2/Twilight60-2.16.1-to-2.16.2.zip)**　[MOD照合ページ](https://github.com/riku8085-code/Twilight60/releases/download/v2.16.2/Twilight60-Check.html)　[SHA-256一覧](https://github.com/riku8085-code/Twilight60/releases/download/v2.16.2/SHA256SUMS.txt)

Minecraft Java 1.21.1 ／ NeoForge 21.1.268 ／ Java 21 ／ MOD 61個

**v2.16.1 からは `twilightcqr` 1個を交換します。** 旧版を使っている場合は、先に [v2.16.0（58個から61個へ）](https://github.com/riku8085-code/Twilight60/releases/tag/v2.16.0) と [v2.16.1](https://github.com/riku8085-code/Twilight60/releases/tag/v2.16.1) のうち必要な更新を順に適用してください。

## 61個版の更新手順

1. ゲームとサーバーを終了し、プロファイルとセーブをバックアップします。更新ZIPをゲームフォルダーの外に展開します。
2. `mods` から **`twilightcqr-1.1.0-mc1.21.1.jar`** を別の場所へ移します。ちょこクエ本体の `cqrepoured` と既存の設定はそのまま残します。
3. ZIP内の `mods` から **`twilightcqr-1.2.0-mc1.21.1.jar`** をプレイ用の `mods` にコピーします。
4. 同封の `Twilight60-Check.html` をEdgeかChromeで開き、プレイ用の `mods` を選びます。ホストと参加者の両方で「全61個のMODが一致しました」と出れば完了です。

同期対象の設定9件は変更ありません。派閥とスキンの設定例は任意です。旧版に戻すときは、セーブとMODを同時に更新前の状態に戻してください。

## 北の大壁と5種類の前哨地

**新しい建物は構造物の生成を有効にした未探索地域で探します。**

| 場所 | 見つかるもの |
| --- | --- |
| 地上世界の Z −8,000 付近 | 東西に伸びる大壁。塔のはしごから Y133 の通路に上がれます。さらに北では一部のダンジョンの生成候補が増えます |
| 平原・森林・沼地・サバンナ系 | ゴブリンが守る納屋と野営地 |
| 雪原・雪のタイガ・雪山など | 雪の前哨地2種類と改築キャンプ。盾と戦斧を持つ Gustav は基本HP400 |

**略奪は復元ダンジョン内限定です。** バックパックを背負った兵士は未開封の戦利品箱から5秒かけて最大1スタックを持ち出します。先に箱を開けるか兵士を攻撃すると止まり、倒せば取り戻せます。プレイヤーが置いた収納は対象外です。

兵士の消火・点火・野生動物の引率・騎乗を追加しました。巨大亀と亡霊の王の回復、大剣・槍・マスケットの両手条件、ディスペンサー連携、陣営旗10柄、派閥・評判・スキン設定も追加しました。

[攻略とレシピ](https://github.com/riku8085-code/Twilight60/blob/v2.16.2/updates/2.16.2/%E3%81%A1%E3%82%87%E3%81%93%E3%82%AF%E3%82%A8%E5%BE%A9%E5%85%83%E3%81%AE%E9%81%8A%E3%81%B3%E6%96%B9.md)　[兵士と略奪](https://github.com/riku8085-code/Twilight60/blob/v2.16.2/updates/2.16.2/%E8%B3%87%E6%96%99/patrol/README.md)　[派閥と評判](https://github.com/riku8085-code/Twilight60/blob/v2.16.2/updates/2.16.2/%E8%B3%87%E6%96%99/allegiance/README.md)　[スキン設定](https://github.com/riku8085-code/Twilight60/blob/v2.16.2/updates/2.16.2/%E8%B3%87%E6%96%99/skins/README.md)　[差分一覧](https://github.com/riku8085-code/Twilight60/blob/v2.16.2/updates/2.16.2/changes.json)

61個構成の新規デモ2件で、自然生成・戦闘・略奪・評判・旗の設置や保存後の再起動を確認しました。検証では移動や戦闘の補助を使用しました。PC2台での通信と60fps維持は未検証です。

ちょこクエ復元は [TeamChocoQuest の Chocolate Quest Repoured](https://github.com/TeamChocoQuest/ChocolateQuestRepoured) 用の非公式アドオンです。[クレジットと出典](https://github.com/riku8085-code/Twilight60/blob/v2.16.2/updates/2.16.2/CREDITS.txt)

---

# Twilight60 v2.16.1 ／ ちょこクエ復元 1.1.0

**[61個版の更新ZIPをダウンロード](https://github.com/riku8085-code/Twilight60/releases/download/v2.16.1/Twilight60-2.16.0-to-2.16.1.zip)**　[MOD照合ページ](https://github.com/riku8085-code/Twilight60/releases/download/v2.16.1/Twilight60-Check.html)　[SHA-256一覧](https://github.com/riku8085-code/Twilight60/releases/download/v2.16.1/SHA256SUMS.txt)

Minecraft Java 1.21.1 ／ NeoForge 21.1.268 ／ Java 21 ／ MOD 61個

**v2.16.0 から入れ替えるのは `twilightcqr` の1個だけです。** 58個版を使っている場合は、先に [v2.16.0 の手順](https://github.com/riku8085-code/Twilight60/releases/tag/v2.16.0) で61個版に更新してください。

## 61個版を更新する

1. ゲームを終了してセーブとプロファイルをバックアップし、上のZIPをゲームフォルダーの外に展開します。
2. プレイ用の `mods` から **`twilightcqr-1.0.0-mc1.21.1.jar`** を別フォルダーに移します。ちょこクエ本体の `cqrepoured` と既存の `config` は残します。
3. ZIP内の `mods` にある **`twilightcqr-1.1.0-mc1.21.1.jar`** をプレイ用の `mods` にコピーします。追加のダウンロードは不要です。
4. 今回の `Twilight60-Check.html` をEdgeかChromeで開き、プレイ用の `mods` を選びます。ホストと参加者に **全61個のMODが一致しました** と表示されれば完了です。

すでにこの版で61個すべて一致する場合、入れ替えは不要です。照合ページはMODを検査します。同期対象の設定9件に変更はありません。旧版へ戻す場合はセーブとMODを更新前の状態にそろえてください。

## 新しい建物と戦闘

構造物の生成を有効にして、**まだ生成されていない地域**を探索します。復元MODの自然生成は8種類から20種類になりました。

| 場所 | 見つかるもの |
| --- | --- |
| 凍っていない海と上空 | [海賊島、砲艦、クロー型飛行船、小型船4種類](https://github.com/riku8085-code/Twilight60/blob/v2.16.1/updates/2.16.1/%E6%B5%B7%E8%B3%8A%E5%B3%B6%E3%81%A8%E8%88%B9.md) |
| 平原、森林、湿地、サバンナ | [石工ギルドとホテル](https://github.com/riku8085-code/Twilight60/blob/v2.16.1/updates/2.16.1/%E7%9F%B3%E5%B7%A5%E3%82%AE%E3%83%AB%E3%83%89%E3%81%AE%E5%8F%96%E5%BC%95.md)。商人25人と延べ340件の取引。上空には天空宮殿 |
| 雪原や雪のタイガなど | ハードストーン要塞、灯台都市 |

ウォーカーの剣と王の盾を組み合わせる防御転移、盾25種類の耐久、対象ボスの人数補正を追加しました。亡霊の王に回転レーザーと呪いを追加し、巨大亀・海賊船長・シェロブの技を調整しました。罠と宝箱の抽選も更新し、魔法のベルを使うと本人だけに対象の枠が見えます。

[攻略・取引・罠の解除](https://github.com/riku8085-code/Twilight60/blob/v2.16.1/updates/2.16.1/%E3%81%A1%E3%82%87%E3%81%93%E3%82%AF%E3%82%A8%E5%BE%A9%E5%85%83%E3%81%AE%E9%81%8A%E3%81%B3%E6%96%B9.md)　[ボスの戦い方](https://github.com/riku8085-code/Twilight60/blob/v2.16.1/updates/2.16.1/%E3%83%9C%E3%82%B9%E3%81%AE%E6%88%A6%E3%81%84%E6%96%B9.md)　[宝箱の中身](https://github.com/riku8085-code/Twilight60/blob/v2.16.1/updates/2.16.1/%E5%AE%9D%E7%AE%B1.md)　[差分の一覧](https://github.com/riku8085-code/Twilight60/blob/v2.16.1/updates/2.16.1/changes.json)

新規の試験ワールド2件で、保存と再起動、自然生成、取引、戦闘、王冠の重複防止を確認しました。試験では移動や戦闘の補助を使っています。PC2台での通信と60fps維持は未確認です。

ちょこクエ復元は [TeamChocoQuest の Chocolate Quest Repoured](https://github.com/TeamChocoQuest/ChocolateQuestRepoured) 用の非公式アドオンです。[クレジットと出典](https://github.com/riku8085-code/Twilight60/blob/v2.16.1/updates/2.16.1/CREDITS.txt)

---

# Twilight60 v2.16.0 ／ 飛行機とちょこクエ最終決戦

**[58個 → 61個の差分ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.16.0/Twilight60-2.15.0-to-2.16.0.zip)**　[61個版の照合ページ](https://github.com/riku8085-code/Twilight60/releases/download/v2.16.0/Twilight60-Check.html)　[SHA-256一覧](https://github.com/riku8085-code/Twilight60/releases/download/v2.16.0/SHA256SUMS.txt)

Minecraft Java 1.21.1 ／ NeoForge 21.1.268 ／ Java 21 ／ MOD 61個

## 58個版から更新する

1. ゲームを終了し、プロファイルとワールドをバックアップします。差分ZIPをゲームフォルダーの外に新しく作ったフォルダーに展開します。
2. 展開先の **`Get-Mods.cmd`** を実行します。同封の2個を検査し、[Immersive Aircraft 1.8.0](https://modrinth.com/mod/immersive-aircraft/version/UAcoOTV0) と [Man of Many Planes 0.2.3](https://modrinth.com/mod/man-of-many-planes/version/cQxBmeEC) を取得します。**`Verified 4 of 4`** が出たら次へ進みます。
3. プレイ用の `mods` から **`twilightcqr-0.9.0-mc1.21.1.jar` だけ**を別の場所に移します。ちょこクエ本体の `cqrepoured`、残りのMOD、既存の `config` はそのまま使います。
4. 展開先の `mods` にそろった **4個のJAR** をプレイ用の `mods` にコピーします。
5. 同封の `Twilight60-Check.html` をEdgeかChromeで開き、プレイ用の `mods` を選びます。ホストと参加者の両方で **全61個のMODが一致しました** と表示されれば完了です。

すでに61個ある場合は、先に照合してください。全件一致なら入れ替えは不要です。照合ページはMODのみを検査します。同期対象の設定9件に変更はありません。旧版の `config/twilightcqr/relicsites` の建物3件と `enable.txt` も引き継ぎます。

## 今回の追加・更新

- **Twilight Flight 1.2.0** で、エコノミー機と緋色の複葉機に飼い犬1匹と荷物27枠を載せられます。地上でエンジンを止め、骨を持って機体を右クリックすると犬が乗り降りします。離陸はSpaceで加速し、「離陸速度」が出たらSで機首を上げます。[レシピ・給油・操縦方法](https://github.com/riku8085-code/Twilight60/blob/v2.16.0/updates/2.16.0/%E9%A3%9B%E8%A1%8C%E6%A9%9F%E3%81%AE%E4%BD%BF%E3%81%84%E6%96%B9.txt)
- **ちょこクエ復元 0.9.0 → 1.0.0** で、未探索のジャングルには亡霊の城跡と迷宮が出現します。エンドではエンダーアイを持って空中に向けてスニーク＋右クリックすると、最終決戦場の方角と距離がわかります。[攻略手順と報酬](https://github.com/riku8085-code/Twilight60/blob/v2.16.0/updates/2.16.0/%E3%81%A1%E3%82%87%E3%81%93%E3%82%AF%E3%82%A8%E5%BE%A9%E5%85%83%E3%81%AE%E9%81%8A%E3%81%B3%E6%96%B9.md)

ちょこクエ復元は [TeamChocoQuest の Chocolate Quest Repoured](https://github.com/TeamChocoQuest/ChocolateQuestRepoured) 用の非公式アドオンです。[作者・配布元](https://github.com/riku8085-code/Twilight60/blob/v2.16.0/updates/2.16.0/CREDITS.txt)　[取得ツールの内容](https://github.com/riku8085-code/Twilight60/blob/v2.16.0/updates/2.16.0/Get-Mods.cmd)　[変更ファイルとハッシュ](https://github.com/riku8085-code/Twilight60/blob/v2.16.0/updates/2.16.0/changes.json)

---

# Twilight60 v2.15.0 ／ 自作列車と3種類の動力

**[56個 → 58個の差分ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.15.0/Twilight60-2.14.0-to-2.15.0.zip)**　[作業台の配置図と車両の作り方](https://github.com/riku8085-code/Twilight60/blob/v2.15.0/TwilightRail/README.md)　[58個版の照合ページ](https://github.com/riku8085-code/Twilight60/releases/download/v2.15.0/Twilight60-Check.html)　[SHA-256一覧](https://github.com/riku8085-code/Twilight60/releases/download/v2.15.0/SHA256SUMS.txt)

Minecraft Java 1.21.1 ／ NeoForge 21.1.268 ／ Java 21 ／ MOD 58個

## 56個版から更新する

1. ゲームを閉じ、プロファイルとワールドをバックアップします。**差分ZIPをゲームフォルダー外に展開**します。
2. 展開先の **`Get-Mods.cmd`** を実行します。自作のTwilight Railは同封済みです。Create 6.0.10をModrinthから取得し、両方のSHA-256が一致すると `Verified 2 of 2` と表示します。[手動でCreateを取得する](https://modrinth.com/mod/create/version/UjX6dr61)こともできます。
3. 展開先の `mods` から次の2個を、プレイ用プロファイルの `mods` に追加します。元の56個と設定はそのまま使います。
   - `create-1.21.1-6.0.10.jar`
   - `twilight-rail-1.0.0-neoforge-1.21.1.jar`
4. 同封の `Twilight60-Check.html` をEdgeかChromeで開き、遊ぶプロファイルの `mods` を選びます。ホスト・参加者ともに **全58個のMODが一致しました** と出れば完了です。

すでに58個版の場合は照合のみで確認できます。55個版からは先に [v2.14.0 の差分](https://github.com/riku8085-code/Twilight60/releases/tag/v2.14.0) を適用してください。

## 最初の列車を作る

JEIで `@twilightrail` を検索し、作りたいユニットにカーソルを合わせて **R** を押します。線路・駅・運転台・シート・超粘着剤を作業台で用意し、駅で台車を2つ置きます。自作した車体に動力を接着し、組み立てを確定すると運転できます。

| 動力 | 直線最高速度 | 強化に使う主な材料 |
| --- | ---: | --- |
| 動力なし | 40 km/h | 試運転用 |
| 蒸気 | 80 km/h | 鉄道用ケーシング、溶鉱炉、銅ブロック |
| ディーゼル | 120 km/h | 蒸気機関ユニット、BuildCraftの燃焼エンジン |
| 電気 | 160 km/h | ディーゼル機関ユニット、IC2の発展回路と電動モーター |

編成内の最速の動力を採用します。燃料は任意で、消費中は加速度が25%上がります。駅で分解して動力を載せ替えられます。時刻表と村人を使えば自動運転もできます。

CreateとIC2 Nostalgiaの連携レシピを調整しました。スズと銀はこの構成のインゴットを出力し、存在しない品物を出力するレシピは読み込みません。

[取得ツールの内容](https://github.com/riku8085-code/Twilight60/blob/v2.15.0/updates/2.15.0/Get-Mods.cmd)　[変更ファイルとハッシュ](https://github.com/riku8085-code/Twilight60/blob/v2.15.0/updates/2.15.0/changes.json)

別ワールドで14通りのクラフト、手動・自動運転での3種類の最高速度、自動停車、保存と再起動を確認しました。ノート実機との2台同時接続は未検証です。

---

# Twilight60 v2.14.0 ／ Trail Dogs 1.8.0・Front Drops 1.0.0

**[55個 → 56個の差分ZIPをダウンロード](https://github.com/riku8085-code/Twilight60/releases/download/v2.14.0/Twilight60-2.13.0-to-2.14.0.zip)**　[56個版の照合ページ](https://github.com/riku8085-code/Twilight60/releases/download/v2.14.0/Twilight60-Check.html)　[SHA-256一覧](https://github.com/riku8085-code/Twilight60/releases/download/v2.14.0/SHA256SUMS.txt)

Minecraft Java 1.21.1 ／ NeoForge 21.1.268 ／ Java 21 ／ MOD 56個

## 55個版から更新する

1. ゲームを終了し、プロファイルとワールドをバックアップします。差分ZIPをプロファイルの外に展開します。
2. 遊ぶプロファイルの `mods` から **`trail-dogs-1.6.1-neoforge-1.21.1.jar` を外に退避**します。先に1.7.0を導入した場合は1.7.0を退避します。Doggy Talents Nextは残します。
3. 展開先の `mods` にある **2個のJAR** をプレイ用の `mods` にコピーします。ほかの54個と設定はそのまま使います。
4. 同封の `Twilight60-Check.html` をEdgeかChromeで開き、プレイ用の `mods` を選びます。ホストと参加者の全員に **「全56個のMODが一致しました」** と表示されれば完了です。

| 変更 | 対象ファイル |
| --- | --- |
| 入れ替え | `trail-dogs-1.8.0-neoforge-1.21.1.jar` |
| 追加 | `front-drops-1.0.0-neoforge-1.21.1.jar` |

## 今回の変更

- **一括破壊**　Front Drops 1.0.0で、F6の一括伐採とF7の一括採掘のドロップが足元の約1ブロック前に集まります。単独で壊したブロック、以前から落ちていたアイテム、経験値はそのままです。
- **ミニチュアダックスフンド**　沼地の水辺にある草地で出会えます。空が見えない洞窟や屋根の下では、モンスターから受けるダメージが20%減ります。
- **ウルフドッグ**　暗い森や石だらけの山頂に出現します。野生では先回りや側面からの攻撃を狙います。見つかる前から骨を持ってしゃがみ、1秒以上あけて3本与えると仲間になります。仲間になると絆補正で最大HP＋4、攻撃＋2、防御＋1、移動速度＋3%が付きます。

[一括破壊の使い方](https://github.com/riku8085-code/Twilight60/blob/v2.14.0/FrontDrops/一括破壊の使い方.txt)　[14犬種の出現場所と繁殖](https://github.com/riku8085-code/Twilight60/blob/v2.14.0/TrailDogs/犬種と出現場所.txt)　[性格と全42特性](https://github.com/riku8085-code/Twilight60/blob/v2.14.0/TrailDogs/14犬種の特性.md)

## 54個版以前からの更新

Warp Pipesが入っていない v2.12.0 は、先に [55個版の差分](https://github.com/riku8085-code/Twilight60/releases/download/v2.13.0/Twilight60-2.12.0-to-2.13.0-WarpPipes.zip) を適用します。v2.10.0 と v2.11.0 はその前に [v2.12.0 の差分](https://github.com/riku8085-code/Twilight60/releases/tag/v2.12.0) を適用します。新規の場合は [v2.10.0 新規用ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.10.0/Twilight60-54-CurseForge.zip) をCurseForgeにインポートしてから順に更新してください。

別ワールドで一括破壊時のドロップ集約、14犬種の出現設定と42種類の外見、ウルフドッグの追跡・噛みつき・手なずけを確認しました。ノート実機との2台同時接続は未検証です。

---

# Twilight60 v2.13.0 ／ Warp Pipes 1.0.0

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

[レシピ・接続例・蓄電と切断の手順](https://github.com/riku8085-code/Twilight60/blob/v2.13.0/WarpPipes/ワープパイプの使い方.txt)

別ワールドで石エンジンからの入力、クアーリーへの送電、満杯時の待機と再開、ディメンション間の転送禁止、保存後の復元、切断時のチャンク維持解除を確認しました。ノート実機と2台での同時接続は未検証です。

---

## Twilight60 v2.12.0 ／ Trail Dogs 1.6.1

**[v2.12.0 差分ZIPをダウンロード](https://github.com/riku8085-code/Twilight60/releases/download/v2.12.0/Twilight60-2.11.0-to-2.12.0-TrailDogs.zip)**　[MOD照合ページ](https://github.com/riku8085-code/Twilight60/releases/download/v2.12.0/Twilight60-Check.html)　[SHA-256一覧](https://github.com/riku8085-code/Twilight60/releases/download/v2.12.0/SHA256SUMS.txt)

Minecraft Java 1.21.1 ／ NeoForge 21.1.268 ／ Java 21 ／ MOD 54個

## 犬種が7種から12種に増えました

- 柴犬、ボルゾイ、ビーグル、ボーダーコリー、シベリアンハスキーが仲間入り。12犬種が合計25のバイオームに分かれて出現します。体格を犬種別に調整し、ハスキーは3色とも丸い目にしました。
- 各犬種に3つの毛色があります。野生では通常色85%、準レア14%、レア1%です。レア犬はJadeに「（レア）」と表示され、最大HP＋6、攻撃＋1、防御＋1の補正が付きます。
- 1匹ごとに犬種固有の特性3種類から1つと、性格5種類から1つが決まります。性格によって行動と能力値が変わり、お座りや笛の指示が優先されます。
- 12犬種は野生で仲間にするか、繁殖で迎えます。犬種と毛色は固定です。普通の狼から育てた犬は従来どおりで、12犬種への着せ替えはできません。

**紙を持って右クリック**すると、仲間になる前でも性格や特性の効果が分かります。紙は消費しません。

[出現場所・仲間にする方法・繁殖](https://github.com/riku8085-code/Twilight60/blob/v2.12.0/TrailDogs/犬種と出現場所.txt)　[性格と全36特性の効果](https://github.com/riku8085-code/Twilight60/blob/v2.12.0/TrailDogs/12犬種の特性.md)

## v2.11.0 または v2.10.0 から更新する

1. ゲームを終了し、プロファイルとワールドをバックアップします。[差分ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.12.0/Twilight60-2.11.0-to-2.12.0-TrailDogs.zip) をプロファイルの外で展開します。
2. 遊ぶプロファイルの `mods` から、古い `trail-dogs-*.jar` を外へ移して保管します。v2.11.0 は 1.2.0、v2.10.0 は 1.1.0 が対象です。
3. 展開した `mods` から **`trail-dogs-1.6.1-neoforge-1.21.1.jar` だけ**を入れます。ほかの53個と設定はそのままです。v2.10.0 からも直接更新できます。
4. 同封の `Twilight60-Check.html` をEdgeかChromeで開き、遊ぶプロファイルの `mods` を選びます。ホストと参加者の両方で **「全54個のMODが一致しました」** と表示されたら完了です。すでに一致している場合は交換不要です。

新規の場合は [v2.10.0 新規用ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.10.0/Twilight60-54-CurseForge.zip) をCurseForgeにインポートし、上の手順で更新します。v2.9.0 の53個版は先に [IC2とCuriosの差分](https://github.com/riku8085-code/Twilight60/releases/tag/v2.10.0) を適用してください。

別ワールドで12犬種の表示、繁殖、特性、性格、レア表示、ハスキーの目元を確認しました。ノート実機での更新と2台同時接続は未検証です。

---

## Twilight60 v2.11.0 ／ Trail Dogs 1.2.0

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

[犬種・操作ガイド](https://github.com/riku8085-code/Twilight60/blob/v2.11.0/TrailDogs/犬種と出現場所.txt)　[配布ファイルのSHA-256](https://github.com/riku8085-code/Twilight60/releases/download/v2.11.0/SHA256SUMS.txt)

デモワールドで8スキンの反応、おすわり、休息を確認しました。走る動きはテスト中にその場で再現しました。ノート実機と2台での同時接続は未検証です。

---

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
