# Twilight60

**[Twilight60 v2.17.0 ／ サボイア S.21 飛行艇と一人称の計器](https://github.com/riku8085-code/Twilight60/releases/tag/v2.17.0)**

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

**[Twilight60 v2.16.2 ／ ちょこクエ復元 1.2.0](https://github.com/riku8085-code/Twilight60/releases/tag/v2.16.2)**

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

**[Twilight60 v2.16.1 ／ ちょこクエ復元 1.1.0](https://github.com/riku8085-code/Twilight60/releases/tag/v2.16.1)**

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

**[v2.16.0 ／ 飛行機とちょこクエ最終決戦](https://github.com/riku8085-code/Twilight60/releases/tag/v2.16.0)**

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

**v2.15.0 ／ Create 6.0.10・Twilight Rail 1.0.0**

**[56個 → 58個の差分ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.15.0/Twilight60-2.14.0-to-2.15.0.zip)**　[作業台の配置図と車両の作り方](https://github.com/riku8085-code/Twilight60/blob/v2.15.0/TwilightRail/README.md)　[58個版の照合ページ](https://github.com/riku8085-code/Twilight60/releases/download/v2.15.0/Twilight60-Check.html)　[SHA-256一覧](https://github.com/riku8085-code/Twilight60/releases/download/v2.15.0/SHA256SUMS.txt)

Minecraft Java 1.21.1 ／ NeoForge 21.1.268 ／ Java 21 ／ MOD 58個

## 56個版から更新する

1. ゲームを閉じ、プロファイルとワールドをバックアップします。**差分ZIPをゲームフォルダー外に展開**します。
2. 展開先の **`Get-Mods.cmd`** を実行します。自作のTwilight Railは同封済みです。Create 6.0.10をModrinthから取得し、両方のSHA-256が一致すると `Verified 2 of 2` と表示します。[手動でCreateを取得する](https://modrinth.com/mod/create/version/UjX6dr61)こともできます。
3. 展開先の `mods` から次の2個を、プレイ用プロファイルの `mods` に追加します。元の56個と設定はそのまま使います。
   - `create-1.21.1-6.0.10.jar`
   - `twilight-rail-1.0.0-neoforge-1.21.1.jar`
4. 同封の `Twilight60-Check.html` をEdgeかChromeで開き、遊ぶプロファイルの `mods` を選びます。ホスト・参加者ともに **全58個のMODが一致しました** と出れば完了です。

58個版がそろったら [v2.16.0](https://github.com/riku8085-code/Twilight60/releases/tag/v2.16.0) で61個に増やし、最後に冒頭の v2.16.1 を適用します。55個版からは先に [v2.14.0 の差分](https://github.com/riku8085-code/Twilight60/releases/tag/v2.14.0) を適用してください。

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

## 55個版から56個版に更新する

[55個 → 56個の差分ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.14.0/Twilight60-2.13.0-to-2.14.0.zip) を使います。完了後は58個版、61個版の順に更新します。

1. ゲームを終了し、プロファイルとワールドをバックアップします。差分ZIPをプロファイルの外に展開します。
2. 遊ぶプロファイルの `mods` から **`trail-dogs-1.6.1-neoforge-1.21.1.jar` を外に退避**します。先に1.7.0を導入した場合は1.7.0を退避します。Doggy Talents Nextは残します。
3. 展開先の `mods` にある **2個のJAR** をプレイ用の `mods` にコピーします。ほかの54個と設定はそのまま使います。
4. 同封の `Twilight60-Check.html` をEdgeかChromeで開き、プレイ用の `mods` を選びます。ホストと参加者の全員に **「全56個のMODが一致しました」** と表示されれば完了です。

| 変更 | 対象ファイル |
| --- | --- |
| 入れ替え | `trail-dogs-1.8.0-neoforge-1.21.1.jar` |
| 追加 | `front-drops-1.0.0-neoforge-1.21.1.jar` |

## 56個版の変更

- **一括破壊**　Front Drops 1.0.0で、F6の一括伐採とF7の一括採掘のドロップが足元の約1ブロック前に集まります。単独で壊したブロック、以前から落ちていたアイテム、経験値はそのままです。
- **ミニチュアダックスフンド**　沼地の水辺にある草地で出会えます。空が見えない洞窟や屋根の下では、モンスターから受けるダメージが20%減ります。
- **ウルフドッグ**　暗い森や石だらけの山頂に出現します。野生では先回りや側面からの攻撃を狙います。見つかる前から骨を持ってしゃがみ、1秒以上あけて3本与えると仲間になります。仲間になると絆補正で最大HP＋4、攻撃＋2、防御＋1、移動速度＋3%が付きます。

[一括破壊の使い方](FrontDrops/一括破壊の使い方.txt)　[14犬種の出現場所と繁殖](TrailDogs/犬種と出現場所.txt)　[性格と全42特性](TrailDogs/14犬種の特性.md)

## 54個版以前からの更新

Warp Pipesが入っていない v2.12.0 は、先に [55個版の差分](https://github.com/riku8085-code/Twilight60/releases/download/v2.13.0/Twilight60-2.12.0-to-2.13.0-WarpPipes.zip) を適用します。v2.10.0 と v2.11.0 はその前に [v2.12.0 の差分](https://github.com/riku8085-code/Twilight60/releases/tag/v2.12.0) を適用します。新規の場合は [v2.10.0 新規用ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.10.0/Twilight60-54-CurseForge.zip) をCurseForgeにインポートしてから順に更新してください。

## クアーリーと拠点をつなぐ

JEIで `@warppipes` と検索できます。1回のクラフトで同じ種類が2本できるので、空の手でそれぞれを右クリックし、同じ周波数で「送信」と「受信」に設定します。

| 用途 | 送信側 | 受信側 |
| --- | --- | --- |
| 採掘物を倉庫へ | クアーリー → 金輸送パイプ → 輸送ワープパイプ | 輸送ワープパイプ → チェスト |
| 拠点から送電 | 石エンジン → MJワープパイプ | MJワープパイプ → クアーリー |

同じディメンションで、同じ種類・周波数の端点がつながります。周波数は0〜9999で、プレイヤー間で共有します。複数の受信先に分配でき、接続中の端点はチャンクを維持します。

MJ送信側は最大 **10,000 MJ** を蓄えられます。「蓄電する」で送電を止め、「送信を再開」で放電します。ブロックを壊すと内部のMJは失われます。輸送先が満杯になると送信側の9スロットで荷物を保留します。

[レシピ・接続例・蓄電と切断の手順](WarpPipes/ワープパイプの使い方.txt)

## Trail Dogs 1.8.0 の14犬種

- 14犬種が合計28のバイオームに分かれて出現します。各犬種に専用の体格と表情があります。
- 各犬種に3つの毛色があります。野生では通常色85%、準レア14%、レア1%です。レア犬はJadeに「（レア）」と表示され、最大HP＋6、攻撃＋1、防御＋1の補正が付きます。
- 1匹ごとに犬種固有の特性3種類から1つと、性格5種類から1つが決まります。性格によって行動と能力値が変わり、お座りや笛の指示が優先されます。
- 14犬種は野生で仲間にするか、繁殖で迎えます。犬種と毛色は固定です。普通の狼から育てた犬は従来どおりで、14犬種への着せ替えはできません。

**紙を持って右クリック**すると、仲間になる前でも性格や特性の効果が分かります。紙は消費しません。

[出現場所・仲間にする方法・繁殖](TrailDogs/犬種と出現場所.txt)　[性格と全42特性の効果](TrailDogs/14犬種の特性.md)

## v2.11.0 または v2.10.0 から v2.12.0 に更新する

1. ゲームを終了し、プロファイルとワールドをバックアップします。[差分ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.12.0/Twilight60-2.11.0-to-2.12.0-TrailDogs.zip) をプロファイルの外で展開します。
2. 遊ぶプロファイルの `mods` から、古い `trail-dogs-*.jar` を外へ移して保管します。v2.11.0 は 1.2.0、v2.10.0 は 1.1.0 が対象です。
3. 展開した `mods` から **`trail-dogs-1.6.1-neoforge-1.21.1.jar` だけ**を入れます。ほかの53個と設定はそのままです。v2.10.0 からも直接更新できます。
4. 同封の `Twilight60-Check.html` をEdgeかChromeで開き、遊ぶプロファイルの `mods` を選びます。ホストと参加者の両方で **「全54個のMODが一致しました」** と表示されたら完了です。次に [Warp Pipes](https://github.com/riku8085-code/Twilight60/releases/tag/v2.13.0) を追加し、[56個版](https://github.com/riku8085-code/Twilight60/releases/tag/v2.14.0)、[58個版](https://github.com/riku8085-code/Twilight60/releases/tag/v2.15.0)、61個版の順に更新します。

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

続けて v2.12.0、v2.13.0、v2.14.0、v2.15.0 の差分を順に適用します。

## 旧版と照合方法

v2.8.0の45個版を更新する場合は、[v2.9.0の手順](https://github.com/riku8085-code/Twilight60/releases/tag/v2.9.0) で53個に揃えてから、v2.10.0、v2.12.0、v2.13.0、v2.14.0、v2.15.0 の順に差分を適用してください。旧版を残して54個版を別のプロファイルにインポートする方法もあります。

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

### v2.16.1 の差分を作る

Python 3.10で、[v2.16.0 の配布ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.16.0/Twilight60-2.15.0-to-2.16.0.zip) と、検証済みの `twilightcqr-1.1.0-mc1.21.1.jar` が入ったフォルダーを指定します。

```powershell
python updates/2.16.1/pack.py Twilight60-2.15.0-to-2.16.0.zip "<復元MOD 1.1.0 があるフォルダー>"
```

前回のZIPとJARのSHA-256を検査し、`dist/2.16.1` に差分ZIP、照合ページ、ハッシュ一覧を出力します。

### v2.16.0 の差分をビルドする

WindowsでPython 3.10、Node.js、JDK 21を用意します。NeoForge 21.1.268を導入したMinecraftフォルダーと、上記の航空MOD2個とDoggy Talents Next 1.19.0を含む `mods` を指定してください。

```powershell
python TwilightFlight/build.py --mc "<librariesとversionsがあるフォルダー>" --jdk "<JDK 21>" --mods "<依存MODのフォルダー>"
python updates/2.16.0/pack.py Twilight60-2.14.0-to-2.15.0.zip "<検証済みのアドオン2個があるフォルダー>"
```

1行目で機体モデルを生成し、`TwilightFlight/out` にJARを出力します。2行目には [v2.15.0の差分ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.15.0/Twilight60-2.14.0-to-2.15.0.zip) と、Twilight Flight 1.2.0・ちょこクエ復元 1.0.0の両JARが必要です。公開版のSHA-256と照合し、`dist/2.16.0` に差分ZIP、照合ページ、ハッシュ一覧を生成します。

### 58個版の差分をビルドする

WindowsでPython 3.10とJDK 25.0.4（`--release 21`）を使用。プレイ時のJavaは21です。

1. リポジトリのルートに [v2.14.0 の差分ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.14.0/Twilight60-2.13.0-to-2.14.0.zip) を置きます。
2. [Create 6.0.10](https://modrinth.com/mod/create/version/UjX6dr61) を `TwilightRail/.build/deps/create-1.21.1-6.0.10.jar` として配置します。
3. NeoForge 21.1.268を導入したMinecraftフォルダーを指定し、次の順で実行します。

```powershell
python TwilightRail/build.py --mc "<librariesとversionsがあるフォルダー>" --jdk "<JDK25>"
python updates/2.15.0/pack.py Twilight60-2.13.0-to-2.14.0.zip
```

JARは `TwilightRail/out` に出力されます。[差分作成スクリプト](updates/2.15.0/pack.py) は旧版ZIPとJARのハッシュを照合して `dist/2.15.0` に差分ZIP・照合ページ・SHA-256一覧を作ります。`--qa` と `--bench` の出力は検証専用です。

### 56個版の差分をビルドする

[公開版 v2.13.0 の差分ZIP](https://github.com/riku8085-code/Twilight60/releases/download/v2.13.0/Twilight60-2.12.0-to-2.13.0-WarpPipes.zip) をリポジトリのルートに置きます。Windows、JDK 25.0.4（`--release 21`）、Python 3.10、Node.jsでビルドしました。プレイ用のJavaは21です。

`--mc` にはNeoForge 21.1.268を導入したMinecraftフォルダー、`--mods` には55個版のMODフォルダーを指定します。Trail DogsはDoggy Talents Next 1.19.0とJade 15.10.5、Front DropsはCutAllSMP 2.5.2とMineAllSMP 2.6.6を参照します。

```powershell
python TrailDogs/build.py --mc "<librariesとversionsがあるフォルダー>" --jdk "<JDK25>" --mods "<modsフォルダー>"
python FrontDrops/build.py --mc "<librariesとversionsがあるフォルダー>" --jdk "<JDK25>" --mods "<modsフォルダー>"
python updates/2.14.0/pack.py Twilight60-2.12.0-to-2.13.0-WarpPipes.zip
```

JARは各プロジェクトの `out` に出力します。配布用スクリプトは旧ZIPと[変更対象のJAR](updates/2.14.0/changes.json) のSHA-256を確認し、`dist/2.14.0` に差分ZIP、照合ページ、チェックサムを作ります。`--qa` で生成される検証用MODはプレイ環境に入れないでください。

モデルは `TrailDogs/art`、犬種と描画の処理は `TrailDogs/src`、一括破壊時の処理は `FrontDrops/main` にあります。[55個版のビルド手順](https://github.com/riku8085-code/Twilight60/tree/v2.13.0#開発) と [旧45個版のソース](https://github.com/riku8085-code/Twilight60/tree/v2.8.0) は各タグにあります。StorageBox移植版のクレジットは [変更記録](pack/StorageBox-NOTICE.txt) と [ライセンス](pack/StorageBox-LICENSE.txt) にあります。
