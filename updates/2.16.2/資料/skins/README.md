# 兵士と酒場NPCのスキンを選ぶ

1. CurseForge でプレイするプロファイルのフォルダーを開き、`config/twilightcqr/texture_sets` を作ります。
2. 通常兵は [Soldiers.properties](examples/Soldiers.properties)、酒場NPCは [TavernTS.properties](examples/TavernTS.properties) をその中にコピーします。片方だけでも使えます。必要な行だけ残し、UTF-8 で保存します。
3. ゲーム内で **F3 + T** を押してリソースを再読み込みします。タイトルから再起動しても反映されます。両方の設定を外して再読み込みすると、元の表示に戻ります。

## すぐ試す

通常のウォーカーは2種類から選び、酒場のウォーカーには別の見た目を使う例です。新しい画像を用意せずに試せます。

`Soldiers.properties`
```properties
cqrepoured.walker=walker_1,walker_2
```

`TavernTS.properties`
```properties
cqrepoured.walker=walker_0
```

- カンマ区切りの候補から、個体ごとのUUIDで1つ選びます。同じ設定ならワールドの再起動や再接続で変わりません。
- ファイル名が `Tavern` で始まるものは酒場NPC専用です。その他は一般兵専用です。拡張子は `.properties`、`.prop`、`.cfg` に対応します。フォルダー直下に置きます。1ファイルは64 KiBまで、合計128ファイルまでです。
- 旧キー `cqrepoured.walker`、現行キー `cqrepoured.cq_walker`、`cqrepoured:cq_walker` は同じ兵士を指します。値の `walker_0` は `cqrepoured:textures/entity/mob/walker_0.png` の短縮形です。
- 1つの種族・用途につき1行にまとめると管理しやすくなります。複数定義した場合、ファイル名順、行順で後の有効な行を使います。見つからない画像を除き、候補がなければ現行版の標準表示になります。

## 手持ちのリソースパックを使う

有効なリソースパック内の `assets/mine/textures/entity/dwarf_blue.png` は次のように記入します。画像の配置は対象のモデルに合わせてください。装備やモデル自体は変わりません。

```properties
cqrepoured.dwarf=mine:textures/entity/dwarf_blue.png
```

旧版の酒場プリセット5種は、例えば `npc/tavern/walker_1` なら `cqrepoured:textures/npc/tavern/walker_1.png` を探します。該当する画像がない場合は現行版の `walker_0`、`enderman`、`illager_0`、`illager_1`、`pirate_0` をそれぞれ代用します。旧画像は同梱していません。

**マルチで見た目を揃えるには**、デスクトップとノートの両方で同じ設定ファイルを置き、同じリソースパックを同じ優先順位で有効にしてください。設定や画像の自動送信はありません。専用サーバーでの設定は不要です。
