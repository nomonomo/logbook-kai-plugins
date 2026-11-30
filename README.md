航海日誌-plugins
--
[![GitHub](https://img.shields.io/github/license/nomonomo/logbook-kai-plugins)](LICENSE)
[![GitHub All Releases](https://img.shields.io/github/downloads/nomonomo/logbook-kai-plugins/total)](https://github.com/nomonomo/logbook-kai-plugins/releases)
[![GitHub Release Date](https://img.shields.io/github/release-date/nomonomo/logbook-kai-plugins)](https://github.com/nomonomo/logbook-kai-plugins/releases)

[logbook-kai](https://github.com/nomonomo/logbook-kai) 向けのプラグインです。航海日誌 v26.11.1 以降が必要です。

配布 JAR は [Releases](https://github.com/nomonomo/logbook-kai-plugins/releases) にあります。各 JAR を航海日誌の `plugins` フォルダへ入れ、航海日誌を再起動します。ファイル名の変更は不要です。

## Slack

遠征、入渠、母港給糧、疲労、大破、ギミックを Slack の Incoming Webhook へ送ります。

### 設定

「その他」の「Slack」から Webhook URL と、通知する種別を選びます。色の指定はありません。

## drop-notify

戦闘結果のドロップ艦、海域、セル、敵編成、勝利ランク、サーバ番号、時刻を [艦これドロップ情報集計サイト](https://kanlog.info/) へ送ります。個人を特定する情報は含みません。初期状態では送信しないので、設定画面から「送信する」をオンにします。

### 画面

「その他」の「ドロップ艦通知」から設定します。

- 「送信する」をオンにするときだけ、送る内容を確認します。既定のボタンはキャンセルです。
- 「送信結果をログに出す」で、送信結果をログへ残すかを選びます。
- 「日別ログの保持日数」は 1 日から 3650 日です。初期値は 30 日です。「期限なし」にすると、日数の指定は使いません。


## ビルド

```bash
./mvnw -q verify
```

本体の JAR は GitHub Packages の `logbook-kai:logbook` です。版は親 POM の `logbook.version` です。初回は `read:packages` のトークンと、`~/.m2/settings.xml` の `id` が `github` の server が必要です。

```xml
<server>
  <id>github</id>
  <username>your_github_username</username>
  <password>your_personal_access_token</password>
</server>
```

## 開発

作業ブランチは `develop` です。`develop` から `main` へはマージコミットにします。squash にすると、1つのコミット種別が、そのコミットで触ったすべてのプラグインの版に使われます。

`main` へ入ると release-please が動き、変わったプラグインだけ版と `CHANGELOG.md` を上げる Release PR を作ります。その PR をマージすると、そのプラグインの GitHub Release と JAR が作られます。タグは `slack-v1.2.0`、`drop-notify-v1.0.1` です。版は `1.0.0` からのセマンティックバージョンです。

コミットの説明は日本語でよいです。種別で版の上げ幅が決まります。

- `feat` は minor、`fix` は patch、`feat!:` または本文の `BREAKING CHANGE` は major
- どのプラグインかは、コミットが触ったディレクトリで決まります。スコープは無くてもよいです。例: `fix(slack): 入渠通知の文面を直す`
- `docs`、`chore`、`test`、`style`、`ci` だけでは Release は作られません

親 POM の `1.0.0` は、子が親を指すための版です。プラグインのリリース番号ではありません。`logbook.version` だけを変えても JAR は出ません。本体の版に合わせて配り直すときは、対象プラグインのディレクトリも同じ `fix` コミットで触ります。

release-please が Release PR を開くには、リポジトリの Actions で「Allow GitHub Actions to create and approve pull requests」を有効にします。

## ライセンス

[The MIT License (MIT)](LICENSE)

MIT ライセンスの下で公開する、自由ソフトウェアです。
