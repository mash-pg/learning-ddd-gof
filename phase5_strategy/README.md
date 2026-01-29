# Phase 5: ストラテジーパターン（Strategy Pattern）

## Phase 4からの改善

**ソートアルゴリズムを切り替え可能** にします。

---

## ストラテジーパターンとは？

**アルゴリズムをカプセル化し、実行時に切り替え可能にするGoFデザインパターン**

```
┌─────────────┐         ┌───────────────────┐
│ ToDoService │ ──────→ │ ToDoSortStrategy  │ ← インターフェース
└─────────────┘         └───────────────────┘
                                 △
                                 │
            ┌────────────────────┼────────────────────┐
            │                    │                    │
┌───────────────────┐ ┌───────────────────┐ ┌───────────────────┐
│ PrioritySortStrategy│ │ DueDateSortStrategy │ │ TitleSortStrategy │
│ （優先度順）          │ │ （期限日順）           │ │ （タイトル順）       │
└───────────────────┘ └───────────────────┘ └───────────────────┘
```

---

## 処理の流れ（ソート実行の例）

```
┌─────────────────────────────────────────────────────────────────┐
│  Main.java（Entry Point）                                        │
│    service.findAllSorted();  // 「ソート済みのリストをくれ」       │
└───────────────────────────────┬─────────────────────────────────┘
                                ↓
┌─────────────────────────────────────────────────────────────────┐
│  ToDoService（アプリケーションサービス）                          │
│                                                                 │
│    public List<ToDo> findAllSorted() {                          │
│        List<ToDo> all = repository.findAll();  // ① 全件取得    │
│        return sortStrategy.sort(all);          // ② 戦略に委譲  │
│    }                                                            │
└───────────────────────────────┬─────────────────────────────────┘
                                ↓
        ┌───────────────────────┼───────────────────────┐
        ↓                       ↓                       ↓
┌───────────────────┐   ┌───────────────────┐   ┌───────────────────┐
│ PrioritySortStrategy │   │ DueDateSortStrategy │   │ TitleSortStrategy │
│                   │   │                   │   │                   │
│ sort(todos) {     │   │ sort(todos) {     │   │ sort(todos) {     │
│   優先度で比較     │   │   期限日で比較     │   │   タイトルで比較   │
│   HIGH→MEDIUM→LOW │   │   近い順、null最後 │   │   五十音順        │
│ }                 │   │ }                 │   │ }                 │
└───────────────────┘   └───────────────────┘   └───────────────────┘
```

### 処理フローのポイント

- **① 全件取得（Repository）**
  - データの取得を担当
  - どこに保存されているかは隠蔽

- **② 戦略に委譲（Strategy）**
  - Serviceは「どうソートするか」を知らない
  - 戦略オブジェクトにソートを丸投げ
  - 戦略を差し替えるだけで動作が変わる

**重要:** Serviceはソートの「やり方」を持たず、戦略に**委譲**するだけ。

---

## Before / After

### Before（Phase 4：if-else地獄）

```java
public List<ToDo> findAllSorted(String sortType) {
    List<ToDo> todos = repository.findAll();

    if (sortType.equals("priority")) {
        // 優先度ソートのロジック（10行）
    } else if (sortType.equals("dueDate")) {
        // 期限日ソートのロジック（10行）
    } else if (sortType.equals("title")) {
        // タイトルソートのロジック（10行）
    } else if (sortType.equals("status")) {
        // 完了状態ソートのロジック（10行）
    }
    // 新しいソート方法を追加するたびにここを修正...

    return todos;
}
```

### After（Phase 5）

```java
public List<ToDo> findAllSorted() {
    List<ToDo> all = repository.findAll();
    return sortStrategy.sort(all);  // 戦略に委譲（1行！）
}

// 戦略の切り替え
service.setSortStrategy(new PrioritySortStrategy());
service.setSortStrategy(new DueDateSortStrategy());
```

---

## ストラテジーインターフェース

```java
public interface ToDoSortStrategy {
    /**
     * ToDoリストをソートする
     * @param todos ソート対象のリスト
     * @return ソート済みのリスト（新しいリストを返す）
     */
    List<ToDo> sort(List<ToDo> todos);

    /**
     * この戦略の説明
     */
    String getDescription();
}
```

---

## 実装された戦略

| クラス | 説明 | ソート順 |
|--------|------|----------|
| `PrioritySortStrategy` | 優先度順 | HIGH → MEDIUM → LOW |
| `DueDateSortStrategy` | 期限日順 | 近い順（期限なしは最後） |
| `TitleSortStrategy` | タイトル順 | アルファベット/五十音順 |
| `CompletionStatusSortStrategy` | 完了状態順 | 未完了 → 完了 |

---

## 使い方

```java
ToDoRepository repository = new InMemoryToDoRepository();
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

### 1. 開放閉鎖原則（OCP: Open-Closed Principle）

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

### 4. 実行時に動的に変更可能

```java
// ユーザーの選択に応じて切り替え
if (userChoice.equals("優先度")) {
    service.setSortStrategy(new PrioritySortStrategy());
} else if (userChoice.equals("期限日")) {
    service.setSortStrategy(new DueDateSortStrategy());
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
│   ├── ToDoSortStrategy.java             ← 戦略インターフェース（新規）
│   ├── PrioritySortStrategy.java         ← 優先度順戦略（新規）
│   ├── DueDateSortStrategy.java          ← 期限日順戦略（新規）
│   ├── TitleSortStrategy.java            ← タイトル順戦略（新規）
│   ├── CompletionStatusSortStrategy.java ← 完了状態順戦略（新規）
│   ├── ToDoRepository.java
│   ├── InMemoryToDoRepository.java
│   ├── ToDoService.java                  ← 戦略を使う
│   └── Main.java
├── README.md
└── SENIOR_REVIEW.md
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

**ヒント:**
- `Comparator.comparing().thenComparing()` を使う
- または2つの条件を組み合わせて比較

### 問題2: 降順ソート（デコレーターパターン）

既存の戦略を逆順にする `ReverseSortStrategy` を作成してください。

```java
// 使用例
new ReverseSortStrategy(new PrioritySortStrategy())
// → LOW → MEDIUM → HIGH の順になる
```

**ヒント:**
- 既存の戦略を内部に保持
- `Collections.reverse()` を使う

---

## 問題1の解答解説

### 複合ソート戦略

```java
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PriorityThenDueDateSortStrategy implements ToDoSortStrategy {

    @Override
    public List<ToDo> sort(List<ToDo> todos) {
        List<ToDo> sorted = new ArrayList<>(todos);
        sorted.sort(Comparator
            .comparingInt((ToDo t) -> t.getPriority().getSortOrder())
            .thenComparing((t1, t2) -> {
                if (t1.getDueDate() == null && t2.getDueDate() == null) return 0;
                if (t1.getDueDate() == null) return 1;
                if (t2.getDueDate() == null) return -1;
                return t1.getDueDate().getValue().compareTo(t2.getDueDate().getValue());
            })
        );
        return sorted;
    }

    @Override
    public String getDescription() {
        return "優先度順 → 期限日順";
    }
}
```

### ポイント

```
【Comparator.thenComparing() の動作】

1. まず comparingInt() で優先度を比較
2. 優先度が同じ場合のみ thenComparing() が評価される

例:
  HIGH, 1/20  vs  HIGH, 1/25
  → 優先度同じ → 期限日で比較 → 1/20 が先

  HIGH, 1/20  vs  MEDIUM, 1/15
  → 優先度で決まる → HIGH が先
```

---

## 問題2の解答解説

### デコレーター（Decorator）パターン

```java
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ReverseSortStrategy implements ToDoSortStrategy {
    private final ToDoSortStrategy originalStrategy;

    public ReverseSortStrategy(ToDoSortStrategy originalStrategy) {
        this.originalStrategy = originalStrategy;
    }

    @Override
    public List<ToDo> sort(List<ToDo> todos) {
        List<ToDo> sorted = originalStrategy.sort(todos);
        List<ToDo> reversed = new ArrayList<>(sorted);
        Collections.reverse(reversed);
        return reversed;
    }

    @Override
    public String getDescription() {
        return originalStrategy.getDescription() + "（逆順）";
    }
}
```

### ポイント

```
【デコレーターパターンとは】

既存のオブジェクトを「包んで」機能を追加するパターン

┌─────────────────────────────────────┐
│  ReverseSortStrategy                 │
│  ┌─────────────────────────────┐    │
│  │  PrioritySortStrategy        │    │
│  │  （元の戦略）                  │    │
│  └─────────────────────────────┘    │
│  + reverse() 機能を追加             │
└─────────────────────────────────────┘

使い方:
  new ReverseSortStrategy(new PrioritySortStrategy())
  → 優先度順で並べてから逆順にする
  → LOW → MEDIUM → HIGH の順になる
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
