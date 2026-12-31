# 派閥と評判

追加設定なしで遊べます。コマンドで変更するか派閥ファイルを入れるまで、既存の兵士の敵味方の判定と商人の取引条件を維持します。

## コマンド

| 入力 | 動作 |
| --- | --- |
| `/cqrfaction` | 派閥名を一覧表示 |
| `/cqrfaction status PIRATE` | 自分の海賊への評判を旧版の単位で表示 |
| `/cqr_set_reputation PIRATE 500` | 自分と海賊兵を友好にする |
| `/cqr_set_reputation PIRATE -500 @p` | 近くのプレイヤー1人を海賊兵と敵対させる |
| `/cqrfaction reload` | サーバー側で設定を再読込 |
| `/cqrfaction assign @e[type=cqrepoured:cq_goblin,sort=nearest,limit=1] RANGERS` | 一番近いゴブリン兵を追加派閥に所属させる |
| `/cqrfaction assign @e[type=cqrepoured:cq_goblin,sort=nearest,limit=1] reset` | その兵士の個別指定を外す |

閲覧以外は権限レベル2以上が必要です。チャット欄で派閥名を入力するときは Tab で候補を選べます。サーバーコンソールで評判を変えるときは末尾に対象プレイヤー名を付けます。

旧版の評判は −10,000〜10,000 です。−250以下で敵対、−249〜250は中立、251以上で友好になります。中立でも攻撃すると反撃します。既存の派閥では旧単位を10で割って四捨五入し、現行版の −100〜100 の範囲で取引の評判と連動させます。旧単位の端数は保持します。現行の取引などで値が変わると、次の参照で現行の値を優先します。追加派閥は独立した値を持ちます。

## 派閥の追加

1. [Rangers.properties](examples/Rangers.properties) をワールドを開く側の `config/twilightcqr/factions/` にコピーします。UTF-8で保存してください。
2. ゲームを再起動するか、`/cqrfaction reload` を実行します。
3. `/cqrfaction status RANGERS` を確認し、表の assign コマンドで兵士に割り当てます。

一括で指定する場合は例の `members=` に `cqrepoured:cq_goblin,cqrepoured:cq_pirate` のように書きます。個別指定、members、現行の所属の順に優先されます。酒場のNPC、石工の商人、ボス、プレイヤーの護衛マンドリルは一般兵の指揮対象から外れます。チームの味方を優先します。クリエイティブ・観戦のプレイヤーに対して追加の索敵を行いません。

| 項目 | 内容 |
| --- | --- |
| `name` | 半角英字で始まる48文字以内の英数字とアンダースコア |
| `allies` と `enemies` | 派閥名をカンマ区切りで指定。仲間と敵が重複する定義は無効 |
| `defaultReputation` | 初期値。ARCH_ENEMY、ENEMY、HATED、AVOIDED、NEUTRAL、ACCEPTED、FRIEND、ALLY、MEMBER または数値 |
| `staticReputation` | true でこの追加処理による討伐時の変動を停止 |
| `repuChangeOnKillMember` | 所属するモブを倒したときの減少量。空欄なら5 |
| `repuChangeOnKillAlly` | 仲間の派閥を倒したときの減少量。空欄なら2 |
| `repuChangeOnKillEnemy` | 敵の派閥を倒したときの増加量。空欄なら1 |

フォルダー直下の .properties が対象です。上限は128ファイル、各64 KiBです。読み込みに失敗すると再読込前の定義を保ちます。起動時に不正な設定がある場合は現行の派閥を使います。見た目はクライアントの `config/twilightcqr/texture_sets` で別に選びます。旧版の textureSet と派閥名を自動的に関連付ける機能はありません。
