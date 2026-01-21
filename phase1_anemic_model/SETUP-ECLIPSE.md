# Eclipse セットアップガイド

## 環境

- **IDE**：Eclipse（既にインストール済み）
- **Java**：Java 11（バッチで切り替え可能）
- **OS**：Windows

---

## ステップ1：Javaバージョンの確認

### 1.1 現在のJavaバージョン確認

コマンドプロンプトで：

```bash
java -version
```

出力例：
```
java version "11.0.x"
```

Java 11であればOKです。

---

## ステップ2：Eclipseでプロジェクトを開く

### 2.1 Eclipseを起動

1. Eclipseを起動
2. ワークスペースを選択（任意の場所でOK）

### 2.2 Phase 1プロジェクトのインポート

#### 方法1：フォルダから直接開く（簡単）

1. **File** → **Open Projects from File System...**
2. **Import source** の横の **Directory...** をクリック
3. `C:\dev\learning-ddd-gof\phase1-anemic-model` を選択
4. **Finish** をクリック

#### 方法2：新規Javaプロジェクトとして作成

1. **File** → **New** → **Java Project**
2. **Project name**：`phase1-anemic-model`
3. **Location**：
   - 「Use default location」のチェックを外す
   - `C:\dev\learning-ddd-gof\phase1-anemic-model` を指定
4. **JRE**：JavaSE-11 を選択
5. **Finish** をクリック

---

## ステップ3：エンコーディング設定（重要）

### 3.1 プロジェクトのエンコーディングをUTF-8に設定

1. **Project Explorer** でプロジェクトを右クリック
2. **Properties** を選択
3. **Resource** を選択
4. **Text file encoding** で **Other: UTF-8** を選択
5. **Apply and Close** をクリック

### 3.2 ワークスペース全体のエンコーディングをUTF-8に設定（推奨）

1. **Window** → **Preferences**
2. **General** → **Workspace**
3. **Text file encoding** で **Other: UTF-8** を選択
4. **Apply and Close** をクリック

---

## ステップ4：実行

### 4.1 Main.javaを実行

1. **Project Explorer** で `Main.java` を右クリック
2. **Run As** → **Java Application** を選択
3. **Console** タブに結果が表示される

### 4.2 期待される出力

```
========================================
Phase 1: 貧血ドメインモデル
========================================

【1. ToDoを作成】
✓ ToDoを作成しました: Java勉強
✓ ToDoを作成しました: 買い物
✓ ToDoを作成しました: 運動

【2. ToDoを完了にする】
...（省略）...
```

---

## ステップ5：コードを読む

### 5.1 Phase 1のファイル構成

```
phase1-anemic-model/
├── README.md           ← まずこれを読む
├── ToDo.java          ← 貧血なエンティティ
├── ToDoService.java   ← すべてのビジネスロジック
└── Main.java          ← 実行クラス
```

### 5.2 学習の流れ

1. **README.md** を読む
2. **ToDo.java** を開く
   - getter/setterだけで、ビジネスロジックが無いことを確認
3. **ToDoService.java** を開く
   - すべてのビジネスロジックがここにあることを確認
4. **Main.java** を実行
   - 貧血ドメインモデルの問題点を体感

---

## ステップ6：各Phaseの進め方

Phase 2以降も同じ手順で進めます。

### Phase 2に進む場合

1. **File** → **Open Projects from File System...**
2. `C:\dev\learning-ddd-gof\phase2-rich-model` を選択
3. インポート完了
4. エンコーディングをUTF-8に設定（重要）
5. Main.javaを実行

**重要**：各Phaseは独立したプロジェクトなので、Phase 1とPhase 2を両方開いて比較できます。

---

## トラブルシューティング

### エラー：「JREが見つからない」

原因：Java 11のパスが通っていない

解決方法：
1. **Window** → **Preferences**
2. **Java** → **Installed JREs**
3. **Add...** をクリック
4. **Standard VM** → **Next**
5. **JRE home** に Java 11 のパスを指定
6. **Finish** → **Apply and Close**

### エラー：「文字化けする」

原因：エンコーディングがUTF-8になっていない

解決方法：
- **ステップ3** のエンコーディング設定を確認

### コンソールの日本語が文字化けする

原因：コンソールのエンコーディングがUTF-8でない

解決方法：
1. **Run** → **Run Configurations...**
2. **Java Application** → **Main**（実行設定を選択）
3. **Common** タブ
4. **Encoding** で **UTF-8** を選択
5. **Apply** → **Run**

---

## 次のステップ

Phase 1の実行に成功したら：

1. コードをじっくり読む
2. 貧血ドメインモデルの問題点を理解する
3. Phase 2に進む準備をする

**Phase 2では、リッチドメインモデルに改善します！**
