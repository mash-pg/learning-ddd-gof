import java.util.*;
import java.util.stream.Collectors;

/**
 * Phase 4: メモリ上に保存するリポジトリ実装
 *
 * 【用途】
 * - 開発時のテスト
 * - プロトタイプ
 * - 単体テスト
 *
 * 【本番では】
 * - DatabaseToDoRepository を作成して差し替える
 * - ToDoRepositoryインターフェースは変わらない
 */
public class InMemoryToDoRepository implements ToDoRepository {
    private Map<Integer, ToDo> storage = new HashMap<>();
    private int currentId = 0;

    @Override
    public int nextId() {
        return ++currentId;
    }

    @Override
    public void save(ToDo todo) {
        storage.put(todo.getId(), todo);
    }

    @Override
    public Optional<ToDo> findById(int id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<ToDo> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<ToDo> findIncomplete() {
        return storage.values().stream()
                .filter(t -> !t.isCompleted())
                .collect(Collectors.toList());
    }

    @Override
    public List<ToDo> findCompleted() {
        return storage.values().stream()
                .filter(ToDo::isCompleted)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(int id) {
        storage.remove(id);
    }

    @Override
    public int count() {
        return storage.size();
    }
    
    @Override
    public List<ToDo> findByPriority(Priority priority){
        return storage.values().stream()
                .filter(t -> t.getPriority() == priority)
                .collect(Collectors.toList());
    }

}
