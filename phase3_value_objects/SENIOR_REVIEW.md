# Phase 3: シニアエンジニアのコードレビュー

このドキュメントは、Phase 3のコードを**シニアエンジニアがレビューする視点**でまとめたものです。
面接や実務で「なぜこう書いたの？」と聞かれた時に答えられるようになることを目指します。

---

## 値オブジェクトとエンティティの違い（復習）

```
┌─────────────────────────────────────────────────────────────────┐
│                     ドメインモデル                               │
│                                                                 │
│   ┌─────────────────────┐    ┌─────────────────────┐           │
│   │    エンティティ      │    │   値オブジェクト     │           │
│   ├─────────────────────┤    ├─────────────────────┤           │
│   │ ・IDで識別          │    │ ・値で識別          │           │
│   │ ・状態が変わる（可変）│    │ ・不変（Immutable） │           │
│   │ ・ライフサイクルあり │    │ ・交換可能          │           │
│   ├─────────────────────┤    ├─────────────────────┤           │
│   │ 例: ToDo, User      │    │ 例: TaskTitle,      │           │
│   │     Order           │    │     DueDate, Money  │           │
│   └─────────────────────┘    └─────────────────────┘           │
└─────────────────────────────────────────────────────────────────┘
```

| 観点 | エンティティ | 値オブジェクト |
|------|--------------|----------------|
| 識別方法 | ID | 値そのもの |
| 可変性 | 可変（状態が変わる） | **不変** |
| 等価性 | IDが同じなら同じ | **値が同じなら同じ** |
| final class | 付けないことが多い | **付ける** |

---

## TaskTitle.java（値オブジェクト）

### Q1: なぜ `final class` なの？

```java
public final class TaskTitle {
    private final String value;
}
```

**A:** **不変性を保証するため。**

```java
// finalがないと...
public class TaskTitle {
    private final String value;
}

// 誰かが継承してルールを破壊できる
public class EvilTaskTitle extends TaskTitle {
    @Override
    public String getValue() {
        return "ハッキングされた値";
    }
}

// finalがあると...
public final class TaskTitle { }

// 継承しようとするとコンパイルエラー！
public class EvilTaskTitle extends TaskTitle { }  // ❌ エラー
```

**面接での回答例:**
> 「値オブジェクトにfinal classを付けているのは、継承によるルールの破壊を防ぐためです。
> 値オブジェクトは不変であることが重要なので、子クラスで振る舞いを変えられないようにしています。」

---

### Q2: なぜ `private final String value` なの？

```java
private final String value;
```

**A:** **一度セットしたら変更不可にするため。**

```java
// finalがないと...
private String value;

public void setValue(String value) {
    this.value = value;  // 後から変更できてしまう！
}

// finalがあると...
private final String value;

public void setValue(String value) {
    this.value = value;  // ❌ コンパイルエラー！finalは再代入不可
}
```

**値オブジェクトの不変性を守る3つの仕組み:**

```
1. final class      → 継承禁止
2. private final    → フィールド変更禁止
3. setterなし       → 外部からの変更手段なし
```

---

### Q3: なぜ `equals()` と `hashCode()` をオーバーライドしている？

```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    TaskTitle taskTitle = (TaskTitle) o;
    return Objects.equals(value, taskTitle.value);
}

@Override
public int hashCode() {
    return Objects.hash(value);
}
```

**A:** **値オブジェクトは「値が同じなら同じ」だから。**

```java
// デフォルトのequals（継承元のObject）
TaskTitle a = new TaskTitle("買い物");
TaskTitle b = new TaskTitle("買い物");
a.equals(b);  // false（インスタンスが違う）

// オーバーライド後
a.equals(b);  // true（値が同じ）
```

**hashCode()も必須な理由:**

```java
// hashCodeがないと...
Set<TaskTitle> set = new HashSet<>();
set.add(new TaskTitle("買い物"));
set.contains(new TaskTitle("買い物"));  // false になる可能性！

// HashSetはhashCode()で高速検索するため、
// equals()がtrueならhashCode()も同じ値を返す必要がある
```

**面接での回答例:**
> 「値オブジェクトは値で等価性を判断するため、equalsをオーバーライドしています。
> また、Javaの契約としてequalsをオーバーライドしたらhashCodeも必ずオーバーライドする必要があります。
> これはHashSetやHashMapで正しく動作させるためです。」

---

### Q4: なぜStringではなくTaskTitleを作るの？String使えばいいじゃん。

```java
// Phase 2
public ToDo(int id, String title, ...) { }

// Phase 3
public ToDo(int id, TaskTitle title, ...) { }
```

**A:** **型安全性とドメイン知識の表現のため。**

```java
// ❌ Stringの場合（危険）
void createTask(String title, String description, String category) { }

createTask("説明文", "タイトル", "カテゴリ");
// ↑ 順番間違えてもコンパイル通る！実行時まで気づかない

// ✅ 値オブジェクトの場合（安全）
void createTask(TaskTitle title, Description desc, Category cat) { }

createTask(new Description("..."), new TaskTitle("..."), ...);
// ↑ 型が違う！コンパイルエラー！
```

**もう一つのメリット: バリデーションの集約**

```java
// ❌ Stringの場合
// あちこちで同じバリデーション
if (title == null || title.isEmpty()) { ... }
if (title.length() > 50) { ... }

// ✅ TaskTitleの場合
// バリデーションは1箇所だけ
new TaskTitle("買い物");  // ここでチェック済み
// 使う側は安心して使える
```

**面接での回答例:**
> 「プリミティブ型の代わりに値オブジェクトを使う理由は2つあります。
> 1つは型安全性で、引数の順番を間違えるとコンパイルエラーになります。
> もう1つはバリデーションの集約で、ルールが1箇所に集まり、重複がなくなります。」

---

## DueDate.java（値オブジェクト）

### Q5: `DueDate.daysFromNow(3)` というメソッドがあるのはなぜ？

```java
public static DueDate daysFromNow(int days) {
    if (days < 0) {
        throw new IllegalArgumentException("日数は0以上を指定してください");
    }
    return new DueDate(LocalDate.now().plusDays(days));
}
```

**A:** **ファクトリメソッド**というパターン。

```java
// コンストラクタだけの場合
DueDate dueDate = new DueDate(LocalDate.now().plusDays(3));
// ↑ 「3日後」という意図が見えにくい

// ファクトリメソッドがある場合
DueDate dueDate = DueDate.daysFromNow(3);
// ↑ 「3日後の期限」という意図が明確
```

**ファクトリメソッドのメリット:**

| メリット | 説明 |
|----------|------|
| 可読性 | メソッド名で意図が伝わる |
| バリデーション | 生成前にチェックできる |
| 柔軟性 | 複数の生成方法を提供できる |

```java
// 複数のファクトリメソッドの例
DueDate.daysFromNow(3);      // 3日後
DueDate.weeksFromNow(2);     // 2週間後
DueDate.endOfMonth();        // 月末
DueDate.nextBusinessDay();   // 次の営業日
```

**面接での回答例:**
> 「ファクトリメソッドを使うことで、オブジェクト生成の意図を明確にしています。
> new DueDate(LocalDate.now().plusDays(3))よりも
> DueDate.daysFromNow(3)の方が『3日後の期限』という意図が伝わります。」

---

### Q6: 値オブジェクトなのにメソッドがたくさんあるのはなぜ？

```java
public boolean isOverdue() { ... }
public boolean isDueToday() { ... }
public long daysUntilDue() { ... }
```

**A:** **値オブジェクトも振る舞いを持てる。これがリッチな設計。**

```java
// ❌ 貧血な値オブジェクト
public final class DueDate {
    private final LocalDate value;
    public LocalDate getValue() { return value; }
    // 以上。ただのラッパー
}

// 使う側で計算
if (dueDate.getValue().isBefore(LocalDate.now())) { ... }

// ✅ リッチな値オブジェクト
public final class DueDate {
    public boolean isOverdue() {
        return value.isBefore(LocalDate.now());
    }
}

// 使う側は聞くだけ
if (dueDate.isOverdue()) { ... }
```

**面接での回答例:**
> 「値オブジェクトにも振る舞いを持たせることで、ドメインの知識を集約しています。
> 『期限切れかどうか』の判定ロジックがDueDateに集まるため、
> 使う側は内部実装を知らなくても dueDate.isOverdue() で判断できます。」

---

## Priority.java（enum型の値オブジェクト）

### Q7: なぜenumを使う？intやStringじゃダメ？

```java
public enum Priority {
    HIGH("高", 1),
    MEDIUM("中", 2),
    LOW("低", 3);
}
```

**A:** **取りうる値を限定して、不正な値を防ぐため。**

```java
// ❌ intの場合
private int priority;
task.setPriority(999);  // 不正な値が入る！
task.setPriority(-1);   // これも入る！

// ❌ Stringの場合
private String priority;
task.setPriority("HIGH");
task.setPriority("high");   // 大文字小文字ミス
task.setPriority("HGIH");   // タイポ
task.setPriority("超高");   // 勝手な値

// ✅ enumの場合
task.setPriority(Priority.HIGH);    // OK
task.setPriority(Priority.HGIH);    // コンパイルエラー！
task.setPriority("HIGH");           // 型が違う！コンパイルエラー！
```

**面接での回答例:**
> 「enumを使うことで、取りうる値をコンパイル時に限定できます。
> intやStringだと実行時まで不正な値が検出できませんが、
> enumならコンパイル時にエラーになります。」

---

### Q8: enumにフィールドとメソッドがあるのはなぜ？

```java
public enum Priority {
    HIGH("高", 1),
    MEDIUM("中", 2),
    LOW("低", 3);

    private final String displayName;
    private final int sortOrder;

    public boolean isHigherThan(Priority other) {
        return this.sortOrder < other.sortOrder;
    }
}
```

**A:** **enumもリッチにできる。振る舞いを持たせることでロジックを集約。**

```java
// ❌ enumがシンプルな場合
enum Priority { HIGH, MEDIUM, LOW }

// 使う側でロジックを書く
if (priority == Priority.HIGH) {
    // 高優先度の処理
}
// ↑ あちこちに散らばる

// ✅ enumがリッチな場合
enum Priority {
    HIGH("高", 1), ...;
    public boolean isHighPriority() {
        return this == HIGH;
    }
}

// 使う側
if (priority.isHighPriority()) { ... }
// ↑ ロジックがenumに集約
```

**面接での回答例:**
> 「enumにフィールドとメソッドを持たせることで、優先度に関するロジックを集約しています。
> 例えば『高優先度かどうか』の判定をenum内に持たせることで、
> 使う側は priority.isHighPriority() と聞くだけで済みます。」

---

## ToDo.java（エンティティ + 値オブジェクト）

### Q9: Phase 2とPhase 3のToDoの違いは？

```java
// Phase 2
public class ToDo {
    private String title;           // プリミティブ
    private LocalDate dueDate;      // プリミティブ
    private int priority;           // プリミティブ
}

// Phase 3
public class ToDo {
    private TaskTitle title;        // 値オブジェクト
    private DueDate dueDate;        // 値オブジェクト
    private Priority priority;      // 値オブジェクト（enum）
}
```

**A:** **プリミティブ型を値オブジェクトに置き換えた。**

| 観点 | Phase 2 | Phase 3 |
|------|---------|---------|
| 型安全性 | ❌ 弱い | ✅ 強い |
| バリデーション | 重複あり | 値オブジェクトに集約 |
| ドメイン知識 | 散らばる | 値オブジェクトに集約 |

---

### Q10: `changeTitle(TaskTitle newTitle)` で、バリデーションがシンプルになった？

```java
// Phase 2
public void changeTitle(String newTitle) {
    if (this.completed) { throw ... }
    if (newTitle == null || newTitle.trim().isEmpty()) { throw ... }
    if (newTitle.trim().length() > 50) { throw ... }
    this.title = newTitle.trim();
}

// Phase 3
public void changeTitle(TaskTitle newTitle) {
    if (this.completed) { throw ... }
    if (newTitle == null) { throw ... }
    this.title = newTitle;
}
```

**A:** **TaskTitleが既にバリデーション済みだから。**

```
Phase 2のchangeTitle:
  1. 完了チェック
  2. nullチェック
  3. 空文字チェック
  4. 文字数チェック
  5. trim処理

Phase 3のchangeTitle:
  1. 完了チェック
  2. nullチェック
  ↑ 以上！TaskTitleは既に有効な値しか持てない
```

**面接での回答例:**
> 「値オブジェクトを導入することで、エンティティのバリデーションがシンプルになりました。
> TaskTitleのインスタンスが存在する時点で、50文字以内・空でないことが保証されているため、
> エンティティ側ではnullチェックだけで済みます。」

---

### Q11: `isUrgent()` メソッドで値オブジェクトのメソッドを使っている？

```java
public boolean isUrgent() {
    if (completed || dueDate == null) {
        return false;
    }
    return priority.isHighPriority() && dueDate.isDueToday();
}
```

**A:** **エンティティが値オブジェクトに「聞いている」。**

```java
// ❌ エンティティが全部判断する場合
return priority == Priority.HIGH && dueDate.getValue().equals(LocalDate.now());
// ↑ 値オブジェクトの内部を知りすぎ

// ✅ 値オブジェクトに聞く場合
return priority.isHighPriority() && dueDate.isDueToday();
// ↑ 「高優先度？」「今日が期限？」と聞くだけ
```

**これが「Tell, Don't Ask」原則:**
> オブジェクトに「データをくれ」と頼むのではなく、
> 「〇〇かどうか教えて」と聞く。

---

### Q12: `setDueDate()` というメソッドがあるけど、setterはダメじゃなかった？

```java
public void setDueDate(DueDate newDueDate) {
    if (this.completed) {
        throw new IllegalStateException("完了済みタスクの期限は変更できません");
    }
    this.dueDate = newDueDate;
}
```

**A:** **名前は `setDueDate` だが、中身は振る舞いメソッド。**

```java
// ❌ 本当のsetter（何でもあり）
public void setDueDate(DueDate dueDate) {
    this.dueDate = dueDate;  // 無条件で設定
}

// ✅ 振る舞いメソッド（ルールあり）
public void setDueDate(DueDate newDueDate) {
    if (this.completed) {
        throw new IllegalStateException(...);  // ルールを強制
    }
    this.dueDate = newDueDate;
}
```

**シニアの視点:**
> 名前が `setDueDate` なのは少し紛らわしい。
> `changeDueDate` や `updateDueDate` の方がベター。
> ただし、ルールを持っているので本質的には振る舞いメソッド。

---

## よく聞かれる面接質問まとめ

### 値オブジェクト系

| 質問 | 回答のポイント |
|------|----------------|
| 値オブジェクトとは？ | 不変、自己検証、値で等価性判断 |
| なぜfinal classにする？ | 継承による不変性の破壊を防ぐ |
| なぜequals/hashCodeをオーバーライド？ | 値で等価性を判断、HashSet/HashMap対応 |
| プリミティブ型の代わりに使う理由は？ | 型安全性、バリデーション集約 |
| ファクトリメソッドとは？ | 意図を明確にした生成メソッド |

### enum系

| 質問 | 回答のポイント |
|------|----------------|
| なぜenumを使う？ | 取りうる値を限定、コンパイル時チェック |
| enumに振る舞いを持たせる理由は？ | ロジックの集約、使う側がシンプルに |

### 設計系

| 質問 | 回答のポイント |
|------|----------------|
| 値オブジェクトとエンティティの違いは？ | ID識別 vs 値識別、可変 vs 不変 |
| Tell, Don't Askとは？ | データを取得せず、オブジェクトに聞く |

---

## Phase 3 総合評価

| 観点 | 評価 | コメント |
|------|------|----------|
| 不変性 | ⭐⭐⭐⭐⭐ | final class + private final |
| 型安全性 | ⭐⭐⭐⭐⭐ | プリミティブ→値オブジェクト |
| バリデーション集約 | ⭐⭐⭐⭐⭐ | 値オブジェクトに集約 |
| 等価性 | ⭐⭐⭐⭐⭐ | equals/hashCode適切 |
| 振る舞い | ⭐⭐⭐⭐ | 値オブジェクトもリッチ |
| データアクセス | ⭐⭐ | まだServiceがList保持（Phase 4で改善） |

---

## Phase 3 の問題点

```java
public class ToDoService {
    private List<ToDo> todoList = new ArrayList<>();  // ← まだこれ
}
```

- Serviceがデータを直接保持している
- テスト時にモック化しにくい
- DBに切り替えたい時にServiceを修正する必要がある

**→ Phase 4でリポジトリパターンを導入して解決！**

---

## 次のステップ

Phase 3 のコードを読んで、演習問題を解いてみてください。
（Description, Category の値オブジェクトを作成）

解き終わったら教えてください！
