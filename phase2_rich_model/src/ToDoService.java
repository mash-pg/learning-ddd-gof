import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Phase 2: ToDoService
 *
 * 【改善点】
 * - ビジネスロジックがToDoエンティティに移動したため、
 *   Serviceはシンプルな調整役になった
 * - バリデーションロジックの重複がなくなった
 */
public class ToDoService {
    private List<ToDo> todoList = new ArrayList<>();
    private int nextId = 1;

    /**
     * 新しいToDoを作成
     * バリデーションはToDoのコンストラクタが行う
     */
    public ToDo create(String title) {
        ToDo todo = new ToDo(nextId++, title,LocalDate.of(2025, 1, 15));  // ここでバリデーション
        todoList.add(todo);
        return todo;
    }

    /**
     * ToDoを完了にする
     * ロジックはToDoエンティティが持っている
     */
    public void complete(int id) {
        ToDo todo = findById(id);
        todo.complete();  // ロジックはエンティティ内
    }

    /**
     * ToDoを再開する
     */
    public void reopen(int id) {
        ToDo todo = findById(id);
        todo.reopen();  // ロジックはエンティティ内
    }

    /**
     * タイトルを変更する
     */
    public void changeTitle(int id, String newTitle) {
        ToDo todo = findById(id);
        todo.changeTitle(newTitle);  // ロジックはエンティティ内
    }

    /**
     * ToDoを削除する
     */
    public void delete(int id) {
    	ToDo todo = findById(id);
    	todo.delete();
    }
//    public void delete(int id) {
//        ToDo todo = findById(id);
//        if (!todo.canDelete()) {  // 削除可能かどうかはエンティティに聞く
//            throw new IllegalStateException("未完了のタスクは削除できません");
//        }
//        todoList.remove(todo);
//    }

    public ToDo findById(int id) {
        return todoList.stream()
                .filter(t -> t.getId() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("ToDo not found: " + id));
    }

    public List<ToDo> findAll() {
    	return todoList
    			.stream()
    			.filter(t ->!t.isDeleted())
    			.toList();
    }
}
