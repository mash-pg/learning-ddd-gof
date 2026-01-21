# 開発環境セットアップガイド

## 選択した環境

- **開発スタイル**：生のJavaコード（Spring Boot不要）
- **IDE**：VSCode
- **なぜこの組み合わせ？**：デザインパターンとDDDの本質に集中できる最もシンプルな環境

---

## ステップ1：JDKのインストール確認

### 1.1 JDKがインストールされているか確認

コマンドプロンプトまたはPowerShellで：

```bash
java -version
```

以下のような出力が出ればOK：
```
java version "17.0.x" または "21.0.x"
```

### 1.2 インストールされていない場合

1. [Amazon Corretto 21](https://docs.aws.amazon.com/corretto/latest/corretto-21-ug/downloads-list.html)をダウンロード
2. Windowsインストーラー（.msi）を実行
3. 再度 `java -version` で確認

---

## ステップ2：VSCodeのインストール

### 2.1 VSCodeをインストール

1. [VSCode公式サイト](https://code.visualstudio.com/)からダウンロード
2. インストーラーを実行
3. 「PATHへの追加」オプションにチェック

### 2.2 日本語化（オプション）

1. VSCodeを開く
2. `Ctrl + Shift + X` で拡張機能を開く
3. 「Japanese Language Pack」を検索してインストール
4. VSCodeを再起動

---

## ステップ3：Java Extension Packのインストール

### 3.1 拡張機能をインストール

1. VSCodeで `Ctrl + Shift + X`
2. 「Java Extension Pack」を検索
3. **Install** をクリック

以下の機能が使えるようになります：
- コード補完
- エラー表示
- デバッグ
- テスト実行
- リファクタリング

### 3.2 設定確認

1. `Ctrl + ,` で設定を開く
2. 「java.home」を検索
3. 自動検出されていればOK

---

## ステップ4：プロジェクトを開く

### 4.1 VSCodeでフォルダを開く

1. VSCodeを起動
2. `Ctrl + K` → `Ctrl + O`
3. `C:\dev\learning-ddd-gof` を選択
4. 「フォルダーを開く」

### 4.2 フォルダ構造の確認

```
learning-ddd-gof/
├── README.md
├── SETUP.md（このファイル）
├── phase1-anemic-model/
├── phase2-rich-model/
├── phase3-value-objects/
├── phase4-repository/
├── phase5-strategy/
├── phase6-factory/
└── phase7-domain-service/
```

---

## ステップ5：Javaファイルの実行方法

### 方法1：VSCodeのボタンから実行（簡単）

1. Javaファイルを開く（例：`Main.java`）
2. 右上の「▶ Run」ボタンをクリック
3. ターミナルに結果が表示される

### 方法2：コマンドラインから実行（理解が深まる）

```bash
# Phase 1 のフォルダに移動
cd C:\dev\learning-ddd-gof\phase1-anemic-model

# コンパイル
javac Main.java

# 実行
java Main
```

### 方法3：VSCodeのデバッグ（推奨）

1. Javaファイルで `F5` を押す
2. 「Java」を選択
3. ブレークポイントを設定して、ステップ実行可能

---

## トラブルシューティング

### エラー：「javacが認識されない」

原因：JDKのPATHが通っていない

解決方法：
1. 環境変数を確認
2. `JAVA_HOME` を設定
3. コマンドプロンプトを再起動

### エラー：「VSCodeでJavaが認識されない」

原因：Java Extension Packが正しくインストールされていない

解決方法：
1. 拡張機能タブで「Java Extension Pack」を再インストール
2. VSCodeを再起動
3. `Ctrl + Shift + P` → 「Java: Clean Java Language Server Workspace」

### コード補完が効かない

原因：ワークスペースの設定問題

解決方法：
1. `Ctrl + Shift + P`
2. 「Java: Clean Java Language Server Workspace」
3. VSCodeを再起動

---

## 次のステップ

環境が整ったら、**Phase 1**に進みましょう！

```bash
cd phase1-anemic-model
```

`README.md` を読んでから、コードを書き始めます。
