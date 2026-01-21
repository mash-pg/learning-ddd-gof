# Phase 1: 貧血ドメインモデル（Anemic Domain Model）

## これは「悪い例」です

このフェーズでは、**アンチパターン**を学びます。
実際の開発でよく見かける「やってはいけない設計」です。

---

## 貧血ドメインモデルとは？

```
┌─────────────────┐      ┌─────────────────┐
│     ToDo        │      │   ToDoService   │
├─────────────────┤      ├─────────────────┤
│ - id            │      │ + create()      │
│ - title         │      │ + complete()    │
│ - completed     │      │ + changeTitle() │
├─────────────────┤      │ + validate()    │
│ + getId()       │      │ + すべての      │
│ + setId()       │      │   ビジネス      │
│ + getTitle()    │      │   ロジック      │
│ + setTitle()    │      └─────────────────┘
│ + isCompleted() │
│ + setCompleted()│
│                 │
│ ※ロジックなし   │
└─────────────────┘
```

**特徴：**
- エンティティ（ToDo）は **getter/setter だけ**
- ビジネスロジックは **すべてService** にある
- エンティティが「データの入れ物」でしかない → **貧血**

---

## なぜダメなのか？

### 問題1: カプセル化の欠如

```java
// 誰でもどこでも状態を変更できてしまう
todo.setCompleted(true);   // Serviceを通さずに変更可能
todo.setTitle("");         // 空文字もセットできてしまう
```

### 問題2: ロジックの重複

```java
// AさんのService
if (title == null || title.isEmpty()) { ... }

// BさんのController
if (title == null || title.isEmpty()) { ... }  // 同じチェックが散らばる
```

### 問題3: テストしにくい

```java
// Serviceのテストには、ToDoの状態を細かく設定する必要がある
ToDo todo = new ToDo();
todo.setId(1);
todo.setTitle("test");
todo.setCompleted(false);
// ... 毎回これが必要
```

---

## ファイル構成

```
phase1_anemic_model/
├── src/
│   ├── ToDo.java          ← 貧血なエンティティ（データだけ）
│   ├── ToDoService.java   ← すべてのロジックがここに集中
│   └── Main.java          ← 実行して問題点を体感
└── README.md
```

---

## 実行方法

1. `Main.java` を右クリック
2. **Run As** → **Java Application**

---

## 演習問題

### 問題1: 不正な状態を作ってみよう

`Main.java` に以下を追加して、問題点を体感してください：

```java
// Serviceを通さずに直接変更
ToDo todo = new ToDo();
todo.setTitle("");           // 空のタイトル
todo.setCompleted(true);     // 作成直後に完了？
System.out.println(todo.getTitle());  // 空文字が出力される
```

### 問題2: 考えてみよう

- タイトルを必須にするには、どこを修正すべき？
- 完了したToDoのタイトルを変更禁止にするには？

**→ Phase 2 で解決します！**

---

## 次のステップ

Phase 2では、**リッチドメインモデル**に改善します。
ビジネスロジックをエンティティ自身に持たせることで、
上記の問題をすべて解決します。
