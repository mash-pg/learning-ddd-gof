# Phase 2: リッチドメインモデル（Rich Domain Model）& エンティティ

## Phase 1からの改善

**貧血モデル → リッチモデル** への進化です。

このフェーズで学ぶこと：
1. **リッチドメインモデル**: ビジネスロジックをエンティティ内に持つ設計
2. **エンティティ（Entity）**: IDで識別されるドメインオブジェクト

---

## エンティティ（Entity）とは？

### 定義

**「IDで識別されるオブジェクト」**

```
┌─────────────────────────────────────────────────────────────────┐
│  エンティティの特徴                                              │
├─────────────────────────────────────────────────────────────────┤
│  1. IDで識別される   → 同じIDなら同じもの                        │
│  2. 状態が変わる     → 可変（Mutable）                           │
│  3. 振る舞いを持つ   → ビジネスロジックを内包                    │
│  4. ライフサイクル   → 生成・変更・削除がある                    │
└─────────────────────────────────────────────────────────────────┘
```

### 現実世界の例

```
【人間はエンティティ】

田中太郎さん（社員番号: 12345）
  - 名前を「田中一郎」に改名しても → 同じ人（IDが同じ）
  - 住所が変わっても → 同じ人
  - 年齢が増えても → 同じ人

社員番号（ID）が同じなら、どんなに属性が変わっても「同じ人」
```

```
【ToDoはエンティティ】

タスク（ID: 1）「牛乳を買う」
  - タイトルを「牛乳と卵を買う」に変更しても → 同じタスク
  - 完了にしても → 同じタスク
  - 期限を変更しても → 同じタスク

ID が同じなら、どんなに状態が変わっても「同じタスク」
```

### エンティティ vs 値オブジェクト（Phase 3で詳しく学ぶ）

```
┌───────────────────────────────────────────────────────────────┐
│  種類          │ 識別方法    │ 可変性    │ 例                │
├───────────────────────────────────────────────────────────────┤
│  エンティティ  │ IDで識別    │ 可変      │ ToDo, User, Order │
│  値オブジェクト│ 値で識別    │ 不変      │ Money, Date, Title│
└───────────────────────────────────────────────────────────────┘

エンティティ:
  ToDo task1 = new ToDo(1, "買い物");
  ToDo task2 = new ToDo(1, "買い物");
  task1.equals(task2)  → true（IDが同じ）

値オブジェクト:
  Money m1 = new Money(500);
  Money m2 = new Money(500);
  m1.equals(m2)  → true（値が同じ）
```

---

## Before / After

### Before（Phase 1: 貧血モデル）

```java
// エンティティはデータだけ
public class ToDo {
    private String title;
    public void setTitle(String title) {
        this.title = title;  // 何でもセットできてしまう
    }
}

// ロジックはServiceに散らばる
public class ToDoService {
    public void changeTitle(ToDo todo, String title) {
        if (title == null || title.isEmpty()) { ... }  // バリデーション
        if (todo.isCompleted()) { ... }                 // ルールチェック
        todo.setTitle(title);
    }
}
```

### After（Phase 2: リッチモデル）

```java
// エンティティがロジックを持つ
public class ToDo {
    private String title;

    public void changeTitle(String newTitle) {
        if (this.completed) {
            throw new IllegalStateException("完了済みは変更不可");
        }
        if (newTitle == null || newTitle.isEmpty()) {
            throw new IllegalArgumentException("タイトルは必須");
        }
        this.title = newTitle;
    }
}
```

---

## リッチドメインモデルの特徴

```
┌─────────────────────────┐
│         ToDo            │
├─────────────────────────┤
│ - id                    │
│ - title                 │
│ - completed             │
├─────────────────────────┤
│ + complete()            │  ← ビジネスロジック
│ + reopen()              │  ← ビジネスロジック
│ + changeTitle()         │  ← ビジネスロジック
│ + canDelete()           │  ← ビジネスロジック
├─────────────────────────┤
│ + getId()               │  ← 参照のみ
│ + getTitle()            │  ← 参照のみ
│ + isCompleted()         │  ← 参照のみ
└─────────────────────────┘
    ※ setterは存在しない
```

---

## エンティティの設計ポイント

### 1. IDは不変にする

```java
public class ToDo {
    private final int id;  // ← final で変更不可

    public ToDo(int id, String title) {
        this.id = id;  // 生成時に決まる、その後変更不可
    }
}
```

### 2. setterではなく振る舞いメソッドを使う

```java
// ❌ setter（何でもあり）
public void setCompleted(boolean completed) {
    this.completed = completed;
}

// ✅ 振る舞いメソッド（意図とルールを表現）
public void complete() {
    if (this.completed) {
        throw new IllegalStateException("既に完了しています");
    }
    this.completed = true;
}
```

### 3. 等価性はIDで判定する

```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    ToDo other = (ToDo) o;
    return this.id == other.id;  // ← IDで比較
}
```

---

## なぜ良いのか？

### 1. カプセル化

```java
// Phase 1: 誰でも変更可能
todo.setCompleted(true);  // ルール無視で変更できてしまう

// Phase 2: メソッド経由でのみ変更可能
todo.complete();  // ルールが適用される
```

### 2. ロジックの集約

```java
// Phase 1: あちこちに同じチェック
// AさんのService
if (title == null || title.isEmpty()) { ... }
// BさんのController
if (title == null || title.isEmpty()) { ... }

// Phase 2: 一箇所だけ
public void changeTitle(String newTitle) {
    if (newTitle == null || newTitle.isEmpty()) { ... }  // ここだけ
}
```

### 3. 不正な状態が作れない

```java
// Phase 1: 不正な状態が作れる
ToDo todo = new ToDo();
todo.setTitle("");      // 空タイトル
todo.setCompleted(true); // いきなり完了

// Phase 2: コンパイル時・実行時にエラー
ToDo todo = new ToDo(1, "");  // → IllegalArgumentException
```

---

## 「ロジックとデータは分けるべき」という誤解

**よくある誤解：**
- 「ドメイン（データ）とロジックは分離した方が良い設計では？」

**実際は：**
- 貧血: ドメインはデータだけ、ロジックはService → **ドメインが自分を守れない**
- リッチ: ドメインがデータ+ロジックを持つ → **ドメインが自分を守る**

「分離」が悪いのではなく、**ドメインに関するルールはドメイン自身が持つべき**という考え方です。

**貧血ドメインの問題：**
- Serviceを経由しないと正しく操作できない
- でも誰でも直接setterを呼べてしまう
- ルールを知らない開発者がバグを作りやすい

**リッチドメインの利点：**
- ドメインオブジェクトが自分のルールを知っている
- 不正な操作をしようとするとエラーになる
- Serviceは「調整役」に専念できる

---

## ファイル構成

```
phase2_rich_model/
├── src/
│   ├── ToDo.java          ← ビジネスロジックを持つエンティティ
│   ├── ToDoService.java   ← シンプルな調整役
│   └── Main.java          ← 実行クラス
└── README.md
```

---

## 実行方法

1. `Main.java` を右クリック
2. **Run As** → **Java Application**

---

## 演習問題

### 問題1: 新しいルールを追加

「タイトルは50文字以内」というルールを追加してください。

**ヒント:** `changeTitle()` と コンストラクタ を修正

### 問題2: 新しいメソッドを追加

`isOverdue()` メソッドを追加してください（期限切れかどうか）。

**追加するフィールド：**
```java
private LocalDate dueDate;  // 期限日（nullなら期限なし）
```

**isOverdue() のルール：**
- 期限日が設定されている（nullではない）
- 期限日が今日より前
- まだ完了していない（完了済みタスクは期限切れとは言わない）

```java
/**
 * このタスクは期限切れか？
 * 【ルール】
 * - 期限日が設定されている
 * - 期限日が今日より前
 * - 未完了である
 */
public boolean isOverdue() {
    // ここを実装
}
```

**必要なimport：**
```java
import java.time.LocalDate;
```

**ヒント：** コンストラクタも修正が必要です。期限日を受け取れるようにするか、期限日なしで作成してあとから設定するか、どちらかを選んでください

---

## Phase 2の問題点

リッチモデルになりましたが、まだ問題があります：

- `String title` → 文字列なので、どんな値でも入る
- 「タイトル」という概念が型として表現されていない

**→ Phase 3 で値オブジェクトを導入して解決します！**

---

## 次のステップ

Phase 3では、**値オブジェクト（Value Object）** を導入します。
`String` や `int` などのプリミティブ型を、
意味のある型（`TaskTitle`, `DueDate`）に置き換えます。
