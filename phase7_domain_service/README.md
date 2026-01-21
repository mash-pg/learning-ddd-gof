# Phase 7: ドメインサービス（Domain Service）

## DDDの概念

**ドメインサービス** は、DDD（ドメイン駆動設計）の重要な概念です。

---

## ドメインサービスとは？

**複数のエンティティにまたがる、またはエンティティに持たせると不自然なビジネスロジック**

```
┌──────────────┐                    ┌──────────────┐
│     ToDo     │                    │     User     │
├──────────────┤                    ├──────────────┤
│ - title      │                    │ - name       │
│ - assigneeId │←─── 関連 ───────→│ - maxTasks   │
└──────────────┘                    └──────────────┘
        │                                  │
        └───────────────┬─────────────────┘
                        │
                        ▼
            ┌─────────────────────────┐
            │ TaskAssignmentService   │
            │ （ドメインサービス）       │
            ├─────────────────────────┤
            │ - assign()              │
            │ - transfer()            │
            │ - unassign()            │
            └─────────────────────────┘
                 複数エンティティに
                 またがるロジック
```

---

## なぜエンティティに持たせないか？

### Bad: ToDoにアサインロジックを持たせる

```java
public class ToDo {
    public void assignTo(User user) {
        // ToDoがUserの最大タスク数を知る必要がある？
        // ToDoがリポジトリにアクセスする必要がある？
        // → 責務が肥大化、依存関係が複雑に
    }
}
```

### Good: ドメインサービスに分離

```java
public class TaskAssignmentService {
    public void assign(int todoId, UserId userId) {
        User user = userRepo.findById(userId);
        int currentCount = todoRepo.countByAssignee(userId);

        // ルールチェック: 最大タスク数
        if (currentCount >= user.getMaxTasks()) {
            throw new IllegalStateException("上限に達しています");
        }

        ToDo todo = todoRepo.findById(todoId);
        todo.assignTo(userId);
        todoRepo.save(todo);
    }
}
```

---

## 実装されたドメインサービス

### 1. TaskAssignmentService

タスクの担当者割り当てを管理

```java
// アサイン（ルールチェック付き）
assignmentService.assign(todoId, userId);

// 委譲（A → B）
assignmentService.transfer(todoId, fromUserId, toUserId);

// 解除
assignmentService.unassign(todoId);
```

### 2. TaskDuplicationCheckService

タスクの重複チェック

```java
// 同じタイトルのタスクが存在するか
boolean isDuplicate = duplicationService.isDuplicate(title);

// 特定ユーザーに同じタイトルのタスクがあるか
boolean isDuplicate = duplicationService.isDuplicateForUser(title, userId);
```

---

## ドメインサービス vs アプリケーションサービス

| 種類 | 役割 | 例 |
|------|------|-----|
| **ドメインサービス** | ビジネスルール | タスク割り当て、重複チェック |
| **アプリケーションサービス** | ユースケース調整 | タスク作成フロー、画面操作 |

```java
// ドメインサービス: ビジネスルールを表現
public class TaskAssignmentService {
    public void assign(int todoId, UserId userId) {
        // ビジネスルール: 最大タスク数チェック
    }
}

// アプリケーションサービス: ユースケースを調整
public class ToDoService {
    public ToDo create(TaskTitle title, ...) {
        // ドメインサービスを呼び出してチェック
        if (duplicationService.isDuplicate(title)) { ... }
        // タスクを作成して保存
    }
}
```

---

## ドメインサービスの特徴

1. **状態を持たない（ステートレス）**
2. **エンティティの操作を行う**
3. **ビジネスルールを表現する**
4. **名詞ではなく動詞で命名** (Service, Handler など)

---

## ファイル構成

```
phase7_domain_service/
├── src/
│   ├── TaskTitle.java
│   ├── DueDate.java
│   ├── Priority.java
│   ├── UserId.java                     ← 新規: ユーザーID値オブジェクト
│   ├── User.java                       ← 新規: ユーザーエンティティ
│   ├── ToDo.java                       ← 担当者機能追加
│   ├── ToDoRepository.java
│   ├── UserRepository.java             ← 新規
│   ├── InMemoryToDoRepository.java
│   ├── InMemoryUserRepository.java     ← 新規
│   ├── TaskAssignmentService.java      ← 新規: ドメインサービス
│   ├── TaskDuplicationCheckService.java ← 新規: ドメインサービス
│   ├── ToDoService.java                ← アプリケーションサービス
│   └── Main.java
└── README.md
```

---

## 実行方法

1. `Main.java` を右クリック
2. **Run As** → **Java Application**

---

## 演習問題

### 問題1: TaskPriorityEscalationService

期限が近づいたタスクの優先度を自動で上げるドメインサービスを作成してください。

```java
// 期限が1日以内のタスクを高優先度に
escalationService.escalateUrgentTasks();
```

### 問題2: WorkloadBalanceService

チーム全体のタスク分散を確認するドメインサービスを作成してください。

```java
// 負荷が最も低いユーザーを取得
User user = balanceService.findLeastBusyUser();
```

---

## Phase 7の問題点

- 各サービスの依存関係が複雑
- 手動で依存オブジェクトを作成・注入している
- テスト時のモック差し替えが面倒

**→ Phase 8 でDI（依存性注入）を導入して解決します！**

---

## 次のステップ

Phase 8では、**DI（依存性注入）** を本格的に導入します。
これがSpring Frameworkの基盤となる概念です。
