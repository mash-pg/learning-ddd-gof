import java.util.ArrayList;
import java.util.List;

/**
 * Phase 3: ToDoService（アプリケーションサービス）
 *
 * ============================================================
 * 【アプリケーションサービスとは？】
 * ============================================================
 *
 * 「ユースケースの調整役」
 *
 * ■ やること
 *   1. エンティティを取得する
 *   2. エンティティに処理を依頼する
 *   3. 結果を保存する（Phase 4以降）
 *
 * ■ やらないこと
 *   ❌ ビジネスルールを書く
 *   ❌ バリデーションを行う（値オブジェクトの責務）
 *
 * ============================================================
 * 【Phase 2 → Phase 3 の変化】
 * ============================================================
 *
 * ■ Phase 2: create(String title, LocalDate dueDate)
 *
 *   - Serviceは title をそのまま渡す
 *   - ToDoのコンストラクタでバリデーション
 *
 * ■ Phase 3: create(TaskTitle title, DueDate dueDate, Priority priority)
 *
 *   - 呼び出し側で値オブジェクトを作成（その時点でバリデーション済み）
 *   - Serviceは値オブジェクトを渡すだけ
 *
 * → バリデーションが「値オブジェクト生成時」に前倒しされる
 * → 不正な値が入り込む余地がさらに減る
 *
 * ============================================================
 * 【レイヤー構造】
 * ============================================================
 *
 * ┌─────────────────────────────────────────────────────────┐
 * │  アプリケーション層                                       │
 * │  ┌─────────────────────────────────────────────────┐   │
 * │  │  ToDoService（アプリケーションサービス）           │   │
 * │  │  - ユースケースの調整役                           │   │
 * │  │  - ビジネスロジックは持たない                     │   │
 * │  └─────────────────────────────────────────────────┘   │
 * │                          ↓ 使う                         │
 * ├─────────────────────────────────────────────────────────┤
 * │  ドメイン層                                              │
 * │  ┌─────────────────────────────────────────────────┐   │
 * │  │  ToDo（エンティティ）                             │   │
 * │  │  - ビジネスロジックを持つ                         │   │
 * │  │                                                   │   │
 * │  │  TaskTitle, DueDate, Priority（値オブジェクト）   │   │
 * │  │  - 自己検証、不変                                 │   │
 * │  └─────────────────────────────────────────────────┘   │
 * └─────────────────────────────────────────────────────────┘
 *
 * ============================================================
 * 【Phase 3 の問題点】
 * ============================================================
 *
 * private List<ToDo> todoList = new ArrayList<>();
 *
 * → ServiceがListを直接保持している
 * → テスト時にモック化しにくい
 * → DBに切り替えたい時にServiceを修正する必要がある
 *
 * → Phase 4 で「リポジトリパターン」を導入して解決！
 *
 * ============================================================
 */
public class ToDoService {

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【フィールド】
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    //
    // 問題: Serviceがデータ保存の責務を持っている
    //
    // Phase 4 では、これを Repository インターフェースに分離する:
    //   private ToDoRepository repository;
    //
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    private List<ToDo> todoList = new ArrayList<>();
    private int nextId = 1;

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【CRUD操作】- ユースケースの調整役
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * タスクを作成する
     *
     * 【ポイント】引数が値オブジェクト
     *
     * Phase 2: create(String title, LocalDate dueDate)
     *   → 呼び出し側は文字列を渡すだけ
     *   → バリデーションエラーが create() 内で発生
     *
     * Phase 3: create(TaskTitle title, DueDate dueDate, Priority priority)
     *   → 呼び出し側で値オブジェクトを生成（この時点で検証済み）
     *   → create() が呼ばれる時点で有効な値が保証されている
     *
     * 呼び出し例:
     *   service.create(
     *       new TaskTitle("買い物"),      // ← ここでバリデーション
     *       DueDate.daysFromNow(3),        // ← ここでバリデーション
     *       Priority.HIGH
     *   );
     */
    public ToDo create(TaskTitle title, DueDate dueDate, Priority priority) {
        ToDo todo = new ToDo(nextId++, title, dueDate, priority);
        todoList.add(todo);
        return todo;
    }

    /**
     * タスクを完了にする
     *
     * 【アプリケーションサービスのパターン】
     *   1. エンティティを取得
     *   2. エンティティに処理を依頼
     *   (3. 保存 → Phase 4以降)
     */
    public void complete(int id) {
        ToDo todo = findById(id);  // 1. 取得
        todo.complete();            // 2. 依頼（ルールはToDoが知っている）
    }

    /**
     * タスクを再開する
     */
    public void reopen(int id) {
        ToDo todo = findById(id);
        todo.reopen();
    }

    /**
     * タイトルを変更する
     *
     * 【ポイント】newTitle は TaskTitle 型
     *
     *   service.changeTitle(1, new TaskTitle("新しいタイトル"));
     *   //                      ↑ この時点で50文字以内が保証されている
     */
    public void changeTitle(int id, TaskTitle newTitle) {
        ToDo todo = findById(id);
        todo.changeTitle(newTitle);
    }

    /**
     * 優先度を変更する
     */
    public void changePriority(int id, Priority newPriority) {
        ToDo todo = findById(id);
        todo.changePriority(newPriority);
    }

    /**
     * タスクを削除する
     *
     * 【議論の余地】canDelete() チェックはServiceの責務？
     *
     * 現状: Serviceがチェック
     *   if (!todo.canDelete()) { throw ... }
     *
     * 代替案: エンティティ内でチェック
     *   todo.markAsDeleted();  // 内部でcanDelete()をチェック
     *
     * → どちらでもOKだが、リッチモデルならエンティティに持たせる方がベター
     */
    public void delete(int id) {
        ToDo todo = findById(id);
        if (!todo.canDelete()) {
            throw new IllegalStateException("未完了のタスクは削除できません");
        }
        todoList.remove(todo);
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【検索操作】
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * IDでタスクを検索する
     */
    public ToDo findById(int id) {
        return todoList.stream()
                .filter(t -> t.getId() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("ToDo not found: " + id));
    }

    /**
     * 全タスクを取得する
     *
     * 【防御的コピー】
     *
     *   return new ArrayList<>(todoList);  // コピーを返す
     *
     * もし直接返すと:
     *   List<ToDo> todos = service.findAll();
     *   todos.clear();  // 内部のtodoListも消えてしまう！
     *
     * コピーを返すと:
     *   List<ToDo> todos = service.findAll();
     *   todos.clear();  // 内部のtodoListは無事
     */
    public List<ToDo> findAll() {
        return new ArrayList<>(todoList);  // 防御的コピー
    }

    /**
     * 高優先度タスクのみ取得
     *
     * 【ポイント】値オブジェクトのメソッドを活用
     *
     *   todo.getPriority().isHighPriority()
     *   //   ↑ Priorityに「高優先度ですか？」と聞いている
     *
     * → 「高優先度とは何か」の知識はPriority enumが持っている
     */
    public List<ToDo> findHighPriority() {
        List<ToDo> result = new ArrayList<>();
        for (ToDo todo : todoList) {
            if (todo.getPriority().isHighPriority() && !todo.isCompleted()) {
                result.add(todo);
            }
        }
        return result;
    }

    /**
     * 緊急タスクを取得
     *
     * 【ポイント】エンティティのメソッドを活用
     *
     *   todo.isUrgent()
     *   //   ↑ ToDoに「緊急タスクですか？」と聞いている
     *
     * → 「緊急タスクとは何か」の知識はToDoが持っている
     *   （内部で priority.isHighPriority() && dueDate.isDueToday()）
     */
    public List<ToDo> findUrgent() {
        List<ToDo> result = new ArrayList<>();
        for (ToDo todo : todoList) {
            if (todo.isUrgent()) {
                result.add(todo);
            }
        }
        return result;
    }
}
