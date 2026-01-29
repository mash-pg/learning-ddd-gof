import java.util.List;
import java.util.stream.Collectors;

/**
 * Phase 4: リポジトリを使うService
 *
 * 【改善点】
 * - データ保存の詳細を知らない
 * - ToDoRepository経由でデータにアクセス
 * - テスト時は InMemoryToDoRepository を注入
 * - 本番時は DatabaseToDoRepository を注入
 */
public class ToDoService {
    private final ToDoRepository repository;

    // コンストラクタでリポジトリを受け取る（依存性の注入）
    //コンストラクタインジェクション
    public ToDoService(ToDoRepository repository) {
        this.repository = repository;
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
        repository.save(todo);  // 状態変更後に保存
    }

    public void reopen(int id) {
        ToDo todo = findByIdOrThrow(id);
        todo.reopen();
        repository.save(todo);
    }

    public void changeTitle(int id, TaskTitle newTitle) {
        ToDo todo = findByIdOrThrow(id);
        todo.changeTitle(newTitle);
        repository.save(todo);
    }

    public void changePriority(int id, Priority newPriority) {
        ToDo todo = findByIdOrThrow(id);
        todo.changePriority(newPriority);
        repository.save(todo);
    }
    public void delete(int id) {
    	ToDo todo = findByIdOrThrow(id);
    	todo.markAsDeleted();
    	repository.save(todo);
    }
      //ToDoに責務を渡す
//    public void delete(int id) {
//        ToDo todo = findByIdOrThrow(id);
//        if (!todo.canDelete()) {
//            throw new IllegalStateException("未完了のタスクは削除できません");
//        }
//        repository.delete(id);
//    }

    public ToDo findById(int id) {
        return findByIdOrThrow(id);
    }

    public java.util.List<ToDo> findAll() {
        return repository.findAll();
    }

    public java.util.List<ToDo> findIncomplete() {
        return repository.findIncomplete();
    }

    public java.util.List<ToDo> findCompleted() {
        return repository.findCompleted();
    }
    
    public java.util.List<ToDo> findByPriority(Priority priority){
    	return repository.findByPriority(priority);
    }
    
    private ToDo findByIdOrThrow(int id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("ToDo not found: " + id));
    }
    

}
