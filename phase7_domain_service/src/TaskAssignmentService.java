/**
 * Phase 7: ドメインサービス - タスク割り当て
 *
 * 【ドメインサービスとは？】
 * - 複数のエンティティにまたがるビジネスロジック
 * - エンティティに持たせると不自然なロジック
 * - 状態を持たない（ステートレス）
 *
 * 【なぜエンティティに持たせないか？】
 * - ToDo.assignTo(user) だと、ToDoがUserを知る必要がある
 * - 「ユーザーの最大担当数チェック」はToDoの責務ではない
 * - 複数エンティティにまたがるルールは、どちらにも属さない
 */
public class TaskAssignmentService {
    private final ToDoRepository todoRepository;
    private final UserRepository userRepository;

    public TaskAssignmentService(ToDoRepository todoRepository, UserRepository userRepository) {
        this.todoRepository = todoRepository;
        this.userRepository = userRepository;
    }

    /**
     * タスクを担当者にアサインする
     *
     * 【ビジネスルール】
     * - 担当者は存在するユーザーでなければならない
     * - 担当者の最大タスク数を超えてはいけない
     * - 完了済みタスクはアサインできない
     */
    public void assign(int todoId, UserId userId) {
        // タスクを取得
        ToDo todo = todoRepository.findById(todoId)
                .orElseThrow(() -> new IllegalArgumentException("タスクが見つかりません: " + todoId));

        // 完了済みチェック
        if (todo.isCompleted()) {
            throw new IllegalStateException("完了済みタスクはアサインできません");
        }

        // ユーザーを取得
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("ユーザーが見つかりません: " + userId));

        // 最大タスク数チェック
        int currentCount = todoRepository.countByAssignee(userId);
        if (currentCount >= user.getMaxTasks()) {
            throw new IllegalStateException(
                user.getName() + "さんの担当タスクが上限(" + user.getMaxTasks() + "件)に達しています"
            );
        }

        // アサイン実行
        todo.assignTo(userId);
        todoRepository.save(todo);
    }

    /**
     * タスクを別の担当者に委譲する
     *
     * 【ビジネスルール】
     * - 元の担当者から解除
     * - 新しい担当者にアサイン（上限チェック含む）
     */
    public void transfer(int todoId, UserId fromUserId, UserId toUserId) {
        ToDo todo = todoRepository.findById(todoId)
                .orElseThrow(() -> new IllegalArgumentException("タスクが見つかりません: " + todoId));

        // 現在の担当者チェック
        if (!todo.isAssignedTo(fromUserId)) {
            throw new IllegalStateException("このタスクは指定されたユーザーの担当ではありません");
        }

        // 一旦解除
        todo.unassign();
        todoRepository.save(todo);

        // 新しい担当者にアサイン（ルールチェック含む）
        assign(todoId, toUserId);
    }

    /**
     * アサインを解除する
     */
    public void unassign(int todoId) {
        ToDo todo = todoRepository.findById(todoId)
                .orElseThrow(() -> new IllegalArgumentException("タスクが見つかりません: " + todoId));

        todo.unassign();
        todoRepository.save(todo);
    }
}
