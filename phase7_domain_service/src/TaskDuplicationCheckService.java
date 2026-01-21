import java.util.List;

/**
 * ドメインサービス - タスク重複チェック
 *
 * 【なぜドメインサービス？】
 * - 「同じタイトルのタスクが存在するか」は
 *   1つのToDoの責務ではない
 * - リポジトリを使った検索が必要
 */
public class TaskDuplicationCheckService {
    private final ToDoRepository todoRepository;

    public TaskDuplicationCheckService(ToDoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    /**
     * 同じタイトルの未完了タスクが存在するかチェック
     */
    public boolean isDuplicate(TaskTitle title) {
        List<ToDo> todos = todoRepository.findAll();
        return todos.stream()
                .filter(t -> !t.isCompleted())
                .anyMatch(t -> t.getTitle().equals(title));
    }

    /**
     * 同じ担当者に同じタイトルのタスクが存在するかチェック
     */
    public boolean isDuplicateForUser(TaskTitle title, UserId userId) {
        List<ToDo> todos = todoRepository.findByAssignee(userId);
        return todos.stream()
                .filter(t -> !t.isCompleted())
                .anyMatch(t -> t.getTitle().equals(title));
    }
}
