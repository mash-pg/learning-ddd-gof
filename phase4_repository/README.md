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

### 問題2: ファイル保存リポジトリ

`FileToDoRepository` を作成してください。
- JSONファイルに保存
- 起動時にファイルから読み込み

---

## Phase 4の問題点

- ソート順を変えたい場合、新しいメソッドを追加する必要がある
- `findAllSortedByPriority()`, `findAllSortedByDueDate()` ...

**→ Phase 5 でストラテジーパターンを導入して解決します！**

---

## 次のステップ

Phase 5では、**ストラテジーパターン** を導入します。
ソートアルゴリズムを切り替え可能にします。
