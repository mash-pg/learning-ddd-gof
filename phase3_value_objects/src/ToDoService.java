import java.util.ArrayList;
import java.util.List;

/**
 * Phase 3: ToDoService
 */
public class ToDoService {
    private List<ToDo> todoList = new ArrayList<>();
    private int nextId = 1;

    public ToDo create(TaskTitle title, DueDate dueDate, Priority priority) {
        ToDo todo = new ToDo(nextId++, title, dueDate, priority);
        todoList.add(todo);
        return todo;
    }

    public void complete(int id) {
        ToDo todo = findById(id);
        todo.complete();
    }

    public void reopen(int id) {
        ToDo todo = findById(id);
        todo.reopen();
    }

    public void changeTitle(int id, TaskTitle newTitle) {
        ToDo todo = findById(id);
        todo.changeTitle(newTitle);
    }

    public void changePriority(int id, Priority newPriority) {
        ToDo todo = findById(id);
        todo.changePriority(newPriority);
    }

    public void delete(int id) {
        ToDo todo = findById(id);
        if (!todo.canDelete()) {
            throw new IllegalStateException("未完了のタスクは削除できません");
        }
        todoList.remove(todo);
    }

    public ToDo findById(int id) {
        return todoList.stream()
                .filter(t -> t.getId() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("ToDo not found: " + id));
    }

    public List<ToDo> findAll() {
        return new ArrayList<>(todoList);
    }

    /**
     * 高優先度タスクのみ取得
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
