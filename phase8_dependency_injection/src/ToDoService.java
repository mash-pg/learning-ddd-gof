import java.util.List;

/**
 * Phase 8: DIを使ったToDoService
 *
 * 【依存性注入（DI）のポイント】
 * - 依存オブジェクトをコンストラクタで受け取る
 * - インターフェースに依存（実装には依存しない）
 * - テスト時にモックを注入可能
 */
public class ToDoService {
    private final ToDoRepository repository;
    private final NotificationService notificationService;

    // コンストラクタインジェクション
    public ToDoService(ToDoRepository repository, NotificationService notificationService) {
        this.repository = repository;
        this.notificationService = notificationService;
    }

    public ToDo create(TaskTitle title, DueDate dueDate, Priority priority) {
        int id = repository.nextId();
        ToDo todo = new ToDo(id, title, dueDate, priority);
        repository.save(todo);

        // 通知サービスを使用（実装は知らない）
        notificationService.notify("タスク「" + title + "」が作成されました");

        return todo;
    }

    public void complete(int id) {
        ToDo todo = findByIdOrThrow(id);
        todo.complete();
        repository.save(todo);

        notificationService.notify("タスク「" + todo.getTitle() + "」が完了しました");
    }

    public void delete(int id) {
        ToDo todo = findByIdOrThrow(id);
        if (!todo.canDelete()) {
            throw new IllegalStateException("未完了のタスクは削除できません");
        }
        repository.delete(id);
        notificationService.notify("タスク「" + todo.getTitle() + "」が削除されました");
    }

    public ToDo findById(int id) {
        return findByIdOrThrow(id);
    }

    public List<ToDo> findAll() {
        return repository.findAll();
    }

    private ToDo findByIdOrThrow(int id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ToDo not found: " + id));
    }
}
