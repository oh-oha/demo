# イベント管理システム

## 概要
イベントの登録・一覧・編集・削除をブラウザで行うWebアプリケーションです。

複数のユーザーがアカウントを作成してログインできます。ログインしたユーザーは、自分が登録したイベントだけを扱えます。

## 機能
- 新規登録（`/register`）とログイン（`/login`）
- イベントの一覧、登録、編集、削除（`/events`）
- 一覧には、ログイン中のユーザーが登録したイベントだけを表示
- ほかのユーザーのイベントは、URLを直接開いても「指定したイベントは存在しません。」と表示
- 所有者が付いていない既存イベントは一覧に表示しない

ログイン済みのユーザーだけが `/events` を利用できます。未ログインで開くとログイン画面へ移動します。

## 技術スタック

| 項目 | 技術 |
| --- | --- |
| フロントエンド | Thymeleaf |
| バックエンド | Spring Boot 3.4.6 |
| プログラミング言語 | Java 17 |
| 認証・認可 | Spring Security（フォームログイン） |
| データベース | MariaDB |
| インフラ | AWS / オンプレミス |
| OS | Linux |

## 動作環境

- Java 17 以上
- MariaDB
- Linux（クラウド・オンプレミスいずれも想定）

## 設定

データベースの接続先や初期ユーザー情報は環境変数で指定します。

| 変数 | 内容 |
| --- | --- |
| `SPRING_DATASOURCE_URL` | `jdbc:mariadb://ホスト:3306/DB名` |
| `SPRING_DATASOURCE_USERNAME` | DBユーザー名 |
| `SPRING_DATASOURCE_PASSWORD` | DBパスワード |
| `APP_SECURITY_USERNAME` | 起動時に未登録なら作成する初期ユーザー名 |
| `APP_SECURITY_PASSWORD` | 初期ユーザーのパスワード。平文、または `{noop}平文` |

初期ユーザーのパスワードは、平文で渡した場合は保存時にハッシュ化されます。`{noop}平文` のように `{` で始まる形式で渡した場合は、ハッシュ化せずそのまま保存されます。追加の利用者は `/register` から登録できます。

### ローカル環境の設定

`src/main/resources/application-local.properties.example` を同じディレクトリの `application-local.properties` にコピーし、データベースの接続先を設定します。

`local` プロファイルを指定して起動します。このファイルは `local` プロファイルのときだけ読み込まれます。

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

## 起動

環境変数で接続先を指定してから起動します。

```bash
export SPRING_DATASOURCE_URL='jdbc:mariadb://127.0.0.1:3306/demo'
export SPRING_DATASOURCE_USERNAME='demo_app'
export SPRING_DATASOURCE_PASSWORD='change_me'
export APP_SECURITY_USERNAME='demo'
export APP_SECURITY_PASSWORD='change_me'

./mvnw spring-boot:run
```

`application-local.properties` を使う場合は、上記の「ローカル環境の設定」のコマンドで起動します。

起動後、ブラウザから以下にアクセスします。

`http://localhost:8080/login`

## 新規登録の条件

- ユーザー名は3〜50文字。文字、数字、ピリオド、アンダースコア、ハイフンを使用できます。
- パスワードは8〜72文字。確認用と一致している必要があります。
- 同じユーザー名は登録できません。

## テスト

```bash
./mvnw test
```

テストではMariaDB互換モードのH2を使用します。

## デプロイ

本アプリケーションは特定のクラウドサービスに依存せず、Linux環境での実行を想定しています。

### AWS（クラウド環境）

AWS EC2へのデプロイ例を `deploy/ec2/` に用意しています。このディレクトリにあるのは `demo.service` と `demo.env.example` です。

1. サーバーに Java 17 以上と MariaDB を入れる
2. `./mvnw -DskipTests package` で作った jar を `/opt/demo/demo.jar` に置き、所有者を `ec2-user` にする
3. `deploy/ec2/demo.env.example` を `/etc/demo/demo.env` にコピーし、実際の接続情報や初期ユーザー情報に書き換えて `chmod 600` する
4. `deploy/ec2/demo.service` を `/etc/systemd/system/demo.service` にコピーする
5. `sudo systemctl daemon-reload` のあと `sudo systemctl enable --now demo` で起動する

`demo.service` は `User=ec2-user` で動き、MariaDB サービス（`mariadb.service`）の起動後にアプリケーションを起動します。

### オンプレミス（Linuxサーバー）

物理サーバーなどのLinux環境へのデプロイを想定しています。

基本的な構築手順は以下のとおりです。

1. Java 17 以上と MariaDB をインストール
2. アプリケーション用のデータベースを作成
3. データベース接続情報を環境変数に設定
4. アプリケーションをビルド
5. アプリケーションを起動
6. ブラウザからアクセスできることを確認

本番運用では、systemdによるサービス管理やNginxによるリバースプロキシの設定を推奨します。systemd を使う場合は `deploy/ec2/demo.service` を流用できます。そのときは `User` と `Group` を、そのサーバーでアプリケーションを動かすユーザーに合わせてください。
