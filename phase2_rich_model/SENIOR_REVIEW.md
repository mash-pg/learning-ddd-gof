# Phase 2: シニアエンジニアのコードレビュー

このドキュメントは、Phase 2のコードを**シニアエンジニアがレビューする視点**でまとめたものです。
面接や実務で「なぜこう書いたの？」と聞かれた時に答えられるようになることを目指します。

---

## 用語の整理：ドメインとエンティティ

### Q1: ToDoは「エンティティ」？「ドメイン」？どっち？

**A:** ToDoは「エンティティ」であり、「ドメインモデル」の一部。

```
┌─────────────────────────────────────────────────────────────┐
│  ドメイン（Domain）                                          │
│  = ビジネスの問題領域全体                                    │
│  = 「タスク管理」という業務そのもの                          │
│                                                             │
│  ┌─────────────────────────────────────────────────────┐   │
│  │  ドメインモデル（Domain Model）                       │   │
│  │  = ドメインを表現するオブジェクト群                   │   │
│  │                                                       │   │
│  │   ┌─────────────┐  ┌─────────────┐                   │   │
│  │   │ エンティティ │  │ 値オブジェクト│                   │   │
│  │   │   ToDo ←    │  │  TaskTitle  │                   │   │
│  │   │   User      │  │  DueDate    │                   │   │
│  │   └─────────────┘  └─────────────┘                   │   │
│  │                                                       │   │
│  │   ┌─────────────────┐                                │   │
│  │   │ ドメインサービス │                                │   │
│  │   │ TaskAssignment  │                                │   │
│  │   └─────────────────┘                                │   │
│  └─────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

| 用語 | 意味 | 例 |
|------|------|-----|
| ドメイン | ビジネスの問題領域 | 「タスク管理」という業務 |
| ドメインモデル | ドメインを表現するオブジェクト群 | ToDo, TaskTitle, DueDate など全部 |
| エンティティ | ドメインモデルの**一種**（IDで識別） | ToDo, User |
| 値オブジェクト | ドメインモデルの**一種**（値で識別） | TaskTitle, DueDate |

**面接での回答例:**
> 「ToDoはエンティティです。エンティティはドメインモデルを構成する要素の一つで、
> IDによって識別されるオブジェクトです。」

---

## ToDo.java（エンティティ）

### Q2: なぜ `final class` ではなく `class` なの？値オブジェクトにはfinal付けてたよね？

```java
// 現状
public class ToDo { ... }

// 値オブジェクトは
public final class TaskTitle { ... }
```

**A:** エンティティは**継承が必要になる場合がある**から。

```
【finalを付けない理由】

1. JPA/Hibernate（ORM）がプロキシを生成するため

   class ToDo$$HibernateProxy extends ToDo {
       // 遅延読み込み用のプロキシ
   }

   → finalだとこれができない！

2. テストでモッククラスを作りたい場合

   class MockToDo extends ToDo {
       // テスト用の振る舞い
   }
```

```
【比較】

値オブジェクト:
  - 継承される必要がない
  - 不変性を守りたい
  → final付ける ✅

エンティティ:
  - ORMがプロキシを作る可能性
  - 継承が必要なケースがある
  → final付けないことが多い △
```

**面接での回答例:**
> 「エンティティにfinalを付けていないのは、JPA/HibernateなどのORMが
> プロキシクラスを生成する際に継承が必要だからです。
> 一方、値オブジェクトは継承される必要がなく、不変性を保証したいので
> finalを付けています。」

---

### Q3: なぜ `private final int id` なの？他のフィールドはfinalじゃないのに。

```java
public class ToDo {
    private final int id;      // ← final
    private String title;      // ← finalじゃない
    private boolean completed; // ← finalじゃない
}
```

**A:** **IDはエンティティの識別子だから、絶対に変わってはいけない。**

```
【エンティティの定義】
「IDで識別されるオブジェクト」

IDが変わる = 別のエンティティになる
→ IDは不変でなければならない

【状態は変わる】
title: 「買い物」→「牛乳を買う」に変更 OK
completed: false → true に変更 OK

→ これらはfinalにしない
```

**面接での回答例:**
> 「IDはエンティティの識別子であり、ライフサイクルを通じて不変である必要があります。
> IDが変わってしまうと、それは別のエンティティになってしまいます。
> 一方、titleやcompletedは状態であり、振る舞いメソッドによって変更されます。」

---

### Q4: なぜsetterがないの？`setTitle()` とか `setCompleted()` がない。

```java
// ❌ これがない
public void setTitle(String title) { ... }
public void setCompleted(boolean completed) { ... }

// ✅ 代わりにこれがある
public void changeTitle(String newTitle) { ... }
public void complete() { ... }
```

**A:** **setterは「何でもあり」になってしまう。振る舞いメソッドで意図とルールを表現する。**

```java
// ❌ setterの問題
todo.setCompleted(true);   // 誰でも好き勝手に変更
todo.setCompleted(false);  // 完了→未完了も自由自在
// → ルールがどこにあるかわからない


// ✅ 振る舞いメソッドの利点
todo.complete();  // 「完了する」という業務の意味
todo.reopen();    // 「再開する」という業務の意味

public void complete() {
    if (this.completed) {
        throw new IllegalStateException("既に完了しています");
    }
    this.completed = true;
}
// → メソッド内でルールをチェックできる
```

**面接での回答例:**
> 「setterを使わずに振る舞いメソッドを使用しているのは、
> ビジネスルールをエンティティ内にカプセル化するためです。
> setterだと誰でも自由に状態を変更できてしまいますが、
> 振る舞いメソッドならメソッド内でルールを強制できます。」

---

### Q5: `changeTitle()` の中でバリデーションしてるけど、コンストラクタにも同じチェックがある。DRY違反では？

```java
// コンストラクタ
public ToDo(int id, String title, LocalDate dueDate) {
    if (title == null || title.trim().isEmpty()) {
        throw new IllegalArgumentException("タイトルは必須です");
    }
    if (title.trim().length() > 50) {
        throw new IllegalArgumentException("タイトルは50文字以内");
    }
    // ...
}

// changeTitle
public void changeTitle(String newTitle) {
    if (newTitle == null || newTitle.trim().isEmpty()) {
        throw new IllegalArgumentException("タイトルは必須です");
    }
    if (newTitle.trim().length() > 50) {
        throw new IllegalArgumentException("タイトルは50文字以内");
    }
    // ...
}
```

**A:** 確かに重複している。これは**Phase 3で値オブジェクトを導入して解決する。**

---

#### DRY原則とは？

**DRY = Don't Repeat Yourself（繰り返すな）**

```
┌─────────────────────────────────────────────────────────────┐
│  DRY原則                                                    │
│                                                             │
│  「同じコード・ロジック・知識を複数箇所に書くな」            │
│  「1つの情報は1箇所にまとめろ」                              │
│                                                             │
└─────────────────────────────────────────────────────────────┘
```

#### なぜ重複がダメなのか？

```java
// ❌ DRY違反（重複している）
class ToDoService {
    public void createToDo(String title) {
        if (title == null || title.isEmpty()) {      // ← チェック1
            throw new IllegalArgumentException("タイトルは必須");
        }
        if (title.length() > 50) {                   // ← チェック2
            throw new IllegalArgumentException("50文字以内");
        }
    }

    public void updateTitle(int id, String title) {
        if (title == null || title.isEmpty()) {      // ← 同じチェック
            throw new IllegalArgumentException("タイトルは必須");
        }
        if (title.length() > 50) {                   // ← 同じチェック
            throw new IllegalArgumentException("50文字以内");
        }
    }
}
```

**問題: 仕様変更が来たら？**

```
PM「50文字制限を100文字に変更して」

作業:
  1. createToDo() の 50 → 100 に変更
  2. updateTitle() の 50 → 100 に変更
  3. 他にもあるかも...全部探す
  4. 1箇所でも忘れたらバグ！

→ 修正漏れのリスクが高い
→ 箇所が増えるほど危険
```

#### DRY原則に従うとどうなる？

```java
// ✅ DRY原則に従う（1箇所にまとめる）
public final class TaskTitle {
    private static final int MAX_LENGTH = 50;  // ← ここだけ

    public TaskTitle(String value) {
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("タイトルは必須");
        }
        if (value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException(MAX_LENGTH + "文字以内");
        }
        this.value = value;
    }
}

// 使う側
new TaskTitle("買い物");  // ← チェックは TaskTitle の1箇所だけ
```

**仕様変更が来たら？**

```
PM「50文字制限を100文字に変更して」

作業:
  1. TaskTitle の MAX_LENGTH を 100 に変更
  以上！

→ 1箇所だけ修正
→ 漏れがない
→ 安全
```

#### DRY違反の問題まとめ

```
┌─────────────────────────────────────────────────────────────┐
│  DRY違反（重複）の問題                                       │
│                                                             │
│  1. 修正漏れ     → 1箇所直して他を忘れる                     │
│  2. 不整合       → 箇所によってルールが違う状態に             │
│  3. 保守コスト   → 修正箇所を全部探す手間                     │
│  4. バグの温床   → 上記すべてがバグにつながる                 │
└─────────────────────────────────────────────────────────────┘
```

#### Phase 2 → Phase 3 での解決

```java
// Phase 2: DRY違反（重複あり）
public class ToDo {
    public ToDo(int id, String title, ...) {
        if (title == null || ...) { ... }  // ← ここと
        if (title.length() > 50) { ... }
    }
    public void changeTitle(String newTitle) {
        if (newTitle == null || ...) { ... }  // ← ここが重複
        if (newTitle.length() > 50) { ... }
    }
}

// Phase 3: DRY原則に従う（値オブジェクトに集約）
public class ToDo {
    private TaskTitle title;

    public ToDo(int id, TaskTitle title, ...) {
        this.title = title;  // ← TaskTitleが検証済み
    }
    public void changeTitle(TaskTitle newTitle) {
        this.title = newTitle;  // ← TaskTitleが検証済み
    }
}

// バリデーションは1箇所だけ
public final class TaskTitle {
    public TaskTitle(String value) {
        // ここだけでチェック！
    }
}
```

**シニアの視点:**
> Phase 2の段階では重複があるが、これは意図的。
> 段階的に学習するため、Phase 3で値オブジェクトを導入して解決する。

**面接での回答例:**
> 「DRY原則は『同じ知識を複数箇所に書かない』という原則です。
> 重複があると、仕様変更時に修正漏れが発生しやすくなります。
> Phase 2ではバリデーションが重複していますが、Phase 3で値オブジェクトを
> 導入し、タイトルのルールをTaskTitleクラスに集約することで解決しています。」

---

### Q6: `isOverdue()` メソッド、なぜエンティティ内に書いている？

```java
public boolean isOverdue() {
    if (this.dueDate == null) {
        return false;
    }
    if (this.completed) {
        return false;
    }
    return this.dueDate.isBefore(LocalDate.now());
}
```

**A:** **「期限切れかどうか」はToDoの知識だから、ToDo自身が判断すべき。**

```java
// ❌ サービスで判断（貧血モデル）
public class ToDoService {
    public boolean isOverdue(ToDo todo) {
        if (todo.getDueDate() == null) return false;
        if (todo.isCompleted()) return false;
        return todo.getDueDate().isBefore(LocalDate.now());
    }
}
// → ToDoの内部状態をサービスが知りすぎている


// ✅ エンティティで判断（リッチモデル）
public class ToDo {
    public boolean isOverdue() {
        // 自分のことは自分が一番知っている
    }
}
// → カプセル化されている
```

**面接での回答例:**
> 「期限切れかどうかの判定はToDoエンティティの責務なので、
> エンティティ内にメソッドを持たせています。
> これにより、ToDoに関するロジックがエンティティに集約され、
> カプセル化が保たれます。」

---

## ToDoService.java（アプリケーションサービス）

### Q7: ToDoServiceはドメインの一部？

**A:** **ドメインの外。アプリケーション層に属する。**

```
┌─────────────────────────────────────────────────────────────────┐
│  アプリケーション層                                              │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  アプリケーションサービス                                 │   │
│  │    ToDoService  ← ここ！                                │   │
│  │    （ユースケースの調整役）                               │   │
│  └─────────────────────────────────────────────────────────┘   │
│                              ↓ 使う                             │
├─────────────────────────────────────────────────────────────────┤
│  ドメイン層                                                     │
│                                                                 │
│  ┌─────────────────────────────────────────────────────────┐   │
│  │  ドメインモデル                                          │   │
│  │    ToDo（エンティティ）                                  │   │
│  │    TaskTitle, DueDate（値オブジェクト）                  │   │
│  │    TaskAssignmentService（ドメインサービス）             │   │
│  └─────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

**2種類のサービスの違い:**

### アプリケーションサービス（Application Service）

- **層**：アプリケーション層  
- **役割**：ユースケースの調整  
- **ビジネスロジック**：持たない  

---

### ドメインサービス（Domain Service）

- **層**：ドメイン層  
- **役割**：複数エンティティにまたがるルール  
- **ビジネスロジック**：持つ  

---

### Q8: ToDoServiceがやっていることは何？

```java
public void complete(int id) {
    ToDo todo = findById(id);  // 1. 取ってきて
    todo.complete();            // 2. 処理させて
    // (Phase 4以降) repository.save(todo);  // 3. 保存する
}
```

**A:** **「調整役」に徹している。**

```
ToDoServiceの役割:
  ✅ エンティティを取得する
  ✅ エンティティに処理を依頼する
  ✅ 結果を保存する（Phase 4以降）

ToDoServiceがやってはいけないこと:
  ❌ ビジネスルールを書く
  ❌ if文でドメインロジックを判断する
```

**面接での回答例:**
> 「ToDoServiceはアプリケーションサービスとして、ユースケースの調整役に徹しています。
> ビジネスロジックはエンティティに持たせ、サービスは取得・依頼・保存の
> 流れを調整するだけです。」

---

### Q9: `findAll()` で `new ArrayList<>(todoList)` を返しているのはなぜ？

```java
public List<ToDo> findAll() {
    return new ArrayList<>(todoList);
}
```

**A:** **防御的コピー（Defensive Copy）** というテクニック。

```java
// ❌ 直接返す場合（危険）
public List<ToDo> findAll() {
    return todoList;  // 内部リストへの参照を渡してしまう
}

// 使う側
List<ToDo> todos = service.findAll();
todos.clear();  // 外部からtodoListを破壊できてしまう！


// ✅ コピーを返す場合（安全）
public List<ToDo> findAll() {
    return new ArrayList<>(todoList);  // コピーを返す
}

// 使う側
List<ToDo> todos = service.findAll();
todos.clear();  // コピーなので元のtodoListは無事
```

**面接での回答例:**
> 「内部状態を外部から変更されないよう、防御的コピーを返しています。
> 直接参照を返すと、呼び出し側で意図せずデータを破壊するリスクがあります。」

---

### Q10: `delete()` で `canDelete()` をチェックしてるけど、これはServiceの責務？

```java
public void delete(int id) {
    ToDo todo = findById(id);
    if (!todo.canDelete()) {
        throw new IllegalStateException("未完了のタスクは削除できません");
    }
    todoList.remove(todo);
}
```

**A:** **議論の余地がある**設計。

```java
【現状】Serviceがチェック
  → 「削除可能か」のルールをServiceが知っている
  → 完全にリッチモデルとは言えない


【代替案】エンティティ内でチェック
public class ToDo {
    public void markAsDeleted() {
        if (!this.canDelete()) {
            throw new IllegalStateException("...");
        }
        this.deleted = true;
    }
}

// Serviceはシンプルに
public void delete(int id) {
    ToDo todo = findById(id);
    todo.markAsDeleted();
    // ...
}
```

**シニアの視点:**
> 今の設計でも問題はないが、「削除可能かどうか」はエンティティの知識なので、
> エンティティ内に持たせる方がリッチドメインモデルの思想に近い。
> チームで「どこまでエンティティに持たせるか」の方針を決めておくと良い。

---

## Phase 2 の問題点

### Q11: このフェーズで残っている課題は？

```java
public class ToDo {
    private String title;  // ← String のまま
}

public void changeTitle(String newTitle) {
    if (newTitle == null || newTitle.trim().isEmpty()) { ... }
    if (newTitle.trim().length() > 50) { ... }
    // ↑ バリデーションが重複
}
```

**A:**

1. **プリミティブ型の問題**
   - `String title` → どんな値でも入る
   - 型としての意味がない

2. **バリデーションの重複**
   - コンストラクタとchangeTitleで同じチェック

3. **データ保存の問題**
   - `List<ToDo>` をServiceが直接持っている
   - テスト時にモック化しにくい

**→ Phase 3で値オブジェクト、Phase 4でリポジトリパターンを導入して解決！**

---

## よく聞かれる面接質問まとめ

### 設計系

| 質問 | 回答のポイント |
|------|----------------|
| エンティティとは？ | IDで識別されるオブジェクト、状態が変わる、振る舞いを持つ |
| ドメインとエンティティの違いは？ | ドメイン⊃ドメインモデル⊃エンティティ（包含関係） |
| なぜsetterを使わない？ | 振る舞いメソッドでルールを強制できる、意図が明確 |
| リッチモデルとは？ | エンティティがビジネスロジックを持つ設計 |

### 実装系

| 質問 | 回答のポイント |
|------|----------------|
| なぜIDはfinalなの？ | エンティティの識別子は不変である必要がある |
| なぜエンティティにfinal classを付けない？ | ORMのプロキシ生成、継承が必要なケースがある |
| 防御的コピーとは？ | 内部状態の保護、外部からの変更を防ぐ |

### 発展系

| 質問 | 回答のポイント |
|------|----------------|
| ToDoServiceはドメインの一部？ | アプリケーション層、調整役、ビジネスロジックは持たない |
| このコードの改善点は？ | 値オブジェクト導入、リポジトリパターン導入 |

---

## Phase 2 総合評価

| 観点 | 評価 | コメント |
|------|------|----------|
| カプセル化 | ⭐⭐⭐⭐ | setterなし、振る舞いメソッド◎ |
| ロジックの集約 | ⭐⭐⭐⭐ | エンティティにルールが集約 |
| 不変性（ID） | ⭐⭐⭐⭐⭐ | IDがfinalで適切 |
| バリデーション | ⭐⭐⭐ | 重複あり（Phase 3で改善） |
| データアクセス | ⭐⭐ | Serviceが直接List保持（Phase 4で改善） |
| テスタビリティ | ⭐⭐ | リポジトリなし（Phase 4で改善） |

---

## 次のステップ

Phase 2 のコードを読んで、演習問題を解いてみてください。
解き終わったら教えてください！
