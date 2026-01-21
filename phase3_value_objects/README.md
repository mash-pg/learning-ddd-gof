# Phase 3: 値オブジェクト（Value Object）

## Phase 2からの改善

**プリミティブ型 → 値オブジェクト** への進化です。

---

## プリミティブ型の問題

```java
// Phase 2: プリミティブ型を使用
public class ToDo {
    private String title;      // 何文字でも入る
    private LocalDate dueDate; // 過去の日付も入る
    private int priority;      // 0や100も入る
}

// メソッドシグネチャが不明瞭
void create(String title, String description, String category);
// ↑ どれがどれ？間違えやすい
```

---

## 値オブジェクトとは？

**「値」そのものを表すオブジェクト**

特徴：
1. **不変（Immutable）**: 一度作ったら変更不可
2. **自己検証**: 不正な値では生成できない
3. **等価性**: 値が同じなら同じとみなす

```java
// 値オブジェクト例
TaskTitle title1 = new TaskTitle("買い物");
TaskTitle title2 = new TaskTitle("買い物");

title1.equals(title2)  // → true（値が同じ）
title1 == title2       // → false（インスタンスは別）
```

---

## Before / After

### Before（Phase 2）

```java
public class ToDo {
    private String title;  // 何でも入る

    public ToDo(int id, String title) {
        // バリデーションをここに書く必要がある
        if (title == null || title.isEmpty()) { ... }
        if (title.length() > 50) { ... }
        this.title = title;
    }
}
```

### After（Phase 3）

```java
public class ToDo {
    private TaskTitle title;  // 型がルールを保証

    public ToDo(int id, TaskTitle title, ...) {
        // TaskTitleが既にバリデーション済み
        this.title = title;
    }
}

// TaskTitleクラス
public final class TaskTitle {
    private final String value;

    public TaskTitle(String value) {
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("タイトルは必須");
        }
        if (value.length() > 50) {
            throw new IllegalArgumentException("50文字以内");
        }
        this.value = value;
    }
}
```

---

## 値オブジェクトの種類

### 1. TaskTitle（タスクタイトル）

```java
new TaskTitle("買い物")     // OK
new TaskTitle("")          // → エラー
new TaskTitle("あ".repeat(51)) // → エラー
```

### 2. DueDate（期限日）

```java
DueDate.daysFromNow(3)     // 3日後
new DueDate(LocalDate.now().minusDays(1))  // → エラー（過去）

dueDate.isOverdue()        // 期限切れ？
dueDate.isDueToday()       // 今日が期限？
dueDate.daysUntilDue()     // あと何日？
```

### 3. Priority（優先度）- 列挙型

```java
Priority.HIGH
Priority.MEDIUM
Priority.LOW

priority.isHighPriority()         // 高優先度？
priority.isHigherThan(other)      // 他より高い？
```

---

## なぜ良いのか？

### 1. 型でルールを表現

```java
// Phase 2: 間違えやすい
void create(String title, String description);
create("説明", "タイトル");  // 逆にしてもコンパイル通る

// Phase 3: 型が違うので間違えない
void create(TaskTitle title, Description description);
create(new Description("..."), new TaskTitle("..."));  // コンパイルエラー
```

### 2. バリデーションが一箇所に集約

```java
// TaskTitleを使う場所すべてで、同じルールが適用される
new TaskTitle("買い物");  // どこで作っても50文字制限が適用
```

### 3. 振る舞いを持てる

```java
dueDate.isOverdue()       // 「期限切れ」という概念
priority.isHigherThan()   // 「優先度の比較」という概念
```

---

## いつ値オブジェクトを作るべきか？

### 判断基準

**不要なケース：**
- `id` が1つだけ
- `boolean completed` が1つ

**あると良いケース：**
- `String title` が1つでルールあり

**必要なケース：**
- `userId`, `taskId`, `projectId` が混在
- `entryFlag`, `deleteFlag`, `activeFlag` が混在
- `String name`, `String email`, `String phone` が並ぶ

### 作るべきケース

- **ビジネスルールがある**（文字数制限、フォーマット、範囲など）
- **複数箇所で使う**
- **同じ型が複数並んで間違えやすい**

### 作らなくていいケース

- 内部的な一時変数
- 特にルールがない単純な値
- 1箇所でしか使わない

---

## 値オブジェクトのトレードオフ

### クラス数が増える問題

```
phase3_value_objects/
├── ToDo.java
├── ToDoService.java
├── TaskTitle.java    ← 増えた
├── Priority.java     ← 増えた
├── DueDate.java      ← 増えた
└── Main.java
```

クラス数が増える = 管理対象が増える

### なぜ業務システムはそれでも使うのか？

**クラス少ない場合：**
- 最初の開発 → 楽
- バグ発見 → 実行時に発覚
- 長期保守 → 辛くなる
- チーム開発 → 間違えやすい

**クラス多い（値オブジェクト）場合：**
- 最初の開発 → 面倒
- バグ発見 → コンパイル時に発覚
- 長期保守 → 楽になる
- チーム開発 → 間違えにくい

**結論：**
- 小規模・短期 → シンプルでOK
- 大規模・長期・チーム開発 → 値オブジェクトの恩恵が大きい

業務システムでは：
- **数年〜数十年使う**
- **複数人で開発・保守**
- **バグは許されない**

だから「最初の手間」より「後の安全性」を取る。

### 現代Javaでの軽減策（Java 14+）

`record` を使うと値オブジェクトを簡潔に書ける：

```java
// 昔：30行くらい必要
public final class TaskTitle {
    private final String value;
    // コンストラクタ、getter、equals、hashCode、toString...
}

// 今：数行でほぼ同じことができる
public record TaskTitle(String value) {
    public TaskTitle {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("タイトルは必須です");
        }
    }
}
```

---

## ファイル構成

```
phase3_value_objects/
├── src/
│   ├── TaskTitle.java     ← 値オブジェクト
│   ├── DueDate.java       ← 値オブジェクト
│   ├── Priority.java      ← 値オブジェクト（列挙型）
│   ├── ToDo.java          ← 値オブジェクトを使うエンティティ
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

### 問題1: Description 値オブジェクトを追加

タスクの説明文を表す `Description` クラスを作成してください。

- 500文字以内
- 空文字は許可（説明なしも可）

### 問題2: Category 値オブジェクトを追加

タスクのカテゴリを表す `Category` 列挙型を作成してください。

- WORK, PERSONAL, SHOPPING, HEALTH など

---

## Phase 3の問題点

- `ToDoService` がデータの保存も行っている
- テスト時にデータベースが必要になる

**→ Phase 4 でリポジトリパターンを導入して解決します！**

---

## 次のステップ

Phase 4では、**リポジトリパターン** を導入します。
データアクセスを抽象化し、テストしやすい設計にします。
