# Phase 4: シニアエンジニアのコードレビュー

このドキュメントは、Phase 4のコードを**シニアエンジニアがレビューする視点**でまとめたものです。
面接や実務で「なぜこう書いたの？」と聞かれた時に答えられるようになることを目指します。

---

## 処理の流れ（全体像）

Phase 4 では、以下の流れでタスク操作が行われます。

```
┌─────────────────────────────────────────────────────────────────┐
│  [ Entry Point ]  Main.java                                      │
│       service.complete(1);                                       │
└───────────────────────────────┬─────────────────────────────────┘
                                ↓
┌───────────────────────────────────────────────────────────────────┐
│  [ ToDoService ]  アプリケーションサービス（調整役）                │
│                                                                   │
│   public void complete(int id) {                                  │
│       ToDo todo = findByIdOrThrow(id);  // ① Repository で探す   │
│       todo.complete();                   // ② Entity で判断・実行 │
│       repository.save(todo);             // ③ Repository で保存   │
│   }                                                               │
└───────────────────────────────┬───────────────────────────────────┘
                                │
          ┌─────────────────────┼─────────────────────┐
          ↓                     ↓                     ↓
   ┌─────────────┐      ┌─────────────┐      ┌─────────────┐
   │ ① Repository│      │② ToDo(Entity)│      │③ Repository │
   │    探す      │      │  判断・振る舞い│      │    保存      │
   │             │      │              │      │             │
   │ findById(id)│      │ complete() { │      │ save(todo)  │
   │     ↓       │      │  if(done)    │      │     ↓       │
   │ Optional    │      │    throw...  │      │ storage.put │
   │ <ToDo>      │      │  done = true │      │ (id, todo)  │
   └─────────────┘      │ }            │      └─────────────┘
                        └─────────────┘
```

### この流れを一言で

> **「取得 → 判断・実行 → 保存」**

これがDDDにおける基本的な処理パターンです。

---

### Q: なぜこの流れが良いの？

**A:** **責務が明確に分離される**から。

```
【各レイヤーの責務】

Entry Point（Main）:
  - ユーザーの操作を受け取る
  - Serviceを呼び出す

Service（ToDoService）:
  - ユースケースの調整役
  - 「何を」「どの順番で」行うかを決める
  - ビジネスロジックは持たない

Repository（ToDoRepository）:
  - データの取得・保存
  - 「どこに」保存するかは隠蔽
  - Service は InMemory か DB か知らない

Entity（ToDo）:
  - ビジネスルールを持つ
  - 「完了できるか？」の判断は Entity が行う
  - 自分の状態を変更する振る舞いを持つ
```

---

### Q: Serviceがビジネスロジックを持たないとはどういうこと？

**A:** Serviceは**調整役**に徹し、**判断はEntityに任せる**。

```java
// ❌ 悪い例: Serviceがビジネスロジックを持つ（貧血モデル）
public void complete(int id) {
    ToDo todo = findByIdOrThrow(id);
    if (todo.isCompleted()) {                           // Serviceが判断
        throw new IllegalStateException("既に完了");
    }
    todo.setCompleted(true);                            // ただの setter
    repository.save(todo);
}
// → ルールがServiceに散らばる
// → ToDoエンティティは「データの入れ物」でしかない


// ✅ 良い例: Entityがビジネスロジックを持つ（リッチモデル）
public void complete(int id) {
    ToDo todo = findByIdOrThrow(id);
    todo.complete();                                    // Entityに任せる
    repository.save(todo);
}

// ToDoエンティティ内
public void complete() {
    if (this.completed) {                               // Entityが判断
        throw new IllegalStateException("既に完了");
    }
    this.completed = true;
}
// → ルールがEntityに集約
// → Serviceは「取得→依頼→保存」の調整だけ
```

**面接での回答例:**
> 「Serviceは調整役に徹し、ビジネスロジックはエンティティに持たせています。
> これにより、ルールの重複を防ぎ、エンティティを見ればルールがわかる設計になります。」

---

### Q: 「① 探す → ② 振る舞い → ③ 保存」はどのユースケースでも同じ？

**A:** **ほぼ同じパターン**になる。これがDDDの基本形。

```java
// タスク完了
public void complete(int id) {
    ToDo todo = findByIdOrThrow(id);  // ① 探す
    todo.complete();                   // ② 振る舞い
    repository.save(todo);             // ③ 保存
}

// タスク再開
public void reopen(int id) {
    ToDo todo = findByIdOrThrow(id);  // ① 探す
    todo.reopen();                     // ② 振る舞い
    repository.save(todo);             // ③ 保存
}

// タイトル変更
public void changeTitle(int id, TaskTitle newTitle) {
    ToDo todo = findByIdOrThrow(id);  // ① 探す
    todo.changeTitle(newTitle);        // ② 振る舞い
    repository.save(todo);             // ③ 保存
}

// 優先度変更
public void changePriority(int id, Priority newPriority) {
    ToDo todo = findByIdOrThrow(id);  // ① 探す
    todo.changePriority(newPriority);  // ② 振る舞い
    repository.save(todo);             // ③ 保存
}
```

**パターンの一般化:**

```
public void 〇〇(int id, ...) {
    Entity entity = repository.findById(id).orElseThrow(...);  // ① 探す
    entity.〇〇(...);                                           // ② 振る舞い
    repository.save(entity);                                    // ③ 保存
}
```

---

### Q: なぜ save() が必要？InMemory なら要らなくない？

**A:** **将来のDB実装を想定した設計**。

```
【InMemory の場合】

  storage.get(id) で取得した ToDo は Map の中身への「参照」
  → todo.complete() した時点で Map 内のオブジェクトも変わる
  → save() は実質不要（でも害はない）

【DB の場合】

  findById() で取得したオブジェクトは DB から切り離されている
  → todo.complete() しても DB には反映されない
  → save() で UPDATE 文を発行する必要がある

【結論】

  今は InMemory だから save() は不要に見えるが、
  将来 DB に差し替えた時に動作が変わらないよう、
  明示的に save() を呼ぶ設計にしている。

  → 「一貫性のある設計」を意識している証拠
```

**面接での回答例:**
> 「InMemory実装では参照を直接操作しているためsave()は冗長ですが、
> 将来DB実装に差し替えた際にもコードを変更しなくて済むよう、
> 明示的にsave()を呼ぶ設計にしています。」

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

- **Q: なぜインターフェースを使う？**
  - 依存性逆転の原則、差し替え可能性、テスタビリティ

- **Q: コンストラクタインジェクションのメリットは？**
  - 依存関係の明示、必須依存の強制、不変性（final）

- **Q: リポジトリパターンとは？**
  - データアクセスの抽象化、ドメインとインフラの分離

### 実装系

- **Q: なぜOptionalを使う？**
  - null安全、チェック漏れ防止、存在しない可能性を型で表現

- **Q: なぜHashMapを選んだ？**
  - アクセスパターン（ID検索が多い）、O(1)でアクセス

- **Q: 防御的コピーとは？**
  - 内部状態の保護、外部からの意図しない変更を防ぐ

### 発展系

- **Q: スレッドセーフにするには？**
  - AtomicInteger、ConcurrentHashMap、synchronized

- **Q: このコードの改善点は？**
  - スレッドセーフ対応、例外クラスの独自定義

---

## Phase 4 総合評価

- **インターフェース設計** ⭐⭐⭐⭐
  - 適切に抽象化されている

- **依存性の注入** ⭐⭐⭐⭐⭐
  - コンストラクタインジェクション◎

- **テスタビリティ** ⭐⭐⭐⭐⭐
  - InMemory実装でテスト容易

- **スレッドセーフ** ⭐⭐
  - 本番では要改善

- **エラーハンドリング** ⭐⭐⭐⭐
  - Optionalの活用◎

- **DRY原則** ⭐⭐⭐⭐
  - findByIdOrThrowの抽出◎

---

## FileToDoRepository.java（ファイル永続化実装）

### Q11: try-with-resources を使っているのはなぜ？

```java
try (BufferedWriter writer = new BufferedWriter(
        new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {
    // 処理
}
```

**A:** **リソースの自動クローズ**を保証するため。

```java
// ❌ 古い書き方（Java 6以前）
BufferedWriter writer = null;
try {
    writer = new BufferedWriter(new FileWriter(filePath));
    writer.write(content);
} catch (IOException e) {
    // エラー処理
} finally {
    if (writer != null) {
        try {
            writer.close();  // クローズ忘れやすい
        } catch (IOException e) {
            // 握りつぶし...
        }
    }
}
// 問題: finallyでのクローズが冗長でエラーも起きやすい


// ✅ try-with-resources（Java 7以降）
try (BufferedWriter writer = new BufferedWriter(
        new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {
    writer.write(content);
} catch (IOException e) {
    throw new RuntimeException("ファイル保存に失敗", e);
}
// tryブロックを抜けると自動的にclose()が呼ばれる
// 例外が発生してもリソースは確実に解放される
```

**面接での回答例:**
> 「try-with-resourcesを使用することで、リソースが確実にクローズされることを保証しています。
> finallyブロックでの手動クローズに比べて、コードがシンプルになり、
> クローズ忘れのバグも防げます。」

---

### Q12: なぜ `StandardCharsets.UTF_8` を明示している？

```java
new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8)
```

**A:** **文字化けを防ぐ**ため。

```java
// ❌ デフォルトエンコーディングに依存（危険）
new FileWriter(filePath)
// → システムのデフォルトエンコーディングを使用
// → Windows: Shift_JIS、Mac/Linux: UTF-8 と異なる
// → 別の環境で読むと文字化け

// ✅ 明示的にUTF-8を指定（安全）
new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8)
// → どの環境でも必ずUTF-8
// → 移植性が高い
```

**シニアの視点:**
> ファイルのエンコーディングは**必ず明示的に指定**すること。
> `FileReader` / `FileWriter` はシステムデフォルトに依存するため避ける。
> `InputStreamReader` / `OutputStreamWriter` でエンコーディングを明示する。

---

### Q13: BOM（`\uFEFF`）を書き込んでいるのはなぜ？

```java
writer.write('\uFEFF');  // BOMを書き込み
```

**A:** **Excelなどのアプリケーションとの互換性**のため。

```
【BOM（Byte Order Mark）とは】

UTF-8ファイルの先頭に置くマーカー（EF BB BF）
→ このファイルはUTF-8だよ、と教える目印

【なぜ必要？】

ExcelはBOMがないと文字コードを自動判定する
→ 日本語Windowsだと Shift_JIS と誤認識
→ 日本語が文字化けする

BOMを付けると:
→ ExcelがUTF-8と正しく認識
→ 文字化けしない


【注意点】

BOMはUTF-8では本来不要
→ プログラムによってはBOMを不正なデータとみなす
→ JSON、XML、HTMLではBOMは非推奨

今回はテキストファイル（カンマ区切り）なので、互換性のためBOMを付けている
（ただし、純粋なテキストファイルならBOMは不要な場合もある）
```

**面接での回答例:**
> 「BOMを付けることでExcelがUTF-8として正しく認識します。
> ただし、BOMはプログラムによっては問題になることがあるため、
> 用途に応じて判断が必要です。」

---

### Q14: 毎回全件書き直しているが、パフォーマンスは大丈夫？

```java
private void saveToFile() {
    // 全ToDoをループして全件書き直し
    for (ToDo todo : storage.values()) {
        String line = toLine(todo);
        writer.write(line);
        writer.newLine();
    }
}
```

**A:** **今の規模なら問題ないが、大規模になると課題**。

```
【現在の実装】
save() が呼ばれるたびに全件書き直し
→ 1000件のToDoがあれば、1件変更でも1000件書き直し
→ O(n) の計算量

【問題が起きるケース】
- 件数が数万〜数十万になる
- 頻繁に更新が発生する
- ディスクI/Oがボトルネックになる


【改善案1】差分更新
- 変更があった行だけ更新
- 実装が複雑になる（ファイル中の特定行を更新するのは難しい）

【改善案2】追記型（Append-Only Log）
- 変更は常にファイル末尾に追記
- 読み込み時に最新状態を再構築
- 定期的にコンパクション（整理）

【改善案3】データベースに移行
- SQLiteやRDBMSを使用
- 差分更新は自動的に効率化される
- 本番環境では通常こちら
```

**シニアの視点:**
> 学習用コードとしては全件書き直しでOK。
> ただし「大規模になったらどうするか」を聞かれることがある。
> **「課題は認識しており、本番ではDB実装に差し替える想定」** と答えられればOK。

---

### Q15: ファイル操作中にエラーが起きたらどうなる？

```java
@Override
public void save(ToDo todo) {
    storage.put(todo.getId(), todo);  // ① メモリに保存
    saveToFile();                      // ② ファイルに保存（ここで失敗したら？）
}
```

**A:** **トランザクションが保証されていない**。

```
【問題のシナリオ】

1. storage.put() でメモリに保存（成功）
2. saveToFile() でファイルに書き込み
3. 書き込み途中でディスク満杯エラー
4. RuntimeException が throw される

【結果】
- メモリ上: 新しいデータがある
- ファイル: 書き込み途中で壊れている可能性
- → 不整合状態


【改善案1】先にファイル、後でメモリ
public void save(ToDo todo) {
    // 一時ファイルに書き込み
    saveToTempFile(todo);
    // 成功したらリネーム（アトミック操作）
    Files.move(tempFile, targetFile, ATOMIC_MOVE);
    // 最後にメモリ更新
    storage.put(todo.getId(), todo);
}

【改善案2】Write-Ahead Log（WAL）
- 変更を先にログファイルに書く
- ログが成功したらメモリを更新
- 障害時はログから復旧

【改善案3】データベースを使う
- RDBMSならトランザクションが保証される
- ACID特性（原子性、一貫性、分離性、永続性）
```

**面接での回答例:**
> 「現在の実装ではトランザクションが保証されていません。
> ファイル書き込み中にエラーが起きると、メモリとファイルの間で
> 不整合が発生する可能性があります。本番環境ではデータベースを使用するか、
> 一時ファイルへの書き込み＋アトミックリネームで対策します。」

---

### Q16: テキストパース時の `split(",")` は安全？

```java
private ToDo fromLine(String line) {
    String[] parts = line.split(",");
    // ...
}
```

**A:** **タイトルにカンマが含まれると壊れる**。

```
【問題のケース】

タイトル: "買い物, 牛乳と卵"
→ ファイルに保存: "1,買い物, 牛乳と卵,HIGH,2026-01-20,false"
→ split(",") すると:
   ["1", "買い物", " 牛乳と卵", "HIGH", "2026-01-20", "false"]
→ 6要素になり、パースが壊れる


【対策1】エスケープ処理
- カンマを含む値は "" で囲む
- "1,\"買い物, 牛乳と卵\",HIGH,..."

【対策2】別の区切り文字を使う
- タブ区切り（TSV）
- パイプ区切り（|）
- あまり使われない文字を選ぶ

【対策3】専用ライブラリを使う
- Apache Commons CSV
- OpenCSV
- Jackson CSV

【対策4】JSONやXMLを使う
- 構造化データはそもそもカンマ区切りテキストに向いていない
- JSONなら安全にシリアライズ/デシリアライズできる
```

**シニアの視点:**
> カンマ区切りテキストは**シンプルに見えて罠が多い**フォーマット。
> 本格的に使うなら専用ライブラリを使うか、JSONに切り替える。
> 学習用なら「カンマを含まない前提」でOKだが、限界は認識しておく。

---

### Q17: 過去の期限日を `null` にしているが、これで良い？

```java
private DueDate parseDueDate(String value) {
    // ...
    if (date.isBefore(LocalDate.now())) {
        System.out.println("情報: 過去の期限日は null として扱います: " + value);
        return null;
    }
    // ...
}
```

**A:** **データの損失が起きている**。議論の余地あり。

```
【現状の問題】

保存時: 期限日 "2025-01-15" を保存
読み込み時: 1月20日に読み込むと "過去なので null"
→ 元のデータが失われる


【なぜこうなっている？】

DueDateクラスのコンストラクタが過去日付を拒否する
→ new DueDate(pastDate) が例外を投げる
→ 読み込めないので仕方なく null に


【改善案1】DueDateに復元用ファクトリメソッドを追加
public class DueDate {
    // 通常の生成（バリデーションあり）
    public DueDate(LocalDate date) {
        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("過去日付は不可");
        }
        this.value = date;
    }

    // 永続化からの復元（バリデーションなし）
    public static DueDate fromStorage(LocalDate date) {
        DueDate dueDate = new DueDate();
        dueDate.value = date;  // バリデーションをスキップ
        return dueDate;
    }
}


【改善案2】期限切れを明示的な状態として扱う
public class DueDate {
    private LocalDate value;
    private boolean overdue;  // 期限切れフラグ

    public boolean isOverdue() {
        return this.overdue || value.isBefore(LocalDate.now());
    }
}
```

**シニアの視点:**
> 値オブジェクトの「生成時バリデーション」と「永続化からの復元」は
> 要件が異なることがある。
> 永続化されたデータは**すでに検証済み**なので、復元時は緩めても良い。
> この設計判断はチームで議論すべきポイント。

---

## リポジトリパターンの設計比較

### InMemoryToDoRepository vs FileToDoRepository

```
┌─────────────────────────────────────────────────────────────────────┐
│                    InMemoryToDoRepository                            │
├─────────────────────────────────────────────────────────────────────┤
│ ✅ メリット                                                          │
│   - 高速（ディスクI/Oなし）                                          │
│   - シンプルな実装                                                   │
│   - テストに最適                                                     │
│                                                                     │
│ ❌ デメリット                                                         │
│   - アプリ終了でデータ消失                                           │
│   - メモリ使用量に制限                                               │
└─────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│                    FileToDoRepository                                │
├─────────────────────────────────────────────────────────────────────┤
│ ✅ メリット                                                          │
│   - データが永続化される                                             │
│   - ファイルを直接見られる（デバッグしやすい）                        │
│   - 外部ツールで編集可能（Excel等）                                  │
│                                                                     │
│ ❌ デメリット                                                         │
│   - ディスクI/Oがボトルネック                                        │
│   - トランザクション保証なし                                         │
│   - 同時アクセスに弱い                                               │
│   - カンマ区切りの限界（エスケープ等）                               │
└─────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│              DatabaseToDoRepository（将来の本番用）                   │
├─────────────────────────────────────────────────────────────────────┤
│ ✅ メリット                                                          │
│   - トランザクション保証（ACID）                                      │
│   - 同時アクセス対応                                                 │
│   - インデックスによる高速検索                                        │
│   - SQLによる柔軟なクエリ                                            │
│                                                                     │
│ ❌ デメリット                                                         │
│   - セットアップが必要                                               │
│   - 外部依存（DBサーバー）                                           │
│   - ORマッピングの学習コスト                                         │
└─────────────────────────────────────────────────────────────────────┘
```

---

### Q18: 2つの実装があるが、どう切り替える？

```java
// Main.java での切り替え
ToDoRepository repository = new InMemoryToDoRepository();  // テスト用
// ToDoRepository repository = new FileToDoRepository("src/text/todos.txt");  // ファイル保存

ToDoService service = new ToDoService(repository);
```

**A:** **依存性の注入（DI）** により、コンストラクタで差し替え可能。

```
【現状】Main.javaで手動切り替え
→ コードを書き換えて再コンパイルが必要

【改善案1】設定ファイルで切り替え
config.properties:
  repository.type=file
  repository.file.path=src/text/todos.txt

→ 再コンパイル不要で切り替え可能

【改善案2】DIコンテナを使う（Spring等）
@Configuration
public class AppConfig {
    @Bean
    @Profile("test")
    public ToDoRepository inMemoryRepository() {
        return new InMemoryToDoRepository();
    }

    @Bean
    @Profile("prod")
    public ToDoRepository fileRepository() {
        return new FileToDoRepository("src/text/todos.txt");
    }
}

→ プロファイルで自動切り替え
→ テスト時は自動的にInMemoryが使われる
```

**面接での回答例:**
> 「現在は手動でコンストラクタに渡す実装を切り替えていますが、
> 本番ではSpringなどのDIコンテナを使用し、
> プロファイルや設定ファイルで自動的に切り替える設計にします。」

---

## ファイル操作のベストプラクティスまとめ

| 項目 | 推奨 | 理由 |
|------|------|------|
| リソース管理 | try-with-resources | 自動クローズ保証 |
| 文字エンコーディング | UTF-8を明示 | 環境依存を排除 |
| ファイル存在チェック | Files.exists() | NullPointerException防止 |
| 一時ファイル | Files.createTempFile() | 原子的置換が可能 |
| 原子的書き込み | Files.move(ATOMIC_MOVE) | 中途半端な状態を防ぐ |
| 大量データ | BufferedReader/Writer | メモリ効率 |
| 構造化データ | JSON/専用ライブラリ | エスケープ処理の罠を回避 |

---

## Phase 4 追加評価（ファイル操作）

- **try-with-resources** ⭐⭐⭐⭐⭐
  - 正しく使用されている

- **文字エンコーディング** ⭐⭐⭐⭐⭐
  - UTF-8を明示的に指定

- **エラーハンドリング** ⭐⭐⭐
  - 基本的なエラー処理はあるが、トランザクション保証なし

- **テキストパース** ⭐⭐⭐
  - 基本動作OK、カンマを含むデータは非対応

- **パフォーマンス** ⭐⭐⭐
  - 小規模ならOK、大規模には要改善

- **復元時のバリデーション** ⭐⭐
  - 過去日付が消える問題あり

---

## 次のステップ

Phase 4 のコードを読んで、演習問題を解いてみてください。
解き終わったら教えてください。レビューします！
