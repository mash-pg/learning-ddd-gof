# Phase 4: リポジトリパターン（Repository Pattern）

## Phase 3からの改善

**データアクセスを抽象化** します。

---

## リポジトリパターンとは？

**データの保存・取得を抽象化するパターン**

```
┌─────────────┐     ┌──────────────────┐     ┌─────────────────┐
│ ToDoService │ ──→ │  ToDoRepository  │ ──→ │ InMemory / DB   │
│             │     │  (インターフェース)  │     │ (実装)          │
└─────────────┘     └──────────────────┘     └─────────────────┘
                           ↑
                    「どこに保存するか」を隠蔽
```

---

## 処理の流れ（タスク完了の例）

```
┌─────────────────────────────────────────────────────────────────┐
│  Main.java（Entry Point）                                        │
│    service.complete(1);  // 「ID:1のタスクを完了して」           │
└───────────────────────────────┬─────────────────────────────────┘
                                ↓
┌─────────────────────────────────────────────────────────────────┐
│  ToDoService（アプリケーションサービス）                          │
│                                                                 │
│    public void complete(int id) {                               │
│        ToDo todo = findByIdOrThrow(id);  // ① 探す              │
│        todo.complete();                   // ② 振る舞い         │
│        repository.save(todo);             // ③ 保存             │
│    }                                                            │
└───────────────────────────────┬─────────────────────────────────┘
                                ↓
        ┌───────────────────────┼───────────────────────┐
        ↓                       ↓                       ↓
┌───────────────┐     ┌─────────────────┐     ┌───────────────┐
│ ① Repository  │     │ ② ToDo(Entity)  │     │ ③ Repository  │
│    探す        │     │    判断・振る舞い │     │    保存        │
│               │     │                 │     │               │
│ findById(1)   │     │ complete() {    │     │ save(todo)    │
│    ↓          │     │   if(completed) │     │    ↓          │
│ Optional<ToDo>│     │     throw ...   │     │ storage.put() │
└───────────────┘     │   completed=true│     └───────────────┘
                      │ }               │
                      └─────────────────┘
```

### 処理フローのポイント

- **① 探す（Repository）**
  - データの取得を担当
  - どこに保存されているかは隠蔽（InMemory? DB? 知らない）

- **② 判断・振る舞い（ToDo Entity）**
  - ビジネスルールのチェックを担当
  - 状態変更の実行
  - 「完了できるか？」の判断はEntityが行う

- **③ 保存（Repository）**
  - データの永続化を担当
  - 保存先は隠蔽（InMemory? DB? 知らない）

**重要:** Serviceはこれらを**調整**するだけで、ビジネスロジックは持たない。

---

## Before / After

### Before（Phase 3）

```java
public class ToDoService {
    // Serviceがデータ保存の詳細を知っている
    private List<ToDo> todoList = new ArrayList<>();

    public ToDo create(...) {
        todoList.add(todo);  // 直接リストに追加
    }
}
```

### After（Phase 4）

```java
public class ToDoService {
    // Serviceはインターフェースしか知らない
    private final ToDoRepository repository;

    public ToDoService(ToDoRepository repository) {
        this.repository = repository;  // 外から注入
    }

    public ToDo create(...) {
        repository.save(todo);  // どこに保存されるか知らない
    }
}
```

---

## リポジトリインターフェース

```java
public interface ToDoRepository {
    int nextId();
    void save(ToDo todo);
    Optional<ToDo> findById(int id);
    List<ToDo> findAll();
    List<ToDo> findIncomplete();
    List<ToDo> findCompleted();
    void delete(int id);
    int count();
}
```

---

## 実装の切り替え

```java
// テスト時：メモリに保存
ToDoRepository repository = new InMemoryToDoRepository();

// 本番時：データベースに保存
ToDoRepository repository = new DatabaseToDoRepository(dataSource);

// Serviceは同じコードで動く！
ToDoService service = new ToDoService(repository);
```

---

## なぜ良いのか？

### 1. テストが簡単

```java
// テスト用のリポジトリを使う
ToDoRepository testRepo = new InMemoryToDoRepository();
ToDoService service = new ToDoService(testRepo);

// DBなしでテスト可能！
service.create(...);
assertEquals(1, testRepo.count());
```

### 2. 実装を自由に変更

```
開発中: InMemoryToDoRepository
テスト: InMemoryToDoRepository
本番:   DatabaseToDoRepository
         ↓
    将来変更も可能
         ↓
       RedisToDoRepository
       MongoToDoRepository
```

### 3. ドメインロジックがクリーン

```java
// ServiceはDB接続やSQL文を知らない
// ビジネスロジックに集中できる
public void complete(int id) {
    ToDo todo = repository.findById(id).orElseThrow(...);
    todo.complete();
    repository.save(todo);
}
```

---

## ファイル構成

```
phase4_repository/
├── src/
│   ├── TaskTitle.java
│   ├── DueDate.java
│   ├── Priority.java
│   ├── ToDo.java
│   ├── ToDoRepository.java         ← インターフェース（新規）
│   ├── InMemoryToDoRepository.java ← 実装（新規）
│   ├── ToDoService.java            ← リポジトリを使う
│   └── Main.java
└── README.md
```

---

## 実行方法

1. `Main.java` を右クリック
2. **Run As** → **Java Application**

---

## 演習問題

### 問題1: 優先度でフィルタリング

`ToDoRepository` に以下のメソッドを追加してください：

```java
List<ToDo> findByPriority(Priority priority);
```

### 問題2: ファイル保存リポジトリ（任意）

`FileToDoRepository` を作成してください。

- テキストファイル（テキスト形式）に保存
- 起動時にファイルから読み込み

**保存形式の例（todos.txt）:**
```
1,買い物,HIGH,2025-01-20,false
2,Java勉強,MEDIUM,2025-01-25,true
```

**ヒント:**
- `BufferedWriter` / `BufferedReader` を使用
- カンマ区切りで1行1タスク
- 読み込み時に `split(",")` でパース

---

## 問題2の解答解説

### 全体像

```
┌─────────────────────────────────────────────────────────────────┐
│  FileToDoRepository                                             │
│                                                                 │
│  ┌─────────────┐    保存時     ┌─────────────┐                 │
│  │   storage   │ ──────────→  │  todos.txt  │                 │
│  │  (HashMap)  │              │  (ファイル)   │                 │
│  │             │ ←──────────  │             │                 │
│  └─────────────┘    読込時     └─────────────┘                 │
│                                                                 │
│  メモリ（高速アクセス用）    ←→    ファイル（永続化用）            │
└─────────────────────────────────────────────────────────────────┘
```

### シリアライズとデシリアライズ

```
【シリアライズ（保存）】オブジェクト → 文字列

  ToDo オブジェクト
  ┌─────────────────────────────┐
  │ id: 1                       │
  │ title: TaskTitle("買い物")   │
  │ priority: Priority.HIGH     │
  │ dueDate: DueDate(2026-01-20)│
  │ completed: false            │
  └─────────────────────────────┘
              ↓ toLine()
  "1,買い物,HIGH,2026-01-20,false"


【デシリアライズ（読込）】文字列 → オブジェクト

  "1,買い物,HIGH,2026-01-20,false"
              ↓ split(",")
  ["1", "買い物", "HIGH", "2026-01-20", "false"]
              ↓ 各要素を変換
  ToDo オブジェクト
```

### 値オブジェクトの変換

```java
// TaskTitle → String
String title = todo.getTitle().getValue();

// Priority (enum) → String
String priority = todo.getPriority().name();  // "HIGH"

// DueDate → String（nullチェック必要）
String dueDate = (todo.getDueDate() != null)
    ? todo.getDueDate().getValue().toString()  // "2026-01-20"
    : "null";

// String → TaskTitle
TaskTitle title = new TaskTitle(parts[1]);

// String → Priority
Priority priority = Priority.valueOf(parts[2]);  // "HIGH" → Priority.HIGH

// String → DueDate
LocalDate date = LocalDate.parse(parts[3]);  // "2026-01-20" → LocalDate
DueDate dueDate = new DueDate(date);
```

### 注意点: 過去の日付問題

```
【問題】
DueDateは過去の日付を拒否する
→ 保存時は未来だった日付が、読込時には過去になっている可能性

【今回の対処】
過去の日付は null として扱う（期限切れタスク）

【より良い解決策】
DueDateに復元用メソッドを追加:
  public static DueDate fromStorage(LocalDate date) {
      // バリデーションなしで生成
  }
```

### ファイル構成（更新）

```
phase4_repository/
├── src/
│   ├── TaskTitle.java
│   ├── DueDate.java
│   ├── Priority.java
│   ├── ToDo.java
│   ├── ToDoRepository.java
│   ├── InMemoryToDoRepository.java
│   ├── FileToDoRepository.java      ← 問題2の解答
│   ├── ToDoService.java
│   ├── Main.java
│   └── text/
│       └── todos.txt                ← 保存されるファイル
└── README.md
```

### 使い方

```java
// InMemory → File に切り替えるだけ
// ToDoRepository repository = new InMemoryToDoRepository();
ToDoRepository repository = new FileToDoRepository("todos.txt");

ToDoService service = new ToDoService(repository);

// 使い方は同じ！
service.create(new TaskTitle("買い物"), DueDate.daysFromNow(3), Priority.HIGH);
// → todos.txt に自動保存される
```

---

## Phase 4の問題点

- ソート順を変えたい場合、新しいメソッドを追加する必要がある
- `findAllSortedByPriority()`, `findAllSortedByDueDate()` ...

**→ Phase 5 でストラテジーパターンを導入して解決します！**

---

## 次のステップ

Phase 5では、**ストラテジーパターン** を導入します。
ソートアルゴリズムを切り替え可能にします。
