# Phase 6: ファクトリーパターン（Factory Pattern）

## GoFデザインパターン

**Factory Method（ファクトリーメソッド）** は、GoFデザインパターンの一つです。

---

## ファクトリーパターンとは？

**オブジェクトの生成ロジックを専用クラスに集約する**

```
┌─────────────┐     ┌──────────────┐     ┌────────┐
│ ToDoService │ ──→ │ ToDoFactory  │ ──→ │  ToDo  │
└─────────────┘     └──────────────┘     └────────┘
                          │
                    生成ロジックを集約
                    - デフォルト値
                    - バリデーション
                    - 複雑な初期化
```

---

## Before / After

### Before（生成ロジックが散らばる）

```java
// あちこちでToDoを作成
// 場所によってデフォルト値が違う...

// Aさんのコード
ToDo todo1 = new ToDo(id, type, title, DueDate.daysFromNow(7), Priority.MEDIUM);

// Bさんのコード
ToDo todo2 = new ToDo(id, type, title, DueDate.daysFromNow(14), Priority.LOW);

// Cさんのコード - 緊急タスクなのに優先度LOWにしてしまった
ToDo urgent = new ToDo(id, ToDoType.URGENT, title, DueDate.today(), Priority.LOW);
```

### After（ファクトリーで統一）

```java
// ファクトリーが適切なデフォルト値を保証
ToDo normal = factory.createNormal("タイトル");     // 中優先度、1週間後
ToDo urgent = factory.createUrgent("タイトル");     // 高優先度、今日
ToDo memo = factory.createMemo("タイトル");         // 低優先度、期限なし
```

---

## ToDoFactory の提供するメソッド

| メソッド | 用途 | デフォルト値 |
|----------|------|--------------|
| `createNormal(title)` | 通常タスク | 中優先度、1週間後 |
| `createUrgent(title)` | 緊急タスク | 高優先度、今日 |
| `createScheduled(title, dueDate)` | 予定タスク | 中優先度、指定日 |
| `createMemo(title)` | メモ | 低優先度、期限なし |
| `createCustom(...)` | 完全カスタム | 全て指定 |

---

## なぜ良いのか？

### 1. 生成ルールの一元管理

```java
// 「緊急タスクは高優先度で今日が期限」というルールが
// ファクトリーの一箇所だけに存在

public ToDo createUrgent(String title) {
    return new ToDo(
        repository.nextId(),
        ToDoType.URGENT,
        new TaskTitle(title),
        DueDate.today(),    // ← ルール: 今日が期限
        Priority.HIGH       // ← ルール: 高優先度
    );
}
```

### 2. 不正な生成を防止

```java
// コンストラクタをパッケージプライベートにして
// ファクトリー経由でのみ生成可能に

class ToDo {
    ToDo(...) { ... }  // publicではない
}

// 直接生成できない
// new ToDo(...);  // コンパイルエラー（別パッケージから）
```

### 3. 変更に強い

```java
// 「通常タスクのデフォルト期限を1週間→3日に変更」
// → ファクトリーの1箇所を修正するだけ

public ToDo createNormal(String title) {
    return new ToDo(
        ...
        DueDate.daysFromNow(3),  // 7 → 3 に変更
        ...
    );
}
```

---

## ファイル構成

```
phase6_factory/
├── src/
│   ├── TaskTitle.java
│   ├── DueDate.java
│   ├── Priority.java
│   ├── ToDoType.java             ← 新規：タスクの種類
│   ├── ToDo.java                 ← コンストラクタをpackage private化
│   ├── ToDoFactory.java          ← 新規：ファクトリー
│   ├── ToDoRepository.java
│   ├── InMemoryToDoRepository.java
│   ├── ToDoService.java
│   └── Main.java
└── README.md
```

---

## 実行方法

1. `Main.java` を右クリック
2. **Run As** → **Java Application**

---

## 演習問題

### 問題1: 繰り返しタスクファクトリー

毎日・毎週・毎月の繰り返しタスクを作成する
`RecurringToDoFactory` を作成してください。

```java
factory.createDaily("朝礼");        // 毎日
factory.createWeekly("週報作成");    // 毎週
factory.createMonthly("月末処理");   // 毎月
```

### 問題2: Abstract Factory

ToDoと関連オブジェクト（タグ、コメントなど）を
まとめて作成する `ToDoKitFactory` を作成してください。

---

## Phase 6の問題点

- 複数のエンティティにまたがるビジネスロジックの置き場所がない
- 例：「ユーザーAのタスクをユーザーBに移譲する」

**→ Phase 7 でドメインサービスを導入して解決します！**

---

## 次のステップ

Phase 7では、**ドメインサービス** を導入します。
複数のエンティティにまたがるビジネスロジックを適切に配置します。
