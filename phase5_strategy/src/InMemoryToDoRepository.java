import java.util.*;

public class InMemoryToDoRepository implements ToDoRepository {
    private Map<Integer, ToDo> storage = new HashMap<>();
    private int currentId = 0;

    @Override
    public int nextId() { return ++currentId; }

    @Override
    public void save(ToDo todo) { storage.put(todo.getId(), todo); }

    @Override
    public Optional<ToDo> findById(int id) { return Optional.ofNullable(storage.get(id)); }

    @Override
    public List<ToDo> findAll() { return new ArrayList<>(storage.values()); }

    @Override
    public void delete(int id) { storage.remove(id); }
}
