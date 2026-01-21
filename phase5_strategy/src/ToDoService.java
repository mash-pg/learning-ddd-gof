import java.util.List;

/**
 * Phase 5: ストラテジーパターンを使うService
 */
public class ToDoService {
    private final ToDoRepository repository;
    private ToDoSortStrategy sortStrategy;  // 現在のソート戦略

    public ToDoService(ToDoRepository repository) {
        this.repository = repository;
        this.sortStrategy = new PrioritySortStrategy();  // デフォルト
    }

    /**
     * ソート戦略を変更
     */
    public void setSortStrategy(ToDoSortStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("ソート戦略は必須です");
        }
        this.sortStrategy = strategy;
    }

    /**
     * 現在のソート戦略を取得
     */
    public ToDoSortStrategy getSortStrategy() {
        return sortStrategy;
    }

    public ToDo create(TaskTitle title, DueDate dueDate, Priority priority) {
        int id = repository.nextId();
        ToDo todo = new ToDo(id, title, dueDate, priority);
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

    /**
     * 現在のソート戦略でソートして返す
     */
    public List<ToDo> findAllSorted() {
        List<ToDo> all = repository.findAll();
        return sortStrategy.sort(all);
    }

    /**
     * 指定した戦略でソートして返す（一時的な変更）
     */
    public List<ToDo> findAllSortedBy(ToDoSortStrategy strategy) {
        List<ToDo> all = repository.findAll();
        return strategy.sort(all);
    }

    private ToDo findByIdOrThrow(int id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ToDo not found: " + id));
    }
}
