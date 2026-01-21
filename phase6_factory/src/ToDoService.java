import java.util.List;

/**
 * Phase 6: ファクトリーを使うService
 */
public class ToDoService {
    private final ToDoRepository repository;
    private final ToDoFactory factory;

    public ToDoService(ToDoRepository repository, ToDoFactory factory) {
        this.repository = repository;
        this.factory = factory;
    }

    // ファクトリー経由で作成
    public ToDo createNormal(String title) {
        ToDo todo = factory.createNormal(title);
        repository.save(todo);
        return todo;
    }

    public ToDo createUrgent(String title) {
        ToDo todo = factory.createUrgent(title);
        repository.save(todo);
        return todo;
    }

    public ToDo createScheduled(String title, DueDate dueDate) {
        ToDo todo = factory.createScheduled(title, dueDate);
        repository.save(todo);
        return todo;
    }

    public ToDo createMemo(String title) {
        ToDo todo = factory.createMemo(title);
        repository.save(todo);
        return todo;
    }

    public void complete(int id) {
        ToDo todo = findByIdOrThrow(id);
        todo.complete();
        repository.save(todo);
    }

    public void delete(int id) {
        ToDo todo = findByIdOrThrow(id);
        if (!todo.canDelete()) {
            throw new IllegalStateException("未完了のタスクは削除できません");
        }
        repository.delete(id);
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
