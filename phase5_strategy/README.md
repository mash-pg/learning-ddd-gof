# Phase 5: ストラテジーパターン（Strategy Pattern）

## GoFデザインパターン

**Strategy（ストラテジー）** は、GoF（Gang of Four）デザインパターンの一つです。

---

## ストラテジーパターンとは？

**アルゴリズムをカプセル化し、実行時に切り替え可能にする**

```
┌─────────────┐         ┌───────────────────┐
│ ToDoService │ ──────→ │ ToDoSortStrategy  │ ← インターフェース
└─────────────┘         └───────────────────┘
                                 △
                                 │
            ┌────────────────────┼────────────────────┐
            │                    │                    │
┌───────────────────┐ ┌───────────────────┐ ┌───────────────────┐
│ PrioritySortStrategy │ │ DueDateSortStrategy │ │ TitleSortStrategy │
│ （優先度順）           │ │ （期限日順）          │ │ （タイトル順）      │
└───────────────────┘ └───────────────────┘ └───────────────────┘
```

---

## Before / After

### Before（if-else地獄）

```java
public List<ToDo> findAllSorted(String sortType) {
    List<ToDo> todos = repository.findAll();

    if (sortType.equals("priority")) {
        // 優先度ソートのロジック
    } else if (sortType.equals("dueDate")) {
        // 期限日ソートのロジック
    } else if (sortType.equals("title")) {
        // タイトルソートのロジック
    } else if (sortType.equals("status")) {
        // 完了状態ソートのロジック
    }
    // 新しいソート方法を追加するたびにここを修正...

    return todos;
}
```

### After（Strategy パターン）

```java
public List<ToDo> findAllSorted() {
    List<ToDo> todos = repository.findAll();
    return sortStrategy.sort(todos);  // 戦略に委譲
}

// 戦略の切り替え
service.setSortStrategy(new PrioritySortStrategy());
service.setSortStrategy(new DueDateSortStrategy());
```

---

## 実装された戦略

| クラス | 説明 |
|--------|------|
| `PrioritySortStrategy` | 優先度順（高→中→低） |
| `DueDateSortStrategy` | 期限日順（近い順） |
| `TitleSortStrategy` | タイトル順（五十音順） |
| `CompletionStatusSortStrategy` | 完了状態順（未完了→完了） |

---

## 使い方

```java
ToDoService service = new ToDoService(repository);

// デフォルトは優先度順
List<ToDo> todos = service.findAllSorted();

// 期限日順に変更
service.setSortStrategy(new DueDateSortStrategy());
todos = service.findAllSorted();

// 一時的に別の戦略を使用（現在の戦略は変えない）
todos = service.findAllSortedBy(new TitleSortStrategy());
```

---

## なぜ良いのか？

### 1. 開放閉鎖原則（OCP）

```
新しいソート方法を追加 → 新しいクラスを作るだけ
                        既存コードを修正しない
```

```java
// 新しい戦略を追加
public class CreatedDateSortStrategy implements ToDoSortStrategy {
    @Override
    public List<ToDo> sort(List<ToDo> todos) { ... }
}

// 既存のServiceは変更不要！
service.setSortStrategy(new CreatedDateSortStrategy());
```

### 2. if-elseの排除

```java
// Bad: 条件分岐の増殖
if (type == 1) { ... }
else if (type == 2) { ... }
else if (type == 3) { ... }

// Good: ポリモーフィズム
strategy.sort(todos);  // 実装が自動的に選ばれる
```

### 3. テストが簡単

```java
// 各戦略を個別にテスト可能
@Test
void testPrioritySort() {
    PrioritySortStrategy strategy = new PrioritySortStrategy();
    List<ToDo> sorted = strategy.sort(testData);
    // アサーション
}
```

---

## ファイル構成

```
phase5_strategy/
├── src/
│   ├── TaskTitle.java
│   ├── DueDate.java
│   ├── Priority.java
│   ├── ToDo.java
│   ├── ToDoSortStrategy.java         ← 戦略インターフェース（新規）
│   ├── PrioritySortStrategy.java     ← 具体的な戦略（新規）
│   ├── DueDateSortStrategy.java      ← 具体的な戦略（新規）
│   ├── TitleSortStrategy.java        ← 具体的な戦略（新規）
│   ├── CompletionStatusSortStrategy.java ← 具体的な戦略（新規）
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

### 問題1: 複合ソート戦略を追加

「優先度順、同じ優先度なら期限日順」でソートする
`PriorityThenDueDateSortStrategy` を作成してください。

### 問題2: 降順ソート

既存の戦略を逆順にする `ReverseSortStrategy` を作成してください。
（デコレーターパターンの応用）

```java
// 使用例
new ReverseSortStrategy(new PrioritySortStrategy())
// → 低→中→高 の順になる
```

---

## Phase 5の問題点

- ToDoの生成ロジックが Service に散らばっている
- デフォルト値の設定、複雑な初期化ロジック

**→ Phase 6 でファクトリーパターンを導入して解決します！**

---

## 次のステップ

Phase 6では、**ファクトリーパターン** を導入します。
オブジェクトの生成ロジックを一箇所に集約します。
