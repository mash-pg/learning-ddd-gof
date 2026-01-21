import java.util.List;

/**
 * アプリケーションサービス
 * ドメインサービスを組み合わせてユースケースを実現
 */
public class ToDoService {
    private final ToDoRepository todoRepository;
    private final TaskDuplicationCheckService duplicationService;

    public ToDoService(ToDoRepository todoRepository,
                       TaskDuplicationCheckService duplicationService) {
        this.todoRepository = todoRepository;
        this.duplicationService = duplicationService;
    }

    public ToDo create(TaskTitle title, DueDate dueDate, Priority priority) {
        // ドメインサービスで重複チェック
        if (duplicationService.isDuplicate(title)) {
            throw new IllegalStateException("同じタイトルのタスクが既に存在します: " + title);
        }

        int id = todoRepository.nextId();
        ToDo todo = new ToDo(id, title, dueDate, priority);
        todoRepository.save(todo);
        return todo;
    }

    public void complete(int id) {
        ToDo todo = findByIdOrThrow(id);
        todo.complete();
        todoRepository.save(todo);
    }

    public ToDo findById(int id) {
        return findByIdOrThrow(id);
    }

    public List<ToDo> findAll() {
        return todoRepository.findAll();
    }

    private ToDo findByIdOrThrow(int id) {
        return todoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ToDo not found: " + id));
    }
}
