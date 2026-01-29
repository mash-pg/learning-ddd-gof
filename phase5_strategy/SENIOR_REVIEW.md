# Phase 5: シニアエンジニアのコードレビュー

このドキュメントは、Phase 5のコードを**シニアエンジニアがレビューする視点**でまとめたものです。
面接や実務で「なぜこう書いたの？」と聞かれた時に答えられるようになることを目指します。

---

## 処理の流れ（全体像）

Phase 5 では、**ストラテジーパターン**を使ってソートアルゴリズムを切り替え可能にしています。

```
┌─────────────────────────────────────────────────────────────────┐
│  [ Entry Point ]  Main.java                                      │
│       service.setSortStrategy(new DueDateSortStrategy());        │
│       service.findAllSorted();                                   │
└───────────────────────────────┬─────────────────────────────────┘
                                ↓
┌───────────────────────────────────────────────────────────────────┐
│  [ ToDoService ]  アプリケーションサービス（調整役）                │
│                                                                   │
│   private ToDoSortStrategy sortStrategy;  // 戦略を保持          │
│                                                                   │
│   public List<ToDo> findAllSorted() {                             │
│       List<ToDo> all = repository.findAll();  // ① データ取得    │
│       return sortStrategy.sort(all);          // ② 戦略に委譲    │
│   }                                                               │
└───────────────────────────────┬───────────────────────────────────┘
                                ↓
┌─────────────────────────────────────────────────────────────────┐
│  ToDoSortStrategy（インターフェース）                             │
│                                                                  │
│    List<ToDo> sort(List<ToDo> todos);                            │
│    String getDescription();                                      │
└───────────────────────────────┬─────────────────────────────────┘
                                ↓
        ┌───────────────────────┼───────────────────────┐
        ↓                       ↓                       ↓
┌───────────────┐     ┌───────────────┐     ┌───────────────┐
│ PrioritySort  │     │ DueDateSort   │     │ TitleSort     │
│ Strategy      │     │ Strategy      │     │ Strategy      │
│               │     │               │     │               │
│ HIGH→MED→LOW │     │ 近い日付優先   │     │ 五十音順      │
└───────────────┘     └───────────────┘     └───────────────┘
```

### この流れを一言で

> **「データ取得 → 戦略に委譲」**

Serviceは「どうソートするか」を知らず、戦略オブジェクトに丸投げする。

---

### Q: なぜこの流れが良いの？

**A:** **アルゴリズムと利用側が疎結合になる**から。

```
【各要素の責務】

Service（ToDoService）:
  - データを取得する
  - 戦略にソートを依頼する
  - 「どうソートするか」は知らない

Strategy（ToDoSortStrategy）:
  - ソートのアルゴリズムを持つ
  - 「何をソートするか」は知らない（ToDoのリストを受け取るだけ）

クライアント（Main）:
  - どの戦略を使うか決める
  - Serviceに戦略をセットする
```

---

## ToDoSortStrategy.java（戦略インターフェース）

### Q1: なぜインターフェースを使う？直接ソートメソッドを書けばいいのでは？

```java
public interface ToDoSortStrategy {
    List<ToDo> sort(List<ToDo> todos);
    String getDescription();
}
```

**A:** **アルゴリズムを交換可能にする**ため。これがストラテジーパターンの核心。

```java
// ❌ インターフェースなしの場合
public class ToDoService {
    public List<ToDo> findAllSortedByPriority() { ... }
    public List<ToDo> findAllSortedByDueDate() { ... }
    public List<ToDo> findAllSortedByTitle() { ... }
    // 新しいソート方法を追加するたびにメソッドが増える
    // 呼び出し側も修正が必要
}

// ✅ インターフェースありの場合
public class ToDoService {
    private ToDoSortStrategy sortStrategy;

    public List<ToDo> findAllSorted() {
        return sortStrategy.sort(repository.findAll());
    }
    // ソート方法が増えてもServiceは変更不要！
}
```

**面接での回答例:**
> 「ストラテジーパターンを使用し、ソートアルゴリズムをインターフェースで抽象化しています。
> これにより、新しいソート方法を追加しても既存のServiceコードを変更する必要がなく、
> 開放閉鎖原則（OCP）を満たした設計になっています。」

---

### Q2: `getDescription()` メソッドは必要？

```java
String getDescription();
```

**A:** **自己記述的なオブジェクト**にするため。

```java
// 使用例
System.out.println("現在のソート: " + service.getSortStrategy().getDescription());
// → "現在のソート: 優先度順（高→中→低）"

// UIでの活用
for (ToDoSortStrategy strategy : availableStrategies) {
    dropdown.addItem(strategy.getDescription());  // ユーザーに表示
}
```

**シニアの視点:**
> メタ情報（説明文）を戦略自身が持つことで、呼び出し側が戦略の詳細を知る必要がなくなる。
> これは**Tell, Don't Ask**の原則に沿った設計。

---

## PrioritySortStrategy.java

### Q3: `new ArrayList<>(todos)` でコピーを作っているのはなぜ？

```java
public List<ToDo> sort(List<ToDo> todos) {
    List<ToDo> sorted = new ArrayList<>(todos);  // ← コピー
    sorted.sort(...);
    return sorted;
}
```

**A:** **引数のリストを変更しない（副作用を避ける）**ため。

```java
// ❌ 元のリストを直接ソート（危険）
public List<ToDo> sort(List<ToDo> todos) {
    todos.sort(...);  // 元のリストが変わってしまう！
    return todos;
}

// 呼び出し元で予期しない影響
List<ToDo> original = repository.findAll();
List<ToDo> sorted = strategy.sort(original);
// originalの順序も変わってしまっている！

// ✅ コピーを作ってからソート（安全）
public List<ToDo> sort(List<ToDo> todos) {
    List<ToDo> sorted = new ArrayList<>(todos);
    sorted.sort(...);
    return sorted;  // 新しいリストを返す
}
// original は元の順序のまま
```

**面接での回答例:**
> 「引数で渡されたリストを変更せず、新しいリストを返すようにしています。
> これにより副作用を避け、呼び出し側で予期しない動作を防いでいます。
> 関数型プログラミングの考え方を取り入れた設計です。」

---

### Q4: `Comparator.comparingInt()` を使っているのはなぜ？

```java
sorted.sort(Comparator.comparingInt(t -> t.getPriority().getSortOrder()));
```

**A:** **モダンなJavaのComparator API**を活用している。

```java
// ❌ 古い書き方（Java 7以前）
sorted.sort(new Comparator<ToDo>() {
    @Override
    public int compare(ToDo t1, ToDo t2) {
        return Integer.compare(
            t1.getPriority().getSortOrder(),
            t2.getPriority().getSortOrder()
        );
    }
});

// ✅ モダンな書き方（Java 8以降）
sorted.sort(Comparator.comparingInt(t -> t.getPriority().getSortOrder()));

// さらに読みやすく（メソッド参照が使える場合）
sorted.sort(Comparator.comparing(ToDo::getPriority));  // PriorityがComparable実装時
```

**覚えておくべきComparator API:**

```java
// 基本
Comparator.comparing(ToDo::getTitle)           // 自然順序
Comparator.comparingInt(ToDo::getId)           // int用
Comparator.comparingLong(...)                  // long用

// 複合ソート
Comparator.comparing(ToDo::getPriority)
          .thenComparing(ToDo::getDueDate)     // 次のキー

// 逆順
Comparator.comparing(ToDo::getTitle).reversed()

// nullを扱う
Comparator.comparing(ToDo::getDueDate,
    Comparator.nullsLast(Comparator.naturalOrder()))
```

---

### Q5: `Priority.getSortOrder()` があるのはなぜ？

```java
public enum Priority {
    HIGH("高", 1),
    MEDIUM("中", 2),
    LOW("低", 3);

    private final int sortOrder;

    public int getSortOrder() { return sortOrder; }
}
```

**A:** **enumの定義順に依存しない、明示的なソート順**を定義するため。

```java
// ❌ enumの定義順に依存（危険）
sorted.sort(Comparator.comparingInt(t -> t.getPriority().ordinal()));
// HIGH=0, MEDIUM=1, LOW=2 ... 定義順を変えるとソート順も変わる

// ✅ 明示的なソート順（安全）
sorted.sort(Comparator.comparingInt(t -> t.getPriority().getSortOrder()));
// HIGH=1, MEDIUM=2, LOW=3 ... 定義順を変えてもソート順は維持
```

**シニアの視点:**
> `ordinal()` に依存するコードは**脆い**。
> enumの定義順を変更しただけでバグが発生する。
> ソート順のような重要な振る舞いは明示的に定義すべき。

---

## DueDateSortStrategy.java

### Q6: nullハンドリングが複雑に見えるが、もっと簡潔に書けない？

```java
sorted.sort((t1, t2) -> {
    if (t1.getDueDate() == null && t2.getDueDate() == null) return 0;
    if (t1.getDueDate() == null) return 1;
    if (t2.getDueDate() == null) return -1;
    return t1.getDueDate().getValue().compareTo(t2.getDueDate().getValue());
});
```

**A:** **Comparator.nullsLast()** を使えば簡潔に書ける。

```java
// ✅ より簡潔な書き方
sorted.sort(Comparator.comparing(
    ToDo::getDueDate,
    Comparator.nullsLast(Comparator.comparing(DueDate::getValue))
));

// または
sorted.sort(Comparator.comparing(
    t -> t.getDueDate() != null ? t.getDueDate().getValue() : null,
    Comparator.nullsLast(Comparator.naturalOrder())
));
```

**現在の実装の利点:**
- ロジックが明示的で読みやすい（初学者向け）
- 何が起きているか一目でわかる

**Comparator.nullsLast() の利点:**
- コードが簡潔
- Comparator APIの組み合わせで拡張しやすい

---

## ToDoService.java

### Q7: `setSortStrategy()` でnullチェックしているのはなぜ？

```java
public void setSortStrategy(ToDoSortStrategy strategy) {
    if (strategy == null) {
        throw new IllegalArgumentException("ソート戦略は必須です");
    }
    this.sortStrategy = strategy;
}
```

**A:** **Fail-Fast（早期に失敗する）原則**の適用。

```java
// ❌ nullチェックなし
public void setSortStrategy(ToDoSortStrategy strategy) {
    this.sortStrategy = strategy;  // null が入る可能性
}

// 後でfindAllSorted()を呼ぶと...
public List<ToDo> findAllSorted() {
    return sortStrategy.sort(all);  // NullPointerException！
}
// エラーメッセージ: "Cannot invoke sort() because sortStrategy is null"
// → 何が原因かわかりにくい

// ✅ nullチェックあり
public void setSortStrategy(ToDoSortStrategy strategy) {
    if (strategy == null) {
        throw new IllegalArgumentException("ソート戦略は必須です");
    }
    this.sortStrategy = strategy;
}
// エラーメッセージ: "ソート戦略は必須です"
// → 原因が明確
```

**より良い書き方（Objects.requireNonNull）:**
```java
public void setSortStrategy(ToDoSortStrategy strategy) {
    this.sortStrategy = Objects.requireNonNull(strategy, "ソート戦略は必須です");
}
```

**面接での回答例:**
> 「Fail-Fast（早期に失敗する）の原則に従い、不正な値は受け取った時点で
> 例外を投げています。これにより、後続の処理でNullPointerExceptionが
> 発生するのを防ぎ、デバッグも容易になります。」

---

### Q8: `sortStrategy` が `final` でないのはなぜ？

```java
public class ToDoService {
    private final ToDoRepository repository;  // final
    private ToDoSortStrategy sortStrategy;    // final ではない
}
```

**A:** **実行時に変更可能にする**ため。これがStrategyパターンの特徴。

```
【Repository と Strategy の違い】

Repository（final）:
  - 一度セットしたら変更しない
  - DBからInMemoryに切り替えることは通常ない
  - 不変であるべき

Strategy（非final）:
  - 実行時に動的に変更する
  - ユーザー操作でソート順を切り替える
  - 可変であるべき
```

**面接での回答例:**
> 「Repositoryはアプリケーションのライフサイクルを通じて変わらないためfinalにしていますが、
> ソート戦略はユーザー操作で動的に切り替える想定なので、setterを用意しています。
> これがStrategyパターンの典型的な使い方です。」

---

### Q9: `findAllSorted()` と `findAllSortedBy()` の使い分けは？

```java
// 現在の戦略でソート
public List<ToDo> findAllSorted() {
    return sortStrategy.sort(repository.findAll());
}

// 指定した戦略でソート（一時的）
public List<ToDo> findAllSortedBy(ToDoSortStrategy strategy) {
    return strategy.sort(repository.findAll());
}
```

**A:** **状態を変えるか変えないか**の違い。

```java
// 使用例

// ユーザーがソート設定を変更した場合
// → 以降ずっとその順序で表示したい
service.setSortStrategy(new DueDateSortStrategy());
service.findAllSorted();  // 期限日順
service.findAllSorted();  // まだ期限日順

// 一時的に別の順序で見たい場合
// → 現在の設定は変えたくない
service.findAllSortedBy(new TitleSortStrategy());  // タイトル順（一時的）
service.findAllSorted();  // まだ期限日順（設定は変わっていない）
```

**シニアの視点:**
> オブジェクトの状態を変更する操作と、状態を変更しない操作を
> 明確に分けることで、意図しない副作用を防いでいる。
> これは**Command-Query Separation（CQS）** の考え方に近い。

---

### Q10: この設計はスレッドセーフか？

```java
private ToDoSortStrategy sortStrategy;

public void setSortStrategy(ToDoSortStrategy strategy) {
    this.sortStrategy = strategy;
}

public List<ToDo> findAllSorted() {
    return sortStrategy.sort(repository.findAll());
}
```

**A:** **スレッドセーフではない**。

```
【問題のシナリオ】

Thread1: setSortStrategy(priorityStrategy)
Thread2: findAllSorted()  // どの戦略で実行される？
Thread1: findAllSorted()  // 期待通りpriorityStrategy？

→ Thread2 が setStrategy と findAllSorted の間に割り込むと
  意図しない戦略でソートされる可能性


【対策案1】synchronized
public synchronized void setSortStrategy(...) { ... }
public synchronized List<ToDo> findAllSorted() { ... }

【対策案2】状態を持たない設計
// Serviceにstrategyを保持せず、毎回引数で受け取る
public List<ToDo> findAllSortedBy(ToDoSortStrategy strategy) {
    return strategy.sort(repository.findAll());
}

【対策案3】volatile + 不変オブジェクト
private volatile ToDoSortStrategy sortStrategy;
// strategyは内部状態を持たない不変オブジェクトにする
```

**シニアの視点:**
> 今は学習用なのでOK。
> 実務でWebアプリを作る場合は、スレッドセーフを意識する必要がある。
> Springなどのフレームワークでは、Serviceはシングルトンなので特に注意。

**面接で聞かれたら:**
> 「現在の実装はスレッドセーフではありません。本番環境では
> synchronizedを使用するか、volatileとイミュータブルな戦略オブジェクトを
> 組み合わせる必要があります。」

---

## ストラテジーパターンの設計原則

### Q11: 開放閉鎖原則（OCP）とは？

**A:** **拡張に対して開いていて、修正に対して閉じている**設計原則。

```
【Open-Closed Principle】

Open for extension（拡張に対して開いている）:
  → 新しいソート方法を追加できる

Closed for modification（修正に対して閉じている）:
  → 既存コード（ToDoService）を変更しなくて良い
```

```java
// 新しいソート方法を追加する例

// 1. 新しい戦略クラスを作成
public class CreatedDateSortStrategy implements ToDoSortStrategy {
    @Override
    public List<ToDo> sort(List<ToDo> todos) {
        // 作成日順でソート
    }

    @Override
    public String getDescription() {
        return "作成日順";
    }
}

// 2. 使用するだけ（ToDoServiceの修正不要！）
service.setSortStrategy(new CreatedDateSortStrategy());
```

---

### Q12: if-elseを使った実装と比較するとどう違う？

```java
// ❌ if-elseによる実装
public List<ToDo> findAllSorted(String sortType) {
    List<ToDo> todos = repository.findAll();

    if (sortType.equals("priority")) {
        todos.sort(Comparator.comparingInt(t -> t.getPriority().getSortOrder()));
    } else if (sortType.equals("dueDate")) {
        todos.sort((t1, t2) -> { /* 期限日比較ロジック */ });
    } else if (sortType.equals("title")) {
        todos.sort(Comparator.comparing(t -> t.getTitle().getValue()));
    } else if (sortType.equals("status")) {
        todos.sort(Comparator.comparing(ToDo::isCompleted));
    }
    // 新しいソート方法を追加するたびにここを修正...

    return todos;
}
```

**問題点:**

| 問題 | 説明 |
|------|------|
| OCP違反 | 新しいソート追加時に既存コードを修正 |
| 単一責任違反 | 1つのメソッドに複数のアルゴリズム |
| テストしにくい | 分岐が増えるとテストケースが複雑 |
| 文字列による分岐 | タイプミスに気づきにくい |
| 再利用しにくい | 他の場所で同じソートを使いたい時にコピペ |

**ストラテジーパターンの利点:**

| 利点 | 説明 |
|------|------|
| OCP準拠 | 新クラス追加だけで拡張可能 |
| 単一責任 | 各戦略が1つのアルゴリズムを担当 |
| テストしやすい | 各戦略を個別にテスト可能 |
| 型安全 | インターフェースで型チェック |
| 再利用可能 | 戦略クラスをどこでも使える |

---

### Q13: Strategyパターンと他のパターンの違いは？

**A:** 似たパターンとの比較。

```
【Strategy vs Template Method】

Strategy:
  - アルゴリズム全体を別クラスに委譲
  - 実行時に差し替え可能（has-a関係）
  - コンポジション

Template Method:
  - アルゴリズムの骨格を親クラスに持ち、一部を子クラスでオーバーライド
  - コンパイル時に決まる（is-a関係）
  - 継承


【Strategy vs State】

Strategy:
  - クライアントが戦略を選んでセットする
  - 戦略は自分自身で切り替わらない
  - 例: ユーザーがソート順を選ぶ

State:
  - 状態が自分自身で次の状態に遷移する
  - コンテキストの振る舞いが状態によって変わる
  - 例: 注文状態（新規→確認済→発送済→完了）


【Strategy vs Command】

Strategy:
  - 「どうやるか」のアルゴリズムを入れ替える
  - 同じ操作を異なる方法で実行

Command:
  - 「何をするか」の操作をオブジェクト化
  - 操作の記録、Undo/Redo、キューイング
```

---

## コードレビューでの指摘事項

### Q14: 現在のコードの改善点は？

```
【改善点1】Comparator APIの活用

現在:
sorted.sort((t1, t2) -> {
    if (t1.getDueDate() == null && t2.getDueDate() == null) return 0;
    if (t1.getDueDate() == null) return 1;
    if (t2.getDueDate() == null) return -1;
    return t1.getDueDate().getValue().compareTo(t2.getDueDate().getValue());
});

改善後:
sorted.sort(Comparator.comparing(
    ToDo::getDueDate,
    Comparator.nullsLast(Comparator.comparing(DueDate::getValue))
));


【改善点2】Objects.requireNonNull の使用

現在:
if (strategy == null) {
    throw new IllegalArgumentException("ソート戦略は必須です");
}
this.sortStrategy = strategy;

改善後:
this.sortStrategy = Objects.requireNonNull(strategy, "ソート戦略は必須です");


【改善点3】デフォルト戦略の外部化

現在:
this.sortStrategy = new PrioritySortStrategy();  // ハードコード

改善案:
public ToDoService(ToDoRepository repository, ToDoSortStrategy defaultStrategy) {
    this.repository = Objects.requireNonNull(repository);
    this.sortStrategy = Objects.requireNonNull(defaultStrategy);
}
// → デフォルト戦略もDIで注入


【改善点4】戦略の不変性の確認

現在:
各戦略クラスは状態を持たない（良い）
→ 確認して、もし状態を持つなら不変にするかスレッドセーフにする
```

---

## よく聞かれる面接質問まとめ

### 設計系

- **Q: ストラテジーパターンとは？**
  - アルゴリズムをカプセル化し、実行時に交換可能にするパターン

- **Q: どんな時に使う？**
  - 同じ処理に複数のアルゴリズムがある場合
  - 実行時にアルゴリズムを切り替えたい場合
  - if-elseやswitch文が増えてきた時

- **Q: デメリットは？**
  - クラス数が増える
  - 戦略の選択ロジックが必要（クライアントが戦略を知る必要がある）

- **Q: SOLID原則との関係は？**
  - S（単一責任）: 各戦略が1つのアルゴリズムを担当
  - O（開放閉鎖）: 新しい戦略を追加しても既存コード不変
  - L（リスコフ置換）: 全ての戦略が同じインターフェースで置換可能
  - I（インターフェース分離）: 最小限のメソッドのみ定義
  - D（依存性逆転）: 具体クラスでなくインターフェースに依存

### 実装系

- **Q: 防御的コピーを使う理由は？**
  - 引数のリストを変更しない、副作用を避ける

- **Q: Comparator APIの使い方は？**
  - comparing, comparingInt, thenComparing, nullsLast, reversed

- **Q: enumのordinal()を使わない理由は？**
  - 定義順に依存すると脆いコードになる

### 発展系

- **Q: 複合ソート（優先度→期限日）を実装するには？**
  - thenComparingを使うか、複合戦略クラスを作る

- **Q: 降順にするには？**
  - Comparator.reversed()か、デコレーターパターン

- **Q: スレッドセーフにするには？**
  - synchronized、状態を持たない設計、volatile

---

## 演習問題の解答例

### 問題1: 複合ソート戦略

```java
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class PriorityThenDueDateSortStrategy implements ToDoSortStrategy {

    @Override
    public List<ToDo> sort(List<ToDo> todos) {
        List<ToDo> sorted = new ArrayList<>(todos);
        sorted.sort(
            Comparator.comparingInt((ToDo t) -> t.getPriority().getSortOrder())
                .thenComparing(
                    ToDo::getDueDate,
                    Comparator.nullsLast(Comparator.comparing(DueDate::getValue))
                )
        );
        return sorted;
    }

    @Override
    public String getDescription() {
        return "優先度順（同じなら期限日順）";
    }
}
```

**ポイント:**
```
【なぜ (ToDo t) と型を明示しているか】

Comparator.comparingInt((ToDo t) -> t.getPriority().getSortOrder())
                         ^^^^^^
                         型を明示

→ ラムダの型推論のため
→ 省略すると thenComparing() で型が曖昧になりコンパイルエラー
```

---

### 問題2: 降順デコレーター

```java
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ReverseSortStrategy implements ToDoSortStrategy {
    private final ToDoSortStrategy wrapped;

    public ReverseSortStrategy(ToDoSortStrategy wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public List<ToDo> sort(List<ToDo> todos) {
        List<ToDo> sorted = new ArrayList<>(wrapped.sort(todos));
        Collections.reverse(sorted);
        return sorted;
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription() + "（降順）";
    }
}

// 使用例
new ReverseSortStrategy(new PrioritySortStrategy())
// → LOW → MEDIUM → HIGH の順
```

**デコレーターパターンの構造:**
```
┌─────────────────────────────────────┐
│  ReverseSortStrategy                 │
│  ┌─────────────────────────────┐    │
│  │  PrioritySortStrategy        │    │
│  │  （元の戦略）                  │    │
│  └─────────────────────────────┘    │
│  + reverse() 機能を追加             │
└─────────────────────────────────────┘

→ 既存の戦略を「包んで」機能を追加するパターン
→ 組み合わせ可能:
   new ReverseSortStrategy(new PriorityThenDueDateSortStrategy())
```

---

## Phase 5 総合評価

- **インターフェース設計** ⭐⭐⭐⭐⭐
  - 適切に抽象化、getDescription()も良い

- **開放閉鎖原則** ⭐⭐⭐⭐⭐
  - 新しい戦略追加時に既存コード変更不要

- **防御的コピー** ⭐⭐⭐⭐⭐
  - 引数のリストを変更しない設計

- **Comparator活用** ⭐⭐⭐⭐
  - モダンなAPIを使用、nullsLastも使える余地あり

- **nullハンドリング** ⭐⭐⭐⭐
  - setSortStrategyでnullチェック

- **スレッドセーフ** ⭐⭐
  - 本番では要改善

- **テスタビリティ** ⭐⭐⭐⭐⭐
  - 各戦略を個別にテスト可能

---

## 次のステップ

Phase 5 のコードを読んで、演習問題を解いてみてください。
解き終わったら教えてください。レビューします！
