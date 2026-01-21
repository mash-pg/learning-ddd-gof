# Phase 4: シニアエンジニアのコードレビュー

このドキュメントは、Phase 4のコードを**シニアエンジニアがレビューする視点**でまとめたものです。
面接や実務で「なぜこう書いたの？」と聞かれた時に答えられるようになることを目指します。

---

## ToDoRepository.java（インターフェース）

### Q1: なぜインターフェースを作るの？直接クラスを使えばいいのでは？

```java
public interface ToDoRepository {
    void save(ToDo todo);
    Optional<ToDo> findById(int id);
    // ...
}
```

**A:** これは**依存性逆転の原則（DIP: Dependency Inversion Principle）** を適用している。

```
❌ 直接クラスに依存（悪い例）

  Service → InMemoryToDoRepository（具体クラス）
         → テスト時に差し替えられない
         → DB実装に変えたらServiceも修正が必要


✅ インターフェースに依存（良い例）

  Service → ToDoRepository（インターフェース）
                   ↑
         ┌────────┴────────┐
         │                 │
  InMemoryToDoRepository  DatabaseToDoRepository
    （テスト用）            （本番用）

  → 実装を自由に差し替えられる
  → Serviceのコードは変更不要
```

**面接での回答例:**
> 「依存性逆転の原則に従い、具体的な実装ではなくインターフェースに依存させています。
> これにより、テスト時はInMemory実装、本番ではDB実装と、Serviceのコードを変更せずに
> 差し替えることができます。」

---

### Q2: `Optional<ToDo>` を返しているのはなぜ？nullじゃダメ？

```java
Optional<ToDo> findById(int id);
```

**A:** `null` を返すと呼び出し側がチェックを忘れやすい。

```java
// ❌ nullを返す場合
ToDo todo = repository.findById(id);
todo.complete();  // NullPointerException！チェック忘れ

// ✅ Optionalを返す場合
repository.findById(id)
    .orElseThrow(() -> new IllegalArgumentException("not found"));

// Optionalなら「ないかもしれない」ことが型で強制される
// チェックしないとコンパイルが通らない
```

**面接での回答例:**
> 「Optionalを使うことで、存在しない可能性があることを型で表現しています。
> nullを返す設計だとチェック漏れが起きやすいですが、Optionalなら
> 呼び出し側が必ず存在チェックを意識することになります。」

---

### Q3: `nextId()` がリポジトリにあるのは正しい設計？

```java
int nextId();
```

**A:** これは**議論の余地がある**設計。

```
現状: リポジトリがID生成を担当
  メリット: シンプル、DBのauto incrementに近い
  デメリット: ID生成は本当にリポジトリの責務か？

代替案1: Factoryパターン
  → ToDoFactory がIDを生成してエンティティを作る

代替案2: UUIDを使う
  → エンティティ自身が UUID.randomUUID() で生成

代替案3: DBのauto incrementに任せる
  → 保存後にIDが確定する方式
```

**シニアの視点:**
> 小規模なアプリケーションなら今のままでOK。
> チームで「ID生成戦略」について議論し、方針を決めておくことが大事。

---

## InMemoryToDoRepository.java（実装）

### Q4: なぜ `HashMap` を使っている？`List` じゃダメ？

```java
private Map<Integer, ToDo> storage = new HashMap<>();
```

**A:** **アクセスパターン**を考慮したデータ構造の選択。

```
【List<ToDo> の場合】
  findById(5) の処理:
    → 先頭から順番に探す
    → 最悪、全件ループ
    → 計算量: O(n)

【Map<Integer, ToDo> の場合】
  findById(5) の処理:
    → storage.get(5) で直接取得
    → 計算量: O(1)
```

**面接での回答例:**
> 「ToDoはIDによる検索が頻繁に行われるため、O(1)でアクセスできるHashMapを
> 選択しました。Listだと毎回全件走査が必要になり、パフォーマンスが悪化します。」

**覚えておくべきこと:**
- データ構造の選択は「どんな操作が多いか」で決める
- 検索が多い → Map, Set
- 順序が重要 → List, LinkedList
- 重複排除 → Set

---

### Q5: `findAll()` で `new ArrayList<>` を返しているのはなぜ？

```java
@Override
public List<ToDo> findAll() {
    return new ArrayList<>(storage.values());
}
```

**A:** **防御的コピー（Defensive Copy）** というテクニック。

```java
// ❌ 直接返す場合（危険）
public List<ToDo> findAll() {
    return storage.values();  // 内部データへの参照を渡してしまう
}

// 使う側
List<ToDo> todos = repository.findAll();
todos.clear();  // 外部からstorageの中身を破壊できてしまう！


// ✅ コピーを返す場合（安全）
public List<ToDo> findAll() {
    return new ArrayList<>(storage.values());  // コピーを返す
}

// 使う側
List<ToDo> todos = repository.findAll();
todos.clear();  // コピーなので元のstorageは無事
```

**面接での回答例:**
> 「内部状態を外部から変更されないよう、防御的コピーを返しています。
> 直接参照を返すと、呼び出し側で意図せずデータを破壊するリスクがあります。」

---

### Q6: このコード、スレッドセーフですか？

```java
private Map<Integer, ToDo> storage = new HashMap<>();
private int currentId = 0;

public int nextId() {
    return ++currentId;  // ← これ、大丈夫？
}
```

**A:** **スレッドセーフではない。**

```java
// 問題: 2つのスレッドが同時に nextId() を呼ぶと…

Thread1: currentId を読む (0)
Thread2: currentId を読む (0)  // Thread1の書き込み前に読んでしまう
Thread1: currentId に書く (1)
Thread2: currentId に書く (1)  // 同じID「1」が2回発行される！


// 対策1: AtomicInteger を使う
private AtomicInteger currentId = new AtomicInteger(0);

public int nextId() {
    return currentId.incrementAndGet();  // アトミック操作
}


// 対策2: ConcurrentHashMap を使う
private Map<Integer, ToDo> storage = new ConcurrentHashMap<>();
```

**シニアの視点:**
> 今は学習用のコードなのでOK。
> ただし本番コードでは「このクラスはスレッドセーフか？」を常に意識すること。
> Webアプリは複数リクエストが同時に来るので、スレッドセーフは必須。

**面接で聞かれたら:**
> 「現在の実装はスレッドセーフではありません。本番環境では
> AtomicIntegerやConcurrentHashMapを使用するか、
> synchronizedブロックで排他制御を行う必要があります。」

---

## ToDoService.java

### Q7: コンストラクタで受け取るこのパターンの名前は？

```java
public class ToDoService {
    private final ToDoRepository repository;

    public ToDoService(ToDoRepository repository) {
        this.repository = repository;
    }
}
```

**A:** **コンストラクタインジェクション（Constructor Injection）**
依存性の注入（DI: Dependency Injection）の一形態。

```
【3種類のDI方法】

1. コンストラクタインジェクション（推奨）
   public ToDoService(ToDoRepository repository) {
       this.repository = repository;
   }
   → 依存関係が明確
   → 必須の依存を強制できる
   → finalにできる（不変）

2. セッターインジェクション
   public void setRepository(ToDoRepository repository) {
       this.repository = repository;
   }
   → オプショナルな依存に使う
   → 後から変更可能（不変にできない）

3. フィールドインジェクション
   @Autowired
   private ToDoRepository repository;
   → テストしにくい
   → 依存関係が見えにくい
   → 現在は非推奨
```

**面接での回答例:**
> 「コンストラクタインジェクションを使用しています。
> これにより依存関係が明示的になり、必須の依存を強制できます。
> また、フィールドをfinalにできるので不変性も確保できます。
> フィールドインジェクションは依存関係が見えにくく、
> テストもしにくいため避けています。」

---

### Q8: `findByIdOrThrow` メソッド、なぜ private で切り出した？

```java
private ToDo findByIdOrThrow(int id) {
    return repository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("ToDo not found: " + id));
}
```

**A:** **DRY原則（Don't Repeat Yourself）** の適用。

```java
// ❌ 同じコードが何度も出現（DRY違反）
public void complete(int id) {
    ToDo todo = repository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("not found: " + id));
    todo.complete();
    repository.save(todo);
}

public void reopen(int id) {
    ToDo todo = repository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("not found: " + id));
    todo.reopen();
    repository.save(todo);
}

// 問題: エラーメッセージを変えたい時、全箇所修正が必要


// ✅ 共通処理を抽出（DRY原則）
public void complete(int id) {
    ToDo todo = findByIdOrThrow(id);
    todo.complete();
    repository.save(todo);
}

public void reopen(int id) {
    ToDo todo = findByIdOrThrow(id);
    todo.reopen();
    repository.save(todo);
}

// メリット: エラーメッセージを変えたい時も1箇所の修正で済む
```

**面接での回答例:**
> 「DRY原則に従い、重複するコードを共通メソッドに抽出しています。
> これにより、エラーメッセージの変更や例外クラスの変更が
> 1箇所の修正で済むようになります。」

---

### Q9: `complete()` の中で `save()` を呼んでいるのはなぜ？

```java
public void complete(int id) {
    ToDo todo = findByIdOrThrow(id);
    todo.complete();
    repository.save(todo);  // ← これ必要？
}
```

**A:** **InMemory実装では実は不要**だが、**DB実装を想定すると必要**。

```java
【InMemoryの場合】
storage.get(id) で取得したToDoはMapの中身への「参照」
→ todo.complete() した時点でMap内のオブジェクトも変わる
→ save() は冗長（でも害はない）

【DBの場合】
findById() でDBから取得したオブジェクトは、
DBから切り離された単なるJavaオブジェクト
→ todo.complete() してもDBには反映されない
→ save() でUPDATE文を発行する必要がある
```

**シニアの視点:**
> 「将来DB実装に差し替えた時に動作が変わらないよう、
> 明示的に save() を呼ぶ設計にしている」と説明できればOK。
> これは**一貫性のある設計**を意識している証拠。

---

### Q10: deleteの前に `canDelete()` をチェックしているが、これはServiceの責務？

```java
public void delete(int id) {
    ToDo todo = findByIdOrThrow(id);
    if (!todo.canDelete()) {
        throw new IllegalStateException("未完了のタスクは削除できません");
    }
    repository.delete(id);
}
```

**A:** **議論の余地がある**設計。

```java
【現状】Serviceがチェック
  → Serviceが「削除可能かどうか」のルールを知っている
  → エンティティの知識がServiceに漏れている？

【代替案】エンティティ内でチェック
public class ToDo {
    private boolean deleted = false;

    public void markAsDeleted() {
        if (!this.canDelete()) {
            throw new IllegalStateException("未完了のタスクは削除できません");
        }
        this.deleted = true;
    }
}

// Serviceはシンプルに
public void delete(int id) {
    ToDo todo = findByIdOrThrow(id);
    todo.markAsDeleted();
    repository.save(todo);
}
```

**シニアの視点:**
> 今の設計でも問題はない。
> ただし「削除可能かどうか」はエンティティの知識なので、
> エンティティ内に持たせる方がリッチドメインモデルの思想に近い。
> チームで「どこまでエンティティに持たせるか」の方針を決めておくと良い。

---

## よく聞かれる面接質問まとめ

### 設計系

| 質問 | 回答のポイント |
|------|----------------|
| なぜインターフェースを使う？ | 依存性逆転の原則、差し替え可能性、テスタビリティ |
| コンストラクタインジェクションのメリットは？ | 依存関係の明示、必須依存の強制、不変性（final） |
| リポジトリパターンとは？ | データアクセスの抽象化、ドメインとインフラの分離 |

### 実装系

| 質問 | 回答のポイント |
|------|----------------|
| なぜOptionalを使う？ | null安全、チェック漏れ防止、存在しない可能性を型で表現 |
| なぜHashMapを選んだ？ | アクセスパターン（ID検索が多い）、O(1)でアクセス |
| 防御的コピーとは？ | 内部状態の保護、外部からの意図しない変更を防ぐ |

### 発展系

| 質問 | 回答のポイント |
|------|----------------|
| スレッドセーフにするには？ | AtomicInteger、ConcurrentHashMap、synchronized |
| このコードの改善点は？ | スレッドセーフ対応、例外クラスの独自定義 |

---

## Phase 4 総合評価

| 観点 | 評価 | コメント |
|------|------|----------|
| インターフェース設計 | ⭐⭐⭐⭐ | 適切に抽象化されている |
| 依存性の注入 | ⭐⭐⭐⭐⭐ | コンストラクタインジェクション◎ |
| テスタビリティ | ⭐⭐⭐⭐⭐ | InMemory実装でテスト容易 |
| スレッドセーフ | ⭐⭐ | 本番では要改善 |
| エラーハンドリング | ⭐⭐⭐⭐ | Optionalの活用◎ |
| DRY原則 | ⭐⭐⭐⭐ | findByIdOrThrowの抽出◎ |

---

## 次のステップ

Phase 4 のコードを読んで、演習問題を解いてみてください。
解き終わったら教えてください。レビューします！
